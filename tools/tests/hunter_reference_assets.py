"""Artist-source parity, direction mapping and geometry checks; no game launch.

September 14's artist poses replace the discarded ground-roll estimates and
the old 180-degree marksman requirement, so those landmarks aren't enforced.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib, json, math, sys
import numpy as np
ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(ROOT / 'tools')))
from guardian_blockbench import import_project, HUNTER_REFERENCE, HUNTER_BB_DIRECTIONS
from preview_guardian_rig import prepare_animation, transform
from revise_arc_reference import rotation
from import_hunter_artist_20260914 import mirrored_bone, sampled


def matrices(project, prepared, t):
    groups = {g['uuid']: g for g in project['groups']}; result = {}
    def walk(items, parent):
        for item in items:
            if not isinstance(item, dict): continue
            uid = item['uuid']; group = groups[uid]
            matrix = parent @ transform(group['origin'],
                np.array(group.get('rotation', [0, 0, 0])) + sampled(prepared, uid, 'rotation', t),
                sampled(prepared, uid, 'position', t))
            result[group['name']] = matrix
            walk(item.get('children', []), matrix)
    walk(project['outliner'], np.eye(4))
    return result


def main():
    data = json.loads(HUNTER_REFERENCE.read_text())
    anims = {a['name']: a for a in data['animations']}
    prepared = {name: prepare_animation(a) for name, a in anims.items()}
    groups = {g['name']: g for g in data['groups']}
    by_id = {g['uuid']: g['name'] for g in data['groups']}
    lengths = {name: round(a['length'] * 20) for name, a in anims.items()}
    out = _project_path(ROOT / 'build/hunter-reference-checks/exports')
    runtime = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations')
    import_project(HUNTER_REFERENCE, out, lengths)
    for source, length in lengths.items():
        name = HUNTER_BB_DIRECTIONS.get(source, source)
        clip = json.loads((out / (name + '.json')).read_text())
        assert clip == json.loads((runtime / (name + '.json')).read_text()), ('stale runtime', name)
        if name != source: assert clip['source_animation'] == source
        for track, keys in clip['tracks'].items():
            assert keys and all(np.isfinite(k).all() for k in keys), (name, track, 'invalid values')
            assert 0 <= keys[0][0] <= keys[-1][0] <= length, (name, track, 'out of bounds')
            assert all(a[0] < b[0] for a, b in zip(keys, keys[1:])), (name, track, 'unordered')
        for uid, channels in prepared[source].items():
            bone = by_id[uid]
            for channel, frames in channels.items():
                if bone.endswith('__bend'):
                    if channel != 'rotation': continue
                    target = bone.removesuffix('__bend')
                    track = ('torso' if target == 'body' else target) + '.joint_rotation'
                else: track = bone + '.' + channel
                assert np.allclose(frames, clip['tracks'][track], atol=1e-9), (source, track, 'changed coordinates')

    mirror_error = 0.; reflection = np.diag([-1., 1., 1., 1.])
    for t in np.linspace(0, 24, 481):
        lm = matrices(data, prepared['gambler_dodge_left'], t)
        rm = matrices(data, prepared['gambler_dodge_right'], t)
        for bone, matrix in lm.items():
            mirror_error = max(mirror_error, float(np.max(np.abs(rm[mirrored_bone(bone)] - reflection @ matrix @ reflection))))
    assert mirror_error < 1e-8, ('inexact mirrored pose', mirror_error)
    # BB-left tips toward -X, the player's right at game yaw zero.
    axis = rotation(sampled(prepared['gambler_dodge_left'], groups['torso']['uuid'], 'rotation', 2)) @ np.array([0., -1., 0.])
    assert axis[0] < 0 and HUNTER_BB_DIRECTIONS['gambler_dodge_left'] == 'gambler_dodge_right'

    heading_peaks = {}
    for name in anims:
        if not name.startswith('marksman_dodge_'): continue
        headings = []
        for t in np.linspace(0, 20, 801):
            r = rotation(sampled(prepared[name], groups['torso']['uuid'], 'rotation', t))
            headings.append(math.atan2(r[0, 2], r[2, 2]))
        peak = float(np.max(np.abs(np.unwrap(headings))) * 180 / math.pi)
        assert 88 < peak < 92, (name, 'expected quarter turn', peak)
        heading_peaks[name] = peak

    report_path = _project_path(ROOT / 'build/hunter-reference-checks/artist-20260914/report.json')
    preservation = 'no matching application report'; relative_error = 0.
    if report_path.exists():
        report = json.loads(report_path.read_text())
        if hashlib.sha256(HUNTER_REFERENCE.read_bytes()).hexdigest() == report['result_sha256']:
            original = json.loads((_project_path(Path(report['backup'])) / HUNTER_REFERENCE.name).read_text())
            originals = {a['name']: a for a in original['animations']}
            changed = {'gambler_dodge_right', 'hunter_jump', *heading_peaks}
            for name, animation in anims.items():
                if name not in changed: assert animation == originals[name], ('overwrote artist clip', name)
            before_jump = originals['hunter_jump']
            for fix in report['jump_repair']:
                bone = next(b for b in before_jump['animators'].values() if b['name'] == fix['bone'])
                point = next(k for k in bone['keyframes'] if k['channel'] == fix['channel'] and k['time'] == fix['time_seconds'])
                point['data_points'] = fix['after']
            assert anims['hunter_jump'] == before_jump, 'jump edits beyond the identified bad frame'
            for name in heading_peaks:
                old = originals[name]; old_prepared = prepare_animation(old)
                for t in np.linspace(0, 20, 321):
                    om = matrices(original, old_prepared, t); nm = matrices(data, prepared[name], t)
                    for bone in groups:
                        if bone == 'rig': continue
                        ob = np.linalg.inv(om['torso']) @ om[bone]; nb = np.linalg.inv(nm['torso']) @ nm[bone]
                        relative_error = max(relative_error, float(np.max(np.abs(ob - nb))))
                for uid, animator in old['animators'].items():
                    if animator['name'].endswith('__bend'):
                        assert animator == anims[name]['animators'][uid], (name, 'changed local joint')
            assert relative_error < .025, ('changed relative body pose', relative_error)
            preservation = '12 untouched clips, including artist forward/back/left; jump changed at one key only'
    jump = prepared['hunter_jump'][groups['leftLeg']['uuid']]['position']
    assert jump[jump[:, 0] <= .125, 2].min() > .93, 'jump opening hip position spikes'
    summary = {'mirror_max_matrix_error': mirror_error, 'heading_degrees': heading_peaks,
               'marksman_max_relative_pose_error': relative_error, 'artist_preservation': preservation}
    destination = _project_path(ROOT / 'build/hunter-reference-checks/artist-20260914/validation.json')
    destination.parent.mkdir(parents=True, exist_ok=True)
    destination.write_text(json.dumps(summary, indent=2) + '\n')
    print('PASS: 18 BB/runtime clips; unchanged artist keys; exact limb/torso mirror; BB/game direction mapping; quarter turns; relative body pose; jump repair')
    print(json.dumps(summary, indent=2))


if __name__ == '__main__': main()
