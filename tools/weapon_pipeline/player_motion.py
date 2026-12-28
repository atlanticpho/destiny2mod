"""Discover first-person motion through the inventory's typed skeleton-entity field.

No weapon IDs, rig IDs or clip IDs are adapters. Runtime-dependent selector
branches are retained as conditions; they are not silently assigned defaults.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
from pathlib import Path
import shutil
import struct
import subprocess
import sys
from source_motion import (read,write,sha,u32,component_body,content_group_inputs,
    discover,validate_destination,skeleton_rows,source_names,HERE)
from inspect_clips import array,inspect
from decode_action_selectors import decode,decode_bank,decode_registry,select,fnv


class AbsentFirstPersonSkeleton(ValueError):
    """An explicitly null owned rig is not a decoder format failure."""

    def __init__(self,component,field,content_group):
        self.evidence=dict(component=component,field='WeaponSkeletonEntityD2',
            offset=field,content_group=content_group,reference_kind='explicit_null')
        super().__init__(f'First-person skeleton entity is explicitly absent in {component}'
            f' at 0x{field:X} for content group {content_group}; this source cannot use'
            ' the first-person gun animation route')


def first_person_reference(source,item):
    found=[]
    for tag in item['resources']:
        data=(_project_path(Path(source))/'raw'/f'{tag}.bin').read_bytes();body,schema=component_body(data)
        if schema!=0x8080356e:continue
        rows=array(data,body+0x680,0x128)
        if rows and u32(data,rows[0]-8)!=0x8080319b:raise ValueError('Unknown skeleton-entity group schema')
        selected=[row for row in rows if u32(data,row)==int(item['content_group'],16)]
        selection='explicit_content_group'
        if not selected:
            # The inline S8080319B precedes the array. Resolve it only when its
            # declared secondary content group is the inventory's exact group;
            # an unrelated missing group must never inherit an arbitrary rig.
            default=body+0x558
            if u32(data,default)==0x811c9dc5 and u32(data,default+0x28)==int(item['content_group'],16):
                selected=[default];selection='inline_default_secondary_content_group'
            # 245298, dynamo-stryker-actions/row-checks: the two native lookup
            # paths both return the inline record at 0xB80 for this table miss.
            # Limit admission to that verified input, without inferring overrides.
            elif (default==0xb80 and int(item['content_group'],16)==0xb66cbaca
                    and sha(data).lower()=='ee54e47c440deb120ab135bad029e685abc1cf8b9a74bf78c05421a2b809e979'):
                selected=[default];selection='verified_inline_on_content_group_miss'
        for row in selected:
            field=row+0xa0
            direct,flags,key=struct.unpack_from('<IIQ',data,field)
            if (direct,flags,key)==(0xffffffff,1,0):
                raise AbsentFirstPersonSkeleton(tag,field,item['content_group'])
            if direct!=0xffffffff or flags!=0:raise ValueError('Unsupported skeleton-entity reference encoding')
            found.append(dict(component=tag,schema='8080356E',row_schema='8080319B',row_offset=row,
                field='WeaponSkeletonEntityD2',offset=field+8,hash64=f'{key:016X}',source_sha256=sha(data),
                selection=selection,animation_tokens={f'{off:02X}':dict(hash=f'{u32(data,row+off):08X}',offset=row+off)
                    for off in (0x90,0x94)}))
    if len(found)!=1:raise ValueError('First-person skeleton entity is absent or ambiguous')
    return found[0]


def condition_tokens(action,link):
    """Tokens from this link's search tree, never from unrelated dimensions."""
    nodes=action['conditions'];index=action['links'][link][1]
    pending=[index];seen=set();tokens=set()
    while pending:
        i=pending.pop()
        if i in seen:raise ValueError('Condition cycle')
        seen.add(i);n=nodes[i];tokens.add(n['name_hash'])
        pending.extend(c for c in (n['greater'],n['less']) if c>=0)
    return sorted(tokens)


