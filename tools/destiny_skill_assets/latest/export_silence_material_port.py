"""Port exact Silence smoke 80C31E9B material/quad, keeping scene adapters explicit.

Stages original mip PNG bytes and source-pinned GLSL only. The full PS retains
native probe/depth/fog/four-MRT arithmetic; the core accepts live scene inputs.
No CPU particle-bank value is guessed to be a GPU-prepared vertex attribute.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import ctypes
import hashlib
import json
import os
import re
import shutil
import struct
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012')
PINS={
 'particle_run1/raw/80C31E9E.bin':'7f787d866a51a8610b1497d3328eb0a4914cf2df1a7b1407f2e012ac69f38c5c',
 'program_run1/raw/80C31E99.bin':'ba17cde3522620984e67cc38ed390906398d591de6679f2c7f5013c8ac1f8362',
 'material_run1/materials/80C31E9B_Vertex.hlsl':'7d834d0aa57954f67fd68566f07cb7c6c08c438186384a1ffc7e1340e206996d',
 'material_run1/materials/80C31E9B_Vertex.bin':'55bf296f7dd9c3cf3f3563441850b438bed9b9c889ded94a9aa2a10e91b7d17d',
 'material_run1/materials/80C31E9B_Pixel.hlsl':'4a5db850c180e86a5bbc3b85a564849e7915b9d0173239985336d649d620d027',
 'material_run1/materials/80C31E9B_Pixel.bin':'24a1e8b159d0556e3ae5d21b324a856f7fd42028f7c0bb6ae63f329f55b811fb',
 'native_vfx_port_20261012/silence_program_run1/output_run2/80C31E99_runtime_stream.json':'f23cb815dd54874b80911704421f9632fee4314ee173514893161b1c5a8e628a',
}


def sha(path):
 with open(winpath(path),'rb') as stream:return hashlib.sha256(stream.read()).hexdigest()
def write(path,value):
 path.parent.mkdir(parents=True,exist_ok=True)
 path.write_text(json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf-8')


def winpath(path):
 value=str(_project_path(Path(path)).resolve())
 return ('\\\\?\\'+value) if os.name=='nt' and not value.startswith('\\\\?\\') else value


def source_textures(stage,out):
 sampler=stage['samplers'][0]
 assert sampler['address_u']==sampler['address_v']==1 and sampler['filter']==21 and sampler['mip_bias']==-.5
 result=[]
 for texture in sorted(stage['textures'],key=lambda t:t['slot']):
  mips=[]
  for level in texture['native_mips']['levels']:
   source=_project_path(Path(level['file']));digest=sha(source)
   relative=_project_path(Path('assets/destiny2mod/textures/native_skills/vfx'))/(digest+'_m'+str(level['mip'])+'.png')
   target=out/relative;target.parent.mkdir(parents=True,exist_ok=True)
   if not os.path.isfile(winpath(target)):shutil.copy2(winpath(source),winpath(target))
   assert sha(target)==digest,'Staged original mip differs'
   mips.append(dict(texture='destiny2mod:native_skills/vfx/'+target.stem,file=relative.as_posix(),source=str(source),sha256=digest,width=level['width'],height=level['height'],mip=level['mip']))
  result.append(dict(texture=mips[0]['texture'],srgb=texture['srgb'],wrap=[True,True],lod=[-.5,sampler['min_lod'],min(sampler['max_lod'],len(mips)-1),0.],mips=mips,source_tag=texture['tag'],slot=texture['slot'],source_sampler=sampler,native_mip_count=texture['native_mips']['native_mip_count'],source_full_mip_bytes_sha256=texture['native_mips']['source_sha256']))
 return result


COMMON='''struct D2SilenceInput {
    vec4 uvAlphaClip; // original PS v0: uv, VS visibility, clip.w
    vec4 warpTransform; // original PS v3 = VS input v0
    vec4 colorTransform; // original PS v4 = VS input v1
    float warpStrength; // original PS v6.w = VS input v6.y
    float atlasPhase; // original PS v7.y = VS input v6.z
    float opacity; // original PS v8.x = VS input v7.y
    float tint; // original PS v8.y = VS input v7.z
    vec3 normal; // normalized original PS v1 (source VS curved billboard normal)
};
struct D2SilenceScene {
    vec3 irradiance; // original max(0, SH probe dot(normal,1)); MC LIVE sky/block adapter
    vec3 directColor; // source cb0[120].xyz
    vec3 directDirection; // source cb0[121].xyz
    float directPower; // pow(max(1e-4,cb8[6].w^2),cb0[123].x)
    float occlusion; // source mix(1,t19 sample,probeBlend)
    vec3 colorScale; // source cb8[7].xyz
    float exposure; // source cb13[1].x
    vec3 depthLayers; // source t10.x,y,w: two LINEAR depths and coverage
    float depthCoverageScale; // source cb2[5].x
    vec3 fogAdd; // already composed source volumetric + atmospheric scene term
    float fogTransmittance; // source volumetric t20/21 transmittance
};
struct D2SilenceMrt { vec4 target0; vec4 target1; vec4 target2; vec4 target3; };
uniform sampler2D NativeSilenceColor0; // 80D8A475, HARDWARE sRGB, 10 original mips
uniform sampler2D NativeSilenceAtlas1; // 80D8A3E4, linear, 11 original mips
uniform sampler2D NativeSilenceWarp2; // 80A683A8, linear, 8 original mips
// All three use source s1 = material sampler0: repeat, trilinear, mip bias -.5.
// Sampler objects install that bias; do not add shader bias a second time.
vec3 d2SilenceLighting(vec3 normal,D2SilenceScene scene){
    float directional=clamp(dot(scene.directDirection,normalize(normal)),0.0,1.0);
    return directional * scene.directColor * scene.directPower * scene.occlusion
           * 0.318309873 + scene.irradiance;
}
'''


def compact_pixel(tile):
 scale=tile['129'];step=tile['130'];count=tile['133'][0]
 return COMMON+f'''D2SilenceMrt d2SilenceMaterial(D2SilenceInput source,D2SilenceScene scene) {{
    vec2 uv=source.uvAlphaClip.xy;
    vec2 warp=texture(NativeSilenceWarp2,uv*source.warpTransform.xy+source.warpTransform.zw).xy;
    vec2 warped=warp*source.warpStrength+uv-source.warpStrength*vec2(0.5);
    float frame=floor({count:.9g}*source.atlasPhase);
    vec2 atlasUv=warped*vec2({scale[0]:.9g},{scale[1]:.9g})+frame*vec2({step[0]:.9g},{step[1]:.9g});
    float mask=texture(NativeSilenceAtlas1,atlasUv).x;
    mask=clamp(source.opacity*exp2(2.20000005*log2(mask)),0.0,1.0);
    if(mask-9.99999997e-7<0.0)discard;
    vec3 color=texture(NativeSilenceColor0,uv*source.colorTransform.xy+source.colorTransform.zw).xyz;
    color=clamp(color*0.5+vec3(0.25),0.0,1.0);
    color=max(vec3(0.0),(color-vec3(2.51188652e-7))*1.00000024);
    // Preserve BOTH source tint multiplies, including the blue lane.
    color*=vec3(source.tint,source.tint,1.0);
    color*=vec3(0.379447013,0.459421009,source.tint);
    vec3 lighting=d2SilenceLighting(source.normal,scene);
    vec3 lit=color*lighting;
    lit*=scene.exposure;
    lit*=scene.colorScale;
    lit=lit*scene.fogTransmittance+scene.fogAdd;
    float alpha=clamp(source.uvAlphaClip.z*mask,0.0,1.0);
    vec2 covered=vec2(1.0)-clamp((scene.depthLayers.xy-source.uvAlphaClip.ww)*0.333333343,0.0,1.0);
    float coverage=scene.depthCoverageScale*(scene.depthLayers.z-1.0)+1.0;
    float split=coverage*(covered.x-covered.y)+covered.y;
    float alpha0=(1.0-split)*alpha,alpha1=(1.0-covered.y)*alpha;
    return D2SilenceMrt(vec4(lit*alpha0,alpha0),vec4(lit*alpha1,alpha1),vec4(alpha0),vec4(alpha1));
}}
'''


def translate(body):
 body=re.sub(r'float([234])\(',r'vec\1(',body)
 body=body.replace('saturate(','sourceSaturate(').replace('rsqrt(','inversesqrt(')
 body=re.sub(r'cmp\(([^\n;]+)\)',r'(\1 ? 1.0 : 0.0)',body)
 body=re.sub(r'(r\d+)\.([xyzw])\2\2\s*\?',r'(\1.\2 != 0.0) ?',body)
 body=body.replace('!= 0)', '!= 0.0)').replace('min(1,','min(1.0,')
 body=re.sub(r't(\d+)\.SampleLevel\(s\d+_s, (.*?), 0\)',r'textureLod(SourceTexture\1, \2, 0.0)',body)
 body=re.sub(r't(\d+)\.Sample\(s\d+_s, (.*?)\)',r'texture(SourceTexture\1, \2)',body)
 return body


SATURATE='''float sourceSaturate(float x){return clamp(x,0.0,1.0);}
vec2 sourceSaturate(vec2 x){return clamp(x,0.0,1.0);}
vec3 sourceSaturate(vec3 x){return clamp(x,0.0,1.0);}
vec4 sourceSaturate(vec4 x){return clamp(x,0.0,1.0);}
'''


def full_pixel(hlsl):
 body='  r0.xy = cb12[12].zw'+hlsl.split('  r0.xy = cb12[12].zw',1)[1]
 body=body.rsplit('  return;',1)[0]
 body=translate(body)
 for slot in (0,2,3,8,12,13):body=body.replace(f'cb{slot}[',f'SourcePsCb{slot}[')
 for slot,name in [(0,'NativeSilenceColor0'),(1,'NativeSilenceAtlas1'),(2,'NativeSilenceWarp2')]:body=body.replace(f'SourceTexture{slot},',name+',')
 uniforms='\n'.join(f'uniform vec4 SourcePsCb{slot}[{count}];' for slot,count in [(0,134),(2,6),(3,16),(8,8),(12,15),(13,2)])
 uniforms+='\n'+'\n'.join(f'uniform sampler{"3D" if slot in (16,17,18,19,21) else "2D"} SourceTexture{slot};' for slot in (10,11,13,16,17,18,19,20,21))
 signature='''D2SilenceMrt d2SilenceFullSourcePS(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,
 vec4 v5,vec4 v6,vec4 v7,vec2 v8,vec4 v9){
vec4 r0=vec4(0),r1=vec4(0),r2=vec4(0),r3=vec4(0),r4=vec4(0),r5=vec4(0),
 r6=vec4(0),r7=vec4(0),r8=vec4(0),r9=vec4(0),r10=vec4(0),r11=vec4(0);
vec4 o0=vec4(0),o1=vec4(0),o2=vec4(0),o3=vec4(0);
'''
 return '// Full original PS register translation, including native probe/fog/depth/four-MRT paths.\n'+COMMON+SATURATE+uniforms+'\n'+signature+body+'return D2SilenceMrt(o0,o1,o2,o3);\n}\n'


def literal_core(hlsl,tile):
 # Preserve source HLSL texture/tint/depth operations mechanically, while the
 # original scene-probe/fog result is an explicit caller scene input.
 body=hlsl.split('  r3.xy = v0.xy * v3.xy',1)[1]
 body='  r3.xy = v0.xy * v3.xy'+body.split('  r5.xyz = -cb3[0].xyz',1)[0]
 body=translate(body)
 body=body.replace('texture(SourceTexture10, r0.xy).xyw','scene.depthLayers')
 for slot in (129,130,133):body=body.replace(f'cb0[{slot}]','vec4('+','.join(format(v,'.9g') for v in tile[str(slot)])+')')
 body=body.replace('cb2[5].x','scene.depthCoverageScale')
 for slot,name in [(0,'NativeSilenceColor0'),(1,'NativeSilenceAtlas1'),(2,'NativeSilenceWarp2')]:body=body.replace(f'SourceTexture{slot},',name+',')
 assert 'cb' not in body and 'SourceTexture' not in body
 return COMMON+SATURATE+'''D2SilenceMrt d2SilenceMaterial(D2SilenceInput source,D2SilenceScene scene){
vec4 v0=source.uvAlphaClip,v3=source.warpTransform,v4=source.colorTransform;
vec4 v6=vec4(0.0,0.0,0.0,source.warpStrength),v7=vec4(0.0,source.atlasPhase,0.0,0.0);
vec2 v8=vec2(source.opacity,source.tint);
vec4 r0=vec4(0),r2=vec4(0),r3=vec4(0),r4=vec4(0),r5=vec4(0);
'''+body+'''
vec3 color=r4.xyz*d2SilenceLighting(source.normal,scene);
color*=scene.exposure;color*=scene.colorScale;color=color*scene.fogTransmittance+scene.fogAdd;
r0.w=sourceSaturate(v0.z*r2.w);
float a0=(1.0-r3.x)*r0.w,a1=(1.0-r3.y)*r0.w;
return D2SilenceMrt(vec4(color*a0,a0),vec4(color*a1,a1),vec4(a0),vec4(a1));
}
'''


def geometry():
 return '''// Exact source VS80C39DC8 billboard math, ten GPU-prepared vec4 attrs.
// CPU particle banks are NOT this stream. No default size/opacity is invented.
struct D2SilenceVertex { vec4 clip;vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;
 vec4 v5;vec4 v6;vec4 v7;vec2 v8;vec3 world; };
D2SilenceVertex d2SilenceVertex(int vertexId,vec4 p[10],mat4 frame,
 vec3 eye,vec3 cameraRight,vec3 cameraUp,vec3 cameraForward,mat4 projectionView,
 float generic2y,float particleVisibility,float source106){
 int corner=vertexId%4;
 vec2 corners[4]=vec2[4](vec2(-1,1),vec2(-1,-1),vec2(1,1),vec2(1,-1));
 vec2 uvs[4]=vec2[4](vec2(0,0),vec2(0,1),vec2(1,0),vec2(1,1));
 float angle=p[8].x*6.28200006+p[5].y;
 vec2 c=corners[corner];
 c=vec2(c.x*cos(angle)-c.y*sin(angle),c.y*cos(angle)+c.x*sin(angle));
 vec3 center=(frame*vec4(p[3].xyz,1.0)).xyz;
 vec3 delta=(cameraRight*c.x+cameraUp*c.y)*p[7].x;
 vec3 eyeVector=eye-center;float distance=length(eyeVector);
 vec3 world=center+delta+normalize(eyeVector)*p[6].w;
 float phase=fract(.280000001*p[5].z);
 // p[5].z = source birth particle ordinal; elapsedSeconds is p[2].w.
 float ordinalFade=clamp(3.33333302*(1.0+source106-phase),0.0,1.0);
 float rangeFade=clamp(min(distance*.166666999-6.0*phase*.166666999-1.33333302,10000.0-distance),0.0,1.0);
 float alpha=rangeFade*ordinalFade*generic2y*particleVisibility;
 if(p[3].w>.999000013)alpha=0.0;
 D2SilenceVertex o;o.world=world;o.clip=projectionView*vec4(world,1.0);
 o.v0=vec4(uvs[corner],alpha,o.clip.w);
 o.v1=vec4((normalize(delta)-cameraForward)*.850000024+cameraForward,0.0);
 o.v2=vec4(eye-world,0.0);o.v3=p[0];o.v4=p[1];o.v5=p[4];
 o.v6=vec4(p[2].w,p[5].w,p[6].xy);o.v7=vec4(0.0,p[6].z,0.0,p[7].x);o.v8=p[7].yz;
 if(alpha<9.99999997e-7||p[7].y<9.99999997e-7)o.clip=vec4(10000,10000,-10000,1);
 return o;
}
'''


def gpu(out,compact,literal,full,geo,textures):
 import numpy as np
 from PIL import Image
 sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')));import moderngl
 ctx=moderngl.create_standalone_context(require=330)
 gl=ctypes.windll.opengl32;gl.glTexParameterf.argtypes=[ctypes.c_uint,ctypes.c_uint,ctypes.c_float]
 checks=[];samplers=[];installed=[]
 for ref in textures:
  first=ref['mips'][0];tex=ctx.texture((first['width'],first['height']),4,dtype='f1',internal_format=0x8C43 if ref['srgb'] else 0x8058)
  tex.build_mipmaps(0,len(ref['mips'])-1)
  for mip in ref['mips']:
   raw=Image.open(winpath(out/mip['file'])).convert('RGBA').tobytes();tex.write(raw,level=mip['mip'])
   assert tex.read(level=mip['mip'])==raw,'Original mip upload/readback differs'
  tex.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR);tex.repeat_x=tex.repeat_y=True;tex.use(ref['slot'])
  gl.glTexParameterf(0x0DE1,0x8501,-.5);bias=ctypes.c_float();gl.glGetTexParameterfv(0x0DE1,0x8501,ctypes.byref(bias));assert bias.value==-.5
  installed.append(tex);samplers.append(dict(slot=ref['slot'],mips=len(ref['mips']),srgb=ref['srgb'],repeat=True,mip_bias=bias.value,original_all_mips_readback_equal=True))
 vertex='#version 330\nin vec2 position;out vec2 uv;void main(){uv=position*.5+.5;gl_Position=vec4(position,0,1);}\n'
 tail='''in vec2 uv;uniform float Warp,Phase,Opacity,Tint,Visibility,Exposure,FogT;
uniform vec3 Irradiance,Depth,FogAdd,Direct;uniform vec4 WarpTransform,ColorTransform;
layout(location=0) out vec4 A;layout(location=1) out vec4 B;layout(location=2) out vec4 C;layout(location=3) out vec4 D;
void main(){D2SilenceInput source;source.uvAlphaClip=vec4(uv,Visibility,12.0);
source.warpTransform=WarpTransform;source.colorTransform=ColorTransform;source.warpStrength=Warp;
source.atlasPhase=Phase;source.opacity=Opacity;source.tint=Tint;source.normal=normalize(vec3(uv-.5,1.0));
D2SilenceScene scene;scene.irradiance=Irradiance;scene.directColor=Direct;scene.directDirection=vec3(0,0,1);
scene.directPower=.8;scene.occlusion=.7;scene.colorScale=vec3(.9,1,.8);scene.exposure=Exposure;
scene.depthLayers=Depth;scene.depthCoverageScale=.6;scene.fogAdd=FogAdd;scene.fogTransmittance=FogT;
D2SilenceMrt result=d2SilenceMaterial(source,scene);A=result.target0;B=result.target1;C=result.target2;D=result.target3;}
'''
 programs=[ctx.program(vertex_shader=vertex,fragment_shader='#version 330\n'+s+tail) for s in (compact,literal)]
 vb=ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],dtype='f4').tobytes());vaos=[ctx.simple_vertex_array(p,vb,'position') for p in programs]
 size=160;targets=[ctx.texture((size,size),4,dtype='f4') for _ in range(4)];fb=ctx.framebuffer(targets);fb.use()
 cases=[(0,0,1,1,1,[.1,.2,.3],[100,100,1]),(.15,.34,1,.5,1,[.7,.6,.5],[13,14,.4]),(.4,.67,.6,.8,.3,[.01,.03,.07],[11,11,1]),(.1,.99,0,.7,1,[.5,.5,.5],[100,100,1]),(.1,.1,1,1,0,[.5,.5,.5],[100,100,1]),(.3,.5,1,1,1,[0,0,0],[100,100,1])]
 for i,(warp,phase,opacity,tint,visibility,irradiance,depth) in enumerate(cases):
  results=[]
  for p,vao in zip(programs,vaos):
   for slot,name in enumerate(['NativeSilenceColor0','NativeSilenceAtlas1','NativeSilenceWarp2']):p[name].value=slot
   for key,value in [('Warp',warp),('Phase',phase),('Opacity',opacity),('Tint',tint),('Visibility',visibility),('Exposure',.8),('FogT',.7),('Irradiance',irradiance),('Depth',depth),('FogAdd',[.01,.02,.03]),('Direct',[.1,.2,.15]),('WarpTransform',[1.3,.7,.2,.1]),('ColorTransform',[.8,1.1,.1,.3])]:p[key].value=value
   fb.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
   results.append(np.stack([np.frombuffer(t.read(),dtype='f4').reshape(size,size,4).copy() for t in targets]))
  np.testing.assert_allclose(results[0],results[1],rtol=8e-6,atol=8e-6)
  assert np.isfinite(results[0]).all()
  for a,b in [(0,2),(1,3)]:
   np.testing.assert_allclose(results[0][a,:,:,3],results[0][b,:,:,0],rtol=0,atol=0)
  checks.append(dict(case=i,warp=warp,atlas_phase=phase,opacity=opacity,tint=tint,visibility=visibility,scene_irradiance_fixture=irradiance,scene_depth_fixture=depth,max_register_error=float(abs(results[0]-results[1]).max()),peak=float(results[0].max())))
 # Compile the full native scene-dependent PS too, without silently replacing it.
 fulltail='''in vec2 uv;layout(location=0)out vec4 A;layout(location=1)out vec4 B;layout(location=2)out vec4 C;layout(location=3)out vec4 D;
void main(){D2SilenceMrt r=d2SilenceFullSourcePS(vec4(uv,1,12),vec4(0,0,1,0),vec4(0,0,12,0),vec4(1,1,0,0),vec4(1,1,0,0),vec4(0),vec4(0,0,0,.1),vec4(0,.5,0,1),vec2(1),vec4(gl_FragCoord));A=r.target0;B=r.target1;C=r.target2;D=r.target3;}
'''
 ctx.program(vertex_shader=vertex,fragment_shader='#version 330\n'+full+fulltail)
 # Geometry is compiled, preserving its full varying ABI. The separate pinned
 # native Compute stream provides actual attrs; this fixture does not exercise it.
 gv='#version 330\n'+geo+'''uniform vec4 P[10];uniform mat4 Frame,Projection;uniform vec3 Eye,Right,Up,Forward;
out vec4 Test;void main(){D2SilenceVertex o=d2SilenceVertex(gl_VertexID,P,Frame,Eye,Right,Up,Forward,Projection,1.0,1.0,.3);gl_Position=o.clip;Test=o.v0;}
'''
 ctx.program(vertex_shader=gv,fragment_shader='#version 330\nin vec4 Test;out vec4 Color;void main(){Color=Test;}')
 write(out/'gpu_validation_receipt.json',dict(status='passed',renderer=ctx.info['GL_RENDERER'],pixel_checks=checks,sampler_checks=samplers,
  full_native_scene_ps_compiled=True,source_vertex_function_compiled=True,geometry_gpu_stream_verified=False,
  scope='Six 4-MRT source-core GLSL fixtures vs mechanical HLSL core translation, using all29 original uploaded mips. Full source scene PS/VS compiled. Not original D3D execution or MC acceptance.',
  fixture_boundary='Scene light/depth/fog and vertex values are numerical test inputs, not recovered native host values. No fixture color/size/opacity becomes a production default.'))


def main():
 parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--out',type=Path,default=EV/'native_vfx_port_20261012/silence_material_run1');parser.add_argument('--gpu',action='store_true');args=parser.parse_args()
 out=args.out.resolve();out.mkdir(parents=True,exist_ok=True);pins={}
 for relative,expected in PINS.items():
  source=EV/relative
  if sha(source)!=expected:raise ValueError('Source pin changed '+str(source))
  target=out/'source'/source.name;target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(source,target)
  pins[source.name]=dict(path=str(source),sha256=expected,bytes=source.stat().st_size,staged=target.relative_to(out).as_posix())
 particle=(EV/'particle_run1/raw/80C31E9E.bin').read_bytes()
 assert struct.unpack_from('<I',particle,0)[0]==0x80C31E99 and struct.unpack_from('<I',particle,24)[0]==0x80C31E9B
 stream=json.loads((out/'source/80C31E99_runtime_stream.json').read_text('utf-8-sig'))
 assert stream['particle']=='80C31E9E' and stream['material']=='80C31E9B' and len(stream['variants'])==8
 assert all(len(v['samples'])==64 and all(len(s['render_vectors'])==10 for s in v['samples']) for v in stream['variants'])
 source=EV/'material_run1/materials';index=source/'materials.json';m=next(m for m in json.loads(index.read_text('utf-8-sig')) if m['material']=='80C31E9B');vs,ps=m['stages']['Vertex'],m['stages']['Pixel']
 assert vs['shader']=='80C39DC8' and ps['shader']=='80C38E74'
 sys.path.insert(0,str(_project_path(ROOT/'tools/weapon_pipeline')));from reticle_material import decode
 vtfx=decode(dict(vs,tfx_bytecode=vs['bytecode']));ptfx=decode(dict(ps,tfx_bytecode=ps['bytecode'][:39]));pfull=decode(dict(ps,tfx_bytecode=ps['bytecode']))
 assert vtfx['status']==ptfx['status']=='decoded'
 tile={k:ptfx['outputs'][k]['expression']['value'] for k in ('129','130','133')}
 assert tile=={'129':[.5,.5,.5,.5],'130':[.5,.25,.5,.25],'133':[3.,3.,3.,3.]}
 assert [(b['encoded_target'],b['expression']['index']) for b in ptfx['bindings']]==[(33,0),(34,1),(35,2),(36,3),(37,4),(38,5)]
 assert sorted(t['tag'] for t in ps['textures'])==sorted(['80D8A475','80D8A3E4','80A683A8'])
 textures=source_textures(ps,out);assert sum(len(t['mips']) for t in textures)==29
 hlsl=(source/'80C31E9B_Pixel.hlsl').read_text();compact=compact_pixel(tile);literal=literal_core(hlsl,tile);full=full_pixel(hlsl);geo=geometry()
 for name,text in [('silence_material.glsl',compact),('silence_material_register_translation.glsl',literal),('silence_full_source_pixel.glsl',full),('silence_geometry.glsl',geo)]:
  (out/name).write_text(text,encoding='utf-8')
 write(out/'source/material_80C31E9B.json',m)
 freeze=EV/'material_run1/source_freeze_materials.json';version=json.loads(freeze.read_text('utf-8-sig'))['source_version']
 geometry_profile=dict(geometry_mode=0,gpu_float4_per_particle=10,vertices=4,source_corner_xy=[[-1,1],[-1,-1],[1,1],[1,-1]],source_uv=[[0,0],[0,1],[1,0],[1,1]],
  position='frame * vec4(input v3.xyz,1)',half_size='input v7.x',roll_radians='input v8.x*6.28200006 + input v5.y',eye_offset='normalize(eye-center)*input v6.w',
  input_to_pixel={'v0':'input v0 -> PS v3 warp UV transform','v1':'input v1 -> PS v4 color UV transform','v2.w':'source elapsedSeconds; PS v6.x (unused core)','v3.xyz/w':'local center / dead age','v4':'PS v5 (unused core)',
   'v5.y/z/w':'roll additive / source birth particle ordinal (state3.x) / PS v6.y unused core','v6.x/y/z/w':'PS v6.z unused / PS v6.w warp / PS v7.y atlas phase / eye offset',
   'v7.x/y/z':'half-size / PS v8.x opacity / PS v8.y tint','v8.x':'roll turns','v9':'not read by source VS'},
  near_fade='saturate(min(distance*.166666999 - 6*fract(.28*v5.z)*.166666999 - 1.33333302,10000-distance))',
  ordinal_fade='saturate(3.33333302*(1+cb106.x-fract(.28*v5.z)))',source106='0.3 - ParticleExtern[71]*1.301',visibility='near*ordinalFade*Generic[2].y*ParticleExtern[77]; zero when inputv3.w>.999000013',
  curved_normal='(normalize(cameraRight*cornerX+cameraUp*cornerY)-cameraForward)*.850000024+cameraForward',
  clipped_when='alpha<1e-6 or inputv7.y<1e-6 -> clip(10000,10000,-10000,1)',
  host_binding='Actual native Compute birth/update/prepare stream is pinned in source/80C31E99_runtime_stream.json (fresh output_run2): 8 explicit MC seeds x64 ages x10 vec4. CPU bank1 records are not these inputs. Source emitter/host providers remain unverified; standalone birth ordinal0 is an explicit MC input, never replaced by elapsedSeconds.',
  units_axes='Source world/camera basis; caller must consistently map positions,basis,eye and units. No global180-degree fix.')
 write(out/'geometry_profile.json',geometry_profile)
 manifest=dict(schema=1,inventory_hash=2625980631,entity='80C392BD',owned_sequence='80C31EB3',particle='80C31E9E',program='80C31E99',material='80C31E9B',vertex_shader=vs['shader'],pixel_shader=ps['shader'],source_version=version,
  chain_evidence=dict(inventory_entity_sequence=stream['ownership'],particle_program=dict(file='source/80C31E9E.bin',offset=0,value='80C31E99'),particle_material=dict(file='source/80C31E9E.bin',offset=24,value='80C31E9B')),
  source_gpu_stream=dict(file='source/80C31E99_runtime_stream.json',sha256=sha(out/'source/80C31E99_runtime_stream.json'),original=str(EV/'native_vfx_port_20261012/silence_program_run1/output_run2/80C31E99_runtime_stream.json'),variants=8,age_samples_per_variant=64,float4_per_particle=10,source_birth_ordinal=0,elapsed_seconds_field='v2.w',ordinal_field='v5.z',boundary='Unmodified native D3D11 birth/update/prepare output with explicit MC seeds and ordinal0; original emitter/live host is not restored.'),
  source_files=pins,source_material_index=dict(path=str(index),sha256=sha(index)),source_freeze=dict(path=str(freeze),sha256=sha(freeze)),
  textures=textures,native_mip_count=29,intrinsic_sampler=dict(material_index=0,shader_sampler='s1',used_by=['t0','t1','t2'],source=ps['samplers'][0]),
  ignored_unbound_sampler_rows=[dict(index=s['index'],tag=s['tag'],reason='Not referenced by sampler TFX; these rows are tile-input records, not admitted sampler descriptions') for s in ps['samplers'] if s['index']>=6],
  source_vertex_tfx=vtfx,source_pixel_tfx_intrinsic_prefix=ptfx,source_pixel_tfx_scene_remaining=dict(raw_bytecode=ps['bytecode'][39:],full_decoder_status=pfull['status'],full_decoder_reason=pfull.get('reason'),boundary='External lighting/fog global inputs stay explicit; unsupported scene opcode is not silently replaced by zero.'),source_tile_constants=tile,
  geometry=dict(file='silence_geometry.glsl',sha256=sha(out/'silence_geometry.glsl'),profile='geometry_profile.json',profile_sha256=sha(out/'geometry_profile.json')),
  shader=dict(file='silence_material.glsl',sha256=sha(out/'silence_material.glsl'),function='D2SilenceMrt d2SilenceMaterial(D2SilenceInput source,D2SilenceScene scene)',samplers=['NativeSilenceColor0','NativeSilenceAtlas1','NativeSilenceWarp2'],uniforms=[],
    output='Four original premultiplied linear RGBA targets; no extra HDR multiplier',full_source_reference=dict(file='silence_full_source_pixel.glsl',sha256=sha(out/'silence_full_source_pixel.glsl'))),
  source_render_states=m['render_states'],scene_dependencies=['t10.xy/w: native two-layer linear depth and coverage','t16/17/18: spatial light probe SH volumes','t19: occlusion volume','cb0[120/121/123]: source direct-light/global expressions','t11/13/20/21 and scene cbuffers: volumetric/atmospheric fog','cb13 exposure and cb8 scene color'],
  mc_scene_adaptation=dict(lighting='Supply actual live MC sky/block irradiance and explicit directional contribution; no fixed white irradiance admission.',depth='Supply actual reconstructed MC linear scene depth to both native depth lanes; coverage1 is the named single-scene adapter. Preserve source 1/3 soft-depth equations.',
    fog='Neutral additive0/transmittance1 is declared scene adaptation, not a static substitute for PS atlas/warp/tint.',exposure='Neutral1 is declared adaptation; original core has no Shield-style HDR multiplier.',
    compositing='MC may consume target0 under explicitly declared premultiplied blend; original four-MRT consumer/compositor is not restored.',
    geometry='Use all ten float4 attrs from the pinned fresh output_run2 native Compute stream; source birth ordinal0 is an explicit MC single-particle input. Do not bind guessed CPU60/RNG to prepared GPU size/opacity.'),
  conversion_status='source_pixel/quad_converted_original29mips_staged_nativeComputeStream_pinned_originalEmitterHost_unbound_not_MC_integrated')
 write(out/'material.json',manifest);write(out/'assets/destiny2mod/native_skills/vfx/silence_source_layer.json',manifest)
 (out/'README.txt').write_text('\n'.join(['Exact Silence smoke material80C31E9B / VS80C39DC8 / PS80C38E74; version '+version,
  'Reproduce: python -X utf8 -B tools/destiny_skill_assets/latest/export_silence_material_port.py --gpu',
  'All29 mip PNG files are unchanged source bytes; t0 hardware sRGB, t1/t2 linear. All intrinsic samplers use source sampler0 repeat/trilinear/bias-.5.',
  'silence_material.glsl accepts explicit source attrs and actual dynamic scene light/depth/fog. There is no fixed white lighting fallback.',
  'silence_full_source_pixel.glsl retains native probe/occlusion/fog/four-MRT reference arithmetic with explicit external scene resources/cbuffers.',
  'The original shader is lit atlas smoke; do not turn it into a static emissive Shield quad. Native MRT composition/exposure/probe scene not restored by MC scene adapter.',
  'Nearfade starts about8..14 source units and reaches full14..20 depending on fract(.28*v5.z), where v5.z is source birth particle ordinal, NOT elapsed clock. The8m Shield QA camera is not automatically valid.',
  'CPU bank1 is NOT VS GPU v0..v9. The pinned fresh output_run2 native Compute stream supplies actual size/opacity/roll/etc: 8 explicit MC seeds x64 ages x10 float4. v2.w is elapsedSeconds; v5.z ordinal0 is an explicit MC single-particle input. Original emitter/host providers remain unverified.',
  'Standalone fixture checks do not prove original D3D execution, MC appearance, native host/emission, or full skill fidelity. No production files changed.','']),encoding='utf-8')
 shutil.copy2(__file__,out/_project_path(Path(__file__)).name)
 if args.gpu:gpu(out,compact,literal,full,geo,textures)
 write(out/'export_receipt.json',dict(status='passed',manifest_sha256=sha(out/'material.json'),exporter_sha256=sha(_project_path(Path(__file__))),original_mips=29,gpu_check=args.gpu,production_modified=False,mc_validation=False,native_compute_stream_pinned=True,gpu_attribute_host_bound=False))
 print(json.dumps(dict(status='passed',out=str(out),original_mips=29,gpu=args.gpu)))


if __name__=='__main__':main()
