"""Stage current Marksman primary poses on the existing MC third-person target.

Pure NumPy/SciPy conversion only. This adapts the body subset of the existing
connected emote/sword retarget; it never imports or runs a native decoder.
Source view identity, complete pose composition, events and gameplay stay open.
Every output directory must be new. Existing artist and production files are read-only.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
from decimal import Decimal
import hashlib
import json
import math
from pathlib import Path
import struct
import sys
import uuid
import warnings

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path.insert(0, str(_project_path(ROOT / 'build/weapon-tools/python')))
import numpy as np
from scipy.spatial.transform import Rotation

SOURCE = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010')
DEFAULT_OUT = SOURCE / 'marksman_tp_candidate'
TEMPLATE = _project_path(ROOT / 'art/guardian_animations/all_clips_20260921/original/guardian_third_person.bbmodel')
SHARED_SKELETON = _project_path(Path('E:/A1/mobility/emotes/source/raw/80C3ABDE.bin'))
BLOCKBENCH_ASAR = _project_path(Path('E:/Program Files/Blockbench/resources/app.asar'))
BLOCKBENCH_ASAR_SHA = '159f00351e2a23f119628fac37693b2e2e60ec150fef207cdf76d5f1a14b5ba6'
BLOCKBENCH_BUNDLE_SHA = '71d71f1b14b22d20a32aeb29f21bf532f90f44e90fbfd3d42241f6912013a642'
SKELETON_SHA = '42d7fb1cccf93d1141fb5ecbd1e64bb4320656d25a1b280d9824cff8373a8afc'
LOCKS = {
    'current_primary_solver_followup/current_primary_solver_index.json': '55630c0e641c775313a65f4c00257af6773c84a2bd9fbe15e8b8f48402848ed7',
    'raw/80C3ABDE.bin': SKELETON_SHA,
}
PROJECT_LOCKS = {
    'build/current-hunter-dodge-source-20261011/marksman_source_binding_contract.json': 'fcde7617447bfaa0d5bde28c0983242376749a87e934ee31e47a352475f518d9',
    'art/guardian_animations/all_clips_20260921/original/guardian_third_person.bbmodel': '2697ad42cfc367c84f06a123d4012ce08b130d9403e2edd96aaaadcd941a74a7',
    'tools/mobility/export_emote_tracks.py': '5be6e13c633e7e6e6b9fa6c69b35305d3e68f09273eb3ebc607e807703e937d6',
    'tools/guardian_blockbench.py': '234e3e8e8c84003c6389a7912571a3047cf07bf444636911e01255a186698df6',
    'tools/guardian_export_all.py': 'a7b10d0832828ecacbdeb9481f22b4f5ccd727973be94043c0c71c669dbae827',
    'src/main/java/com/atlanticpho/destiny2mod/client/animation/GuardianMotionClips.java': '7fbbb1216f54c53410ed75ecfa6bfccd09a77dbf94dd3068f5b12ccb90cf872d',
}
HISTORICAL_REFERENCES = {
    'tools/weapon_pipeline/source_sword_motion.py': '1a005b472d5baf026d6d5cae703d3dacdf8719cdc36bb696774c230058879bb8',
}
TAGS = {'80A8A9F9', '80A8AA48', '80A8AA4A', '80A8AA4F', '80A8AA50', '80A8AADC',
        '80A8AAE0', '80A8AAE1', '80A8AAF1', '80A8AD90', '80A8AD92', '80A8ADC6'}
# Existing MC host-role names, not newly admitted source human-readable strings.
ROLE_HASHES = {
    'pelvis': '6EBAC0C7', 'chest': 'A2A652A3', 'head': '40D6927E',
    'leftArm': 'A22B23D1', 'rightArm': '505F0217',
    'leftForearm': '04157A89', 'rightForearm': 'CD1D78A3',
    'leftHand': '67CB838C', 'rightHand': 'EA6B9DDE',
    'leftLeg': '09AF5D69', 'rightLeg': '8CD20F9F',
    'leftCalf': '1B4DB135', 'rightCalf': '3F4AD48B',
    'leftFoot': '5D508B0F', 'rightFoot': '5DE0B9B9',
}
LIMBS = {'leftArm': ('leftForearm', 'leftHand'), 'rightArm': ('rightForearm', 'rightHand'),
         'leftLeg': ('leftCalf', 'leftFoot'), 'rightLeg': ('rightCalf', 'rightFoot')}
PIVOTS = {k: np.array(v, dtype=float) for k, v in {
    'torso': [0, 0, 0], 'head': [0, 0, 0], 'leftArm': [5, 2, 0],
    'rightArm': [-5, 2, 0], 'leftLeg': [1.9, 12, 0], 'rightLeg': [-1.9, 12, 0]}.items()}
C = np.array([[0., 1., 0.], [0., 0., -1.], [-1., 0., 0.]])


def sha(path):
    return hashlib.sha256(_project_path(Path(path)).read_bytes()).hexdigest()


def require(condition, message):
    if not condition:
        raise ValueError(message)


def save(path, value):
    with path.open('x', encoding='utf8') as stream:
        json.dump(value, stream, ensure_ascii=False, allow_nan=False, separators=(',', ':'))
        stream.write('\n')


def uid(name):
    return str(uuid.uuid5(uuid.NAMESPACE_URL, 'destiny2/245048/conditional-target-tp/' + name))


def blockbench_codec_evidence():
    """Read the installed, fingerprint-locked loader; do not execute its code."""
    raw = BLOCKBENCH_ASAR.read_bytes()
    require(hashlib.sha256(raw).hexdigest() == BLOCKBENCH_ASAR_SHA, 'Installed Blockbench changed')
    header = json.loads(raw[16:16 + struct.unpack_from('<I', raw, 12)[0]])
    entry = header['files']['dist']['files']['bundle.js']
    offset = 8 + struct.unpack_from('<I', raw, 4)[0] + int(entry['offset'])
    bundle = raw[offset:offset + entry['size']]
    require(hashlib.sha256(bundle).hexdigest() == BLOCKBENCH_BUNDLE_SHA, 'Installed Blockbench bundle changed')
    text = bundle.decode('utf8')
    ranges = [('legacy_project_migration', 'function w6(', '}var Hr=new Codec('),
              ('numeric_literal_grammar_and_inversion', 'var hne=', 'function bne('),
              ('numeric_inversion', 'function gl(', 'function bne('),
              ('actual_bone_animator_display', 'displayRotation(e,t=1)', 'displayScale(e,t=1)')]
    snippets = []
    for label, start_pattern, end_pattern in ranges:
        start = text.index(start_pattern)
        end = text.index(end_pattern, start)
        if label == 'legacy_project_migration':
            end += 1
        snippet = text[start:end]
        snippets.append(dict(name=label, bundle_character_offset=start,
            bundle_utf8_byte_offset=len(text[:start].encode('utf8')), text=snippet,
            sha256=hashlib.sha256(snippet.encode('utf8')).hexdigest()))
    require('to.compare(i.meta.format_version,"<","5.0")' in snippets[0]['text']
        and '(a.channel=="position"||a.channel=="rotation")&&o.x&&(o.x=gl(o.x))' in snippets[0]['text']
        and 'a.channel=="rotation"&&o.y&&(o.y=gl(o.y))' in snippets[0]['text'], 'Legacy animation migration changed')
    require('var hne=/^-?\\d+(\\.\\d+f?)?$/;' in snippets[1]['text'], 'Blockbench numeric-string grammar changed')
    return dict(installed_asar_path=str(BLOCKBENCH_ASAR), installed_asar_sha256=BLOCKBENCH_ASAR_SHA,
        bundle_path='dist/bundle.js', bundle_asar_byte_offset=offset,
        bundle_bytes=len(bundle), bundle_sha256=BLOCKBENCH_BUNDLE_SHA, snippets=snippets,
        policy='Keep the 4.10 template and its 53 legacy animations untouched. Encode only new numeric keys with the inverse pre-5 loader migration: position X negated, rotation X/Y negated. The loader then recovers the unchanged target runtime values. This is file-version serialization, not a source coordinate transform or mirror.',
        numeric_string_policy='Expand the shortest round-trip float representation into plain decimal, without rounding. The installed hne/gne numeric-string grammar rejects scientific notation; gl then treats its exponent sign as a Molang operation. No coordinate value is clamped or adjusted.',
        expected_pose_policy='Independent target-runtime FK is unchanged; no captured Blockbench pose is used as an expected input.')


def blockbench_number(value):
    # Pre-5 gl() numeric recognition accepts plain decimal but not e notation.
    # Decimal expansion preserves the exact float round trip, including small
    # nonzero values; it changes only the file encoding, not target FK values.
    text = format(Decimal(str(value)), 'f')
    require('e' not in text.lower() and float(text) == value, 'Blockbench decimal encoding changes a value')
    return text


def angles(matrix):
    with warnings.catch_warnings(record=True) as messages:
        warnings.simplefilter('always')
        e = np.unwrap(Rotation.from_matrix(matrix).as_euler('xyz'), axis=0)
    error = float(np.max(np.abs(Rotation.from_euler('xyz', e).as_matrix() - matrix)))
    require(error < 2e-6, 'Euler decomposition changes the target rotation')
    return np.rad2deg(e), error, len(messages)


def align(reference, direction):
    lengths = np.linalg.norm(direction, axis=1)
    require(float(lengths.min()) > 1e-7, 'Cannot infer segment direction from a zero-length segment')
    y = direction / lengths[:, None]
    x = reference[:, :, 0] - y * np.sum(reference[:, :, 0] * y, axis=1)[:, None]
    fallback = np.linalg.norm(x, axis=1) < 1e-6
    # Same alternate source reference axis as the existing emote/sword adapter.
    x[fallback] = reference[fallback, :, 2] - y[fallback] * np.sum(reference[fallback, :, 2] * y[fallback], axis=1)[:, None]
    require(float(np.linalg.norm(x, axis=1).min()) > 1e-7, 'Both reference twist axes are degenerate')
    x /= np.linalg.norm(x, axis=1)[:, None]
    return np.stack((x, y, np.cross(x, y)), axis=2), int(fallback.sum())


def retarget_body(poses, bind, ids, times):
    """Audited body subset of source_sword_motion.retarget, no weapon guess."""
    def mapped(role):
        i = ids[role]
        return C @ Rotation.from_quat(poses[:, i, :4]).as_matrix() @ Rotation.from_quat(bind[i, :4]).as_matrix().T @ C.T
    pelvis_r, chest_r = mapped('pelvis'), mapped('chest')
    pelvis_bind = bind[ids['pelvis'], 4:7]
    require(pelvis_bind[2] > 1e-6, 'Invalid source bind height for the existing MC proportion adapter')
    unit = 12. / float(pelvis_bind[2])
    root_horizontal = poses[:, 0, 4:7].copy()
    root_horizontal[:, 2] = 0
    hip = (poses[:, ids['pelvis'], 4:7] - root_horizontal - pelvis_bind) @ C.T * unit + [0, 12, 0]
    torso = hip - pelvis_r @ np.array([0., 12, 0])
    waist = torso + pelvis_r @ np.array([0., 6, 0])
    positions = {'torso': torso, 'head': waist + chest_r @ np.array([0., -6, 0])}
    for part in ('leftArm', 'rightArm'):
        positions[part] = waist + chest_r @ (PIVOTS[part] - [0, 6, 0])
    for part in ('leftLeg', 'rightLeg'):
        positions[part] = hip + pelvis_r @ (PIVOTS[part] - [0, 12, 0])
    rotations = {'torso': pelvis_r, 'head': mapped('head')}
    joints = {'torso': pelvis_r.transpose(0, 2, 1) @ chest_r}
    direction_errors, fallback_count = {}, 0
    for part, (child, end) in LIMBS.items():
        upper = (poses[:, ids[child], 4:7] - poses[:, ids[part], 4:7]) @ C.T
        lower = (poses[:, ids[end], 4:7] - poses[:, ids[child], 4:7]) @ C.T
        rotations[part], fallback = align(mapped(part), upper)
        lower_r, fallback2 = align(mapped(child), lower)
        fallback_count += fallback + fallback2
        joints[part] = rotations[part].transpose(0, 2, 1) @ lower_r
        error = float(np.max(np.abs((rotations[part] @ joints[part])[:, :, 1] - lower / np.linalg.norm(lower, axis=1)[:, None])))
        require(error < 1e-6, 'Target lower-segment direction differs from source')
        direction_errors[part] = error
    tracks, euler_errors, gimbal_warnings = {}, [], 0
    def put(key, values):
        tracks[key] = np.column_stack((times, values)).tolist()
    for part in PIVOTS:
        put(part + '.position', positions[part] - PIVOTS[part])
        e, error, warning_count = angles(rotations[part])
        put(part + '.rotation', e)
        euler_errors.append(error)
        gimbal_warnings += warning_count
        if part in joints:
            e, error, warning_count = angles(joints[part])
            put(part + '.joint_rotation', e)
            euler_errors.append(error)
            gimbal_warnings += warning_count
            direction = joints[part][:, :, 1]
            put(part + '.bend', np.column_stack((np.rad2deg(np.unwrap(np.arctan2(direction[:, 0], direction[:, 2]))),
                np.rad2deg(np.arccos(np.clip(direction[:, 1], -1, 1))), np.zeros(len(times)))))
    put('body.bend', np.zeros((len(times), 3)))
    return tracks, dict(display_pixels_per_source_unit=unit, upper_twist_reference_fallbacks=fallback_count,
        lower_segment_direction_max_abs_error=direction_errors, euler_matrix_max_abs_error=max(euler_errors),
        euler_gimbal_warnings=gimbal_warnings, source_root_translation_variation=float(np.ptp(poses[:, 0, 4:7], axis=0).max()))


def target_groups(template, allow_weapon_socket=False):
    result = {}
    def visit(nodes, parent=None):
        for node in nodes:
            if isinstance(node, dict):
                require(node['name'] not in result, 'Duplicate target group name')
                result[node['name']] = dict(node=node, parent=parent)
                visit(node.get('children', []), node['name'])
    visit(template['outliner'])
    expected = {'rig', 'head', 'torso', 'body__bend', 'leftArm', 'rightArm', 'leftLeg', 'rightLeg',
                'leftArm__bend', 'rightArm__bend', 'leftLeg__bend', 'rightLeg__bend'}
    if allow_weapon_socket and 'weapon' in result:
        require(result['weapon']['parent']=='rightArm__bend' and not result['weapon']['node'].get('children'), 'Unexpected editable weapon locator')
        expected.add('weapon')
    require(set(result) == expected, 'Target template group contract changed')
    return result


def blockbench_animation(name, clip, groups):
    animators = {}
    for track, frames in clip['tracks'].items():
        bone, kind = track.split('.')
        if kind == 'bend':
            continue  # Skin-only bend is derived from full rigid joint_rotation.
        target = ('body' if bone == 'torso' else bone) + '__bend' if kind == 'joint_rotation' else bone
        require(target in groups, 'Unmapped target group: ' + target)
        node = groups[target]['node']
        animator = animators.setdefault(node['uuid'], dict(name=target, type='bone', keyframes=[]))
        for index, (tick, x, y, z) in enumerate(frames):
            # This copied template is version 4.10. The current project loader
            # migrates pre-5.0 keys by negating position X and rotation X/Y.
            # Invert that serialization only; runtime tracks and FK stay raw.
            channel = 'rotation' if kind == 'joint_rotation' else kind
            encoded = (-x, -y, z) if channel == 'rotation' else (-x, y, z)
            animator['keyframes'].append(dict(uuid=uid(f'{name}/{track}/{index}'),
                channel=channel, time=tick / 20., interpolation='linear',
                data_points=[dict(zip('xyz', map(blockbench_number, encoded)))]))
    return dict(uuid=uid(name), name=name, loop='once', override=False, length=clip['length_ticks'] / 20.,
                snapping=60, animators=animators)


def expected_editor_keys(clip, groups):
    """Independent matrix FK of copied static binds plus numeric candidate keys."""
    times = np.array(clip['tracks']['head.position'])[:, 0]
    matrices, order = {}, list(groups)
    for group in order:
        node, parent = groups[group]['node'], groups[group]['parent']
        origin = np.array(node['origin'], dtype=float)
        parent_origin = np.array(groups[parent]['node']['origin'], dtype=float) if parent else np.zeros(3)
        part = 'torso' if group == 'body__bend' else group.removesuffix('__bend')
        rotation_key = part + ('.joint_rotation' if group.endswith('__bend') else '.rotation')
        position_key = part + '.position' if not group.endswith('__bend') else None
        rotation = np.array(clip['tracks'].get(rotation_key, [[t, 0, 0, 0] for t in times]))[:, 1:]
        position = np.array(clip['tracks'].get(position_key, [[t, 0, 0, 0] for t in times]))[:, 1:]
        local = np.tile(np.eye(4), (len(times), 1, 1))
        local[:, :3, :3] = Rotation.from_euler('xyz', rotation + node.get('rotation', [0, 0, 0]), degrees=True).as_matrix()
        local[:, :3, 3] = origin - parent_origin + position
        matrices[group] = local if parent is None else matrices[parent] @ local
    object_matrices = np.stack([matrices[g] for g in order], axis=1)
    return dict(times=(times / 20.).tolist(), group_order=order,
                bone_uuids=[groups[g]['node']['uuid'] for g in order],
                positions=object_matrices[:, :, :3, 3].tolist(),
                rotation_matrices=object_matrices[:, :, :3, :3].tolist(),
                scope='Target editor pivot matrices at baked keys; target geometry/bind/root retained; no source or runtime pose parity implied.')


def validate_runtime_shape(clip, max_length_ticks=100):
    require(1 <= clip['length_ticks'] <= max_length_ticks and isinstance(clip['length_ticks'], int), 'Unsupported target clip length')
    require(clip['rig'] == 'blockbench_local_v2' and clip['interpolation'] == 'linear', 'Target format differs')
    for key, frames in clip['tracks'].items():
        require(key not in ('body.position', 'body.rotation') and not key.startswith('weapon.'), 'Unaccepted world-root/weapon track')
        a = np.array(frames)
        require(a.ndim == 2 and a.shape[1] == 4 and np.isfinite(a).all(), 'Nonfinite/malformed target frames')
        require(a[0, 0] >= 0 and a[-1, 0] <= clip['length_ticks'] and np.all(np.diff(a[:, 0]) > 0), 'Target times outside reader limits')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, default=DEFAULT_OUT)
    parser.add_argument('--clip', action='append', type=str.upper, metavar='HASH',
                        help='Convert only this locked source clip; repeat to select a subset. Default: all 12.')
    args = parser.parse_args()
    selected_tags = set(args.clip) if args.clip is not None else TAGS.copy()
    require(selected_tags and selected_tags <= TAGS,
            'Requested clip is outside the locked Marksman scope: ' + ', '.join(sorted(selected_tags - TAGS)))
    selection = dict(mode='explicit_subset' if args.clip is not None else 'all_locked_clips',
        requested_clips=args.clip, selected_clips=sorted(selected_tags), available_clips=sorted(TAGS),
        selected_count=len(selected_tags), available_count=len(TAGS),
        scope='Only selected conditional target TP primary clips; full source binding and input locks remain unchanged.')
    out = args.out.resolve()
    if out.exists():
        raise FileExistsError('Refusing to overwrite existing candidate output: ' + str(out))
    receipts = {}
    for base, locks in ((SOURCE, LOCKS), (ROOT, PROJECT_LOCKS)):
        for relative, expected in locks.items():
            path = base / relative
            require(sha(path) == expected, 'Frozen dependency changed: ' + str(path))
            receipts[str(path.resolve())] = expected
    historical_references = {}
    for relative, expected in HISTORICAL_REFERENCES.items():
        path = _project_path(ROOT / relative)
        current = sha(path) if path.is_file() else None
        matches = current == expected
        historical_references[str(path.resolve())] = dict(expected_historical_sha256=expected,
            current_sha256=current, matches_historical=matches, reference_not_executed=True,
            old_bytes_available=matches,
            old_bytes_availability_scope='Current reference path; no archived historical bytes are supplied as an input.',
            policy='Historical derivation reference only, never imported or executed. The body retarget math is self-contained in this converter; changing this reference does not change that algorithm or relax any executable/source input lock.')
    require(sha(SHARED_SKELETON) == SKELETON_SHA and SHARED_SKELETON.read_bytes() == (SOURCE / 'raw/80C3ABDE.bin').read_bytes(), 'Existing host-map skeleton differs')
    receipts[str(SHARED_SKELETON)] = SKELETON_SHA
    structure_path = SOURCE / 'player_structure.json'
    skeleton, = json.loads(structure_path.read_bytes())['skeletons']
    require(skeleton['component'] == '80C3ABDE' and skeleton['source_sha256'] == SKELETON_SHA, 'Structure/skeleton provenance differs')
    receipts[str(structure_path)] = sha(structure_path)
    bones = skeleton['bones']
    require(len(bones) == 72 and [b['index'] for b in bones] == list(range(72)), 'Source node domain differs')
    hash_ids = {b['name_hash']: b['index'] for b in bones}
    require(len(hash_ids) == 72, 'Duplicate source hashes')
    ids = {role: hash_ids[value] for role, value in ROLE_HASHES.items()}
    bind = np.array([b['object_rotation_xyzw'] + b['object_translation_scale'] for b in bones])
    index = json.loads((SOURCE / 'current_primary_solver_followup/current_primary_solver_index.json').read_bytes())
    require({r['hash'] for r in index['clips']} == TAGS and len(index['clips']) == 12, 'Input clip scope differs')
    binding_path = _project_path(ROOT / 'build/current-hunter-dodge-source-20261011/marksman_source_binding_contract.json')
    binding = json.loads(binding_path.read_bytes())
    require(binding['confirmed']['source_binding_contract_verified'] and binding['source_item']['inventory_hash'] == 426473316,
            'Named skill source contract differs')
    choice_tags = {c['hash32'] for f in binding['action_fields'] for c in f['conditional_choices']}
    require(choice_tags == TAGS, 'Named skill source action choices differ from pose scope')
    contexts = binding['source_item']['catalog_contexts']
    require(any(c['character_class'] == 'hunter' and c['element'] == 'arc' and c['name'] == "Marksman's Dodge" for c in contexts),
            'Named item catalog context differs')
    template = json.loads(TEMPLATE.read_bytes())
    require(template['meta']['format_version'] == '4.10', 'Target codec version differs')
    codec_evidence = blockbench_codec_evidence()
    receipts[str(BLOCKBENCH_ASAR)] = BLOCKBENCH_ASAR_SHA
    model = copy.deepcopy(template)
    groups = target_groups(template)
    model['name'] = '245048 Marksman conditional Minecraft TP target'
    outputs, expected_keys, roots, converted = [], {}, [], []
    mapping = dict(role_policy='Existing MC host-role hash mapping; human-readable source bone semantics are not admitted.',
        roles=[dict(host_role=k, source_hash=ROLE_HASHES[k], source_index=v, source_parent=bones[v]['parent']) for k, v in ids.items()],
        target_groups=[dict(name=k, uuid=v['node']['uuid'], origin=v['node']['origin'], rotation=v['node'].get('rotation', [0, 0, 0]), parent=v['parent']) for k, v in groups.items()],
        authoritative_source_semantic_names_verified=False)
    for row in index['clips']:
        if row['hash'] not in selected_tags:
            continue
        path = _project_path(Path(row['output']['path']))
        require(sha(path) == row['output']['sha256'], 'Pose artifact differs: ' + row['hash'])
        receipts[str(path)] = sha(path)
        with np.load(path, allow_pickle=False) as data:
            for key, spec in row['output']['arrays'].items():
                a = data[key]
                require(list(a.shape) == spec['shape'] and a.dtype.str == spec['dtype'] and hashlib.sha256(a.tobytes()).hexdigest() == spec['sha256'], 'Pose array differs: ' + key)
            poses = data['conditional_source_order_object_poses_xyzw_xyzs'].astype(float)
            frames = data['source_frame_times'].copy()
            require(np.array_equal(data['source_name_hashes_u32'], [int(b['name_hash'], 16) for b in bones]), 'Source node hashes differ')
            require(np.array_equal(data['source_parent_indices_i32'], [b['parent'] for b in bones]), 'Source hierarchy differs')
            require(np.max(np.abs(data['source_object_bind_xyzw_xyzs'].astype(float) - bind)) < 1e-7, 'Source object bind differs')
        require(poses.shape == (len(frames), 72, 8) and np.isfinite(poses).all() and frames[0] == 0 and np.all(np.diff(frames) > 0), 'Malformed source pose/time arrays')
        scale_error = float(np.max(np.abs(poses[:, :, 7] - 1.)))
        require(scale_error < 2e-5, 'Body subset does not support significant animated source scale')
        seconds = (frames.astype(np.float32) * np.frombuffer(bytes.fromhex('8988083d'), dtype='<f4')[0]).astype(float)
        ticks = seconds * 20.
        name = 'native_' + row['hash'].lower() + '_conditional_tp_primary'
        variants = []
        for field in binding['action_fields']:
            for choice in field['conditional_choices']:
                if choice['hash32'] != row['hash']:
                    continue
                require(not choice['marker13_present'] and choice['marker13_frames'] == []
                    and choice['source_event_header_hex'] == '00' * 16, 'Expected empty original event container differs')
                variants.append(dict(action_key=field['action_key'], source_program_field=field['source_field'],
                    source_program_offset=field['source_offset'], request_field=field['request_field'], state160=field['state160_value'],
                    branch=choice['branch'], clip_hash64=choice['hash64'], bank_row=choice['bank_row'],
                    condition_records=field['conditions'], source_hash64_record=choice['source_hash64_record'],
                    source_choice_offset=choice['source_choice_offset'], marker13_present=False,
                    source_event_container_offset=choice['source_event_container_offset'], source_event_header_hex=choice['source_event_header_hex']))
        require(variants, 'Pose has no named-skill action branch in source contract')
        ledger = dict(character_class='hunter', element='arc', skill="Marksman's Dodge", view=None, target_view='tp',
            phase=None, variants=variants, duration_seconds=float(seconds[-1]), duration_policy='Conditional last supplied source-frame time; runtime integral length is separate.',
            skeleton='80C3ABDE', source_hash=row['hash'], source_clip_sha256=row['source_sha256'],
            source_packages=sorted({v['source_hash64_record']['package'] for v in variants}),
            binding_contract_path=str(binding_path), binding_contract_sha256=sha(binding_path),
            source_binding_contract_verified=True, actual_branch_activation_verified=False, marker13_present=False,
            original_event_container_empty=True, conversion_status='conditional_target_tp_primary_converted')
        ledger['class'] = 'hunter'
        tracks, metrics = retarget_body(poses, bind, ids, ticks)
        clip = dict(length_ticks=int(math.ceil(float(ticks[-1]))), rig='blockbench_local_v2', interpolation='linear',
            blend_in_ticks=0, blend_out_ticks=0, description='Conditional MC TP target from current primary stream; source view and complete skill unverified.',
            source_clip=row['hash'], source_pose_sha256=sha(path), condition='conditional_target_tp_primary_only', tracks=tracks)
        clip.update(ledger)
        validate_runtime_shape(clip)
        animation = blockbench_animation(name, clip, groups)
        require(name not in {a['name'] for a in model['animations']}, 'Existing animation name collision')
        model['animations'].append(animation)
        expected_keys[name] = expected_editor_keys(clip, groups)
        roots.append(dict(source_clip=row['hash'], source_frame_times=frames.tolist(), source_root_xyzw_xyzs=poses[:, 0].tolist(),
            semantics='Conditional solver output root retained for audit, not reconstructed motion or service-authorized displacement.'))
        converted.append((name, clip))
        outputs.append(dict(**ledger, source_clip=row['hash'], condition='conditional_target_tp_primary_only', source_view=None,
            runtime_path='runtime/' + name + '.json', animation_name=name, samples=len(ticks),
            first_source_frame=float(frames[0]), last_source_frame=float(frames[-1]), last_key_tick=float(ticks[-1]),
            length_ticks=clip['length_ticks'], final_hold_ticks=float(clip['length_ticks'] - ticks[-1]),
            source_scale_max_deviation_from_one_omitted=scale_error, metrics=metrics))
    require(all(model[k] == template[k] for k in template if k not in ('name', 'animations')), 'Target geometry/bind/root changed')
    require(model['animations'][:len(template['animations'])] == template['animations'], 'Existing target animations changed')
    config = dict(scope='conditional_target_tp_primary_only', source_version='245048.26.10.05.2202.v500_live.main',
        clip_selection=selection,
        historical_references=historical_references,
        named_skill_binding_contract=dict(path=str(binding_path), sha256=sha(binding_path), inventory_hash=426473316,
            action_keys=[f['action_key'] for f in binding['action_fields']], actual_activation_verified=False),
        source_skeleton='80C3ABDE', target_profile=str(TEMPLATE.resolve()), basis=C.tolist(), basis_determinant=float(np.linalg.det(C)),
        basis_policy='Existing MC body adapter, not a newly recovered source camera or coordinate-space contract.',
        unit_policy='12 / source object-bind pelvis Z; MC leg-height proportion adapter, not verified physical units.',
        time_policy='float32(source_frame * original float32 reciprocal 0x3D088889), then *20 for target ticks; no pose retiming.',
        final_hold_policy='Reader requires integral length_ticks; ceil(last_key_tick), existing last-pose hold only; no generated pose samples.',
        root_policy='Existing body adapter removes source root horizontal X/Y from visual pelvis; original root sidecar retained; server displacement absent.',
        rotation_policy='Object rotation relative to source object bind; matrix basis conjugation; segment-axis alignment with source twist reference; ZYX target Euler.',
        interpolation='Linear baked-key Euler interpolation; between-key quaternion parity is not claimed.',
        static_authoring_root_policy='Copied existing target rig.rotation [180,0,0] and all geometry/binds unchanged. No new 180-degree transform added.',
        blockbench_serialization=dict(template_format_version='4.10', target_loader_version='5.2.1',
            new_keys_only=True, position_encoding=[-1, 1, 1], rotation_encoding=[-1, -1, 1],
            reason='Inverse of installed pre-5.0 project-codec migration; unchanged runtime values and independent target FK.',
            number_policy='Plain decimal expansion of shortest round-trip float strings; no scientific notation, rounding or zero clamp.',
            evidence='blockbench_legacy_codec_evidence.json', installed_asar_sha256=BLOCKBENCH_ASAR_SHA,
            installed_bundle_sha256=BLOCKBENCH_BUNDLE_SHA),
        dynamic_blend_policy='Zero entry/exit blending for inspection; no approved gameplay blending or phase timing.',
        source_view_verified=False, authoritative_source_semantic_names_verified=False, actual_root_branch_verified=False,
        complete_clip_decoded=False, auxiliary_streams_included=False, original_event_semantics_verified=False,
        fp_retarget_verified=False, tp_source_view_binding_verified=False, mod_integrated=False, in_game_verified=False)
    losses = dict(preserved=['Every supplied primary sampled body pose contributes numeric target keys; no fabricated pose frames.',
        'Existing target geometry, pivots, static rotations, hierarchy, textures and 53 animations.',
        'Source body segment directions and source reference twist at baked keys, with fixed MC proportions.'],
        not_expressible=['Multiple source spine, scapula and twist joints compressed to MC torso/waist/upper/lower segments.',
        'Wrist, finger, foot/toe, facial and accessory joints have no target runtime slot; their independent motion is omitted.',
        'Rigid target joints and PlayerAnimator skin bends are different deformations; no vertex-equivalent source skin.',
        'Sub-2e-5 uniform source scale deviations omitted and reported per clip; larger deviations rejected.'],
        rejected_reuse=['source_sword_motion weapon attachment EF4BAB19/weapon.rotation/weapon.position: no Marksman weapon socket binding, so excluded.',
        'export_emote_tracks standing wave pose: not a Marksman source input; source object bind used instead.',
        'Existing fixed 30fps linspace, guessed direction names, random branch selection, IK and source event scheduling: not imported.',
        'Old step35 64-bone external Blend fills and old channel-less-bone guesses: not imported.'],
        remaining=['Source FP/TP and actual weapon-family branch selection.', 'Whole rig/main-mode/additive/auxiliary composition and actual root branch.',
        'Events, reload/ammo semantics, original runtime activation and live wall-clock rate.',
        'Actual Blockbench import/FK comparison, Java reader execution, skin/armor/held-item and game/multiplayer checks.'])
    model['destiny_research'] = config
    out.mkdir(parents=True, exist_ok=False)
    (out / 'runtime').mkdir()
    for name, clip in converted:
        save(out / 'runtime' / (name + '.json'), clip)
    for filename, value in [('marksman_conditional_target_tp.bbmodel', model), ('mapping.json', mapping),
        ('conversion_config.json', config), ('losses_and_limits.json', losses),
        ('blockbench_legacy_codec_evidence.json', codec_evidence),
        ('marksman_conditional_target_tp_expected_poses.json', expected_keys), ('conditional_source_root_sidecar.json', roots)]:
        save(out / filename, value)
    for row in outputs:
        row['runtime_sha256'] = sha(out / row['runtime_path'])
    artifacts = [dict(path=str(p.relative_to(out)), sha256=sha(p), bytes=p.stat().st_size) for p in sorted(out.rglob('*')) if p.is_file()]
    require(all(sha(path) == digest for path, digest in receipts.items()), 'Read-only input changed during conversion')
    report = dict(analysis_tool_sha256=sha(_project_path(Path(__file__))), status='conditional_target_tp_candidates_converted', evidence_inputs=receipts,
        clip_selection=selection,
        historical_references=historical_references,
        counts=dict(runtime_candidates=len(outputs), source_primary_samples=sum(x['samples'] for x in outputs),
            source_bones=72, target_body_and_helper_groups=11, preserved_target_animations=len(template['animations']),
            added_target_animations=len(outputs)), clips=outputs, artifacts=artifacts,
        confirmed=dict(shared_source_skeleton_bytes_identical=True, source_arrays_sha_verified=True,
            target_geometry_bind_root_and_existing_animations_preserved=True, runtime_numeric_shape_checked=True,
            conditional_target_tp_body_conversion_saved=True, source_tp_view_verified=False,
            complete_native_skill_conversion_verified=False, original_release_event_verified=False,
            actual_blockbench_load_verified=False, actual_java_reader_execution_verified=False,
            mod_integrated=False, fp_retarget_verified=False, in_game_verified=False, native_backend_executed=False))
    save(out / 'output_index.json', report)
    print(json.dumps(dict(output=str(out), index_sha256=sha(out / 'output_index.json'), tool_sha256=sha(_project_path(Path(__file__))), counts=report['counts'])))


if __name__ == '__main__':
    main()
