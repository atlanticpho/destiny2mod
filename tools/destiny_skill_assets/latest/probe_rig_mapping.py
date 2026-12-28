"""Prove current rig index relations independently of animation pose solving.

This probe reads only frozen extracted resources and writes one research report.
The descriptor-to-skeleton index relation is supported by explicit reciprocal
tables, all parent fields, the rig's name lookup, and default translations.
That relation does not identify an animation's channel index space or solve its
IK/control representation. In particular, matching a 72-channel count is never
used as a binding proof.
"""
import argparse
from collections import defaultdict
import hashlib
import json
from pathlib import Path
import struct

import numpy as np

from export_skeleton import fnv1, matrix
from trace_action_graph import typed
from trace_player import array, resource, u32


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def errors(actual, expected):
    return {
        'matrix': float(np.max(np.abs(actual - expected))),
        'rotation_scale': float(np.max(np.abs(actual[:3, :3] - expected[:3, :3]))),
        'translation': float(np.max(np.abs(actual[:3, 3] - expected[:3, 3]))),
    }


def summary(values, tolerance=1e-5):
    return dict(count=len(values), matched_under_tolerance=sum(x < tolerance for x in values),
                tolerance=tolerance, max_error=max(values, default=0.))


def probe_default_rotation_compensation(rows, rig_matrices, world, local, bones, skeleton_to_descriptor):
    """Record failed, explicit same-space parent/inverse hypotheses.

    A per-bone fitted offset can always reproduce one matrix and is deliberately
    not tested as evidence. The parent C8 matrix has no verified transform-space
    meaning. The probes below are algebraic rejection tests, not solver code.
    """
    probes = []
    for row in rows:
        if row['rotation_kind_raw'] != 0 or row['translation_kind_raw'] != 0:
            continue
        target = row['skeleton_index']
        if row['local_bind_error']['rotation_scale'] < 1e-5:
            continue
        d = row['descriptor_index']
        parent = bones[target]['parent']
        if parent < 0:
            continue
        parent_descriptor = skeleton_to_descriptor[parent]
        child = rig_matrices[d]
        tests = []
        for name, reference in [('parent_rig_C8_default', rig_matrices[parent_descriptor]),
                                ('parent_source_object_bind', world[parent]),
                                ('parent_source_local_bind', local[parent])]:
            candidates = [
                ('parent@C8_child', reference @ child),
                ('C8_child@parent', child @ reference),
                ('inverse(parent)@C8_child', np.linalg.inv(reference) @ child),
                ('C8_child@inverse(parent)', child @ np.linalg.inv(reference)),
            ]
            for expression, value in candidates:
                tests.append(dict(parent_reference=name, expression=expression,
                    source_child_object_rotation_scale_error=errors(value, world[target])['rotation_scale'],
                    source_child_local_rotation_scale_error=errors(value, local[target])['rotation_scale'],
                    semantic_space_verified=False))
        probes.append(dict(descriptor_index=d, skeleton_index=target, source_parent_index=parent,
            parent_descriptor_index=parent_descriptor,
            direct_local_rotation_scale_error=row['local_bind_error']['rotation_scale'],
            direct_inverse_local_rotation_scale_error=errors(child, np.linalg.inv(local[target]))['rotation_scale'],
            direct_object_rotation_scale_error=row['object_bind_error']['rotation_scale'],
            direct_inverse_object_rotation_scale_error=errors(child, np.linalg.inv(world[target]))['rotation_scale'],
            C8_child_times_inverse_local_bind_rotation_residual=(child[:3, :3] @ np.linalg.inv(local[target][:3, :3])).tolist(),
            parent_pre_post_inverse_hypotheses=tests,
            any_test_matches_local_or_object_under_1e_minus5=any(
                min(t['source_child_object_rotation_scale_error'], t['source_child_local_rotation_scale_error']) < 1e-5
                for t in tests),
            rotation_default_or_override_semantics_verified=False))
    return dict(probes=probes, fitted_per_bone_corrections_used=False,
        rotation_default_or_override_semantics_verified=False, control_pose_solver_verified=False,
        note='Both nonmatching kind0 default rotations reject these simple parent/pre/post/inverse expressions. Residual matrices are measurements, not recovered native compensation.')


