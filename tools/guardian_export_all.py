"""Export every authored Guardian JSON clip, plus optional direction variants.

The output is staged under art; this never overwrites runtime animation resources.
First-person projects retain the author's editing rig, not a camera simulation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import hashlib
import json
from pathlib import Path
import guardian_blockbench as bb

OUT = _project_path(bb.ROOT / 'art/guardian_animations/all_clips_20260921')


def reflected(clip, mode):
    result = copy.deepcopy(clip)
    tracks = {}
    for track, frames in result['tracks'].items():
        bone, kind = track.split('.')
        if mode == 'mirror_lr':
            bone = ('right' + bone[4:] if bone.startswith('left') else
                    'left' + bone[5:] if bone.startswith('right') else bone)
        converted = []
        for tick, x, y, z in frames:
            if mode == 'mirror_lr':
                if kind in ('position', 'bend'):
                    x = -x
                elif kind in ('rotation', 'joint_rotation'):
                    y, z = -y, -z
            elif mode == 'reflect_front_back':
                if kind == 'position':
                    z = -z
                elif kind in ('rotation', 'joint_rotation', 'bend'):
                    x, y = -x, -y
            converted.append([tick, x, y, z])
        tracks[bone + '.' + kind] = converted
    result['tracks'] = tracks
    return result


def frame_geometry(data):
    """Minecraft model axes inside a static 180-degree X authoring root."""
    def flip(v):
        return [v[0], -v[1], -v[2]]
    for element in data['elements']:
        lo, hi = flip(element['from']), flip(element['to'])
        element['from'] = [min(a, b) for a, b in zip(lo, hi)]
        element['to'] = [max(a, b) for a, b in zip(lo, hi)]
        element['origin'] = flip(element['origin'])
    def groups(nodes):
        for node in nodes:
            if isinstance(node, dict):
                node['origin'] = flip(node['origin'])
                groups(node.get('children', []))
    groups(data['outliner'])
    data['outliner'] = [dict(name='rig', uuid=bb.uid('all_export/rig'), origin=[0, 0, 0],
                             rotation=[180, 0, 0], children=data['outliner'])]


def project(clips_dir, names, path, legacy=False):
    bb.CLIPS, bb.NAMES = clips_dir, tuple(names)
    bb.export_project(path)
    data = json.loads(path.read_text(encoding='utf-8'))
    frame_geometry(data)
    data['name'] = path.stem
    if legacy:
        # Current legacy clips have a zero bend-axis; reject a future unsupported axis.
        for name in names:
            clip = json.loads((clips_dir / (name + '.json')).read_text(encoding='utf-8'))
            for key, values in clip['tracks'].items():
                if key.endswith('.bend') and any(abs(v[1]) > 1e-8 for v in values):
                    raise ValueError('Nonzero legacy bend-axis needs quaternion conversion: ' + name)
        for anim in data['animations']:
            for animator in anim['animators'].values():
                if animator['name'].endswith('__bend'):
                    continue
                for key in animator['keyframes']:
                    if key['channel'] == 'rotation':
                        point = key['data_points'][0]
                        point['x'], point['y'] = str(-float(point['x'])), str(-float(point['y']))
        # Body bend acts on the chest and on head/arms, while leg pivots stay independent.
        root = data['outliner'][0]
        upper = [g for g in root['children'] if g['name'] in ('head', 'leftArm', 'rightArm')]
        root['children'] = [g for g in root['children'] if g not in upper]
        upper_id = bb.uid('all_export/legacy_upper')
        root['children'].append(dict(name='legacy_upper', uuid=upper_id, origin=[0, -18, 0],
                                     rotation=[0, 0, 0], children=upper))
        for anim in data['animations']:
            body = anim['animators'].get(bb.uid('body__bend'))
            if body:
                extra = copy.deepcopy(body)
                extra['name'] = 'legacy_upper'
                for i, key in enumerate(extra['keyframes']):
                    key['uuid'] = bb.uid(f"{anim['name']}/legacy_upper/{i}")
                anim['animators'][upper_id] = extra
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def main(out, variants):
    source_dir = bb.CLIPS
    files = sorted(source_dir.glob('*.json'))
    sources = {p.stem: json.loads(p.read_text(encoding='utf-8')) for p in files}
    hashes = {p.name: hashlib.sha256(p.read_bytes()).hexdigest() for p in files}
    manifest = []
    for mode in ['original'] + (['mirror_lr', 'reflect_front_back'] if variants else []):
        folder = out / mode
        clips_dir = folder / 'runtime_json'
        clips_dir.mkdir(parents=True, exist_ok=True)
        for name, clip in sources.items():
            data = clip if mode == 'original' else reflected(clip, mode)
            (clips_dir / f'{name}.json').write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
        categories = {
            'guardian_third_person': [n for n, c in sources.items() if c.get('rig') == 'blockbench_local_v2' and not n.endswith('_fp')],
            'guardian_legacy': [n for n, c in sources.items() if c.get('rig') != 'blockbench_local_v2'],
            'guardian_first_person': [n for n in sources if n.endswith('_fp')],
        }
        for category, names in categories.items():
            project(clips_dir, names, folder / f'{category}.bbmodel', legacy=category == 'guardian_legacy')
            for name in names:
                direction = next((d for d in ('forward', 'backward', 'back', 'left', 'right') if name.endswith('_' + d)), 'unspecified')
                reflected_direction = ({'left': 'right', 'right': 'left'}.get(direction, direction)
                                       if mode == 'mirror_lr' else
                                       {'forward': 'backward', 'backward': 'forward', 'back': 'forward'}.get(direction, direction)
                                       if mode == 'reflect_front_back' else direction)
                manifest.append(dict(clip=name, variant=mode, project=f'{mode}/{category}.bbmodel',
                                     length_ticks=sources[name]['length_ticks'], direction_label=direction,
                                     reflected_direction_label=reflected_direction,
                                     name_remapped=False, source_sha256=hashes[name + '.json'],
                                     preview='authored arm curves on body rig; camera transform excluded' if name.endswith('_fp') else
                                             'rigid joint preview; skin deformation and gameplay blending excluded',
                                     applied_to_mod=False))
    if len(manifest) != len(files) * (3 if variants else 1):
        raise ValueError('Export coverage mismatch')
    for p in files:
        if hashlib.sha256(p.read_bytes()).hexdigest() != hashes[p.name]:
            raise ValueError('Source unexpectedly changed')
    (out / 'manifest.json').write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding='utf-8')
    print('Exported', len(files), 'source clips;', len(manifest), 'total variants; runtime assets unchanged')


def import_edited(path, output):
    """Stage edited local third-person clips with the existing tested importer."""
    data = json.loads(path.read_text(encoding='utf-8'))
    if output.resolve() == bb.CLIPS.resolve() or bb.CLIPS.resolve() in output.resolve().parents:
        raise ValueError('Choose a staging directory under art before applying individual clips')
    durations, interpolations = {}, {}
    for anim in data['animations']:
        name = anim['name']
        if _project_path(Path(name)).name != name:
            raise ValueError('Invalid clip name')
        source = json.loads((bb.CLIPS / f'{name}.json').read_text(encoding='utf-8'))
        if source.get('rig') != 'blockbench_local_v2' or name.endswith('_fp'):
            raise ValueError('This import route supports local third-person clips only')
        durations[name] = source['length_ticks']
        if 'interpolation' in source:
            interpolations[name] = source['interpolation']
    bb.import_project(path, output, durations=durations, name_map={}, interpolations=interpolations)


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, default=OUT)
    p.add_argument('--variants', action='store_true')
    p.add_argument('--import-project', type=Path)
    p.add_argument('--staging-output', type=Path, default=OUT / 'edited_runtime')
    args = p.parse_args()
    if args.import_project:
        import_edited(args.import_project, args.staging_output)
    else:
        main(args.out, args.variants)
