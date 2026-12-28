"""Stage owned original model/segment resources behind a whole-skill closed gate.

This is source conversion only: raw geometry bytes, all original model parts,
original shader statement translations and their real unbound inputs survive.
It never launches a VM, shader compiler, GL context, preview or game.
"""
from __future__ import annotations
import argparse
from pathlib import Path
import re
import struct
from collections import Counter
import prepare_solar_grenade_field_owner as base
import export_solar_grenade_full_geometry_sources as geometry
from export_solar_batch_materials import translate
from export_solar_mc_adapters import live_outputs
import prepare_solar_grenade_compute as compute
import solar_tfx_bindings as tfx
from stage_solar_grenade_light_compute import source_tfx

BUFFER_SOURCE = Path('E:/A2/solar_grenade_complete_model_buffers_20261013_run1')
MATERIAL_SOURCE = Path('E:/A2/solar_grenade_all_model_materials_20261013_run2')
MATERIAL_RAW = Path('E:/A2/solar_grenade_all_model_material_raw_20261013_run1')
COMPUTE_SOURCE = Path('E:/A2/solar_grenade_entity_compute_20261013_run1')
PREFIX = 'native_skills/vfx/solar_grenade_full_source'
BINDING_PROOF = geometry.FULL/'raster_t2_closed_binding_run2/report.json'
JAVA = base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarGrenadeSourceGeometry.java'


def copy(source, target):
    value = base.raw(source)
    geometry.write_bytes(target, value)
    assert base.ref(source)['sha256'] == base.ref(target)['sha256']
    return dict(resource='destiny2mod:'+PREFIX+'/'+target.relative_to(ASSET).as_posix(),
                sha256=base.ref(target)['sha256'], bytes=len(value), original=base.ref(source))


def source_stage(material, name, record, source, out):
    hlsl = source / f'{material}_{name}.hlsl'
    dxbc = source / f'{material}_{name}.bin'
    code, abi = translate(base.raw(hlsl).decode(), name)
    path = out / f'{material}_{name}.glsl'
    geometry.write_bytes(path, code.encode())
    reads, dynamic = geometry.source_cb_reads(code, abi)
    ast = source_tfx(record)
    proof=base.read(BINDING_PROOF)
    assert proof['image']['sha256']=='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
    if name=='Vertex' and material in {r['material'] for r in proof['layers']}:
        original=next(r for r in proof['layers'] if r['material']==material)
        assert ast['bytecode_sha256']==original['source_TFX_with_current_native_binding_proof']['bytecode_sha256']
        ast=original['source_TFX_with_current_native_binding_proof']
    writes, required = live_outputs(dict(record, stage_name=name), ast, reads)
    return dict(original_hlsl=base.ref(hlsl), original_dxbc=base.ref(dxbc),
                translated=base.ref(path), ABI=abi, source_static_rows=record['cbuffer'],
                source_TFX=ast, required_inputs=required, live_outputs=writes,
                dynamic_CB_liveness=dynamic, source_sampler_records=record.get('samplers', []),
                original_texture_records=record.get('textures', []), shader_CB_reads=reads,
                all_outputs_preserved=True, shader_compiled=False,current_native_binding_proof=base.ref(BINDING_PROOF))


