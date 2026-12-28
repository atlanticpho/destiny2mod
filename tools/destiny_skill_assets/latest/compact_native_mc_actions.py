"""Select a practical MC action set; preserve full source research and input assets."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import hashlib
import json
from pathlib import Path
import re
import shutil

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010')
ASSETS = _project_path(ROOT / 'src/main/resources/assets/destiny2mod')
CONTRACTS = ('guardian_ground_profiles.json', 'guardian_airborne_profiles.json', 'guardian_body_sockets.json')


def read(path):
    return json.loads(path.read_bytes())


def save(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + '\n', encoding='utf8')


def fingerprint(path):
    return dict(path=str(path.resolve()), bytes=path.stat().st_size, sha256=hashlib.sha256(path.read_bytes()).hexdigest())


def require(condition, message):
    if not condition:
        raise ValueError(message)


def cycle_rows(profile):
    if profile.get('standing'):
        yield profile['standing']
    for motion in profile.get('motion_sets', []):
        yield from motion['cycles']
    yield from profile.get('turns', [])
    yield from profile.get('actions', {}).values()


def compact_ground(original):
    result = copy.deepcopy(original)
    rows = []
    for source in original['profiles']:
        row = copy.deepcopy(source)
        crouch = '_crouch' in row['context']
        for motion in row['motion_sets']:
            cycles = motion['cycles']
            # Explicit MC simplification: one normal cycle per direction; only
            # standing forward movement additionally needs the native sprint.
            normal = min(cycles, key=lambda c: abs(c['cycle_distance_blocks'] / c['period_ticks'] - (.06 if crouch else .11)))
            selected = [normal]
            if not crouch and motion['direction_source_forward_left'][0] > .9:
                sprint = max(cycles, key=lambda c: c['cycle_distance_blocks'] / c['period_ticks'])
                if sprint['clip'] != normal['clip']:
                    selected.append(sprint)
            motion['cycles'] = selected
        row['turns'] = []
        rows.append(row)
    result['profiles'] = merge_equivalent(rows, ground=True)
    result['scope'] = 'compact_MC_normal_sprint_crouch_four_directions_native_air_and_skills'
    result['mc_selection'] = dict(normal_cycle_reference_blocks_per_tick=.11, crouch_cycle_reference_blocks_per_tick=.06,
        selector='MC isSprinting for forward sprint; all phase rates follow observed displacement',
        native_speed_thresholds_restored=False, stationary_turn_variants_enabled=False,
        diagonals='adjacent source direction blending', skill_coverage_reduced=False)
    result['unbound_runtime_resources'] = []
    result['compiled'] = result['packaged'] = result['game_verified'] = result['multiplayer_verified'] = False
    return result


def merge_equivalent(rows, ground):
    groups = {}
    for row in rows:
        selected = {k: row[k] for k in ('standing', 'motion_sets', 'turns')} if ground else row['actions']
        key = json.dumps(selected, sort_keys=True)
        groups.setdefault(key, []).append(row)
    result = []
    for group in groups.values():
        names = {r['context'] for r in group}
        # Add a class-independent spelling only when every original class uses
        # exactly the same selected resources; no new class/weapon pose inferred.
        stems = {re.sub(r'_(hunter|titan|warlock)$', '', n) for n in names}
        for stem in stems:
            if all(stem + '_' + kind in names for kind in ('hunter', 'titan', 'warlock')):
                names.add(stem)
        preferred = ('rifle_crouch', 'rifle', 'bow_crouch', 'bow', 'sword_crouch', 'sword', 'unarmed')
        canonical = next((n for n in preferred if n in names), min(names, key=lambda n: (n.count('_'), n)))
        row = copy.deepcopy(group[0])
        row['context'] = canonical
        row['aliases'] = sorted(names - {canonical})
        row['equivalent_original_contexts'] = sorted(r['context'] for r in group)
        row.pop('source_bank_group', None)
        row.pop('static_contexts', None)
        result.append(row)
    return sorted(result, key=lambda r: r['context'])


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--inputs', type=Path, default=ASSETS, help='Original contracts, or a prior input_snapshot/assets directory')
    parser.add_argument('--base', type=Path, default=EV / 'native_body_socket_20261012/converted_run1/guardian_native_body_with_weapon_locator.bbmodel')
    parser.add_argument('--out', type=Path, required=True)
    parser.add_argument('--install', action='store_true')
    args = parser.parse_args()
    out = args.out.resolve()
    require(not out.exists(), 'Use a fresh output directory')
    inputs = args.inputs.resolve()
    old = {name: read(inputs / name) for name in CONTRACTS}
    ground = compact_ground(old[CONTRACTS[0]])
    air = copy.deepcopy(old[CONTRACTS[1]])
    air['profiles'] = merge_equivalent(air['profiles'], ground=False)
    air['unbound_runtime_resources'] = []
    air['scope'] = 'compact_MC_identified_air_actions_shared_by_equal_contexts'
    air['compiled'] = air['packaged'] = air['game_verified'] = air['multiplayer_verified'] = False
    used = {r['clip'] for p in ground['profiles'] + air['profiles'] for r in cycle_rows(p)}
    original_used = {r['clip'] for name in CONTRACTS[:2] for p in old[name]['profiles'] for r in cycle_rows(p)}
    sockets = copy.deepcopy(old[CONTRACTS[2]])
    sockets['bindings'] = [r for r in sockets['bindings'] if r['body_clip'] in used]
    require({r['body_clip'] for r in sockets['bindings']} == used, 'Selected body has no original socket mapping')
    managed = {}
    for row in old[CONTRACTS[2]]['bindings']:
        for kind in ('body', 'socket'):
            name = row[kind + '_clip']
            require(re.fullmatch(r'(ground|ground_mc|airborne|airborne_mc|body_sockets)/native_245048_[a-z0-9_]+', name), 'Unexpected managed asset path')
            managed[name] = row[kind + '_sha256']
    keep = used | {r['socket_clip'] for r in sockets['bindings']}
    require(keep <= managed.keys(), 'Untracked selected asset')
    # Read-only preflight precedes all mutation. Edited inputs are never removed.
    asset_inputs = {}
    preserved_edits = []
    for name, expected in managed.items():
        relative = _project_path(Path('guardian_animations')) / (name + '.json')
        source = inputs / relative
        if not source.exists():
            source = ASSETS / relative
        require(source.exists(), 'Missing source asset ' + name)
        current = fingerprint(source)
        require(current['sha256'] == expected, 'Input differs from recorded export: ' + name)
        asset_inputs[name] = source
        installed = ASSETS / relative
        if installed.exists() and fingerprint(installed)['sha256'] != expected:
            require(name not in keep, 'Selected installed asset was edited; preserve it and review explicitly: ' + name)
            preserved_edits.append(name)
    # Current skill bindings only: shared variants stay shared; no skill removed.
    java = _project_path(ROOT / 'src/main/java/com/atlanticpho/destiny2mod')
    skill_files = [java / 'client/animation/GuardianActionDefinitions.java'] + [java / ('ability/' + n + '.java')
        for n in ('NativeMeleeAnimations', 'NativeSuperAnimations', 'MarksmanDodgeSample')]
    skills = set()
    for path in skill_files:
        skills.update(re.findall(r'"(native_245048_[a-z0-9_]+)"', path.read_text('utf8')))
    book = read(args.base)
    names = {r['name'] for r in book['animations']}
    skill_names = {}
    for name in skills:
        if name in names:
            skill_names[name] = name
        else:
            source = read(ASSETS / 'guardian_animations' / (name + '.json'))['source_clip']
            skill_names[name] = 'native_' + source.lower() + '_conditional_tp_primary'
    bb_keep = set(skill_names.values()) | {name.rsplit('/', 1)[-1] for name in used}
    animations = [r for r in book['animations'] if r['name'] in bb_keep]
    require({r['name'] for r in animations} == bb_keep, 'Selected action missing from editable base')
    book['animations'] = animations
    book['name'] = 'guardian_native_MC_actions'
    book['destiny_research'] = dict(source_version=ground['source_version'], scope='MC-selected native TP base and existing native skill casts',
        full_research_base=fingerprint(args.base), selected_body_clips=len(used), existing_native_skill_clips=len(skills),
        source_animation_keys_changed=False, FP_shared_with_TP=False, game_verified=False)
    out.mkdir(parents=True)
    snapshot = out / 'input_snapshot/assets'
    for name in CONTRACTS:
        snapshot.mkdir(parents=True, exist_ok=True)
        shutil.copy2(inputs / name, snapshot / name)
    for name, source in asset_inputs.items():
        target = snapshot / 'guardian_animations' / (name + '.json')
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(source, target)
    for name, value in zip(CONTRACTS, (ground, air, sockets)):
        save(out / name, value)
    bb_path = out / 'guardian_native_MC_actions.bbmodel'
    save(bb_path, book)
    for name in sorted(keep):
        target = out / 'runtime' / (name + '.json')
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(asset_inputs[name], target)
    archived = []
    if args.install:
        for name in CONTRACTS:
            require((ASSETS / name).read_bytes() == (inputs / name).read_bytes(), 'Installed contract changed: ' + name)
        # Every removed file has a verified recoverable copy above. All paths are
        # exact recorded files inside the intended resource root; no directory deletion.
        for name in sorted(managed.keys() - keep):
            target = ASSETS / 'guardian_animations' / (name + '.json')
            require(target.resolve().is_relative_to(ASSETS.resolve()), 'Asset outside intended root')
            if target.exists() and name not in preserved_edits:
                require(fingerprint(target)['sha256'] == managed[name], 'Asset changed during selection: ' + name)
                target.unlink()
                archived.append(name)
        for name in CONTRACTS:
            shutil.copy2(out / name, ASSETS / name)
    report = dict(source_version=ground['source_version'], policy='practical_MC_action_set',
        source_contracts={n: fingerprint(snapshot / n) for n in CONTRACTS},
        selected_ground=len({r['clip'] for p in ground['profiles'] for r in cycle_rows(p)}),
        selected_air=len({r['clip'] for p in air['profiles'] for r in cycle_rows(p)}),
        selected_body=len(used), previous_active_body=len(original_used), previous_exported_body=len(old[CONTRACTS[2]]['bindings']),
        ground_profiles=len(ground['profiles']), air_profiles=len(air['profiles']),
        selected_skills=sorted(skills), skill_Blockbench_names=skill_names,
        selected_body_ids=sorted(used), selected_socket_ids=sorted(keep - used),
        blockbench=fingerprint(bb_path), blockbench_animations=len(animations),
        archived_runtime_files=archived, preserved_edited_assets=preserved_edits,
        originals_snapshot=str(snapshot), installed=args.install, source_keys_modified=False,
        full_research_deleted=False, FP_melee_changed=False, four_element_three_class_scope_changed=False,
        compiled=False, packaged=False, game_verified=False, multiplayer_verified=False)
    shutil.copy2(_project_path(Path(__file__)), out / _project_path(Path(__file__)).name)
    save(out / 'selection.json', report)
    print(json.dumps({k: report[k] for k in ('selected_ground', 'selected_air', 'selected_body', 'previous_active_body',
        'ground_profiles', 'air_profiles', 'blockbench_animations', 'installed')}, ensure_ascii=False))


if __name__ == '__main__':
    main()
