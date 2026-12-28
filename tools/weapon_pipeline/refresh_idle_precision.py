"""Restore owned-source precision in selected weapon-root tracks.

The existing MC coordinate and original ADS-reference mapping are retained.
Only equivalent two-decimal or precise root channels are accepted. Every copy
keeps its own hands, parts, timing, audio and unrelated actions; BB is untouched.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,copy,json
from pathlib import Path
from managed_research import bounded_research,snapshot_copy
from source_export_guards import require_current_pose_decoder
import numpy as np
from export_animations import local_channels,runtime_number,fixed_number
from source_motion import read,write,sha

ACTIONS=('idle','idle_aim','shoot','fire','iron_sight_fire')
ALIASES=set(ACTIONS)
KINDS=('position','rotation','scale')


def desired_clips(runtime,actions=None):
    actions=ACTIONS if actions is None else tuple(actions)
    result={}
    for action in actions:
        for candidate in runtime.get('action_evidence',{}).get(action,{}).get('candidates',[]):
            result.setdefault('native.'+candidate['clip'].lower(),set()).add(action)
    if 'run' in actions:
        name=runtime.get('motion_overrides',{}).get('sprint_loop')
        if name:
            if not name.startswith('native.'):raise ValueError('Sprint override is not an owned native clip')
            result.setdefault(name,set()).add('run')
    if 'iron_sight_fire' in actions:
        for name in runtime.get('mc_ads_fire_clips',{}).values():
            if name.startswith('native.'):result.setdefault(name,set()).add('iron_sight_fire')
        for row in runtime.get('source_ads_fire_dispatch',{}).get('clips',[]):
            result.setdefault('native.'+row['tag'].lower(),set()).add('iron_sight_fire')
    return result


def checked(path,expected,label):
    if not path.exists():raise ValueError('Missing '+label+': '+str(path))
    digest=sha(path.read_bytes())
    if not expected or digest!=expected:raise ValueError('Changed/unrecorded '+label+': '+str(path))
    return digest


def source_sample(root,slug,tag):
    """Use exactly the pose route used by assemble + original ADS build."""
    research=_project_path(root/'animation_research');decoded=research/'player_decoded'/f'{tag}.npz'
    player_report=research/'player_decoded/decode_report.json'
    ads_report=research/'ads_fire_runtime_decoded/report.json'
    if ads_report.exists():
        rows={r['tag']:r for r in read(ads_report)['clips']}
        if tag in rows:
            row=rows[tag];original=read(research/'ads_fire_decoded/report.json')
            raw=next(r for r in original['clips'] if r['tag']==tag)
            base=research/'ads_fire_decoded'/f'{tag}.npz'
            checked(base,raw['samples_sha256'],'owned original ADS samples')
            if row['source_samples_sha256']!=raw['samples_sha256'] or row['source_provenance']!=raw['provenance']:
                raise ValueError('ADS mapping does not identify its recorded original samples')
            checked(_project_path(root/'source/player_motion/raw'/f'{tag}.bin'),raw['provenance']['source_sha256'],'original ADS clip')
            rig=raw['provenance']['rig_provenance']
            for field in ('rig','skeleton'):
                checked(_project_path(root/'source/player_motion/raw'/f"{rig[field]}.bin"),rig[field+'_sha256'],'ADS '+field)
            path=base if row['identity'] else research/'ads_fire_runtime_decoded'/f'{tag}.npz'
            digest=checked(path,raw['samples_sha256'] if row['identity'] else row['runtime_samples_sha256'],'ADS runtime samples')
            return path,original['skeleton'],dict(route='ads_identity' if row['identity'] else 'ads_runtime_reference_mapping',sample_sha256=digest,report_sha256=sha(ads_report.read_bytes()))
    report=read(player_report);row=next((r for r in report['clips'] if r['tag']==tag),None)
    if row is None:raise ValueError('No owned decoded player clip '+tag)
    checked(decoded,row.get('sample_sha256') or row.get('samples_sha256'),'owned decoded player samples')
    checked(_project_path(root/'source/player_motion/raw'/f'{tag}.bin'),row['sha256'],'owned player source clip')
    for field in ('rig','skeleton'):
        checked(_project_path(root/'source/player_motion/raw'/f"{report[field]}.bin"),report[field+'_sha256'],'player '+field)
    composed=research/'player_composed'/f'{tag}.npz'
    if composed.exists():
        composition=read(research/'player_composed/composition_report.json')
        composed_row=next((r for r in composition['clips'] if r['clip']==tag),None)
        if composed_row is None or composed_row['source_sample_sha256']!=sha(decoded.read_bytes()):raise ValueError('Stale composed source clip '+tag)
        checked(composed,composed_row['composed_sample_sha256'],'owned composed player samples');decoded=composed
    skeleton=read(_project_path(root/'converted/native'/f'{slug}_player_rig.json'))['source']
    return decoded,skeleton,dict(route='player_composed' if composed.exists() else 'player_decoded',sample_sha256=sha(decoded.read_bytes()),report_sha256=sha(player_report.read_bytes()))


def replace_channel(before,source,normalized_times,duration):
    """Reject mismatched source grids and mappings; never rebase an action."""
    if not isinstance(before,dict):raise ValueError('Root track is not a keyed timeline')
    keys=sorted(before,key=float);old=np.asarray([before[k] for k in keys],float)
    values=np.asarray(source,float);times=np.asarray(normalized_times,float)*duration
    if old.shape!=values.shape or len(keys)!=len(times):raise ValueError('Root source sample count differs')
    if not np.allclose(np.asarray(keys,float),times,rtol=0,atol=5.1e-8):raise ValueError('Root source timeline differs')
    precise=np.asarray([[runtime_number(v)for v in row]for row in values])
    # Reproduce the actual BB/export string rounding rule, including ties.
    rounded=np.asarray([[float(fixed_number(v))for v in row]for row in values])
    quantized=np.allclose(old,rounded,rtol=0,atol=1e-6)
    already=np.allclose(old,precise,rtol=0,atol=1e-7)
    if not(quantized or already):
        raise ValueError('Existing root mapping differs from original source (gap %.9g)'%float(np.max(abs(old-values))))
    result=dict(zip(keys,precise.tolist()))
    metrics=dict(samples=len(values),old_two_decimal=bool(np.max(abs(old-np.round(old,2)))<1e-9),
        changed=before!=result,max_before_source_error=float(np.max(abs(old-values))),
        max_after_source_error=float(np.max(abs(precise-values))),
        old_max_step=float(abs(np.diff(old,axis=0)).max())if len(old)>1 else 0.,
        source_max_step=float(abs(np.diff(values,axis=0)).max())if len(old)>1 else 0.,
        new_max_step=float(abs(np.diff(precise,axis=0)).max())if len(old)>1 else 0.)
    return result,metrics


def protected(document,bone,allowed):
    result=copy.deepcopy(document)
    for name in allowed:
        if name in result['animations']:
            result['animations'][name].get('bones',{}).pop(bone,None)
    return result


@bounded_research('idle-precision',per_slug=True,admission=require_current_pose_decoder)
def refresh(root,slug,resources,output,apply=False,actions=None,loaded_only=False):
    root,resources,output=map(Path,(root,resources,output));output=output/slug
    asset=resources/'assets/destiny2_gunpack';rigpath=_project_path(root/'converted/first_person/rig.json')
    actions=ACTIONS if actions is None else tuple(actions)
    if not actions or any(not isinstance(a,str)or not a for a in actions):raise ValueError('Actions must be nonempty names')
    rig=read(rigpath);runtime=read(asset/'native'/f'{slug}_runtime.json');names=desired_clips(runtime,actions)
    root_bone=next(b for b in rig['source']if b['parent']==-1);bone=rig['bone_names'][str(root_bone['index'])]
    # local_channels computes this same independent root matrix before parts or
    # hands. Pruning only those unused outputs avoids touching their contracts.
    root_rig=copy.deepcopy(rig);root_rig['source']=[root_bone];root_rig['hands']={}
    sources={};rejected=[];
    for name,clip_actions in names.items():
        tag=name[7:].upper()
        try:
            sample,skeleton,provenance=source_sample(root,slug,tag)
            with np.load(sample)as cache:poses=cache['object_poses'];times=cache['normalized_times']
            channels,error,_=local_channels(poses,skeleton,root_rig,rig['source_roles']['camera'])
            if error>1e-5:raise ValueError('Original root MC transform did not close')
            sources[name]=dict(channels=channels[bone],times=times,source=str(sample),source_sha256=sha(sample.read_bytes()),
                actions=sorted(clip_actions),roundtrip_error=error,provenance=provenance)
        except (ValueError,KeyError,FileNotFoundError,StopIteration)as exc:rejected.append(dict(clip=name,stage='source',reason=str(exc)))
    animation_dirs=[asset/'animations',_project_path(root/'converted/first_person/animations'),_project_path(root/'resourcepack/assets/destiny2_gunpack/animations')]
    selected_path=None
    if loaded_only:
        display=read(asset/'display/guns'/f'{slug}_display.json')
        namespace,location=display['animation'].split(':',1)
        selected_path=(resources/'assets'/namespace/'animations'/(location+'.animation.json')).resolve()
        if not selected_path.is_relative_to((resources/'assets').resolve()):raise ValueError('Animation resource escapes assets')
        if not selected_path.exists():raise ValueError('Loaded animation resource is missing')
    pending=[];checks=[];file_rows=[];staged_native={}
    paths=[selected_path]if loaded_only else [directory/filename for directory in animation_dirs for filename in (f'{slug}.animation.json',f'{slug}_native.animation.json')]
    for path in paths:
            if not path.exists():continue
            data=read(path);old=copy.deepcopy(data);animations=data['animations'];updates={};allowed=set()
            for name,entry in sources.items():
                if name not in animations:continue
                a=animations[name];track=a.get('bones',{}).get(bone);metrics=[]
                if set(track or{})!=set(KINDS):
                    rejected.append(dict(file=str(path),clip=name,stage='equivalence',reason='Unsupported root channel set'));continue
                new=copy.deepcopy(track)
                for kind,values in entry['channels'].items():
                    try:
                        new[kind],metric=replace_channel(track[kind],values,entry['times'],a['animation_length'])
                        metrics.append(dict(channel=kind,**metric))
                    except (ValueError,KeyError)as exc:
                        rejected.append(dict(file=str(path),clip=name,channel=kind,stage='equivalence',reason=str(exc)))
                if not metrics:continue
                updates[name]=new;allowed.add(name)
                checks.append(dict(file=str(path),clip=name,source=entry['source'],actions=entry['actions'],channels=metrics))
            # Friendly aliases are eligible only for this explicit action scope.
            # Exact old root + duration must identify one unambiguous source.
            for name in set(actions)&animations.keys():
                matches=[n for n in updates if old['animations'][n]['bones'][bone]==old['animations'][name].get('bones',{}).get(bone)
                    and old['animations'][n]['animation_length']==old['animations'][name]['animation_length']]
                if not matches:continue
                if any(updates[n]!=updates[matches[0]]for n in matches[1:]):
                    rejected.append(dict(file=str(path),clip=name,stage='alias',reason='Two original clips collapse to the same rounded alias but have distinct precise roots'));continue
                updates[name]=copy.deepcopy(updates[matches[0]]);allowed.add(name)
            for name,track in updates.items():animations[name]['bones'][bone]=track
            protected_before=protected(old,bone,allowed);protected_after=protected(data,bone,allowed)
            if protected_before!=protected_after:raise AssertionError('Non-root channels, timing, audio or unrelated action changed')
            changed=[n for n in allowed if old['animations'][n]['bones'][bone]!=animations[n]['bones'][bone]]
            protected_digest=lambda value:sha(json.dumps(value,sort_keys=True,separators=(',',':'),ensure_ascii=False).encode())
            row=dict(file=str(path),changed_clips=sorted(changed),preserved_non_root_fields=True,before_sha256=sha(path.read_bytes()),
                protected_before_sha256=protected_digest(protected_before),protected_after_sha256=protected_digest(protected_after))
            if changed:
                staged=output/'staged'/f'{len(pending):02d}-{path.name}';write(staged,data)
                digest=sha(staged.read_bytes());row['after_sha256']=digest
                pending.append((path,row['before_sha256'],staged));staged_native[path]=(digest,row['before_sha256'])
            else:row['after_sha256']=row['before_sha256']
            file_rows.append(row)
    precision=dict(schema=2,decimal_places=8,requested_actions=list(actions),source='owned original object poses through the existing MC/ADS reference mapping',
        report=str((output/'report.json').resolve()),blockbench_modified=False,hand_part_audio_timeline_modified=False,
        original_unmatched_channels_preserved=True,rejected_channel_count=len(rejected))
    for directory in animation_dirs:
        native=directory/f'{slug}_native.animation.json'
        if native not in staged_native:continue
        profile=directory.parent/'native'/f'{slug}_runtime.json'
        if not profile.exists():continue
        data=read(profile);data['animation_sha256']=staged_native[native][0];data['runtime_root_precision']=precision
        staged=output/'staged'/f'{len(pending):02d}-{profile.name}';write(staged,data);pending.append((profile,sha(profile.read_bytes()),staged))
    # This source-native profile is another publisher target only when its
    # recorded animation hash unambiguously identifies a changed native copy.
    profile=_project_path(root/'converted/native'/f'{slug}_runtime.json')
    if profile.exists()and not any(p==profile for p,_,_ in pending):
        data=read(profile);matches={new for new,old in staged_native.values()if data.get('animation_sha256')==old}
        if len(matches)==1:
            data['animation_sha256']=matches.pop();data['runtime_root_precision']=precision
            staged=output/'staged'/f'{len(pending):02d}-{profile.name}';write(staged,data);pending.append((profile,sha(profile.read_bytes()),staged))
    if apply:
        for path,digest,_ in pending:
            if sha(path.read_bytes())!=digest:raise ValueError('File changed during staging: '+str(path))
        for i,(path,_,staged)in enumerate(pending):
            backup=output/'before'/f'{i:02d}-{path.name}';backup.parent.mkdir(parents=True,exist_ok=True);snapshot_copy(path,backup);path.write_bytes(staged.read_bytes())
    report=dict(weapon=slug,source_root=str(root),bone=bone,rig_path=str(rigpath),rig_sha256=sha(rigpath.read_bytes()),files=len(pending),applied=apply,bb_modified=False,
        requested_actions=list(actions),loaded_only=loaded_only,actual_loaded_animation=str(selected_path)if selected_path else None,
        part_tracks_modified=False,hand_tracks_modified=False,audio_or_timeline_modified=False,
        source_clips={n:{k:v for k,v in row.items()if k not in('channels','times')}for n,row in sources.items()},
        changes=file_rows,checks=checks,rejected=rejected,actual_client_verified=False)
    write(output/'report.json',report);return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    p.add_argument('--resources',type=Path,default=_project_path(Path('src/main/resources')));p.add_argument('--output',type=Path,required=True);p.add_argument('--apply',action='store_true')
    p.add_argument('--actions',nargs='+',help='Explicit action evidence and friendly alias scope; default remains idle/fire')
    p.add_argument('--loaded-only',action='store_true',help='Change only the animation resource selected by this gun display')
    a=p.parse_args();r=refresh(a.root,a.weapon,a.resources,a.output,a.apply,a.actions,a.loaded_only)
    print(json.dumps(dict(weapon=r['weapon'],files=r['files'],applied=r['applied'],checks=len(r['checks']),rejected=len(r['rejected']))))