def probe_channel_groups(dest, raw, origin, rows, descriptor_to_skeleton, catalog):
    """Inspect exact group tables, then test explicitly provisional partitions.

    Four native pool layouts exist. The groups common to clip and rig are
    literal hash/count pairs. Merged groups have no recovered membership list;
    sorting the remainder by skeleton index is a tested hypothesis, not proof.
    """
    pool_path = dest / 'player_control_pool.json'
    pool = json.loads(pool_path.read_text('utf-8'))
    rig_groups = []
    cursor = 0
    for off in typed(raw, origin + 0xA8, 8, 0x80808C5F):
        name, count = struct.unpack_from('<II', raw, off)
        rig_groups.append(dict(offset=off, name_hash=f'{name:08X}', raw_u32=count,
            candidate_descriptor_start=cursor, candidate_descriptor_end_exclusive=cursor + count,
            partition_semantics_verified=False))
        cursor += count
    if cursor != len(rows):
        raise ValueError('Rig group scalar sum does not match descriptor count')
    layout_tags = defaultdict(list)
    files = {}
    group_rows = {}
    for tag in sorted({r.get('source_hash') or t['hash'] for r in pool['records']
                       for t in r['targets'] if t['class_id'] == '80808BE0'}):
        path = dest / 'raw' / (tag + '.bin')
        clip = path.read_bytes()
        group_offsets = typed(clip, 0x170, 8, 0x80808C5F)
        groups = tuple((f'{u32(clip, off):08X}', u32(clip, off + 4)) for off in group_offsets)
        if sum(n for _, n in groups) != struct.unpack_from('<H', clip, 0x144)[0]:
            raise ValueError('Clip group scalar sum does not match channel count')
        layout_tags[groups].append(tag)
        files[tag] = dict(raw_sha256=hashlib.sha256(clip).hexdigest(),
            source_additive_byte=clip[0x181], source_loop_byte=clip[0x180],
            mode_raw=struct.unpack_from('<H', clip, 0x146)[0])
        group_rows[tag] = [dict(offset=off, name_hash=f'{u32(clip, off):08X}', raw_u32=u32(clip, off + 4))
                           for off in group_offsets]
    expected_rig_groups = tuple((g['name_hash'], g['raw_u32']) for g in rig_groups)
    rt = np.array([struct.unpack_from('<3f', raw, r['bind_record_offset'] + 16) for r in rows])
    rq = np.array([struct.unpack_from('<4f', raw, r['bind_record_offset']) for r in rows])
    rs = np.array([struct.unpack_from('<f', raw, r['bind_record_offset'] + 28)[0] for r in rows])
    constant_rows = [r['descriptor_index'] for r in rows
                     if r['rotation_kind_raw'] == 0 and r['translation_kind_raw'] == 0]
    layouts = []
    for groups, tags in sorted(layout_tags.items(), key=lambda item: (-len(item[1]), item[0])):
        # Align only a literal shared prefix of group entries. The remainder is
        # a deliberately bounded family of candidate mappings.
        prefix_groups = 0
        for source, target in zip(groups, expected_rig_groups):
            if source != target:
                break
            prefix_groups += 1
        prefix_count = sum(n for _, n in groups[:prefix_groups])
        order = list(range(prefix_count)) + sorted(range(prefix_count, len(rows)),
                                                   key=lambda i: descriptor_to_skeleton[i])
        descriptor_to_channel = [order.index(i) for i in range(len(rows))]
        field_probes = []
        for relative in (4, 6, 8, 0xA, 0xC, 0xE, 0x18, 0x1A, 0x1C, 0x1E, 0x20, 0x22, 0x2C, 0x2E, 0x30, 0x32):
            values = [struct.unpack_from('<h', raw, row['descriptor_offset'] + relative)[0] for row in rows]
            matches = sum(v == c for v, c in zip(values, descriptor_to_channel))
            field_probes.append(dict(descriptor_relative_offset=relative, signed_short_values=values,
                matched_candidate_channel_indices=matches, all_72_match=matches == len(rows),
                is_complete_permutation=sorted(values) == list(range(len(rows))),
                channel_semantics_verified=False))
        eligible = [tag for tag in tags if tag in catalog and files[tag]['source_additive_byte'] == 0]
        indices = sorted(set(np.linspace(0, len(eligible) - 1, min(5, len(eligible)), dtype=int))) if eligible else []
        chosen = [eligible[int(i)] for i in indices]
        samples = []
        for tag in chosen:
            entry = catalog[tag]
            if files[tag]['raw_sha256'] != entry['sha256']:
                raise ValueError('Group sample raw/catalog SHA mismatch')
            path = dest / 'decoded_controls' / (tag + '.npz')
            source_clip = (dest / 'raw' / (tag + '.bin')).read_bytes()
            rotation_sources = defaultdict(list)
            for pointer_offset, map_header in ((16, 0xB8), (24, 0xE8)):
                codec = next((block for block in entry['codecs'] if block['pointer_offset'] == pointer_offset), None)
                for value_offset in array(source_clip, map_header, 2):
                    rotation_sources[struct.unpack_from('<H', source_clip, value_offset)[0]].append(dict(
                        pointer_offset=pointer_offset, rotation_map_header_offset=map_header,
                        rotation_map_value_offset=value_offset,
                        dynamic=pointer_offset == 24, codec_metadata=codec,
                        original_decoder_equivalence_verified=False))
            with np.load(path) as sample:
                scale = sample['scale']
                rotation = sample['rotation_xyzw']
                translation = sample['translation']
                masks = {kind: sample[kind + '_present'].astype(bool)
                         for kind in ('scale', 'rotation', 'translation')}
                if scale.shape[1:] != (len(rows), 1) or rotation.shape[1:] != (len(rows), 4) or translation.shape[1:] != (len(rows), 3):
                    raise ValueError('Unexpected group sample tensor dimensions')
                per_constant = []
                for d in constant_rows:
                    c = descriptor_to_channel[d]
                    present = {kind: bool(mask[c]) for kind, mask in masks.items()}
                    qerr = np.minimum(np.max(np.abs(rotation[:, c] - rq[d]), axis=1),
                                      np.max(np.abs(rotation[:, c] + rq[d]), axis=1))
                    qvariation = np.minimum(np.max(np.abs(rotation[:, c] - rotation[0, c]), axis=1),
                                            np.max(np.abs(rotation[:, c] + rotation[0, c]), axis=1))
                    qangle = np.degrees(2 * np.arccos(np.clip(np.abs(rotation[:, c] @ rotation[0, c]), 0., 1.)))
                    tvariation = float(np.max(np.abs(translation[:, c] - translation[0, c])))
                    svariation = float(np.max(np.abs(scale[:, c, 0] - scale[0, c, 0])))
                    per_constant.append(dict(descriptor_index=d, candidate_channel_index=c,
                        present=present,
                        translation_max_error=float(np.max(np.abs(translation[:, c] - rt[d]))) if present['translation'] else None,
                        quaternion_component_max_error=float(np.max(qerr)) if present['rotation'] else None,
                        scale_max_error=float(np.max(np.abs(scale[:, c, 0] - rs[d]))) if present['scale'] else None,
                        first_frame_quaternion_component_error_from_C8_default=float(qerr[0]) if present['rotation'] else None,
                        quaternion_component_max_change_from_first_frame=float(np.max(qvariation)) if present['rotation'] else None,
                        quaternion_angle_max_change_degrees_from_first_frame=float(np.max(qangle)) if present['rotation'] else None,
                        rotation_changes_in_sample_above_1e_minus4=bool(present['rotation'] and np.max(qvariation) > 1e-4),
                        translation_max_change_from_first_frame=tvariation if present['translation'] else None,
                        scale_max_change_from_first_frame=svariation if present['scale'] else None,
                        translation_static_in_sample_under_1e_minus4=bool(present['translation'] and tvariation < 1e-4),
                        scale_static_in_sample_under_1e_minus4=bool(present['scale'] and svariation < 1e-4),
                        rotation_source_map_evidence=rotation_sources[c],
                        rotation_variation_evidence_status='current_inferred_math_decoder_output_not_native_decoder_parity',
                        kind_value_semantics_verified=False,
                        rotation_default_or_override_semantics_verified=False))
                terr = [r['translation_max_error'] for r in per_constant if r['translation_max_error'] is not None]
                qerr = [r['quaternion_component_max_error'] for r in per_constant if r['quaternion_component_max_error'] is not None]
                serr = [r['scale_max_error'] for r in per_constant if r['scale_max_error'] is not None]
                samples.append(dict(hash=tag, **files[tag], npz_sha256=sha(path), frames=entry['frames'],
                    source_group_rows=group_rows[tag], sampled_all_decoded_frames=True,
                    codec_blocks=entry['codecs'],
                    present_masks={kind: np.flatnonzero(mask).tolist() for kind, mask in masks.items()},
                    constant_segment_probes=per_constant,
                    constant_translation=summary(terr, 1e-4), constant_scale=summary(serr, 1e-4),
                    constant_quaternion_components=summary(qerr, 1e-4),
                    kind_zero_rotating_descriptor_indices=[r['descriptor_index'] for r in per_constant if r['rotation_changes_in_sample_above_1e_minus4']],
                    kind_zero_rotation_constant_in_sample_verified=False,
                    rotation_default_or_override_semantics_verified=False,
                    decoder_equivalence_verified=False, channel_mapping_verified=False))
        layouts.append(dict(groups=[dict(name_hash=h, raw_u32=n) for h, n in groups],
            raw_unique_target_count=len(tags), target_hashes=tags,
            decoded_target_count=sum(tag in catalog for tag in tags),
            candidate_nonadditive_byte_zero_count=len(eligible),
            literal_shared_rig_prefix_group_count=prefix_groups, shared_prefix_scalar_sum=prefix_count,
            group_partition_shape_verified=sum(n for _, n in groups) == len(rows),
            same_group_hash_and_scalar_relation_verified=True,
            candidate_mapping_method='literal shared prefix stays in descriptor order; remaining descriptors sorted by source-skeleton index',
            candidate_descriptor_to_channel=descriptor_to_channel,
            descriptor_short_field_probes=field_probes, bounded_constant_segment_samples=samples,
            merged_group_membership_verified=False, animation_channel_mapping_verified=False))
    return dict(pool=pool['pool'], pool_index_sha256=sha(pool_path),
        rig_groups=rig_groups, native_pool_unique_targets=sum(len(tags) for tags in layout_tags.values()),
        layout_count=len(layouts), layouts=layouts,
        wordlist_group_name_candidate=dict(hash='FFCA31D7', candidate='biped_base', exact_fnv1=fnv1('biped_base') == 'FFCA31D7',
            source_strings_verified=False),
        additive_mode_boundary=dict(mode_raw_zero_with_source_additive_byte_one=sum(v['mode_raw'] == 0 and v['source_additive_byte'] == 1 for v in files.values()),
            original_additive_flag_semantics_verified=False,
            note='mode_raw==0 alone does not exclude byte181==1 streams with zero/identity candidate deltas; these are excluded from rest-value probes.'),
        rotation_default_or_override_semantics_verified=False, kind_zero_implies_constant_rotation_verified=False,
        note='Group scalar sums and literal common groups are verified. Merged memberships, tensor space and solver remain candidates. Kind0 is a raw value: current inferred decoder outputs contain sampled rotations changing over time while translation/scale stay fixed. These numerical changes have not been compared with the original decoder. Matching values is not a full animated pose proof.')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    dest = args.out
    structure_path = dest / 'player_structure.json'
    rig_structure_path = dest / 'native_control_rig_structure.json'
    structure = json.loads(structure_path.read_text('utf-8'))
    rig_structure = json.loads(rig_structure_path.read_text('utf-8'))
    lock_path = dest / 'source_lock.json'
    lock = json.loads(lock_path.read_text('utf-8'))
    if len(structure['skeletons']) != 1:
        raise ValueError('Ambiguous source skeleton')
    skeleton = structure['skeletons'][0]
    bones = skeleton['bones']
    rig_path = dest / 'raw' / (rig_structure['component'] + '.bin')
    skeleton_path = dest / 'raw' / (skeleton['component'] + '.bin')
    if sha(rig_path) != rig_structure['source_sha256'] or sha(skeleton_path) != skeleton['source_sha256']:
        raise ValueError('Frozen source SHA mismatch')
    raw = rig_path.read_bytes()
    payload = resource(raw, 24)
    if payload is None or payload[0] != 0x80808B5F:
        raise ValueError('Unexpected current rig payload')
    origin = payload[1]
    descriptors = typed(raw, origin + 0xB8, 52, 0x80808C56)
    transforms = typed(raw, origin + 0xC8, 32, 0x80809F4F)
    skeleton_to_descriptor = [struct.unpack_from('<H', raw, off)[0]
                              for off in typed(raw, origin + 0xF0, 2, 0x80800006)]
    descriptor_to_skeleton = [struct.unpack_from('<H', raw, off)[0]
                              for off in typed(raw, origin + 0x100, 2, 0x80800006)]
    count = len(bones)
    if len(descriptors) != count or len(transforms) != count:
        raise ValueError('Rig/skeleton count mismatch')
    if sorted(skeleton_to_descriptor) != list(range(count)) or sorted(descriptor_to_skeleton) != list(range(count)):
        raise ValueError('Rig index tables are not complete permutations')
    if any(skeleton_to_descriptor[target] != source for source, target in enumerate(descriptor_to_skeleton)):
        raise ValueError('Rig index tables are not reciprocal')
    world = [matrix(b['object_rotation_xyzw'], b['object_translation_scale']) for b in bones]
    inverse = [matrix(b['inverse_object_rotation_xyzw'], b['inverse_object_translation_scale']) for b in bones]
    inverse_error = max(float(np.max(np.abs(a @ b - np.eye(4)))) for a, b in zip(world, inverse))
    if inverse_error >= 1e-5:
        raise ValueError('Stored skeleton bind inverse mismatch')
    local = [m if bones[i]['parent'] == -1 else np.linalg.inv(world[bones[i]['parent']]) @ m
             for i, m in enumerate(world)]
    rows = []
    rig_matrices = []
    by_name = {}
    for i, (off, bind_off, target) in enumerate(zip(descriptors, transforms, descriptor_to_skeleton)):
        name_hash = f'{u32(raw, off):08X}'
        explicit_target = struct.unpack_from('<H', raw, off + 0x2C)[0]
        parent = struct.unpack_from('<h', raw, off + 4)[0]
        if explicit_target != target or parent != bones[target]['parent']:
            raise ValueError('Descriptor target/parent does not match source skeleton')
        q = list(struct.unpack_from('<4f', raw, bind_off))
        t = list(struct.unpack_from('<4f', raw, bind_off + 16))
        m = matrix(q, t)
        rig_matrices.append(m)
        row = dict(descriptor_index=i, descriptor_offset=off, name_hash=name_hash,
                   explicit_target_u16_offset=off + 0x2C, skeleton_index=target,
                   skeleton_name_hash=bones[target]['name_hash'], skeleton_parent=bones[target]['parent'],
                   parent_i16_offset=off + 4, raw_parent_i16=parent,
                   raw_rotation_record=raw[off + 4:off + 24].hex(),
                   raw_translation_record=raw[off + 24:off + 44].hex(),
                   rotation_kind_raw=struct.unpack_from('<H', raw, off + 8)[0],
                   translation_kind_raw=struct.unpack_from('<H', raw, off + 0x1C)[0],
                   bind_record_offset=bind_off, local_bind_error=errors(m, local[target]),
                   object_bind_error=errors(m, world[target]),
                   descriptor_to_skeleton_index_relation_verified=True,
                   bind_transform_semantics_verified=False)
        rows.append(row)
        by_name.setdefault(name_hash, []).append(row)
    name_rows = []
    for off in typed(raw, origin + 0x128, 8, 0x80808BDA):
        h, target = struct.unpack_from('<II', raw, off)
        matching = by_name.get(f'{h:08X}', [])
        unique = len(matching) == 1
        same_space = unique and matching[0]['skeleton_index'] == target
        if unique and not same_space:
            raise ValueError('Rig name lookup and descriptor target index space disagree')
        name_rows.append(dict(offset=off, name_hash=f'{h:08X}', raw_index=target,
                              uniquely_matching_descriptor=matching[0]['descriptor_index'] if unique else None,
                              source_skeleton_index_space_verified=bool(same_space),
                              unresolved_alias=len(matching) == 0))
    # These are hash-correspondence corroboration only. The strings come from
    # the external wordlist, not embedded authoritative strings in the rig.
    name_path = dest / 'name_candidates.json'
    candidates = {r['hash']: r['candidate_strings'] for r in json.loads(name_path.read_text('utf-8'))['records']}
    hash_name_pairs = []
    for row in rows:
        for candidate in candidates.get(row['name_hash'], []):
            bone_candidate = 'b_' + candidate.replace('left_', 'l_').replace('right_', 'r_')
            if fnv1(candidate) == row['name_hash'] and fnv1(bone_candidate) == row['skeleton_name_hash']:
                hash_name_pairs.append(dict(descriptor_index=row['descriptor_index'], skeleton_index=row['skeleton_index'],
                    rig_candidate=candidate, skeleton_candidate=bone_candidate,
                    exact_fnv1_hash_pair=True, source_strings_verified=False))
    negative_probes = []
    for label, expected in [('local', local), ('object', world),
                            ('inverse_local', [np.linalg.inv(m) for m in local]),
                            ('inverse_object', inverse)]:
        values = [errors(m, expected[target]) for m, target in zip(rig_matrices, descriptor_to_skeleton)]
        negative_probes.append(dict(hypothesis='C8_is_' + label + '_bind_in_verified_target_index_space',
            matrix=summary([v['matrix'] for v in values]),
            rotation_scale=summary([v['rotation_scale'] for v in values]),
            translation=summary([v['translation'] for v in values]),
            all_bones_match=all(v['matrix'] < 1e-5 for v in values)))
    constants = [r for r in rows if r['rotation_kind_raw'] == 0 and r['translation_kind_raw'] == 0]
    constant_summary = dict(descriptor_indices=[r['descriptor_index'] for r in constants],
        source_skeleton_indices=[r['skeleton_index'] for r in constants],
        local_matrix=summary([r['local_bind_error']['matrix'] for r in constants]),
        local_translation=summary([r['local_bind_error']['translation'] for r in constants]),
        kind_zero_semantics='raw kind0 segment only; some sampled rotations vary, while matching default translations does not establish constant animation channels')
    # A bounded existing-pool sample is used solely to reject treating the
    # decoded tensor's index as descriptor index. Its mask must be preserved;
    # decoder placeholder identities/zeros are not original animation values.
    catalog_path = dest / 'decoded_controls' / 'catalog.json'
    catalog = {r['hash']: r for r in json.loads(catalog_path.read_text('utf-8'))}
    sample_hashes = ('80A8A62E', '80A8A646', '80A8A63F')
    samples = []
    for tag in sample_hashes:
        entry = catalog[tag]
        path = dest / 'decoded_controls' / (tag + '.npz')
        raw_path = dest / 'raw' / (tag + '.bin')
        if sha(raw_path) != entry['sha256']:
            raise ValueError('Sample raw SHA mismatch')
        with np.load(path) as sample:
            q = sample['rotation_xyzw'][0]
            t = sample['translation'][0]
            if q.shape != (count, 4) or t.shape != (count, 3):
                raise ValueError('Unexpected bounded sample dimensions')
            rotation_present = sample['rotation_present'].astype(bool)
            translation_present = sample['translation_present'].astype(bool)
            scale_present = sample['scale_present'].astype(bool)
            rq = np.array([struct.unpack_from('<4f', raw, o) for o in transforms])
            rt = np.array([struct.unpack_from('<3f', raw, o + 16) for o in transforms])
            qe = np.minimum(np.max(np.abs(q - rq), axis=1), np.max(np.abs(q + rq), axis=1))
            te = np.max(np.abs(t - rt), axis=1)
            # The three sampled clips encode nonzero channels 19/20 whose
            # translations correspond to descriptor 58/59 and skeleton 6/7,
            # while their descriptor 19/20 translations are effectively zero.
            channel_probes = []
            for channel, other_descriptor in ((19, 58), (20, 59)):
                target = descriptor_to_skeleton[other_descriptor]
                channel_probes.append(dict(channel=channel, translation_present=bool(translation_present[channel]),
                    decoded_translation=t[channel].tolist(),
                    same_descriptor_translation_error=float(te[channel]),
                    other_descriptor_index=other_descriptor, other_descriptor_skeleton_index=target,
                    other_descriptor_translation_error=float(np.max(np.abs(t[channel] - rt[other_descriptor]))),
                    corresponding_source_local_translation_error=float(np.max(np.abs(t[channel] - local[target][:3, 3]))),
                    channel_mapping_verified=False))
            samples.append(dict(hash=tag, raw_sha256=entry['sha256'], npz_sha256=sha(path),
                model_nodes=entry['model_nodes'], control_channels=entry['control_channels'],
                rotation_present_indices=np.flatnonzero(rotation_present).tolist(),
                translation_present_indices=np.flatnonzero(translation_present).tolist(),
                scale_present_indices=np.flatnonzero(scale_present).tolist(),
                first_frame_same_descriptor_quaternion_component_error_present_only=summary(qe[rotation_present].tolist(), 1e-4),
                first_frame_same_descriptor_translation_error_present_only=summary(te[translation_present].tolist(), 1e-4),
                channel_probes=channel_probes, original_decoder_equivalence_verified=False,
                note='Negative same-index check only; matching some values cannot establish a whole channel map or source skill.'))
    report = dict(schema_version=1, exe_version=lock['exe_version'], source_lock_sha256=sha(lock_path),
        analysis_tool_sha256=sha(Path(__file__)),
        evidence_inputs={str(p.relative_to(dest)): sha(p) for p in
            (structure_path, rig_structure_path, rig_path, skeleton_path, name_path, catalog_path)},
        rig_component=rig_structure['component'], skeleton_component=skeleton['component'],
        rig_payload_offset=origin, source_inverse_bind_max_error=inverse_error,
        confirmed=dict(descriptor_count=count, descriptor_target_field_relative_offset=0x2C,
            descriptor_parent_field_relative_offset=4, descriptor_target_field_matches_100_permutation=count,
            descriptor_parent_matches_source_skeleton=count, reciprocal_F0_100_permutations=True,
            exact_name_lookup_index_relations=sum(r['source_skeleton_index_space_verified'] for r in name_rows),
            name_lookup_entries=len(name_rows), independent_hash_name_pair_candidates=len(hash_name_pairs),
            descriptor_to_skeleton_index_relation_verified=True),
        index_spaces=dict(descriptor_to_source_skeleton=descriptor_to_skeleton,
                          source_skeleton_to_descriptor=skeleton_to_descriptor),
        descriptors=rows, name_index_evidence=name_rows, hash_name_pair_candidates=hash_name_pairs,
        constant_segment_evidence=constant_summary, rejected_simple_bind_hypotheses=negative_probes,
        kind_zero_default_rotation_compensation_probe=probe_default_rotation_compensation(
            rows, rig_matrices, world, local, bones, skeleton_to_descriptor),
        bounded_decoded_channel_probes=samples,
        native_channel_group_probe=probe_channel_groups(dest, raw, origin, rows, descriptor_to_skeleton, catalog),
        still_unknown=['C8 transform semantic space and pre/post rotations',
            'Meaning of rotation/translation record kind, references, flags, weights',
            'Animation codec map index space and ordered runtime control representation',
            'IK/control solver and missing-channel defaults',
            'Animation-to-rig ownership, release-state/skill binding, FPS, event timing, FP/TP separation'],
        animation_channel_to_descriptor_mapping_verified=False,
        rotation_default_or_override_semantics_verified=False,
        control_pose_solver_verified=False, skill_animation_bindings_confirmed=0,
        fp_retarget_verified=False, tp_retarget_verified=False, animations_exported=0,
        note='Verified source index relations only. No clip was converted or bound to a skill.')
    (dest / 'rig_mapping_probe.json').write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print('rig descriptor targets/parents', count, 'reciprocal maps true',
          'name relations', report['confirmed']['exact_name_lookup_index_relations'],
          'constant local translations', constant_summary['local_translation']['matched_under_tolerance'],
          'animation channel mapping/pose solver false')


if __name__ == '__main__':
    main()
