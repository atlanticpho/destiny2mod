"""Audit actual ADS progressive routes using original control composition/FK.

No property values are supplied or guessed: layer sample phase and weight are
explicit factorization probes. Owner-rig sampling is shared only by raw bytes;
every gun's final weapon and hand rig receives an independent local-pose check.
"""
import argparse
import gc
import json
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from source_motion import read,write,sha
from source_activity_layers import ActivityAssets
from source_ads_fire_native import selection
from inspect_clips import inspect
from decode_latest import LatestRuntime
from check_source_pose_layers_native import create,adapt_clip
from assemble_source_player import resolve_roles
from export_animations import local_channels,JSON_REFLECTION

PHASES=(0.,.5,1.)
KEYS=[(b,w,p) for b in PHASES for w in PHASES for p in PHASES]
LIMITS=dict(position_model_units=0.0001,rotation_radians=0.00001,scale=0.000001)


def local_factorization(poses,skeleton,rig):
    roles=resolve_roles(skeleton,rig['source'])
    channels,error,_=local_channels(poses,skeleton,rig,roles['camera'])
    indices={k:i for i,k in enumerate(KEYS)};bones=[]
    for name,c in channels.items():
        rotations=Rotation.from_euler('xyz',c['rotation'],degrees=True).as_matrix()
        linear=rotations*np.asarray(c['scale'])[:,None,:]
        deltas={}
        for i,key in enumerate(KEYS):
            j=indices[(key[0],0.,0.)];m=np.eye(4)
            m[:3,:3]=np.linalg.solve(linear[j],linear[i])
            m[:3,3]=np.linalg.solve(linear[j],JSON_REFLECTION@(c['position'][i]-c['position'][j]))
            deltas[key]=m
        maximum_position=maximum_rotation=maximum_scale=maximum_shear=0.
        for (b,w,p),actual in deltas.items():
            expected=deltas[(0.,w,p)];base=linear[indices[(b,0.,0.)]]
            # Position error is reconstructed in the true parent-local frame,
            # not measured only in the delta's rotated coordinate system.
            maximum_position=max(maximum_position,float(np.linalg.norm(base@(expected[:3,3]-actual[:3,3]))))
            size=np.linalg.norm(actual[:3,:3],axis=0);rotation=actual[:3,:3]/size
            size0=np.linalg.norm(expected[:3,:3],axis=0);rotation0=expected[:3,:3]/size0
            maximum_rotation=max(maximum_rotation,float(Rotation.from_matrix(rotation0.T@rotation).magnitude()))
            maximum_scale=max(maximum_scale,float(np.max(abs(size-size0))))
            maximum_shear=max(maximum_shear,float(np.max(abs(rotation.T@rotation-np.eye(3)))))
        passed=(maximum_position<=LIMITS['position_model_units'] and
                maximum_rotation<=LIMITS['rotation_radians'] and maximum_scale<=LIMITS['scale'] and
                maximum_shear<2e-5)
        bones.append(dict(bone=name,passed=passed,max_position_error_model_units=maximum_position,
            max_rotation_error_radians=maximum_rotation,max_scale_error=maximum_scale,max_delta_shear=maximum_shear,
            local_post_delta_grid=[[deltas[(0.,w,p)].tolist() for p in PHASES] for w in PHASES]))
    return dict(passed=all(b['passed'] for b in bones),runtime_roundtrip_error=error,bones=bones)


def sample(a,plan,layer,oracle,reference=None):
    d=a.discovery;root=a.root;node=layer['selected_node'];base=plan['clip'];tag=node['clip']
    sources={t:a.load(t) for t in (base,tag)}
    rt=LatestRuntime(root/'source/player_motion',d['control']['tag'],d['skeleton']['tag'],Path(oracle))
    stack=create(rt,a.load(d['control']['tag']),sources)
    counts={t:inspect(raw,t)['frames']-1 for t,raw in sources.items()}
    prefix={t:stack.matching_prefix(adapt_clip(raw)[0])[1]+1 for t,raw in sources.items()}
    poses=[];reference_checks=None
    for b,w,p in KEYS:
        stack.begin();stack.append(0,1.,[(base,b*counts[base],1.)])
        stack.append(layer['layer_id'],w,[(tag,p*counts[tag],1.)]);stack.finalize()
        controls=stack.evaluate()
        if reference is not None:
            from source_ads_reference import adapt_controls
            controls,reference_checks=adapt_controls(reference,controls,prefix[base],rt.rest)
        poses.append(rt.evaluate(controls))
    result=dict(poses=np.asarray(poses),skeleton=rt.skeleton_rows,
        accepted_controls=prefix,source_frame_counts={t:n+1 for t,n in counts.items()},
        native_provenance=stack.provenance,
        mc_reference=None if reference is None else reference.evidence,
        mc_reference_checks=reference_checks)
    del stack,rt;gc.collect()
    return result


