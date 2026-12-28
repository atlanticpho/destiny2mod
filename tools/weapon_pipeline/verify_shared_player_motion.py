"""Check every exported shared-control delta against the preserved source samples."""
import argparse
from pathlib import Path
import numpy as np
from source_motion import read,write,sha
from complete_mountaintop_motion import control_matrices
from shared_player_motion import compatible_prefix,complete_absolute_prefix
from source_motion import skeleton_rows


def verify(root):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    root=Path(root);out=root/'converted';decoded=root/'animation_research/player_decoded'
    discovery=read(out/'player_motion_discovery.json')['resources'];source=root/'source/player_motion/raw'
    target=(source/f"{discovery['control']['tag']}.bin").read_bytes()
    bones=skeleton_rows((source/f"{discovery['skeleton']['tag']}.bin").read_bytes())
    checked=[]
    for row in read(decoded/'decode_report.json')['clips']:
        if not row.get('shared_control_transfer'):continue
        if row.get('source_layer'):
            from source_layer_selection import select_sprint_node
            from decode_action_selectors import decode_layer_links
            folder=root/'source/player_layers'
            table=(folder/'raw'/f"{row['source_layer']['target']}.bin").read_bytes()
            if sha(table)!=row['source_layer_sha256']:raise ValueError('Changed layer dispatch bytes')
            links={v['hash64']:v['target'] for v in read(folder/'hash64_links.json')}
            slug='weapon_'+str(read(root/'api_inventory.json')['hash'])
            node,selection=select_sprint_node(table,decode_layer_links(table,links,{}),read(out/'native'/f'{slug}_player_selectors.json'))
            if node!=row['source_node'] or (row.get('source_layer_selection') and selection!=row['source_layer_selection']):
                raise ValueError('Changed source sprint dispatch selection')
        path=decoded/f"{row['tag']}.npz"
        if sha(path.read_bytes())!=row['sample_sha256']:raise ValueError('Changed sampled animation: '+row['tag'])
        provider=row['provider'];raw=Path(provider['folder'])/'raw'
        rig=(raw/f"{provider['rig']}.bin").read_bytes();skeleton=(raw/f"{provider['skeleton']}.bin").read_bytes()
        if sha(rig)!=provider['rig_sha256'] or sha(skeleton)!=provider['skeleton_sha256']:
            raise ValueError('Changed shared control provider')
        count=row['common_controls']
        independent=provider.get('rest_independent',False)
        if independent:
            from inspect_clips import inspect
            paths=[source/f"{row['tag']}.bin",root/'source/player_layers/raw'/f"{row['tag']}.bin"]
            clip=next((p for p in paths if p.exists()),None)
            if clip is None or sha(clip.read_bytes())!=row['sha256'] or not complete_absolute_prefix(inspect(clip.read_bytes(),row['tag']),count):
                raise ValueError('Shared clip does not overwrite its complete absolute prefix')
        if not compatible_prefix(target,rig,bones,skeleton_rows(skeleton),count,rest_independent=independent):raise ValueError('Incompatible common controls')
        data=np.load(path);controls=data['controls'];originals=data['shared_original_controls']
        source_inv=np.linalg.inv(control_matrices(data['source_base_controls']))
        target_inv=np.linalg.inv(control_matrices(data['target_base_controls']))
        hold_tag=row['source_hold_clip'] if row.get('source_layer') else row['target_hold_clip']
        hold=np.load(decoded/f'{hold_tag}.npz')['controls'][0]
        error=0.;tail_error=0.;motion=0.
        for pose,original in zip(controls,originals):
            source_delta=source_inv@control_matrices(original[:count])
            target_delta=target_inv@control_matrices(pose[:count])
            error=max(error,float(np.max(np.abs(target_delta-source_delta))))
            if len(pose)>count:tail_error=max(tail_error,float(np.max(np.abs(control_matrices(pose[count:])-control_matrices(hold[count:])))))
            motion=max(motion,float(np.max(np.abs(control_matrices(pose)-control_matrices(controls[0])))))
        if error>1e-5 or tail_error>1e-5:raise ValueError(f"Lost source delta or target weapon pose: {row['tag']}: {error}, {tail_error}")
        if row.get('source_layer') and motion<1e-5:raise ValueError('Sprint is only a static holding pose')
        checked.append(dict(clip=row['tag'],samples=len(controls),controls=count,
            source_dispatch_verified=bool(row.get('source_layer')),
            max_delta_matrix_error=error,max_weapon_tail_error=tail_error,motion_matrix_range=motion))
    if not checked:raise ValueError('No shared samples to verify')
    result=dict(passed=True,clips=len(checked),samples=sum(r['samples'] for r in checked),
        max_delta_matrix_error=max(r['max_delta_matrix_error'] for r in checked),
        checks=checked,original_layer_program_recovered=False,in_game_acceptance=False)
    write(out/'shared_player_motion_validation.json',result);print({k:v for k,v in result.items() if k!='checks'});return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);a=p.parse_args();verify(a.root)
