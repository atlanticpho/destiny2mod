"""Audit research provenance and actual build evidence; preserve acceptance gaps."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import re
import sqlite3
import zipfile
import numpy as np
from validate_current_evidence import validate as validate_current_evidence

ROOT=_project_path(Path(__file__)).resolve().parents[3]


def read(p):return json.loads(p.read_text('utf-8-sig'))
def sha(p):
    h=hashlib.sha256()
    with p.open('rb') as f:
        while b:=f.read(1024*1024):h.update(b)
    return h.hexdigest()


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    def require(ok,msg):
        if not ok:raise ValueError(msg)
    lock=read(a.out/'source_lock.json');expected={};raw_metadata={};failures=[]
    for log in sorted((a.out/'raw').glob('extraction_*.json')):
        for r in read(log):
            if r['status']!='extracted':failures.append(dict(log=str(log),**r));continue
            require(r['source_version']==lock['exe_version'],'Mixed extraction build')
            require(r['hash'] not in expected or expected[r['hash']]==r['sha256'],'Conflicting extraction SHA')
            expected[r['hash']]=r['sha256']
            metadata=(int(r['class'],16),r['type'],r['subtype'],r['bytes'],r['package'],r['entry_index'],r['patch'])
            require(r['hash'] not in raw_metadata or raw_metadata[r['hash']]==metadata,'Conflicting Tiger entry metadata')
            raw_metadata[r['hash']]=metadata
    for tag,digest in expected.items():require(sha(a.out/'raw'/(tag+'.bin'))==digest,'Raw provenance mismatch: '+tag)
    definitions=read(a.out/'native_definitions.json')['records'];coverage=read(a.out/'coverage.json')
    require(len(definitions)==253 and all(r['definition_binding_confirmed'] for r in definitions),'Definition mapping incomplete')
    require(len(coverage)==433 and all(r['definition_binding_confirmed'] for r in coverage),'Coverage join incomplete')
    perks=read(a.out/'native_perk_definitions.json')
    require(perks['native_table_records']==5203 and perks['referenced_unique_perk_hashes']==219 and not perks['unresolved'],'Explicit perk definition mapping incomplete')
    require(not perks['runtime_item_perk_layout_verified'],'Unproven runtime perk layout promoted')
    for table in perks['tables']:require(sha(a.out/'raw'/(table['hash']+'.bin'))==table['sha256'],'Native perk source SHA mismatch')
    roots=read(a.out/'native_subclass_roots.json');selections=read(a.out/'native_selection_definitions.json')
    require(len(roots['records'])==12 and not roots['missing'] and all(r['definition_confirmed'] for r in roots['records']),'Subclass root definitions incomplete')
    require(len(selections['sockets'])==156 and len(selections['plugsets'])==16 and len(selections['item_perks'])==265,'Native selection definition scope changed')
    require(selections['native_item_perk_definition_indices_verified'] and not selections['runtime_selection_verified'],'Definition/runtime selection boundary changed')
    require(all(r['selection_definition_verified'] and not r['runtime_selection_verified'] for r in selections['sockets']),'Unproven native runtime selection promoted')
    require(sha(a.out/'raw'/(selections['plugset_table']['hash']+'.bin'))==selections['plugset_table']['sha256'],'Native plug-set source SHA mismatch')
    supplemental=read(a.out/'supplemental_packages.json');extended=read(a.out/'source_lock_extended.json')
    require(supplemental['base_source_lock_sha256']==sha(a.out/'source_lock.json'),'Supplemental base lock changed')
    require(extended['supplemental_lock_sha256']==sha(a.out/'supplemental_packages.json'),'Extended supplemental lock changed')
    require(extended['package_files']==lock['package_files']+supplemental['packages'],'Extended package scope mismatch')
    db=sqlite3.connect(a.out/'package_index.sqlite3')
    for tag,metadata in raw_metadata.items():
        rows=db.execute('SELECT class,type,subtype,size,package,entry_index,patch FROM entries WHERE hash=?',(int(tag,16),)).fetchall()
        require(metadata in rows,'Tiger Reference/entry metadata differs from source index: '+tag)
    for package in supplemental['packages']:
        require(sha(_project_path(Path(package['path'])))==package['full_sha256'],'Supplemental full package SHA mismatch')
        require(db.execute('SELECT COUNT(*) FROM entries WHERE package_id=?',(package['package_id'],)).fetchone()[0]==package['entries'],'Supplemental index incomplete')
    graph=read(a.out/'native_action_graph_structure.json');rig=read(a.out/'native_control_rig_structure.json')
    require(len(graph['pool_descriptors'])==2354 and len(graph['selectors'])==923 and len(graph['nodes'])==1477,'Native graph structural scope changed')
    require(graph['selector_descriptor_handle_identity_verified'] and graph['index_map_bijection_verified'],'Native graph index proof missing')
    require(not graph['descriptor_index_space_association_verified'],'Equal index counts promoted to descriptor ownership')
    require(len(graph['groups'])==57 and sum(len(r['records']) for r in graph['groups'])==716,'Native group structural scope changed')
    require(not graph['state_execution_verified'] and not graph['original_event_timing_verified'] and graph['skill_animation_bindings_confirmed']==0,'Unproven graph execution/event semantics promoted')
    for source in graph['sources']:require(sha(a.out/'raw'/(source['hash']+'.bin'))==source['sha256'],'Graph source SHA mismatch')
    require(len(rig['controls'])==72 and len(rig['name_index_entries'])==69 and not rig['control_pose_solver_verified'],'Rig inspection scope changed')
    require(not rig['rig_to_skeleton_mapping_verified'] and not any(r['all_match'] for r in rig['bind_correspondence_probes']),'Unproven rig correspondence promoted')
    require(sha(a.out/'raw'/(rig['component']+'.bin'))==rig['source_sha256'],'Rig source SHA mismatch')
    names=read(a.out/'name_candidates.json')
    require(not names['source_strings_verified'] and names['skill_animation_bindings_confirmed']==0,'Dictionary labels promoted to source strings/skills')
    require(sha(_project_path(Path(names['dictionary'])))==names['dictionary_sha256'],'Name dictionary changed')
    schemas=read(a.out/'native_runtime_schemas.json');configuration=read(a.out/'native_sandbox_configuration.json')
    require(len(schemas['records'])>=195 and len(schemas['records'])==schemas['expected_files'] and not schemas['missing'] and not schemas['unresolved'],'Dynamic type declarations incomplete')
    require(not schemas['static_EXE_schemas_decoded'] and schemas['skill_animation_bindings_confirmed']==0,'Dynamic type scope promoted')
    for source in schemas['records']:require(sha(a.out/'raw'/(source['hash']+'.bin'))==source['sha256'],'Dynamic schema source SHA mismatch')
    current_schemas=read(a.out/'current_native_schema_probe.json')
    require(current_schemas['installed_executable']['sha256']==lock['exe_sha256'],'Current native image executable provenance differs')
    current_image=_project_path(Path(current_schemas['frozen_image']['path'])).read_bytes()
    require(hashlib.sha256(current_image).hexdigest()==current_schemas['frozen_image']['sha256']=='351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031','Current partial image fingerprint changed')
    require(sha(_project_path(Path(current_schemas['installed_executable']['path'])))==lock['exe_sha256'],'Current installed executable changed')
    checkpoint=current_schemas['checkpoint']
    require(sha(_project_path(Path(checkpoint['path'])))==checkpoint['sha256'] and sha(_project_path(Path(checkpoint['synthetic_image_path'])))==current_schemas['frozen_image']['sha256'],'Current checkpoint provenance changed')
    require(sha(_project_path(Path(checkpoint['provenance_probe_path'])))==checkpoint['provenance_probe_sha256'],'Current bootstrap provenance receipt changed')
    require(checkpoint['executable_sha256']==lock['exe_sha256'] and checkpoint['image_sha256']==current_schemas['frozen_image']['sha256'],'Current checkpoint/source join failed')
    require(current_schemas['compiler_source_index']['count']==25988 and current_schemas['compiler_source_index']['original_table_layout_checks_passed'],'Current compiler source table proof missing')
    require(len(current_schemas['records'])==current_schemas['scope']['exported_records']==50 and not current_schemas['refused'],'Bounded current native schema scope changed')
    for row in current_schemas['records']:
        off=int(row['metadata_rva'],16);raw=bytes.fromhex(row['metadata_raw_hex'])
        require(len(raw)==row['metadata_size'] and current_image[off:off+len(raw)]==raw and hashlib.sha256(raw).hexdigest()==row['metadata_sha256'],'Current compiler metadata bytes differ')
        require(len(raw)>=24 and int.from_bytes(raw[20:24],'little')==row['declared_value_size'] and f'{int.from_bytes(raw[8:12],"little"):08X}'==row['name_hash'],'Current compiler value size/name decode differs')
        for field in row['declarations']['fields']:
            at=int(field['record_rva'],16)
            require(current_image[at:at+12].hex()==field['raw_record_hex'] and field['byte_offset']<row['declared_value_size'],'Current compiler field declaration differs')
            field_bytes=current_image[at:at+12]
            require(f'{int.from_bytes(field_bytes[:4],"little"):08X}'==field['name_hash'] and f'{int.from_bytes(field_bytes[4:8],"little"):08X}'==field['type_handle'] and int.from_bytes(field_bytes[8:12],'little')==field['byte_offset'],'Current compiler field identity/offset decode differs')
    for source in current_schemas['dependencies']:require(sha(_project_path(Path(source['path'])))==source['sha256'],'Current native schema dependency changed')
    require(not current_schemas['this_probe_executed_VM_or_native_callbacks'] and not current_schemas['actual_game_process_started'] and not current_schemas['live_process_memory_read'],'Static metadata probe execution boundary changed')
    require(current_schemas['skill_animation_bindings_confirmed']==0 and not current_schemas['event_times_recovered'] and not current_schemas['animation_fps_recovered'] and not current_schemas['pose_solver_recovered'],'Current metadata promoted to skill animation execution')
    for key in ('movement_source_type_and_stride_check','debug_preset_stride_check'):
        source=current_schemas[key]['source'];require(sha(a.out/'raw'/(source['hash']+'.bin'))==source['sha256'],'Current declared stride source changed')
    require(current_schemas['debug_preset_stride_check']['stride']==1740 and current_schemas['debug_preset_stride_check']['element_stride_verified'],'Current native preset stride missing')
    movement=current_schemas['movement_source_type_and_stride_check']
    require(movement['array']['element_stride']==64 and movement['source_type_and_stride_verified'],'Current native movement stride missing')
    weapon_route=read(a.out/'weapon_export_route_probe.json')
    require(weapon_route['conclusions']['latest_resource_route_configured'] and not weapon_route['conclusions']['latest_route_equals_current_verified_pose_backend'],'Latest resource route/backend distinction missing')
    require(not weapon_route['conclusions']['current_new_pose_sampling_supported'],'Unverified current pose sampler promoted')
    require(not weapon_route['conclusions']['historical_backend_executed'] and not weapon_route['conclusions']['existing_artifacts_reexported'] and weapon_route['conclusions']['monitored_existing_evidence_unchanged'],'Weapon route probe mutated existing exports or executed historical backend')
    require(len(weapon_route['static_guard_checks'])==5 and all(r['before_backend_or_output_operations'] for r in weapon_route['static_guard_checks']),'Current pose guard order proof missing')
    require(len(weapon_route['existing_runs'])==2 and weapon_route['current_installation']['executable']['sha256']==lock['exe_sha256'],'Fixed weapon provenance scope changed')
    checked_route_sources={}
    def verify_route_sources(value):
        if isinstance(value,dict):
            if 'path' in value and 'sha256' in value:
                path=value['path']
                if path not in checked_route_sources:checked_route_sources[path]=sha(_project_path(Path(path)))
                require(checked_route_sources[path]==value['sha256'],'Weapon route evidence changed: '+path)
            for nested in value.values():verify_route_sources(nested)
        elif isinstance(value,list):
            for nested in value:verify_route_sources(nested)
    verify_route_sources(weapon_route)
    manager=read(a.out/'ability_manager_probe.json');named_format=manager['named_member_format']
    require(named_format['successful_schemas']==189 and len(named_format['refused_schemas'])==14,'Named member format scope changed')
    require(named_format['independent_declared_property_checks_count']==105 and all(r['identity_verified'] for r in named_format['independent_declared_property_checks']),'Independent named member identities failed')
    require(sum(r['named_members']['decoded'] for r in schemas['records'])==189,'Named declarations missing from schema catalogue')
    require(not named_format['static_EXE_schema_recovered'] and manager['skill_animation_bindings_confirmed']==0 and not manager['live_process_read'],'Manager metadata promoted to execution')
    require(len(manager['definition_reflective_paths'])==11 and all(not r['missing'] and r['targets'][0]['class_id']=='80809B23' for r in manager['definition_reflective_paths']),'Manager reflective path scope changed')
    for source in manager['source_files']:require(sha(a.out/'raw'/(source['hash']+'.bin'))==source['sha256'],'Manager source SHA mismatch')
    player_datum=manager['player_datum_definition']
    datum_raw=(a.out/'raw'/(player_datum['source']['hash']+'.bin')).read_bytes()
    require(sha(a.out/'raw'/(player_datum['source']['hash']+'.bin'))==player_datum['source']['sha256'],'Player datum source SHA mismatch')
    require(sha(a.out/'raw'/(player_datum['definition_type']+'.bin'))==player_datum['definition_source_sha256'],'Player datum named definition changed')
    configuration_ref=player_datum['abilities_configuration_reference'];presets=player_datum['preset_debug_builds']
    require(configuration_ref['identity_verified'] and not configuration_ref['current_player_loadout_or_runtime_selection_verified'],'Configuration array identity promoted to live loadout')
    require(presets['count']==90 and presets['count_identity_verified'] and presets['element_stride']==1740 and presets['native_declared_stride_verified'] and not presets['preset_skill_contents_decoded'],'Debug preset bounds or native stride promoted to skill contents')
    require(presets['native_schema_evidence_sha256']==sha(a.out/'current_native_schema_probe.json'),'Preset stride metadata evidence changed')
    require(not player_datum['native_enum_type_claimed'] and not player_datum['current_loadout_state_or_action_binding_verified'],'Named scalar slots promoted to live ability state')
    datum_fields=[configuration_ref,presets,presets['independent_count_field'],*player_datum['configured_slot_fields']]
    for field in datum_fields:
        raw=bytes.fromhex(field['raw_bytes']);off=field['source_offset']
        require(datum_raw[off:off+len(raw)]==raw,'Player datum named field raw offset changed')
    require(len(player_datum['configured_slot_fields'])==12 and all(not r['input_binding_and_current_skill_selection_verified'] for r in player_datum['configured_slot_fields']),'Player datum scalar slot scope changed')
    activity=read(a.out/'activity_schema_probe.json')
    require(activity['scope']['expected_files']==835 and activity['summary']['parsed_declared_files']==835 and not activity['missing'] and not activity['declared_definition_refusals'],'Bounded activity declarations incomplete')
    require(activity['summary']['parsed_named_files']==733 and len(activity['named_member_refusals'])==102,'Activity named metadata scope changed')
    require(activity['skill_animation_bindings_confirmed']==0 and not activity['scripts_executed'] and not activity['live_process_read'],'Activity keywords promoted to ability execution')
    for source in activity['records']:require(sha(a.out/'raw'/(source['hash']+'.bin'))==source['source_sha256'],'Activity schema source SHA mismatch')
    action_lookup=read(a.out/'action_lookup_probe.json')
    require(action_lookup['counts']['lookup_rows']==953 and action_lookup['counts']['definitions']==632,'Action lookup scope changed')
    require(action_lookup['independent_typed_traversal_matches_existing_decoder'] and action_lookup['lookup_definition_index_space_verified'],'Action lookup structure proof missing')
    require(not action_lookup['latest_selector_execution_verified'] and not action_lookup['native_runtime_input_assignment_verified'] and action_lookup['skill_animation_bindings_confirmed']==0,'Lookup structure promoted to execution')
    require(action_lookup['current_actor_camera']['entity_component_ownership_verified'] and not action_lookup['current_actor_camera']['latest_camera_execution_verified'],'Actor socket/FP execution boundary changed')
    actor_lookup=action_lookup['current_actor_lookup_hash_component']
    require(actor_lookup['entity_component_ownership_verified'] and len(actor_lookup['records'])==4 and actor_lookup['record_stride']==64,'Actor lookup-hash record ownership or layout missing')
    require(not actor_lookup['field_consumer_verified'] and not actor_lookup['animation_dispatch_verified'] and not actor_lookup['skill_binding_verified'],'Actor hash equality promoted to skill dispatch')
    actor_lookup_raw=(a.out/'raw'/(actor_lookup['component']+'.bin')).read_bytes()
    for record in actor_lookup['records']:
        off=record['offset']
        require(actor_lookup_raw[off:off+64].hex()==record['raw_record_hex'],'Actor lookup record raw bytes changed')
        require(not record['state_semantics_verified'] and record['nested_element_stride']==112 and record['nested_native_declared_stride_verified'],'Actor state or nested stride inferred without evidence')
        for nested in record['nested_records']:
            at=nested['offset'];require(actor_lookup_raw[at:at+112].hex()==nested['raw_bytes'],'Native-declared nested movement record changed')
        for pair in record['hash_pairs']:
            require(all(f'{int.from_bytes(actor_lookup_raw[at:at+4],"little"):08X}'==pair['raw_hash'] for at in pair['offsets']),'Actor paired lookup hash source mismatch')
            require(not pair['source_literal_string_verified'] and not pair['field_role_verified'],'Actor hash preimage promoted to source field name')
    domains=action_lookup['index_domain_comparison']
    require(domains['intersection']==[1082] and len(domains['uncovered_descriptor_indices'])==182 and domains['inferred_complement_association_rejected'] and not domains['choice_descriptor_index_space_verified'],'Choice index complement inference boundary changed')
    for source in action_lookup['sources']:require(sha(a.out/'raw'/(source['hash']+'.bin'))==source['sha256'],'Action lookup source SHA mismatch')
    for dependency in action_lookup['tool_dependencies']:require(sha(_project_path(Path(dependency['path'])))==dependency['sha256'],'Action lookup decoder dependency changed')
    rig_mapping=read(a.out/'rig_mapping_probe.json')
    require(rig_mapping['confirmed']['descriptor_parent_matches_source_skeleton']==72 and rig_mapping['confirmed']['descriptor_target_field_matches_100_permutation']==72,'Rig descriptor hierarchy proof missing')
    require(rig_mapping['confirmed']['reciprocal_F0_100_permutations'] and rig_mapping['confirmed']['descriptor_to_skeleton_index_relation_verified'],'Rig descriptor inverse mapping failed')
    require(not rig_mapping['control_pose_solver_verified'] and rig_mapping['skill_animation_bindings_confirmed']==0 and rig_mapping['animations_exported']==0,'Rig structural mapping promoted to solved animation')
    require(not rig_mapping['rotation_default_or_override_semantics_verified'],'Rig default rotation interpretation promoted')
    compensation=rig_mapping['kind_zero_default_rotation_compensation_probe']
    require(not compensation['fitted_per_bone_corrections_used'] and not compensation['rotation_default_or_override_semantics_verified'],'Fitted compensation promoted to native rotation semantics')
    require(len(compensation['probes'])==2 and all(not r['any_test_matches_local_or_object_under_1e_minus5'] for r in compensation['probes']),'Rejected default rotation hypotheses changed')
    for path,digest in rig_mapping['evidence_inputs'].items():require(sha(a.out/path)==digest,'Rig mapping input changed: '+path)
    require(sha(_project_path(ROOT/'tools/destiny_skill_assets/latest/probe_rig_mapping.py'))==rig_mapping['analysis_tool_sha256'],'Rig mapping analysis tool changed')
    current_rig=read(a.out/'current_control_rig_probe.json');current_rig_confirmed=current_rig['confirmed']
    require(current_rig['current_image']['sha256']==current_schemas['frozen_image']['sha256'] and current_rig['current_image']['partial_offline_bootstrap'],'Current rig image provenance changed')
    require(sha(_project_path(ROOT/'tools/destiny_skill_assets/latest/probe_current_control_rig.py'))==current_rig['analysis_tool_sha256'],'Current rig static analysis tool changed')
    for path,digest in current_rig['evidence_inputs'].items():require(sha(a.out/path)==digest,'Current rig evidence input changed: '+path)
    require(current_rig['source_rig']['prior_rig_mapping_probe_sha256']==sha(a.out/'rig_mapping_probe.json'),'Current/previous rig evidence mixed')
    require(len(current_rig['functions'])==7 and len(current_rig['asserted_instructions'])==70 and len(current_rig['helper_kind_dispatches'])==3,'Current rig static scope changed')
    parts=[part for f in current_rig['functions'] for part in f['unwind_parts']]
    for part in parts:
        start=int(part['start_rva'],16);end=int(part['end_rva'],16)
        require(start<end and hashlib.sha256(current_image[start:end]).hexdigest()==part['bytes_sha256'],'Current rig unwind extent bytes changed')
    for site in current_rig['asserted_instructions']:
        at=int(site['rva'],16);raw=bytes.fromhex(site['raw_hex'])
        require(current_image[at:at+len(raw)]==raw and any(int(part['start_rva'],16)<=at<at+len(raw)<=int(part['end_rva'],16) for part in parts),'Current rig admitted instruction changed or outside function')
    for table in current_rig['helper_kind_dispatches']:
        at=int(table['table_rva'],16);raw=bytes.fromhex(table['table_raw_hex'])
        require(current_image[at:at+len(raw)]==raw and len(raw)==28,'Current kind dispatch bytes changed')
        require(all(int.from_bytes(raw[row['kind_raw']*4:row['kind_raw']*4+4],'little')==int(row['target_rva'],16) for row in table['cases']) and not table['native_vm_executed'],'Current kind dispatch target differs')
    for target,calls in current_rig['validated_direct_calls'].items():
        for call in calls:
            at=int(call['site'],16);raw=current_image[at:at+5]
            require(raw[0] in (0xE8,0xE9) and at+5+int.from_bytes(raw[1:5],'little',signed=True)==int(target,16),'Current direct-call operand differs')
    current_rig_raw=(a.out/'raw'/(current_rig['source_rig']['hash']+'.bin')).read_bytes()
    require(len(current_rig['source_rig']['source_rows'])==72 and hashlib.sha256(current_rig_raw).hexdigest()==current_rig['source_rig']['sha256'],'Current rig source scope changed')
    for row in current_rig['source_rig']['source_rows']:
        at=row['source_offset'];require(current_rig_raw[at:at+52].hex()==row['raw_52_bytes'] and not row['semantic_binding_to_runtime_argument_verified'],'Current source descriptor differs or semantic bridge promoted')
    require(len(current_rig['current_compiler_schemas'])==6,'Current rig compiler scope changed')
    for row in current_rig['current_compiler_schemas'].values():
        at=int(row['metadata_rva'],16);raw=current_image[at:at+row['metadata_size']]
        require(hashlib.sha256(raw).hexdigest()==row['metadata_sha256'] and int.from_bytes(raw[20:24],'little')==row['declared_value_size'],'Current rig compiler metadata changed')
    for artifact in current_rig['asm_artifacts']:require(sha(a.out/artifact['path'])==artifact['sha256'],'Current rig assembly artifact changed')
    for flag in ('current_static_instruction_sites_verified','caller_stack_view_alias_verified','conditional_source_layout_correspondence_verified','kind0_reference_read_static_verified'):require(current_rig_confirmed[flag],'Current rig static evidence missing: '+flag)
    for flag in ('current_runtime_input_type_bridge_verified','animation_channel_mapping_verified','rotation_default_or_override_semantics_verified','control_pose_solver_verified','pose_solver','first_person_retarget_verified','third_person_retarget_verified','original_decoder_equivalence_verified','skill_binding_verified','native_vm_executed','host_game_execution','host_dll_loading','old_backend_executed'):require(not current_rig_confirmed[flag],'Current static rig probe promoted: '+flag)
    require(current_rig_confirmed['raw_skill_animation_exports']==0,'Current static rig probe promoted to animation export')
    channel_groups=rig_mapping['native_channel_group_probe']
    require(channel_groups['native_pool_unique_targets']==2174 and channel_groups['layout_count']==4,'Native pool group scope changed')
    require(channel_groups['pool_index_sha256']==sha(a.out/'player_control_pool.json'),'Pool group input changed')
    require(not channel_groups['kind_zero_implies_constant_rotation_verified'],'Raw kind0 promoted to constant rotation')
    varying_kind_zero_rows=0
    for layout in channel_groups['layouts']:
        require(not layout['animation_channel_mapping_verified'] and not layout['merged_group_membership_verified'],'Merged group candidate mapping promoted')
        for sample in layout['bounded_constant_segment_samples']:
            require(sha(a.out/'decoded_controls'/(sample['hash']+'.npz'))==sample['npz_sha256'],'Rig group decoded sample changed')
            require(not sample['decoder_equivalence_verified'] and not sample['channel_mapping_verified'],'Constant segment numeric checks promoted to animation verification')
            raw_sample=(a.out/'raw'/(sample['hash']+'.bin')).read_bytes()
            for segment in sample['constant_segment_probes']:
                require(not segment['kind_value_semantics_verified'] and not segment['rotation_default_or_override_semantics_verified'],'Raw kind or inferred rotation promoted to native semantics')
                varying_kind_zero_rows+=int(segment['rotation_changes_in_sample_above_1e_minus4'])
                for source in segment['rotation_source_map_evidence']:
                    off=source['rotation_map_value_offset']
                    require(int.from_bytes(raw_sample[off:off+2],'little')==segment['candidate_channel_index'],'Rotation map raw offset mismatch')
                    require(not source['original_decoder_equivalence_verified'],'Rotation map promoted to decoder parity')
    require(varying_kind_zero_rows>0,'Kind0 rotation counterexample missing')
    properties=read(a.out/'native_item_property_candidates.json')
    require(len(properties['records'])==263 and not properties['semantic_binding_verified'],'Opaque property scope changed')
    require(configuration['declared_array_location_verified'] and len(configuration['rows'])==109,'Declared abilities array location missing')
    require(len(configuration['item_modifier_value_links'])==190 and len(configuration['unresolved_value_memberships'])==3,'Configuration value membership scope changed')
    require(not configuration['runtime_ability_selection_verified'] and configuration['skill_animation_bindings_confirmed']==0,'Configuration values promoted to runtime binding')
    require(sha(a.out/'raw'/(configuration['source_hash']+'.bin'))==configuration['source_sha256'],'Configuration source SHA mismatch')
    exe_probe=read(a.out/'exe_reflection_probe.json')
    require(exe_probe['exe_sha256']==lock['exe_sha256'] and not exe_probe['static_schema_recovered'] and not exe_probe['game_executed'],'On-disk EXE probe scope changed')
    hash64=read(a.out/'hash64_index.json')
    require(hash64['source_lock_sha256']==sha(a.out/'source_lock_extended.json') and hash64['supplemental_scope_included'],'Extended Hash64 source scope mismatch')
    recipe=read(a.out/'pipeline_recipe.json')
    research_log=_project_path(Path(recipe['log']))
    if not research_log.is_absolute():research_log=_project_path(ROOT/research_log)
    research_text=research_log.read_text('utf-8',errors='replace')
    require('Research pipeline finished.' in research_text and 'declared abilities rows 109' in research_text and 'dynamic definition files 203' in research_text,'Latest extended pipeline proof missing')
    require(recipe['source_lock_sha256']==sha(a.out/'source_lock.json'),'Pipeline recipe source lock mismatch')
    for source in recipe['tools']:require(sha(_project_path(Path(source['path'])))==source['sha256'],'Tool differs from completed pipeline recipe: '+source['path'])
    for record in read(a.out/'mod_source_evidence.json'):
        require(sha(_project_path(ROOT/record['path']))==record['sha256'],'MOD source changed after coverage audit: '+record['path'])
    manifest=read(a.out/'manifest/provenance.json')
    for table in manifest['tables']:require(sha(_project_path(Path(table['file'])))==table['sha256'],'Frozen manifest table mismatch')
    controls=read(a.out/'decoded_controls/catalog.json');unresolved=read(a.out/'decoded_controls/unresolved.json')
    require(len(controls)==6628 and len(unresolved)==5 and not read(a.out/'decoded_controls/missing.json'),'Control corpus count changed')
    require(all(not r['skill_binding_verified'] and not r['rig_binding_verified'] and r['fps'] is None for r in controls),'Unproven control metadata promoted')
    for r in controls:require((a.out/'decoded_controls'/(r['hash']+'.npz')).exists(),'Missing decoded file')
    samples=[]
    for r in controls[::max(1,len(controls)//16)][:16]:
        with np.load(a.out/'decoded_controls'/(r['hash']+'.npz')) as z:
            require(z['rotation_xyzw'].shape==(r['frames'],r['control_channels'],4),'Decoded dimensions mismatch')
            require(all(np.isfinite(z[k]).all() for k in z.files),'Nonfinite decoded array')
            require(np.max(abs(np.linalg.norm(z['rotation_xyzw'],axis=-1)-1))<1e-7,'Decoded quaternion norm mismatch')
        samples.append(r['hash'])
    current_evidence=validate_current_evidence(a.out,ROOT,current_image,lock,read,sha,require)
    build_proof_path=_project_path(ROOT/'build/guardian-action-instance-build-freeze-20261010/current41_build_evidence.json')
    build_proof=read(build_proof_path)
    require(build_proof['passed'] and build_proof['protocol']=='19' and build_proof['gradle_exit_code']==0
            and build_proof['required_game_tests']==41 and build_proof['offline_assertions']==45
            and len(build_proof['production_sources'])==15 and len(build_proof['game_test_sources'])==7
            and len(build_proof['checks'])==27 and all(c['passed'] for c in build_proof['checks'])
            and not build_proof['real_multiplayer_verified'] and build_proof['native_accepted_skill_samples']==0,
            'Current protocol19 build receipt absent or promoted')
    proof_records=build_proof['all_inputs_after']+build_proof['compiled_production_classes']
    proof_records += [build_proof[k] for k in ('preflight','build_log','jar','offline_log','offline_javac_log','offline_classpath_copy')]
    for row in proof_records:require(sha(_project_path(Path(row['path'])))==row['sha256'],'Current41 build input changed: '+row['path'])
    require(read(_project_path(Path(build_proof['preflight']['path'])))['inputs']==build_proof['all_inputs_after'],
            'Current41 pre/post source identity differs')
    compile_receipt_path=_project_path(ROOT/'build/guardian-action-instance-offline/compile_receipt.json')
    compile_receipt=read(compile_receipt_path)
    require(compile_receipt['javac_exit_code']==compile_receipt['java_exit_code']==0,
            'Current45 production receiver compile/execution failed')
    for row in compile_receipt['sources']+compile_receipt['compiled']:
        require(sha(_project_path(Path(row['path'])))==row['sha256'],'Current45 offline input/class changed: '+row['path'])
    require(len(compile_receipt['sources'])==len(compile_receipt['compiled'])==3
            and 'PASS GuardianActionInstanceChecks: 45 production state-machine assertions' in _project_path(Path(build_proof['offline_log']['path'])).read_text('utf-8'),
            'Current45 production receiver output missing')
    build=_project_path(Path(build_proof['build_log']['path']));regression=build
    bt=build.read_text('utf-8',errors='replace')
    test_source=_project_path(ROOT/'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianSkillRegressionTests.java')
    required_tests=len(re.findall(r'@GameTest\(',test_source.read_text('utf-8')))
    require(required_tests==7,'Current seven skill regression source count differs')
    sync_test_source=_project_path(ROOT/'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianActionSyncGameTests.java')
    ownership_test_source=_project_path(ROOT/'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianOwnershipGameTests.java')
    respawn_test_source=_project_path(ROOT/'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianRespawnTrackingGameTests.java')
    sync_test_sources=[sync_test_source,ownership_test_source,respawn_test_source]
    sync_tests=sum(len(re.findall(r'@GameTest\(',source.read_text('utf-8'))) for source in sync_test_sources)
    require(sync_tests==14,'Current fourteen sync/ownership/respawn regression source count differs')
    loadout_test_source=_project_path(ROOT/'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianLoadoutGameTests.java')
    loadout_tests=len(re.findall(r'@GameTest\(',loadout_test_source.read_text('utf-8')))
    require(loadout_tests==7,'Current seven loadout regression source count differs')
    lift_stop_test_source=_project_path(ROOT/'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianStopOwnershipGameTests.java')
    lift_stop_tests=len(re.findall(r'@GameTest\(',lift_stop_test_source.read_text('utf-8')))
    require(lift_stop_tests==3,'Current three lift stop regression source count differs')
    instance_test_source=_project_path(ROOT/'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianActionInstanceGameTests.java')
    instance_tests=len(re.findall(r'@GameTest\s*\(',instance_test_source.read_text('utf-8')))
    all_test_sources=[test_source,*sync_test_sources,loadout_test_source,lift_stop_test_source,instance_test_source]
    require({str(p.resolve()) for p in all_test_sources}=={r['path'] for r in build_proof['game_test_sources']},
            'Current41 proof does not cover all expected GameTest sources')
    total_tests=required_tests+sync_tests+loadout_tests+lift_stop_tests+instance_tests
    require(instance_tests==10 and total_tests==41 and '> Task :runGuardianActionInstanceRegressionGameTest' in bt
            and 'All 41 required tests passed' in bt and '41 GAME TESTS COMPLETE' in bt
            and 'No test functions were given' not in bt and 'BUILD FAILED' not in bt,
            'Current unified41 actual server proof missing')
    require('> Task :check' in bt and '> Task :jar' in bt and 'BUILD SUCCESSFUL' in bt,'Current check/jar proof missing')
    client_log=_project_path(ROOT/'build/guardian-skill-final-build.log')
    require('[GuardianCatalogSmoke] PASS 16' in client_log.read_text('utf-8',errors='replace'),'Earlier client catalogue proof missing')
    client=_project_path(ROOT/'build/guardian-catalog-client-smoke');ui=read(client/'catalog-smoke.json')
    require(ui['passed'] and len(ui['captures'])==16 and not ui['world_started'],'UI scope/report mismatch')
    screenshots=[dict(path=str(client/'screenshots'/name),sha256=sha(client/'screenshots'/name)) for name in ui['captures']]
    jar=_project_path(ROOT/'build/libs/destiny2mod-1.0.0.jar')
    with zipfile.ZipFile(jar) as z:
        for row in build_proof['compiled_production_classes']:
            require(hashlib.sha256(z.read(row['entry'])).hexdigest()==row['jar_entry_sha256']==row['sha256'],
                    'Current41 compiled/JAR class differs: '+row['entry'])
        require('com/atlanticpho/destiny2mod/ability/GuardianActionAuthority.class' in z.namelist()
                and 'com/atlanticpho/destiny2mod/network/GuardianActionIdentity.class' in z.namelist(),
                'Current19 cast/publication implementation missing from JAR')
        require(not any(name.startswith('com/atlanticpho/destiny2mod/gametest/') for name in z.namelist()), 'GameTest classes leaked into release jar')
        require('com/atlanticpho/destiny2mod/ability/GuardianSkillOptions.class' in z.namelist(),'Missing ability changes in jar')
        require('com/atlanticpho/destiny2mod/gametest/GuardianSkillRegressionTests.class' not in z.namelist(),'Test class leaked into release jar')
        require('com/atlanticpho/destiny2mod/gametest/GuardianActionSyncGameTests.class' not in z.namelist(),'Action sync test class leaked into release jar')
        require('com/atlanticpho/destiny2mod/gametest/GuardianOwnershipGameTests.class' not in z.namelist(),'Ownership test class leaked into release jar')
        require('com/atlanticpho/destiny2mod/gametest/GuardianRespawnTrackingGameTests.class' not in z.namelist(),'Respawn tracking test class leaked into release jar')
        require('com/atlanticpho/destiny2mod/gametest/GuardianLoadoutGameTests.class' not in z.namelist(),'Loadout test class leaked into release jar')
        require('com/atlanticpho/destiny2mod/ability/GuardianLoadouts.class' in z.namelist()
                and 'com/atlanticpho/destiny2mod/network/GuardianLoadoutStatePacket.class' in z.namelist(), 'Loadout implementation missing from jar')
        require(z.read('data/destiny2mod/guardian_skill_definitions.json')==(_project_path(ROOT/'src/main/resources/data/destiny2mod/guardian_skill_definitions.json')).read_bytes(),
                'Built common loadout registry differs from current resource')
        require('com/atlanticpho/destiny2mod/ability/GuardianPlayerInstances.class' in z.namelist()
                and 'com/atlanticpho/destiny2mod/ability/WeakIdentitySet.class' in z.namelist(),'Missing instance ownership changes in release jar')
        catalog=json.loads(z.read('assets/destiny2mod/skill_catalog.json'))
        require(len(catalog['entries'])==433 and catalog['stasis_default_unlocked'],'Built catalogue/design decision mismatch')
    fingerprint=[]
    for path in sorted(_project_path(Path(__file__)).parent.glob('*')):
        if path.is_file():fingerprint.append(dict(path=str(path),sha256=sha(path)))
    for filename in ('native_codec.py','trace.py','catalog.py'):
        path=_project_path(Path(__file__)).parent.parent/filename;fingerprint.append(dict(path=str(path),sha256=sha(path),role='reused_math_dependency_not_latest_package_parser'))
    params=[]
    ability=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability')
    for filename in ('AbilityRules.java','ArcAbilityRules.java','HunterActionRules.java','FistsRules.java'):
        path=ability/filename;text=path.read_text('utf-8')
        for match in re.finditer(r'public static final (int|float|double)\s+([^;]+);',text):
            params.append(dict(file=str(path),line=text.count('\n',0,match.start())+1,java_declaration=match.group(),
                original_value=None,original_event_evidence=None,original_verified=False,
                mod_status='existing_adaptation_not_new_original_parameter',source_sha256=sha(path)))
    (a.out/'runtime_parameter_audit.json').write_text(json.dumps(params,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    (a.out/'extraction_failures.json').write_text(json.dumps(failures,indent=2)+'\n')
    result=dict(source_version=lock['exe_version'],source_lock_sha256=sha(a.out/'source_lock.json'),
        extended_source_lock_sha256=sha(a.out/'source_lock_extended.json'),supplemental_packages_verified=3,supplemental_entries_indexed=supplemental['entries'],
        raw_sha_verified_files=len(expected),raw_tiger_reference_and_entry_metadata_checks=len(raw_metadata),
        index_class_is_outer_entry_reference_not_embedded_payload_type=True,definition_hashes_confirmed=253,coverage_rows=433,
        native_perk_table_records=5203,explicit_referenced_perk_definitions_confirmed=219,
        subclass_roots_confirmed=12,native_socket_definitions_checked=156,native_plugsets_checked=16,native_item_perk_index_lists_checked=265,
        native_definition_selection_verified=True,native_runtime_selection_verified=False,
        pool_descriptors_checked=2354,selector_descriptor_handles_checked=923,descriptor_node_map_checked=1477,
        graph_groups_inspected=57,graph_records_inspected=716,control_rig_nodes_inspected=72,control_rig_pose_solver_verified=False,
        candidate_dictionary_hashes=names['matched_hashes'],dictionary_labels_are_skill_evidence=False,
        dynamic_type_declarations_checked=len(schemas['records']),dynamic_declared_members_checked=sum(len(r['properties']) for r in schemas['records']),
        named_member_metadata=dict(schemas=189,refused=14,fields=named_format['data_field_count'],methods=named_format['method_count'],independent_property_checks=105),
        current_native_schema_metadata=dict(compiler_rows=25988,bounded_types=50,metadata_verified=True,partial_bootstrap=True,game_execution_verified=False,pose_sampler_verified=False),
        weapon_export_route=dict(latest_resource_route_configured=True,current_pose_sampler_verified=False,existing_artifacts_reexported=False),
        player_datum_structure=dict(configuration_array_identity_verified=True,debug_presets=90,preset_native_stride=1740,named_scalar_slot_fields=12,preset_contents_decoded=False,live_loadout_state_or_action_binding_verified=False),
        activity_schema_scope=dict(extracted=835,declared_parsed=835,named_parsed=733,named_refused=102),
        action_lookup_structure=dict(**action_lookup['counts'],execution_verified=False),
        actor_lookup_hash_records=dict(records=4,ownership_verified=True,native_nested_record_stride=112,field_consumer_verified=False,skill_dispatch_verified=False),
        rig_descriptor_hierarchy_mapping_verified=True,rig_descriptor_parent_matches=72,animation_pose_solver_verified=False,
        native_control_group_layouts=channel_groups['layout_count'],native_control_group_targets_checked=channel_groups['native_pool_unique_targets'],
        kind_zero_rotation_probe=dict(varying_sample_rows=varying_kind_zero_rows,rejected_default_rotation_joint_cases=len(compensation['probes']),rotation_default_or_override_semantics_verified=False,native_decoder_equivalence_verified=False),
        current_native_rig_static=dict(functions=7,admitted_instruction_sites=70,source_descriptors=72,static_caller_data_flow_verified=True,typed_source_bridge_verified=False,pose_solver_verified=False,vm_executed=False),
        **current_evidence,
        additional_research_evidence=[dict(path=str(a.out/name),sha256=sha(a.out/name)) for name in ('ability_manager_probe.json','activity_schema_probe.json','action_lookup_probe.json','rig_mapping_probe.json','current_native_schema_probe.json','weapon_export_route_probe.json','current_control_rig_probe.json','current_ability_links_probe.json','current_ability_input_probe.json','current_rig_getter_probe.json','current_clip_codec_probe.json','current_failed_rotation_probe.json')],
        opaque_item_modifier_records=263,sandbox_configuration_rows_checked=109,named_modifier_values_checked=190,named_modifier_values_matching=187,
        unresolved_named_modifier_values=configuration['unresolved_value_memberships'],static_EXE_schema_and_script_execution_verified=False,
        on_disk_EXE_reflection_probe=dict(path=str(a.out/'exe_reflection_probe.json'),sha256=sha(a.out/'exe_reflection_probe.json'),static_schema_recovered=False),
        hash64_records=hash64['records'],hash64_usable_records=hash64['usable_records'],hash64_unresolved_records=len(hash64['unresolved']),
        research_pipeline=dict(log=str(research_log),sha256=sha(research_log),recipe=str(a.out/'pipeline_recipe.json'),recipe_sha256=sha(a.out/'pipeline_recipe.json'),completed=True),
        tool_evidence_sha256=sha(a.out/'tool_evidence.json'),
        current_authored_partial_rows=sum(r['mod_status']=='partial_authored_implementation' for r in coverage),
        missing_implementation_rows=sum(r['mod_status']=='missing' for r in coverage),
        sandbox_controls_extracted=6633,controls_decoded_under_inferred_math=6628,controls_unresolved=unresolved,
        decoded_npz_sample_checks=samples,source_skeleton_checks=read(a.out/'source_skeleton/validation.json'),
        source_skeleton_artifacts=[dict(path=str(f),sha256=sha(f)) for f in sorted((a.out/'source_skeleton').iterdir()) if f.is_file()],
        ambiguous_pool_target_comparisons=read(a.out/'decoded_pool_aliases/catalog.json'),
        acceptance_scope='new_version_native_skill_end_to_end_and_complete_system',
        skill_animation_bindings_confirmed=0,skill_animations_converted=0,native_skill_animations_integrated=0,
        first_person_game_verified=False,third_person_self_game_verified=False,remote_observer_game_verified=False,
        multiplayer_sync_verified=False,complete_skill_sample_accepted=False,four_element_system_complete=False,
        original_event_timing_verified=False,server_regression_tests=dict(required=required_tests,passed=required_tests,log=str(regression),sha256=sha(regression),source_sha256=sha(test_source),repeated_this_stage=True),
        current_action_sync_server_tests=dict(required=sync_tests,passed=sync_tests,log=str(build),sha256=sha(build),sources=[dict(path=str(source),sha256=sha(source)) for source in sync_test_sources],multiplayer_visual_acceptance=False),
        current_loadout_server_tests=dict(required=loadout_tests,passed=loadout_tests,log=str(build),sha256=sha(build),source_sha256=sha(loadout_test_source),
                                          configuration_only=True,passive_effects_verified=False,native_skill_acceptance=False),
        current_lift_stop_server_tests=dict(required=lift_stop_tests,passed=lift_stop_tests,log=str(build),sha256=sha(build),
                                          source_sha256=sha(lift_stop_test_source),rendered_multiplayer_acceptance=False,native_skill_acceptance=False),
        current_action_instance_server_tests=dict(required=instance_tests,passed=instance_tests,log=str(build),sha256=sha(build),
            source_sha256=sha(instance_test_source),protocol_version='19',build_receipt=str(build_proof_path),build_receipt_sha256=sha(build_proof_path),
            production_receiver_offline_assertions=45,offline_compile_receipt=str(compile_receipt_path),offline_compile_receipt_sha256=sha(compile_receipt_path),
            rendered_multiplayer_acceptance=False,native_skill_acceptance=False),
        current_unified_server_tests_passed=total_tests,
        build=dict(check=True,jar_built=True,log=str(build),log_sha256=sha(build),jar=str(jar),jar_sha256=sha(jar),deployed_to_launcher=False),
        client_catalog_check=dict(captures=screenshots,scope=ui['scope'],world_started=False,log=str(client_log),log_sha256=sha(client_log),repeated_this_stage=False),
        user_decisions=dict(extend_existing_K_page=True,stasis_default_unlocked=True,stasis_progression_conditions='deferred'),
        tool_fingerprints=fingerprint,unresolved_work=['native_skill_selection_to_state_graph','state_graph_to_pool_slot_and_event',
        'control_rig_IK_and_FPS','separate_FP_TP_retarget','root_motion_camera_grip','full_side_map_and_mirror',
        'shared_procedural_and_additive_actions','new_elements_aspects_fragments_gameplay','first_person_third_person_multiplayer_acceptance'])
    (a.out/'validation.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print('raw SHA checks',len(expected),'current unified server tests',total_tests,
          '(7 skill, 14 sync, 7 loadout, 3 lift stop, 10 instance); protocol19 receiver assertions45; earlier client catalogue captures16; seven offline suites/check/jar pass; accepted native skill samples0')


if __name__=='__main__':main()
