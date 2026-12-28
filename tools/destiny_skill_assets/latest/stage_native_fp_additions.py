#!/usr/bin/env python3
"""Publish only the bounded Chain/Combination FP additions; default is stage.

Requires the installed thirteen-runtime/fifteen-action baseline. The only
allowed additions are action25 -> new A5A3 and action40 -> existing A5A4.
Action9 is deliberately not enabled without a separate admitted source chain.
Repeat --conversion accepts pinned retarget output indexes. --alias-manifest
is schema1 with aliases[{action,clip,source_clip,source,source_route_index,
source_runtime,evidence:[file refs],reason,binding_scope,
native_live_dispatch_verified:false,non_item_modifier_activation_verified:false}].
Every file ref uses path/bytes/sha256. source must pin --source-reference.
No Java/geometry edit is performed; source Hand columns remain untouched.
"""
import argparse
import copy
import json
from pathlib import Path
import sys
from datetime import datetime, timezone

sys.dont_write_bytecode = True
import stage_native_blink_fp as blink

anatomy = blink.anatomy
ROOT, ASSETS = blink.ROOT, blink.ASSETS
REGISTRIES = blink.REGISTRIES
need, read, encode = blink.need, blink.read, blink.encode
fingerprint, payload_ref, checked = blink.fingerprint, blink.payload_ref, blink.checked
body_path, write_new = blink.body_path, blink.write_new
NEW_CLIP = 'fp/native_245048_fp_80a8a5a3'
ALIAS_CLIP = 'fp/native_245048_fp_80a8a5a4'
BEFORE_ACTIONS = blink.BEFORE_ACTIONS | {42}
BEFORE_TAGS = anatomy.EXPECTED | {'80A8A59E'}
SCOPE = 'exact_item_local_parameters_inherit_typed_export_default'
EXACT = {
    40: dict(inventory_hash=1232050831, item_hash='80DE1206', wrapper='80C30F5D',
             main_hash='80C3280F', action_key='73D45398', clip='80A8A5A4', selector=37, bank=53),
    25: dict(inventory_hash=2716335211, item_hash='80DE1200', wrapper='80A5B07E',
             main_hash='80C33B64', action_key='A561CF51', clip='80A8A5A3', selector=34, bank=48),
}


def base_ref(value):
    """Source raw refs also carry schema/package provenance."""
    ref = {key: value[key] for key in ('path', 'bytes', 'sha256')}
    checked(ref)
    return ref


def source_routes(path):
    source = read(path)
    need(source['status'] == 'native_owned_fp_skill_extracted', 'Source chain is not finalized')
    need(source['native_live_dispatch_verified'] is False and source['game_verified'] is False,
         'Unexpected source-chain verification claims')
    need({row['MC_action_id_candidate'] for row in source['routes']} == {25, 40}
         and len(source['routes']) == 2, 'Source chain must contain exactly Chain and Combination')
    routes = {}
    for row in source['routes']:
        action = row['MC_action_id_candidate']
        target = EXACT[action]
        for key in ('inventory_hash', 'item_hash', 'wrapper', 'main_hash', 'action_key'):
            need(row[key] == target[key], 'Exact owned route differs: ' + str(action) + '/' + key)
        need(row['binding_scope'] == SCOPE and row['candidate']['clip'] == target['clip'], 'Owned source clip differs')
        need(row['source_view'] == 'inventory_owned_first_person', 'Route is not independent FP')
        need(row['fp_selector']['selector_index'] == target['selector'] and row['fp_selector']['type'] == 1
             and not row['fp_selector']['links'] and not row['fp_selector']['conditions'], 'FP selector is not the exact unique default')
        need(row['fp_bank']['row'] == target['bank'], 'FP bank row differs')
        need(row['selected_local_367D_overrides'] == [], 'Selected item parameters override the default action')
        need(row['initialized_default_key_pair'] == [target['action_key']] * 2, 'Initialized default key pair differs')
        need(row['native_live_dispatch_verified'] is False and row['non_item_modifier_activation_verified'] is False,
             'Static route does not prove native cast/modifier activation')
        routes[action] = row
    pins = [fingerprint(path)]
    pins += [base_ref(source[key]) for key in ('source_lock', 'ownership_reference', 'item_join', 'tool', 'extraction_receipt')]
    pins += [base_ref(value) for value in source['inputs'].values()]
    pins += [base_ref(value) for value in source['initializer_evidence']['functions'].values()]
    # Native image is retained as the collector's evidence pin; it is not copied
    # into this small publication or reinterpreted by the publisher.
    return source, routes, pins


