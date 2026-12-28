"""MC limb adaptation of accepted native body/hand/foot target controls.

No source group is renamed, rejected controls are never treated as decoded,
and original primary samples remain immutable. The missing elbow/knee solve
is an explicit two-bone adapter using native bind lengths and accepted upper
joint orientation as pole/twist reference. It is not the original game's IK.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import json
import math
import shutil
import sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
import numpy as np
from scipy.spatial.transform import Rotation
import retarget_current_marksman_tp_candidate as body
from collect_named_melee_actions import ref,save


def limb(poses,bind,indexes):
    i,j,k=indexes
    lengths=np.array([np.linalg.norm(bind[j,4:7]-bind[i,4:7]),np.linalg.norm(bind[k,4:7]-bind[j,4:7])])
    target=poses[:,k,4:7]-poses[:,i,4:7];distance=np.linalg.norm(target,axis=1)
    body.require(distance.min()>1e-7 and lengths.min()>1e-7,'Degenerate accepted limb target')
    direction=target/distance[:,None]
    upper_rotation=Rotation.from_quat(poses[:,i,:4]).as_matrix()
    reference=upper_rotation@Rotation.from_quat(bind[i,:4]).as_matrix().T
    # This pole only consumes the accepted upper-joint rotation and bind data.
    # The rejected forearm/calf C8 output never supplies an animated elbow/knee.
    pole=reference@(bind[j,4:7]-bind[i,4:7])
    pole-=direction*np.sum(pole*direction,axis=1)[:,None]
    fallback=np.linalg.norm(pole,axis=1)<1e-7
    for axis in (0,2,1):
        alternate=upper_rotation[:,:,axis]-direction*np.sum(upper_rotation[:,:,axis]*direction,axis=1)[:,None]
        use=fallback&(np.linalg.norm(alternate,axis=1)>1e-7)
        pole[use]=alternate[use];fallback=np.linalg.norm(pole,axis=1)<1e-7
    body.require(not fallback.any(),'No retarget pole')
    pole/=np.linalg.norm(pole,axis=1)[:,None]
    reach=np.clip(distance,abs(lengths[0]-lengths[1])+1e-7,lengths.sum()-1e-7)
    along=(lengths[0]**2-lengths[1]**2+reach**2)/(2*reach)
    height=np.sqrt(np.maximum(0,lengths[0]**2-along**2))
    upper=direction*along[:,None]+pole*height[:,None]
    lower=direction*reach[:,None]-upper
    ru,fu=body.align(body.C@reference@body.C.T,upper@body.C.T)
    rl,fl=body.align(body.C@reference@body.C.T,lower@body.C.T)
    residual=distance-reach
    body.require(np.max(np.abs(np.linalg.norm(upper,axis=1)-lengths[0]))<1e-5
        and np.max(np.abs(np.linalg.norm(lower,axis=1)-lengths[1]))<1e-5,'Two-bone length mismatch')
    return ru,ru.transpose(0,2,1)@rl,dict(bind_lengths_source_units=lengths.tolist(),
        target_residual_source_units=residual.tolist(),max_residual_fraction_of_bind_reach=float(np.abs(residual).max()/lengths.sum()),
        original_intermediate_control_used=False,original_IK_recovered=False,twist_reference='accepted upper-joint orientation relative to bind',
        source_wrist_or_foot_rotation_not_restored=True,twist_axis_fallbacks=fu+fl)


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--conversions',type=Path,nargs='+',required=True)
    ap.add_argument('--base',type=Path,required=True);ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--domain',choices=('ground','airborne','pose'),default='ground')
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False);(out/'runtime').mkdir()
    shutil.copy2(__file__,out/'retarget_native_body_targets.executed.py')
    batches=[json.loads(p.read_bytes()) for p in a.conversions];first=batches[0]
    body.require(all(all(b[k]==first[k] for k in ('rig','skeleton','source_version')) for b in batches),'Source rig/version differs')
    rows=[r for b in batches for r in b['clips'] if r['source_group_raw8_hex']!=r['target_group_raw8_hex'] or not all(all(v['lanes']) for v in r['source_roles'].values())]
    body.require(len({r['tag'] for r in rows})==len(rows),'Overlapping primary clips')
    base=json.loads(a.base.read_bytes());model=copy.deepcopy(base);groups=body.target_groups(base)
    report=dict(status='started',tool=ref(__file__),conversions=[ref(p) for p in a.conversions],base=ref(a.base),
        source_version=first['source_version'],rig=first['rig'],skeleton=first['skeleton'],domain=a.domain,clips=[],failures=[],native_VM_executed=False,
        limitations=['Rejected source-group tails remain undecoded/unbound. Only admitted body targets/orientations are consumed; admitted finger controls do not supply missing elbows or knees.',
            'MC two-bone constraints use native bind lengths; source live IK, joint pole limits and ground contact adjustment are not recovered.',
            'MC arm/leg proportions differ from native bind proportions; native target-space reach is not exact MC wrist/foot position.',
            'Lower-joint twist uses the accepted upper-joint reference; native wrist/finger/foot orientation and weapon grip remain open.'])
    for row in rows:
        try:
            body.require(ref(row['source']['path'])==row['source'] and ref(row['primary']['path'])==row['primary'],'Source fingerprint changed')
            with np.load(row['primary']['path']) as z:
                poses=z['conditional_object_poses'].astype(float);bind=z['source_bind'].astype(float)
                names={f'{int(h):08X}':i for i,h in enumerate(z['name_hashes'])};ids={r:names[h] for r,h in body.ROLE_HASHES.items()}
                inverse={int(t):i for i,t in enumerate(z['descriptor_output_targets'])}
                selected=z['selected_primary_presence_scale_rotation_translation'].copy();times=z['times_source_frames'].astype(float)*20/30
            body.require(selected.shape==(3,72),'Unexpected accepted source extent')
            counts=selected.sum(axis=1).tolist()
            body.require(len(set(counts))==1 and counts[0] in (19,49) and selected[:,:counts[0]].all()
                and not selected[:,counts[0]:].any(),'Unexpected accepted source domain')
            required=('pelvis','chest','head','leftArm','rightArm','leftHand','rightHand','leftLeg','rightLeg','leftFoot','rightFoot')
            body.require(all(selected[:,inverse[ids[r]]].all() for r in required),'Unaccepted input target/upper owner')
            missing=[inverse[ids[r]] for r in ('leftForearm','rightForearm','leftCalf','rightCalf')]
            body.require(not selected[:,missing].any(),'This adapter only supplies wholly absent intermediate owners')
            tracks,metrics=body.retarget_body(poses,bind,ids,times);constraints={}
            for part,(child,end) in body.LIMBS.items():
                ru,joint,receipt=limb(poses,bind,[ids[r] for r in (part,child,end)])
                tracks[part+'.rotation']=np.column_stack((times,body.angles(ru)[0])).tolist()
                tracks[part+'.joint_rotation']=np.column_stack((times,body.angles(joint)[0])).tolist()
                d=joint[:,:,1]
                tracks[part+'.bend']=np.column_stack((times,np.rad2deg(np.unwrap(np.arctan2(d[:,0],d[:,2]))),np.rad2deg(np.arccos(np.clip(d[:,1],-1,1))),np.zeros(len(times)))).tolist()
                constraints[part]=receipt
            name='native_245048_'+a.domain+'_mc_'+row['tag'].lower()
            runtime=dict(length_ticks=math.ceil(times[-1]),rig='blockbench_local_v2',interpolation='linear',blend_in_ticks=0,blend_out_ticks=0,
                tracks=tracks,source_clip=row['tag'],source_version=first['source_version'],source_end_ticks=float(times[-1]),
                target_view='tp',target_scope='body_mc_constraints',source_primary_counts=counts,
                admitted_endpoint_owner_lanes=True,all_mc_body_role_lanes_accepted=False,retarget_limb_constraint='mc_two_bone_native_bind',
                missing_native_joint_controls=sorted(missing),source_primary=row['primary'],constraints=constraints,
                source_loop_raw=row['source_loop_raw'],source_trajectory=row['trajectory'],complete_native_composition=False,
                reference_policy=report['limitations'],source_time_policy='MC source frames *20/30; original event scheduling not inferred.')
            body.validate_runtime_shape(runtime,max_length_ticks=1200);path=out/'runtime'/(name+'.json');save(path,runtime)
            animation=body.blockbench_animation(name,runtime,groups);animation['loop']='loop' if row['source_loop_raw'] else 'once';animation['length']=float(times[-1]/20)
            model['animations'].append(animation)
            report['clips'].append(dict(tag=row['tag'],name=name,source=row['source'],primary=row['primary'],runtime=ref(path),
                source_frames=row['source_frames'],source_loop_raw=row['source_loop_raw'],source_bank_references=row['source_bank_references'],
                source_group_raw8_hex=row['source_group_raw8_hex'],target_group_raw8_hex=row['target_group_raw8_hex'],
                metrics=metrics,constraints=constraints,trajectory=row['trajectory']))
        except Exception as e:report['failures'].append(dict(tag=row['tag'],error=repr(e)))
    body.require(model['animations'][:len(base['animations'])]==base['animations'] and all(model[k]==base[k] for k in base if k!='animations'),'Base geometry/animations changed')
    bb=out/'guardian_native_body_targets_research.bbmodel';save(bb,model)
    report.update(status='mc_body_target_constraints_converted',converted=len(report['clips']),blockbench=ref(bb),
        previous_animations_preserved=len(base['animations']),total_animations=len(model['animations']),integrated=0,compiled=False,packaged=False,game_verified=False)
    save(out/'output_index.json',report);print(json.dumps(dict(converted=len(report['clips']),failed=len(report['failures']),blockbench=str(bb))))


if __name__=='__main__':main()
