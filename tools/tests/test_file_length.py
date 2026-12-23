"""Boundary cases and failure behavior for scoped file-length exceptions."""

import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from file_length import file_length_violations
from library_rules import violations

HEADER = "// otus-file-length: 420 -- Keep this protocol mapping together for review."


def source(lines, header="// Source file"):
    return header + "\n" + "\n" * (lines - 1)


class FileLengthTests(unittest.TestCase):
    def check(self, lines, header="// Source file", suffix=".kt"):
        return file_length_violations(Path("Example" + suffix), source(lines, header))

    def test_limits_and_exceptions(self):
        # (case, lines, first line, suffix, whether the file fails)
        cases = [
            ("kotlin at the limit", 300, None, ".kt", False),
            ("kotlin over the limit", 301, None, ".kt", True),
            ("swift at the limit", 200, None, ".swift", False),
            ("swift over the limit", 201, None, ".swift", True),
            ("kotlin within its exception", 420, HEADER, ".kt", False),
            ("kotlin over its exception", 421, HEADER, ".kt", True),
            ("swift within its exception", 250, HEADER, ".swift", False),
            ("unused exception", 300, HEADER, ".kt", True),
            ("missing reason", 301, "// otus-file-length: 420", ".kt", True),
            ("short reason", 301, "// otus-file-length: 420 -- too long", ".kt", True),
            ("exception not on the first line", 301, "// license\n" + HEADER, ".kt", True),
            ("duplicate directives", 301, HEADER + "\n" + HEADER, ".kt", True),
            ("limit 9999999", 301, HEADER.replace("420", "9999999"), ".kt", True),
        ]
        for case, lines, header, suffix, fails in cases:
            with self.subTest(case):
                self.assertEqual(bool(self.check(lines, header or "// Source file", suffix)), fails)

    def test_unusable_limits_are_rejected_even_in_a_short_file(self):
        malformed = "use '// otus-file-length: <limit> -- <reason of at least 20 characters>'"
        cases = {
            "ignore": malformed,
            "-1": malformed,
            "0": malformed,
            "300": "otus-file-length exception must exceed the default 300",
        }
        for limit, message in cases.items():
            with self.subTest(limit):
                self.assertEqual(self.check(10, HEADER.replace("420", limit)), [message])

    def test_newline_styles_count_equally(self):
        text = source(301).replace("\n", "\r\n")
        self.assertTrue(file_length_violations(Path("Example.kt"), text))

    def test_exception_does_not_disable_architecture_checks(self):
        path = Path("jmap/src/commonMain/kotlin/com/otusfoss/core/jmap/Example.kt")
        header = HEADER + "\npackage com.otusfoss.core.jmap" + "\nimport com.otusfoss.mail.app.App"
        errors = violations(path, source(310, header))
        self.assertTrue(any("cannot depend on Mail" in error for error in errors))
        self.assertFalse(any("file has" in error for error in errors))
