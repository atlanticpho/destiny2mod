"""Stage only selected Warlock Solar action scenes on ten frozen predecessors.

No accepted grenade payload is rewritten. Parent attack/health behavior remains
the explicit MC implementation until its original factory is actually proved.
"""
import argparse
import hashlib
import json
import re
import struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base

SOURCE=Path('E:/A2/solar_warlock_melee_source_20261017_run1')
CLOSED=SOURCE/'closed'
ASSETS=base.ROOT/'src/main/resources/assets/destiny2mod'
JAVA=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
PREFIX='native_skills/solar_warlock_melee_full/source_run1/'
PINS=['NativeSolarSourceAssetPins','NativeThermiteSourceAssetPins','NativeFusionSourceAssetPins',
      'NativeIncendiarySourceAssetPins','NativeFireboltSourceAssetPins','NativeHealingSourceAssetPins',
      'NativeTripmineSourceAssetPins','NativeSwarmSourceAssetPins','NativeThrowingHammerSourceAssetPins','NativeBarricadeSourceAssetPins']
def sha(value):return hashlib.sha256(value).hexdigest()
def encoded(value):return (json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf8')
def pinned(ref):
    raw=Path(ref['path']).read_bytes()
    if len(raw)!=ref['bytes']or sha(raw)!=ref['sha256']:raise ValueError('Changed source '+ref['path'])
    return raw
def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--verify-current',action='store_true');parser.add_argument('--refresh-current',action='store_true',help='Only dependency pins and private selection contract may change; all visual payload bytes must already match');args=parser.parse_args()
    dependencies={};predecessors=[]
    for name in PINS:
        java=(JAVA/(name+'.java')).read_text('utf8');resource=re.search(r'CATALOG\s*=\s*"destiny2mod:([^"]+)"',java).group(1);digest=re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"',java).group(1)
        raw=(ASSETS/resource).read_bytes();assert sha(raw)==digest;dependencies[name]=digest;predecessors.append(json.loads(raw))
    files={}
    def store(name,raw):
        name=name.lower()
        if name in files and files[name]!=raw:raise ValueError('Conflicting owned asset '+name)
        files[name]=raw;return dict(resource='destiny2mod:'+PREFIX+name,bytes=len(raw),sha256=sha(raw))
    catalog=dict(item=1470370539,items=[1470370539,1470370538],format=1,stages=[],CPU={},particles=[],parameters={},textures={},models={},model_buffers={},skeletons={},scene={},
        source_only=True,runtime_admitted=False,whole_skill_test_allowed=False,dependencies=dependencies,
        scope='One actual20E3-selected action scene per paid basic MC action, its related Work16 scene, exact particles/CPU/material/texture/mesh/light/screen/flare resources. Accepted action animations unchanged. Explicit per-input MC policies and draw attachments are not native producer recovery. Original parent C32988 predicates, physical attack/damage factory, optional trait callback and ABDE12/14 correspondence remain open; existing MC3/5 attack carriers and old impact remain separate. No user visual acceptance.')
    known_cpu={k:v for c in predecessors for k,v in c['CPU'].items()};known_particle={r['tag']:r for c in predecessors for r in c['particles']};known_stage={(r['material'],r['stage']):r for c in predecessors for r in c['stages']};known_texture={k:v for c in predecessors for k,v in c['textures'].items()};known_params={k:v for c in predecessors for k,v in c['parameters'].items()};known_models={k:v for c in predecessors for k,v in c['models'].items()};known_buffers={k:v for c in predecessors for k,v in c['model_buffers'].items()}
    direct=base.read(CLOSED/'direct_particle_inputs.json')
    assert len(direct['particles'])==38 and len(direct['programs'])==38
    for tag in direct['programs']:
        raw=(SOURCE/'inputs/raw'/(tag+'.bin')).read_bytes();ast=(CLOSED/'cpu'/tag/'decoded.json').read_bytes();assert json.loads(ast)['source_sha256']==sha(raw)
        if tag in known_cpu:
            if known_cpu[tag]['source']['sha256']!=sha(raw):raise ValueError('Shared CPU differs '+tag)
        else:catalog['CPU'][tag]=dict(source=store('cpu/'+tag+'.bin',raw),AST=store('cpu/'+tag+'.json',ast))
    for row in direct['particles']:
        tag=row['particle']
        if tag in known_particle:
            if known_particle[tag]['source']['sha256']!=row['source']['sha256']:raise ValueError('Shared particle differs '+tag)
        else:catalog['particles'].append(dict(tag=tag,source=store('particle/'+tag+'.bin',pinned(row['source'])),slots={str(s['offset']):s['tag']for s in row['direct_slots']}))
    for folder in('converted','extra_converted','aux_converted'):
        conversion=base.read(SOURCE/folder/'stages.json');assert conversion['errors']==[] and conversion['converted']==conversion['stage_count']
        for row in conversion['rows']:
            identity=(row['material'],row['stage'])
            if identity in known_stage:
                if known_stage[identity]['body_sha256']!=row['translated_body']['sha256']:raise ValueError('Shared stage body differs '+str(identity))
                continue
            catalog['stages'].append(dict(material=row['material'],stage=row['stage'],material_stage=row['material_stage'],TFX=row['TFX'],ABI=row['ABI'],original_metadata=row['original_metadata'],source_DXBC=row['source_DXBC'],body_sha256=row['translated_body']['sha256'],exact_material_bits_present=True,wrapper=store('shader/'+row['material']+'_'+row['stage']+'.glsl',pinned(row['wrapper']))))
    for row in base.read(SOURCE/'texture_upload/report.json')['rows']:
        tag=row['tag']
        if tag in known_texture:
            if known_texture[tag]['upload_payload']['sha256']!=row['upload_payload']['sha256']:raise ValueError('Shared texture differs '+tag)
        else:
            value=dict(row);value['upload_payload']=store('texture/'+tag+'.bin',pinned(row['upload_payload']));catalog['textures'][tag]=value
    for name in('timeline','emitters','auxiliary','routes','selection','related_children'):
        filename={'timeline':'native_timeline_v2.json','emitters':'native_emitters.json'}.get(name,name+'.json')
        catalog['parameters']['solar_warlock_melee_'+name]=store('parameter/'+name+'.json',(CLOSED/filename).read_bytes())
    for path in sorted((CLOSED/'parameters').glob('80*.json')):
        if path.stem in known_params:
            resource=known_params[path.stem]['resource'].split(':',1)[1];known=json.loads((ASSETS/resource).read_bytes());ours=json.loads(path.read_bytes())
            if known['AST']!=ours['AST']:raise ValueError('Shared parameter AST differs '+path.stem)
        else:catalog['parameters'][path.stem]=store('parameter/'+path.name,path.read_bytes())
    model_export=base.read(SOURCE/'model_buffers/complete_model_buffers.json')
    for row in model_export['models']:
        tag=row['model'];raw=Path(row['original_model']).read_bytes();assert sha(raw)==row['model_sha256']
        if tag in known_models:continue
        row.update(source_model_scale=list(struct.unpack_from('<4f',raw,80)),source_model_translation=list(struct.unpack_from('<4f',raw,96)),source_UV_transform=list(struct.unpack_from('<4f',raw,112)))
        catalog['models'][tag]=store('model/'+tag+'.json',encoded(row))
    for row in model_export['buffers']:
        tag=row['tag'];header=Path(row['header']).read_bytes();payload=Path(row['payload']).read_bytes();assert sha(header)==row['header_sha256'] and sha(payload)==row['payload_sha256']
        if tag in known_buffers:
            if known_buffers[tag]['header']['sha256']!=sha(header)or known_buffers[tag]['payload']['sha256']!=sha(payload):raise ValueError('Shared model buffer differs '+tag)
        else:catalog['model_buffers'][tag]=dict(stride=row['stride']or 0,header=store('model_buffer/'+tag+'_header.bin',header),payload=store('model_buffer/'+tag+'_payload.bin',payload))
    models={r['particle']:r['model']for r in base.read(SOURCE/'particle_models/particle_models/models.json')}
    assert set(models)=={'80C329BE','80C329C8','80D8249B','80D824AA'}
    catalog['parameters']['solar_warlock_melee_geometry']=store('parameter/geometry.json',encoded(dict(particle_models=models)))
    material_tags={r['material']for c in predecessors+[catalog]for r in c['stages']};texture_tags=set(known_texture)|set(catalog['textures'])
    for row in direct['particles']:
        for slot in row['direct_slots'][1:]:
            if slot['tag']!='FFFFFFFF'and slot['tag']not in material_tags:raise ValueError('Selected material missing '+slot['tag'])
    for row in catalog['stages']:
        for t in row['material_stage']['textures']:
            if t['tag']not in texture_tags:raise ValueError('Selected texture missing '+t['tag'])
    data=encoded(catalog);store('catalog.json',data);destination=ASSETS/PREFIX
    if args.verify_current or args.refresh_current:
        if {str(p.relative_to(destination)).replace('\\','/')for p in destination.rglob('*')if p.is_file()}!=set(files):raise ValueError('Owned bundle inventory differs')
        for name,raw in files.items():
            if (destination/name).read_bytes()!=raw:
                if not args.refresh_current or name not in('catalog.json','parameter/selection.json'):raise ValueError('Owned staged bytes differ '+name)
        if args.refresh_current:
            for name in('catalog.json','parameter/selection.json'):(destination/name).write_bytes(files[name])
    else:
        if destination.exists():raise FileExistsError('Fresh Warlock melee source1 required')
        for name,raw in files.items():
            path=destination/name;path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(raw)
    if not args.verify_current:
        pin=JAVA/'NativeSolarWarlockMeleeSourceAssetPins.java'
        pin.write_text('package com.atlanticpho.destiny2mod.client.render;\n\n/** Source action-scene admission is independent of native combat closure or user acceptance. */\nfinal class NativeSolarWarlockMeleeSourceAssetPins {\n    static final String CATALOG="destiny2mod:'+PREFIX+'catalog.json";\n    static final String SHA256="'+sha(data)+'";\n    static final boolean RUNTIME_ADMITTED=true;\n    private NativeSolarWarlockMeleeSourceAssetPins(){}\n}\n',encoding='utf8')
    print(dict(files=len(files),stages=len(catalog['stages']),CPU=len(catalog['CPU']),particles=len(catalog['particles']),textures=len(catalog['textures']),models=len(catalog['models']),parameters=len(catalog['parameters']),catalog_sha256=sha(data),dependencies=dependencies,verify_current=args.verify_current))
if __name__=='__main__':main()
