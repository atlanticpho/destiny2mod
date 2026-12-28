"""Resolve every owned action's layer routes, including the ADS holding action.

An action's clip alone is not its layer program. Keep bank-row identity, source
order and unresolved conditions; never merge distinct rows sharing one clip.
This exports source bindings, not a recovered scheduler or final composed pose.
"""
import struct
from inspect_clips import array
from source_layer_selection import typed_array
from source_motion import sha


def resolve(data,layers,selectors,parameters):
    dispatch=typed_array(data,40,2,0x80800006)
    routes=typed_array(data,56,32,0x808026A0)
    secondary=typed_array(data,24,24,0x808028F6)
    registry={int(k):v for k,v in selectors['token_registry'].items()}
    fixed={int(k):v for k,v in selectors['source_context'].items()}
    links={n['node_offset']:n for n in parameters['layer_links']['nodes']}
    actions=[]
    for action in selectors['evaluations']:
        variants=[]
        for variant in action['variants']:
            context={**fixed,**{int(k):v for k,v in variant['runtime_conditions'].items()}}
            choices=[]
            for choice in variant.get('choices') or []:
                row=choice['bank_row']
                if not 0<=row<len(dispatch):raise ValueError('Action bank row exceeds layer dispatch')
                route_index=struct.unpack_from('<H',data,dispatch[row])[0]
                item=dict(bank_row=row,clip=choice['clip'],choice_weight=choice['weight'],
                          dispatch_offset=dispatch[row],route_index=route_index,clip_layers=[],secondary_layers=[])
                if route_index==65535:
                    item['status']='no_layer_route';choices.append(item);continue
                if route_index>=len(routes):raise ValueError('Layer route index out of bounds')
                route=routes[route_index];item['route_offset']=route
                for at in typed_array(data,route,4,0x808026A2):
                    group_index,layer_index=struct.unpack_from('<HH',data,at)
                    if layer_index>=len(layers):raise ValueError('Clip layer index out of bounds')
                    layer=layers[layer_index]
                    if group_index>=len(layer['groups']):raise ValueError('Clip layer group out of bounds')
                    nodes=[];selected=None;prior_unresolved=False
                    for node in layer['groups'][group_index]['nodes']:
                        conditions=[];reject=False;unknown=False
                        for p in typed_array(data,node['offset'],8,0x8080290B):
                            dimension,token=struct.unpack_from('<II',data,p);token=f'{token:08X}'
                            source=context.get(dimension);entry=registry.get(dimension,{}).get(source)
                            match=None if entry is None else token in entry['ancestors']
                            reject|=match is False;unknown|=match is None
                            conditions.append(dict(offset=p,dimension=dimension,token=token,input=source,matches=match))
                        verdict='rejected' if reject else 'unresolved' if unknown else 'matched'
                        if selected is None and not reject:
                            if not unknown and not prior_unresolved:selected=node['offset']
                            else:prior_unresolved=True
                        pool=[dict(offset=p,index=struct.unpack_from('<I',data,p)[0],
                                   weight=struct.unpack_from('<f',data,p+4)[0])
                              for p in typed_array(data,node['offset']+16,8,0x8080290C)]
                        nodes.append(dict(**node,conditions=conditions,condition_verdict=verdict,
                                          clip_pool_choices=pool,parameter_links=links[node['offset']]))
                    item['clip_layers'].append(dict(edge_offset=at,layer_index=layer_index,
                        name_hash=layer['name_hash'],group_index=group_index,nodes=nodes,
                        selected_node_offset=selected,selection_rule='first matching source node',
                        selection_status='resolved' if selected is not None else 'unresolved' if prior_unresolved else 'no_match'))
                # A second family has different node/driver layouts. Retain its
                # actual route instead of silently dropping it from coverage.
                for at in typed_array(data,route+16,4,0x808026A2):
                    group_index,layer_index=struct.unpack_from('<HH',data,at)
                    if layer_index>=len(secondary):raise ValueError('Secondary layer index out of bounds')
                    descriptor=secondary[layer_index];groups=array(data,descriptor,16)
                    if group_index>=len(groups):raise ValueError('Secondary layer group out of bounds')
                    item['secondary_layers'].append(dict(edge_offset=at,layer_index=layer_index,
                        descriptor_offset=descriptor,name_hash=f'{struct.unpack_from("<I",data,descriptor+16)[0]:08X}',
                        group_index=group_index,group_offset=groups[group_index],driver_status='not_decoded'))
                item['status']='routes_resolved';choices.append(item)
            variants.append(dict(runtime_conditions=variant['runtime_conditions'],choices=choices,
                                 source_action_unresolved=variant.get('choices') is None))
        actions.append(dict(action_hash=action['action_hash'],names=action['names'],variants=variants))
    return dict(schema=1,layer_table_sha256=sha(data),parameter_program=parameters['tag'],
                actions=actions,bank_row_identity_preserved=True,
                native_selection_evidence='SK2999 01047380 iterates in source order and returns first match',
                latest_native_execution_verified=False,layer_activation_recovered=False,
                full_pose_composition_recovered=False,runtime_installed=False)
