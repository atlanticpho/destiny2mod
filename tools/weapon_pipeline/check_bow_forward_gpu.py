"""Unmodified original bow PS DXBC against the shipped GLSL core.

Interpolants, shader arithmetic and original mip/sampler contracts are tested;
this does not establish native engine channel providers or in-game art parity.
Native atmosphere, screen visibility and exposure are explicitly one.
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
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
sys.path.insert(0,str(_project_path(ROOT/'tools/tests')))
import moderngl
from native_d3d_oracle import Oracle
from check_native_dye import compile_vs
from source_motion import read,write,sha
from source_bow_forward import decode_tfx,compile_layer
from source_lens_runtime import source_uv_transform
from reticle_material import evaluate
from check_ntte_plate_native import NativePlateOracle


def diagnostic_pixel(source,stage):
    """Recompiled source-prefix probe only; never an admission oracle."""
    import ctypes as c
    from native_d3d_oracle import P,U,L,call
    marker='r0.xy = r0.xy * cb0[13].xy + cb0[13].zw;' if stage in ('nested_lod','coords') else 'r0.xy = t4.Sample(s3_s, r0.xy).xy;' if stage in ('warp','warp_ramp','lod','query_lod') else 'r0.y = t5.Sample(s3_s, r0.zw).x;'
    prefix=source[:source.index(marker)+len(marker)]
    if stage in ('lod','query_lod'):prefix=source[:source.index(marker)]
    source=prefix+('o0=float4(r0.zw,r0.xy);return;}' if stage=='coords' else 'o0=float4(t5.CalculateLevelOfDetail(s3_s,r0.zw),t6.CalculateLevelOfDetail(s3_s,r0.xy),0,1);return;}' if stage=='nested_lod' else 'o0=float4(t4.CalculateLevelOfDetail(s3_s,r0.xy),t4.CalculateLevelOfDetailUnclamped(s3_s,r0.xy),0,1);return;}' if stage=='query_lod' else 'o0=float4(t4.CalculateLevelOfDetail(s3_s,r0.xy),0,0,1);return;}' if stage=='lod' else 'o0=float4(r0.xy,0,1);return;}')
    raw=c.create_string_buffer(source.encode());blob=P();errors=P();fn=c.WinDLL('d3dcompiler_47.dll').D3DCompile
    fn.argtypes=[P,c.c_size_t,c.c_char_p,P,P,c.c_char_p,c.c_char_p,U,U,c.POINTER(P),c.POINTER(P)];fn.restype=L
    hr=fn(raw,len(source.encode()),None,None,None,b'main',b'ps_5_0',0,0,c.byref(blob),c.byref(errors))
    if hr<0:raise RuntimeError(c.string_at(call(errors,3,P)()).decode())
    result=c.string_at(call(blob,3,P)(),call(blob,4,c.c_size_t)());call(blob,2,U)();return result


def run(roots,out,sampling_diagnostic=None):
    ctx=moderngl.create_standalone_context(require=330)
    vertex='''#version 150
in vec2 position;uniform vec4 InputUv;uniform vec4 InputColor;uniform vec3 InputNormal;
out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=(position*.5+.5)*InputUv.xy+InputUv.zw;viewPosition=vec3(0,0,-1);viewNormal=InputNormal;vertexTangent=InputColor*2.0-1.0;gl_Position=vec4(position,0,1);}'''
    production=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_bow_forward.fsh')
    glsl=__import__('native_glsl').load(production)
    if sampling_diagnostic:
        diagnostic='vec4(sourceLinearMip(Sampler1,texCoord*Cb8.xy+Cb8.zw,FlowLod1,FlowWrap1).xy,0,1)' if sampling_diagnostic in ('warp','warp_ramp') else 'vec4(mask6,mask5,0,1)'
        if sampling_diagnostic=='lod':
            diagnostic='vec4(max(0.0,log2(max(length(dFdx(texCoord*Cb8.xy)*vec2(textureSize(Sampler1,0))),length(dFdy(texCoord*Cb8.xy)*vec2(textureSize(Sampler1,0)))))+FlowLod1.x),0,0,1)'
        if sampling_diagnostic=='query_lod':
            diagnostic='vec4(textureQueryLOD(Sampler1,texCoord*Cb8.xy+Cb8.zw).xy+FlowLod1.xx,0,1)'
        if sampling_diagnostic=='nested_lod':
            diagnostic='vec4(max(0.0,textureQueryLOD(Sampler2,displaced*Cb10.xy+Cb10.zw).y+FlowLod2.x),max(0.0,textureQueryLOD(Sampler3,displaced*Cb13.xy+Cb13.zw).y+FlowLod3.x),0,1)'
        if sampling_diagnostic=='coords':
            diagnostic='vec4(displaced*Cb10.xy+Cb10.zw,displaced*Cb13.xy+Cb13.zw)'
        glsl=glsl.replace('sourceBowTripleFlow(texCoord,clamp(vertexTangent*.5+.5,0.0,1.0),mask5,mask6,c)',diagnostic)
    program=ctx.program(vertex_shader=vertex,fragment_shader=glsl)
    vao=ctx.simple_vertex_array(program,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    fallback=ctx.texture((1,1),4,np.ones(4,'f4').tobytes(),dtype='f4')
    for i in range(12):
        fallback.use(i)
        if f'Sampler{i}'in program:program[f'Sampler{i}']=i
    program['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes())
    native_vs={}
    for variant in (46,47,52):
        native_vs[variant]=compile_vs('''cbuffer cb0:register(b0){float4 uvTransform;float4 color;float4 normal;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float4 world:TEXCOORD4;'''+('float4 color:TEXCOORD8;'if variant in (47,52) else '')+'''float4 p:SV_POSITION;};
Out main(float4 attr:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.n=normal;o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);o.uv=float4((p*.5+.5)*uvTransform.xy+uvTransform.zw,0,0);o.world=float4(0,0,-1,0);'''+('o.color=color;'if variant in (47,52) else '')+'return o;}')
    oracle=NativePlateOracle();cases=[];textures=[];seen=set();staging=[]
    try:
        for root in roots:
            root=_project_path(Path(root));plan=read(_project_path(root/'converted/material_plan.json'))
            assets=read(_project_path(root/'converted/source_lens_assets.json'));shared=_project_path(Path(assets['shared_root']))
            geo=read(next((_project_path(root/'converted/first_person/geo_models')).rglob('*.json')))['minecraft:geometry'][0]
            materials={m['material']:m for m in read(_project_path(root/'source/lens_effects/materials/materials.json'))}
            folder=_project_path(root/'source/lens_effects/materials')
            for tag,variant in [('80CF63FE',46),('80CF6A09',47),('80CF6A0F',52)]:
                if tag not in materials:continue
                material=materials[tag];pixel=(folder/f'{tag}_Pixel.bin').read_bytes()
                if sampling_diagnostic and variant==52:pixel=diagnostic_pixel((folder/f'{tag}_Pixel.hlsl').read_text(),sampling_diagnostic)
                if sha(pixel)in seen:continue
                seen.add(sha(pixel));vm=decode_tfx(material['stages']['Pixel'])
                base=np.array(material['stages']['Pixel']['cbuffer'],'f4')
                native={15:[1,1,1,1],20:[1,1,1,1],21:np.ones((1,1,1,4),'f4')};samplers={}
                if variant in (47,52):
                    reference=next(r for r in assets['surfaces']if r['material']==tag)
                    chart=next(c for c in plan['charts']if c['part']['material']==tag)
                    prefix=f"mesh_{chart['entity'].lower()}_{chart['part']['index']}_"
                    bones=[b['name']for b in geo['bones']if b['name'].startswith(prefix)and b.get('poly_mesh')]
                    layer,proof=compile_layer(root,chart,material,folder,shared,bones,source_uv_transform(plan,chart),reference,geo,allow_unverified_probe=True)
                    staging.append(dict(root=str(root),layer=layer,proof=proof))
                    descriptor=(proof['source_mask_sampler']['samplers'][0] if variant==52 else proof['source_mask_sampler'])['descriptor']
                    samplers[3]=struct.pack('<4IfII6f',descriptor['filter'],descriptor['address_u'],descriptor['address_v'],descriptor['address_w'],descriptor['mip_bias'],1,1,0,0,0,0,descriptor['min_lod'],descriptor['max_lod'])
                    mips=[np.asarray(Image.open(shared/r['asset']).convert('RGBA'),np.float32)/255 for r in layer['mask'].get('mips',[layer['mask']])]
                    texture=ctx.texture((mips[0].shape[1],mips[0].shape[0]),4,mips[0].tobytes(),dtype='f4');textures.append(texture)
                    texture.build_mipmaps(max_level=len(mips)-1)
                    for index,value in enumerate(mips):texture.write(value.tobytes(),level=index)
                    texture.use(0);native_mips=[v.copy()for v in mips]
                    if layer['mask_srgb']:
                        for value in native_mips:value[...,:3]=np.where(value[...,:3]<=.04045,value[...,:3]/12.92,((value[...,:3]+.055)/1.055)**2.4)
                    native[4]=dict(native_mips=native_mips);program['Srgb']=(int(layer['mask_srgb']),0)
                    program['FlowWrap1']=tuple(int(v)for v in layer['pattern_wrap']);program['MaskLod']=layer['mask_lod']
                    if variant==52:
                        for j,(resource,srgb,wrap,lod) in enumerate(zip(layer['flow_textures'],layer['flow_srgb'],layer['flow_wrap'],layer['flow_lod'])):
                            values=[np.asarray(Image.open(shared/r['asset']).convert('RGBA'),np.uint8) for r in resource.get('mips',[resource])]
                            diagnostic_ramp=(sampling_diagnostic=='nested_ramp' and j>0)or(sampling_diagnostic=='warp_ramp' and j==0)
                            native_values=[v.astype('f4')/255 for v in values]
                            if srgb:
                                for value in native_values:value[...,:3]=np.where(value[...,:3]<=.04045,value[...,:3]/12.92,((value[...,:3]+.055)/1.055)**2.4)
                            if diagnostic_ramp:
                                for level,value in enumerate(native_values):value[:,:,:]=level*.1
                            uploaded=native_values if diagnostic_ramp else values
                            t=ctx.texture((values[0].shape[1],values[0].shape[0]),4,uploaded[0].tobytes(),dtype='f4' if diagnostic_ramp else 'f1',internal_format=0x8814 if diagnostic_ramp else 0x8C43 if srgb else 0x8058);textures.append(t)
                            t.build_mipmaps(max_level=len(values)-1)
                            for level,value in enumerate(uploaded):t.write(value.tobytes(),level=level)
                            t.use(j+1)
                            t.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR)
                            t.repeat_x=wrap[0];t.repeat_y=wrap[1]
                            native[j+4]=dict(native_mips=native_values)if diagnostic_ramp else dict(rgba8_mips=values,srgb=srgb)
                            program[f'FlowWrap{j+1}']=tuple(int(v)for v in wrap);program[f'FlowLod{j+1}']=lod
                        program['FlowSrgb']=tuple(int(v)for v in layer['flow_srgb'])
                program['ProgramMode']=7+variant
                # The source control points are mandatory fixture inputs, not
                # a claim that MC draw progress is 07AA2D14 / 7AA347DD.
                states=[(.65,.37),(.675,.63),(.7,1.23),(.72,2.1)]if variant==46 else [(0,0),(.5,.63),(1,1.23)]
                for size,uv in [(128,(1,1,0,0)),(32,(1,1,0,0)),(8,(1.4,1.6,-.17,-.31)),(32,(.37,.51,.13,.21))]:
                    target=ctx.simple_framebuffer((size,size),components=4,dtype='f4');target.use();program['InputUv']=uv
                    for control,time in states:
                        inputs={v['key']:[control]*4 for v in vm['inputs']if v['kind']=='object_channel'}
                        inputs.update({'global_channel:25':[0.]*4,'1:0:float':time,'49FCE899':[.5]*4,'50BC8D0A':[.37]*4})
                        cb=base.copy()
                        for key,value in vm['outputs'].items():cb[int(key)]=evaluate(value['expression'],inputs)
                        for index,c in enumerate(cb):
                            if f'Cb{index}'in program:program[f'Cb{index}']=c
                        colors=[(1,0,0,1),(0,1,0,1),(.2,.3,.4,1),(0,0,0,1)]if variant in (47,52) else [(1,0,0,1)]
                        for color in colors:
                            for normal in [(0,0,1),(.3,.4,.5)]:
                                program['InputColor']=color;program['InputNormal']=normal
                                native_constants=np.asarray([uv,color,[*normal,1]],'f4')
                                expected=oracle.draw(native_vs[variant],pixel,np.zeros((1,1,4),'f4'),{0:native_constants},
                                    {0:cb,12:np.zeros((15,4),'f4'),13:np.ones((2,4),'f4')},{},size=(size,size),scene_textures=native,scene_samplers=samplers)
                                target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
                                actual=np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(size,size,4)
                                if variant==52 and size==32 and uv[0]==.37 and control==1 and color==(0,1,0,1) and normal==(0,0,1):
                                    np.savez(_project_path(Path(out)).with_suffix('.npz'),actual=actual,expected=expected,cb=cb)
                                delta=np.abs(actual-expected);normalized=delta/(1+np.abs(expected))
                                cases.append(dict(material=tag,variant=variant,size=size,uv=uv,source_control=control,time=time,color=color,normal=normal,
                                    max_abs_error=float(delta.max()),max_normalized_error=float(normalized.max()),native_visible_pixels=int(np.count_nonzero(np.max(expected[...,:3],axis=-1)>1e-6)),native_peak=float(expected.max()),
                                    native_channel_range=[expected.min(axis=(0,1)).tolist(),expected.max(axis=(0,1)).tolist()],actual_channel_range=[actual.min(axis=(0,1)).tolist(),actual.max(axis=(0,1)).tolist()]))
                    target.release()
    finally:oracle.close();ctx.release()
    maximum=max(c['max_normalized_error']for c in cases)
    result=dict(status='passed'if maximum<.005 else 'failed',scope=__doc__ if not sampling_diagnostic else 'Recompiled source HLSL prefix diagnostic, NOT unmodified DXBC admission',sampling_diagnostic=sampling_diagnostic,cases=cases,max_normalized_error=maximum,
        production_shader_sha256=sha(__import__('native_glsl').load(production).encode()),production_shader=str(production),production_wrapper_sha256=sha(production.read_bytes()),source_mips='Original exported RGBA8 bytes; hardware SRGB8 when the source view is sRGB',acceptance=dict(normalized_max=.005,provenance='Cross-API hardware sampler engineering tolerance'),
        original_inputs='fixture controls supplied explicitly; source-to-MC engine providers are not proved')
    write(out,result);write(_project_path(Path(out)).with_name('bow-forward-gpu-staging.json'),staging)
    print('BOW_FORWARD_GPU',result['status'],len(cases),maximum)
    if maximum>=.005:raise AssertionError('Native bow forward mismatch; inspect case list')
    if not all(any(c['variant']==v and c['native_visible_pixels']for c in cases)for v in (46,47,52)):raise AssertionError('A native program was invisible in all fixtures')
    return result


if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('roots',nargs='+');parser.add_argument('--out',required=True);parser.add_argument('--sampling-diagnostic',choices=('warp','warp_ramp','masks','lod','query_lod','nested_lod','coords','nested_ramp'));args=parser.parse_args();run(args.roots,args.out,args.sampling_diagnostic)
