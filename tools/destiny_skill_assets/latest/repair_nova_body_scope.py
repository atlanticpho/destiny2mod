"""Restore AD81's conditional body pose and check the pelvis/leg attachment.

Read-only native samples and original BB; creates a new BB copy. Missing source
controls remain explicit C8 dependencies, not additional recovered animation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import json
import shutil
import sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
import numpy as np
from scipy.spatial.transform import Rotation
import retarget_current_marksman_tp_candidate as body
from collect_named_melee_actions import ref,save

NAME='native_245048_nova_bomb_shared_ad81'


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--base',type=Path,required=True)
    ap.add_argument('--runtime',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--install',action='store_true')
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False);(out/'runtime').mkdir()
    pp=EV/'super_action_batch_20261011/converted_run2/source/80A8AD81.conditional_primary.npz'
    old=json.loads(a.runtime.read_bytes());data=np.load(pp)
    body.require(old['source_pose_sha256']==ref(pp)['sha256'],'Native pose sample fingerprint differs')
    bind=data['source_bind'].astype(float);poses=data['conditional_object_poses'].astype(float)
    names={int(h):i for i,h in enumerate(data['name_hashes'])};ids={r:names[int(h,16)] for r,h in body.ROLE_HASHES.items()}
    inverse={int(t):i for i,t in enumerate(data['descriptor_output_targets'])};selected=data['selected_primary_presence_scale_rotation_translation']
    presence={r:dict(source_node=i,control=inverse[i],lanes=selected[:,inverse[i]].tolist()) for r,i in ids.items()}
    body.require(all(all(presence[r]['lanes']) for r in ('pelvis','leftLeg','rightLeg')),'AD81 no longer has a body core')
    tracks,metrics=body.retarget_body(poses,bind,ids,data['times_source_frames'].astype(float)*20/30)
    body.require(all(np.allclose(v,tracks[k],atol=2e-6,rtol=0) for k,v in old['tracks'].items()),'Existing source-derived tracks differ')
    tracks.update(old['tracks'])
    def vec(k):return np.asarray(tracks[k],float)[:,1:]
    pelvis=Rotation.from_euler('xyz',vec('torso.rotation'),degrees=True).as_matrix()
    hip=vec('torso.position')+pelvis@np.array([0.,12.,0.])
    residuals={};before={}
    for leg in ('leftLeg','rightLeg'):
        expected=hip+pelvis@(body.PIVOTS[leg]-[0,12,0])
        actual=body.PIVOTS[leg]+vec(leg+'.position')
        residuals[leg]=float(np.abs(expected-actual).max())
        before[leg]=float(np.linalg.norm(expected-body.PIVOTS[leg],axis=1).max())
    body.require(max(residuals.values())<2e-5,'Hip/leg FK differs')
    new=copy.deepcopy(old);new.update(tracks=tracks,target_scope='body_partial',condition='conditional_partial_primary_body')
    new.pop('upper_body_reference_adapter',None);new.pop('upper_body_geometry',None)
    new['source_scope_warning']='49/72 accepted primary controls, including pelvis and upper legs; unselected forearm/calf/tail controls remain conditional C8 reference dependencies. Not a complete original body action.'
    new['partial_body_reference_policy']='Retain the source conditional pelvis and leg pivots/rotations together. No MC gait pose substitutes for this cast; native missing controls and live mixing remain unresolved.'
    new['source_coverage']['tracks']=list(tracks)
    new['source_coverage']['source_role_presence']=presence
    new['source_coverage']['target_derived_tracks']=['torso.position','head.position','leftArm.position','rightArm.position','leftLeg.position','rightLeg.position']
    new['source_coverage']['unselected_reference_joint_dependencies']={r:presence[r] for r in ('leftForearm','rightForearm','leftCalf','rightCalf')}
    new['source_coverage']['reference_dependencies_are_additional_source_coverage']=False
    new['body_geometry']=dict(samples=len(hip),max_hip_pivot_FK_error_pixels=residuals,previous_fixed_leg_pivot_mismatch_max_pixels=before,
        torso_y_min_max_pixels=[float(vec('torso.position')[:,1].min()),float(vec('torso.position')[:,1].max())],
        reference_scope='Conditional target hip/leg attachment only; no native live composition or game proof')
    new['body_scope_repair_inputs']=dict(previous_runtime=ref(a.runtime),native_primary=ref(pp),tool=ref(__file__))
    body.validate_runtime_shape(new)
    base=json.loads(a.base.read_bytes());model=copy.deepcopy(base);groups=body.target_groups(base)
    indices=[i for i,z in enumerate(base['animations']) if z['name']==NAME];body.require(len(indices)==1,'Missing/ambiguous Nova BB action');i,=indices
    body.require(base['animations'][i]==body.blockbench_animation(NAME,old,groups),'Nova action edited; do not overwrite')
    model['animations'][i]=body.blockbench_animation(NAME,new,groups)
    body.require(all(model[k]==base[k] for k in base if k!='animations'),'Model/rig modified')
    body.require(all(z==model['animations'][n] for n,z in enumerate(base['animations']) if n!=i),'Unrelated BB action modified')
    rt=out/'runtime'/(NAME+'.json');save(rt,new);bb=out/'guardian_skill_release_batch.bbmodel';save(bb,model)
    install=None
    if a.install:
        production=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations'/(NAME+'.json'))
        body.require(ref(production)['sha256']==ref(a.runtime)['sha256'],'Production Nova was edited')
        backup=out/(NAME+'.before.json');shutil.copy2(production,backup);shutil.copy2(rt,production)
        install=dict(backup=ref(backup),production=ref(production))
    save(out/'repair_record.json',dict(status='conditional_partial_body_scope_corrected',tool=ref(__file__),native_primary=ref(pp),
        previous_runtime=ref(a.runtime),runtime=ref(rt),base=ref(a.base),blockbench=ref(bb),install=install,
        mask_source=ref(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSuperAnimations.java')),
        source_role_presence=presence,source_primary_counts=selected.sum(axis=1).tolist(),target_track_count=len(tracks),
        geometry=new['body_geometry'],retarget_metrics=metrics,other_animations_preserved=len(base['animations'])-1,
        original_BB_and_model_rig_unchanged=True,source_pose_unchanged=True,native_complete_body_recovered=False,
        root_world_motion_added=False,compiled=False,packaged=False,game_executed=False,deployed=False))
    print(json.dumps(dict(runtime=str(rt),blockbench=str(bb),source_primary=selected.sum(axis=1).tolist(),geometry=new['body_geometry'])))


if __name__=='__main__':main()
