"""Bind a Guardian clip's typed action markers to this weapon's own part actor.

The Guardian group's accepted prefix does not prove that a weapon suffix was
sampled. A matching action name in a different weapon is never a substitute.
"""
import argparse, collections, json, math, struct, sys
from pathlib import Path

ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),'E:/destiny2mod-workspace/toolchains/research-python/weapon']
from bind_mountaintop_audio import clip_events
from current_pose_selection import groups, reference_mask
from decode_action_selectors import fnv, select
from reticle_pack import read_pack_json
from source_motion import read, sha


def source_root(inventory):
    new=Path('E:/A1/weapons/renegades_20261018')/str(inventory)
    if (new/'source/catalog.json').is_file():return new
    candidates=list((Path('E:/A1/weapons/workbench')/str(inventory)/'runs').glob('*/source/catalog.json'))
    return max(candidates,key=lambda p:p.stat().st_mtime).parent.parent if candidates else None


def checked(raw,tag):
    path=Path(raw)/(tag+'.bin')
    if not path.exists() and Path(raw).parent.name=='source':
        path=Path(raw).parent/'owned_motion/raw'/(tag+'.bin')
    data=path.read_bytes();meta=read(path.with_suffix('.json'))
    if meta['sha256'].lower()!=sha(data):raise ValueError('Changed original source '+str(path))
    return data


def selected(table,action_hash,context):
    rows=[r for r in table['actions'] if r['action_hash']==action_hash]
    if len(rows)!=1:return None
    registry={int(k):v for k,v in table.get('token_registry',{}).items()}
    return select(rows[0],{int(k):v for k,v in context.items()},registry)


def action_events(data,owned,context):
    """Only exact typed markers with a source-owned selector are eligible."""
    result=[]
    for event in clip_events(data):
        if event['type']!='80808C11':continue
        branch=selected(owned,event['event_hash'],context)
        if branch and branch.get('choices'):
            # Flags are preserved as evidence; they are not renamed to a live
            # actor receiver enum without independently decoding that writer.
            result.append(dict(event=event,selection=branch))
    return result


def moving_channels(channels):
    """Ignore float conversion noise when reporting static authored parts."""
    for name,frames in channels.items():
        if not isinstance(frames,dict) or len(frames)<2:continue
        values=list(frames.values())
        if all(isinstance(v,list) and len(v)==3 and all(isinstance(x,(int,float))
               and math.isfinite(x) for x in v) for v in values):
            tolerance=1e-5 if name=='scale' else 1e-4
            if any(max(v[i] for v in values)-min(v[i] for v in values)>tolerance for i in range(3)):
                return True
        elif len({json.dumps(v,sort_keys=True) for v in values})>1:return True
    return False


def audit(resources):
    pack=Path(resources)/'assets/destiny2_gunpack';rows=[];missing=[];composed=[]
    for path in sorted((pack/'native').glob('weapon_*_runtime.json')):
        inventory=path.stem.removeprefix('weapon_').removesuffix('_runtime')
        if not inventory.isdecimal():continue
        root=source_root(inventory);slug='weapon_'+inventory
        if root is None:missing.append(dict(inventory=inventory,reason='source_root_absent'));continue
        animation=pack/'animations'/(slug+'.animation.json')
        player=root/'converted/player_motion_discovery.json';owned=root/'converted/native'/(slug+'_owned_selectors.json')
        if not player.is_file() or not animation.is_file():
            missing.append(dict(inventory=inventory,reason='player_source_or_animation_absent'));continue
        try:
            runtime=read(path);discovery=read(player);raw=root/'source/player_motion/raw'
            rig=checked(raw,discovery['resources']['control']['tag']);rg=groups(rig,True)
            source_bones=read(root/'converted/rig.json')['source']
            root_hash=next(b['name'].lower() for b in source_bones if b['parent']==-1)
            internals={'native_'+b['name'].lower() for b in source_bones if b['parent']!=-1}
            animations=read_pack_json(animation)['animations'];table=read(owned) if owned.is_file() else None
            for action in runtime['selectors']['actions']:
                context=dict(runtime.get('context',{}));name=next((n for n in action.get('names',[]) if n in runtime.get('action_contexts',{})),None)
                if name:context.update(runtime['action_contexts'][name])
                choice=selected(runtime['selectors'],action['action_hash'],context)
                if not choice or not choice.get('choices'):continue
                for clip in choice['choices']:
                    key='native.'+clip['clip'].lower()
                    if key not in animations:continue
                    source=checked(raw,clip['clip']);accepted,_=reference_mask(groups(source),rg)
                    if accepted>=sum(g[1] for g in rg):continue
                    bones=animations[key].get('bones',{});static=[];moving=[]
                    for bone in sorted(internals):
                        channels=bones.get(bone,{})
                        (moving if moving_channels(channels) else static).append(bone)
                    if not static:continue
                    events=action_events(source,table,context) if table else []
                    row=dict(inventory=inventory,root=str(root),action=action.get('names') or [action['action_hash']],
                        player_clip=clip['clip'],accepted_controls=accepted,total_controls=sum(g[1] for g in rg),
                        weapon_root='native_'+root_hash,static_internal_bones=static,moving_internal_bones=moving,
                        owned_part_events=events,source_sha256=sha(source),
                        status='owned_action_suffix_not_composed' if events else 'suffix_unaccepted_without_matching_owned_event')
                    installed=runtime.get('mc_owned_part_composition',{})
                    if (events and clip['clip'] in installed.get('guardian_clips',[])
                            and installed.get('source_actor')==(table or {}).get('source')
                            and runtime.get('animation_sha256')==sha(animation.read_bytes())):
                        row['status']='owned_event_part_composition_installed_unverified'
                        row['composition']=installed;composed.append(row)
                    else:rows.append(row)
        except (ValueError,KeyError,OSError) as error:missing.append(dict(inventory=inventory,reason=str(error)))
    return dict(kind='static_source_and_production_suffix_audit',client_launched=False,visual_acceptance=False,
        affected=rows,composed=composed,source_gaps=missing,affected_weapons=len({r['inventory'] for r in rows}),
        with_owned_event_weapons=len({r['inventory'] for r in rows if r['owned_part_events']}))


if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('--resources',type=Path,default=ROOT/'src/main/resources')
    parser.add_argument('--output',type=Path,required=True);args=parser.parse_args()
    report=audit(args.resources);args.output.parent.mkdir(parents=True,exist_ok=True)
    args.output.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print('unaccepted static suffixes',len(report['affected']),'weapons',report['affected_weapons'],
          'with owned event',report['with_owned_event_weapons'],'source gaps',len(report['source_gaps']))
