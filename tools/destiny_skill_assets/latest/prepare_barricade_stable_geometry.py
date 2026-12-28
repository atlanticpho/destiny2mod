"""Export the actual stable LOD0 render triangles for an explicit MC collider.

This is not an original physics-mesh claim. Original PS alpha/visibility and
the animated additional surface remain visual; collision uses the stable face.
"""
import argparse
import hashlib
import json
import re
import struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base

ASSETS=base.ROOT/'src/main/resources/assets/destiny2mod'
JAVA=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod'
DEST=base.ROOT/'src/main/resources/data/destiny2mod/native_barricade_stable_geometry.json'
SPECS=((2495523340,'80C33336','80C330FC'),
       (2495523341,'80C32F12','80C32F08'))

def digest(raw):return hashlib.sha256(raw).hexdigest()
def read_resource(row):
    raw=(ASSETS/row['resource'].split(':',1)[1]).read_bytes()
    assert len(raw)==row['bytes']and digest(raw)==row['sha256']
    return raw
def f32(value):return struct.unpack('<f',struct.pack('<f',value))[0]
def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--verify-current',action='store_true');args=parser.parse_args()
    text=(JAVA/'client/render/NativeBarricadeSourceAssetPins.java').read_text('utf8');resource=re.search(r'CATALOG\s*=\s*"destiny2mod:([^"]+)"',text)[1]
    catalog_bytes=(ASSETS/resource).read_bytes();catalog=json.loads(catalog_bytes)
    assert digest(catalog_bytes)==re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"',text)[1]
    all_catalogs=[]
    for path in sorted((JAVA/'client/render').glob('*SourceAssetPins.java')):
        text=path.read_text('utf8');match=re.search(r'CATALOG\s*=\s*"destiny2mod:([^"]+)"',text)
        if match:all_catalogs.append(json.loads((ASSETS/match[1]).read_bytes()))
    buffers={k:v for c in all_catalogs for k,v in c['model_buffers'].items()}
    presentation=(JAVA/'client/render/NativeBarricadePresentation.java').read_text('utf8')
    assert 'SOURCE_UNITS_PER_BLOCK=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK' in presentation
    assert 'localFit(' not in presentation,'A second nonuniform barricade fit would disagree with original geometry'
    surfaces=[]
    for inventory,tag,material in SPECS:
        model_ref=catalog['models'][tag];model=json.loads(read_resource(model_ref));assert len(model['meshes'])==1
        mesh=model['meshes'][0];assert mesh['input_layout_per_stage'][7]==7
        parts=[p for p in mesh['parts']if p['render_stage']==7 and p['material']==material and p['lod'].endswith('0')]
        assert len(parts)==1;part=parts[0];assert part['primitive_type']==3 and part['index_count']%3==0
        roles={r['role']:r['tag']for r in mesh['buffers']};vb_ref=buffers[roles['vertex0']];ib_ref=buffers[roles['indices']]
        assert vb_ref['stride']==24;vb=read_resource(vb_ref['payload']);ib=read_resource(ib_ref['payload'])
        indices=struct.unpack_from('<'+str(part['index_count'])+'H',ib,part['index_offset']*2);original_indices=sorted(set(indices));remap={v:i for i,v in enumerate(original_indices)};vertices=[]
        for index in original_indices:
            encoded=struct.unpack_from('<4h',vb,index*24)
            snorm=[max(-1.,v/32767.)for v in encoded[:3]]
            point=[snorm[k]*model['source_model_scale'][k]+model['source_model_translation'][k]for k in range(3)]
            # Preserve the source model origin, including its negative Z.
            # Java applies NativeSkillMetric once and the source X->MC
            # forward orientation. No width/height fit or ground lift.
            vertices.append([round(p,10)for p in point])
        triangles=[[remap[i]for i in indices[start:start+3]]for start in range(0,len(indices),3)]
        stage=next(r for r in catalog['stages']if r['material']==material and r['stage']=='Vertex')
        source_shader=Path(stage['source_DXBC']['path']);assert digest(source_shader.read_bytes())==stage['source_DXBC']['sha256']
        hlsl=source_shader.with_suffix('.hlsl').read_text('utf-8-sig')
        assert 'r0.xyz = v0.xyz * cb1[4].xyz + cb1[5].xyz;'in hlsl
        assert 'r1.xyz = r2.xyz + r1.xyz;'not in hlsl and 'r0.xyz = r1.xyz + r0.xyz;'not in hlsl
        surfaces.append(dict(inventory_hash=inventory,model=tag,stable_material=material,selected_part=part,
            model_source=model_ref,model_scale=model['source_model_scale'],model_translation=model['source_model_translation'],
            vertex0=dict(tag=roles['vertex0'],**vb_ref),indices=dict(tag=roles['indices'],**ib_ref),source_vertex_program=stage['source_DXBC'],translated_vertex_body_sha256=stage['body_sha256'],
            original_vertex_indices=original_indices,
            vertices_source=vertices,triangles=triangles,
            bounds_source=[[min(p[k]for p in vertices),max(p[k]for p in vertices)]for k in range(3)]))
    result=dict(schema=2,policy='MC_STABLE_RENDER_SURFACE',surfaces=surfaces,
        boundary='Explicit MC projectile and body-contact bridge on two stable original render surfaces. Not recovered native physics/collider data. Source PS alpha/visibility, transient vertex displacement on the other stage7 face, birth/fade and stage8 distortion remain visual; collider is the stable selected LOD0 indexed triangle surface throughout the paid MC construct lifetime. No slab/hand-drawn rally-height fallback for these two source-bound Solar entities.',
        decoding='Renderer layout7 POSITION0 is four GL_SHORT normalized values, stride24 offset0. xyz=max(-1,signed16/32767)*source_model_scale.xyz+source_model_translation.xyz. The selected stable VS has only this decompression and cb1 affine position transform; its scalar gate suppresses drawing, not mesh shape.',
        MC_axes='yaw0 MC local=NativeSkillMetric.blocks(sourceY,sourceZ,sourceX). Preserve the original local origin and proportions. Apply the existing BarricadeGeometry.world yaw convention. The common metric is read at runtime, never baked into this geometry.',
        numeric_bridge='CPU float64 decode and10decimal serialization; epsilon1e-6MC covers renderer float32 normalization/FMA rounding. Does not inflate AABB into collision. Double-sided nearest triangle for rays; exact triangle/AABB continuous SAT for body sweep.',
        native_physics_mesh_recovered=False,visual_acceptance_passed=False)
    data=(json.dumps(result,ensure_ascii=False,separators=(',',':'),allow_nan=False)+'\n').encode('utf8')
    if args.verify_current:assert DEST.read_bytes()==data,'Current MC geometry contract differs from original indexed source'
    else:DEST.write_bytes(data)
    print(dict(path=str(DEST),bytes=len(data),sha256=digest(data),surfaces=[dict(hash=s['inventory_hash'],vertices=len(s['vertices_source']),triangles=len(s['triangles']),bounds_source=s['bounds_source'])for s in surfaces],verify_current=args.verify_current))
if __name__=='__main__':main()
