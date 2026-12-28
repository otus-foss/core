"""Convert the brand SVGs in designsystem/brand into the design system's vector drawables.

Run it after changing a brand SVG, adding a flag or an ``otus-sidebar-owl-<name>.svg`` color
variation, or editing an AccentPreset color: ``python3 tools/brand_drawables.py``.
"""

from __future__ import annotations

import re
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "designsystem"
BRAND = ROOT / "brand"
COMPOSE = ROOT / "src/commonMain/composeResources/drawable"
ANDROID = ROOT / "src/androidMain/res"

# Must match AccentPreset in theme/colors/AccentPreset.kt.
# A host test checks every preset has an icon.
ACCENTS = {
    "otus_blue": "#4D6F92",
    "sky": "#1D9BF0",
    "blue": "#2383E2",
    "violet": "#7C5CC4",
    "pink": "#C05A8F",
    "orange": "#C8613A",
    "green": "#3F8F6B",
}
# Pride flags shared by the launcher icons, MailAppIcon previews, and SidebarOwl bodies.
PRIDE_FLAGS = {
    "rainbow": ["#E40303", "#FF8C00", "#FFED00", "#008026", "#24408E", "#732982"],
    "trans": ["#5BCEFA", "#F5A9B8", "#FFFFFF", "#F5A9B8", "#5BCEFA"],
    "bi": ["#D60270", "#D60270", "#9B4F96", "#0038A8", "#0038A8"],
    "lesbian": ["#D52D00", "#EF7627", "#FF9A56", "#FFFFFF", "#D162A4", "#B55690", "#A30262"],
}
RESERVED_OWL_VARIANTS = frozenset({"chrome", *PRIDE_FLAGS})
MONOCHROME = "#EBECED"
ICON_BACKGROUND = "#151515"
WHITE = "#FFFFFFFF"

# Visual bounds of the sidebar owl body path in brand/otus-sidebar-owl-idle.svg.
OWL_VIEWBOX = (4.0, 26.0, 120.0, 132.0)
OWL_BODY_BOUNDS = (11.82, 36.22, 115.41, 137.76)
# Visual vertical span of the owl + envelope in brand/otus-mail-icon.svg.
ICON_STRIPE_TOP = 8.2
ICON_STRIPE_BOTTOM = 121.1
ICON_WIDTH = 126.075

PATH = re.compile(r"<path ([^>]*?)/?>")
ATTR = re.compile(r'([\w-]+)="([^"]*)"')
URL_REF = re.compile(r"url\(#([^)]+)\)")
HEX_COLOR = re.compile(r"^#(?:[0-9a-fA-F]{3}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")
RGB_COLOR = re.compile(r"^rgb\(\s*(\d{1,3})\s*,\s*(\d{1,3})\s*,\s*(\d{1,3})\s*\)$")
TRANSFORM_RE = re.compile(r"(\w+)\(([^)]*)\)")
NUM_RE = re.compile(r"-?\d+(?:\.\d+)?")
STROKE_STYLE_KEYS = ("stroke", "stroke-width", "stroke-linecap", "stroke-linejoin")


def _local(tag: str) -> str:
    return tag.rsplit("}", 1)[-1]


def art(name: str) -> list[dict[str, str]]:
    """The painted paths of a brand SVG; mask and clip shapes are white boxes."""
    svg = (BRAND / name).read_text()
    found = [dict(ATTR.findall(m.group(1))) for m in PATH.finditer(svg)]
    return [p for p in found if p.get("fill") != "white"]


def vector_path(p: dict[str, str], indent: str) -> str:
    attrs = [f'android:pathData="{p["d"]}"']
    if p.get("fill", "none") != "none":
        attrs.append(f'android:fillColor="{p["fill"]}"')
    if "fill-rule" in p:
        attrs.append('android:fillType="evenOdd"')
    if p.get("stroke", "none") != "none":
        attrs += [
            f'android:strokeColor="{p["stroke"]}"',
            f'android:strokeWidth="{p.get("stroke-width", "1")}"',
        ]
    if "stroke-linecap" in p:
        attrs.append(f'android:strokeLineCap="{p["stroke-linecap"]}"')
    if "stroke-linejoin" in p:
        attrs.append(f'android:strokeLineJoin="{p["stroke-linejoin"]}"')
    inner = f"\n{indent}    ".join(attrs)
    return f"{indent}<path\n{indent}    {inner} />"


