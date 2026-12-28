"""Verify recorded ADS adapters against each installed rig's original compositor."""
import argparse
import gc
from pathlib import Path
import numpy as np
from source_motion import read,write,sha
from source_ads_reference import load_reference,prepare_poses


def audit(inventory,oracle,output):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from decode_latest import LatestRuntime
    from check_source_pose_layers_native import create,adapt_clip
    from source_ads_fire_native import validate_pose_owner
    from inspect_clips import inspect
    from export_animations import local_channels
    from assemble_source_player import resolve_roles
    rows=[]
    for item in read(inventory)['weapons']:
        root=Path(item['root']);row=dict(weapon=item['weapon']);rows.append(row)
        try:
            reference=load_reference(root);row['reference']=reference.evidence
            report=read(root/'animation_research/ads_fire_decoded/report.json');validate_pose_owner(root,report)
            if not reference.requires_mapping:
                row.update(status='identity_original_pose_cache',clips=[])
                for clip in report['clips']:
                    path=root/'animation_research/ads_fire_decoded'/f"{clip['tag']}.npz"
                    if sha(path.read_bytes())!=clip['samples_sha256']:raise ValueError('Changed identity original pose cache')
                    row['clips'].append(dict(tag=clip['tag'],source_samples_sha256=clip['samples_sha256']))
                print(item['weapon'],row['status'],flush=True);continue
            owner=reference.evidence['owner'];source=root/'source/player_motion'
            runtime=LatestRuntime(source,owner['control']['tag'],owner['skeleton']['tag'],Path(oracle))
            sources={clip['tag']:(source/'raw'/f"{clip['tag']}.bin").read_bytes() for clip in report['clips']}
            stack=create(runtime,Path(owner['control']['path']).read_bytes(),sources)
            rig_path=root/'converted/first_person/rig.json'
            if not rig_path.exists():rig_path=root/'converted/rig.json'
            rig=read(rig_path);roles=resolve_roles(runtime.skeleton_rows,rig['source'])
            root_bone=next(r for r in rig['source'] if r['parent']==-1)
            name=rig['names'][str(root_bone['index'])] if 'names' in rig else 'weapon'
            row['clips']=[]
            for tag,raw in sources.items():
                header=inspect(raw,tag);accepted=stack.matching_prefix(adapt_clip(raw)[0])[1]+1
                controls=[]
                for phase in (0.,.25,.5,.75,1.):
                    stack.begin();stack.append(0,1.,[(tag,phase*(header['frames']-1),1.)]);stack.finalize()
                    controls.append(np.array(stack.evaluate(),copy=True))
                poses,evidence=prepare_poses(root,runtime,np.asarray(controls),accepted,reference)
                channels,error,_=local_channels(poses,runtime.skeleton_rows,rig,roles['camera'])
                if error>1e-5:raise ValueError('Retargeted ADS rig export roundtrip failed')
                entry=dict(tag=tag,accepted_controls=accepted,samples=len(controls),evidence=evidence,
                    roundtrip_error=error,control_delta_preserved=True)
                entry['weapon_channels']={bone:{kind:values.tolist() for kind,values in kinds.items()}
                    for bone,kinds in channels.items() if bone not in {'righthand','lefthand','righthand_pos','lefthand_pos','camera','view','idle_view'}}
                row['clips'].append(entry)
            row['status']='original_compositor_control_basis_verified'
            del stack,runtime;gc.collect()
        except Exception as error:row.update(status='failed',error=f'{type(error).__name__}: {error}')
        print(item['weapon'],row['status'],row.get('error',''),flush=True)
        write(output,dict(weapons=rows,complete=False))
    result=dict(weapons=rows,complete=True,failed=sum(r['status']=='failed' for r in rows),
        mapped=sum(r['status']=='original_compositor_control_basis_verified' for r in rows),
        identity=sum(r['status']=='identity_original_pose_cache' for r in rows))
    write(output,result);return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('inventory','oracle','output'):p.add_argument('--'+name,required=True,type=Path)
    a=p.parse_args();result=audit(a.inventory,a.oracle,a.output)
    if result['failed']:raise SystemExit(1)
