"""Independently audit bounded current-source rig experiments, never accept a clip."""
from collections import Counter
import hashlib
from pathlib import Path
import sqlite3
import struct

import numpy as np


def validate(out, root, image, read, sha, require):
    def digest(data):
        return hashlib.sha256(data).hexdigest()

    def bytes_at(at, value, label):
        at = int(at, 16) if isinstance(at, str) else at
        value = bytes.fromhex(value) if isinstance(value, str) else value
        require(0 <= at < at + len(value) <= len(image) and image[at:at + len(value)] == value, label)

    def files(rows):
        for path, expected in rows.items():
            require(sha(root / path) == expected, 'Current rig evidence input differs: ' + path)

    def common(relative, tool, functions, assertions, asm):
        report = read(out / relative)
        require(report['probe_checks_passed'] and report['analysis_tool_sha256'] == sha(root / 'tools/destiny_skill_assets/latest' / tool)
                and report['current_image']['sha256'] == digest(image), 'Current rig probe provenance/refusal differs: ' + relative)
        files(report['evidence_inputs'])
        files(report['dependencies'])
        require(len(report['functions']) == functions and len(report['asm_artifacts']) == asm,
                'Current rig bounded function/ASM scope differs: ' + relative)
        for function in report['functions']:
            for part in function['parts']:
                start, end = int(part['start'], 16), int(part['end'], 16)
                require(0 <= start < end <= len(image) and digest(image[start:end]) == part['sha256'],
                        'Current rig original function bytes differ')
        for row in report['asm_artifacts']:
            require(sha(root / row['path']) == row['sha256'], 'Current rig original ASM differs')
        if assertions is not None:
            require(len(report['asserted_instructions']) == assertions, 'Current rig instruction assertion scope differs')
            for row in report['asserted_instructions']:
                bytes_at(row['rva'], row['raw_hex'], 'Current rig original asserted instruction differs')
        return report

    def positives(report, allowed):
        require({key for key, value in report['confirmed'].items() if value} == set(allowed),
                'Current rig bounded evidence promoted to runtime/clip/skill acceptance')

    def resource(data, field):
        at = field + struct.unpack_from('<q', data, field)[0]
        require(4 <= at < len(data), 'Current rig resource pointer outside source')
        return struct.unpack_from('<I', data, at - 4)[0], at

    def array(data, field, stride, element=None):
        count = struct.unpack_from('<I', data, field)[0]
        if not count:
            return []
        start = field + 8 + struct.unpack_from('<q', data, field + 8)[0] + 16
        require(count <= 100000 and 16 <= start < start + count * stride <= len(data), 'Current rig source array extent differs')
        if element is not None:
            require(struct.unpack_from('<I', data, start - 8)[0] == element, 'Current rig source array element identity differs')
        return list(range(start, start + count * stride, stride))

    def matrix(values):
        values = np.asarray(values, dtype=np.float64)
        norm = np.linalg.norm(values[:4])
        if not np.isfinite(values).all() or abs(norm - 1) > 1e-5 or values[7] <= 0:
            return None
        x, y, z, w = values[:4] / norm
        result = np.eye(4)
        result[:3, :3] = np.array(((1 - 2*(y*y + z*z), 2*(x*y - z*w), 2*(x*z + y*w)),
                                   (2*(x*y + z*w), 1 - 2*(x*x + z*z), 2*(y*z - x*w)),
                                   (2*(x*z - y*w), 2*(y*z + x*w), 1 - 2*(x*x + y*y)))) * values[7]
        result[:3, 3] = values[4:7]
        return result

    solver = common('current_rig_solver_followup/default_solver_probe.json', 'probe_current_default_solver.py', 6, None, 11)
    files(solver['source_inputs'])
    require('rejection' not in solver and solver['execution']['instructions'] == 51822
            and solver['execution']['instructions'] == sum(solver['execution']['executed'].values()), 'Current solver execution/refusal differs')
    block = solver['original_root_block']
    bytes_at(block['start'], block['raw_hex'], 'Current default-root original block differs')
    require(digest(bytes.fromhex(block['raw_hex'])) == block['sha256']
            and int(block['end'], 16) - int(block['start'], 16) == len(bytes.fromhex(block['raw_hex'])), 'Current default-root extent differs')
    require(len(solver['original_current_mask_initializers']) == 5, 'Original solver SIMD initializer scope differs')
    for row in solver['original_current_mask_initializers']:
        bytes_at(row['rva'], row['raw_hex'], 'Original solver SIMD initializer differs')
        bytes_at(row['source'], row['after'], 'Original solver SIMD immutable source differs')
        bytes_at(row['target'], row['before'], 'Original solver SIMD zero snapshot differs')
        require(row['before'] == '00' * 16 and not row['manual_values_used']
                and digest(bytes.fromhex(row['raw_hex'])) == row['sha256']
                and solver['execution']['executed'][row['rva']] == 1, 'Original solver SIMD initializer missing/manually filled')
        require(bool(row['immutable_callback_rows']), 'Original solver SIMD callback row missing')
        for at in row['immutable_callback_rows']:
            bytes_at(at, struct.pack('<Q', 0x140000000 + int(row['rva'], 16)), 'Original solver SIMD callback identity differs')
    rig = (out / 'raw/80C3AC72.bin').read_bytes()
    skeleton = (out / 'raw/80C3ABDE.bin').read_bytes()
    rtype, origin = resource(rig, 24)
    stype, skorigin = resource(skeleton, 24)
    require((rtype, stype) == (0x80808B5F, 0x808081DE), 'Default-control/source skeleton types differ')
    descriptors = array(rig, origin + 0xB8, 52, 0x80808C56)
    defaults = array(rig, origin + 0xC8, 32, 0x80809F4F)
    nodes = array(skeleton, skorigin + 0x90, 16)
    binds = array(skeleton, skorigin + 0xA0, 32)
    require(len(descriptors) == len(defaults) == len(nodes) == len(binds) == 72, 'Default-control 72-source array extent differs')
    expected = np.frombuffer(b''.join(skeleton[i:i + 32] for i in binds), '<f4').reshape(72, 8)
    comparison = solver['comparison']
    baseline = solver['uninitialized_mask_baseline']
    arrays = []
    for evidence in (baseline, comparison):
        artifact = evidence['output_artifact']
        data = (root / artifact['path']).read_bytes()
        require(len(data) == 72 * 32 and digest(data) == artifact['sha256'], 'Default-control original output binary differs')
        arrays.append(np.frombuffer(data, '<f4').reshape(72, 8))
    rejected, actual = arrays
    require(np.isfinite(actual).all() and comparison['finite'] and comparison['bones'] == 72, 'Default-control output finite/extent differs')
    errors = []
    rejected_errors = []
    for i, (a, e, b) in enumerate(zip(actual, expected, rejected)):
        A, E, B = matrix(a), matrix(e), matrix(b)
        require(A is not None and E is not None, 'Initialized default-control transform invalid')
        error = float(abs(A - E).max())
        reject_error = None if B is None else float(abs(B - E).max())
        row = comparison['rows'][i]
        require(row['skeleton_index'] == i and np.array_equal(row['output'], a) and np.array_equal(row['expected_object_bind'], e)
                and abs(row['matrix_max_error'] - error) < 1e-12, 'Default-control independent bind comparison differs')
        require(reject_error == baseline['source_bind_matrix_errors'][i], 'Uninitialized default-control refusal comparison differs')
        errors.append(error)
        rejected_errors.append(reject_error)
    require(sum(e < 1e-5 for e in errors) == comparison['matched_matrices_under_1e_minus5'] == 2
            and max(errors) == comparison['max_matrix_error'] and max(errors) > 1
            and sum(e is not None and e < 1e-5 for e in rejected_errors) == baseline['matched_source_bind_matrices_under_1e_minus5'] == 0,
            'Rejected default-controls-equal-bind-pose assumption changed/promoted')
    parents = [struct.unpack_from('<i', skeleton, at + 4)[0] for at in nodes]
    matching = sum(abs(float(np.linalg.norm(actual[i, 4:7] - actual[p, 4:7]))
                       - float(np.linalg.norm(expected[i, 4:7] - expected[p, 4:7]))) < 1e-5 for i, p in enumerate(parents) if p >= 0)
    sanity = solver['output_sanity']
    require(sanity['parent_edges'] == sum(p >= 0 for p in parents) == 71 and matching == sanity['lengths_matching_bind_under_1e_minus5'] == 69
            and sanity['source_bind_equality_not_required_by_native_function'], 'Default-control parent lengths/refusal differs')
    branches = solver['independent_direct_parent_branch_formula']
    admitted = [i for i, at in enumerate(descriptors) if rig[at + 0x30] == 0 and rig[at + 8] in (0, 3)]
    require(len(admitted) == len(branches['rows']) == branches['tested'] == branches['matched_under_1e_minus6'] == 14
            and not branches['source_clip_mapping_verified'], 'Current direct-parent math scope promoted/differs')
    branch_errors = []
    for index, row in zip(admitted, branches['rows']):
        desc = descriptors[index]
        parent = struct.unpack_from('<h', rig, desc + 4)[0]
        target = struct.unpack_from('<h', rig, desc + 0x2C)[0]
        control = matrix(struct.unpack_from('<8f', rig, defaults[index]))
        P = np.eye(4) if parent == -1 else matrix(actual[parent])
        A = matrix(actual[target])
        error = float(abs(P @ control - A).max())
        reverse = float(abs(control @ P - A).max())
        require((row['descriptor_index'], row['parent_from_relative_04'], row['target_from_relative_2C'], row['source_default_offset'])
                == (index, parent, target, defaults[index]) and abs(row['parent_times_C8_error'] - error) < 1e-12
                and abs(row['rejected_C8_times_parent_error'] - reverse) < 1e-12 and error < 1e-6 and reverse > 1e-6,
                'Current direct-parent independent matrix order differs')
        branch_errors.append(error)
    require(max(branch_errors) == branches['maximum_error'], 'Current direct-parent aggregate differs')
    positives(solver, {'original_current_solver_function_executed'})

    buffer = common('current_native_buffer_followup/native_buffer_chain_probe.json', 'probe_current_native_buffer_chain.py', 14, 68, 14)
    getter = buffer['registered_getter']
    require(getter['owner'] == '80804DF4' and len(getter['methods']) == 15
            and getter['methods'][14]['callback_rva'] == '00D7A340' and not getter['actual_51AD70_caller_object_type_verified']
            and not getter['actual_return_80808BE0_verified'], 'Current getter static registration promoted to actual runtime return')
    for row in getter['methods']:
        bytes_at(row['rva'], row['raw_hex'], 'Current getter immutable method table differs')
    schema = buffer['schemas']['80804DF4']
    bytes_at(getter['immutable_identity_rva'], struct.pack('<QI', 0x140000000 + int(getter['descriptor_rva'], 16), int(schema['name_hash'], 16)),
             'Current getter descriptor/schema strict immutable identity differs')
    for schema in buffer['schemas'].values():
        bytes_at(schema['metadata_rva'], schema['metadata_raw_hex'], 'Current getter compiler declaration differs')
        require(digest(bytes.fromhex(schema['metadata_raw_hex'])) == schema['metadata_sha256'], 'Current getter compiler declaration SHA differs')
    positives(buffer, {'same_buffer_decoder_to_solver_static_dataflow_verified', 'registered_getter_owner_strict_join_verified'})

    groups = common('current_source_groups_followup/source_group_probe.json', 'probe_current_source_groups.py', 9, 36, 9)
    files({groups['pool_input']['path']: groups['pool_input']['sha256']})
    source_groups = lambda data, at: [dict(hash=f'{struct.unpack_from("<I", data, i)[0]:08X}',
        signed_i16_count=struct.unpack_from('<h', data, i + 4)[0], flags_u16=struct.unpack_from('<H', data, i + 6)[0], offset=i)
        for i in array(data, at, 8, 0x80808C5F)]
    real_rig_groups = source_groups(rig, origin + 0xA8)
    require(groups['rig_group_source']['groups'] == real_rig_groups, 'Current source group rig prefix differs')
    pool = read(root / groups['pool_input']['path'])
    tags = {row.get('source_hash') or target['hash'] for row in pool['records'] for target in row['targets'] if target['class_id'] == '80808BE0'}
    require(tags == {row['hash'] for row in groups['source_inputs']} and len(tags) == groups['pool_input']['unique_sources'] == 2174,
            'Current source group real source coverage differs')
    layouts = Counter()
    for row in groups['source_inputs']:
        data = (out / 'raw' / (row['hash'] + '.bin')).read_bytes()
        actual_groups = source_groups(data, 0x170)
        require(digest(data) == row['sha256'] and len(data) == row['bytes'] and actual_groups == row['groups'], 'Current real source group bytes/extent differ')
        layouts[tuple((r['hash'], r['signed_i16_count'], r['flags_u16']) for r in actual_groups)] += 1
    require(len(layouts) == groups['pool_input']['layout_count'] == len(groups['layouts']) == 4, 'Current source group layout count differs')
    total_instructions = cases = 0
    prefix_counts = []
    for row in groups['layouts']:
        layout = tuple((r['hash'], r['signed_i16_count'], r['flags_u16']) for r in row['source_groups'])
        require(layouts[layout] == row['pool_sources'] and row['group_hashes_do_not_identify_skill'], 'Source group layout count/semantics differs')
        prefix = prefix_groups = 0
        for target, source in zip(real_rig_groups, row['source_groups']):
            if target['hash'] != source['hash']:
                break
            prefix += source['signed_i16_count']
            prefix_groups += 1
        require((prefix, prefix_groups) == (row['matching_hash_prefix_control_count'], row['matching_hash_prefix_groups']), 'Source group independent prefix sum differs')
        prefix_counts.append(prefix)
        require(len(row['prefix_leaf_cases']) == 6, 'Source group leaf bounded cases differ')
        for case in row['prefix_leaf_cases']:
            require(case['exact_match'] and case['result_signed_i32'] == case['reference_prefix_min'] == min(case['end_channel_inclusive'] + 1, prefix),
                    'Source group current leaf/reference formula differs')
            total_instructions += case['instruction_count']
            cases += 1
        empty = row['actual_empty_map_lookup']
        require(empty['result_signed_i32'] == -1, 'Actual empty source mapping wrongly supplies a remap')
        total_instructions += empty['instruction_count']
        cases += 1
    mapping = groups['mapping_source']
    data = (out / 'raw' / (mapping['hash'] + '.bin')).read_bytes()
    require(mapping['hash'] == f'{struct.unpack_from("<I", rig, origin + 0xE8)[0]:08X}' and data.hex() == mapping['raw_hex']
            and len(data) == mapping['bytes'] == 24 and data[8:] == bytes(16) and mapping['entry_count'] == mapping['relative_pointer'] == 0
            and not mapping['source_E8_reflected_field_type_verified'], 'Actual source mapping bytes/refusal differs')
    with sqlite3.connect(f'file:{out / "package_index.sqlite3"}?mode=ro', uri=True) as db:
        require(db.execute('SELECT class FROM entries WHERE hash=?', (int(mapping['hash'], 16),)).fetchall() == [(0x80808C51,)], 'Actual empty source mapping outer type differs')
    require(prefix_counts == [72, 19, 49, 0] and cases == 28 and total_instructions == groups['original_instruction_count'] == 1384,
            'Current source group prefix/leaf aggregate differs')
    require(not any(value for key, value in groups['boundaries'].items() if key != 'scope'), 'Current source group mathematical harness boundary promoted')
    positives(groups, {'current_group_prefix_leaf_executed', 'current_empty_map_lookup_leaf_executed', 'current_source_group_hash_prefix_formula_verified'})
    return dict(current_default_control_solver=dict(original_instructions=51822, original_constant_initializers=5,
        direct_parent_branches=14, maximum_matrix_error=max(branch_errors), defaults_matching_bind_matrices=2,
        source_arrays=72, actual_clip_mapping_or_full_solver_verified=False),
        current_native_buffer_static_chain=dict(original_instruction_sites=68, registered_getter_owner='80804DF4',
            actual_runtime_caller_or_return_type_verified=False),
        current_source_group_prefix=dict(real_pool_sources=2174, layouts=4, native_leaf_cases=28,
            admitted_prefix_control_counts=prefix_counts, actual_empty_map_verified=True,
            nonempty_remap_or_clip_mapping_or_skill_binding_verified=False))