def vector_paths(paths: list[dict[str, str]], indent: str = "  ") -> list[str]:
    return [vector_path(p, indent) for p in paths]


def vector(
    size: float,
    body: list[str],
    dp: float | None = None,
    height: float | None = None,
    aapt: bool = False,
) -> str:
    dp_w = dp or size
    vh = height or size
    dp_h = dp if height is None and dp is not None else vh
    aapt_ns = '\n    xmlns:aapt="http://schemas.android.com/aapt"' if aapt else ""
    return (
        f'<vector xmlns:android="http://schemas.android.com/apk/res/android"{aapt_ns}\n'
        f'    android:width="{dp_w:g}dp"\n    android:height="{dp_h:g}dp"\n'
        f'    android:viewportWidth="{size:g}"\n    android:viewportHeight="{vh:g}">\n'
        + "\n".join(body)
        + "\n</vector>\n"
    )


def group(attrs: dict[str, str], body: list[str], indent: str = "  ") -> list[str]:
    if attrs:
        opening = "".join(f'\n{indent}    android:{key}="{value}"' for key, value in attrs.items())
        return [f"{indent}<group{opening}>", *body, f"{indent}</group>"]
    return [f"{indent}<group>", *body, f"{indent}</group>"]


def write(path: Path, text: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text)


def recolor(paths: list[dict[str, str]], light: str, dark: str) -> list[dict[str, str]]:
    """Paints the art's light parts [light] and its dark parts [dark]."""
    swap = {MONOCHROME: light, ICON_BACKGROUND: dark}
    return [
        {
            key: swap.get(value, value) if key in ("fill", "stroke") else value
            for key, value in p.items()
        }
        for p in paths
    ]


def stripe_paths(
    colors: list[str],
    x_min: float,
    x_max: float,
    y_top: float,
    y_bottom: float,
    y_fill_bottom: float | None = None,
) -> list[dict[str, str]]:
    """Horizontal flag stripes, overlapping downward so no sub-pixel seam appears between bands."""
    step = (y_bottom - y_top) / len(colors)
    bottom = y_fill_bottom if y_fill_bottom is not None else y_bottom
    return [
        {"d": f"M{x_min:g} {y_top + i * step:.3f}H{x_max:g}V{bottom:g}H{x_min:g}Z", "fill": color}
        for i, color in enumerate(colors)
    ]


def logo_and_owl() -> None:
    logo = art("otus-logo.svg")
    clip = [f'    <clip-path android:pathData="{logo[0]["d"]}" />']
    body = ["  <group>", *clip, *vector_paths(logo, "    "), "  </group>"]
    write(COMPOSE / "brand_otus_logo.xml", vector(128, body))
    owl = art("otus-owl.svg")
    write(COMPOSE / "brand_owl.xml", vector(128, vector_paths(owl)))
    # A one-color owl for symbol slots: the body with the eyes and beak cut out, cropped to the owl.
    cutout = {
        "d": " ".join(p["d"] for p in (owl[0], owl[1], owl[2], owl[5])),
        "fill": WHITE,
        "fill-rule": "evenodd",
    }
    write(
        COMPOSE / "symbol_owl.xml",
        vector(
            104,
            group({"translateX": "-12", "translateY": "-19"}, vector_paths([cutout], "    ")),
            24,
        ),
    )


