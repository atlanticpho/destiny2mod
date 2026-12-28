"""Stage Song's actual actor scenes, without extending a short actor to super life.

The source manifest preserves every declared node. Production admission is a
separate contract: the real30359 activation actor owns BA4; its2EA3 timer is0.8s.
Unrecovered48887139 and the other actors are never selected by their names.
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
from close_solar_work2 import decode
from source_barrel_recoil import owned_pair
from hud_transition import decode_scalar_curve
import solar_cpu_opcode_decoder as decoder
from source_auxiliary_records import snapshot as auxiliary_snapshot

ITEM=2274196884
PREFIX='native_skills/song_of_flame/actor_particles/'
JAVA=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
ASSETS=base.ROOT/'src/main/resources/assets/destiny2mod'
SEQUENCES=('80C34BA4','80C34BDE','80C34B0F')

def encoded(value):return (json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf8')
def sha(data):return hashlib.sha256(data).hexdigest()
def pinned(ref):
    data=base.raw(ref['path'])
    if len(data)!=ref['bytes'] or sha(data)!=ref['sha256']:raise ValueError('Changed Song source '+ref['path'])
    return data

def build(source,out,install=False,refresh=False):
    source=Path(source);song=source/'song'
    if out.exists() and not refresh:raise FileExistsError('Fresh Song particle publication required')
    if out.exists() and refresh:
        previous=base.read(out/'resources/assets/destiny2mod'/PREFIX/'catalog.json')
        if previous.get('item')!=ITEM or previous.get('family')!='song_original_actor_particles':raise ValueError('Only this owned Song publication may be refreshed')
        # The shared sequence converter protects all differing historical
        # outputs. These two are this publication's own reproducible caches:
        # only replace one after authenticating it against the current pin.
        for name,key in (('native_timeline_v2.json','song_actor_timeline'),('native_emitters.json','song_actor_emitters')):
            path=out/name;ref=previous['parameters'][key]
            if path.parent.resolve()!=out.resolve() or path.is_symlink() or sha(encoded(base.read(path)))!=ref['sha256']:raise ValueError('Changed owned Song sequence cache: '+str(path))
        for name in ('native_timeline_v2.json','native_emitters.json'):(out/name).unlink()
    life=(source/'actors/components/raw/80C34B16.bin').read_bytes()
    pair=owned_pair(life,0xAD0,'80C34B16',0x80802EA3,0x80802EA4)
    curve=decode_scalar_curve(life,0xB78,'latest',input_name='source_wallclock')
    if life[0xAD0+0x90]!=0 or life[pair['configuration_offset']+0xB1]!=1 or curve['bytecode']!=[66,0,76,0] or struct.pack('<f',curve['constants'][0][0])!=bytes.fromhex('cdcc4c3f'):
        raise ValueError('Song original30359 lifetime requires a new source consumer')
    out.mkdir(parents=True,exist_ok=refresh)
    phases=[];routes=[];channels=[];work2=[];particles=set();auxiliary=[];primary74=[]
    for tag in SEQUENCES:
        path=source/'actors/components/raw'/(tag+'.bin');raw=path.read_bytes()
        nodes=base.sequence_nodes(raw);rt=base.resource(raw,16)[1];de=base.resource(raw,24)[1]
        for node in nodes:
            if node['group']!='work':continue
            at=node['offset'];node.update(kind=raw[at+28],flags=f'{base.u32(raw,at+8):08X}',configured_delay_range=list(struct.unpack_from('<2f',raw,at+12)),configured_duration_range=list(struct.unpack_from('<2f',raw,at+20)))
            particles.update(node.get('particles',[]))
            if tag=='80C34B0F'and node['kind']==74:
                primary74.append(dict(work=node['index'],offset=at,original104=raw[at:at+104].hex(),property_index=raw[at+0x24],resolve150=bool(raw[at+0x25]),write_flag=raw[at+0x26],curve=decode_scalar_curve(raw,at+0x28,'latest',input_name='original_property_value')))
            if node['kind']==33 and tag=='80C34BDE':
                light_tag=f'{base.u32(raw,at+0x24):08X}'
                runtime=base.array(raw,rt+0xD0,48)[node['index']]+32;runtime+=struct.unpack_from('<q',raw,runtime)[0]
                light=(song/'light-inputs/raw'/(light_tag+'.bin')).read_bytes()
                auxiliary.append(dict(sequence=tag,work=node['index'],kind=33,offset=at,tag=light_tag,source=base.ref(path),**auxiliary_snapshot(raw,at,runtime,33,tag,node['index']),original_resource=light.hex()))
            if node['kind']==2:
                code=bytes(raw[a]for a in base.array(raw,at+48,1))
                constants=[list(struct.unpack_from('<4I',raw,a))for a in base.array(raw,at+64,16)]
                refs=[base.u32(raw,a)for a in base.array(raw,at+96,4)]
                if refs:raise ValueError('New Song Work2 needs its exact imported inputs')
                expression,_=decode(code,constants,['original_progress_input0'])
                work2.append(dict(sequence=tag,work=node['index'],raw112=raw[at:at+112].hex(),expression=expression))
        phases.append(dict(mc_phase=tag,sequences=[dict(sequence=tag,source=base.ref(path),nodes=nodes)]))
        for index,(a,r)in enumerate(zip(base.array(raw,de+0x1f8,56),base.array(raw,rt+0xf0,64))):
            channels.append(dict(sequence=tag,index=index,key=f'{base.u32(raw,a+48):08X}',initial_value_bits=list(struct.unpack_from('<4I',raw,r+32)),initial_active_references=base.u32(raw,r+48)))
        cache=rt+0x260
        routes.append(dict(sequence=tag,source=base.ref(path),groups=[dict(offset=a,fields=list(struct.unpack_from('<4BH',raw,a)))for a in base.array(raw,de+0x230,6)],routes=[dict(offset=a,kind=raw[a],start=raw[a+1],count=raw[a+2],flags=struct.unpack_from('<H',raw,a+4)[0],name=f'{base.u32(raw,a+8):08X}',actor=raw[a+12])for a in base.array(raw,de+0x240,16)],poses=[list(struct.unpack_from('<8I',raw,a))for a in base.array(raw,cache+0x30,32)],flags=[struct.unpack_from('<H',raw,a)[0]for a in base.array(raw,cache+0x40,2)],external=[list(struct.unpack_from('<8I',raw,a))for a in base.array(raw,cache+0x20,32)]))
    base.save(out/'source.json',dict(item=ITEM,phases=phases))
    timeline(out,'source.json',ITEM);emitters(out,'source.json',ITEM)
    for row in base.read(out/'native_emitters.json')['works']:
        if row['sequence']=='80C34BA4' and row['work_index'] in (25,26,27,28,29):
            expected=[1,0] if row['work_index']==29 else [1]
            if len(row['particles'])!=1 or row['particles'][0]['selectors']!=expected:
                raise ValueError('Selected Song chest/root source routes changed')
    if len(particles)!=25:raise ValueError('Song declared particle ownership changed')
    files={};known={k:{}for k in ('CPU','particles','stages','textures')};owners={};dependencies={}
    loader=(JAVA/'NativeSolarSourceAssets.java').read_text('utf8')
    for path in JAVA.glob('*SourceAssetPins.java'):
        if path.stem=='NativeSongOfFlameParticleSourceAssetPins' or path.stem not in loader:continue
        match=re.search(r'CATALOG\s*=\s*"destiny2mod:([^"]+)"',path.read_text('utf8'))
        if not match:continue
        cp=ASSETS/match[1]
        if not cp.exists():continue
        data=cp.read_bytes();catalog=json.loads(data)
        for kind in ('CPU','textures'):
            for tag,row in catalog.get(kind,{}).items():known[kind][tag]=row;owners[kind,tag]=(path.stem,sha(data))
        for row in catalog.get('particles',[]):known['particles'][row['tag']]=row;owners['particles',row['tag']]=(path.stem,sha(data))
        for row in catalog.get('stages',[]):
            key=(row['material'],row['stage']);known['stages'][key]=row;owners['stages',key]=(path.stem,sha(data))
    def shared(kind,key):
        if key not in known[kind]:return None
        name,digest=owners[kind,key];dependencies[name]=digest;return known[kind][key]
    def store(name,value):
        data=value if isinstance(value,bytes)else encoded(value);name=name.lower();files[name]=data
        return dict(resource='destiny2mod:'+PREFIX+name,bytes=len(data),sha256=sha(data))
    catalog=dict(item=ITEM,format=1,family='song_original_actor_particles',stages=[],CPU={},particles=[],parameters={},textures={},models={},model_buffers={},skeletons={},scene={},source_only=True,runtime_admitted=True,whole_skill_test_allowed=False,dependencies=dependencies)
    cpus=set()
    for tag in sorted(particles):
        data=(source/'particles/raw'/(tag+'.bin')).read_bytes()
        if len(data)!=72:raise ValueError('Changed particle declaration')
        slots={str(a):f'{base.u32(data,a):08X}'for a in (0,8,12,20,24)};cpus.add(slots['0']);old=shared('particles',tag)
        if old:
            if old['source']['sha256']!=sha(data):raise ValueError('Shared particle changed')
        else:catalog['particles'].append(dict(tag=tag,source=store('particle/'+tag+'.bin',data),slots=slots))
    for tag in sorted(cpus):
        data=(song/'inputs/raw'/(tag+'.bin')).read_bytes();old=shared('CPU',tag)
        if old:
            if old['source']['sha256']!=sha(data):raise ValueError('Shared CPU changed')
        else:catalog['CPU'][tag]=dict(source=store('cpu/'+tag+'.bin',data),AST=store('cpu/'+tag+'.json',decoder.decode(data)))
    conversions=[base.read(song/folder/'stages.json')for folder in ('converted','light-converted','primary-converted')]
    if any(c['errors']or c['converted']!=c['stage_count']for c in conversions):raise ValueError('Incomplete Song shader conversion')
    for row in [row for conversion in conversions for row in conversion['rows']]:
        old=shared('stages',(row['material'],row['stage']))
        if old:
            if old['body_sha256']!=row['translated_body']['sha256']:raise ValueError('Shared shader changed')
        else:catalog['stages'].append(dict(material=row['material'],stage=row['stage'],material_stage=row['material_stage'],TFX=row['TFX'],ABI=row['ABI'],original_metadata=row['original_metadata'],source_DXBC=row['source_DXBC'],body_sha256=row['translated_body']['sha256'],exact_material_bits_present=True,wrapper=store('shader/'+row['material']+'_'+row['stage']+'.glsl',pinned(row['wrapper']))))
        for texture in row['material_stage']['textures']:
            # The light can share an authenticated original volume outside
            # the particle-only upload set; record its owner dependency too.
            if texture['tag']in known['textures']:shared('textures',texture['tag'])
    for row in base.read(song/'texture-upload/report.json')['rows']:
        old=shared('textures',row['tag'])
        if old:
            if old['upload_payload']['sha256']!=row['upload_payload']['sha256']:raise ValueError('Shared texture changed')
        else:
            row=copy.deepcopy(row);row['upload_payload']=store('texture/'+row['tag']+'.bin',pinned(row['upload_payload']));catalog['textures'][row['tag']]=row
    for name,value in [('timeline',base.read(out/'native_timeline_v2.json')),('emitters',base.read(out/'native_emitters.json')),('routes',dict(sequences=routes)),('work2',dict(works=work2,channels=channels)),('auxiliary',dict(works=auxiliary))]:catalog['parameters']['song_actor_'+name]=store('parameter/'+name+'.json',value)
    from stage_solar_grenade_light_inputs import parameters
    for tag in ('80C301AC','80C301AD'):catalog['parameters'][tag]=store('parameter/'+tag+'.json',parameters(tag,song/'light-programs/raw'))
    catalog['parameters']['song_actor_admission']=store('parameter/admission.json',dict(actor='80C30359',sequence='80C34BA4',source_lifetime_bits='3F4CCCCD',source_lifetime_component='80C34B16',source_lifetime_definition=0xAD0,source_lifetime_curve=0xB78,selected_root_children=[1,24<<16],source_work2=0,selected_particle_works=[25,26,27,28,29],unselected_parent_input='48887139',MC_adapter={'AA39A176':'Actual same paid-cast actor active=1; immediately withdrawn at real stop/death/expiry. Original parent writer is not recovered.'},native_live_writer_recovered=False))
    carrier=(source/'actors/components/raw/80C34BAB.bin').read_bytes()
    timer=decode_scalar_curve(carrier,0x4F0,'latest',input_name='source_wallclock')
    if timer['bytecode']!=[66,0,76,0]or timer['constants'][0][0]!=.25:raise ValueError('Song301B9 target-loss timer changed')
    catalog['parameters']['song_carrier_admission']=store('parameter/carrier_admission.json',dict(actor='80C301B9',sequence='80C34BDE',source='80C34682/source2DB1+0xB0/source2DB5+8',native_consumer='94C120->94BB10->CD2DC0->CD28B0->DB8C0',source_controller='80C34BAB/2DCE',source_timer_curve=0x4F0,source_timer_seconds=.25,source_local_channel='4B3B3F34',selected_particle_works=[0,1,3,4,6],selected_light_work=5,selected_audio_work=7,MC_adapter='Actual accepted secondary carrier selects this source scene. Actual carrier and server-selected target supply endpoint poses and target-weak validity. Real contact/remove stop the source head; original tails remain. Native phase selector and source physical factory are not claimed recovered.',native_phase_selector_recovered=False))
    primary=(source/'actors/components/raw/80C34B0F.bin').read_bytes();lifecycle=(source/'actors/components/raw/80C34B0E.bin').read_bytes()
    primary_life=decode_scalar_curve(lifecycle,0x8B8,'latest',input_name='source_wallclock')
    if primary_life['bytecode']!=[66,0,76,0]or struct.pack('<f',primary_life['constants'][0][0])!=bytes.fromhex('cdcc4c3f'):raise ValueError('Song301CE lifetime changed')
    override=(song/'primary-inputs/raw/80C301CB.bin').read_bytes();work=4776
    if base.u32(primary,work+0x24)!=0x80C301CB or struct.unpack_from('<h',override,0x10+7*2)[0]!=0:raise ValueError('Song primary original stage7 changed')
    materials=[f'{base.u32(override,a):08X}'for a in base.array(override,0x70,4)]
    if materials!=['80C301C6','80C301C7','80C301C8','80C301C9','80C301CA'] or [r['property_index']for r in primary74]!=[0,2,7]:raise ValueError('Song primary original palette/property indices changed')
    catalog['parameters']['song_primary_actor']=store('parameter/primary_actor.json',dict(actor='80C301CE',sequence='80C34B0F',source_lifecycle='80C34B0E',source_lifetime_bits='3F4CCCCD',source_lifetime_curve=0x8B8,work=4,offset=work,override='80C301CB',original_work=primary[work:work+528].hex(),original_override=override.hex(),materials=materials,selected_material=materials[0],stage=7,strength=decode_scalar_curve(primary,work+0x50,'latest',input_names=['age','bound']),work74=primary74,work74_registry='AF7D90(kind74)->1807680(start),542EB0(tick),null(end/stop)',native_property_provider_recovered=False,MC_adapter='Actual accepted PRIMARY starts the own0.8s actor. Original Work2 and stage7 shader are drawn once on the actual posed MC owner body/hand. Latest accepted actor owns the one MC body overlay. Work74 original property records/interface remain separate from the existing authoritative MC ability energy/damage adapter; no native property is manufactured.'))
    data=encoded(catalog);store('catalog.json',data);digest=sha(data)
    for name,data in files.items():
        path=out/'resources/assets/destiny2mod'/PREFIX/name;path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
        if install:
            path=ASSETS/PREFIX/name;path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
    pin='package com.atlanticpho.destiny2mod.client.render;\n/** Original Song actor declarations; admission is separate from extraction. */\nfinal class NativeSongOfFlameParticleSourceAssetPins {\n static final String CATALOG="destiny2mod:'+PREFIX+'catalog.json";\n static final String SHA256="'+digest+'";\n static final boolean RUNTIME_ADMITTED=true;\n private NativeSongOfFlameParticleSourceAssetPins(){}\n}\n'
    (out/'NativeSongOfFlameParticleSourceAssetPins.java').write_text(pin,'utf8')
    if install:(JAVA/'NativeSongOfFlameParticleSourceAssetPins.java').write_text(pin,'utf8')
    base.save(out/'receipt.json',dict(item=ITEM,files=len(files),catalog_sha256=digest,dependencies=dependencies,particles=len(catalog['particles']),CPU=len(catalog['CPU']),stages=len(catalog['stages']),textures=len(catalog['textures']),installed=install,MC_run=False,visual_acceptance=False))
    print(dict(catalog_sha256=digest,files=len(files),dependencies=dependencies,installed=install))

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--source',type=Path,required=True);p.add_argument('--out',type=Path,required=True);p.add_argument('--install',action='store_true');p.add_argument('--refresh',action='store_true',help='Refresh only this owned Song publication');a=p.parse_args();build(a.source,a.out,a.install,a.refresh)
