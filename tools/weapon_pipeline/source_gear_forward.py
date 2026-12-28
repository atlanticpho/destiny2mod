"""Bake the static PlayerGear RGBA term shared by the verified forward shaders.

Only the source dye/detail/coverage expression is baked. View, depth and object
parameters remain in the forward pass. No lighting, AO or invented tint is added.
"""
from pathlib import Path
import numpy as np
from PIL import Image
from source_motion import read


def linear(v):return np.where(v<=.04045,v/12.92,((v+.055)/1.055)**2.4)
def srgb(v):return np.where(v<=.0031308,v*12.92,1.055*np.maximum(v,0)**(1/2.4)-.055)
def sat(v):return np.clip(v,0,1)
def overlay(a,b):return sat(a*sat(b*4)+sat(b-.25))


def sample(image,uv,repeat=False):
    h,w=image.shape[:2];p=uv*np.array([w,h])-.5;b=np.floor(p).astype(int);f=p-b
    def at(x,y):return image[y%h,x%w] if repeat else image[np.clip(y,0,h-1),np.clip(x,0,w-1)]
    a=at(b[...,0],b[...,1])*(1-f[...,0,None])+at(b[...,0]+1,b[...,1])*f[...,0,None]
    c=at(b[...,0],b[...,1]+1)*(1-f[...,0,None])+at(b[...,0]+1,b[...,1]+1)*f[...,0,None]
    return a*(1-f[...,1,None])+c*f[...,1,None]


def shade(albedo,gstack,detail,fields,prefix):
    def tint(worn):
        base=np.array(fields[prefix+('WornAlbedoTint' if worn else 'AlbedoTint')][:3])
        weight=sat(fields[prefix+('WornMaterialParameters' if worn else 'MaterialParams')][0])
        return overlay(base+(overlay(base,detail)-base)*weight,albedo)
    a,b,c,d=fields[prefix+'WearRemap'];wear=sat((gstack[...,3]-.188235298)*1.231884)
    wear=sat(wear*b+a);wear=sat(wear*d+c)[...,None]
    dye=tint(True)*(1-wear)+tint(False)*wear;active=gstack[...,3,None]>=40/255
    rgb=np.where(active,dye,albedo)
    alpha=np.where(active[...,0],1,gstack[...,1])
    return np.concatenate([rgb,alpha[...,None]],axis=-1)


