"""Validate bounded current-byte evidence without promoting it to skill acceptance."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
from pathlib import Path
import struct

import numpy as np
from validate_followup_evidence import validate as validate_followup


def validate(out, root, image, lock, read, sha, require):
    def inputs(records):
        for row in records:
            require(sha(_project_path(Path(row['path']))) == row['sha256'], 'Current evidence input changed: ' + row['path'])

    def raw_at(at, raw, label):
        at = int(at, 16) if isinstance(at, str) else at
        raw = bytes.fromhex(raw)
        require(0 <= at <= at + len(raw) <= len(image) and image[at:at + len(raw)] == raw, label)

    def metadata(row):
        at = int(row['metadata_rva'], 16)
        raw = image[at:at + row['metadata_size']]
        require(hashlib.sha256(raw).hexdigest() == row['metadata_sha256'], 'Current compiler metadata changed')
        require(int.from_bytes(raw[20:24], 'little') == row['declared_value_size'], 'Current declared size differs')

    links = read(out / 'current_ability_links_probe.json')
    require(links['status'] == 'PASS' and links['source_version'] == lock['exe_version']
            and links['source_exe_sha256'] == lock['exe_sha256'], 'Current ability provenance mismatch')
    require(links['image']['sha256'] == hashlib.sha256(image).hexdigest()
            and not links['image']['initialized_game_runtime'], 'Current ability partial image boundary changed')
    inputs(links['inputs'] + links['source_files'] + links['dependencies'])
    require(len(links['static_schemas']) == 19 and len(links['named_method_native_joins']) == 92
            and len(links['native_function_exports']) == 18 and len(links['original_instructions']) == 66,
            'Current ability bounded scope changed')
    for row in links['static_schemas']:
        metadata(row)
    for row in links['original_instructions']:
        raw_at(row['rva'], row['raw_bytes'], 'Current ability instruction changed')
    for row in links['native_function_exports']:
        require(sha(_project_path(Path(row['path']))) == row['sha256'] and not row['original_code_executed'],
                'Current ability ASM changed or callback promoted')
        if 'parts' in row:
            for part in row['parts']:
                raw_at(part['start_rva'], part['raw_hex'], 'Current ability unwind bytes changed')
                require(hashlib.sha256(bytes.fromhex(part['raw_hex'])).hexdigest() == part['sha256'],
                        'Current ability unwind SHA changed')
        else:
            raw_at(row['entry_rva'], row['raw_hex'], 'Current ability leaf bytes changed')
    for registry in links['used_native_registries'].values():
        raw_at(int(registry['table'], 16) - 0x140000000, registry['method_table_raw_hex'],
               'Current native registry table changed')
    for join in links['named_method_native_joins']:
        raw = (out / 'raw' / (join['source_hash'] + '.bin')).read_bytes()
        at = join['named_member_record_offset']
        require(raw[at:at + 24].hex() == join['raw_named_member'], 'Current named method source changed')
        method = links['used_native_registries'][join['owner_schema']]['methods'][join['selector']]
        require(method == join['native_method'] and not join['native_callback_executed'],
                'Named owner/selector/native method join differs')
        raw_at(join['callback_rva'], join['callback_first_16_bytes'], 'Current named callback bytes changed')
    paths = links['owned_manager_interface_paths']
    require(sum(len(row['path_rows']) for row in paths) == 29
            and sum(len(row['path_rows']) for row in paths if row['current_source_to_native_selector_and_signature_join_verified']) == 20,
            'Current manager reflection/signature scope changed')
    for path in paths:
        require(not path['runtime_fixup_executed'] and not path['actual_selected_runtime_interface_verified'],
                'Reflection metadata promoted to selected runtime interface')
    dispatch = links['manager_action_dispatch']
    require(dispatch['slots'] == 12 and dispatch['slot_stride'] == 48 and dispatch['field_offset'] == 0x300,
            'Current manager active slot structure differs')
    cache = int(dispatch['required_runtime_resource_cache_pointer_rva'], 16)
    require(image[cache:cache + 32] == bytes(32), 'Current resource cache no longer matches recorded uninitialized state')
    require(not dispatch['concrete_active_interface_metadata_and_callback_verified']
            and not dispatch['concrete_ability_action_lookup_event_binding_verified'], 'Current slots promoted to skill dispatch')
    configured = links['current_configured_abilities']
    require(configured['count'] == len(configured['records']) == 109 and configured['row_stride'] == 24
            and not configured['confirmed_link_to_manager_runtime_tag_container']
            and not configured['confirmed_link_to_action_state_lookup_or_event'], 'Current configured rows promoted to skill events')
    require(links['refused_preset']['value_size'] == 1740
            and not any(links['refused_preset']['original_zero_section_relative_pointers'].values()),
            'Opaque preset refusal evidence changed')
    for flag in ('original_skill_events_verified', 'original_native_callbacks_executed', 'offline_vm_executed',
                 'fake_resource_cache_created', 'live_process_read'):
        require(not links[flag], 'Current static ability evidence promoted: ' + flag)
    require(links['concrete_ability_resource_bindings_confirmed'] == links['skill_animation_bindings_confirmed'] == 0,
            'Current ability metadata promoted to bound animation')

    provider = read(out / 'current_ability_input_probe.json')
    require(provider['executable_sha256'] == lock['exe_sha256'] and provider['current_image']['sha256'] == links['image']['sha256'],
            'Current interface provider provenance mismatch')
    inputs(provider['evidence_inputs'] + provider['source_files'] + provider['dependencies'])
    require(sha(_project_path(root / 'tools/destiny_skill_assets/latest/probe_current_ability_input.py')) == provider['analysis_tool_sha256'],
            'Current interface provider tool changed')
    require(len(provider['functions']) == 4 and len(provider['asserted_instructions']) == 20
            and len(provider['asm_artifacts']) == 5 and set(provider['current_compiler_schemas']) == {'80805F8D','80809A9E','80808636'},
            'Current interface provider bounded scope differs')
    for function in provider['functions']:
        for part in function['parts']:
            start, end = int(part['start'], 16), int(part['end'], 16)
            require(start < end and hashlib.sha256(image[start:end]).hexdigest() == part['sha256'], 'Current provider function bytes changed')
    for row in provider['asserted_instructions']:
        raw_at(row['rva'], row['raw_hex'], 'Current provider instruction changed')
    for row in provider['current_compiler_schemas'].values():
        metadata(row)
        for identity in row['native_identities']:
            at = int(identity['identity_row_rva'], 16)
            require(int.from_bytes(image[at:at+8], 'little') == int(identity['descriptor'], 16)
                    and f'{int.from_bytes(image[at+8:at+12], "little"):08X}' == row['name_hash'], 'Current provider immutable identity join changed')
    block = provider['registration_block']; start, end = int(block['start'], 16), int(block['end'], 16)
    require(hashlib.sha256(image[start:end]).hexdigest() == block['sha256'] and block['registry_records_parsed'] == 171
            and block['entire_block_original_mov_lea_verified'], 'Current provider registration block differs')
    raw_at(int(provider['owner_registration']['table'],16)-0x140000000, provider['original_method_table_raw_hex'],
           'Current provider method table differs')
    require(provider['selected_method']['ordinal'] == 4 and provider['selected_method']['callback'] == '0x140fdf910',
            'Current provider selector differs')
    slot = provider['owner_slot']; raw_at(slot['record_rva'], slot['raw_record_hex'], 'Current provider owner field differs')
    interface = provider['queried_interface']
    raw_at(interface['pointer_global_rva'], interface['pointer_raw_hex'], 'Current queried interface descriptor differs')
    require(interface['schema'] == '80808636' and interface['successful_write_total_bytes'] == 40
            and interface['successful_write_offsets'] == [112,128,144] and interface['consumer_read_offsets'] == [128,136,144],
            'Current interface writer/consumer extent differs')
    scope = provider['bounded_existing_sources']
    require(scope['dynamic_schema_files'] == 203 and scope['actor_components'] == 64 and len(scope['strict_named_refusals']) == 14
            and not scope['owner_method_matches'] and not scope['explicit_actor_type_pointer_matches']
            and not provider['exact_class_query']['matches'] and not provider['exact_class_query']['extraction_performed'],
            'Current provider search scope or refusal differs')
    for artifact in provider['asm_artifacts']:
        require(sha(_project_path(Path(artifact['path']))) == artifact['sha256'], 'Current provider ASM changed')
    positive_flags = {'current_owner_type_registry_selector_join_verified', 'current_queried_interface_identity_verified',
                      'current_slot_write_read_offsets_verified'}
    for flag, value in provider['confirmed'].items():
        require(bool(value) == (flag in positive_flags), 'Current provider evidence promoted: ' + flag)

    codec = read(out / 'current_clip_codec_probe.json')
    require(codec['executable_sha256'] == lock['exe_sha256'] and codec['executable_version'] == lock['exe_version']
            and codec['current_image']['sha256'] == hashlib.sha256(image).hexdigest(), 'Current codec provenance mismatch')
    for path, digest in codec['evidence_inputs'].items():
        require(sha(out / path) == digest, 'Current codec input changed: ' + path)
    require(sha(_project_path(root / 'tools/destiny_skill_assets/latest/probe_current_clip_codec.py')) == codec['analysis_tool_sha256']
            and sha(_project_path(root / 'tools/destiny_skill_assets/latest/current_codec_primitives.py')) == codec['current_math_tool_sha256'],
            'Current codec tool changed')
    require(len(codec['functions']) == 17 and len(codec['asserted_instructions']) == 32
            and len(codec['rotation_comparisons']) == 2478, 'Current codec bounded scope changed')
    for row in codec['functions']:
        for part in row['parts']:
            start, end = int(part['start'], 16), int(part['end'], 16)
            require(start < end and hashlib.sha256(image[start:end]).hexdigest() == part['sha256'],
                    'Current codec function bytes changed')
    for row in codec['asserted_instructions']:
        raw_at(row['rva'], row['raw_hex'], 'Current codec admitted instruction changed')
    for row in codec['current_compiler_schemas'].values():
        metadata(row)
    raw_sources = {}
    for source in codec['source_samples']:
        path = out / 'raw' / (source['hash'] + '.bin')
        require(sha(path) == source['source_sha256'] and path.stat().st_size == source['bytes'], 'Current codec source changed')
        raw = raw_sources[source['hash']] = path.read_bytes()
        for array in [*source['array_records'], source['rotation_map']]:
            at, count, stride, body = (array[k] for k in ('header_offset', 'count', 'stride', 'data_offset'))
            bounded = body is None and count == 0 or body is not None and 0 <= body <= body + count * stride <= len(raw)
            require(raw[at:at + 16].hex() == array['raw_header_hex'] and bounded,
                    'Current codec serialized array extent changed')
        require(sha(out / 'decoded_controls' / (source['hash'] + '.npz')) == source['inferred_npz_sha256'],
                'Current/old inferred comparison input changed')
    require(len(raw_sources) == 4 and len(codec['packed_endpoint_checks']) == 12
            and len(codec['rotation_tangent_checks']) == 6, 'Current primitive source check scope differs')
    tolerance = codec['comparison_tolerance']['current_math_quaternion_max_component_absolute']
    require(tolerance == 1e-5, 'Current primitive tolerance changed')
    for row in codec['rotation_comparisons']:
        native = np.array(row['current_byte_xyzw'], dtype=float)
        reference = np.array(row['current_math_xyzw'], dtype=float)
        error = float(np.max(abs(native - reference)))
        require(native.shape == reference.shape == (4,) and np.isfinite(native).all() and error <= tolerance
                and abs(error - row['current_math_max_error']) < 1e-12
                and not row['complete_decoder_equivalence_verified'], 'Current rotation comparison fails or promoted')
    for row in codec['packed_endpoint_checks']:
        raw = raw_sources[row['hash']]; at = row['source_offset']
        require(raw[at:at + 6].hex() == row['source_raw_hex'] and list(struct.unpack_from('<3H', raw, at)) == row['packed_words']
                and row['current_math_max_error'] == 0, 'Current packed endpoint source/parity differs')
    for row in codec['rotation_tangent_checks']:
        raw = raw_sources[row['hash']]
        for prefix in ('endpoint', 'tangent'):
            at = row['source_' + prefix + '_offset']; value = bytes.fromhex(row['source_' + prefix + '_raw_hex'])
            require(raw[at:at + len(value)] == value, 'Current tangent source bytes differ')
        require(row['current_math_max_error'] == 0, 'Current tangent parity differs')
    require(sum(row['samples'] for row in codec['statistics'].values()) == 2478, 'Current codec statistics total differs')
    for name, stats in codec['statistics'].items():
        rows = [row for row in codec['rotation_comparisons'] if row['path'] == name]
        require(len(rows) == stats['samples'] and max(row['current_math_max_error'] for row in rows) == stats['current_math_max_error'],
                'Current codec sample/error aggregate differs')
    vm = codec['vm']
    require(vm['engine'] == 'Unicorn' and vm['version'] == '2.1.4' and vm['capstone_version'] == '5.0.7'
            and vm['original_current_bytes_only'] and vm['source_memory_read_only']
            and vm['source_reads_bounded_by_actual_file_length'] and vm['native_cookie_checker_executed_without_stub']
            and not vm['dynamic_cache_fabricated'], 'Bounded primitive execution conditions differ')
    for row in vm['immutable_rip_inputs']:
        raw_at(row['rva'], row['raw_hex'], 'Current codec immutable RIP input changed')
    confirmed = codec['confirmed']
    for flag in ('current_rotation_primitives_sample_parity_verified', 'current_packed_endpoint_real_source_sample_parity_verified',
                 'current_rotation_tangent_real_source_sample_parity_verified', 'native_primitive_vm_executed'):
        require(confirmed[flag], 'Current primitive proof missing: ' + flag)
    for flag in ('native_full_decoder_executed', 'current_runtime_input_type_bridge_verified', 'complete_codec1_decoder_equivalence_verified',
                 'original_decoder_equivalence_verified', 'animation_channel_mapping_verified', 'control_pose_solver_verified', 'pose_solver',
                 'skill_binding_verified', 'first_person_retarget_verified', 'third_person_retarget_verified', 'host_game_execution',
                 'host_dll_loading', 'old_backend_executed', 'dynamic_cache_fabricated'):
        require(not confirmed[flag], 'Current primitive evidence promoted: ' + flag)
    require(confirmed['raw_skill_animation_exports'] == 0, 'Primitive evidence promoted to exported skill')
    for artifact in codec['asm_artifacts']:
        require(sha(out / artifact['path']) == artifact['sha256'], 'Current codec ASM changed')

    getter = read(out / 'current_rig_getter_probe.json')
    require(getter['executable_sha256'] == lock['exe_sha256'] and getter['current_image']['sha256'] == codec['current_image']['sha256'],
            'Current getter provenance mismatch')
    require(sha(_project_path(root / 'tools/destiny_skill_assets/latest/probe_current_rig_getter.py')) == getter['analysis_tool_sha256'],
            'Current getter tool changed')
    for path, digest in getter['evidence_inputs'].items():
        require(sha(out / path) == digest, 'Current getter research input changed')
    for path, digest in getter['dependency_sha256'].items():
        require(sha(_project_path(root / path)) == digest, 'Current getter dependency changed')
    require(len(getter['functions']) == 4 and len(getter['asserted_instructions']) == 28
            and set(getter['current_compiler_schemas']) == {'808028B1', '80809A9E', '8080BB25'}, 'Current getter bounded scope differs')
    for function in getter['functions']:
        for part in function['parts']:
            start, end = int(part['start'], 16), int(part['end'], 16)
            require(start < end and hashlib.sha256(image[start:end]).hexdigest() == part['sha256'], 'Current getter function bytes changed')
    for row in getter['asserted_instructions']:
        raw_at(row['rva'], row['raw_hex'], 'Current getter original instruction differs')
    for row in getter['current_compiler_schemas'].values():
        metadata(row)
    registration = getter['getter_registration']
    require([row['ordinal'] for row in registration['matched_methods']] == [32, 33], 'Current getter registration ordinal differs')
    for row in registration['matched_methods']:
        raw_at(row['entry_rva'], row['raw_record_hex'], 'Current getter registered callback bytes changed')
        require(row['callback'] == '0x1403ea360' and row['signature'] == '12F76705', 'Current getter callback/signature differs')
    raw_at(registration['static_descriptor_pointer_rva'], registration['static_descriptor_pointer_raw_hex'], 'Current getter descriptor pointer differs')
    raw_at(registration['immutable_identity_row']['identity_row_rva'], registration['immutable_identity_row_raw_hex'],
           'Current getter immutable identity bytes differ')
    source = getter['source_rig_baseline']
    require(sha(out / 'raw' / (source['hash'] + '.bin')) == source['sha256'], 'Current getter source rig changed')
    for artifact in getter['asm_artifacts']:
        require(sha(out / artifact['path']) == artifact['sha256'], 'Current getter ASM changed')
    positive_flags = {'current_image_identity_verified', 'current_getter_registration_verified', 'current_getter_registered_source_owner_verified',
                      'current_getter_methods_32_33_verified', 'current_getter_owner_declaration_join_verified', 'current_caller_register_flow_verified'}
    for flag, value in getter['confirmed'].items():
        require(bool(value) == (flag in positive_flags), 'Current getter evidence missing or promoted: ' + flag)

    failed = read(out / 'current_failed_rotation_probe.json')
    require(failed['executable_sha256'] == lock['exe_sha256']
            and failed['current_image']['sha256'] == codec['current_image']['sha256'], 'Current rejected-source provenance differs')
    require(sha(_project_path(root / 'tools/destiny_skill_assets/latest/probe_current_failed_rotations.py')) == failed['analysis_tool_sha256'],
            'Current rejected-source tool changed')
    for path, digest in failed['evidence_inputs'].items():
        require(sha(_project_path(root / path)) == digest, 'Current rejected-source dependency changed: ' + path)
    expected_failed = {'80A8A137', '80A8A31F', '80A8A4F8', '80A8A7A8', '80A8B8AC'}
    require({row['hash'] for row in failed['files']} == expected_failed and not failed['rejections'],
            'Current rejected-source scope differs')
    failed_rows = []
    for source in failed['files']:
        path = out / 'raw' / (source['hash'] + '.bin'); raw = path.read_bytes()
        require(sha(path) == source['source_sha256'] and len(raw) == source['bytes']
                and source['legacy_failure_reproduced'] and source['legacy_failure_reproduction_error'] == 0,
                'Current rejected-source failure reproduction differs')
        for segment in source['selected_source_segments']:
            at = segment['endpoint_offset']; value = bytes.fromhex(segment['endpoint_raw_hex'])
            require(raw[at:at + len(value)] == value, 'Rejected-source curve endpoint bytes changed')
            at = segment['time_offset']; values = bytes(segment['time_deltas'])
            require(raw[at:at + len(values)] == values, 'Rejected-source curve time bytes changed')
            at = segment['tangent_offset']; values = bytes(v for row in segment['tangent_bytes'] for v in row)
            require(raw[at:at + len(values)] == values, 'Rejected-source curve tangent bytes changed')
        for row in source['comparisons']:
            native = np.array(row['current_byte_normalized_xyzw'], dtype=float)
            reference = np.array(row['current_math_normalized_xyzw'], dtype=float)
            raw_value = np.array(row['current_byte_raw_xyzw'], dtype=float)
            error = float(np.max(abs(native - reference)))
            require(np.isfinite(native).all() and error <= 1e-5
                    and abs(error - row['current_normalized_max_error']) < 1e-12
                    and abs(float(np.linalg.norm(raw_value)) - row['current_byte_raw_norm']) < 1e-12
                    and abs(float(np.linalg.norm(native)) - 1) <= 1e-5
                    and not row['complete_decoder_equivalence_verified'], 'Rejected-source native comparison failed or promoted')
            failed_rows.append(row)
    stats = failed['statistics']
    require(len(failed_rows) == stats['comparisons'] == 669
            and sum(row['selected_track_count'] for row in failed['files']) == stats['selected_rotation_tracks'] == 8
            and sum(row['current_byte_raw_norm'] <= .8 for row in failed_rows) == stats['original_current_byte_raw_norm_at_or_below_old_threshold_samples'] == 85,
            'Rejected-source aggregate scope differs')
    require(failed['vm']['source_memory_read_only'] and failed['vm']['source_array_extent_checks']
            and failed['vm']['native_cookie_checker_executed_without_stub']
            and not failed['vm']['dynamic_cache_fabricated'], 'Rejected-source VM bounds changed')
    for flag, value in failed['confirmed'].items():
        positive = flag in {'all_five_prior_failures_reproduced', 'all_five_current_curve_and_normalization_sample_parity_verified',
                            'current_raw_curve_norm_below_old_threshold_verified', 'native_primitive_vm_executed'}
        require(bool(value) == positive, 'Rejected-source evidence promoted or missing: ' + flag)

    interpolation_path = _project_path(root / 'build/animation-system-checks/linear-import/validation.json')
    interpolation = read(interpolation_path)
    require(interpolation['passed'] and interpolation['checks'] == 10
            and interpolation['original_projects_and_clips'] == len(interpolation['source_hashes']) == 69
            and interpolation['source_files_unchanged'], 'Artist source/interpolation import regression failed')
    for path, digest in interpolation['source_hashes'].items():
        require(sha(_project_path(root / path)) == digest, 'Artist source changed after staged import: ' + path)
    for row in interpolation['staged_runtime_files'] + interpolation['dependencies']:
        require(sha(_project_path(root / row['path'])) == row['sha256'], 'Staged interpolation evidence changed')
    for flag in ('native_skill_conversion_verified', 'first_person_retarget_verified', 'third_person_retarget_verified', 'in_game_verified'):
        require(not interpolation[flag], 'Staged authored import promoted: ' + flag)
    checks = read(_project_path(root / 'build/animation-system-checks/results.json'))
    expected_checks = {'GuardianActionPlaybackChecks', 'GuardianActionOrderingChecks', 'GuardianMovementChecks', 'HunterRuntimeChecks', 'GuardianWeakIdentityChecks', 'GuardianLoadoutCodecChecks', 'GuardianActionCompositionChecks'}
    require({row['test'] for row in checks} == expected_checks and all(row['passed'] and row['stage'] == 'run' for row in checks),
            'Current animation/ordering offline checks missing')
    check_evidence = []
    for row in checks:
        source = _project_path(root / 'tools/tests' / (row['test'] + '.java'))
        log = _project_path(root / 'build/animation-system-checks' / (row['test'] + '.log'))
        require('PASS' in log.read_text('utf-8'), 'Current offline check lacks PASS log')
        check_evidence.append(dict(**row, source=str(source), source_sha256=sha(source), log=str(log), log_sha256=sha(log)))
    followup = validate_followup(out, root, image, lock, read, sha, require)
    return dict(**followup,
        current_ability_native_links=dict(named_methods=92, reflected_rows=29, signature_checks=20, configured_rows=109,
                                          static_dispatch_verified=True, concrete_skill_or_event_binding_verified=False),
        current_interface_input_chain=dict(owner='80805F8D', queried_interface='80808636', write_bytes=40,
                                           original_instruction_sites=20, concrete_source_or_skill_binding_verified=False),
        current_rotation_primitives=dict(samples=2478, max_error=max(row['current_math_max_error'] for row in codec['rotation_comparisons']),
                                         packed_endpoints=12, tangent_samples=6, bounded_original_byte_vm=True, full_decoder_verified=False),
        current_legacy_rotation_rejections=dict(files=5, tracks=8, current_byte_samples=669, low_raw_norm_samples=85,
                                                old_decoder_modified=False, full_decoder_verified=False),
        current_rig_getter_registration=dict(owner='808028B1', registered_methods=[32,33], original_instruction_sites=28,
                                             actual_caller_type_verified=False, source_rig_runtime_bridge_verified=False),
        interpolation_import=dict(checks=10, preserved_sources=69, staged_only=True, native_conversion_verified=False,
                                  report=str(interpolation_path), sha256=sha(interpolation_path)),
        offline_animation_checks=check_evidence)