def action_selection(assets,action):
    if action=='iron_sight_fire':return selection(assets.root)
    from decode_action_selectors import fnv
    from player_motion import conditional_choices
    rows=[r for r in assets.selectors['actions'] if r['action_hash']==fnv(action)]
    if not rows:return dict(status='absent',choices=[])
    if len(rows)!=1:raise ValueError('Ambiguous original action')
    variants=conditional_choices(rows[0],assets.fixed,assets.registry)
    if any(v.get('choices') is None for v in variants):raise ValueError('Unresolved original action branch')
    signatures={tuple((c['bank_row'],c['clip'],c['weight']) for c in v['choices']) for v in variants}
    if len(signatures)!=1:raise ValueError('Distinct original action branches need explicit input')
    v=variants[0]
    return dict(status='resolved',choices=v['choices'],context={**assets.fixed,**v['runtime_conditions']})


def audit(inventory,oracle,output,action='iron_sight_fire',mc_reference=False):
    cache={};weapons=[]
    for item in read(inventory)['weapons']:
        root=Path(item['root']);row=dict(weapon=item['weapon'],root=str(root));weapons.append(row)
        try:
            a=ActivityAssets(root);chosen=action_selection(a,action)
            reference=None;reference_implementation=None
            if mc_reference:
                from source_ads_reference import load_reference
                reference=load_reference(root)
                reference_implementation=sha(Path(__file__).with_name('source_ads_reference.py').read_bytes())
            if chosen['status']=='absent':
                row.update(status='absent_ads_action',checks=[]);continue
            checks=[];row['checks']=checks
            for choice in chosen['choices']:
                plan=a.plan(action,choice['bank_row'],chosen['context'])
                layers=[l for l in plan['layers'] if l['name_hash']=='8DAF79C2']
                if not layers:
                    checks.append(dict(bank_row=choice['bank_row'],base_clip=choice['clip'],status='absent_route'))
                    continue
                if len(layers)!=1:raise ValueError('Ambiguous progressive layer descriptor')
                layer=layers[0];node=layer['selected_node']
                if layer['status']=='no_match':
                    checks.append(dict(bank_row=choice['bank_row'],status='no_matching_node',layer=layer));continue
                if layer['status']!='resolved' or node is None:raise ValueError('Unresolved progressive layer condition')
                if layer['family']!='primary':raise ValueError('Progressive layer is not a primary clip')
                tags=[a.discovery['control']['tag'],a.discovery['skeleton']['tag'],choice['clip'],node['clip']]
                owner={t:sha(a.load(t)) for t in tags}
                reference_hashes=None if reference is None else [
                    None if reference.source_base is None else sha(reference.source_base.tobytes()),
                    None if reference.target_base is None else sha(reference.target_base.tobytes())]
                key=sha(json.dumps([owner,layer['layer_id'],reference_hashes,reference_implementation],sort_keys=True).encode())
                reused=key in cache
                if not reused:cache[key]=sample(a,plan,layer,oracle,reference)
                source=cache[key];rig_path=root/'converted/first_person/rig.json';rig=read(rig_path)
                result=local_factorization(source['poses'],source['skeleton'],rig)
                checks.append(dict(action=action,bank_row=choice['bank_row'],base_clip=choice['clip'],layer_clip=node['clip'],
                    status='factorized_within_tolerance' if result['passed'] else 'base_dependent',
                    source_route=layer,source_owner_sha256=owner,owner_cache_key=key,owner_sample_reused=reused,
                    gun_rig_sha256=sha(rig_path.read_bytes()),accepted_controls=source['accepted_controls'],
                    mc_reference=None if reference is None else reference.evidence,
                    mc_reference_implementation_sha256=reference_implementation,
                    mc_reference_checks=source['mc_reference_checks'],
                    source_frame_counts=source['source_frame_counts'],probe_samples=27,**result))
            row['status']='base_dependent' if any(c['status']=='base_dependent' for c in checks) else (
                'factorized_within_tolerance' if any(c['status']=='factorized_within_tolerance' for c in checks) else 'absent_progressive_route')
        except Exception as error:
            row.update(status='unresolved',reason=f'{type(error).__name__}: {error}')
        print(row['weapon'],row['status'],flush=True)
        write(output,dict(schema=1,weapons=weapons,complete=False))
    counts={status:sum(w['status']==status for w in weapons) for status in sorted({w['status'] for w in weapons})}
    result=dict(schema=1,action=action,weapons=weapons,complete=True,counts=counts,owner_samples=len(cache),
        mc_reference_applied=mc_reference,
        unique_native_probe_count=len(cache)*27,base_phases=PHASES,driver_phases=PHASES,weights=PHASES,
        tolerances=LIMITS,original_control_compositor_and_fk_executed=True,
        external_parameter_inputs_guessed=False,rig_validation='Independent per gun, including MC hand contacts',
        all_applicable_passed=not any(w['status'] in ('unresolved','base_dependent') for w in weapons),
        limitations=['Sampled phase grid, not a proof for unsampled nonlinear curves',
                     'Other layers and source order must remain explicit',
                     'Weight/driver production is a separate original parameter program'],runtime_installed=False)
    write(output,result);print(counts,flush=True);return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--inventory',required=True)
    p.add_argument('--oracle',required=True);p.add_argument('--output',required=True)
    p.add_argument('--action',default='iron_sight_fire');p.add_argument('--mc-reference',action='store_true');args=p.parse_args()
    audit(args.inventory,args.oracle,args.output,args.action,args.mc_reference)
