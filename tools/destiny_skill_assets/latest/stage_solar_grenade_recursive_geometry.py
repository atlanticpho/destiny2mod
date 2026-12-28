"""Convert the expanded owned mesh and historical t2 declarations, source only.

No particle records are invented or evaluated. Native mesh payloads are copied
verbatim. Segment source programs, descriptor rows and actual DXBC inputs are
preserved behind a closed runtime gate.
"""
import argparse
from pathlib import Path
import sqlite3,struct
import prepare_solar_grenade_field_owner as base
import export_solar_grenade_full_geometry_sources as geometry

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--cpu',type=Path,required=True)
    p.add_argument('--raster',type=Path,required=True);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--extra-mesh-template',type=Path,action='append',default=[]);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh owned geometry source conversion required')
    a.out.mkdir(parents=True);cpu=base.read(a.cpu);raster=base.read(a.raster)
    old=base.read(geometry.FULL/'geometry_export_run2/five_particle_native_meshes.json')['rows']
    models={row['container']:row for row in old}
    for path in a.extra_mesh_template:
        template=base.read(path);models[template['container']]=template
    materials={(r['material'],r['stage']):r for r in raster['rows']};meshes=[];segments=[];unknown=[]
    db=sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    proof=geometry.FULL/'raster_t2_closed_binding_run2/report.json'
    upload=geometry.FULL/'frame_upload_closed_run2/report.json'
    for row in cpu['rows']:
        record=cpu['programs'][row['program']]
        if not record['decoded']:unknown.append(dict(particle=row['particle'],reason='CPU program not statically decoded'));continue
        mode=record['geometry_mode'];material=row['source_slots']['24']
        if not mode:continue
        if mode==1:
            h64=f'{struct.unpack_from("<Q",base.raw(row["particle_source"]["path"]),40)[0]:016X}'
            pairs=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(h64,)).fetchall()))
            assert len(pairs)==1 and pairs[0][1]==0x80806929
            container=f'{pairs[0][0]:08X}';template=models[container];source=base.read(template['original_geometry']['path'])
            buffers=[]
            for buffer in source['buffers']:
                role=buffer['role'];target=a.out/'geometry1'/row['particle']/(role+'.bin')
                geometry.write_bytes(target,base.raw(buffer['payload_file']))
                assert base.ref(target)['sha256']==buffer['payload_sha256']
                header=a.out/'geometry1'/row['particle']/(role+'_header.bin')
                geometry.write_bytes(header,base.raw(buffer['header_file']))
                assert base.ref(header)['sha256']==buffer['header_sha256']
                buffers.append(dict(source_record=buffer,staged_header=base.ref(header),staged_payload=base.ref(target)))
            meshes.append(dict(particle=row['particle'],program=row['program'],mode=mode,raster_override=material,
                particle_source=row['particle_source'],model_hash64=h64,model_container=container,source_mesh_contract=template,
                source_parts=source['parts'],all_original_attributes_and_index_buffers=buffers,
                source_model_transform_applied=False,source_UV_flipped=False,source_only=True,runtime_admitted=False))
        elif mode in (2,4):
            program=base.read(record['decoded_program']['path']);descriptors=program['descriptors']
            center,nextpos,distance=descriptors[6],descriptors[28],descriptors[29]
            assert center[0]==nextpos[0]==distance[0]==1 and center[1]%4==nextpos[1]%4==0 and distance[1]%4==3
            stage=materials[material,'Vertex'];source=stage['source_material_contract']['stages']['Vertex']
            bindings=source['material_TFX']['bindings'];srv=[b for b in bindings if b['expression'].get('extern')==27 and b['expression'].get('index')==0]
            assert len(srv)==1 and srv[0]['kind']=='native_buffer_SRV' and srv[0]['encoded_target']==66
            assert stage['ABI']['resource_dimensions']['t2']=='Buffer'
            for output,index in [('37',76),('38',75)]:
                expr=source['material_TFX']['outputs'][output]['expression'];assert expr['op']=='input' and expr['extern']==27 and expr['index']==index
            segments.append(dict(particle=row['particle'],program=row['program'],program_source=record['source'],CPU_AST=record['decoded_program'],
                mode=mode,render_rows=record['render_float4_stride'],stride_bytes=16*record['render_float4_stride'],
                center_row=center[1]//4,next_position_row=nextpos[1]//4,distance_row=distance[1]//4,distance_lane=3,
                source_descriptor37=descriptors[37],original_raster=material,original_VS=stage['source_DXBC'],
                directly_lowered_VS=stage['translated_body'],original_register_ABI=stage['ABI'],source_TFX=source['material_TFX'],
                original_dynamic_buffer_binding=srv[0],shared_native_t2_binding_and_draw_proof=base.ref(proof),
                shared_original_CPU_arena_ring_SRV_upload_proof=base.ref(upload),
                generated_segment_records=False,source_float77_provider_bound=False,
                source_float77_required=any(e.get('expression',{}).get('extern')==27 and e.get('expression',{}).get('index')==77 for e in source['material_TFX']['outputs'].values()),
                runtime_admitted=False,source_only=True))
        else:unknown.append(dict(particle=row['particle'],reason=f'Unconverted actual geometry mode {mode}'))
    report=dict(item=2216698406,tool=base.ref(__file__),CPU=base.ref(a.cpu),raster=base.ref(a.raster),
        geometry1_particles=len(meshes),historical_t2_declarations=len(segments),meshes=meshes,segments=segments,unknowns=unknown,
        owned_geometry_exhaustive=False,source_only=True,formula_values_evaluated=False,shader_compiled=False,
        native_VM_executed=False,VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False)
    base.save(a.out/'report.json',report)
    print(dict(geometry1_particles=len(meshes),historical_t2_declarations=len(segments),unknowns=len(unknown)))

if __name__=='__main__':main()
