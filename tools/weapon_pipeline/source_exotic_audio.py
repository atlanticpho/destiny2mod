"""Owned predicate-selected exotic voices; explicit MC gameplay input adapters.

The actual source predicate, bound input definition, and typed graph ancestry
are retained. The unlabelled native leaf producer is not claimed recovered.
"""
import struct
from source_motion import read,sha
from source_weapon_audio import action_graph,PERSPECTIVE,ENVIRONMENT,perspective_only_tree
from bind_mountaintop_audio import field
from decode_action_selectors import fnv
from source_object_channels import load

def bound_keys(data):
    from trace_player import resource,array
    runtime=resource(data,16)[1];result=[]
    for row in array(data,runtime+0x100,48):
        definition=struct.unpack_from('<Q',data,row+8)[0]
        result.append(dict(row=row,definition=definition,key=f'{struct.unpack_from("<I",data,definition+32)[0]:08X}'))
    return result

def compile_roles(root,sequences,banks,nodes,bindings,names):
    # These are actual bound channel identities, not guessed bank names.
    adapters={'2B0592DB':('heirloom_full_charge',1.0),'0450AEC9':('luzaku_healing',.5)}
    candidates=[];dry=[];graphs=load(root)
    for component,rows in sequences.items():
        raw=(root/'source/raw'/f'{component}.bin').read_bytes();ports=bound_keys(raw)
        for row in rows:
            sound=row['sound'];bank=banks[sound];ns=nodes[bank];binding=bindings[sound]
            ident=int(binding['entry_event'],16);labels=names.get(binding['entry_event'],[])
            if row['immediate_root'] and (ident==int(fnv('pw_empty'),16) or any(n.endswith('_empty') and 'reload' not in n for n in labels)):
                dry.append(dict(component=component,node=row,bank=bank,sound=sound,event=binding['entry_event'],**action_graph(ns,ns[ident],nodes)));continue
            if row['start']!=0 or row['flags_raw']!=0:continue
            ancestors=row['parent_chain']
            if any(p['schema']!='808091E3' or p['start']!=0 or p['flags_raw']!=0 or p.get('finish_predicate') for p in ancestors):continue
            gates=[p['start_predicate'] for p in ancestors if p.get('start_predicate')]
            if len(gates)!=1:continue
            gate=gates[0]
            if gate['kind']!=0 or gate['schema']!='808091FE':continue
            port=ports[gate['source_channel_index']];key=port['key']
            if key not in adapters:continue
            owners=[g for g in graphs if key in g['channels']]
            if len(owners)!=1:raise ValueError('Exotic audio gate graph owner is ambiguous')
            owner=owners[0];channels={}
            def collect(k):
                if k in channels:return
                channel=owner['channels'][k];channels[k]=channel
                for dep in channel['inputs']:collect(dep)
            collect(key)
            graph=action_graph(ns,ns[ident],nodes)
            if not any(ns[p].get('name')=='CAkSwitchCntr' and field(ns[p],'ulGroupID')==PERSPECTIVE for p in graph['play']):continue
            environment=[p for p in graph['play'] if ns[p].get('name')=='CAkSwitchCntr' and field(ns[p],'ulGroupID')==ENVIRONMENT]
            graph['source_play_roots']=graph['play']
            graph['play']=[p for p in graph['play'] if p not in environment]
            closure=perspective_only_tree(ns,graph['play'])
            candidates.append(dict(component=component,node=row,bank=bank,sound=sound,event=binding['entry_event'],**graph,
                source_predicate=gate,source_port=port,source_graph=dict(component=owner['component'],sha256=owner['sha256'],channels=channels),
                source_sha256=sha(raw),finite_play_tree=closure,environment_roots=environment,adapter=adapters[key][0]))
    low=[r for r in candidates if r['source_predicate']['minimum']<=0<r['source_predicate']['maximum_exclusive']]
    high=[r for r in candidates if r['source_predicate']['minimum']<=1<r['source_predicate']['maximum_exclusive']]
    if len(low)!=1 or len(high)!=1 or len(dry)!=1:raise ValueError(f'Exotic gate cardinality {len(low)}/{len(high)}/{len(dry)}')
    if low[0]['component']!=high[0]['component'] or low[0]['adapter']!=high[0]['adapter']:raise ValueError('Exotic branch owners differ')
    if low[0]['environment_roots']!=high[0]['environment_roots']:raise ValueError('Alternate environment requires separate dispatch')
    environment=dict(low[0],play=low[0]['environment_roots']) if low[0]['environment_roots'] else None
    return dict(shot=low[0],alternate_shot=high[0],alternate_adapter=low[0]['adapter'],dry_fire=dry[0],
        environment=environment,environment_layers=[environment] if environment else [],no_separate_environment=None,
        dispatch='MC accepted full-charge/healing mode supplies the exact owned predicate branch; source leaf producer and native mixer remain unexecuted')
