"""Authenticate and stage Burning Maul's own main-view model and material math.

Only selected LOD0 parts are certified. Source POSITION.w values elsewhere in
the model do not authorize additional bones. Unknown 96B4D901 is left required;
this tool never substitutes a zero, budget fraction, or guessed attack flag.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, copy, hashlib, json, re, struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base

ROOT=base.ROOT
S=_project_path(Path('E:/A2/solar_burning_maul_20261018_run1'))
P=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
PREFIX='native_skills/burning_maul_held/source_run1/'
ITEM=2747500760

def enc(value): return json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n'
def save(path,value):
    path=_project_path(Path(path));path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(value if isinstance(value,str) else enc(value),encoding='utf8',newline='\n')
def checked(ref):
    path=_project_path(Path(ref['path']));b=path.read_bytes()
    assert len(b)==ref['bytes'] and hashlib.sha256(b).hexdigest()==ref['sha256'],path
    return b
def catalogs():
    result=[]
    for stem in ('NativeSolarSourceAssetPins','NativeThrowingHammerSourceAssetPins'):
        pin=_project_path(ROOT/f'src/main/java/com/atlanticpho/destiny2mod/client/render/{stem}.java')
        text=pin.read_text('utf8');loc=re.search(r'CATALOG\s*=\s*"destiny2mod:([^\"]+)"',text)[1]
        sha=re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"',text)[1];b=(P/loc).read_bytes()
        assert hashlib.sha256(b).hexdigest()==sha,pin
        result.append((stem,sha,json.loads(b)))
    return result

def build(verify=False,install=False):
    known=catalogs();used=set();files={}
    def provided(kind,tag):
        for i,(_,_,cat) in enumerate(known):
            if tag in cat.get(kind,{}):used.add(i);return True
        return False
    def store(name,data):
        if isinstance(data,str):data=data.encode('utf8')
        name=name.lower();assert name not in files or files[name]==data,name
        files[name]=data
        return dict(resource='destiny2mod:'+PREFIX+name,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
    conversion=base.read(S/'model_converted_root1/stages.json')
    assert conversion['stage_count']==conversion['converted']==6 and not conversion['errors']
    stages=[]
    for row in conversion['rows']:
        checked(row['source_DXBC']);checked(row['translated_body'])
        stages.append(dict(material=row['material'],stage=row['stage'],material_stage=row['material_stage'],
            TFX=row['TFX'],ABI=row['ABI'],original_metadata=row['original_metadata'],source_DXBC=row['source_DXBC'],
            body_sha256=row['translated_body']['sha256'],exact_material_bits_present=True,
            wrapper=store(f'shader/{row["material"]}_{row["stage"]}.glsl',checked(row['wrapper']))))
    exported=base.read(S/'model_buffers_root1/complete_model_buffers.json')
    assert len(exported['models'])==1
    model=copy.deepcopy(exported['models'][0]);assert model['model']=='80C3B392' and len(model['meshes'])==1
    source=_project_path(Path(model['original_model'])).read_bytes();assert hashlib.sha256(source).hexdigest()==model['model_sha256']
    model.update(source=store('model/80C3B392_source.bin',source),source_model_scale=list(struct.unpack_from('<4f',source,80)),
        source_model_translation=list(struct.unpack_from('<4f',source,96)),source_UV_transform=list(struct.unpack_from('<4f',source,112)))
    models={'80C3B392':store('model/80C3B392.json',enc(model))};buffers={};raw={}
    for row in exported['buffers']:
        h=_project_path(Path(row['header'])).read_bytes();b=_project_path(Path(row['payload'])).read_bytes()
        assert hashlib.sha256(h).hexdigest()==row['header_sha256'] and hashlib.sha256(b).hexdigest()==row['payload_sha256']
        raw[row['tag']]=b
        if provided('model_buffers',row['tag']):continue
        buffers[row['tag']]=dict(stride=row['stride'] or 0,header=store(f'model_buffer/{row["tag"]}_header.bin',h),
            payload=store(f'model_buffer/{row["tag"]}_payload.bin',b))
    mesh=model['meshes'][0]
    assert mesh['buffers']==[dict(tag=t,role=r)for t,r in [('80C2F272','vertex0'),('80C2F275','vertex1'),('80C2F277','indices'),('80C3A649','single_pass_skinning')]]
    vb=raw['80C2F272'];ib=raw['80C2F277'];assert len(vb)==4137*24 and raw['80C3A649']==b'\xff'*4
    indices=struct.unpack('<'+'H'*(len(ib)//2),ib);parts=[]
    for row in mesh['parts']:
        if row['lod']!='MainGeom0' or row['render_stage'] not in (0,7):continue
        actual=[v for v in indices[row['index_offset']:row['index_offset']+row['index_count']] if v!=65535]
        assert actual and all(v<4137 and struct.unpack_from('<h',vb,24*v+6)[0]==0 for v in actual)
        parts.append(dict(part=row['part'],material=row['material'],stage=row['render_stage'],index_offset=row['index_offset'],
            index_count=row['index_count'],non_restart_indices=len(actual),unique_vertices=len(set(actual)),all_selected_position_w_zero=True))
    assert [(r['part'],r['material'],r['stage'])for r in parts]==[(0,'80C3B38E',0),(8,'80C3B38B',7),(12,'80C3B38F',7)]
    expected={'80C3B38E':'b2125e3c0fa292771f6fef8ac943f58b973777828ee1ab7853de7a0375016482',
        '80C3B38B':'7eb9932e1f8252e9c3a53b5b67231b4ee6b90ab96028195ebd96a6c15c6d8b18',
        '80C3B38F':'7eb9932e1f8252e9c3a53b5b67231b4ee6b90ab96028195ebd96a6c15c6d8b18'}
    for tag,sha in expected.items():
        row=next(r for r in stages if r['material']==tag and r['stage']=='Vertex')
        assert row['source_DXBC']['sha256']==sha and row['ABI']['cbuffers']['C_cb1']==24
        instructions=[x['source']for x in row['ABI']['original_instructions']]
        for op in ('mul r0.x, v0.w, l(0x46fffe33)','ftoi r0.x, r0.x','ige r0.z, r0.y, l(0x00000800)','mov r4.xyz, cb1[r1.x + 8].xyzx'):assert op in instructions,(tag,op)
    original=base.read(base.SK/'remaining_actions_mesh_20261012/mesh/converted_run1/burning_maul_source.json')
    params={}
    held=dict(item=ITEM,model='80C3B392',source_actor='80C2F2E9',source_frame=original,selected_parts=parts,
        policy='EXACT_MAUL_SELECTED_BONE0_WITH_ACTUAL_MC_HELD_CAMERA_RELATIVE_AFFINE',vertex_buffer='80C2F272',
        vertex_stride=24,vertex_count=4137,position_w_offset=6,bone=0,bone_rows=[8,9,10],
        whole_model_all_position_w_zero=False,only_selected_parts_certified=True,
        required_named_inputs={'80C3B38F':['96B4D901']},unknown_input_fallback=False,
        native_live_palette_recovered=False,native_held_factory_recovered=False,
        native_skeletal_animation_recovered=False,visual_acceptance_passed=False)
    params['burning_maul_held_model']=store('parameter/held_model.json',enc(held))
    textures={};upload=base.read(S/'model_texture_upload_root1/report.json')
    for original_row in upload['rows']:
        row=copy.deepcopy(original_row);tag=row['tag']
        if provided('textures',tag):continue
        assert row['all_original_mips_preserved'] and not row['generated_mips'] and row['no_vertical_flip']
        header=checked(row['source_header']);checked(row['original_native_payload']);payload=checked(row['upload_payload'])
        row['source_header_payload']=store(f'texture/{tag}_header.bin',header)
        row['upload_payload']=store(f'texture/{tag}.bin',payload);textures[tag]=row
    assert set(textures)=={'80C2F2EA','80C2F2EC','80C2F2EF','80A68326','80D8A1BB'}
    deps={known[i][0]:known[i][1]for i in sorted(used)}
    cat=dict(item=ITEM,format=1,stages=stages,CPU={},particles=[],parameters=params,textures=textures,models=models,
        model_buffers=buffers,skeletons={},scene={},dependencies=deps,source_only=True,runtime_admitted=True,
        whole_skill_test_allowed=False,visual_acceptance_passed=False,
        scope='Own Maul held main-view model. Native factory and 96B4D901 remain required proof boundaries; no guessed source value.')
    content=enc(cat);store('catalog.json',content)
    out=S/'runtime_assets'/PREFIX
    for name,data in files.items():
        path=out/name
        if verify:assert path.read_bytes()==data,path
        elif path.exists():assert path.read_bytes()==data,('Immutable source bundle',path)
        else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
    sha=hashlib.sha256(content.encode('utf8')).hexdigest()
    pin='''package com.atlanticpho.destiny2mod.client.render;
/** Own selected Maul main-view surfaces; native factory/input closure is separate. */
final class NativeBurningMaulHeldSourceAssetPins {
 static final String CATALOG="destiny2mod:%scatalog.json";
 static final String SHA256="%s";
 static final boolean RUNTIME_ADMITTED=true;
 private NativeBurningMaulHeldSourceAssetPins(){}
}
'''%(PREFIX,sha)
    save(S/'stagedJava/NativeBurningMaulHeldSourceAssetPins.java',pin)
    if install:
        for name,data in files.items():
            path=P/PREFIX/name
            if path.exists():assert path.read_bytes()==data,('Immutable installed source bundle',path)
            else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
        (_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeBurningMaulHeldSourceAssetPins.java')).write_text(pin,encoding='utf8',newline='\n')
    receipt=dict(item=ITEM,catalog_sha256=sha,files=len(files),selected_parts=parts,stages=len(stages),textures=len(textures),
        dependencies=deps,source_bundle=str(out),unknown_input_substituted=False,whole_skill_complete=False,tool=base.ref(__file__))
    save(S/'held_bundle_receipt.json',receipt);print(dict(item=ITEM,files=len(files),stages=6,textures=len(textures),catalog_sha256=sha))

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--verify',action='store_true');p.add_argument('--install',action='store_true')
    a=p.parse_args();build(a.verify,a.install)
