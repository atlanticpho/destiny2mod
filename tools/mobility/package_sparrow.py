"""Install the original Sparrow material bake; never generate replacement artwork.

Run material_pipeline.py pack first. The source folder is the converted PlayerGear
bake, using SparrowUpper / SparrowLower / SparrowEngine dye order.
"""
import argparse
import hashlib
import json
import shutil
from pathlib import Path

import numpy as np
from PIL import Image


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('work', type=Path)
    args = parser.parse_args()
    repo = Path(__file__).resolve().parents[2]
    source = args.work / 'converted/textures/gun/uv'
    plan = json.loads((args.work / 'converted/material_plan.json').read_text(encoding='utf-8-sig'))
    vertices, triangles = [], []
    for chart in plan['charts']:
        part = chart['part']
        if part['render_stage'] != 'GenerateGbuffer':
            raise ValueError('Unsupported custom surface must be handled explicitly')
        x, y, _, _ = chart['rect']
        cx, cy, _, ch = chart['crop']
        pw, ph = chart['plate_size']
        remap = {index: len(vertices) + i for i, index in enumerate(part['vertex_indices'])}
        for pos, normal, uv in zip(part['positions'], part['normals'], part['uv'], strict=True):
            vertices.append([pos[1], pos[2], pos[0], normal[1], normal[2], normal[0],
                             (x + uv[0] * pw - cx) / plan['width'],
                             (y + cy + ch - uv[1] * ph) / plan['height']])
        triangles.extend([[remap[i] for i in tri] for tri in part['triangles']])
    model = repo / 'src/main/resources/assets/destiny2mod/models/sparrow/wayfarer_zero.json'
    model.parent.mkdir(parents=True, exist_ok=True)
    model.write_text(json.dumps(dict(vertices=vertices, triangles=triangles), separators=(',', ':')), encoding='utf-8')
    dest = repo / 'src/main/resources/assets/destiny2mod/textures/entity/sparrow'
    dest.mkdir(parents=True, exist_ok=True)
    for suffix in ('', '_n', '_s', '_emission'):
        name = f'wayfarer_zero{suffix}.png'
        shutil.copy2(source / name, dest / name)
    emission = dest / 'wayfarer_zero_emission.png'
    pixels = np.array(Image.open(emission).convert('RGBA'))
    # Black regions must not become opaque under shader-pack eyes-pass handling.
    pixels[..., 3] = pixels[..., :3].max(axis=2)
    Image.fromarray(pixels).save(emission)
    path = repo / 'docs/mobility/sparrow-source.json'
    report = json.loads(path.read_text(encoding='utf-8-sig'))
    report['dye_channel_order'] = ['SparrowUpper', 'SparrowLower', 'SparrowEngine']
    report['material_report'] = str(args.work / 'converted/material_report.json')
    report['resource_sha256'] = {p.name: hashlib.sha256(p.read_bytes()).hexdigest()
                                 for p in sorted(dest.glob('wayfarer_zero*.png'))}
    report['resource_sha256'][model.name] = hashlib.sha256(model.read_bytes()).hexdigest()
    path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print('Installed original Sparrow material bake', dest)


if __name__ == '__main__':
    main()
