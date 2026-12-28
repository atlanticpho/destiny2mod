"""Reproject current actor arms without decoding or replacing owned action data."""
import copy,shutil,uuid
from pathlib import Path
import sys
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from managed_research import reserve_backup,finish_backup,snapshot_copy
from source_motion import read,write,sha,skeleton_rows
from export_animations import local_channels,runtime_number
from package_current_weapon import mounts,install
import numpy as np

def run(root,resources):
    root=Path(root);stage=root/'converted/current_runtime';slug='weapon_'+root.name
    rig=read(stage/'rig.json');item=read(root/'api_inventory.json')
    if item['type']==18:return
    backup=root/'install_backups'/('forearm-'+uuid.uuid4().hex[:12])
    backup_reservation=reserve_backup(backup)
    animpath=stage/'animations'/(slug+'.animation.json');snapshot_copy(animpath,backup/animpath.name)
    snapshot_copy(stage/'rig.json',backup/'rig.json')
    finish_backup(backup_reservation)
    for hand in rig['hands'].values():hand['mc_forearm_length_adapter']=True
    write(stage/'rig.json',rig)
    # Only hand channels are replaced. Complete source weapon, auxiliary, audio,
    # firing and charge bindings remain byte-for-byte equivalent JSON values.
    handrig=copy.deepcopy(rig);handrig['source']=[];handrig['bone_names']={}
    anim=read(animpath);decoded=root/'current_complete_motion/runtime_v2';report=read(decoded/'decode_report.json');rows=[]
    def replace(name,path):
        poses=np.load(path)['object_poses'];channels,_,_=local_channels(poses,[],handrig,rig['source_roles']['camera'])
        for bone,kinds in channels.items():
            anim['animations'][name]['bones'][bone]={kind:{f'{i/30:.7f}':[runtime_number(v) for v in sample] for i,sample in enumerate(samples)} for kind,samples in kinds.items()}
        rows.append(dict(animation=name,source_pose_sha256=sha(path.read_bytes())))
    for row in report['clips']:replace('native.'+row['tag'].lower(),decoded/(row['tag']+'.npz'))
    charge=root/'current_complete_motion/charge_v1/report.json'
    if charge.exists():
        for i,row in enumerate(read(charge)['samples']):replace(row['animation'],charge.parent/(str(i)+'.npz'))
    write(animpath,anim);bound=mounts(root,stage,slug)
    datafile=stage/'data/guns'/(slug+'_data.json');data=read(datafile);data['projectile_muzzle']=bound['projectile_muzzle'];write(datafile,data)
    write(stage/'mc_forearm_adapter.json',dict(schema=1,backup=str(backup),frames=rows,
        policy='rigid MC skin arm length matches original elbow-to-contact distance; original palm contact and forearm rotation retained',
        sight='authored lateral sight alignment with original actor longitudinal eye relief',native_provider_reproduced=False))
    install(root,resources);print('CURRENT_ARM_REFIT',root.name,len(rows),flush=True)

if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser();p.add_argument('roster',type=Path);p.add_argument('--install',type=Path,required=True);a=p.parse_args()
    for root in sorted(a.roster.iterdir()):
        if root.name.isdecimal() and (root/'converted/current_runtime/rig.json').exists():run(root,a.install)
