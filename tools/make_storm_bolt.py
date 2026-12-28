"""Deterministic generator for the storm-bolt atlas (`textures/particle/storm_bolt`).

The shared Arc atlas (`guardian_arc`) forks a lot, which read as "a pile of circles / too many
branches" in game. This atlas is purpose-built for the storm grenade: a mostly-straight jagged
vertical bolt (bright core + soft blue glow) with at most one or two short forks per frame, so a
column of these sprites reads as lightning instead of a bush.

Layout must stay 256x128 with eight 64x64 frames in four columns and two rows (row-major), which
is what `SnowstormDefinition` requires. Shape lives in the alpha channel; RGB is near-white blue so
the particle tint decides the colour. Frames only differ by the zigzag seed, so the flipbook
animates smoothly.

Writes the same image to `art/effects/pixel_composer/`, `art/effects/snowstorm/` and the runtime
`assets/destiny2mod/textures/particle/`. Re-runnable (fixed seeds).
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import random
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = _project_path(Path(__file__)).resolve().parents[1]
FRAME = 64
COLUMNS = 4
ROWS = 2
FRAMES = COLUMNS * ROWS
TARGETS = ('art/effects/pixel_composer', 'art/effects/snowstorm',
           'src/main/resources/assets/destiny2mod/textures/particle')
CORE = (238, 246, 255)
GLOW = (120, 190, 255)


def bolt_path(rng, x0):
    """Jagged near-vertical path from the top of the frame to the bottom."""
    points = [(x0, 1.0)]
    y = 1.0
    x = float(x0)
    while y < FRAME - 2:
        y += rng.uniform(4.0, 7.0)
        x = min(FRAME - 6, max(6.0, x + rng.uniform(-3.5, 3.5)))
        points.append((x, min(y, FRAME - 2.0)))
    return points


def fork(rng, points):
    """One short branch leaving the trunk at a shallow downward angle."""
    index = rng.randrange(2, max(3, len(points) - 3))
    x, y = points[index]
    direction = 1.0 if rng.random() < 0.5 else -1.0
    branch = [(x, y)]
    for step in range(2):
        x = min(FRAME - 4, max(4.0, x + direction * rng.uniform(5.0, 9.0)))
        y = min(FRAME - 3.0, y + rng.uniform(3.0, 6.0))
        branch.append((x, y))
    return branch


def main():
    sheet = Image.new('RGBA', (COLUMNS * FRAME, ROWS * FRAME), (0, 0, 0, 0))
    for index in range(FRAMES):
        rng = random.Random(9100 + index)
        frame = Image.new('RGBA', (FRAME, FRAME), (0, 0, 0, 0))
        draw = ImageDraw.Draw(frame)
        trunk = bolt_path(rng, FRAME / 2 + rng.uniform(-6, 6))
        branches = [fork(rng, trunk) for _ in range(rng.choice((0, 1, 1)))]
        # Soft glow first, then the bright core on top.
        for width, colour, alpha in ((9, GLOW, 70), (5, GLOW, 130), (3, CORE, 255)):
            ink = colour + (alpha,)
            draw.line(trunk, fill=ink, width=width, joint='curve')
            for branch in branches:
                draw.line(branch, fill=colour + (max(30, alpha - 40),), width=max(1, width - 2), joint='curve')
        column, row = index % COLUMNS, index // COLUMNS
        sheet.alpha_composite(frame, (column * FRAME, row * FRAME))
    for target in TARGETS:
        path = _project_path(ROOT / target / 'storm_bolt.png')
        path.parent.mkdir(parents=True, exist_ok=True)
        sheet.save(path)
        print('wrote %s (%dx%d)' % (path.relative_to(ROOT), sheet.width, sheet.height))


if __name__ == '__main__':
    main()
