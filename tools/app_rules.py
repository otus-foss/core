"""Source-layout and dependency rules for Mail and Calendar; see each app's docs/architecture.md."""

import re
from pathlib import Path

from file_length import file_length_violations
from motion_specs import motion_violations
from source_code import (
    CATCH_ALL_PACKAGES,
    COMPOSABLE,
    DATA_APIS,
    FEATURE_LAYERS,
    PLATFORM_APIS,
    UI_APIS,
    is_production,
    kotlin_header_violations,
    layer_violations,
    literal_color,
    screen_name_violations,
    service_violations,
    source_code,
    source_package,
    suppression_violations,
    uses,
)
from whole_text import whole_text_violations

SOURCE_FOLDERS = ("shared/src", "androidApp/src", "iosApp")
DRAWABLE = re.compile(r"drawable(?:-[\w-]+)?")
# Material's theme and surfaces skip OtusTheme's tokens; Core's elements wrap what apps need.
MATERIAL_DRAWING = (
    "androidx.compose.material.MaterialTheme",
    "androidx.compose.material.Surface",
    "androidx.compose.material3.",
)


def violations(
    path: Path,
    text: str,
    base: str,
    layers: frozenset[str],
    whole_text: frozenset[str] = frozenset(),
) -> list[str]:
    """Errors for one app file; base is the app namespace and layers its top-level packages.

    The packages in whole_text, named from base on, read whole messages.
    """
    errors = file_length_violations(path, text) + suppression_violations(text)
    if path.suffix != ".kt":
        return errors
    code = source_code(text)
    package, header_errors = kotlin_header_violations(path.parts, code)
    if package is None:
        return [*errors, *header_errors]
    errors += header_errors
    expected = source_package(path.parts)
    if package != expected or not expected.startswith(base + ".") and expected != base:
        errors.append("package must match source path and app namespace")
    if not is_production(path.parts):
        return errors
    errors += motion_violations(code, builds_tweens=False)
    suffix = package.removeprefix(base).strip(".")
    location = suffix.split(".") if suffix else []
    errors += whole_text_violations(code, suffix, whole_text)
    if "shared" in path.parts and "commonMain" in path.parts:
        if not location or location[0] not in layers:
            errors.append(f"common production code belongs in {'/'.join(sorted(layers))}")
        if uses(code, PLATFORM_APIS):
            errors.append("platform-only API in commonMain")
    if location[:1] == ["designsystem"]:
        errors.append("visual elements, components, and tokens belong in core")
    if any(part in CATCH_ALL_PACKAGES for part in location):
        errors.append("use responsibility-specific packages instead of catch-all packages")
    if location[:1] == ["feature"] and (len(location) < 3 or location[2] not in FEATURE_LAYERS):
        errors.append("feature code must live in domain/data/presentation")
    errors += reference_violations(location, suffix, code, base)
    if "domain" in location and uses(code, (*PLATFORM_APIS, *DATA_APIS, *UI_APIS)):
        errors.append("domain contains UI/platform/network/database dependencies")
    if ("domain" in location or "data" in location) and uses(
        code, ("com.otusfoss.core.designsystem.",)
    ):
        errors.append("domain and data cannot depend on the design system")
    if "presentation" in location and uses(code, DATA_APIS):
        errors.append("UI must not access network or database APIs")
    if "elements" in location or "components" in location:
        errors += service_violations(code)
    if "screens" in location:
        errors += screen_name_violations(path.stem)
    if re.search(COMPOSABLE, code):
        allowed = location[:1] == ["app"] or (
            "presentation" in location and any(x in location for x in ("screens", "components"))
        )
        if not allowed:
            errors.append("composables belong in app or presentation screens and components")
    if uses(code, MATERIAL_DRAWING):
        errors.append("draw with core elements, not Material's theme or surfaces")
    if literal_color(code):
        errors.append("literal colors belong in core designsystem/theme")
    return sorted(set(errors))


def reference_violations(location: list[str], suffix: str, code: str, base: str) -> list[str]:
    """Dependency directions between app packages, including fully qualified references."""
    errors = []
    targets = [
        reference.split(".")
        for reference in re.findall(r"\b" + re.escape(base) + r"\.([A-Za-z_][\w.]*)", code)
        if reference != suffix
    ]
    for target in targets:
        if location[:1] == ["core"] and target[0] in {"app", "feature"}:
            errors.append("core cannot depend on app/features")
        if "components" in location and "screens" in target:
            errors.append("components cannot depend on screens")
        if location[:1] not in (["feature"], ["core"]):
            continue
        in_feature = location[:1] == ["feature"]
        if in_feature and target[0] == "app":
            errors.append("features cannot depend on app wiring")
        if in_feature and target[:1] == ["feature"] and target[1:2] != location[1:2]:
            errors.append("features cannot import other features directly")
    # Shared slices of core, such as core/messages, keep the same layers as a feature.
    if location[:1] in (["feature"], ["core"]):
        layer = next((part for part in location if part in FEATURE_LAYERS), None)
        errors += layer_violations(layer, targets)
    return errors


def drawable_violations(root: Path) -> list[str]:
    """Drawable resources in any source set of the shared or Android module belong in core."""
    return [
        f"{path.relative_to(root)}: visual drawable resources belong in core/designsystem"
        for folder in SOURCE_FOLDERS[:2]
        for path in sorted((root / folder).rglob("*"))
        if path.is_file()
        and "build" not in path.relative_to(root).parts
        and DRAWABLE.fullmatch(path.parent.name)
    ]


def app_violations(
    root: Path, namespace: str, layers: frozenset[str], whole_text: frozenset[str] = frozenset()
) -> list[str]:
    """Every error in the app under root, each prefixed with its file."""
    failures = drawable_violations(root)
    for folder in SOURCE_FOLDERS:
        for path in sorted((root / folder).rglob("*")):
            relative = path.relative_to(root)
            if not path.is_file() or "build" in relative.parts:
                continue
            if path.suffix == ".xml" and folder != "iosApp":
                failures += [f"{relative}: {e}" for e in suppression_violations(path.read_text())]
            if path.suffix in {".kt", ".swift"}:
                errors = violations(relative, path.read_text(), namespace, layers, whole_text)
                failures += [f"{relative}: {error}" for error in errors]
    return failures
