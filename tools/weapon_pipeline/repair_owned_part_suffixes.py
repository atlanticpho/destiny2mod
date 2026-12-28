"""Convert source-owned part events through the common FP/IK composition path.

Stage every selected weapon externally before an optional atomic source-resource
installation. No client, jar build or isolated effect test is launched here.
"""
import argparse,copy,importlib.util,json,struct,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),'E:/destiny2mod-workspace/toolchains/research-python/weapon']
from source_motion import read,write,sha
from source_owned_weapon_parts import source_root,checked,selected
from current_pose_decoder import CurrentPoseDecoder
from current_weapon_motion import CurrentWeaponMotion
from owned_weapon_part_motion import OwnedWeaponPartMotion
from decode_action_selectors import fnv
from export_animations import local_channels,runtime_number
from inspect_clips import inspect
import numpy as np


def load_reader(path):
    spec=importlib.util.spec_from_file_location('authenticated_original_package_reader',path)
    module=importlib.util.module_from_spec(spec);spec.loader.exec_module(module)
    return module.Reader()


def extract(reader,tags,destination,source_raw):
    rows=[]
    for tag in sorted(set(tags)):
        record=reader.read(tag,destination);p=destination/'raw'/(tag+'.bin')
        original=checked(source_raw,tag)
        if sha(original)!=record['sha256']:raise ValueError('Authenticated original packet differs from weapon extraction: '+tag)
        rows.append(dict(record,bytes=p.stat().st_size))
    receipt=destination/'current_extraction_receipt.json';write(receipt,rows)
    return receipt


