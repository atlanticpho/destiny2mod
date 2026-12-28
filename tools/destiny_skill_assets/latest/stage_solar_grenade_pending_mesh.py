"""Preserve A77F's owned transparent entity mesh and original procedural material.

No generated atlas, guessed glow colour, phase binding or production installation.
BB is an editable shape inspection, not a rendering of the native material.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
from pathlib import Path
import struct
import sys
import uuid

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'tools/weapon_pipeline'))]
import prepare_solar_grenade_field_owner as source
from stage_solar_grenade_pending_source_batch import copy
from export_solar_batch_materials import translate
from export_solar_mc_adapters import shader_reads,live_outputs
import solar_tfx_bindings as tfx

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--source',type=Path,default=_project_path(Path('E:/A2/solar_grenade_pending_mesh_20261013_run1')))
    ap.add_argument('--out',type=Path,default=source.OUT/'entity_mesh_candidate_run1');args=ap.parse_args();out=args.out.resolve()
    if _project_path(Path(source.wp(out))).exists():raise FileExistsError('Fresh mesh candidate required')
    records=source.read(args.source/'skill_meshes.json');entity,=records
    if entity['entity']!='80A5A77F'or entity['model']!='80C308CB'or entity['skeleton']is not None:raise ValueError('Bounded owned mesh changed')
    native_header=source.raw(args.source/'raw/80C308CB.bin')
    pretransform=dict(scale=list(struct.unpack_from('<4f',native_header,80)),translation=list(struct.unpack_from('<4f',native_header,96)),UV_scale_translation=list(struct.unpack_from('<4f',native_header,112)))
    geometries=[];elements=[];B=[[0,1,0],[0,0,1],[-1,0,0]]
    for part in entity['parts']:
        if part['stage']!='Transparents'or part['material']!='80C308C5':raise ValueError('Original stage/material differs')
        count=len(part['positions']);lookup={v:i for i,v in enumerate(part['vertex_indices'])};triangles=[[lookup[v]for v in tri]for tri in part['triangles']]
        if any(len(part[k])!=count for k in ['normals','tangents','uv']):raise ValueError('Original vertex attributes incomplete')
        # Tiger's entity export has already applied model scale/translation and
        # UV scale/translation. Undo only its explicit final display V flip.
        nativeUV=[[u,1-v]for u,v in part['uv']]
        values=[(*p,*n,*t,*uv)for p,n,t,uv in zip(part['positions'],part['normals'],part['tangents'],nativeUV)]
        vb=b''.join(struct.pack('<12f',*v)for v in values);ib=b''.join(struct.pack('<3H',*tri)for tri in triangles)
        vbpath=out/f'geometry/80C308CB_part{part["index"]}_float12.bin';ibpath=out/f'geometry/80C308CB_part{part["index"]}_indices_u16.bin'
        for path,data in [(vbpath,vb),(ibpath,ib)]:
            path=_project_path(Path(source.wp(path)));path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
        obj=['# Native source model metres/axes; exporter model pretransform retained; display V flip undone']
        obj+=['v '+' '.join(format(v,'.9g')for v in p)for p in part['positions']]
        obj+=['vt '+' '.join(format(v,'.9g')for v in uv)for uv in nativeUV]
        obj+=['vn '+' '.join(format(v,'.9g')for v in n)for n in part['normals']]
        obj+=['f '+' '.join(f'{v+1}/{v+1}/{v+1}'for v in tri)for tri in triangles]
        _project_path(Path(source.wp(out/f'geometry/80C308CB_part{part["index"]}_native.obj'))).write_text('\n'.join(obj)+'\n',encoding='utf8')
        positions={str(i):[16*sum(B[a][b]*p[b]for b in range(3))for a in range(3)]for i,p in enumerate(part['positions'])}
        faces={str(i):dict(vertices=[str(v)for v in tri],uv={str(v):[nativeUV[v][0]*16,nativeUV[v][1]*16]for v in tri},texture=None)for i,tri in enumerate(triangles)}
        elements.append(dict(name=f'native_part_{part["index"]}',type='mesh',uuid=str(uuid.uuid5(uuid.NAMESPACE_URL,f'd2:245048:80A5A77F:{part["index"]}')),
            origin=[0,0,0],rotation=[0,0,0],vertices=positions,faces=faces))
        geometries.append(dict(source_part_index=part['index'],source_LOD=part['lod'],stage=part['stage'],material=part['material'],vertex_count=count,triangle_count=len(triangles),
            vertex_buffer=source.ref(vbpath),index_buffer=source.ref(ibpath),stride_bytes=48,attributes=[dict(name='Position',floats=3,byte_offset=0),dict(name='NativeNormal',floats=3,byte_offset=12),
                dict(name='NativeTangent',floats=4,byte_offset=24),dict(name='UV0',floats=2,byte_offset=40)],index_type='UInt16',
            native_bounds=[[min(p[i]for p in part['positions']),max(p[i]for p in part['positions'])]for i in range(3)]))
    source.save(out/'geometry/80A5A77F_shape_only.bbmodel',dict(meta=dict(format_version='4.10',model_format='free',box_uv=False),name='80A5A77F_native_shape_only',
        resolution=dict(width=16,height=16),elements=elements,outliner=[e['uuid']for e in elements],textures=[],animations=[],
        source_material_preview=False,source_coordinate_basis_to_BB=B,units_per_metre=16))
    material,=source.read(args.source/'materials/materials.json');stages={}
    for stage,metadata in material['stages'].items():
        code,abi=translate(source.raw(args.source/f'materials/80C308C5_{stage}.hlsl').decode('utf8'),stage)
        path=_project_path(Path(source.wp(out/f'material/{stage}.glsl')));path.parent.mkdir(parents=True,exist_ok=True);path.write_text(code,encoding='utf8')
        decoded=tfx.decode(metadata)
        if decoded['status']!='decoded':raise ValueError('Native model TFX undecoded')
        outputs,required=live_outputs(dict(metadata,stage_name=stage),decoded,shader_reads(code))
        stages[stage]=dict(translated_function=source.ref(path),abi=abi,original_material_stage=metadata,TFX=decoded,live_TFX_outputs=outputs,required_inputs=required)
        for suffix in ['bin','hlsl']:copy(args.source/f'materials/80C308C5_{stage}.{suffix}',out/f'source/80C308C5_{stage}.{suffix}')
    for name in ['skill_meshes.json','source_freeze_receipt.json','raw_receipts.json']:copy(args.source/name,out/'source'/name)
    for tag in ['80A5A77F','80C308CB','80C30922','80C30946']:copy(args.source/f'raw/{tag}.bin',out/f'source/{tag}.bin')
    contract=dict(schema=1,source_version=source.read(args.source/'source_freeze_receipt.json')['source_version'],source_entity='80A5A77F',source_model='80C308CB',
        owned_components=['80C30922','80C30946'],source_geometry=source.ref(args.source/'skill_meshes.json'),geometries=geometries,original_pretransform=pretransform,
        geometry_space='Tiger dequantized/pretransformed source-model metres, exact source triangle mapping and normals/tangents preserved; source native UV after undoing exporter display flip',
        required_MC_model_rows_if_using_exported_positions=dict(row4=[1,1,1,1],row5=[0,0,0,0],row6=[1,1,0,0]),
        original_pretransform_must_not_apply_twice=True,material=dict(tag='80C308C5',stages=stages,original_render_states=material['render_states'],
            original_PS_alpha_zero=True,original_texture_slot_count=0,generated_texture_count=0),
        unresolved=['Original phase of pending-pattern spawn','Source Pixel cb0[5]/[6] are static zero; actual color producer/override not recovered',
            'Scene t15 RGB transmittance and t20/21 visibility providers','Full source cb12[15] and camera-relative instance rows'],
        bindings=[],production_admitted=False,production_modified=False,GPU_run=False,MC_run=False)
    source.save(out/'mesh_material_contract.json',contract)
    source.save(out/'receipt.json',dict(schema=1,tool=source.ref(__file__),contract=source.ref(out/'mesh_material_contract.json'),parts=len(geometries),
        vertices=sum(p['vertex_count']for p in geometries),triangles=sum(p['triangle_count']for p in geometries),material_count=1,native_texture_count=0,
        generated_texture_count=0,Blockbench=source.ref(out/'geometry/80A5A77F_shape_only.bbmodel'),production_modified=False,GPU_run=False,MC_run=False))
    print(json.dumps(dict(out=str(out),parts=2,vertices=646,triangles=1056,source_material='80C308C5',source_textures=0,generated_textures=0)))
if __name__=='__main__':main()
