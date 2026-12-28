"""Bind owned bow turn clips using their already-decoded independent root yaw.

Never samples the native VM again. Root translation is retained as evidence,
not applied to the entity. The stationary threshold/once scheduler is an
explicit Minecraft adapter, not a recovered Destiny action consumer.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import json
import shutil
import sys
from pathlib import Path

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT / p)) for p in ('build/weapon-tools/python', 'tools/destiny_skill_assets/latest')]
import numpy as np
from scipy.spatial.transform import Rotation
from collect_named_melee_actions import ref, save
from retarget_current_marksman_tp_candidate import require


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--contract', type=Path, required=True)
    ap.add_argument('--conversion', type=Path, required=True)
    ap.add_argument('--references', type=Path, required=True)
    ap.add_argument('--out', type=Path, required=True)
    ap.add_argument('--install', action='store_true')
    ap.add_argument('--expected-contract-sha', required=True)
    a = ap.parse_args()
    require(ref(a.contract)['sha256'] == a.expected_contract_sha, 'Contract changed')
    original = json.loads(a.contract.read_bytes()); contract = copy.deepcopy(original)
    converted = json.loads(a.conversion.read_bytes()); references = json.loads(a.references.read_bytes())
    require(original['source_version'] == converted['source_version'] == references['source_version'], 'Version differs')
    require(not any(p.get('turns') for p in original['profiles']), 'Turns already bound; use a fresh base contract')
    out = a.out.resolve(); out.mkdir(parents=True, exist_ok=False)
    shutil.copy2(__file__, out / 'stage_native_ground_turns.executed.py')
    shutil.copy2(a.contract, out / 'previous_guardian_ground_profiles.json')
    rows = {r['tag']: r for r in converted['clips']}; prior = {r['tag']: r for r in original['unbound_runtime_resources']}
    evidence = []; bound = set()
    for group_id, context in ((47, 'bow'), (48, 'bow_crouch')):
        group = next(g for g in references['groups'] if g['group_index'] == group_id)
        turns = []
        for link in group['turn_candidates']:
            tag = link['clip']; row = rows[tag]
            require(tag in prior and row['source_group_raw8_hex'] == row['target_group_raw8_hex'], 'Unadmitted turn group')
            require(all(all(r['lanes']) for r in row['source_roles'].values()), 'Unaccepted body owner')
            for name in ('source', 'primary', 'runtime'):
                require(ref(_project_path(Path(row[name]['path']))) == row[name], 'Changed input ' + name)
            installed = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations' / (prior[tag]['clip'] + '.json'))
            require(ref(installed)['sha256'] == row['runtime']['sha256'], 'Installed body pose differs')
            with np.load(row['primary']['path']) as data:
                times = data['times_source_frames'].astype(float)
                q = data['independent_rotation_xyzw'].copy()
                translation = data['independent_translation_xyz'].copy()
            root = Rotation.from_quat(q)
            relative = root[0].inv() * root
            angles = relative.as_euler('xyz')
            require(np.max(np.abs(angles[:, :2])) < 1e-5, 'Not a source up-axis turn')
            yaw = np.degrees(np.unwrap(angles[:, 2]))
            total = float(yaw[-1]); rounded = round(abs(total))
            require(rounded in (60, 120) and abs(abs(total) - rounded) < .01, 'Unreviewed turn extent')
            require(np.min(np.diff(yaw) * np.sign(total)) >= -1e-3, 'Nonmonotone source root turn')
            ticks = times * 20 / 30
            # Source +X forward / +Y left / +Z up. Minecraft positive entity
            # yaw turns right, hence the opposite sign. This is visual facing,
            # not a model rotation to hide a coordinate conversion error.
            turn = dict(clip=prior[tag]['clip'], duration_ticks=float(ticks[-1]),
                facing_delta_degrees=float(-total), root_yaw_ticks_degrees=np.column_stack((ticks, -yaw)).tolist(),
                source_loop_raw=row['source_loop_raw'], all_mc_body_role_lanes_accepted=True,
                playback='mc_once_per_stationary_turn', source=row['source'], primary=row['primary'],
                source_bank_reference=link, source_root_translation_applied=False)
            turns.append(turn); bound.add(tag)
            evidence.append(dict(tag=tag, context=context, source_yaw_degrees=total,
                max_source_non_yaw_radians=float(np.max(np.abs(angles[:, :2]))),
                source_frames=row['source_frames'], original_independent_translation_delta=(translation[-1] - translation[0]).tolist(),
                installed_body=ref(installed), turn=turn))
        require(len(turns) == 6, 'Owned six-variant set incomplete')
        for sign in (-1, 1):
            side = [t for t in turns if t['facing_delta_degrees'] * sign > 0]
            require(len(side) == 3 and sorted(round(abs(t['facing_delta_degrees'])) for t in side) == [60, 120, 120], 'Direction/variant set differs')
        next(p for p in contract['profiles'] if p['context'] == context)['turns'] = turns
    contract['scheduler'].update(stationary_turn_threshold_degrees=30, fast_turn_degrees_per_tick=9)
    contract['unbound_runtime_resources'] = [r for r in original['unbound_runtime_resources'] if r['tag'] not in bound]
    contract['turn_extension'] = dict(conversion=ref(a.conversion), references=ref(a.references), tool=ref(__file__),
        source_direction='Measured independent root rotation, source +Z yaw toward anatomical left; not bank order.',
        adaptation='Stationary view/body threshold 30 degrees; choose nearest 60/120-degree source extent, use faster authored 120-degree variant at >=9 degrees/tick. Each turn plays once although source loop field is 1. Movement, reversed input and unsupported state cancel the visual turn. Root translation is never applied. Native turn input, thresholds, live graph and IK remain open.')
    save(out / 'guardian_ground_profiles.json', contract)
    if a.install:
        require(ref(a.contract)['sha256'] == a.expected_contract_sha, 'Contract changed during staging')
        shutil.copy2(out / 'guardian_ground_profiles.json', a.contract)
    save(out / 'turn_binding.json', dict(source_version=contract['source_version'], tool=ref(__file__),
        previous_contract=ref(out / 'previous_guardian_ground_profiles.json'), contract=ref(out / 'guardian_ground_profiles.json'),
        installed_contract=ref(a.contract) if a.install else None, evidence=evidence, activated_turns=len(bound),
        prior_active_cycles=28, remaining_unbound=len(contract['unbound_runtime_resources']),
        native_VM_executed=False, Blockbench_modified=False, compiled=False, packaged=False, game_verified=False))
    print(json.dumps(dict(activated_turns=len(bound), unbound=len(contract['unbound_runtime_resources']), output=str(out))))


if __name__ == '__main__': main()
