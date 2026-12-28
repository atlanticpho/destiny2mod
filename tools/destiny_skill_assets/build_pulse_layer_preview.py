"""Build an expanded source-layer study beside the frozen two-layer HTML.

Only writes analysis/html_layers. Uses preserved textures, shaders and native
sample timelines. Serialized flow reachability is not real skill activation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import base64
import hashlib
import io
import json
import re
import sqlite3
import struct
from pathlib import Path

from PIL import Image
from PIL.PngImagePlugin import PngInfo
import build_pulse_html_preview as old
from dxbc_assembly import disassemble
from export_native_spark import translate
from grenade_vfx import ROOT, DEFAULT_OUT, OUT, array, u32

SOURCE = _project_path(ROOT / 'art/abilities/d2_pulse_86657')
DEST = SOURCE / 'analysis/html_layers'
OLD = SOURCE / 'analysis/html_repro'
FILES = {}
EXTRA = [
    dict(id='core_sheet', label='分叉闪电薄片候选', sequence='80F2F014', workIndex=3,
         particle='80F2F001', program='80F2F000', material='80FDA820',
         vs='80FDA81F', ps='80FDA821', attributes=10, vertexId=10, positionOutput=9,
         psBuffer='80C23FD1', textures=['80C709F4','80C709EA','80C23FCF']),
    dict(id='core_network', label='密集电流薄片候选', sequence='80F2F014', workIndex=5,
         particle='80F2F003', program='80F2F002', material='80FEA01D',
         vs='80FEA021', ps='80FEA01E', attributes=10, vertexId=10, positionOutput=10,
         psBuffer='80C23FA1', textures=['80C23F9F','80C23FC1','80C70258','80C70DBF']),
    dict(id='radial_particles', label='亮点 GPU 粒子候选', sequence='80BC051A', workIndex=4,
         particle='80FC7083', program='80BFB11E', material='80FC7089',
         vs='80FC7088', ps='80C23FB9', attributes=6, sourceAttributes=4, vertexId=6, positionOutput=4,
         psBuffer=None, textures=['80C70C86'],gpuParticlePath=True),
]


def sha(b): return hashlib.sha256(b).hexdigest()
def b64(b): return base64.b64encode(b).decode('ascii')


def read(path):
    b=path.read_bytes()
    FILES[path.relative_to(ROOT).as_posix()]=dict(bytes=len(b),sha256=sha(b))
    return b


def raw(tag):
    for d in [SOURCE,OUT,DEFAULT_OUT,SOURCE/'analysis/extra_materials',SOURCE/'analysis/layer_inventory']:
        p=d/'raw'/(tag+'.bin')
        if p.exists(): return read(p)
    raise FileNotFoundError(tag)


def js_json(path, name):
    s=read(path).decode('utf-8-sig').strip()
    assert s.startswith('window.'+name+'=') and s.endswith(';')
    return json.loads(s[len('window.'+name+'='):-1])


def texture(db,tag):
    header=raw(tag);fmt=u32(header,4)
    width,height,depth,layers=struct.unpack_from('<4H',header,14)
    assert depth==layers==1 and fmt in [29,71,72,77,78,80,83],(tag,fmt)
    reference=db.execute('SELECT class FROM entries WHERE hash=?',(int(tag,16),)).fetchone()[0]
    large=u32(header,0x24);pieces=[]
    if large not in [0,0xffffffff]: pieces.append((f'{large:08X}',raw(f'{large:08X}')))
    pieces.append((f'{reference:08X}',raw(f'{reference:08X}')))
    payload=b''.join(b for _,b in pieces);mips=header[23]
    sizes=[]
    for level in range(mips):
        w,h=max(1,width>>level),max(1,height>>level)
        sizes.append(w*h*4 if fmt==29 else max(1,(w+3)//4)*max(1,(h+3)//4)*(16 if fmt in [77,78,83] else 8))
    assert len(payload)==u32(header,0)==sum(sizes)
    if len(pieces)==2: assert len(pieces[0][1])==sum(sizes[:header[24]])
    dds_path=next(d/'textures'/(tag+'.dds') for d in [SOURCE,OUT,DEFAULT_OUT] if (d/'textures'/(tag+'.dds')).exists())
    original=read(dds_path);(DEST/'assets'/(tag+'.dds')).write_bytes(original)
    result=[];offset=0
    for level,size in enumerate(sizes):
        w,h=max(1,width>>level),max(1,height>>level);dds=bytearray(original[:148])
        struct.pack_into('<II',dds,12,h,w);struct.pack_into('<I',dds,28,1)
        struct.pack_into('<I',dds,128,{72:71,78:77}.get(fmt,fmt))
        blocks=payload[offset:offset+size];im=Image.open(io.BytesIO(dds+blocks));im.load()
        if fmt==80:
            r=im.convert('L');z=Image.new('L',im.size,0);a=Image.new('L',im.size,255)
            im=Image.merge('RGBA',(r,z,z,a))
        elif fmt==83:
            im=im.convert('RGBA');r,g,_,_=im.split()
            im=Image.merge('RGBA',(r,g,Image.new('L',im.size,0),Image.new('L',im.size,255)))
        else: im=im.convert('RGBA')
        pixels=im.tobytes();info=PngInfo();srgb=fmt in [29,72,78]
        if srgb: info.add(b'sRGB',b'\0')
        filename=f'assets/{tag}_mip{level}.png';im.save(DEST/filename,pnginfo=info)
        result.append(dict(level=level,width=w,height=h,encoded_offset=offset,encoded_bytes=size,
                           encoded_sha256=sha(blocks),rgba_sha256=sha(pixels),rgba_base64=b64(pixels),png=filename))
        offset+=size
    return dict(tag=tag,dxgi=fmt,width=width,height=height,mip_count=mips,srgb=srgb,
                webgl_internal_format='SRGB8_ALPHA8' if srgb else 'RGBA8',mip_generation=False,
                source_large_mip_count=header[24],pieces=[dict(tag=t,bytes=len(b),sha256=sha(b)) for t,b in pieces],
                vertical_flip=False,browser_color_conversion=False,levels=result)


def build_shader(layer,kind,samplers):
    tag=layer['vs' if kind=='vertex' else 'ps']
    p=next(d/'shaders'/(tag+'.dxbc') for d in [SOURCE,OUT] if (d/'shaders'/(tag+'.dxbc')).exists())
    dxbc=read(p);asm=disassemble(dxbc)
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
    config=dict(header=header,inputs=inputs,outputs=outputs,samplers=({'t1':('texture2d','s2')} if layer['id']=='core_network' else {}))
    glsl,ops=translate(asm,graphics=config)
    glsl=glsl.replace('#version 430 core','#version 300 es\nprecision highp float;\nprecision highp int;')
    glsl=glsl.replace('layout(std430,binding=0) readonly buffer InputParticles { vec4 particleIn[]; };','')
    glsl=glsl.replace('precise vec4','vec4')
    glsl=glsl.replace('int e=findMSB(v);','int e=-1; for(int k=0;k<32;++k) { if((v>>uint(k))!=0u)e=k; }')
    glsl=re.sub(r'\bcb(\d+)\b',lambda m:('vs_' if kind=='vertex' else 'ps_')+m.group(),glsl)
    # All implicit samples are s1 except core_network t1 (s2).
    changes=[]
    for match in re.finditer(r'\btexture\((t\d+),',glsl):
        i=match.end();depth=1
        while depth:
            if glsl[i]=='(':depth+=1
            elif glsl[i]==')':depth-=1
            i+=1
        slot=2 if layer['id']=='core_network' and match.group(1)=='t1' else 1
        value=samplers[slot-1]['d3d11_sampler_desc']['mip_lod_bias']
        changes.append((i-1,','+str(float(value))))
    for at,s in reversed(changes):glsl=glsl[:at]+s+glsl[at:]
    path=f'assets/{layer["id"]}.{kind}.glsl';(DEST/path).write_text(glsl,encoding='ascii')
    return dict(tag=tag,dxbc_sha256=sha(dxbc),glsl_sha256=sha(glsl.encode()),instructions=ops,path=path,source=glsl,
                source_constant_buffers={a:int(b) for a,b in re.findall(r'dcl_constantbuffer CB(\d+)\[(\d+)\]',asm)},
                adaptations=['GLSL ES300 and no precise qualifier','Particle uniforms preserve source attribute count',
                             'Original sampler bias and mip data','D3D SV_Position y flip and reverse scene depth fixture'])


def main():
    (DEST/'assets').mkdir(parents=True,exist_ok=True)
    assets=js_json(OLD/'assets.js','D2_PULSE_ASSETS')
    material_binding_file=SOURCE/'analysis/extra_materials/material_bindings.json'
    binding_records={r['tag']:r for r in json.loads(read(material_binding_file))['materials']}
    for p in (OLD/'assets').iterdir():
        if p.is_file(): (DEST/'assets'/p.name).write_bytes(read(p))
    layers=[dict(id='lightning',label='细闪电图集候选',sequence='80F2F014',workIndex=2,
                 particle='80F2F00E',program='80BFB10F',material='80FC6A18',attributes=8,
                 textures=['80C70B91','80C23FC1','80C23C13','80C70BA6'],mesh=False),
            dict(id='shell',label='球形电离壳候选',sequence='80BC051A',workIndex=2,
                 particle='80FC707E',program='80BFB111',material='80FC7095',attributes=6,
                 textures=['80C70BA6','80C70ECF','80C70DC5','80C709BC'],mesh=True)]
    with sqlite3.connect(f'file:{(DEFAULT_OUT/"package_index.sqlite3").as_posix()}?mode=ro',uri=True) as db:
        for l in EXTRA:
            # The GPU layer is admitted only after its independent native output
            # exists. It must never use CPU births as a substitute for GPU stages.
            if l['id']=='radial_particles' and not (DEST/'data-gpu.js').exists():continue
            p=raw(l['particle']);assert f'{u32(p,0):08X}'==l['program'] and f'{u32(p,20):08X}'==l['material']
            program=raw(l['program']);assert program[0x48]==l.get('sourceAttributes',l['attributes'])
            m=raw(l['material']);assert f'{u32(m,0x48):08X}'==l['vs'] and f'{u32(m,0x2c8):08X}'==l['ps']
            refs={u32(m,o):f'{u32(m,o+4):08X}' for o in array(m,0x2d0,8,0x80807211)}
            assert refs==dict(enumerate(l['textures']))
            for t in l['textures']:
                if t not in assets['textures']:assets['textures'][t]=texture(db,t)
            for kind in ['vertex','fragment']:assets['shaders'][l['id']+'_'+kind]=build_shader(l,kind,assets['samplers'])
            constants={k:binding_records[l['material']]['stages'][k]['shader_cb0_defaults'] for k in ['vs','ps']}
            if l['psBuffer']:
                h=f'{u32(m,0x34c):08X}';target=db.execute('SELECT class FROM entries WHERE hash=?',(int(h,16),)).fetchone()[0]
                assert f'{target:08X}'==l['psBuffer'];raw(h);buf=raw(l['psBuffer'])
                constants['ps']=[list(v) for v in struct.iter_unpack('<4f',buf)]
            constants['bindings']={k:binding_records[l['material']]['stages'][k]['assignments'] for k in ['vs','ps']}
            constants['bindingCodeHex']={k:bytes(m[o] for o in array(m,off,1,0x80800009)).hex() for k,off in [('vs',0x68),('ps',0x2e8)]}
            constants['originalMaterialVmVerified']=True
            assets['materials'][l['id']]=constants
            layers.append(dict(l,mesh=False))
    assets['layers']=layers
    assets['schemaVersion']=2
    inventory=read(SOURCE/'analysis/layer_inventory/inventory.json')
    assets['inventory']=json.loads(inventory)
    (DEST/'assets.js').write_text('window.D2_PULSE_ASSETS='+json.dumps(assets,separators=(',',':'),ensure_ascii=False)+';\n',encoding='utf-8')
    (DEST/'data.js').write_bytes(read(OLD/'data.js'))
    html=read(_project_path(Path(__file__)).with_name('pulse_layers_index.html')).decode('utf-8-sig')
    if any(l['id']=='radial_particles' for l in layers):html=html.replace('<!--GPU_SCRIPT-->','<script src="data-gpu.js"></script>')
    (DEST/'index.html').write_text(html,encoding='utf-8')
    (DEST/'renderer.js').write_bytes(read(_project_path(Path(__file__)).with_name('pulse_layers_renderer.js')))
    manifest=dict(schema_version=2,source_files=[dict(path=p,**v) for p,v in FILES.items()],layers=layers,
                  textures={t:{**v,'levels':[{k:x for k,x in level.items() if k!='rgba_base64'} for level in v['levels']]} for t,v in assets['textures'].items()},
                  shaders={k:{a:b for a,b in v.items() if a!='source'} for k,v in assets['shaders'].items()},
                  material_bindings={l['id']:assets['materials'][l['id']].get('bindings') for l in layers},
                  tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),original_assets_only=True,minecraft_assets_used=False,
                  actual_skill_dispatch_verified=False,actual_layer_composition_verified=False,ready_to_port=False,
                  limitations=['Manual independent source layer starts; not original full grenade playback',
                               'Supplied camera, identity transform, dt, seed, exposure, visibility and scene',
                               'ONE/ONE diagnostic blend; original final pass/HDR/postprocess unknown'])
    manifest['output_files']=[dict(path=p.relative_to(DEST).as_posix(),bytes=p.stat().st_size,sha256=sha(p.read_bytes())) for p in [DEST/'index.html',DEST/'renderer.js',DEST/'assets.js',DEST/'data.js',*sorted((DEST/'assets').glob('*'))]]
    (DEST/'asset_manifest.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    import package_pulse_html as package
    package.DEST=DEST;package.main()
    print(json.dumps(dict(layers=len(layers),textures=len(assets['textures']),mips=sum(v['mip_count'] for v in assets['textures'].values()),shaders=len(assets['shaders']),output=str(DEST))))


if __name__=='__main__':main()
