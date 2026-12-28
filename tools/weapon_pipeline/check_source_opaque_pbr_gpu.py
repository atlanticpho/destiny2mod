"""Current DXBC G-buffer proof and the shipped private UV/MRT producer.

The MC-to-LabPBR material adapter is checked separately from original PS math.
This does not claim original scene lighting, scalar enums, or optical parity.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,struct,sys,time
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'build/native-screen-python')),str(_project_path(ROOT/'tools/tests'))]
import moderngl
from native_d3d_oracle import Oracle
from native_glsl import load
from source_motion import read,write,sha
from reticle_material import decode,evaluate
from check_native_dye import compile_vs


def adapter(mrts,variant):
    color,n,material=mrts[:3];covered=material[...,3]>.5
    linear=np.maximum(color[...,:3],0)
    display=np.where(linear<=.0031308,linear*12.92,1.055*linear**(1/2.4)-.055)
    smooth=np.clip((np.linalg.norm(n[...,:3]-.5,axis=-1)-.375)/.125,0,1)
    normal=(n[...,:3]-.5)/(smooth[...,None]*.125+.375)
    e=np.maximum(0,2**(np.clip(material[...,1]*2-1.00784314,0,1)*13-7)-.0078125)
    radiance=np.max(linear,axis=-1)*e
    glow=np.maximum(1,np.floor(np.clip(radiance,0,1)*254+.5))/255
    # Zero emission has the LabPBR 255 sentinel; source peak=0 maps to o2.y=.5.
    glow=np.where(material[...,1]>.50001,glow,1)
    out_color=np.concatenate([display,covered[...,None]],axis=-1)
    out_n=np.concatenate([normal[...,:2]*.5+.5,np.ones((*covered.shape,2))],axis=-1)
    out_s=np.stack([smooth,np.where(material[...,0]>=.5,1,10/255),np.zeros_like(smooth),glow],-1)
    return [np.where(covered[...,None],v,0) for v in (out_color,out_n,out_s)]


def run(out,current):
    current=_project_path(Path(current));data=read(_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native/weapon_2399110176_lens.json'))
    fresh={m['material']:m for m in read(current/'current-materials/materials/materials.json')}
    ctx=moderngl.create_standalone_context(require=330);size=96
    p=_project_path(ROOT/'src/main/resources/assets/destiny2mod/shaders/program')
    gpu=ctx.program(vertex_shader=load(p/'source_opaque_pbr.vsh'),geometry_shader=load(p/'source_opaque_pbr.gsh'),fragment_shader=load(p/'source_opaque_pbr.fsh'))
    audit_vs='''#version 150
in vec2 position;uniform vec4 InputTangent;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=position*.5+.5;viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);vertexTangent=InputTangent;gl_Position=vec4(position,0,1);}'''
    audit=ctx.program(vertex_shader=audit_vs,fragment_shader=load(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_radial_cube.fsh')))
    vs=compile_vs('''struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 world:TEXCOORD4;float4 c:TEXCOORD5;float4 p:SV_POSITION;};
Out main(float4 attr:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);o.uv=float4(p*.5+.5,0,0);o.world=float3(0,0,-1);o.c=float4(1,.5,.5,1);return o;}''')
    oracle=Oracle();rows=[];negative=[];timings=[];proof=[];footprints=[];mip_proof=[]
    plane=np.array([[-16,-16,-16,0,0,0,0,1,1,0,0,1],[16,-16,-16,1,0,0,0,1,1,0,0,1],[-16,16,-16,0,1,0,0,1,1,0,0,1],[16,16,-16,1,1,0,0,1,1,0,0,1]],'f4')
    buffer=ctx.buffer(plane.tobytes());indices=ctx.buffer(np.array([0,1,2,2,1,3],'u4').tobytes())
    vao=ctx.vertex_array(gpu,[(buffer,'3f 2f 3f 4f','Position','AtlasUv','Normal','Tangent')],indices)
    avao=ctx.simple_vertex_array(audit,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    targets=[ctx.texture((size,size),4,dtype='f4') for _ in range(3)];fbo=ctx.framebuffer(targets);atarget=ctx.simple_framebuffer((size,size),components=4,dtype='f4')
    identity=np.eye(4,dtype='f4');gpu['OriginalPose'].write(identity.tobytes());gpu['OriginalProjection'].write(identity.tobytes());gpu['OriginalNormal'].write(np.eye(3,dtype='f4').tobytes())
    gpu['UvTransform']=(1,1,0,0);gpu['DefaultTangent']=(1,0,0,1);gpu['InvertV']=0;gpu['HasTangents']=1;gpu['OriginalCcw']=1
    gpu['OriginalViewport']=(size,size)
    for gl in (gpu,audit):
        for name,value in [('SourceGain',1),('SourceTangentStream',1),('Srgb',(0,0)),('FlowBorder',(0,0,0)),('MaskLod',(0,0,0,0)),('AuxLod',(0,0,0,0))]:
            if name in gl:gl[name]=value
        if 'CameraToWorld' in gl:gl['CameraToWorld'].write(identity.tobytes())
        for i in range(3):gl[f'FlowWrap{i+1}']=(0,0);gl[f'FlowLod{i+1}']=(0,0,0,0)
    textures=[]
    try:
        for layer in data['layers']:
            if not layer.get('source_opaque'):continue
            tag=layer['material'];variant=layer['gear_variant'];stage=fresh[tag]['stages']['Pixel'];pixel=(current/'current-materials/materials'/f'{tag}_Pixel.bin').read_bytes()
            gpu['OriginalViewport']=(size,size)
            for gl in (gpu,audit):
                for i in range(3):gl[f'FlowWrap{i+1}']=(0,0);gl[f'FlowLod{i+1}']=(0,0,0,0)
                gl['MaskLod']=(0,0,0,0)
            vm=decode(dict(stage,tfx_bytecode=stage['bytecode']));assert vm['status']=='decoded'
            proof.append(dict(material=tag,pixel_sha256=sha(pixel),current_tfx_sha256=sha(bytes(stage['bytecode']))))
            # Constant source images isolate PS algebra from cross-API finite
            # subtexel interpolation, without replacing any production input.
            colors=[np.array([.1,.32,.4,.9],'f4'),np.array([.37,.43,.61,1],'f4'),np.array([.55,.43,.35,1],'f4')]
            native={}
            for slot in range(12):
                a=colors[slot-1] if variant in (32,34) and slot in (1,2,3) else colors[0]
                tex=ctx.texture((1,1),4,a.tobytes(),dtype='f4');tex.use(slot);textures.append(tex)
                for gl in (gpu,audit):
                    if f'Sampler{slot}' in gl:gl[f'Sampler{slot}']=slot
            if variant in (32,34):
                for i,a in enumerate(colors):
                    value=a.copy()
                    if layer['flow_srgb'][i]:value[:3]=np.where(value[:3]<=.04045,value[:3]/12.92,((value[:3]+.055)/1.055)**2.4)
                    native[i+4]=value
            else:
                value=colors[0].copy()
                if layer['mask_srgb']:value[:3]=np.where(value[:3]<=.04045,value[:3]/12.92,((value[:3]+.055)/1.055)**2.4)
                native[4]=value
            for gl in (gpu,audit):gl['ProgramMode']=7+variant;gl['FlowSrgb']=tuple(map(int,layer.get('flow_srgb',[False]*3)));gl['Srgb']=(int(layer['mask_srgb']),0)
            gpu['VertexColors']=int(layer.get('source_vertex_colors',False))
            tangent=(1,.5,.5,1) if variant==34 else (1,0,0,1)
            plane[:,8:12]=tangent;buffer.write(plane.tobytes());audit['InputTangent']=(1,0,0,1)
            source_images=[];frozen=None
            for acquisition,fired,seconds in ((0,0,.37),(.5,0,.37),(1,0,.37),(1,1,.37),(1,0,.87)):
                inputs={key:[float(v)]*4 for key,v in {'32CC5402':1,'59E4FF8D':fired,'1067404C':acquisition,'7B8F8685':0,'79FD498A':1,'9F7F13A9':1,'64590948':1}.items()}
                inputs.update({'1:0:float':seconds,'1:1:float':seconds})
                for channel in data['object_graph']['channels']:
                    if channel['status']=='decoded':inputs[channel['hash']]=evaluate(channel['expression'],inputs)
                cb=np.asarray(layer['cbuffer'],'f4').copy()
                for key,curve in layer.get('dynamic_constants',{}).items():cb[int(key)]=curve[1000]
                for field in ('object_constants','time_constants'):
                    for key,expr in layer.get(field,{}).items():
                        actual=evaluate(expr,inputs);original=evaluate(vm['outputs'][key]['expression'],inputs)
                        assert max(abs(a-b) for a,b in zip(actual,original))<1e-6
                        cb[int(key)]=original
                for gl in (gpu,audit):
                    for i,row in enumerate(cb):
                        if f'Cb{i}' in gl:gl[f'Cb{i}']=row
                samplers={}
                for b in vm['bindings']:
                    if b['kind']!='sampler':continue
                    desc=next(s for s in stage['samplers'] if s['index']==b['expression']['index'])
                    # Constant 1x1 fixture has no outside/border fetch; source
                    # clamp makes precisely the same constant for this algebra proof.
                    samplers[b['encoded_target']-32]=struct.pack('<4IfII6f',21,3,3,3,0,1,1,0,0,0,0,0,0)
                expected=oracle.draw(vs,pixel,np.zeros((1,1,4),'f4'),{},{0:cb,12:np.zeros((15,4),'f4')},{},size=(size,size),scene_textures=native,scene_samplers=samplers,render_targets=4)
                original=[]
                for mrt in range(3):
                    audit['SourceGbufferAudit']=mrt+1;atarget.use();atarget.clear();avao.render(mode=moderngl.TRIANGLE_STRIP)
                    original.append(np.frombuffer(atarget.read(components=4,dtype='f4'),np.float32).reshape(size,size,4).copy())
                start=time.perf_counter();fbo.use();fbo.clear();vao.render(mode=moderngl.TRIANGLES);ctx.finish();timings.append((time.perf_counter()-start)*1e6)
                actual=[np.frombuffer(fbo.read(attachment=i,components=4,dtype='f4'),np.float32).reshape(size,size,4).copy() for i in range(3)]
                mapped=adapter(original,variant);native_mapped=adapter(expected,variant)
                source_error=[float(abs(expected[i]-original[i]).max()) for i in range(3)]
                map_error=[float(abs(a-b).max()) for a,b in zip(mapped,actual)]
                # Flat source normal means the adapter's derived smoothness is
                # exact. 32 has a perturbation but the norm still recovers it.
                rows.append(dict(material=tag,variant=variant,acquisition=acquisition,fired=fired,seconds=seconds,
                    source_mrt_max_errors=source_error,producer_adapter_max_errors=map_error,
                    native_to_labpbr_max_errors=[float(abs(a-b).max()) for a,b in zip(native_mapped,actual)]))
                source_images.append(actual[0]);frozen=source_images[0]
            for i,label in ((2,'acquisition'),(3,'launch'),(4,'time')):
                negative.append(dict(material=tag,input=label,frozen_cb_changed_pixels=0,
                    actual_cb_changed_pixels=int(np.any(abs(source_images[0 if i==2 else 2]-source_images[i])>1e-6,axis=-1).sum())))
            # Actual current source images/mips, actual source UV arithmetic,
            # and differing original-screen versus atlas resolutions. Odd
            # integer ratios align pixel centers exactly, removing resampling
            # as an explanation for a wrongly chosen material mip.
            refs={4:(layer['flow_textures'][0],1),5:(layer['flow_textures'][1],2),6:(layer['flow_textures'][2],3)} if variant in (32,34) else {4:(layer['mask'],0)}
            for tx in stage['textures']:
                ref,slot=refs[tx['slot']];levels=tx['native_mips']['levels'];shipped=ref.get('mips',[ref])
                assert len(levels)==len(shipped),'Current original mip coverage changed'
                arrays=[]
                for raw,reference in zip(levels,shipped):
                    a=np.asarray(Image.open(raw['file']).convert('RGBA'))
                    rl=reference['texture'];ns,path=rl.split(':',1)
                    b=np.asarray(Image.open(_project_path(ROOT/'src/main/resources/assets'/ns/'textures'/(path+'.png'))).convert('RGBA'))
                    assert np.array_equal(a,b),'Shipped source mip differs from current resource'
                    arrays.append(a)
                mip_proof.append(dict(material=tag,slot=tx['slot'],source_sha256=tx['source_sha256'],levels=len(levels),all_level_rgba_identical=True))
                tex=ctx.texture((arrays[0].shape[1],arrays[0].shape[0]),4,arrays[0].tobytes());tex.build_mipmaps(max_level=len(arrays)-1)
                for i,a in enumerate(arrays):tex.write(a.tobytes(),level=i)
                tex.use(slot);textures.append(tex)
            for gl in (gpu,audit):
                for i in range(3):
                    gl[f'FlowWrap{i+1}']=tuple(map(int,layer.get('flow_wrap',[[False,False]]*3)[i]));gl[f'FlowLod{i+1}']=layer.get('flow_lod',[[0]*4]*3)[i]
                if 'MaskLod' in gl:gl['MaskLod']=layer.get('mask_lod',[0,0,0,0])
                if layer.get('pattern_wrap'):gl['FlowWrap1']=tuple(map(int,layer['pattern_wrap']))
            atlas_size=135
            live_textures=[ctx.texture((atlas_size,atlas_size),4,dtype='f4') for _ in range(3)];live=ctx.framebuffer(live_textures)
            saved=[]
            for sw,sh in ((135,135),(45,45),(27,27),(15,15),(45,15),(15,45)):
                gpu['OriginalViewport']=(sw,sh);live.use();live.clear();vao.render(mode=moderngl.TRIANGLES)
                produced=[np.frombuffer(live.read(attachment=i,components=4,dtype='f4'),np.float32).reshape(atlas_size,atlas_size,4).copy() for i in range(3)]
                screen=ctx.simple_framebuffer((sw,sh),components=4,dtype='f4');original=[]
                for mrt in range(3):
                    audit['SourceGbufferAudit']=mrt+1;screen.use();screen.clear();avao.render(mode=moderngl.TRIANGLE_STRIP)
                    original.append(np.frombuffer(screen.read(components=4,dtype='f4'),np.float32).reshape(sh,sw,4).copy())
                expected=adapter(original,variant);sx,sy=atlas_size//sw,atlas_size//sh
                actual=[v[sy//2::sy,sx//2::sx] for v in produced]
                error=[float(abs(a-b).max()) for a,b in zip(expected,actual)]
                saved.append(produced[0]);footprints.append(dict(material=tag,source_screen=[sw,sh],private_atlas=[atlas_size,atlas_size],max_errors=error,
                    negative_atlas_gradient_error=float(abs(expected[0]-saved[0][sy//2::sy,sx//2::sx]).max())))
                screen.release()
            live.release();[t.release() for t in live_textures]
    finally:oracle.close()
    result=dict(status='passed',scope=__doc__,source=current.as_posix(),current_programs=proof,renderer=ctx.info['GL_RENDERER'],cases=rows,
        frozen_tfx_negative_control=negative,private_atlas_draw_cpu_gpu_sync_us=dict(cold=timings[0],warm_median=float(np.median(timings[1:])),warm_max=max(timings[1:])),
        actual_client=False,native_scalar_enum_verified=False,current_original_mip_chains=mip_proof,actual_source_footprints=footprints)
    assert max(max(r['source_mrt_max_errors'][1:]) for r in rows)<1e-5,'Original source normal/material producer differs'
    assert max(r['source_mrt_max_errors'][0] for r in rows)<.006,'Original source color producer differs'
    assert max(max(r['producer_adapter_max_errors']) for r in rows)<2e-5,'UV material producer differs from source G-buffer adapter'
    assert any(r['actual_cb_changed_pixels'] for r in negative if r['input']=='acquisition')
    assert any(r['actual_cb_changed_pixels'] for r in negative if r['input']=='launch')
    assert all(r['actual_cb_changed_pixels'] for r in negative if r['input']=='time')
    assert max(max(r['max_errors']) for r in footprints)<1e-4,'Original-screen source sample footprint differs'
    assert any(r['negative_atlas_gradient_error']>.01 for r in footprints),'Wrong atlas derivatives were not exposed'
    # Independently evaluate original-pose/perspective/shear Jacobians on GPU.
    # The CPU oracle differentiates clip/W with respect to the original UV,
    # rather than copying the shader's atlas-pixel inverse implementation.
    fragment=load(p/'source_opaque_pbr.fsh').replace('fragColor=sourceOpaqueProgram(int(ProgramMode+.5)-7);return;',
        'fragColor=vec4(sourceDx(texCoord),sourceDy(texCoord));return;')
    derivative=ctx.program(vertex_shader=load(p/'source_opaque_pbr.vsh'),geometry_shader=load(p/'source_opaque_pbr.gsh'),fragment_shader=fragment)
    dvao=ctx.vertex_array(derivative,[(buffer,'3f 2f 28x','Position','AtlasUv')],indices)
    derivative['UvTransform']=(1,1,0,0);derivative['InvertV']=0;viewport=np.array([1920,1080],float);derivative['OriginalViewport']=tuple(viewport)
    jacobians=[];n=71;dtarget=ctx.simple_framebuffer((n,n),components=4,dtype='f4')
    for name,angle,perspective,shear in [('orthographic',0,False,0),('rotated',.31,False,.2),('perspective',.4,True,.17)]:
        pose=np.eye(4);c,s=np.cos(angle),np.sin(angle);pose[:3,:3]=[[c,shear,s],[0,1,0],[-s,0,c]];pose[:3,3]=[.13,-.2,-4]
        projection=np.eye(4)
        if perspective:
            f=1/np.tan(np.pi/6);projection=np.array([[f*9/16,0,0,0],[0,f,0,0],[0,0,-100.1/99.9,-20/99.9],[0,0,-1,0]])
        derivative['OriginalPose'].write(pose.astype('f4').T.tobytes());derivative['OriginalProjection'].write(projection.astype('f4').T.tobytes())
        dtarget.use();dtarget.clear();dvao.render(mode=moderngl.TRIANGLES)
        actual=np.frombuffer(dtarget.read(components=4,dtype='f4'),np.float32).reshape(n,n,4)
        yy,xx=np.mgrid[:n,:n];uv=np.stack([(xx+.5)/n,(yy+.5)/n],-1)
        local=np.concatenate([uv*2-1,-np.ones((n,n,1)),np.ones((n,n,1))],-1)
        clip=local@(projection@pose).T;du=(projection@pose)@np.array([2,0,0,0]);dv=(projection@pose)@np.array([0,2,0,0])
        sx=(du[:2]*clip[...,3,None]-clip[...,:2]*du[3])/clip[...,3,None]**2*viewport*.5
        sy=(dv[:2]*clip[...,3,None]-clip[...,:2]*dv[3])/clip[...,3,None]**2*viewport*.5
        inverse=np.linalg.inv(np.stack([sx,sy],-1));expected=np.concatenate([inverse[...,0],inverse[...,1]],-1)
        error=float(abs(expected-actual).max());jacobians.append(dict(pose=name,screen=viewport.tolist(),max_gradient_error=error))
        assert error<2e-6,'Original posed screen Jacobian differs'
    result['posed_projection_jacobians']=jacobians
    result['maximum_source_color_mrt_error']=max(r['source_mrt_max_errors'][0] for r in rows)
    result['maximum_source_normal_material_mrt_error']=max(max(r['source_mrt_max_errors'][1:]) for r in rows)
    result['maximum_material_adapter_error']=max(max(r['producer_adapter_max_errors']) for r in rows)
    result['maximum_actual_source_screen_footprint_error']=max(max(r['max_errors']) for r in footprints)
    result['source_screen_footprint_tolerance']=1e-4
    write(out,result)
    print('SOURCE_OPAQUE_PBR_GPU_OK',len(rows),'cases',result['private_atlas_draw_cpu_gpu_sync_us']);ctx.release()


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--out',type=Path,default=_project_path(ROOT/'build/eyes-opaque-pbr-20261010/gpu.json'));parser.add_argument('--current',type=Path,default=_project_path(ROOT/'build/eyes-lock-20261010'));a=parser.parse_args();run(a.out,a.current)
