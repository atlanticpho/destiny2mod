"""MC alignment of selected source luminous sights without an eye socket.

The source art selector supplies the sight identity. Its actual emitted mesh
supplies a local plane center. This is an explicit MC alignment adapter, not a
decoded native camera or vertex deformation program.
"""
import numpy as np
from source_art_regions import selection
from source_gear_forward import sample,linear
from PIL import Image
from source_motion import read


def mask_center(root,bone,layer):
    """Locate the visible source mask, excluding unused transparent card area."""
    entity=bone['name'].split('_')[1].upper()
    def load(kind):
        return np.asarray(Image.open(root/'source/textures'/f'{entity}_{kind}.png').convert('RGBA'),float)/255
    albedo=load('albedo');albedo[...,:3]=linear(albedo[...,:3]);gstack=load('gstack')
    mesh=bone['poly_mesh'];points=np.asarray(mesh['positions']);uv=np.asarray(mesh['uvs'])
    if not mesh.get('normalized_uvs'):raise ValueError('Optical mask requires normalized runtime UVs')
    weights=np.array([[1-(i+.333)/96-(j+.333)/96,(i+.333)/96,(j+.333)/96]
                      for i in range(96) for j in range(96-i)])
    transform=np.asarray(layer['uv_transform']);visible=[]
    colors=np.array([layer['dynamic_constants'][str(i)][1000][:3] for i in (6,7,8)])
    for poly in mesh['polys']:
        for k in range(1,len(poly)-1):
            corners=[poly[0],poly[k],poly[k+1]]
            p=points[[v[0] for v in corners]];t=uv[[v[2] for v in corners]]
            source_uv=(weights@t)*transform[:2]+transform[2:]
            emission=np.maximum(sample(albedo,source_uv)[...,:3]@colors,0).max(axis=-1)*sample(gstack,source_uv)[...,1]
            if emission.max(initial=0)>1e-8:visible.append((weights@p)[emission>emission.max()*.02])
    if not visible:raise ValueError('Selected sight has no visible ADS emission mask')
    p=np.concatenate(visible);return (p.min(0)+p.max(0))*.5


def attach(root, geo, layers):
    for layer in layers:layer.pop('aim_anchor',None)
    authored_eye=False
    if root is not None:
        paths=[p for folder in ('first_person','current_runtime') for p in (root/'converted'/folder/'native').glob('*_mounts.json')]
        for path in paths:
            if read(path).get('source',{}).get('selected_scope_eye'):
                authored_eye=True
            if any(row.get('name')=='iron_sight' and row.get('owner_component') for row in read(path).get('source',{}).get('rows',[])):
                authored_eye=True
    state=selection(root)
    if state is None:return []
    selected=set()
    for region in state['metadata']['regions']:
        if region['selector']!=17 or region['selected_index'] is None:continue
        selected.update(a['entity'].lower() for a in region['alternatives']
                        if a['position']==region['selected_index'] and a['entity'])
    bones={b['name']:b for b in geo['bones']}
    candidates=[]
    for layer in layers:
        if layer['program'] not in ('d2_emissive_mask_v1','d2_gear_flow_v1','d2_lens_gear_pattern_v1'):continue
        if layer.get('gear_variant') in (9,13,14):continue # Glass/secondary mask/digit overlays are not the sight axis.
        for name in layer['bones']:
            if name.split('_')[1] not in selected:continue
            bone=bones[name];mesh=bone['poly_mesh'];points=np.asarray(mesh['positions'],float)
            used=sorted({v[0] for p in mesh['polys'] for v in p})
            points=points[used];center=(points.min(0)+points.max(0))*.5
            if layer.get('gear_variant',0)>=60:
                # Current sight entities also contain volumetric screen/noise
                # shells. Only their actual planar sight artwork can anchor
                # the reticle; its bounding-box center is not a camera.
                span=points.max(0)-points.min(0)
                if np.min(span)>1e-4:continue
            if root is not None and layer['program']=='d2_emissive_mask_v1':
                center=mask_center(root,bone,layer)
            pivot=np.asarray(bone.get('pivot',[0,0,0]),float)
            local=(center-pivot)*[1,-1,1]/16
            if not np.isfinite(local).all():raise ValueError('Nonfinite luminous sight center')
            candidates.append((layer,name,local.tolist()))
    # Multiple independent luminous surfaces need an authored axis, not an
    # arbitrary first material or a weighted center between different planes.
    if len(candidates)>1:
        # Several source masks may describe the very same optical plane/axis.
        # Admit only a coincident center on the identical animated parent;
        # never average unrelated lenses or pick a different-depth plane.
        first=candidates[0]
        if any(bones[name].get('parent')!=bones[first[1]].get('parent')
               or np.max(np.abs(np.asarray(point)-first[2]))>1e-4
               for _,name,point in candidates[1:]):return []
        if any(not layer.get('gear_variant',0)>=60 for layer,_,_ in candidates):return []
        candidates=[first]
    if len(candidates)!=1:return []
    layer,name,point=candidates[0]
    layer['aim_anchor']=dict(bone=name,point=point)
    layer['eye_aligned']=authored_eye
    return [dict(bone=name,point=point,source='selected art region 17; ADS emission mask bounds for forward masks, luminous mesh bounds for flow',
                 policy=('source eye placement retained; artwork anchor measures animation motion only' if authored_eye else
                         'MC neutral ADS lateral alignment fallback; depth and recoil preserved'),
                 native_camera_recovered=False)]
