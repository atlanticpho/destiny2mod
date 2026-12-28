"""Build a file:// WebGL2 study using preserved D2 texture/mesh/shader bytes.

Writes html_repro only. data.js belongs to export_pulse_html_inputs.py. No MOD
resources, game files, native audit outputs or original payloads are modified.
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
from grenade_vfx import ROOT, DEFAULT_OUT, OUT, array
from dxbc_assembly import disassemble
from export_native_spark import translate

SOURCE = _project_path(ROOT / 'art/abilities/d2_pulse_86657')
DEST = SOURCE / 'analysis/html_repro'
INPUTS = {}


def sha(data): return hashlib.sha256(data).hexdigest()
def b64(data): return base64.b64encode(data).decode('ascii')


def source(path):
    data = path.read_bytes()
    INPUTS[path.relative_to(ROOT).as_posix()] = dict(bytes=len(data), sha256=sha(data))
    return data


def raw(tag):
    for directory in (SOURCE, DEFAULT_OUT, OUT):
        p = directory / 'raw' / f'{tag}.bin'
        if p.exists(): return source(p)
    raise FileNotFoundError(tag)


def textures(db):
    result = {}
    for tag in ['80C70B91','80C23FC1','80C23C13','80C70BA6','80C70ECF','80C70DC5','80C709BC']:
        header = raw(tag)
        fmt, = struct.unpack_from('<I',header,4)
        width,height,depth,layers = struct.unpack_from('<4H',header,14)
        assert depth == layers == 1
        mip_count = header[23]
        assert 1 <= mip_count <= 16
        reference = db.execute('SELECT class FROM entries WHERE hash=?',(int(tag,16),)).fetchone()[0]
        large, = struct.unpack_from('<I',header,0x24)
        pieces = []
        if large not in (0,0xffffffff): pieces.append((f'{large:08X}',raw(f'{large:08X}')))
        pieces.append((f'{reference:08X}',raw(f'{reference:08X}')))
        payload = b''.join(p[1] for p in pieces)
        assert len(payload)==struct.unpack_from('<I',header,0)[0]
        encoded_sizes = []
        for level in range(mip_count):
            w,h = max(1,width>>level),max(1,height>>level)
            encoded_sizes.append(w*h*4 if fmt==29 else max(1,(w+3)//4)*max(1,(h+3)//4)*8)
        assert len(payload)==sum(encoded_sizes),(tag,len(payload),encoded_sizes)
        if len(pieces)==2:
            assert len(pieces[0][1]) == sum(encoded_sizes[:header[24]])
        original_dds = source(SOURCE/'textures'/f'{tag}.dds')
        (DEST/'assets'/f'{tag}.dds').write_bytes(original_dds)
        levels=[];offset=0
        for level,size in enumerate(encoded_sizes):
            w,h=max(1,width>>level),max(1,height>>level)
            dds=bytearray(original_dds[:148])
            struct.pack_into('<II',dds,12,h,w)
            struct.pack_into('<I',dds,28,1)
            struct.pack_into('<I',dds,128,{72:71}.get(fmt,fmt))
            blocks=payload[offset:offset+size]
            im=Image.open(io.BytesIO(dds+blocks)); im.load()
            if fmt==80:
                # D3D BC4 is (R,0,0,1), not grayscale RGB.
                r=im.convert('L'); z=Image.new('L',im.size,0); a=Image.new('L',im.size,255)
                im=Image.merge('RGBA',(r,z,z,a))
            else: im=im.convert('RGBA')
            pixels=im.tobytes()
            info=PngInfo()
            srgb=fmt in (29,72)
            if srgb:info.add(b'sRGB',b'\0')
            filename=f'{tag}_mip{level}.png'
            im.save(DEST/'assets'/filename,pnginfo=info)
            levels.append(dict(level=level,width=w,height=h,encoded_offset=offset,encoded_bytes=size,
                encoded_sha256=sha(blocks),rgba_sha256=sha(pixels),rgba_base64=b64(pixels),png='assets/'+filename))
            offset+=size
        result[tag]=dict(tag=tag,dxgi=fmt,width=width,height=height,mip_count=mip_count,
            source_mip_count_offset=23,source_large_mip_count_offset=24,
            source_large_mip_count=header[24],pieces=[dict(tag=t,bytes=len(b),sha256=sha(b)) for t,b in pieces],
            concatenation_basis='Original header mip counts plus exact per-level block sizes and exact large/small payload boundaries; original runtime SRV creation not executed',
            srgb=srgb,webgl_internal_format='SRGB8_ALPHA8' if srgb else 'RGBA8',
            mip_generation=False,vertical_flip=False,browser_color_conversion=False,levels=levels)
    return result


def samplers(db):
    result=[]
    for slot,tag in [(1,'80C70B8E'),(2,'80C70D20')]:
        header=raw(tag)
        ref=db.execute('SELECT class FROM entries WHERE hash=?',(int(tag,16),)).fetchone()[0]
        payload=raw(f'{ref:08X}')
        assert len(payload)==52
        v=struct.unpack('<4IfII6f',payload)
        desc=dict(filter=v[0],address_u=v[1],address_v=v[2],address_w=v[3],mip_lod_bias=v[4],max_anisotropy=v[5],comparison_func=v[6],border_color=v[7:11],min_lod=v[11],max_lod=v[12])
        assert v[:4]==((21,1,1,1) if slot==1 else (20,3,3,3))
        result.append(dict(slot=slot,header=tag,payload=f'{ref:08X}',payload_hex=payload.hex(),payload_sha256=sha(payload),d3d11_sampler_desc=desc,
            webgl_adapter='s1: REPEAT + LINEAR_MIPMAP_LINEAR; s2: CLAMP_TO_EDGE + LINEAR_MIPMAP_NEAREST; MAG_LINEAR; original mip bias added to implicit texture() shader calls',
            lod_clamp_boundary='Original MinLOD/MaxLOD recorded; WebGL sampler MIN_LOD/MAX_LOD supplied from descriptor'))
    return result


def add_texture_bias(glsl,bias):
    # GLSL ES has no sampler LOD-bias state. Preserve original implicit samples
    # with the fragment texture() bias argument; textureLod remains untouched.
    edits=[]
    for match in re.finditer(r'\btexture\((t[0-3]),',glsl):
        tag=match.group(1);i=match.end();depth=1
        while depth:
            if glsl[i]=='(':depth+=1
            elif glsl[i]==')':depth-=1
            i+=1
        amount=bias[2 if tag=='t1' else 1]
        literal=format(amount,'.9g')
        if '.' not in literal and 'e' not in literal:literal+='.0'
        edits.append((i-1,','+literal))
    for at,text in reversed(edits):glsl=glsl[:at]+text+glsl[at:]
    return glsl,len(edits)


def shaders(sampler_records):
    result={}
    for layer,vs,ps,count,pos in [('lightning','80FDA5E0','80FEB767',7,7),('shell','80FDA886','80FC7094',6,6)]:
        for kind,tag in [('vertex',vs),('fragment',ps)]:
            dxbc=source(SOURCE/'shaders'/f'{tag}.dxbc')
            asm=disassemble(dxbc)
            (DEST/'assets'/f'{tag}.asm').write_text(asm,encoding='ascii')
            (DEST/'assets'/f'{tag}.dxbc').write_bytes(dxbc)
            header=[f'out vec4 NativeV{i};' for i in range(count)] if kind=='vertex' else [f'in vec4 NativeV{i};' for i in range(count)]
            if kind=='vertex':
                header+=['uniform vec4 Particle[8];']
                inputs=[f'uvec4 v{i}=floatBitsToUint(Particle[{i}]);' for i in range(8 if layer=='lightning' else 6)]
                if layer=='lightning':inputs+=['uvec4 v8=uvec4(gl_VertexID);','uvec4 v9=uvec4(0);']
                else:
                    header+=['layout(location=0) in vec3 SourcePosition;','layout(location=1) in vec2 SourceUV;','layout(location=2) in vec3 SourceNormal;']
                    inputs+=['uvec4 v6=floatBitsToUint(vec4(SourcePosition,0));','uvec4 v7=floatBitsToUint(vec4(SourceUV,0,0));','uvec4 v8=floatBitsToUint(vec4(SourceNormal,0));','uvec4 v9=uvec4(gl_VertexID);','uvec4 v10=uvec4(0);']
                outputs=[f'NativeV{i}=uintBitsToFloat(o{i});' for i in range(count)]+[f'gl_Position=uintBitsToFloat(o{pos});']
            else:
                header+=['uniform sampler2D t0;','uniform sampler2D t1;','uniform sampler2D t2;','uniform sampler2D t3;','out vec4 fragColor;','uniform vec2 HostViewport;']
                inputs=[f'uvec4 v{i}=floatBitsToUint(NativeV{i});' for i in range(count)]
                inputs+=[f'uvec4 v{pos}=floatBitsToUint(vec4(gl_FragCoord.x,HostViewport.y-gl_FragCoord.y,gl_FragCoord.zw));']
                outputs=['fragColor=uintBitsToFloat(o0);']
                if layer=='shell':
                    header+=['uniform sampler2D SceneDepth;','vec4 loadScene10(ivec2 p) { ivec2 s=textureSize(SceneDepth,0); p=clamp(ivec2(p.x,s.y-1-p.y),ivec2(0),s-1); return vec4(1.0-texelFetch(SceneDepth,p,0).r); }']
            config=dict(header=header,inputs=inputs,outputs=outputs,samplers={'t1':('texture2d','s2')})
            glsl,ops=translate(asm,graphics=config)
            glsl=glsl.replace('#version 430 core','#version 300 es\nprecision highp float;\nprecision highp int;')
            glsl=glsl.replace('layout(std430,binding=0) readonly buffer InputParticles { vec4 particleIn[]; };','')
            glsl=glsl.replace('precise vec4','vec4')
            glsl=glsl.replace('int e=findMSB(v);','int e=-1; for(int k=0;k<32;++k) { if((v>>uint(k))!=0u)e=k; }')
            glsl=re.sub(r'\bcb(\d+)\b',lambda m:('vs_' if kind=='vertex' else 'ps_')+m.group(),glsl)
            glsl,bias_calls=add_texture_bias(glsl,{r['slot']:r['d3d11_sampler_desc']['mip_lod_bias'] for r in sampler_records})
            path=f'assets/{layer}.{kind}.glsl'
            (DEST/path).write_text(glsl,encoding='ascii')
            result[f'{layer}_{kind}']=dict(tag=tag,dxbc_sha256=sha(dxbc),glsl_sha256=sha(glsl.encode()),instructions=ops,path=path,source=glsl,implicit_texture_bias_calls=bias_calls,
                adaptations=['GLSL ES300 version/precision; precise qualifier removed (WebGL lacks it)',
                    'SSBO replaced by explicitly supplied eight Particle vec4 uniforms',
                    'findMSB helper replaced by exact 32-bit scan',
                    'Original sampler mip LOD bias added to implicit texture() calls; explicit textureLod unaffected',
                    'D3D upper-left SV_Position supplied from flipped gl_FragCoord.y',
                    'Shell t10.Load reads reversed value of actual rendered scene depth; original surface identity unknown'])
    return result


def mesh():
    model=raw('80FDBE60');vertices=raw('80FDBE5C');indices=raw('80FDBE5E')
    assert len(vertices)==559*32 and len(indices)==2880*2
    (DEST/'assets/sphere_vertices.bin').write_bytes(vertices)
    (DEST/'assets/sphere_indices.bin').write_bytes(indices)
    return dict(model='80FDBE60',vertex_count=559,index_count=2880,stride=32,
        vertices_base64=b64(vertices),indices_base64=b64(indices),
        vertex_sha256=sha(vertices),index_sha256=sha(indices),
        scale=struct.unpack_from('<3f',model,0x50),translation=struct.unpack_from('<3f',model,0x60),
        uv_scale=struct.unpack_from('<2f',model,0x70),uv_translation=struct.unpack_from('<2f',model,0x78),
        input_layout_boundary='Float3 position/float2 UV/float3 normal matches original stride/signature and sphere audit; native input-layout registration not independently executed')


def constants(tag):
    b=raw(tag);return {name:[list(struct.unpack_from('<4f',b,o)) for o in array(b,off,16,0x80800090)] for name,off in [('vs',0x98),('ps',0x318)]}


def main():
    (DEST/'assets').mkdir(parents=True,exist_ok=True)
    package_index=DEFAULT_OUT/'package_index.sqlite3'
    with package_index.open('rb') as f:index_sha=hashlib.file_digest(f,'sha256').hexdigest()
    INPUTS[package_index.relative_to(ROOT).as_posix()]=dict(bytes=package_index.stat().st_size,sha256=index_sha)
    for dependency in ['export_native_spark.py','dxbc_assembly.py','grenade_vfx.py']:
        source(_project_path(Path(__file__)).with_name(dependency))
    db=sqlite3.connect(f'file:{package_index.as_posix()}?mode=ro',uri=True)
    sampler_records=samplers(db)
    payload=dict(schemaVersion=1,textures=textures(db),samplers=sampler_records,shaders=shaders(sampler_records),mesh=mesh(),
        materials={k:constants(v) for k,v in [('lightning','80FC6A18'),('shell','80FC7095')]})
    (DEST/'assets.js').write_text('window.D2_PULSE_ASSETS='+json.dumps(payload,separators=(',',':'))+';\n',encoding='utf-8')
    manifest=dict(schema_version=1,analysis_script_sha256=sha(_project_path(Path(__file__)).read_bytes()),source_inputs=INPUTS,
        source_files=[dict(path=p,**v) for p,v in INPUTS.items()],
        shader_translator_sha256=sha(_project_path(Path(__file__)).with_name('export_native_spark.py').read_bytes()),
        original_assets_only=True,minecraft_assets_used=False,generated_art_used=False,network_dependencies=False,
        textures={t:{**v,'levels':[{k:x for k,x in level.items() if k!='rgba_base64'} for level in v['levels']]} for t,v in payload['textures'].items()},
        shaders={k:{a:b for a,b in v.items() if a!='source'} for k,v in payload['shaders'].items()},
        samplers=sampler_records,
        mesh={k:v for k,v in payload['mesh'].items() if not k.endswith('_base64')},
        supplied_environment=['Manual independent candidate-layer trigger; no inferred grenade pulse cycle',
            'Default display inputs: time=.05s, camera distance14, exposure E=2^-2, q=1, CB8[4].y=0, extern26[77]=1',
            'Orbit camera, identity object frame and diagnostic ground/occluder in source coordinate units',
            'CB13[1]=(E,16*q,E,q); E and q are explicitly user-supplied experiment inputs, not captured exposure',
            'CB8[4].y and extern26[77] are labelled experiment inputs',
            'Actual scene depth from rendered geometry, reversed and converted with supplied projection N=.1/F=120',
            'Additive ONE/ONE diagnostic blend, depth test LEQUAL/write off, cull disabled; live pass overrides unknown'],
        semantic_boundaries=['Candidate layer individual reproduction only; no original skill dispatch/runtime visual acceptance',
            'GLSL translation preserves observed DXBC operations and bit aliasing but WebGL precision/FMA differs',
            'No bloom, first-person postprocessing or full game render pipeline claimed',
            'Original mip payload concatenation structural evidence does not prove runtime SRV view configuration'],
        ready_to_port=False)
    (DEST/'asset_manifest.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    (DEST/'index.html').write_text(HTML,encoding='utf-8')
    (DEST/'renderer.js').write_text(RENDERER,encoding='utf-8')
    output_paths=[DEST/'index.html',DEST/'renderer.js',DEST/'assets.js',*sorted((DEST/'assets').glob('*'))]
    manifest['output_files']=[dict(path=p.relative_to(DEST).as_posix(),bytes=p.stat().st_size,sha256=sha(p.read_bytes())) for p in output_paths]
    (DEST/'asset_manifest.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(passed=True,textures=len(payload['textures']),mip_levels=sum(v['mip_count'] for v in payload['textures'].values()),shaders=4,vertices=559,indices=2880,output=str(DEST))))


HTML=r'''<!doctype html><html lang="zh-CN"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>D2 原资源 · 候选层单独复现</title>
<style>*{box-sizing:border-box}body{margin:0;background:#090e17;color:#d9e4f5;font:14px system-ui,sans-serif}header{padding:16px 22px;border-bottom:1px solid #26364b}h1{font-size:20px;margin:0 0 6px}.muted{color:#91a7c2;font-size:12px}main{display:grid;grid-template-columns:minmax(420px,1fr) 335px;gap:16px;padding:16px}canvas{display:block;width:100%;height:min(72vh,760px);background:#090e17;touch-action:none;border:1px solid #25374e;border-radius:9px}aside{padding:15px;background:#111b29;border:1px solid #26364b;border-radius:9px}h2{font-size:13px;color:#7ec7f6;margin:18px 0 9px}h2:first-child{margin-top:0}label{display:flex;align-items:center;gap:8px;margin:8px 0}input[type=range]{width:100%;accent-color:#62c7ff}button,select{background:#20344c;border:1px solid #385572;color:#e3f1ff;padding:8px 10px;border-radius:5px;cursor:pointer}button:hover{background:#2b4866}.row{display:flex;gap:7px;flex-wrap:wrap}.value{font:12px ui-monospace,monospace;color:#8bd8ff}pre{font:11px ui-monospace,monospace;white-space:pre-wrap;overflow-wrap:anywhere;max-height:260px;overflow:auto;padding:10px;background:#08111d}details{margin-top:14px;font-size:12px;color:#a9bbd0}.badge{color:#f3c978}#status{padding:10px 2px}footer{padding:0 18px 18px;color:#8c9fb9;font-size:12px}@media(max-width:850px){main{grid-template-columns:1fr}canvas{height:55vh}}</style>
<header><h1>D2 原资源 · 候选层单独复现</h1><div class="muted">build 86657 · 原贴图 / 原 DXBC 运算 / 原球壳网格 · WebGL2 本地实验</div></header>
<main><section><canvas id="view" width="1100" height="720"></canvas><div id="status">加载原资源…</div><div class="muted">拖动旋转相机，滚轮缩放。原技能事件与两层真实时序未确认；此处手动启动各层独立的受控时间线。</div><details open><summary>验证结果（页面自身执行）</summary><pre id="validation">尚未运行验证。不会把 shader 编译通过等同于可见复现。</pre></details></section>
<aside><h2>候选层</h2><label><input id="lightning" type="checkbox" checked>闪电图集候选 · 80F2F014/work2</label><label><input id="shell" type="checkbox" checked>网格球壳候选 · 80BC051A/work2</label><div class="row"><button id="trigger">手动触发 / 重播</button><button id="pause">播放</button><button id="step">逐帧 +1/60s</button></div>
<label>时间 <span id="timeLabel" class="value"></span></label><input id="time" type="range" min="0" max="1.2" value="0.05" step="0.001"><div class="muted">不循环。手动将两个候选节点在本地 t=0 启动；.4s 启用窗口和 .65s 粒子寿命属于不同字段，非原手雷周期。</div>
<h2>明确供应的实验输入</h2><label>曝光 E · 2^<span id="exposureLabel" class="value"></span></label><input id="exposure" type="range" min="-14" max="2" value="-2" step="0.1"><label>曝光比例 q <span id="ratioLabel" class="value"></span></label><input id="ratio" type="range" min="0.1" max="3" value="1" step="0.05"><label>CB8[4].y <span id="cb8Label" class="value"></span></label><input id="cb8" type="range" min="0" max="1" value="0" step="0.01"><label>extern26[77] <span id="weightLabel" class="value"></span></label><input id="weight" type="range" min="0" max="1" value="1" step="0.01">
<h2>相机与实际场景深度</h2><label>场景 <select id="scene"><option value="ground">地面</option><option value="occluder">地面 + 遮挡块</option><option value="empty">无几何</option></select></label><label>距离 <span id="distanceLabel" class="value"></span></label><input id="distance" type="range" min="5" max="35" value="14" step="0.1"><label>地面高度 <span id="groundLabel" class="value"></span></label><input id="ground" type="range" min="-6" max="2" value="-0.7" step="0.05"><div class="muted">t10 来自本页几何深度纹理，非固定深度。相机 N=.1/F=120；坐标单位未等同 Minecraft。</div>
<h2>检查与导出</h2><div class="row"><button id="validate">验证渲染</button><button id="save">保存当前帧 PNG</button></div><details><summary>复现边界</summary><p>原 sampler / mip / sRGB 按资产清单上传；透明 pass 使用供应的 additive ONE/ONE、无剔除、深度测试且不写深度。曝光、CB8 与可见权重可调，均不是现场捕获值。</p><p>无生成图、无 Minecraft 旧电弧贴图；未声称恢复原技能派发、完整后处理或原版视觉验收。</p><a href="asset_manifest.json">资产 SHA 与来源清单</a></details></aside></main><footer class="badge">候选层单独复现 · 研究预览，不是已验证的手雷完整移植</footer>
<script src="assets.js"></script><script src="data.js"></script><script src="renderer.js"></script></html>'''


RENDERER=r'''"use strict";
(async function(){
 const $=id=>document.getElementById(id),canvas=$('view'),gl=canvas.getContext('webgl2',{antialias:false,preserveDrawingBuffer:true});
 const state={time:.05,playing:false,yaw:.65,pitch:.25,last:0,validation:null};
 const A=window.D2_PULSE_ASSETS,D=window.D2_PULSE_DATA;
 window.D2_PREVIEW_STATE=state;
 if(!gl||!A||!D){$('status').textContent='初始化失败：'+(!gl?'需要 WebGL2':!A?'assets.js 未载入':'data.js 未载入');return;}
 const errors=[],programs={},uniformCache=new WeakMap();
 function shader(type,src,name){const s=gl.createShader(type);gl.shaderSource(s,src);gl.compileShader(s);if(!gl.getShaderParameter(s,gl.COMPILE_STATUS))throw Error(name+': '+gl.getShaderInfoLog(s));return s;}
 function program(v,f,name){const p=gl.createProgram();gl.attachShader(p,shader(gl.VERTEX_SHADER,v,name+' VS'));gl.attachShader(p,shader(gl.FRAGMENT_SHADER,f,name+' PS'));gl.linkProgram(p);if(!gl.getProgramParameter(p,gl.LINK_STATUS))throw Error(name+': '+gl.getProgramInfoLog(p));return p;}
 function loc(p,n){let m=uniformCache.get(p);if(!m){m=new Map();uniformCache.set(p,m);}if(!m.has(n))m.set(n,gl.getUniformLocation(p,n));return m.get(n);}
 function vec(p,n,v){const l=loc(p,n);if(l!==null)gl.uniform4fv(l,v);}
 const bytes=s=>Uint8Array.from(atob(s),c=>c.charCodeAt(0));
 try{
 for(const layer of ['lightning','shell'])programs[layer]=program(A.shaders[layer+'_vertex'].source,A.shaders[layer+'_fragment'].source,layer);
 const V=`#version 300 es\nprecision highp float;layout(location=0)in vec3 p;uniform mat4 VP;uniform vec3 offset;out vec3 world;void main(){world=p+offset;gl_Position=VP*vec4(world,1);}`;
 const F=`#version 300 es\nprecision highp float;in vec3 world;out vec4 color;void main(){float grid=step(.97,fract(world.x*.5))+step(.97,fract(world.y*.5));vec3 c=mix(vec3(.018,.028,.043),vec3(.05,.075,.10),min(grid,1.));color=vec4(c,1);}`;
 programs.scene=program(V,F,'scene');
 }catch(e){$('status').textContent='Shader 编译/链接失败';$('validation').textContent=e.stack;return;}
 const textures={};
 for(const [tag,t] of Object.entries(A.textures)){const tex=gl.createTexture();gl.bindTexture(gl.TEXTURE_2D,tex);gl.pixelStorei(gl.UNPACK_ALIGNMENT,1);gl.pixelStorei(gl.UNPACK_COLORSPACE_CONVERSION_WEBGL,gl.NONE);gl.pixelStorei(gl.UNPACK_FLIP_Y_WEBGL,false);for(const l of t.levels)gl.texImage2D(gl.TEXTURE_2D,l.level,t.srgb?gl.SRGB8_ALPHA8:gl.RGBA8,l.width,l.height,0,gl.RGBA,gl.UNSIGNED_BYTE,bytes(l.rgba_base64));gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_BASE_LEVEL,0);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_MAX_LEVEL,t.mip_count-1);textures[tag]=tex;}
 const wrap=gl.createSampler(),clamp=gl.createSampler();
 for(const [sam,address,min] of [[wrap,gl.REPEAT,gl.LINEAR_MIPMAP_LINEAR],[clamp,gl.CLAMP_TO_EDGE,gl.LINEAR_MIPMAP_NEAREST]]){gl.samplerParameteri(sam,gl.TEXTURE_WRAP_S,address);gl.samplerParameteri(sam,gl.TEXTURE_WRAP_T,address);gl.samplerParameteri(sam,gl.TEXTURE_MAG_FILTER,gl.LINEAR);gl.samplerParameteri(sam,gl.TEXTURE_MIN_FILTER,min);const desc=A.samplers[sam===wrap?0:1].d3d11_sampler_desc;gl.samplerParameterf(sam,gl.TEXTURE_MIN_LOD,desc.min_lod);gl.samplerParameterf(sam,gl.TEXTURE_MAX_LOD,desc.max_lod);}
 const sphere=gl.createVertexArray();gl.bindVertexArray(sphere);let vb=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,vb);gl.bufferData(gl.ARRAY_BUFFER,bytes(A.mesh.vertices_base64),gl.STATIC_DRAW);for(const [i,n,off] of [[0,3,0],[1,2,12],[2,3,20]]){gl.enableVertexAttribArray(i);gl.vertexAttribPointer(i,n,gl.FLOAT,false,32,off);}let ib=gl.createBuffer();gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER,ib);gl.bufferData(gl.ELEMENT_ARRAY_BUFFER,bytes(A.mesh.indices_base64),gl.STATIC_DRAW);gl.bindVertexArray(null);
 const sceneVAO=gl.createVertexArray();gl.bindVertexArray(sceneVAO);const sb=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,sb);gl.enableVertexAttribArray(0);gl.vertexAttribPointer(0,3,gl.FLOAT,false,12,0);gl.bindVertexArray(null);
 const emptyVAO=gl.createVertexArray();
 let depthTex,sceneFBO,w=0,h=0;
 function resize(){const ratio=Math.min(devicePixelRatio||1,1.5),nw=Math.max(480,Math.floor(canvas.clientWidth*ratio)),nh=Math.max(300,Math.floor(canvas.clientHeight*ratio));if(nw===w&&nh===h)return;w=canvas.width=nw;h=canvas.height=nh;if(sceneFBO)gl.deleteFramebuffer(sceneFBO);if(depthTex)gl.deleteTexture(depthTex);sceneFBO=gl.createFramebuffer();gl.bindFramebuffer(gl.FRAMEBUFFER,sceneFBO);depthTex=gl.createTexture();gl.bindTexture(gl.TEXTURE_2D,depthTex);gl.texImage2D(gl.TEXTURE_2D,0,gl.DEPTH_COMPONENT24,w,h,0,gl.DEPTH_COMPONENT,gl.UNSIGNED_INT,null);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_MIN_FILTER,gl.NEAREST);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_MAG_FILTER,gl.NEAREST);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_WRAP_S,gl.CLAMP_TO_EDGE);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_WRAP_T,gl.CLAMP_TO_EDGE);gl.framebufferTexture2D(gl.FRAMEBUFFER,gl.DEPTH_ATTACHMENT,gl.TEXTURE_2D,depthTex,0);gl.drawBuffers([gl.NONE]);gl.readBuffer(gl.NONE);if(gl.checkFramebufferStatus(gl.FRAMEBUFFER)!==gl.FRAMEBUFFER_COMPLETE)throw Error('scene depth FBO incomplete');gl.bindFramebuffer(gl.FRAMEBUFFER,null);}
 const dot=(a,b)=>a.reduce((v,x,i)=>v+x*b[i],0),sub=(a,b)=>a.map((x,i)=>x-b[i]),cross=(a,b)=>[a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]],norm=a=>{const d=Math.sqrt(dot(a,a));return a.map(x=>x/d);};
 function multiply(a,b){const r=new Float32Array(16);for(let c=0;c<4;c++)for(let row=0;row<4;row++)for(let k=0;k<4;k++)r[c*4+row]+=a[k*4+row]*b[c*4+k];return r;}
 function camera(){const r=+$('distance').value,eye=[Math.sin(state.yaw)*Math.cos(state.pitch)*r,Math.cos(state.yaw)*Math.cos(state.pitch)*r,Math.sin(state.pitch)*r],z=norm(eye),x=norm(cross([0,0,1],z)),y=cross(z,x);const view=new Float32Array([x[0],y[0],z[0],0,x[1],y[1],z[1],0,x[2],y[2],z[2],0,-dot(x,eye),-dot(y,eye),-dot(z,eye),1]);const n=.1,f=120,s=1/Math.tan(Math.PI/6),proj=new Float32Array([s*h/w,0,0,0,0,s,0,0,0,0,-(f+n)/(f-n),-1,0,0,-2*f*n/(f-n),0]);return {eye,VP:multiply(proj,view),n,f};}
 function geometryScene(mode){const z=+$('ground').value,v=[];if(mode!=='empty')v.push(-50,-50,z,50,-50,z,-50,50,z,-50,50,z,50,-50,z,50,50,z);if(mode==='occluder'){const a=-2,b=2,z0=z,z1=2;for(const q of [[[a,-1,z0],[b,-1,z0],[a,-1,z1],[b,-1,z1]],[[b,-1,z0],[b,1,z0],[b,-1,z1],[b,1,z1]],[[a,1,z0],[a,-1,z0],[a,1,z1],[a,-1,z1]],[[a,1,z1],[b,1,z1],[a,-1,z1],[b,-1,z1]]])for(const i of [0,1,2,2,1,3])v.push(...q[i]);}return new Float32Array(v);}
 function scene(cam,mode){gl.useProgram(programs.scene);gl.uniformMatrix4fv(loc(programs.scene,'VP'),false,cam.VP);gl.uniform3f(loc(programs.scene,'offset'),0,0,0);gl.bindVertexArray(sceneVAO);const a=geometryScene(mode);gl.bindBuffer(gl.ARRAY_BUFFER,sb);gl.bufferData(gl.ARRAY_BUFFER,a,gl.DYNAMIC_DRAW);gl.drawArrays(gl.TRIANGLES,0,a.length/3);}
 function frame(layer,t){const list=D[layer]?.frames||[];if(!list.length)return null;let low=0,high=list.length-1;while(low<high){const m=Math.ceil((low+high)/2);if(list[m].time<=t)low=m;else high=m-1;}return list[low];}
 function particles(f,layer){if(!f)return [];if(f.particles)return f.particles;if(f.attributes)return [{attributes:f.attributes}];return [];}
 function flattened(a,count){const r=new Float32Array(count*4);for(let i=0;i<Math.min(a.length,count);i++)r.set(a[i],i*4);return r;}
 function drawLayer(layer,t,cam){const f=frame(layer,t),items=particles(f,layer);if(!f)return 0;const p=programs[layer];gl.useProgram(p);const mc=A.materials[layer];let v=flattened(mc.vs,layer==='lightning'?97:81),s=flattened(mc.ps,layer==='lightning'?82:1);const emitter=f.emitterBank5?.[0]||f.emitter?.[0]||[1,t/(layer==='lightning'?.4:.65),layer==='lightning'?250:0,0];v.set(emitter,0);v[(layer==='lightning'?96:80)*4]=+$('weight').value;s.set(emitter,0);vec(p,'vs_cb0[0]',v);vec(p,'ps_cb0[0]',s);let c12=new Float32Array(32);c12.set(cam.VP,0);c12.set([...cam.eye,1],28);vec(p,'vs_cb12[0]',c12);let c11=new Float32Array(layer==='lightning'?16:28);c11.set([1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1]);if(layer==='shell'){c11.set([...A.mesh.scale,0],16);c11.set([...A.mesh.translation,0],20);c11.set([...A.mesh.uv_scale,...A.mesh.uv_translation],24);}vec(p,'vs_cb11[0]',c11);let cb13=new Float32Array(8),E=2**(+$('exposure').value),q=+$('ratio').value;cb13.set([E,16*q,E,q],4);vec(p,'ps_cb13[0]',cb13);let cb8=new Float32Array(20);cb8[17]=+$('cb8').value;vec(p,'ps_cb8[0]',cb8);gl.uniform2f(loc(p,'HostViewport'),w,h);
 if(layer==='shell'){let pc12=new Float32Array(52);pc12.set([w,h,1/w,1/h],48);vec(p,'ps_cb12[0]',pc12);vec(p,'ps_cb2[0]',[1/cam.f,(cam.f-cam.n)/(cam.n*cam.f),0,0]);gl.activeTexture(gl.TEXTURE4);gl.bindTexture(gl.TEXTURE_2D,depthTex);gl.bindSampler(4,null);gl.uniform1i(loc(p,'SceneDepth'),4);}
 const tags=layer==='lightning'?['80C70B91','80C23FC1','80C23C13','80C70BA6']:['80C70BA6','80C70ECF','80C70DC5','80C709BC'];tags.forEach((tag,i)=>{gl.activeTexture(gl.TEXTURE0+i);gl.bindTexture(gl.TEXTURE_2D,textures[tag]);gl.bindSampler(i,i===1?clamp:wrap);gl.uniform1i(loc(p,'t'+i),i);});gl.bindVertexArray(layer==='shell'?sphere:emptyVAO);let drawn=0;for(const item of items){if(!item.attributes||item.age>=1)continue;vec(p,'Particle[0]',flattened(item.attributes,8));if(layer==='shell')gl.drawElements(gl.TRIANGLES,A.mesh.index_count,gl.UNSIGNED_SHORT,0);else gl.drawArrays(gl.TRIANGLE_STRIP,0,4);drawn++;}return drawn;}
 function render(opts={}){resize();const cam=camera(),mode=opts.scene||$('scene').value,t=opts.time??state.time;gl.viewport(0,0,w,h);gl.disable(gl.BLEND);gl.enable(gl.DEPTH_TEST);gl.depthFunc(gl.LEQUAL);gl.depthMask(true);gl.disable(gl.CULL_FACE);gl.bindFramebuffer(gl.FRAMEBUFFER,sceneFBO);gl.clearDepth(1);gl.clear(gl.DEPTH_BUFFER_BIT);scene(cam,mode);gl.bindFramebuffer(gl.FRAMEBUFFER,null);gl.clearColor(.008,.014,.025,1);gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT);scene(cam,mode);gl.enable(gl.BLEND);gl.blendFunc(gl.ONE,gl.ONE);gl.depthMask(false);const counts={lightning:0,shell:0};for(const layer of ['lightning','shell'])if(opts[layer]??$(layer).checked)counts[layer]=drawLayer(layer,t,cam);gl.depthMask(true);gl.disable(gl.BLEND);gl.bindVertexArray(null);const err=gl.getError();if(err!==gl.NO_ERROR)errors.push(err);if(!opts.silent)$('status').textContent=`${t.toFixed(3)} s · 闪电 ${counts.lightning} 粒子 · 球壳 ${counts.shell} 粒子 · 原 mip ${Object.values(A.textures).reduce((n,x)=>n+x.mip_count,0)} 级 · ${err?'GL error '+err:'WebGL2 就绪'}`;return counts;}
 function pixels(){const a=new Uint8Array(w*h*4);gl.readPixels(0,0,w,h,gl.RGBA,gl.UNSIGNED_BYTE,a);return a;}
 function difference(a,b){let n=0,total=0,max=0;for(let i=0;i<a.length;i+=4){let d=Math.abs(a[i]-b[i])+Math.abs(a[i+1]-b[i+1])+Math.abs(a[i+2]-b[i+2]);if(d)n++;total+=d;max=Math.max(max,d);}return {changedPixels:n,totalRGBDifference:total,maxRGBDifference:max};}
 function hash(a){let h=2166136261;for(const v of a)h=Math.imul(h^v,16777619);return (h>>>0).toString(16).padStart(8,'0');}
 function finiteData(){let values=0,bad=[];for(const layer of ['lightning','shell'])for(const [fi,f] of (D[layer]?.frames||[]).entries()){if(!Number.isFinite(f.time))bad.push(layer+'.time');for(const [pi,p] of particles(f,layer).entries())for(const [ri,r]of(p.attributes||[]).entries())for(const x of r){values++;if(!Number.isFinite(x))bad.push(`${layer}/${fi}/${pi}/${ri}`);}}return {finite:!bad.length,values,bad:bad.slice(0,10),frameCounts:{lightning:D.lightning?.frames?.length||0,shell:D.shell?.frames?.length||0}};}
 async function validate(){state.playing=false;$('pause').textContent='播放';$('validation').textContent='验证中…';await new Promise(requestAnimationFrame);const result={shaderProgramsLinked:true,cpu:finiteData(),layers:{},depthScene:{},replay:{},suppliedExposure:{E:2**(+$('exposure').value),q:+$('ratio').value,cb8:+$('cb8').value,weight:+$('weight').value},limitations:['GPU像素差异仅验证页面可见绘制，不证明原版手雷视觉/事件','场景深度差异包含几何遮挡与原PS软交界，未隔离原surface身份']};for(const layer of ['lightning','shell']){let best={changedPixels:0},bestTime=0;for(const t of [.05,.1,.18,.3,.45,.6]){render({time:t,scene:'empty',lightning:false,shell:false,silent:true});const base=pixels();render({time:t,scene:'empty',lightning:layer==='lightning',shell:layer==='shell',silent:true});const d=difference(base,pixels());if(d.changedPixels>best.changedPixels){best=d;bestTime=t;}}result.layers[layer]={...best,bestTime};}const t=result.layers.shell.bestTime||.18;render({time:t,scene:'ground',lightning:false,shell:true,silent:true});const one=pixels();render({time:t,scene:'ground',lightning:false,shell:true,silent:true});const two=pixels();result.replay={identical:hash(one)===hash(two),firstHash:hash(one),secondHash:hash(two)};render({time:t,scene:'empty',lightning:false,shell:false,silent:true});const eb=pixels();render({time:t,scene:'empty',lightning:false,shell:true,silent:true});const ef=pixels();render({time:t,scene:'ground',lightning:false,shell:false,silent:true});const gb=pixels();render({time:t,scene:'ground',lightning:false,shell:true,silent:true});const gf=pixels();const e=new Uint8Array(ef.length),g=new Uint8Array(gf.length);for(let i=0;i<e.length;i++){e[i]=Math.max(0,ef[i]-eb[i]);g[i]=Math.max(0,gf[i]-gb[i]);}result.depthScene={...difference(e,g),testTime:t,baselineSubtracted:true};result.glErrors=[...new Set(errors)];result.passed=result.cpu.finite&&result.cpu.frameCounts.lightning>0&&result.cpu.frameCounts.shell>0&&Object.values(result.layers).every(x=>x.changedPixels>0)&&result.replay.identical&&!result.glErrors.length&&result.depthScene.changedPixels>0;state.validation=result;$('validation').textContent=JSON.stringify(result,null,2);render();}
 function sync(){for(const [id,label]of[['exposure','exposureLabel'],['ratio','ratioLabel'],['cb8','cb8Label'],['weight','weightLabel'],['distance','distanceLabel'],['ground','groundLabel']])$(label).textContent=$(id).value;$('timeLabel').textContent=state.time.toFixed(3)+'s';$('time').value=state.time;}
 const duration=D.durationSeconds||1.2;$('time').max=duration;
 for(const id of ['lightning','shell','exposure','ratio','cb8','weight','distance','scene','ground'])$(id).addEventListener('input',()=>{sync();render();});
 $('time').addEventListener('input',()=>{state.time=+$('time').value;state.playing=false;$('pause').textContent='播放';sync();render();});
 $('trigger').onclick=()=>{state.time=0;state.playing=true;state.last=performance.now();$('pause').textContent='暂停';sync();render();};$('pause').onclick=()=>{state.playing=!state.playing;state.last=performance.now();$('pause').textContent=state.playing?'暂停':'播放';};$('step').onclick=()=>{state.playing=false;state.time=Math.min(duration,state.time+1/60);$('pause').textContent='播放';sync();render();};$('validate').onclick=()=>validate().catch(e=>{$('validation').textContent=e.stack;});$('save').onclick=()=>{render();canvas.toBlob(blob=>{const a=document.createElement('a');a.href=URL.createObjectURL(blob);a.download=`d2-candidate-${state.time.toFixed(3)}s.png`;a.click();setTimeout(()=>URL.revokeObjectURL(a.href),1000);});};
 let drag=null;canvas.onpointerdown=e=>{drag=[e.clientX,e.clientY];canvas.setPointerCapture(e.pointerId);};canvas.onpointerup=()=>drag=null;canvas.onpointermove=e=>{if(!drag)return;state.yaw+=(e.clientX-drag[0])*.006;state.pitch=Math.max(-.1,Math.min(1.35,state.pitch+(e.clientY-drag[1])*.006));drag=[e.clientX,e.clientY];render();};canvas.onwheel=e=>{e.preventDefault();$('distance').value=Math.min(35,Math.max(5,+$('distance').value+e.deltaY*.01));sync();render();};
 function loop(now){if(state.playing){state.time=Math.min(duration,state.time+Math.min(.1,(now-state.last)/1000));if(state.time>=duration){state.playing=false;$('pause').textContent='播放';}sync();render();}state.last=now;requestAnimationFrame(loop);}sync();render();requestAnimationFrame(loop);
})().catch(e=>{document.getElementById('status').textContent='预览错误';document.getElementById('validation').textContent=e.stack;});
'''


if __name__=='__main__':main()
