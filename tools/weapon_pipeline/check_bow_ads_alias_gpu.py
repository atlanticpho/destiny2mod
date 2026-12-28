"""Original owned ADS alias -> native VM -> actual profile TFX -> original PS.

The only recovered semantic is the source identity D9C46BC4 -> 79FD498A.
Other unavailable native inputs keep their explicit existing neutral adapters.
This is not execution of the latest executable or the unimplemented 91B VS.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import ctypes as c
import random
import struct
import sys
from pathlib import Path
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'build/native-screen-python')),str(_project_path(ROOT/'tools/tests')),
             'E:/A1/fallen/blockbench_native_animation/recipe']
import moderngl
from native_glsl import load as glsl
from native_d3d_oracle import U
from check_native_dye import compile_vs
from check_divinity_cube_gpu import CubeOracle
from check_ntte_plate_native import NativePlateOracle
from check_hud_graphics_native import NativeVm,IMAGE_SHA
from source_object_channels import load,lower_render_inputs
from reticle_material import decode,evaluate
from source_motion import read,write,sha


class PlateCubeOracle(CubeOracle):
    def texture(self,value):
        if isinstance(value,dict) and 'rgba8_mips' in value:return NativePlateOracle.texture(self,value)
        return super().texture(value)


def constants(layer,proof,stage,aim,alias):
    source={'79FD498A':[aim]*4,'D9C46BC4':alias,'1:0:float':1.23,
            '1:1:float':1.23,'1:8:float':0.,'global_channel:25':[0.]*4,
            '32CC5402':[23.]*4,'9F7F13A9':[43.]*4,'64590948':[1.]*4}
    # Existing source_material_inputs.compile_outputs adapter, not a newly
    # recovered dimensions producer. Its unused cb34.yzw are also compared.
    if layer.get('faces'):source['texture_dimensions:6']=[1.]*4
    # Neutral adapters stay explicit on both sides; no new getter is invented.
    for leaf in proof.get('adapter',{}).get('neutral_object_inputs',[]):source[leaf['key']]=[0.]*4
    for key,value in proof.get('adapter',{}).get('element_channel',{}).items():source[key]=[value]*4
    for key in ('1C433B39','3592477A','D9ED22AC','50BC8D0A'):source.setdefault(key,[0.]*4)
    expected=np.zeros((len(layer['cbuffer']),4),'f4');expected[:len(stage['cbuffer'])]=stage['cbuffer']
    for key,output in proof['tfx']['outputs'].items():expected[int(key)]=evaluate(output['expression'],source)
    actual=np.array(layer['cbuffer'],'f4')
    at=aim*1000;index=min(999,int(at));weight=at-index
    for key,curve in layer.get('dynamic_constants',{}).items():actual[int(key)]=np.array(curve[index])*(1-weight)+np.array(curve[index+1])*weight
    runtime=dict(source);runtime.pop('D9C46BC4')
    for kind in ('time_constants','object_constants'):
        for key,expression in layer.get(kind,{}).items():actual[int(key)]=evaluate(expression,runtime)
    error=float(abs(actual-expected).max())
    if error>1e-6:raise AssertionError(('Actual profile / original TFX',layer['material'],aim,error))
    return expected,actual,error


def run(root,out,image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    root=_project_path(Path(root));out=_project_path(Path(out));out.parent.mkdir(parents=True,exist_ok=True)
    runtime=read(_project_path(root/'converted/source_lens_runtime.json'))
    installed=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native/weapon_814876685_lens.json')
    profile=read(installed)
    if profile['layers']!=runtime['layers']:raise ValueError('Installed/source profile mismatch')
    graph=next(g for g in load(root) if 'D9C46BC4' in g['channels'])
    expression,identity=lower_render_inputs(graph,'D9C46BC4');channel=graph['channels']['D9C46BC4']
    if channel['bytecode']!='4a004c00' or channel['inputs']!=['79FD498A']:
        raise ValueError('Changed original ADS identity program')
    vm=NativeVm(image);row=dict(bytecode=list(bytes.fromhex(channel['bytecode'])),
        constants=channel['constants'],inputs=[dict(hash=k) for k in channel['inputs']],
        instructions=[dict(offset=0,opcode=0x4a),dict(offset=2,opcode=0x4c)])
    rng=random.Random(20261008);vectors=[[v]*4 for v in (0,.001,.25,.5,.75,.999,1)]
    vectors += [[rng.uniform(-3,3) for _ in range(4)] for _ in range(128)]
    native_error=0
    for value in vectors:
        original=vm.run(row,{'79FD498A':value});lowered=evaluate(expression,{'79FD498A':value})
        native_error=max(native_error,float(abs(np.asarray(original)-lowered).max()))
        if not np.array_equal(np.asarray(original,'f4'),np.asarray(lowered,'f4')):raise AssertionError('Original native identity mismatch')
    materials={m['material']:m for m in read(_project_path(root/'source/lens_effects/materials/materials.json'))}
    assets=read(_project_path(root/'converted/source_lens_assets.json'));shared=_project_path(Path(assets['shared_root']))
    ctx=moderngl.create_standalone_context(require=330);oracle=PlateCubeOracle();cases=[];resources=[];shader_hash={}
    gl=c.WinDLL('opengl32.dll');gl.glTexParameterf.argtypes=[U,U,c.c_float]
    gl.glBindTexture.argtypes=[U,U];gl.glTexSubImage2D.argtypes=[U,c.c_int,c.c_int,c.c_int,c.c_int,c.c_int,U,U,c.c_void_p]
    gl.glEnable.argtypes=[U];gl.glEnable(0x884F)
    vertex='''#version 150
in vec2 position;uniform vec4 UV;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=(position*.5+.5)*UV.xy+UV.zw;viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);vertexTangent=vec4(1,0,0,1);gl_Position=vec4(position,0,1);}'''
    native_vs=compile_vs('''cbuffer cb0:register(b0){float4 uv;};
struct O{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float4 w:TEXCOORD4;float4 c:TEXCOORD8;float4 p:SV_POSITION;};
O main(float4 a:TEXCOORD0,uint id:SV_VertexID){O o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,.1);o.uv=float4((p*.5+.5)*uv.xy+uv.zw,(p*.5+.5)*uv.xy+uv.zw);o.w=float4(0,0,-1,0);o.c=1;return o;}''')
    def texture(ref,unit,srgb=False,bias=0,aniso=1):
        mips=[np.asarray(Image.open(shared/r['asset']).convert('RGBA'),np.uint8) for r in ref.get('mips',[ref])]
        t=ctx.texture((mips[0].shape[1],mips[0].shape[0]),4,mips[0].tobytes(),dtype='f1',internal_format=0x8C43 if srgb else 0x8058)
        t.build_mipmaps(max_level=len(mips)-1)
        for i,m in enumerate(mips):t.write(m.tobytes(),level=i)
        t.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR);t.repeat_x=t.repeat_y=False;t.anisotropy=aniso;t.use(unit)
        gl.glTexParameterf(3553,34049,bias);resources.append(t)
        return dict(rgba8_mips=mips,srgb=srgb)
    try:
        for layer in profile['layers']:
            variant=layer.get('gear_variant')
            if variant not in (53,55):continue
            tag=layer['material'];proof=next(p for p in runtime['proof'] if p['material']==tag)
            if not proof.get('source_render_input_aliases'):raise ValueError('ADS source proof absent')
            path=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core'/('d2_lens_bow_forward.fsh' if variant==53 else 'd2_lens_trinity.fsh'))
            expanded=glsl(path);shader_hash[str(path)]=sha(expanded.encode());program=ctx.program(vertex_shader=vertex,fragment_shader=expanded)
            vao=ctx.simple_vertex_array(program,ctx.buffer(np.asarray([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
            white=ctx.texture((1,1),4,np.ones(4,'f4').tobytes(),dtype='f4');resources.append(white)
            for unit in range(12):
                white.use(unit)
                if f'Sampler{unit}' in program:program[f'Sampler{unit}']=unit
            program['ProgramMode']=7+variant
            axes=np.asarray([[0,1,0,0],[0,0,1,0],[-1,0,0,0],[0,0,0,1]],'f4') if variant==55 else np.eye(4,dtype='f4')
            program['CameraToWorld'].write(axes.T.tobytes())
            native={20:[1]*4,21:np.ones((1,1,1,4),'f4')};cb7=np.zeros((63,4),'f4')
            stage=materials[tag]['stages']['Pixel'];vm_ps=decode(dict(stage,tfx_bytecode=stage['bytecode']))
            desc={b['encoded_target']-32:stage['samplers'][b['expression']['index']] for b in vm_ps['bindings'] if b['kind']=='sampler'}
            samplers={i:struct.pack('<4IfII6f',s['filter'],s['address_u'],s['address_v'],s['address_w'],s['mip_bias'],s['max_anisotropy'],1,0,0,0,0,s['min_lod'],s['max_lod']) for i,s in desc.items()}
            if variant==53:
                native[2]=texture(layer['mask'],0,layer['mask_srgb'],bias=layer['mask_lod'][0],aniso=layer['mask_anisotropy'])
                native[26]=texture(layer['flow_textures'][0],1,layer['flow_srgb'][0])
                program['FlowLod1']=layer['flow_lod'][0]
            else:
                cb7=np.asarray(layer['source_gear_constants'],'f4')
                for i in (1,2,11,15,17):program['Gear'+str(i)]=cb7[i]
                for field,unit,slot in (('mask',0,0),('normal',7,1),('gstack',8,2)):
                    native[slot]=texture(layer[field],unit,field=='mask' and layer['mask_srgb'],bias=layer[field+'_lod'][0],aniso=layer[field+'_anisotropy'])
                native[5]=texture(layer['detail_normal'],9)
                native[7]=native[9]=native[5]
                faces=[]
                for face in layer['faces']:
                    chain=[]
                    for ref in face.get('mips',[face]):
                        a=np.asarray(Image.open(shared/ref['asset']).convert('RGBA'),np.float32)/255
                        if layer['cube_srgb']:a[...,:3]=np.where(a[...,:3]<=.04045,a[...,:3]/12.92,((a[...,:3]+.055)/1.055)**2.4)
                        chain.append(np.ascontiguousarray(a,'f4'))
                    faces.append(chain)
                levels=len(faces[0]);h,w,_=faces[0][0].shape;cube=ctx.texture_cube((w,h),4,dtype='f4');cube.build_mipmaps(max_level=levels-1)
                gl.glBindTexture(0x8513,cube.glo)
                for i,face in enumerate(faces):
                    for j,m in enumerate(face):gl.glTexSubImage2D(0x8515+i,j,0,0,m.shape[1],m.shape[0],0x1908,0x1406,m.ctypes.data)
                cube.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR);cube.use(12);resources.append(cube)
                program['TrinityEnvironment']=12;program['CubeLod']=layer['cube_lod'];native[26]=dict(cube_mips=faces)
            pixel=(_project_path(root/f'source/lens_effects/materials/{tag}_Pixel.bin')).read_bytes()
            for aim in (0,.001,.25,.5,.75,.999,1):
                original_alias=vm.run(row,{'79FD498A':[aim]*4})
                expected_cb,actual_cb,cb_error=constants(layer,proof,stage,aim,original_alias)
                for size,uv in ((32,(1,1,0,0)),(64,(.37,.71,.1,.2)),(16,(1.2,1.4,-.1,-.2))):
                    target=ctx.simple_framebuffer((size,size),components=4,dtype='f4');target.use();program['UV']=uv
                    for i,value in enumerate(actual_cb):
                        if f'Cb{i}' in program:program[f'Cb{i}']=value
                    cb12=np.zeros((15,4),'f4');cb12[14,:3]=[0,0,0]
                    expected=oracle.draw(native_vs,pixel,np.zeros((1,1,4),'f4'),{0:np.asarray([uv],'f4')},
                        {0:expected_cb[:len(stage['cbuffer'])],7:cb7,8:np.ones((8,4),'f4'),12:cb12,13:np.ones((2,4),'f4')},{},size=(size,size),scene_textures=native,scene_samplers=samplers)
                    target.clear();vao.render(moderngl.TRIANGLE_STRIP);actual=np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(size,size,4)
                    if not np.isfinite(actual).all():raise AssertionError('Nonfinite GPU output')
                    error=float((abs(actual-expected)/(1+abs(expected))).max())
                    cases.append(dict(material=tag,variant=variant,aim=aim,size=size,uv=uv,constant_max_error=cb_error,normalized_max_error=error,
                        source_ps_sha256=sha(pixel),native_visible_pixels=int(np.any(expected[...,:3]>1e-6,axis=-1).sum())))
                    target.release()
    finally:oracle.close();ctx.release()
    maximum=max(v['normalized_max_error'] for v in cases)
    result=dict(status='passed' if maximum<.005 else 'failed',source_identity=identity,native_vm_build='SK2999',
        native_vm_image_sha256=IMAGE_SHA,latest_native_execution_verified=False,native_vm_cases=len(vectors),native_vm_max_float_error=native_error,
        original_identity_float32_exact=True,profile_sha256=sha(installed.read_bytes()),cases=cases,maximum_normalized_error=maximum,
        maximum_constant_error=max(v['constant_max_error'] for v in cases),engineering_tolerance=.005,
        production_shader_sha256=shader_hash,other_unknown_producers_recovered=False,source_vs_execution_verified=False,scope=__doc__)
    write(out,result);print(result['status'],len(cases),maximum)
    if maximum>=.005:raise AssertionError('Source ADS alias GPU comparison failed')
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--out',required=True)
    p.add_argument('--image',default='E:/A1/fallen/blockbench_native_animation/research/old_executable_synthetic_image.bin')
    a=p.parse_args();run(a.root,a.out,a.image)