def launch_layers() -> None:
    """One color per layer, so the app tints each from the theme."""
    body, eye1, shine1, eye2, shine2, beak, envelope, flap = art("otus-mail-launch-once.svg")
    layers = {
        "brand_mail_owl": [body],
        "brand_mail_beak": [beak],
        "brand_mail_eye_left": [eye1],
        "brand_mail_eye_left_shine": [shine1],
        "brand_mail_eye_right": [eye2],
        "brand_mail_eye_right_shine": [shine2],
        "brand_mail_envelope": [{"d": envelope["d"], "fill": WHITE}],
        "brand_mail_envelope_lines": [
            {"d": envelope["d"], "stroke": WHITE, "stroke-width": envelope["stroke-width"]},
            {**flap, "stroke": WHITE},
        ],
    }
    for name, parts in layers.items():
        white = [{**p, "fill": WHITE} if p.get("fill", "none") != "none" else p for p in parts]
        write(COMPOSE / f"{name}.xml", vector(128, vector_paths(white)))


def _striped_icon_parts(
    icon: list[dict[str, str]],
    colors: list[str],
    indent: str,
) -> list[str]:
    """The owl body and envelope clipped over horizontal flag stripes, with dark details on top."""
    stripes = stripe_paths(colors, 0, ICON_WIDTH, ICON_STRIPE_TOP, ICON_STRIPE_BOTTOM)
    owl_body, eye1, eye2, glint1, glint2, beak, envelope, flap = icon[1:]
    envelope_stroke = {
        "d": envelope["d"],
        "stroke": envelope["stroke"],
        "stroke-width": envelope["stroke-width"],
    }
    inner = indent + "  "
    owl_group = group(
        {},
        [f'{inner}<clip-path android:pathData="{owl_body["d"]}" />', *vector_paths(stripes, inner)],
        indent,
    )
    env_group = group(
        {},
        [f'{inner}<clip-path android:pathData="{envelope["d"]}" />', *vector_paths(stripes, inner)],
        indent,
    )
    details = vector_paths([eye1, eye2, glint1, glint2, beak, envelope_stroke, flap], indent)
    return [*owl_group, *env_group, *details]


def _write_adaptive_icon(icon_name: str) -> None:
    write(
        ANDROID / f"mipmap-anydpi-v26/{icon_name}.xml",
        '<?xml version="1.0" encoding="utf-8" ?>\n'
        '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
        '  <background android:drawable="@color/otus_brand_background" />\n'
        f'  <foreground android:drawable="@drawable/{icon_name}_foreground" />\n'
        "</adaptive-icon>\n",
    )


def icon_place(center_x: float, center_y: float) -> dict[str, str]:
    """Fits an app icon's art in the 66 dp safe circle, centered on the art's given middle."""
    scale = 0.535
    return {
        "scaleX": f"{scale}",
        "scaleY": f"{scale}",
        "translateX": f"{54 - center_x * scale:.3f}",
        "translateY": f"{54 - center_y * scale:.3f}",
    }


def calendar_icon() -> None:
    """Use the same owl and calendar page on the tile, launcher and reminders."""
    background, *icon = art("otus-calendar-icon.svg")
    place = icon_place(63.96, 65.46)
    foreground = vector(108, group(place, vector_paths(icon, "    ")))
    write(COMPOSE / "brand_calendar_icon.xml", foreground)
    write(ANDROID / "drawable/otus_calendar_icon_foreground.xml", foreground)
    full = group(
        {"translateX": "-0.96", "translateY": "-0.96"}, vector_paths([background, *icon], "    ")
    )
    write(ANDROID / "mipmap-anydpi/otus_calendar_icon.xml", vector(126.075, full, 108))
    _write_adaptive_icon("otus_calendar_icon")
    _calendar_status(icon)


