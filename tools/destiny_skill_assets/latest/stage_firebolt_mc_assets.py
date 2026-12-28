"""Stage only Firebolt-owned additions; preserve the accepted source catalogs."""
import hashlib
import argparse
import json
import struct
from pathlib import Path

import prepare_solar_grenade_field_owner as base
from stage_solar_grenade_light_inputs import parameters as decode_parameter

SOURCE=Path('E:/A2/firebolt_source_20261016_run1')
PREFIX='native_skills/firebolt_full/source_run1/'


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--response',action='store_true')
    ap.add_argument('--revision',type=int,default=2)
    args=ap.parse_args()
    if args.revision<2:raise ValueError('Response revisions start at2')
    prefix=f'native_skills/firebolt_full/source_run{args.revision}/' if args.response else PREFIX
    stage='stage2' if args.response else 'stage1'
    raw_inputs='response_inputs' if args.response else 'inputs'
    auxiliary_sources='response_auxiliary_sources' if args.response else 'auxiliary_sources'
    auxiliary_inputs='response_auxiliary_inputs' if args.response else 'auxiliary_inputs'
    root=base.ROOT/'src/main/resources/assets/destiny2mod'
    solar_path=root/'native_skills/solar_full/source_run12/catalog.json'
    thermite_path=root/'native_skills/thermite_full/source_run8/catalog.json'
    expected=('f79a0005feb60518ad3a3ac56e67589f42b42b47161acf7b14fc6b38baf62318',
              '40f9574464c5be6942fbad850cd0834de31056c6484af921bbc1a280635b37ca')
    for path,digest in zip((solar_path,thermite_path),expected):
        if hashlib.sha256(path.read_bytes()).hexdigest()!=digest:
            raise ValueError('Preserve changed baseline: '+str(path))
    fusion_path=root/'native_skills/fusion_full/source_run2/catalog.json'
    fusion_sha='12c6df49f0ca45ee08570d97a2914adc95aae021a26255b0ef37f9d742994782'
    if hashlib.sha256(fusion_path.read_bytes()).hexdigest()!=fusion_sha:raise ValueError('Preserve accepted Fusion')
    incendiary_path=root/'native_skills/incendiary_full/source_run1/catalog.json'
    incendiary_sha='cda56898e5cdcf19ea88275b29e69e1cbab22de8ef4d0ed8aa34fb1b54a19776'
    if hashlib.sha256(incendiary_path.read_bytes()).hexdigest()!=incendiary_sha:raise ValueError('Preserve accepted Incendiary')
    catalogs=[base.read(p) for p in (solar_path,thermite_path,fusion_path,incendiary_path)]
    destination=root/prefix
    if destination.exists():raise FileExistsError('Fresh Firebolt bundle required')
    files={}
    def store(name,data):
        name=name.lower()
        if isinstance(data,str):data=data.encode('utf8')
        files[name]=data
        return dict(resource='destiny2mod:'+prefix+name,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
    def encoded(value):return json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n'
    def pinned(row):
        raw=base.raw(row['path'])
        if len(raw)!=row['bytes']or hashlib.sha256(raw).hexdigest()!=row['sha256']:raise ValueError('Source changed')
        return raw
    known_stages={(r['material'],r['stage']):r for c in catalogs for r in c['stages']}
    stages=[]
    for folder in (('converted_materials_run1','converted_response_materials_run1','converted_response_flare_run1','converted_response_light_run1') if args.response else ('converted_materials_run1',)):
        conversion=base.read(SOURCE/folder/'stages.json')
        if conversion['errors']or conversion['converted']!=conversion['stage_count']or conversion['item']!=2202441959:
            raise ValueError('Incomplete or misidentified conversion')
        for row in conversion['rows']:
            if (row['material'],row['stage'])in known_stages:continue
            stages.append(dict(material=row['material'],stage=row['stage'],material_stage=row['material_stage'],
                TFX=row['TFX'],ABI=row['ABI'],original_metadata=row['original_metadata'],source_DXBC=row['source_DXBC'],
                body_sha256=row['translated_body']['sha256'],exact_material_bits_present=True,
                wrapper=store('shader/'+row['material']+'_'+row['stage']+'.glsl',pinned(row['wrapper']))))
    direct=base.read(SOURCE/stage/'direct_particle_inputs.json')
    known_cpus={k:v for c in catalogs for k,v in c['CPU'].items()}
    known_particles={r['tag']:r for c in catalogs for r in c['particles']}
    cpus={}
    for tag in direct['programs']:
        raw=(SOURCE/raw_inputs/'raw'/(tag+'.bin')).read_bytes()
        if tag in known_cpus:
            if hashlib.sha256(raw).hexdigest()!=known_cpus[tag]['source']['sha256']:raise ValueError('Shared CPU differs')
            continue
        ast=(SOURCE/stage/'cpu'/tag/'decoded.json').read_bytes()
        if json.loads(ast)['source_sha256']!=hashlib.sha256(raw).hexdigest():raise ValueError('CPU AST differs')
        cpus[tag]=dict(source=store('cpu/'+tag+'.bin',raw),AST=store('cpu/'+tag+'.json',ast))
    particles=[]
    for row in direct['particles']:
        if row['particle']in known_particles:
            if row['source']['sha256']!=known_particles[row['particle']]['source']['sha256']:raise ValueError('Shared particle differs')
            continue
        particles.append(dict(tag=row['particle'],source=store('particle/'+row['particle']+'.bin',pinned(row['source'])),
                              slots={str(r['offset']):r['tag']for r in row['direct_slots']}))
    known_params={k:v for c in catalogs for k,v in c['parameters'].items()}
    params={};works=[]
    for edge in base.read(SOURCE/stage/'auxiliary_edges_v2.json'):
        row=dict(edge);raw=pinned(edge['source']);at=edge['offset'];kind=edge['kind']
        resource=(SOURCE/auxiliary_sources/'raw'/(edge['tag']+'.bin')).read_bytes()
        if kind==39:
            # Only the exact newly followed source flare. Its scalar layout and
            # three element parameter resources match the existing consumer.
            rt=base.resource(raw,16)[1]
            work_row=base.array(raw,rt+0xd0,48)[edge['work']]
            runtime=work_row+32+struct.unpack_from('<q',raw,work_row+32)[0]
            row.update(original_work=raw[at:at+248].hex(),original_resource=resource.hex(),
                       original_runtime=raw[runtime:runtime+96].hex())
            element_rows=base.array(resource,0x20,12)
            if resource[8:0x18]!=bytes.fromhex('01010101010100000000003f00000000'):
                raise ValueError('A different flare policy needs its actual source consumer')
            row['selected_resource_element_count']=len(element_rows)
            row['elements']=[dict(zip(('material','parameters','flags'),struct.unpack_from('<3I',resource,i)))for i in element_rows]
            if len(element_rows)!=3 or any(r['flags']!=1 for r in row['elements']):raise ValueError('New flare primitive branch')
            row['main_parameters']=f'{base.u32(resource,0x18):08X}'
            # Work13's three opacity programs are actual constant-one source
            # curves, with zero fade times, as in the existing Work39 consumer.
            from hud_transition import decode_scalar_curve
            for field in (0x40,0x88,0xd0):
                curve=decode_scalar_curve(raw,at+field,'latest',input_name='source_work_age')
                if curve['expression']!={'op':'constant','value':[1.0,1.0,1.0,1.0]}:
                    raise ValueError('New flare opacity requires its actual curve adapter: '+str(curve))
            if any(struct.unpack_from('<f',raw,at+field)[0]!=0 for field in (0x80,0xc8)):
                raise ValueError('New flare opacity fade branch')
            for tag in [row['main_parameters']]+[f"{r['parameters']:08X}"for r in row['elements']]:
                if tag not in known_params and tag not in params:
                    value=decode_parameter(tag,SOURCE/auxiliary_inputs/'raw');value['tag']=tag
                    params[tag]=store('parameter/'+tag+'.json',encoded(value))
            works.append(row)
            continue
        row.update(original_work=raw[at:at+(304 if kind==33 else 256)].hex(),original_resource=resource.hex())
        offsets=(0xe8,0xec)if kind==33 else(0x40,0x44)
        for offset in offsets:
            tag=f'{base.u32(resource,offset):08X}'
            if tag not in known_params and tag not in params:
                value=decode_parameter(tag,SOURCE/auxiliary_inputs/'raw');value['tag']=tag
                params[tag]=store('parameter/'+tag+'.json',encoded(value))
        works.append(row)
    models=base.read(SOURCE/('response_particle_models' if args.response else 'particle_models')/'particle_models/models.json')
    mapping={r['particle']:r['model']for r in models}
    if any(m not in {k for c in catalogs for k in c['models']}for m in mapping.values()):
        raise ValueError('Actual selected geometry1 model not staged')
    params.update(firebolt_auxiliary=store('parameter/auxiliary.json',encoded(dict(item=2202441959,works=works))),
        firebolt_geometry=store('parameter/geometry.json',encoded(dict(particle_models=mapping))),
        firebolt_timeline=store('parameter/timeline.json',(SOURCE/stage/'native_timeline_v2.json').read_bytes()),
        firebolt_emitters=store('parameter/emitters.json',(SOURCE/stage/'native_emitters.json').read_bytes()))
    textures={}
    for folder in (('texture_upload_run2','response_texture_upload_run1') if args.response else ('texture_upload_run2',)):
        for row in base.read(SOURCE/folder/'report.json')['rows']:
            item=dict(row);item['upload_payload']=store('texture/'+row['tag']+'.bin',pinned(row['upload_payload']));textures[row['tag']]=item
    material_tags={r['material']for r in stages}|{k[0]for k in known_stages}
    texture_tags={k for c in catalogs for k in c['textures']}|set(textures)
    for row in direct['particles']:
        if any(s['tag']!='FFFFFFFF'and s['tag']not in material_tags for s in row['direct_slots'][1:]):raise ValueError('Missing actual material')
    for work in works:
        if work['kind']==33:
            resource=bytes.fromhex(work['original_resource'])
            for offset in range(0xd0,0xe8,4):
                tag=f'{base.u32(resource,offset):08X}'
                if tag!='FFFFFFFF'and tag not in material_tags:raise ValueError('Missing actual light material: '+tag)
        if work['kind']==39:
            for element in work['elements']:
                if f"{element['material']:08X}"not in material_tags:raise ValueError('Missing actual flare material')
    for row in stages:
        if any(t['tag']not in texture_tags for t in row['material_stage']['textures']):raise ValueError('Missing actual texture')
        if row['stage']=='Pixel':
            slots={t['slot']for t in row['material_stage']['textures']}
            slots.update(v['encoded_target']&31 for v in row['TFX'].get('bindings',[])if v['kind']=='texture')
            for pair in row['ABI']['texture_sampler_pairs'].values():
                register=int(pair['texture'][1:])
                if register in (0,1,2)and register not in slots:
                    raise ValueError('Incomplete actual static texture enumeration: '+row['material']+' '+pair['texture'])
    catalog=dict(item=2202441959,format=1,stages=stages,CPU=cpus,particles=particles,parameters=params,
        textures=textures,models={},model_buffers={},skeletons={},scene={},base_catalog_sha256=expected[0],
        thermite_catalog_sha256=expected[1],fusion_catalog_sha256=fusion_sha,incendiary_catalog_sha256=incendiary_sha,source_only=True,runtime_admitted=False,whole_skill_test_allowed=False,
        scope=('Exact cast/projectile/contact and typed29CC response C2FCFB/C358DA, including original inward GPU motion; MC contact/target event mapping remains explicit' if args.response else 'Exact cast/projectile/2AA1 contact message; target steering and own-source trail placement are explicit MC adapters, not a recovered native bolt prefab selection'))
    text=encoded(catalog);digest=hashlib.sha256(text.encode()).hexdigest();store('catalog.json',text)
    for name,data in files.items():
        path=destination/name;path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
    java=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeFireboltSourceAssetPins.java'
    java.write_text('package com.atlanticpho.destiny2mod.client.render;\n\n'
        '/** Source admission is independent from user visual acceptance. */\n'
        'final class NativeFireboltSourceAssetPins {\n'
        '    static final String CATALOG="destiny2mod:'+prefix+'catalog.json";\n'
        '    static final String SHA256="'+digest+'";\n'
        '    static final boolean RUNTIME_ADMITTED=true;\n'
        '    private NativeFireboltSourceAssetPins(){}\n}\n',encoding='utf8')
    print(dict(stages=len(stages),CPU=len(cpus),particles=len(particles),files=len(files),sha256=digest))


if __name__=='__main__':main()