def stage(args):
    out = args.out.resolve()
    need(not out.exists(), 'Publication output must be a fresh directory')
    need(not body_path(NEW_CLIP).exists(), 'Combination FP runtime is already installed')
    live = {name: read(ASSETS / name) for name in REGISTRIES}
    profiles, meshes, grip, shield = (live[name] for name in REGISTRIES)
    rows = profiles['profiles']
    clips = {row['clip'] for row in rows}
    need(len(rows) == 15 and {row['action'] for row in rows} == BEFORE_ACTIONS, 'Expected fifteen prior action profiles')
    need(len(clips) == 13 and {Path(x).stem.removeprefix('native_245048_fp_').upper() for x in clips} == BEFORE_TAGS,
         'Expected the thirteen installed independent FP runtimes')
    need({path.resolve() for path in (ASSETS / 'guardian_animations/fp').glob('*.json')} == {body_path(x) for x in clips},
         'FP directory differs from the expected baseline')
    previous_profile = fingerprint(ASSETS / REGISTRIES[0])
    previous_mesh = fingerprint(ASSETS / REGISTRIES[1])
    previous_closure, dependencies = blink.closure(profiles, meshes, grip, shield, previous_profile, previous_mesh)
    source_path = args.source_reference.resolve()
    source, routes, pins = source_routes(source_path)
    need(source['source_version'] == profiles['source_version'], 'Source version differs from installed profiles')

    aliases_path = args.alias_manifest.resolve()
    alias_manifest = read(aliases_path)
    need(alias_manifest['schema'] == 1 and len(alias_manifest['aliases']) == 1, 'Exactly one explicit Chain alias is required')
    alias = alias_manifest['aliases'][0]
    need(alias['action'] == 40 and alias['clip'] == ALIAS_CLIP and alias['source_clip'] == '80A8A5A4', 'Alias outside the allowed Chain binding')
    need(alias['source'] == fingerprint(source_path), 'Alias source reference differs')
    need(source['routes'][alias['source_route_index']] == routes[40], 'Alias source row does not identify Chain')
    need(alias['source_runtime'] == fingerprint(body_path(ALIAS_CLIP)), 'Alias must pin the unchanged installed A5A4 runtime')
    need(alias['binding_scope'] == SCOPE and isinstance(alias['reason'], str) and alias['reason'].strip(), 'Alias lacks explicit binding scope/reason')
    need(alias['native_live_dispatch_verified'] is False and alias['non_item_modifier_activation_verified'] is False,
         'Alias cannot upgrade static source evidence to observed native dispatch')
    need(alias['evidence'] and fingerprint(source_path) in alias['evidence'], 'Alias evidence must include the finalized source chain')
    pins += [fingerprint(aliases_path), base_ref(alias['source_runtime'])]
    pins += [base_ref(ref) for ref in alias['evidence']]

    candidates, additions, conversion_pins, raw_audits = {}, {}, [], []
    for supplied in args.conversion:
        path = supplied.resolve()
        index = read(path)
        need(index['arm_constraint'] == 'mc_two_bone' and index['hand_articulation'] is True
             and index['anatomical_limb_bind'] is True and index['MC_shoulder_width_pixels'] == 12,
             'Conversion must preserve anatomical retarget and source Hand articulation')
        need(index['source_version'] == source['source_version'], 'Conversion source version differs')
        contract_path = checked(index['contract'])
        contract = read(contract_path)
        for key in profiles.keys() - {'profiles'}:
            need(contract[key] == profiles[key], 'Conversion profile contract differs: ' + key)
        need({row['action'] for row in contract['profiles']} == {25} and len(contract['profiles']) == 1,
             'Only Combination action25 may be added by a conversion')
        need(len(index['clips']) == 1, 'Each bounded additions conversion must contain only A5A3')
        for row in index['clips']:
            runtime_path, primary_path = checked(row['runtime']), checked(row['primary'])
            candidate = read(runtime_path)
            need(candidate['source_clip'] == '80A8A5A3' and 'fp/' + runtime_path.stem == NEW_CLIP,
                 'Conversion is outside the exact new Combination clip')
            need(row['route'] == routes[25], 'Combination conversion route differs from finalized item source chain')
            need(candidate['native_fp_schema'] == 2 and all(len(frame) == 18
                 for frames in candidate['segment_frames'].values() for frame in frames), 'Source wrist quaternion columns must remain present')
            profile = contract['profiles'][0]
            need(profile['clip'] == NEW_CLIP and profile['source_clip'] == '80A8A5A3'
                 and profile['source_end_ticks'] == candidate['source_end_ticks'] and profile['all_arm_owner_lanes_accepted'] is True,
                 'Combination profile identity/admission differs')
            need(NEW_CLIP not in candidates, 'Duplicate conversion clip')
            metrics = anatomy.audit_raw(candidate, candidate, primary_path,
                anatomy.np.array(index['camera_provider']['local_matrix'])[:3, 3])
            candidates[NEW_CLIP] = runtime_path.read_bytes()
            additions[25] = copy.deepcopy(profile)
            raw_audits.append(dict(action=25, source_clip='80A8A5A3', metrics=metrics,
                                   source_primary=fingerprint(primary_path), Hand_columns_preserved=True))
            pins += [fingerprint(runtime_path), fingerprint(primary_path)]
        conversion_pins.append(fingerprint(path))
        pins += [fingerprint(path), fingerprint(contract_path), base_ref(index['decoded']), base_ref(index['blockbench'])]
    need(set(candidates) == {NEW_CLIP} and set(additions) == {25}, 'The admitted Combination conversion is required')
    existing = [row for row in rows if row['clip'] == ALIAS_CLIP]
    need(len(existing) == 1 and existing[0]['action'] == 26, 'Expected the existing Ball Lightning A5A4 source profile')
    alias_profile = copy.deepcopy(existing[0])
    alias_profile['action'] = 40
    additions[40] = alias_profile

    revised = copy.deepcopy(live)
    revised[REGISTRIES[0]]['profiles'] += [additions[action] for action in sorted(additions)]
    profile_bytes = encode(revised[REGISTRIES[0]])
    profile_ref = payload_ref(ASSETS / REGISTRIES[0], profile_bytes)
    changed_paths = []
    for i, row in enumerate(revised[REGISTRIES[1]]['bindings']):
        if row['view'] == 'fp':
            row['source_evidence']['independent_FP_contact_adapter']['profile_contract'] = profile_ref
            changed_paths.append('$.bindings[' + str(i) + '].source_evidence.independent_FP_contact_adapter.profile_contract')
    mesh_bytes = encode(revised[REGISTRIES[1]])
    mesh_ref = payload_ref(ASSETS / REGISTRIES[1], mesh_bytes)
    for name in REGISTRIES[2:]:
        revised[name]['source_registry'] = mesh_ref
    reverted = copy.deepcopy(revised)
    reverted[REGISTRIES[0]]['profiles'] = reverted[REGISTRIES[0]]['profiles'][:-2]
    for row in reverted[REGISTRIES[1]]['bindings']:
        if row['view'] == 'fp':
            row['source_evidence']['independent_FP_contact_adapter']['profile_contract'] = previous_profile
    for name in REGISTRIES[2:]:
        reverted[name]['source_registry'] = previous_mesh
    need(reverted == live, 'Undeclared edit to prior profiles/adapters/mesh bindings')
    pins += [fingerprint(Path(__file__)), fingerprint(Path(blink.__file__)), fingerprint(Path(anatomy.__file__))]
    guarded = {ref['path']: ref for ref in dependencies + pins + [fingerprint(body_path(x)) for x in sorted(clips)]
               + [fingerprint(ASSETS / 'guardian_fp_camera.json')]}
    out.mkdir(parents=True, exist_ok=False)
    # Freeze source index, alias decision, conversions and executed publishers.
    for i, path in enumerate([source_path, aliases_path] + [p.resolve() for p in args.conversion]
                             + [Path(__file__), Path(blink.__file__), Path(anatomy.__file__)]):
        anatomy.snapshot(path, out / 'audit_inputs' / (str(i) + '_' + path.name))
    pending = [(body_path(NEW_CLIP), candidates[NEW_CLIP]), (ASSETS / REGISTRIES[0], profile_bytes),
               (ASSETS / REGISTRIES[1], mesh_bytes)]
    pending += [(ASSETS / name, encode(revised[name])) for name in REGISTRIES[2:]]
    files = []
    for destination, payload in pending:
        destination = destination.resolve()
        relative = destination.relative_to(ASSETS.resolve())
        previous = anatomy.current_ref(destination)
        backup, staged = out / 'previous' / relative, out / 'staged' / relative
        if previous:
            anatomy.snapshot(destination, backup)
        write_new(staged, payload)
        files.append(dict(destination=str(destination), previous=previous, previous_absent=previous is None,
                          backup=fingerprint(backup) if previous else None, staged=fingerprint(staged),
                          candidate=payload_ref(destination, payload)))
    manifest = dict(schema=1, status='staged', created_UTC=datetime.now(timezone.utc).isoformat(),
                    asset_root=str(ASSETS.resolve()), tool=fingerprint(Path(__file__)),
                    transaction_helper=fingerprint(Path(anatomy.__file__)),
                    before_runtime_clips=13, before_action_profiles=15, runtime_clips=14, action_profiles=17,
                    added_actions=[25, 40], added_runtime_clips=[NEW_CLIP], aliases=alias_manifest['aliases'],
                    source_reference=fingerprint(source_path), owned_source_routes=list(routes.values()),
                    conversions=conversion_pins, raw_anatomical_audits=raw_audits, inputs=pins,
                    unchanged_inputs=list(guarded.values()), previous_closure=previous_closure,
                    changed_mesh_metadata_paths=changed_paths, files=files,
                    native_live_dispatch_verified=False, non_item_modifier_activation_verified=False,
                    new_actions_game_verified=False, complete_native_composition_verified=False,
                    source_Hand_quaternions_preserved=True, geometry_changed=False,
                    existing_thirteen_runtimes_changed=False, existing_four_FP_sockets_changed=False,
                    source_events_changed=False, source_files_modified=False, original_artist_BB_modified=False,
                    basic_action9_enabled=False,
                    boundary='Item-owned typed default inheritance is statically proved; native live dispatch and non-item modifier activation remain unverified. Source Hand and prop/socket rotation data are preserved despite any separate MC wrist geometry change.')
    path = out / 'stage_manifest.json'
    write_new(path, encode(manifest))
    return path