def _calendar_status(icon: list[dict[str, str]]) -> None:
    # Android tints the alpha mask. Cut the dark features out of each light shape.
    head, left, right, glint_l, glint_r, beak, page, *details = icon

    def mask(*parts: dict[str, str]) -> str:
        return vector_path(
            {"d": " ".join(p["d"] for p in parts), "fill": "#FFFFFF", "fill-rule": "evenodd"},
            "    ",
        )

    # The launcher paints a centered stroke over the owl and the page. Use its
    # outer edge to clip the owl and its inner edge for the visible paper.
    bounds = _path_bbox(page["d"])
    if bounds is None:
        raise ValueError("Expected an absolute rounded rectangle for the calendar page")
    x, y, right_edge, bottom = bounds
    radius = float(page["d"].split("H", 1)[1].split("C", 1)[0]) - x

    def outline(offset: float) -> str:
        r = radius + offset
        arc = f"A{r:g},{r:g} 0 0 0 "
        return (
            f"M{x + radius:g},{y - offset:g}"
            f"{arc}{x - offset:g},{y + radius:g}V{bottom - radius:g}"
            f"{arc}{x + radius:g},{bottom + offset:g}H{right_edge - radius:g}"
            f"{arc}{right_edge + offset:g},{bottom - radius:g}V{y + radius:g}"
            f"{arc}{right_edge - radius:g},{y - offset:g}Z"
        )

    half = float(page["stroke-width"]) / 2
    outer, inner = outline(half), outline(-half)
    owl = group(
        {},
        [
            f'    <clip-path android:pathData="M0,0H128V128H0Z {outer}" />',
            mask(head, left, right, glint_l, glint_r, beak),
        ],
    )
    sheet = group(
        {},
        [
            f'    <clip-path android:pathData="{inner}" />',
            mask({"d": inner}, *details),
        ],
    )
    write(ANDROID / "drawable/otus_calendar_status_icon.xml", vector(128, owl + sheet, 24))


def launcher_icons() -> None:
    """Mail's launcher icons and Compose previews in Monochrome, each accent, and each flag."""
    icon = art("otus-mail-icon.svg")
    place = icon_place(63, 64.5)
    for name, color in {"monochrome": MONOCHROME, **ACCENTS}.items():
        icon_name = f"otus_mail_icon_{name}"
        painted = recolor(icon, color, ICON_BACKGROUND)
        fg = vector(108, group(place, vector_paths(painted[1:], "    ")))
        write(
            ANDROID / f"mipmap-anydpi/{icon_name}.xml",
            vector(126.075, vector_paths(painted), 108),
        )
        write(ANDROID / f"drawable/{icon_name}_foreground.xml", fg)
        write(COMPOSE / f"brand_mail_icon_{name}.xml", fg)
        _write_adaptive_icon(icon_name)

    for name, colors in PRIDE_FLAGS.items():
        icon_name = f"otus_mail_icon_{name}"
        full = [vector_path(icon[0], "  "), *_striped_icon_parts(icon, colors, "  ")]
        fg = vector(108, group(place, _striped_icon_parts(icon, colors, "    ")))
        write(ANDROID / f"mipmap-anydpi/{icon_name}.xml", vector(126.075, full, 108))
        write(ANDROID / f"drawable/{icon_name}_foreground.xml", fg)
        write(COMPOSE / f"brand_mail_icon_{name}.xml", fg)
        _write_adaptive_icon(icon_name)


def _owl_vector(body_lines: list[str], aapt: bool = False) -> str:
    vx, vy, vw, vh = OWL_VIEWBOX
    wrapped = [
        "  <!-- The art's view box starts at 4, 26, as in brand/otus-sidebar-owl-idle.svg. -->",
        f'  <group android:translateX="{-vx:g}" android:translateY="{-vy:g}">',
        *body_lines,
        "  </group>",
    ]
    return vector(vw, wrapped, height=vh, aapt=aapt)


def _sidebar_owl_body_clip(body_d: str, inner_lines: list[str], aapt: bool = False) -> str:
    clipped = [
        "    <group>",
        f'      <clip-path android:pathData="{body_d}" />',
        *inner_lines,
        "    </group>",
    ]
    return _owl_vector(clipped, aapt=aapt)


