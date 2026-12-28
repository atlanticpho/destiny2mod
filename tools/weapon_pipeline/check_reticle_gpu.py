"""Compile the shipped shaders and compare GPU pixels with source material math.

Tests linear-space sampling, atlas rectangles, tint, source curve and blending.
Not a Minecraft client/optical placement acceptance test.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
import sys
import struct
from source_motion import read,write,sha
from reticle_material import evaluate,shade

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
import moderngl
import numpy as np
from PIL import Image


def run(manifests,output):
    shaders=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core')
    vertex=(shaders/'d2_reticle_mask.vsh').read_text();fragment=(shaders/'d2_reticle_mask.fsh').read_text()
    ctx=moderngl.create_standalone_context(require=330)
    program=ctx.program(vertex_shader=vertex,fragment_shader=fragment)
    identity=struct.pack('16f',1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1)
    for key in ('ModelViewMat','ProjMat'):program[key].write(identity)
    program['Sampler0'].value=0
    w,h=17,13;target=ctx.texture((w,h),4,dtype='f4');fbo=ctx.framebuffer([target]);fbo.use()
    ctx.viewport=(0,0,w,h);ctx.enable(moderngl.BLEND);ctx.blend_func=(moderngl.ONE,moderngl.ONE_MINUS_SRC_ALPHA)
    background=np.array([.1,.2,.3,1]);tint=np.array([1,.8,.6,.75]);program['LayerColor'].value=tuple(tint)
    cases=[];resources=set()
    for path in manifests:
        report=read(path)
        for surface in report['surfaces']:
            if surface['decoded_material']['status']!='decoded':continue
            p=surface['decoded_material']['recipe'];resources.add(p['texture'])
            reference=next(t for t in surface['textures'] if t['texture']==p['texture'])
            source=np.array(Image.open(_project_path(Path(report['shared_root']))/reference['asset']).convert('RGBA'))
            th,tw=source.shape[:2];texture=ctx.texture((tw,th),4,source.tobytes());texture.use(0)
            linear=source.astype(np.float64)/255
            if p['srgb']:linear[...,:3]=np.where(linear[...,:3]<=.04045,linear[...,:3]/12.92,((linear[...,:3]+.055)/1.055)**2.4)
            program['RedTint'].value=tuple(p['red_tint']);program['GreenTint'].value=tuple(p['green_tint'])
            program['Parameters'].value=(p['opacity'],p['gain'],float(p['srgb']),1)
            flow=p['program']=='d2_reticle_rgb_flow_v1'
            weighted=p['program']=='d2_reticle_rgb_weighted_v1'
            program['AffineMode'].value=3 if weighted else 2 if flow else float(p['program']=='d2_reticle_rgb_affine_v1')
            program['BlueTint'].value=tuple(p.get('blue_tint',[0,0,0]))
            program['AlphaWeights'].value=tuple(p.get('alpha_weights',[0,0,1]))
            program['Affine'].value=tuple(p.get('affine',[0,0,0,1]))
            flow_image=None;flow_texture=None
            if flow:
                resources.add(p['flow_texture'])
                reference=next(t for t in surface['textures'] if t['texture']==p['flow_texture'])
                raw=np.array(Image.open(_project_path(Path(report['shared_root']))/reference['asset']).convert('RGBA'))
                flow_texture=ctx.texture((raw.shape[1],raw.shape[0]),4,raw.tobytes());flow_texture.use(1);program['Sampler1']=1
                flow_image=raw.astype(float)/255
                if p['flow_srgb']:flow_image[...,:3]=np.where(flow_image[...,:3]<=.04045,flow_image[...,:3]/12.92,((flow_image[...,:3]+.055)/1.055)**2.4)
                program['FlowTint']=tuple(p['flow_color']);program['FlowInfo']=(float(p['flow_srgb']),*map(float,p['flow_wrap']))
            for uv in ((0,0,1,1),(.2,.25,.7,.8)):
                u0,v0,u1,v1=uv
                vertices=np.array([[-1,-1,0,u0,v0],[1,-1,0,u1,v0],[-1,1,0,u0,v1],[1,1,0,u1,v1]],dtype='f4')
                vbo=ctx.buffer(vertices.tobytes());vao=ctx.vertex_array(program,[(vbo,'3f 2f','Position','UV0')])
                for aim,seconds,motion in ([(a,t,m) for a in (.98,.995,1) for t,m in ((0,0),(.3,.5),(2,1))] if flow else [(a,0,0) for a in (.98,.995,1)]):
                    control=evaluate(p['control'],{'79FD498A':[aim]*4,**({'97394C37':[1]*4} if p.get('arrow_load_input') else {})});program['Control'].value=tuple(control)
                    parameters=None
                    if flow:
                        parameters=[r[:] for r in p['flow_parameters']]
                        for k,e in p['dynamic_parameters'].items():parameters[int(k)-7]=evaluate(e,{'79FD498A':[aim]*4,'0E36F79F':[motion]*4,'1:0:float':seconds})
                        for k,row in enumerate(parameters):program[f'FlowCb{k+7}']=row
                    fbo.clear(*background);vao.render(mode=moderngl.TRIANGLE_STRIP)
                    actual=np.frombuffer(fbo.read(components=4,dtype='f4'),dtype=np.float32).reshape(h,w,4)
                    expected=np.empty_like(actual)
                    for y in range(h):
                        for x in range(w):
                            px=(u0+(x+.5)/w*(u1-u0))*tw-.5;py=(v0+(y+.5)/h*(v1-v0))*th-.5
                            ix=int(np.floor(px));iy=int(np.floor(py));fx=px-ix;fy=py-iy
                            tex=lambda dx,dy:linear[min(th-1,max(0,iy+dy)),min(tw-1,max(0,ix+dx))]
                            sample=(tex(0,0)*(1-fx)+tex(1,0)*fx)*(1-fy)+(tex(0,1)*(1-fx)+tex(1,1)*fx)*fy
                            kwargs={}
                            if flow:
                                from source_gear_forward import sample as bilinear
                                if len(set(p['flow_wrap']))!=1:raise ValueError('Test fixture requires matching wrap axes')
                                coord=np.array([u0+(x+.5)/w*(u1-u0),v0+(y+.5)/h*(v1-v0)])
                                samples=[]
                                for channel,k in enumerate((1,4,7)):
                                    rows=parameters[k:k+2]
                                    transformed=np.array([np.dot(row[:2],coord)+row[2] for row in rows])
                                    samples.append(bilinear(flow_image,transformed,bool(p['flow_wrap'][0]))[channel])
                                kwargs=dict(flow_samples=samples,flow_parameters=parameters)
                            color=np.array(shade(p,sample,control,4,1,[0,0,1,0,1],**kwargs))
                            color[:3]*=tint[:3]*tint[3];color[3]*=tint[3]
                            expected[y,x]=color+background*(1-color[3])
                    error=float(np.abs(actual-expected).max())
                    if error>0.0001:raise AssertionError(f'GPU/source mismatch {surface["material"]}: {error}')
                    cases.append(dict(material=surface['material'],aim=aim,uv=uv,time=seconds,motion=motion,max_error=error))
                vao.release();vbo.release()
            texture.release()
            if flow_texture is not None:flow_texture.release()
    if not cases:raise ValueError('No decoded materials tested')
    write(output,dict(cases=cases,case_count=len(cases),shared_textures=len(resources),
        vertex_sha256=sha(vertex.encode()),fragment_sha256=sha(fragment.encode()),
        renderer=ctx.info['GL_RENDERER'],client_visual_verified=False))
    program.release();fbo.release();target.release();ctx.release()
    print(f'{len(cases)} GPU/source comparisons passed; {len(resources)} shared texture(s); max error {max(c["max_error"] for c in cases):.8f}')


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('manifests',type=Path,nargs='+')
    parser.add_argument('--output',type=Path,required=True);args=parser.parse_args();run(args.manifests,args.output)
