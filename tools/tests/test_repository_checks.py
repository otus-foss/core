"""The repository-level checks: workflow secrets, shared files, launch colors, and the config."""

import re
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from check_architecture import library_modules
from launch_colors import LAUNCH_COLORS, launch_color_violations, launch_colors_xml
from shared_files import shared_file_violations
from workflow_secrets import shared_env, steps, workflow_secret_violations

META = Path(__file__).resolve().parents[2]

WORKFLOW = """\
jobs:
  check:
    steps:
      - name: Build
        run: ./gradlew checkAll
      - name: Sign
        env:
          KEY: ${{ secrets.KEY }}
        run: apksigner sign app.apk
"""


class WorkflowSecretTests(unittest.TestCase):
    def test_steps_and_shared_env_are_found(self):
        self.assertEqual(
            ["Build", "Sign"], [s.splitlines()[0].split(": ")[1] for s in steps(WORKFLOW)]
        )
        self.assertEqual(
            ["  A: ${{ secrets.B }}"], shared_env("env:\n  A: ${{ secrets.B }}\njobs:\n")
        )

    def test_a_secret_in_a_step_without_gradle_passes(self):
        self.assertEqual([], workflow_secret_violations(WORKFLOW))

    def test_gradle_steps_get_no_repository_secrets(self):
        text = WORKFLOW.replace("apksigner sign app.apk", "./gradlew sign")
        self.assertEqual(
            ["step 'Sign' runs Gradle with a secret"], workflow_secret_violations(text)
        )

    def test_gradle_steps_get_no_indexed_secret_or_job_token(self):
        for value in ("${{ secrets[matrix.key] }}", "${{ github.token }}"):
            text = WORKFLOW.replace("apksigner sign app.apk", "./gradlew sign").replace(
                "${{ secrets.KEY }}", value
            )
            with self.subTest(value=value):
                self.assertEqual(
                    ["step 'Sign' runs Gradle with a secret"], workflow_secret_violations(text)
                )

    def test_only_the_signing_step_gets_the_nightly_key(self):
        text = WORKFLOW.replace("secrets.KEY", "secrets.OTUS_NIGHTLY_KEYSTORE")
        self.assertEqual(
            ["step 'Sign' gets the nightly key; only 'Sign the APK' may"],
            workflow_secret_violations(text),
        )
        self.assertEqual(
            [], workflow_secret_violations(text.replace("name: Sign", "name: Sign the APK"))
        )

    def test_the_signing_workflow_downloads_artifacts_outside_its_checkout(self):
        download = (
            "      - uses: actions/download-artifact@abc\n        with:\n          name: apk\n"
        )
        signing = WORKFLOW.replace("secrets.KEY", "secrets.OTUS_NIGHTLY_KEYSTORE").replace(
            "name: Sign", "name: Sign the APK"
        )
        self.assertEqual(1, len(workflow_secret_violations(signing + download)))
        outside = download + "          path: ${{ runner.temp }}/apk\n"
        self.assertEqual([], workflow_secret_violations(signing + outside))
        self.assertEqual([], workflow_secret_violations(WORKFLOW + download))

    def test_workflow_and_job_env_share_no_secrets(self):
        for text in (
            "env:\n  TOKEN: ${{ secrets.TOKEN }}\n" + WORKFLOW,
            WORKFLOW.replace(
                "    steps:", "    env:\n      TOKEN: ${{ secrets.TOKEN }}\n    steps:"
            ),
            "env:\n  TOKEN: ${{ secrets[inputs.name] }}\n" + WORKFLOW,
        ):
            with self.subTest(text=text):
                self.assertTrue(workflow_secret_violations(text))

    def test_a_shared_env_gives_the_job_token_only_to_workflows_without_gradle(self):
        shared = WORKFLOW.replace(
            "    steps:", "    env:\n      GH_TOKEN: ${{ github.token }}\n    steps:"
        )
        self.assertEqual([], workflow_secret_violations(shared.replace("./gradlew", "make")))
        self.assertEqual(1, len(workflow_secret_violations(shared)))

    def test_metas_own_workflows_pass(self):
        for path in sorted((META / ".github/workflows").glob("*.yml")):
            with self.subTest(workflow=path.name):
                self.assertEqual([], workflow_secret_violations(path.read_text()))


class SharedFileTests(unittest.TestCase):
    def test_copies_must_match_core(self):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            (root / ".editorconfig").write_bytes((META / ".editorconfig").read_bytes())
            (root / "ruff.toml").write_text("line-length = 80\n")
            errors = shared_file_violations(root, META)
        self.assertEqual(1, len(errors), errors)
        self.assertTrue(errors[0].startswith("ruff.toml: "))


def core_workflow_value(workflow, pattern):
    """The part of one of Core's own workflows that `pattern` captures. No test can run them."""
    return re.search(pattern, (META / f".github/workflows/{workflow}.yml").read_text(), re.M)[1]


class CoreWorkflowTests(unittest.TestCase):
    def test_no_label_or_push_shares_a_concurrency_group_with_another(self):
        for name in ("quality", "coverage", "pull-request"):
            group = core_workflow_value(name, r"^  group: (.+)$")
            self.assertIn("github.event.label.name", group, name)
            if name != "pull-request":
                self.assertIn("github.sha", group, name)

    def test_a_job_that_checks_nothing_never_counts_as_a_check(self):
        first_job = r"^jobs:\n  ([\w-]+):"
        gates = core_workflow_value("lander", r"^  GATES: (.+)$").split(",")
        self.assertIn(core_workflow_value("issue-link", first_job), gates)
        called = core_workflow_value("reviewer", first_job)
        self.assertIn(f"{core_workflow_value('review', first_job)} / {called}", gates)


class LaunchColorTests(unittest.TestCase):
    def test_colors_come_from_the_otus_theme_and_default_accent(self):
        xml = launch_colors_xml()
        self.assertIn('<color name="otus_bg_regular">#0E0E10</color>', xml)
        self.assertIn('<color name="otus_text_1">#F4F4F5</color>', xml)
        self.assertIn('<color name="otus_accent_regular">#6CA6F5</color>', xml)

    def test_a_stale_or_missing_file_fails(self):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            self.assertTrue(launch_color_violations(root))
            (root / LAUNCH_COLORS).parent.mkdir(parents=True)
            (root / LAUNCH_COLORS).write_text(launch_colors_xml().replace("#0E0E10", "#000000"))
            self.assertTrue(launch_color_violations(root))
            (root / LAUNCH_COLORS).write_text(launch_colors_xml())
            self.assertEqual([], launch_color_violations(root))


class ConfigTests(unittest.TestCase):
    def test_library_modules_come_from_the_settings_includes(self):
        modules = library_modules(META)
        self.assertIn("jmap-push", modules)
        self.assertNotIn("build-logic", modules)