def _shape_to_path(
    elem: ET.Element,
) -> tuple[dict[str, str], tuple[float, float, float, float] | None] | None:
    """Converts basic SVG shapes to a path attribute dict and optional exact bounding box."""
    tag = _local(elem.tag)
    attrs = {k.rsplit("}", 1)[-1]: v for k, v in elem.attrib.items()}
    if tag == "path" and "d" in attrs:
        return attrs, _path_bbox(attrs["d"])
    if tag == "rect":
        x = float(attrs.get("x", "0"))
        y = float(attrs.get("y", "0"))
        w = float(attrs.get("width", "0"))
        h = float(attrs.get("height", "0"))
        if w <= 0 or h <= 0:
            return None
        return {**attrs, "d": f"M{x:g} {y:g}H{x + w:g}V{y + h:g}H{x:g}Z"}, (x, y, x + w, y + h)
    if tag in ("polygon", "polyline") and "points" in attrs:
        coords = [float(v) for v in NUM_RE.findall(attrs["points"])]
        if len(coords) < 4:
            return None
        xs, ys = coords[0::2], coords[1::2]
        pairs = [f"{coords[i]:g} {coords[i + 1]:g}" for i in range(0, len(coords) - 1, 2)]
        close = "Z" if tag == "polygon" else ""
        return {**attrs, "d": f"M{pairs[0]}L" + "L".join(pairs[1:]) + close}, (
            min(xs),
            min(ys),
            max(xs),
            max(ys),
        )
    if tag in ("circle", "ellipse"):
        cx = float(attrs.get("cx", "0"))
        cy = float(attrs.get("cy", "0"))
        rx = float(attrs.get("rx", attrs.get("r", "0")))
        ry = float(attrs.get("ry", attrs.get("r", "0")))
        if rx <= 0 or ry <= 0:
            return None
        d = (
            f"M{cx - rx:g} {cy:g}"
            f"A{rx:g} {ry:g} 0 1 0 {cx + rx:g} {cy:g}"
            f"A{rx:g} {ry:g} 0 1 0 {cx - rx:g} {cy:g}Z"
        )
        return {**attrs, "d": d}, (cx - rx, cy - ry, cx + rx, cy + ry)
    return None


def _path_bbox(d: str) -> tuple[float, float, float, float] | None:
    """Bounds for paths using absolute M/L/C/Q/S/T commands; returns None for relative/arc paths."""
    if re.search(r"[a-zA]", d):
        return None
    tokens = re.findall(r"[A-Z]|-?\d+(?:\.\d+)?", d)
    xs: list[float] = []
    ys: list[float] = []
    i = 0
    cmd = ""
    while i < len(tokens):
        if tokens[i].isalpha():
            cmd = tokens[i]
            i += 1
            continue
        if cmd == "H":
            xs.append(float(tokens[i]))
            i += 1
        elif cmd == "V":
            ys.append(float(tokens[i]))
            i += 1
        elif i + 1 < len(tokens):
            xs.append(float(tokens[i]))
            ys.append(float(tokens[i + 1]))
            i += 2
        else:
            break
    if not xs or not ys:
        return None
    return (min(xs), min(ys), max(xs), max(ys))


def _parse_style(elem: ET.Element) -> dict[str, str]:
    style = elem.attrib.get("style", "")
    result: dict[str, str] = {}
    for entry in style.split(";"):
        if ":" in entry:
            key, value = entry.split(":", 1)
            result[key.strip()] = value.strip()
    return result


def _parse_percent(raw: str, low: float, high: float, default: float) -> float:
    text = raw.strip()
    if not text:
        return default
    if text.endswith("%"):
        return low + (high - low) * (float(text[:-1]) / 100.0)
    return float(text)


def _normalize_color(color: str, opacity: float, source: str) -> str:
    value = color.strip()
    if value == "none":
        return "none"
    rgb_match = RGB_COLOR.match(value)
    if rgb_match:
        r, g, b = (int(c) for c in rgb_match.groups())
        if max(r, g, b) > 255:
            raise ValueError(f"{source}: RGB channel out of range in {color!r}")
        value = f"#{r:02X}{g:02X}{b:02X}"
    elif HEX_COLOR.match(value):
        if len(value) == 4:
            value = "#" + "".join(c * 2 for c in value[1:])
    else:
        raise ValueError(f"{source}: unsupported color {color!r}; use hex (#RRGGBB) or rgb()")
    alpha = round(max(0.0, min(1.0, opacity)) * 255)
    if alpha < 255 and len(value) == 7:
        return f"#{alpha:02X}{value[1:]}"
    return value


