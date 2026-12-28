"""Transfer the complete source panel's front/back UV layout, not a repeat tile."""
import math,json
import numpy as np
from PIL import Image
from source_colors import OUT,read,mesh_path,Albedo,srgb

def main():
    part=read(mesh_path('80B03618'))['parts'][3]
    pos=np.array(part['positions']);uv=np.array(part['uv']);uv[:,1]=1-uv[:,1]
    c=math.cos(math.radians(15));s=math.sin(math.radians(15))
    plane=np.column_stack([-pos[:,1],c*pos[:,0]+s*pos[:,2],-s*pos[:,0]+c*pos[:,2]])
    ids={v:i for i,v in enumerate(part['vertex_indices'])}
    tris=np.array([[ids[v] for v in t] for t in part['triangles']])
    lo=plane.min(axis=0);hi=plane.max(axis=0);shader=Albedo(part['material'])
    folder=OUT/'palette_assets';folder.mkdir(exist_ok=True)
    for face,sign in [('north',1),('south',-1)]:
        pixels=np.zeros((16,24,3))
        for y in range(16):
            for x in range(24):
                colours=[]
                for sy in [.25,.75]:
                    for sx in [.25,.75]:
                        fx=(x+sx)/24;fx=1-fx if face=='north' else fx
                        point=np.array([lo[0]+fx*(hi[0]-lo[0]),hi[2]-(y+sy)/16*(hi[2]-lo[2])])
                        best=None
                        for t in tris:
                            tri=plane[t][:,[0,2]];a,b=tri[1]-tri[0],tri[2]-tri[0]
                            mat=np.column_stack([a,b]);det=np.linalg.det(mat)
                            if abs(det)<1e-9:continue
                            ab=np.linalg.solve(mat,point-tri[0]);weights=np.array([1-ab.sum(),*ab])
                            if weights.min() < -1e-6:continue
                            depth=weights@plane[t,1]*sign
                            if best is None or depth>best[0]:best=(depth,t,weights)
                        if best:
                            _,t,w=best;colours.append(shader((w@uv[t])[None,:],(w@pos[t])[None,:])[0])
                pixels[y,x]=srgb(np.mean(colours,axis=0))*255 if colours else [145,145,141]
        im=Image.new('RGB',(32,32),(145,145,141));im.paste(Image.fromarray(np.rint(pixels).astype('uint8')),(0,0));im.save(folder/f'terminal_{face}.png')
    (folder/'terminal_mapping.json').write_text(json.dumps({'mesh':'80B03618','part':3,'material':part['material'],'method':'Full front/back ray projection in untilted panel frame; barycentric source UV transfer, 2x2 supersampling; original shader colours without recentering','bounds': [lo.tolist(),hi.tolist()],'face_pixels':[24,16]},indent=2))
    print('Transferred complete terminal panel UVs, front/back 24x16 pixels')

if __name__=='__main__':main()
