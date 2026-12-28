"""Original TFX -> production Java -> production GLSL -> unchanged source DXBC.

The source scene/PBR channels retain their exported snapshot in this test. MRT
emission is supplied by the actual material expression, never a chosen tint.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json, struct, subprocess, sys
import numpy as np
from source_motion import read, write, sha
from source_gear_shell import PROGRAMS, material, view_fields, view_color
from source_shell_emission import compile_emission
from reticle_material import evaluate
from source_gear_forward import srgb
from source_dye_pixels import gbuffer
from check_native_dye import compile_vs

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(ROOT/'tools/tests')))
sys.path.insert(0, str(_project_path(ROOT/'build/native-screen-python')))
from native_d3d_oracle import Oracle
import moderngl


def run(root, out):
    root=_project_path(Path(root));out=_project_path(Path(out));out.mkdir(parents=True,exist_ok=True)
    source=_project_path(root/'source');dyes=sorted(read(source/'dyes.json'),key=lambda r:r['channel'])
    cb7=np.zeros((63,4),'f4')
    names=['AlbedoTint','EmissiveTintColorAndIntensityBias','MaterialParams','MaterialAdvancedParams','RoughnessRemap','WornAlbedoTint','WearRemap','WornRoughnessRemap','WornMaterialParameters']
    for i,row in enumerate(dyes):
        for j,name in enumerate(['DetailDiffuseTransform','DetailNormalTransform','SpecAaTransform']):cb7[i*3+j]=row['fields'][name]
        for j,pre in enumerate(['Primary','Secondary']):
            for k,name in enumerate(names):cb7[9+(i*2+j)*9+k]=row['fields'][pre+name]
    selected=[];cases=[]
    for m in read(source/'materials/materials.json'):
        path=source/'materials'/(m['material']+'_Pixel.bin');digest=sha(path.read_bytes())
        if digest not in PROGRAMS:continue
        recipe=PROGRAMS[digest];binding,gap=compile_emission(root,m['stages']['Pixel'],recipe)
        if not binding:continue
        selected.append((m,path,recipe,binding))
        for rounds in (0,1,8):
            for seconds in (0.,.125,.25,.5,.75,1.125):
                cases.append(dict(expression=binding['expression'],rounds=rounds,seconds=seconds))
    if not selected:raise ValueError('No source shell-emission program with proven runtime inputs')
    write(out/'tfx-cases.json',cases)
    harness=out/'ShellTimeCheck.java'
    harness.write_text('''import com.google.gson.*;
import com.atlanticpho.destiny2mod.client.render.NativeMaterialTime;
import java.nio.file.*;import java.util.*;
public class ShellTimeCheck {
 static class Input {NativeMaterialTime.Expression expression;double seconds;int rounds;}
 public static void main(String[] args)throws Exception {
  Gson g=new Gson();Input[] rows=g.fromJson(Files.readString(Path.of(args[0])),Input[].class);
  float[][] result=new float[rows.length][];
  for(int i=0;i<rows.length;i++){var r=rows[i];r.expression.validate(0,Set.of("32CC5402"));float v=r.rounds;
   result[i]=r.expression.evaluate(r.seconds,0,Map.of("32CC5402",new float[]{v,v,v,v}));}
  Files.writeString(Path.of(args[1]),g.toJson(result));
 }
}''',encoding='utf-8')
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    cp=(_project_path(ROOT/'build/animation-system-checks/classpath.txt')).read_text().strip()
    classes=out/'java';classes.mkdir(exist_ok=True)
    subprocess.run([str(java/'javac.exe'),'-encoding','UTF-8','-proc:none','-cp',cp,'-d',str(classes),
                    str(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeMaterialTime.java')),str(harness)],check=True)
    subprocess.run([str(java/'java.exe'),'-cp',str(classes)+';'+cp,'ShellTimeCheck',str(out/'tfx-cases.json'),str(out/'java-colors.json')],check=True)
    colors=read(out/'java-colors.json')
    tfx_error=max(float(np.max(abs(np.asarray(got)-evaluate(c['expression'],{'32CC5402':[c['rounds']]*4,'1:0:float':c['seconds'],'1:1:float':c['seconds']})))) for c,got in zip(cases,colors))
    include=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/include')
    ctx=moderngl.create_standalone_context(require=330)
    vs='#version 150\nin vec2 p;void main(){gl_Position=vec4(p,0,1);}'
    fs='''#version 150
uniform sampler2D Sampler10,Sampler11;uniform vec3 Base,N,V;uniform float AO,Code;
vec3 linearColor(vec3 c){return mix(c/12.92,pow((c+.055)/1.055,vec3(2.4)),step(vec3(.04045),c));}
'''+(include/'destiny2_native_gbuffer.glsl').read_text()+(include/'destiny2_native_view_color.glsl').read_text()+(include/'destiny2_native_shell_emission.glsl').read_text()+'''
out vec4 result;void main(){vec3 base=Base;float code=Code;nativeGearShellEmission(base,code,AO,vec2(.5));base=nativeGearViewColor(base,N,V,vec2(.5));result=vec4(base,code);}
'''
    program=ctx.program(vertex_shader=vs,fragment_shader=fs)
    vbo=ctx.buffer(np.asarray([[-1,-1],[1,-1],[-1,1],[1,1]],'f4').tobytes())
    vao=ctx.vertex_array(program,[(vbo,'2f','p')]);fbo=ctx.simple_framebuffer((4,4),components=4,dtype='f4');fbo.use()
    mask=ctx.texture((1,1),4,dtype='f4');raw=ctx.texture((1,1),4,dtype='f4');mask.use(1);raw.use(10)
    program['Sampler1'].value=1;program['Sampler10'].value=10
    native_vs=compile_vs('''cbuffer Inputs:register(b2){float4 Slot;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 w:TEXCOORD4;float4 p:SV_POSITION;};
Out main(float4 a:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);
o.p=float4(p,0,1);o.n=float4(0,0,1,0);o.t=float4(1,0,0,0);o.b=float4(0,1,0,Slot.x);
o.uv=float4(.5,.5,.5,.5);o.w=0;return o;}''')
    sampler=struct.pack('<4IfII6f',21,1,1,1,0,1,1,0,0,0,0,0,0)
    oracle=Oracle();rows=[];ci=0
    try:
        for m,path,recipe,binding in selected:
            for rounds in (0,1,8):
                for seconds in (0.,.125,.25,.5,.75,1.125):
                    emission=np.asarray(colors[ci],'f4');ci+=1
                    for slot in (0,5):
                        for alpha in (.026,.157,.45):
                            for blue in (.08,.2,.8):
                                cb=np.asarray(m['stages']['Pixel']['cbuffer'],'f4').copy();cb[recipe['emission_index']]=emission
                                albedo=np.asarray([.11,.32,.71,1.]);gs=np.asarray([.7,.4,blue,alpha]);normal=np.asarray([.55,.46,1.,1.])
                                detail=np.asarray([.09,.4,.77,.6]);dn=np.asarray([.63,.41,.7,1.]);extra=np.asarray([.31,.77,.9,1.])
                                textures={0:albedo,1:normal,2:gs,10:extra,**{i:detail if i%2==0 else dn for i in range(4,10)}}
                                cb12=np.zeros((8,4),'f4');v=np.asarray([.35,.1,1.]);v/=np.linalg.norm(v);cb12[7,:3]=v
                                original=oracle.draw(native_vs,path.read_bytes(),np.zeros((1,1,4),'f4'),{2:np.asarray([[slot,0,0,0]],'f4')},
                                    {0:cb,7:cb7,12:cb12},{},size=(4,4),scene_textures=textures,scene_samplers={i:sampler for i in range(1,6)},render_targets=4)[:3,2,2]
                                data=material(albedo,gs,normal,detail,dn,extra,dyes[slot//2]['fields'],'Primary' if slot%2==0 else 'Secondary',cb,recipe)
                                scale=max(1.,float(np.max(data['raw_color'])))
                                weight16=int(np.floor(np.clip((blue-.156862751)*1.18604648,0,1)*65535+.5))
                                coverage=[1/255 if 'view_color_index'in recipe else 0,1/255,(weight16>>8)/255,1]
                                mask.write(np.asarray(coverage,'f4').tobytes())
                                raw.write(np.asarray([*srgb(data['raw_color']/scale),(weight16&255)/255],'f4').tobytes())
                                fields=np.zeros((48,4),'f4')
                                if 'view_color_index'in recipe:fields[:6]=view_fields(cb)
                                program['ViewColor'].write(fields.tobytes());program['ViewColorCount'].value=int('view_color_index'in recipe)
                                e=np.zeros((8,4),'f4');e[0]=[*emission[:3],scale];program['ShellEmission'].write(e.tobytes())
                                program['Base'].value=(.21,.31,.41);program['Code'].value=.42;program['AO'].value=gs[0]
                                program['N'].value=tuple(data['normal_xyz']);program['V'].value=tuple(v)
                                for state in ('live','disabled','uncovered','out_of_range'):
                                    program['ShellEmissionCount'].value=0 if state=='disabled' else 1
                                    current=coverage.copy()
                                    if state=='uncovered':current[3]=0
                                    if state=='out_of_range':current[1]=2/255
                                    mask.write(np.asarray(current,'f4').tobytes())
                                    vao.render(moderngl.TRIANGLE_STRIP,vertices=4)
                                    got=np.frombuffer(fbo.read(components=4,dtype='f4'),'f4').reshape(4,4,4)[2,2]
                                    if state=='live':base,code,_=gbuffer(data['raw_color'],emission[:3]*(weight16/65535),gs[0])
                                    else:base=np.asarray([.21,.31,.41]);code=.42
                                    if 'view_color_index'in recipe and current[3]>.5:base=view_color(base,np.asarray(np.dot(data['normal_xyz'],v)**2),view_fields(cb))
                                    expected=np.asarray([*base,float(code)])
                                    source_error=float(np.max(abs(got-np.asarray([*original[0,:3],original[2,1]])))) if state=='live' else None
                                    rows.append(dict(material=m['material'],rounds=rounds,seconds=seconds,slot=slot,alpha=alpha,blue=blue,state=state,
                                                     gpu_error=float(np.max(abs(got-expected))),source_mrt_error=source_error))
    finally:oracle.close();ctx.release()
    maximum=max(r['gpu_error'] for r in rows);source_max=max(r['source_mrt_error'] or 0 for r in rows)
    report=dict(status='passed' if maximum<4e-6 and source_max<.0008 and tfx_error<2e-5 else 'failed',cases=len(rows),java_tfx_cases=len(cases),
                max_gpu_formula_error=maximum,max_source_mrt_error=source_max,max_java_tfx_error=tfx_error,
                programs=[dict(material=m['material'],pixel_sha256=sha(p.read_bytes()),**binding) for m,p,recipe,binding in selected],
                shader_sha256={p.name:sha(p.read_bytes()) for p in [include/'destiny2_native_gbuffer.glsl',include/'destiny2_native_view_color.glsl',include/'destiny2_native_shell_emission.glsl']},
                scope='Original ammo/time TFX, actual Java evaluator, original DXBC o0 RGB/o2.y, production GLSL MRT emission plus BB view producer. 16-bit emission weight quantization included; raw colour supplied as float, deployed sRGB8 atlas quantization separate. Unrelated PBR and scene/global inputs retain source snapshot.',details=rows)
    write(out/'gpu-mrt-check.json',report)
    print({k:v for k,v in report.items() if k not in ('details','programs','shader_sha256')})
    if report['status']!='passed':raise AssertionError('Original runtime shell emission differs')


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser();p.add_argument('root');p.add_argument('--out',required=True);a=p.parse_args();run(a.root,a.out)