def _collect_gradients(root: ET.Element, source: str) -> dict[str, dict[str, object]]:
    raw: dict[str, ET.Element] = {}
    for elem in root.iter():
        tag = _local(elem.tag)
        if tag in ("linearGradient", "radialGradient") and "id" in elem.attrib:
            raw[elem.attrib["id"]] = elem
    gradients: dict[str, dict[str, object]] = {}
    for gid, elem in raw.items():
        attrs = dict(elem.attrib)
        if "gradientTransform" in attrs:
            raise ValueError(f"{source}: gradientTransform on gradient #{gid} is not supported")
        href = attrs.get("href") or attrs.get("{http://www.w3.org/1999/xlink}href", "")
        stops_elem = elem
        if href.startswith("#") and href[1:] in raw:
            base = raw[href[1:]]
            if "gradientTransform" in base.attrib:
                raise ValueError(f"{source}: gradientTransform on gradient #{gid} is not supported")
            attrs = {**base.attrib, **attrs}
            if not any(_local(c.tag) == "stop" for c in elem):
                stops_elem = base
        stops: list[tuple[float, str]] = []
        for child in stops_elem:
            if _local(child.tag) != "stop":
                continue
            style = _parse_style(child)
            offset_raw = child.attrib.get("offset", "0").strip()
            offset = (
                float(offset_raw[:-1]) / 100.0 if offset_raw.endswith("%") else float(offset_raw)
            )
            color = child.attrib.get("stop-color") or style.get("stop-color", "#000000")
            stop_opacity = float(child.attrib.get("stop-opacity") or style.get("stop-opacity", "1"))
            stops.append(
                (max(0.0, min(1.0, offset)), _normalize_color(color, stop_opacity, source))
            )
        gradients[gid] = {"kind": _local(elem.tag), "attrs": attrs, "stops": stops}
    return gradients


def _gradient_xml(
    grad: dict[str, object],
    indent: str,
    bbox: tuple[float, float, float, float],
) -> list[str]:
    bx0, by0, bx1, by1 = bbox
    attrs: dict[str, str] = grad["attrs"]  # type: ignore[assignment]
    stops: list[tuple[float, str]] = grad["stops"]  # type: ignore[assignment]
    use_bbox = attrs.get("gradientUnits", "objectBoundingBox") != "userSpaceOnUse"

    def coord(key: str, low: float, high: float, default: float) -> float:
        raw = attrs.get(key, "")
        return _parse_percent(raw, low, high, default) if use_bbox else float(raw or default)

    if grad["kind"] == "linearGradient":
        x1 = coord("x1", bx0, bx1, bx0)
        y1 = coord("y1", by0, by1, by0)
        x2 = coord("x2", bx0, bx1, bx1)
        y2 = coord("y2", by0, by1, by0)
        grad_attrs = [
            'android:type="linear"',
            f'android:startX="{x1:.3f}"',
            f'android:startY="{y1:.3f}"',
            f'android:endX="{x2:.3f}"',
            f'android:endY="{y2:.3f}"',
        ]
    else:
        cx = coord("cx", bx0, bx1, (bx0 + bx1) / 2)
        cy = coord("cy", by0, by1, (by0 + by1) / 2)
        span = max(bx1 - bx0, by1 - by0)
        r = coord("r", 0.0, span, span / 2)
        grad_attrs = [
            'android:type="radial"',
            f'android:centerX="{cx:.3f}"',
            f'android:centerY="{cy:.3f}"',
            f'android:gradientRadius="{r:.3f}"',
        ]
    inner = indent + "  "
    lines = [f'{indent}<aapt:attr name="android:fillColor">']
    lines.append(f"{inner}<gradient " + " ".join(grad_attrs) + ">")
    for offset, color in stops:
        lines.append(f'{inner}  <item android:offset="{offset:g}" android:color="{color}" />')
    lines.append(f"{inner}</gradient>")
    lines.append(f"{indent}</aapt:attr>")
    return lines


