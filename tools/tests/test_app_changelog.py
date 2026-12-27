"""Exercise the in-app changelog's pairing and order, on made-up history and without the network."""

import os
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import app_changelog
from app_changelog import Change, Pull

DAY = 86_400
CHRISTMAS_EVE = 1_798_070_400  # 2026-12-24 00:00 UTC
SHARED = "designsystem/src/commonMain/kotlin/shared/Row.kt"
CALENDAR = "designsystem/src/commonMain/kotlin/calendar/month/Month.kt"


def change(title, number=None, *files, days_ago=0):
    return Change(CHRISTMAS_EVE - days_ago * DAY, title, number, files or (SHARED,))


def lines(app_changes, core_changes, app="mail", **pulls):
    known = {"core": {}, "mail": {}, "calendar": {}} | pulls
    return app_changelog.changelog(app_changes, core_changes, known, app)


class ChangelogTests(unittest.TestCase):
    def test_lists_both_repositories_newest_first_under_their_dates(self):
        self.assertEqual(
            [
                "2026-12-24 fix(inbox): keep the bar still",
                "2026-12-23 feat(theme): add Ink",
                "2026-12-22 feat(inbox): add filters",
            ],
            lines(
                [
                    change("fix(inbox): keep the bar still", 2),
                    change("feat(inbox): add filters", 1, days_ago=2),
                ],
                [change("feat(theme): add Ink", 1, days_ago=1)],
            ),
        )

    def test_keeps_only_the_apps_line_of_a_change_that_landed_in_both(self):
        self.assertEqual(
            ["2026-12-24 feat(inbox): show cards"],
            lines(
                [change("feat(inbox): show cards", 7)],
                [change("feat(rows): add cards", 3)],
                mail={7: Pull("feat(inbox): show cards", "feat/cards")},
                core={3: Pull("feat(rows): add cards", "feat/cards")},
            ),
        )

    def test_keeps_cores_later_change_from_a_branch_name_used_again(self):
        self.assertEqual(
            ["2026-12-24 fix(theme): keep saved accents", "2025-12-24 fix(theme): raise contrast"],
            lines(
                [change("fix(theme): raise contrast", 7, days_ago=365)],
                [change("fix(theme): keep saved accents", 3)],
                mail={
                    7: Pull("fix(theme): raise contrast", "fix/theme", CHRISTMAS_EVE - 365 * DAY)
                },
                core={3: Pull("fix(theme): keep saved accents", "fix/theme", CHRISTMAS_EVE)},
            ),
        )

    def test_keeps_cores_line_when_the_partner_is_not_user_facing(self):
        self.assertEqual(
            ["2026-12-24 feat(month): turn the name sideways"],
            lines(
                [],
                [change("feat(month): turn the name sideways", 349, SHARED, CALENDAR)],
                app="calendar",
                calendar={97: Pull("docs(schedule): say how the name turns", "feat/name")},
                core={349: Pull("feat(month): turn the name sideways", "feat/name")},
            ),
        )

    def test_leaves_out_a_change_that_landed_in_the_other_app_only(self):
        pulls = {
            "calendar": {5: Pull("feat(event): add guests", "feat/guests")},
            "core": {3: Pull("feat(people): add a line of people", "feat/guests")},
        }
        core = [change("feat(people): add a line of people", 3)]
        self.assertEqual([], lines([], core, **pulls))

    def test_leaves_out_an_unpaired_change_to_the_other_apps_folder(self):
        test = "designsystem/src/androidHostTest/kotlin/shared/RowTest.kt"
        only = change("fix(rows): draw less", 1, CALENDAR, test, "docs/designsystem.md")
        partly = change("fix(rows): draw rows", 2, CALENDAR, SHARED)
        without_sources = change("fix(rows): find the font", 3, "designsystem/build.gradle.kts")
        kept = ["2026-12-24 fix(rows): draw rows", "2026-12-24 fix(rows): find the font"]
        self.assertEqual(kept, lines([], [only, partly, without_sources]))
        self.assertEqual(3, len(lines([], [only, partly, without_sources], app="calendar")))

    def test_leaves_out_cores_change_with_a_scope_only_the_other_app_shows(self):
        month = change("feat(month): turn the name sideways", 1, SHARED)
        reading = change("fix(read): round the images banner", 2, SHARED)
        self.assertEqual(["2026-12-24 " + reading.title], lines([], [month, reading]))
        self.assertEqual(["2026-12-24 " + month.title], lines([], [month, reading], app="calendar"))

    def test_leaves_out_a_listed_change_of_the_other_app_that_touches_shared_code(self):
        tiles = change("fix(sidebar): fade out long mailbox tile names", 268, SHARED)
        self.assertEqual([], lines([], [tiles], app="calendar"))
        self.assertEqual(["2026-12-24 " + tiles.title], lines([], [tiles]))

    def test_drops_exact_doubles(self):
        title = "feat: add motion tokens"
        self.assertEqual(
            [f"2026-12-24 {title}"], lines([change(title)], [change(title, days_ago=3)])
        )


