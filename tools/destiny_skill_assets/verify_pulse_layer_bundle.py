"""Independently verify the expanded original-resource HTML study.

Checks source bytes, original mip payloads, CPU/GPU input provenance, material
bindings and inline packaging. Only writes html_layers/bundle_check.json.
Browser evidence is optional while preparing the page; --require-browser makes
its absence an error. Neither mode proves real skill dispatch or visual fidelity.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import base64
import hashlib
import io
import json
import math
import re
import sqlite3
import struct
from pathlib import Path

from PIL import Image

ROOT=_project_path(Path(__file__)).resolve().parents[2]
SOURCE=_project_path(ROOT/'art/abilities/d2_pulse_86657')
DEST=SOURCE/'analysis/html_layers'
OLD=SOURCE/'analysis/html_repro'
FROZEN_HTML_SHA='dae6870881568040d1d8dcf6dd33b95d2eab799518cac81b25245fe4439af680'
CHECKED={}
PACKAGE_DB=None


def sha(data):
    return hashlib.sha256(data).hexdigest()


def strict_json(text):
    def bad(value):
        raise ValueError('Non-finite JSON literal '+value)
    return json.loads(text,parse_constant=bad)


def read_json(path):
    return strict_json(path.read_text(encoding='utf-8-sig'))


def assignment(path,name):
    text=path.read_text(encoding='utf-8-sig')
    match=re.fullmatch(r'\s*window\.'+re.escape(name)+r'\s*=\s*(\{.*\})\s*;?\s*',text,re.S)
    assert match, f'{path.name}: expected static JSON assignment'
    return strict_json(match.group(1))


def records(value):
    if isinstance(value,list):
        return value
    return [dict(path=key,**{k:v for k,v in row.items() if k!='path'}) if 'path' not in row else row for key,row in value.items()]


def check_files(value,base):
    result=0
    for row in records(value):
        path=base/row['path']
        with path.open('rb') as handle:
            digest=hashlib.file_digest(handle,'sha256').hexdigest()
        assert digest==row['sha256'] and path.stat().st_size==row['bytes'], str(path)
        CHECKED[str(path.resolve())]=dict(bytes=row['bytes'],sha256=digest)
        result+=1
    return result


def finite(v,size):
    assert len(v)==size
    assert all(isinstance(x,(int,float)) and math.isfinite(x) for x in v)


def f32(value):
    return struct.unpack('<f',struct.pack('<f',value))[0]


def bits(value):
    return struct.unpack('<I',struct.pack('<f',value))[0]


def u32(data,offset):
    return struct.unpack_from('<I',data,offset)[0]


def package_reference(tag):
    result=PACKAGE_DB.execute('SELECT class FROM entries WHERE hash=?',(int(tag,16),)).fetchone()
    assert result, 'Original package index misses '+tag
    return f'{result[0]:08X}'


def relative(data,offset):
    target=offset+struct.unpack_from('<q',data,offset)[0]
    assert 0<=target<len(data)
    return target


def typed_array(data,offset,stride,element_class):
    count=struct.unpack_from('<Q',data,offset)[0]
    if not count:
        return []
    head=relative(data,offset+8)
    assert count<100000 and head>=4 and head+16+count*stride<=len(data)
    assert u32(data,head-4)==0x80809FBD and struct.unpack_from('<Q',data,head)[0]==count
    assert u32(data,head+8)==element_class
    return range(head+16,head+16+count*stride,stride)


def raw(tag,source_rows):
    candidates=[_project_path(ROOT/r['path']) for r in source_rows if _project_path(Path(r['path'])).name==tag+'.bin' and '/raw/' in r['path'].replace('\\','/')]
    if not candidates:
        candidates=[SOURCE/'raw'/(tag+'.bin')]
    values=[p.read_bytes() for p in candidates if p.is_file()]
    assert values and all(b==values[0] for b in values), 'Ambiguous or missing original raw '+tag
    return values[0]


def source_work(layer,source_rows):
    data=raw(layer['sequence'],source_rows)
    definition=relative(data,24)
    works=list(typed_array(data,definition+0x168,24,0x808093E6))
    row=works[layer['workIndex']]
    assert u32(data,row)==int(layer['sequence'],16) and u32(data,row+4)==0x808093E5
    node=relative(data,row+16)
    assert u32(data,node)==int(layer['sequence'],16) and u32(data,node+4)==0x80806CC5
    tags=[u32(data,o+16) for o in typed_array(data,node+0x40,24,0x80806CC8)]
    assert int(layer['particle'],16) in tags
    start,_,duration=struct.unpack_from('<3f',data,node+32)
    if 'sourceWorkStartSeconds' in layer:
        assert layer['sourceWorkStartSeconds']==start
    if 'sourceWorkStartField' in layer:
        assert layer['sourceWorkStartField']==start and layer['sourceWorkDurationField']==duration
        assert layer['sourceWorkNodeOffset']==node
        if 'sourceParticleFieldOffset' in layer:
            assert u32(data,layer['sourceParticleFieldOffset'])==int(layer['particle'],16)
    particle=raw(layer['particle'],source_rows)
    assert f'{u32(particle,0):08X}'==layer['program'] and f'{u32(particle,20):08X}'==layer['material']
    return particle


def texture_check(assets,manifest,source_rows):
    levels=0
    old_tags=set(assignment(OLD/'assets.js','D2_PULSE_ASSETS')['textures'])
    old_levels=new_levels=0
    for tag,t in assets['textures'].items():
        expected={**t,'levels':[{k:v for k,v in row.items() if k!='rgba_base64'} for row in t['levels']]}
        assert expected==manifest['textures'][tag]
        header=raw(tag,source_rows)
        fmt=u32(header,4)
        width,height,depth,layers=struct.unpack_from('<4H',header,14)
        assert depth==layers==1 and fmt==t['dxgi']
        assert (width,height)==(t['width'],t['height']) and header[23]==t['mip_count']
        assert t['srgb']==(fmt in (29,72,78)) and t['webgl_internal_format']==('SRGB8_ALPHA8' if t['srgb'] else 'RGBA8')
        assert t['mip_generation'] is False and t['vertical_flip'] is False and t['browser_color_conversion'] is False
        pieces=[]
        for piece in t['pieces']:
            part=raw(piece['tag'],source_rows)
            assert sha(part)==piece['sha256'] and len(part)==piece['bytes']
            pieces.append(part)
        large=u32(header,0x24)
        if large not in (0,0xffffffff):
            assert len(pieces)==2 and t['pieces'][0]['tag']==f'{large:08X}'
        else:
            assert len(pieces)==1
        payload=b''.join(pieces)
        assert t['pieces'][-1]['tag']==package_reference(tag)
        assert len(payload)==u32(header,0)
        offset=0;sizes=[]
        assert len(t['levels'])==t['mip_count']
        for index,row in enumerate(t['levels']):
            w,h=max(1,width>>index),max(1,height>>index)
            size=w*h*4 if fmt==29 else max(1,(w+3)//4)*max(1,(h+3)//4)*(16 if fmt in (77,78,83) else 8)
            sizes.append(size)
            assert row['level']==index and (row['width'],row['height'])==(w,h)
            assert row['encoded_offset']==offset and row['encoded_bytes']==size
            assert sha(payload[offset:offset+size])==row['encoded_sha256']
            rgba=base64.b64decode(row['rgba_base64'],validate=True)
            assert len(rgba)==w*h*4 and sha(rgba)==row['rgba_sha256']
            with Image.open(DEST/row['png']) as image:
                assert image.convert('RGBA').tobytes()==rgba
            if fmt==80:
                assert all(rgba[i+1]==rgba[i+2]==0 and rgba[i+3]==255 for i in range(0,len(rgba),4))
            if fmt==83:
                assert all(rgba[i+2]==0 and rgba[i+3]==255 for i in range(0,len(rgba),4))
            offset+=size;levels+=1
        assert offset==len(payload)
        if len(pieces)==2:
            assert len(pieces[0])==sum(sizes[:header[24]])
        if tag in old_tags:
            old_levels+=t['mip_count']
        else:
            new_levels+=t['mip_count']
    assert old_levels==52
    # The current four rendered layers add six textures / 55 original mips.
    # A later GPU layer may add more; each additional level is checked above.
    assert new_levels>=55 and levels==old_levels+new_levels
    renderer=(DEST/'renderer.js').read_text(encoding='utf-8-sig')
    assert not re.search(r'\.\s*generateMipmap\s*\(',renderer)
    return dict(textures=len(assets['textures']),mip_levels=levels,frozen_layer_mips=old_levels,additional_mips=new_levels,generated_mips=False)


def expression(node,case):
    kind=node['kind']
    if kind=='constant_vec4':
        return node['value']
    if kind=='extern_vec4':
        assert node['extern']==25
        return case['synthetic_extern25_vec'+str(node['index'])]
    if kind=='extern_float':
        assert node['extern']==26
        value=case['synthetic_extern26_float'+str(node['index'])]
        return [value]*4
    assert kind in ('multiply','subtract')
    a,b=expression(node['left'],case),expression(node['right'],case)
    return [f32(f32(x)*f32(y) if kind=='multiply' else f32(x)-f32(y)) for x,y in zip(a,b,strict=True)]


def material_check(assets,manifest,source_rows):
    binding_path=SOURCE/'analysis/extra_materials/material_bindings.json'
    document=read_json(binding_path)
    check_files(document['source_files'],ROOT)
    assert document['source_bindings_verified_under_synthetic_inputs'] and document['native_vs_cases']==9
    table={row['tag']:row for row in document['materials']}
    checked=[]
    for layer in assets['layers']:
        if layer['id'] not in ('core_sheet','core_network','radial_particles'):
            continue
        tag=layer['material'];native=raw(tag,source_rows);material=assets['materials'][layer['id']]
        record=table[tag]
        assert sha(native)==record['material_sha256']
        assert material['originalMaterialVmVerified']
        assert material['bindings']==manifest['material_bindings'][layer['id']]
        for stage,code_offset,constants_offset in [('vs',0x68,0x98),('ps',0x2e8,0x318)]:
            saved=record['stages'][stage]
            code=bytes(native[o] for o in typed_array(native,code_offset,1,0x80800009)).hex()
            assert code==saved['code_hex']==material['bindingCodeHex'][stage]
            assert material['bindings'][stage]==saved['assignments']
            default=saved['shader_cb0_default_source']
            if default['kind']=='package_buffer':
                assert stage=='ps' and default['field_offset']==0x34c
                assert f'{u32(native,0x34c):08X}'==default['header'] and default['inline_array_is_not_shader_cb0']
                assert package_reference(default['header'])==default['buffer']
                blob=raw(default['buffer'],source_rows)
                assert len(blob)==default['bytes'] and sha(blob)==default['sha256']
                expected=[list(v) for v in struct.iter_unpack('<4f',blob)]
                inline=[list(struct.unpack_from('<4f',native,o)) for o in typed_array(native,constants_offset,16,0x80800090)]
                assert expected!=inline
            else:
                assert default['kind']=='inline_array' and default['field_offset']==constants_offset
                expected=[list(struct.unpack_from('<4f',native,o)) for o in typed_array(native,constants_offset,16,0x80800090)]
            assert expected==saved['shader_cb0_defaults']==material[stage]
            native_cases=saved.get('native_execution')
            if native_cases:
                assert native_cases['passed'] and not native_cases['original_code_modified'] and len(native_cases['cases'])==3
                for code_source in native_cases['original_section_sources']:
                    assert sha((_project_path(ROOT/'build/native-d2-probe'/code_source['file'])).read_bytes())==code_source['sha256']
                for case in native_cases['cases']:
                    assert case['bit_equal']
                    results={row['register']:row for row in case['outputs']}
                    for assignment in saved['assignments']:
                        assert assignment['destination']['kind']=='cb0'
                        computed=expression(assignment['source'],case)
                        output=results[assignment['destination']['register']]
                        assert [bits(x) for x in computed]==output['bits']==[bits(x) for x in output['value']]
        vs=material['bindings']['vs']
        if layer['id'] in ('core_sheet','core_network'):
            expected_weight=103 if layer['id']=='core_sheet' else 82
            weight=next(x for x in vs if x['destination']['register']==expected_weight)
            assert weight['source']==dict(kind='extern_float',extern=26,index=77)
            special=next(x['source'] for x in vs if x['destination']['register']==113)
            assert special['kind']=='subtract' and special['right']['kind']=='multiply'
            assert special['right']['left']==dict(kind='extern_float',extern=26,index=71)
            assert bits(special['left']['value'][0])==bits(.3)
            assert bits(special['right']['right']['value'][0])==bits(1.301)
            test=dict(synthetic_extern26_float71=0,synthetic_extern26_float77=.625,synthetic_extern25_vec0=[1,0,0,0])
            assert expression(special,test)==[f32(.3),1,1,1]
        checked.append(layer['id'])
    return dict(layers=checked,native_vs_cases=9,package_ps_defaults_verified=True,cb113_is_expression=True)


def cpu_check(data,extra,manifest,asset_layers,source_rows):
    assert extra['schemaVersion']==1 and 0<extra['dt']<=1/60
    check_files(manifest['sourceFiles'],ROOT);check_files(manifest['tools'],ROOT);check_files(manifest['outputs'],DEST)
    for row in (manifest['mathImportAdapter']['originalExecutable'],manifest['mathImportAdapter']['hostRuntime']):
        check_files([row],_project_path(Path()))
    results={}
    layers={key:value for key,value in data.items() if key in ('lightning','shell')}
    layers.update(extra['layers'])
    for name,layer in layers.items():
        program=raw(layer['program'],source_rows)
        attr_count=program[0x142]
        assert attr_count==program[0x48]
        assert not any(u32(source_work(dict(layer,material=next((l['material'] for l in asset_layers if l['id']==name),layer.get('material'))),source_rows),o)!=0xffffffff for o in (4,8,16))
        if name in extra['layers']:
            assert layer['attributeCount']==attr_count
            assert layer['sourceSemantics']=={f'{o:02X}':dict(bank=program[0x80+o],scalar=program[0x81+o]) for o in range(0,0x6e,2)}
        if name in {l['id'] for l in asset_layers}:
            assert next(l for l in asset_layers if l['id']==name)['attributes']==attr_count
        defaults=[list(struct.unpack_from('<4f',program,o)) for o in typed_array(program,8,16,0x80800090)]
        previous=-1;seen=set();births=0;max_alive=0
        for frame in layer['frames']:
            assert math.isfinite(frame['time']) and frame['time']>previous
            previous=frame['time'];births+=frame['birthCount']
            assert frame['recordWeight']==1 and isinstance(frame['emitterEnabled'],bool)
            assert len(frame['emitterBank5'])==7
            for row in frame['emitterBank5']:
                finite(row,4)
            if 'nativeBank6' in frame:
                assert frame['nativeBank6']==defaults
            ids={p['id'] for p in frame['particles']}
            assert len(ids)==len(frame['particles']) and len(ids-seen)==frame['birthCount']
            seen.update(ids);max_alive=max(max_alive,len(ids))
            for p in frame['particles']:
                assert len(p['attributes'])==(attr_count if name in extra['layers'] else 8)
                for row in p['attributes']:
                    finite(row,4)
                assert math.isfinite(p['lifetime']) and p['lifetime']>0 and 0<=p['age']<=1
                flat=[x for row in p['attributes'] for x in row]
                for field,offset,count in [('age',0,1),('position',0x0c,3),('velocity',0x0e,3)]:
                    bank,scalar=program[0x80+offset:0x82+offset]
                    assert bank==1
                    assert flat[scalar:scalar+count]==([p[field]] if count==1 else p[field])
        assert births>0 and max_alive>0
        if name in manifest['checks']:
            check=manifest['checks'][name]
            assert check['totalBirths']==births and check['maxAlive']==max_alive and check['finite']
            samples=read_json(DEST/check['sampleFile'])
            for birth in samples['births']:
                seed=birth['seedBefore'];draws=0
                for phase in birth['rngPhases']:
                    assert phase['seedBefore']==seed
                    for _ in range(phase['rngDraws']):
                        seed=(seed*1664525+1013904223)&0xffffffff
                    assert phase['seedAfter']==seed
                    draws+=phase['rngDraws']
                    assert phase['nativeBankSnapshot']['bank6']==defaults
                assert draws==birth['rngDraws'] and seed==birth['seedAfter']
            for sample in samples['nativeUpdates']:
                assert [[bits(x) for x in row] for row in sample['attributes']]==sample['attributesBits']
        results[name]=dict(frames=len(layer['frames']),attributes=attr_count,births=births,maximum_alive=max_alive)
    return results


def gpu_check(assets,source_rows):
    path=DEST/'data-gpu.js'
    admitted=any(l['id']=='radial_particles' for l in assets['layers'])
    if not path.is_file():
        assert not admitted
        return dict(present=False,rendered=False)
    manifest_path=DEST/'gpu_inputs_manifest.json'
    assert manifest_path.is_file(), 'GPU data exists without provenance manifest'
    manifest=read_json(manifest_path)
    for key,base in [('sourceFiles',ROOT),('tools',ROOT),('outputs',ROOT)]:
        check_files(manifest[key],base)
    source_rows=source_rows+records(manifest['sourceFiles'])
    gpu=assignment(path,'D2_PULSE_GPU_DATA')
    assert gpu['schemaVersion']==1 and 0<gpu['dt']<=f32(1/60)
    execution=manifest['nativeExecution']
    assert execution['backend']=='Original unmodified DXBC on D3D11 hardware'
    assert execution['finite'] and execution['replayExact'] and execution['dispatches']>0
    assert execution['repeatedDispatches']==execution['dispatches'] and not execution['shaderTranslationUsedForCompute']
    assert execution['originalSkillDispatchVerified'] is False and execution['collisionAcceptanceVerified'] is False
    assert execution['originalLiveInputsVerified'] is False
    assert manifest['originalSkillDispatchVerified'] is False and manifest['minecraftRuntimeExportPerformed'] is False
    samples=read_json(DEST/'gpu_samples.json')
    assert samples['finite'] and samples['replayExact'] and samples['dispatches']==execution['dispatches']
    assert samples['sourceProgramStage6NotUsedAsGPUBirthInitializer'] and samples['stage2IsEmpty']
    fixtures=manifest['explicitFixtures']
    assert fixtures['oldSparkCountsOrParticleAttributeDefaultsUsed'] is False and fixtures['originalCountIsConditionalOnFixtureInputs']
    source_text=(_project_path(ROOT/'build/native-d2-probe/text-1000.bin')).read_bytes()
    for row in manifest['nativeEvidence']:
        start,end=int(row['rva'],16),int(row['endExclusive'],16)
        blob=source_text[start-0x1000:end-0x1000]
        assert sha(blob)==row['sha256'] and len(blob)==row['bytes']
        assert blob==(DEST/'gpu_evidence'/(row['name']+'.bin')).read_bytes()
    for stage,offset in [('birth',4),('update',8),('prepare',16)]:
        binding=manifest['decodedBindings'][stage]
        assert f'{u32(raw("80FC7083",source_rows),offset):08X}'==binding['tag']
        material=raw(binding['tag'],source_rows)
        assert sha(material)==binding['sha256'] and f'{u32(material,0x368):08X}'==binding['shader']
        assert package_reference(binding['tag'])=='808071E8' and package_reference(binding['shader'])==binding['payload']
        assert bytes(material[o] for o in typed_array(material,0x388,1,0x80800009)).hex()==binding['tfxHex']
        assert [list(struct.unpack_from('<4f',material,o)) for o in typed_array(material,0x3b8,16,0x80800090)]==binding['defaultConstants']
        shader=raw(binding['payload'],source_rows)
        assert shader[:4]==b'DXBC' and sha(shader)==binding['dxbc_sha256']
        assert shader==(DEST/'gpu_evidence'/(stage+'.dxbc')).read_bytes()
    field=manifest['sourceFieldTexture']
    header=raw(field['texture'],source_rows);payload=raw(field['payload'],source_rows)
    assert u32(header,4)==field['format']==98 and list(struct.unpack_from('<3H',header,14))==field['dimensions']==[64,64,64]
    assert len(payload)==field['source_bytes']==u32(header,0) and sha(payload)==field['source_sha256']
    assert package_reference(field['texture'])==field['payload']
    sizes=[]
    for level in range(header[23]):
        w,h,d=max(1,64>>level),max(1,64>>level),max(1,64>>level)
        sizes.append(max(1,(w+3)//4)*max(1,(h+3)//4)*16*d)
    assert sizes==field['mip_compressed_bytes'] and sum(sizes)==len(payload) and field['sampled_lod']==0
    dds=[124,0x1007,64,64,0,0,1]+[0]*11+[32,4,int.from_bytes(b'DX10','little'),0,0,0,0,0]+[0x1000,0,0,0,0]
    prefix=b'DDS '+struct.pack('<31I',*dds)+struct.pack('<5I',98,3,0,1,0)
    # GPU upload is float32 normalized decoded BC7; each source slice is 4096
    # compressed bytes. Reconstruct bytes without importing the exporter.
    import numpy as np
    decoded=[]
    for z in range(64):
        with Image.open(io.BytesIO(prefix+payload[z*4096:(z+1)*4096])) as im:
            decoded.append(np.asarray(im.convert('RGBA'),np.float32)/np.float32(255))
    volume=np.ascontiguousarray(np.stack(decoded),dtype='<f4')
    assert sha(volume.tobytes())==field['decoded_float32_sha256']
    assert raw('80C70B8D',source_rows).hex()==field['sampler_payload_hex']
    result={}
    for name,layer in gpu['layers'].items():
        program=raw(layer['program'],source_rows)
        assert layer['simulationVec4Count']==program[0x48]
        assert list(struct.unpack_from('<8H',program,0x70))==samples['stageByteCounts'] and samples['stageByteCounts'][2]==0
        source_work(layer,source_rows)
        count=layer['attributeVec4Count']
        previous=-1;values=0;maximum=0;births=0;hash_checks=0
        frame_hashes={row['frame']:row for row in samples['frameHashes']}
        for index,frame in enumerate(layer['frames']):
            assert math.isfinite(frame['time']) and frame['time']>previous
            previous=frame['time']
            births+=frame['birthCount']
            for row in frame['emitterBank5']:
                finite(row,4)
            maximum=max(maximum,len(frame['particles']))
            for p in frame['particles']:
                assert len(p['attributes'])==count and math.isfinite(p['age']) and p['age']>=0
                finite(p['position'],3);finite(p['velocity'],3)
                for row in p['attributes']:
                    finite(row,4);values+=4
                assert p['age']==p['attributes'][0][3] and p['velocity']==p['attributes'][0][:3] and p['position']==p['attributes'][1][:3]
            if frame['particles']:
                assert [p['id'] for p in frame['particles']]==list(range(samples['birthCount']))
                rendered=[];simulation=[]
                for particle in frame['particles']:
                    a=particle['attributes']
                    rendered.extend(x for row in a for x in row)
                    simulation.extend(a[0]+a[1]+[a[2][3],a[3][0],a[4][0],a[4][1],a[4][2],a[4][3],a[5][0],a[5][1]])
                render_blob=struct.pack('<'+str(len(rendered))+'f',*rendered)
                sim_blob=struct.pack('<'+str(len(simulation))+'f',*simulation)
                assert sha(render_blob)==frame_hashes[index]['render_sha256']
                assert sha(sim_blob)==frame_hashes[index]['simulation_sha256']
                if frame['birthCount']:
                    assert sha(sim_blob)==samples['sourceBirthOutputSha256']
                    first=[[[simulation[p*16+r*4+c] for c in range(4)] for r in range(4)] for p in range(3)]
                    assert first==samples['firstBirthSimulationAttributes']
                hash_checks+=1
        assert maximum>0 and values>0
        assert births==samples['birthCount']==samples['initialBurst']==400 and hash_checks==len(frame_hashes)
        if admitted:
            rendering=next(l for l in assets['layers'] if l['id']==name)
            assert rendering['attributes']==count and rendering['sourceAttributes']==program[0x48]
        result[name]=dict(frames=len(layer['frames']),simulation_vec4_count=layer['simulationVec4Count'],prepared_attribute_vec4_count=count,maximum_alive=maximum,finite_values=values,render_and_simulation_hashes_checked=hash_checks,source_volume_mips=len(sizes))
    return dict(present=True,rendered=admitted,native_execution=execution,layers=result)


def package_check():
    package=read_json(DEST/'package_manifest.json')
    check_files(package['inputs'],DEST)
    raw_html=(DEST/package['output']).read_bytes()
    assert len(raw_html)==package['output_bytes'] and sha(raw_html)==package['output_sha256']
    assert sha((_project_path(ROOT/'tools/destiny_skill_assets/package_pulse_html.py')).read_bytes())==package['analysis_script_sha256']
    text=raw_html.decode('utf-8')
    inline=re.findall(r'<script>\s*(.*?)\s*</script>',text,re.S)
    assert len(inline)==len(package['inputs'])
    for text,record in zip(inline,package['inputs'],strict=True):
        source=(DEST/record['path']).read_bytes().decode('utf-8-sig').strip()
        assert text.strip()==re.sub(r'</script',r'<\\/script',source,flags=re.I)
    assert not re.search(r'<script[^>]+src=',raw_html.decode('utf-8'),re.I)
    assert not package['actual_skill_dispatch_verified'] and not package['ready_to_port']
    assert sha((OLD/'pulse-preview.html').read_bytes())==FROZEN_HTML_SHA
    return package


def browser_check(package,assets,required):
    path=DEST/'browser_verification.json'
    if not path.is_file():
        assert not required, 'Final browser_verification.json required'
        return dict(verified=False,status='not supplied; static/source checks only')
    browser=read_json(path)
    assert browser['passed'] and not browser['glErrors'] and not browser['browser_console_errors']
    assert browser['shaderProgramsLinked'] and browser['cpu']['finite']
    assert browser['html_sha256']==package['output_sha256']
    if 'html_path' in browser:
        assert sha((_project_path(ROOT/browser['html_path'])).read_bytes())==package['output_sha256']
    assert browser['replay']['identical'] and browser['depthScene']['changedPixels']>0
    for layer in assets['layers']:
        assert browser['layers'][layer['id']]['changedPixels']>0
        assert browser['cpu']['frameCounts'][layer['id']]>0
    for screenshot in browser.get('screenshots',[]):
        assert sha((DEST/screenshot['path']).read_bytes())==screenshot['sha256']
    return dict(verified=True,status='final packaged HTML matched',layers=len(assets['layers']))


def main():
    global PACKAGE_DB
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--require-browser',action='store_true')
    args=parser.parse_args()
    assets=assignment(DEST/'assets.js','D2_PULSE_ASSETS')
    manifest=read_json(DEST/'asset_manifest.json')
    old_manifest=read_json(OLD/'asset_manifest.json')
    old_inputs=read_json(OLD/'inputs_manifest.json')
    assert assets['schemaVersion']==manifest['schema_version']==2
    assert assets['layers']==manifest['layers']
    check_files(manifest['source_files'],ROOT);check_files(manifest['output_files'],DEST)
    check_files(old_manifest['source_files'],ROOT)
    check_files(old_inputs['sourceFiles'],ROOT);check_files(old_inputs['tools'],ROOT);check_files(old_inputs['outputs'],ROOT)
    assert sha((_project_path(ROOT/'tools/destiny_skill_assets/build_pulse_layer_preview.py')).read_bytes())==manifest['tool_sha256']
    assert manifest['original_assets_only'] and not manifest['minecraft_assets_used']
    assert not manifest['actual_skill_dispatch_verified'] and not manifest['ready_to_port']
    source_rows=manifest['source_files']+old_manifest['source_files']+records(old_inputs['sourceFiles'])
    indexes={r['path'] for r in source_rows if _project_path(Path(r['path'])).name=='package_index.sqlite3'}
    assert len(indexes)==1
    index=_project_path(ROOT/next(iter(indexes)))
    PACKAGE_DB=sqlite3.connect(f'file:{index.as_posix()}?mode=ro',uri=True)
    textures=texture_check(assets,manifest,source_rows)
    for name,record in assets['shaders'].items():
        assert {k:v for k,v in record.items() if k!='source'}==manifest['shaders'][name]
        assert sha(record['source'].encode('ascii'))==record['glsl_sha256']
        assert (DEST/record['path']).read_text(encoding='ascii')==record['source']
        assert sha((DEST/'assets'/(record['tag']+'.dxbc')).read_bytes())==record['dxbc_sha256']
        originals=[_project_path(ROOT/r['path']) for r in source_rows if _project_path(Path(r['path'])).name==record['tag']+'.dxbc' and '/shaders/' in r['path'].replace('\\','/')]
        assert originals and all(sha(path.read_bytes())==record['dxbc_sha256'] for path in originals)
    for layer in assets['layers']:
        source_work(layer,source_rows)
        for index,tag in enumerate(layer['textures']):
            material=raw(layer['material'],source_rows)
            refs={u32(material,o):f'{u32(material,o+4):08X}' for o in typed_array(material,0x2d0,8,0x80807211)}
            assert refs[index]==tag
    assert assets['mesh']==assignment(OLD/'assets.js','D2_PULSE_ASSETS')['mesh']
    for name,key in [('vertices','vertex'),('indices','index')]:
        b=base64.b64decode(assets['mesh'][name+'_base64'],validate=True)
        assert sha(b)==assets['mesh'][key+'_sha256'] and b==(DEST/'assets'/('sphere_'+name+'.bin')).read_bytes()
    assert assets['samplers']==old_manifest['samplers']
    for sampler in assets['samplers']:
        original=raw(sampler['payload'],source_rows)
        assert original.hex()==sampler['payload_hex'] and sha(original)==sampler['payload_sha256']
        assert package_reference(sampler['header'])==sampler['payload']
    materials=material_check(assets,manifest,source_rows)
    data=assignment(DEST/'data.js','D2_PULSE_DATA')
    assert (DEST/'data.js').read_bytes()==(OLD/'data.js').read_bytes()
    extra=assignment(DEST/'data-extra.js','D2_PULSE_EXTRA_DATA')
    inputs=read_json(DEST/'inputs_manifest.json')
    source_rows+=records(inputs['sourceFiles'])
    cpu=cpu_check(data,extra,inputs,assets['layers'],source_rows)
    gpu=gpu_check(assets,source_rows)
    package=package_check()
    browser=browser_check(package,assets,args.require_browser)
    files=[dict(path=p.relative_to(DEST).as_posix(),bytes=p.stat().st_size,sha256=sha(p.read_bytes())) for p in sorted(DEST.rglob('*')) if p.is_file() and p.name!='bundle_check.json']
    result=dict(passed=True,analysis_script_sha256=sha(_project_path(Path(__file__)).read_bytes()),source_files_checked=len(CHECKED),
        textures=textures,shaders=len(assets['shaders']),cpu=cpu,gpu=gpu,materials=materials,
        html_sha256=package['output_sha256'],browser=browser,files=files,
        original_skill_dispatch_verified=False,original_live_visual_equivalence_verified=False,minecraft_runtime_modified=False,ready_to_port=False)
    (DEST/'bundle_check.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps({k:v for k,v in result.items() if k!='files'},ensure_ascii=False))


if __name__=='__main__':
    main()
