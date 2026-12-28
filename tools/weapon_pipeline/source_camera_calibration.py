"""Explicit MC framing calibration from a user reference and original lens vertices.

No native FOV value, eye socket, animation or world zoom is replaced. A reference
only applies to the same source model SHA and an inherited ADS render angle.
"""
import math
from pathlib import Path
import numpy as np
from source_motion import read, sha
from convert import mesh_owners
from export_animations import transform
from source_fp_camera import sampling_camera
from source_mounts import composed_ads_view

def horizontal_from_aperture(eye_points,height_fraction,aspect=16/9):
    points=np.asarray(eye_points,dtype=float)
    if points.ndim!=2 or points.shape[1]!=3 or not np.all(np.isfinite(points)) or np.any(points[:,0]<=0):
        raise ValueError('Reference aperture is not fully ahead of the eye')
    if not 0<height_fraction<1:raise ValueError('Invalid reference aperture fraction')
    extent=float(np.ptp(points[:,2]/points[:,0]))
    result=math.degrees(2*math.atan(extent*aspect/(2*height_fraction)))
    if not 1<result<179:raise ValueError('Reference aperture gives an invalid projection')
    return result

def compile_reference(root,slug,report,out=None):
    root=Path(root);out=Path(out) if out else root/'converted/first_person'
    registry=read(Path(__file__).parent/'profiles/camera_reference_calibrations.json')
    entry=registry['entries'].get(str(report['inventory_hash']))
    if not entry or report['ads_fov_degrees'] is not None:return None
    # Reading source camera metadata needs no pose backend. Only the retired
    # screenshot calibration route below consumes compatibility pose samples.
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    model_path=root/'source/models'/f"{entry['source_entity']}.json"
    if not model_path.exists() or sha(model_path.read_bytes())!=entry['source_model_sha256']:
        report['mc_projection_calibration_skipped']='reference source model changed; recalibration required'
        return None
    rig=read(out/'rig.json');mounts=read(out/'native'/f'{slug}_mounts.json')['source']
    eye=mounts['selected_scope_eye'];native=mounts['native_ads_camera']
    candidate=native['candidates'][0];clip=candidate['clip'];sample_path=root/'animation_research/player_decoded'/f'{clip}.npz'
    decode=read(root/'animation_research/player_decoded/decode_report.json')
    record=next(c for c in decode['clips'] if c['tag']==clip)
    if sha(sample_path.read_bytes())!=record['sample_sha256']:raise ValueError('ADS sample SHA mismatch')
    pose=np.load(sample_path)['object_poses'][candidate['sample']];roles=rig['source_roles']
    camera_inv=np.linalg.inv(sampling_camera(pose,rig,roles['camera']))
    def sampled(index):
        row=pose[index];return camera_inv@transform(row[:4],row[4:7],row[7])
    _,marker=composed_ads_view(rig,native,eye['object_matrix'],parent_index=eye['parent_index'],local_eye=eye['local_matrix'])
    parts=read(model_path);parts=parts if isinstance(parts,list) else [parts]
    part=next(p for p in parts if p['index']==entry['source_part'])
    owners=set(mesh_owners(part,{b['index'] for b in rig['source']}))
    if len(owners)!=1:raise ValueError('Reference aperture must have one rigid source owner')
    parent=next(iter(owners));bind=rig['source'][parent]
    source_to_eye=np.linalg.inv(np.asarray(native['camera_gun'])@marker)@sampled(roles['weapon_indices'][str(parent)])@np.linalg.inv(transform(bind['rotation'],bind['position'],bind['scale']))
    indices={int(v):i for i,v in enumerate(part['vertex_indices'])}
    used=sorted({indices[int(v)] for t in part['triangles'] for v in t})
    points=np.asarray(part['positions'],dtype=float)[used]
    projected=(source_to_eye@np.column_stack((points,np.ones(len(points)))).T).T[:,:3]
    fraction=entry['reference_aperture_height_pixels']/entry['reference_image_height_pixels']
    angle=horizontal_from_aperture(projected,fraction)
    return dict(schema=1,method='source_mesh_reference_image',ads_horizontal_degrees=angle,
        native_formula_recovered=False,source_fields_preserved=True,world_zoom_unchanged=True,
        applies_only_to='unresolved inherited ADS render FOV',reference=entry,
        source_ads_clip=clip,source_ads_sample_sha256=record['sample_sha256'],source_vertex_count=len(points),
        eye_point_bounds=[projected.min(0).tolist(),projected.max(0).tolist()],source_to_eye=source_to_eye.tolist(),
        equation='hFov=2*atan((max(z/x)-min(z/x))*(16/9)/(2*reference_aperture_height_fraction))',
        remaining='latest native FOV inheritance and dynamic camera provider are not decoded; screenshot-based MC framing only')