def validate_stage(path):
    manifest = read(path)
    need(manifest['schema'] == 1 and manifest['runtime_clips'] == 14 and manifest['action_profiles'] == 17
         and manifest['added_actions'] == [25, 40] and manifest['basic_action9_enabled'] is False, 'Unexpected additions manifest')
    need(Path(manifest['asset_root']).resolve() == ASSETS.resolve(), 'Publication belongs to another asset tree')
    expected = {body_path(NEW_CLIP)} | {(ASSETS / name).resolve() for name in REGISTRIES}
    need(len(manifest['files']) == 5 and {Path(row['destination']).resolve() for row in manifest['files']} == expected,
         'Addition destination set differs')
    for ref in manifest['unchanged_inputs']:
        checked(ref)
    staged = {}
    for row in manifest['files']:
        need(anatomy.current_ref(Path(row['destination'])) == row['previous'], 'Live target changed since staging')
        payload = checked(row['staged'])
        need(payload.resolve().is_relative_to((path.parent / 'staged').resolve()), 'Staged file escaped publication')
        need(payload_ref(Path(row['destination']), payload.read_bytes()) == row['candidate'], 'Staged candidate differs')
        if row['previous']:
            checked(row['backup'])
        staged[Path(row['destination']).name] = read(payload)
    p = next(row['candidate'] for row in manifest['files'] if Path(row['destination']).name == REGISTRIES[0])
    m = next(row['candidate'] for row in manifest['files'] if Path(row['destination']).name == REGISTRIES[1])
    need(len(staged[REGISTRIES[0]]['profiles']) == 17 and {row['action'] for row in staged[REGISTRIES[0]]['profiles']}
         == BEFORE_ACTIONS | {25, 40}, 'Staged actions differ')
    blink.closure(*(staged[name] for name in REGISTRIES), p, m)
    return manifest