def model_resources(out,extra_buffers=(),extra_entities=()):
    sources=[base.read(folder/'complete_model_buffers.json')for folder in [BUFFER_SOURCE]+list(extra_buffers)]
    buffers = {}
    for buffer in [item for source in sources for item in source['buffers']]:
        if buffer['tag']in buffers:
            assert buffers[buffer['tag']]['payload']['sha256']==buffer['payload_sha256'];continue
        buffers[buffer['tag']] = dict(stride=buffer['stride'],
            header=copy(buffer['header'], out / 'buffers' / (buffer['tag']+'_header.bin')),
            payload=copy(buffer['payload'], out / 'buffers' / (buffer['tag']+'_payload.bin')))
    models = []
    for model in [item for source in sources for item in source['models']]:
        raw = base.raw(model['original_model'])
        meshes = []
        for mesh in model['meshes']:
            meshes.append(dict(mesh, buffers=[dict(r, original=buffers[r['tag']]) for r in mesh['buffers']]))
        models.append(dict(model=model['model'], model_header=copy(model['original_model'], out / 'models' / (model['model']+'.bin')),
            meshes=meshes, source_model_scale=list(struct.unpack_from('<4f',raw,80)),
            source_model_translation=list(struct.unpack_from('<4f',raw,96)),
            source_UV_transform=list(struct.unpack_from('<4f',raw,112)),
            model_transform_applied=False, UV_flipped=False,
            raw_parts_all_LODs_and_all_24_stages_preserved=True))
    skeletons = [dict(entity=e['entity'], model=e['model'], skeleton=e['skeleton'],
        bones=e['bones'], source_rotation_offset=e['model_rotation_offset'],
        source_translation_offset=e['model_translation_offset'])
        for folder in [geometry.ENTITIES]+list(extra_entities)for e in base.read(folder/'skill_meshes.json')]
    base.save(out / 'complete_models.json', dict(models=models, skeletons=skeletons,
        source_receipts=[base.ref(folder/'complete_model_buffers.json')for folder in [BUFFER_SOURCE]+list(extra_buffers)], source_only=True,
        runtime_admitted=False))
    return models, buffers


def raster_resources(out):
    records = base.read(MATERIAL_SOURCE / 'materials/materials.json')
    rows = []
    for material in records:
        tag = material['material']
        stages = {name: source_stage(tag,name,record,MATERIAL_SOURCE/'materials',out/'shaders')
                  for name,record in material['stages'].items()}
        rows.append(dict(material=tag, stages=stages, source_render_states=material['render_states'],
            original_material=copy(MATERIAL_RAW/'raw'/(tag+'.bin'),out/'materials'/(tag+'.bin')),
            shader_stage_fields=dict(Vertex112=stages['Vertex']['original_dxbc'],Pixel688=stages['Pixel']['original_dxbc']),
            compositor_attachments_verified=False, native_stage_dispatch_verified=False))
    # Preserve all six source VS/PS bodies for the three dynamic streams too.
    segment_materials = base.read(Path('E:/A2/solar_grenade_field_materials_20261013_run1/materials/materials.json'))
    by_tag = {r['material']:r for r in segment_materials}
    for contract in geometry.SEGMENTS.values():
        tag=contract['material'];material=by_tag[tag]
        stages={name:source_stage(tag,name,record,Path('E:/A2/solar_grenade_field_materials_20261013_run1/materials'),out/'shaders')
                for name,record in material['stages'].items()}
        rows.append(dict(material=tag, stages=stages, source_render_states=material['render_states'],
                         source_draw_start_count_and_t2_upload_verified=False))
    base.save(out/'complete_geometry_materials.json',dict(rows=rows, source_only=True,runtime_admitted=False))
    return rows


