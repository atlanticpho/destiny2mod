"""Export audited original ADS progressive bone deltas to review artifacts.

The original layer is composed in control space before native FK. Exported
matrices post-multiply the corresponding parent-local bone matrix; they are
not a root-position shortcut. This helper does not modify production assets.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import gc
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from source_activity_layers import ActivityAssets
from source_ads_fire_native import selection
from source_motion import read,write,sha
from inspect_clips import inspect
from decode_latest import LatestRuntime
from check_source_pose_layers_native import create,adapt_clip
from assemble_source_player import resolve_roles
from export_animations import local_channels,JSON_REFLECTION


def _export_eligible(check):
    # User's installed animation channels use two decimal places. Preserve the
    # stricter audit residual separately rather than calling this exact.
    return all(b['max_position_error_model_units']<=.005 and
               b['max_rotation_error_radians']<=np.deg2rad(.005) and
               b['max_scale_error']<=1e-6 and b['max_delta_shear']<2e-5
               for b in check['bones'])


def _poses(assets,check,oracle):
    root=assets.root;d=assets.discovery;layer=check['source_route'];node=layer['selected_node']
    base=check['base_clip'];tag=node['clip'];raws={t:assets.load(t) for t in (base,tag)}
    rt=LatestRuntime(_project_path(root/'source/player_motion'),d['control']['tag'],d['skeleton']['tag'],_project_path(Path(oracle)))
    stack=create(rt,assets.load(d['control']['tag']),raws)
    reference=None
    if check.get('mc_reference') is not None:
        from source_ads_reference import load_reference,adapt_controls
        if sha(_project_path(Path(__file__)).with_name('source_ads_reference.py').read_bytes())!=check.get('mc_reference_implementation_sha256'):
            raise ValueError('ADS reference adapter changed since factorization audit')
        reference=load_reference(root)
        if reference.evidence!=check['mc_reference']:raise ValueError('ADS control reference changed since factorization audit')
    accepted=stack.matching_prefix(adapt_clip(raws[base])[0])[1]+1
    source_frames=inspect(raws[tag],tag)['frames'];phases=np.linspace(0,1,(source_frames-1)*4+1)
    weights=(0.,.5,1.);poses=[]
    for weight in weights:
        for phase in phases:
            stack.begin();stack.append(0,1.,[(base,0.,1.)])
            stack.append(layer['layer_id'],weight,[(tag,float(phase)*(source_frames-1),1.)]);stack.finalize()
            controls=stack.evaluate()
            if reference is not None:controls,_=adapt_controls(reference,controls,accepted,rt.rest)
            poses.append(rt.evaluate(controls))
    result=dict(poses=np.asarray(poses),skeleton=rt.skeleton_rows,phases=phases,weights=weights,
                source_frame_count=source_frames,source_duration_seconds=(source_frames-1)/30.,
                native_provenance=stack.provenance)
    del stack,rt;gc.collect();return result


def _local_delta_samples(source,rig):
    roles=resolve_roles(source['skeleton'],rig['source'])
    c,roundtrip,_=local_channels(source['poses'],source['skeleton'],rig,roles['camera'])
    width=len(source['phases']);bones=[]
    for name,channels in c.items():
        rotation=Rotation.from_euler('xyz',channels['rotation'],degrees=True).as_matrix()
        linear=rotation*np.asarray(channels['scale'])[:,None,:]
        reference=linear[0];reference_position=channels['position'][0]
        matrices=[];translations=[];quaternions=[];scales=[]
        for i in range(len(source['poses'])):
            matrix=np.eye(4);matrix[:3,:3]=np.linalg.solve(reference,linear[i])
            matrix[:3,3]=np.linalg.solve(reference,JSON_REFLECTION@(channels['position'][i]-reference_position))
            scale=np.linalg.norm(matrix[:3,:3],axis=0);r=matrix[:3,:3]/scale
            if np.max(abs(r.T@r-np.eye(3)))>=2e-5:raise ValueError('Non-TRS overlay matrix '+name)
            q=Rotation.from_matrix(r).as_quat()
            if q[3]<0:q=-q
            matrices.append(matrix.tolist());translations.append(matrix[:3,3].tolist())
            quaternions.append(q.tolist());scales.append(scale.tolist())
        reshape=lambda values:[values[i*width:(i+1)*width] for i in range(3)]
        rotation_magnitude=float(np.max(Rotation.from_quat(quaternions).magnitude()))
        bones.append(dict(bone=name,local_matrix_delta=reshape(matrices),translation=reshape(translations),
            rotation_xyzw=reshape(quaternions),scale=reshape(scales),
            maximum_overlay_rotation_radians=rotation_magnitude,
            rotation_is_zero=rotation_magnitude<1e-10))
    return bones,roundtrip


def build(audit_path,oracle,destination,idle_audit=None):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    report=read(audit_path);destination=_project_path(Path(destination));cache={};rows=[]
    if not report.get('complete'):raise ValueError('Factorization audit is incomplete')
    if idle_audit:
        idle=read(idle_audit)
        if not idle.get('complete'):raise ValueError('Idle audit is incomplete')
        by_weapon={w['weapon']:w for w in idle['weapons']}
        for weapon in report['weapons']:
            weapon['idle_route_status']=by_weapon.get(weapon['weapon'],{}).get('status','not_applicable')
            weapon.setdefault('checks',[]).extend(by_weapon.get(weapon['weapon'],{}).get('checks',[]))
    applicable=[c for w in report['weapons'] for c in w.get('checks',[]) if 'bones' in c]
    if any(w['status']=='unresolved' for w in report['weapons']) or any(not _export_eligible(c) for c in applicable):
        raise ValueError('At least one progressive route exceeds final export precision')
    for weapon in report['weapons']:
        checks=[c for c in weapon.get('checks',[]) if 'bones' in c]
        if not checks:
            rows.append(dict(weapon=weapon['weapon'],status='absent_progressive_route'));continue
        root=_project_path(Path(weapon['root']));a=ActivityAssets(root)
        rig_path=_project_path(root/'converted/first_person/rig.json');rig=read(rig_path);exports=[]
        path=destination/(weapon['weapon']+'.json')
        previous=read(path).get('overlays',[]) if path.exists() else []
        for check in checks:
            action=check.get('action','iron_sight_fire')
            from check_source_progressive_factorization_native import action_selection
            chosen=action_selection(a,action)
            if sha(rig_path.read_bytes())!=check['gun_rig_sha256']:raise ValueError('Gun rig changed since audit')
            if any(sha(a.load(tag))!=digest for tag,digest in check['source_owner_sha256'].items()):
                raise ValueError('Native source owner changed since audit')
            plan=a.plan(action,check['bank_row'],chosen['context'])
            layer=next(l for l in plan['layers'] if l['name_hash']=='8DAF79C2')
            if layer!=check['source_route']:raise ValueError('Original layer route changed since audit')
            node=layer['selected_node']
            old=next((o for o in previous if o['action']==action and o['bank_row']==check['bank_row'] and
                      o['base_clip']==check['base_clip'] and o['layer_clip']==node['clip'] and
                      o['source_owner_sha256']==check['source_owner_sha256'] and
                      o.get('mc_reference')==check.get('mc_reference') and
                      o.get('mc_reference_implementation_sha256')==check.get('mc_reference_implementation_sha256') and
                      'source_duration_seconds' in o and
                      o['gun_rig_sha256']==check['gun_rig_sha256'] and
                      o['original_inputs']['clock']==node['clock'] and
                      o['original_inputs']['weight_parameter']==node['weight_parameter']),None)
            if old:
                exports.append(old);continue
            key=check['owner_cache_key']
            if key not in cache:cache[key]=_poses(a,check,oracle)
            source=cache[key];bones,error=_local_delta_samples(source,rig)
            export=dict(schema=1,action=action,base_clip=check['base_clip'],bank_row=check['bank_row'],
                layer_id=layer['layer_id'],layer_name_hash=layer['name_hash'],layer_clip=node['clip'],
                source_owner_sha256=check['source_owner_sha256'],gun_rig_sha256=check['gun_rig_sha256'],
                mc_reference=check.get('mc_reference'),
                mc_reference_implementation_sha256=check.get('mc_reference_implementation_sha256'),
                phase_axis=source['phases'].tolist(),weight_axis=list(source['weights']),bones=bones,
                source_frame_count=source['source_frame_count'],source_duration_seconds=source['source_duration_seconds'],
                coordinate_space='runtime parent-local, before JSON_REFLECTION; translations in model units',
                matrix_encoding='row-major 4x4, column vectors; quaternion xyzw',
                matrix_application='M_final_local = M_base_local * Delta(phase, effective_layer_weight)',
                interpolation='phase and weight: linear translation/scale and shortest-path quaternion slerp',
                original_inputs=dict(weight_mode=node['weight_mode'],weight_parameter=node['weight_parameter'],
                    literal_weight=node['literal_weight'],clock=node['clock'],activity_weight='from original E30F60 ADS replacement',
                    flags=layer['flags'],source_node_offset=node['offset'],
                    effective_weight='native_layer_weight * incoming_activity_weight * global_fade; flag 0x2 bypasses global_fade',
                    shared_instance_policy='original identity/class merge; sum capped at 1 only on duplicate accumulation'),
                phase_policy='original LayerClock sample_seconds / original clip_duration; no guessed live parameter values',
                baseline=f'original absolute {action} at phase 0, then the recorded MC control basis if present; residual checked at base phases 0,0.5,1',
                strict_factorization_passed=check['passed'],within_final_export_precision=True,
                maximum_base_dependency_model_units=max(b['max_position_error_model_units'] for b in check['bones']),
                original_control_compositor_and_fk_executed=True,runtime_roundtrip_error=error,
                other_layers_assumed_commutative=False,full_dynamic_layer_stack_complete=False,runtime_installed=False)
            exports.append(export)
        actions={e['action'] for e in exports}
        continuous={'iron_sight_fire','iron_sight_idle'}<=actions
        transition=dict(idle_route_status=weapon.get('idle_route_status','not_audited'),
            continuous_state_parameter=continuous,
            rule='Preserve shared state parameter cache across action changes; blend each action with its own source activity weight' if continuous
                 else 'No authored idle progressive route; fade out the fire contribution with its activity transition weight. Do not persist it onto idle',
            apply_before_final_base_action_blend=True,reset_driver_on_fire_to_idle=False,
            isolated_idle_switch_without_activity_fade_supported=continuous)
        write(path,dict(schema=1,weapon=weapon['weapon'],overlays=exports,transition=transition,
            basis=dict(axes='RUNTIME_BASIS from export_animations.py',
                position='model units, parent-local; JSON_REFLECTION has already been applied to delta translation',
                pivot='apply to fully assembled local bone TRS, including source-bind pivot and animated position; never add this to world coordinates',
                hands='MC arm proxy contacts included as separate named local bones')))
        rows.append(dict(weapon=weapon['weapon'],status='exported_review_overlay',path=str(path),overlays=len(exports)))
        print(weapon['weapon'],'exported',flush=True)
    summary=dict(schema=1,weapons=rows,exported=sum(r['status']=='exported_review_overlay' for r in rows),
        absent=sum(r['status']=='absent_progressive_route' for r in rows),source_owner_samples=len(cache),
        mc_reference_applied=bool(report.get('mc_reference_applied')),
        original_control_compositor_and_fk_executed=True,original_live_inputs_invented=False,runtime_installed=False,
        mathematical_exact_factorization=False,acceptance='residual below existing two-decimal model-channel export precision')
    write(destination/'summary.json',summary);return summary


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--audit',required=True)
    p.add_argument('--oracle',required=True);p.add_argument('--output',required=True)
    p.add_argument('--idle-audit');args=p.parse_args()
    build(args.audit,args.oracle,args.output,args.idle_audit)
