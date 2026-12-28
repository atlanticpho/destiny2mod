"""Transfer shared Guardian pose clips through verified common control descriptors.

No inventory IDs, clip IDs, weapon model fingerprints or fixed prefix length.
This is an explicit MC retarget contract, not recovered native layer scheduling.
Only locomotion/holding actions may discard constant foreign weapon controls;
dynamic controls outside the matching prefix are rejected.
Different defaults are admitted only when the absolute clip replaces every
rotation, translation and scale channel in the transferred prefix.
"""
import argparse
import copy
import struct
from pathlib import Path
import numpy as np
from source_motion import read,write,sha,component_body,skeleton_rows
from decode_latest import LatestRuntime,array
from inspect_clips import inspect
from assemble_source_player import resolve_roles,reference_pose
from complete_mountaintop_motion import rebase_controls
from decode_action_selectors import fnv
from player_motion import export_channels

SHARED_ACTIONS=('idle','ready','put_away','iron_sight_idle','jump','land_soft','sprint_enter','sprint_exit','sprint_loop')

def holding_reference(actions):
    # Airborne is an impulse around its own entry pose. Its authored shared
    # placement is not the shared rifle idle; importing that offset put the
    # camera below the weapon. Only change the constant basis, never samples.
    return 1. if 'land_soft' in actions else 0. if actions&{'iron_sight_idle','jump'} else None


def shared_basis(requested,idle,absolute_clips=None):
    # Some source rigs already own every holding/air/draw clip. Requiring a
    # foreign shared idle in that case incorrectly rejects a complete rig.
    if not requested:return None
    eligible=[c for c in idle if absolute_clips is None or c['clip'] in absolute_clips]
    choices=sorted((c for c in eligible if c['clip'] in requested),key=lambda c:(-c['weight'],c['clip']))
    # An already decoded native idle may be the only absolute reference.
    # A constant layer must never become the reference for other motions.
    if not choices and absolute_clips is not None:
        choices=sorted(eligible,key=lambda c:(-c['weight'],c['clip']))
    if not choices:raise ValueError('No referenced shared idle for retarget basis')
    return choices[0]['clip']


def complete_absolute_prefix(header,prefix):
    if not header or header['mode_raw']!=0:return False
    covered=[set() for _ in range(3)]
    for block in header['blocks']:
        for target,mask in zip(covered,block['channel_masks']):target.update(mask)
    return all(set(range(prefix))<=mask for mask in covered)


def compatible_prefix(target,provider,target_bones,provider_bones,prefix,*,rest_independent=False):
    """Compare descriptors, applicable defaults and bone identity/ancestry/bind."""
    if prefix<=0 or len(target_bones)<prefix or len(provider_bones)<prefix:return False
    at=component_body(target)[0];bt=component_body(provider)[0]
    for field,stride in ((0xb8,52),(0xc8,32)):
        if field==0xc8 and rest_independent:continue
        if struct.unpack_from('<I',target,at+field)[0]<prefix or struct.unpack_from('<I',provider,bt+field)[0]<prefix:return False
        aa=array(target,at+field);bb=array(provider,bt+field)
        if aa<0 or bb<0 or aa+prefix*stride>len(target) or bb+prefix*stride>len(provider):return False
        if target[aa:aa+prefix*stride]!=provider[bb:bb+prefix*stride]:return False
    return target_bones[:prefix]==provider_bones[:prefix]


def providers(cache):
    """Read previously extracted rig provenance, never choose by weapon name."""
    found={}
    for path in Path(cache).glob('*/runs/*/converted/player_motion_discovery.json'):
        root=path.parents[1];d=read(path)['resources'];folder=root/'source/player_motion'
        found[(str(folder),d['control']['tag'],d['skeleton']['tag'])]=dict(folder=str(folder),rig=d['control']['tag'],skeleton=d['skeleton']['tag'])
    for path in Path(cache).glob('*/runs/*/converted/native_family.json'):
        p=read(path);folder=path.parents[1]/'source'
        found[(str(folder),p['rig'],p['skeleton'])]=dict(folder=str(folder),rig=p['rig'],skeleton=p['skeleton'])
        if p.get('shared_rig') and p.get('shared_skeleton'):
            found[(str(folder),p['shared_rig'],p['shared_skeleton'])]=dict(folder=str(folder),rig=p['shared_rig'],skeleton=p['shared_skeleton'])
    return list(found.values())


