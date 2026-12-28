"""Append selected distance-event surface projections and visual exit works.

The C333B2 child is behind C394E2 group5's imported2DD6E239 predicate.
Its declarations are not admitted as an unconditional continuation here.
"""
import copy
import hashlib
import json
import re
import struct
from pathlib import Path

import prepare_solar_grenade_field_owner as base


def main():
    source = Path('E:/A2/thermite_source_20261015_run1')
    root = base.ROOT/'src/main/resources/assets/destiny2mod'
    before = 'native_skills/thermite_full/source_run5/'
    after = 'native_skills/thermite_full/source_run8/'
    old = root/before
    destination = root/after
    catalog_bytes = (old/'catalog.json').read_bytes()
    assert hashlib.sha256(catalog_bytes).hexdigest() == '803aaf8d197e5b6504b50330108afdfe3f8a5c35eb937a8b1c63c27e18ded47b'
    solar_bytes = (root/'native_skills/solar_full/source_run12/catalog.json').read_bytes()
    assert hashlib.sha256(solar_bytes).hexdigest() == 'f79a0005feb60518ad3a3ac56e67589f42b42b47161acf7b14fc6b38baf62318'
    solar = json.loads(solar_bytes)
    catalog = json.loads(catalog_bytes)
    files = {}

    def encoded(value):
        return (json.dumps(value,indent=2,ensure_ascii=False,allow_nan=False)+'\n').encode()

    def store(name,data):
        name = name.lower()
        assert '..' not in Path(name).parts
        files[name] = data
        return dict(resource='destiny2mod:'+after+name,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())

    def copy_refs(value):
        if isinstance(value,list):
            return [copy_refs(row) for row in value]
        if not isinstance(value,dict):
            return value
        result = {k:copy_refs(v) for k,v in value.items()}
        if result.get('resource','').startswith('destiny2mod:'+before):
            name=result['resource'].split(before,1)[1]
            payload=(old/name).read_bytes()
            assert len(payload)==result['bytes'] and hashlib.sha256(payload).hexdigest()==result['sha256']
            result=store(name,payload)
        return result

    catalog = copy_refs(catalog)

    def pinned(reference):
        payload=Path(reference['path']).read_bytes()
        assert len(payload)==reference['bytes'] and hashlib.sha256(payload).hexdigest()==reference['sha256']
        return payload

    materials=base.read(source/'terminal_converted/stages.json')
    assert not materials['errors'] and materials['converted']==materials['stage_count']==7
    projection=base.read(source/'selected_work34_converted/stages.json')
    assert not projection['errors'] and projection['converted']==projection['stage_count']==4
    materials['rows']+=projection['rows']
    existing_stages={(r['material'],r['stage']):r for r in solar['stages']+catalog['stages']}
    for row in materials['rows']:
        existing=existing_stages.get((row['material'],row['stage']))
        if existing:
            assert existing['wrapper']['sha256']==row['wrapper']['sha256']
            assert existing['source_DXBC']['sha256']==row['source_DXBC']['sha256']
            continue
        catalog['stages'].append(dict(material=row['material'],stage=row['stage'],
            material_stage=row['material_stage'],TFX=row['TFX'],ABI=row['ABI'],
            original_metadata=row['original_metadata'],source_DXBC=row['source_DXBC'],
            body_sha256=row['translated_body']['sha256'],
            wrapper=store('shader/'+row['material']+'_'+row['stage']+'.glsl',pinned(row['wrapper'])),
            exact_material_bits_present=True))
    direct=base.read(source/'terminal_stage/direct_particle_inputs.json')
    for tag in direct['programs']:
        payload=(source/'terminal_inputs/raw'/(tag+'.bin')).read_bytes()
        ast_path=source/'terminal_stage/cpu'/tag/'decoded.json'
        assert base.read(ast_path)['source_sha256']==hashlib.sha256(payload).hexdigest()
        existing=catalog['CPU'].get(tag,solar['CPU'].get(tag))
        if existing:
            assert existing['source']['sha256']==hashlib.sha256(payload).hexdigest()
            continue
        catalog['CPU'][tag]=dict(source=store('cpu/'+tag+'.bin',payload),AST=store('cpu/'+tag+'.json',ast_path.read_bytes()))
    for row in direct['particles']:
        existing=next((r for r in catalog['particles']+solar['particles'] if r['tag']==row['particle']),None)
        if existing:
            assert existing['source']['sha256']==row['source']['sha256']
            continue
        catalog['particles'].append(dict(tag=row['particle'],source=store('particle/'+row['particle']+'.bin',pinned(row['source'])),
            slots={str(slot['offset']):slot['tag'] for slot in row['direct_slots']}))

    def parameter(name):
        reference=catalog['parameters'][name]
        return json.loads(files[reference['resource'].split(after,1)[1]])

    timeline=parameter('thermite_timeline')
    extra=base.read(source/'wave_links_stage/native_timeline_v2.json')
    selected=[r for r in extra['sequences'] if r['sequence']=='80C394E2']
    assert len(selected)==1 and selected[0]['mc_phase']=='HANDOFF'
    gate=selected[0]['groups'][5]['start_predicate']
    assert gate['source_channel_index']==0 and selected[0]['bound_keys'][0]=='2DD6E239'
    timeline['sequences']+=selected
    spatial=base.read(source/'work34_stage/native_timeline_v2.json')['sequences']
    assert len(spatial)==1 and spatial[0]['sequence']=='80C394E9'
    assert not any(g['start_predicate'] or g['finish_predicate'] or g['channel_gate'] for g in spatial[0]['groups'])
    timeline['sequences']+=spatial
    catalog['parameters']['thermite_timeline']=store('parameter/timeline.json',encoded(timeline))
    emitters=parameter('thermite_emitters')
    extra=base.read(source/'wave_links_stage/native_emitters.json')
    emitters['works'] += [r for r in extra['works'] if r['sequence']=='80C394E2']
    catalog['parameters']['thermite_emitters']=store('parameter/emitters.json',encoded(emitters))
    auxiliary=parameter('thermite_auxiliary')
    auxiliary['works']+=base.read(source/'terminal_auxiliary/definitions.json')['works']
    catalog['parameters']['thermite_auxiliary']=store('parameter/auxiliary.json',encoded(auxiliary))
    declarations=[]
    for work in spatial[0]['works']:
        if work['kind']!=34:continue
        raw=pinned(spatial[0]['source']);at=work['offset'];tag=f'{struct.unpack_from("<I",raw,at+0x20)[0]:08X}'
        payload=(source/'selected_work34/raw'/(tag+'.bin')).read_bytes()
        assert len(payload)==112 and payload[0x5e:0x60]==bytes(2)
        assert struct.unpack_from('<f',payload,0x54)[0]==0
        declarations.append(dict(sequence='80C394E9',work=work['index'],source_sequence=spatial[0]['source'],offset=at,
            original_work=raw[at:at+256].hex(),tag=tag,original_resource=payload.hex(),source=base.ref(source/'selected_work34/raw'/(tag+'.bin'))))
    catalog['parameters']['thermite_ground_projection']=store('parameter/ground_projection.json',encoded(dict(works=declarations,
        source_readers=['19045D0','1AEDB0','1AE4A0'],MC_boundary='MC terrain depth/normals and opacity47 input; no native resource pool transplant',visual_acceptance_passed=False)))
    for row in base.read(source/'work34_texture_upload/report.json')['rows']:
        assert row['tag'] not in solar['textures'] and row['tag'] not in catalog['textures']
        item=copy.deepcopy(row);item['upload_payload']=store('texture/'+row['tag']+'.bin',pinned(row['upload_payload']))
        catalog['textures'][row['tag']]=item

    #Actual shader and declaration dependency checks, in addition to file hashes.
    material_tags={r['material'] for r in solar['stages']+catalog['stages']}
    texture_tags=set(solar['textures'])|set(catalog['textures'])
    cpus=set(solar['CPU'])|set(catalog['CPU'])
    for row in catalog['particles']:
        assert row['slots']['0'] in cpus
        for offset,tag in row['slots'].items():
            if offset!='0' and tag!='FFFFFFFF':assert tag in material_tags,(row['tag'],offset,tag)
    for row in catalog['stages']:
        for texture in row['material_stage']['textures']:
            assert texture['tag'] in texture_tags,(row['material'],texture['tag'])
    for row in auxiliary['works']:
        for key in ['shading','visibility','weight','effect']:
            if key in row:assert row[key] in solar['parameters'] or row[key] in catalog['parameters']
    catalog['scope']='Thermite cast, projectile, direct field, primary distance host, six selected C3042C surface projection events and C30421 visual exit. C394E2 group5 remains gated by its original imported2DD6E239 input; no unconditional return wave is admitted.'
    #Source files retain the source-only receipt contract. Java Pins controls
    #runtime admission; catalog metadata must not impersonate that authority.
    catalog['runtime_admitted']=False
    catalog['whole_skill_test_allowed']=False
    catalog['visual_acceptance_passed']=False
    digest=store('catalog.json',encoded(catalog))['sha256']
    if destination.exists():
        #An exact rerun is safe; differing staged work is never overwritten.
        assert {str(p.relative_to(destination)).replace('\\','/'):p.read_bytes() for p in destination.rglob('*') if p.is_file()}==files
    else:
        for name,payload in files.items():
            path=destination/name;path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(payload)
    java=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeThermiteSourceAssetPins.java'
    value=java.read_text(encoding='utf8')
    assert any(h in value for h in ['803aaf8d197e5b6504b50330108afdfe3f8a5c35eb937a8b1c63c27e18ded47b','4468a9ce3bd4072085e30cdaee93be213a7afafb8fcd975897ad258a86aa802b','dcf27f93e69d075d4a7eb16dab66311810ea318645335e5a733263d5d97723a3',digest])
    value=re.sub(r'native_skills/thermite_full/source_run\d+/',after,value)
    value=re.sub(r'(?<=SHA256=")[0-9a-f]{64}',digest,value)
    java.write_text(value,encoding='utf8')
    print(dict(files=len(files),stages=len(catalog['stages']),CPU=len(catalog['CPU']),particles=len(catalog['particles']),catalog_sha256=digest,
        source_added='C3042C surface projection works and C30421 unconditional visual works',visual_acceptance_passed=False))


if __name__=='__main__':main()
