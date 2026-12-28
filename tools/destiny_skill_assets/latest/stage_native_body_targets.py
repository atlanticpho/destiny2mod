"""Stage the native ground bank with explicitly separated MC endpoint adapters.

Keeps native body-owner clips unchanged. Missing intermediate joints are only
admitted from the separately recorded accepted-target MC constraint conversion.
All state/angle/speed scheduling here belongs to Minecraft, not Destiny's graph.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import shutil
import sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
import numpy as np
from scipy.spatial.transform import Rotation
from collect_named_melee_actions import ref,save
from retarget_current_marksman_tp_candidate import require,validate_runtime_shape
from convert_native_locomotion import trajectory


def cycle(row, runtime, constrained):
    source=_project_path(Path(runtime['path']));require(ref(source)==runtime,'Runtime fingerprint changed')
    data=json.loads(source.read_bytes());validate_runtime_shape(data,max_length_ticks=1200)
    end=(row['source_frames']-1)*20/30;angle=position=0.
    for key,values in data['tracks'].items():
        first,last=np.array(values[0][1:]),np.array(values[-1][1:])
        if key.endswith('.rotation') or key.endswith('.joint_rotation'):
            angle=max(angle,float(np.degrees((Rotation.from_euler('xyz',first,degrees=True).inv()*Rotation.from_euler('xyz',last,degrees=True)).magnitude())))
        elif key.endswith('.position'):position=max(position,float(np.linalg.norm(last-first)))
    closure=20/30 if angle>1e-5 or position>1e-5 else 0
    return dict(clip=('ground_mc/' if constrained else 'ground/')+source.stem,source_end_ticks=end,loop_closure_ticks=closure,
        period_ticks=end+closure,cycle_distance_blocks=row['trajectory'].get('horizontal_cycle_distance_source_units',0)*row['metrics']['display_pixels_per_source_unit']/16,
        direction_source_forward_left=row['trajectory'].get('direction_source_forward_left'),source_loop_raw=row['source_loop_raw'],
        source=row['source'],runtime=runtime,all_mc_body_role_lanes_accepted=not constrained,
        body_admission='mc_accepted_targets_constraint' if constrained else 'native_accepted_body_roles',
        admitted_endpoint_owner_lanes=bool(data.get('admitted_endpoint_owner_lanes',False)),
        retarget_limb_constraint=data.get('retarget_limb_constraint'),source_primary_complete=False if constrained else data['source_coverage']['primary_counts']==[72,72,72],
        endpoint_rotation_delta_degrees=angle,endpoint_position_delta_pixels=position)


def turn(row,ready,link):
    raw=_project_path(Path(row['source']['path'])).read_bytes()
    with np.load(row['primary']['path']) as z:times=z['times_source_frames'].astype(float)
    _,arrays=trajectory(raw,row['source_frames'],times)
    if 'independent_rotation_xyzw' not in arrays:return None
    rotations=Rotation.from_quat(arrays['independent_rotation_xyzw'])
    angles=(rotations[0].inv()*rotations).as_euler('xyz');yaw=np.degrees(np.unwrap(angles[:,2]))
    if np.max(abs(angles[:,:2]))>1e-5 or not 1<abs(yaw[-1])<=180.01:return None
    require(np.min(np.diff(yaw)*np.sign(yaw[-1]))>=-1e-3,'Nonmonotone root turn')
    constrained=ready['body_admission']=='mc_accepted_targets_constraint'
    return dict(clip=ready['clip'],duration_ticks=float(times[-1]*20/30),facing_delta_degrees=float(-yaw[-1]),
        root_yaw_ticks_degrees=np.column_stack((times*20/30,-yaw)).tolist(),source_loop_raw=row['source_loop_raw'],
        all_mc_body_role_lanes_accepted=not constrained,body_admission=ready['body_admission'],admitted_endpoint_owner_lanes=constrained,
        retarget_limb_constraint=ready['retarget_limb_constraint'],playback='mc_once_per_stationary_turn',
        source=row['source'],primary=row['primary'],source_bank_reference=link,source_root_translation_applied=False)


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--conversions',type=Path,nargs='+',required=True)
    ap.add_argument('--constraints',type=Path,required=True);ap.add_argument('--references',type=Path,required=True)
    ap.add_argument('--contract',type=Path,required=True);ap.add_argument('--expected-contract-sha',required=True)
    ap.add_argument('--out',type=Path,required=True);ap.add_argument('--install',action='store_true');a=ap.parse_args()
    require(ref(a.contract)['sha256']==a.expected_contract_sha,'Contract changed')
    batches=[json.loads(p.read_bytes()) for p in a.conversions];first=batches[0]
    require(all(all(b[k]==first[k] for k in ('rig','skeleton','source_version')) for b in batches),'Source rig/version differs')
    rows={}
    for batch in batches:
        for row in batch['clips']:
            require(row['tag'] not in rows,'Repeated primary clip');rows[row['tag']]=row
    mc=json.loads(a.constraints.read_bytes());references=json.loads(a.references.read_bytes())
    require(mc['source_version']==references['source_version']==first['source_version'] and not mc['failures'],'Incomplete MC constraints')
    adapted={r['tag']:r for r in mc['clips']};ready={};pairs=[];out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    shutil.copy2(__file__,out/'stage_native_body_targets.executed.py');shutil.copy2(a.contract,out/'previous_guardian_ground_profiles.json')
    assets=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
    for tag,row in rows.items():
        require(ref(row['source']['path'])==row['source'] and ref(row['primary']['path'])==row['primary'],'Source fingerprint differs')
        if tag in adapted:
            require(adapted[tag]['primary']==row['primary'],'MC adapter source differs')
            runtime=adapted[tag]['runtime'];constrained=True
        else:
            require(row['source_group_raw8_hex']==row['target_group_raw8_hex'] and all(all(r['lanes']) for r in row['source_roles'].values()),'Unadmitted source body')
            runtime=row['runtime'];constrained=False
        ready[tag]=cycle(row,runtime,constrained)
        pairs.append((_project_path(Path(runtime['path'])),assets/'guardian_animations'/(ready[tag]['clip']+'.json')))
    profiles=[];gaps=[];used_turns=set()
    for weapon,stance,kind in sorted({(p['labels']['3'],p['labels']['1'],p['labels']['20']) for p in references['profile_context_probes']}):
        probes=[p for p in references['profile_context_probes'] if (p['labels']['3'],p['labels']['1'],p['labels']['20'])==(weapon,stance,kind)]
        groups={tuple(p['selection']['choices']) for p in probes};require(len(groups)==1 and len(next(iter(groups)))==1,'Sex differs; separate profile needed')
        group_id=next(iter(groups))[0];group=next(g for g in references['groups'] if g['group_index']==group_id)
        standing=[ready[r['clip']] for r in group['standing']];require(len(standing)==1 and standing[0]['source_loop_raw']==1,'Standing set differs')
        motions=[]
        for motion in group['motion_sets']:
            samples=[ready[s['clip']] for s in motion['samples'] if ready[s['clip']]['source_loop_raw']==1]
            if not samples:continue
            direction=samples[0]['direction_source_forward_left']
            require(direction is not None and all(np.linalg.norm(np.array(s['direction_source_forward_left'])-direction)<1e-4 for s in samples),'Motion direction differs')
            samples.sort(key=lambda s:s['cycle_distance_blocks']/s['period_ticks'])
            require(all(b['cycle_distance_blocks']/b['period_ticks']>a['cycle_distance_blocks']/a['period_ticks'] for a,b in zip(samples,samples[1:])),'Repeated speed')
            motions.append(dict(direction_source_forward_left=direction,cycles=samples))
        turns=[]
        for link in group['turn_candidates']:
            candidate=turn(rows[link['clip']],ready[link['clip']],link)
            if candidate:turns.append(candidate);used_turns.add(candidate['clip'])
            else:gaps.append(dict(context=weapon,stance=stance,clip=link['clip'],reason='turn_root_yaw_not_admitted'))
        profiles.append(dict(context=weapon+('_crouch' if stance=='crouch' else '')+'_'+kind,standing=standing[0],motion_sets=motions,turns=turns,source_bank_group=group_id,
            static_contexts=[p['labels'] for p in probes]))
    cycles={s['clip'] for p in profiles for s in [p['standing']]+[s for m in p['motion_sets'] for s in m['cycles']]}
    active=cycles|used_turns
    contract=dict(schema=1,source_version=first['source_version'],scope='conditional_native_ground_with_explicit_MC_endpoint_constraints',
        profiles=profiles,source_references=ref(a.references),conversions=[ref(p) for p in a.conversions],mc_constraints=ref(a.constraints),
        scheduler=dict(minimum_distance_blocks_per_tick=.001,maximum_left_fraction=.05,transition_ticks=2,stationary_turn_threshold_degrees=30,fast_turn_degrees_per_tick=9),
        unbound_runtime_resources=[dict(tag=t,clip=r['clip'],source_loop_raw=r['source_loop_raw'],source_bank_references=rows[t]['source_bank_references']) for t,r in ready.items() if r['clip'] not in active],
        binding_gaps=gaps,adaptation='MC observed displacement drives cycle phase; neighboring source directions and speeds blend. Stationary source-root turns play once with MC thresholds. 66 clips use accepted native endpoints/orientations plus MC two-bone retarget, preserving rejected53 group as unresolved. Native joint solve, live inputs, auxiliary composition, hand grip and events remain open.',
        unsupported=['independent_FP_base','native_weapon_grip_aim_fire_reload','native_original_IK_and_full53_tail'],compiled=False,packaged=False,game_verified=False,multiplayer_verified=False)
    save(out/'guardian_ground_profiles.json',contract);pairs.append((out/'guardian_ground_profiles.json',a.contract))
    for source,target in pairs:
        require(not target.exists() or ref(target)['sha256']==ref(source)['sha256'] or target==a.contract and ref(target)['sha256']==a.expected_contract_sha,'Refuse modified production file '+str(target))
    installed=[]
    if a.install:
        for source,target in pairs:
            target.parent.mkdir(parents=True,exist_ok=True)
            if not target.exists() or ref(target)['sha256']!=ref(source)['sha256']:shutil.copy2(source,target)
            installed.append(ref(target))
    save(out/'installation.json',dict(tool=ref(__file__),source_version=first['source_version'],contract=ref(out/'guardian_ground_profiles.json'),installed=installed,
        native_body_owner_resources=len(ready)-len(adapted),MC_constraint_resources=len(adapted),profiles=len(profiles),
        activated_cycle_clips=len(cycles),activated_turn_clips=len(used_turns),unbound=len(ready)-len(active),gaps=gaps,
        native_VM_executed=False,compiled=False,packaged=False,game_verified=False))
    print(json.dumps(dict(resources=len(ready),profiles=len(profiles),cycles=len(cycles),turns=len(used_turns),unbound=len(ready)-len(active))))


if __name__=='__main__':main()
