"""Sidebar owl color variations convert cleanly into clipped body drawables."""

import re
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from brand_drawables import (
    ACCENTS,
    ROOT,
    art,
    check_custom_variant_name,
    convert_sidebar_owl_svg,
)


class AccentIconTests(unittest.TestCase):
    def test_the_icons_use_the_colors_of_the_accent_presets(self) -> None:
        source = ROOT / "src/commonMain/kotlin/com/otusfoss/core/designsystem/theme/colors"
        presets = {
            re.sub(r"(?<!^)(?=[A-Z])", "_", name).lower(): f"#{color}"
            for name, color in re.findall(
                r"^    (\w+)\(Color\(0xFF(\w{6})\)\)",
                (source / "AccentPreset.kt").read_text(),
                re.MULTILINE,
            )
        }
        self.assertEqual(presets, ACCENTS)


class SidebarOwlSvgTests(unittest.TestCase):
    def setUp(self) -> None:
        idle = art("otus-sidebar-owl-idle.svg")
        self.body_d = idle[0]["d"]
        self.feature_paths = {p["d"] for p in idle[1:]}

    def test_recolored_idle_svg_strips_eyes_happy_arcs_and_beak(self) -> None:
        idle_svg = (
            Path(__file__).resolve().parents[2] / "designsystem/brand/otus-sidebar-owl-idle.svg"
        ).read_text()
        recolored = idle_svg.replace('fill="#EBECED"', 'fill="#FF55AA"', 1)
        result = convert_sidebar_owl_svg(recolored, self.body_d, self.feature_paths)
        self.assertIn(f'<clip-path android:pathData="{self.body_d}" />', result)
        self.assertIn('android:fillColor="#FF55AA"', result)
        self.assertNotIn('android:fillColor="#151515"', result)
        self.assertNotIn("android:strokeColor", result)

    def test_standalone_flag_svg_is_fitted_and_clipped_to_body(self) -> None:
        flag_svg = (
            '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 300 200">'
            '<rect width="300" height="100" fill="#FF218C" />'
            '<rect y="100" width="300" height="100" fill="#21B1FF" />'
            "</svg>"
        )
        result = convert_sidebar_owl_svg(flag_svg, self.body_d, self.feature_paths)
        self.assertIn(f'<clip-path android:pathData="{self.body_d}" />', result)
        self.assertIn('android:fillColor="#FF218C"', result)
        self.assertIn('android:fillColor="#21B1FF"', result)
        self.assertIn("android:scaleX=", result)

    def test_linear_gradient_uses_shape_own_bounds(self) -> None:
        grad_svg = (
            '<svg xmlns="http://www.w3.org/2000/svg" viewBox="4 26 120 132">'
            "<defs>"
            '<linearGradient id="sunset" x1="0%" y1="0%" x2="0%" y2="100%">'
            '<stop offset="0%" stop-color="#FF6B6B" />'
            '<stop offset="100%" stop-color="#4D6F92" />'
            "</linearGradient>"
            "</defs>"
            '<rect x="20" y="40" width="40" height="50" fill="url(#sunset)" />'
            "</svg>"
        )
        result = convert_sidebar_owl_svg(grad_svg, self.body_d, self.feature_paths)
        self.assertIn('xmlns:aapt="http://schemas.android.com/aapt"', result)
        self.assertIn('android:startX="20.000"', result)
        self.assertIn('android:startY="40.000"', result)
        self.assertIn('android:endY="90.000"', result)

    def test_stroke_without_width_defaults_to_one_and_preserves_shape_transform(self) -> None:
        svg = (
            '<svg xmlns="http://www.w3.org/2000/svg" viewBox="4 26 120 132">'
            '<rect x="20" y="40" width="60" height="40" style="fill:none;stroke:#f00"'
            ' transform="rotate(45 50 60)" />'
            "</svg>"
        )
        result = convert_sidebar_owl_svg(svg, self.body_d, self.feature_paths)
        self.assertIn('android:strokeColor="#ff0000"', result)
        self.assertIn('android:strokeWidth="1"', result)
        self.assertIn('android:rotation="45"', result)
        self.assertIn('android:pivotX="50"', result)

    def test_rgb_colors_and_element_opacity_convert_to_hex(self) -> None:
        svg = (
            '<svg xmlns="http://www.w3.org/2000/svg" viewBox="4 26 120 132">'
            '<rect x="10" y="30" width="100" height="100" fill="rgb(255, 0, 128)" opacity="0.5" />'
            "</svg>"
        )
        result = convert_sidebar_owl_svg(svg, self.body_d, self.feature_paths)
        self.assertIn('android:fillColor="#80FF0080"', result)

    def test_unsupported_svg_features_fail_loudly(self) -> None:
        cases = [
            '<rect width="10" height="10" fill="red" />',
            '<rect width="10" height="10" fill="#ff0000" transform="matrix(1 0 0 1 0 0)" />',
            '<rect width="10" height="10" fill="#ff0000" clip-path="url(#c)" />',
            '<rect width="10" height="10" fill="none" stroke="url(#g)" />',
            (
                '<defs><linearGradient id="g" gradientTransform="rotate(45)">'
                '<stop offset="0" stop-color="#fff" /></linearGradient></defs>'
                '<rect width="10" height="10" fill="url(#g)" />'
            ),
        ]
        for body in cases:
            svg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="4 26 120 132">{body}</svg>'
            with self.assertRaises(ValueError):
                convert_sidebar_owl_svg(svg, self.body_d, self.feature_paths, "bad.svg")

    def test_variant_name_collisions_are_rejected(self) -> None:
        with tempfile.TemporaryDirectory() as folder:
            compose_dir = Path(folder)
            (compose_dir / "brand_owl_body_foil.png").write_bytes(b"")
            for name in ("rainbow", "chrome", "foil"):
                with self.assertRaises(ValueError):
                    check_custom_variant_name(name, compose_dir, f"otus-sidebar-owl-{name}.svg")


if __name__ == "__main__":
    unittest.main()
