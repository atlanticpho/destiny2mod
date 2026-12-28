"""Source rectangular additive billboards (PS alpha=0, ONE/INV_SRC_ALPHA).

Shader identity chooses stream layout, never weapon identity. MC supplies a
confirmed shot at the muzzle and neutral visibility/exposure; native soft
depth and atmospheric inputs are not recovered by this adapter.
"""
import numpy as np
from particle_curves import Machine

PROGRAMS = {
    ('f4b586886910fc21ffe760b4b728efbacbf1eac09b41f93595fa38690378a660',
     '69a8df54a90e44a5fdd3bcf0240ad3c5f3dd15e6e14ee38220e0752039971f5c'): 'ice_environment',
    ('9cda8277879d302654edc73e3cc53e142d9986dd6730a567b82528e673cf593d',
     'e4153901a57856fab629bc1206c6904b5c18844cb506bc361bd4f168e9509521'): 'ice_environment_remote',
    ('6908fe2fc8cfcb075b9089025ec4327a533697bd623e9d0c18162aa858e528d5',
     '94391e0d0d2f64493143ef9e15a1f522f9473c9bd401ca7d1a9f778ac61f7f81'): 'uniform_environment',
    ('62da9e7442f7a22c766e57f8f752ba045ddeeb7f6f29b788c0ce951aa804d856',
     'c1e89d5f03787c1f190f404af61fe053effa8e5b3d3cae4debf83df4197db5be'): 'remote_colour',
    ('5f4aa4580b1b86cc2da82b45e7a2c081b4951e1fc095d5363424393e479bbe1b',
     '70178a7ec85906fb711b2949a1185f688b6bb6cce166fb38ed216f3d1fe804d2'): 'environment_halo',
    ('e8d5f4eb7c3841daeea8930653689cc53b482f0f28f01ab68ac4368cd153a4e9',
     '23c1689b00e9f1ea74bdb2f4f5d97ecb7b8e68f22b0c5ac0ec0f4da4d53cfdd1'): 'radial_colour',
    ('52c65f6035e15854e50c0e6c103f74fee33afe37f8c2c404fe626127687a5945',
     'bfd1cc6d7db577eb15f73d1b2097b9ffc0f0392db78ed06f7d13f90b76cfa5ad'): 'constant_colour',
    ('aa19aad8ab8e92d31c5806b3e0bfd73c33ac228d6006005596263b9a9ddaa3dd',
     '87cff01b97bb4dd8a7195bf6d2c0ece9135cd25fbb9680c134e6e1b096d2632b'): 'vertex_colour',
}


def parameters(material, layout):
    ps=material['stages']['Pixel']
    if layout in ('ice_environment','ice_environment_remote'):
        remote=layout.endswith('_remote')
        expected=[91,0,88,33,91,1,88,34,91,2,88,35,93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12,82,109 if remote else 101]
        vs=[75,26,0 if remote else 1,82,9 if remote else 10,74,27,77,82,111 if remote else 103]
        if ps['bytecode']!=expected or material['stages']['Vertex']['bytecode']!=vs:
            raise ValueError('Unresolved blue environment routing')
        return None,2.2
    if layout=='uniform_environment':
        expected=[91,0,88,33,91,1,88,34,91,2,88,35,75,26,2,82,11,93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12,82,101]
        if ps['bytecode']!=expected or material['stages']['Vertex']['bytecode']!=[75,26,3,82,12,74,27,77,82,103]:
            raise ValueError('Unresolved uniform environment routing')
        return 2,2.2
    if layout=='remote_colour':
        if ps['bytecode']!=[91,0,88,33,91,1,88,34] or material['stages']['Vertex']['bytecode']!=[75,26,0,82,9,74,27,77,82,113]:
            raise ValueError('Unresolved remote colour routing')
        opacity=ps['cbuffer'][116][0]
        if not np.isfinite(opacity) or opacity<0 or material['stages']['Vertex']['cbuffer'][116][0]!=opacity:
            raise ValueError('Inconsistent source remote opacity')
        return opacity,2.2
    if layout=='environment_halo':
        # The additional material TFX only controls the original scene-light
        # interpolation. MC provides neutral environment light, not that MRT.
        expected=[91,0,88,33,91,1,88,34,91,2,88,35,93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12,82,100]
        if ps['bytecode']!=expected or material['stages']['Vertex']['bytecode']!=[75,26,1,82,10,74,27,77,82,102]:
            raise ValueError('Unresolved environment halo routing')
        return None,2.2
    # Only texture declarations are admitted: no ignored dynamic constants.
    expected=[91,0,88,33,91,1,88,34]+([75,26,0,82,9] if layout=='constant_colour' else [])
    if ps['bytecode'] != expected:
        raise ValueError('Unresolved additive flash material inputs')
    if layout in ('vertex_colour','radial_colour'): return None,2.2 if layout=='radial_colour' else 1.0
    # Material cb9 <- Generic extern vec4[0], backed by particle uniform bank5.
    # Reading cb9's zero default instead would erase the whole effect.
    return 0,2.2


