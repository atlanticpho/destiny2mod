"""Bind MC shot audio from owned sequence topology and shared Wwise switches.

No inventory/family/bank fingerprint selects a weapon. The admitted topology is
an immediate root-level perspective event, with any co-owned environment event;
unsupported or ambiguous sequences fail. This does not execute the native VFX VM.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import shutil
import struct
import subprocess
import sys
import xml.etree.ElementTree as ET
from pathlib import Path
from source_motion import read,write,sha,component_body,u32,HERE,source_names
from inspect_clips import array
from decode_action_selectors import fnv
from native_audio_runtime import layers
from bind_mountaintop_audio import field,clip_events

# Shared switch semantics already used by the native runtime. They are not
# weapon identities; each admitted graph must actually contain these branches.
PERSPECTIVE=3264262460
VIEWS={'local':4242892217,'remote':2369155019}
ENVIRONMENT=3932398587
ENVIRONMENTS={'inside':3553349781,'outside':438105790}


def sequence_sounds(data,links):
    body,schema=component_body(data)
    if schema!=0x80808179:raise ValueError('Unsupported source sequence component')
    groups=[]
    for f in (456,472):
        nodes=[]
        for row in array(data,body+f,24):
            at=row+16+struct.unpack_from('<q',data,row+16)[0]
            if not 4<=at<=len(data)-36:raise ValueError('Sequence node outside resource')
            nodes.append(dict(offset=at,schema=f'{u32(data,at-4):08X}',name=f'{u32(data,at):08X}',
                parent=struct.unpack_from('<h',data,at+6)[0],flags_raw=u32(data,at+8),
                start=struct.unpack_from('<f',data,at+16)[0]))
        groups.append(nodes)
    output=[]
    for node in groups[1]:
        if node['schema']!='80806640':continue
        at=node['offset'];direct,flags,key=struct.unpack_from('<IIQ',data,at+80)
        if direct!=0xffffffff or flags!=0 or f'{key:016X}' not in links:raise ValueError('Unresolved sequence sound reference')
        parent=node['parent']
        admitted=(parent==0 and bool(groups[0]) and groups[0][0]['parent']==-1
            and groups[0][0]['name']==fnv('') and groups[0][0]['start']==0 and node['start']==0)
        ancestry=[];seen=set()
        while parent!=-1:
            if parent in seen or not 0<=parent<len(groups[0]):
                raise ValueError('Invalid sequence sound parent chain')
            seen.add(parent);ancestor=groups[0][parent]
            ancestry.append(dict(index=parent,**ancestor));parent=ancestor['parent']
        # Parallel groups may still own start/finish predicates at +48/+56.
        # Their type and start time alone do not admit every child.
        for ancestor in ancestry:
            for field,label in ((48,'start_predicate'),(56,'finish_predicate')):
                pointer=ancestor['offset']+field
                relative=struct.unpack_from('<q',data,pointer)[0]
                if relative:
                    target=pointer+relative
                    if not 4<=target<=len(data)-16:raise ValueError('Sequence predicate outside owner')
                    kind=data[target];predicate=dict(offset=target,schema=f'{u32(data,target-4):08X}',kind=kind,raw=data[target:target+16].hex())
                    if kind==0:
                        low,high,index=struct.unpack_from('<ffi',data,target+4)
                        predicate.update(minimum=low,maximum_exclusive=high,source_channel_index=index)
                    ancestor[label]=predicate
                    admitted=False
        output.append(dict(**node,hash64=f'{key:016X}',sound=links[f'{key:016X}'],
            immediate_root=admitted,parent_chain=ancestry,
            dispatch_status='admitted_immediate_root' if admitted else 'unresolved_parent_dispatch'))
    return output


def discover_sequence_events(sequences, banks, nodes, event_names, sound_bindings=None):
    """Keep conditional/stop/parameter events before the runtime role filter.

    A sound bank can contain several events; its name alone does not prove
    which event a sequence invokes. This is discovery, never a runtime binding.
    """
    result=[]
    for component, rows in sequences.items():
        for row in rows:
            bank=banks[row['sound']];ns=nodes[bank];events=[]
            for ident,event in ns.items():
                if event.get('name')!='CAkEvent':continue
                actions=[]
                for ref in event.findall('.//field[@name="ulActionID"]'):
                    action_id=int(ref.get('value'));action=ns.get(action_id)
                    if action is None:raise ValueError('Missing source audio action')
                    targets=action.findall('.//field[@name="idExt"]')
                    target=int(targets[0].get('value')) if len(targets)==1 else None
                    child=ns.get(target);kind=child.get('name') if child is not None else None
                    actions.append(dict(id=action_id,kind=action.get('name'),target=target,
                        target_kind=kind,switch_group=field(child,'ulGroupID') if kind=='CAkSwitchCntr' else None,
                        source_xml=ET.tostring(action,encoding='unicode')))
                events.append(dict(event=f'{ident:08X}',names=event_names.get(f'{ident:08X}',[]),actions=actions))
            binding=(sound_bindings or {}).get(row['sound'])
            if binding:
                for event in events:
                    event['reference_roles']=[r['role'] for r in binding['references'] if r['event']==event['event']]
            result.append(dict(component=component,node=row,bank=bank,events=events,
                               sound_event_binding=binding))
    return dict(schema=2,sequences=result,
                event_selection_verified=bool(result) and all(r['sound_event_binding'] for r in result),
                sequence_dispatch_verified=False,runtime_installed=False)


def action_graph(nodes,event,owned_banks=None):
    play=[];stop=[];breaks=[];properties=[];seeks=[]
    for f in event.findall('.//field[@name="ulActionID"]'):
        n=nodes[int(f.get('value'))];kind=n.get('name')
        if kind=='CAkActionBreak':
            breaks.append(field(n,'idExt'));continue
        if kind=='CAkActionSetAkProp':
            properties.append(dict(target=field(n,'idExt'),action_type=field(n,'ulActionType'),
                source_xml=ET.tostring(n,encoding='unicode')));continue
        if kind=='CAkActionSeek':
            seeks.append(dict(target=field(n,'idExt'),source_xml=ET.tostring(n,encoding='unicode')));continue
        if kind not in ('CAkActionPlay','CAkActionStop'):raise ValueError('Unsupported Wwise action '+kind)
        (play if kind=='CAkActionPlay' else stop).append(field(n,'idExt'))
    if not play:raise ValueError('Event has no audio Play target')
    cross_stops=[]
    for target in stop:
        if target in play:continue
        owners=[bank for bank,rows in (owned_banks or {}).items() if target in rows
            and rows[target].get('name') in ('CAkSound','CAkSwitchCntr','CAkRanSeqCntr','CAkLayerCntr')]
        if not owners:
            if hasattr(nodes,'resolve_stop'):
                cross_stops.append(nodes.resolve_stop(target));continue
            raise ValueError('Unmatched audio stop target')
        cross_stops.append(dict(target=target,banks=sorted(owners),
            runtime_status='retained_source_stop; native object mixer not executed'))
    return dict(play=play,stop=stop,breaks=breaks,properties=properties,seeks=seeks,cross_stops=cross_stops)


def event_actions(nodes,event):
    graph=action_graph(nodes,event)
    if graph['breaks'] or graph['properties'] or graph['seeks']:raise ValueError('Event needs lifecycle/property handling')
    play,stop=graph['play'],graph['stop']
    return play,stop


def perspective_only_tree(nodes, roots):
    """Prove both shot perspectives close without an environment input.

    An absent external node, unknown switch, continuous container or cycle is
    not evidence that a weapon has no separate environment event. Unused switch
    parameter records are not children; follow the actual selected NodeLists.
    """
    evidence={}
    def visit(ident,stack):
        if ident in stack:raise ValueError('Unresolved shot tree cycle')
        try:n=nodes[ident]
        except KeyError as error:raise ValueError('Unresolved external shot tree node '+str(ident)) from error
        kind=n.get('name');children=[]
        if kind=='CAkSound':field(n,'sourceID')
        elif kind in ('CAkRanSeqCntr','CAkLayerCntr'):
            if kind=='CAkRanSeqCntr' and field(n,'bIsContinuous'):
                raise ValueError('Unresolved continuous shot tree')
            children=[int(f.get('value')) for f in n.findall('.//object[@name="Children"]/field[@name="ulChildID"]')]
            if not children:raise ValueError('Empty shot tree container')
        elif kind=='CAkSwitchCntr':
            if field(n,'ulGroupID')!=PERSPECTIVE:
                raise ValueError('Unresolved environment or other input in shot tree')
            for value in VIEWS.values():
                choices=[p for p in n.findall('.//object[@name="CAkSwitchPackage"]') if field(p,'ulSwitchID')==value]
                if len(choices)!=1:raise ValueError('Missing shot tree perspective')
                branch=[int(f.get('value')) for f in choices[0].findall('.//field[@name="NodeID"]')]
                if hasattr(nodes,'selected_switch_children'):
                    branch=nodes.selected_switch_children(ident,branch,{PERSPECTIVE:value},(*stack,ident))
                children.extend(branch)
        else:raise ValueError('Unsupported shot tree node '+str(kind))
        evidence[ident]=dict(node=ident,kind=kind,children=children)
        for child in children:visit(child,(*stack,ident))
    for root in roots:visit(root,())
    for value in VIEWS.values():
        if not any(layers(nodes,root,{PERSPECTIVE:value}) for root in roots):
            raise ValueError('No audible shot perspective')
    return list(evidence.values())


def classify(sequences,banks,nodes,event_names=None,sound_bindings=None):
    shots=[];tails=[];dry=[];rejected=[];lifecycles=[]
    for component,rows in sequences.items():
        for row in rows:
            if not row['immediate_root']:continue
            bank=banks[row['sound']];ns=nodes[bank]
            if sound_bindings is not None:
                from source_sound_events import selected_events
                events=selected_events(ns,sound_bindings[row['sound']])
            else:
                events=ns.items()
            for ident,event in events:
                if event.get('name')!='CAkEvent':continue
                try:
                    graph=action_graph(ns,event,nodes);play,stop=graph['play'],graph['stop']
                except ValueError as error:
                    rejected.append(f"{row['sound']}:{ident:08X}: {error}")
                    continue
                # Some co-owned banks contain unrelated external reload nodes.
                # They are not a perspective/environment root. Resolve them if
                # their event is actually selected, not during role discovery.
                switch=lambda r,g:r in ns and ns[r].get('name')=='CAkSwitchCntr' and field(ns[r],'ulGroupID')==g
                role=dict(component=component,node=row,bank=bank,sound=row['sound'],event=f'{ident:08X}',play=play,stop=stop)
                if graph['cross_stops']:role['cross_stops']=graph['cross_stops']
                if graph['breaks'] or graph['properties'] or graph['seeks']:
                    lifecycles.append(dict(role,breaks=graph['breaks'],properties=graph['properties']))
                    continue
                names=(event_names or {}).get(f'{ident:08X}',[])
                named_empty=any(n.endswith('_empty') and 'reload' not in n.split('_') for n in names)
                is_empty=ident==int(fnv('pw_empty'),16) or (named_empty and not stop and len(play)==1 and switch(play[0],PERSPECTIVE))
                if is_empty:
                    dry.append(dict(role,source_event_names=names))
                    continue
                if any(switch(r,PERSPECTIVE) and r in stop for r in play):
                    # Some source events contain body, environment and extra
                    # parallel voices together. Split only the typed environment
                    # switch; retain every other Play root as a shot voice.
                    environment=[r for r in play if switch(r,ENVIRONMENT)]
                    shots.append(dict(role,play=[r for r in play if r not in environment],source_play_roots=play))
                    if environment:tails.append(dict(role,play=environment,embedded_in_shot=True,source_play_roots=play))
                elif sound_bindings is not None and not stop and any(switch(r,PERSPECTIVE) for r in play):
                    # A descriptor-selected finite one-shot does not need Stop.
                    # Prove the entire audible tree; never infer this role from
                    # a bank name or from an unrelated event in the same bank.
                    try:
                        closure=perspective_only_tree(ns,play)
                    except ValueError as error:
                        rejected.append(f"{row['sound']}:{ident:08X}: {error}")
                    else:
                        shots.append(dict(role,finite_play_only_tree=closure))
                if len(play)==1 and switch(play[0],ENVIRONMENT) and not stop:tails.append(role)
    # A looped firing voice has a separate end event: it breaks that exact
    # perspective root and starts the co-owned environment tail. MC confirms
    # each round individually, so emit one original random grain per round.
    # Keep the volume/fade actions as explicit mixer gaps, not silent success.
    for start in lifecycles:
        ns=nodes[start['bank']]
        perspective=[r for r in start['play'] if r in ns and ns[r].get('name')=='CAkSwitchCntr' and field(ns[r],'ulGroupID')==PERSPECTIVE]
        if len(perspective)!=1 or start['breaks'] or start['stop']:continue
        ends=[e for e in lifecycles if e['bank']==start['bank'] and e['component']==start['component']
              and e['breaks']==perspective and len(e['play'])==1
              and e['play'][0] in ns and ns[e['play'][0]].get('name')=='CAkSwitchCntr'
              and field(ns[e['play'][0]],'ulGroupID')==ENVIRONMENT]
        if len(ends)!=1:continue
        shots.append(dict(start,mc_per_shot_grain=True,source_end_event=ends[0]['event'],
            adapter='One original random grain per MC confirmed round; native continuous mixer/fades not executed'))
        tails.append(ends[0])
    if len(shots)!=1 or len(dry)!=1:
        raise ValueError(f'No unique source shot/dry-fire topology (shot={len(shots)}, dry={len(dry)}); rejected events: '+ '; '.join(rejected))
    tails=[t for t in tails if t['component']==shots[0]['component']]
    no_environment=None
    if not tails:
        no_environment=dict(scope='owned immediate shot event, both selected perspectives',
            nodes=perspective_only_tree(nodes[shots[0]['bank']],shots[0]['play']),
            native_engine_reverb_verified=False)
    return dict(shot=shots[0],environment=tails[0] if tails else None,environment_layers=tails,dry_fire=dry[0],
                no_separate_environment=no_environment)


def build(root,slug,game,charm,powershell,vgmstream,wwiser,output_directory=None):
    import soundfile as sf
    root=_project_path(Path(root));source=_project_path(root/'source');out=_project_path(Path(output_directory)) if output_directory else _project_path(root/'converted/first_person')
    rows=read(source/'sounds.json');components=sorted({r['component'] for r in rows if r.get('source_kind')=='unnamed_sequence'})
    research=source/'audio_sequences';(research/'raw').mkdir(parents=True,exist_ok=True)
    for tag in components:shutil.copy2(source/'raw'/f'{tag}.bin',research/'raw'/f'{tag}.bin')
    request=research/'requested.txt';request.write_text('\n'.join(components)+'\n',encoding='ascii')
    subprocess.run([powershell,'-NoProfile','-File',str(HERE/'charm_bridge.ps1'),'-Action','links','-TagList',str(request),
        '-GameDirectory',game,'-CharmDirectory',charm,'-OutputDirectory',str(research)],check=True)
    links={r['hash64']:r['target'] for r in read(research/'hash64_links.json')}
    sequences={t:sequence_sounds((source/'raw'/f'{t}.bin').read_bytes(),links) for t in components}
    candidates={r['sound'] for r in rows}
    if any(r['sound'] not in candidates for nodes in sequences.values() for r in nodes):raise ValueError('Sequence sound not in original extraction')
    def rawfile(tag):
        return next(p for p in (source/'raw'/f'{tag}.bin',source/'player_audio_events/raw'/f'{tag}.bin',
            research/'raw'/f'{tag}.bin',source/'audio_dependencies/raw'/f'{tag}.bin') if p.exists())
    # Newer player clips reference sound resources directly by hash64, rather
    # than only the weapon's named event table. Use the same extracted owner
    # chain as the local animation binder for remote reload markers.
    player_links={}
    for folder in (source,source/'player_motion',source/'player_audio_events'):
        if (folder/'hash64_links.json').exists():
            player_links.update({r['hash64']:r['target'] for r in read(folder/'hash64_links.json')})
    known_sounds={r['sound'] for r in rows}
    player_report=read(_project_path(root/'converted/player_audio_report.json'))
    player_sounds={r['sound'] for r in player_report.get('events',{}).values()}
    for tag in sorted((set(player_links.values()) & player_sounds)-known_sounds):
        try:path=rawfile(tag)
        except StopIteration:continue
        meta=read(path.with_suffix('.json'))
        if meta['metadata']['Reference']['Hash32']!=0x80809738:continue
        payload=path.read_bytes()
        if sha(payload).lower()!=meta['sha256'].lower():raise ValueError('Changed direct clip sound '+tag)
        from inspect_clips import array
        rows.append(dict(sound=tag,source_kind='direct_clip_event',
            wems=[f'{u32(payload,at):08X}' for at in array(payload,32,4)]))
    banks={r['sound']:f'{u32(rawfile(r["sound"]).read_bytes(),24):08X}' for r in rows}
    for bank in set(banks.values()):shutil.copy2(rawfile(bank),research/f'{bank}.bnk')
    xml=research/'runtime_banks.xml'
    subprocess.run([sys.executable,wwiser,'-d','xml','-dn',str(xml.with_suffix('')),
        *[str(research/f'{bank}.bnk') for bank in sorted(set(banks.values()))]],check=True)
    tree=ET.fromstring('<banks>'+xml.read_text(encoding='utf-8')+'</banks>')
    nodes={_project_path(Path(b.get('filename'))).stem:{field(n,'ulID'):n for n in b.findall('./object[@name="HircChunk"]/list/object')} for b in tree}
    for bank in tree:
        for node in nodes[_project_path(Path(bank.get('filename'))).stem].values(): node.set('_bank_version',bank.get('version'))
    from source_audio_dependencies import Dependencies
    dependencies=Dependencies(source,nodes,rawfile,game,charm,powershell,wwiser)
    nodes={bank:dependencies.view(bank) for bank in nodes}
    event_names=source_names([f'{i:08X}' for ns in nodes.values() for i,n in ns.items() if n.get('name')=='CAkEvent'],_project_path(Path(charm))/'wordlist.txt.gz')
    from source_sound_events import decode as decode_sound_events
    sound_bindings={sound:decode_sound_events(rawfile(sound).read_bytes(),
        read(rawfile(sound).with_suffix('.json')),nodes[bank],bank)
        for sound,bank in banks.items() if any(r['sound']==sound for rows in sequences.values() for r in rows)}
    discovery=discover_sequence_events(sequences,banks,nodes,event_names,sound_bindings)
    discovery['source_sequence_sha256']={t:sha((source/'raw'/f'{t}.bin').read_bytes()) for t in components}
    discovery['source_bank_sha256']={t:sha(rawfile(t).read_bytes()) for t in set(banks.values())}
    discovery_path=_project_path(root/'converted/source_audio_event_discovery.json')
    write(discovery_path,discovery)
    try:
        roles=classify(sequences,banks,nodes,event_names,sound_bindings)
    except ValueError as error:
        discovery['runtime_binding_error']=str(error);write(discovery_path,discovery)
        item=read(_project_path(root/'api_inventory.json'))
        if item.get('hash') in (1685137410,4284533075):
            from source_exotic_audio import compile_roles
            roles=compile_roles(root,sequences,banks,nodes,sound_bindings,event_names)
            discovery['immediate_root_classifier_rejection']=discovery.pop('runtime_binding_error')
            discovery['mc_binding']=roles['dispatch'];write(discovery_path,discovery)
        elif item.get('type')==31:
            from source_bow_audio import compile_roles
            roles=compile_roles(sequences,banks,nodes,sound_bindings)
            discovery['immediate_root_classifier_rejection']=discovery.pop('runtime_binding_error')
            discovery['mc_binding']='owned_named_bow_fire_work_node_on_MC_release'
            write(discovery_path,discovery)
        elif item.get('type') not in (11,22):
            from source_sustained_audio import compile_roles
            roles=compile_roles(sequences,banks,nodes,sound_bindings,event_names)
            discovery['immediate_root_classifier_rejection']=discovery.pop('runtime_binding_error')
            discovery['mc_binding']='owned_entry_companion_sustained_voice_lifecycle'
            write(discovery_path,discovery)
        else:
            from source_charge_trigger import inspect as inspect_charge
            from source_gameplay import inspect as inspect_gameplay
            charge=inspect_charge(item,inspect_gameplay(root,item))
            write(_project_path(root/'converted/source_charge_trigger.json'),charge)
            if charge.get('native_bolts_per_volley') is None:raise
            from source_charge_audio import compile_roles
            roles=compile_roles(root,sequences,banks,nodes,sound_bindings,item,event_names)
            discovery['immediate_root_classifier_rejection']=discovery.pop('runtime_binding_error')
            discovery['mc_binding']='owned_charge_range_gates_and_firing_group'
            write(discovery_path,discovery)
    media={read(rawfile(w).with_suffix('.json'))['metadata']['Reference']['Hash32']:w for r in rows for w in r['wems']}
    definitions=read(out/'sounds.json');files={};evidence=[];silent=[]
    def emit(name,sound,start,switches,remote,allow_continuous=False):
        result=[]
        selected=layers(dependencies.view(banks[sound]),start,switches,allow_silence=True,allow_continuous=allow_continuous)
        dependencies.resolve_media({leaf['media'] for _,selection in selected for leaf in selection},media)
        if not selected:silent.append(dict(role=name,sound=sound,bank=banks[sound],root=start,switches=switches,reason='Explicit empty source switch branch'))
        for voice,selection in selected:
            entries=[]
            for leaf in selection:
                wem=media[leaf['media']];file=wem.lower()+('_mono' if remote else '')
                path=out/'sounds'/slug/(file+'.ogg');path.parent.mkdir(parents=True,exist_ok=True)
                if file not in files:
                    cached=_project_path(root/'converted/sounds/native'/(wem.lower()+'.ogg'))
                    if cached.exists() and sf.info(cached).channels <= 2:samples,rate=sf.read(cached,always_2d=True)
                    else:
                        wave=research/(wem+'.wav');binary=research/(wem+'.wem');shutil.copy2(rawfile(wem),binary)
                        subprocess.run([vgmstream,'-i','-D','2','-o',str(wave),str(binary)],check=True,stdout=subprocess.DEVNULL)
                        samples,rate=sf.read(wave,always_2d=True)
                    from audio_encoding import write_vorbis
                    write_vorbis(path,samples.mean(axis=1) if remote else samples,rate)
                    files[file]=dict(source=wem,source_sha256=sha(rawfile(wem).read_bytes()),sha256=sha(path.read_bytes()))
                entries.append(dict(name=f'destiny2_gunpack:{slug}/{file}',stream=False))
            event=slug+'.runtime_'+name+'_'+str(voice);definitions[event]=dict(sounds=entries)
            result.append('destiny2_gunpack:'+event)
            evidence.append(dict(event=event,sound=sound,bank=banks[sound],bank_sha256=sha(rawfile(banks[sound]).read_bytes()),root=voice,leaves=selection))
        return result
    shots={};environments={k:{} for k in ENVIRONMENTS};dry={}
    for view,value in VIEWS.items():
        switches={PERSPECTIVE:value,**roles.get('source_switches',{})};remote=view=='remote'
        shots[view]=[e for node in roles['shot']['play'] for e in emit('shot_'+view,roles['shot']['sound'],node,switches,remote,roles['shot'].get('mc_per_shot_grain',False))]
        dry[view]=[e for node in roles['dry_fire']['play'] for e in emit('dry_'+view,roles['dry_fire']['sound'],node,switches,remote)]
        for location,env in ENVIRONMENTS.items():
            environments[location][view]=[]
            for index,role in enumerate(roles['environment_layers']):
                suffix='_'+str(index) if len(roles['environment_layers'])>1 else ''
                environments[location][view].extend(e for node in role['play'] for e in emit('tail_'+location+'_'+view+suffix,
                    role['sound'],node,{**switches,ENVIRONMENT:env},remote))
    runtime=read(out/'native'/f'{slug}_runtime.json')
    stages=list(runtime['heat_vent']['actions']) if runtime.get('heat_vent') else list(runtime['segmented_reload']['actions']) if runtime.get('segmented_reload') else ['reload_tactical']
    if runtime.get('segmented_reload') and any(len(runtime['action_evidence'][stage]['candidates'])!=1 for stage in stages):
        raise ValueError('Segmented reload remote audio needs the selected clip identity for weighted stage variants')
    reload_tags={stage:runtime['action_evidence'][stage]['candidates'][0]['clip'] for stage in stages}
    reload_tag=next(iter(reload_tags.values()))
    markers=[dict(marker,stage=stage) for stage,tag in reload_tags.items()
        for marker in clip_events((source/'player_motion/raw'/f'{tag}.bin').read_bytes())]
    named={r['event']:r for r in rows if r.get('event')};remote=[];reload_gaps=[]
    direct={r['sound']:r for r in rows}
    for marker in markers:
        row=direct.get(player_links.get(marker.get('hash64'))) if 'hash64' in marker else named.get(marker.get('event_hash'))
        if row is None:
            if 'hash64' in marker:
                target=player_links.get(marker['hash64']);verified_non_audio=False
                if target:
                    try:
                        verified_non_audio=read(rawfile(target).with_suffix('.json'))['metadata']['Reference']['Hash32']!=0x80809738
                    except (StopIteration,FileNotFoundError):pass
                if not verified_non_audio:
                    reload_gaps.append(dict(time=marker['time'],hash64=marker['hash64'],reason='Unresolved direct clip sound'))
            continue
        ns=dependencies.view(banks[row['sound']])
        sound=row['sound']
        if sound not in sound_bindings:
            sound_bindings[sound]=decode_sound_events(rawfile(sound).read_bytes(),
                read(rawfile(sound).with_suffix('.json')),ns,banks[sound])
        # A reload marker enters the sound once. The companion event belongs
        # to its lifecycle; do not mix its voices into the entry playback.
        play,stop=event_actions(ns,ns[int(sound_bindings[sound]['entry_event'],16)])
        for node in play:
            # A real cross-bank play target is an audio dependency, not a
            # reason to omit a remote reload voice from an otherwise ready gun.
            from source_audio_dependencies import AbsentReferencedNode
            try:
                ns[node]
            except AbsentReferencedNode as error:
                if not dependencies.complete_negative(error.evidence):
                    raise
                reload_gaps.append(dict(time=marker['time'],sound=sound,bank=banks[sound],
                    node=node,reason='Direct reload voice absent from complete current typed-bank index',
                    lookup=error.evidence))
                continue
            for effect in emit('reload_remote_'+row['sound'].lower(),row['sound'],node,{PERSPECTIVE:VIEWS['remote']},True):
                remote.append(dict(time=marker['time'],effect=effect,**({'stage':marker['stage']} if runtime.get('segmented_reload') or runtime.get('heat_vent') else {})))
    animations=read(out/'animations'/f'{slug}.animation.json')['animations']
    resource=dict(schema=1,gun_id='destiny2_gunpack:'+slug,local_shot=shots['local'],remote_shot=shots['remote'],
        dry_fire=dry,environment=environments,remote_reload=sorted(remote,key=lambda m:m['time']),
        reload_length=animations['native.'+reload_tag.lower()]['animation_length'],weapon_audio_ready=True,
        source_mixer_complete=False,projectile_audio_ready=False,source_roles=roles,
        remote_reload_complete=not reload_gaps,unresolved_remote_reload=reload_gaps,
        dispatch='MC confirmed shot and reload; admitted source immediate-root sequence topology',
        mixing='Source parallel voices and switch branches; MC attenuation; native RTPC/DSP not executed')
    if roles.get('aimed_shot'):
        role=roles['aimed_shot']
        resource['aimed_shot']={view:[e for node in role['play'] for e in emit('ads_shot_'+view,
            role['sound'],node,{PERSPECTIVE:value},view=='remote')] for view,value in VIEWS.items()}
        resource['aimed_shot_adapter']='MC confirmed shot aiming state selects the source-owned named hip fire / ads fire nodes; native sequence scheduler is not executed'
    if roles.get('alternate_shot'):
        role=roles['alternate_shot']
        resource['alternate_shot']={view:[e for node in role['play'] for e in emit('alternate_shot_'+view,
            role['sound'],node,{PERSPECTIVE:value},view=='remote')] for view,value in VIEWS.items()}
        resource['alternate_adapter']=roles['alternate_adapter']
    if roles.get('sustained'):
        role=roles['shot'];end=roles['sustained']['end'];voices={}
        for view,value in VIEWS.items():
            switches={PERSPECTIVE:value};is_remote=view=='remote'
            voices[view]=dict(
                start=[e for node in roles['sustained']['onset_roots'] for e in emit('sustain_start_'+view,role['sound'],node,switches,is_remote,True)],
                loop=[],grains=[],
                end={location:[e for node in end['play'] for e in emit('sustain_end_'+location+'_'+view,end['sound'],node,
                    {**switches,ENVIRONMENT:env},is_remote,True)] for location,env in ENVIRONMENTS.items()})
            from source_sustained_audio import trigger_grains
            banknodes=dependencies.view(banks[role['sound']])
            for node in roles['sustained']['loop_roots']:
                for voice,selection in layers(banknodes,node,switches,allow_continuous=True):
                    grain=trigger_grains(banknodes,voice,lambda child:emit('sustain_grain_'+view,
                        role['sound'],child,switches,is_remote))
                    if grain is None:
                        voices[view]['loop'].extend(emit('sustain_loop_'+view,role['sound'],voice,switches,is_remote,True))
                    else:voices[view]['grains'].append(grain)
        resource['sustained']=dict(schema=1,**voices,source=roles['sustained'],
            adapter='Source-owned onset/companion lifecycle; TriggerRate grains follow actual MC confirmed-round cadence; admitted continuous loop voices keep their instance; release or absent confirmations stop the voice and play the owned companion',
            source_seek_rtpc_dsp_executed=False)
        from source_sequence_audio import compile_roles as compile_sequence_roles, bind_sample_accurate
        try:
            gates=compile_sequence_roles(root,sequences,banks,nodes,sound_bindings,emit)
            if gates:resource['sequence_gates']=bind_sample_accurate(gates, definitions)
        except ValueError as error:
            resource['unresolved_sequence_gate_dispatch']=str(error)
    if roles.get('charge_roles'):
        voices=[]
        for index,role in enumerate(roles['charge_roles']):
            views={}
            for view,value in VIEWS.items():
                switches={PERSPECTIVE:value,**roles['source_switches']}
                views[view]=[e for node in role['play'] for e in emit('charge_'+str(index)+'_'+view,
                    role['sound'],node,switches,view=='remote',allow_continuous=True)]
            voices.append(dict(gates=role['gates'],loop=role['loop'],**views))
        resource['charge']=dict(graph=roles['charge_graph'],voices=voices,
            dispatch=roles['dispatch'],native_sequence_scheduler_verified=False)
    if runtime.get('segmented_reload'):
        resource['segmented_reload']=runtime['segmented_reload']
        resource['remote_reload_stages']={stage:[{k:v for k,v in m.items() if k!='stage'} for m in remote if m['stage']==stage] for stage in stages}
        resource['remote_reload']=[]
    if runtime.get('heat_vent'):
        resource['heat_vent']=runtime['heat_vent']
        resource['remote_vent_stages']={stage:[{k:v for k,v in m.items() if k!='stage'} for m in remote if m['stage']==stage] for stage in stages}
        resource['remote_reload']=[]
    dependency_report=dependencies.report()
    resource['source_audio_dependencies']=dependency_report
    write(_project_path(root/'converted/source_audio_dependencies.json'),dependency_report)
    write(out/'sounds.json',definitions);write(out/'native'/f'{slug}_audio_runtime.json',resource)
    fragment=read(out/'native'/f'{slug}_display_fragment.json');fragment['sounds']=dict(shoot=shots['local'][0])
    if dry['local']:fragment['sounds']['dry_fire']=dry['local'][0]
    write(out/'native'/f'{slug}_display_fragment.json',fragment)
    report=dict(schema=1,weapon_audio_ready=True,role_detection='source sequence topology and global Wwise switch semantics',
        source_sequence_sha256={t:sha((source/'raw'/f'{t}.bin').read_bytes()) for t in components},
        sound_event_bindings=sound_bindings,
        roles=roles,events=evidence,files=files,silent_source_branches=silent,remote_reload_markers=len(remote),original_sequence_program_recovered=False,
        remote_reload_complete=not reload_gaps,unresolved_remote_reload=reload_gaps,
        source_mixer_complete=False,game_acceptance=False,source_audio_dependencies=dependency_report)
    write(_project_path(root/'converted/source_weapon_audio_report.json'),report);print(dict(weapon_audio_ready=True,events=len(evidence),files=len(files),remote_reload_markers=len(remote)));return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    for key in ('game','charm','powershell','vgmstream','wwiser'):p.add_argument('--'+key,required=True)
    a=p.parse_args();build(a.root,a.weapon,a.game,a.charm,a.powershell,a.vgmstream,a.wwiser)
