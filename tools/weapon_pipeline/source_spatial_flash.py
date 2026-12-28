"""Source mode-5 axial point expansion and its view-dependent flame shader.

The stage-5 input is position along the source span, never particle age.
MC supplies one stationary muzzle-local birth per confirmed shot, visibility
and unobstructed soft-depth=1. Native emission branching is not claimed.
"""
import math
import numpy as np
from particle_curves import Machine

PROGRAM=('74a6e49d5236e87d07eac7e9fc3974f3675ba9a7f3f661550faef270d06925b0',
         '8a1bed296549bba9dc964b00a2a055597c475b8a1f7435f959db4716bbd617f5')


def point_count(bound,density):
    product=np.float32(bound)*np.float32(density)
    if not np.isfinite(product) or bound<0 or density<0:raise ValueError('Invalid spatial flame extent/density')
    # 86657 RVA 1214e45: product -> ceilf -> integer clamp [1, 96].
    return min(96,max(1,math.ceil(float(product))))


def parameters(mat):
    ps,vs=mat['stages']['Pixel'],mat['stages']['Vertex']
    if ps['bytecode']!=[91,0,88,33,91,1,88,34] or vs['bytecode']!=[74,27,77,82,109]:
        raise ValueError('Unsupported spatial flame material routing')
    textures=ps['textures']
    if len(textures)!=1 or textures[0]['slot']!=0 or textures[0]['dimension']!='D2' or textures[0]['srgb']:
        raise ValueError('Unsupported spatial flame mask')
    return dict(thermal=True,spatial=True,additive=True,view_stretched=True,axial_offset=.58,
        angle_start=0,angle_span=90,source_distance_fade=False,tile_count=1,
        tile_scale=[1,1],tile_offset=[0,0],
        spatial_input='source descriptor 35: normalized position along span, not age',
        scene_adapter='MC visibility/exposure and unobstructed soft-depth; no native fog/volume inputs'),textures[0]


def sample(program,aim,seed):
    if program['geometry_mode']!=5 or program['stages'][4] or program['stages'][1] or program['birth_transform']!=0 or program['render_transform']!=0:
        raise ValueError('Unsupported spatial flame geometry/temporal/transform program')
    m=Machine(program,{'D9C46BC4':aim},seed)
    for bank,count in ((0,2),(1,4),(2,7),(5,8)):
        for i in range(count):m.banks[bank,i]=np.zeros(4)
    m.banks[2,2][:3]=[1,0,0]
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10);span=m.scalar(66);density=m.scalar(68)
    count=point_count(program['emission_span_bound'],density)
    if not .001<life<1 or not np.isfinite(span) or span<=0:raise ValueError('Unsupported spatial lifetime/span')
    if not np.allclose(m.banks[1,1][:3],[1,0,0]) or not np.allclose(m.banks[1,2][:3],0):
        raise ValueError('Unsupported spatial birth position/direction')
    rows=[]
    for fraction in np.linspace(0,1,count) if count>1 else [0.]:
        bank,index=program['descriptors'][35];m.banks[bank,index//4][index%4]=fraction
        m.banks[1,2][:3]=[span*fraction,0,0]
        m.stage(5)
        tint=np.maximum((m.banks[1,0][:3]-2.51188652e-7)*1.00000024,0)
        shape=m.banks[1,3]
        # Shared thermal contract. Source VS has half-size geometry; its
        # longitudinal width is computed from the view vector at render time.
        row=[0,.5,shape[0],*tint,shape[3],1,0,0,2.2,.7,shape[2],0,0,*m.banks[1,2][:3]]
        if not np.all(np.isfinite(row)) or shape[2]<0 or shape[3]<0:raise ValueError('Invalid spatial flame sample')
        rows.append([round(float(v),7) for v in row])
    end=rows[0].copy();end[0]=float(life)*.999
    return dict(lifetime=float(life),samples=[rows[0].copy(),end],spatial_samples=rows,
        source_point_count=count,source_span=float(span),source_density=float(density))


def longitudinal_size(size,view_dot):
    return .7+.75*abs(view_dot)**2.5*(size-.7)