def conditional_choices(action,context,registry,limit=128):
    """Keep branches for missing runtime inputs, choosing only source node tokens."""
    pending=[dict(context)];results=[];seen=set()
    while pending:
        values=pending.pop();key=tuple(sorted(values.items()))
        if key in seen:continue
        seen.add(key)
        if len(seen)>limit:raise ValueError('Selector conditional expansion exceeds limit')
        result=select(action,values,registry)
        if 'missing_dimension' in result:
            dimension=result['missing_dimension']
            tokens=condition_tokens(action,result['missing_link'])
            if dimension in registry:tokens=[t for t in tokens if t in registry[dimension]]
            if tokens:
                pending.extend(values|{dimension:t} for t in tokens);continue
        results.append(dict(runtime_conditions={str(k):v for k,v in values.items() if k not in context},**result))
    return results


def registered_type_input(inputs,registry,actions=None):
    """Select the most specific registered member of the source class/subtype pair.

    The chosen field and any unregistered subtype stay in the report. This is
    a declared conversion rule, not a claim of latest native input execution.
    """
    fields=('90','94') if '90' in inputs['tokens'] else ('14','18')
    candidates=[dict(field=k,**inputs['tokens'][k]) for k in fields]
    known=[c for c in candidates if c['hash'] in registry.get(3,{})]
    winners=[c for c in known if all(x['hash'] in registry[3][c['hash']]['ancestors'] for x in known)]
    coverage=[]
    if not winners and actions:
        # The two first-person row tokens need not share an ancestry (e.g. a
        # generic presentation class and a launcher type). MC prefers the unique
        # owned token needing fewer authored entry fallbacks across required
        # actions. This is host policy, not recovered native input assignment.
        # Never introduce tokens from another row or change a partially matching
        # token just because a different weapon has convenient clips.
        from build_native_runtime import ALIASES
        by_hash={a['action_hash']:a for a in actions}
        required=set(ALIASES.values())|{'sprint_loop'}
        for candidate in known:
            variants={name:conditional_choices(by_hash[fnv(name)],{3:candidate['hash']},registry)
                      if fnv(name) in by_hash else [] for name in required}
            missing=[name for name in sorted(required) if not any(v.get('choices') for v in variants[name])]
            fallbacks=sum(min((sum(p.get('entry_fallback',False) for p in v['path'])
                              for v in choices if v.get('choices')),default=0) for choices in variants.values())
            coverage.append(dict(field=candidate['field'],hash=candidate['hash'],missing_actions=missing,
                                 entry_fallbacks=fallbacks))
        best=min((c['entry_fallbacks'] for c in coverage if not c['missing_actions']),default=None)
        winners=[c for c,e in zip(known,coverage) if not e['missing_actions'] and e['entry_fallbacks']==best]
    if len({c['hash'] for c in winners})!=1:raise ValueError('Source class/subtype pair has no unique registered ancestry')
    return dict(chosen=winners[-1],candidates=candidates,
        unregistered=[c for c in candidates if c not in known],native_input_assignment_verified=False,
        action_coverage=coverage,
        policy='unique owned row token resolving required MC actions with fewest source entry fallbacks' if coverage else
            'most specific registered source class/subtype token; no synthetic token')


def validate_runtime_action_inputs(selectors):
    from source_action_contract import runtime_aliases
    aliases=runtime_aliases(selectors)
    evaluations={r['action_hash']:r for r in selectors['evaluations']}
    missing=[action for action in (*aliases.values(),'sprint_loop')
             if not any(v.get('choices') for v in evaluations.get(fnv(action),{}).get('variants',[]))]
    if missing:
        from source_action_contract import inspect as inspect_contract
        contract=inspect_contract(selectors)
        detail='; '+contract['reason'] if contract['reload_layout']=='segmented' else ''
        raise ValueError('Required MC actions have no resolved owned source choice: '+', '.join(missing)+detail)


def export_action_hashes(selectors):
    from build_native_runtime import ALIASES
    # E2FDD0/E325D0 remap fire to this distinct authored ADS action.
    # Its hash was previously unnamed and omitted from the export whitelist.
    actions={fnv(a) for a in (*ALIASES.values(),'sprint_loop','iron_sight_fire')}
    from source_action_contract import extra_export_actions
    actions.update(extra_export_actions(selectors))
    return actions