class PullTests(unittest.TestCase):
    def test_reads_every_page_and_counts_pulls_into_any_branch(self):
        def pull(number, merged=True):
            repo = {"full_name": "otus-foss/mail", "default_branch": "main"}
            return {
                "number": number,
                "title": f"fix: change {number}",
                "merged_at": "2026-12-24T00:00:00Z" if merged else None,
                "head": {"ref": f"fix/{number}", "repo": repo},
                "base": {"ref": "v1-launch", "repo": repo},
            }

        pages = [[pull(number) for number in range(100)], [pull(100), pull(101, merged=False)]]
        with patch.object(app_changelog, "fetch_json", side_effect=pages) as fetch:
            pulls = app_changelog.merged_pulls("mail", "token")
        self.assertEqual(2, fetch.call_count)
        self.assertEqual(set(range(101)), set(pulls))
        self.assertEqual(Pull("fix: change 100", "fix/100", CHRISTMAS_EVE), pulls[100])


class CheckoutTests(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.root = Path(folder.name)
        self.repo = self.root / "repo"
        # Without the variables Git sets for hooks, which would point at the outer repository.
        clean = {key: value for key, value in os.environ.items() if not key.startswith("GIT_")}
        environment = patch.dict(
            os.environ,
            clean
            | {
                f"GIT_{role}_{field}": value
                for role in ("AUTHOR", "COMMITTER")
                for field, value in (
                    ("NAME", "Ada"),
                    ("EMAIL", "ada@example.org"),
                    ("DATE", "2026-12-24T00:30:00+0100"),
                )
            },
            clear=True,
        )
        environment.start()
        self.addCleanup(environment.stop)
        self.git("init", "-q", str(self.repo))

    def git(self, *args):
        subprocess.run(["git", *args], check=True, capture_output=True)

    def commit(self, subject, file):
        (self.repo / file).write_text(subject)
        self.git("-C", str(self.repo), "add", file)
        self.git("-C", str(self.repo), "commit", "-q", "-m", subject, "-m", "- Explain it.")

    def test_reads_the_user_facing_commits_with_their_files(self):
        self.commit("feat(inbox): add filters (#12)", "a.kt")
        self.commit("docs(inbox): describe filters (#13)", "b.md")
        self.commit("fix(ci): find the partner (#14)", "b.yml")
        self.commit("fix: close the sheet", "c.kt")
        found = app_changelog.user_facing_changes(self.repo)
        self.assertEqual(
            [
                ("feat(inbox): add filters", 12, ("a.kt",)),
                ("fix: close the sheet", None, ("c.kt",)),
            ],
            sorted((change.title, change.number, change.files) for change in found),
        )
        # Half past midnight in Berlin is still the day before in UTC, which every date uses.
        self.assertEqual("2026-12-23 fix: close the sheet", found[0].line)

    def test_refuses_a_shallow_clone(self):
        self.commit("feat: add one", "a.kt")
        self.commit("feat: add two", "b.kt")
        shallow = self.root / "shallow"
        self.git("clone", "-q", "--depth", "1", self.repo.as_uri(), str(shallow))
        with self.assertRaisesRegex(SystemExit, "shallow"):
            app_changelog.user_facing_changes(shallow)


if __name__ == "__main__":
    unittest.main()
