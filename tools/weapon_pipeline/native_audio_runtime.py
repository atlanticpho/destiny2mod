"""Resolve verified weapon audio roles without hard-coded sound/bank/node tags.

Each family declares event identities and perspective/environment switches.
Only banks reached by that weapon's original sound table may satisfy a role.
Layer containers remain simultaneous voices; MC mixing is explicitly separate
from the preserved (but not executed) Wwise RTPC/DSP graph.
"""
from bind_mountaintop_audio import field, media_branch


def resolve_role(role, rows, banks, nodes, bank_sha):
    event=int(role['event'],16)
    matches={r['sound'] for r in rows if event in nodes[banks[r['sound']]]
             and nodes[banks[r['sound']]][event].get('name')=='CAkEvent'}
    if len(matches)!=1:raise ValueError('Missing or ambiguous referenced audio role '+role['event'])
    sound=matches.pop();bank=banks[sound]
    if bank_sha(bank)!=role['bank_sha256']:raise ValueError('Audio role bank changed: '+role['event'])
    event_node=nodes[bank][event];plays=[];stops=[]
    for action in event_node.findall('.//field[@name="ulActionID"]'):
        action_id=int(action.get('value'));node=nodes[bank][action_id];kind=node.get('name')
        if kind not in ('CAkActionPlay','CAkActionStop'):raise ValueError('Unsupported audio action '+kind)
        (plays if kind=='CAkActionPlay' else stops).append(field(node,'idExt'))
    if not plays or any(stop not in plays for stop in stops):raise ValueError('Unresolved audio stop target')
    return sound,plays,stops


def layers(nodes, root, switches, stack=(), allow_continuous=False, allow_silence=False):
    if root in stack:raise ValueError('Wwise layer cycle')
    try:node=nodes[root]
    except KeyError as error:
        raise ValueError(f'Wwise node {root} absent from owned bank; external bank dependency unresolved') from error
    kind=node.get('name')
    if kind in ('CAkSound','CAkRanSeqCntr'):
        return [(root,media_branch(nodes,root,switches,allow_continuous=allow_continuous))]
    if kind=='CAkSwitchCntr':
        group=field(node,'ulGroupID')
        if group not in switches:raise ValueError('Unmapped switch group '+str(group))
        matches=[n for n in node.findall('.//object[@name="CAkSwitchPackage"]') if field(n,'ulSwitchID')==switches[group]]
        if len(matches)!=1:raise ValueError('Missing or ambiguous switch branch')
        children=[int(f.get('value')) for f in matches[0].findall('.//field[@name="NodeID"]')]
        if hasattr(nodes,'selected_switch_children'):
            children=nodes.selected_switch_children(root,children,switches,(*stack,root))
    elif kind=='CAkLayerCntr':
        children=[int(f.get('value')) for f in node.findall('.//object[@name="Children"]/field[@name="ulChildID"]')]
    else:raise ValueError('Unsupported layered audio node '+kind)
    if not children:
        if kind=='CAkSwitchCntr' and allow_silence:return []
        raise ValueError('Empty layered audio branch')
    return [leaf for child in children for leaf in layers(nodes,child,switches,(*stack,root),allow_continuous,allow_silence)]


def compile_projectile(slug, profile, rows, banks, nodes, bank_sha, add_event):
    """Verified source events, dispatched by MC projectile lifetime/impact.

    The post-impact continuous ambience has no decoded stop timing. Preserve it
    as excluded evidence; never turn it into an arbitrary one-shot explosion.
    """
    result=dict(ready=False,flight_sound='',impact_sounds=[],source_roles=[],excluded=[],
                dispatch='MC projectile lifetime and detonation; original VFX dispatch/RTPC not executed')
    if not profile:return result
    for role_name, roles in [('flight',[profile['flight']]),('impact',profile['impact'])]:
        for index, role in enumerate(roles):
            sound,roots,stops=resolve_role(role,rows,banks,nodes,bank_sha)
            banknodes=nodes[banks[sound]];effects=[]
            for root in roots:
                node=banknodes[root]
                if role_name=='impact' and node.get('name')=='CAkRanSeqCntr' and field(node,'bIsContinuous'):
                    result['excluded'].append(dict(sound=sound,event=role['event'],root=root,
                        reason='Continuous post-impact ambience needs original stop timing'))
                    continue
                for leaf,selection in layers(banknodes,root,{},allow_continuous=role_name=='flight'):
                    effects.append(add_event(f'projectile_{role_name}_{index}_{leaf}',sound,leaf,selection,True))
            if not effects:raise ValueError('Projectile role has no supported audible layer: '+role['event'])
            if role_name=='flight':
                if len(effects)!=1:raise ValueError('Layered flight requires multiple positional loop voices')
                result['flight_sound']=effects[0]
            else:result['impact_sounds'].extend(effects)
            result['source_roles'].append(dict(role=role_name,sound=sound,bank=banks[sound],
                bank_sha256=role['bank_sha256'],event=role['event'],play_roots=roots,stop_before_play=stops))
    result['ready']=bool(result['flight_sound'] and result['impact_sounds'])
    return result


