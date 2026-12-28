"""Stage exact owned 80C3420B PS/VS math and original shared texture mips.

No generated mip, invented emitter/frame, production resource or native host
default. One optional GPU batch compares compact math and mechanical HLSL
register translations. This is a material conversion, not skill acceptance.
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
import traceback

ROOT=_project_path(Path(__file__)).resolve().parents[3]
SK=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
EV=SK/'skill_effects_20261012'
NATIVE=EV/'native_vfx_port_20261012'
SOLAR=NATIVE/'solar_source_layers_run1'
SOURCE=SOLAR/'extraction_batch_run1/raster_materials/materials'
MATERIAL='80C3420B'
PINS={
 '80C3420B_Pixel.hlsl':'d51e365faf740121af26251a5bfc8095fa7a5022c28eff1c881145fa967c78cf',
 '80C3420B_Pixel.bin':'1c3cdd789172691e1425d4085e88af2dd73dbc0a0278e2266d77940ee8ff9adf',
 '80C3420B_Vertex.hlsl':'ebdbd2054c864fc0b6af64f5e7a3b22f69f87c580d0a297e06751cc67e6b39ea',
 '80C3420B_Vertex.bin':'d56fef80da107490f932e6e886154b7c51b599073a21bb922f8e3ce035110897',
}


def winpath(p):
 v=str(_project_path(Path(p)).resolve())
 return '\\\\?\\'+v if os.name=='nt' and not v.startswith('\\\\?\\') else v


def ref(p):
 with open(winpath(p),'rb') as f:b=f.read()
 return dict(path=str(_project_path(Path(p)).resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())


def read(p):
 with open(winpath(p),encoding='utf-8-sig') as f:return json.load(f)


def write(p,v):
 p=_project_path(Path(p));p.parent.mkdir(parents=True,exist_ok=True)
 with open(winpath(p),'w',encoding='utf8',newline='\n') as f:
  f.write(json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n')


def text(p,v):
 p=_project_path(Path(p));p.parent.mkdir(parents=True,exist_ok=True)
 with open(winpath(p),'w',encoding='utf8',newline='\n') as f:f.write(v)


PS_COMMON='''// Exact PS80C3C0F8, original material80C3420B.
uniform sampler2D NativeSolarColor0; // 80D8A448, linear, 9 original mips.
uniform sampler2D NativeSolarWarp1; // 80A683A8, linear, 8 original mips.
// Both source sampler0: repeat, MIN_MAG_MIP_LINEAR, LOD bias -0.5.
// Install bias ONCE on texture/sampler state; do not add another shader bias.
uniform vec4 SourcePsCb0[133]; // original static cb0[132].x=1, caller supplies.
uniform vec4 SourcePsCb8[8]; // source scene color cb8[7].xyz, required external input.
uniform vec4 SourcePsCb13[2]; // source scene exposure cb13[1].x/w, required external input.
float sourceSaturate(float x){return clamp(x,0.0,1.0);}
vec2 sourceSaturate(vec2 x){return clamp(x,0.0,1.0);}
vec3 sourceSaturate(vec3 x){return clamp(x,0.0,1.0);}
vec4 sourceSaturate(vec4 x){return clamp(x,0.0,1.0);}
'''


def compact_pixel():
 return PS_COMMON+'''vec4 d2SolarHammerMaterial(vec4 v0,vec4 v3,vec3 v4,float w1,float fade){
 vec2 flow=texture(NativeSolarWarp1,v0.xy*v3.xy+v3.zw).xy;
 vec2 warped=flow*vec2(0.300000012)+v0.xy-vec2(0.150000006);
 vec2 mask=texture(NativeSolarColor0,warped).xw;
 mask=exp2(vec2(2.20000005)*log2(mask));
 float threshold=exp2(2.20000005*log2(max(0.00100000005,fade)));
 float intensity=max(0.0,(mask.x-threshold)/max(9.99999975e-6,1.0-threshold));
 float opacity=clamp(SourcePsCb0[132].x*mask.y,0.0,1.0);
 if(intensity*opacity<9.99999997e-7)discard;
 vec3 color=v4*intensity;
 color*=w1;
 color*=SourcePsCb13[1].w;
 color*=SourcePsCb13[1].x;
 color*=SourcePsCb8[7].xyz;
 float alpha=clamp(v0.z*opacity,0.0,1.0);
 return vec4(color*alpha,0.0); // Source o0.w=0; ONE/INV_SRC_ALPHA gives additive RGB.
}
'''


def mechanical_pixel(hlsl):
 body=hlsl.split('  r0.xy = v0.xy',1)[1]
 body='  r0.xy = v0.xy'+body.rsplit('  return;',1)[0]
 body=re.sub(r'float([234])\(',r'vec\1(',body)
 body=body.replace('t1.Sample(s1_s, r0.xy)','texture(NativeSolarWarp1,r0.xy)')
 body=body.replace('t0.Sample(s1_s, r0.xy)','texture(NativeSolarColor0,r0.xy)')
 body=body.replace('saturate(','sourceSaturate(').replace('w1.xww','vec3(w1)')
 body=body.replace('v5.z','fade').replace('cb0[','SourcePsCb0[').replace('cb8[','SourcePsCb8[').replace('cb13[','SourcePsCb13[')
 body=re.sub(r'cmp\(([^\n;]+)\)',r'(\1 ? -1.0 : 0.0)',body)
 body=body.replace('max(0,','max(0.0,').replace('1 + -r0.z','1.0 + -r0.z').replace('o0.w = 0;','o0.w = 0.0;').replace('r0.x != 0)','r0.x != 0.0)')
 if any(t in body for t in ['Sample(','cmp(','cb0[','cb8[','cb13[']):raise ValueError('Untranslated source PS')
 return PS_COMMON+'''vec4 d2SolarHammerMaterial(vec4 v0,vec4 v3,vec3 v4,float w1,float fade){
 vec4 r0=vec4(0.0),r1=vec4(0.0),o0=vec4(0.0);
'''+body+'return o0;\n}\n'


VS_COMMON='''// Exact VS80C38B4D; coordinates and matrices are SOURCE coordinates.
// Caller must apply a single coherent axis/unit adapter to frame, eye and PV.
// p[0..7] are original GPU-prepared TEXCOORD attrs, NOT guessed CPU VM banks.
uniform mat4 SourceFrame;
uniform mat4 SourceProjectionView;
uniform vec3 SourceEye;
uniform vec4 SourceVsCb0[133];
// SourceVsCb0[2]=Generic vec4 extern26/index2;
// [117].x=Particle extern27/field77;
// [103].x=0.3 - Particle extern27/field71 * 1.301.
// Static [97].x=0.25 and [132].x=1 come from original material cbuffer.
struct D2SolarHammerVertex{
 vec4 clip;vec4 v0;vec3 v1;float w1;vec3 v2;vec4 v3;vec4 v4;vec4 v5;vec3 world;
};
'''


def compact_geometry():
 return VS_COMMON+'''D2SolarHammerVertex d2SolarHammerVertex(int vertexId,vec4 p[8]){
 vec2 corners[4]=vec2[4](vec2(-1,1),vec2(-1,-1),vec2(1,1),vec2(1,-1));
 vec2 uvs[4]=vec2[4](vec2(0,0),vec2(0,1),vec2(1,0),vec2(1,1));
 int corner=vertexId%4;
 vec2 c=corners[corner];float s=sin(p[3].w),co=cos(p[3].w);
 c=vec2(c.x*co-c.y*s,c.y*co+c.x*s);
 vec3 velocity=(SourceFrame*vec4(p[1].xyz,0.0)).xyz;
 float speed=length(velocity),denom=0.0000999999975+speed;
 float stretch=min(1.0,0.0333333351*(p[5].x*denom));
 float backShift=c.x>0.0?0.0:stretch;
 vec3 center=(SourceFrame*vec4(p[2].xyz,1.0)).xyz;
 vec3 view=normalize(SourceEye-center);
 vec3 width=normalize(cross(view,normalize(velocity)));
 vec3 longitudinal=cross(width,view);
 vec3 world=center-backShift*velocity/denom+p[5].z*(longitudinal*c.x+width*c.y);
 float distance=length(SourceEye-center);
 float phase=fract(0.280000001*p[4].z);
 float phaseFade=clamp(3.33333302*(1.0+SourceVsCb0[103].x-phase),0.0,1.0);
 float rangeFade=clamp(min(5.0*distance-5.0*SourceVsCb0[97].x*phase-2.5,10000.0-distance),0.0,1.0);
 float stretchFade=max(0.0,1.0/(1.0+stretch/(2.0*p[5].z)));
 float alpha=rangeFade*phaseFade*stretchFade*SourceVsCb0[2].y*SourceVsCb0[117].x;
 if(p[1].w>0.999000013)alpha=0.0;
 D2SolarHammerVertex o;o.world=world;o.clip=SourceProjectionView*vec4(world,1.0);
 o.v0=vec4(uvs[corner],alpha,o.clip.w);o.v1=view;o.w1=p[5].w;
 o.v2=SourceEye-world;o.v3=p[0];o.v4=vec4(p[3].xyz,p[4].w);
 o.v5=vec4(p[4].xy,p[5].yz);
 if(alpha<9.99999997e-7||SourceVsCb0[132].x<9.99999997e-7)o.clip=vec4(10000,10000,-10000,1);
 return o;
}
'''


def mechanical_geometry(hlsl):
 body='  x0[0].xy'+hlsl.split('  x0[0].xy',1)[1]
 body=body.rsplit('  return;',1)[0]
 body=re.sub(r'float([234])\(',r'vec\1(',body)
 body=body.replace('sincos(v3.w, r1.x, r2.x);','r1.x=sin(v3.w); r2.x=cos(v3.w);')
 body=body.replace('rsqrt(','inversesqrt(').replace('saturate(','sourceSaturate(').replace('frac(','fract(')
 body=body.replace('x0[r0.x+0]','x0[int(r0.x)]').replace('x1[r0.x+0]','x1[int(r0.x)]')
 casts={
  '(int)v8.x':'vertexId','(int)r0.x':'int(r0.x)',
  '(uint)r0.x << 2':'float(uint(r0.x) << 2u)',
  '(int)-r0.x':'-int(r0.x)','(int)-r0.z':'-int(r0.z)',
  '(int)r0.z':'int(r0.z)','(int)r0.w':'int(r0.w)','(int)r0.y':'int(r0.y)'}
 for a,b in casts.items():body=body.replace(a,b)
 body=body.replace('r0.x = int(r0.y) | int(r0.x);','r0.x = float(int(r0.y) | int(r0.x));')
 body=re.sub(r'cmp\(([^\n;]+)\)',r'(\1 ? -1.0 : 0.0)',body)
 body=body.replace('r0.z ? 0 :','(r0.z != 0.0) ? 0.0 :')
 body=body.replace('r0.y ? 0 : 1','(r0.y != 0.0) ? 0.0 : 1.0')
 body=body.replace('r0.xxxx ?','(r0.x != 0.0) ?')
 body=body.replace('max(0,','max(0.0,').replace('min(1,','min(1.0,').replace('min(r0.z, r0.x)','min(r0.z, r0.x)')
 body=body.replace('1 + r0.y','1.0 + r0.y').replace('1 / r0.y','1.0 / r0.y')
 body=body.replace('p1.x = v5.w;','opacityOut = v5.w;')
 for i in range(4):body=body.replace(f'cb1[{i}]',f'SourceFrame[{i}]').replace(f'cb12[{i}]',f'SourceProjectionView[{i}]')
 body=body.replace('cb12[7].xyz','SourceEye').replace('cb0[','SourceVsCb0[')
 if any(x in body for x in ['cb1[','cb12[','cb0[','(int)','(uint)','cmp(','sincos(','frac(']):raise ValueError('Untranslated source VS')
 return VS_COMMON+'''float sourceSaturate(float x){return clamp(x,0.0,1.0);}
D2SolarHammerVertex d2SolarHammerVertex(int vertexId,vec4 p[8]){
 vec4 v0=p[0],v1=p[1],v2=p[2],v3=p[3],v4=p[4],v5=p[5];
 vec4 r0=vec4(0),r1=vec4(0),r2=vec4(0),r3=vec4(0),r4=vec4(0);
 vec4 o0=vec4(0),o3=vec4(0),o4=vec4(0),o5=vec4(0),o6=vec4(0);
 vec3 o1=vec3(0),o2=vec3(0);float opacityOut=0.0;
 vec4 x0[4];vec4 x1[4];
'''+body+'''return D2SolarHammerVertex(o6,o0,o1,opacityOut,o2,o3,o4,o5,SourceEye-o2);
}
'''


def stage_pair(pixel,geometry):
 attrs='\n'.join(f'layout(location={i}) in vec4 SourceAttr{i};' for i in range(8))
 varying='''out vec4 SolarV0;out vec3 SolarV1;out float SolarW1;out vec3 SolarV2;
out vec4 SolarV3;out vec4 SolarV4;out vec4 SolarV5;
'''
 vert='#version 330\n'+geometry+attrs+'\n'+varying+'''void main(){
 vec4 p[8]=vec4[8](SourceAttr0,SourceAttr1,SourceAttr2,SourceAttr3,SourceAttr4,SourceAttr5,SourceAttr6,SourceAttr7);
 D2SolarHammerVertex o=d2SolarHammerVertex(gl_VertexID,p);
 gl_Position=o.clip;SolarV0=o.v0;SolarV1=o.v1;SolarW1=o.w1;SolarV2=o.v2;
 SolarV3=o.v3;SolarV4=o.v4;SolarV5=o.v5;
}
'''
 frag='#version 330\n'+pixel+varying.replace('out ','in ')+'''layout(location=0) out vec4 Color;
void main(){Color=d2SolarHammerMaterial(SolarV0,SolarV3,SolarV4.xyz,SolarW1,SolarV5.z);}
'''
 return vert,frag


def stage_textures(stage,out):
 import numpy as np
 from PIL import Image
 old_index=EV/'material_run1/materials/materials.json'
 old_freeze=EV/'material_run1/source_freeze_materials.json'
 old=read(old_index)
 if read(old_freeze)['source_version']!=read(SOLAR/'owned_inventory.json')['source_version'] or read(old_freeze)['before_after_frozen'] is not True:
  raise ValueError('Shared texture source version is not frozen current source')
 sampler=stage['samplers'][0]
 if sampler['filter']!=21 or sampler['address_u']!=1 or sampler['address_v']!=1 or sampler['mip_bias']!=-.5:
  raise ValueError('Original sampler differs')
 result=[]
 for t in sorted(stage['textures'],key=lambda t:t['slot']):
  candidates=[(m['material'],s,tx) for m in old for s,d in m['stages'].items() for tx in d.get('textures',[])
              if tx['tag']==t['tag'] and tx['source_sha256']==t['source_sha256'] and tx.get('native_mips')]
  if not candidates:raise ValueError('No exact shared original mip chain: '+t['tag'])
  shared_material,shared_stage,tx=candidates[0]
  native=tx['native_mips'];levels=native['levels']
  if len(levels)!=native['native_mip_count'] or levels[-1]['width']!=1 or levels[-1]['height']!=1 or tx['srgb']!=t['srgb']:
   raise ValueError('Incomplete original mip chain')
  with Image.open(winpath(t['file'])) as current,Image.open(winpath(levels[0]['file'])) as source:
   if not np.array_equal(np.asarray(current.convert('RGBA')),np.asarray(source.convert('RGBA'))):
    raise ValueError('Current referenced texture mip0 differs from shared original texture')
  mips=[]
  for lv in levels:
   identity=ref(lv['file'])
   relative=_project_path(Path('assets/destiny2mod/textures/native_skills/vfx'))/(t['tag'].lower()+'_'+native['source_sha256'][:12]+'_m'+str(lv['mip'])+'.png')
   dest=out/relative;dest.parent.mkdir(parents=True,exist_ok=True)
   shutil.copyfile(winpath(lv['file']),winpath(dest))
   if ref(dest)['sha256']!=identity['sha256']:raise ValueError('Staged source mip changed')
   with Image.open(winpath(dest)) as image:
    if image.size!=(lv['width'],lv['height']):raise ValueError('Mip size differs')
   mips.append(dict(mip=lv['mip'],width=lv['width'],height=lv['height'],source=identity,
       file=relative.as_posix(),texture='destiny2mod:native_skills/vfx/'+dest.stem,sha256=identity['sha256']))
  result.append(dict(slot=t['slot'],source_tag=t['tag'],source_texture_content_sha256=t['source_sha256'],
      texture=mips[0]['texture'],srgb=t['srgb'],wrap=[True,True],lod=[-.5,0,len(mips)-1,0],mips=mips,
      source_sampler=sampler,native_mip_count=native['native_mip_count'],source_full_mip_bytes_sha256=native['source_sha256'],
      native_bytes=native['native_bytes'],source_material_index=ref(old_index),source_freeze=ref(old_freeze),
      existing_cache_context=dict(material=shared_material,stage=shared_stage,original_slot=tx['slot']),
      shared_reference_proof='same245048 version, exact texture hash/content SHA and mip0 pixel equality; no cross-skill material/emitter borrowing',
      full_raw_sha_boundary='GetRawBytes(true) digest in frozen extraction receipt; compressed full buffer is not preserved',
      mip_generation=False))
 return result


def gpu_verify(out,pixel,literal,geometry,geometry_literal,textures,pair,material):
 import numpy as np
 from PIL import Image
 sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
 import moderngl
 ctx=moderngl.create_standalone_context(require=330)
 gl=ctypes.windll.opengl32
 gl.glTexParameterf.argtypes=[ctypes.c_uint,ctypes.c_uint,ctypes.c_float]
 gl.glTexParameteri.argtypes=[ctypes.c_uint,ctypes.c_uint,ctypes.c_int]
 gl.glTexImage2D.argtypes=[ctypes.c_uint,ctypes.c_int,ctypes.c_int,ctypes.c_int,ctypes.c_int,ctypes.c_int,ctypes.c_uint,ctypes.c_uint,ctypes.c_void_p]
 gl.glGetTexImage.argtypes=[ctypes.c_uint,ctypes.c_int,ctypes.c_uint,ctypes.c_uint,ctypes.c_void_p]
 gl.glGetTexParameterfv.argtypes=[ctypes.c_uint,ctypes.c_uint,ctypes.POINTER(ctypes.c_float)]
 installed=[];sampler_checks=[]
 for t in textures:
  m0=t['mips'][0];tex=ctx.texture((m0['width'],m0['height']),4,dtype='f1',internal_format=0x8058)
  tex.use(t['slot'])
  for lv in t['mips']:
   with Image.open(winpath(out/lv['file'])) as image:raw=image.convert('RGBA').tobytes()
   data=ctypes.create_string_buffer(raw)
   gl.glTexImage2D(0x0DE1,lv['mip'],0x8058,lv['width'],lv['height'],0,0x1908,0x1401,data)
   back=ctypes.create_string_buffer(len(raw));gl.glGetTexImage(0x0DE1,lv['mip'],0x1908,0x1401,back)
   if back.raw!=raw:raise ValueError('GPU original mip readback differs')
  gl.glTexParameteri(0x0DE1,0x813C,0);gl.glTexParameteri(0x0DE1,0x813D,len(t['mips'])-1)
  tex.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR);tex.repeat_x=tex.repeat_y=True
  gl.glTexParameterf(0x0DE1,0x8501,-.5)
  bias=ctypes.c_float();gl.glGetTexParameterfv(0x0DE1,0x8501,ctypes.byref(bias))
  if bias.value!=-.5:raise ValueError('Original mip bias not installed')
  sampler_checks.append(dict(texture=t['source_tag'],mips=len(t['mips']),all_original_mips_readback_equal=True,
       rgba8_linear=True,repeat=True,filter='LINEAR_MIPMAP_LINEAR/LINEAR',mip_bias=bias.value,generated_mips=0))
  installed.append(tex)
 # Compile the exported, complete stage pair too, without inventing an emitter.
 stage_program=ctx.program(vertex_shader=pair[0],fragment_shader=pair[1])
 vertex='#version 330\nin vec2 position;out vec2 uv;void main(){uv=position*.5+.5;gl_Position=vec4(position,0,1);}\n'
 tail='''in vec2 uv;uniform vec4 FixtureWarp;uniform vec3 FixtureColor;
uniform float Visibility,Opacity,Fade;uniform vec2 UVScale;
layout(location=0) out vec4 Color;layout(location=1) out vec4 Flow;layout(location=2) out vec4 Sample;
void main(){vec2 q=uv*UVScale;
 Flow=texture(NativeSolarWarp1,q*FixtureWarp.xy+FixtureWarp.zw);
 Sample=texture(NativeSolarColor0,Flow.xy*vec2(.300000012)+q-vec2(.150000006));
 Color=d2SolarHammerMaterial(vec4(q,Visibility,1),FixtureWarp,FixtureColor,Opacity,Fade);}
'''
 programs=[ctx.program(vertex_shader=vertex,fragment_shader='#version 330\n'+s+tail) for s in (pixel,literal)]
 vb=ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],dtype='f4').tobytes())
 vaos=[ctx.simple_vertex_array(p,vb,'position') for p in programs]
 size=192;targets=[ctx.texture((size,size),4,dtype='f4') for _ in range(3)]
 fbo=ctx.framebuffer(targets);fbo.use()
 scenes=[(0,1,0,1),(1,0,0,1),(.2,.7,.05,1),(1,1,0,1),(1,1,.5,1),(1,1,.99,1),(1,1,1,1),(1,1,1.1,1),(1,1,.2,32),(1,1,.05,128)]
 checks=[];previews=[];last_output=None;last_fixture=None
 for index,(visibility,opacity,fade,scale) in enumerate(scenes):
  warp=(.2,1.0,(index*.217)%1,(index*.113)%1);color=(1.5,.4,.08)
  cb0=np.zeros((133,4),dtype='f4');cb0[132]=material['stages']['Pixel']['cbuffer'][132]
  cb8=np.zeros((8,4),dtype='f4');cb8[7,:3]=[.8,1.1,.9]
  cb13=np.zeros((2,4),dtype='f4');cb13[1]=[1.25,0,0,.75]
  outputs=[]
  for p,vao in zip(programs,vaos):
   p['NativeSolarColor0'].value=0;p['NativeSolarWarp1'].value=1
   p['FixtureWarp'].value=warp;p['FixtureColor'].value=color
   for name,v in [('Visibility',visibility),('Opacity',opacity),('Fade',fade)]:p[name].value=v
   p['UVScale'].value=(scale,scale)
   p['SourcePsCb0'].write(cb0.tobytes());p['SourcePsCb8'].write(cb8.tobytes());p['SourcePsCb13'].write(cb13.tobytes())
   fbo.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
   outputs.append([np.frombuffer(t.read(),dtype='f4').reshape(size,size,4).copy() for t in targets])
  a,b=outputs[0][0],outputs[1][0]
  np.testing.assert_allclose(a,b,rtol=5e-6,atol=5e-6)
  sample=outputs[0][2][...,[0,3]]
  with np.errstate(divide='ignore',invalid='ignore'):
   masks=np.exp2(np.float32(2.20000005)*np.log2(sample))
  threshold=np.exp2(np.float32(2.20000005)*np.log2(np.float32(max(.00100000005,fade))))
  intensity=np.maximum(0,(masks[...,0]-threshold)/max(np.float32(9.99999975e-6),np.float32(1)-threshold))
  op=np.clip(cb0[132,0]*masks[...,1],0,1)
  alpha=np.clip(np.float32(visibility)*op,0,1)
  oracle=np.zeros_like(a)
  oracle[...,:3]=np.asarray(color,dtype='f4')*intensity[...,None]*np.float32(opacity)*cb13[1,3]*cb13[1,0]*cb8[7,:3]*alpha[...,None]
  retained=(intensity*op)>=np.float32(9.99999997e-7)
  oracle[~retained]=0
  np.testing.assert_allclose(a,oracle,rtol=2e-5,atol=2e-5)
  checks.append(dict(index=index,visibility_fixture=visibility,opacity_fixture=opacity,fade_fixture=fade,uv_scale_fixture=scale,
       max_register_error=float(abs(a-b).max()),max_numpy_error=float(abs(a-oracle).max()),
       max_rgb=float(a[...,:3].max()),max_abs_alpha=float(abs(a[...,3]).max()),nonzero_rgb_pixels=int(np.any(a[...,:3]!=0,axis=-1).sum())))
  if visibility and opacity and fade<.99:
   np.save(out/f'gpu_hdr_{index}.npy',a)
   rgb=np.maximum(0,a[...,:3]);display=np.clip(rgb/(1+rgb),0,1)
   image=Image.fromarray(np.round(display*255).astype('u1'),'RGB').transpose(Image.Transpose.FLIP_TOP_BOTTOM)
   image.save(out/f'gpu_material_{index}.png');previews.append(image)
   last_output=a.copy();last_fixture=(index,outputs[0][0].copy())
 # Verify source ONE / INV_SRC_ALPHA with alpha0 on an actual float framebuffer.
 # Last successful nonzero fixture remains configured on compact program.
 compact=programs[0];vao=vaos[0]
 background=(.13,.21,.37,.41)
 fbo.clear(*background);ctx.enable(moderngl.BLEND);ctx.blend_func=(moderngl.ONE,moderngl.ONE_MINUS_SRC_ALPHA)
 vao.render(mode=moderngl.TRIANGLE_STRIP);ctx.disable(moderngl.BLEND)
 blended=np.frombuffer(targets[0].read(),dtype='f4').reshape(size,size,4).copy()
 # Current configured final fixture is index9; obtain its original output.
 source=outputs[0][0]
 np.testing.assert_allclose(blended,source+np.asarray(background,dtype='f4'),rtol=3e-6,atol=3e-6)
 blend_check=dict(source_factor='ONE',destination_factor='INV_SRC_ALPHA',source_alpha=0,
     max_error=float(abs(blended-source-np.asarray(background,dtype='f4')).max()))
 geometry_tail='''uniform int FixtureVertexId;uniform vec4 FixtureP[8];
layout(location=0) out vec4 O0;layout(location=1) out vec4 O1;
layout(location=2) out vec4 O2;layout(location=3) out vec4 O3;
layout(location=4) out vec4 O4;layout(location=5) out vec4 O5;
layout(location=6) out vec4 O6;layout(location=7) out vec4 O7;
void main(){D2SolarHammerVertex o=d2SolarHammerVertex(FixtureVertexId,FixtureP);
O0=o.clip;O1=o.v0;O2=vec4(o.v1,o.w1);O3=vec4(o.v2,1);
O4=o.v3;O5=o.v4;O6=o.v5;O7=vec4(o.world,1);}
'''
 gprograms=[ctx.program(vertex_shader=vertex,fragment_shader='#version 330\n'+s+geometry_tail) for s in (geometry,geometry_literal)]
 gvaos=[ctx.simple_vertex_array(p,vb,'position') for p in gprograms]
 gtextures=[ctx.texture((1,1),4,dtype='f4') for _ in range(8)];gfbo=ctx.framebuffer(gtextures);gfbo.use()
 rng=np.random.default_rng(245048);gchecks=[]
 for case in range(12):
  attrs=np.zeros((8,4),dtype='f4');attrs[0]=[.2,1,.3,.1];attrs[1]=[.4,.15,.1,1 if case==10 else 0]
  attrs[2,:3]=rng.uniform(-.3,.3,3);attrs[3]=[1.5,.4,.08,case*.31]
  attrs[4]=[.2,.7,case*.53,.9];attrs[5]=[case*.2,.1,.05+case*.03,.8]
  frame=np.eye(4,dtype='f4');ang=case*.17;c,s=np.cos(ang),np.sin(ang)
  frame[:3,:3]=[[c,-s,0],[s,c,0],[0,0,1]];frame[:3,3]=[.2,-.1,.3]
  eye=np.array([1.3,-1.7,.2 if case==0 else 2+case*.1],dtype='f4')
  projection=np.eye(4,dtype='f4');projection[0,0]=.6;projection[1,1]=.8
  cb=np.asarray(material['stages']['Vertex']['cbuffer'],dtype='f4').copy()
  cb[2]=[0,.7,0,0];cb[103]=[.3-1.301*(case*.05),0,0,0];cb[117]=[0 if case==11 else .8,0,0,0]
  for corner in range(4):
   result=[]
   for p,vao in zip(gprograms,gvaos):
    p['FixtureVertexId'].value=4*(case%3)+corner;p['FixtureP'].write(attrs[:p['FixtureP'].array_length].tobytes())
    p['SourceFrame'].write(frame.T.tobytes());p['SourceProjectionView'].write(projection.T.tobytes());p['SourceEye'].value=tuple(eye)
    p['SourceVsCb0'].write(cb.tobytes());gfbo.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
    result.append(np.concatenate([np.frombuffer(t.read(),dtype='f4') for t in gtextures]))
   np.testing.assert_allclose(result[0],result[1],rtol=2e-5,atol=2e-5)
   gchecks.append(dict(case=case,vertex_id=4*(case%3)+corner,max_register_error=float(abs(result[0]-result[1]).max())))
 sheet=Image.new('RGB',(size*3,size*2))
 for i,image in enumerate(previews[:6]):sheet.paste(image,(i%3*size,i//3*size))
 sheet.save(out/'gpu_material_contact_sheet.png')
 write(out/'gpu_validation_receipt.json',dict(status='passed',renderer=ctx.info['GL_RENDERER'],
     exported_stage_pair_compiled=True,pixel_checks=checks,geometry_checks=gchecks,sampler_checks=sampler_checks,blend_check=blend_check,
     gpu_batch_count=1,generated_mips=0,
     scope='Translated original PS/VS arithmetic on explicit fixture inputs; not original D3D execution, native host/emitter, MC rendering or complete skill acceptance.',
     fixture_boundary='Unknown source scene/Generic/Particle/vertex attributes are supplied numerical fixtures only; they are not runtime bindings.',
     preview_display_only='PNG uses Reinhard RGB/(1+RGB); NPY retains linear HDR output.'))
 ctx.release()


def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,default=NATIVE/'solar_hammer_material_run1');ap.add_argument('--gpu',action='store_true')
 a=ap.parse_args();out=a.out.resolve()
 if out.exists():raise FileExistsError('Choose a fresh immutable output directory; do not rerun successful evidence')
 out.mkdir(parents=True)
 sources={}
 for name,pin in PINS.items():
  p=SOURCE/name;r=ref(p)
  if r['sha256']!=pin:raise ValueError('Pinned original shader differs: '+name)
  sources[name]=r
 (out/'source').mkdir(exist_ok=True)
 for name in PINS:shutil.copyfile(SOURCE/name,out/'source'/name)
 material=next(m for m in read(SOURCE/'materials.json') if m['material']==MATERIAL)
 write(out/'source/material_80C3420B.json',material)
 sys.path.insert(0,str(_project_path(ROOT/'tools/weapon_pipeline')))
 from reticle_material import decode
 tfx={k:decode(dict(s,tfx_bytecode=s['bytecode'])) for k,s in material['stages'].items()}
 if any(v['status']!='decoded' for v in tfx.values()):raise ValueError('Material TFX unsupported')
 textures=stage_textures(material['stages']['Pixel'],out)
 pixel=compact_pixel();literal=mechanical_pixel((SOURCE/'80C3420B_Pixel.hlsl').read_text())
 geometry=compact_geometry();geo_literal=mechanical_geometry((SOURCE/'80C3420B_Vertex.hlsl').read_text())
 pair=stage_pair(pixel,geometry)
 for name,s in [('solar_hammer_material.glsl',pixel),('solar_hammer_material_register_translation.glsl',literal),
                ('solar_hammer_geometry.glsl',geometry),('solar_hammer_geometry_register_translation.glsl',geo_literal),
                ('solar_hammer_stage.vert',pair[0]),('solar_hammer_stage.frag',pair[1])]:text(out/name,s)
 candidate=read(SOLAR/'conversion_candidates.json')['primary_conversion_candidate']
 profile=dict(schema=1,inventory_hash=2747500761,entity='80C2FAAB',sequence='80C33606',work=4,particle='80C34244',program='80C34240',material=MATERIAL,
     source_version=read(SOLAR/'owned_inventory.json')['source_version'],source_contract=ref(SOLAR/'conversion_candidates.json'),
     owned_chain=candidate['direct_evidence'],source_shaders=sources,source_material_index=ref(SOURCE/'materials.json'),
     source_tfx=tfx,source_render_states=material['render_states'],textures=textures,
     source_constants=dict(vs97=material['stages']['Vertex']['cbuffer'][97],vs132=material['stages']['Vertex']['cbuffer'][132],ps132=material['stages']['Pixel']['cbuffer'][132]),
     shader=dict(pixel='solar_hammer_material.glsl',geometry='solar_hammer_geometry.glsl',vertex_stage='solar_hammer_stage.vert',fragment_stage='solar_hammer_stage.frag',glsl_version=330,
         output='source linear RGB, o0.w exactly0, ONE/INV_SRC_ALPHA additive; source cutout retained',
         required_external_inputs=['SourceFrame','SourceProjectionView','SourceEye','GPU source TEXCOORD attrs0..7',
              'SourceVsCb0[2]=Generic26/2','SourceVsCb0[117].x=Particle27/77','SourceVsCb0[103].x=.3-1.301*Particle27/71',
              'SourcePsCb8[7].xyz scene color','SourcePsCb13[1].x/w scene exposure']),
     boundaries=['No generated mip; 17 PNGs are byte-identical existing current-source native2 exports.',
          'Original full compressed buffers are not saved; fullraw SHA is extraction evidence, staged PNG SHA is currently rechecked.',
          'No source emitter/Generic producer/Particle field/transform-slot provider is inferred.',
          'Source coordinate/unit transform is an explicit runtime caller responsibility; no guessed MC frame is installed.',
          'Native zero-velocity or eye-parallel degeneracies remain unmodified, not patched with arbitrary fallback.',
          'Direct declaration material slots8/12/20 remain inventoried only, not extracted or converted.'],
     native_live_dispatch_verified=False,native_emitter_complete=False,production_admitted=False,production_installed=False,mc_validation=False)
 write(out/'material.json',profile);write(out/'geometry_profile.json',dict(schema=1,stage=profile['shader'],source_tfx=tfx['Vertex'],
       attr_mapping=dict(uv_warp='p0',velocity_and_dead_flag='p1',position='p2.xyz',color_and_rotation='p3',phase_input='p4.z',stretch='p5.x',pixel_fade='p5.y',half_size='p5.z',opacity='p5.w'),
       semantics_boundary='Attribute use follows VS registers; CPU emitter producer/meaning is not recovered.',production_admitted=False))
 text(out/'README.md',f'''# 战锤原材质80C3420B转换stage

源245048，确认链：2747500761 → entity80C2FAAB → owner356 → seq80C33606/work4@7480 → particle80C34244 → program80C34240/material80C3420B → VS80C38B4D/PS80C3C0F8。

保留双原贴图UV扰动、gamma2.2、fade阈值、cutout、原o0.alpha=0与ONE/INV_SRC_ALPHA加色混合；VS原速度定向四边形、拉伸、视距/phase/可见性、隐藏规则及全部varying均转换。全GLSL330 stage pair可编译，数学简化版与原HLSL寄存器直译版并存。

两张资源本来已有同版本同hash/contentSHA完整native2 mip：80D8A448共9级，80A683A8共8级。17PNG原字节复制，mip0与本批源像素互证，未生成mip。上一批SaveToWICFile报错是较长新路径的导出失败，不代表原资源缺mip；本stage使用已有确切引用的共享texture缓存，无需重新提取。原compressed fullraw未保存，fullraw SHA依赖冻结提取记录，PNG SHA可当次复核。

未知sourceFrame、Generic26/2、Particle27/71/77、GPU属性生产者、scene color/exposure全部外参。原CPU program表达式不是GPU TEXCOORD流，不能硬接。直compute/material槽8/12/20仅保存哈希未扩提。

production_admitted=false；未接MC、未运行游戏或Gradle；材质GPU运算通过也不是原发射器、原live dispatch、命中分支或完整技能验收。预览图只显示外参数值fixture上的材质，并非完整战锤效果。

复跑：从仓库根运行Python -X utf8 -B tools/destiny_skill_assets/latest/export_solar_hammer_material_port.py --out <全新目录> --gpu。不覆盖既有stage。
''')
 shutil.copyfile(__file__,out/_project_path(Path(__file__)).name)
 if a.gpu:
  try:gpu_verify(out,pixel,literal,geometry,geo_literal,textures,pair,material)
  except Exception as e:
   write(out/'gpu_failure_receipt.json',dict(status='failed',error=str(e),traceback=traceback.format_exc(),production_admitted=False));raise
 write(out/'export_receipt.json',dict(schema=1,status='passed',material_hash=MATERIAL,original_mips=17,generated_mips=0,gpu_check=a.gpu,
     material_profile=ref(out/'material.json'),production_admitted=False,production_modified=False,mc_validation=False,tool=ref(__file__)))
 files=[]
 for base,dirs,names in os.walk(winpath(out)):
  for name in names:
   p=str(_project_path(Path(base))/name);p=_project_path(Path(p[4:] if p.startswith('\\\\?\\') else p))
   r=ref(p);r['relative_path']=p.relative_to(out).as_posix();files.append(r)
 write(out/'stage_manifest.json',dict(schema=1,files=sorted(files,key=lambda f:f['relative_path']),file_count=len(files),
     production_admitted=False,converted=True,integrated=False,in_game_verified=False))
 print(json.dumps(dict(status='passed',out=str(out),original_mips=17,gpu=a.gpu,production_admitted=False)))


if __name__=='__main__':main()
