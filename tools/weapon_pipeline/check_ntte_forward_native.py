"""Latest NTTE forward DXBC versus production GLSL sampling and source TFX.

Source images, sampler descriptors and authored mip chains are used at several
footprints, UV boundaries and ammunition values. Native atmosphere is explicitly
neutral. This is pixel-program parity, not proof of gameplay effect selection.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import struct
import sys
import numpy as np
from PIL import Image

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
sys.path.insert(0,str(_project_path(ROOT/'tools/tests')))
import moderngl
from native_d3d_oracle import Oracle
from check_native_dye import compile_vs
from source_motion import read,write,sha
from reticle_material import evaluate


def run(root,out,legacy=False):
    root=_project_path(Path(root));out=_project_path(Path(out))
    data=read(_project_path(root/'converted/source_lens_runtime.json'))
    proof={p['material']:p for p in data['proof']}
    shared=_project_path(Path(read(root/'converted/source_lens_assets.json')['shared_root']))
    layers=[l for l in data['layers'] if l.get('gear_variant') in (22,23)]
    if {l['gear_variant'] for l in layers}!={22,23}:raise ValueError('Missing source forward programs')
    ctx=moderngl.create_standalone_context(require=330)
    source=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_radial_cube.fsh')
    vertex='''#version 150
in vec2 position;uniform vec4 InputUv;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=(position*.5+.5)*InputUv.xy+InputUv.zw;viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);vertexTangent=vec4(1,0,0,1);gl_Position=vec4(position,0,1);}'''
    fragment=__import__('native_glsl').load(source)
    if legacy:
        fragment=fragment.replace('nativeSample(Sampler0,texCoord,Srgb.x,FlowWrap1,false,MaskLod,0);value.rgb*=Cb9.x;',
                                  'sampleLinear(Sampler0,texCoord,Srgb.x);value.rgb*=Cb9.x;')
        fragment=fragment.replace('nativeSample(Sampler0,glyphUv,Srgb.x,FlowWrap1,false,MaskLod,0)*Cb8;',
                                  'sampleLinear(Sampler0,glyphUv,Srgb.x)*Cb8;')
    program=ctx.program(vertex_shader=vertex,fragment_shader=fragment)
    vao=ctx.simple_vertex_array(program,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    fallback=ctx.texture((1,1),4,np.ones(4,'f4').tobytes(),dtype='f4')
    for i in range(11):
        fallback.use(i)
        if f'Sampler{i}' in program:program[f'Sampler{i}']=i
    program['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes())
    vs=compile_vs('''cbuffer cb0:register(b0){float4 uvTransform;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 world:TEXCOORD4;float4 p:SV_POSITION;};
Out main(float4 attr:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);o.uv=float4((p*.5+.5)*uvTransform.xy+uvTransform.zw,0,0);o.world=float3(0,0,-1);return o;}''')
    oracle=Oracle();rows=[];textures=[]
    try:
        for layer in layers:
            descriptor=proof[layer['material']]['source_mask_sampler']['descriptor']
            lod=layer['mask_lod'];wrap=layer['pattern_wrap']
            sampler=struct.pack('<4IfII6f',descriptor['filter'],descriptor['address_u'],descriptor['address_v'],
                descriptor['address_w'],descriptor['mip_bias'],1,1,0,0,0,0,descriptor['min_lod'],descriptor['max_lod'])
            mips=[np.asarray(Image.open(shared/ref['asset']).convert('RGBA'),np.float32)/255
                  for ref in layer['mask'].get('mips',[layer['mask']])]
            texture=ctx.texture((mips[0].shape[1],mips[0].shape[0]),4,mips[0].tobytes(),dtype='f4')
            textures.append(texture)
            if len(mips)>1:
                texture.build_mipmaps(max_level=len(mips)-1)
                for index,values in enumerate(mips):texture.write(values.tobytes(),level=index)
            texture.use(0)
            native_mips=[values.copy() for values in mips]
            if layer['mask_srgb']:
                for values in native_mips:
                    values[...,:3]=np.where(values[...,:3]<=.04045,values[...,:3]/12.92,((values[...,:3]+.055)/1.055)**2.4)
            native={4:dict(native_mips=native_mips),15:[1,1,1,1],20:[1,1,1,1],21:np.ones((1,1,1,4),'f4')}
            program['ProgramMode']=7+layer['gear_variant'];program['Srgb']=(int(layer['mask_srgb']),0)
            program['FlowWrap1']=tuple(int(v) for v in wrap);program['MaskLod']=lod
            pixel=(_project_path(root/'source/lens_effects/materials'/f"{layer['material']}_Pixel.bin")).read_bytes()
            for size,uv in [(128,(1,1,0,0)),(32,(1,1,0,0)),(8,(1,1,0,0)),
                            (32,(1.4,1.6,-.17,-.31)),(32,(.37,.51,.13,.21))]:
                target=ctx.simple_framebuffer((size,size),components=4,dtype='f4');target.use()
                program['InputUv']=uv
                for aim,rounds in [(0,0),(.5,9),(1,24),(1,10)]:
                    inputs={'79FD498A':[aim]*4,'32CC5402':[rounds]*4,'9F7F13A9':[24]*4,'64590948':[1]*4,
                            'global_channel:25':[0]*4,'1:8:float':0}
                    cb=np.asarray(layer['cbuffer'],'f4').copy()
                    # Evaluate raw original material TFX independently of the
                    # exported LUT/object-constant split used by production.
                    for slot,value in proof[layer['material']]['tfx']['outputs'].items():
                        cb[int(slot)]=evaluate(value['expression'],inputs)
                    runtime_cb=np.asarray(layer['cbuffer'],'f4').copy()
                    for slot,curve in layer['dynamic_constants'].items():runtime_cb[int(slot)]=curve[round(aim*1000)]
                    for field in ('object_constants','time_constants'):
                        for slot,expression in layer.get(field,{}).items():runtime_cb[int(slot)]=evaluate(expression,inputs)
                    constant_error=float(np.abs(cb-runtime_cb).max())
                    if constant_error>1e-6:raise AssertionError('Exported runtime constants differ from original TFX')
                    for index,value in enumerate(runtime_cb):
                        if f'Cb{index}' in program:program[f'Cb{index}']=value
                    expected=oracle.draw(vs,pixel,np.zeros((1,1,4),'f4'),{0:np.asarray([uv],'f4')},
                        {0:cb,12:np.zeros((15,4),'f4'),13:np.ones((2,4),'f4')},{},size=(size,size),
                        scene_textures=native,scene_samplers={3:sampler})
                    target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
                    actual=np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(size,size,4)
                    delta=np.abs(actual-expected);scale=1+np.abs(expected)
                    rows.append(dict(material=layer['material'],variant=layer['gear_variant'],size=size,uv=uv,
                        aim=aim,rounds_loaded=rounds,runtime_constant_max_error=constant_error,
                        max_error=float(delta.max()),mean_error=float(delta.mean()),
                        normalized_max_error=float((delta/scale).max()),native_peak=float(expected.max()),
                        native_image_sha256=sha(expected.tobytes()),
                        native_visible_pixels=int(np.count_nonzero(np.max(expected[...,:3],axis=-1)>1e-6))))
                target.release()
    finally:
        oracle.close();ctx.release()
    maximum=max(r['normalized_max_error'] for r in rows)
    for variant in (22,23):
        if not any(r['variant']==variant and r['native_visible_pixels']>0 for r in rows):
            raise AssertionError('Source forward program produced no visible reference pixels')
    glyphs=[r for r in rows if r['variant']==23 and r['size']==128]
    if len({r['native_image_sha256'] for r in glyphs})<3:raise AssertionError('Original glyph reference did not follow ammunition')
    result=dict(status='passed' if maximum<.005 else 'failed',cases=rows,max_normalized_error=maximum,
        sampling_implementation='prior mip0/clamp control' if legacy else 'production native sampler',
        max_absolute_error=max(r['max_error'] for r in rows),max_mean_absolute_error=max(r['mean_error'] for r in rows),
        acceptance=dict(normalized_max=.005,definition='max(abs(actual-reference)/(1+abs(reference))) over all pixels and RGBA components',
            provenance='Explicit engineering tolerance for cross-API sampler precision, not a Destiny constant or exact-parity claim',
            hdr_reason='Native authored gain 50 creates values above one; absolute and mean errors are retained alongside the normalized guard'),
        production_shader_sha256=sha(source.read_bytes()),scope=__doc__,
        native_atmosphere='t15/t20/t21=one, cb13 exposure=one; no original scene simulation',
        sampler_precision='D3D hardware subtexel and LOD precision retained; numerical differences reported')
    write(out,result)
    print('NTTE_FORWARD_NATIVE',result['status'],len(rows),maximum)
    if not legacy and result['status']!='passed':raise AssertionError('Forward sampler parity failed')
    if legacy and result['status']!='failed':raise AssertionError('Prior sampler control failed to expose the regression')
    return result


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root',type=Path);parser.add_argument('--out',type=Path,required=True)
    parser.add_argument('--legacy-sampling',action='store_true')
    args=parser.parse_args();run(args.root,args.out,args.legacy_sampling)
