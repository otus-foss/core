"""Code that reads whole messages walks their matches with one matcher; see docs/text.md."""

import re

from source_code import reference_code

# `findAll`, and `replace` with a lambda, as in `TAG.replace(html) { ... }`.
WALK_PER_MATCH = r"\.\s*(?:findAll\s*\(|replace\s*\([^()]*\)\s*\{)"


def whole_text_violations(code: str, package: str, packages: frozenset[str]) -> list[str]:
    """Walks that copy the text for each match on Android, where [packages] read whole messages."""
    if package in packages and re.search(WALK_PER_MATCH, reference_code(code)):
        return [
            "read whole messages with findAllWithOneMatcher or replaceWithOneMatcher: on Android "
            "findAll, and replace with a lambda, copy the whole text for each match"
        ]
    return []
