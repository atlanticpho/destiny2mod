"""Compile owned charge sound gates for the MC charge fraction provider.

The original object graph supplies derived channels and smoothing. The host
supplies charge fraction and the disabled alternate Vex mode; discharge stops
the charge voices and plays the independently bound original firing event.
This does not claim to execute the original sequence scheduler or Wwise DSP.
"""
import struct
from source_object_channels import load
from decode_action_selectors import fnv
from source_weapon_audio import ENVIRONMENT,action_graph

CHARGE='7AA347DD'
FIRING='59E4FF8D'
VEX='29298F83'
DAMAGE_TYPE=0x49fce899
ELEMENTS={1:0x43f737d2,2:0x339c159b,3:0x28be9486,4:0xc8e54a7b,6:0x4bf1fda8,7:0xd1ef1ef5}


def compile_roles(root,sequences,banks,nodes,bindings,item,event_names):
    graphs=load(root);charge=[];shots=[];dry=[];selected={};graph_owner=None
    def collect(key):
        nonlocal graph_owner
        owners=[g for g in graphs if key in g['channels']]
        if len(owners)!=1:raise ValueError('Charge gate has no unique object channel')
        g=owners[0]
        if graph_owner and graph_owner['component']!=g['component']:raise ValueError('Multiple charge channel owners')
        graph_owner=g
        if key in selected:return
        c=g['channels'][key];selected[key]=c
        if c['status']=='engine_leaf':
            if key not in (CHARGE,FIRING,VEX):raise ValueError('Unbound charge gate provider '+key)
        elif c['status']=='decoded':
            for k in c['inputs']:collect(k)
        else:raise ValueError('Unsupported charge gate expression')
    for component,rows in sequences.items():
        data=(root/'source/raw'/f'{component}.bin').read_bytes()
        for row in rows:
            name=row['name'];binding=bindings[row['sound']];bank=banks[row['sound']];ns=nodes[bank]
            event_id=int(binding['entry_event'],16);event=ns[event_id]
            names=event_names.get(binding['entry_event'],[])
            if row['immediate_root'] and any(n.endswith('_empty') and 'reload' not in n.split('_') for n in names):
                g=action_graph(ns,event)
                if g['stop'] or g['breaks'] or g['properties']:raise ValueError('Unsupported charged dry-fire action')
                dry.append(dict(component=component,node=row,sound=row['sound'],bank=bank,event=binding['entry_event'],play=g['play'],stop=[]))
            is_charge=name in (fnv('charge_loop'),fnv('charge_flare'))
            # A named firing group owns this sound. The event identity still
            # comes from the sound descriptor rather than a bank/name search.
            is_fire=any(p['name']==fnv('firing') for p in row['parent_chain'])
            if not is_charge and not is_fire:continue
            parameters=[];plays=[];stops=[]
            for ref in event.findall('.//field[@name="ulActionID"]'):
                action=ns[int(ref.get('value'))];kind=action.get('name')
                from bind_mountaintop_audio import field
                target=field(action,'idExt')
                if kind=='CAkActionPlay':plays.append(target)
                elif kind=='CAkActionStop':stops.append(target)
                elif kind=='CAkActionSetGameParameter':
                    import xml.etree.ElementTree as ET
                    parameters.append(dict(target=target,source_xml=ET.tostring(action,encoding='unicode')))
                else:raise ValueError('Unsupported charged event action '+kind)
            if not plays:raise ValueError('Charge event contains no voices')
            role=dict(component=component,node=row,sound=row['sound'],bank=bank,event=binding['entry_event'],
                play=plays,stop=stops,source_parameters=parameters,sound_event_binding=binding)
            if is_charge:
                gates=[]
                for parent in row['parent_chain']:
                    if parent['schema']=='808091E3':continue
                    if parent['schema']!='808091D9':raise ValueError('Unsupported charge flow node')
                    at=parent['offset'];low,high,index,key=struct.unpack_from('<ffII',data,at+64)
                    if any(data[at+48:at+64]):raise ValueError('Charge gate has an additional expression')
                    key=f'{key:08X}';collect(key)
                    gates.append(dict(key=key,minimum=low,maximum=high,offset=at,input_index=index))
                role.update(gates=gates,loop=name==fnv('charge_loop'))
                charge.append(role)
            else:shots.append(role)
    if len(shots)!=1 or len(dry)!=1 or {r['node']['name'] for r in charge}!={fnv('charge_loop'),fnv('charge_flare')} or len(charge)!=2:
        raise ValueError('No unique owned charge-loop/flare/firing topology')
    shot=shots[0];ns=nodes[shot['bank']]
    from bind_mountaintop_audio import field
    env=[p for p in shot['play'] if ns[p].get('name')=='CAkSwitchCntr' and field(ns[p],'ulGroupID')==ENVIRONMENT]
    if not env:raise ValueError('Charged firing environment branch not bound')
    environment=dict(shot,play=env,embedded_in_shot=True)
    shot=dict(shot,play=[p for p in shot['play'] if p not in env])
    return dict(shot=shot,dry_fire=dry[0],environment=environment,environment_layers=[environment],charge_roles=charge,
        charge_graph=dict(component=graph_owner['component'],sha256=graph_owner['sha256'],
                          channels=sorted(selected.values(),key=lambda c:c['index'])),
        source_switches={DAMAGE_TYPE:ELEMENTS[item['element']]},
        no_separate_environment=None,
        dispatch='MC charge fraction drives original range gates; discharge stops charge voices and plays the owned firing event; alternate Vex mode unavailable',
        native_sequence_scheduler_verified=False)
