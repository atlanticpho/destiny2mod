"""Refresh one admitted source vertex family against preserved production geometry.

This narrow current-chain operation does not export animations or overwrite a
model. It requires fresh material/entity/model bytes, a current package identity,
and a separately resolved selected-owner scope; unknown inputs are rejected.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import math
import struct
from pathlib import Path
from source_motion import read, write, sha
from source_render_globals import package_identity
from source_vertex_deform import map_mesh
from source_emissive_mask import DEFORM, X_DEFORM, PROGRAMS
from reticle_material import decode, vector
from inspect_clips import array


def build(current, lens_path, geometry_path, scope_path, entity, material, scale):
    current=_project_path(Path(current));lens_path=_project_path(Path(lens_path));geometry_path=_project_path(Path(geometry_path))
    version=read(current/'source_version.json')
    if version!=package_identity(version['game_directory']):
        raise ValueError('Current package identity changed; refresh source first')
    lens=read(lens_path);layers=[l for l in lens['layers'] if l['material']==material]
    if len(layers)!=1:raise ValueError('Unique existing material layer required')
    layer=layers[0]
    if layer.get('program')!='d2_emissive_mask_v1' or not math.isfinite(scale) or not 0<scale<1024:
        raise ValueError('Existing source emissive family / MC scale required')
    source=[m for m in read(current/'materials/materials.json') if m['material']==material]
    if len(source)!=1:raise ValueError('Unique current material required')
    source=source[0];folder=current/'materials'
    pixel=sha((folder/f'{material}_Pixel.bin').read_bytes())
    vertex=sha((folder/f'{material}_Vertex.bin').read_bytes())
    if pixel not in PROGRAMS or PROGRAMS[pixel][0]!=vertex or vertex not in (DEFORM,X_DEFORM):
        raise ValueError('Unverified current colour-clamp program pair')
    vs=source['stages']['Vertex'];vm=decode(dict(vs,tfx_bytecode=vs['bytecode']))
    xaxis=vertex==X_DEFORM;expected={'0','3','5'} if xaxis else {'1','3'}
    if vm['status']!='decoded' or set(vm['outputs'])!=expected:
        raise ValueError('Unverified current vertex TFX outputs')
    if any(i['kind']!='object_channel' for i in vm['inputs']):raise ValueError('Unbound vertex extern')
    keys={i['key'] for i in vm['inputs']};scope=read(scope_path)
    if scope.get('schema')!=1 or set(scope['bindings'])!=keys or scope.get('native_handles_recovered') or scope.get('native_cross_object_order_verified'):
        raise ValueError('Exact MC selected-owner exports required')
    objects={o['id']:o for o in scope['objects']}
    for binding in scope['bindings'].values():
        if binding['object'] not in objects or objects[binding['object']]['owner']!=entity:
            raise ValueError('Material input scope owner mismatch')
    rows=[r for r in read(current/'entity_models.json') if r['entity']==entity]
    if len(rows)!=1:raise ValueError('Unique current entity required')
    row=rows[0];parts=[p for p in row['parts'] if p['material']==material]
    if len(parts)!=1:raise ValueError('Unique current source part required')
    part=parts[0];geometry=read(geometry_path)['minecraft:geometry'][0]
    bones={b['name']:b for b in geometry['bones'] if b['name'] in layer['bones']}
    if set(bones)!=set(layer['bones']):raise ValueError('Missing preserved mesh')
    model=current/'raw'/f"{row['model']}.bin";raw=model.read_bytes()
    if sha(raw)!=read(model.with_suffix('.json'))['sha256'].lower():raise ValueError('Current raw model SHA')
    meshes=array(raw,16,128)
    if not meshes or struct.unpack_from('<I',raw,meshes[0]-8)[0]!=0x80806EC5:raise ValueError('Current model mesh schema')
    mapped={};streams=[]
    for name,bone in bones.items():
        identity=bone.get('source_part',{})
        if any(identity.get(k)!=v for k,v in dict(entity=entity,material=material,part=part['index'],stage=part['stage'],model=row['model']).items()):
            raise ValueError('Preserved/source mesh identity mismatch')
        index=identity['mesh']
        if not 0<=index<len(meshes):raise ValueError('Current source mesh index')
        colour=struct.unpack_from('<I',raw,meshes[index]+20)[0]
        if colour==0xffffffff:raise ValueError('Current colour stream absent')
        if bone['poly_mesh'].get('skinning'):raise ValueError('Source pre-skin displacement requires a GPU skin admission')
        mapped[name]=map_mesh(part,bone,scale,layer['uv_transform'])
        streams.append(dict(bone=name,model=row['model'],mesh=index,colour_buffer=f'{colour:08X}',field='mesh +0x14 / VS t0',vertices=len(mapped[name]['colours'])))
    cb=[vector(v) for v in vs['cbuffer']]
    if len(cb)!=(7 if xaxis else 5) or any(v<0 for i in ((2,4,6) if xaxis else (2,4)) for v in cb[i][:3]):
        raise ValueError('Current source clamp bounds')
    # Refresh this family's pixel constants from the same source extraction;
    # retain the user's texture/geometry resources and layer eligibility.
    from source_material_inputs import compile_outputs
    ps=source['stages']['Pixel'];psvm=decode(dict(ps,tfx_bytecode=ps['bytecode']))
    _,length,indices=PROGRAMS[pixel]
    if len(ps['cbuffer'])!=length:raise ValueError('Current emissive pixel constants')
    curves,times,objects,unresolved=compile_outputs(psvm,ps['cbuffer'],dict(enumerate(indices,6)))
    if unresolved:raise ValueError('Unbound emissive pixel input')
    layer.update(dynamic_constants=curves,time_constants=times,object_constants=objects)
    layer['vertex_deformation']=dict(program='colour_x_clamp_v1' if xaxis else 'colour_clamp_v1',constants=cb,
        expressions={k:v['expression'] for k,v in vm['outputs'].items()},neutral_inputs={},units_per_metre=scale,meshes=mapped,
        input_policy='Selected-owner namespace outputs with original local interpolation; MC 60 Hz cross-object schedule')
    layer['object_scope']=scope
    evidence=dict(source_version=version,source_files={str(p):sha(p.read_bytes()) for p in [current/'entity_models.json',model,model.with_suffix('.json'),folder/'materials.json',folder/f'{material}_Pixel.bin',folder/f'{material}_Vertex.bin',_project_path(Path(scope_path))]},
        production_before={str(p):sha(p.read_bytes()) for p in (lens_path,geometry_path)},material=material,entity=entity,
        pixel_sha256=pixel,vertex_sha256=vertex,vertex_tfx=vm,pixel_tfx=psvm,streams=streams,
        mapping='Complete current indexed topology and all attributes, then original corner dedup; no model edits',
        adapter=dict(model_units_per_metre=scale,scope='unique selected-owner namespace, original rise/fall; MC ADS fraction and 60 Hz clock'),
        remaining=['Native object handles and cross-object order', 'Original live continuous ADS producer timing', 'No full MATERIAL-06 closure'])
    return lens,evidence


def main():
    p=argparse.ArgumentParser();p.add_argument('--current',required=True);p.add_argument('--lens',required=True)
    p.add_argument('--geometry',required=True);p.add_argument('--scope',required=True);p.add_argument('--entity',required=True)
    p.add_argument('--material',required=True);p.add_argument('--units-per-metre',type=float,required=True);p.add_argument('--output',required=True)
    a=p.parse_args();result,evidence=build(a.current,a.lens,a.geometry,a.scope,a.entity,a.material,a.units_per_metre)
    out=_project_path(Path(a.output));write(out,result);evidence['candidate_sha256']=sha(out.read_bytes());write(out.with_suffix('.receipt.json'),evidence)
    print(json.dumps(dict(status='CANDIDATE',output=str(out),sha256=evidence['candidate_sha256'],vertices=sum(x['vertices']for x in evidence['streams']))))


if __name__=='__main__':main()
