"""Unmodified source lit PS DXBC versus the actual complete production GLSL.

The source VS signature is supplied by a synthetic interpolant fixture. Scene
textures implement explicit neutral inputs, rather than deleting PS lighting.
This does not establish native scene/emitter providers or native VS geometry.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import ctypes
import struct
import sys
import os
import shutil
import subprocess
from pathlib import Path
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/native-screen-python'))]
from check_native_dye import compile_vs
from check_projectile_kinetic_gpu import native_image
from check_ntte_plate_native import NativePlateOracle
from source_projectile_lit import PAIR,UNIFORM_REGISTERS,emitter_colour,machine,Float32Machine
from particle_curves import decode
from source_motion import read,write,sha
import moderngl


def production_uniforms(layer,program,out):
    """Compile the actual production Java class, then compare its live values."""
    out=_project_path(Path(out));source=out/'source';source.mkdir(parents=True,exist_ok=True)
    original=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeParticleUniforms.java')
    shutil.copy2(original,source/'NativeParticleUniforms.java')
    probe='''package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.*;import java.nio.file.*;
public class LitUniformProbe {public static void main(String[] args)throws Exception{
JsonArray input=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonArray(),output=new JsonArray();
for(var row:input){var sample=row.getAsJsonObject();JsonArray values=new JsonArray();
for(var expression:sample.getAsJsonArray("expressions")){var e=expression.getAsJsonObject();NativeParticleUniforms.validate(e);float[] v=NativeParticleUniforms.evaluate(e,sample.get("clock").getAsFloat());values.add(new Gson().toJsonTree(v));}
output.add(values);}Files.writeString(Path.of(args[1]),new Gson().toJson(output));}}
'''
    (source/'LitUniformProbe.java').write_text(probe,encoding='utf8')
    rows=[];expected=[];keys=[]
    for track in layer['variants']:
        for seconds in (0,7.25,28799.5):
            vm=machine(program,track['seed'],1,seconds);vm.banks[5,4]=np.array([0,1,0,0],np.float32)
            for stage in (7,0,1):vm.stage(stage)
            rows.append(dict(clock=seconds,expressions=track['uniform_expressions']))
            expected.append([vm.banks[5,i].tolist() for i in UNIFORM_REGISTERS]);keys.append((track['seed'],seconds))
    write(out/'input.json',rows)
    gson=next(_project_path(Path('C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson')).rglob('gson-*.jar'))
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    classes=out/'classes';classes.mkdir(exist_ok=True)
    compiled=subprocess.run([str(java/'javac.exe'),'-cp',str(gson),'-d',str(classes),str(source/'NativeParticleUniforms.java'),str(source/'LitUniformProbe.java')],capture_output=True,text=True)
    if compiled.returncode:raise RuntimeError(compiled.stderr)
    ran=subprocess.run([str(java/'java.exe'),'-Djava.io.tmpdir=E:/tmp','-cp',str(classes)+os.pathsep+str(gson),'com.atlanticpho.destiny2mod.client.render.LitUniformProbe',str(out/'input.json'),str(out/'actual.json')],capture_output=True,text=True)
    if ran.returncode:raise RuntimeError(ran.stderr)
    actual=np.asarray(read(out/'actual.json'),np.float32);expected=np.asarray(expected,np.float32)
    np.testing.assert_array_equal(actual.view(np.uint32),expected.view(np.uint32))
    result=dict(status='passed',cases=len(rows)*3,maximum_error=float(abs(actual-expected).max()),comparison='all four float32 bit patterns equal',
        actual_production_java_sha256=sha(original.read_bytes()),scope='Actual production NativeParticleUniforms compiled verbatim; live transforms versus float32 decoded source VM at 8 seeds and 3 clocks')
    write(out/'report.json',result)
    return {key:value.tolist() for key,value in zip(keys,actual)},result


def native_curves(layer,program,out):
    """Execute original curve arithmetic with actual source constants/inputs.

    The fixed SHA SK2999 float4 arithmetic VM shares these curve operations.
    This is deliberately not claimed as latest particle dispatch execution.
    """
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    sys.path.insert(0,str(_project_path(ROOT/'build/mobility-python')))
    from check_hud_graphics_native import NativeVm,IMAGE_SHA
    native=NativeVm('E:/A1/fallen/blockbench_native_animation/research/old_executable_synthetic_image.bin')
    checks=[]
    class Checked(Float32Machine):
        def evaluate(self,n):
            op=n['op']
            if op not in ('spline4','cubic','lerp_const'):
                return super().evaluate(n)
            if op=='cubic':
                x,c=[self.evaluate(a) for a in n['args']]
                constants=[c.tolist()];code=[0x4a,0,0x42,0,0x0f,0x4c,0]
                instructions=[dict(offset=i,opcode=code[i]) for i in (0,2,4,5)]
                closed=dict(op=op,args=[dict(op='constant',value=x.tolist()),dict(op='constant',value=c.tolist())])
            else:
                x=self.evaluate(n['arg']);constants=n['constants'];opcode=0x45 if op=='spline4' else 0x43
                code=[0x4a,0,opcode,0,0x4c,0];instructions=[dict(offset=i,opcode=code[i]) for i in (0,2,4)]
                closed=dict(n,arg=dict(op='constant',value=x.tolist()))
            row=dict(bytecode=code,instructions=instructions,constants=constants,inputs=[dict(hash='value')])
            expected=np.asarray(native.run(row,{'value':x.tolist()}),np.float32)
            actual=super().evaluate(closed)
            np.testing.assert_array_equal(actual.view(np.uint32),expected.view(np.uint32),err_msg=op)
            checks.append(dict(operation=op,input=x.tolist(),expected=expected.tolist()))
            return actual
    for track in layer['variants']:
        for z in (0,.5,1):
            original=machine(program,track['seed'],1,7.25)
            vm=Checked.__new__(Checked);vm.__dict__.update(original.__dict__)
            vm.banks[5,4]=np.array([0,1,z,0],np.float32)
            for stage in (7,0,1,6,2,3):vm.stage(stage)
            for age in np.linspace(0,.999,64):
                b,i=program['descriptors'][0];vm.banks[b,i//4][i%4]=age;vm.stage(4)
    result=dict(status='passed',cases=len(checks),maximum_error=0,comparison='all four float32 bit patterns equal',
        original_native_vm_sha256=IMAGE_SHA,native_vm_build='SK2999',latest_native_dispatch_executed=False,
        source_program_sha256=program['source_sha256'],operations=sorted({c['operation'] for c in checks}),checks=checks,
        scope='Source lit curve arithmetic and original coefficient/input values via fixed SHA original float4 VM; 8 seeds x 3 Generic4.z fixtures x 64 ages. External provider and latest particle dispatch are not asserted.')
    write(_project_path(Path(out)),result);return result


def run(folder,profile,out,hardware_srgb=False,staged=False):
    folder=_project_path(Path(folder));layer=read(profile)
    assert layer['mode']==10 and layer['source_angular_fade'] is False
    mat=next(m for m in read(folder/'materials/materials.json') if m['material']==layer['material'])
    ps=(folder/'materials'/f"{layer['material']}_Pixel.bin").read_bytes()
    assert (sha(ps),sha((folder/'materials'/f"{layer['material']}_Vertex.bin").read_bytes()))==PAIR
    program=decode((folder/'raw'/f"{layer['program']}.bin").read_bytes())
    assert program['source_sha256']==layer['program_sha256']
    uniforms_by_key,java_report=production_uniforms(layer,program,_project_path(Path(out)).parent/'java-uniforms')
    vs=compile_vs('''cbuffer cb4:register(b4){float4 C[8];};
struct O{float4 a:TEXCOORD0;float4 b:TEXCOORD1;float4 c:TEXCOORD2;float4 d:TEXCOORD3;float4 e:TEXCOORD4;float3 f:TEXCOORD5;float4 p:SV_POSITION;};
O main(float4 attr:TEXCOORD0,uint id:SV_VertexID){O o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.a=C[0];o.b=C[1];o.c=C[2];o.d=C[3];o.e=C[4];o.f=C[5].xyz;o.a.xy+=p*C[6].xy*float2(.0599999987,1);o.e.x+=p.x*C[6].x;return o;}''')
    fragment=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_projectile_effect.fsh')
    fragment_source=fragment.read_text().replace('#version 150','#version 330',1)
    if staged:
        # Development-only staging. Final acceptance must omit this switch.
        at=fragment_source.index('void main()')
        fragment_source=fragment_source[:at]+(_project_path(ROOT/'tools/weapon_pipeline/glsl/source_projectile_lit.glsl')).read_text()+'\n'+fragment_source[at:]
        fragment_source=fragment_source.replace('void main(){','void main(){\nif(Mode>9.5){fragColor=sourceProjectileLit(texCoord,visibility);return;}',1)
    assert 'if(Mode>9.5){fragColor=sourceProjectileLit(texCoord,visibility);return;}' in fragment_source
    ctx=moderngl.create_standalone_context(require=330)
    gl=ctx.program(vertex_shader='''#version 330
in vec2 p;uniform vec2 UV,Gradient;uniform float Visible;out vec2 texCoord;out float visibility;out vec3 sourceViewVector;
void main(){gl_Position=vec4(p,0,1);texCoord=UV+p*Gradient;visibility=Visible;sourceViewVector=vec3(0,0,1);}''',fragment_shader=fragment_source)
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([[-1,-1],[1,-1],[-1,1],[1,1]],np.float32)),'p')
    target=ctx.texture((4,4),4,dtype='f4');fb=ctx.framebuffer([target]);fb.use()
    def sampler_bytes(index):
        s=next(s for s in mat['stages']['Pixel']['samplers'] if s['index']==index)
        return struct.pack('<4IfII6f',s['filter'],s['address_u'],s['address_v'],s['address_w'],s['mip_bias'],s['max_anisotropy'],1,*s['border_color'],s['min_lod'],s['max_lod'])
    linear=sampler_bytes(0);scene=sampler_bytes(1)
    yy,xx=np.mgrid[:8,:8]
    gradient={i:[np.stack([(xx+yy+1)/17,(yy+1)/9,(xx+1)/9,np.ones((8,8))],2).astype(np.float32)] for i in range(3)}
    original={t['slot']:native_image(t) for t in mat['stages']['Pixel']['textures']}
    srgb={t['slot']:t['srgb'] for t in mat['stages']['Pixel']['textures']}
    if hardware_srgb:
        original={t['slot']:[np.ascontiguousarray(Image.open(x['file']).convert('RGBA'),dtype=np.uint8) for x in t['native_mips']['levels']] for t in mat['stages']['Pixel']['textures']}
    library=ctypes.WinDLL('opengl32.dll');parameter=library.glTexParameterf
    parameter.argtypes=[ctypes.c_uint,ctypes.c_uint,ctypes.c_float]
    library.glBindTexture.argtypes=[ctypes.c_uint,ctypes.c_uint]
    oracle=NativePlateOracle();checks=[];vm_checks=[];nonzero={};clock_pixels={}
    sensitivity=[emitter_colour(program,layer['variants'][0]['seed'],1,layer['source_colour_constants'],z) for z in (0,.5,1)]
    try:
        for texture_set,inputs in [('gradient',gradient),('source_mips_srgb',original)]:
            nonzero[texture_set]=0;clock_pixels[texture_set]=[];textures=[]
            for slot,name in enumerate(('Sampler0','SourceMask','SourceShape')):
                data=inputs[slot];h,w,_=data[0].shape;rgba8=data[0].dtype==np.uint8
                tex=ctx.texture((w,h),4,data[0].tobytes(),dtype='f1' if rgba8 else 'f4',internal_format=(0x8C43 if srgb[slot] else 0x8058) if rgba8 else 0x8814)
                if len(data)>1:
                    tex.build_mipmaps(0,len(data)-1)
                    for i,img in enumerate(data[1:],1):tex.write(img.tobytes(),level=i)
                tex.filter=(moderngl.LINEAR_MIPMAP_LINEAR if len(data)>1 else moderngl.LINEAR,moderngl.LINEAR)
                tex.repeat_x=tex.repeat_y=True;tex.use(slot);parameter(3553,34049,-.5)
                if name in gl:gl[name]=slot
                textures.append(tex)
            for i,tex in enumerate(textures):
                tex.use(i);library.glBindTexture(3553,tex.glo);parameter(3553,34049,-.5)
            def compare(track,frame,seconds,gradient_uv,uv,emitter_z=0):
                s=track['samples'][frame];extra=track['extra_samples'][frame]
                vm=machine(program,track['seed'],1,seconds)
                vm.banks[5,4]=np.array([0,1,emitter_z,0],np.float32)
                for stage in (7,0,1):vm.stage(stage)
                uniforms=uniforms_by_key[track['seed'],seconds]
                expected=[vm.banks[5,i] for i in UNIFORM_REGISTERS]
                np.testing.assert_allclose(uniforms,expected,atol=1e-7,rtol=0)
                blend=float(vm.banks[5,7][0]);colour=emitter_colour(program,track['seed'],1,layer['source_colour_constants'],emitter_z)['linear_colour']
                if emitter_z==0:
                    np.testing.assert_allclose(colour,s[3:6],atol=1e-7,rtol=0)
                    assert abs(blend-track['source_colour_blend'][frame])<1e-7
                for stage in (6,2,3):vm.stage(stage)
                b,i=program['descriptors'][0];vm.banks[b,i//4][i%4]=np.linspace(0,.999,64)[frame];vm.stage(4)
                native_control=vm.banks[1,4];native_masks=vm.banks[1,3]
                np.testing.assert_allclose([native_control[1],native_control[2],native_control[3]],[s[1],s[7],s[6]],atol=1e-7,rtol=0)
                np.testing.assert_allclose(native_masks,extra[5:9],atol=1e-7,rtol=0)
                visible=.7;cb=np.array(mat['stages']['Pixel']['cbuffer'],np.float32)
                cb[9],cb[11],cb[12]=uniforms;cb[16]=vm.banks[5,7]
                # Zero direct light is an explicit neutral scene value. Keep
                # all source material constants, including colour and noise.
                cb[124,:3]=0
                vals=np.zeros((8,4),np.float32)
                vals[0]=[uv[0]*layer['source_uv_scale'],uv[1],visible*float(vm.banks[1,1][3]<=.999),1]
                vals[1,2]=1;vals[2]=[0,0,2,0];vals[3]=native_masks
                vals[4,0]=uv[0];vals[5,:3]=native_control[1:4];vals[6,:2]=gradient_uv
                cb8=np.zeros((8,4),np.float32);cb8[7,:3]=1;cb8[6,3]=1
                cb13=np.zeros((2,4),np.float32);cb13[1,[0,3]]=1
                cb3=np.zeros((16,4),np.float32);cb3[[2,3,4,6],:3]=4;cb3[8,0]=1
                sh=np.zeros((1,1,1,4),np.float32);sh[:,:,:,3]=1
                native=oracle.draw(vs,ps,np.zeros((1,1,4),np.float32),{4:vals},
                    {0:cb,3:cb3,8:cb8,2:np.array([[.000001,0,0,0]],np.float32),12:np.zeros((15,4),np.float32),13:cb13},{},size=(4,4),
                    scene_textures={**{i:({'rgba8_mips':inputs[i],'srgb':srgb[i]} if inputs[i][0].dtype==np.uint8 else {'native_mips':inputs[i]}) for i in range(3)},10:[0,0,0,0],11:[0,0,0,0],13:[0,0,0,0],16:sh,17:sh,18:sh,19:np.ones((1,1,1,4),np.float32),20:[0,0,0,1],21:np.zeros((1,1,1,4),np.float32)},scene_samplers={1:linear,**{i:scene for i in (2,3,4,5)}})[2,2]
                for name,value in dict(Mode=10,SourceUVScale=layer['source_uv_scale'],UV=uv,Gradient=gradient_uv,Visible=visible*s[14],Tint=s[3:6] if emitter_z==0 else colour,Control=s[6:10],UVTransform=uniforms[0],MaskTransform=uniforms[1],NoiseTransform=uniforms[2],ExtraMasks=extra[5:9]).items():
                    if name in gl:gl[name]=value
                fb.clear();vao.render(moderngl.TRIANGLE_STRIP)
                actual=np.frombuffer(target.read(),np.float32).reshape(4,4,4)[2,2]
                nonzero[texture_set]+=int(max(actual[:3])>1e-6)
                if frame==20 and track['seed']==layer['variants'][2]['seed'] and uv==[7.1,.3] and gradient_uv==[3,.12]:
                    clock_pixels[texture_set].append(actual.tolist())
                checks.append(dict(seed=track['seed'],textures=texture_set,frame=frame,seconds=seconds,uv=uv,gradient=gradient_uv,generic4_z=emitter_z,native=native.tolist(),glsl=actual.tolist(),error=float(abs(native-actual).max())))
            for track in layer['variants']:
                for frame in (2,20,47):
                    for seconds in (0,7.25,28799.5):
                        for gradient_uv in ([0,0],[.25,.01],[3,.12],[40,.2]):
                            for uv in ([.5,.4],[2.3,.63],[7.1,.3],[120,.73]):
                                compare(track,frame,seconds,gradient_uv,uv)
                        vm_checks.append(dict(seed=track['seed'],frame=frame,seconds=seconds))
            # Changing the unknown producer input must remain measurable,
            # rather than dropping the original colour curve from the profile.
            for z in (.5,1):compare(layer['variants'][2],20,7.25,[3,.12],[7.1,.3],z)
            for tex in textures:tex.release()
        error=max(c['error'] for c in checks)
        changed={k:len({tuple(p) for p in v})>1 for k,v in clock_pixels.items()}
        passed=error<2e-4 and all(nonzero.values()) and all(changed.values())
        result=dict(status='passed' if passed else 'failed',threshold=.0002,max_error=error,nonzero=nonzero,clock_changes_pixels=changed,
            cases=checks,vm_uniform_checks=len(vm_checks),production_java_uniforms=java_report,emitter_sensitivity=sensitivity,
            hardware_srgb=hardware_srgb,actual_production_fragment=not staged,
            pixel_sha256=sha(ps),vertex_sha256=PAIR[1],source_program_sha256=program['source_sha256'],
            fragment_tested_sha256=sha(fragment_source.encode()),production_fragment_sha256=sha(fragment.read_bytes()),profile_sha256=sha(_project_path(Path(profile)).read_bytes()),
            neutral_scene={'SH':'t16/17/18=(0,0,0,1), normal=(0,0,1), isotropic white response',
                'direct':'cb0[124].rgb=0','exposure':'cb13[1].x=1, cb8[7].rgb=1',
                'fog':'t11/t13=0','atmosphere':'t21=0, t20=(0,0,0,1)',
                'soft_depth':'depth reciprocal=1000000; positive width; unobstructed soft intersection',
                'MC':'hard world depth remains active; scene provider parity not asserted'},
            emitter_input_adapter=layer['emitter_input_adapter'],
            scope='Complete unmodified original PS DXBC versus full production GLSL; 8 seeds x 3 ages x 3 clocks x 4 derivative gradients x 4 UV distances x source/independent textures, plus Generic4.z sensitivity. Closed live-uniform AST versus decoded source VM. Excludes native VS geometry, latest native CPU dispatch, source emitter scheduler/provider and in-game visual acceptance.')
        write(_project_path(Path(out)),result)
        print(result['status'],len(checks),error,nonzero,changed,'actual_production=',not staged)
        if not passed:raise SystemExit(1)
    finally:
        oracle.close();ctx.release()


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--folder',required=True);p.add_argument('--profile',required=True);p.add_argument('--output',required=True)
    p.add_argument('--hardware-srgb',action='store_true');p.add_argument('--staged',action='store_true');p.add_argument('--vm-only',action='store_true')
    a=p.parse_args()
    if a.vm_only:
        layer=read(a.profile);program=decode((_project_path(Path(a.folder))/'raw'/f"{layer['program']}.bin").read_bytes())
        report=native_curves(layer,program,a.output)
        _,java_report=production_uniforms(layer,program,_project_path(Path(a.output)).parent/'java-uniforms')
        print(report['status'],report['cases'],'original curves;',java_report['cases'],'actual Java uniforms')
    else:run(a.folder,a.profile,a.output,a.hardware_srgb,a.staged)
