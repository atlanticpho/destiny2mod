"""Deterministic generator for the storm impact burst atlas (`textures/particle/storm_burst`).

Dedicated to the storm grenade's impact flash: a hot white-blue **spark/star** sprite
(soft round core + a few short rays) so that distributing many of them inside a volume reads as a
ball of light with sparks flying out — not a flat decal, and not a reuse of the bolt atlas.

Layout stays 256x128 with eight 64x64 frames in four columns and two rows (row-major), which is what
`SnowstormDefinition` requires. Shape lives in the alpha channel; colour is near-white so the
particle tint decides. Frames differ only by the ray seed, so the flipbook flickers like a discharge.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import math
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
CORE = (245, 250, 255)
GLOW = (150, 205, 255)


def main():
    sheet = Image.new('RGBA', (COLUMNS * FRAME, ROWS * FRAME), (0, 0, 0, 0))
    for index in range(FRAMES):
        rng = random.Random(7300 + index)
        frame = Image.new('RGBA', (FRAME, FRAME), (0, 0, 0, 0))
        draw = ImageDraw.Draw(frame)
        centre = FRAME / 2
        # Soft glow ball: a few concentric discs, brightest in the middle.
        for radius, alpha in ((18, 60), (13, 110), (8, 190), (4, 255)):
            draw.ellipse([centre - radius, centre - radius, centre + radius, centre + radius],
                         fill=CORE + (alpha,))
        # Short rays poking out of the core (the "sparks").
        for _ in range(rng.randint(6, 9)):
            angle = rng.uniform(0, 2 * math.pi)
            start = rng.uniform(5, 9)
            length = rng.uniform(9, 16)
            points = []
            for step in range(3):
                radius = start + length * step / 2
                wobble = rng.uniform(-2.5, 2.5)
                points.append((centre + math.cos(angle) * radius + wobble,
                               centre + math.sin(angle) * radius + wobble))
            draw.line(points, fill=GLOW + (150,), width=2, joint='curve')
            draw.line(points[:2], fill=CORE + (220,), width=1)
        column, row = index % COLUMNS, index // COLUMNS
        sheet.alpha_composite(frame, (column * FRAME, row * FRAME))
    for target in TARGETS:
        path = _project_path(ROOT / target / 'storm_burst.png')
        path.parent.mkdir(parents=True, exist_ok=True)
        sheet.save(path)
        print('wrote %s (%dx%d)' % (path.relative_to(ROOT), sheet.width, sheet.height))


if __name__ == '__main__':
    main()
