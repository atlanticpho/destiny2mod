"""Collect actual stage inputs and dependencies for the whole renderer assembly.

This is a source construction pass, not a shader/VM/GL/runtime test. Every
unresolved frame, actor, buffer or texture provider remains an explicit input.
"""
import argparse
from collections import Counter,defaultdict
from pathlib import Path
import prepare_solar_grenade_field_owner as base

def walk(node):
    if isinstance(node,dict):
        yield node
        for value in node.values():yield from walk(value)
    elif isinstance(node,list):
        for value in node:yield from walk(value)

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--source',type=Path,action='append',required=True)
    p.add_argument('--binding-order',type=Path)
    p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh whole-renderer source assembly input receipt required')
    a.out.mkdir(parents=True);stages=[];providers=defaultdict(list);seen=set();original_stages={}
    for path in Path('E:/A2').glob('solar*/materials/materials.json'):
        for material in base.read(path):
            for stage,native in material['stages'].items():original_stages[material['material'],stage]=(native,base.ref(path))
    for report in a.source:
        source=base.read(report)
        for row in source['rows']:
            stage=row.get('stage','Compute');key=(row['material'],stage)
            if key in seen:continue
            seen.add(key)
            if not row['converted']:raise ValueError('Unconverted source shader cannot be assembled')
            original=row.get('source_material_contract',row.get('source_material'))
            native=original['stages'][stage]if 'stages'in original else original
            tfx=row.get('source_TFX',native.get('material_TFX'))
            if tfx is None:raise ValueError('Original TFX missing from stage contract')
            original_material_receipt=None
            if 'buffer_slot'not in native:
                native,original_material_receipt=original_stages[key]
            inputs={}
            for node in walk(tfx):
                if node.get('op')!='input':continue
                name=(str(node.get('extern'))+':'+str(node.get('index'))+':'+node['kind'])if 'extern'in node else node['kind']+':'+str(node.get('key'))
                inputs[name]=node
            abi=row['ABI'];slot=native['buffer_slot'];cb=abi['cbuffers']
            materials='C_cb'+str(slot);frame={k:v for k,v in cb.items()if k!=materials}
            record=dict(material=key[0],stage=stage,source_contract=base.ref(report),original_DXBC=row['source_DXBC'],
                source_body=row['translated_body'],original_material_stage=native,original_TFX=tfx,
                source_canvas_wrapper=row.get('source_canvas_wrapper',row.get('unadmitted_wrapper')),
                original_material_metadata=original_material_receipt,
                actual_stage_register_ABI=abi,original_material_buffer_slot=slot,original_material_default_rows=len(native['cbuffer']),
                required_material_rows=cb.get(materials,0),required_original_frame_constant_buffers=frame,
                required_original_TFX_inputs=inputs,original_resource_binding_order=tfx['bindings'],
                explicit_original_native_texture_records=native['textures'],explicit_original_sampler_states=native.get('samplers'),
                original_frame_and_scene_resource_providers_integrated=False,runtime_admitted=False)
            stages.append(record)
            for name in inputs:providers[name].append(dict(material=key[0],stage=stage))
    actual=Counter(r['stage']for r in stages)
    binding_order=None
    if a.binding_order:
        source_order=base.read(a.binding_order)
        binding_order={r['stage']:r for r in source_order['stages']}
        for row in stages:
            row['original_material_binding_order']=binding_order[row['stage']]
            row['material_binding_order_source']=base.ref(a.binding_order)
    barriers=dict(original_draw_and_Compute_order_not_inferred_from_MC_ticks=True,
        particle_GPU_birth_update_prepare_require_original_dispatch_counts_base_seed_and_buffer_views=True,
        frame_cbuffers_require_source_equivalent_MC_camera_scene_and_actor_bridge=True,
        particle_geometry1_and_t2_require_original_mesh_and_uploaded_source_records=True,
        four_MRT_color_intensity_history_connections_require_mrt_compositor_closure_run3=True,
        owned_lights_require_three_uint3D_UAV_grid_original_clear_dispatch_and_resolve=True,
        screen_and_type24_passes_require_their_separate_original_owned_pass_graphs=True,
        material_static_and_TFX_resource_precedence_requires_actual_native_consumer=binding_order is None,
        source_sampler_and_texture_views_must_not_be_replaced_by_null_or_generated_assets=True)
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),
        material_binder_source=base.ref(base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarOwnedMaterialBindings.java'),
        stages=stages,stage_counts=dict(actual),unique_materials=len({r['material']for r in stages}),
        required_source_TFX_provider_keys=dict(providers),renderer_assembly_remaining=barriers,
        source_only=True,shader_compiled=False,formulas_evaluated=False,VM_run=False,GL_run=False,MC_run=False,
        whole_skill_test_allowed=False,runtime_admitted=False,complete_skill=False))
    print(dict(stages=dict(actual),materials=len({r['material']for r in stages}),source_TFX_provider_keys=len(providers)))

if __name__=='__main__':main()
