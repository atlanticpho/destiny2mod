"""Calibrate generated ADS anchors; report inactive airborne clips separately."""
import argparse
import json
from pathlib import Path
import numpy as np
from export_animations import transform


def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def write(p,value):p.write_text(json.dumps(value,ensure_ascii=False,indent=2),encoding='utf-8')


def calibrate(root):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None, None, operation='calibrate_mountaintop_ads.calibrate')
    out=root/'converted';rig=read(out/'rig.json');scale=rig['units_per_metre']
    lens=np.array(rig['anchors']['lens_source_center']);eye=lens.copy()
    baseline=rig['anchors']['hip_source_camera_in_gun'][0][3]
    eye[0]=baseline+4/scale
    relief=float((lens[0]-eye[0])*scale)
    old=rig['anchors']['ads_source_position'];geo_path=out/'geo_models/gun/mountaintop_geo.json';geo=read(geo_path)
    iron=next(b for b in geo['minecraft:geometry'][0]['bones'] if b['name']=='iron_view')
    iron['pivot']=(np.array([eye[1],eye[2],-eye[0]])*scale).tolist()
    rig['anchors'].update(ads_source_position=eye.tolist(),ads_eye_relief_pixels=relief,
        ads_forward_offset_pixels=4.,
        ads_calibration='Original eye plus 4 model units; ADS suppresses jump/land selection')
    fp=read(root/'source/first_person_skeleton.json');mapping={int(b['hash'],16):b['index'] for b in fp}
    part=next(p for p in read(root/'source/models/80D08052.json') if p['index']==0)
    # The rear stock occupies source X < 0, behind the receiver. Check its
    # entire swept depth, stronger than checking only the neutral sight ray.
    vertices=np.array(part['positions']);indices=np.where(vertices[:,0]<0)[0]
    points=np.c_[vertices[indices],np.ones(len(indices))];rows=[]
    for tag in ('80A8A116','80A8A10F'):
        poses=np.load(root/'animation_research/decoded'/f'{tag}.npz')['object_poses'];maximum=-np.inf
        for pose in poses:
            camera=np.linalg.inv(transform(pose[2,:4],pose[2,4:7],pose[2,7]))
            for bone in rig['source']:
                selected=[j for j,i in enumerate(indices) if bone['index'] in [k for k,w in zip(part['weights'][i]['indices'],part['weights'][i]['values']) if w>0]]
                if not selected:continue
                b=pose[mapping[int(bone['hash'],16)]]
                m=np.linalg.inv(rig['reference_camera_gun'])@camera@transform(b[:4],b[4:7],b[7])@np.linalg.inv(transform(bone['rotation'],bone['position'],bone['scale']))
                maximum=max(maximum,float((points[selected]@m.T)[:,0].max()))
        rows.append(dict(clip=tag,played_during_ads=False,samples=len(poses),rear_stock_max_x=maximum,
                         old_eye_depth_margin_pixels=(old[0]-maximum)*scale,
                         new_eye_depth_margin_pixels=(eye[0]-maximum)*scale))
    write(geo_path,geo);write(out/'rig.json',rig)
    report=dict(previous_eye=old,eye=eye.tolist(),original_eye_x=baseline,
                forward_offset_pixels=4.,eye_relief_pixels=relief,inactive_ads_clips=rows,
                ads_locomotion_policy='Hold original iron_sight_idle; no jump/landing clip, including delayed landing',
                clearance_note='Depth sweep is diagnostic for inactive clips, not a sight obstruction test; requires client verification',
                geometry_and_animations_unchanged=True,mc_client_visual_verified=False)
    write(out/'ads_clearance_report.json',report);print(json.dumps(report))


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);a=p.parse_args();calibrate(a.root)
