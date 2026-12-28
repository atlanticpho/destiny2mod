"""Bake source-material patches to reusable 32px tiles, preserving reviewed hues.

Samples real source triangle UV interiors through the audited albedo program.
No random noise, drawn bevel outlines, or source normal maps used as albedo.
"""
import json,hashlib
import numpy as np
from PIL import Image,ImageDraw
from source_colors import Albedo,OUT,read,mesh_path,srgb,linear

def choose_patch(part):
    pos=np.array(part['positions']);uv=np.array(part['uv']);uv[:,1]=1-uv[:,1]
    ids={v:i for i,v in enumerate(part['vertex_indices'])}
    tris=np.array([[ids[v] for v in t] for t in part['triangles']])
    p=pos[tris];t=uv[tris];centres=t.mean(axis=1)
    area=np.linalg.norm(np.cross(p[:,1]-p[:,0],p[:,2]-p[:,0]),axis=1)/2
    e=np.roll(t,-1,axis=1)-t
    d=centres[:,None,:]-t
    dist=np.abs(e[:,:,0]*d[:,:,1]-e[:,:,1]*d[:,:,0])/np.maximum(np.linalg.norm(e,axis=2),1e-10)
    radius=dist.min(axis=1)
    score=area*np.minimum(radius,.3)
    # Stay within a single UV triangle so a material-selector boundary or
    # unrelated atlas island can't accidentally leak into the tile.
    i=int(np.argmax(score));half=min(.3,float(radius[i])*.65)
    if half<1e-5:raise ValueError('No usable source UV interior')
    return centres[i],half,p[i].mean(axis=0),int(i)

def periodic(tile):
    # Blend only three edge pixels. Opposite edge pixels agree exactly, and
    # the interior source wear remains unchanged (no mirrored noise synthesis).
    a=tile.copy()
    for axis in [0,1]:
        a=np.swapaxes(a,0,axis)
        for i,w in [(0,.5),(1,.25),(2,.08)]:
            l=a[i].copy();r=a[-1-i].copy()
            a[i]=l*(1-w)+r*w;a[-1-i]=r*(1-w)+l*w
        a=np.swapaxes(a,0,axis)
    return a

def floor_detail(detail,part):
    """Keep broad source wear; suppress speckle that aliases at 32px/block.

    Periodic convolution preserves repeatability. No invented scratches,
    panel borders or baked lighting are added to the source colour field.
    """
    weights=np.exp(-np.arange(-4,5,dtype=float)**2/(2*1.6**2))
    weights/=weights.sum()
    broad=detail.copy()
    for axis in (0,1):
        broad=sum(w*np.roll(broad,i,axis=axis) for i,w in zip(range(-4,5),weights))
    quiet=.75*broad+.12*(detail-broad)
    quiet-=quiet.mean(axis=(0,1))
    limit=6 if part==0 else 3
    return np.clip(quiet,-limit,limit)

def main():
    bindings=read(OUT/'source_color_bindings.json');folder=OUT/'surface_tiles';folder.mkdir(exist_ok=True)
    report={'method':'Source UV triangle interior -> audited opaque shader -> 4x supersampling -> 32px tile. Recenter on approved source-part colour; bound deviations to 28 RGB levels; blend opposite 3-pixel strips for periodic reuse. Not a full triangle UV transfer.','tiles':{}}
    for key,row in bindings['palette'].items():
        part=read(mesh_path(row['mesh']))['parts'][row['part']]
        center,half,position,tri=choose_patch(part);shader=Albedo(row['material'])
        grid=(np.arange(128)+.5)/128*2-1
        u,v=np.meshgrid(grid,grid);uv=np.column_stack([center[0]+u.ravel()*half,center[1]+v.ravel()*half])
        rgb=shader(uv,np.tile(position,(len(uv),1))).reshape(32,4,32,4,3).mean(axis=(1,3))
        pixels=srgb(rgb)*255
        # The approved hue is sourced from the whole part; the patch supplies
        # local variation only. Do not replace it with one atypical paint chip.
        detail=pixels-pixels.mean(axis=(0,1));detail=np.clip(detail,-28,28)
        treatment=None
        if row['mesh']=='80B02B96':
            detail=floor_detail(detail,row['part'])
            treatment={'method':'Periodic low-pass of source colour variation; 75% broad wear and 12% residual grain; no added outlines or scratches','sigma_px':1.6,'max_rgb_deviation':6 if row['part']==0 else 3}
        tile=periodic(np.clip(np.array(row['srgb'])+detail,0,255))
        tile=np.rint(tile).astype(np.uint8);path=folder/f'{key}.png';Image.fromarray(tile).save(path)
        report['tiles'][key]={'mesh':row['mesh'],'part':row['part'],'material':row['material'],'source_triangle':tri,'uv_center':center.tolist(),'uv_half_extent':half,'source_texture_slots':sorted(shader.used),'size':[32,32],'unique_colours':int(len(np.unique(tile.reshape(-1,3),axis=0))),'sha256':hashlib.sha256(path.read_bytes()).hexdigest(),'file':f'surface_tiles/{key}.png'}
        if treatment:report['tiles'][key]['surface_adaptation']=treatment
        print(key,report['tiles'][key]['unique_colours'],flush=True)
    (OUT/'surface_texture_manifest.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
    keys=list(report['tiles']);sheet=Image.new('RGB',(1100,((len(keys)+5)//6)*160),(30,34,38));draw=ImageDraw.Draw(sheet)
    for i,key in enumerate(keys):
        x=(i%6)*182;y=(i//6)*160
        sheet.paste(Image.open(folder/f'{key}.png').resize((128,128),Image.Resampling.NEAREST),(x,y))
        draw.text((x,y+132),key.removeprefix('src_'),fill=(224,224,224))
    sheet.save(OUT/'preview/16-source-texture-tiles.png')

if __name__=='__main__':main()
