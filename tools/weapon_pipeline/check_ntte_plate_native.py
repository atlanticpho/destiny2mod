"""Original plate-backed PS versus shipped GL shader with source ANISO4/mips.

The input sweep proves sampling and PS arithmetic only. D9ED22AC test values
are synthetic controls, not a newly inferred original gameplay binding.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,ctypes,struct,sys
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
sys.path.insert(0,str(_project_path(ROOT/'tools/tests')))
import moderngl
from native_d3d_oracle import Oracle,Initial,P,U,L,call,check
from check_native_dye import compile_vs
from source_motion import read,write,sha
from reticle_material import decode,evaluate


class NativePlateOracle(Oracle):
    def texture(self,values):
        if not isinstance(values,dict) or 'rgba8_mips' not in values:return super().texture(values)
        levels=[np.ascontiguousarray(v,dtype=np.uint8) for v in values['rgba8_mips']]
        h,w,channels=levels[0].shape
        if channels!=4 or any(v.shape!=(max(1,h>>i),max(1,w>>i),4) for i,v in enumerate(levels)):
            raise ValueError('Original decoded RGBA mip extent')
        # Hardware sRGB conversion precedes anisotropic filtering on both APIs.
        desc=(U*11)(w,h,len(levels),1,29 if values['srgb'] else 28,1,0,0,8,0,0)
        initial=(Initial*len(levels))(*[Initial(v.ctypes.data,v.shape[1]*4,v.nbytes) for v in levels])
        tex=P();check(call(self.device,5,L,P,ctypes.POINTER(Initial),ctypes.POINTER(P))(desc,initial,ctypes.byref(tex)))
        self.objects.append(tex);view=P();check(call(self.device,7,L,P,P,ctypes.POINTER(P))(tex,None,ctypes.byref(view)))
        self.objects.append(view);return view


def run(root,out,legacy=False,current_source=None,implicit_control=False,extended=False):
    root=_project_path(Path(root));data=read(_project_path(root/'converted/source_lens_runtime.json'))
    layer=next(l for l in data['layers'] if l.get('gear_variant')==18)
    proof=next(p for p in data['proof'] if p['material']==layer['material'])
    shared=_project_path(Path(read(root/'converted/source_lens_assets.json')['shared_root']))
    ctx=moderngl.create_standalone_context(require=330)
    path=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_radial_cube.fsh')
    vertex='''#version 150
in vec2 position;uniform vec4 InputUv,InputBasis;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){vec2 q=(position*.5+.5)*InputUv.xy+InputUv.zw;texCoord=q.x*InputBasis.xy+q.y*InputBasis.zw;viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);vertexTangent=vec4(1,0,0,1);gl_Position=vec4(position,0,1);}'''
    fragment=__import__('native_glsl').load(path)
    if implicit_control:
        fragment=fragment.replace('sourceHardwareMip(Sampler0,texCoord)','texture(Sampler0,texCoord)').replace('sourceHardwareMip(Sampler8,texCoord)','texture(Sampler8,texCoord)')
    gl=ctx.program(vertex_shader=vertex,fragment_shader=fragment)
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    fallback=ctx.texture((1,1),4,np.ones(4,'f4').tobytes(),dtype='f4')
    for i in range(12):
        fallback.use(i)
        if f'Sampler{i}' in gl:gl[f'Sampler{i}']=i
    gl['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes());gl['ProgramMode']=25
    gl['Srgb']=(1,0);gl['SourceSampler']=(0,0) if legacy else (1,1)
    library=ctypes.WinDLL('opengl32.dll');parameter=library.glTexParameterf
    parameter.argtypes=[ctypes.c_uint,ctypes.c_uint,ctypes.c_float];parameter.restype=None
    native={20:[1,1,1,1],21:np.ones((1,1,1,4),'f4')};samplers={};textures=[];current_contract={}
    if current_source:
        current_source=_project_path(Path(current_source))
        provenance=read(current_source/'resource-provenance.json')
        catalogue=read(current_source/'catalog.json')['items'][0]
        if catalogue['inventory_hash']!=1594120904 or provenance['catalog_sha256']!=sha((current_source/'catalog.json').read_bytes()):raise ValueError('Current source catalogue contract changed')
        stage=next(m for m in read(current_source/'materials/materials.json') if m['material']==layer['material'])['stages']['Pixel']
        vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
        proof=dict(proof,tfx=vm)
        layer=dict(layer,cbuffer=stage['cbuffer'])
        owner=read(current_source/'plate-mips/source-plate-mips.json')['entities'][0]
        if owner['entity']!=proof['source_plate_mips']['mask']['entity'] or owner['entity'] not in catalogue['entities']:raise ValueError('Current inventory plate owner changed')
        current_contract=dict(material=layer['material'],entity=owner['entity'],model_parent=owner['model_parent'],model_parent_sha256=owner['model_parent_sha256'],source_mips={},steam_installed_build=provenance['steam_build_id'],current_provenance_sha256=sha((current_source/'resource-provenance.json').read_bytes()))
    for field,slot,native_slot in [('mask',0,0),('gstack',8,2)]:
        ref=layer[field];rgba=[np.asarray(Image.open(shared/r['asset']).convert('RGBA'),np.uint8) for r in ref['mips']]
        srgb=field=='mask'
        native[native_slot]=dict(rgba8_mips=rgba,srgb=srgb)
        desc=stage['samplers'][0 if field=='mask' else 1] if current_source else proof['source_plate_mips'][field]['sampler']['descriptor']
        if current_source:
            plate=next(r for r in owner['rows'] if r['kind']==('AlbedoPlate' if field=='mask' else 'GStackPlate'))
            if len(plate['transforms'])!=1:raise ValueError('Current original plate is no longer an identity plate')
            transform=plate['transforms'][0]
            if transform['translation']!=[0,0] or transform['scale']!=[plate['width'],plate['height']]:raise ValueError('Current original plate layout changed')
            fresh=[np.asarray(Image.open(r['file']).convert('RGBA'),np.uint8) for r in transform['native_mips']['levels']]
            if len(fresh)!=len(rgba) or any(not np.array_equal(a,b) for a,b in zip(fresh,rgba)):raise ValueError('Installed plate differs from current source mip bytes')
            current_contract['source_mips'][field]=[sha(v.tobytes()) for v in fresh]
            rgba=fresh
        samplers[1 if field=='mask' else 2]=struct.pack('<4IfII6f',desc['filter'],desc['address_u'],desc['address_v'],desc['address_w'],desc['mip_bias'],desc['max_anisotropy'],1,0,0,0,0,desc['min_lod'],desc['max_lod'])
        t=ctx.texture((rgba[0].shape[1],rgba[0].shape[0]),4,rgba[0].tobytes(),dtype='f1',internal_format=0x8C43 if srgb and not legacy else 0x8058)
        if not legacy:
            t.build_mipmaps(max_level=len(rgba)-1)
            for level,v in enumerate(rgba):t.write(v.tobytes(),level=level)
            t.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR)
        t.repeat_x=False;t.repeat_y=False;t.use(slot);textures.append(t)
        if not legacy:
            parameter(3553,34049,desc['mip_bias']);parameter(3553,33082,desc['min_lod']);parameter(3553,33083,len(rgba)-1);parameter(3553,34046,desc['max_anisotropy'])
    vs=compile_vs('''cbuffer cb0:register(b0){float4 uvTransform;float4 uvBasis;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 world:TEXCOORD4;float4 p:SV_POSITION;};
Out main(float4 attr:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);float2 q=(p*.5+.5)*uvTransform.xy+uvTransform.zw;o.uv=float4(q.x*uvBasis.xy+q.y*uvBasis.zw,0,0);o.world=float3(0,0,-1);return o;}''')
    pixel=(_project_path((current_source/'materials' if current_source else root/'source/lens_effects/materials')/f"{layer['material']}_Pixel.bin")).read_bytes()
    if current_source and provenance['materials'][layer['material']]['pixel_sha256']!=sha(pixel):raise ValueError('Current unmodified pixel program contract changed')
    oracle=NativePlateOracle();rows=[]
    try:
        footprints=[(128,(1,1,0,0)),(32,(1,1,0,0)),(8,(1,1,0,0)),(64,(1.1,.08,-.03,.47)),(64,(.08,1.1,.47,-.03)),(64,(.37,.51,.13,.21))]
        if extended:
            width=layer['mask']['width']
            for level in (-1,0,.125,.5,.875,1,1.5,2,2.5,3,3.5,4,5):
                span=(2**(level+.5))*32/width
                footprints.append((32,(span,span,.123,.217)))
            footprints.extend([(128,(.019,.027,.1,.3)),(128,(.07,1.13,.47,-.04)),(64,(.128,1.18,.2,-.1))])
        bases=[(1,0,0,1),(.8,.6,-.6,.8),(1,.3,.45,1)] if extended else [(1,0,0,1)]
        for size,uv,basis in [(size,uv,basis) for size,uv in footprints for basis in bases]:
            target=ctx.simple_framebuffer((size,size),components=4,dtype='f4');target.use();gl['InputUv']=uv
            gl['InputBasis']=basis
            for aim,rounds,unknown in [(0,24,0),(1,24,0),(1,3,0),(1,24,.5)]:
                inputs={'79FD498A':[aim]*4,'32CC5402':[rounds]*4,'9F7F13A9':[24]*4,'64590948':[1]*4,'49FCE899':[0]*4,'D9ED22AC':[unknown]*4,'1:8:float':0}
                cb=np.asarray(layer['cbuffer'],'f4').copy()
                for k,v in proof['tfx']['outputs'].items():cb[int(k)]=evaluate(v['expression'],inputs)
                for i,v in enumerate(cb):
                    if f'Cb{i}' in gl:gl[f'Cb{i}']=v
                expected=oracle.draw(vs,pixel,np.zeros((1,1,4),'f4'),{0:np.asarray([uv,basis],'f4')},{0:cb,8:np.ones((8,4),'f4'),12:np.zeros((15,4),'f4'),13:np.ones((2,4),'f4')},{},size=(size,size),scene_textures=native,scene_samplers=samplers)
                target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
                actual=np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(size,size,4)
                delta=np.abs(expected-actual)
                rows.append(dict(size=size,uv=uv,uv_basis=basis,aim=aim,rounds=rounds,synthetic_unknown=unknown,max_error=float(delta.max()),mean_error=float(delta.mean()),normalized_error=float((delta/(1+np.abs(expected))).max()),native_visible=int(np.count_nonzero(np.max(expected[...,:3],axis=-1)>1e-6))))
                if not np.isfinite(actual).all():raise AssertionError('Nonfinite production result')
            target.release()
    finally:oracle.close();ctx.release()
    maximum=max(r['normalized_error'] for r in rows)
    result=dict(schema=1,status='passed' if maximum<.008 else 'failed',mode='legacy mip0 control' if legacy else 'implicit-mip current-source negative control' if implicit_control else 'production source sampler',cases=rows,max_normalized_error=maximum,
        engineering_tolerance=.008,source_ps_sha256=sha(pixel),production_shader_sha256=sha(path.read_bytes()),
        texture_formats='D3D R8G8B8A8_UNORM_SRGB/UNORM versus GL SRGB8_ALPHA8/RGBA8, identical decoded original per-level bytes',
        scope=__doc__,current_resource_contract=current_contract,expanded_shader_sha256=sha(fragment.encode()),extended_footprints=extended,native_atmosphere_exposure='explicit neutral one, not D2 scene reproduction',gameplay_unknown_mapping_verified=False)
    write(out,result);print('NTTE_PLATE_NATIVE',result['status'],maximum)
    if not legacy and not implicit_control and result['status']!='passed':raise AssertionError('Original plate sample differs')
    if implicit_control and result['status']!='failed':raise AssertionError('Implicit-mip regression not exposed by current source control')
    if legacy and result['status']!='failed':raise AssertionError('Mipmap regression not exposed by control')


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root');p.add_argument('--out',required=True);p.add_argument('--legacy',action='store_true');p.add_argument('--current-source');p.add_argument('--implicit-control',action='store_true');p.add_argument('--extended',action='store_true');a=p.parse_args();run(a.root,a.out,a.legacy,a.current_source,a.implicit_control,a.extended)
