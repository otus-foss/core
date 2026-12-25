"""Write the changelog an app shows in its settings, from its own and Core's commit titles.

Run it from an app's root. It reads the Core checkout it is part of, asks GitHub which branch each
pull request came from, and replaces the app's `changelog.txt`. See docs/quality.md.
"""

import os
import re
import subprocess
import sys
import tomllib
from dataclasses import dataclass
from datetime import UTC, datetime
from pathlib import Path

from nightly_notes import fetch_json, is_user_facing, merged_branch

OUTPUT = Path("shared/src/commonMain/composeResources/files/changelog.txt")
CORE = Path(__file__).resolve().parents[1]
ORGANIZATION = "otus-foss"
OTHER_APP = {"mail": "calendar", "calendar": "mail"}
# Scopes of work on the repositories themselves, which no user of an app sees.
INTERNAL_SCOPES = {"build", "ci", "coverage", "hooks", "nightly", "release", "tests", "tools"}
# Core's scopes for the parts only one app shows.
APP_SCOPES = {"mail": {"compose", "read"}, "calendar": {"calendar", "month"}}
SCOPE = re.compile(r"\w+\(([^)]*)\)")
PULL_NUMBER = re.compile(r" \(#(\d+)\)$")
SOURCE_FILE = re.compile(r"[\w-]+/src/(?!\w*Test/).+")
# Control characters that no commit title or path contains.
COMMIT_START = "\x1e"
TITLE_START = "\x1f"
PAGE_SIZE = 100


@dataclass(frozen=True)
class Change:
    """One user-facing commit, with its title apart from its pull request's number."""

    time: int
    title: str
    number: int | None
    files: tuple[str, ...] = ()

    @property
    def line(self) -> str:
        return f"{datetime.fromtimestamp(self.time, UTC).date()} {self.title}"

    @property
    def scope(self) -> str:
        found = SCOPE.match(self.title)
        return found[1] if found else ""

    def only_in(self, app: str) -> bool:
        """Whether its scope or all its sources belong to `app` alone."""
        if self.scope in APP_SCOPES[app]:
            return True
        folder = re.compile(rf"designsystem/src/.+/{app}/")
        sources = [file for file in self.files if SOURCE_FILE.fullmatch(file)]
        return bool(sources) and all(folder.match(file) for file in sources)


@dataclass(frozen=True)
class Pull:
    title: str
    branch: str


def git(checkout: Path, *args: str) -> str:
    return subprocess.check_output(["git", "-C", str(checkout), *args], text=True)


def parse_change(record: str) -> Change:
    head, *files = record.strip().splitlines()
    time, subject = head.split(TITLE_START, 1)
    number = PULL_NUMBER.search(subject)
    title = PULL_NUMBER.sub("", subject)
    return Change(int(time), title, int(number[1]) if number else None, tuple(filter(None, files)))


def user_facing_changes(checkout: Path) -> list[Change]:
    """Every user-facing commit up to the checked-out one."""
    if git(checkout, "rev-parse", "--is-shallow-repository").strip() != "false":
        raise SystemExit(f"{checkout} is a shallow clone, so its changelog would miss commits")
    log = git(checkout, "log", "--name-only", f"--format={COMMIT_START}%ct{TITLE_START}%s")
    changes = map(parse_change, log.split(COMMIT_START)[1:])
    return [
        change
        for change in changes
        if is_user_facing(change.title) and change.scope not in INTERNAL_SCOPES
    ]


def merged_pulls(app: str, token: str | None) -> dict[int, Pull]:
    """Every merged pull request of a repository by its number, into whichever branch it went."""
    pulls: dict[int, Pull] = {}
    page = 1
    while True:
        found = fetch_json(
            f"repos/{ORGANIZATION}/{app}/pulls?state=closed&per_page={PAGE_SIZE}&page={page}",
            token=token,
            anonymous_fallback=True,
        )
        for pull in found:
            if branch := merged_branch(pull):
                pulls[pull["number"]] = Pull(pull["title"], branch)
        if len(found) < PAGE_SIZE:
            return pulls
        page += 1


def changelog(
    app_changes: list[Change],
    core_changes: list[Change],
    pulls: dict[str, dict[int, Pull]],
    app: str,
) -> list[str]:
    """The lines for `app`, newest first, with `pulls` by repository.

    A Core change stays out when the app's own line already says it, or when it belongs to the
    other app only.
    """
    other = OTHER_APP[app]
    own = {
        pulls[app][change.number].branch for change in app_changes if change.number in pulls[app]
    }
    others = {pull.branch for pull in pulls[other].values() if is_user_facing(pull.title)}

    def belongs(change: Change) -> bool:
        pull = pulls["core"].get(change.number)
        partnered = pull is not None and pull.branch in own | others
        return not partnered and not change.only_in(other)

    changes = [*app_changes, *filter(belongs, core_changes)]
    newest_first = sorted(changes, key=lambda change: change.time, reverse=True)
    # A title that both repositories carry keeps its newest line.
    by_title: dict[str, str] = {}
    for change in newest_first:
        by_title.setdefault(change.title, change.line)
    return list(by_title.values())


def app_here() -> str:
    """The app whose root this runs from."""
    config = Path("config/checks.toml")
    namespace = tomllib.loads(config.read_text())["namespace"] if config.is_file() else ""
    app = namespace.rpartition(".")[2]
    if app not in OTHER_APP:
        raise SystemExit("run this from the root of the Mail or Calendar repository")
    return app


def main() -> None:
    app = app_here()
    app_changes, core_changes = user_facing_changes(Path.cwd()), user_facing_changes(CORE)
    token = os.environ.get("GH_TOKEN") or None
    pulls = {repository: merged_pulls(repository, token) for repository in ("core", *OTHER_APP)}
    lines = changelog(app_changes, core_changes, pulls, app)
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(f"{OUTPUT}: {len(lines)} changes", file=sys.stderr)


if __name__ == "__main__":
    main()
