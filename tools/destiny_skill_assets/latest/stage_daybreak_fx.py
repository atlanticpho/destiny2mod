"""Publish Daybreak's own carrier/contact scenes, preserving original shader inputs.

MC supplies actual carrier admission, contact and returned damage events. It
does not replace source Work durations, group gates, particle records or maps.
"""
from __future__ import annotations
import argparse,copy,hashlib,json,re,struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from prepare_thermite_continuation import timeline,emitters
import solar_cpu_opcode_decoder as decoder
from stage_solar_grenade_light_inputs import parameters
from source_object_channels import component
from source_barrel_recoil import owned_pair
from hud_transition import decode_scalar_curve
from source_auxiliary_records import snapshot as auxiliary_snapshot
from source_daybreak_parent_input import source_contract as parent_input_contract

ITEM=2274196886
PREFIX='native_skills/daybreak/attack_fx/'
ASSETS=base.ROOT/'src/main/resources/assets/destiny2mod'
JAVA=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
SEQUENCES=(('FLIGHT','80A5AA5C','80C35CE3','attack-components'),('CONTACT','80A5ADBA','80C35CE6','fx-inputs'),('IMPACT','80C304CB','80C35D14','impact-visual-components'))

def enc(value):return(json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode()
def sha(data):return hashlib.sha256(data).hexdigest()
def pinned(ref):
    data=base.raw(ref['path'])
    if len(data)!=ref['bytes']or sha(data)!=ref['sha256']:raise ValueError('Changed source '+ref['path'])
    return data

def build(source,out,install=False,parent_accessor_root=None):
    if out.exists():raise FileExistsError('Fresh Daybreak publication required')
    if parent_accessor_root is None:raise ValueError('Actual Daybreak parent-distance accessors required; do not republish the old missing-port gate')
    parent_input=parent_input_contract(parent_accessor_root)
    files={};known={k:{}for k in('CPU','particles','stages','textures','models','model_buffers')};owners={};dependencies={}
    def store(name,data):
        if not isinstance(data,bytes):data=enc(data)
        name=name.lower()
        if name in files and files[name]!=data:raise ValueError('Different duplicate source '+name)
        files[name]=data;return dict(resource='destiny2mod:'+PREFIX+name,bytes=len(data),sha256=sha(data))
    loader=(JAVA/'NativeSolarSourceAssets.java').read_text('utf8')
    for pin in JAVA.glob('*SourceAssetPins.java'):
        name=pin.stem
        if name=='NativeDaybreakFxSourceAssetPins'or name not in loader:continue
        match=re.search(r'CATALOG\s*=\s*"destiny2mod:([^"]+)"',pin.read_text('utf8'))
        if not match:continue
        path=ASSETS/match[1]
        if not path.exists():continue
        data=path.read_bytes();catalog=json.loads(data)
        for kind in('CPU','textures','models','model_buffers'):
            for tag,row in catalog.get(kind,{}).items():known[kind][tag]=row;owners[kind,tag]=(name,sha(data))
        for row in catalog.get('particles',[]):known['particles'][row['tag']]=row;owners['particles',row['tag']]=(name,sha(data))
        for row in catalog.get('stages',[]):
            key=(row['material'],row['stage']);known['stages'][key]=row;owners['stages',key]=(name,sha(data))
    def shared(kind,key):
        if key not in known[kind]:return None
        name,digest=owners[kind,key];dependencies[name]=digest;return known[kind][key]
    def raw(tag):
        for folder in('flight-leaves','fx-inputs','impact-leaves','impact-inputs','flight-aux-inputs','impact-screen','impact-screen-inputs','impact-flare-inputs','extra-scenes','attack-components','impact-visual-components'):
            path=source/folder/'raw'/(tag+'.bin')
            if path.exists():return path
        raise FileNotFoundError('Exact Daybreak input unavailable: '+tag)
    catalog=dict(item=ITEM,format=1,family='daybreak_actual_carrier_contact',stages=[],CPU={},particles=[],parameters={},textures={},models={},model_buffers={},skeletons={},scene={},source_only=True,runtime_admitted=True,whole_skill_test_allowed=False,dependencies=dependencies)
    phases=[];routes=[];aux=[];particle_tags=set()
    for phase,actor,tag,folder in SEQUENCES:
        path=source/folder/'raw'/(tag+'.bin');data=path.read_bytes();nodes=base.sequence_nodes(data);runtime=base.resource(data,16)[1];definition=base.resource(data,24)[1];cache=runtime+0x260
        for n in nodes:
            if n['group']!='work':continue
            at=n['offset'];kind=data[at+28];n.update(kind=kind,flags=f'{base.u32(data,at+8):08X}',configured_delay_range=list(struct.unpack_from('<2f',data,at+12)),configured_duration_range=list(struct.unpack_from('<2f',data,at+20)))
            particle_tags.update(n.get('particles',[]))
            if kind in(23,33,39):
                tagref=f'{base.u32(data,at+(0x28 if kind==23 else 0x24)):08X}';original=raw(tagref).read_bytes();r=base.array(data,runtime+0xD0,48)[n['index']]+32;r+=struct.unpack_from('<q',data,r)[0]
                row=dict(sequence=tag,work=n['index'],kind=kind,offset=at,tag=tagref,**auxiliary_snapshot(data,at,r,kind,tag,n['index']),original_resource=original.hex())
                tags=[]
                if kind==33:
                    tags=[f'{base.u32(original,a):08X}'for a in(0xE8,0xEC)]
                elif kind==23:tags=[f'{base.u32(original,a):08X}'for a in(0x40,0x44)]
                else:
                    elements=[dict(material=f'{base.u32(original,a):08X}',parameters=f'{base.u32(original,a+4):08X}',flags=base.u32(original,a+8))for a in base.array(original,0x20,12)]
                    row.update(main_parameters=f'{base.u32(original,0x18):08X}',elements=elements)
                    tags=[row['main_parameters']]+[e['parameters']for e in elements]
                for t in tags:
                    value=parameters(t,raw(t).parent);value['tag']=t;catalog['parameters'][t]=store('parameter/'+t+'.json',value)
                aux.append(row)
        phases.append(dict(mc_phase=phase,wrapper=actor,sequences=[dict(sequence=tag,source=base.ref(path),nodes=nodes)]))
        routes.append(dict(sequence=tag,groups=[dict(offset=a,fields=list(struct.unpack_from('<4BH',data,a)))for a in base.array(data,definition+0x230,6)],routes=[dict(offset=a,kind=data[a],start=data[a+1],count=data[a+2],flags=struct.unpack_from('<H',data,a+4)[0],name=f'{base.u32(data,a+8):08X}',actor=data[a+12])for a in base.array(data,definition+0x240,16)],poses=[list(struct.unpack_from('<8I',data,a))for a in base.array(data,cache+0x30,32)],flags=[struct.unpack_from('<H',data,a)[0]for a in base.array(data,cache+0x40,2)],external=[list(struct.unpack_from('<8I',data,a))for a in base.array(data,cache+0x20,32)]))
    base.save(out/'source.json',dict(item=ITEM,format=1,phases=phases));timeline(out,'source.json',ITEM);emitters(out,'source.json',ITEM)
    cpus=set();models={}
    for tag in sorted(particle_tags):
        data=raw(tag).read_bytes()
        if len(data)!=72:raise ValueError('Original particle declaration differs')
        slots={str(a):f'{base.u32(data,a):08X}'for a in(0,8,12,20,24)};cpus.add(slots['0'])
        if any(slots[str(a)]!='FFFFFFFF'for a in(8,12,20)):raise ValueError('New Daybreak Compute source is not selected')
        old=shared('particles',tag)
        if old:
            if old['source']['sha256']!=sha(data):raise ValueError('Shared particle differs')
        else:catalog['particles'].append(dict(tag=tag,source=store('particle/'+tag+'.bin',data),slots=slots))
        if tag in('80C35CA9','80C35CE0','80C35D02','80C35D09'):models[tag]='80D8A059'
        if tag=='80C35CB2':models[tag]='80D8A0B6'
    for tag in sorted(cpus):
        data=raw(tag).read_bytes();ast=decoder.decode(data);old=shared('CPU',tag)
        if old:
            if old['source']['sha256']!=sha(data):raise ValueError('Shared CPU differs')
        else:catalog['CPU'][tag]=dict(source=store('cpu/'+tag+'.bin',data),AST=store('cpu/'+tag+'.json',ast))
    required_textures=set()
    for folder in('flight-converted','impact-converted','flight-aux-converted','impact-flare-converted'):
        conversion=base.read(source/folder/'stages.json')
        if conversion['errors']or conversion['converted']!=conversion['stage_count']:raise ValueError('Incomplete original Daybreak shader conversion')
        for row in conversion['rows']:
            required_textures.update(t['tag']for t in row['material_stage']['textures'])
            key=(row['material'],row['stage']);old=shared('stages',key)
            if old:
                # The base Solar catalog used an older GLSL emitter. Its
                # material is reusable only with the identical original DXBC,
                # TFX, constants, samplers and typed source texture bindings.
                signature=lambda s:[{k:t.get(k)for k in('slot','tag','srgb','dimension','width','height')}for t in s['textures']]
                fields=('cbuffer','samplers','tfx_constants','buffer_slot','bytecode','tile_inputs','shader')
                if old['source_DXBC']['sha256']!=row['source_DXBC']['sha256']or old['TFX']!=row['TFX']or signature(old['material_stage'])!=signature(row['material_stage'])or any(old['material_stage'].get(k)!=row['material_stage'].get(k)for k in fields):raise ValueError('Shared original shader inputs differ: '+str(key))
            else:catalog['stages'].append(dict(material=row['material'],stage=row['stage'],material_stage=row['material_stage'],TFX=row['TFX'],ABI=row['ABI'],original_metadata=row['original_metadata'],source_DXBC=row['source_DXBC'],body_sha256=row['translated_body']['sha256'],exact_material_bits_present=True,wrapper=store('shader/'+row['material']+'_'+row['stage']+'.glsl',pinned(row['wrapper']))))
    for row in base.read(source/'fx-texture-upload/report.json')['rows']:
        tag=row['tag'];old=shared('textures',tag)
        if old:
            if old['upload_payload']['sha256']!=row['upload_payload']['sha256']:raise ValueError('Shared texture differs')
        else:
            row=copy.deepcopy(row);row['upload_payload']=store('texture/'+tag+'.bin',pinned(row['upload_payload']));catalog['textures'][tag]=row
    for tag in required_textures-set(catalog['textures']):
        if not shared('textures',tag):raise ValueError('Actual Daybreak native texture is unprovided: '+tag)
    exported=base.read(source/'flight-model-buffers-complete/complete_model_buffers.json')
    for model in exported['models']:
        model=copy.deepcopy(model);tag=model['model'];old=shared('models',tag);data=Path(model['original_model']).read_bytes()
        if sha(data)!=model['model_sha256']:raise ValueError('Original model changed')
        if old:
            original=json.loads((ASSETS/old['resource'].split(':',1)[1]).read_bytes())
            if original['model_sha256']!=sha(data):raise ValueError('Shared original model differs')
            continue
        model.update(source=store('model/'+tag+'_source.bin',data),source_model_scale=list(struct.unpack_from('<4f',data,80)),source_model_translation=list(struct.unpack_from('<4f',data,96)),source_UV_transform=list(struct.unpack_from('<4f',data,112)))
        catalog['models'][tag]=store('model/'+tag+'.json',model)
    for row in exported['buffers']:
        header=Path(row['header']).read_bytes();payload=Path(row['payload']).read_bytes();tag=row['tag'];old=shared('model_buffers',tag)
        if sha(header)!=row['header_sha256']or sha(payload)!=row['payload_sha256']:raise ValueError('Model buffer changed')
        if old:
            if old['payload']['sha256']!=sha(payload):raise ValueError('Shared buffer differs')
        else:catalog['model_buffers'][tag]=dict(stride=row['stride']or 0,header=store('buffer/'+tag+'_header.bin',header),payload=store('buffer/'+tag+'_payload.bin',payload))
    graphs=[]
    for tag,folder in(('80C35CE5','attack-components'),('80C35CEA','fx-inputs'),('80C35D19','impact-visual-components')):
        path=source/folder/'raw'/(tag+'.bin');g=component(path.read_bytes(),tag);g['source']=base.ref(path);graphs.append(g)
    motion=[]
    for actor,tag,limit in(('80C304CB','80C304CA',10.),('80C304BD','80C304BA',5.)):
        path=raw(tag);data=path.read_bytes();de=base.resource(data,24)[1]
        speed_pair=owned_pair(data,de+0x78,tag,0x8080862F,0x80808630);tail_pair=owned_pair(data,de+0xF0,tag,0x8080862F,0x80808630)
        speed=decode_scalar_curve(data,speed_pair['offset']+16,'latest');tail=decode_scalar_curve(data,tail_pair['offset']+16,'latest')
        if data[de+0x68]!=0 or struct.unpack_from('<f',data,de+0x168)[0]!=limit or speed['expression']!={'op':'constant','value':[13.]*4}or tail['expression']!={'op':'constant','value':[0.]*4}:raise ValueError('Own Daybreak2D53 source motion differs')
        motion.append(dict(actor=actor,component=tag,source=base.ref(path),definition=de,flags=0,speed=speed,stop_tail=tail,distance_limit=limit,MC_frame='Actual contact incoming direction projected to actual contact plane; preserve incoming direction when parallel to normal. Actual MC terrain/barrier can stop this visual owner early.',native_motion='955360 abs(speed*dt) ->955D50 accumulator/limit; selector13/957A90 moving1000,953F00 tail then955A40 decrement'))
    admission=dict(item=ITEM,flight_actor='80A5AA5C',contact_actor='80A5ADBA',impact_children=['80C304CB','80C304BD'],motion=motion,MC_policy='Actual admitted carrier -> flight; actual collision -> contact; only returned MC direct/splash processing publishes D953=1; retain source Work16 elapsed branches. Original875C later writer not recovered.',MC_parent_input_bindings={'FF04497C':parent_input},unresolved={'F15FD254':'No819C component in actual flight wrapper; preserve source absent-socket result'},native_runtime_reimplemented=False,visual_acceptance=False)
    for name,data in(('timeline',base.read(out/'native_timeline_v2.json')),('emitters',base.read(out/'native_emitters.json')),('routes',dict(sequences=routes)),('auxiliary',dict(works=aux)),('geometry',dict(particle_models=models)),('inputs',dict(graphs=graphs,admission=admission))):catalog['parameters']['daybreak_fx_'+name]=store('parameter/'+name+'.json',data)
    digest=sha(enc(catalog));store('catalog.json',catalog)
    for name,data in files.items():
        path=out/'resources/assets/destiny2mod'/PREFIX/name;path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
        if install:
            path=ASSETS/PREFIX/name
            if path.exists()and path.read_bytes()!=data and name!='catalog.json':raise ValueError('Installed Daybreak source differs: '+str(path))
            path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
    pin='package com.atlanticpho.destiny2mod.client.render;\n/** Original Daybreak carrier/contact source, with explicit accepted MC events. */\nfinal class NativeDaybreakFxSourceAssetPins {\n static final String CATALOG="destiny2mod:'+PREFIX+'catalog.json";\n static final String SHA256="'+digest+'";\n static final boolean RUNTIME_ADMITTED=true;\n private NativeDaybreakFxSourceAssetPins(){}\n}\n'
    (out/'NativeDaybreakFxSourceAssetPins.java').write_text(pin,encoding='utf8')
    if install:(JAVA/'NativeDaybreakFxSourceAssetPins.java').write_text(pin,encoding='utf8')
    result=dict(item=ITEM,files=len(files),catalog_sha256=digest,dependencies=dependencies,CPU=len(catalog['CPU']),particles=len(catalog['particles']),stages=len(catalog['stages']),textures=len(catalog['textures']),installed=install,MC_run=False,visual_acceptance=False)
    base.save(out/'receipt.json',result);print(result)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--source',type=Path,required=True);p.add_argument('--out',type=Path,required=True);p.add_argument('--parent-accessor-root',type=Path,required=True);p.add_argument('--install',action='store_true');a=p.parse_args();build(a.source,a.out,a.install,a.parent_accessor_root)
