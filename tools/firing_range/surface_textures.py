"""Common-coordinate projection of baked source tiles onto editable cubes."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import math
from pathlib import Path
from PIL import Image

ROOT=_project_path(Path(__file__).resolve().parents[2]/'art/firing_range/block_kit_v2/surface_tiles')
_tiles={}
AXES={'north':(2,0,1),'south':(2,0,1),'east':(0,2,1),'west':(0,2,1),'up':(1,0,2),'down':(1,0,2)}

def tile(name):
    if name not in _tiles:
        im=Image.open(_project_path(ROOT/f'{name}.png')).convert('RGB')
        if im.size!=(32,32):raise ValueError('Source tiles must be 32px')
        _tiles[name]=list(im.getdata())
    return _tiles[name]

def rotate_point(p,rotation):
    if not rotation:return list(p)
    o=rotation['origin'];axis='xyz'.index(rotation['axis']);a=math.radians(rotation['angle'])
    q=[p[i]-o[i] for i in range(3)];i=(axis+1)%3;j=(axis+2)%3
    q[i],q[j]=q[i]*math.cos(a)-q[j]*math.sin(a),q[i]*math.sin(a)+q[j]*math.cos(a)
    return [q[i]+o[i] for i in range(3)]

def sample(name,p,face,rotation=None):
    normal,u,v=AXES[face]
    q=rotate_point(p,rotation)
    if rotation and 'xyz'.index(rotation['axis'])!=normal:
        n=[0,0,0];n[normal]=1
        r=dict(rotation,origin=[0,0,0]);n=rotate_point(n,r)
        dominant=max(range(3),key=lambda k:abs(n[k]))
        u,v={0:(2,1),1:(0,2),2:(0,1)}[dominant]
    # Same coordinate, same palette => same source texel, irrespective of which
    # cube owns the point. MC blocks translate by integer periods of 32 pixels.
    x=math.floor(q[u]*2+1e-7)%32;y=math.floor(q[v]*2+1e-7)%32
    return tile(name)[y*32+x]

def face_image(b,face,paint,size,width,height):
    _,u,v=AXES[face];lo=b['from'];hi=b['to'];normal=AXES[face][0]
    im=Image.new('RGB',(size,size));px=im.load()
    for y in range(size):
        for x in range(size):
            p=[0.,0.,0.];p[normal]=lo[normal] if face in ['north','west','down'] else hi[normal]
            p[u]=hi[u]-(x+.5)/2 if face in ['north','east'] else lo[u]+(x+.5)/2
            p[v]=lo[v]+(y+.5)/2 if face=='up' else hi[v]-(y+.5)/2
            px[x,y]=sample(paint,p,face,b.get('rotation'))
    return im
