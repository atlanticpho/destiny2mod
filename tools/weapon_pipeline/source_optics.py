"""Align source eye laterally to supported reflection shaders' radial UV axis.

This is an explicit MC optical alignment contract, not recovery of the native
dynamic socket program. Depth stays at the original eye; no mesh-bound guess.
Shader programs, never weapon identities, select the radial-center uniform.
"""
import numpy as np
from source_motion import read,sha,write

RADIAL_CENTERS={
    'ef99052e93204c5ca07dbb80ecfa6470f5426a72a2d7958fffab2e449b71f6ca':17,
    '101684cf7d697d92958ac4d8ddfaeeacb54f7adfeee975c42de38b84724aaf0c':20,
}

def uv_point(part,center):
    lookup={v:i for i,v in enumerate(part['vertex_indices'])};found=[]
    uv=np.asarray(part['uv']);points=np.asarray(part['positions'])
    for tri in part['triangles']:
        ids=[lookup[v] for v in tri];t=uv[ids]
        m=np.vstack((t.T,np.ones(3)))
        if abs(np.linalg.det(m))<1e-10:continue
        weights=np.linalg.solve(m,[*center,1])
        if min(weights)>=-1e-6:found.append(weights@points[ids])
    if not found:return None
    if np.max(np.linalg.norm(np.asarray(found)-found[0],axis=1))>1e-3:raise ValueError('Ambiguous radial UV surface')
    return np.mean(found,axis=0)

def discover(root):
    path=root/'source/materials/materials.json';plan=root/'converted/material_plan.json'
    if not path.exists() or not plan.exists():return None
    rows=read(path);rows=[rows] if isinstance(rows,dict) else rows
    materials={m['material']:m for m in rows};centers=[];unmatched=[]
    from source_art_regions import selected_charts
    for chart in selected_charts(root,read(plan)['charts']):
        part=chart['part'];tag=part['material'];binary=root/'source/materials'/f'{tag}_Pixel.bin'
        if part['render_stage']!='Transparents' or tag not in materials or not binary.exists():continue
        digest=sha(binary.read_bytes());slot=RADIAL_CENTERS.get(digest)
        if slot is None:continue
        center=materials[tag]['stages']['Pixel']['cbuffer'][slot][:2]
        p=uv_point(part,center)
        if p is None:
            # A radial reflection program can also shade a non-lens body
            # surface. Its uniform is not evidence of an optical axis there.
            # Leave the already bound native eye socket unchanged.
            unmatched.append(dict(material=tag,shader_sha256=digest,uv=center,
                reason='Uniform radial center is outside this source surface UV domain; no optical axis inferred'))
            continue
        centers.append(dict(material=tag,shader_sha256=digest,uniform=slot,uv=center,object_center=p.tolist()))
    write(root/'converted/optical_alignment.json',dict(source_centers=centers,unmatched_surfaces=unmatched,
        source_eye_retained=not centers))
    if not centers:return None
    points=np.asarray([c['object_center'] for c in centers])
    if np.max(np.ptp(points[:,1:],axis=0))>1e-3:raise ValueError('Source lens axes disagree')
    return dict(source_centers=centers,lateral_center=points[:,1:].mean(axis=0).tolist(),
        policy='MC eye on source radial optical axis; original longitudinal eye retained',native_dynamic_socket_recovered=False)
