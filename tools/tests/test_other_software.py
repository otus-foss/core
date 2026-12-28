"""Exercise the lists of other software with a made-up app and Gradle cache."""

import contextlib
import io
import json
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import other_software

APACHE = "https://www.apache.org/licenses/LICENSE-2.0.txt"
APP_CONFIG = """
[[software]]
name = "banana"
license = "Apache-2.0"
copyright = "Copyright Banana"
artifacts = ["org.fruit:banana*"]

[[software]]
name = "Apple"
license = "Odd License"
text = "LICENSES/odd.txt"
inside = ["org.fruit:banana"]
platform = "ios"

[[software]]
name = "Cherry data"
license = "Apache-2.0"

[[unclear]]
artifacts = ["org.fruit:durian"]
reason = "Its POM and its source disagree."
"""


def pom(licenses="", parent=""):
    space = 'xmlns="http://maven.apache.org/POM/4.0.0"'
    return f"<project {space}>{parent}{licenses}</project>"


def licensed(url):
    return f"<licenses><license><url>{url}</url></license></licenses>"


class OtherSoftwareTest(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.root = Path(folder.name) / "app"
        self.home = Path(folder.name) / "gradle"
        self.write("config/software.toml", APP_CONFIG)
        self.write("LICENSES/odd.txt", "Odd text\n")
        for name in other_software.OWN_LICENSE:
            self.write(name, (other_software.CORE / name).read_text(encoding="utf-8"))
        self.publish("org.fruit:banana:1.0", pom(licensed(APACHE)))

    def write(self, name, text):
        path = self.root / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text, encoding="utf-8")

    def publish(self, artifact, text):
        folder = self.home.joinpath("caches/modules-2/files-2.1", *artifact.split(":"), "0a1b")
        folder.mkdir(parents=True)
        (folder / "module.pom").write_text(text, encoding="utf-8")

    def problems(self, *artifacts, check=False, platform="android"):
        return other_software.problems(self.root, self.home, {platform: set(artifacts)}, check)

    def listed(self, platform="android"):
        path = self.root / other_software.LIST.format(platform=platform)
        return json.loads(path.read_text(encoding="utf-8"))

    def test_the_list_is_sorted_by_name_and_shares_texts(self):
        self.assertEqual([], self.problems("org.fruit:banana:1.0"))
        listed = self.listed()
        rows = {row["name"]: row for row in listed["software"]}
        names = [row["name"] for row in listed["software"]]
        self.assertEqual(sorted(names, key=str.lower), names)
        self.assertEqual("Copyright Banana", rows["banana"]["copyright"])
        self.assertEqual("Apache License 2.0", rows["banana"]["license"])
        self.assertEqual(rows["banana"]["text"], rows["Cherry data"]["text"])
        self.assertNotIn("Apple", rows)
        self.assertEqual(len(set(listed["texts"])), len(listed["texts"]))

    def test_an_entry_for_one_platform_stays_off_the_other(self):
        self.assertEqual([], self.problems("org.fruit:banana:1.0", platform="ios"))
        listed = self.listed("ios")
        apple = next(row for row in listed["software"] if row["name"] == "Apple")
        self.assertEqual("Odd text\n", listed["texts"][apple["text"]])

    def test_software_the_build_does_not_contain_is_left_out(self):
        self.assertEqual([], self.problems())
        self.assertNotIn("banana", [row["name"] for row in self.listed()["software"]])

    def test_an_artifact_without_an_entry_fails(self):
        [problem] = self.problems("org.fruit:elderberry:1.0", check=True)
        self.assertIn("org.fruit:elderberry: no entry", problem)

    def test_an_artifact_with_an_unclear_license_is_left_out(self):
        self.assertEqual([], self.problems("org.fruit:durian:1.0"))
        self.assertNotIn("durian", json.dumps(self.listed()["software"]))

    def test_a_pom_with_another_license_fails(self):
        self.publish("org.fruit:banana-split:2.0", pom(licensed("https://example.org/mine")))
        [problem] = self.problems("org.fruit:banana-split:2.0")
        self.assertIn("its POM names ['https://example.org/mine'], not Apache-2.0", problem)

    def test_an_artifact_without_a_pom_is_noted(self):
        with contextlib.redirect_stderr(io.StringIO()) as notes:
            self.assertEqual([], self.problems("org.fruit:banana-bread:1.0"))
        self.assertIn("org.fruit:banana-bread:1.0: Gradle holds no POM", notes.getvalue())

    def test_a_pom_takes_the_license_of_its_parent(self):
        fields = "<groupId>org.fruit</groupId><artifactId>tree</artifactId><version>3</version>"
        self.publish("org.fruit:banana-leaf:2.0", pom(parent=f"<parent>{fields}</parent>"))
        self.publish("org.fruit:tree:3", pom(licensed(APACHE)))
        self.assertEqual([], self.problems("org.fruit:banana-leaf:2.0"))

    def test_the_check_finds_a_list_that_fell_behind(self):
        self.assertEqual([], self.problems("org.fruit:banana:1.0"))
        self.assertEqual([], self.problems("org.fruit:banana:1.0", check=True))
        [problem] = self.problems(check=True)
        self.assertIn("other_software.json: out of date", problem)

    def test_a_license_of_the_app_that_differs_from_cores_fails(self):
        self.write("LICENSE", "Another license\n")
        [problem] = self.problems("org.fruit:banana:1.0")
        self.assertIn("LICENSE: differs from Core's", problem)

    def test_an_app_needs_no_entries_of_its_own(self):
        (self.root / "config/software.toml").unlink()
        self.assertEqual([], self.problems())


if __name__ == "__main__":
    unittest.main()