def _parse_svg_transform(raw: str, source: str) -> dict[str, str]:
    text = raw.strip()
    if not text:
        return {}
    attrs: dict[str, str] = {}
    for name, args_text in TRANSFORM_RE.findall(text):
        vals = [float(v) for v in NUM_RE.findall(args_text)]
        if name == "translate" and vals:
            attrs["translateX"] = f"{vals[0]:g}"
            if len(vals) > 1:
                attrs["translateY"] = f"{vals[1]:g}"
        elif name == "scale" and vals:
            attrs["scaleX"] = f"{vals[0]:g}"
            attrs["scaleY"] = f"{vals[1] if len(vals) > 1 else vals[0]:g}"
        elif name == "rotate" and vals:
            attrs["rotation"] = f"{vals[0]:g}"
            if len(vals) >= 3:
                attrs["pivotX"] = f"{vals[1]:g}"
                attrs["pivotY"] = f"{vals[2]:g}"
        else:
            raise ValueError(f"{source}: unsupported transform {name!r} in {raw!r}")
    if not attrs:
        raise ValueError(f"{source}: could not parse transform {raw!r}")
    return attrs


def convert_sidebar_owl_svg(
    svg_text: str,
    body_d: str,
    feature_paths: set[str],
    source: str = "owl.svg",
) -> str:
    """Extracts body coloring from a custom owl or pattern SVG and clips it to the owl body.

    Eyes, glints, happy arcs, and the beak are stripped automatically so ``SidebarOwl`` animates
    them on top of the generated body drawable. Raises ``ValueError`` on unsupported SVG features
    rather than writing broken Android vector XML.
    """
    root = ET.fromstring(svg_text)
    gradients = _collect_gradients(root, source)
    uses_aapt = False

    vb_raw = root.attrib.get("viewBox", "")
    vb_nums = [float(v) for v in NUM_RE.findall(vb_raw)]
    is_sidebar_space = len(vb_nums) == 4 and tuple(vb_nums) == OWL_VIEWBOX
    fallback_bbox = (
        OWL_BODY_BOUNDS
        if is_sidebar_space or len(vb_nums) != 4
        else (vb_nums[0], vb_nums[1], vb_nums[0] + vb_nums[2], vb_nums[1] + vb_nums[3])
    )

    def render(
        elem: ET.Element,
        indent: str,
        inherited_fill: str | None,
        inherited_opacity: float,
    ) -> list[str]:
        nonlocal uses_aapt
        tag = _local(elem.tag)
        if tag in ("defs", "style", "title", "desc", "metadata", "mask", "clipPath"):
            return []
        classes = set(elem.attrib.get("class", "").split())
        if "eye" in classes or "happy" in classes:
            return []
        style = _parse_style(elem)
        for unsupported in ("clip-path", "mask"):
            if unsupported in elem.attrib or unsupported in style:
                raise ValueError(f"{source}: unsupported {unsupported!r} attribute on <{tag}>")
        opacity = inherited_opacity * float(elem.attrib.get("opacity") or style.get("opacity", "1"))
        fill = elem.attrib.get("fill") or style.get("fill") or inherited_fill
        if tag in ("svg", "g"):
            transform = (
                _parse_svg_transform(elem.attrib.get("transform", ""), source) if tag == "g" else {}
            )
            child_indent = indent + "  " if transform else indent
            children: list[str] = []
            for child in elem:
                children.extend(render(child, child_indent, fill, opacity))
            if not children:
                return []
            return group(transform, children, indent) if transform else children
        converted = _shape_to_path(elem)
        if converted is None:
            return []
        shape, shape_bbox = converted
        if shape["d"] in feature_paths:
            return []
        for key in STROKE_STYLE_KEYS:
            if key in style and key not in shape:
                shape[key] = style[key]
        resolved_fill = shape.get("fill") or style.get("fill") or fill or "none"
        resolved_stroke = shape.get("stroke", "none")
        if resolved_fill == "none" and resolved_stroke == "none":
            return []
        if URL_REF.match(resolved_stroke.strip()):
            raise ValueError(f"{source}: gradient strokes are not supported ({resolved_stroke!r})")
        if resolved_stroke != "none":
            stroke_op = opacity * float(
                shape.get("stroke-opacity") or style.get("stroke-opacity", "1")
            )
            shape["stroke"] = _normalize_color(resolved_stroke, stroke_op, source)

        shape_transform = _parse_svg_transform(shape.get("transform", ""), source)
        path_indent = indent + "  " if shape_transform else indent

        url_match = URL_REF.match(resolved_fill.strip())
        if url_match:
            gid = url_match.group(1)
            if gid not in gradients:
                raise ValueError(f"{source}: unknown fill gradient #{gid}")
            uses_aapt = True
            bbox = OWL_BODY_BOUNDS if shape["d"] == body_d else (shape_bbox or fallback_bbox)
            grad_lines = _gradient_xml(gradients[gid], path_indent + "  ", bbox)
            rendered = [
                f"{path_indent}<path",
                f'{path_indent}    android:pathData="{shape["d"]}">',
                *grad_lines,
                f"{path_indent}</path>",
            ]
        else:
            fill_op = opacity * float(shape.get("fill-opacity") or style.get("fill-opacity", "1"))
            shape["fill"] = _normalize_color(resolved_fill, fill_op, source)
            rendered = [vector_path(shape, path_indent)]
        return group(shape_transform, rendered, indent) if shape_transform else rendered

    # If the SVG uses a custom viewBox (such as a standalone flag or pattern), fit it over the body.
    if is_sidebar_space or len(vb_nums) != 4:
        lines = render(root, "      ", None, 1.0)
    else:
        vx, vy, vw, vh = vb_nums
        bx0, by0, bx1, by1 = OWL_BODY_BOUNDS
        fit = {
            "translateX": f"{bx0 - vx * (bx1 - bx0) / vw:.3f}",
            "translateY": f"{by0 - vy * (by1 - by0) / vh:.3f}",
            "scaleX": f"{(bx1 - bx0) / vw:.5f}",
            "scaleY": f"{(by1 - by0) / vh:.5f}",
        }
        inner = render(root, "        ", None, 1.0)
        lines = group(fit, inner, "      ")
    return _sidebar_owl_body_clip(body_d, lines, aapt=uses_aapt)


