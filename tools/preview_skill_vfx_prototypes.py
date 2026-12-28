"""Plot exported production geometry with Pillow; this is not an in-game VFX render.

Run SkillPrototypeGeometryChecks first to refresh the source snapshot, then:
  python tools/preview_skill_vfx_prototypes.py
Only Pillow and the Python standard library are used. No geometry is regenerated here.
"""

from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
import hashlib
import json
import math
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont


ROOT = _project_path(Path(__file__)).resolve().parents[1]
BACKGROUND = (10, 17, 27)
PANEL = (17, 27, 40)
BORDER = (40, 58, 76)
TEXT = (229, 239, 248)
MUTED = (151, 173, 193)
CYAN = (101, 209, 244)
GOLD = (236, 192, 101)


def font(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    candidates = [
        _project_path(Path("C:/Windows/Fonts/segoeuib.ttf" if bold else "C:/Windows/Fonts/segoeui.ttf")),
        _project_path(Path("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf" if bold else
             "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf")),
    ]
    for candidate in candidates:
        if candidate.exists():
            return ImageFont.truetype(str(candidate), size)
    return ImageFont.load_default(size=size)


def raw_project(point: list[float] | tuple[float, float, float]) -> tuple[float, float, float]:
    """Fixed orthographic camera; local +Y points right and slightly upward."""
    x, y, z = point
    a = math.radians(29)
    b = math.radians(30)
    horizontal = math.sin(a) * x + math.cos(a) * y
    lateral = math.cos(a) * x - math.sin(a) * y
    vertical = math.sin(b) * lateral - math.cos(b) * z
    depth = math.cos(b) * lateral + math.sin(b) * z
    return horizontal, vertical, depth


def sphere(radius: float, theta: float, phi: float) -> tuple[float, float, float]:
    """Reference boundary only; exported effect geometry always comes from JSON."""
    return (radius * math.sin(theta) * math.cos(phi), radius * math.cos(theta),
            radius * math.sin(theta) * math.sin(phi))


def find_frame(frames: list[dict], tick: float) -> dict:
    for frame in frames:
        if abs(frame["ticks"] - tick) < 1e-8:
            return frame
    raise ValueError(f"Snapshot does not contain requested tick {tick}; rerun geometry checks")


def text(draw: ImageDraw.ImageDraw, xy: tuple[int, int], value: str, size: int = 20,
         color: tuple[int, int, int] = TEXT, bold: bool = False) -> None:
    draw.text(xy, value, font=font(size, bold), fill=color)


def thunder_panel(image: Image.Image, box: tuple[int, int, int, int], frame: dict,
                  reference_range: float, angle: float) -> None:
    draw = ImageDraw.Draw(image, "RGBA")
    left, top, width, height = box
    draw.rounded_rectangle((left, top, left + width, top + height), radius=15,
                           fill=PANEL, outline=BORDER, width=1)
    age = frame["ticks"]
    text(draw, (left + 22, top + 15), f"{age:g} ticks", 25, bold=True)
    text(draw, (left + 22, top + 50), f"{len(frame['quads'])} exported quads", 17, MUTED)
    scale = 20
    origin = (left + 110, top + 200)

    def project(p: list[float] | tuple[float, float, float]) -> tuple[float, float]:
        x, y, _ = raw_project(p)
        return origin[0] + x * scale, origin[1] + y * scale

    # The neutral wireframe is the true sphere-clipped cone envelope, not VFX geometry.
    edge = [sphere(reference_range, angle, math.tau * i / 96) for i in range(97)]
    draw.line([project(p) for p in edge], fill=(*BORDER, 255), width=2)
    for phi in [0, math.pi / 2, math.pi, math.pi * 1.5]:
        arc = [sphere(reference_range, angle * i / 32, phi) for i in range(33)]
        draw.line([project(p) for p in arc], fill=(*BORDER, 230), width=1)
        draw.line([project((0, 0, 0)), project(sphere(reference_range, angle, phi))],
                  fill=(*BORDER, 185), width=1)
    axis_tip = project((0, reference_range, 0))
    draw.line([origin, axis_tip], fill=(84, 112, 133, 220), width=1)
    for quad in sorted(frame["quads"], key=lambda q: sum(raw_project(p)[2] for p in q["points"]) / 4):
        rgba = tuple(round(max(0.0, min(1.0, c)) * 255) for c in quad["color"])
        draw.polygon([project(p) for p in quad["points"]], fill=rgba)
    draw.ellipse((origin[0] - 3, origin[1] - 3, origin[0] + 3, origin[1] + 3), fill=TEXT)
    text(draw, (int(axis_tip[0]) - 23, int(axis_tip[1]) - 28), "7", 17, GOLD, True)
    text(draw, (left + 22, top + height - 53), "+Y = emission axis", 17, MUTED)
    radius = max((math.sqrt(sum(v * v for v in p)) for q in frame["quads"] for p in q["points"]), default=0)
    text(draw, (left + 22, top + height - 29), f"Actual max radius: {radius:.3f} blocks", 17, CYAN)


def chain_panel(image: Image.Image, box: tuple[int, int, int, int], frame: dict,
                source: list[float], target: list[float], extent: list[list[float]]) -> None:
    draw = ImageDraw.Draw(image, "RGBA")
    left, top, width, height = box
    draw.rounded_rectangle((left, top, left + width, top + height), radius=15,
                           fill=PANEL, outline=BORDER, width=1)
    text(draw, (left + 22, top + 14), f"{frame['ticks']:g} ticks", 25, bold=True)
    text(draw, (left + 22, top + 49), "Seed 91  /  fixed endpoints", 17, MUTED)
    projected = [raw_project(p) for p in extent]
    min_x, max_x = min(p[0] for p in projected), max(p[0] for p in projected)
    min_y, max_y = min(p[1] for p in projected), max(p[1] for p in projected)
    factor = min((width - 98) / max(.01, max_x - min_x), (height - 147) / max(.01, max_y - min_y))

    def project(p: list[float]) -> tuple[float, float]:
        x, y, _ = raw_project(p)
        return (left + width / 2 + (x - (min_x + max_x) / 2) * factor,
                top + 140 + (y - (min_y + max_y) / 2) * factor)

    draw.line([project(source), project(target)], fill=(*BORDER, 255), width=1)
    points = [project(p) for p in frame["points"]]
    if len(points) > 1:
        # A diagram centerline with sample markers; these widths do not simulate game ribbons.
        draw.line(points, fill=(45, 115, 161, 255), width=6)
        draw.line(points, fill=(*CYAN, 255), width=2)
        for x, y in points[1:-1]:
            draw.ellipse((x - 2, y - 2, x + 2, y + 2), fill=(205, 240, 252, 255))
    for name, point_value in [("A", source), ("B", target)]:
        x, y = project(point_value)
        draw.ellipse((x - 4, y - 4, x + 4, y + 4), fill=(*GOLD, 255))
        text(draw, (int(x) - 5, int(y) + 8), name, 16, GOLD, True)
    text(draw, (left + 22, top + height - 28), f"{len(points)} actual samples; intermediate points vary", 17, MUTED)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--input", type=Path, default=_project_path(ROOT / "build/animation-system-checks/prototype-geometry.json"))
    parser.add_argument("--output", type=Path, default=_project_path(ROOT / "docs/images/skill-vfx-prototypes-geometry.png"))
    args = parser.parse_args()
    data_bytes = args.input.read_bytes()
    data = json.loads(data_bytes)
    image = Image.new("RGB", (1800, 1080), BACKGROUND)
    draw = ImageDraw.Draw(image)
    text(draw, (48, 27), "OFFLINE GEOMETRY", 19, CYAN, True)
    text(draw, (48, 60), "Skill VFX prototype samples", 42, bold=True)
    text(draw, (48, 116), "NOT IN-GAME  |  Actual exported vertices, shown with a fixed orthographic camera", 22, GOLD)
    text(draw, (48, 168), "01  THUNDERCLAP", 24, bold=True)
    text(draw, (365, 172), "+Y forward  /  45-degree half angle  /  grey reference: 7-block spherical limit", 20, MUTED)
    for index, age in enumerate([.5, 2, 4, 13.9]):
        thunder_panel(image, (48 + index * 434, 213, 416, 340),
                      find_frame(data["thunder"]["frames"], age), data["thunder"]["range"],
                      math.radians(data["thunder"]["halfAngleDegrees"]))
    draw = ImageDraw.Draw(image)
    text(draw, (48, 579), "02  CHAIN LIGHTNING", 24, bold=True)
    text(draw, (365, 583), "Same seed and A/B endpoints  /  dots are the real exported path samples", 20, MUTED)
    selected = [find_frame(data["lightning"]["frames"], age) for age in [0, .25, .5]]
    extent = [p for frame in selected for p in frame["points"]]
    for index, frame in enumerate(selected):
        chain_panel(image, (48 + index * 578, 624, 560, 247), frame,
                    data["lightning"]["start"], data["lightning"]["end"], extent)
    draw = ImageDraw.Draw(image)
    draw.line([(48, 901), (1752, 901)], fill=BORDER, width=1)
    thunder_end = find_frame(data["thunder"]["frames"], data["thunder"]["durationTicks"])
    chain_end = find_frame(data["lightning"]["frames"], data["lightning"]["durationTicks"])
    thunder_duration = data["thunder"]["durationTicks"]
    chain_duration = data["lightning"]["durationTicks"]
    text(draw, (48, 916), f"Lifecycle: thunder at {thunder_duration:g} ticks = {len(thunder_end['quads'])} quads; chain SAMPLE at {chain_duration:g} ticks = {len(chain_end['points'])} points.", 21, TEXT)
    text(draw, (48, 945), "Sample lifetime may differ from the live packet. Colors are a schematic alpha overlay.", 18, MUTED)
    text(draw, (48, 970), "Minecraft shaders, fog, lighting and frame time are not represented.", 18, MUTED)
    text(draw, (48, 1000), "Source: build/animation-system-checks/prototype-geometry.json  |  SHA-256 " + hashlib.sha256(data_bytes).hexdigest()[:16], 17, MUTED)
    text(draw, (48, 1028), "Rebuild: SkillPrototypeGeometryChecks, then tools/preview_skill_vfx_prototypes.py", 17, MUTED)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    image.save(args.output)
    print(args.output.resolve())


if __name__ == "__main__":
    main()
