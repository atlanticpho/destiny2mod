"""A descriptor's exact entry/companion pair defines a sustained shot lifecycle."""
from source_weapon_audio import action_graph,PERSPECTIVE,ENVIRONMENT
from bind_mountaintop_audio import field
from decode_action_selectors import fnv


def trigger_grains(nodes, root, emit):
    """Keep a TriggerRate random container as independently scheduled grains.

    Looping one of its media files is not the source container: media length
    and trigger interval are independent. MC accepted rounds supply the
    cadence here; native RTPC/DSP remain explicit unresolved mixer inputs.
    Other continuous families retain their separately admitted loop path.
    """
    node = nodes[root]
    if node.get('name') != 'CAkRanSeqCntr' or not field(node, 'bIsContinuous'):
        return None
    if field(node, 'eTransitionMode') != 5:
        return None
    if (field(node, 'eMode') != 0 or field(node, 'eRandomMode') != 0 or
            field(node, 'sLoopCount') != 0 or field(node, 'sLoopModMin') or
            field(node, 'sLoopModMax')):
        raise ValueError('Unsupported source TriggerRate random lifecycle')
    playlist = node.findall('.//object[@name="AkPlaylistItem"]')
    if not playlist:
        raise ValueError('TriggerRate source playlist absent')
    use_weights = field(node, '_bIsUsingWeight') != 0
    choices = []
    for child in playlist:
        ident = field(child, 'ulPlayID')
        if nodes[ident].get('name') != 'CAkSound':
            raise ValueError('Nested TriggerRate grain requires its own scheduler')
        effects = emit(ident)
        if len(effects) != 1:
            raise ValueError('TriggerRate grain must resolve one owned sound')
        weight = field(child, 'weight') if use_weights else 1
        if weight <= 0:
            raise ValueError('Nonpositive TriggerRate source weight')
        choices.append(dict(sound=effects[0], weight=weight, source_node=ident))
    avoid = field(node, 'wAvoidRepeatCount')
    if avoid >= len(choices):
        raise ValueError('TriggerRate avoid count consumes complete playlist')
    return dict(source_node=root, avoid_repeat=avoid, choices=choices,
        dispatch='one original random grain per MC accepted round; actual cadence supplies the native TriggerRate input',
        source_transition_ms=float(node.find('.//field[@name="fTransitionTime"]').get('value')),
        original_rtpc_dsp_executed=False)


def compile_roles(sequences,banks,nodes,bindings,event_names):
    shots=[];dry=[]
    for component,rows in sequences.items():
        for row in rows:
            if not row['immediate_root']:continue
            sound=row['sound'];bank=banks[sound];ns=nodes[bank];binding=bindings[sound]
            entry=int(binding['entry_event'],16)
            start=action_graph(ns,ns[entry],nodes)
            role=dict(component=component,node=row,bank=bank,sound=sound,event=binding['entry_event'],**start)
            names=event_names.get(binding['entry_event'],[])
            if entry==int(fnv('pw_empty'),16) or any(n.endswith('_empty') and 'reload' not in n.split('_') for n in names):
                dry.append(role);continue
            companion=binding.get('companion_event')
            if not companion:continue
            finish=action_graph(ns,ns[int(companion,16)],nodes)
            end=dict(component=component,node=row,bank=bank,sound=sound,event=companion,**finish)
            perspective=lambda target:target in ns and ns[target].get('name')=='CAkSwitchCntr' and field(ns[target],'ulGroupID')==PERSPECTIVE
            loops=[target for target in start['play'] if target in finish['stop'] or target in finish['breaks']]
            if not loops or not any(perspective(target) for target in loops):continue
            if any(s['target'] not in loops for s in start['seeks']):raise ValueError('Source seek target is not a stopped firing loop')
            # The entry stops only the companion's tails, so restart is tied to
            # this exact source lifecycle rather than a similarly named event.
            if set(start['stop'])-set(finish['play']):continue
            shots.append((role,dict(loop_roots=loops,onset_roots=[t for t in start['play'] if t not in loops],
                end=end,entry_event=binding['entry_event'],companion_event=companion,seek_actions=start['seeks'])))
    if len(shots)!=1 or len(dry)!=1:raise ValueError('No unique owned sustained entry/companion pair')
    role,sustained=shots[0]
    return dict(shot=dict(role,mc_per_shot_grain=True),dry_fire=dry[0],environment=None,environment_layers=[],
        sustained=sustained,no_separate_environment=None)