def sample(program,aim,seed,layout,colour,damage_type):
    m=Machine(program,{'D9C46BC4':aim,'49FCE899':damage_type},seed)
    for i in range(8):m.banks[5,i]=np.zeros(4)
    for i in range(7):m.banks[2,i]=np.zeros(4)
    if layout in ('ice_environment','ice_environment_remote'):
        from particle_curves import FIELDS
        visibility=0 if layout.endswith('_remote') else 1
        if any(w.get('target',[])[:2]==[5,visibility] and 1 in FIELDS[w['target'][2]]
               for stage in program['stages'] for w in stage):
            raise ValueError('Blue visibility has a source writer; host cannot override it')
        m.banks[5,visibility][1]=1
    if layout=='uniform_environment':
        # Generic[3].x is never written by this particle program. It is the
        # emitter's visibility input, consumed as VS cb12.x. A confirmed MC
        # shot supplies neutral visibility (1), just as it supplies cb103.x;
        # zero-initializing this host slot silently erased ordinary flashes.
        from particle_curves import FIELDS
        if any(w.get('target',[])[:2]==[5,3] and 0 in FIELDS[w['target'][2]]
               for stage in program['stages'] for w in stage):
            raise ValueError('Uniform visibility has a source writer; host adapter cannot override it')
        m.banks[5,3][0]=1
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10)
    if not .001<life<1:raise ValueError('Unsupported additive flash lifetime')
    rows=[]
    for age in np.linspace(0,.999,64):
        bank,index=program['descriptors'][0];m.banks[bank,index//4][index%4]=age;m.stage(4)
        if layout in ('uniform_environment','ice_environment','ice_environment_remote'):
            pos=m.banks[1,1];shape=m.banks[1,2];light=m.banks[1,3]
            if not np.allclose(pos[:3],0):raise ValueError('Moving uniform flash unsupported')
            opacity=(m.banks[5,3][0] if layout=='uniform_environment' else m.banks[5,visibility][1]) if m.banks[1,0][3]<=.999 else 0
            tint=m.banks[5,2][:3] if layout=='uniform_environment' else [.131999999,.243864,1.]
            row=[life*age,shape[3],light[3]*6.282+pos[3],*tint,light[2],light[1],light[0],shape[3],0,0,opacity]
            if not np.all(np.isfinite(row)) or not 0<=row[1]<5 or opacity<0:raise ValueError('Invalid uniform flash samples')
            rows.append([round(float(v),7) for v in row]);continue
        if layout=='remote_colour':
            pos=m.banks[1,2];shape=m.banks[1,3];light=m.banks[1,4]
            if not np.allclose(pos[:3],0):raise ValueError('Moving remote flare unsupported')
            tint=np.maximum((m.banks[1,0][:3]-2.51188652e-7)*1.00000024,0)
            row=[life*age,shape[3],light[1]*6.282+pos[3],*tint,light[0],colour,0,
                 shape[3],float(np.rint(shape[2])),float(np.rint(shape[1]))]
            if not np.all(np.isfinite(row)) or not 0<=row[1]<5:raise ValueError('Invalid remote flare samples')
            rows.append([round(float(v),7) for v in row]);continue
        if layout=='environment_halo':
            pos=m.banks[1,2];shape=m.banks[1,3]
            if not np.allclose(pos[:3],0):raise ValueError('Moving halo particle unsupported')
            tint=np.maximum((m.banks[1,0][:3]-2.51188652e-7)*1.00000024,0)
            row=[life*age,shape[1],pos[3],*tint,shape[3],shape[2],0,shape[1],0,0]
            if not np.all(np.isfinite(row)) or not 0<=row[1]<5:raise ValueError('Invalid halo samples')
            rows.append([round(float(v),7) for v in row]);continue
        if layout=='radial_colour':
            # VS: v2 position, v3.w radius, v4.w angle; PS: v4.x
            # mask bias, v4.y gain, v4.z radiance, v0 vertex colour.
            pos=m.banks[1,2];shape=m.banks[1,3];light=m.banks[1,4]
            tint=np.maximum((m.banks[1,0][:3]-2.51188652e-7)*1.00000024,0)
            row=[life*age,shape[3],light[3]*6.282+pos[3],*tint,light[2],light[1],light[0],
                 shape[3],float(np.rint(shape[2])),float(np.rint(shape[1]))]
            if not np.all(np.isfinite(row)) or not 0<=row[1]<5:raise ValueError('Invalid source radial flash samples')
            rows.append([round(float(v),7) for v in row]);continue
        # VS vertex_colour: v0 colour, v2 position/rotation, v3 shape,
        # v4 flips/radius/opacity, v5 brightness/rotation. Constant tint
        # variant removes v0 and shifts the remaining streams down one slot.
        shift=1 if layout=='vertex_colour' else 0
        pos=m.banks[1,1+shift];shape=m.banks[1,2+shift]
        mask=m.banks[1,3+shift];light=m.banks[1,4+shift]
        tint=m.banks[1,0][:3] if colour is None else m.banks[5,colour][:3]
        tint=np.maximum((tint-2.51188652e-7)*1.00000024,0)
        row=[life*age,shape[0]*mask[2],light[1]*6.282+pos[3],*tint,light[0],mask[3],0,
             shape[1]*mask[2],float(np.rint(mask[1])),float(np.rint(mask[0]))]
        if not np.all(np.isfinite(row)) or not 0<=row[1]<5 or not 0<=row[9]<5:
            raise ValueError('Invalid additive rectangle samples')
        rows.append([round(float(v),7) for v in row])
    return dict(lifetime=float(life),samples=rows)
