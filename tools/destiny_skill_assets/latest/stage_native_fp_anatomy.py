"""Stage the accepted run6 anatomical FP bind/MC shoulder-width batch.

Default is read-only with respect to live assets. --install is explicit.
Every file is staged, fingerprinted and backed up before live mutation. File
replacement is atomic; the multi-file transaction has checked rollback rather
than a false claim of a filesystem-wide atomic commit. Existing artist BB files
and all previous socket resources are preserved.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import hashlib
import json
import os
from pathlib import Path
import shutil
import sys
import tempfile
from datetime import datetime, timezone

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path.insert(0, str(_project_path(ROOT / 'build/weapon-tools/python')))
import numpy as np
from scipy.spatial.transform import Rotation

ASSETS = _project_path(ROOT / 'src/main/resources/assets/destiny2mod')
RUN6 = _project_path(ROOT / 'art/first_person_edit_20261012/run6/export_index.json')
EXPECTED = {'80A8A606', '80A8A5A6', '80A8A5B8', '80A8A602', '80A8A5B6', '80A8A5C3',
            '80A8A5B3', '80A8A600', '80A8A5BC', '80A8A5A4', '80A8A59C', '80A8A59B'}
E = np.array([[0., -1., 0.], [0., 0., 1.], [-1., 0., 0.]])
HASHES = dict(chest=0xA2A652A3, leftArm=0xA22B23D1, rightArm=0x505F0217,
              leftForearm=0x04157A89, rightForearm=0xCD1D78A3,
              leftHand=0x67CB838C, rightHand=0xEA6B9DDE)
FINGERS = dict(left=dict(middle=0x9B74FBB0, index=0x0FAB2B51, pinky=0x7B86173C),
               right=dict(middle=0x96A11D62, index=0xF1C7B263, pinky=0x1F2F2FC2))


def need(value, message):
    if not value:
        raise ValueError(message)


def read(path):
    return json.loads(path.read_bytes())


def encode(value):
    return (json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + '\n').encode('utf-8')


def fingerprint(path):
    data = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def payload_ref(path, data):
    return dict(path=str(path.resolve()), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def checked(reference):
    path = _project_path(Path(reference['path']))
    need(fingerprint(path) == reference, 'Pinned input changed: ' + str(path))
    return path


def resource(name):
    need(name.startswith('destiny2mod:'), 'Unexpected resource namespace')
    relative = _project_path(Path(name.split(':', 1)[1]))
    result = (ASSETS / relative).resolve()
    need(result.is_relative_to(ASSETS.resolve()), 'Resource escaped owned asset tree')
    return result


def normalize(value):
    norm = np.linalg.norm(value, axis=-1, keepdims=True)
    need(float(norm.min()) > 1e-7, 'Degenerate anatomical reference')
    return value / norm


def project(value, axis):
    return normalize(value - axis * np.sum(value * axis, axis=-1, keepdims=True))


def lower_rotation(rows):
    return Rotation.from_quat(rows[:, 4:8]).as_matrix() @ Rotation.from_quat(rows[:, 8:12]).as_matrix()


def prop_overrides(paths, source_version):
    """Admit pinned decoded curves; the producer declares evidence/status.

    A curve uses the current eight-column wrist-relative socket schema and pins
    the old live OR new anatomical body whose lower frame it is relative to.
    No missing curve is replaced with guessed spin or a newly invented hold.
    """
    result = {}
    for index_path in paths or []:
        index = read(index_path)
        need(index['schema'] == 1 and index['status'] == 'native_fp_prop_rotation_overrides', 'Wrong prop override index')
        need(index['source_version'] == source_version, 'Prop source version differs')
        for row in index['bindings']:
            identity = ('fp', row['body_clip'], int(row['inventory_hash']), row['hand'])
            need(identity not in result, 'Duplicate native prop override')
            need(isinstance(row['native_prop_rotation_recovered'], bool) and isinstance(row['native_FP_prop_attachment_verified'], bool),
                 'Prop evidence status must be explicit booleans')
            need(row['driver'] in ('source_hand_bind_grip_MC_adapter', 'decoded_native_prop_rotation'), 'Unrecognized prop rotation driver')
            if row['driver'] == 'source_hand_bind_grip_MC_adapter':
                need(row['native_prop_rotation_recovered'] is False and row['native_FP_prop_attachment_verified'] is False,
                     'Static MC hand attachment cannot claim recovered original prop rotation/attachment')
            need(row['evidence'], 'Prop override requires pinned source evidence')
            for evidence in row['evidence']:
                checked(evidence)
            curve_path = checked(row['curve'])
            curve = read(curve_path)
            need(curve['space'] == 'MC_wrist_relative_blocks' and curve['body_clip'] == row['body_clip'] and curve['hand'] == row['hand'],
                 'Prop override space/body/hand differs')
            need(curve['source_version'] == source_version and curve['target_view'] == 'fp', 'Prop curve version/view differs')
            result[identity] = dict(row=row, curve=curve, curve_path=curve_path, index_path=index_path)
    return result


def inventory():
    profiles_path = ASSETS / 'guardian_fp_profiles.json'
    profiles = read(profiles_path)
    active = {}
    for profile in profiles['profiles']:
        name = profile['clip']
        path = ASSETS / 'guardian_animations' / (name + '.json')
        need(path.resolve().is_relative_to((ASSETS / 'guardian_animations').resolve()), 'Invalid profile path')
        runtime = read(path)
        need(profile['source_clip'] == runtime['source_clip'], 'Profile/source identity differs')
        need(profile['source_end_ticks'] == runtime['source_end_ticks'], 'Profile/source clock differs')
        active.setdefault(name, dict(path=path, runtime=runtime, actions=[]))['actions'].append(profile['action'])
    need({row['runtime']['source_clip'] for row in active.values()} == EXPECTED, 'Active twelve-clip inventory changed')
    other = []
    for path in sorted((ASSETS / 'guardian_animations').rglob('*.json')):
        name = path.relative_to(ASSETS / 'guardian_animations').with_suffix('').as_posix()
        if name in active:
            continue
        data = read(path)
        if data.get('target_view') == 'fp' or 'native_fp_schema' in data or name.startswith(('fp/', 'fp_base/')):
            other.append(fingerprint(path))
    legacy_renderer = _project_path(ROOT / 'src/main/java/com/atlanticpho/destiny2mod/client/render/armor/ArcFirstPersonRenderer.java')
    legacy_text = legacy_renderer.read_text(encoding='utf-8')
    legacy = []
    for name in ('chain_lightning_fp', 'hunter_blink_fp', 'skip_throw'):
        path = ASSETS / 'guardian_animations' / (name + '.json')
        need(name in legacy_text and path.exists(), 'Legacy FP consumer inventory changed: ' + name)
        legacy.append(dict(clip=name, resource=fingerprint(path), renderer=fingerprint(legacy_renderer),
                           owned_independent_FP=False, included_in_this_twelve_clip_retarget=False))
    return profiles_path, profiles, active, other, legacy


def audit_raw(candidate, previous, raw_path, origin):
    """Compare to accepted raw node transforms, not the old erroneous bind."""
    for key in ('source_clip', 'source_version', 'source_primary_sha256', 'source_end_ticks',
                'source_view', 'target_view', 'retarget_arm_constraint', 'all_arm_owner_lanes_accepted'):
        need(candidate[key] == previous[key], 'Source identity/clock changed: ' + key)
    need(candidate['native_fp_schema'] == 2 and candidate['anatomical_limb_geometry_bind'] is True,
         'Candidate lacks articulated anatomical bind')
    need(candidate['MC_shoulder_width_pixels'] == 12 and candidate['target_geometry']['policy'] == 'MC_centered_4_4_2_v1',
         'Candidate differs from accepted run6 MC proportions')
    need(fingerprint(raw_path)['sha256'] == candidate['source_primary_sha256'], 'Raw source hash differs')
    with np.load(raw_path) as data:
        bind = data['source_bind'].astype(float)
        poses = data['conditional_object_poses'].astype(float)
        names = data['name_hashes']
        targets = data['descriptor_output_targets']
        admitted = data['selected_primary_presence_scale_rotation_translation'].astype(bool)
        ticks = data['times_source_frames'].astype(float) * 20 / 30
    ids = {key: int(np.flatnonzero(names == value).item()) for key, value in HASHES.items()}
    controls = {int(target): i for i, target in enumerate(targets)}
    source_position = (poses[:, :, 4:7] - origin) @ E.T * 16
    bind_position = (bind[:, 4:7] - origin) @ E.T * 16
    body_left = normalize(E @ (bind[ids['leftArm'], 4:7] - bind[ids['rightArm'], 4:7]))
    center = (bind_position[ids['leftArm']] + bind_position[ids['rightArm']]) / 2
    need(admitted[:, controls[ids['chest']]].all(), 'Chest SRT is not accepted')

    def delta(i):
        return E @ Rotation.from_quat(poses[:, i, :4]).as_matrix() @ Rotation.from_quat(bind[i, :4]).as_matrix().T @ E.T

    errors = {}
    for side in ('left', 'right'):
        nodes = [ids[side + suffix] for suffix in ('Arm', 'Forearm', 'Hand')]
        need(admitted[:, [controls[i] for i in nodes]].all(), 'Unaccepted arm/Hand owner')
        rows = np.array(candidate['segment_frames'][side + 'Arm'], dtype=float)
        old = np.array(previous['segment_frames'][side + 'Arm'], dtype=float)
        need(rows.shape == old.shape == (len(ticks), 18), 'Frame layout/sample count changed')
        need(np.isfinite(rows).all(), 'Non-finite candidate frame')
        need(np.max(np.abs(rows[:, 0] - ticks)) < 1e-8 and np.array_equal(rows[:, 0], old[:, 0]), 'FP frame clock changed')
        ru = Rotation.from_quat(rows[:, 4:8]).as_matrix()
        rl = lower_rotation(rows)
        hand = rl @ Rotation.from_quat(rows[:, 14:18]).as_matrix()
        old_hand = lower_rotation(old) @ Rotation.from_quat(old[:, 14:18]).as_matrix()
        target_bind = bind_position[nodes[0]].copy()
        target_bind[0] = center[0] + (-6 if side == 'left' else 6)
        shoulder = source_position[:, nodes[0]] + delta(ids['chest']) @ (target_bind - bind_position[nodes[0]])
        raw_upper = source_position[:, nodes[1]] - source_position[:, nodes[0]]
        target = source_position[:, nodes[2]] - source_position[:, nodes[0]]
        lengths = np.array([np.linalg.norm(bind[b, 4:7] - bind[a, 4:7]) * 16 for a, b in zip(nodes, nodes[1:])])
        distance = np.linalg.norm(target, axis=1)
        ray = normalize(target)
        pole = project(raw_upper, ray)
        reach = np.clip(distance, abs(lengths[0] - lengths[1]) + 1e-6, lengths.sum() - 1e-6)
        along = (lengths[0] ** 2 - lengths[1] ** 2 + reach ** 2) / (2 * reach)
        upper = ray * along[:, None] + pole * np.sqrt(np.maximum(0, lengths[0] ** 2 - along ** 2))[:, None]
        lower = ray * reach[:, None] - upper
        elbow = rows[:, 1:4] + ru[:, :, 1] * rows[:, 12, None]
        wrist = elbow + rl[:, :, 1] * rows[:, 13, None]
        anatomy_error = 0.
        for i, child, rotation, direction in ((nodes[0], nodes[1], ru, upper), (nodes[1], nodes[2], rl, lower)):
            bind_y = normalize(E @ (bind[child, 4:7] - bind[i, 4:7]))
            bind_x = project(body_left, bind_y)
            axis_y = normalize(direction)
            axis_x = project(delta(i) @ bind_x, axis_y)
            expected = np.stack((axis_x, axis_y, np.cross(axis_x, axis_y)), axis=2)
            anatomy_error = max(anatomy_error, float(np.max(np.abs(rotation - expected))))
        finger_nodes = {key: int(np.flatnonzero(names == value).item()) for key, value in FINGERS[side].items()}
        need(admitted[:, [controls[i] for i in finger_nodes.values()]].all(), 'Unaccepted bind finger names')
        palm_y = normalize(E @ (bind[finger_nodes['middle'], 4:7] - bind[nodes[2], 4:7]))
        palm_x = project(E @ (bind[finger_nodes['index'], 4:7] - bind[finger_nodes['pinky'], 4:7]), palm_y)
        if palm_x[0] < 0:
            palm_x = -palm_x
        expected_hand = delta(nodes[2]) @ np.column_stack((palm_x, palm_y, np.cross(palm_x, palm_y)))
        error = dict(shoulder_pixels=float(np.max(np.abs(rows[:, 1:4] - shoulder))),
                     FK_pixels=float(max(np.max(np.abs(elbow - shoulder - upper)), np.max(np.abs(wrist - shoulder - upper - lower)))),
                     lengths_pixels=float(np.max(np.abs(rows[:, 12:14] - lengths))),
                     anatomical_frame=anatomy_error,
                     raw_Hand_world_R=float(np.max(np.abs(hand - expected_hand))),
                     previous_Hand_world_R=float(np.max(np.abs(hand - old_hand))),
                     maximum_source_wrist_reach_clamp_pixels=float(np.max(np.abs(distance - reach))))
        need(max(value for key, value in error.items() if key != 'maximum_source_wrist_reach_clamp_pixels') < 1e-6,
             'Raw anatomical/FK/Hand check failed: ' + side + ' ' + str(error))
        errors[side] = error
    return errors


def snapshot(path, target):
    target.parent.mkdir(parents=True, exist_ok=True)
    need(not target.exists(), 'Snapshot would overwrite an existing file')
    shutil.copy2(path, target)
    need(fingerprint(target)['sha256'] == fingerprint(path)['sha256'], 'Snapshot copy differs')


def stage(args):
    need(args.conversion, 'Provide both completed --conversion indexes')
    profiles_path, profiles, active, other_fp, legacy_fp = inventory()
    overrides = prop_overrides(args.prop_overrides, profiles['source_version'])
    out = args.out.resolve()
    need(not out.exists(), 'Use a fresh publication directory')
    references = read(args.reference_run6)
    run6_audit = args.reference_run6.parent / 'independent_run5_delta_audit.json'
    reference_audit = read(run6_audit)
    need(fingerprint(args.reference_run6) == reference_audit['current_export_index'], 'Accepted run6 export index changed')
    checked(reference_audit['inherited_raw_anatomical_audit'])
    accepted = {row['source_clip']: row for row in references['clips']}
    for row in accepted.values():
        checked(row['output'])
        checked(row['source_runtime'])
    conversions, raw_paths, pending, updates, checks = [], {}, {}, {}, []
    for index_path in args.conversion:
        index = read(index_path)
        conversions.append(fingerprint(index_path))
        need(index['arm_constraint'] == 'mc_two_bone' and index['hand_articulation'] and index['anatomical_limb_bind'],
             'Wrong conversion mode')
        need(index['MC_shoulder_width_pixels'] == 12, 'Wrong conversion shoulder width')
        origin = np.array(index['camera_provider']['local_matrix'])[:3, 3]
        for row in index['clips']:
            source = checked(row['runtime'])
            candidate = read(source)
            tag = candidate['source_clip']
            body = 'fp/' + source.stem
            need(body in active and body not in updates, 'Duplicate/uninstalled FP clip: ' + body)
            previous = active[body]['runtime']
            dst = active[body]['path']
            raw = checked(row['primary'])
            metrics = audit_raw(candidate, previous, raw, origin)
            if tag in accepted:
                reference = read(checked(accepted[tag]['source_runtime']))
                need(candidate['segment_frames'] == reference['segment_frames'], 'Accepted run6 B3/B6 pose changed')
            pending[dst] = source.read_bytes()
            raw_paths[tag] = raw
            updates[body] = dict(source=source, destination=dst, candidate=candidate, previous=previous,
                                 previous_ref=fingerprint(dst), new_ref=payload_ref(dst, pending[dst]),
                                 inventory_hash=row['route'].get('inventory_hash'))
            checks.append(dict(source_clip=tag, body_clip=body, raw_primary=fingerprint(raw), metrics=metrics,
                               accepted_run6_exact_match=tag in accepted))
    need({value['candidate']['source_clip'] for value in updates.values()} == EXPECTED, 'Both full ten-melee and two-grenade batches required')
    registry_path = ASSETS / 'guardian_skill_meshes.json'
    registry = read(registry_path)
    rebindings = {}
    socket_checks = []
    for binding in registry['bindings']:
        if binding['view'] != 'fp':
            continue
        body = updates[binding['body_clip']]
        need(body['inventory_hash'] is not None, 'FP prop lacks a proved skill inventory identity')
        need(binding['body_sha256'] == body['previous_ref']['sha256'], 'Previous FP body pin differs')
        previous_path = resource(binding['socket_curve'])
        previous_curve = read(previous_path)
        for field in ('mesh', 'texture'):
            need(fingerprint(resource(binding[field]))['sha256'] == binding[field + '_sha256'], 'FP ' + field + ' pin differs')
        need(fingerprint(previous_path)['sha256'] == binding['socket_sha256'], 'Previous FP socket pin differs')
        need(previous_curve['body_resource']['sha256'] == body['previous_ref']['sha256'], 'Previous socket body pin differs')
        hand = binding['hand']
        key = ('fp', binding['body_clip'], int(body['inventory_hash']), hand)
        override = overrides.get(key)
        old_rows = np.array(body['previous']['segment_frames'][hand + 'Arm'], dtype=float)
        new_rows = np.array(body['candidate']['segment_frames'][hand + 'Arm'], dtype=float)
        input_curve = override['curve'] if override else previous_curve
        frames = np.array(input_curve['frames'], dtype=float)
        need(frames.shape == (len(new_rows), 8) and np.allclose(frames[:, 0], new_rows[:, 0], atol=1e-8, rtol=0), 'Socket clock differs')
        need(np.isfinite(frames).all() and np.max(np.abs(np.linalg.norm(frames[:, 4:8], axis=1) - 1)) < 1e-6,
             'Invalid prop quaternion/offset')
        old_lower, new_lower = lower_rotation(old_rows), lower_rotation(new_rows)
        basis_ref = input_curve['body_resource']
        if basis_ref['sha256'] == body['previous_ref']['sha256']:
            basis_lower = old_lower
        else:
            need(override is not None and basis_ref['sha256'] == body['new_ref']['sha256'], 'Native prop curve uses an unknown body/lower frame')
            basis_lower = new_lower
        need(basis_ref['bytes'] in (body['previous_ref']['bytes'], body['new_ref']['bytes']), 'Prop basis body bytes differ')
        reframe = new_lower.transpose(0, 2, 1) @ basis_lower
        input_socket = Rotation.from_quat(frames[:, 4:8]).as_matrix()
        new_socket = reframe @ input_socket
        new_quat = Rotation.from_matrix(new_socket).as_quat()
        for i in range(1, len(new_quat)):
            if new_quat[i - 1] @ new_quat[i] < 0:
                new_quat[i] *= -1
        positions = (reframe @ frames[:, 1:4, None])[:, :, 0]
        world_R_error = float(np.max(np.abs(new_lower @ new_socket - basis_lower @ input_socket)))
        world_offset_error = float(np.max(np.abs((new_lower @ positions[:, :, None])[:, :, 0] - (basis_lower @ frames[:, 1:4, None])[:, :, 0])))
        need(max(world_R_error, world_offset_error) < 1e-6, 'Socket reframe changed admitted input world transform')
        curve = copy.deepcopy(input_curve)
        curve['frames'] = np.column_stack((frames[:, 0], positions, new_quat)).tolist()
        curve['body_resource'] = body['new_ref']
        curve['MC_anatomical_retarget'] = dict(parameter_origin='MC_adapter', previous_socket=fingerprint(previous_path),
            reference_run6=fingerprint(args.reference_run6), rotation_equation='newLower^T * inputBasisLower * inputSocketR',
            translation_equation='newLower^T * inputBasisLower * inputWristRelativeOffset',
            previous_socket_world_rotation_preserved=override is None,
            original_prop_rotation_recovered=override['row']['native_prop_rotation_recovered'] if override else False,
            original_FP_prop_attachment_verified=override['row']['native_FP_prop_attachment_verified'] if override else False,
            native_complete_composition_verified=False)
        if override:
            curve['native_prop_rotation_override'] = dict(index=fingerprint(override['index_path']),
                source_curve=fingerprint(override['curve_path']), evidence=override['row']['evidence'],
                driver=override['row']['driver'],
                native_prop_rotation_recovered=override['row']['native_prop_rotation_recovered'],
                native_FP_prop_attachment_verified=override['row']['native_FP_prop_attachment_verified'])
            if override['row']['driver'] == 'source_hand_bind_grip_MC_adapter':
                world_hand = new_lower @ Rotation.from_quat(new_rows[:, 14:18]).as_matrix()
                hand_relative = world_hand.transpose(0, 2, 1) @ (new_lower @ new_socket)
                grip_static_error = float(np.max(np.abs(hand_relative - hand_relative[0])))
                need(grip_static_error < 1e-6, 'MC source-Hand grip driver is not a static hand-relative rotation')
                curve['native_prop_rotation_override']['source_Hand_static_grip_error'] = grip_static_error
        suffix = '_anatomy_v3'
        stem = previous_path.stem.removesuffix('_hand_v2') + suffix
        curve_path = previous_path.with_name(stem + '.json')
        need(not curve_path.exists(), 'Preserve an existing anatomy socket; use a new reviewed revision')
        payload = encode(curve)
        pending[curve_path] = payload
        binding.update(body_sha256=body['new_ref']['sha256'], socket_curve='destiny2mod:' + curve_path.relative_to(ASSETS).as_posix(),
                       socket_sha256=hashlib.sha256(payload).hexdigest())
        binding['source_evidence']['MC_anatomical_limb_upgrade'] = dict(reference_run6=fingerprint(args.reference_run6),
            conversion_indexes=conversions, previous_body=body['previous_ref'], previous_socket=fingerprint(previous_path),
            native_prop_rotation_recovered=override['row']['native_prop_rotation_recovered'] if override else False,
            world_rotation_preserved_only=override is None)
        if override:
            binding['source_evidence']['native_FP_prop_rotation_override'] = curve['native_prop_rotation_override']
            binding['MC_FP_prop_rotation_driver'] = override['row']['driver']
        need(key not in rebindings, 'Duplicate FP prop identity')
        rebindings[key] = binding
        socket_checks.append(dict(body_clip=binding['body_clip'], hand=hand, previous=fingerprint(previous_path),
                                  new_resource=str(curve_path), world_rotation_error=world_R_error,
                                  world_wrist_offset_error_blocks=world_offset_error,
                                  previous_contact_world_R_preserved=override is None,
                                  driver=override['row']['driver'] if override else 'old_contact_world_R_preservation_only',
                                  actual_prop_rotation_recovered=override['row']['native_prop_rotation_recovered'] if override else False,
                                  native_FP_prop_attachment_verified=override['row']['native_FP_prop_attachment_verified'] if override else False))
    need(len(rebindings) == 4, 'Expected the existing four FP prop bindings')
    need(set(overrides).issubset(rebindings), 'Override refers to an unregistered FP prop identity')
    pending[registry_path] = encode(registry)
    registry_ref = payload_ref(registry_path, pending[registry_path])
    for filename in ('guardian_skill_grip_adapters.json', 'guardian_skill_shield_mounts.json'):
        path = ASSETS / filename
        adapter = read(path)
        count = 0
        for row in adapter['bindings']:
            key = row['key']
            identity = (key['view'], key['body_clip'], int(key['inventory_hash']), key['hand'])
            if identity not in rebindings:
                continue
            binding = rebindings[identity]
            row.update(body_sha256=binding['body_sha256'], socket_sha256=binding['socket_sha256'],
                       MC_FP_anatomical_bind_policy='Source anatomical bind + chest-transported12px shoulders; originalHand worldR retained')
            if 'socket_curve' in row:
                row['socket_curve'] = binding['socket_curve']
            count += 1
        need(count == (3 if 'grip' in filename else 1), 'FP adapter matching count differs')
        adapter['source_registry'] = registry_ref
        pending[path] = encode(adapter)
    # No live asset has been changed. Freeze complete inputs/backups and then
    # write the immutable stage manifest before --install can do any mutation.
    out.mkdir(parents=True, exist_ok=False)
    snapshot(_project_path(Path(__file__)), out / 'audit_inputs/stage_native_fp_anatomy.executed.py')
    for i, index in enumerate(args.conversion):
        snapshot(index, out / ('audit_inputs/conversion_' + str(i) + '.json'))
    for filename in ('export_index.json', 'independent_run5_delta_audit.json'):
        snapshot(args.reference_run6.parent / filename, out / 'audit_inputs/run6' / filename)
    inherited = checked(reference_audit['inherited_raw_anatomical_audit'])
    snapshot(inherited, out / 'audit_inputs/run5/independent_anatomical_audit.json')
    for tag, raw in raw_paths.items():
        snapshot(raw, out / 'audit_inputs/raw' / raw.name)
    for i, path in enumerate(args.prop_overrides or []):
        snapshot(path, out / ('audit_inputs/prop_overrides/index_' + str(i) + '.json'))
    for i, override in enumerate(overrides.values()):
        snapshot(override['curve_path'], out / ('audit_inputs/prop_overrides/curve_' + str(i) + '.json'))
        for j, evidence in enumerate(override['row']['evidence']):
            evidence_path = checked(evidence)
            snapshot(evidence_path, out / 'audit_inputs/prop_overrides' / ('evidence_' + str(i) + '_' + str(j) + '_' + evidence_path.name))
    for path in (profiles_path, ASSETS / 'guardian_fp_camera.json'):
        snapshot(path, out / 'audit_inputs/unchanged_live' / path.name)
    files = []
    for destination, payload in pending.items():
        destination = destination.resolve()
        need(destination.is_relative_to(ASSETS.resolve()), 'Publication escaped owned asset tree')
        relative = destination.relative_to(ASSETS)
        staged = out / 'staged' / relative
        staged.parent.mkdir(parents=True, exist_ok=True)
        staged.write_bytes(payload)
        previous = fingerprint(destination) if destination.exists() else None
        backup = out / 'previous' / relative
        if previous:
            snapshot(destination, backup)
        files.append(dict(destination=str(destination), previous=previous,
                          backup=fingerprint(backup) if previous else None, staged=fingerprint(staged),
                          candidate=payload_ref(destination, payload)))
    stage_data = dict(schema=1, status='staged', tool=fingerprint(_project_path(Path(__file__))), asset_root=str(ASSETS.resolve()),
        conversion_indexes=conversions, accepted_run6=fingerprint(args.reference_run6), run6_delta_audit=fingerprint(run6_audit),
        inventory=dict(active_unique_FP_clips=len(active), active_actions=len(profiles['profiles']),
                       profiles=fingerprint(profiles_path), other_FP_resources=other_fp,
                       legacy_FP_consumers=legacy_fp,
                       FP_base_locomotion_installed=False, clips=[dict(body_clip=k, actions=v['actions'], previous=fingerprint(v['path'])) for k, v in active.items()]),
        files=files, checks=checks, socket_checks=socket_checks, runtime_clips=len(updates), FP_props=len(rebindings),
        original_artist_BB_modified=False, old_socket_resources_modified=False, camera_modified=False,
        installed=False, actual_prop_rotation_recovered=all(row['actual_prop_rotation_recovered'] for row in socket_checks),
        FP_prop_rotations_recovered_count=sum(row['actual_prop_rotation_recovered'] for row in socket_checks),
        FP_source_hand_grip_adapters_count=sum(row['driver'] == 'source_hand_bind_grip_MC_adapter' for row in socket_checks),
        prop_override_indexes=[fingerprint(path) for path in args.prop_overrides or []], geometry_visual_review_required=True,
        complete_native_composition_verified=False, game_verified=False, full_skill_acceptance=False)
    manifest = out / 'stage_manifest.json'
    with manifest.open('x', encoding='utf-8') as stream:
        json.dump(stage_data, stream, ensure_ascii=False, indent=2, allow_nan=False)
        stream.write('\n')
    return manifest


def current_ref(path):
    return fingerprint(path) if path.exists() else None


def atomic_file(path, payload):
    path.parent.mkdir(parents=True, exist_ok=True)
    descriptor, temporary = tempfile.mkstemp(prefix='.' + path.name + '.fp-anatomy-', dir=path.parent)
    try:
        with os.fdopen(descriptor, 'wb') as stream:
            stream.write(payload)
            stream.flush()
            os.fsync(stream.fileno())
        os.replace(temporary, path)
    finally:
        if _project_path(Path(temporary)).exists():
            _project_path(Path(temporary)).unlink()


def install_files(files, asset_root, fail_after=None):
    """Atomic files + all-input preflight + rollback; not global atomicity."""
    asset_root = asset_root.resolve()
    for row in files:
        path = _project_path(Path(row['destination'])).resolve()
        need(path.is_relative_to(asset_root), 'Install target escaped asset root')
        need(current_ref(path) == row['previous'], 'Live target changed since staging: ' + str(path))
        checked(row['staged'])
        need(row['staged']['sha256'] == row['candidate']['sha256'] and row['staged']['bytes'] == row['candidate']['bytes'],
             'Staged payload differs from the declared candidate')
        if row['previous']:
            backup = checked(row['backup'])
            need(fingerprint(backup)['sha256'] == row['previous']['sha256'], 'Backup bytes differ from prior target')
    committed = []
    try:
        for row in files:
            path = _project_path(Path(row['destination']))
            need(current_ref(path) == row['previous'], 'Live target changed during transaction: ' + str(path))
            atomic_file(path, checked(row['staged']).read_bytes())
            committed.append(row)
            if fail_after is not None and len(committed) == fail_after:
                raise RuntimeError('Injected QA rollback fault')
        for row in files:
            need(fingerprint(_project_path(Path(row['destination']))) == row['candidate'], 'Installed bytes differ from staged candidate')
    except BaseException:
        rollback_failures = []
        for row in reversed(committed):
            path = _project_path(Path(row['destination']))
            try:
                need(current_ref(path) == row['candidate'], 'Concurrent external modification prevents safe rollback: ' + str(path))
                if row['previous']:
                    atomic_file(path, checked(row['backup']).read_bytes())
                else:
                    path.unlink()
            except BaseException as error:
                rollback_failures.append(str(error))
        if rollback_failures:
            raise RuntimeError('Manual recovery required; backups preserved: ' + '; '.join(rollback_failures))
        raise


def validate_stage(manifest_path):
    manifest = read(manifest_path)
    need(manifest['schema'] == 1 and manifest['runtime_clips'] == 12 and manifest['FP_props'] == 4, 'Incomplete stage manifest')
    need(_project_path(Path(manifest['asset_root'])).resolve() == ASSETS.resolve(), 'Stage belongs to another asset tree')
    need(len(manifest['files']) == 19, 'Expected twelve runtimes, four fresh sockets and three registries')
    actual_runtime = {_project_path(Path(row['destination'])).stem.removeprefix('native_245048_fp_').upper()
                      for row in manifest['files'] if _project_path(Path(row['destination'])).parent == ASSETS / 'guardian_animations/fp'}
    need(actual_runtime == EXPECTED, 'Stage runtime identities changed')
    for row in manifest['files']:
        destination = _project_path(Path(row['destination'])).resolve()
        staged = checked(row['staged'])
        need(destination.is_relative_to(ASSETS.resolve()) and staged.resolve().is_relative_to((manifest_path.parent / 'staged').resolve()),
             'Manifest target/staged path escaped publication scope')
        need(row['staged']['sha256'] == row['candidate']['sha256'] and row['staged']['bytes'] == row['candidate']['bytes'],
             'Candidate payload fingerprint differs')
        need(current_ref(destination) == row['previous'], 'Live target changed since staging: ' + str(destination))
        if row['previous']:
            checked(row['backup'])
    # Include non-mutated profile/camera inputs in the live drift guard.
    checked(manifest['inventory']['profiles'])
    saved_camera = manifest_path.parent / 'audit_inputs/unchanged_live/guardian_fp_camera.json'
    need(saved_camera.read_bytes() == (ASSETS / 'guardian_fp_camera.json').read_bytes(), 'Camera changed since staging')
    # Mesh/texture inputs are not installed, but remain part of every FP pin.
    registry_row = next(row for row in manifest['files'] if _project_path(Path(row['destination'])).name == 'guardian_skill_meshes.json')
    registry = read(checked(registry_row['staged']))
    for binding in registry['bindings']:
        if binding['view'] == 'fp':
            for field in ('mesh', 'texture'):
                need(fingerprint(resource(binding[field]))['sha256'] == binding[field + '_sha256'], 'Unchanged FP dependency drifted: ' + field)
    return manifest


def install(manifest_path):
    manifest = validate_stage(manifest_path)
    install_files(manifest['files'], ASSETS)
    receipt = dict(schema=1, status='installed', stage_manifest=fingerprint(manifest_path),
                   atomicity='Atomic per-file os.replace; checked multi-file rollback on failure, no global filesystem atomicity.',
                   installed=[fingerprint(_project_path(Path(row['destination']))) for row in manifest['files']],
                   runtime_clips=12, FP_props=4, game_verified=False,
                   actual_prop_rotation_recovered=manifest['actual_prop_rotation_recovered'],
                   FP_prop_rotations_recovered_count=manifest.get('FP_prop_rotations_recovered_count', 0),
                   FP_source_hand_grip_adapters_count=manifest.get('FP_source_hand_grip_adapters_count', 0),
                   original_artist_BB_modified=False, complete_native_composition_verified=False, full_skill_acceptance=False)
    path = manifest_path.parent / ('installation_' + datetime.now(timezone.utc).strftime('%Y%m%dT%H%M%S%fZ') + '.json')
    with path.open('x', encoding='utf-8') as stream:
        json.dump(receipt, stream, ensure_ascii=False, indent=2, allow_nan=False)
        stream.write('\n')
    return path


def self_test():
    """Exercise actual filesystem conflict/rollback/commit without live assets."""
    with tempfile.TemporaryDirectory(prefix='destiny-fp-anatomy-qa-') as folder:
        root = _project_path(Path(folder))
        assets = _project_path(root / 'assets')
        assets.mkdir()
        files = []
        for i, prior in enumerate((b'old arm', b'old registry', None)):
            dst = assets / (str(i) + '.json')
            stage_path = _project_path(root / ('stage' + str(i)))
            stage_path.write_bytes(b'new' + bytes([i]))
            if prior is not None:
                dst.write_bytes(prior)
                backup = _project_path(root / ('backup' + str(i)))
                backup.write_bytes(prior)
            files.append(dict(destination=str(dst), previous=current_ref(dst), staged=fingerprint(stage_path),
                              backup=fingerprint(backup) if prior is not None else None,
                              candidate=payload_ref(dst, stage_path.read_bytes())))
        try:
            install_files(files, assets, fail_after=3)
            raise AssertionError('Expected injected rollback fault')
        except RuntimeError as error:
            need(str(error) == 'Injected QA rollback fault', 'Unexpected rollback result')
        need(all(current_ref(_project_path(Path(row['destination']))) == row['previous'] for row in files), 'Rollback did not restore/remove every target')
        _project_path(Path(files[1]['destination'])).write_bytes(b'external edit')
        try:
            install_files(files, assets)
            raise AssertionError('Expected drift guard')
        except ValueError as error:
            need('changed since staging' in str(error), 'Unexpected drift result')
        need(_project_path(Path(files[0]['destination'])).read_bytes() == b'old arm' and not _project_path(Path(files[2]['destination'])).exists(), 'Drift guard performed partial install')
        _project_path(Path(files[1]['destination'])).write_bytes(b'old registry')
        install_files(files, assets)
        need(all(current_ref(_project_path(Path(row['destination']))) == row['candidate'] for row in files), 'Successful commit differs')
    print(json.dumps(dict(self_test='passed', checks=['rollback restores old files and removes new files',
          'external edit aborts before any write', 'successful commit matches every staged byte'], live_assets_touched=False)))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--conversion', type=Path, action='append')
    parser.add_argument('--reference-run6', type=Path, default=RUN6)
    parser.add_argument('--prop-overrides', type=Path, action='append', help='Pinned native_fp_prop_rotation_overrides index; no guessed rotation')
    parser.add_argument('--out', type=Path)
    parser.add_argument('--from-stage', type=Path, help='Previously staged stage_manifest.json; verifies before explicit install')
    parser.add_argument('--install', action='store_true')
    parser.add_argument('--self-test', action='store_true')
    args = parser.parse_args()
    if args.self_test:
        need(not args.install and not args.conversion and not args.from_stage, 'Self-test cannot install')
        self_test()
        return
    if args.from_stage:
        need(not args.conversion and not args.out and not args.prop_overrides, 'Use --from-stage without conversion/out/overrides')
        manifest_path = args.from_stage.resolve()
        validate_stage(manifest_path)
    else:
        need(args.out is not None, '--out is required for a fresh stage')
        manifest_path = stage(args)
    receipt = install(manifest_path) if args.install else manifest_path
    result = read(receipt)
    print(json.dumps(dict(receipt=str(receipt), installed=args.install,
                         actual_prop_rotation_recovered=result['actual_prop_rotation_recovered'],
                         FP_prop_rotations_recovered_count=result.get('FP_prop_rotations_recovered_count', 0),
                         FP_source_hand_grip_adapters_count=result.get('FP_source_hand_grip_adapters_count', 0))))


if __name__ == '__main__':
    main()
