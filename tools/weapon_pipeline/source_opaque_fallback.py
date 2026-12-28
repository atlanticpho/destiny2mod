"""Bake owned special opaque programs for views without their live render pass.

This is a frozen material snapshot, not native view/time/lighting parity. The
same proven production shader computes base/emission/normal/material terms from
its original textures and exported constants. Geometry and atlas UVs are kept.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import hashlib
import json
import re
import shutil
import sys
import os
from importlib.metadata import version
from pathlib import Path
import numpy as np
from PIL import Image
from source_motion import write, sha

REPO=_project_path(Path(__file__)).resolve().parents[2]
SUFFIXES=('', '_n', '_s', '_r', '_m', '_i', '_emission')
VERSION=4

def read(path,default=None):
    return json.loads(_project_path(Path(path)).read_text(encoding='utf-8-sig')) if _project_path(Path(path)).exists() else default


def srgb(value):
    value=np.maximum(value,0)
    return np.where(value<=.0031308,value*12.92,1.055*value**(1/2.4)-.055)


def pack_outputs(outputs,coverage=None):
    """Encode the production source MRTs without changing their material data."""
    base,emission,normal,material=outputs
    a=np.rint(np.clip(base[...,3],0,1)*255).astype('uint8')
    if coverage is not None:a=np.minimum(a,np.asarray(coverage,dtype='uint8'))
    def rgba(rgb,alpha=a):
        result=np.empty((*a.shape,4),'uint8')
        result[...,:3]=np.rint(np.clip(rgb,0,1)*255).astype('uint8');result[...,3]=alpha
        return Image.fromarray(result)
    e=emission[...,:3];ergb=srgb(e/np.maximum(1,np.max(e,axis=2,keepdims=True)))
    n=normal[...,:3].copy();n[...,2]=1
    smooth=np.clip(material[...,0],0,1);metal=np.clip(material[...,1],0,1)
    spec=np.stack([smooth,np.where(metal>=.5,1.,10/255),np.zeros_like(smooth)],axis=2)
    return dict(color=rgba(srgb(base[...,:3])),n=rgba(n),
                s=rgba(spec,np.where(np.max(e,axis=2)>0,np.maximum(1,np.rint(np.clip(np.max(e,axis=2),0,1)*254)),255).astype('uint8')),
                r=rgba(np.repeat((1-smooth)[...,None],3,axis=2)),
                m=rgba(np.repeat(metal[...,None],3,axis=2)),
                i=rgba(np.stack([material[...,2],metal,material[...,3]],axis=2),np.where(a>0,255,0).astype('uint8')),
                emission=rgba(ergb,np.where(np.any(ergb>1/255,axis=2),a,0)))


class Baker:
    def __init__(self,shared):
        package_path=os.environ.get('DESTINY2_SOURCE_OPAQUE_PYTHON')
        if package_path:
            package_path=Path(package_path).resolve()
            if not package_path.is_dir():raise FileNotFoundError(package_path)
            sys.path.insert(0,str(package_path))
        import moderngl
        from native_glsl import load
        self.dependencies=dict(moderngl=version('moderngl'),glcontext=version('glcontext'),
                               package_path=str(package_path) if package_path else None,
                               python=sys.version.split()[0])
        self.gl=moderngl;self.ctx=moderngl.create_standalone_context(require=330)
        self.shared=_project_path(Path(shared));self.inputs={}
        fragment=load(_project_path(REPO/'src/main/resources/assets/minecraft/shaders/core/d2_lens_radial_cube.fsh'))
        self.shader_hash=sha(fragment.encode())
        fragment=fragment.replace('vec4 sourceOpaque(', 'uniform int BakeChannel;\nvec4 sourceOpaque(',1)
        marker='    // Compare the exact producer MRTs; production below also consumes these.'
        if fragment.count(marker)!=1:raise ValueError('Source opaque GBuffer producer contract changed')
        fragment=fragment.replace(marker,'''    if(BakeChannel==0)return vec4(gbufferColor,1);
    if(BakeChannel==1)return vec4(gbufferColor*nativeGbufferEmission(emissionParameter),1);
    if(BakeChannel==2)return vec4(normalize(N)*.5+.5,1);
    if(BakeChannel==3)return vec4(smoothness,metal,code,emissionParameter);
'''+marker,1)
        vertex='''#version 150
in vec2 position;in vec2 bakeUv;in vec4 bakeColor;uniform int BakeMeshInput;
uniform vec4 UvRect;out vec2 texCoord;out vec3 viewPosition;
out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=BakeMeshInput!=0?bakeUv:(position*.5+.5)*UvRect.zw+UvRect.xy;
viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);
vertexTangent=BakeMeshInput!=0?bakeColor*2.0-1.0:vec4(1,0,0,1);
gl_Position=vec4(position,0,1);}'''
        self.program=self.ctx.program(vertex_shader=vertex,fragment_shader=fragment)
        self.buffer=self.ctx.buffer(np.array([[x,y,0,0,1,.5,.5,1] for x,y in ((-1,-1),(1,-1),(-1,1),(1,1))],'f4').tobytes())
        self.vao=self.ctx.vertex_array(self.program,[(self.buffer,'2f 2f 4f','position','bakeUv','bakeColor')])

    def uniform(self,name,value):
        if name not in self.program:return
        if isinstance(value,np.ndarray) and value.shape==(4,4):self.program[name].write(value.astype('f4').tobytes())
        else:self.program[name].value=tuple(value) if isinstance(value,(list,tuple,np.ndarray)) else value

    def texture(self,slot,row,owned):
        if row:
            levels=row.get('mips') or [row]
            images=[]
            for mip in levels:
                namespace,path=mip['texture'].split(':',1)
                file=self.shared/'assets'/namespace/'textures'/(path+'.png')
                images.append(Image.open(file).convert('RGBA'))
                self.inputs[str(file)]=sha(file.read_bytes())
            tex=self.ctx.texture(images[0].size,4,images[0].tobytes())
            if len(images)>1:
                tex.build_mipmaps(max_level=len(images)-1)
                for i,image in enumerate(images[1:],1):tex.write(image.tobytes(),level=i)
            for image in images:image.close()
        else:
            # Only unused uniforms are supplied a neutral binding. Every consumed
            # material input below is required by its exported profile.
            tex=self.ctx.texture((1,1),4,bytes([0,0,0,255]))
        tex.use(slot);self.uniform('Sampler'+str(slot),slot);owned.append(tex)

    def draw(self,layer,chart,vertices=None):
        owned=[];gl=self.program
        for i in range(12):self.texture(i,None,owned)
        for slot,key in ((0,'mask'),(7,'normal'),(8,'gstack'),(9,'pattern_aux')):
            if layer.get(key):self.texture(slot,layer[key],owned)
        for i,row in enumerate(layer.get('faces',[]),1):self.texture(i,row,owned)
        for i,row in enumerate(layer.get('flow_textures',[]),1):self.texture(i,row,owned)
        self.uniform('ProgramMode',float(7+layer['gear_variant']))
        self.uniform('Srgb',(float(layer['mask_srgb']),float(layer['cube_srgb'])))
        self.uniform('CameraToWorld',np.eye(4,dtype='f4'))
        self.uniform('FlowSrgb',[float(x) for x in layer.get('flow_srgb',[0,0,0])])
        self.uniform('FlowBorder',[float(x) for x in layer.get('flow_border',[0,0,0])])
        for name,key in [('MaskLod','mask_lod'),('AuxLod','aux_lod'),('CubeLod','cube_lod')]:self.uniform(name,layer.get(key,[0,0,0,0]))
        for i in range(3):
            self.uniform('FlowWrap'+str(i+1),[float(x) for x in layer.get('flow_wrap',[[0,0]]*3)[i]])
            self.uniform('FlowLod'+str(i+1),layer.get('flow_lod',[[0]*4]*3)[i])
        if layer.get('pattern_wrap'):self.uniform('FlowWrap1',[float(x) for x in layer['pattern_wrap']])
        cb=np.asarray(layer['cbuffer'],'f4').copy()
        for key,curve in layer.get('dynamic_constants',{}).items():cb[int(key)]=curve[0]
        for key,curve in layer.get('rounds_loaded_constants',{}).items():cb[int(key)]=curve[0]
        for i,row in enumerate(cb):self.uniform('Cb'+str(i),row)
        x,y,w,h=chart['rect'];cx,cy,cw,ch=chart['crop'];pw,ph=chart['plate_size']
        # Chart crop Y is bottom-origin; original pixel programs sample top-origin.
        # Readback row 0 becomes PNG row 0, without a second image flip.
        self.uniform('UvRect',(cx/pw,1-(cy+ch)/ph,cw/pw,ch/ph))
        self.uniform('BakeMeshInput',int(vertices is not None))
        buffer=vao=None
        if vertices is not None:
            vertices=np.asarray(vertices,dtype='f4')
            if vertices.ndim!=2 or vertices.shape[1]!=8 or len(vertices)%3:
                raise ValueError('Source opaque factory mesh requires UV/colour triangles')
            buffer=self.ctx.buffer(vertices.tobytes())
            vao=self.ctx.vertex_array(self.program,[(buffer,'2f 2f 4f','position','bakeUv','bakeColor')])
        target=self.ctx.simple_framebuffer((w,h),components=4,dtype='f4');target.use()
        outputs=[]
        for channel in range(4):
            self.uniform('BakeChannel',channel);target.clear(0,0,0,0)
            (vao or self.vao).render(mode=self.gl.TRIANGLES if vertices is not None else self.gl.TRIANGLE_STRIP)
            value=np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(h,w,4).copy()
            if not np.isfinite(value).all():raise ValueError('Nonfinite source fallback '+layer['material'])
            outputs.append(value)
        target.release()
        if vao is not None:vao.release();buffer.release()
        for texture in owned:texture.release()
        return outputs,sha(cb.tobytes())

    def close(self):
        self.vao.release();self.buffer.release();self.program.release();self.ctx.release()


def build(root,slug,directory=None,*,runtime_directory=None):
    root=_project_path(Path(root));runtime=read(_project_path(root/'converted/source_lens_runtime.json'),{})
    layers={l['material']:l for l in runtime.get('layers',[]) if l.get('source_opaque')}
    if not layers:return dict(status='not_required')
    from source_art_regions import selected_charts
    runtime_directory=_project_path(Path(runtime_directory)) if runtime_directory else _project_path(root/'converted/first_person')
    live=runtime_directory/'textures/gun/uv'
    dest=_project_path(Path(directory)) if directory else live;dest.mkdir(parents=True,exist_ok=True)
    atlas={s:np.array(Image.open(live/f'{slug}{s}.png').convert('RGBA')) for s in SUFFIXES}
    plan=read(_project_path(root/'converted/material_plan.json'));rows=[]
    geometry_paths=[runtime_directory/'geo_models/gun'/(slug+'_geo.json'),
                    root/'converted/geo_models/gun'/(slug+'_geo.json')]
    geometry=next((read(path) for path in geometry_paths if path.exists()),None)
    if geometry is None:raise ValueError('Source opaque fallback has no current geometry')
    from source_opaque_density import mesh_vertices
    baker=Baker(read(_project_path(root/'converted/source_lens_assets.json'))['shared_root'])
    try:
        for chart in selected_charts(root,plan['charts']):
            layer=layers.get(chart['part']['material'])
            if not layer:continue
            if chart['rect'][2:]!=chart['crop'][2:]:raise ValueError('Source opaque snapshot would be downsampled')
            vertices=mesh_vertices(chart,plan,geometry,layer)
            x,y,w,h=chart['rect'];(base,emission,normal,material),cbhash=baker.draw(layer,chart,vertices=vertices)
            a=np.rint(np.clip(base[...,3],0,1)*255).astype('uint8')
            packed=pack_outputs((base,emission,normal,material),a)
            gutter=plan.get('gutter',4)
            for key,suffix in dict(color='',n='_n',s='_s',r='_r',m='_m',i='_i',emission='_emission').items():
                tile=np.asarray(packed[key])
                atlas[suffix][y-gutter:y+h+gutter,x-gutter:x+w+gutter]=np.pad(tile,((gutter,gutter),(gutter,gutter),(0,0)),mode='edge')
                packed[key].close()
            e=emission[...,:3]
            source=_project_path(root/'source/lens_effects/materials'/f'{layer["material"]}_Pixel.bin')
            rows.append(dict(material=layer['material'],variant=layer['gear_variant'],rect=chart['rect'],
                source_pixel_sha256=sha(source.read_bytes()),constant_snapshot_sha256=cbhash,
                covered_pixels=int(np.count_nonzero(a)),emissive_pixels=int(np.count_nonzero(a*(np.max(e,axis=2)>0))),
                max_deferred_emission=float(e.max()),source_crop=chart['crop'],runtime_crop=[w,h],source_pixels_resampled=False,
                coverage_source='actual source mesh triangles and production source discard',
                color_contract='native o0; _i.R material code, G metal, B original o2.y; E reconstructed by original deferred consumer',
                smoothness_contract='_s.R=s; _r=1-s'))
        # The primary atlas owns both ordinary charts and these static source
        # snapshots. Runtime layer ownership selects the live pass per mesh.
        for suffix,value in atlas.items():Image.fromarray(value).save(dest/f'{slug}{suffix}.png',optimize=True)
        manifest=read(live/f'{slug}.dye.json',{})
        if manifest:
            manifest=copy.deepcopy(manifest)
            manifest['output_encoding']='native_gbuffer_o0_o2_v1'
            manifest['source_opaque_density']=dict(texel_density='source_crop_1_to_1',layers=rows)
            manifest['source_hash']=sha(json.dumps({k:v for k,v in manifest.items() if k!='source_hash'},sort_keys=True).encode())
            write(dest/f'{slug}.dye.json',manifest)
        # Ordinary shell charts are carried through this atlas unchanged. Their
        # view producer therefore still runs in inspect/fixed/third-person draws.
        view=read(live/f'{slug}.view.json',{})
        if view:
            write(dest/f'{slug}.view.json',view)
            if dest.resolve()!=live.resolve():
                for key in ('mask','raw_color'):
                    reference=view.get(key)
                    if reference:
                        name=reference.rsplit('/',1)[-1]
                        shutil.copy2(live/name,dest/name)
        from source_surface_emission import bind
        surface=live/f'{slug}.surface.json'
        if dest.resolve()!=live.resolve() and surface.exists():shutil.copy2(surface,dest/surface.name)
        emission_binding=bind(dest,slug)
        result=dict(schema=1,producer='weapon_pipeline.source_opaque_fallback',version=VERSION,
            texture=f'destiny2_gunpack:textures/gun/uv/{slug}.png',merged_into_main=True,
            width=plan['width'],height=plan['height'],source_inventory_hash=int(slug.removeprefix('weapon_')),
            layers=rows,source_shader_sha256=baker.shader_hash,inputs=baker.inputs,
            dependencies=baker.dependencies,
            state=dict(aim=0,rounds_loaded=0,constants='exported source dynamic input snapshot 0',
                view='normal-incidence tangent frame; frozen reflection, no dynamic parallax'),
            limitations=['Static source material terms; no live time/object/charge inputs in unsupported views',
                'MC lighting; compatibility emission PNG alone uses LDR hue-preserving HDR compression; not native scene lighting parity'],
            emission_binding=emission_binding)
        write(dest/f'{slug}.opaque_fallback.json',result)
        return result
    finally:baker.close()


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True);p.add_argument('--output',type=Path)
    a=p.parse_args();print(json.dumps(build(a.root,a.weapon,a.output),ensure_ascii=False))
