#!/usr/bin/env python3
"""Stage and explicitly install one admitted Blink FP clip, preserving prior curves.

The prior fourteen action profiles / twelve runtimes are an exact precondition.
Only five destinations are eligible: A59E runtime, profiles, mesh registry and
the grip/shield source-registry pins. Stage inputs and previous bytes are frozen
before the shared drift-guarded, per-file atomic/rollback transaction is called.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import json
from pathlib import Path
import re
import sys
from datetime import datetime, timezone

sys.dont_write_bytecode = True
import stage_native_fp_anatomy as anatomy

ROOT = _project_path(Path(__file__)).resolve().parents[3]
ASSETS = _project_path(ROOT / 'src/main/resources/assets/destiny2mod')
BATCH = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010/held_grip_camera_20261012')
CLIP = 'fp/native_245048_fp_80a8a59e'
BEFORE_ACTIONS = {26, 49, 58, 59, 60, 61, 62, 63, 64, 65, 70, 71, 72, 73}
FP_PROP_CLIPS = {'fp/native_245048_fp_' + tag for tag in ('80a8a5b6', '80a8a5c3', '80a8a5b8', '80a8a5b3')}
REGISTRIES = ('guardian_fp_profiles.json', 'guardian_skill_meshes.json',
              'guardian_skill_grip_adapters.json', 'guardian_skill_shield_mounts.json')
need, read, encode = anatomy.need, anatomy.read, anatomy.encode
fingerprint, payload_ref, checked = anatomy.fingerprint, anatomy.payload_ref, anatomy.checked


def asset(resource):
    need(resource.startswith('destiny2mod:'), 'Foreign resource namespace')
    result = (ASSETS / resource.split(':', 1)[1]).resolve()
    need(result.is_relative_to(ASSETS.resolve()), 'Resource escaped assets')
    return result


def body_path(clip):
    result = (ASSETS / 'guardian_animations' / (clip + '.json')).resolve()
    need(result.is_relative_to((ASSETS / 'guardian_animations').resolve()), 'Clip path escaped animation root')
    return result


def closure(profiles, meshes, grip, shield, profile_ref, mesh_ref):
    """Check all 31 mesh closures plus the four active FP adapter closures."""
    need(len(meshes['bindings']) == 31, 'Expected 31 existing mesh bindings')
    refs, results, fp_rows = {}, [], []
    for i, row in enumerate(meshes['bindings']):
        dependencies = [('body', body_path(row['body_clip']), row['body_sha256']),
                        ('socket', asset(row['socket_curve']), row['socket_sha256'])]
        dependencies += [(key, asset(row[key]), row[key + '_sha256']) for key in ('mesh', 'texture')]
        found = {}
        for name, path, digest in dependencies:
            ref = fingerprint(path)
            need(ref['sha256'] == digest, 'Mesh binding pin differs: ' + str(i) + '/' + name)
            refs[str(path)] = ref
            found[name] = ref
        curve = read(_project_path(Path(found['socket']['path'])))
        need(curve['body_resource'] == found['body'], 'Socket body-resource pin differs: ' + str(i))
        for ckey, rkey in (('body_clip', 'body_clip'), ('hand', 'hand'), ('locator', 'locator'), ('target_view', 'view')):
            need(curve[ckey] == row[rkey], 'Socket binding identity differs: ' + str(i) + '/' + ckey)
        need(curve['space'] == 'MC_wrist_relative_blocks', 'Unexpected socket space')
        need(row['visible_start_ticks'] <= row['visible_end_ticks'] <= curve['source_end_ticks'] + 1e-8,
             'Visibility interval exceeds socket source time')
        if row['view'] == 'fp':
            body = read(_project_path(Path(found['body']['path'])))
            need(abs(curve['source_end_ticks'] - body['source_end_ticks']) < 1e-8, 'FP socket/body clock differs')
            need(row['body_clip'] in {x['clip'] for x in profiles['profiles']}, 'FP prop lacks an action profile')
            need(row['source_evidence']['independent_FP_contact_adapter']['profile_contract'] == profile_ref,
                 'FP profile-contract pin differs')
            fp_rows.append((i, row))
        results.append(dict(binding_index=i, view=row['view'], body_clip=row['body_clip'],
                            hand=row['hand'], locator=row['locator'], dependencies=found,
                            source_end_ticks=curve['source_end_ticks']))
    need({x['body_clip'] for _, x in fp_rows} == FP_PROP_CLIPS and len(fp_rows) == 4,
         'Expected exactly the four existing FP props')
    adapter_results = []
    for name, registry, count in (('grip', grip, 3), ('shield', shield, 1)):
        need(registry['source_registry'] == mesh_ref, name + ' source-registry pin differs')
        matches = [(i, x) for i, x in enumerate(registry['bindings']) if x['key']['view'] == 'fp']
        need(len(matches) == count, 'Unexpected FP ' + name + ' count')
        for i, adapter in matches:
            candidates = [x for _, x in fp_rows if x['body_clip'] == adapter['key']['body_clip']
                          and x['hand'] == adapter['key']['hand']]
            need(len(candidates) == 1, 'Adapter does not identify one FP mesh binding')
            mesh = candidates[0]
            for key in ('mesh', 'mesh_sha256', 'body_sha256', 'socket_sha256'):
                need(adapter[key] == mesh[key], 'FP adapter pin differs: ' + name + '/' + key)
            adapter_results.append(dict(registry=name, binding_index=i, key=adapter['key'],
                                        body_sha256=adapter['body_sha256'], socket_sha256=adapter['socket_sha256']))
    return dict(mesh_bindings=results, FP_adapters=adapter_results), list(refs.values())


def write_new(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open('xb') as stream:
        stream.write(data)


def stage(conversion, out):
    need(not out.exists(), 'Publication output must be a fresh directory')
    need(not body_path(CLIP).exists(), 'Blink FP runtime is already present')
    live = {name: read(ASSETS / name) for name in REGISTRIES}
    profiles, meshes, grip, shield = (live[name] for name in REGISTRIES)
    need(len(profiles['profiles']) == 14 and {x['action'] for x in profiles['profiles']} == BEFORE_ACTIONS,
         'Expected fourteen prior action profiles without Blink')
    clips = {x['clip'] for x in profiles['profiles']}
    need(len(clips) == 12 and {_project_path(Path(x)).stem.removeprefix('native_245048_fp_').upper() for x in clips} == anatomy.EXPECTED,
         'Prior independent FP clip set differs')
    need({x.resolve() for x in (ASSETS / 'guardian_animations/fp').glob('*.json')} == {body_path(x) for x in clips},
         'FP directory is not the expected twelve-runtime set')
    before_runtime = [fingerprint(body_path(x)) for x in sorted(clips)]
    before_profile_ref = fingerprint(ASSETS / REGISTRIES[0])
    before_mesh_ref = fingerprint(ASSETS / REGISTRIES[1])
    before_closure, dependencies = closure(profiles, meshes, grip, shield, before_profile_ref, before_mesh_ref)

    index_path = conversion.resolve()
    index = read(index_path)
    need(index['arm_constraint'] == 'mc_two_bone' and index['hand_articulation'] is True
         and index['anatomical_limb_bind'] is True and index['MC_shoulder_width_pixels'] == 12,
         'Blink conversion is not the accepted anatomical mode')
    need(len(index['clips']) == 1, 'Blink conversion must contain one clip')
    row = index['clips'][0]
    source_runtime, source_primary = checked(row['runtime']), checked(row['primary'])
    source_contract = checked(index['contract'])
    source_profile = read(source_contract)
    need(source_profile['profiles'] == [dict(clip=CLIP, source_clip='80A8A59E',
          source_end_ticks=23.333333333333332, all_arm_owner_lanes_accepted=True, action=42)], 'Blink profile identity differs')
    for key in profiles.keys() - {'profiles'}:
        need(profiles[key] == source_profile[key], 'Blink profile contract differs from installed contract: ' + key)
    candidate = read(source_runtime)
    need(candidate['source_clip'] == '80A8A59E' and candidate['source_view'] == 'inventory_owned_first_person',
         'Blink runtime is not the owned independent FP clip')
    route = row['route']
    need(route['action_key'] == '18057C7B' and route['fp_selector']['selector_index'] == 10
         and route['fp_selector']['type'] == 1 and route['fp_bank']['row'] == 10
         and route['candidate']['clip'] == '80A8A59E', 'Blink exact selector/source route differs')
    need({int(x) for x in route['family_inventory_hashes']} == {95544329, 1237488984}, 'Blink owned family differs')
    origin = anatomy.np.array(index['camera_provider']['local_matrix'])[:3, 3]
    raw_metrics = anatomy.audit_raw(candidate, candidate, source_primary, origin)
    java = _project_path(ROOT / 'src/main/java/com/example/destiny2mod/client/animation/NativeGuardianFPAssets.java')
    if not java.exists():
        hits = list((_project_path(ROOT / 'src/main/java')).rglob('NativeGuardianFPAssets.java'))
        need(len(hits) == 1, 'Cannot uniquely locate existing FP asset loader')
        java = hits[0]
    java_text = java.read_text(encoding='utf-8')
    need(re.search(r'Set\.of\([^)]*\bHUNTER_BLINK\b', java_text) is not None,
         'Existing Java FP whitelist does not contain HUNTER_BLINK; publisher does not edit Java')

    revised = copy.deepcopy(live)
    revised[REGISTRIES[0]]['profiles'].append(copy.deepcopy(source_profile['profiles'][0]))
    profile_bytes = encode(revised[REGISTRIES[0]])
    profile_ref = payload_ref(ASSETS / REGISTRIES[0], profile_bytes)
    metadata_paths = []
    for i, mesh in enumerate(revised[REGISTRIES[1]]['bindings']):
        if mesh['view'] == 'fp':
            mesh['source_evidence']['independent_FP_contact_adapter']['profile_contract'] = profile_ref
            metadata_paths.append('$.bindings[' + str(i) + '].source_evidence.independent_FP_contact_adapter.profile_contract')
    mesh_bytes = encode(revised[REGISTRIES[1]])
    mesh_ref = payload_ref(ASSETS / REGISTRIES[1], mesh_bytes)
    for name in REGISTRIES[2:]:
        revised[name]['source_registry'] = mesh_ref
    # Prove the semantic edits are limited to the declared append and pins.
    restored = copy.deepcopy(revised)
    restored[REGISTRIES[0]]['profiles'].pop()
    for i, mesh in enumerate(restored[REGISTRIES[1]]['bindings']):
        if mesh['view'] == 'fp':
            mesh['source_evidence']['independent_FP_contact_adapter']['profile_contract'] = before_profile_ref
    for name in REGISTRIES[2:]:
        restored[name]['source_registry'] = before_mesh_ref
    need(restored == live, 'Undeclared registry/profile semantic edit')

    inputs = [fingerprint(index_path), fingerprint(source_runtime), fingerprint(source_primary),
              fingerprint(source_contract), fingerprint(checked(index['decoded'])), fingerprint(java),
              fingerprint(_project_path(Path(__file__))), fingerprint(_project_path(Path(anatomy.__file__)))]
    if 'blockbench' in index:
        inputs.append(fingerprint(checked(index['blockbench'])))
    # These immutable references cover prior runtimes, all mesh/texture/socket
    # dependencies, camera and the unchanged Java whitelist / source artifacts.
    guards = {x['path']: x for x in inputs + dependencies + before_runtime
              + [fingerprint(ASSETS / 'guardian_fp_camera.json')]}
    out.mkdir(parents=True, exist_ok=False)
    for i, ref in enumerate(inputs):
        anatomy.snapshot(_project_path(Path(ref['path'])), out / 'audit_inputs' / (str(i) + '_' + _project_path(Path(ref['path'])).name))
    pending = [(body_path(CLIP), source_runtime.read_bytes()),
               (ASSETS / REGISTRIES[0], profile_bytes), (ASSETS / REGISTRIES[1], mesh_bytes)]
    pending += [(ASSETS / name, encode(revised[name])) for name in REGISTRIES[2:]]
    files = []
    for destination, payload in pending:
        destination = destination.resolve()
        rel = destination.relative_to(ASSETS.resolve())
        previous = anatomy.current_ref(destination)
        backup = out / 'previous' / rel
        if previous:
            anatomy.snapshot(destination, backup)
        staged = out / 'staged' / rel
        write_new(staged, payload)
        files.append(dict(destination=str(destination), previous=previous,
                          previous_absent=previous is None,
                          backup=fingerprint(backup) if previous else None,
                          staged=fingerprint(staged), candidate=payload_ref(destination, payload)))
    manifest = dict(schema=1, status='staged', created_UTC=datetime.now(timezone.utc).isoformat(),
                    tool=fingerprint(_project_path(Path(__file__))), transaction_helper=fingerprint(_project_path(Path(anatomy.__file__))),
                    asset_root=str(ASSETS.resolve()), inputs=inputs, unchanged_inputs=list(guards.values()),
                    before_runtime_clips=12, before_action_profiles=14, runtime_clips=13, action_profiles=15,
                    new_action=42, new_clip=CLIP, new_runtime_source=fingerprint(source_runtime),
                    owned_source_route=route, raw_anatomical_audit=raw_metrics,
                    source_camera_origin=origin.tolist(), native_camera_dispatch_verified=False,
                    source_events_changed=False, existing_twelve_runtimes_changed=False,
                    existing_four_FP_sockets_changed=False, previous_closure=before_closure,
                    changed_mesh_metadata_paths=metadata_paths, files=files,
                    backup_policy='Four existing destination byte backups; new runtime records previous_absent=true.',
                    original_artist_BB_modified=False, source_files_modified=False,
                    Blink_game_verified=False, complete_native_composition_verified=False,
                    remaining_active_FP_gaps=['chain_lightning/action40', 'basic_PUNCH/action9', 'combination_PUNCH/action25'])
    path = out / 'stage_manifest.json'
    write_new(path, encode(manifest))
    return path


def validate_stage(path):
    manifest = read(path)
    need(manifest['schema'] == 1 and manifest['runtime_clips'] == 13 and manifest['action_profiles'] == 15,
         'Wrong Blink publication manifest')
    need(_project_path(Path(manifest['asset_root'])).resolve() == ASSETS.resolve(), 'Publication belongs to another asset root')
    expected = {body_path(CLIP)} | {(ASSETS / x).resolve() for x in REGISTRIES}
    need(len(manifest['files']) == 5 and {_project_path(Path(x['destination'])).resolve() for x in manifest['files']} == expected,
         'Blink publication destination set differs')
    for ref in manifest['unchanged_inputs']:
        checked(ref)
    for row in manifest['files']:
        need(anatomy.current_ref(_project_path(Path(row['destination']))) == row['previous'], 'Live destination changed since staging')
        need(checked(row['staged']).resolve().is_relative_to((path.parent / 'staged').resolve()), 'Staged path escaped output')
        need(row['candidate'] == payload_ref(_project_path(Path(row['destination'])), checked(row['staged']).read_bytes()), 'Candidate fingerprint differs')
        if row['previous']:
            checked(row['backup'])
    # Previous closure was checked against live bytes; candidate curves are
    # unchanged and only the new profile/registry refs need virtual checking.
    staged = {_project_path(Path(x['destination'])).name: read(checked(x['staged'])) for x in manifest['files']}
    need(len(staged[REGISTRIES[0]]['profiles']) == 15, 'Staged profile count differs')
    p = next(x['candidate'] for x in manifest['files'] if _project_path(Path(x['destination'])).name == REGISTRIES[0])
    m = next(x['candidate'] for x in manifest['files'] if _project_path(Path(x['destination'])).name == REGISTRIES[1])
    closure(staged[REGISTRIES[0]], staged[REGISTRIES[1]], staged[REGISTRIES[2]], staged[REGISTRIES[3]], p, m)
    return manifest


def install(path):
    manifest = validate_stage(path)
    anatomy.install_files(manifest['files'], ASSETS)
    for ref in manifest['unchanged_inputs']:
        checked(ref)
    p, m, g, s = (read(ASSETS / name) for name in REGISTRIES)
    result, _ = closure(p, m, g, s, fingerprint(ASSETS / REGISTRIES[0]), fingerprint(ASSETS / REGISTRIES[1]))
    need(len(p['profiles']) == 15 and len({x['clip'] for x in p['profiles']}) == 13, 'Installed profile counts differ')
    need(len(list((ASSETS / 'guardian_animations/fp').glob('*.json'))) == 13, 'Installed FP runtime count differs')
    receipt = dict(schema=1, status='installed', stage_manifest=fingerprint(path),
                   installed=[fingerprint(_project_path(Path(x['destination']))) for x in manifest['files']],
                   runtime_clips=13, action_profiles=15, independent_FP_source_clips=13,
                   Blink_action=42, Blink_source_clip='80A8A59E', Blink_game_verified=False,
                   existing_twelve_runtimes_byte_unchanged=True, existing_four_FP_sockets_byte_unchanged=True,
                   all_31_mesh_dependency_closures_valid=True, all_four_FP_adapter_closures_valid=True,
                   closure=result, original_artist_BB_modified=False, source_files_modified=False,
                   source_events_changed=False, complete_native_composition_verified=False,
                   atomicity='Atomic per-file replacement, complete preflight and rollback on failure; no global filesystem atomicity.',
                   remaining_active_FP_gaps=manifest['remaining_active_FP_gaps'])
    receipt_path = path.parent / 'installation_receipt.json'
    write_new(receipt_path, encode(receipt))
    return receipt_path


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--conversion', type=Path)
    parser.add_argument('--out', type=Path)
    parser.add_argument('--from-stage', type=Path)
    parser.add_argument('--install', action='store_true')
    args = parser.parse_args()
    if args.from_stage:
        need(args.conversion is None and args.out is None, 'Use --from-stage without conversion/out')
        manifest = args.from_stage.resolve()
        validate_stage(manifest)
    else:
        need(args.conversion is not None and args.out is not None, '--conversion and fresh --out are required')
        manifest = stage(args.conversion, args.out.resolve())
    result = install(manifest) if args.install else manifest
    print(json.dumps(dict(result=str(result), installed=args.install, runtime_clips=13,
                          action_profiles=15, Blink_game_verified=False)))


if __name__ == '__main__':
    main()