def skin_copy_resource(out):
    row,=base.read(COMPUTE_SOURCE/'compute/materials.json')
    assert row['material']=='80A5B718' and row['shader']=='80C3A74A' and not row['textures']
    dxbc=COMPUTE_SOURCE/'compute/80A5B718_Compute.bin'
    assembly=compute.disassemble(base.raw(dxbc))
    required=['dcl_resource_structured t0, 4','dcl_uav_typed_buffer (float,float,float,float) u0',
        'dcl_thread_group 64, 1, 1','ult r0.x, vThreadID.x, cb0[1].x',
        'iadd r0.x, vThreadID.x, cb0[0].x',
        'ld_structured_indexable(structured_buffer, stride=4)(mixed,mixed,mixed,mixed) r0.y, vThreadID.x, l(0x00000000), t0.xxxx',
        'store_uav_typed u0.xyzw, r0.xxxx, r0.yyyy']
    assert all(x in assembly for x in required)
    path=out/'shaders/80A5B718_Compute.glsl'
    code='''#version 430
// Original 80A5B718 / 80C3A74A ComputeSkinning VbCopy source instructions.
// These are resource bindings only. No host source/destination/count is chosen.
layout(local_size_x=64,local_size_y=1,local_size_z=1) in;
layout(std430,binding=0) readonly buffer OriginalStructuredInput { uint originalInput[]; };
layout(std430,binding=1) writeonly buffer OriginalTypedOutput { vec4 originalOutput[]; };
uniform vec4 C_cb0[2];
void main() {
    vec4 r0;
    r0.x=uintBitsToFloat(gl_GlobalInvocationID.x<floatBitsToUint(C_cb0[1].x)?0xffffffffu:0u);
    if(floatBitsToUint(r0.x)!=0u) {
        r0.x=uintBitsToFloat(gl_GlobalInvocationID.x+floatBitsToUint(C_cb0[0].x));
        r0.y=uintBitsToFloat(originalInput[gl_GlobalInvocationID.x]);
        originalOutput[floatBitsToUint(r0.x)]=r0.yyyy;
    }
}
'''
    geometry.write_bytes(path,code.encode())
    asm=out/'shaders/80A5B718_Compute.asm';geometry.write_bytes(asm,assembly.encode())
    ast=compute.decode_compute_tfx(row)
    for binding in ast['bindings']:
        if binding['kind']=='opaque_resource_0x57':
            assert binding['encoded_target']==160
            binding.update(kind='native_buffer_SRV',purpose_confirmed=True,source_shader_stage_id=5,
                source_shader_stage='Compute',source_register=0,
                native_consumer='52718D ->18D4E20(stage5,slot0) ->context vtable+218',
                original_VbCopyCompute_input_producer_closed=False)
    result=dict(material='80A5B718',shader='80C3A74A',source_stage_index=23,
        source_stage_name='ComputeSkinning',shader_bind_mode=6,
        original_DXBC=base.ref(dxbc),original_HLSL=base.ref(COMPUTE_SOURCE/'compute/80A5B718_Compute.hlsl'),
        original_disassembly=base.ref(asm),mechanical_translation=base.ref(path),
        original_material=copy(COMPUTE_SOURCE/'raw/80A5B718.bin',out/'materials/80A5B718.bin'),
        native_SRV_binding_proof=base.ref(BINDING_PROOF),
        source_TFX=ast,source_static_rows=row['cbuffer'],source_texture_tags=row['textures'],
        original_resource_stride_bytes=4,original_output_type='typed float4 buffer',
        native_external_scope=dict(id=86,name='VbCopyCompute',name_source='Tiger.Externs.TfxExternD2_EoF'),
        unresolved=['VbCopyCompute0 original input SRV producer','VbCopyCompute1 original output UAV producer',
                    'VbCopyCompute4 destination offset bits','VbCopyCompute5 thread count bits',
                    'ComputeSkinning native stage dispatch and link to the original draw streams'],
        shader_compiled=False,executed=False,runtime_admitted=False)
    base.save(out/'entity_skin_copy.json',result)
    return result


def geometry1_resources(out):
    rows=base.read(geometry.FULL/'geometry_export_run2/five_particle_native_meshes.json')['rows']
    result=[]
    for row in rows:
        model=row['model'];source=base.read(row['original_geometry']['path'])
        part=source['parts'][0]
        vertex=next(b for b in source['buffers'] if b['role']=='vertex0')
        indices=next(b for b in source['buffers'] if b['role']=='indices')
        assert vertex['stride']==32 and vertex['payload_bytes']==559*32 and indices['payload_bytes']==2880*2
        descriptor=dict(mode=1,vertex_count=559,triangle_count=960,index_count=2880,
            vertex_resource=copy(vertex['payload_file'],out/'geometry1'/(row['particle']+'_vertices.bin'))['resource'],
            vertex_sha256=vertex['payload_sha256'],
            index_resource=copy(indices['payload_file'],out/'geometry1'/(row['particle']+'_indices.bin'))['resource'],
            index_sha256=indices['payload_sha256'],
            source_cb1_rows=[part['source_model_scale'],part['source_model_translation'],part['loader_UV_transform']],
            source_particle=row['particle'],source_raster_override=row['material'],
            source_model=model,source_container=row['container'],runtime_admitted=False)
        base.save(out/'geometry1'/(row['particle']+'.json'),descriptor)
        result.append(descriptor)
    return result


