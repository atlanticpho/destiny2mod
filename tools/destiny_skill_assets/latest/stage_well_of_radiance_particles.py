"""Publish the six original Well field Work4s and their exact scene inputs.

MC selects this original actor scene once at the accepted deployed field.
Its original Work clocks and particle tails are never stretched to field life.
"""
from __future__ import annotations
import argparse
import copy
import hashlib
import json
from pathlib import Path
import re
import struct
import prepare_solar_grenade_field_owner as base
from prepare_thermite_continuation import timeline, emitters
import solar_cpu_opcode_decoder as decoder
from hud_transition import decode_scalar_curve

ITEM=2274196887
PREFIX='native_skills/well/particle_scene/'
ASSETS=base.ROOT/'src/main/resources/assets/destiny2mod'
JAVA=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
PARTICLES=('80C3BDE5','80C3BDF3','80C3BE00','80C3BE02','80C3BE3D','80C3BE42')

def encoded(value):return (json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf8')
def sha(data):return hashlib.sha256(data).hexdigest()
def pinned(ref):
    data=base.raw(ref['path'])
    if len(data)!=ref['bytes'] or sha(data)!=ref['sha256']:raise ValueError('Changed source '+ref['path'])
    return data

def build(source,out,install=False):
    if out.exists():raise FileExistsError('Fresh Well particle publication required')
    files={}
    def store(name,data):
        if not isinstance(data,bytes):data=encoded(data)
        name=name.lower();files[name]=data
        return dict(resource='destiny2mod:'+PREFIX+name,bytes=len(data),sha256=sha(data))
    # Reuse only byte-identical resources already authenticated by a loaded
    # predecessor. Keeping one tag in two catalogs is an error at runtime.
    known={key:{} for key in ('CPU','particles','stages','textures')};owners={};dependencies={}
    loader=(JAVA/'NativeSolarSourceAssets.java').read_text('utf8')
    for path in JAVA.glob('*SourceAssetPins.java'):
        name=path.stem
        if name=='NativeWellOfRadianceParticleSourceAssetPins' or name not in loader:continue
        text=path.read_text('utf8');match=re.search(r'CATALOG\s*=\s*"destiny2mod:([^"]+)"',text)
        if not match:continue
        catalog_path=ASSETS/match[1]
        if not catalog_path.exists():continue
        data=catalog_path.read_bytes();catalog=json.loads(data)
        for kind in ('CPU','textures'):
            for tag,row in catalog.get(kind,{}).items():known[kind][tag]=row;owners[kind,tag]=(name,sha(data))
        for row in catalog.get('particles',[]):known['particles'][row['tag']]=row;owners['particles',row['tag']]=(name,sha(data))
        for row in catalog.get('stages',[]):
            key=(row['material'],row['stage']);known['stages'][key]=row;owners['stages',key]=(name,sha(data))
    def shared(kind,key):
        if key not in known[kind]:return None
        name,digest=owners[kind,key];dependencies[name]=digest;return known[kind][key]
    catalog=dict(item=ITEM,format=1,family='well_original_field_particles',stages=[],CPU={},particles=[],parameters={},textures={},models={},model_buffers={},skeletons={},scene={},
        source_only=True,runtime_admitted=True,whole_skill_test_allowed=False,dependencies=dependencies)
    cpu_tags=set()
    for tag in PARTICLES:
        data=(source/'particles/raw'/(tag+'.bin')).read_bytes()
        if len(data)!=72:raise ValueError('Original particle declaration differs')
        slots={str(at):f'{base.u32(data,at):08X}' for at in (0,8,12,20,24)};cpu_tags.add(slots['0'])
        old=shared('particles',tag)
        if old:
            if old['source']['sha256']!=sha(data):raise ValueError('Shared particle differs')
        else:catalog['particles'].append(dict(tag=tag,source=store('particle/'+tag+'.bin',data),slots=slots))
    for tag in sorted(cpu_tags):
        data=(source/'well-inputs/raw'/(tag+'.bin')).read_bytes();ast=decoder.decode(data)
        old=shared('CPU',tag)
        if old:
            if old['source']['sha256']!=sha(data):raise ValueError('Shared CPU differs')
        else:catalog['CPU'][tag]=dict(source=store('cpu/'+tag+'.bin',data),AST=store('cpu/'+tag+'.json',ast))
    conversions=[base.read(source/folder/'stages.json')for folder in ('well-converted','well-overlay-converted')]
    if any(c['errors']for c in conversions)or [c['converted']for c in conversions]!=[17,6]:raise ValueError('Incomplete original Well shader conversion')
    for row in [row for conversion in conversions for row in conversion['rows']]:
        key=(row['material'],row['stage']);old=shared('stages',key)
        if old:
            if old['body_sha256']!=row['translated_body']['sha256']:raise ValueError('Shared source shader differs')
        else:catalog['stages'].append(dict(material=row['material'],stage=row['stage'],material_stage=row['material_stage'],TFX=row['TFX'],ABI=row['ABI'],original_metadata=row['original_metadata'],source_DXBC=row['source_DXBC'],body_sha256=row['translated_body']['sha256'],exact_material_bits_present=True,wrapper=store('shader/'+row['material']+'_'+row['stage']+'.glsl',pinned(row['wrapper']))))
    for row in [row for folder in ('well-texture-upload','well-overlay-texture-upload') for row in base.read(source/folder/'report.json')['rows']]:
        tag=row['tag'];old=shared('textures',tag)
        if old:
            if old['upload_payload']['sha256']!=row['upload_payload']['sha256']:raise ValueError('Shared native texture differs')
        else:
            row=copy.deepcopy(row);row['upload_payload']=store('texture/'+tag+'.bin',pinned(row['upload_payload']));catalog['textures'][tag]=row
    sequence_path=source/'actors/components/raw/80C3BE47.bin';raw=sequence_path.read_bytes();nodes=base.sequence_nodes(raw)
    for node in nodes:
        if node['group']=='work':
            at=node['offset'];node.update(kind=raw[at+28],flags=f'{base.u32(raw,at+8):08X}',configured_delay_range=list(struct.unpack_from('<2f',raw,at+12)),configured_duration_range=list(struct.unpack_from('<2f',raw,at+20)))
    base.save(out/'source.json',dict(item=ITEM,format=1,phases=[dict(mc_phase='WELL_FIELD',wrapper='80C2F688',sequences=[dict(sequence='80C3BE47',source=base.ref(sequence_path),nodes=nodes)])]))
    timeline(out,'source.json',ITEM);emitters(out,'source.json',ITEM)
    rt=base.resource(raw,16)[1];definition=base.resource(raw,24)[1];cache=rt+0x260
    routes=dict(sequence='80C3BE47',source=base.ref(sequence_path),groups=[dict(offset=at,fields=list(struct.unpack_from('<4BH',raw,at)))for at in base.array(raw,definition+0x230,6)],routes=[dict(offset=at,kind=raw[at],start=raw[at+1],count=raw[at+2],flags=struct.unpack_from('<H',raw,at+4)[0],name=f'{base.u32(raw,at+8):08X}',actor=raw[at+12])for at in base.array(raw,definition+0x240,16)],poses=[list(struct.unpack_from('<8I',raw,at))for at in base.array(raw,cache+0x30,32)],flags=[struct.unpack_from('<H',raw,at)[0]for at in base.array(raw,cache+0x40,2)],external=[list(struct.unpack_from('<8I',raw,at))for at in base.array(raw,cache+0x20,32)])
    socket_path=source/'actors/components/raw/80C2F686.bin';raw=socket_path.read_bytes();definition=base.resource(raw,24)[1];embedded=definition+0x68
    count,fmt,flags=struct.unpack_from('<iiB',raw,embedded+0x30)
    if (count,fmt,flags)!=(1,-1,0):raise ValueError('Well root socket provider differs')
    sockets=dict(source=base.ref(socket_path),component='80C2F686',requirement=[count,fmt,flags],rows=[])
    for at in base.array(raw,embedded+0x50,48):
        condition,selector,name,_=struct.unpack_from('<4I',raw,at+32)
        if condition or selector:raise ValueError('Well socket requires an unprovided source pose')
        sockets['rows'].append(dict(offset=at,name=f'{name:08X}',bits=list(struct.unpack_from('<8I',raw,at))))
    overlays=[];sequence_raw=sequence_path.read_bytes()
    for work,at,tag,base_material,additive in [(0,4440,'80C3772D','80C37723',None),(3,6152,'80C2F666','80C2F651','80C2F65F')]:
        path=source/'well-overlays/raw'/(tag+'.bin');data=path.read_bytes()
        strength=decode_scalar_curve(sequence_raw,at+0x50,'latest',input_names=['age','bound'])
        if strength['expression']!={'op':'constant','value':[1.,1.,1.,1.]}or base.array(sequence_raw,at+0x90,16)or base.array(sequence_raw,at+0xD8,16):raise ValueError('Well Work5 envelope differs')
        if base.u32(sequence_raw,at+0x24)!=int(tag,16)or struct.unpack_from('<h',data,0x40)[0]!=0:raise ValueError('Well replacement stage0 differs')
        first=0x78+struct.unpack_from('<q',data,0x78)[0]+16
        materials=[f'{base.u32(data,first+i*4):08X}'for i in range(struct.unpack_from('<q',data,0x70)[0])]
        if materials[0]!=base_material:raise ValueError('Well actual stage0 material differs')
        if additive and (struct.unpack_from('<h',data,0x1E)[0]!=10 or materials[10]!=additive):raise ValueError('Well additional stage7 differs')
        overlays.append(dict(work=work,offset=at,resource=tag,source=base.ref(path),original_work=sequence_raw[at:at+528].hex(),original_override=data.hex(),replacement_stage0=base_material,additional_stage7=additive,strength=strength))
    for name,data in [('timeline',base.read(out/'native_timeline_v2.json')),('emitters',base.read(out/'native_emitters.json')),('routes',routes),('sockets',sockets),('overlays',dict(works=overlays))]:catalog['parameters']['well_field_'+name]=store('parameter/'+name+'.json',data)
    catalog['parameters']['well_field_admission']=store('parameter/admission.json',dict(item=ITEM,actor='80C2F688',sequence='80C3BE47',MC_policy='One original scene at actual accepted deployed field; fixed source root; original Work clocks and tails; stop removes exact owner/event',work4_count=6,compute_groups=5,endpoint_geometry_groups=1,material_overlay_work_indices=[0,3],material_overlay_consumer_closed=True,native_parent_field_selector_closed=False))
    data=encoded(catalog);store('catalog.json',data);digest=sha(data)
    for name,data in files.items():
        path=out/'resources/assets/destiny2mod'/PREFIX/name;path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
        if install:
            path=ASSETS/PREFIX/name
            if path.exists() and path.read_bytes()!=data and name not in ('catalog.json','parameter/admission.json'):raise ValueError('Installed Well particle source differs: '+str(path))
            path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
    pin='package com.atlanticpho.destiny2mod.client.render;\n/** Original Well field scene, with an explicit MC deployed-field admission. */\nfinal class NativeWellOfRadianceParticleSourceAssetPins {\n    static final String CATALOG="destiny2mod:'+PREFIX+'catalog.json";\n    static final String SHA256="'+digest+'";\n    static final boolean RUNTIME_ADMITTED=true;\n    private NativeWellOfRadianceParticleSourceAssetPins(){}\n}\n'
    (out/'NativeWellOfRadianceParticleSourceAssetPins.java').write_text(pin,encoding='utf8')
    if install:(JAVA/'NativeWellOfRadianceParticleSourceAssetPins.java').write_text(pin,encoding='utf8')
    base.save(out/'receipt.json',dict(item=ITEM,files=len(files),catalog_sha256=digest,dependencies=dependencies,CPU=len(catalog['CPU']),particles=len(catalog['particles']),stages=len(catalog['stages']),textures=len(catalog['textures']),installed=install,MC_run=False,visual_acceptance=False))
    print(dict(files=len(files),catalog_sha256=digest,dependencies=dependencies,installed=install))

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--source',type=Path,required=True);parser.add_argument('--out',type=Path,required=True);parser.add_argument('--install',action='store_true');args=parser.parse_args();build(args.source,args.out,args.install)
