"""Restore the established shared-hold retarget before current native FK/IK.

Preserve original decoded samples, weapon geometry, thermal/audio schedules and
all unrelated channels. New complete poses and per-file backups are reviewable.
"""
import argparse,copy,json,shutil
from pathlib import Path
from current_weapon_motion import CurrentWeaponMotion,np
from current_pose_selection import groups
from source_motion import read,write,sha
from export_animations import local_channels,runtime_number

def run(roster,resources,output):
    output=Path(output);output.mkdir(parents=True,exist_ok=False)
    receipt=dict(scope='source shared-hold retarget and exported channels; client validation pending',weapons=[],files=[])
    for root in sorted(Path(roster).iterdir()):
        stage=root/'converted/current_runtime'
        if not root.name.isdecimal() or not (stage/'rig.json').exists() or read(root/'api_inventory.json')['type']==18:continue
        motion=CurrentWeaponMotion(root);old=root/'current_complete_motion/runtime_v2'
        report=read(old/'decode_report.json');tags=[r['tag'] for r in report['clips'] if tuple(groups(motion.decoder.read_raw(r['tag']))) in motion.shared_holds]
        if not tags:
            receipt['weapons'].append(dict(weapon=root.name,converted=0,shared_hold_adapter='no owned idle plus foreign group pair'))
            continue
        dest=output/root.name;converted=dest/'poses';new=motion.convert(tags,converted)
        rig=read(stage/'rig.json');slug='weapon_'+root.name;animpath=stage/'animations'/f'{slug}.animation.json'
        animation=read(animpath);old_animation=copy.deepcopy(animation);names=[]
        for row in new['clips']:
            tag=row['tag'];poses=np.load(converted/(tag+'.npz'))['object_poses']
            channels,error,_=local_channels(poses,motion.bones,rig,rig['source_roles']['camera'])
            if error>1e-5:raise ValueError('Current shared hold mapping error')
            name='native.'+tag.lower();before=copy.deepcopy(animation['animations'][name])
            bones={bone:{kind:{f'{i/30:.7f}':[runtime_number(v) for v in sample] for i,sample in enumerate(samples)} for kind,samples in kinds.items()} for bone,kinds in channels.items()}
            animation['animations'][name]['bones'].update(bones);names.append(name)
            # Named aliases may share this exact source clip. Preserve alias
            # metadata, replacing only channels also present in the native clip.
            for alias,value in old_animation['animations'].items():
                if alias.startswith('native.') or value.get('bones')!=before.get('bones'):continue
                animation['animations'][alias]['bones'].update(copy.deepcopy(bones));names.append(alias)
        for path in [animpath,Path(resources)/'assets/destiny2_gunpack/animations'/animpath.name]:
            backup=dest/'before'/('converted' if path==animpath else 'resources')/path.name
            backup.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,backup)
            current=read(path)
            if current!=old_animation:raise ValueError('Runtime/generated animation drift: '+str(path))
            write(path,animation)
            receipt['files'].append(dict(path=str(path.resolve()),before=sha(backup.read_bytes()),after=sha(path.read_bytes()),backup=str(backup.resolve())))
        receipt['weapons'].append(dict(weapon=root.name,converted=len(tags),animations=names,poses=str(converted.resolve())))
        annotate(root,resources,converted,receipt,dest)
        write(output/'receipt.json',receipt)
    write(output/'receipt.json',receipt)

def annotate(root,resources,converted,receipt,dest):
    name='weapon_'+root.name+'_runtime.json';stage=root/'converted/current_runtime'
    for path in [stage/'native'/name,Path(resources)/'assets/destiny2_gunpack/native'/name]:
        backup=dest/'before'/('converted' if path.is_relative_to(stage) else 'resources')/path.name
        backup.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,backup)
        value=read(path)
        value['current_complete_pose']['shared_hold_retarget']=dict(report_sha256=sha((converted/'decode_report.json').read_bytes()),
            pose_directory=str(converted.resolve()),policy='existing MC shared-hold control-basis transfer before current native FK/IK',client_verified=False)
        write(path,value)
        receipt['files'].append(dict(path=str(path.resolve()),before=sha(backup.read_bytes()),after=sha(path.read_bytes()),backup=str(backup.resolve())))

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('roster');p.add_argument('--resources',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();run(a.roster,a.resources,a.output)
