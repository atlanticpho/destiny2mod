"""Check additional current-byte and configuration evidence without skill promotion."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path

import numpy as np

import current_control_codec as decoder
from validate_rig_followup_evidence import validate as validate_rig_followup


def validate(out, root, image, lock, read, sha, require):
    def bytes_at(at, raw, label):
        at = int(at, 16) if isinstance(at, str) else at
        value = bytes.fromhex(raw)
        require(0 <= at <= at + len(value) <= len(image) and image[at:at + len(value)] == value, label)

    def records(rows):
        for row in rows:
            require(sha(_project_path(Path(row['path']))) == row['sha256'], 'Follow-up input/ASM changed: ' + row['path'])

    # Old client receipts retain their original source identity after a later fix.
    # Only explicit frozen source snapshots may resolve historical identities;
    # current code and unrelated evidence still use strict records().
    historical_source_resolutions = []

    def historical_v18_records(rows):
        index_path = _project_path(root / 'build/guardian-global-stop-before-20261010/production_sources_before.json')
        require(sha(index_path) == 'dd046275af5539114c23179b75c245f03eeef7c5b58735131b69e15e419c6668',
                'Explicit protocol18 source snapshot index changed')
        index = read(index_path)
        for row in rows:
            path = _project_path(Path(row['path']))
            if sha(path) == row['sha256']:
                continue
            matches = [s for s in index if _project_path(Path(s['path'])) == path and s['sha256'] == row['sha256']]
            require(len(matches) == 1, 'Unrecorded historical protocol18 input changed: ' + str(path))
            old = matches[0]
            snapshot = _project_path(Path(old['snapshot']))
            require(snapshot.is_relative_to(_project_path(root / 'build/guardian-global-stop-before-20261010/sources')),
                    'Historical source snapshot escaped its frozen directory')
            records([dict(path=str(snapshot), sha256=old['sha256'])])
            historical_source_resolutions.append(dict(original_path=str(path), original_sha256=row['sha256'],
                retained_snapshot=str(snapshot), current_sha256=sha(path),
                captured_protocol_version='18', current_source_is_historical_test_build=False,
                current_revision_retested_by_this_receipt=False))

    def historical_movement_records(rows):
        index_path = _project_path(root / 'build/guardian-stopownership-verification.json')
        require(sha(index_path) == 'b70cf8d04faa8f81899f2bd6a90a3bcc242cb3211813dcc96e363411eb9acb8d',
                'Explicit historical-source snapshot index changed')
        index = read(index_path)
        for row in rows:
            path = _project_path(Path(row['path']))
            if sha(path) == row['sha256']:
                continue
            matches = [s for s in index['sources']
                       if _project_path(Path(s['path'])) == path and s['sha256'] == row['sha256']
                       and path == _project_path(root / 'src/main/java/com/atlanticpho/destiny2mod/client/GuardianActionClient.java')]
            require(len(matches) == 1, 'Unrecorded historical movement source changed: ' + str(path))
            old = matches[0]
            records([dict(path=old['snapshot'], sha256=old['sha256'])])
            historical_v18_records([old['after']])
            historical_source_resolutions.append(dict(original_path=str(path), original_sha256=row['sha256'],
                retained_snapshot=old['snapshot'], current_sha256=sha(path),
                current_source_is_historical_test_build=False, post_fix_client_retested_by_this_receipt=False))

    bind = read(out / 'current_ability_bind_followup/current_ability_bind_followup_probe.json')
    require(bind['status'] == 'PASS_static_consumer_chain_only' and bind['executable_sha256'] == lock['exe_sha256']
            and bind['current_image']['sha256'] == hashlib.sha256(image).hexdigest(), 'Bind follow-up provenance differs')
    records(bind['evidence_inputs'] + bind['dependencies'] + bind['source_files'] + bind['asm_artifacts'])
    require(sha(_project_path(root / 'tools/destiny_skill_assets/latest/probe_current_ability_bind_followup.py')) == bind['analysis_tool_sha256']
            and len(bind['asserted_instructions']) == 57 and len(bind['current_compiler_schemas']) == 8,
            'Bind follow-up tool/scope differs')
    for row in bind['asserted_instructions']:
        bytes_at(row['rva'], row['raw_hex'], 'Bind follow-up original instruction changed')
    accounting = bind['wrapper_offset_accounting']
    require(accounting['original_wrapper_add'] + accounting['original_source_relative_pointer'] == accounting['serialized_callback_offset'] == 192,
            'Bind wrapper relative-pointer offset accounting differs')
    positive = {'native_input_reference_to_named_tag_slot_verified', 'typed_component_query_to_named_base_slot_verified',
                'conditional_base_to_active_interface_copy_verified', 'native_per_slot_input_dispatch_verified',
                'bounded_wrapper_argument_provider_verified'}
    for flag, value in bind['confirmed'].items():
        require(bool(value) == (flag in positive), 'Static bind follow-up promoted: ' + flag)

    provider = read(out / 'current_ability_bind_followup/current_ability_provider_probe.json')
    records(provider['evidence_inputs'] + provider['dependencies'] + provider['script_reflection_sources'])
    require(sha(_project_path(root / 'tools/destiny_skill_assets/latest/probe_current_ability_provider.py')) == provider['analysis_tool_sha256']
            and len(provider['asserted_instructions']) == 42 and len(provider['functions']) == 8,
            'Current player record provider tool/scope differs')
    for row in provider['asserted_instructions']:
        bytes_at(row['rva'], row['raw_hex'], 'Current player record provider instruction differs')
    for row in provider['functions']:
        require(sha(_project_path(Path(row['asm_path']))) == row['asm_sha256'], 'Current player record provider ASM differs')
    filters = provider['declaration_filter']
    require(filters['compiler_rows_examined'] == 25988 and filters['eligible_count'] == 306
            and not filters['actual_exact_fields'] and not filters['parser_refusals'] and len(filters['covering_only_candidates']) == 9,
            'Current player record bounded declaration filter differs')
    require(not provider['actual_provider_chain']['selected_wrapper_interface_verified']
            and not provider['actual_provider_chain']['wrapper_promoted_to_bind_base_abilities']
            and provider['script_method_body_refusal']['native_return_constant_is_not_import_body'],
            'Current input provider/type or script name promoted')
    positive = {'original_player_record_provider_instructions_verified', 'original_twelve_slot_copy_instructions_verified',
                'dynamic_import_name_selector_verified'}
    for flag, value in provider['confirmed'].items():
        require(bool(value) == (flag in positive), 'Current player provider evidence promoted: ' + flag)

    typed = read(out / 'current_ability_typed_record/current_typed_player_record_probe.json')
    records(typed['evidence_inputs'] + typed['dependencies'] + typed['asm_artifacts'])
    require(sha(_project_path(root / 'tools/destiny_skill_assets/latest/probe_current_typed_player_record.py')) == typed['analysis_tool_sha256']
            and typed['current_image_sha256'] == hashlib.sha256(image).hexdigest()
            and len(typed['asserted_instructions']) == 65 and len(typed['asm_artifacts']) == 12,
            'Current typed player input provenance/scope differs')
    for row in typed['asserted_instructions']:
        bytes_at(row['rva'], row['raw_hex'], 'Current typed player input instruction differs')
    require({r['schema'] for r in typed['original_type_joins']} == {'80803905', '80809AD8', '80803833'},
            'Current typed player input descriptor identities differ')
    for row in typed['original_type_joins']:
        bytes_at(row['global_rva'], row['global_original_hex'], 'Current typed input descriptor pointer differs')
        for identity in row['identity_rows']:
            at = int(identity['identity_row_rva'], 16)
            require(int.from_bytes(image[at:at + 8], 'little') == int(row['descriptor'], 16)
                    and f'{int.from_bytes(image[at + 8:at + 12], "little"):08X}' == identity['name_hash'],
                    'Current typed input immutable descriptor identity row differs')
    positive = {'player_native_subrecord_type_verified', 'conditional_modifier_slot_writer_verified',
                'static_selector7_callback_provider_verified', 'slot_reference_resource_type_and_component_consumer_verified'}
    for flag, value in typed['confirmed'].items():
        require(bool(value) == (flag in positive), 'Current typed input chain promoted: ' + flag)

    report = read(out / 'current_codec_followup/current_control_codec_probe.json')
    require(report['current_executable_sha256'] == lock['exe_sha256']
            and report['current_image']['sha256'] == hashlib.sha256(image).hexdigest(), 'Complete wrapper provenance differs')
    for path, digest in report['evidence_inputs'].items():
        require(sha(_project_path(root / path)) == digest, 'Current wrapper dependency changed: ' + path)
    require(report['analysis_tool_sha256'] == sha(_project_path(root / 'tools/destiny_skill_assets/latest/probe_current_control_codec.py'))
            and report['decoder_tool_sha256'] == sha(_project_path(Path(decoder.__file__))), 'Current wrapper/independent math tool changed')
    require(len(report['functions']) == len(report['asm_artifacts']) == 25 and len(report['asserted_instructions']) == 10,
            'Current wrapper bounded code scope differs')
    for function in report['functions']:
        for part in function['parts']:
            start, end = int(part['start_rva'], 16), int(part['end_rva'], 16)
            require(start < end and hashlib.sha256(image[start:end]).hexdigest() == part['sha256'], 'Current wrapper original bytes differ')
    for at, row in report['asserted_instructions'].items():
        bytes_at(at, row['raw_hex'], 'Current wrapper instruction differs')
    for row in report['asm_artifacts']:
        require(sha(out / row['path']) == row['sha256'], 'Current wrapper ASM changed')
    emulation = report['emulation']
    require(not any(emulation[k] for k in ('host_dll_executed', 'game_started', 'old_backend_executed', 'fabricated_runtime_cache')),
            'Offline current wrapper execution boundary changed')
    masks = emulation['original_current_mask_initializer_execution']
    require(len(masks) == 2, 'Current mask initializer evidence missing')
    for row in masks:
        bytes_at(row['function_rva'], row['raw_hex'], 'Current mask initializer bytes differ')
        bytes_at(row['source_rva'], row['original_source_raw_hex'], 'Current mask immutable source differs')
        bytes_at(row['destination_rva'], row['destination_snapshot_before_hex'], 'Current mask original zero baseline differs')
        require(row['destination_snapshot_before_hex'] == '00' * 16 and row['exact_copy_verified'] and not row['manually_filled']
                and row['destination_after_original_function_hex'] == row['original_source_raw_hex'], 'Current mask execution promoted/manual fill')
        require(emulation['executed_instruction_counts'][row['function_rva']] == 1, 'Original initializer was not actually executed once')
    descriptor = emulation['descriptor_snapshot_read']
    bytes_at(descriptor['pointer_rva'], descriptor['pointer_raw_hex'], 'Current type1 descriptor pointer differs')
    bytes_at(descriptor['target_rva'], descriptor['original_target_raw_hex'], 'Current type1 descriptor snapshot differs')
    require(not descriptor['initialized_in_game_type_identity_verified'] and not descriptor['modified_or_fabricated'],
            'Current type1 conditional dispatch promoted')
    for baseline in report['original_zero_mask_rejected_baselines']:
        require(baseline['rejected_as_current_initialized_codec_equivalence'] and baseline['translation_max_absolute_error'] > .1,
                'Original uninitialized wrapper refusal disappeared')
    index_record = report['source_structure_index']
    require(sha(out / index_record['path']) == index_record['sha256'], 'Current source structure index changed')
    index = read(out / index_record['path'])
    require(index['requested'] == index['parsed'] == len(index['entries']) == 6633 and not index['missing'] and not index['rejected'],
            'Current source structure index scope differs')
    for row in index['entries']:
        require(sha(out / 'raw' / (row['hash'] + '.bin')) == row['source_sha256'] and row['serialized_structure_parsed']
                and not any(row[k] for k in ('numerical_output_for_this_file_verified', 'rig_binding_verified', 'skill_binding_verified')),
                'Current source structure index changed/promoted: ' + row['hash'])
    samples = floats = integer_frames = 0
    errors = dict(rotation=0., translation=0., scale=0.)
    for row in report['files']:
        raw = (out / 'raw' / (row['hash'] + '.bin')).read_bytes()
        require(hashlib.sha256(raw).hexdigest() == row['source_sha256'], 'Current complete wrapper source changed')
        clip = decoder.parse_clip(raw)
        require(sha(out / row['exported_path']) == row['exported_sha256'] and row['frames'] == clip['frames']
                and row['channel_span'] == clip['channel_span'], 'Current independent array export differs')
        with np.load(out / row['exported_path'], allow_pickle=False) as arrays:
            for sample in row['comparisons']:
                native = np.array(sample['native_output_xyzw_translation_scale'], dtype=np.float32)
                actual, masks = decoder.evaluate_clip(clip, sample['time_in_frames'])
                require(native.shape == actual.shape == (clip['channel_span'], 8) and np.isfinite(native).all(), 'Current wrapper output extent/finite differs')
                require(hashlib.sha256(native.tobytes()).hexdigest() == sample['current_byte_output_sha256']
                        and hashlib.sha256(actual.tobytes()).hexdigest() == sample['current_math_output_sha256'], 'Current wrapper/reference sample hash differs')
                require(np.all(abs(native - actual) <= np.maximum(np.float32(1e-5), abs(native) * np.float32(1e-6))),
                        'Current wrapper/reference numeric comparison fails')
                for key, columns in (('rotation', slice(0, 4)), ('translation', slice(4, 7)), ('scale', slice(7, 8))):
                    error = float(np.max(abs(native[:, columns] - actual[:, columns])))
                    require(error == sample['max_absolute_error'][key], 'Current wrapper error aggregate differs')
                    errors[key] = max(errors[key], error)
                if sample['time_in_frames'].is_integer():
                    frame = int(sample['time_in_frames'])
                    require(np.array_equal(arrays['rotation_xyzw'][frame], actual[:, :4])
                            and np.array_equal(arrays['translation'][frame], actual[:, 4:7])
                            and np.array_equal(arrays['scale'][frame], actual[:, 7:8]), 'Current exported integer frame differs')
                floats += actual.size
                samples += 1
            for i, key in enumerate(('scale_present', 'rotation_present', 'translation_present')):
                require(np.array_equal(arrays[key], masks[i]), 'Current exported stored-channel mask differs')
        integer_frames += clip['frames']
        old = row['prior_inferred_npz_comparison']
        if old is not None:
            require(sha(out / old['path']) == old['sha256'] and not old['old_decoder_executed'] and not old['old_file_modified'],
                    'Prior inferred source changed/old backend executed')
        require(not any(row[k] for k in ('complete_current_game_decoder_equivalence_verified', 'bone_pose_solver_verified', 'skill_binding_verified'))
                and all(row[k] is None for k in ('fps', 'duration_seconds', 'view', 'phase', 'variant', 'event_times')),
                'Control array export promoted to skill clip')
    summary = report['summary']
    require(len(report['files']) == summary['exported_files'] == 11 and not report['rejected']
            and samples == summary['native_sample_count'] == 1098 and floats == summary['native_compared_float_count'] == 174344
            and integer_frames == summary['exported_integer_frames'] == 1076 and errors == summary['max_absolute_error'],
            'Current complete wrapper scope/aggregate differs')
    positive = {'current_type0_declaration_and_instruction_layout_traced', 'current_type1_signed_linear_quantization_instruction_verified',
                'current_type1_linear_tangents_after_range_transform_instruction_verified', 'current_type3_scale_range_offset_instruction_order_verified',
                'finite_current_wrapper_sample_parity_verified', 'current_mask_initializer_bytes_and_exact_execution_verified'}
    for flag, value in report['confirmed'].items():
        require(bool(value) == (flag in positive), 'Current complete wrapper evidence promoted: ' + flag)

    starts = read(out / 'current_codec_type_followup/current_starts_type_probe.json')
    require(sha(_project_path(root / 'tools/destiny_skill_assets/latest/probe_current_starts_type.py')) == starts['analysis_tool_sha256'],
            'Current starts descriptor type probe changed')
    for path, digest in starts['evidence_inputs'].items():
        require(sha(_project_path(root / path)) == digest, 'Current starts descriptor dependency changed')
    for at, row in starts['asserted_instructions'].items():
        bytes_at(at, row['raw_hex'], 'Current starts descriptor original instruction differs')
    for row in starts['asm_artifacts']:
        require(sha(out / row['path']) == row['sha256'], 'Current starts descriptor ASM differs')
    identity = starts['descriptor_identity_join']
    for at, raw in ((identity['pointer_rva'], identity['pointer_raw_hex']),
                    (identity['descriptor_rva'], identity['snapshot_first_dword_hex']),
                    (identity['identity_row_rva'], identity['identity_row_raw_hex'])):
        bytes_at(at, raw, 'Current starts descriptor immutable type identity differs')
    require(identity['source_schema'] == '80800007' and identity['declared_size'] == 4
            and starts['summary']['real_current_type1_payloads_checked'] == len(starts['sources']) == 4198,
            'Current starts descriptor/source scope differs')
    for row in starts['sources']:
        raw = (out / 'raw' / (row['hash'] + '.bin')).read_bytes()
        at = row['starts_metadata_offset']
        require(hashlib.sha256(raw).hexdigest() == row['source_sha256']
                and raw[at:at + 16].hex() == row['starts_metadata_hex']
                and hashlib.sha256(raw[at + 16:at + 16 + row['starts_count'] * 2]).hexdigest() == row['starts_bytes_sha256']
                and row['actual_element_class'] == '80800006' and row['serialized_stride'] == 2,
                'Current real serialized short starts identity/extent differs')
    positive = {'starts_comparison_descriptor_current_source_identity_join_verified',
                'original_constructor_sets_first_dword_invalid_and_metadata_pointer_static_dataflow_verified',
                'actual_source_starts_short_array_identity_and_extent_verified'}
    for flag, value in starts['confirmed'].items():
        require(bool(value) == (flag in positive), 'Current starts descriptor type identity promoted: ' + flag)
    require(not any(starts[k] for k in ('vm_executed', 'old_backend_executed', 'game_started', 'host_dll_executed', 'fabricated_runtime_cache')),
            'Current starts static probe execution boundary changed')

    catalog_evidence = read(out / 'loadout_catalog_evidence.json')
    generator = _project_path(root / 'tools/destiny_skill_assets/build_guardian_loadout_catalog.py')
    require(catalog_evidence['tool_sha256'] == sha(generator), 'Common catalogue generator changed')
    records(catalog_evidence['inputs'] + [catalog_evidence['output']])
    common = read(_project_path(Path(catalog_evidence['output']['path'])))
    ui = read(_project_path(root / 'src/main/resources/assets/destiny2mod/skill_catalog.json'))
    identity = lambda row: (row['character_class'], row['element'], row['category'], row['inventory_hash'])
    require(len(common['entries']) == catalog_evidence['entries'] == 433
            and {identity(r) for r in common['entries']} == {identity(r) for r in ui['entries']}, 'Common/UI catalogue identity differs')
    require(len(catalog_evidence['metadata_checks']) == catalog_evidence['passive_rows'] == 240
            and not common['native_skill_animation_binding_verified'] and not common['passive_configuration_is_gameplay']
            and not any(r['runtime_available'] for r in common['entries'] if r['category'] in ('aspect', 'fragment')),
            'Saved passive configuration promoted to gameplay')
    client_path = out / 'loadout_client_validation.json'
    client = read(client_path)
    records([client['receipt'], client['log'], client['test_source']])
    for row in client['captures']:
        require(sha(_project_path(Path(row['path']))) == row['sha256'], 'Actual loadout client stable screenshot changed')
    require(client['passed'] and client['actual_gui_c2s_s2c_and_same_save_rejoin_verified']
            and client['real_server_snapshots'] == 13 and len(client['captures']) == 9
            and not any(client[k] for k in ('native_skill_animation_verified', 'multiplayer_verified', 'passive_effects_verified')),
            'Actual loadout GUI receipt missing/promoted')

    arc_path = out / 'existing_arc_two_client_validation.json'
    arc = read(arc_path)
    records(arc['inputs'] + [arc['fixture'], arc['runner'], arc['existing_optional_animator']])
    require(arc['analysis_tool_sha256'] == sha(_project_path(root / 'tools/tests/verify_guardian_action_clients.py')),
            'Actual two-client independent receipt validator changed')
    for row in arc['captures']:
        require(sha(_project_path(Path(row['path']))) == row['sha256'], 'Actual Arc two-client screenshot changed')
        view = row['actual_view']
        if row['label'].endswith('-active'):
            require(view['motionActive'] and view['actionLayerActive']
                    and view['time'] - view['start'] >= (8 if view['stage'] == 4 else 5),
                    'Actual Arc screenshot was captured before the required middle pose/layer')
        else:
            require(view['action'] == 0 and not view['motionActive'] and not view['actionLayerActive'],
                    'Actual Arc ending/cancel screenshot retains an action layer')
    require(arc['passed'] and arc['player_animator_installed_on_both_clients']
            and arc['actual_existing_arc_owner_fp_tp_remote_tracking_verified']
            and arc['actual_existing_arc_cancel_before_release_and_deployed_cleanup_verified']
            and arc['fixture_budget_reset_between_cases'] and len(arc['captures']) == 16
            and len(arc['paired_owner_observer_actions']) == 4
            and not any(arc[k] for k in ('native_skill_animation_verified', 'all_multiplayer_scenarios_verified',
                        'first_native_end_to_end_sample_verified', 'passive_effects_verified')),
            'Existing manual Arc multiplayer regression missing/promoted to native sample acceptance')
    lifecycle_path = out / 'existing_arc_lifecycle_validation.json'
    lifecycle = read(lifecycle_path)
    records(lifecycle['inputs'] + lifecycle['fixture_sources'])
    require(lifecycle['analysis_tool_sha256'] == sha(_project_path(root / 'tools/tests/verify_guardian_lifecycle_clients.py')),
            'Actual lifecycle independent receipt validator changed')
    for row in lifecycle['captures']:
        require(sha(_project_path(Path(row['path']))) == row['sha256'], 'Actual lifecycle screenshot changed')
    require(lifecycle['passed'] and lifecycle['actual_existing_arc_real_death_respawn_dimension_tracking_reentry_verified']
            and lifecycle['actual_scenarios'] == 6 and len(lifecycle['captures']) == 20
            and lifecycle['actual_server_snapshots'] == 12 and len(lifecycle['respawn_replacements']) == 2
            and lifecycle['original_wrapper_exit'] == 1 and lifecycle['original_child_process_exit_unavailable']
            and lifecycle['game_assertion_receipts_and_completed_gradle_logs_verified']
            and not any(lifecycle[k] for k in ('native_skill_animation_verified', 'first_native_end_to_end_sample_verified',
                        'all_multiplayer_scenarios_verified', 'moving_or_weapon_pose_compatibility_verified')),
            'Actual lifecycle evidence absent or promoted beyond its bounded scenarios')
    movement_path = out / 'existing_arc_movement_validation.json'
    movement = read(movement_path)
    historical_movement_records(movement['inputs'] + [movement['numeric_validator']])
    require(movement['analysis_tool_sha256'] == sha(_project_path(root / 'tools/tests/collect_guardian_movement_evidence.py')),
            'Actual movement evidence collector changed')
    for row in movement['pictures']:
        require(sha(_project_path(Path(row['path']))) == row['sha256'], 'Actual movement screenshot changed')
    require(movement['passed'] and len(movement['checks']) == 129 and all(r['passed'] for r in movement['checks'])
            and len(movement['pictures']) == 24 and movement['game_assertion_receipts_and_completed_logs_verified']
            and movement['actual_existing_arc_empty_hand_walk_jump_crouch_numeric_composition_verified']
            and movement['manual_png_review_required'] and not movement['visual_review_automatically_inferred']
            and not any(movement[k] for k in ('native_skill_animation_verified', 'held_mod_weapon_verified',
                        'all_multiplayer_scenarios_verified', 'first_native_end_to_end_sample_verified',
                        'full_first_person_grip_or_framing_quality_verified')),
            'Actual empty-hand movement evidence absent or promoted beyond its bounded scenarios')
    visual_path = out / 'existing_arc_movement_visual_review.json'
    visual = read(visual_path)
    require(visual['run_id'] == movement['run_id'] and visual['actual_pngs_manually_viewed'] and len(visual['pictures']) == 3
            and not visual['native_skill_animation_verified'] and not visual['full_first_person_grip_or_framing_quality_verified'],
            'Actual selected movement PNG review scope differs')
    for row in visual['pictures']:
        require(sha(_project_path(Path(row['path']))) == row['sha256'] and any(p['sha256'] == row['sha256'] for p in movement['pictures']),
                'Manually viewed movement PNG differs from actual final capture')
    weapon_path = out / 'existing_arc_weapon_action_validation.json'
    weapon = read(weapon_path)
    records(weapon['inputs'] + [weapon['numeric_validator']])
    require(weapon['analysis_tool_sha256'] == sha(_project_path(root / 'tools/tests/collect_guardian_weapon_action_evidence.py')),
            'Actual weapon/action evidence collector changed')
    for row in weapon['pictures']:
        require(sha(_project_path(Path(row['path']))) == row['sha256'], 'Actual weapon/action screenshot changed')
    require(weapon['passed'] and len(weapon['checks']) == 127 and all(r['passed'] for r in weapon['checks'])
            and len(weapon['pictures']) == 16 and weapon['game_assertion_receipts_and_completed_logs_verified']
            and weapon['actual_existing_one_gun_manual_throw_four_cases_verified']
            and weapon['actual_busy_rejection_and_fresh_shot_positive_verified']
            and weapon['actual_accepted_reload_before_and_during_throw_verified']
            and weapon['captured_before_throw_projection_fix'] and weapon['manual_png_review_required']
            and not any(weapon[k] for k in ('native_skill_animation_verified', 'current_native_pose_backend_verified',
                        'observed_reload_or_ads_concurrency_is_approved_design', 'updated_throw_first_person_framing_verified',
                        'all_weapons_or_multiplayer_scenarios_verified', 'first_native_end_to_end_sample_verified',
                        'visual_review_automatically_inferred', 'first_person_grip_framing_verified',
                        'third_person_weapon_reload_clip_verified')),
            'Finite existing-gun evidence absent or promoted to new FP/native/all-weapons acceptance')
    weapon_visual_path = out / 'existing_arc_weapon_action_visual_review.json'
    weapon_visual = read(weapon_visual_path)
    require(weapon_visual['run_id'] == weapon['run_id'] and weapon_visual['actual_selected_pngs_manually_viewed']
            and len(weapon_visual['pictures']) == 3 and weapon_visual['captured_before_throw_projection_fix']
            and not weapon_visual['native_skill_animation_verified'] and not weapon_visual['full_first_person_grip_framing_verified'],
            'Selected existing-gun PNG review scope differs')
    for row in weapon_visual['pictures']:
        require(sha(_project_path(Path(row['path']))) == row['sha256'] and any(p['sha256'] == row['sha256'] for p in weapon['pictures']),
                'Manually viewed gun PNG differs from actual frozen capture')
    projection_path = out / 'existing_arc_throw_projection_validation.json'
    projection = read(projection_path)
    records(projection['inputs'])
    require(projection['analysis_tool_sha256'] == sha(_project_path(root / 'tools/tests/collect_guardian_throw_projection_evidence.py')),
            'Actual throw projection evidence collector changed')
    for row in projection['pictures']:
        require(sha(_project_path(Path(row['path']))) == row['sha256'], 'Actual throw projection PNG changed')
    require(projection['passed'] and projection['independent_projection_checks'] == 162
            and projection['real_post_fix_casts'] == 6 and projection['real_post_fix_captures'] == 30
            and len(projection['pictures']) == 60 and projection['game_assertion_receipts_and_completed_logs_verified']
            and projection['actual_existing_manual_throw_hidden_gun_projection_fix_verified']
            and projection['before_ads_armor_opening_visible_vertices'] == 0
            and projection['after_ads_armor_opening_visible_vertices'] == 681
            and projection['middle_hand_socket_below_viewport'] and projection['late_arm_entirely_outside_viewport']
            and projection['manual_png_review_required']
            and not any(projection[k] for k in ('native_skill_animation_verified', 'first_native_end_to_end_sample_verified',
                        'full_first_person_grip_framing_verified', 'post_fix_multiplayer_retested',
                        'all_weapon_fov_armor_scenarios_verified', 'counterfactual_is_actual_screenshot',
                        'visual_review_automatically_inferred')),
            'Finite actual throw projection correction promoted beyond its actual scope')
    projection_visual_path = out / 'existing_arc_throw_projection_visual_review.json'
    projection_visual = read(projection_visual_path)
    require(projection_visual['run_id'] == projection['runs'][1]['run_id']
            and projection_visual['actual_selected_pngs_manually_viewed'] and len(projection_visual['pictures']) == 3
            and not any(projection_visual[k] for k in ('native_skill_animation_verified',
                        'full_first_person_grip_framing_verified', 'post_fix_multiplayer_retested',
                        'selected_review_is_full_thirty_image_acceptance')),
            'Actual selected projection PNG review scope differs')
    for row in projection_visual['pictures']:
        require(sha(_project_path(Path(row['path']))) == row['sha256'] and any(
                    p['sha256'] == row['sha256'] and p['run_id'] == projection_visual['run_id']
                    for p in projection['pictures']), 'Selected projection PNG differs from actual post-fix capture')
    lift_stop_path = out / 'existing_arc_lift_stop_validation.json'
    lift_stop = read(lift_stop_path)
    historical_v18_records(lift_stop['inputs'])
    require(lift_stop['analysis_tool_sha256'] == sha(_project_path(root / 'tools/tests/verify_guardian_stop_ownership.py'))
            and lift_stop['passed'] and lift_stop['failed_before'] == 2
            and lift_stop['bounded_stop_ownership_regressions_passed'] == 3
            and lift_stop['current_unified_server_tests_passed'] == 31
            and lift_stop['actual_production_lift_throw_landing_same_tick_counterexample_verified']
            and lift_stop['actual_production_release_and_single_budget_spend_verified']
            and lift_stop['matching_lift_landing_still_ends_visual'] and lift_stop['stopped_lift_cannot_revive']
            and lift_stop['same_tick_replacement_throw_survives'] and lift_stop['client_decision_uses_production_sequence']
            and lift_stop['wire_fields'] == 6 and lift_stop['protocol_version'] == '18'
            and not any(lift_stop[k] for k in ('actual_multiplayer_visual_verified',
                        'all_STOP0_instance_ordering_resolved', 'native_skill_animation_verified',
                        'first_native_end_to_end_sample_verified', 'native_release_event_time_verified')),
            'Bounded lift stop counterexample/fix missing or promoted to rendered/native/global acceptance')
    return dict(**validate_rig_followup(out, root, image, read, sha, require),
                historical_movement_source_resolutions=historical_source_resolutions,
                historical_existing_arc_lift_stop=dict(report=str(lift_stop_path), sha256=sha(lift_stop_path),
                    failed_before=2, bounded_server_regressions_passed=3, unified_server_tests_passed=31,
                    source_index_sha256='b70cf8d04faa8f81899f2bd6a90a3bcc242cb3211813dcc96e363411eb9acb8d',
                    captured_protocol_version='18', current_revision_retested_by_this_receipt=False,
                    rendered_multiplayer_verified=False, native_sample_verified=False, all_stop_ordering_resolved=False),
                current_existing_arc_throw_projection=dict(report=str(projection_path), sha256=sha(projection_path),
                    actual_post_fix_casts=6, actual_post_fix_pngs=30, independent_projection_checks=162,
                    selected_post_pngs_manually_viewed=3, opening_crop_fixed=True,
                    middle_and_late_framing_gap_remains=True, native_sample_verified=False,
                    full_fp_grip_framing_verified=False, post_fix_multiplayer_retested=False),
                current_existing_arc_weapon_action=dict(report=str(weapon_path), sha256=sha(weapon_path),
                    weapon='1946491241', finite_cases=4, numeric_checks=127, captures=16,
                    captured_before_throw_projection_fix=True, selected_pngs_manually_viewed=3,
                    native_sample_verified=False, full_fp_grip_framing_verified=False),
                current_existing_arc_movement=dict(report=str(movement_path), sha256=sha(movement_path),
                    empty_hand_combinations=3, control_and_action_scenes=6, numeric_checks=129, captures=24,
                    selected_pngs_manually_viewed=3, visual_review_sha256=sha(visual_path),
                    held_mod_weapon_verified=False, native_sample_verified=False),
                current_existing_arc_lifecycle=dict(report=str(lifecycle_path), sha256=sha(lifecycle_path),
                    scenarios=6, stable_captures=20, original_wrapper_exit=1,
                    original_child_exit_unavailable=True, native_sample_verified=False),
                current_ability_bind_followup=dict(original_instruction_sites=57, input_consumer_chain_verified=True, skill_binding_verified=False),
                current_player_record_provider=dict(original_instruction_sites=42, original_record_provider_verified=True,
                    concrete_record_type_verified=True, source_schema='80803905', typed_followup_instruction_sites=65,
                    selected_bind_interface_verified=False, skill_binding_verified=False),
                current_complete_control_wrapper=dict(files=11, source_structures=6633, native_samples=samples, compared_floats=floats,
                    integer_frames=integer_frames, max_absolute_error=errors, original_mask_initializers_executed=2,
                    type1_runtime_identity_verified=False, full_game_decoder_verified=False, rig_or_skill_binding_verified=False),
                current_starts_descriptor=dict(real_short_sources=4198, current_integer_comparison_owner_verified=True,
                    runtime_descriptor_source_id_writer_verified=False, full_game_decoder_verified=False),
                shared_guardian_catalogue=dict(entries=433, explicit_passive_capacity_cost_checks=240, passive_effects_implemented=False),
                current_loadout_client=dict(report=str(client_path), sha256=sha(client_path), stable_captures=9,
                    actual_c2s_s2c_and_same_save_rejoin_verified=True, native_skill_or_multiplayer_verified=False),
                current_existing_arc_two_clients=dict(report=str(arc_path), sha256=sha(arc_path), stable_captures=16,
                    matched_owner_observer_action_packets=4, actual_owner_fp_tp_remote_pose_regression_verified=True,
                    actual_cancel_before_release_and_deployed_cleanup_verified=True,
                    native_skill_sample_verified=False, all_multiplayer_scenarios_verified=False))
