"""Reproducible aggregate receipt for current native research, not renderer repair.

Runs the current type/getter/receiver checks; verifies the saved bootstrap and
nine previously executed source-program preview outputs without running game,
bootstrap, or GPU again. The original 32-vector and GPU tools remain separate.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import struct

import numpy as np

import audit_divinity_current_native_recovery as recovery
import check_divinity_current_damage_accessor as getter
import audit_divinity_current_receiver_bridge as receiver
from source_motion import component_body


ROOT=_project_path(Path('build/divinity-world-cage-20261008'))
CURRENT=_project_path(ROOT/'current-native-review')


def sha(data):
    return hashlib.sha256(data).hexdigest()


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def evidence(path):
    return dict(path=str(path),sha256=sha(path.read_bytes()))


def main():
    recovery.main(); getter.main(); receiver.main()
    native=read(CURRENT/'current-native-recovery-receipt.json')
    damage=read(CURRENT/'BDB5/current-damage-accessor-check.json')
    bridge=read(CURRENT/'BDB5/current-receiver-bridge-check.json')
    checkpoint=read(CURRENT/'bootstrap/checkpoint.json')
    proof=read(CURRENT/'current-bootstrap-sha512-equivalence.json')
    if not (proof['vector_count']==32 and proof['all_context_bytes_match'] and
            proof['callee_saved_registers_preserved'] and
            proof['no_writes_outside_context_and_synthetic_stack']):
        raise ValueError('Current original compression equivalence proof incomplete')
    for name,key in (('synthetic-image.bin','image_sha256'),('synthetic-stack.bin','stack_sha256')):
        if sha((CURRENT/'bootstrap'/name).read_bytes())!=checkpoint[key]:
            raise ValueError('Saved resumable bootstrap checkpoint changed')
    if checkpoint['image_sha256']!=native['frozen_image_sha256']:
        raise ValueError('Checkpoint and frozen stage2 images differ')
    preview=read(_project_path(ROOT/'native-layer-preview/receipt.json'))
    rows=[]
    for row in preview['rows']:
        path=_project_path(Path(row['image']))
        if sha(path.read_bytes())!=row['image_sha256']:
            raise ValueError('Saved original-program preview output changed')
        pixels=np.load(path,allow_pickle=False)
        if not np.isfinite(pixels).all() or not row['nonzero_pixels']:
            raise ValueError('Saved preview output empty or nonfinite')
        rows.append(dict(particle=row['particle'],tick=row['tick'],
            output=evidence(path),nonzero_pixels=row['nonzero_pixels'],
            source_execution='original CPU particle VM and original raster DXBC with explicit old-shape/integration adapter'
                if 'cpu_vm' in row else 'original birth/update/prepare compute DXBC and original raster DXBC',
            native_cpu_abi_restored=False))
    if [(r['particle'],r['tick']) for r in rows] != [(p,t) for p in
            ('80A5B993','80A5B9A4','80A5B984') for t in (3,15,39)]:
        raise ValueError('Expected three layers by three times')
    png=_project_path(ROOT/'native-layer-preview/original-target-gpu-layers.png')
    if sha(png.read_bytes())!=preview['preview_sha256']:
        raise ValueError('Saved preview contact sheet changed')

    # Source edge is checked independently from the unknown native receiver.
    rawdir=_project_path(ROOT/'critical-native-interface/raw')
    a,b=[(rawdir/f'{name}.bin').read_bytes() for name in ('80CFD327','80C3A817')]
    for name,blob in (('80CFD327',a),('80C3A817',b)):
        if sha(blob)!=read(rawdir/f'{name}.json')['sha256'].lower():
            raise ValueError('Original damage/effect resource SHA changed')
    if component_body(a)!=(0xE0,0x80803F70):
        raise ValueError('Original configured damage body type differs')
    if read(rawdir/'80CFD327.json')['metadata']['Reference']['Hash32']!=0x80809B06:
        raise ValueError('Original configured damage package type differs')
    edge=next(r for r in read(_project_path(ROOT/'critical-native-interface/hash64_links.json'))
        if r['source']=='80CFD327' and r['target']=='80C3A817')
    if edge['offset']!=0x4A0 or f'{struct.unpack_from("<Q",a,0x4A0)[0]:016X}'!=edge['hash64']:
        raise ValueError('Original damage-to-effect source edge changed')
    if read(rawdir/'80C3A817.json')['metadata']['Reference']['Hash32']!=0x808031DE:
        raise ValueError('Original referenced effect schema changed')

    tools=['probe_divinity_current_native_image.py','verify_divinity_current_bootstrap_sha512.py',
        'divinity_current_native_index.py','audit_divinity_current_native_recovery.py',
        'check_divinity_current_damage_accessor.py','audit_divinity_current_receiver_bridge.py',
        'preview_divinity_target_native_layers.py','audit_divinity_current_delivery_boundary.py']
    result=dict(schema='destiny2mod.divinity.current-native-delivery-boundary.v1',
        status='research_checks_passed_original_world_cage_visual_unfinished',
        installed_executable=dict(path=native['installed_executable'],
            version=native['file_version'],sha256=native['executable_sha256'],
            steam_installed_build='25753312',online_latest_compared=False),
        frozen_current_image=dict(path=native['frozen_image'],base=native['image_base'],
            sha256=native['frozen_image_sha256'],bytes=native['frozen_image_bytes'],
            kind='partial offline TLS-bootstrap mapped-image checkpoint; not initialized or runnable game EXE',
            readable_scope='first .text, .rdata, .data, compiler metadata in .vmp0',
            remaining='second protector .text decryption and later initialization',
            static_CPP_initialization_executed=False),
        bootstrap=dict(stop=native['checkpoint_stop'],rip=native['checkpoint_rip'],
            image_sha256=checkpoint['image_sha256'],stack_sha256=checkpoint['stack_sha256'],
            checkpoint=evidence(CURRENT/'bootstrap/checkpoint.json'),
            current_compression_helper=native['current_sha512_helper_rva'],
            independent_original_instruction_vectors=32,
            equivalence_proof=evidence(CURRENT/'current-bootstrap-sha512-equivalence.json'),
            allowed_API=checkpoint['supported_api'],unknown_API_memory_system_instruction_policy='stop',
            actual_game_process_started=False,game_DLL_loaded=False,injection=False,network_used=False,
            old_game_getter_or_CPU_ABI_imported=False,
            journal=evidence(CURRENT/'bootstrap/slice-history.jsonl'),
            journal_scope='Records only the later bounded slices; not a total of all bootstrap work',
            further_bootstrap_run_by_this_aggregate_audit=False),
        BDB5=dict(type_and_callbacks=native['BDB5'],
            getter_controls=evidence(CURRENT/'BDB5/current-damage-accessor-check.json'),
            getter_control_count=len(damage['rows']),source_definition_damage_field='80CF086C raw+0x1B8 / definition+0x90',
            configured_damage='80CFD327',live_cage_state_scalar=False,
            receiver_bridge=evidence(CURRENT/'BDB5/current-receiver-bridge-check.json'),
            receiver_control_count=len(bridge['controls']),
            concrete_receiver_or_calltable_produced=False,
            exact_remaining_boundary=bridge['exact_remaining_boundary']),
        original_damage_effect_source_edge=dict(**edge,
            source_damage_body_schema='80803F70',source_package_schema='80809B06',
            source_sha256=sha(a),target_package_schema='808031DE',target_sha256=sha(b),
            edge_already_present_in_prior_source_audit=True,
            new_current_native_binding='BDB5 getter returns configured80CFD327',
            actual_native_effect_spawner_consumer_or_call_proven=False,
            judgment_selection_proven=False),
        standalone_source_program_preview=dict(receipt=evidence(_project_path(ROOT/'native-layer-preview/receipt.json')),
            contact_sheet=evidence(png),layers=3,outputs=9,GPU_compute_layers=2,CPU_VM_adapter_layers=1,
            GPU_particles_per_output=preview['explicit_adapters']['particles'],
            CPU_particles_per_output=len(preview['rows'][6]['cpu_vm']['initial_positions']),
            CPU_VM_stage_execution_order=[0,1,6,2,3,4,5,7],
            original_program_outputs=rows,coordinate_contract=preview['coordinate_contract'],
            explicit_scene_adapters=preview['explicit_adapters'],
            explicit_CPU_adapter=preview['rows'][6]['cpu_vm']['scratch_input_contract'],
            source_scope=preview['restored_scope'],
            original_Judgment_visual_acceptance=False,production_renderer_binding=False),
        final_boundary=dict(Judgment_actual_critical_volume_to_FX_handle_proven=False,
            target_accessor_contract_and_native_emitter_scene_inputs_bound=False,
            four_weapon_dynamic_inputs_bound=False,
            correct_original_cage_renderer_installed=False,combat_collision_modified=False,
            Gradle_MC_or_install_run_by_agent=False,
            next_exact_input='Concrete target actor/context property row and receiver relative calltable; do not substitute a candidate material or MC active flag'),
        tools=[evidence(_project_path(Path('tools/weapon_pipeline'))/name) for name in tools],
        reproduction=dict(aggregate='PYTHONPATH=build/weapon-tools/python;tools/weapon_pipeline -> python tools/weapon_pipeline/audit_divinity_current_delivery_boundary.py',
            original_32_vectors='python tools/weapon_pipeline/verify_divinity_current_bootstrap_sha512.py',
            standalone_preview='python tools/weapon_pipeline/preview_divinity_target_native_layers.py',
            checkpoint_resume='python tools/weapon_pipeline/probe_divinity_current_native_image.py --entry tls --limit 100000000 --seconds 20 --system-info --memory-api --no-block-trace --verified-sha512 --resume',
            resume_policy='Optional separate bounded offline work. Unknown API/memory/system instructions stop. No additional bootstrap is needed to reproduce the current typed join.'))
    output=_project_path(ROOT/'current-native-delivery-boundary.json')
    output.write_text(json.dumps(result,indent=2),encoding='utf8')
    print(result['status'],'32 compression vectors / 3 getter / 3 bridge / 9 saved preview outputs verified')


if __name__=='__main__':
    main()
