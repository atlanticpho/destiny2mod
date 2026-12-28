"""Project source UV paint regions onto cube faces without part-average recolouring.

Output is albedo, not baked scene illumination. Source triangles are only used
by this offline rasterizer; runtime meshes remain cuboids.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,math
import numpy as np
from PIL import Image,ImageFilter
from source_colors import read,mesh_path,Albedo,srgb,ROOT

OUT=_project_path(ROOT/'art/firing_range/runtime_v3/surfaces');OUT.mkdir(parents=True,exist_ok=True)
audit=[]
FACES={'north':(0,1,2,-1,True),'south':(0,1,2,1,False),'east':(2,1,0,1,True),'west':(2,1,0,-1,False),'up':(0,2,1,1,False),'down':(0,2,1,-1,False)}

def bake(tag,name,size,transform,parts=None,density=32,faces=None):
    source=read(mesh_path(tag));rows=[]
    for i,p in enumerate(source['parts']):
        if parts is not None and i not in parts:continue
        try:shader=Albedo(p['material'])
        except ValueError as e:
            audit.append({'mesh':tag,'part':i,'omitted_overlay':str(e)});continue
        positions=np.array(p['positions']);xyz=transform(positions);uv=np.array(p['uv']);uv[:,1]=1-uv[:,1]
        ids={v:j for j,v in enumerate(p['vertex_indices'])};tris=np.array([[ids[v] for v in t] for t in p['triangles']])
        rows.append((p,xyz,positions,uv,tris,shader))
    lo=np.min([r[1].min(0) for r in rows],0);hi=np.max([r[1].max(0) for r in rows],0)
    for face,(u,v,d,sign,mirror) in FACES.items():
        if faces is not None and face not in faces:continue
        if name=='terminal' and face not in ['north','south']:continue
        w,h=round(size[u]*density),round(size[v]*density);depth=np.full((h,w),-np.inf);rgb=np.zeros((h,w,3))
        for p,xyz,positions,uv,tris,shader in rows:
            projected=(xyz-lo)/(hi-lo+1e-10);px=projected[:,u]*w;py=(1-projected[:,v])*h
            if mirror:px=w-px
            for tri in tris:
                points=np.column_stack([px[tri],py[tri]])
                mat=np.column_stack([points[1]-points[0],points[2]-points[0]])
                if abs(np.linalg.det(mat))<1e-7:continue
                x0,y0=np.maximum(np.floor(points.min(0)).astype(int),0);x1,y1=np.minimum(np.ceil(points.max(0)).astype(int),[w,h])
                if x0>=x1 or y0>=y1:continue
                x,y=np.meshgrid(np.arange(x0,x1)+.5,np.arange(y0,y1)+.5)
                ab=(np.column_stack([x.ravel(),y.ravel()])-points[0])@np.linalg.inv(mat).T
                weights=np.column_stack([1-ab.sum(1),ab]);z=weights@xyz[tri,d]*sign
                target=depth[y0:y1,x0:x1];mask=(weights.min(1)>=-1e-6)&(z>target.ravel())
                if not mask.any():continue
                iy,ix=np.where(mask.reshape(target.shape));selected=weights[mask]
                colour=srgb(shader(selected@uv[tri],selected@positions[tri]))*255
                rgb[y0+iy,x0+ix]=colour;depth[y0+iy,x0+ix]=z[mask]
        missing=~np.isfinite(depth)
        if missing.all():raise ValueError((name,face,'empty projection'))
        # Extend nearest painted edge only into chamfer/cutout pixels; cube
        # silhouette handles those holes. Never introduce unpainted gray gaps.
        while missing.any():
            for axis,step in [(0,1),(0,-1),(1,1),(1,-1)]:
                available=np.roll(~missing,step,axis);available[0 if step==1 else -1,:]=False if axis==0 else available[0 if step==1 else -1,:]
                if axis==1:available[:,0 if step==1 else -1]=False
                mask=missing&available;rgb[mask]=np.roll(rgb,step,axis)[mask];missing[mask]=False
        result=Image.fromarray(np.rint(np.clip(rgb,0,255)).astype('uint8'))
        if name=='floor':result=Image.blend(result,result.filter(ImageFilter.GaussianBlur(1.1)),.75)
        result.save(OUT/f'{name}_{face}.png')
        audit.append({'mesh':tag,'surface':name+'_'+face,'size':[w,h],'source_parts':[r[0]['material'] for r in rows],'unrecentered':True})
    print(name,'projected',flush=True)

def main():
    c=math.cos(math.radians(15));s=math.sin(math.radians(15))
    bake('80B03618','terminal',(.75,.5,.09375),lambda p:np.column_stack([-p[:,1],-s*p[:,0]+c*p[:,2],-c*p[:,0]-s*p[:,2]]),[3],512)
    bake('80B02B83','equipment',(6,3,4),lambda p:p[:,[1,2,0]])
    bake('80B02ED5','storage',(4,2,2),lambda p:p[:,[0,2,1]])
    for i,tag in enumerate(['80B02C7A','80B02C84','80B02E37'],1):bake(tag,'equipment_style'+str(i),(6,3,4),lambda p:p[:,[1,2,0]])
    bake('80B03079','storage_style1',(4,2,2),lambda p:p[:,[0,2,1]])
    bake('80B02A52','wall',(4,16,.67),lambda p:p[:,[1,2,0]],faces=['north','south'])
    bake('80B02B96','floor',(4,.256,4),lambda p:p[:,[0,2,1]],faces=['up'])
    (OUT/'audit.json').write_text(json.dumps(audit,indent=2))

if __name__=='__main__':main()
