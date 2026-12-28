"""Render source-data previews of the staged Blockbench geometry and keyframes."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import numpy as np
from PIL import Image, ImageDraw, ImageFont
from scipy.spatial.transform import Rotation
from catalog import ROOT


def translate(v):
    a = np.eye(4)
    a[:3, 3] = v
    return a


def rotation(v):
    a = np.eye(4)
    a[:3, :3] = Rotation.from_euler('xyz', v, degrees=True).as_matrix()
    return a


def sample(animator, channel, time):
    keys = sorted((k for k in animator.get('keyframes', []) if k['channel'] == channel), key=lambda k: k['time'])
    if not keys:
        return np.zeros(3)
    times = [k['time'] for k in keys]
    return np.array([np.interp(time, times, [float(k['data_points'][0][axis]) for k in keys]) for axis in 'xyz'])


def main():
    out = _project_path(ROOT / 'art/guardian_animations/all_clips_20260921')
    image = Image.new('RGB', (1560, 560), '#111824')
    draw = ImageDraw.Draw(image)
    font = ImageFont.truetype('C:/Windows/Fonts/arial.ttf', 21)
    small = ImageFont.truetype('C:/Windows/Fonts/arial.ttf', 17)
    draw.text((36, 22), 'gambler_dodge_left | 40% | blue: actor left, orange: actor right', font=font, fill='white')
    view = np.array([.3, -.94, .25]); view /= np.linalg.norm(view)
    right = np.cross(view, [0, 0, 1]); right /= np.linalg.norm(right)
    up = np.cross(right, view)
    for panel, mode in enumerate(['original', 'mirror_lr', 'reflect_front_back']):
        data = json.loads((out / mode / 'guardian_third_person.bbmodel').read_text(encoding='utf-8'))
        animation = next(a for a in data['animations'] if a['name'] == 'gambler_dodge_left')
        time = animation['length'] * .4
        elements = {e['uuid']: e for e in data['elements']}
        cubes = []
        def walk(nodes, parent, color='#72849d'):
            for node in nodes:
                if isinstance(node, str):
                    element = elements[node]
                    lo, hi = element['from'], element['to']
                    v = np.array([[hi[0] if i&1 else lo[0], hi[1] if i&2 else lo[1], hi[2] if i&4 else lo[2], 1] for i in range(8)])
                    v = (parent @ v.T).T[:, [0, 2, 1]]
                    faces = [[v[i] for i in face] for face in [[0,1,3,2],[4,5,7,6],[0,1,5,4],[2,3,7,6],[0,2,6,4],[1,3,7,5]]]
                    cubes.append((faces, color))
                else:
                    animator = animation['animators'].get(node['uuid'], {})
                    origin = np.array(node['origin'])
                    transform = parent @ translate(origin + sample(animator, 'position', time)) @ rotation(np.array(node.get('rotation', [0,0,0])) + sample(animator, 'rotation', time)) @ translate(-origin)
                    tint = '#52c8e8' if node['name'].startswith('left') else '#ed9d61' if node['name'].startswith('right') else color
                    walk(node['children'], transform, tint)
        walk(data['outliner'], np.eye(4))
        center = np.array([panel*520+260, 338])
        draw.text((panel*520+145, 80), mode.replace('_',' '), font=font, fill='white')
        polygons = []
        for faces, color in cubes:
            for face in faces:
                v = np.array(face) - [0, 0, 14]
                points = np.column_stack([v@right, -v@up])*10 + center
                normal = np.cross(v[1]-v[0], v[2]-v[0]); normal /= max(np.linalg.norm(normal), 1e-8)
                brightness = .7 + .3*abs(normal @ np.array([.2, -.3, .9]))
                tint = tuple(int(int(color[i:i+2],16)*brightness) for i in (1,3,5))
                polygons.append((float(np.mean(v@view)), points, tint))
        for _, points, tint in sorted(polygons, key=lambda x: x[0]):
            draw.polygon([tuple(v) for v in points], fill=tint, outline='#26364b')
    draw.text((36, 530), 'Generated from exported Blockbench geometry; not an in-game screenshot.', font=small, fill='#aab7c8')
    image.save(out / 'direction_preview.png')


if __name__ == '__main__':
    main()