def install(path):
    manifest = validate_stage(path)
    anatomy.install_files(manifest['files'], ASSETS)
    for ref in manifest['unchanged_inputs']:
        checked(ref)
    data = [read(ASSETS / name) for name in REGISTRIES]
    result, _ = blink.closure(*data, fingerprint(ASSETS / REGISTRIES[0]), fingerprint(ASSETS / REGISTRIES[1]))
    need(len(data[0]['profiles']) == 17 and len({row['clip'] for row in data[0]['profiles']}) == 14, 'Installed profile counts differ')
    need(len(list((ASSETS / 'guardian_animations/fp').glob('*.json'))) == 14, 'Installed runtime count differs')
    receipt = dict(schema=1, status='installed', stage_manifest=fingerprint(path),
                   installed=[fingerprint(Path(row['destination'])) for row in manifest['files']],
                   runtime_clips=14, action_profiles=17, added_actions=[25, 40], basic_action9_enabled=False,
                   existing_thirteen_runtimes_byte_unchanged=True, existing_four_FP_sockets_byte_unchanged=True,
                   all_31_mesh_dependency_closures_valid=True, all_four_FP_adapter_closures_valid=True,
                   closure=result, source_Hand_quaternions_preserved=True, geometry_changed=False,
                   native_live_dispatch_verified=False, non_item_modifier_activation_verified=False,
                   new_actions_game_verified=False, complete_native_composition_verified=False,
                   source_files_modified=False, original_artist_BB_modified=False, source_events_changed=False,
                   atomicity='Shared per-file atomic replacement, preflight drift checks and rollback; no global filesystem atomicity.')
    result_path = path.parent / 'installation_receipt.json'
    write_new(result_path, encode(receipt))
    return result_path


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--conversion', type=Path, action='append')
    parser.add_argument('--source-reference', type=Path)
    parser.add_argument('--alias-manifest', type=Path)
    parser.add_argument('--out', type=Path)
    parser.add_argument('--from-stage', type=Path)
    parser.add_argument('--install', action='store_true')
    args = parser.parse_args()
    if args.from_stage:
        need(not any((args.conversion, args.source_reference, args.alias_manifest, args.out)), 'Use --from-stage alone or with --install')
        path = args.from_stage.resolve()
    else:
        need(all((args.conversion, args.source_reference, args.alias_manifest, args.out)),
             '--conversion, --source-reference, --alias-manifest and fresh --out are required')
        path = stage(args)
    validate_stage(path)
    result = install(path) if args.install else path
    print(json.dumps(dict(result=str(result), installed=args.install, runtime_clips=14,
                          action_profiles=17, added_actions=[25, 40], basic_action9_enabled=False,
                          new_actions_game_verified=False)))


if __name__ == '__main__':
    main()
