"""Inspect original glimmer variant geometry without editing its vertices."""
import json
from pathlib import Path
import numpy as np
from PIL import Image,ImageDraw
root=Path('E:/A1/loot/glimmer-extra-source/80C31199')
parts=json.loads((root/'mesh.json').read_text(encoding='utf-8-sig'))
image=Image.new('RGB',(1200,800),'#14232c');draw=ImageDraw.Draw(image)
for number,p in enumerate(parts[:6]):
    xyz=np.array(p['positions']);lookup={v:i for i,v in enumerate(p['vertex_indices'])}
    faces=xyz[[[lookup[v] for v in t] for t in p['triangles']]]
    view=np.array([1,1,.65]);view/=np.linalg.norm(view)
    right=np.cross([0,0,1],view);right/=np.linalg.norm(right);up=np.cross(view,right)
    center=(xyz.min(0)+xyz.max(0))/2;radius=np.ptp(xyz,axis=0).max()
    projected=(faces-center)@np.array([right,up,view]).T
    for tri in sorted(projected,key=lambda t:t[:,2].mean()):
        normal=np.cross(tri[1]-tri[0],tri[2]-tri[0]);normal/=max(np.linalg.norm(normal),1e-9)
        brightness=.35+.65*abs(normal@np.array([.3,.4,.866]))
        points=[(number%3*400+200+x/radius*260,number//3*400+210-y/radius*260) for x,y,z in tri]
        draw.polygon(points,fill=tuple(int(c*brightness) for c in (100,215,230)),outline='#285662')
    draw.text((number%3*400+30,number//3*400+20),f'Original group {p["group"]}: {len(faces)} triangles',fill='white')
image.save(root/'geometry-preview.png')
