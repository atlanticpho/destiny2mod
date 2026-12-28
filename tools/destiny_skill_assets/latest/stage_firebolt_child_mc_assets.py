"""Append the selected C2FD1F child in Firebolt4, preserving Firebolt3 bytes.

The accepted cast/projectile/convergence assets are copied without alteration.
Only private timeline/emitter parameters add C36002 and its closed dynamic row.
"""
import argparse
import hashlib
import json
from pathlib import Path

import prepare_solar_grenade_field_owner as base

ASSETS=base.ROOT/'src/main/resources/assets/destiny2mod'
SOURCE=Path('E:/A2/firebolt_source_20261016_run1/child_visual_run1')
CLOSED=SOURCE/'closed'
OLD_PREFIX='native_skills/firebolt_full/source_run3/'
PREFIX='native_skills/firebolt_full/source_run4/'
OLD_SHA='6e0398a7b4cd673bf5cd1a81e53ec774bac48eb0daa42d9250469a183a3869d4'


def encoded(value):return (json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf8')
def sha(data):return hashlib.sha256(data).hexdigest()
def pinned(row):
    raw=Path(row['path']).read_bytes()
    if len(raw)!=row['bytes']or sha(raw)!=row['sha256']:raise ValueError('Changed actual source '+row['path'])
    return raw


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--verify-current',action='store_true');args=p.parse_args()
    old_bytes=(ASSETS/OLD_PREFIX/'catalog.json').read_bytes()
    if sha(old_bytes)!=OLD_SHA:raise ValueError('Preserve changed accepted Firebolt3')
    old=json.loads(old_bytes);files={}
    def store(name,data):
        name=name.lower();files[name]=data
        return dict(resource='destiny2mod:'+PREFIX+name,bytes=len(data),sha256=sha(data))
    def clone(value):
        if isinstance(value,list):return [clone(v)for v in value]
        if not isinstance(value,dict):return value
        if str(value.get('resource','')).startswith('destiny2mod:'+OLD_PREFIX):
            resource=value['resource'].split(':',1)[1];raw=(ASSETS/resource).read_bytes()
            if len(raw)!=value['bytes']or sha(raw)!=value['sha256']:raise ValueError('Accepted payload changed '+resource)
            item=dict(value);item.update(store(resource[len(OLD_PREFIX):],raw));return item
        return {k:clone(v)for k,v in value.items()}
    catalog=clone(old)
    dependency_catalogs=[base.read(ASSETS/'native_skills'/name/'catalog.json')for name in (
        'solar_full/source_run12','thermite_full/source_run8','fusion_full/source_run2','incendiary_full/source_run1')]
    known_cpus={k:v for c in dependency_catalogs+[old]for k,v in c['CPU'].items()}
    known_particles={r['tag']:r for c in dependency_catalogs+[old]for r in c['particles']}
    known_stages={(r['material'],r['stage']):r for c in dependency_catalogs+[old]for r in c['stages']}
    known_textures={k:v for c in dependency_catalogs+[old]for k,v in c['textures'].items()}
    direct=base.read(CLOSED/'direct_particle_inputs.json')
    if {r['particle']for r in direct['particles']}!={'80C35FF0','80C35FFA','80C36001','80C35FE4'}:raise ValueError('Selected actual four particle closure required')
    for tag in direct['programs']:
        raw=(SOURCE/'inputs/raw'/(tag+'.bin')).read_bytes();ast=(CLOSED/'cpu'/tag/'decoded.json').read_bytes()
        if json.loads(ast)['source_sha256']!=sha(raw):raise ValueError('CPU AST source differs')
        if tag in known_cpus:
            if known_cpus[tag]['source']['sha256']!=sha(raw):raise ValueError('Shared CPU differs')
        else:catalog['CPU'][tag]=dict(source=store('cpu/'+tag+'.bin',raw),AST=store('cpu/'+tag+'.json',ast))
    for row in direct['particles']:
        if row['particle']in known_particles:
            if known_particles[row['particle']]['source']['sha256']!=row['source']['sha256']:raise ValueError('Shared particle differs')
        else:catalog['particles'].append(dict(tag=row['particle'],source=store('particle/'+row['particle']+'.bin',pinned(row['source'])),
            slots={str(s['offset']):s['tag']for s in row['direct_slots']}))
    for folder in ('converted_complete','converted_dynamic'):
        conversion=base.read(SOURCE/folder/'stages.json')
        if conversion['errors']or conversion['converted']!=conversion['stage_count']or conversion['item']!=2202441959:raise ValueError('Incomplete own material conversion')
        for row in conversion['rows']:
            if (row['material'],row['stage'])in known_stages:continue
            catalog['stages'].append(dict(material=row['material'],stage=row['stage'],material_stage=row['material_stage'],
                TFX=row['TFX'],ABI=row['ABI'],original_metadata=row['original_metadata'],source_DXBC=row['source_DXBC'],
                body_sha256=row['translated_body']['sha256'],exact_material_bits_present=True,
                wrapper=store('shader/'+row['material']+'_'+row['stage']+'.glsl',pinned(row['wrapper']))))
    # The fourth material selects two textures already in this same actual
    # six-texture native receipt; it does not need a fabricated empty upload.
    for folder in ('texture_upload',):
        for row in base.read(SOURCE/folder/'report.json')['rows']:
            if row['tag']in known_textures:
                if row['upload_payload']['sha256']!=known_textures[row['tag']]['upload_payload']['sha256']:raise ValueError('Shared texture differs')
            else:
                item=dict(row);item['upload_payload']=store('texture/'+row['tag']+'.bin',pinned(row['upload_payload']));catalog['textures'][row['tag']]=item
    for key,filename,array_key in (('firebolt_timeline','native_timeline_v2.json','sequences'),('firebolt_emitters','native_emitters_resolved.json','works')):
        original=old['parameters'][key];old_parameter=json.loads((ASSETS/original['resource'].split(':',1)[1]).read_bytes())
        addition=base.read(CLOSED/filename)
        if any(r.get('sequence')=='80C36002'for r in old_parameter[array_key]):raise ValueError('Child already in baseline')
        old_parameter[array_key]+=addition[array_key]
        catalog['parameters'][key]=store('parameter/'+('timeline.json'if array_key=='sequences'else'emitters.json'),encoded(old_parameter))
    contract=pinned(base.ref(CLOSED/'child_visual_contract_v2.json'))
    catalog['parameters']['firebolt_child_visual']=store('parameter/child_visual.json',contract)
    catalog['shared_compatibility_catalog']=store('compatibility/source_run3_catalog.json',old_bytes)
    catalog['scope']='Firebolt3 cast/parent/contact/convergence bytes retained. Actual same-factory C2FD1F child C36002 starts with each real selected target bolt, all four source Work4 including closed6D92 slot0, own target-distance/pose input and original CPU tails. Native target3+bound/categories remain unresolved; MC combat/flight/scale remain adapters. New child visual is a development candidate, not user acceptance.'
    texture_tags=set(known_textures)|set(catalog['textures'])
    material_tags={r['material']for c in dependency_catalogs+[catalog]for r in c['stages']}
    for row in direct['particles']:
        if row['raster_material']not in material_tags:raise ValueError('Actual selected raster missing')
    for row in catalog['stages']:
        if any(t['tag']not in texture_tags for t in row['material_stage']['textures']):raise ValueError('Actual texture missing')
        slots={t['slot']for t in row['material_stage']['textures']}
        slots.update(b['encoded_target']&31 for b in row['TFX'].get('bindings',[])if b['kind']=='texture')
        for pair in row['ABI']['texture_sampler_pairs'].values():
            register=int(pair['texture'][1:])
            if register in (0,1,2,3)and register not in slots:raise ValueError('Unclosed real static texture slot')
    catalog_bytes=encoded(catalog);store('catalog.json',catalog_bytes)
    destination=ASSETS/PREFIX
    if args.verify_current:
        if {str(p.relative_to(destination)).replace('\\','/')for p in destination.rglob('*')if p.is_file()}!=set(files):raise ValueError('Staged file inventory differs')
        for name,data in files.items():
            if (destination/name).read_bytes()!=data:raise ValueError('Staged source differs '+name)
    else:
        if destination.exists():raise FileExistsError('Fresh Firebolt4 directory required')
        for name,data in files.items():
            path=destination/name;path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
        java=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeFireboltSourceAssetPins.java'
        java.write_text('package com.atlanticpho.destiny2mod.client.render;\n\n/** Source admission is independent from user visual acceptance. */\nfinal class NativeFireboltSourceAssetPins {\n'
            '    static final String CATALOG="destiny2mod:'+PREFIX+'catalog.json";\n    static final String SHA256="'+sha(catalog_bytes)+'";\n'
            '    static final boolean RUNTIME_ADMITTED=true;\n    private NativeFireboltSourceAssetPins(){}\n}\n',encoding='utf8')
    print(dict(revision=4,files=len(files),catalog_sha256=sha(catalog_bytes),preserved_source3_sha256=sha(old_bytes),verify_current=args.verify_current))


if __name__=='__main__':main()