def bake(root,chart,*,normal_decode=None,albedo_tint=None,screen_composite=False):
    root=Path(root);source=root/'source';part=chart['part'];w,h=chart['plate_size']
    if max(w,h)>2048:raise ValueError('Forward gear plate exceeds 2K budget')
    def load(path,srgb_input):
        a=np.asarray(Image.open(path).convert('RGBA'),dtype=float)/255
        if srgb_input:a[...,:3]=linear(a[...,:3])
        return a
    albedo=load(source/'textures'/f"{chart['entity']}_albedo.png",True)
    gs=load(source/'textures'/f"{chart['entity']}_gstack.png",False)
    dyes=sorted(read(source/'dyes.json'),key=lambda r:r['channel'])
    if [r['channel'] for r in dyes]!=['Weapon1','Weapon2','Weapon3']:raise ValueError('Missing source weapon dye set')
    details=[load(source/'textures'/(r['textures'][0]+'.png'),True) for r in dyes]
    detail_normals=[load(source/'textures'/(r['textures'][1]+'.png'),False) for r in dyes] if normal_decode is not None else None
    base_normal=load(source/'textures'/f"{chart['entity']}_normal.png",False) if normal_decode is not None else None
    normal_out=np.zeros((h,w,4),float) if normal_decode is not None else None
    out=np.zeros((h,w,4),float);covered=np.zeros((h,w),bool)
    tint_out=np.zeros((h,w,4),float) if screen_composite else None
    lookup={v:i for i,v in enumerate(part['vertex_indices'])}
    uv=np.asarray(part['uv']);uv1=np.asarray(part['uv1']);slots=np.asarray(part['colour_slots'])
    for tri in part['triangles']:
        ids=[lookup[v] for v in tri];t=uv[ids]*[w,h];t[:,1]=h-t[:,1]
        m=np.vstack((t.T,np.ones(3)))
        if abs(np.linalg.det(m))<1e-8:continue
        low=np.maximum(0,np.floor(t.min(0)).astype(int)-1);high=np.minimum([w,h],np.ceil(t.max(0)).astype(int)+1)
        x0,y0=low;x1,y1=high
        if x1<=x0 or y1<=y0:continue
        yy,xx=np.mgrid[y0:y1,x0:x1];weights=np.einsum('ij,jhw->hwi',np.linalg.inv(m),np.array([xx+.5,yy+.5,np.ones_like(xx)]))
        inside=np.min(weights,axis=-1)>=-1e-6
        if not inside.any():continue
        if not np.allclose(slots[ids],slots[ids[0]],atol=1e-5):raise ValueError('Varying dye slot within forward triangle')
        encoded=slots[ids[0]][:2];slot=(int(round(encoded[0]/.333))-1 if encoded[0]>.1 else int(round(encoded[1]/.333))+2)
        if not 0<=slot<6:raise ValueError('Invalid exported dye slot')
        row=dyes[slot//2];fields=row['fields'];transform=np.asarray(fields['DetailDiffuseTransform'])
        native_uv=part.get('uv1_provenance',{}).get('convention')=='native_d3d'
        detailuv=(weights@uv1[ids])*transform[:2]+transform[2:]
        if not native_uv:detailuv[...,1]=1-detailuv[...,1]
        baseuv=np.stack([(xx+.5)/w,(yy+.5)/h],axis=-1)
        base=sample(albedo,baseuv);stack=sample(gs,baseuv);prefix='Primary' if slot%2==0 else 'Secondary'
        result=shade(base[...,:3],stack,sample(details[slot//2],detailuv,True)[...,:3],fields,prefix)
        if screen_composite:
            # Original 6d0263a1 PS retains its second, unsaturated overlay in
            # the shader. Bake the per-triangle dye selection, not that HDR term.
            result[...,3]=(stack[...,3]>=40/255)
            tint=np.asarray(fields[prefix+'AlbedoTint'],float)
            if np.any(tint[:3]<0) or np.any(tint[:3]>1):raise ValueError('Screen dye tint outside UNORM storage')
            tint_out[y0:y1,x0:x1][inside]=tint
        if albedo_tint is not None:
            result[...,:3]=np.where((stack[...,3]>=40/255)[...,None],result[...,:3]*np.asarray(albedo_tint)[:3],result[...,:3])
        if normal_decode is not None:
            transform=np.asarray(fields['DetailNormalTransform']);detailuv=(weights@uv1[ids])*transform[:2]+transform[2:]
            if not native_uv:detailuv[...,1]=1-detailuv[...,1]
            spec=fields['SpecAaTransform'];detail=sample(detail_normals[slot//2],detailuv,True)[...,:2]*spec[0]+spec[1]
            a,b,c,d=fields[prefix+'WearRemap'];wear=sat((stack[...,3]-.188235298)*1.231884)
            wear=sat(sat(wear*b+a)*d+c)
            amount=sat(fields[prefix+'WornMaterialParameters'][1])*(1-wear)+sat(fields[prefix+'MaterialParams'][1])*wear
            xy=sample(base_normal,baseuv)[...,:2]*normal_decode[0]+normal_decode[1]
            xy+=detail*amount[...,None]*(stack[...,3]>=40/255)[...,None]
            z=np.sqrt(np.maximum(0,1-np.sum(xy*xy,axis=-1)));n=np.concatenate([xy,z[...,None]],axis=-1)
            n/=np.maximum(np.linalg.norm(n,axis=-1,keepdims=True),1e-20)
            encoded=np.concatenate([n*.5+.5,np.ones(n.shape[:2]+(1,))],axis=-1)
            normal_out[y0:y1,x0:x1][inside]=encoded[inside]
        region=out[y0:y1,x0:x1];region[inside]=result[inside]
        covered[y0:y1,x0:x1]|=inside
    # A one-texel gutter prevents bilinear sampling of uncovered triangle borders.
    def gutter(values):
        valid=covered.copy()
        for _ in range(2):
            expanded=values.copy();count=np.zeros((h,w),float);total=np.zeros_like(values)
            for dy,dx in ((-1,0),(1,0),(0,-1),(0,1)):
                v=np.roll(valid,(dy,dx),(0,1));a=np.roll(values,(dy,dx),(0,1))
                if dy>0:v[:dy]=False
                if dy<0:v[dy:]=False
                if dx>0:v[:,:dx]=False
                if dx<0:v[:,dx:]=False
                count+=v;total+=a*v[...,None]
            fill=~valid&(count>0);expanded[fill]=total[fill]/count[fill,None];values=expanded;valid|=fill
        return values
    out=gutter(out)
    out[...,:3]=srgb(out[...,:3]);path=root/'converted/forward_gear'/f"{chart['entity']}_{part['index']}{'_screen' if screen_composite else ''}.png"
    path.parent.mkdir(parents=True,exist_ok=True);Image.fromarray(np.uint8(np.round(sat(out)*255))).save(path)
    if screen_composite:
        tint_out=gutter(tint_out);tint_out[...,:3]=srgb(tint_out[...,:3]);tint_path=path.with_stem(path.stem+'_tint')
        Image.fromarray(np.uint8(np.round(sat(tint_out)*255))).save(tint_path)
        return path,tint_path
    if normal_out is None:return path
    normal_path=path.with_stem(path.stem+'_normal')
    Image.fromarray(np.uint8(np.round(sat(gutter(normal_out))*255))).save(normal_path)
    return path,normal_path