def export_clip_rows(selectors,rows):
    if not selectors or selectors.get('all_source_actions'):return rows
    actions=export_action_hashes(selectors)
    wanted={c['clip'] for e in selectors['evaluations'] if e['action_hash'] in actions
            for v in e['variants'] for c in v.get('choices') or []}
    return [c for c in rows if c['tag'] in wanted or c.get('source_layer')]


def export_channels(root,slug,bones,decoded,words):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    import numpy as np
    from export_animations import local_channels,fixed_number,runtime_number
    rig=dict(source=bones,bone_names={str(b['index']):'source_'+b['hash'].lower() for b in bones},units_per_metre=38)
    report=read(decoded/'decode_report.json');animations={};errors=[]
    selector_path=_project_path(root/'converted/native'/f'{slug}_player_selectors.json')
    selectors=read(selector_path) if selector_path.exists() else {}
    for clip in export_clip_rows(selectors,report['clips']):
        poses=np.load(decoded/f'{clip["tag"]}.npz')['object_poses']
        channels,error,_=local_channels(poses,bones,rig,None)
        if error>1e-5:raise ValueError('Player channel roundtrip mismatch')
        times=np.linspace(0,(clip['frames']-1)/30,len(poses))
        animations['native.'+clip['tag'].lower()]=dict(loop=False,animation_length=(clip['frames']-1)/30,
            bones={name:{kind:{f'{times[i]:.7f}':[runtime_number(v) for v in value] for i,value in enumerate(values)}
                         for kind,values in kinds.items()} for name,kinds in channels.items()})
        errors.append(error)
    write(_project_path(root/'converted/animations'/f'{slug}_player.animation.json'),dict(format_version='1.8.0',animations=animations))
    write(_project_path(root/'converted/native'/f'{slug}_player_rig.json'),dict(**rig,names=words,space='source object space',
        camera_relative=False,mc_arm_proxies=False,player_weapon_composition=False,max_roundtrip_error=max(errors,default=0),
        compatibility_backend=report.get('backend'),latest_executable_parity_verified=False,ik_applied=False))


