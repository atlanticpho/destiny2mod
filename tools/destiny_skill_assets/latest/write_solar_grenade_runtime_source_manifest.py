"""Write one source-only whole-skill assembly entry with explicit per-role gates.

This joins current owned declarations and converted files. It never resolves
an unknown engine input, runs a formula, registers a renderer or launches FX.
"""
import argparse
from collections import Counter
from pathlib import Path
import prepare_solar_grenade_field_owner as base

def main():
    p=argparse.ArgumentParser(description=__doc__)
    for name in ['inventory','queue','cpu','out']:p.add_argument('--'+name,type=Path,required=True)
    p.add_argument('--raw',type=Path,action='append',required=True)
    p.add_argument('--raster',type=Path,action='append',default=[])
    p.add_argument('--compute',type=Path,action='append',default=[])
    p.add_argument('--cpu-source',type=Path)
    p.add_argument('--texture',type=Path,action='append',default=[])
    p.add_argument('--models',type=Path,action='append',default=[])
    p.add_argument('--skeleton',type=Path,action='append',default=[])
    p.add_argument('--parameters',type=Path)
    p.add_argument('--audio-port',type=Path)
    p.add_argument('--renderer-assembly',type=Path)
    p.add_argument('--contract',action='append',default=[],help='Explicit source role=receipt path')
    p.add_argument('--extra-sound',type=Path,action='append',default=[]);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh whole-skill source manifest required')
    inventory=base.read(a.inventory);queue=base.read(a.queue);cpu=base.read(a.cpu);a.out.mkdir(parents=True)
    def locate(tag):
        path=next((folder/(tag+'.bin')for folder in reversed(a.raw)if Path(base.wp(folder/(tag+'.bin'))).exists()),None)
        return base.ref(path)if path else None
    shaders={}
    compute={}
    for report in a.compute:
        parsed=base.read(report)
        for row in parsed['rows']:compute[row['material']]=dict(row,source_contract=base.ref(report),runtime_admitted=False)
    generated_cpu={r['program']:r for r in base.read(a.cpu_source)['rows']}if a.cpu_source else{}
    for report in a.raster:
        parsed=base.read(report)
        for row in parsed['rows']:
            shaders.setdefault(row['material'],{})[row['stage']]=dict(converted=row['converted'],body=row.get('translated_body'),
                original_DXBC=row.get('source_DXBC'),source_contract=base.ref(report),error=row.get('error'),runtime_admitted=False)
    particles=[];known={r['particle']:r for r in queue['particles']}
    for tag in inventory['particle_references']:
        declared=known.get(tag);slots=declared.get('slots',{})if declared else {};program=slots.get('0');record=cpu['programs'].get(program,{})
        material=slots.get('24')
        gpu={role:dict(tag=slots.get(offset),declaration_absent=slots.get(offset)in ('FFFFFFFF','00000000'),
            original_source=locate(slots[offset])if offset in slots and slots[offset]not in ('FFFFFFFF','00000000')else None,
            source_program=compute.get(slots.get(offset)),original_dispatch_and_resource_bridge_integrated=False)
            for role,offset in [('birth','8'),('update','12'),('prepare','20')]}
        gpu_closed=all(stage['declaration_absent']or(stage.get('source_program')or{}).get('converted',False)for stage in gpu.values())
        particles.append(dict(tag=tag,source=declared['source']if declared else locate(tag),original_slots=slots,
            CPU=dict(tag=program,source=record.get('source'),AST=record.get('decoded_program'),decoded=record.get('decoded',False),
                required_source_inputs=record.get('required_source_inputs'),geometry_mode=record.get('geometry_mode')),
            CPU_source_text=generated_cpu.get(program),original_GPU_stages=gpu,
            raster=dict(tag=material,stages=shaders.get(material,{})),
            source_gate=dict(declaration_present=bool(declared),CPU_AST_decoded=record.get('decoded',False),
                original_shader_bodies_converted=bool(material in shaders)and all(r['converted']for r in shaders.get(material,{}).values()),
                all_declared_GPU_bodies_converted=gpu_closed,
                scene_scheduler_and_full_skill_render_bridge_integrated=False,runtime_admitted=False)))
    definitions={d['tag']:d for d in queue['definitions']};roles={role:[]for role in ['light','screen','sound','model_override','work_feedback','work_condition']}
    owned_definitions=dict(inventory['definitions'])
    for sound in a.extra_sound:owned_definitions[sound.stem]='sound_definition'
    for tag,role in owned_definitions.items():
        definition=definitions.get(tag);source=definition.get('source')if definition else locate(tag);data=base.raw(source['path'])if source else None
        if role=='light_definition':slots=[(o,f'{base.u32(data,o):08X}')for o in range(0xD0,0xF0,4)]if data else [];group='light'
        elif role=='screen_definition':slots=[(o,f'{base.u32(data,o):08X}')for o in [0x2C,0x30,0x40,0x44]]if data else [];group='screen'
        elif role=='sound_definition':slots=[(24,f'{base.u32(data,24):08X}')]if data else [];group='sound'
        elif role=='model_override_definition':
            slots=[(0x80,f'{base.u32(data,0x80):08X}')]+[(o,f'{base.u32(data,o):08X}')for o in base.array(data,0x70,4)]if data else []
            group='model_override'
        elif role=='work_feedback_definition':
            slots=[(row+offset,f'{base.u32(data,row+offset):08X}')for row in base.array(data,8,36)
                for offset in (4,8,12,20)]if data else []
            group='work_feedback'
        elif role=='work_condition_definition':slots=[];group='work_condition'
        else:continue
        roles[group].append(dict(tag=tag,source=source,owned_direct_fields=[dict(offset=o,tag=t,source=locate(t),
            original_GPU_source=compute.get(t))for o,t in slots if t not in ['FFFFFFFF','00000000']],
            source_gate=dict(definition_present=bool(source),actual_owned_declaration_preserved=True,complete_source_consumer_and_bridge_integrated=False,runtime_admitted=False)))
    sequences=[dict(tag=r['tag'],source=r['source'],nodes=r['nodes'],works=r['works'],source_gate=dict(source_present=True,
        authored_work_declarations_preserved=True,all_unknown_kinds_closed=False,whole_skill_scheduler_integrated=False,runtime_admitted=False))for r in inventory['expanded']if r['role']=='sequence']
    models=[]
    for report in a.models:
        parsed=base.read(report)
        for row in parsed['models']:models.append(dict(tag=row['model'],source=base.ref(row['original_model']),all_original_meshes_and_parts=row['meshes'],
            original_buffer_source=base.ref(report),source_gate=dict(source_present=True,all_original_LOD_and_stage_parts_preserved=True,
                native_attachment_and_whole_skill_draw_bridge_integrated=False,runtime_admitted=False)))
    seen=set();models=[row for row in models if row['tag']not in seen and not seen.add(row['tag'])]
    textures=[]
    for report in a.texture:
        parsed=base.read(report)
        if not parsed['passed']:raise ValueError('Failed original native texture export cannot be admitted into source manifest')
        textures.extend(dict(row,source_receipt=base.ref(report),runtime_admitted=False)for row in parsed['rows'])
    textures=list({row['tag']:row for row in textures}.values())
    skeletons=[dict(tag=base.read(report)['tag'],source_contract=base.ref(report),
        original_arrays=base.read(report)['fields'],source_gate=dict(original_arrays_preserved=True,
            actual_actor_pose_and_shader_palette_bridge_integrated=False,runtime_admitted=False))for report in a.skeleton]
    parameters=base.read(a.parameters)['rows']if a.parameters else []
    contracts={}
    for record in a.contract:
        role,path=record.split('=',1)
        if role in contracts:raise ValueError('Duplicate source contract role')
        contracts[role]=base.ref(path)
    entities=[dict(tag=row['tag'],source=row['source'],components=row['components'],
        source_gate=dict(actual_wrapper_component_array_preserved=True,
            all_component_consumers_and_actor_bridge_integrated=False,runtime_admitted=False))
        for row in inventory['expanded']if row['role']=='wrapper']
    manifest=dict(item=2216698406,tool=base.ref(__file__),source_version=base.cpu.SOURCE_VERSION,
        owned_graph=base.ref(a.inventory),typed_dependencies=base.ref(a.queue),CPU_inventory=base.ref(a.cpu),
        sequence=sequences,particle=particles,light=roles['light'],screen=roles['screen'],sound=roles['sound'],model=models,
        entity=entities,skeleton=skeletons,model_override=roles['model_override'],work_feedback=roles['work_feedback'],work_condition=roles['work_condition'],parameters=parameters,
        parameter_source_contract=base.ref(a.parameters)if a.parameters else None,
        audio_source_contract=base.ref(a.audio_port)if a.audio_port else None,
        renderer_stage_assembly_contract=base.ref(a.renderer_assembly)if a.renderer_assembly else None,
        original_stage_and_lifecycle_contracts=contracts,
        original_native_texture_payloads=textures,
        CPU_and_GPU_completeness_are_separate=True,all_owned_GPU_stage_programs=compute,
        source_roots=[str(f.resolve())for f in a.raw],owned_work_occurrence_counts=inventory['work_kind_counts'],
        unique_role_counts=dict(sequence=len(sequences),particle=len(particles),light=len(roles['light']),screen=len(roles['screen']),sound=len(roles['sound']),model=len(models),
            entity=len(entities),skeleton=len(skeletons),model_override=len(roles['model_override']),work_feedback=len(roles['work_feedback']),work_condition=len(roles['work_condition']),parameters=len(parameters),texture_payload=len(textures),
            GPU_Compute_program=len(compute),raster_material=len(shaders)),
        missing_owned_source_tags=inventory['missing_source_tags'],remaining_source_frontier=inventory['frontier'],
        handler_frontier_is_not_missing_asset_count=True,all_declared_owned_edges_exhaustive=False,
        source_only=True,complete_skill=False,whole_skill_test_allowed=False,runtime_admitted=False,
        source_formulas_evaluated=False,shader_compiled=False,VM_run=False,GL_run=False,MC_run=False,packaged=False)
    base.save(a.out/'manifest.json',manifest)
    print(dict(unique_roles=manifest['unique_role_counts'],missing_owned_tags=len(inventory['missing_source_tags']),whole_skill_test_allowed=False))

if __name__=='__main__':main()
