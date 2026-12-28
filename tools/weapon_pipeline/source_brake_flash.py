"""First-view native brake strip; source fx_muzzle_brake sockets remain separate."""
import numpy as np
from particle_curves import Machine

PROGRAM=('0f13669fffacbc8905ef648eaf84559b993ebccf83a96722ee35dff927bbc9e1',
         '998c3ed197155cae57e7efdc682e5299d417b3066b7163c8f7dee196fb6ec25d')

def material_parameters(mat):
    ps=mat['stages']['Pixel'];vs=mat['stages']['Vertex']
    prefix=[91,0,88,33,91,1,88,34,91,2,88,35,91,3,88,36,97,4,17,82,102,97,5,187,82,103,98,6,0,82,106,75,26,2,82,11]
    if ps['bytecode'][:len(prefix)]!=prefix or vs['bytecode']!=[75,26,1,82,10,75,26,2,82,11,74,27,77,82,108]:raise ValueError('Unsupported brake material routing')
    tex=next(t for t in ps['textures'] if t['slot']==0);a,b,c=[ps['tile_inputs'][str(i)] for i in (4,5,6)]
    if tex['srgb'] or tex['dimension']!='D2' or any(t['tag']!=tex['tag'] for t in (a,b,c)):raise ValueError('Unsupported brake mask')
    angle=vs['cbuffer'][98][0];span=vs['cbuffer'][99][0];denominator=ps['cbuffer'][107][0]
    if not 0<=angle<angle+span<=90 or denominator<=0 or c['tile_count']<1:raise ValueError('Invalid brake constants')
    return dict(tile_scale=a['scale_offset'][:2],tile_offset=b['scale_offset'][2:],tile_count=c['tile_count'],
        axial_offset=.3,angle_start=angle,angle_span=span),2.2/denominator

def sample(program,aim,seed,gamma):
    m=Machine(program,{'D9C46BC4':aim},seed)
    for i in range(8):m.banks[5,i]=np.zeros(4)
    for i in range(7):m.banks[2,i]=np.zeros(4)
    m.banks[2,2][:3]=[1,0,0] # MC direction, transformed by each authored socket.
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10)
    if not .001<life<1:raise ValueError('Unsupported brake lifetime')
    records=[]
    for age in np.linspace(0,.999,64):
        bank,index=program['descriptors'][0];m.banks[bank,index//4][index%4]=age;m.stage(4)
        p={i:m.banks[1,i] for i in (2,3,4)}
        row=[life*age,m.banks[5,2][3],p[2][3],*p[2][:3],p[4][1],p[4][0],p[3][3],p[3][2],gamma,*m.banks[5,1][:2]]
        if not np.all(np.isfinite(row)) or not 0<=row[1]<5 or min(row[11:])<0:raise ValueError('Invalid brake samples')
        records.append([round(float(v),7) for v in row])
    return dict(lifetime=float(life),samples=records)
