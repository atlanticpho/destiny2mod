"""Stage only the two actual basic barricade surfaces and lifecycle payloads."""
import copy
import argparse
import hashlib
import json
import re
import struct
from pathlib import Path

import prepare_barricade_continuation as b
from stage_solar_grenade_light_inputs import parameters

DEST=b.base.ROOT/'src/main/resources/assets/destiny2mod'
JAVA=b.base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
# This is the actual earlier family closure used by this source snapshot.
# Discovering every future SourceAssetPins class introduces unrelated edges
# and can create a dependency cycle when that later family reuses barricade.
DEPENDENCY_PINS=(
    'NativeFireboltSourceAssetPins','NativeFusionSourceAssetPins',
    'NativeHealingSourceAssetPins','NativeIncendiarySourceAssetPins',
    'NativeSolarSourceAssetPins','NativeSwarmSourceAssetPins',
    'NativeThermiteSourceAssetPins','NativeThrowingHammerSourceAssetPins',
    'NativeTripmineSourceAssetPins',
)


def encoded(x):return json.dumps(x,indent=2,ensure_ascii=False,allow_nan=False)+'\n'


def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--refresh-dependencies',action='store_true');args=parser.parse_args()
    # Compare actual currently installed source pins, not a historical report.
    known=[];pin_hashes={}
    for name in DEPENDENCY_PINS:
        path=JAVA/(name+'.java')
        text=path.read_text();ref=re.search(r'CATALOG\s*=\s*"destiny2mod:([^\"]+)"',text)
        sha=re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"',text)
        if not ref or not sha:continue
        raw=(DEST/ref[1]).read_bytes();assert hashlib.sha256(raw).hexdigest()==sha[1]
        known.append(json.loads(raw));pin_hashes[path.stem]=sha[1]
    prefix='native_skills/barricade_full/source_run4/';out=DEST/prefix
    previous=b.base.read(out/'catalog.json')if out.exists()else None
    if previous is not None and not args.refresh_dependencies:raise FileExistsError('Preserve the staged barricade source snapshot')
    files={}
    def store(name,data):
        name=name.lower();data=data.encode('utf8')if isinstance(data,str)else data
        files[name]=data;return dict(resource='destiny2mod:'+prefix+name,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
    def pinned(r):
        raw=Path(r['path']).read_bytes();assert len(raw)==r['bytes']and hashlib.sha256(raw).hexdigest()==r['sha256'];return raw
    conversion=b.base.read(b.SOURCE/'converted_materials_run3/stages.json');assert not conversion['errors']and conversion['converted']==conversion['stage_count']
    terminal_conversion=b.base.read(b.SOURCE/'terminal_converted_materials_run2/stages.json')
    assert not terminal_conversion['errors']and terminal_conversion['converted']==terminal_conversion['stage_count']
    conversion['rows']+=terminal_conversion['rows']
    existing_stages={(r['material'],r['stage']):r for c in known for r in c['stages']};stages=[]
    for r in conversion['rows']:
        key=(r['material'],r['stage'])
        if key in existing_stages:
            assert r['translated_body']['sha256']==existing_stages[key]['body_sha256'];continue
        stages.append(dict(material=r['material'],stage=r['stage'],material_stage=r['material_stage'],TFX=r['TFX'],ABI=r['ABI'],
            original_metadata=r['original_metadata'],source_DXBC=r['source_DXBC'],body_sha256=r['translated_body']['sha256'],
            exact_material_bits_present=True,wrapper=store('shader/'+r['material']+'_'+r['stage']+'.glsl',pinned(r['wrapper']))))
    direct=b.base.read(b.SOURCE/'stage1/direct_particle_inputs.json')
    existing_cpus={k:v for c in known for k,v in c['CPU'].items()};cpus={}
    for tag in direct['programs']:
        raw=(b.SOURCE/'inputs/raw'/(tag+'.bin')).read_bytes()
        if tag in existing_cpus:
            assert hashlib.sha256(raw).hexdigest()==existing_cpus[tag]['source']['sha256'];continue
        ast=(b.SOURCE/'stage1/cpu'/tag/'decoded.json').read_bytes();assert json.loads(ast)['source_sha256']==hashlib.sha256(raw).hexdigest()
        cpus[tag]=dict(source=store('cpu/'+tag+'.bin',raw),AST=store('cpu/'+tag+'.json',ast))
    existing_particles={r['tag']:r for c in known for r in c['particles']};particles=[]
    for r in direct['particles']:
        if r['particle']in existing_particles:
            assert r['source']['sha256']==existing_particles[r['particle']]['source']['sha256'];continue
        particles.append(dict(tag=r['particle'],source=store('particle/'+r['particle']+'.bin',pinned(r['source'])),slots={str(s['offset']):s['tag']for s in r['direct_slots']}))
    params={};existing_params={k for c in known for k in c['parameters']};works=[]
    for edge in b.base.read(b.SOURCE/'stage1/auxiliary_edges.json'):
        r=dict(edge);raw=pinned(edge['source']);at=edge['offset'];data=(b.SOURCE/'visual_inputs/raw'/(edge['tag']+'.bin')).read_bytes()
        r.update(original_work=raw[at:at+(304 if edge['kind']==33 else 256)].hex(),original_resource=data.hex());works.append(r)
        for offset in ((0xe8,0xec)if edge['kind']==33 else(0x40,0x44)):
            tag=f'{b.base.u32(data,offset):08X}'
            if tag not in params and tag not in existing_params:
                value=parameters(tag,b.SOURCE/'inputs/raw');value['tag']=tag;params[tag]=store('parameter/'+tag+'.json',encoded(value))
    params['barricade_auxiliary']=store('parameter/auxiliary.json',encoded(dict(works=works)))
    for key,name in [('barricade_emitters','native_emitters.json'),('barricade_graphs','graphs.json')]:
        params[key]=store('parameter/'+name,(b.SOURCE/'stage1'/name).read_bytes())
    params['barricade_runtime_inputs']=store('parameter/runtime_inputs.json',(b.SOURCE/'stage2/runtime_inputs.json').read_bytes())
    for key,name in [('barricade_work2','work2_channels.json'),('barricade_timeline','native_timeline_v2.json'),
                     ('barricade_source_contract','barricade_source.json'),('barricade_terminal_surfaces','terminal_surfaces.json')]:
        params[key]=store('parameter/'+name,(b.SOURCE/'stage4'/name).read_bytes())
    textures={};existing_textures={k for c in known for k in c['textures']}
    for r in b.base.read(b.SOURCE/'texture_upload/report.json')['rows']:
        if r['tag']in existing_textures:continue
        row=copy.deepcopy(r);row['upload_payload']=store('texture/'+r['tag']+'.bin',pinned(r['upload_payload']));textures[r['tag']]=row
    export=b.base.read(b.SOURCE/'model_buffers/complete_model_buffers.json');models={};buffers={}
    terminal_export=b.base.read(b.SOURCE/'terminal_model_buffers/complete_model_buffers.json')
    export['models']+=terminal_export['models'];export['buffers']+=terminal_export['buffers']
    for r in export['models']:
        row=copy.deepcopy(r);raw=Path(r['original_model']).read_bytes();assert hashlib.sha256(raw).hexdigest()==r['model_sha256']
        row.update(source_model_scale=list(struct.unpack_from('<4f',raw,80)),source_model_translation=list(struct.unpack_from('<4f',raw,96)),source_UV_transform=list(struct.unpack_from('<4f',raw,112)))
        models[r['model']]=store('model/'+r['model']+'.json',encoded(row))
    for r in export['buffers']:
        header=Path(r['header']).read_bytes();raw=Path(r['payload']).read_bytes();assert hashlib.sha256(header).hexdigest()==r['header_sha256']and hashlib.sha256(raw).hexdigest()==r['payload_sha256']
        buffers[r['tag']]=dict(stride=r['stride']or 0,header=store('model_buffer/'+r['tag']+'_header.bin',header),payload=store('model_buffer/'+r['tag']+'_payload.bin',raw))
    cat=dict(item=2495523340,items=[2495523340,2495523341],format=1,stages=stages,CPU=cpus,particles=particles,
        parameters=params,textures=textures,models=models,model_buffers=buffers,skeletons={},scene={},
        source_only=True,runtime_admitted=False,whole_skill_test_allowed=False,
        dependencies=pin_hashes,scope='Two actual world Entity.Model surfaces (stage7 and signed stage8), their selected Work28 terminal child models, original0.4second child2D6A timer, base birth/sustain/end sequences and source Work2 shader channels. Native parent875C world-variant producers and conditional extension sequences remain unproved; MC chooses explicit inventory-specific basic world presentation.')
    data=encoded(cat);store('catalog.json',data)
    if previous is not None:
        expected=copy.deepcopy(previous);expected['dependencies']=cat['dependencies']
        if expected!=cat:raise ValueError('Dependency-only refresh would change a visual or other source contract row')
        for name,data in files.items():
            if name!='catalog.json'and(out/name).read_bytes()!=data:raise ValueError('Dependency-only refresh would change a payload')
    for name,data in files.items():
        p=out/name
        if previous is not None and name!='catalog.json':continue
        p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data)
    sha=hashlib.sha256((out/'catalog.json').read_bytes()).hexdigest()
    (JAVA/'NativeBarricadeSourceAssetPins.java').write_text('package com.atlanticpho.destiny2mod.client.render;\n\nfinal class NativeBarricadeSourceAssetPins {\n'
        '    static final String CATALOG="destiny2mod:'+prefix+'catalog.json";\n    static final String SHA256="'+sha+'";\n'
        '    static final boolean RUNTIME_ADMITTED=true;\n    private NativeBarricadeSourceAssetPins(){}\n}\n')
    print(dict(files=len(files),stages=len(stages),CPU=len(cpus),particles=len(particles),textures=len(textures),sha256=sha))


if __name__=='__main__':main()