def choose_provider(candidates,target_bytes,target_bones,prefix,nodes,channels,header=None):
    matches=[]
    for candidate in candidates:
        folder=Path(candidate['folder']);rp=folder/'raw'/f"{candidate['rig']}.bin";sp=folder/'raw'/f"{candidate['skeleton']}.bin"
        if not rp.is_file() or not sp.is_file():continue
        rig=rp.read_bytes();bones=skeleton_rows(sp.read_bytes());body=component_body(rig)[0]
        count=struct.unpack_from('<I',rig,body+0xb8)[0]
        if len(bones)!=nodes or count!=channels:continue
        same_rest=compatible_prefix(target_bytes,rig,target_bones,bones,prefix)
        independent=complete_absolute_prefix(header,prefix)
        if same_rest or (independent and compatible_prefix(target_bytes,rig,target_bones,bones,prefix,rest_independent=True)):
            matches.append(dict(**candidate,rig_sha256=sha(rig),skeleton_sha256=sha(sp.read_bytes()),
                rest_independent=not same_rest,
                rest_policy='all absolute rotation/translation/scale channels overwritten by clip' if not same_rest else 'identical common rest'))
    if not matches:raise ValueError('No extracted provider with identical common descriptors, rest and skeleton prefix')
    # Every consumed descriptor/bind byte is identical; overridden defaults and
    # the provider-specific constant weapon tail are never transferred.
    return sorted(matches,key=lambda c:(c['rig_sha256'],c['skeleton_sha256'],c['folder']))[0]


def constant_holding_layer(header):
    if header['mode_raw']!=2 or not header['blocks'] or any(b['dynamic'] for b in header['blocks']):return False
    covered=[set() for _ in range(3)]
    for block in header['blocks']:
        if len(block['channel_masks'])!=3:return False
        for dst,mask in zip(covered,block['channel_masks']):dst.update(mask)
    return all(mask==set(range(header['channels'])) for mask in covered)


def validate_shared_header(header,prefix,allow_constant_hold=False):
    if header['mode_raw']!=0 and not (allow_constant_hold and constant_holding_layer(header)):
        raise ValueError('Additive composition must be declared separately')
    for block in header['blocks']:
        if block['dynamic'] and any(i>=prefix for mask in block['channel_masks'] for i in mask):
            raise ValueError('Dynamic foreign weapon controls cannot be discarded')


def reload_holding_reference(selectors,original,decoded):
    """MC coordinate basis when idle is shared: require agreeing owned reload starts.

    This selects an existing source sample, not a replacement idle animation.
    All runtime idle branches still have to be transferred and selected normally.
    """
    from complete_mountaintop_motion import control_matrices
    available={r['tag']:r for r in original};by_action={};candidates={}
    for name in ('reload_empty','reload_full'):
        tags=set()
        for e in selectors['evaluations']:
            if e['action_hash']!=fnv(name):continue
            for v in e['variants']:
                for c in v.get('choices') or []:
                    if c['clip'] not in available:continue
                    tags.add(c['clip']);candidates[c['clip']]=dict(clip=c['clip'],weight=c['weight'])
        by_action[name]=tags
    common=set.intersection(*by_action.values())
    if not common:raise ValueError('No owned holding reference shared by both source reload actions')
    matrices=[]
    for tag in sorted(set.union(*by_action.values())):
        path=Path(decoded)/f'{tag}.npz'
        if sha(path.read_bytes())!=available[tag]['sample_sha256']:raise ValueError('Changed reload basis samples')
        matrices.append(control_matrices(np.load(path)['controls'][0]))
    if any(m.shape!=matrices[0].shape or not np.allclose(m,matrices[0],atol=1e-4,rtol=0) for m in matrices[1:]):
        raise ValueError('Source reload variants disagree on the holding coordinate basis')
    chosen=sorted((candidates[t] for t in common),key=lambda c:(-c['weight'],c['clip']))[0]
    return dict(clip=chosen['clip'],sample=0,candidates=list(candidates.values()),
        policy='MC coordinate basis from agreeing owned source empty/full reload starts; shared idle still transferred, no authored idle',
        source_idle_owned=False)


