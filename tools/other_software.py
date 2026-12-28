"""Write the lists behind the "Other software" page of an app's settings, one per platform.

Core's config/software.toml and the app's own name the projects, their licenses, and the artifacts
each covers. Gradle hands over the artifacts a build of the app contains. The list has every project
found there, with its license text. An artifact that no entry covers, or whose POM names another
license than its entry, is an error, so the list cannot fall behind the dependencies. `[[unclear]]`
names the artifacts whose license nobody could tell yet, which the list leaves out.

Run it through Gradle in the app: ./gradlew updateOtherSoftware, or otherSoftwareCheck to compare.
"""

import argparse
import json
import re
import sys
import tomllib
import xml.etree.ElementTree as ET
from fnmatch import fnmatchcase
from pathlib import Path

CORE = Path(__file__).resolve().parents[1]
CONFIG = Path("config/software.toml")
LIST = "shared/src/{platform}Main/composeResources/files/other_software.json"
UPDATE = "run ./gradlew updateOtherSoftware"
OWN_LICENSE = ("LICENSE", "LICENSE-EXCEPTION.md")


def load_config(roots: list[Path]) -> dict:
    """The entries of every root's file together, each knowing the root its text is in."""
    config = {"licenses": {}, "software": [], "unclear": []}
    for root in roots:
        if not (root / CONFIG).is_file():  # An app may contain nothing beside what both apps do.
            continue
        part = tomllib.loads((root / CONFIG).read_text(encoding="utf-8"))
        config["licenses"] |= {
            key: value | {"root": root} for key, value in part.get("licenses", {}).items()
        }
        config["software"] += [entry | {"root": root} for entry in part.get("software", [])]
        config["unclear"] += part.get("unclear", [])
    return config


def _matches(module: str, patterns: list[str]) -> bool:
    return any(fnmatchcase(module, pattern) for pattern in patterns)


def _ships(entry: dict, modules: set[str], platform: str) -> bool:
    if entry.get("platform", platform) != platform:
        return False
    patterns = entry.get("artifacts", []) + entry.get("inside", [])
    return not patterns or any(_matches(module, patterns) for module in modules)


def _row(entry: dict, licenses: dict) -> dict:
    known = licenses.get(entry["license"], {})
    source = entry if "text" in entry else known
    text = (source["root"] / source["text"]).read_text(encoding="utf-8")
    row = {"name": entry["name"], "license": known.get("name", entry["license"])}
    if "copyright" in entry:
        row["copyright"] = entry["copyright"]
    return row | {"text": text}


def software_list(config: dict, modules: set[str], platform: str) -> str:
    """The list as JSON. Texts stand apart, since many projects share one."""
    rows = [
        _row(entry, config["licenses"])
        for entry in config["software"]
        if _ships(entry, modules, platform)
    ]
    rows.sort(key=lambda row: row["name"].lower())
    texts = list(dict.fromkeys(row["text"] for row in rows))
    software = [row | {"text": texts.index(row["text"])} for row in rows]
    content = {"software": software, "texts": texts}
    return json.dumps(content, ensure_ascii=False, indent=2) + "\n"


def pom_licenses(gradle_home: Path, group: str, name: str, version: str) -> list[str] | None:
    """The license addresses in a module's POM or its parent's, or null when Gradle holds no POM."""
    folder = gradle_home / "caches/modules-2/files-2.1" / group / name / version
    pom = next(folder.glob("*/*.pom"), None)
    if pom is None:
        return None
    # Without its namespace, which some old POMs lack.
    root = ET.fromstring(re.sub(r'\sxmlns="[^"]*"', "", pom.read_text(encoding="utf-8"), count=1))
    urls = [(url.text or "").strip() for url in root.iterfind("licenses/license/url")]
    parent = root.find("parent")
    if urls or parent is None:
        return urls
    fields = [(parent.findtext(tag) or "").strip() for tag in ("groupId", "artifactId", "version")]
    return pom_licenses(gradle_home, *fields)


def artifact_problem(artifact: str, config: dict, gradle_home: Path) -> str | None:
    """What is wrong with the entry of [artifact], a group:name:version, if anything."""
    group, name, version = artifact.split(":")
    module = f"{group}:{name}"
    if any(_matches(module, unclear["artifacts"]) for unclear in config["unclear"]):
        return None
    owners = [e for e in config["software"] if _matches(module, e.get("artifacts", []))]
    if len(owners) != 1:
        found = " and ".join(owner["name"] for owner in owners) or "no entry"
        return f"{module}: {found} in {CONFIG}, expected one entry"
    stated = pom_licenses(gradle_home, group, name, version)
    if stated is None:
        # A restored Gradle cache can know an artifact and lack its POM. A new artifact brings its
        # POM along, so its license is checked when it is added.
        print(
            f"note: {artifact}: Gradle holds no POM, so its license is unchecked", file=sys.stderr
        )
        return None
    known = config["licenses"].get(owners[0]["license"], {}).get("poms", [])
    if any(address in url for url in stated for address in known):
        return None
    return f"{artifact}: its POM names {stated or 'no license'}, not {owners[0]['license']}"


def own_license_problems(root: Path) -> list[str]:
    """The license page shows Core's copy of these files, so the app's have to say the same."""
    return [
        f"{name}: differs from Core's, which the license page shows"
        for name in OWN_LICENSE
        if (root / name).read_bytes() != (CORE / name).read_bytes()
    ]


def problems(root: Path, gradle_home: Path, builds: dict[str, set[str]], check: bool) -> list[str]:
    """Writes the list of each build in [builds], or with [check] compares it with the file."""
    config = load_config([CORE, root])
    artifacts = sorted(set().union(*builds.values()))
    found = [artifact_problem(artifact, config, gradle_home) for artifact in artifacts]
    if any(found):
        return [problem for problem in found if problem]
    stale = own_license_problems(root)
    for platform, contained in builds.items():
        path = root / LIST.format(platform=platform)
        modules = {artifact.rpartition(":")[0] for artifact in contained}
        text = software_list(config, modules, platform)
        if check:
            if not path.is_file() or path.read_text(encoding="utf-8") != text:
                stale.append(f"{path.relative_to(root)}: out of date; {UPDATE}")
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(text, encoding="utf-8")
    return stale


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="compare instead of writing")
    parser.add_argument("--gradle-home", type=Path, required=True)
    parser.add_argument("builds", nargs="+", help="platform=file with its artifacts, one per line")
    arguments = parser.parse_args()
    files = dict(build.split("=", 1) for build in arguments.builds)
    builds = {platform: set(Path(file).read_text().split()) for platform, file in files.items()}
    found = problems(Path.cwd(), arguments.gradle_home, builds, arguments.check)
    if found:
        sys.exit("\n".join(found))


if __name__ == "__main__":
    main()
