"""Verify the held prop against its own original C34258 indexed source mesh.

Development geometry/material-selection evidence; does not claim native held
Work5 selection, native grip recovery, visual completion or user acceptance.
"""
import argparse,hashlib,json,math,struct
from pathlib import Path

ROOT=Path(__file__).resolve().parents[1]
ASSETS=ROOT/'src/main/resources/assets/destiny2mod'
CONTRACT=ROOT/'src/main/resources/data/destiny2mod/native_throwing_hammer_held_material.json'

def pin(path):
    blob=path.read_bytes();return dict(path=str(path.relative_to(ROOT)).replace('\\','/'),bytes=len(blob),sha256=hashlib.sha256(blob).hexdigest())

def derive():
    bundle=ASSETS/'native_skills/throwing_hammer_full/source_run1'
    model_path=bundle/'model/80c34258.json';model=json.loads(model_path.read_text(encoding='utf-8'))
    vb_path=bundle/'model_buffer/80c38b82_payload.bin';ib_path=bundle/'model_buffer/80c38b86_payload.bin'
    held_path=ASSETS/'skill_meshes/throwing_hammer_shared_default.json'
    assert pin(vb_path)['sha256']=='36963119e381ce82d5b48017edcd3be882affe2971ac1e4874964bcfa296ee2e'
    assert pin(ib_path)['sha256']=='e3afeefd4dbdd5c1866ccab07374416cfe78976ca7985da67755c3a327d9f1be'
    assert pin(held_path)['sha256']=='010b6bcceb753c6807d4978e075d5182f964d4fb0875b5ee35acc2ba82280e1b'
    base=next(p for p in model['meshes'][0]['parts']if p['render_stage']==0 and p['lod']=='GripStock0')
    assert (base['index_count'],base['index_offset'],base['material'])==(3282,0,'80C34252')
    ids=struct.unpack_from('<3282H',ib_path.read_bytes());used=list(dict.fromkeys(ids));vb=vb_path.read_bytes()
    prop=json.loads(held_path.read_text(encoding='utf-8'))['minecraft:geometry'][0]['bones']
    assert len(prop)==1 and prop[0].get('pivot')==[0,0,0] and not prop[0].get('rotation') and not prop[0].get('parent')
    prop=prop[0]['poly_mesh'];assert len(used)==len(prop['positions'])==816
    scale=model['source_model_scale'];translation=model['source_model_translation'];errors=[]
    for source_index,actual in zip(used,prop['positions']):
        packed=struct.unpack_from('<4h',vb,source_index*24)
        source=[max(packed[i]/32767.,-1.)*scale[i]+translation[i]for i in range(3)]
        expected=[16*source[1],16*source[2],-16*source[0]]
        errors.extend(abs(a-b)for a,b in zip(expected,actual))
    assert max(errors)<3.4e-7
    remap={index:i for i,index in enumerate(used)}
    expected=[remap[index]for index in ids]
    actual=[corner[0]for face in prop['polys']for corner in face]
    assert expected==actual and len(prop['polys'])==1094
    catalog=json.loads((ASSETS/'native_skills/throwing_hammer_full/source_run2/catalog.json').read_text(encoding='utf-8'))
    required={'80C34252','80C3424B','80C34254','80C38BB9'}
    stages={(r['material'],r['stage']):r for r in catalog['stages']if r['material'] in required}
    assert set(stages)=={(m,s)for m in required for s in ['Vertex','Pixel']}
    inputs={m:sorted({json.dumps(i,sort_keys=True)for s in ['Vertex','Pixel']for i in stages[(m,s)].get('TFX',{}).get('inputs',[])})for m in sorted(required)}
    work5=json.loads((bundle/'parameter/policy.json').read_text(encoding='utf-8'))['work5']
    assert (work5['sequence'],work5['work'],work5['offset'])==('80C34281',5,7848)
    assert work5['strength']['expression']==dict(op='constant',value=[1.,1.,1.,1.])
    return dict(schema=1,inventory_hash=852252789,source_model='80C34258',
        original_model_sha256=model['model_sha256'],source_geometry=[pin(model_path),pin(vb_path),pin(ib_path)],
        held_geometry=pin(held_path),indexed_vertices=816,triangles=1094,maximum_error_bedrock_pixels=max(errors),
        source_local_to_bedrock='16 * (sourceY,sourceZ,-sourceX)',
        source_local_to_runtime_held_local_blocks='(sourceY,-sourceZ,-sourceX) / NativeSkillMetric.SOURCE_UNITS_PER_BLOCK',
        source_local_to_held_local_rotation_rows=[[0,1,0],[0,0,-1],[-1,0,0]],
        native_affine='P * actualHeldMcLinear * R; translation=space.positionFromMc(actualMcTranslation+actualCameraOrigin); P(MCx,MCy,MCz)=(MCx,-MCz,MCy)',
        decompression_and_uv='Source cb1 rows4..6 retained exactly; held capture only replaces rows0..3',
        base_materials=['80C34252','80C3424B','80C34254'],additional_material='80C38BB9',actual_material_inputs=inputs,
        held_selection=dict(policy='MC_USER_REQUESTED_MATCH_NATIVE_THROWN_HAMMER_FIRE_STATE',source_work5=work5,
            native_cast_D91C60_has_Work5=False,extern44_index1=1,
            channel4474A41E=dict(value=0,policy='MC_PRE_RELEASE_REST_AGE_NORMALIZED',native_producer_recovered=False)),
        preserved=['actual accepted hand/prop pose','current grip adapter','shared source metric','original actions and timing','all original buffers/materials/textures'],
        boundaries=['This adds the user-requested native model/material state to MC held presentation; it does not claim native held Work5 dispatch.',
            'The original live 4474A41E producer remains unresolved; held pre-release zero is the existing explicit MC policy.',
            'Same-frame actual first/third-person projection and depth are required; a cached wrist or fake prop is not admitted.',
            'Geometry equality and shader closure do not establish visible success or user acceptance.'])

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--write-contract',action='store_true');a=p.parse_args()
    value=derive();blob=(json.dumps(value,ensure_ascii=False,indent=2)+'\n').encode('utf-8')
    if a.write_contract:CONTRACT.write_bytes(blob)
    assert CONTRACT.read_bytes()==blob
    print(json.dumps(dict(status='PASS_DEVELOPMENT_GEOMETRY_AND_MATERIAL_SELECTION',contract=pin(CONTRACT),vertices=value['indexed_vertices'],triangles=value['triangles'],max_error_px=value['maximum_error_bedrock_pixels'],visual_acceptance=False)))
if __name__=='__main__':main()