def convert(root,slug,cache,oracle):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    root=Path(root);out=root/'converted';source=root/'source/player_motion';decoded=root/'animation_research/player_decoded'
    discovery=read(out/'player_motion_discovery.json')['resources'];selectors=read(out/'native'/f'{slug}_player_selectors.json')
    for role in ('bank','registry','selector'):
        tag=discovery[role]['tag']
        if sha((source/'raw'/f'{tag}.bin').read_bytes())!=selectors['source_sha256'].get(tag):raise ValueError('Changed source selector '+tag)
    bones=skeleton_rows((source/'raw'/f"{discovery['skeleton']['tag']}.bin").read_bytes())
    model=read(out/'rig.json')['source'];roles=resolve_roles(bones,model)
    weapon_root=next(b for b in model if b['parent']==-1)
    prefix=roles['weapon_indices'][weapon_root['index']]+1
    report=read(decoded/'decode_report.json');original={c['tag']:c for c in report['clips'] if not c.get('shared_control_transfer')}
    try:reference=reference_pose(selectors,dict(clips=list(original.values())))
    except ValueError as error:
        if not str(error).startswith('No decoded source idle'):raise
        reference=reload_holding_reference(selectors,list(original.values()),decoded)
    target_base=np.load(decoded/f"{reference['clip']}.npz")['controls'][0]
    target_tag=discovery['control']['tag'];target_bytes=(source/'raw'/f'{target_tag}.bin').read_bytes()
    dst=LatestRuntime(source,target_tag,discovery['skeleton']['tag'],oracle)
    if dst.count!=len(bones):raise ValueError('Shared contract requires aligned control and skeleton indices')
    evaluations={e['action_hash']:e for e in selectors['evaluations']};requested={};idle=[]
    for action in SHARED_ACTIONS:
        for variant in evaluations.get(fnv(action),{}).get('variants',[]):
            for choice in variant.get('choices') or []:
                if choice['clip'] not in original:requested.setdefault(choice['clip'],set()).add(action)
                if action=='idle':idle.append(choice)
    absolute_idle={c['clip'] for c in idle if inspect((source/'raw'/f"{c['clip']}.bin").read_bytes(),c['clip'])['mode_raw']==0}
    base_tag=shared_basis(requested,idle,absolute_idle)
    if base_tag is None:
        result=dict(schema=1,converted=[],failures=[],common_controls=prefix,source_reference=None,
            target_reference=reference,status='native_clips_already_decoded',original_scheduler_recovered=False,
            contract='All requested holding/air/draw clips already belong to the source rig; no shared transfer required',
            gameplay_installed=False)
        write(out/'shared_player_motion_report.json',result)
        return result
    candidates=providers(cache);samplers={};headers={};bindings={}
    def sampler(tag):
        data=(source/'raw'/f'{tag}.bin').read_bytes();header=inspect(data,tag)
        if sha(data)!=selectors['source_sha256'].get(tag):raise ValueError('Changed source clip '+tag)
        validate_shared_header(header,prefix,allow_constant_hold=requested.get(tag,set()) <= {'idle','sprint_loop'} and tag!=base_tag)
        provider=choose_provider(candidates,target_bytes,bones,prefix,header['nodes'],header['channels'],header)
        key=(provider['folder'],provider['rig'],provider['skeleton'])
        if key not in samplers:samplers[key]=LatestRuntime(Path(provider['folder']),provider['rig'],provider['skeleton'],oracle)
        headers[tag]=header;bindings[tag]=provider
        return samplers[key],data,header
    src,data,header=sampler(base_tag)
    common_base=src.decode_controls(data,header,0.)[:prefix]
    converted=[];failures=[]
    for tag,actions in sorted(requested.items()):
        try:
            src,data,header=sampler(tag)
            reference_time=holding_reference(actions)
            base=src.decode_controls(data,header,reference_time)[:prefix] if reference_time is not None else common_base
            times=np.linspace(0,1,(header['frames']-1)*4+1);controls=[];poses=[];originals=[]
            for time in times:
                # The structural constant-hold contract above supplies the
                # rest basis explicitly and composes before rig evaluation.
                raw=src.decode_controls(data,header,float(time),missing_controls=src.rest if header['mode_raw'] else None);values=target_base.copy()
                values[:prefix]=rebase_controls(raw[:prefix],base,target_base[:prefix])
                controls.append(values);poses.append(dst.evaluate(values));originals.append(raw)
            np.savez_compressed(decoded/f'{tag}.npz',normalized_times=times,controls=np.asarray(controls),
                object_poses=np.asarray(poses),shared_original_controls=np.asarray(originals),
                source_base_controls=base,target_base_controls=target_base[:prefix])
            row=dict(tag=tag,frames=header['frames'],samples=len(times),samples_per_frame=4,mode_raw=0,
                sha256=sha(data),sample_sha256=sha((decoded/f'{tag}.npz').read_bytes()),
                shared_control_transfer=True,provider=bindings[tag],common_controls=prefix,
                source_actions=sorted(actions),source_hold_clip=tag if reference_time is not None else base_tag,
                source_hold_time=reference_time if reference_time is not None else 0.,
                source_mode_raw=header['mode_raw'],
                constant_hold_adapter=constant_holding_layer(header),
                missing_channel_basis='source rig rest; complete constant channels, then rebase onto target hold' if header['mode_raw'] else 'source rig rest',
                target_hold_clip=reference['clip'],retarget_policy='target hold * inverse(source hold) * source controls; target weapon holding pose',
                original_pose_layer_program_recovered=False,embedded_event_paths=header['embedded_event_paths'])
            report['clips']=[c for c in report['clips'] if c['tag']!=tag]+[row];converted.append(row)
            print('SHARED_SOURCE',tag,header['frames'],'frames',prefix,'identical controls',flush=True)
        except ValueError as error:failures.append(dict(clip=tag,actions=sorted(actions),reason=str(error)))
    write(decoded/'decode_report.json',report)
    player=read(out/'native'/f'{slug}_player_rig.json')
    export_channels(root,slug,bones,decoded,player.get('names',{}))
    result=dict(schema=1,converted=converted,failures=failures,common_controls=prefix,source_reference=base_tag,
        target_reference=reference,original_scheduler_recovered=False,
        contract='source absolute Guardian shared pose -> byte-identical control/skeleton prefix -> target hold; constant foreign weapon tail omitted',
        gameplay_installed=False)
    write(out/'shared_player_motion_report.json',result);return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    p.add_argument('--cache',type=Path,required=True);p.add_argument('--oracle',type=Path,required=True)
    p.add_argument('--allow-incomplete',action='store_true')
    a=p.parse_args()
    try:result=convert(a.root,a.weapon,a.cache,a.oracle)
    except ValueError as exc:
        result=dict(converted=[],failures=[dict(reason=str(exc))],status='unsupported',gameplay_installed=False)
        write(a.root/'converted/shared_player_motion_report.json',result)
        if not a.allow_incomplete:raise
    print(dict(converted=len(result['converted']),failures=result['failures']))
