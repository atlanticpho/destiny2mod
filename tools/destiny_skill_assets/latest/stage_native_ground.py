"""Audit authored/accepted body owners and stage only admitted MC-body clips.

No native execution or source-group relabeling. Sparse finger channels are not
missing limb decoding. Existing BB, source NPZ and production clips are immutable.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import shutil
import sys
from pathlib import Path

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT / p)) for p in ('build/weapon-tools/python', 'tools/destiny_skill_assets/latest')]
import numpy as np
from scipy.spatial.transform import Rotation
import current_control_codec as decoder
from retarget_current_marksman_tp_candidate import require, validate_runtime_shape


def ref(path):
    path = _project_path(Path(path)).resolve()
    return dict(path=str(path), bytes=path.stat().st_size, sha256=hashlib.sha256(path.read_bytes()).hexdigest())


def save(path, value):
    with _project_path(Path(path)).open('x', encoding='utf8') as stream:
        json.dump(value, stream, ensure_ascii=False, allow_nan=False, indent=2)
        stream.write('\n')


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--conversion', type=Path, required=True)
    ap.add_argument('--out', type=Path, required=True)
    ap.add_argument('--install', action='store_true')
    ap.add_argument('--expected-contract-sha', help='Allow a guarded update of the previously generated contract only; body files still cannot be overwritten')
    ap.add_argument('--extension', type=Path, nargs='+', help='Additional non-overlapping native conversions from the same rig/version')
    a = ap.parse_args()
    report = json.loads(a.conversion.read_bytes())
    rows = list(report['clips']); extensions = []
    for path in a.extension or []:
        extension = json.loads(path.read_bytes())
        require(all(extension[k] == report[k] for k in ('source_version', 'rig', 'skeleton')), 'Extension rig/version differs')
        require(not ({x['tag'] for x in rows} & {x['tag'] for x in extension['clips']}), 'Extension repeats prior sampled clips')
        rows += extension['clips']; extensions.append(extension)
    out = a.out.resolve(); out.mkdir(parents=True, exist_ok=False)
    (out / 'runtime').mkdir()
    shutil.copy2(__file__, out / 'stage_native_ground.executed.py')
    records = []; ready = {}
    for row in rows:
        source = _project_path(Path(row['source']['path']))
        require(ref(source) == row['source'], 'Source fingerprint changed')
        clip = decoder.parse_clip(source.read_bytes())
        authored = np.zeros((3, clip['channel_span']), bool)
        for codec in clip['codecs']:
            for lane, channels in zip(authored, codec['maps']): lane[channels] = True
        primary = _project_path(Path(row['primary']['path']))
        require(ref(primary) == row['primary'], 'Primary fingerprint changed')
        with np.load(primary) as data:
            accepted = data['selected_primary_presence_scale_rotation_translation'].copy()
        require(accepted.shape == authored.shape and not (accepted & ~authored).any(), 'Selection outside authored maps')
        full_groups = row['source_group_raw8_hex'] == row['target_group_raw8_hex']
        body_owners = all(all(v['lanes']) for v in row['source_roles'].values())
        rejected = [np.flatnonzero(x & ~y).tolist() for x, y in zip(authored, accepted)]
        record = dict(tag=row['tag'], source=row['source'], primary=row['primary'],
            authored_counts=authored.sum(axis=1).tolist(), accepted_counts=accepted.sum(axis=1).tolist(),
            unauthored_channels=np.flatnonzero(~authored.any(axis=0)).tolist(),
            authored_but_unaccepted_channels_by_scale_rotation_translation=rejected,
            groups_match=full_groups, all_mc_body_role_lanes_accepted=body_owners,
            eligible_for_conditional_body_playback=full_groups and body_owners,
            complete_native_runtime_composition=False)
        records.append(record)
        if full_groups and body_owners:
            runtime = _project_path(Path(row['runtime']['path']))
            require(ref(runtime) == row['runtime'], 'Runtime fingerprint changed')
            runtime_data = json.loads(runtime.read_bytes())
            validate_runtime_shape(runtime_data, max_length_ticks=1200)
            target = out / 'runtime' / runtime.name; shutil.copy2(runtime, target)
            distance = row['trajectory'].get('horizontal_cycle_distance_source_units', 0)
            # The existing MC proportion adapter converts source pelvis height to
            # a 12-pixel leg. This is not a claim about D2 physical metres.
            source_end = (row['source_frames'] - 1) * 20 / 30
            endpoint_angle = 0.; endpoint_position = 0.
            for key, track in runtime_data['tracks'].items():
                first = np.array(track[0][1:]); last = np.array(track[-1][1:])
                if key.endswith('.rotation') or key.endswith('.joint_rotation'):
                    angle = float(np.rad2deg((Rotation.from_euler('xyz', first, degrees=True).inv() * Rotation.from_euler('xyz', last, degrees=True)).magnitude()))
                    endpoint_angle = max(endpoint_angle, angle)
                elif key.endswith('.position'): endpoint_position = max(endpoint_position, float(np.linalg.norm(last - first)))
            closure = 20 / 30 if endpoint_angle > 1e-5 or endpoint_position > 1e-5 else 0.
            ready[row['tag']] = dict(clip='ground/' + runtime.stem, period_ticks=source_end + closure,
                source_end_ticks=source_end, loop_closure_ticks=closure,
                endpoint_rotation_delta_degrees=endpoint_angle, endpoint_position_delta_pixels=endpoint_position,
                direction_source_forward_left=row['trajectory'].get('direction_source_forward_left'),
                cycle_distance_blocks=distance * row['metrics']['display_pixels_per_source_unit'] / 16,
                source_frames=row['source_frames'], source=row['source'], runtime=row['runtime'],
                source_loop_raw=row['source_loop_raw'],
                all_mc_body_role_lanes_accepted=True, source_primary_complete=bool(accepted.all()))
    require({'80A8A963', '80A8AA6F', '80A8B51C', '80A8B51E'} <= set(ready), 'Prior reviewed body-owner subset missing')
    profiles = [dict(context='unarmed', standing=ready['80A8A963'], forward=[ready['80A8AA6F']]),
                dict(context='rifle', standing=None, forward=[ready['80A8B51C'], ready['80A8B51E']])]
    if extensions:
        index_path = _project_path(Path(extensions[0]['input_index']['path']))
        require(ref(index_path) == extensions[0]['input_index'], 'Extension extraction index changed')
        index = json.loads(index_path.read_bytes())
        references_path = _project_path(Path(index['references']['path']))
        require(ref(references_path) == index['references'], 'Extension reference graph changed')
        references = json.loads(references_path.read_bytes())
        source_rows = {x['tag']:x for x in index['clips']}
        for group_index, context in ((47, 'bow'), (48, 'bow_crouch')):
            group = next(g for g in references['groups'] if g['group_index'] == group_index)
            standing = [ready[z['clip']] for z in group['standing'] if z['clip'] in ready]
            motions = []
            for motion in group['motion_sets']:
                cyclic = [z for z in motion['samples'] if source_rows[z['clip']]['loop'] == 1]
                require(cyclic and all(z['clip'] in ready for z in cyclic), 'Incomplete reviewed cyclic bow direction')
                samples = [ready[z['clip']] for z in cyclic]
                direction = samples[0]['direction_source_forward_left']
                require(direction is not None and all(np.linalg.norm(np.array(s['direction_source_forward_left']) - direction) < 1e-5 for s in samples), 'Direction mismatch inside bow motion set')
                samples.sort(key=lambda s: s['cycle_distance_blocks'] / s['period_ticks'])
                speeds = [s['cycle_distance_blocks'] / s['period_ticks'] for s in samples]
                require(all(b > a for a, b in zip(speeds, speeds[1:])), 'Duplicate MC-adapted speed inside a direction')
                motions.append(dict(direction_source_forward_left=direction, cycles=samples))
            require(len(standing) == 1 and len(motions) == 4, 'Reviewed bow profile incomplete')
            profiles.append(dict(context=context, standing=standing[0], motion_sets=motions, source_bank_group=group_index,
                static_contexts=[z['labels'] for z in references['profile_context_probes'] if group_index in z['selection']['choices']]))
    active = {s['clip'] for p in profiles for s in ([p['standing']] if p['standing'] else []) + p.get('forward', []) + [s for m in p.get('motion_sets', []) for s in m['cycles']]}
    unbound = [dict(tag=x['tag'],clip=ready[x['tag']]['clip'],source_loop_raw=x['source_loop_raw'],source_bank_references=x['source_bank_references'])
              for x in rows if x['tag'] in ready and ready[x['tag']]['clip'] not in active]
    contract = dict(schema=1, source_version=report['source_version'], conversion=ref(a.conversion),
        scope='conditional_native_primary_ground_subset', profiles=profiles,
        extensions=[ref(p) for p in a.extension or []],
        unbound_runtime_resources=unbound,
        conditional_body_poses_not_installed=[x['tag'] for x in rows if x['tag'] not in ready],
        scheduler=dict(minimum_distance_blocks_per_tick=0.001, maximum_left_fraction=0.05, transition_ticks=2),
        adaptation='MC proportional cycle distance and observed entity displacement set phase. Authored time is source-frame*20/30; nonmatching endpoints get one source-frame of MC quaternion closure without modifying source keys. Original cyclic consumer, clock, IK, auxiliary blend and weapon grip remain open.',
        unsupported=['non_bow_backward_sideways_diagonal_crouch', 'air', 'rifle_idle', 'independent_first_person', 'native_weapon_grip_and_aim_fire_reload'],
        compiled=False, packaged=False, game_verified=False, multiplayer_verified=False)
    save(out / 'guardian_ground_profiles.json', contract)
    installs = []
    if a.install:
        assets = _project_path(ROOT / 'src/main/resources/assets/destiny2mod')
        (assets / 'guardian_animations/ground').mkdir(parents=True, exist_ok=True)
        pairs = [(p, assets / 'guardian_animations/ground' / p.name) for p in (out / 'runtime').glob('*.json')]
        pairs.append((out / 'guardian_ground_profiles.json', assets / 'guardian_ground_profiles.json'))
        for source, target in pairs:
            same = not target.exists() or ref(target)['sha256'] == ref(source)['sha256']
            guarded = target.name == 'guardian_ground_profiles.json' and a.expected_contract_sha and target.exists() and ref(target)['sha256'] == a.expected_contract_sha
            require(same or guarded, 'Refuse to overwrite modified production file: ' + str(target))
        for source, target in pairs:
            if target.exists() and ref(target)['sha256'] != ref(source)['sha256']:
                require(target.name == 'guardian_ground_profiles.json' and ref(target)['sha256'] == a.expected_contract_sha, 'Contract changed during installation')
                shutil.copy2(target, out / 'previous_guardian_ground_profiles.json');shutil.copy2(source, target)
            elif not target.exists(): shutil.copy2(source, target)
            installs.append(ref(target))
    save(out / 'body_owner_audit.json', dict(tool=ref(__file__), conversion=ref(a.conversion), extensions=[ref(p) for p in a.extension or []], clips=records,
        admitted_mc_body_clips=len(ready), integrated_resource_files=installs,
        activated_cycle_clips=len(active), unbound_runtime_resources=len(unbound),
        groups_mismatched=sum(not x['groups_match'] for x in records),
        explanation='B51C/B51E omit source controls19..48 (finger detail) but accept every authored lane and all MC body owners. Other40 clips have a19+53 group layout; their rejected authored tail is a distinct mapping/composition gap.',
        full_native_acceptance=False, game_verified=False))
    print(json.dumps(dict(admitted_mc_body_clips=len(ready), installed=len(installs), audit=str(out / 'body_owner_audit.json'))))


if __name__ == '__main__': main()