def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--out',type=Path,required=True)
    parser.add_argument('--extra-model-buffers',type=Path,action='append',default=[])
    parser.add_argument('--extra-entities',type=Path,action='append',default=[])
    args=parser.parse_args()
    if args.out.exists():raise FileExistsError('Fresh unadmitted resource staging directory required')
    args.out.mkdir(parents=True)
    global ASSET
    ASSET=args.out/'assets/destiny2mod'/PREFIX
    ASSET.mkdir(parents=True)
    models,buffers=model_resources(ASSET,args.extra_model_buffers,args.extra_entities)
    materials=raster_resources(ASSET)
    skin=skin_copy_resource(ASSET)
    geometry1=geometry1_resources(ASSET)
    segment_contracts=geometry.segment_sources(ASSET)
    for row in segment_contracts:
        closed=next(r for r in base.read(BINDING_PROOF)['layers'] if r['particle']==row['particle'])
        row['TFX']=closed['source_TFX_with_current_native_binding_proof']
        row['original_draw']=closed['original_draw']
        row['Particle0_74_75_76_producers']={k:closed[k] for k in ('Particle74','Particle75','Particle76')}
        row['current_native_binding_proof']=base.ref(BINDING_PROOF)
        row['unresolved']=['CPU render heap to original ring buffer bytes upload/lifetime and frame ordering',
            'Complete owned emitter history/record order and source flags',
            'All required named/Generic/shape inputs listed in unbound_source_inputs']
        row['birth_orientation_writer']='778720@778B0C..778C11, descriptor37/program+D2'
        row['birth_orientation_formula']=['2*(qx*qz+qy*qw)','2*(qy*qz-qx*qw)','2*((qw*qw-0.5)+qz*qz)']
        row['angles']='22EFF0: atan2f(y,x),atan2f(-z,sqrt(x*x+y*y)); original SSE rsqrt+Newton length sequence'
        row['constant_half_producer']='39820: immutable21D61F0 ->302F9C0; no partial-snapshot zero assumption'
        row['native_t2_creation_upload_draw_verified']=False
        base.save(ASSET/f"segments/{row['particle']}.json",row)
    receipt=dict(schema=1,source_version=base.cpu.SOURCE_VERSION,inventory_hash=2216698406,
        tool=base.ref(__file__),source_model_buffer_export=base.ref(BUFFER_SOURCE/'complete_model_buffers.json'),
        java_geometry_converter=base.ref(JAVA),native_t2_binding_and_draw_proof=base.ref(BINDING_PROOF),
        preferred_original_DXBC_raster_port=base.ref(geometry.FULL/'raster_DXBC_source_run5/report.json'),
        source_raster_freeze=base.ref(MATERIAL_SOURCE/'source_freeze_materials.json'),
        source_compute_freeze=base.ref(COMPUTE_SOURCE/'source_freeze_compute.json'),
        original_models=len(models),original_model_parts=sum(len(x['parts']) for m in models for x in m['meshes']),
        original_unique_buffers=len(buffers),geometry1_particles=len(geometry1),t2_segment_layouts=len(segment_contracts),
        original_raster_materials=len(materials),mechanically_translated_raster_stages=sum(len(m['stages']) for m in materials),
        original_entity_compute_materials=1,mechanically_translated_entity_compute_stages=1,
        source_only=True,converted=True,production_resources_installed=False,runtime_admitted=False,
        complete_skill_source_closed=False,whole_skill_test_allowed=False,shader_compile_run=False,
        native_code_executed=False,VM_run=False,GL_run=False,MC_run=False,packaged=False,
        unresolved=['Entire-skill ownership/phase enumeration closure','Native model attachments and complete stage dispatch',
                    'Dynamic t2 source records history/order, original ring buffer data upload and frame scheduling',
                    'All source TFX external producers and original compositor attachments',
                    'Entity ComputeSkinning native resource and dispatch producers'])
    base.save(ASSET/'gate.json',receipt)
    base.save(args.out/'receipt.json',receipt)
    print({k:receipt[k] for k in ('original_models','original_model_parts','original_unique_buffers','geometry1_particles',
          't2_segment_layouts','mechanically_translated_raster_stages','mechanically_translated_entity_compute_stages',
          'complete_skill_source_closed','whole_skill_test_allowed','VM_run','GL_run','MC_run')})


if __name__=='__main__':main()
