"""Reconcile build-86657 source audits and the candidate-layer HTML preview.

The summary separates original mechanisms with supplied inputs from actual
grenade dispatch, live inputs, browser reproduction and Minecraft export.
Run the source audits, HTML bundle and browser checks before this script.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
DEST = _project_path(ROOT / 'art/abilities/d2_pulse_86657/analysis')


def digest(data):
    return hashlib.sha256(data).hexdigest()


def main():
    inputs = {}

    def read(name):
        path = DEST / name
        data = path.read_bytes()
        inputs[name] = dict(bytes=len(data), sha256=digest(data))
        return json.loads(data)

    base = read('summary.json')
    dispatch = read('dispatch/summary.json')
    material = read('material_link/audit.json')
    cpu = read('cpu_oracle/native_check.json')
    shell = read('shell/summary.json')
    shell_vm = read('shell/native_vm_checks.json')
    shell_material = read('shell/80FC7095_material.json')
    shell_program = read('shell/80BFB111_program.json')
    selection = read('native_selection/summary.json')
    selection_engine = read('native_selection/engine_evidence.json')
    selection_cases = read('native_selection/controlled_selection_cases.json')
    records = read('record_producer/audit.json')
    scene = read('scene_inputs/audit.json')
    scene_sources = read('scene_inputs/source_manifest.json')
    entity_parameters = read('entity_parameters/audit.json')
    selected_entities = read('selected_entities/audit.json')
    selected_sources = read('selected_entities/source_manifest.json')
    definitions = read('record_definitions/audit.json')
    context = read('context_producers/summary.json')
    context_checks = read('context_producers/controlled_checks.json')
    context_sources = read('context_producers/source_manifest.json')
    context_binding = read('context_producers/component_binding.json')
    admission = read('queue_admission/audit.json')
    skill_reference = read('skill_entity_reference/audit.json')
    shell_routes = read('shell_routes/audit.json')
    shell_route_sources = read('shell_routes/source_manifest.json')
    shell_route_tables = read('shell_routes/selection_table_coverage.json')
    snapshot_coverage = read('snapshot_coverage/audit.json')
    callback = read('callback_dispatch/summary.json')
    callback_checks = read('callback_dispatch/controlled_callback_checks.json')
    callback_sources = read('callback_dispatch/source_manifest.json')
    secondary_text = read('callback_dispatch/secondary_text_candidate.json')
    secondary_checks = read('callback_dispatch/secondary_path_controlled_check.json')
    protected = read('protected_routes/summary.json')
    protected_checks = read('protected_routes/controlled_routes.json')
    protected_sources = read('protected_routes/source_manifest.json')
    producer_windows = read('protected_routes/producer_windows.json')
    protected_binding = read('protected_routes/source_binding.json')
    html_inputs = read('html_repro/inputs_manifest.json')
    html_assets = read('html_repro/asset_manifest.json')
    html_package = read('html_repro/package_manifest.json')
    html_bundle = read('html_repro/bundle_check.json')
    html_browser = read('html_repro/browser_verification.json')

    def check_file(record, directory=ROOT):
        path = directory / record['path']
        payload = path.read_bytes()
        assert digest(payload) == record['sha256'], str(path)
        if 'bytes' in record:
            assert len(payload) == record['bytes'], str(path)
        return payload

    assert base['missing_dependencies'] == 0
    assert dispatch['focus_reference_is_typed_tag_array']
    assert dispatch['all_three_stored_reference_offsets_revalidated']
    assert dispatch['effect_tables'] == 9
    assert dispatch['selected_owner_appearances'] == 13
    assert not dispatch['original_skill_hash_dispatch_verified']
    assert material['native_execution']['passed']
    assert len(material['native_execution']['cases']) == 3
    assert len(material['native_execution']['raster_chain_cases']) == 3
    assert not cpu['original_text_modified']
    assert cpu['history']['source_program_seed_flag'] == 0
    assert shell_vm['age_cases'] == 101
    assert shell_vm['stage4_max_absolute_error'] == 0
    assert shell_material['source_sampler_descriptors_verified']
    assert selection['native_selection_under_supplied_inputs_verified']
    assert selection['source_materials'] == 102
    assert selection['controlled_cases'] == len(selection_cases['cases']) == 18
    assert selection['three_roots_traversed'] == [0x80, 0x98, 0xB0]
    assert not selection['original_skill_dispatch_verified']
    assert not selection_cases['actual_entity_creation_executed']
    assert not selection_cases['actual_skill_inputs_verified']
    assert not selection_cases['original_text_modified']
    actual_tags = [c['tag'] for c in selection_cases['cases'][0]['callback_calls']
                   if c['root_index'] == 1]
    assert actual_tags == ['80BFB150', '80C660D3', '80B3AC18']
    assert records['native_execution']['passed']
    assert not records['structures_identical']
    assert not records['per_slot_record_may_be_called_opacity']
    record_checks = records['native_execution']
    assert [len(record_checks[k]) for k in ('record_product_cases',
            'source_evaluator_cases', 'independent_header_update_cases')] == [3, 5, 3]
    assert all(c['per_slot_records_unchanged'] for c in
               record_checks['independent_header_update_cases'])
    assert scene['native_execution']['passed']
    scene_checks = scene['native_execution']
    assert not scene_checks['original_text_modified']
    assert not scene_checks['game_process_started_or_modified']
    assert [len(scene_checks[k]) for k in ('depth_cases', 'view_cases',
            'frame_exposure_cases')] == [6, 3, 4]
    # Preserve the actual UNPCKLPS ordering: z is E, not 16*q.
    for case in scene_checks['frame_exposure_cases']:
        x, y, z, w = case['cb13_vec1']
        assert x == z and y == 16 * w
    assert not scene['depth']['live_surface_identity_verified']
    assert not scene['frame_exposure']['live_values_verified']
    assert not scene['cb8']['dynamic_producer_verified']
    parameter_checks = entity_parameters['native_execution']
    assert parameter_checks['passed'] and len(parameter_checks['cases']) == 7
    assert not parameter_checks['actual_entity_creation_executed']
    assert not parameter_checks['actual_template_resolution_executed']
    assert not parameter_checks['actual_skill_inputs_verified']
    assert not parameter_checks['original_text_modified']
    assert [e['tag'] for e in selected_entities['ordered_entities']] == actual_tags
    assert len(selected_entities['sequences']) == 4
    assert len(selected_entities['work_dependencies']) == 29
    compare = selected_entities['candidate_comparison']
    assert not any(compare['shell_exact_matches_in_decoded_route'].values())
    assert compare['shared_file_texture_tags_with_shell'] == ['80C70DC5']
    for tag, record in selected_sources['tags'].items():
        raw_source = (_project_path(ROOT / record['path'])).read_bytes()
        assert len(raw_source) == record['bytes']
        assert digest(raw_source) == record['sha256'], tag
    definition_checks = definitions['native_execution']
    assert definition_checks['passed']
    assert definitions['source_definition_binding_verified']
    assert not definitions['actual_skill_dispatch_verified']
    assert not definitions['original_loader_hash_to_handle_verified']
    assert not definitions['live_time_progression_verified']
    assert len(definition_checks['raw_resource_evaluator_cases']) == 12
    assert len(definition_checks['resource_forwarding_cases']) == 2
    assert all(c['stored_record_float34'] == 1 for c in definition_checks['raw_resource_evaluator_cases'])
    boundary_sources = [c['boundary_factor_source'] for c in definition_checks['raw_resource_evaluator_cases']]
    assert boundary_sources.count('original_5893A0_evaluator') == 10
    assert boundary_sources.count('sentinel_inherits_original_11EA602_xmm7_constant') == 2
    assert definitions['engine']['sentinel_boundary_constant']['load_rva'] == '011EA602'
    assert definitions['engine']['sentinel_boundary_constant']['value'] == 1
    assert {r['tag'] for r in definitions['resources']} == {'80F2F014', '80BC051A'}
    for resource in definitions['resources']:
        payload = (_project_path(ROOT / resource['file'])).read_bytes()
        assert digest(payload) == resource['sha256']
        assert resource['work_index'] == 2 and resource['callback_kind'] == 4
        assert resource['boundary_durations'] == [0, 0]
        for expression in resource['expressions'].values():
            assert expression['bytecode'] == '34003e00'
            assert expression['constants'] == [[1,1,1,1]]
            assert expression['bound_provider_count'] == 0
    assert context['native_controlled_checks_passed'] and context_checks['passed']
    assert context['controlled_cases'] == context_checks['total_cases'] == 11
    assert context['registered_component_to_context_source_path_verified']
    assert context['registered_callback_rva'] == '00CF3E00'
    assert context['context_producer_rva'] == '00CE7170'
    assert context['selected_table_tag'] == '80BFB0ED'
    assert context['category_literal'] == 1 and context['queued_context_bytes'] == 0x240
    assert not context['original_skill_event_verified']
    assert not context['category1_name_verified']
    assert not context['live_material_value_verified']
    assert not context_checks['original_text_modified']
    assert not context_checks['actual_entity_creation_executed']
    assert context_binding['table_field']['absolute_offset'] == 0xC70
    assert context_binding['table_field']['root_definition_delta'] == 0x1E0
    assert context_binding['table_field']['embedded_definition_delta'] == 0x38
    assert context_binding['instance_prefix']['stored_class'] == '8080388F'
    assert context_binding['definition_prefix']['stored_class'] == '80803B73'
    assert digest((_project_path(ROOT / context_binding['source'])).read_bytes()) == context_binding['sha256']
    admission_checks = admission['native_execution']
    assert admission_checks['passed'] and admission_checks['total_cases'] == 18
    assert len(admission_checks['admission_cases']) == 15
    assert len(admission_checks['budget_cases']) == 3
    assert not admission['original_code_modified']
    assert not admission['actual_skill_event_verified']
    assert not admission['live_registry_identity_verified']
    assert not admission['live_threshold_values_verified']
    assert not admission['actual_entity_creation_executed']
    assert admission_checks['budget_cases'][0]['selected_input_indices'] == [1,2]
    assert admission_checks['budget_cases'][0]['subsequent_consumption'] == [0,3]
    assert admission_checks['budget_cases'][1]['final_remaining_count'] == 4
    assert admission_checks['budget_cases'][2]['selected_input_indices'] == [3,2,1,0]
    source_table = admission['source_resource']
    assert source_table['tag'] == '80BFB0ED' and source_table['category_thresholds'] == [-1]*30
    assert digest((_project_path(ROOT / source_table['file'])).read_bytes()) == source_table['sha256']
    reference_checks = skill_reference['native_execution']
    assert reference_checks['passed'] and len(reference_checks['cases']) == 4
    assert skill_reference['definition68_consumer_verified']
    assert skill_reference['source_entity_component_query_verified']
    assert not skill_reference['original_inheritance_first_match_selection_verified']
    assert not skill_reference['field_may_be_named_spawn_entity']
    assert not reference_checks['original_type_inheritance_executed']
    assert not reference_checks['entity_creation_executed']
    assert not skill_reference['original_skill_dispatch_verified']
    ref_source = skill_reference['resources']['source']
    assert ref_source['reference_offset'] == 0x19D8 and ref_source['reference_delta'] == 0x68
    assert ref_source['embedded_definition_header_type'] == '8080436D'
    for resource in [ref_source,skill_reference['resources']['target_entity'],
                     *skill_reference['resources']['target_entity']['checked_prefix_components']]:
        assert digest((_project_path(ROOT / resource['file'])).read_bytes()) == resource['sha256']
    assert len(shell_routes['particle_reuse']) == 6
    assert shell_routes['selection_table_coverage']['owner_matches'] == []
    assert shell_route_tables['counts'] == dict(effect_tag_slots=22425,effect_tables=438,
                                               material_tag_slots=471,material_defaults=102)
    assert not shell_routes['boundary']['actual_skill_event_verified']
    assert not shell_routes['boundary']['minecraft_runtime_files_written']
    assert not shell_routes['boundary']['full_gameplay_package_components_scanned']
    shell_field = shell_routes['fixed_component_fields'][1]
    assert shell_field['source'] == '80BC3146' and shell_field['target'] == '80B80DE1'
    assert shell_field['source_offset'] == 0xC10 and shell_field['field_relative_to_root_definition'] == 0x180
    assert shell_field['component_pair']['definition']['header_type'] == '80803B73'
    for record in [shell_route_sources['script'],*shell_route_sources['helper_scripts'],
                   shell_route_sources['package_index'],*shell_route_sources['extraction_metadata'],
                   *shell_route_sources['focused_sources'].values()]:
        assert digest((_project_path(ROOT / record['path'])).read_bytes()) == record['sha256'],record['path']
    for record in [shell_routes['canonical_scan'],shell_routes['selection_table_coverage'],
                   shell_route_sources['scanned_source_manifest']]:
        assert digest((DEST / 'shell_routes' / record['path']).read_bytes()) == record['sha256']
    assert snapshot_coverage['second_text_mapping_verified']
    assert not snapshot_coverage['live_process_read_performed']
    assert not snapshot_coverage['protected_control_flow_semantics_verified_by_this_audit']
    for record in snapshot_coverage['verified_captures']:
        assert digest((_project_path(ROOT / record['file'])).read_bytes()) == record['sha256']
    assert callback_checks['passed'] and len(callback_checks['cases']) == 6
    assert callback['native_controlled_checks_passed'] and callback['controlled_callback_cases'] == 6
    assert callback['callback_bit8_transition_gate_verified_under_supplied_inputs']
    assert callback['definition_scalar15C_gates_CE7170']
    assert callback['matching_classes'] == callback['matching_type_registries'] == 121
    assert not callback['signature_is_proven_skill_event_hash']
    assert not callback['actual_method_dispatcher_verified']
    assert not callback['actual_event_identity_verified']
    assert not callback['actual_event_timing_verified']
    assert not callback['field_C10_root_definition_binding_verified']
    assert not callback_checks['original_text_modified']
    assert not callback_checks['actual_dispatcher_executed']
    assert not callback_checks['live_event_verified']
    assert digest((_project_path(ROOT / callback_sources['original_resource']['path'])).read_bytes()) == callback_sources['original_resource']['sha256']
    assert callback['secondary_text_mapping_verified'] and secondary_text['mapping_verified']
    assert secondary_text['sha256'] == callback['secondary_text_sha256'] == callback_sources['second_text_capture']['sha256']
    assert callback_sources['exe_sha256'] == snapshot_coverage['exe']['sha256']
    snapshot_sha = inputs['snapshot_coverage/audit.json']['sha256']
    assert snapshot_sha == callback['snapshot_coverage_sha256'] == secondary_text['mapping_evidence_sha256']
    assert snapshot_sha == callback_sources['second_text_capture']['mapping_evidence_sha256']
    assert len(secondary_checks['cases']) == callback['secondary_path_cases'] == 2
    assert not secondary_checks['original_text_modified'] and secondary_checks['absolute_va_bytes_preserved']
    assert not secondary_checks['live_game_started'] and not secondary_checks['actual_entity_creation_executed']
    for case in secondary_checks['cases']:
        assert case['steps'] == 151 and case['first_core_return'] is None
        assert not case['reached_template_boundary'] and not case['definition180_reads']
        assert case['final_instruction_va'] == '00007FF659F172B5'
        assert case['r14_final'] == '0000000000000000' and not case['substituted_calls']
        assert case['missing_memory'] == [dict(access=19,address='000000007FFE0014',bytes=4,
                                              instruction_va='00007FF659F172B5')]

    # The old two OS-page stops remain partial explorations. These new cases
    # explicitly supply a separately captured current-OS page and scratch state.
    assert protected['controlled_checks_passed'] and protected_checks['passed']
    assert protected['cases'] == len(protected_checks['cases']) == 12
    for key in ('original_C10_field_consumer_under_supplied_instance_verified',
                'CE9350_RSI_definition_binding_verified',
                'CE7790_R14D_is_fourth_argument_copy_verified',
                'CE9350_to_template_boundary_conditional_route_verified',
                'CF3E00_state174_or_instance1B8_choice_verified'):
        assert protected[key]
    assert not protected['CF3E00_definition180_reads_in_supplied_cases']
    assert not protected['actual_event_verified']
    assert not protected['live_original_input_values_verified']
    assert not protected['ready_to_port']
    assert not protected_checks['original_text_modified']
    assert protected_checks['absolute_va_bytes_preserved']
    assert not protected_checks['actual_entity_creation_executed']
    assert not protected_checks['original_game_started']
    assert not protected_checks['original_game_OS_environment_verified']
    assert protected_checks['synthetic_instance_and_resource_pool']
    assert protected_sources['snapshot_coverage_sha256'] == snapshot_sha
    assert protected_sources['executable']['sha256'] == snapshot_coverage['exe']['sha256']
    check_file(protected_sources['executable'])
    assert protected_sources['capture_image_base'] == callback_sources['capture_image_base']
    assert protected_sources['producer_windows'] == producer_windows
    assert len(producer_windows) == 5
    for record in producer_windows:
        assert record['all_instruction_boundaries_observed_in_supplied_execution']
        assert not record['complete_logical_function_claim']
    assert protected_sources['os_input'] == protected_checks['current_os_input']
    os_environment = protected_sources['os_input']
    assert os_environment['current_os_environment_only']
    assert not os_environment['original_game_snapshot']
    assert not os_environment['game_process_started_or_read']
    assert os_environment['bytes'] == 0x1000 and os_environment['address'] == '000000007FFE0000'
    check_file(os_environment, DEST / 'protected_routes')
    check_file(protected_sources['original_resource'])
    check_file(dict(path=protected_binding['file'], sha256=protected_binding['sha256']))
    assert protected_binding['sha256'] == protected_sources['original_resource']['sha256']
    assert protected_binding['instance_prefix'] == '130'
    assert protected_binding['instance_header_type'] == '8080388F'
    assert protected_binding['definition_prefix'] == 'A90'
    assert protected_binding['definition_header_type'] == '80803B73'
    assert protected_binding['field_absolute'] == 'C10' and protected_binding['field_definition_delta'] == '180'
    assert protected_binding['field_tag'] == '80B80DE1'
    assert protected_binding['method_index'] == 53 and protected_binding['callback_rva'] == '00CE9350'
    assert protected_binding['signature_hash'] == '3088896A'
    protected_cases = {c['name']: c for c in protected_checks['cases']}
    assert len(protected_cases) == 12
    assert all(not c['missing_memory'] and c['stop_reason'] != 'instruction or wall time bound'
               for c in protected_cases.values())
    invalid = protected_cases['ce7790_invalid_tag_returns']
    assert invalid['stop_reason'] == 'returned to scratch sentinel' and not invalid['reached_template_boundary']
    assert protected_cases['ce7790_original_tag_template_boundary']['template_rdx'] == '80B80DE1'
    forward = protected_cases['ce9350_original_tag_forward_boundary']
    assert forward['forward_r9d'] == '80B80DE1'
    assert forward['definition180_reads'] == [dict(instruction_va='00007FF6528093CB',
        instruction_rva='00CE93CB', address=forward['scratch_field180'], bytes=4, value='80B80DE1')]
    blocked = protected_cases['ce9350_class_gate_blocked']
    assert not blocked['reached_template_boundary'] and not blocked['wrapper_CE7790_boundaries']
    assert blocked['class_index'] == 0
    assert not protected_checks['class_mask']['original_class_mask_modified']
    assert protected_checks['class_mask']['class_index_is_supplied_not_original_instance_identity']
    for name, value in [('ce9350_original_tag_to_template','80B80DE1'),
                        ('ce9350_changed_definition_tag_to_template','80BFB150')]:
        case = protected_cases[name]
        assert case['class_index'] == protected_checks['class_mask']['first_set_bit'] == 4103
        assert case['forward_r9d'] == case['template_rdx'] == value
        assert case['wrapper_CE7790_boundaries'] == [dict(rva='00CE90D1',r9d=value)]
    invalid = protected_cases['ce9350_invalid_definition_tag_no_template']
    assert invalid['forward_r9d'] == 'FFFFFFFF' and not invalid['reached_template_boundary']
    assert invalid['stop_reason'] == 'after original CE7790 returned; before remaining CE8FE0 effects'
    zero = protected_cases['ce9350_zero_slots_no_read']
    assert not zero['definition180_reads'] and not zero['forward_boundaries']
    for name, value in [('cf3e00_state174_tag_to_template','80B80DE1'),
                        ('cf3e00_instance_override_wins','80BFB150'),
                        ('cf3e00_invalid_tag_returns','FFFFFFFF'),
                        ('cf3e00_changed_definition_tag_no_effect','80B80DE1')]:
        case = protected_cases[name]
        assert not case['definition180_reads']
        boundary = case['callback_CE7790_boundaries'][0]
        assert boundary['r9d'] == value
        assert boundary['instance1B8'] == boundary['source_instance1B8'] == case['supplied_instance1B8_override']
        assert case['target_instance1B8_initial'] == '11223344'
        if value == 'FFFFFFFF':
            assert not case['reached_template_boundary'] and case['stop_reason'] == 'returned to scratch sentinel'
        else:
            assert case['template_rdx'] == value

    html_dir = DEST / 'html_repro'
    for record in html_inputs['sourceFiles'] + html_inputs['tools'] + html_inputs['outputs']:
        check_file(record)
    for record in html_assets['source_files']:
        check_file(record)
    for record in html_assets['output_files'] + html_package['inputs']:
        check_file(record, html_dir)
    check_file(dict(path=html_package['output'], bytes=html_package['output_bytes'],
                    sha256=html_package['output_sha256']), html_dir)
    assert html_inputs['native']['unmodifiedNativeText']
    assert html_inputs['native']['sourceWorkFieldsAreNotParticleLifetime']
    assert html_inputs['sourceDefinitionWeightIsNotOpacity']
    assert not html_inputs['native']['liveSkillDispatchVerified']
    assert not html_inputs['native']['actualSharedRngInterleavingVerified']
    assert not html_inputs['native']['completeNativeUpdateAndRecyclerExecuted']
    html_seed = next(r for r in html_inputs['suppliedEnvironment'] if r['name'] == 'initialSharedSeed')
    assert html_seed['perLayerIndependentRuns'] and not html_seed['verifiedOriginalLiveInput']
    assert not html_inputs['minecraftRuntimeFilesWritten']
    assert not html_inputs['readyToClaimOriginalVisualEquivalence']
    assert html_assets['original_assets_only']
    assert not html_assets['minecraft_assets_used'] and not html_assets['generated_art_used']
    assert not html_assets['network_dependencies']
    assert len(html_assets['textures']) == html_bundle['assets']['textures'] == 7
    assert len(html_assets['shaders']) == html_bundle['assets']['shaders'] == 4
    assert html_package['self_contained_scripts'] and not html_package['external_network_required']
    assert not html_package['actual_skill_dispatch_verified'] and not html_package['ready_to_port']
    assert html_bundle['passed']
    assert not html_bundle['actual_skill_dispatch_verified']
    assert not html_bundle['live_visual_equivalence_verified']
    assert not html_bundle['minecraft_runtime_files_written'] and not html_bundle['ready_to_port']
    # Browser evidence binds the frozen HTML bytes, not the mutable bundle
    # inventory (which may acquire README/evidence files after browser checks).
    assert html_browser['passed'] and html_browser['shaderProgramsLinked']
    assert not html_browser['browser_console_errors'] and not html_browser['glErrors']
    assert html_browser['cpu']['finite'] and not html_browser['cpu']['bad']
    assert set(html_browser['layers']) == {'lightning', 'shell'}
    assert all(c['changedPixels'] > 0 for c in html_browser['layers'].values())
    assert html_browser['depthScene']['changedPixels'] > 0 and html_browser['depthScene']['baselineSubtracted']
    assert html_browser['replay']['identical']
    assert html_browser['replay']['firstHash'] == html_browser['replay']['secondHash']
    assert all(html_browser['controls'][key] for key in (
        'layer_toggles_verified','time_scrub_verified','step_1_over_60_verified',
        'png_download_verified','replay_button_verified','pause_button_verified'))
    check_file(dict(path=html_browser['html_path'], sha256=html_browser['html_sha256']))
    assert html_browser['html_sha256'] == html_package['output_sha256']
    assert (_project_path(ROOT / html_browser['html_path'])).resolve() == (html_dir / html_package['output']).resolve()
    assert not html_browser['original_skill_dispatch_verified']
    assert not html_browser['live_original_visual_equivalence_verified']
    assert not html_browser['minecraft_runtime_files_written'] and not html_browser['ready_to_port']
    for record in html_browser['screenshots']:
        check_file(record, html_dir)

    program = _project_path(ROOT / 'art/abilities/d2_pulse_86657/raw/80BFB10F.bin')
    assert digest(program.read_bytes()) == cpu['program_sha256'] == material['program']['sha256']
    shell_program_bytes = (program.parent / '80BFB111.bin').read_bytes()
    assert digest(shell_program_bytes) == shell_program['sha256']
    assert shell_program_bytes[0x46] == 0

    # All emulators must read exactly the same preserved original sections.
    section_sources = {}
    for source_records in (cpu['sources'], material['source_sections'],
            shell_vm['source_snapshots'], selection_engine['sources'],
            records['source_sections'], scene_sources['sections'],
            entity_parameters['source_sections'], definitions['source_sections'],
            context_sources['sections'], admission['source_sections'],skill_reference['source_sections'],
            callback_sources['sources'],snapshot_coverage['verified_captures'],protected_sources['sections']):
        for record in source_records:
            name = _project_path(Path(record.get('file') or record['path'])).name
            source = _project_path(ROOT / 'build/native-d2-probe' / name)
            actual = digest(source.read_bytes())
            assert actual == record['sha256'], name
            assert section_sources.get(name, actual) == actual, name
            section_sources[name] = actual
    assert {r['file']: r['rva'] for r in protected_sources['sections']} == {
        'text-1000.bin':'00001000', 'rdata.bin':'01B91000',
        'data.bin':'01F11000', 'text.bin':'03CC9000'}

    text = (_project_path(ROOT / 'build/native-d2-probe/text-1000.bin')).read_bytes()
    fragment_count = 0
    for directory, fragment_records in (
        ('cpu_oracle', cpu['code_fragments']),
        ('material_link', material['engine']['fragments']),
        ('native_selection', selection_engine['fragments']),
        ('record_producer', records['engine']['fragments']),
        ('scene_inputs', scene['engine']['fragments']),
        ('entity_parameters', entity_parameters['engine']['fragments']),
        ('record_definitions', definitions['engine']['fragments']),
        ('context_producers', context_sources['fragments']),
        ('queue_admission', admission['engine']['fragments']),
        ('skill_entity_reference', skill_reference['engine']['fragments']),
        ('callback_dispatch', callback_sources['fragments']),
        ('protected_routes', protected_sources['fragments']),
    ):
        for record in fragment_records:
            start = int(record['rva'], 16)
            end = int(record['end_exclusive'], 16)
            assert 0x1000 <= start < end <= 0x1B91000
            original = text[start - 0x1000:end - 0x1000]
            saved = (DEST / directory / (record['name'] + '.bin')).read_bytes()
            assert saved == original
            assert digest(saved) == record['sha256']
            fragment_count += 1
    core_envelope_count = fragment_count
    producer_window_count = 0
    for record in producer_windows:
        start = int(record['rva'], 16)
        end = int(record['end_exclusive'], 16)
        assert 0x1000 <= start < end <= 0x1B91000
        saved = (DEST / 'protected_routes' / (record['name']+'.bin')).read_bytes()
        assert len(saved) == record['bytes'] and saved == text[start-0x1000:end-0x1000]
        assert digest(saved) == record['sha256']
        producer_window_count += 1
    html_fragment_count = 0
    for record in html_inputs['nativeCodeEvidence']:
        start = int(record['startRva'],16)
        end = int(record['endExclusiveRva'],16)
        assert 0x1000 <= start < end <= 0x1B91000
        saved = check_file(record)
        assert saved == text[start-0x1000:end-0x1000]
        html_fragment_count += 1
    fragment_count += producer_window_count + html_fragment_count
    second_text_bytes = (_project_path(ROOT / secondary_text['path'])).read_bytes()
    assert digest(second_text_bytes) == secondary_text['sha256']
    secondary_fragment_count = 0
    for record in secondary_text['targets']:
        start = int(record['assumed_target_rva'], 16) - 0x3CC9000
        raw = bytes.fromhex(record['raw_hex'])
        assert start >= 0 and second_text_bytes[start:start+len(raw)] == raw
        assert digest(raw) == record['sha256']
        saved = DEST / 'callback_dispatch' / ('candidate_second_text_'+record['assumed_target_rva']+'.bin')
        assert saved.read_bytes() == raw
        secondary_fragment_count += 1
    # Trace bytes are also checked at their actual captured RVA. Hook-boundary
    # observations do not imply the substituted original helper was executed.
    for case in protected_checks['cases']:
        for record in case['trace'] + case['tail_instructions']:
            rva = int(record['rva'],16)
            raw = bytes.fromhex(record['raw_hex'])
            assert int(record['va'],16) == int(protected_sources['capture_image_base'],16) + rva
            if 0x1000 <= rva < 0x1B91000:
                assert text[rva-0x1000:rva-0x1000+len(raw)] == raw
            else:
                offset = rva-0x3CC9000
                assert 0 <= offset and second_text_bytes[offset:offset+len(raw)] == raw
    original_data = (_project_path(ROOT / 'build/native-d2-probe/data.bin')).read_bytes()
    original_rdata = (_project_path(ROOT / 'build/native-d2-probe/rdata.bin')).read_bytes()
    class_mask = protected_checks['class_mask']
    mask_start = int(class_mask['rva'],16)-0x1F11000
    mask_bytes = original_data[mask_start:mask_start+class_mask['bytes']]
    assert digest(mask_bytes) == class_mask['sha256']
    assert mask_bytes[0]&1 == 0
    assert mask_bytes[4103//8]>>(4103%8)&1
    data_fragment_count = 0
    for directory, data_records in [('record_definitions', definitions['engine']['data_fragments']),
                                     ('queue_admission', admission['engine']['data_fragments']),
                                     ('skill_entity_reference', skill_reference['engine']['data_fragments'])]:
        for record in data_records:
            section_name = record.get('section', 'data.bin')
            section, base_rva = {'data.bin': (original_data, 0x1F11000),
                                 'rdata.bin': (original_rdata, 0x1B91000)}[section_name]
            start = int(record['rva'], 16)-base_rva
            assert start >= 0
            expected = section[start:start+record['bytes']]
            saved = (DEST / directory / (record['name']+'.bin')).read_bytes()
            assert saved == expected and digest(saved) == record['sha256']
            data_fragment_count += 1
    callback_registry = context_binding['registry']
    class_table = (DEST / 'context_producers/class_80803B73_callback_table.bin').read_bytes()
    table_start = int(callback_registry['callback_table_rva'], 16)-0x1B91000
    assert len(class_table) == callback_registry['count'] * 16
    assert class_table == original_rdata[table_start:table_start+len(class_table)]
    data_fragment_count += 1

    samplers = material['samplers_and_states']['samplers']
    shell_samplers = shell_material['stages']['ps']['samplers']
    for source, same in zip(samplers, shell_samplers, strict=True):
        assert source['payload_sha256'] == same['payload_sha256']
        assert source['payload_hex'] == same['payload_hex']
    assert shell_material['runtime_texture_inputs'][0]['slot'] == 10
    assert shell['source_radius_curve_endpoints'] == [.25, 7]
    assert shell['vertex_count'] == 559 and shell['triangle_count'] == 960
    # Preserve the nearest serialized owner and the root-relative field
    # actually read by the native producer; both refer to the same bytes.
    refs = read('dispatch/component_references.json')['references']
    owner = refs[1]['enclosing_owner_class_prefix']
    assert owner['offset'] == 0xC38 and owner['schema'] == '80809BD8'
    assert owner['reference_delta'] == 0x38
    assert owner['paired_instance_prefix']['offset'] == 0x1B0
    assert refs[1]['root_definition']['header_type'] == '80803B73'
    assert refs[1]['root_definition']['allocation_marker'] == '8080388F'
    tools_sha = {name: digest((_project_path(ROOT / 'tools/destiny_skill_assets' / name)).read_bytes())
                 for name in ('audit_pulse_dispatch.py',
                     'audit_native_effect_selection.py',
                     'audit_particle_record_producer.py',
                     'audit_particle_scene_inputs.py',
                     'audit_effect_entity_parameters.py',
                     'audit_selected_effect_entities.py',
                     'audit_effect_context_producers.py',
                     'audit_effect_queue_admission.py','audit_skill_entity_reference.py',
                     'audit_shell_upstream_routes.py','audit_native_snapshot_coverage.py',
                     'audit_effect_callback_dispatch.py','audit_protected_effect_routes.py',
                     'export_pulse_html_inputs.py','build_pulse_html_preview.py',
                     'package_pulse_html.py','verify_pulse_html_bundle.py')}
    tools_sha['audit_effect_record_definitions.py'] = digest(
        (_project_path(ROOT / 'tools/destiny_skill_assets/audit_effect_record_definitions.py')).read_bytes())
    assert tools_sha['audit_pulse_dispatch.py'] == dispatch['analysis_script_sha256']
    assert tools_sha['audit_native_effect_selection.py'] == selection['analysis_script_sha256']
    assert tools_sha['audit_particle_scene_inputs.py'] == scene_sources['tool_sha256']
    assert tools_sha['audit_effect_entity_parameters.py'] == entity_parameters['analysis_script_sha256']
    assert tools_sha['audit_selected_effect_entities.py'] == selected_sources['tool_sha256']
    assert tools_sha['audit_effect_context_producers.py'] == context_sources['tool_sha256']
    assert tools_sha['audit_effect_queue_admission.py'] == admission['analysis_script_sha256']
    assert admission['dependency_tools_sha256']['audit_effect_context_producers.py'] == tools_sha['audit_effect_context_producers.py']
    assert tools_sha['audit_skill_entity_reference.py'] == skill_reference['analysis_script_sha256']
    assert tools_sha['audit_shell_upstream_routes.py'] == shell_route_sources['script']['sha256']
    assert tools_sha['audit_native_snapshot_coverage.py'] == snapshot_coverage['analysis_script_sha256']
    assert tools_sha['audit_effect_callback_dispatch.py'] == callback_sources['analysis_script_sha256']
    assert tools_sha['audit_effect_context_producers.py'] == callback_sources['shared_source_reader_sha256']
    assert tools_sha['audit_protected_effect_routes.py'] == protected_sources['script_sha256']
    assert tools_sha['audit_effect_context_producers.py'] == protected_sources['shared_reader_sha256']
    assert tools_sha['build_pulse_html_preview.py'] == html_assets['analysis_script_sha256']
    assert tools_sha['package_pulse_html.py'] == html_package['analysis_script_sha256']
    assert tools_sha['verify_pulse_html_bundle.py'] == html_bundle['analysis_script_sha256']

    # Keep source-copy and live-use claims independent. Passing arithmetic
    # checks cannot promote an unresolved selection route to skill dispatch.
    report = dict(
        research_date='2026-10-08', build=dispatch['build'],
        mode='Original source research and browser-verified HTML candidate-layer reproduction; no complete original-skill reproduction or Minecraft runtime export',
        input_audits=inputs, original_sections_sha256=section_sources,
        current_research_tools_sha256=tools_sha,
        original_code_fragments_rechecked=fragment_count,
        original_core_code_envelopes_rechecked=core_envelope_count,
        protected_producer_windows_rechecked=producer_window_count,
        html_native_code_fragments_rechecked=html_fragment_count,
        second_text_fragments_rechecked=secondary_fragment_count,
        original_data_fragments_rechecked=data_fragment_count,
        decoded_source_structures=dict(
            typed_material_keyed_resource_arrays=True,
            selection_array_consumer_under_supplied_inputs_verified=True,
            actual_skill_selection_inputs_verified=False,
            component_80BC3146_C70_serialized_owner='C38/80809BD8+38',
            component_80BC3146_C70_native_access='A90/80803B73+1E0',
            component_80BC3146_C10_native_consumer_under_supplied_inputs_verified=True,
            component_80BC3146_C10_native_access='A90/80803B73+180 via CE9350, conditionally CE8FE0 to CE7790',
            shell_seed_selector_flag=0,
        ),
        confirmed_source_mechanisms=dict(
            original_sampler_descriptors=True,
            emitter_birth_initialization=True,
            shared_rng_selector=True,
            local_shape_and_velocity=True,
            fractional_count_and_capacity_paths=True,
            unit_scale_output_frame_conversion=True,
            emitter_to_material_generic_copy_direct_and_raster=True,
            shell_unit_sphere_and_age_curves=True,
            shell_scene_depth_shader_dependency=True,
            category_fallback_material_parent_chain_and_per_tag_dispatch=True,
            source_row_flag_and_material_default_second_stage=True,
            per_slot_record_writer_and_resource_evaluators=True,
            per_slot_record_distinct_from_frame_feedback_header=True,
            transparent_scope_scene_depth_pointer_and_coefficients=True,
            view_scope_dimensions_and_reciprocals=True,
            frame_scope_cb13_components_and_exposure_arithmetic=True,
            effect_entity_six_scalar_override_copy_under_supplied_inputs=True,
            selected_entity_contents_and_bounded_nested_resources=True,
            two_candidate_work2_record_definitions_and_constant_one_weight=True,
            kind4_creation_side_context_and_work_index_forwarding=True,
            registered_component_callback_to_context_and_selection_table=True,
            category1_and_material_context_field_producers=True,
            queued_context_copy_and_persistent_reselection_rules=True,
            distance_admission_threshold_override_and_nearest_position_mechanism=True,
            bounded_queue_priority_and_pending_consumption=True,
            first_entity_reference_reader_override_and_component_query=True,
            shell_owner_fixed_reference_and_six_reuse_sequences=True,
            shell_owner_absence_from_indexed_effect_and_material_default_tables=True,
            second_text_snapshot_mapping_and_historical_provenance=True,
            common_method_registration_path=True,
            callback_bit8_rise_and_definition_scalar_gate_under_supplied_inputs=True,
            original_C10_consumer_and_definition_pointer_producer_under_supplied_inputs=True,
            CE7790_fourth_argument_and_CF3E00_state_or_override_source_under_supplied_inputs=True,
        ),
        controlled_execution=dict(
            birth_cases=cpu['birth']['cases'], rate_cases=cpu['rate']['cases'],
            unit_scale_frame_cases=cpu['frames']['cases'],
            consecutive_births=len(cpu['history']['consecutive_births']),
            continuous_count_steps=cpu['history']['continuous_steps'],
            shared_seed_selector_cases=cpu['history']['seed_selection_cases'],
            direct_material_cases=len(material['native_execution']['cases']),
            raster_material_cases=len(material['native_execution']['raster_chain_cases']),
            shell_age_cases=shell_vm['age_cases'],
            effect_selection_cases=len(selection_cases['cases']),
            record_product_cases=len(record_checks['record_product_cases']),
            record_source_evaluator_cases=len(record_checks['source_evaluator_cases']),
            independent_header_update_cases=len(record_checks['independent_header_update_cases']),
            scene_depth_cases=len(scene_checks['depth_cases']),
            view_size_cases=len(scene_checks['view_cases']),
            frame_exposure_cases=len(scene_checks['frame_exposure_cases']),
            entity_parameter_cases=len(parameter_checks['cases']),
            authored_resource_record_cases=len(definition_checks['raw_resource_evaluator_cases']),
            work_identity_forwarding_cases=len(definition_checks['resource_forwarding_cases']),
            context_producer_queue_and_persistent_cases=context_checks['total_cases'],
            queue_admission_cases=len(admission_checks['admission_cases']),
            queue_budget_cases=len(admission_checks['budget_cases']),
            skill_entity_reference_cases=len(reference_checks['cases']),
            registered_callback_state_gate_cases=len(callback_checks['cases']),
            protected_effect_route_cases=len(protected_checks['cases']),
            scopes=[cpu['scope'], cpu['frames']['scope'], cpu['history']['scope'],
                    material['native_execution']['meaning'], shell_vm['scope'],
                    'Effect selection uses supplied context/material inputs; final callbacks are substituted',
                    'Record evaluators use synthetic resource expressions without bound providers; feedback update uses an empty collection',
                    scene_checks['evidence_boundary'],
                    'Entity callback uses synthetic template/components and invalid creation result; no entity is spawned',
                    'Two authored work definitions are unchanged; handles, time states and particle creation are supplied/substituted; original XMM7 constant load is executed separately from the upstream work loop; no live skill executed',
                    'Context producer fragments and queue functions use supplied handles, allocator/query/callback substitutes; actual event/timing are not executed',
                    'Distance admission, threshold resolution and queue sorting execute original code with supplied position/resource pools and budgets; actual registry identity and live values remain unknown',
                    'First entity reference reader and component lookup execute with supplied resource pools/overrides; original type inheritance is replaced by exact raw marker equality',
                    'Complete CF3E00 entry-to-return control flow uses synthetic instance/state inputs and substituted source resolver/effect side effects; actual event and entity creation remain unverified',
                    'Protected routes use four original captured sections at their captured image base plus a separately preserved current-Windows shared page; scratch instance/pool, class index and helper substitutes are supplied. Original instructions reach the C10 consumer and conditional template-resolution boundary; actual template resolution and entity creation do not execute'],
        ),
        partial_execution_exploration=dict(
            scope='Earlier callback_dispatch cases without the current-OS shared page; independent of later protected_routes checks',
            protected_second_text_cases=len(secondary_checks['cases']),
            original_instructions_per_case=[c['steps'] for c in secondary_checks['cases']],
            stop_reason='Unprovided Windows shared page read at 000000007FFE0014',
            field_C10_consumer_verified=False,entity_creation_executed=False,
            counted_as_passed_functional_cases=False,
        ),
        protected_route_environment=dict(
            current_os_input=os_environment,
            same_environment_as_original_game_capture=False,
            original_class_mask_modified=False,
            supplied_class_index=protected_checks['class_mask']['first_set_bit'],
            actual_original_instance_class_index_verified=False,
        ),
        html_reproduction=dict(
            verified=True,
            scope='Independent lightning and spherical-shell candidate layers with explicit manual activation and supplied environment; no original grenade event cycle is asserted',
            html_path=html_browser['html_path'], html_sha256=html_browser['html_sha256'],
            browser=html_browser['browser'], verification_utc=html_browser['verification_utc'],
            original_texture_count=len(html_assets['textures']),
            translated_shader_count=len(html_assets['shaders']),
            native_playback_timeline=html_bundle['timeline'],
            layer_pixel_checks=html_browser['layers'],
            depth_scene_pixel_check=html_browser['depthScene'],
            deterministic_browser_replay_verified=html_browser['replay']['identical'],
            screenshot_evidence=html_browser['screenshots'],
            file_protocol_navigation_verified=html_browser['file_protocol_navigation_verified'],
            browser_limitations=html_browser['limitations'],
            supplied_native_inputs=html_inputs['suppliedEnvironment'],
            supplied_renderer_inputs=html_assets['supplied_environment'],
            shared_rng=dict(initial_seed=html_seed['value'],per_layer_independent_runs=True,
                            original_runtime_interleaving_verified=False),
            complete_native_update_and_recycler_executed=False,
            complete_original_skill_reproduction_verified=False,
            live_original_visual_equivalence_verified=False,
        ),
        unresolved_by_audit=dict(
            dispatch=['Actual registered callback event/timing and category-name semantics',
                      'Live material/query/remap inputs and final entity creation'],
            skill_entity_reference=skill_reference['unresolved'],
            shell_upstream_routes=shell_routes['unresolved'],
            native_selection=['Actual gameplay inputs and final callback execution; generic selection and context producer mechanisms are resolved'],
            context_producers=context['remaining'],
            queue_admission=admission['unresolved'],
            callback_dispatch=callback['remaining'],
            record_producer=['Per-slot structure separation and generic evaluator mechanism are resolved; actual time/loader scope is below'],
            record_definitions=definitions['unresolved'], scene_inputs=scene['unresolved'],
            entity_parameters=entity_parameters['unresolved'],
            selected_entities=selected_entities['unresolved'],
            material=['Bindings for other layers and live application of the two candidate definitions',
                      'Actual pass override, D3D objects and complete GPU binding'],
            cpu=['Actual seed producer and shared-stream interleaving',
                 'Actual time scale, live occupancy/recycling and remaining flags',
                 'Frame producers, attachment, non-unit scales and inherited motion'],
            shell=['Event selection, emitter-to-material draw applicability',
                   'Live surface/camera inputs and actual pass/cull/part selection'],
            first_person=['Original postprocess skill/event binding and all inputs'],
        ),
        unresolved_global=dict(
            earlier_scope_reconciliation='The earlier callback_dispatch/shell_routes C10 consumer and protected-entry register-producer gaps are now locally resolved by protected_routes under supplied current-OS, instance and helper inputs. Earlier per-audit remaining fields retain their original execution scopes; the two OS-page stops are still partial explorations.',
            remaining=[
                'Actual method/event dispatcher, event identity, scheduling and grenade pulse timing',
                'Live instance classification, slot count and producers of CF3E00 state174/instance1B8 values',
                'Original template resolution, final entity creation and full visible effect dispatch',
                'Original scene, camera, exposure, draw applicability, RNG interleaving and retirement inputs',
                'Live original-game visual equivalence, first-person postprocess skill binding and Minecraft integration',
            ],
        ),
        field_C10_consumer_under_supplied_inputs_verified=True,
        original_C10_consumed_under_supplied_inputs_verified=True,
        original_skill_dispatch_verified=False,
        original_skill_event_verified=False,
        actual_template_resolution_executed=False,
        actual_entity_creation_executed=False,
        live_original_inputs_verified=False, visual_equivalence_verified=False,
        html_reproduction_verified=True,
        minecraft_runtime_export_performed=False,
        runtime_export_performed=False, runtime_export_scope='Minecraft runtime only', ready_to_port=False,
    )
    (DEST / 'research_status.json').write_text(
        json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(dict(audits=len(inputs), original_code_fragments=fragment_count,
                         protected_producer_windows=producer_window_count,
                         html_native_code_fragments=html_fragment_count,
                         controlled_execution={k: v for k, v in report['controlled_execution'].items() if k != 'scopes'},
                         html_reproduction_verified=True,minecraft_runtime_export_performed=False,
                         ready_to_port=False), ensure_ascii=False))


if __name__ == '__main__':
    main()
