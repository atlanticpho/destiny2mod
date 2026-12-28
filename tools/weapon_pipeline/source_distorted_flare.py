"""Source three-texture camera-facing flare with a moving mask and colour UV.

MC provides a stationary muzzle birth frame and neutral environment light.
Source scene-light MRTs, soft depth and original emission are not reproduced.
"""
import numpy as np
from particle_curves import Machine
from shared_textures import import_texture

PROGRAM=('124fb0cf11057b45c5d3b7be3f492a7bdeae7cfd86a25a45b3092f719a1d6f17',
         'cfc09577504bf5fc2678211f985cc7925c3cd5b95937a0116812330067a2ce93')

def parameters(mat,shared):
    ps=mat['stages']['Pixel'];vs=mat['stages']['Vertex']
    expected=[91,0,88,33,91,1,88,34,91,2,88,35,93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12,82,101]
    if ps['bytecode']!=expected or vs['bytecode']!=[75,26,1,82,10,74,27,77,82,108]:
        raise ValueError('Unsupported distorted flare material routing')
    textures={t['slot']:t for t in ps['textures']}
    if any(textures[i]['dimension']!='D2' for i in (0,1,2)) or textures[1]['srgb']:
        raise ValueError('Unsupported distorted flare textures')
    return dict(distorted_flare=True,source_billboard=True,fixed_birth=True,additive=False,
                texture_srgb=textures[0]['srgb'],distortion_srgb=textures[2]['srgb'],
                atlas=import_texture(textures[1]['file'],shared),distortion=import_texture(textures[2]['file'],shared),
                scene_light_adapter='neutral MC environment; source light MRT and soft depth unresolved',
                frame_adapter='stationary MC muzzle birth; source render slot 1 represented by world frame'),textures[0]

def sample(program,aim,seed,damage_type):
    if (program['birth_transform'],program['render_transform'])!=(0,1):
        raise ValueError('Unsupported distorted flare frames')
    m=Machine(program,{'D9C46BC4':aim,'49FCE899':damage_type},seed)
    for bank,count in ((5,8),(2,8)):
        for i in range(count):m.banks[bank,i]=np.zeros(4)
    m.banks[2,2][:3]=[1,0,0]
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10)
    if not .001<life<1:raise ValueError('Unsupported distorted flare lifetime')
    rows=[]
    for age in np.linspace(0,.999,64):
        b,i=program['descriptors'][0];m.banks[b,i//4][i%4]=age;m.stage(4)
        p=m.banks[1,2];noise=m.banks[1,5];light=m.banks[1,6]
        row=[life*age,light[0],light[3]*6.282+p[3],.960416019,.251659006,.131888002,
             light[2],light[1],0,noise[0],noise[3],*m.banks[1,0],*noise[1:3],*p[:3],0]
        if not np.all(np.isfinite(row)) or not 0<=row[1]<5:raise ValueError('Invalid distorted flare samples')
        rows.append([round(float(v),7) for v in row])
    return dict(lifetime=float(life),samples=rows)