def check_custom_variant_name(variant_name: str, compose_dir: Path, source: str) -> None:
    """Rejects custom SVG variant names that would collide with built-in or raster owl bodies."""
    if variant_name in RESERVED_OWL_VARIANTS:
        raise ValueError(f"{source}: variant {variant_name!r} collides with a built-in owl style")
    existing_non_xml = [
        p.name for p in compose_dir.glob(f"brand_owl_body_{variant_name}.*") if p.suffix != ".xml"
    ]
    if existing_non_xml:
        raise ValueError(
            f"{source}: variant {variant_name!r} collides with existing {existing_non_xml[0]}"
        )


def sidebar_owl_variants() -> None:
    """Generate SidebarOwl body drawables for every pride flag and custom owl SVG variation."""
    idle = art("otus-sidebar-owl-idle.svg")
    body_d = idle[0]["d"]
    feature_paths = {p["d"] for p in idle[1:]}
    bx0, by0, bx1, by1 = OWL_BODY_BOUNDS

    for name, colors in PRIDE_FLAGS.items():
        stripes = stripe_paths(colors, bx0 - 1, bx1 + 1, by0, by1, y_fill_bottom=by1 + 1)
        write(
            COMPOSE / f"brand_owl_body_{name}.xml",
            _sidebar_owl_body_clip(body_d, vector_paths(stripes, "      ")),
        )

    for svg_path in sorted(BRAND.glob("otus-sidebar-owl-*.svg")):
        variant = svg_path.stem.removeprefix("otus-sidebar-owl-")
        if variant in ("idle", "smile"):
            continue
        drawable_name = variant.replace("-", "_")
        check_custom_variant_name(drawable_name, COMPOSE, svg_path.name)
        write(
            COMPOSE / f"brand_owl_body_{drawable_name}.xml",
            convert_sidebar_owl_svg(svg_path.read_text(), body_d, feature_paths, svg_path.name),
        )


if __name__ == "__main__":
    logo_and_owl()
    launch_layers()
    launcher_icons()
    calendar_icon()
    sidebar_owl_variants()
