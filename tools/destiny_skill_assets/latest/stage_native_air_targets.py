"""Stage owned default air choices using native body roles or explicit MC targets.

Does not choose another context0 branch, guess unnamed phases, or change server
jump/glide timing. The exact static registered-context probes remain evidence,
not a recovered live action producer.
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
from collect_named_melee_actions import ref,save
from retarget_current_marksman_tp_candidate import require,validate_runtime_shape
import numpy as np
from scipy.spatial.transform import Rotation


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--conversions',type=Path,nargs='+',required=True)
    ap.add_argument('--constraints',type=Path,required=True);ap.add_argument('--references',type=Path,required=True)
    ap.add_argument('--contract',type=Path,required=True);ap.add_argument('--expected-contract-sha',required=True)
    ap.add_argument('--out',type=Path,required=True);ap.add_argument('--install',action='store_true');a=ap.parse_args()
    require(ref(a.contract)['sha256']==a.expected_contract_sha,'Contract changed')
    batches=[json.loads(p.read_bytes())for p in a.conversions];first=batches[0]
    require(all(all(b[k]==first[k]for k in ('rig','skeleton','source_version'))for b in batches),'Source rig/version differs')
    rows={}
    for b in batches:
        for r in b['clips']:require(r['tag']not in rows,'Repeated source clip');rows[r['tag']]=r
    mc=json.loads(a.constraints.read_bytes());refs=json.loads(a.references.read_bytes())
    require(mc['source_version']==refs['source_version']==first['source_version'] and not mc['failures'],'MC conversion incomplete')
    adapted={r['tag']:r for r in mc['clips']};ready={};out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    shutil.copy2(__file__,out/'stage_native_air_targets.executed.py');shutil.copy2(a.contract,out/'previous_guardian_airborne_profiles.json')
    pairs=[];assets=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
    for tag,row in rows.items():
        require(ref(row['source']['path'])==row['source'] and ref(row['primary']['path'])==row['primary'],'Source changed')
        constrained=tag in adapted
        if constrained:require(adapted[tag]['primary']==row['primary'],'MC primary source differs');runtime=adapted[tag]['runtime']
        else:
            require(row['source_group_raw8_hex']==row['target_group_raw8_hex'] and all(all(v['lanes'])for v in row['source_roles'].values()),'Unadmitted source body')
            runtime=row['runtime']
        require(ref(runtime['path'])==runtime,'Runtime changed');data=json.loads(_project_path(Path(runtime['path'])).read_bytes());validate_runtime_shape(data,max_length_ticks=1200)
        closure=0.;angle=position=0.
        if row['source_loop_raw']:
            for key,values in data['tracks'].items():
                start,end=np.array(values[0][1:]),np.array(values[-1][1:])
                if key.endswith('.rotation')or key.endswith('.joint_rotation'):
                    angle=max(angle,float(np.degrees((Rotation.from_euler('xyz',start,degrees=True).inv()*Rotation.from_euler('xyz',end,degrees=True)).magnitude())))
                elif key.endswith('.position'):position=max(position,float(np.linalg.norm(end-start)))
            if angle>1e-5 or position>1e-5:closure=20/30
        clip=('airborne_mc/'if constrained else'airborne/')+_project_path(Path(runtime['path'])).stem
        ready[tag]=dict(clip=clip,source_end_ticks=(row['source_frames']-1)*20/30,source_loop_raw=row['source_loop_raw'],loop_closure_ticks=closure,
            endpoint_rotation_delta_degrees=angle,endpoint_position_delta_pixels=position,
            all_mc_body_role_lanes_accepted=not constrained,body_admission='mc_accepted_targets_constraint'if constrained else'native_accepted_body_roles',
            admitted_endpoint_owner_lanes=constrained,retarget_limb_constraint=data.get('retarget_limb_constraint'),source=row['source'],primary=row['primary'],runtime=runtime)
        pairs.append((_project_path(Path(runtime['path'])),assets/'guardian_animations'/(clip+'.json')))
    labels={r['action_key']:r['label']for r in refs['routes']};by_hash={r['hash64']:r['clip']for r in refs['routes']}
    profiles=[];bound=set();gaps=[]
    for weapon,kind in sorted({(p['labels']['3'],p['labels']['20'])for p in refs['static_context_probes']}):
        actions={};selected={}
        for label in ('double_jump','airborne','glide_activate','glide','glide_deactivate'):
            probes=[p for p in refs['static_context_probes']if p['labels']['3']==weapon and p['labels']['20']==kind and labels[p['action_key']]==label]
            choices={tuple(by_hash[c['hash64']]for c in p['selection']['choices'])for p in probes}
            require(len(probes)==2 and len(choices)==1 and len(next(iter(choices)))==1,'Sex/choice differs; separate profile required')
            tag=next(iter(choices))[0];selected[label]=tag
            if tag in ready:actions[label]=ready[tag];bound.add(tag)
            else:gaps.append(dict(context=weapon,guardian_class=kind,action=label,selected_tag=tag,reason='not_admitted'))
        profiles.append(dict(context=weapon+'_'+kind,actions=actions,selected_source_tags=selected,sex_static_probes_agree=True,
            source_contexts=['stand','combat','airborne'],context0='root_default',live_assignment_verified=False))
    contract=dict(schema=1,source_version=first['source_version'],scope='conditional_native_air_with_explicit_MC_endpoint_constraints',
        references=ref(a.references),conversions=[ref(p)for p in a.conversions],mc_constraints=ref(a.constraints),profiles=profiles,
        scheduler=dict(phase_transition_ticks=2,action_blend_in_ticks=2,action_blend_out_ticks=3),
        adaptation=['Exact default context0 static choices only; no substitution from unbound context branches.',
            'Existing server HUNTER_JUMP/action38/action39 identities and lifetime stay authoritative.',
            'MC action elapsed/normalized lifetime, source frame*20/30 and observed airborne clock drive presentation; not native phase consumers.',
            'Loop endpoint mismatch gets one source-frame of MC quaternion closure; all source keys remain unchanged.',
            'Rejected53 tail and unauthored intermediate joints remain open; MC endpoint adapter uses accepted native goals and bind lengths.',
            'No FP body reuse, root displacement, original weapon grip, original IK or new event timing.'],
        unbound_runtime_resources=[dict(tag=t,**r)for t,r in ready.items()if t not in bound],context_gaps=gaps,
        source_keys_without_phase_binding=[r for r in refs['routes']if r['label']is None or r['label']=='land_hard'],
        complete_native_composition=False,native_runtime_inputs_verified=False,compiled=False,packaged=False,game_verified=False,multiplayer_verified=False)
    save(out/'guardian_airborne_profiles.json',contract);pairs.append((out/'guardian_airborne_profiles.json',a.contract))
    for source,target in pairs:
        require(not target.exists()or ref(target)['sha256']==ref(source)['sha256']or target==a.contract and ref(target)['sha256']==a.expected_contract_sha,'Refuse modified production file '+str(target))
    installed=[]
    if a.install:
        for source,target in pairs:
            target.parent.mkdir(parents=True,exist_ok=True)
            if not target.exists()or ref(target)['sha256']!=ref(source)['sha256']:shutil.copy2(source,target)
            installed.append(ref(target))
    save(out/'installation.json',dict(tool=ref(__file__),source_version=first['source_version'],contract=ref(out/'guardian_airborne_profiles.json'),installed=installed,
        native_body_owner_resources=len(ready)-len(adapted),MC_constraint_resources=len(adapted),profiles=len(profiles),
        source_bound_distinct_clips=len(bound),unbound=len(ready)-len(bound),context_gaps=gaps,native_VM_executed=False,compiled=False,packaged=False,game_verified=False))
    print(json.dumps(dict(resources=len(ready),profiles=len(profiles),bound=len(bound),unbound=len(ready)-len(bound),gaps=len(gaps))))


if __name__=='__main__':main()
