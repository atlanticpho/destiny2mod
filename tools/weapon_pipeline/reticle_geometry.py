"""Preserve source reticle mesh topology for an explicit MC projection adapter."""
import math


def geometry(surface,depth):
    if surface.get('geometry_contract')!='charm_model_dequantized_xyz_uv_flipped_v':
        raise ValueError('Unverified position/UV export convention')
    positions=surface['positions'];uv=surface['uv'];indices=surface['vertex_indices']
    if not 3<=len(positions)<=4096 or len(uv)!=len(positions) or len(indices)!=len(positions):
        raise ValueError('Invalid reticle vertex streams')
    if not math.isfinite(depth) or depth<=0:raise ValueError('Invalid source reticle depth')
    scale=surface['model_scale']
    if len(scale)!=4 or not all(math.isfinite(v) for v in scale) or min(scale[:3])<=0 or max(scale[:3])-min(scale[:3])>1e-6:
        raise ValueError('Source shader uses uniform mesh scale; nonuniform mesh needs another contract')
    lookup={v:i for i,v in enumerate(indices)}
    if len(lookup)!=len(indices):raise ValueError('Duplicate source vertex index')
    for p,t in zip(positions,uv):
        if len(p)!=3 or len(t)!=2 or not all(math.isfinite(v) for v in [*p,*t]):raise ValueError('Invalid source vertex')
        if p[2]>=depth:raise ValueError('Source vertex is behind the virtual eye')
        # Dequantized UV endpoints also reach -0.00002360344 in authored
        # reticles. Allow bounded endpoint noise (0.0128 texels on a 128px
        # mask); genuine tiling remains unsupported. Keep source UV unchanged.
        if any(v < -1e-4 or v > 1+1e-4 for v in t):raise ValueError('Reticle wrapping sampler is not yet supported')
    triangles=[]
    for triangle in surface['triangles']:
        if len(triangle)!=3 or len(set(triangle))!=3:raise ValueError('Invalid reticle triangle')
        if any(v not in lookup for v in triangle):raise ValueError('Triangle references absent vertex')
        triangles.append([lookup[v] for v in triangle])
    if not 1<=len(triangles)<=8192:raise ValueError('Invalid reticle triangle count')
    # Charm already applies model scale/translation and UV scale/translation,
    # then flips V for exported geometry. The source shader samples unflipped V.
    return dict(positions=positions,uv=[[min(1,max(0,u)),1-min(1,max(0,v))] for u,v in uv],triangles=triangles,depth_offset=depth,
                display_scale=2.0)
