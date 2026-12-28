"""Extend the frozen five-layer study with separately admitted source nodes.

Only analysis/html_remaining is written. No inferred lighting or composite is
used to force multi-target or distortion outputs into the color preview.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import re
import sqlite3
import struct
from pathlib import Path
from PIL import Image

import build_pulse_layer_preview as base
import package_pulse_html as package

ROOT = base.ROOT
SOURCE = base.SOURCE
BASE = SOURCE / 'analysis/html_layers'
DEST = SOURCE / 'analysis/html_remaining'
REMAINING = SOURCE / 'analysis/remaining_inputs'
ADMITTED = [
    dict(id='work1',label='长寿命粒子候选',sequence='80F2F014',workIndex=1,
         particle='80F2EFFF',program='80F2EFFE',material='80FEA024',
         vs='80FEB75E',ps='80FEA023',attributes=8,vertexId=8,positionOutput=8,
         textures=['80C70B9C','80C70B9A'],textureSamplerSlots=[1,1],mesh=False,
         bindingFile='analysis/remaining_materials/work1_material_bindings.json',outputKind='color'),
    dict(id='work20',label='正负分量与遮罩 · 原缓冲诊断',sequence='80F2F014',workIndex=20,
         particle='80FEA2C8',program='80C23ABA',material='80FEA2CA',
         vs='80FEA2CC',ps='80FEB900',attributes=5,vertexId=5,positionOutput=4,
         textures=['80C70A06','80C70945','80C70DBF'],textureSamplerSlots=[1,2,1],mesh=False,
         bindingFile='analysis/remaining_graph/work20_material_bindings.json',outputKind='raw-data'),
]


def raw(tag):
    for directory in [SOURCE,base.OUT,base.DEFAULT_OUT,SOURCE/'analysis/remaining_materials',SOURCE/'analysis/remaining_graph']:
        path=directory/'raw'/(tag+'.bin')
        if path.is_file(): return base.read(path)
    raise FileNotFoundError(tag)


def texture(db,tag):
    header=raw(tag)
    if base.u32(header,4)!=28: return base.texture(db,tag)
    width,height,depth,layers=struct.unpack_from('<4H',header,14)
    assert depth==layers==1
    reference=db.execute('SELECT class FROM entries WHERE hash=?',(int(tag,16),)).fetchone()[0]
    pieces=[]
    large=base.u32(header,0x24)
    if large not in [0,0xffffffff]: pieces.append((f'{large:08X}',raw(f'{large:08X}')))
    pieces.append((f'{reference:08X}',raw(f'{reference:08X}')))
    payload=b''.join(b for _,b in pieces)
    mips=header[23]
    sizes=[max(1,width>>i)*max(1,height>>i)*4 for i in range(mips)]
    assert len(payload)==base.u32(header,0)==sum(sizes)
    if len(pieces)==2: assert len(pieces[0][1])==sum(sizes[:header[24]])
    original=next(d/'textures'/(tag+'.dds') for d in [SOURCE,base.OUT,base.DEFAULT_OUT] if (d/'textures'/(tag+'.dds')).exists())
    (DEST/'assets'/(tag+'.dds')).write_bytes(base.read(original))
    levels=[]
    offset=0
    for level,size in enumerate(sizes):
        w,h=max(1,width>>level),max(1,height>>level)
        pixels=payload[offset:offset+size]
        filename=f'assets/{tag}_mip{level}.png'
        Image.frombytes('RGBA',(w,h),pixels).save(DEST/filename)
        levels.append(dict(level=level,width=w,height=h,encoded_offset=offset,encoded_bytes=size,
            encoded_sha256=base.sha(pixels),rgba_sha256=base.sha(pixels),rgba_base64=base.b64(pixels),png=filename))
        offset+=size
    return dict(tag=tag,dxgi=28,width=width,height=height,mip_count=mips,srgb=False,
        webgl_internal_format='RGBA8',mip_generation=False,source_large_mip_count=header[24],
        pieces=[dict(tag=t,bytes=len(b),sha256=base.sha(b)) for t,b in pieces],vertical_flip=False,
        browser_color_conversion=False,levels=levels)


def build_shader(layer,kind,samplers):
    tag=layer['vs' if kind=='vertex' else 'ps']
    p=next(d/'shaders'/(tag+'.dxbc') for d in [SOURCE,base.OUT] if (d/'shaders'/(tag+'.dxbc')).exists())
    dxbc=base.read(p);asm=base.disassemble(dxbc)
    (DEST/'assets'/(tag+'.dxbc')).write_bytes(dxbc)
    (DEST/'assets'/(tag+'.asm')).write_text(asm,encoding='ascii')
    count=layer['positionOutput']
    header=[f'{"out" if kind=="vertex" else "in"} vec4 NativeV{i};' for i in range(count)]
    if kind=='vertex':
        header += [f'uniform vec4 Particle[{layer["attributes"]}];']
        # Initialize reserved, unused signature registers explicitly. The source
        # VS reads only attributes listed by the original program and vertex ID.
        inputs=[f'uvec4 v{i}='+ (f'floatBitsToUint(Particle[{i}]);' if i<layer['attributes'] else 'uvec4(0);') for i in range(layer['vertexId'])]
        inputs += [f'uvec4 v{layer["vertexId"]}=uvec4(gl_VertexID);',f'uvec4 v{layer["vertexId"]+1}=uvec4(0);']
        outputs=[f'NativeV{i}=uintBitsToFloat(o{i});' for i in range(count)]+[f'gl_Position=uintBitsToFloat(o{count});']
    else:
        header += [f'uniform sampler2D t{i};' for i in range(len(layer['textures']))]
        header += ['out vec4 fragColor;','uniform vec2 HostViewport;']
        inputs=[f'uvec4 v{i}=floatBitsToUint(NativeV{i});' for i in range(count)]
        inputs += [f'uvec4 v{count}=floatBitsToUint(vec4(gl_FragCoord.x,HostViewport.y-gl_FragCoord.y,gl_FragCoord.zw));']
        outputs=['fragColor=uintBitsToFloat(o0);']
        if 't10' in asm:
            header += ['uniform sampler2D SceneDepth;','vec4 loadScene10(ivec2 p) { ivec2 s=textureSize(SceneDepth,0); p=clamp(ivec2(p.x,s.y-1-p.y),ivec2(0),s-1); return vec4(1.0-texelFetch(SceneDepth,p,0).r); }']
    config=dict(header=header,inputs=inputs,outputs=outputs,samplers={f't{i}':('texture2d',f's{slot}') for i,slot in enumerate(layer['textureSamplerSlots'])})
    glsl,ops=base.translate(asm,graphics=config)
    glsl=glsl.replace('#version 430 core','#version 300 es\nprecision highp float;\nprecision highp int;')
    glsl=glsl.replace('layout(std430,binding=0) readonly buffer InputParticles { vec4 particleIn[]; };','')
    glsl=glsl.replace('precise vec4','vec4')
    glsl=glsl.replace('int e=findMSB(v);','int e=-1; for(int k=0;k<32;++k) { if((v>>uint(k))!=0u)e=k; }')
    glsl=re.sub(r'\bcb(\d+)\b',lambda m:('vs_' if kind=='vertex' else 'ps_')+m.group(),glsl)
    # Preserve every source tN/sM pairing, including the new clamp-trilinear s2.
    changes=[]
    for match in re.finditer(r'\btexture\((t\d+),',glsl):
        i=match.end();depth=1
        while depth:
            if glsl[i]=='(':depth+=1
            elif glsl[i]==')':depth-=1
            i+=1
        slot=layer['textureSamplerSlots'][int(match.group(1)[1:])]
        value=samplers[slot-1]['desc']['mip_lod_bias']
        changes.append((i-1,','+str(float(value))))
    for at,s in reversed(changes):glsl=glsl[:at]+s+glsl[at:]
    path=f'assets/{layer["id"]}.{kind}.glsl';(DEST/path).write_text(glsl,encoding='ascii')
    return dict(tag=tag,dxbc_sha256=base.sha(dxbc),glsl_sha256=base.sha(glsl.encode()),instructions=ops,path=path,source=glsl,
                source_constant_buffers={a:int(b) for a,b in re.findall(r'dcl_constantbuffer CB(\d+)\[(\d+)\]',asm)},
                adaptations=['GLSL ES300 and no precise qualifier','Particle uniforms preserve source attribute count',
                             'Original sampler bias and mip data','D3D SV_Position y flip and reverse scene depth fixture'])


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    (DEST/'assets').mkdir(exist_ok=True)
    base.DEST=DEST
    base.raw=raw
    for module in [base,package]: base.read(_project_path(Path(module.__file__)))
    for name in ['export_native_spark.py','dxbc_assembly.py']: base.read(_project_path(Path(__file__)).with_name(name))
    assets=base.js_json(_project_path(BASE/'assets.js'),'D2_PULSE_ASSETS')
    for path in (_project_path(BASE/'assets')).iterdir():
        if path.is_file(): (DEST/'assets'/path.name).write_bytes(base.read(path))
    for name in ['data.js','data-extra.js','data-gpu.js']:
        (DEST/name).write_bytes(base.read(_project_path(BASE/name)))
    remaining=base.read(REMAINING/'data-remaining.js')
    (DEST/'data-remaining.js').write_bytes(remaining)
    inputs=base.read(REMAINING/'inputs_manifest.json')
    (DEST/'remaining_inputs_manifest.json').write_bytes(inputs)
    work20=base.read(SOURCE/'analysis/remaining_graph/data-work20.js').decode('utf-8-sig')
    assert work20.count('window.D2_PULSE_REMAINING_DATA')==1
    (DEST/'data-work20.js').write_text(work20.replace('window.D2_PULSE_REMAINING_DATA','window.D2_PULSE_WORK20_DATA'),encoding='utf-8')
    assets['sourceSamplerDescs']={}
    with sqlite3.connect(f'file:{(base.DEFAULT_OUT/"package_index.sqlite3").as_posix()}?mode=ro',uri=True) as db:
        base.read(base.DEFAULT_OUT/'package_index.sqlite3')
        for layer in ADMITTED:
            particle=raw(layer['particle'])
            assert f'{base.u32(particle,0):08X}'==layer['program']
            assert f'{base.u32(particle,20):08X}'==layer['material']
            assert all(base.u32(particle,o)==0xffffffff for o in [4,8,16])
            program=raw(layer['program'])
            assert program[0x48]==layer['attributes']
            material=raw(layer['material'])
            assert f'{base.u32(material,0x48):08X}'==layer['vs']
            assert f'{base.u32(material,0x2c8):08X}'==layer['ps']
            refs={base.u32(material,o):f'{base.u32(material,o+4):08X}' for o in base.array(material,0x2d0,8,0x80807211)}
            assert refs==dict(enumerate(layer['textures']))
            binding=json.loads(base.read(SOURCE/layer['bindingFile']))
            record=next(m for m in binding['materials'] if m['tag']==layer['material'])
            assert record['material_sha256']==base.sha(material)
            assert record['stages']['vs']['native_execution']['passed']
            source_records=binding['source_files']
            if isinstance(source_records,dict): source_records=[{'path':p,**r} for p,r in source_records.items()]
            for source in source_records:
                path=_project_path(ROOT/source['path'])
                assert base.sha(base.read(path))==source['sha256']
            constants={stage:record['stages'][stage]['shader_cb0_defaults'] for stage in ['vs','ps']}
            constants['bindings']={stage:record['stages'][stage]['assignments'] for stage in ['vs','ps']}
            constants['bindingCodeHex']={stage:record['stages'][stage]['code_hex'] for stage in ['vs','ps']}
            constants['originalMaterialVmVerified']=True
            assets['materials'][layer['id']]=constants
            layer['textureSamplerHeaders']=[]
            for slot in layer['textureSamplerSlots']:
                sampler=record['stages']['ps']['samplers'][slot-1]
                assert sampler['desc']['mip_lod_bias']==-.5
                layer['textureSamplerHeaders'].append(sampler['header'])
                assets['sourceSamplerDescs'][sampler['header']]=sampler
            for texture_tag in layer['textures']:
                if texture_tag not in assets['textures']: assets['textures'][texture_tag]=texture(db,texture_tag)
            for kind in ['vertex','fragment']:
                assets['shaders'][layer['id']+'_'+kind]=build_shader(layer,kind,record['stages']['ps']['samplers'])
            assets['layers'].append(layer)
    (DEST/'assets.js').write_text('window.D2_PULSE_ASSETS='+json.dumps(assets,ensure_ascii=False,separators=(',',':'))+';\n',encoding='utf-8')
    renderer=base.read(_project_path(Path(__file__)).with_name('pulse_remaining_renderer.js'))
    (DEST/'renderer.js').write_bytes(renderer)
    html=base.read(_project_path(Path(__file__)).with_name('pulse_remaining_index.html'))
    (DEST/'index.html').write_bytes(html)
    result=dict(schema_version=3,baseline_html_sha256=base.sha((_project_path(BASE/'pulse-preview.html')).read_bytes()),
        baseline_bundle_sha256=base.sha(base.read(_project_path(BASE/'bundle_check.json'))),layers=assets['layers'],
        color_layers=[l['id'] for l in assets['layers'] if l.get('outputKind')!='raw-data'],
        raw_data_layers=[l['id'] for l in assets['layers'] if l.get('outputKind')=='raw-data'],
        admitted_layers=ADMITTED,source_files=[dict(path=p,**r) for p,r in base.FILES.items()],
        tool_sha256=base.sha(_project_path(Path(__file__)).read_bytes()),
        original_assets_only=True,original_skill_dispatch_verified=False,
        original_live_visual_equivalence_verified=False,minecraft_runtime_modified=False,
        compositor_reconstructed=False,ready_to_port=False)
    result['output_files']=[dict(path=p.relative_to(DEST).as_posix(),bytes=p.stat().st_size,sha256=base.sha(p.read_bytes()))
        for p in [DEST/'assets.js',DEST/'index.html',DEST/'renderer.js',DEST/'data.js',DEST/'data-extra.js',DEST/'data-gpu.js',DEST/'data-remaining.js',DEST/'data-work20.js',*sorted((DEST/'assets').glob('*'))]]
    (DEST/'asset_manifest.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    package.DEST=DEST
    package.main()
    print(json.dumps(dict(layers=len(assets['layers']),admitted=[l['id'] for l in ADMITTED],textures=len(assets['textures']),output=str(DEST))))


if __name__=='__main__': main()
