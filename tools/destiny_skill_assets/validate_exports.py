"""Validate delivered coverage, source metadata, sparse tracks, and mirror algebra."""
import collections
import hashlib
import json
from pathlib import Path
import sys
import numpy as np
from scipy.spatial.transform import Rotation
from catalog import DEFAULT_OUT, ROOT
from trace import save

sys.path.insert(0, str(ROOT / 'tools'))
from guardian_export_all import reflected, OUT


def main():
    source = ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations'
    manifest = json.loads((OUT / 'manifest.json').read_text(encoding='utf-8'))
    groups = collections.defaultdict(list)
    for row in manifest:
        p = source / (row['clip'] + '.json')
        assert hashlib.sha256(p.read_bytes()).hexdigest() == row['source_sha256']
        groups[row['variant']].append(row['clip'])
    assert all(sorted(v) == sorted(p.stem for p in source.glob('*.json')) for v in groups.values())
    projects, keyframes = 0, 0
    for file in OUT.glob('*/*.bbmodel'):
        data = json.loads(file.read_text(encoding='utf-8'))
        bone_ids = set()
        def walk(nodes):
            for node in nodes:
                if isinstance(node, dict):
                    assert node['uuid'] not in bone_ids
                    bone_ids.add(node['uuid'])
                    walk(node.get('children', []))
        walk(data['outliner'])
        for element in data['elements']:
            assert all(a <= b for a, b in zip(element['from'], element['to']))
        for animation in data['animations']:
            runtime = json.loads((file.parent / 'runtime_json' / (animation['name'] + '.json')).read_text(encoding='utf-8'))
            assert abs(animation['length'] * 20 - runtime['length_ticks']) < 1e-8
            assert set(animation['animators']) <= bone_ids
            for animator in animation['animators'].values():
                for key in animator['keyframes']:
                    assert -1e-8 <= key['time'] <= animation['length'] + 1e-8
                    assert np.isfinite([float(x) for x in key['data_points'][0].values()]).all()
                    keyframes += 1
        projects += 1
    # Reflection of Euler rotations must equal M R M, including oblique poses.
    for mode, diagonal in [('mirror_lr', [-1, 1, 1]), ('reflect_front_back', [1, 1, -1])]:
        M = np.diag(diagonal)
        for p in source.glob('*.json'):
            clip = json.loads(p.read_text(encoding='utf-8'))
            assert reflected(reflected(clip, mode), mode) == clip
        clip = {'tracks': {'leftArm.rotation': [[0, 37, -52, 123]], 'leftArm.position': [[0, 4, -7, 9]]}}
        result = reflected(clip, mode)
        values = next(v[0][1:] for k, v in result['tracks'].items() if k.endswith('rotation'))
        a = Rotation.from_euler('xyz', [37, -52, 123], degrees=True).as_matrix()
        b = Rotation.from_euler('xyz', values, degrees=True).as_matrix()
        assert np.max(np.abs(b - M @ a @ M)) < 1e-12
    catalog = json.loads((DEFAULT_OUT / 'decoded_controls/catalog.json').read_text())
    unresolved = json.loads((DEFAULT_OUT / 'decoded_controls/unresolved.json').read_text())
    tags = set((DEFAULT_OUT / 'sandbox_clip_tags.txt').read_text().split())
    successes = {c['hash'] for c in catalog}
    failures = {c['tag'] for c in unresolved}
    assert not successes & failures and successes | failures == tags
    frames = 0
    for c in catalog:
        with np.load(DEFAULT_OUT / 'decoded_controls' / (c['hash'] + '.npz')) as f:
            for kind, width in [('scale', 1), ('rotation_xyzw', 4), ('translation', 3)]:
                assert f[kind].shape == (c['frames'], c['control_channels'], width)
                assert np.isfinite(f[kind]).all()
            assert np.max(np.abs(np.linalg.norm(f['rotation_xyzw'], axis=-1) - 1)) < 1e-7
            for kind in ['scale', 'rotation', 'translation']:
                assert f[kind + '_present'].shape == (c['control_channels'],)
                assert f[kind + '_present'].sum() == c['channel_presence'][kind + '_present']
        frames += c['frames']
    result = dict(blockbench_projects=projects, blockbench_keyframes=keyframes,
                  source_clips=len(groups['original']), total_variants=len(manifest),
                  decoded_native_clips=len(catalog), decoded_native_frames=frames,
                  unresolved_native_clips=len(unresolved), runtime_source_hashes_unchanged=True,
                  source_game_playback_verified=False, native_mod_integration_complete=False)
    save(DEFAULT_OUT, 'validation.json', result)
    print(result)


if __name__ == '__main__':
    main()
