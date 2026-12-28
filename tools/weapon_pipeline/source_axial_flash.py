"""Admitted axial VS/PS math; MC supplies confirmed shot, muzzle and visibility.

The source VS makes a camera-facing strip around the emitter direction. It is
not a mesh or a screen-facing square. Scene soft-depth/fog/HDR remain adapters.
"""
import math
import numpy as np
from particle_curves import Machine

PROGRAM=('6ac4fa0590bb073342336e9d491fbfcd6acb2dbc388e6044e7e169a25916eed8',
         '70365df1d3e5ba85120ecad5681509758491addccfc169f10957848c073fff40')


def material_parameters(mat):
    pixel=mat['stages']['Pixel'];vertex=mat['stages']['Vertex']
    # Admitted material TFX: retain exact input routing, permit texture headers
    # and source constants to vary. Reject another routing instead of guessing.
    prefix=[91,0,88,33,91,1,88,34,91,2,88,35,97,3,17,82,110,97,4,187,82,111,98,5,0,82,114]
    if pixel['bytecode'][:len(prefix)]!=prefix or vertex['bytecode']!=[75,26,0,82,9,74,27,77,82,116]:
        raise ValueError('Unsupported axial material input routing')
    textures={t['slot']:t for t in pixel['textures']};tex=textures[0]
    headers=[pixel['tile_inputs'][str(i)] for i in (3,4,5)]
    if tex['srgb'] or tex['dimension']!='D2' or any(h['tag']!=tex['tag'] for h in headers):
        raise ValueError('Unsupported axial texture/atlas binding')
    angle=vertex['cbuffer'][106][0];span=vertex['cbuffer'][107][0]
    if not 0<=angle<angle+span<=90 or headers[2]['tile_count']<1:raise ValueError('Invalid axial material constants')
    return dict(tile_scale=headers[0]['scale_offset'][:2],tile_offset=headers[1]['scale_offset'][2:],
                tile_count=headers[2]['tile_count'],axial_offset=.65,angle_start=angle,angle_span=span)


def sample(program,aim,seed):
    m=Machine(program,{'D9C46BC4':aim},seed)
    for i in range(8):m.banks[5,i]=np.zeros(4)
    for i in range(7):m.banks[2,i]=np.zeros(4)
    # Explicit MC birth direction/position. Actual world direction is supplied
    # by the resolved animated muzzle at rendering, never by the camera.
    m.banks[2,2][:3]=[1,0,0]
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10)
    if not .001<life<1:raise ValueError('Unsupported axial lifetime')
    records=[]
    for age in np.linspace(0,.999,64):
        bank,index=program['descriptors'][0];m.banks[bank,index//4][index%4]=age;m.stage(4)
        p={i:m.banks[1,i] for i in (2,3,4,5)}
        if p[4][1]<=.001:raise ValueError('Invalid axial mask exponent')
        row=[age*life,p[4][3],p[2][3],*p[3][:3],p[5][2],p[5][1],p[5][0],p[4][2],2.2/p[4][1],p[2][0],p[2][1]]
        if not np.all(np.isfinite(row)) or not 0<=row[1]<5 or min(row[11:])<0:raise ValueError('Invalid axial samples')
        records.append([round(float(v),7) for v in row])
    return dict(lifetime=float(life),samples=records)


def reference_vertices(origin,direction,camera,size,length,width,rotation,offset=.65):
    """CPU translation of admitted VS, used to check geometry in tests."""
    origin=np.asarray(origin,dtype=float);axis=np.asarray(direction,dtype=float);axis/=np.linalg.norm(axis)
    view=np.asarray(camera,dtype=float)-origin;side=np.cross(view,axis)
    if np.linalg.norm(side)<1e-8:return []
    side/=np.linalg.norm(side);c=math.cos(rotation);s=math.sin(rotation)
    result=[]
    for x,y in ((-1,1),(-1,-1),(1,-1),(1,1)):
        u=y*width;v=(x+offset)*length
        result.append((origin+size*(side*(u*c+v*s)+axis*(v*c-u*s))).tolist())
    return result
