"""Publish the original ungated Well BDCA Work5 caster surfaces.

The original Work durations, stage7/stage8 materials and strength are retained.
MC supplies one actual posed caster skin, not a fabricated persistent field.
"""
import argparse,hashlib,json,re,struct,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[3];ASSETS=ROOT/'src/main/resources/assets/destiny2mod';PREFIX='native_skills/well/bdca_source/'
sys.path[:0]=[str(ROOT/'tools/weapon_pipeline'),str(ROOT/'tools/destiny_skill_assets/latest')]
from hud_transition import decode_scalar_curve
def read(p):return json.loads(p.read_text('utf-8-sig'))
def enc(v):return (json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf-8')
def sha(v):return hashlib.sha256(v).hexdigest()
def publish(source,inputs,converted,out):
    binary=source.read_bytes()
    if sha(binary)!='db34f305fb00a4361d86af94e8766670ef6c2f2c4785eccb5e6a89b1bb2a50d4':raise ValueError('Different Well sequence')
    own=ASSETS/PREFIX;catalog=read(own/'catalog.json');timeline=read(own/'parameter/particles_timeline.json');sequence=timeline['sequences'][0]
    rows=[]
    for index,tag,duration,materials in [(0,'80A5A8A3',1.487197995185852,[(7,'80A5A89E')]),(4,'80C2F5F6',.4620000123977661,[(7,'80C2F5F1'),(8,'80C36A7B')])]:
        work=sequence['works'][index];at=work['offset'];raw=(inputs/(tag+'.bin')).read_bytes()
        if work['kind']!=5 or work['configured_duration_range']!=[duration,duration] or struct.unpack_from('<I',binary,at+36)[0]!=int(tag,16):raise ValueError('Different original Work5')
        for stage,material in materials:
            slot=struct.unpack_from('<h',raw,0x10+stage*2)[0]
            if slot<0 or struct.unpack_from('<I',raw,0xB0+slot*4)[0]!=int(material,16):raise ValueError('Different original stage selector')
        rows.append(dict(work=index,kind=5,offset=at,override=tag,original_work=binary[at:at+528].hex(),original_override=raw.hex(),
            configured_duration_seconds=duration,materials=[dict(stage=s,material=m)for s,m in materials],
            strength=decode_scalar_curve(binary,at+0x50,'latest',input_names=['age','bound'])))
    params=dict(sequence='80C3BDCA',works=rows,MC_binding='Actual posed paid caster skin/hand captured by shared MC mesh consumer; original Work clocks and shaders unchanged',native_persistent_field_restored=False)
    def store(name,data):
        if not isinstance(data,bytes):data=enc(data)
        name=name.lower();p=own/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data)
        return dict(resource='destiny2mod:'+PREFIX+name,bytes=len(data),sha256=sha(data))
    conversion=read(converted/'stages.json')
    if conversion['errors'] or conversion['converted']!=4:raise ValueError('Incomplete original Work5 shaders')
    for row in conversion['rows']:
        if any(r['material']==row['material'] and r['stage']==row['stage'] for r in catalog['stages']):raise ValueError('Duplicate owned Work5 shader')
        wrapper=Path(row['wrapper']['path']).read_bytes()
        if sha(wrapper)!=row['wrapper']['sha256']:raise ValueError('Changed original translated wrapper')
        catalog['stages'].append(dict(material=row['material'],stage=row['stage'],material_stage=row['material_stage'],TFX=row['TFX'],ABI=row['ABI'],
            original_metadata=row['original_metadata'],source_DXBC=row['source_DXBC'],body_sha256=row['translated_body']['sha256'],exact_material_bits_present=True,
            wrapper=store('shader/'+row['material']+'_'+row['stage']+'.glsl',wrapper)))
    solar=read(ASSETS/'native_skills/solar_full/source_run12/catalog.json')
    if {t['tag'] for r in conversion['rows'] for t in r['material_stage']['textures']}-set(solar['textures']):raise ValueError('Unowned Work5 texture')
    maul=ASSETS/'native_skills/burning_maul_cast/source_run2/catalog.json'
    if not any(r['material']=='80C36A7B' for r in read(maul)['stages']):raise ValueError('Missing exact shared stage8')
    catalog['dependencies']['NativeBurningMaulSourceAssetPins']=sha(maul.read_bytes())
    sequence['groups'][2]['children']=[3<<16,(1<<16)|1]
    sequence['groups'][3]['children']=[1]
    sequence['groups'][4]['children']=[(i<<16)|1 for i in [2,3,4,5,6]]
    catalog['parameters']['well_bdca_body_overlays']=store('parameter/body_overlays.json',params)
    catalog['parameters']['well_bdca_particles_timeline']=store('parameter/particles_timeline.json',timeline)
    admission=read(own/'parameter/admission.json');admission['selected_work5']=[0,4];admission['Work5_original_durations_and_materials']=True
    admission['body_overlay_host_binding']=params['MC_binding'];catalog['parameters']['well_bdca_admission']=store('parameter/admission.json',admission)
    payload=enc(catalog);(own/'catalog.json').write_bytes(payload)
    pin=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeWellBdcaSourceAssetPins.java';pin.write_text(re.sub(r'SHA256="[a-f0-9]{64}"','SHA256="'+sha(payload)+'"',pin.read_text('utf-8')),'utf-8')
    out.mkdir(parents=True,exist_ok=True);(out/'installation.json').write_bytes(enc(dict(catalog_sha256=sha(payload),works=[0,4],own_shader_stages=4,reused_textures=3,reused_stage8='80C36A7B',MC_run=False,visual_acceptance=False)))
    print('WELL_BDCA_BODY',sha(payload),flush=True)
if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--source',type=Path,required=True);p.add_argument('--inputs',type=Path,required=True);p.add_argument('--converted',type=Path,required=True);p.add_argument('--out',type=Path,required=True);a=p.parse_args();publish(a.source,a.inputs,a.converted,a.out)
