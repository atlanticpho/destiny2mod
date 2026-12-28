"""Current native getters/object VM -> owned original TFX -> original PS/GLSL.

Unknown native sources remain the same declared neutral values on both sides.
This verifies newly admitted curves, not complete original gameplay input parity.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import struct
import sys
from pathlib import Path
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'build/native-screen-python')),str(_project_path(ROOT/'tools/tests'))]
import moderngl
from check_native_dye import compile_vs
from check_ntte_plate_native import NativePlateOracle
from check_bow_arrow_lifecycle_gpu import f32 as evaluate
from audit_bow_current_native_inputs import GetterOracle
from check_bow_current_object_vm import ObjectOracle
from divinity_current_native_index import CurrentNativeIndex
from source_object_channels import load as source_graphs
from source_motion import read,write,sha


def run(roots,out):
    native_index=CurrentNativeIndex();getter=GetterOracle(native_index);objects=ObjectOracle(native_index)
    ctx=moderngl.create_standalone_context(require=330)
    vertex='''#version 150
in vec2 position;uniform vec4 UV;uniform vec4 Color;
out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=(position*.5+.5)*UV.xy+UV.zw;viewPosition=vec3(0,0,-1);
viewNormal=vec3(0,0,1);vertexTangent=Color*2.0-1.0;gl_Position=vec4(position,0,1);}'''
    shaders={47:_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_radial_cube.fsh'),
             48:_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_bow_forward.fsh')}
    programs={k:ctx.program(vertex_shader=vertex,fragment_shader=__import__('native_glsl').load(v)) for k,v in shaders.items()}
    buffer=ctx.buffer(np.asarray([-1,-1,1,-1,-1,1,1,1],'f4').tobytes())
    vaos={k:ctx.simple_vertex_array(p,buffer,'position') for k,p in programs.items()}
    native_vs={}
    for variant in programs:
        native_vs[variant]=compile_vs('''cbuffer cb0:register(b0){float4 uv;float4 color;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 world:TEXCOORD4;'''+('float4 c:TEXCOORD8;'if variant==47 else '')+'''float4 p:SV_POSITION;};
Out main(float4 attr:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);
o.p=float4(p.x,-p.y,0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);
o.uv=float4((p*.5+.5)*uv.xy+uv.zw,0,0);o.world=float3(0,0,-1);'''+('o.c=color;'if variant==47 else '')+'return o;}')
    oracle=NativePlateOracle();cases=[];resources=[];interpolation_fixtures={}
    try:
        for root in map(Path,roots):
            runtime=read(_project_path(root/'converted/source_lens_runtime.json'));shared=_project_path(Path(read(root/'converted/source_lens_assets.json')['shared_root']))
            materials={m['material']:m for m in read(_project_path(root/'source/lens_effects/materials/materials.json'))}
            graphs=source_graphs(root);by_material={p['material']:p for p in runtime['proof']}
            for layer in runtime['layers']:
                variant=layer.get('gear_variant')
                if variant not in programs:continue
                tag=layer['material'];proof=by_material[tag]
                if not proof.get('runtime_charge_adapter'):continue
                gl=programs[variant];gl['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes());gl['ProgramMode']=7+variant
                fallback=ctx.texture((1,1),4,np.ones(4,'f4').tobytes(),dtype='f4');resources.append(fallback)
                for unit in range(12):
                    fallback.use(unit)
                    if f'Sampler{unit}' in gl:gl[f'Sampler{unit}']=unit
                gl['Srgb']=(int(layer['mask_srgb']),0);gl['FlowWrap1']=tuple(map(int,layer['pattern_wrap']));gl['MaskLod']=layer['mask_lod']
                native={15:[1]*4,20:[1]*4,21:np.ones((1,1,1,4),'f4')};samplers={}
                for field,unit,slot in ([('mask',0,4)] if variant==47 else [('mask',0,4),('gstack',8,5)]):
                    ref=layer[field];srgb=layer[field+'_srgb'];mips=[np.asarray(Image.open(shared/r['asset']).convert('RGBA'),np.uint8) for r in ref['mips']]
                    # 47 nativeTexel explicitly decodes raw source bytes;
                    # 48 sourceLinearMip reads the real hardware sRGB view.
                    texture=ctx.texture((mips[0].shape[1],mips[0].shape[0]),4,mips[0].tobytes(),dtype='f1',internal_format=0x8C43 if variant==48 and srgb else 0x8058)
                    texture.build_mipmaps(max_level=len(mips)-1)
                    for level,mip in enumerate(mips):texture.write(mip.tobytes(),level=level)
                    texture.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR);texture.repeat_x=layer['pattern_wrap'][0];texture.repeat_y=layer['pattern_wrap'][1];texture.use(unit);resources.append(texture)
                    native[slot]=dict(rgba8_mips=mips,srgb=srgb)
                    descriptor=(proof['source_mask_sampler'] if variant==47 else proof['samplers'][field])['descriptor']
                    samplers[3]=struct.pack('<4IfII6f',descriptor['filter'],descriptor['address_u'],descriptor['address_v'],descriptor['address_w'],descriptor['mip_bias'],1,1,0,0,0,0,descriptor['min_lod'],descriptor['max_lod'])
                if variant==48:gl['AuxLod']=layer['gstack_lod']
                stage=materials[tag]['stages']['Pixel'];pixel=(_project_path(root/'source/lens_effects/materials'/f'{tag}_Pixel.bin')).read_bytes()
                for state,elapsed in [(0,0),(3,.001),(3,.25),(3,.65),(3,.999),(3,1),(4,1.001),(4,4.5),(4,7.999),(6,8.001),(8,.2),(8,0)]:
                    charge=min(1,elapsed)
                    for size,uv in [(32,(1,1,0,0)),(64,(.37,.71,.1,.2)),(16,(1.2,1.4,-.1,-.2))]:
                        for color in ([(1,0,0,1),(0,1,0,1),(.2,.3,.4,1)] if variant==47 else [(1,0,0,1)]):
                            inputs={'79FD498A':[1]*4,'32CC5402':[1]*4,'9F7F13A9':[1]*4,'64590948':[1]*4,'7AA347DD':[charge]*4,'1:0:float':1.23,'1:1:float':1.23,'1:8:float':0.,'global_channel:25':[0]*4}
                            for leaf in proof.get('adapter',{}).get('neutral_object_inputs',[]):inputs[leaf['key']]=[0]*4
                            for key,value in proof.get('adapter',{}).get('element_channel',{}).items():inputs[key]=[value]*4
                            for key,selector,rva in [('7AA347DD',5,0xbd13c0),('8C2B3422',7,0xbd0df0),('F7B1BF03',8,0xbd0290),('E0DE5647',9,0xbd0fb0)]:
                                inputs[key]=getter.call(rva,state,elapsed,[1,7,0])[0]
                            def native_channel(key):
                                if key in inputs:return inputs[key]
                                owners=[g for g in graphs if key in g['channels']]
                                if len(owners)!=1:raise ValueError('Missing current source channel '+key)
                                row=owners[0]['channels'][key]
                                if row['status']!='decoded':raise ValueError('No current VM expression '+key)
                                if row.get('interpolation'):
                                    spec=row['interpolation'].get('spec',{})
                                    if spec.get('mode')!=2 or spec.get('rates')!=[6.,6.]:raise ValueError('Unexpected stateful curve '+key)
                                    # A controlled fixed-point sample of the native
                                    # expression target. This does not execute or
                                    # prove the original interpolation scheduler.
                                    interpolation_fixtures[str(root)+':'+key]=row['interpolation']
                                inputs[key]=objects.program(bytes.fromhex(row['bytecode']),row['constants'],[native_channel(k)for k in row['inputs']]).tolist()
                                return inputs[key]
                            for node in proof['tfx']['inputs']:
                                if node['kind']=='object_channel':native_channel(node['key'])
                            expected_cb=np.asarray(stage['cbuffer'],'f4').copy()
                            for key,value in proof['tfx']['outputs'].items():expected_cb[int(key)]=evaluate(value['expression'],inputs)
                            actual_cb=np.asarray(layer['cbuffer'],'f4').copy()
                            for key,curve in layer.get('dynamic_constants',{}).items():actual_cb[int(key)]=curve[1000]
                            for kind in ('time_constants','object_constants'):
                                for key,expr in layer.get(kind,{}).items():actual_cb[int(key)]=evaluate(expr,inputs)
                            cb_error=float(np.max(abs(actual_cb[:len(expected_cb)]-expected_cb)))
                            if cb_error>1e-6:raise AssertionError(('Source/runtime constant mismatch',tag,charge,cb_error))
                            target=ctx.simple_framebuffer((size,size),components=4,dtype='f4');target.use();gl['UV']=uv
                            if 'Color'in gl:gl['Color']=color
                            for index,value in enumerate(actual_cb):
                                if f'Cb{index}'in gl:gl[f'Cb{index}']=value
                            expected=oracle.draw(native_vs[variant],pixel,np.zeros((1,1,4),'f4'),{0:np.asarray([uv,color],'f4')},
                                {0:expected_cb,12:np.zeros((15,4),'f4'),13:np.ones((2,4),'f4')},{},size=(size,size),scene_textures=native,scene_samplers=samplers)
                            target.clear();vaos[variant].render(mode=moderngl.TRIANGLE_STRIP)
                            actual=np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(size,size,4)
                            if not np.isfinite(actual).all():raise AssertionError('Nonfinite GPU response')
                            error=float(np.max(abs(actual-expected)/(1+abs(expected))))
                            cases.append(dict(root=str(root),material=tag,bones=layer['bones'],variant=variant,state=state,elapsed=elapsed,charge=charge,size=size,uv=uv,color=color,constant_max_error=cb_error,normalized_max_error=error,native_visible_pixels=int(np.any(expected[...,:3]>1e-6,axis=-1).sum()),source_ps_sha256=sha(pixel)))
                            target.release()
    finally:oracle.close();ctx.release()
    maximum=max(c['normalized_max_error'] for c in cases)
    result=dict(status='passed' if maximum<.005 else 'failed',cases=cases,maximum_normalized_error=maximum,
        maximum_constant_error=max(c['constant_max_error'] for c in cases),
        production_shader_sha256={str(p):sha(__import__('native_glsl').load(p).encode()) for p in shaders.values()},
        engineering_normalized_threshold=.005,current_native_getters_and_object_vm_executed=True,current_image_sha256=native_index.sha256,
        interpolation_fixtures=interpolation_fixtures,interpolation_fixture_semantics='controlled fixed-point samples equal to current native expression target; original interpolation/scheduler not executed',
        full_native_engine_executed=False,scope=__doc__)
    write(out,result);print(result['status'],len(cases),maximum)
    if maximum>=.005:raise AssertionError('Source charge GPU comparison failed')
    if not all(any(c['variant']==v and c['native_visible_pixels'] for c in cases) for v in (47,48)):raise AssertionError('An entire source variant was invisible')
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('roots',nargs='+');p.add_argument('--out',required=True)
    a=p.parse_args();run(a.roots,a.out)
