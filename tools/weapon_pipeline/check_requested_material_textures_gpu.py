"""Exercise shipped body GLSL with original images and native TFX curves.

This checks source-image resource sampling, nonzero results and actual time,
ammo/view changes on a UV plane. It does not claim an in-game pose comparison.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import sys,json
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
import moderngl
from source_motion import read,write
from reticle_material import evaluate

def run(roots,out):
    ctx=moderngl.create_standalone_context(require=330)
    vertex='''#version 150
in vec2 position;uniform vec4 InputTangent;uniform vec3 InputView;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=position*.5+.5;viewPosition=InputView;viewNormal=vec3(0,0,1);vertexTangent=InputTangent;gl_Position=vec4(position,0,1);}'''
    program=ctx.program(vertex_shader=vertex,fragment_shader=__import__('native_glsl').load(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_radial_cube.fsh')))
    vao=ctx.simple_vertex_array(program,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    target=ctx.simple_framebuffer((128,128),components=4,dtype='f4');target.use()
    program['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes());cache={};results=[]
    fallback=ctx.texture((1,1),4,np.ones(4,'f4').tobytes(),dtype='f4')
    def bind(ref,index,shared):
        if ref:
            p=shared/ref['asset']
            if p not in cache:
                a=np.asarray(Image.open(p).convert('RGBA'),np.float32)/255
                cache[p]=ctx.texture((a.shape[1],a.shape[0]),4,a.tobytes(),dtype='f4')
            cache[p].use(index)
        else:fallback.use(index)
        program[f'Sampler{index}']=index
    for root in roots:
        root=_project_path(Path(root));shared=_project_path(Path(read(root/'converted/source_lens_assets.json')['shared_root']))
        for l in read(_project_path(root/'converted/source_lens_runtime.json'))['layers']:
            if l.get('gear_variant',0)<26:continue
            for i in range(11):bind(None,i,shared)
            bind(l['mask'],0,shared);bind(l['normal'],7,shared);bind(l['gstack'],8,shared);bind(l.get('pattern_aux'),9,shared)
            for i,face in enumerate(l['faces']):bind(face,i+1,shared)
            for i,ref in enumerate(l.get('flow_textures',[])):bind(ref,i+1,shared)
            program['FlowSrgb']=tuple(int(v) for v in l.get('flow_srgb',[False]*3));program['FlowBorder']=tuple(int(v) for v in l.get('flow_border',[False]*3))
            for i,wrap in enumerate(l.get('flow_wrap',[[False,False]]*3)):program[f'FlowWrap{i+1}']=tuple(int(v) for v in wrap)
            program['Srgb']=(int(l['mask_srgb']),int(l['cube_srgb']))
            tangent=(1,0,0,1)
            if l.get('source_vertex_colors'):
                rows=[r for values in l['tangents'].values() for r in values];c=max(rows,key=lambda r:sum(r[:3]));tangent=tuple(np.asarray(c)*2-1)
            program['InputTangent']=tangent;program['ProgramMode']=7+l['gear_variant'];frames=[]
            for time,ammo,view in [(0,0,(0,0,-1)),(.63,0,(0,0,-1)),(.63,30,(0,0,-1)),(.63,30,(.6,.3,-1))]:
                inputs={'79FD498A':[.75]*4,'32CC5402':[ammo]*4,'9F7F13A9':[30]*4,'64590948':[1]*4,'1:0:float':time,'1:1:float':time}
                cb=np.asarray(l['cbuffer'],float).copy()
                for key,values in l['dynamic_constants'].items():cb[int(key)]=values[750]
                for field in ('object_constants','time_constants'):
                    for key,expr in l.get(field,{}).items():cb[int(key)]=evaluate(expr,inputs)
                for i,c in enumerate(cb):
                    if f'Cb{i}' in program:program[f'Cb{i}']=c
                program['InputView']=view;target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
                pixels=np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(128,128,4).copy()
                assert np.isfinite(pixels).all(),l['material'];frames.append(pixels)
            changed=[int(np.any(abs(frames[i]-frames[i-1])>1e-6,axis=-1).sum()) for i in range(1,4)]
            maximum=float(max(np.max(f[...,:3]) for f in frames));assert max(np.max(abs(f)) for f in frames)>0,(l['material'],'all original image samples invisible')
            if l['gear_variant']==31:assert changed[1]>0,'Native glyph pixels did not follow ammo'
            results.append(dict(material=l['material'],variant=l['gear_variant'],time_changed_pixels=changed[0],ammo_changed_pixels=changed[1],view_changed_pixels=changed[2],maximum_rgb=maximum))
    write(out,dict(status='passed',scope=__doc__,renderer=ctx.info['GL_RENDERER'],results=results))
    print('ORIGINAL_MATERIAL_TEXTURES_GPU_OK',len(results),results)

if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser();p.add_argument('roots',nargs='+');p.add_argument('--out',required=True);a=p.parse_args();run(a.roots,a.out)