def convert(inventory,rows,args,reader):
    root=source_root(inventory);slug='weapon_'+str(inventory);target=ROOT/'src/main/resources/assets/destiny2_gunpack'
    dest=args.output/'owned-part-repairs'/str(inventory);dest.mkdir(parents=True,exist_ok=True)
    runtime=read(target/'native'/(slug+'_runtime.json'))
    fp=read(root/'converted/player_motion_discovery.json')['resources']
    owned_discovery=read(root/'converted/source_motion_discovery.json')
    owned=read(root/'converted/native'/(slug+'_owned_selectors.json'))
    # Do not trust the historical report's ownership assertion alone.
    for role in ('control','skeleton','bank','registry','selector'):
        tag=owned_discovery['resources'][role]['tag'];raw=checked(root/'source/raw',tag)
        if owned_discovery['source_sha256'][tag]!=sha(raw):raise ValueError('Owned actor source fingerprint changed')
    selectors=read(root/'converted/native'/(slug+'_player_selectors.json'))
    idle=next(a for a in selectors['evaluations'] if a['action_hash']==fnv('idle'))
    idle_tags={c['clip'] for variant in idle['variants'] for c in variant.get('choices') or []}
    tags={r['player_clip'] for r in rows};fp_tags=tags|idle_tags|{fp[x]['tag'] for x in ('control','skeleton')}
    receipt=extract(reader,fp_tags,dest/'guardian',root/'source/player_motion/raw')
    decoder=CurrentPoseDecoder(dest/'guardian/raw',fp['control']['tag'],fp['skeleton']['tag'],receipt,
        image=args.image,frozen_bootstrap=args.bootstrap)
    motion=CurrentWeaponMotion(root,decoder=decoder)
    owned_tags={c['clip'] for row in rows for event in row['owned_part_events'] for c in event['selection']['choices']}
    owned_tags|={owned_discovery['resources'][x]['tag'] for x in ('control','skeleton')}
    part_receipt=extract(reader,owned_tags,dest/'parts',root/'source/raw')
    part_decoder=CurrentPoseDecoder(dest/'parts/raw',owned_discovery['resources']['control']['tag'],
        owned_discovery['resources']['skeleton']['tag'],part_receipt,image=args.image,frozen_bootstrap=args.bootstrap)
    motion.owned_parts=OwnedWeaponPartMotion(motion,part_decoder,owned,runtime['context'])
    rig=read(root/'converted/first_person/rig.json')
    animation_path=target/'animations'/(slug+'.animation.json');animation=read(animation_path)
    report=dict(inventory=str(inventory),source_root=str(root),original_animation_sha256=sha(animation_path.read_bytes()),
        status='converting',client_verified=False,source_actor_scheduler_reconstructed=False,clips=[])
    for tag in sorted(tags):
        raw=decoder.read_raw(tag);header=inspect(raw,tag)
        frame_times=np.linspace(0,header['frames']-1,(header['frames']-1)*4+1)
        poses=[];proofs=[]
        for i,frame in enumerate(frame_times):
            pose,proof=motion.sample(tag,float(frame));poses.append(pose)
            if i in {0,len(frame_times)//2,len(frame_times)-1}:proofs.append(dict(frame=float(frame),proof=proof))
        channels,error,_=local_channels(np.stack(poses),motion.bones,rig,motion.roles['camera'])
        if error>1e-5:raise ValueError('Owned part FP conversion does not roundtrip')
        key='native.'+tag.lower();clip=animation['animations'][key];duration=clip['animation_length']
        times=np.linspace(0,duration,len(frame_times))
        clip['bones']={bone:{kind:{f'{times[i]:.7f}':[runtime_number(v) for v in value]
            for i,value in enumerate(values)} for kind,values in kinds.items()} for bone,kinds in channels.items()}
        pose_path=dest/(tag+'.npz');np.savez_compressed(pose_path,object_poses=np.stack(poses),source_frames=frame_times)
        report['clips'].append(dict(tag=tag,source_sha256=sha(raw),frames=header['frames'],samples=len(frame_times),
            source_events=motion.owned_parts.selected_events(tag),roundtrip_error=error,checks=proofs))
        print('OWNED_PARTS',inventory,tag,len(frame_times),'source events',len(motion.owned_parts.selected_events(tag)),flush=True)
    write(dest/'animation.json',animation)
    runtime['animation_sha256']=sha((dest/'animation.json').read_bytes())
    runtime['mc_owned_part_composition']=dict(schema=1,adapter='original_owned_event_internal_parts_before_native_IK',
        source_actor=owned['source'],source_bank=owned['bank'],guardian_clips=sorted(tags),
        part_clips=sorted(owned_tags-{part_decoder.rig_tag,part_decoder.skeleton_tag}),
        native_actor_receiver_scheduler_reconstructed=False)
    write(dest/'runtime.json',runtime);report['status']='converted_not_installed';write(dest/'report.json',report)
    return dest,report


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--audit',type=Path,required=True)
    p.add_argument('--output',type=Path,required=True);p.add_argument('--image',type=Path,required=True)
    p.add_argument('--bootstrap',type=Path,required=True);p.add_argument('--reader',type=Path,required=True)
    p.add_argument('--install',action='store_true')
    p.add_argument('--install-staged',action='store_true',help='Install already converted resources without repeating native conversion')
    args=p.parse_args();reader=None if args.install_staged else load_reader(args.reader)
    groups={}
    for row in read(args.audit)['affected']:
        if row['owned_part_events']:groups.setdefault(row['inventory'],[]).append(row)
    stages=[];unresolved=[]
    for inventory,rows in groups.items():
        if args.install_staged:
            dest=args.output/'owned-part-repairs'/inventory
            if not (dest/'report.json').exists():
                unresolved.append(dict(inventory=inventory,status='not_converted',reason='No complete staged conversion; inspect original source rig compatibility'))
                continue
            report=read(dest/'report.json')
            if report['status']!='converted_not_installed':raise ValueError('Staged conversion is not awaiting installation')
            stages.append((dest,report))
        else:
            try:stages.append(convert(inventory,rows,args,reader))
            except ValueError as error:
                unresolved.append(dict(inventory=inventory,status='source_composition_unresolved',reason=str(error)))
                print('OWNED_PARTS_UNRESOLVED',inventory,str(error),flush=True)
    if args.install or args.install_staged:
        base=ROOT/'src/main/resources/assets/destiny2_gunpack'
        for dest,report in stages:
            original=base/'animations'/('weapon_'+report['inventory']+'.animation.json')
            if sha(original.read_bytes())!=report['original_animation_sha256']:
                raise ValueError('Production animation changed during source conversion')
        for dest,report in stages:
            slug='weapon_'+report['inventory']
            for source,relative in [('animation.json','animations/'+slug+'.animation.json'),('runtime.json','native/'+slug+'_runtime.json')]:
                target=base/relative;backup=args.output/'before/assets/destiny2_gunpack'/relative
                if not backup.exists():backup.parent.mkdir(parents=True,exist_ok=True);backup.write_bytes(target.read_bytes())
                temporary=target.with_suffix(target.suffix+'.owned-parts-tmp');temporary.write_bytes((dest/source).read_bytes());temporary.replace(target)
            report['status']='installed_unverified';write(dest/'report.json',report)
    write(args.output/'owned-part-repair-receipt.json',dict(weapons=[r for _,r in stages],unresolved=unresolved,
        all_source_actors_composed=not unresolved,client_run=False,build_run=False))


if __name__=='__main__':main()