def compile_runtime(slug, family, rows, banks, nodes, bank_sha, add_event, markers, aliases, animations):
    profile=family.get('audio_runtime')
    if not profile:raise ValueError('No verified weapon audio role adapter')
    perspective=profile['perspective'];environment=profile['environment']
    shoot,roots,stops=resolve_role(profile['shoot'],rows,banks,nodes,bank_sha)
    shot_nodes=nodes[banks[shoot]]
    def root_for(group):
        found=[r for r in roots if shot_nodes[r].get('name')=='CAkSwitchCntr' and field(shot_nodes[r],'ulGroupID')==group]
        if len(found)!=1:raise ValueError('Ambiguous shot/environment root')
        return found[0]
    body=root_for(perspective['group']);tail=root_for(environment['group'])
    if len(roots)!=2:raise ValueError('Extra shot layer requires an adapter')
    def emit(name,sound,root,switches,remote):
        return [add_event(name+'_'+str(i),sound,leaf,selection,remote)
                for i,(leaf,selection) in enumerate(layers(nodes[banks[sound]],root,switches))]
    shots={};tails={name:{} for name in environment['values']}
    for view,value in perspective['values'].items():
        switches={perspective['group']:value}
        shots[view]=emit('shot_'+view,shoot,body,switches,view=='remote')
        for location,env_value in environment['values'].items():
            tails[location][view]=emit('tail_'+location+'_'+view,shoot,tail,
                {**switches,environment['group']:env_value},view=='remote')
    dry,dry_roots,dry_stops=resolve_role(profile['dry_fire'],rows,banks,nodes,bank_sha)
    if len(dry_roots)!=1:raise ValueError('Layered dry fire needs explicit adapter')
    dryfire={view:emit('dry_'+view,dry,dry_roots[0],{perspective['group']:value},view=='remote')
             for view,value in perspective['values'].items()}
    reload_clip=aliases['reload_tactical'];reload_markers=[];remote_switch={perspective['group']:perspective['values']['remote']}
    by_hash={}
    for row in rows:
        if not row.get('event'):continue
        tag=row['sound'];banknodes=nodes[banks[tag]]
        # Named animation banks are strictly single Play events in this adapter.
        from bind_native_audio import event_root
        branch=event_root(banknodes)
        by_hash[row['event']]=emit('reload_remote_'+tag.lower(),tag,branch,remote_switch,True)
    for marker in markers[reload_clip]:
        for effect in by_hash.get(marker.get('event_hash'),[]):
            reload_markers.append(dict(time=marker['time'],effect=effect))
    try:
        projectile=compile_projectile(slug,profile.get('projectile'),rows,banks,nodes,bank_sha,add_event)
    except (ValueError,KeyError,StopIteration) as exc:
        projectile=dict(ready=False,flight_sound='',impact_sounds=[],error=str(exc))
    return dict(schema=1,gun_id='destiny2_gunpack:'+slug,local_shot=shots['local'],remote_shot=shots['remote'],
        dry_fire=dryfire,environment=tails,remote_reload=sorted(reload_markers,key=lambda m:m['time']),
        reload_length=animations['native.'+reload_clip.lower()]['animation_length'],
        source_roles=dict(shoot=dict(sound=shoot,bank=banks[shoot],event=profile['shoot']['event'],play_roots=roots,stop_before_play=stops),
                          dry_fire=dict(sound=dry,bank=banks[dry],event=profile['dry_fire']['event'],play_roots=dry_roots)),
        source_mixer_complete=False,weapon_audio_ready=True,projectile_audio_ready=projectile['ready'],projectile=projectile,
        environment_rule='Minecraft collider enclosure rays select original inside/outside branches',
        mixing='Simultaneous source layers, MC levels/attenuation; source RTPC/DSP not executed')