def convert(root,slug,oracle,game,charm,powershell,decode_clips=False,local_source=False,all_source_actions=False):
    if decode_clips:
        from source_export_guards import require_current_pose_decoder
        require_current_pose_decoder()
    root=_project_path(Path(root)).resolve();source=_project_path(root/'source');out=_project_path(root/'converted')
    item=read(source/'catalog.json')['items'][0];reference=first_person_reference(source,item)
    player=source/'player_motion';player.mkdir(exist_ok=True)
    def bridge(action,tags):
        if local_source:
            if action=='tags':
                for tag in tags:
                    if not (player/'raw'/f'{tag}.bin').exists():raise FileNotFoundError(tag)
            elif not (player/('resolved64.json' if action=='resolve64' else 'hash64_links.json')).exists():
                raise FileNotFoundError('Previously extracted '+action+' references are required')
            return
        request=player/'requested.txt';request.write_text('\n'.join(sorted(set(tags)))+'\n',encoding='ascii')
        subprocess.run([powershell,'-NoProfile','-File',str(HERE/'charm_bridge.ps1'),'-Action',action,
            '-GameDirectory',game,'-CharmDirectory',charm,'-OutputDirectory',str(player),'-TagList',str(request)],check=True)
    bridge('resolve64',[reference['hash64']]);resolved=read(player/'resolved64.json')
    entity=next(r['target'] for r in resolved if r['hash64']==reference['hash64']);reference['target']=entity
    data=validate_destination(player,dict(tag=entity,expected_schema='80809AD8'))
    rows=array(data,8,12)
    if not rows or u32(data,rows[0]-8)!=0x80809acd:raise ValueError('Unknown entity component array')
    components=[f'{u32(data,row):08X}' for row in rows];bridge('tags',components)
    skeleton=[]
    for tag in components:
        b=validate_destination(player,dict(tag=tag,expected_schema='80809B06'))
        if component_body(b)[1]==0x808081de:skeleton.append(tag)
    if len(skeleton)!=1:raise ValueError('Player entity has ambiguous skeleton')
    write(player/'catalog.json',dict(items=[dict(inventory_hash=item['inventory_hash'],pattern=entity,
        skeleton=skeleton[0],resources=components)]))
    # Shared actor resource, discovered by name and verified typed ownership.
    # Offline runs preserve their previously extracted camera binding.
    if not local_source:
        from source_fp_camera import ensure_binding
        ensure_binding(root,game,charm,powershell)
    discovery=discover(player);resources=discovery['resources']
    discovery['edges'].insert(0,dict(source=reference['component'],target=entity,field=reference['field'],
        schema=reference['schema'],offset=reference['offset'],hash64=reference['hash64']))
    bridge('tags',[resources[k]['tag'] for k in ('bank','registry','selector')])
    tables={k:validate_destination(player,resources[k]) for k in ('bank','registry','selector')}
    bridge('links',[resources['bank']['tag']])
    links={r['hash64']:r['target'] for r in read(player/'hash64_links.json')}
    clipdata=lambda tag:validate_destination(player,dict(tag=tag,expected_schema='80808BE0'))
    bank=decode_bank(tables['bank'],links,clipdata)
    bones=skeleton_rows((player/'raw'/f'{skeleton[0]}.bin').read_bytes())
    control_tag=resources['control']['tag'];control=(player/'raw'/f'{control_tag}.bin').read_bytes()
    controls=len(array(control,component_body(control)[0]+0xb8,52))
    inputs=dict(status='decoded',tokens=reference['animation_tokens'])
    content_inputs=content_group_inputs(source,item)
    # Decode labels for all registry and selector tokens, not a weapon-specific vocabulary.
    raw_registry=decode_registry(tables['registry'],{})
    hashes=[f'{u32(tables["selector"],p):08X}' for p in array(tables['selector'],8,8)]
    hashes.extend(n['name_hash'] for a in decode(tables['selector'],bank,{}) for n in a['conditions'])
    words=source_names([*hashes,*[h for r in raw_registry.values() for h in r],*[b['hash'] for b in bones]],_project_path(Path(charm))/'wordlist.txt.gz')
    registry=decode_registry(tables['registry'],words);actions=decode(tables['selector'],bank,words)
    type_input=registered_type_input(inputs,registry,actions);token=type_input['chosen']['hash']
    from source_selector_adapter import adapt_actions
    evaluation_actions,adaptations=adapt_actions(actions,{3:token},registry,conditional_choices)
    evaluations=[];selected=set();outside_scope=set()
    for action in evaluation_actions:
        variants=conditional_choices(action,{3:token},registry)
        evaluations.append(dict(action_hash=action['action_hash'],names=action['names'],variants=variants))
    # Qualify before the export whitelist: otherwise a later runtime pass can
    # discover the positive per-round constant only after its own stages were
    # omitted from decoded/exported player motion.
    from source_action_contract import qualify_source_reload
    from source_gameplay import inspect as inspect_gameplay
    reload_contract=qualify_source_reload(dict(evaluations=evaluations),inspect_gameplay(root,read(_project_path(root/'api_inventory.json'))))
    required_actions=export_action_hashes(reload_contract)
    for action in evaluations:
        clips={c['clip'] for v in action['variants'] for c in (v.get('choices') or [])}
        if all_source_actions or action['action_hash'] in required_actions:selected.update(clips)
        else:outside_scope.update(clips)
    eligible=[];deferred=[]
    for tag in sorted(selected):
        raw_clip=clipdata(tag)
        header=inspect(raw_clip,tag)
        # 0x146 describes the stream encoding. Composition is the independent
        # current header byte at 0x181, as checked by current_pose_decoder.
        composition_mode=raw_clip[0x181]
        reason='different source rig binding' if header['nodes']!=len(bones) or header['channels']!=controls else 'source additive/base composition required' if composition_mode!=0 else None
        if reason:deferred.append(dict(clip=tag,reason=reason,nodes=header['nodes'],channels=header['channels'],composition_mode_raw=composition_mode,stream_mode_raw=header['mode_raw']));continue
        eligible.append(tag)
    for name,data in tables.items():discovery['source_sha256'][resources[name]['tag']]=sha(data)
    discovery['source_sha256'][entity]=sha(validate_destination(player,dict(tag=entity,expected_schema='80809AD8')))
    for row in bank:
        discovery['edges'].append(dict(source=resources['bank']['tag'],target=row['clip'],field='clip',schema='8080289F',offset=row['bank_offset']+32,hash64=row['hash64']))
        discovery['source_sha256'][row['clip']]=sha(clipdata(row['clip']))
    write(out/'player_motion_discovery.json',dict(**discovery,weapon_reference=reference,player_type_input=type_input,
        non_player_content_group_inputs=content_inputs))
    write(out/'native'/f'{slug}_player_selectors.json',dict(schema=1,source=resources['selector']['tag'],bank=resources['bank']['tag'],
        registry_source=resources['registry']['tag'],token_registry=registry,actions=actions,evaluations=evaluations,
        source_context={'3':token},source_type_input=type_input,runtime_defaults_invented=False,
        mc_selector_adaptations=adaptations,all_source_actions=all_source_actions,source_sha256=discovery['source_sha256'],
        **{key:reload_contract[key] for key in ('source_reload_contract','source_heat_contract') if key in reload_contract}))
    decoded=_project_path(root/'animation_research/player_decoded')
    if decode_clips and not all_source_actions:
        validate_runtime_action_inputs(reload_contract)
    if decode_clips and eligible:
        from verified_sample_cache import seed
        seed(root,player,control_tag,skeleton[0],decoded)
        subprocess.run([sys.executable,str(HERE/'decode_latest.py'),str(player),'--rig',control_tag,'--skeleton',skeleton[0],
            '--oracle-directory',str(oracle),'--clips',*eligible,'--output',str(decoded),'--resume'],check=True)
        export_channels(root,slug,bones,decoded,words)
    if decode_clips:
        # Some weapon selectors own shared firing clips whose extra tail groups
        # are rejected by the original compositor. Use that native group rule,
        # as ADS already does, rather than silently omitting the firing action.
        from source_firing_pose import prepare as prepare_firing_pose
        if prepare_firing_pose(root,oracle):
            export_channels(root,slug,bones,decoded,words)
        # ADS fire is a separate source action. Its rig group application must
        # also be sampled when a shared clip has a different weapon tail.
        from source_ads_fire_native import prepare as prepare_ads_fire
        prepare_ads_fire(root,oracle)
    report=dict(schema=1,weapon=slug,source_driven=True,entity=entity,skeleton=skeleton[0],control=control_tag,
        bones=len(bones),controls=controls,actions=len(actions),selected_clips=len(selected),eligible_clips=eligible,
        decoded_clips=len(read(decoded/'decode_report.json')['clips']) if decode_clips and eligible else 0,
        deferred_clips=deferred,player_type_token=token,player_type_names=words.get(token,[]),
        sample_scope='all_source_actions' if all_source_actions else 'MC weapon actions and sprint',
        unsampled_non_weapon_actions=sorted(outside_scope-selected),
        type_input=type_input,native_input_assignment_verified=False,
        runtime_condition_branches_preserved=True,player_weapon_composition_ready=False,playable_weapon_ready=False,
        remaining=['shared/additive rig composition','camera and palm contact conversion','MC input timing and full integration'])
    write(out/'player_motion_report.json',report);print(json.dumps(report,ensure_ascii=False),flush=True);return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    p.add_argument('--oracle-directory',type=Path,required=True);p.add_argument('--game',required=True);p.add_argument('--charm',required=True)
    p.add_argument('--powershell',default='pwsh');p.add_argument('--decode',action='store_true')
    p.add_argument('--local-source',action='store_true',help='Use previously extracted references and bytes without launching Charm')
    p.add_argument('--all-source-actions',action='store_true',help='Also sample ability and other actions unused by the MC weapon scheduler')
    a=p.parse_args()
    convert(a.root,a.weapon,a.oracle_directory,a.game,a.charm,a.powershell,a.decode,a.local_source,a.all_source_actions)
