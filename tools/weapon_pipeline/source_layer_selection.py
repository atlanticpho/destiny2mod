"""Resolve a named motion layer through its owning action's dispatch row.

Only fixed, registered source inputs are specialized. Driver evaluation and
other named layers remain outside the MC sprint-delta adapter.
"""
import struct
from inspect_clips import array
from decode_action_selectors import fnv


def typed_array(data,field,stride,schema):
    offsets=array(data,field,stride)
    if offsets and struct.unpack_from('<I',data,offsets[0]-8)[0]!=schema:
        raise ValueError('Unsupported layer dispatch array schema')
    return offsets


def select_sprint_node(data,layers,selectors):
    indices=[i for i,row in enumerate(layers) if row['name_hash']==fnv('sprint')]
    if len(indices)!=1:raise ValueError('Missing or ambiguous named sprint layer')
    layer_index=indices[0];layer=layers[layer_index]
    choices=[c for a in selectors['evaluations'] if a['action_hash']==fnv('sprint_loop')
             for v in a['variants'] for c in v.get('choices') or []]
    if not choices:raise ValueError('No owned sprint action choice')
    dispatch=typed_array(data,40,2,0x80800006)
    routes=typed_array(data,56,32,0x808026A0)
    context={int(k):v for k,v in selectors['source_context'].items()}
    registry={int(k):v for k,v in selectors['token_registry'].items()}
    selected=[];evidence=[]
    for descriptor in sorted({c['bank_row'] for c in choices}):
        if not 0<=descriptor<len(dispatch):raise ValueError('Sprint action exceeds layer dispatch')
        route_index=struct.unpack_from('<H',data,dispatch[descriptor])[0]
        if route_index==65535 or route_index>=len(routes):raise ValueError('Sprint action has no layer route')
        route=routes[route_index]
        edges=[dict(offset=at,group=struct.unpack_from('<H',data,at)[0],layer=struct.unpack_from('<H',data,at+2)[0])
               for at in typed_array(data,route,4,0x808026A2)]
        active=[e for e in edges if e['layer']==layer_index]
        if len(active)!=1:raise ValueError('Sprint dispatch is missing or applies the layer more than once')
        group_index=active[0]['group']
        if group_index>=len(layer['groups']):raise ValueError('Sprint route exceeds layer groups')
        matched=[];rejected=[]
        for node in layer['groups'][group_index]['nodes']:
            conditions=[];accept=True;unresolved=[]
            for at in typed_array(data,node['offset'],8,0x8080290B):
                dimension,token=struct.unpack_from('<II',data,at);token=f'{token:08X}'
                if dimension not in context or context[dimension] not in registry.get(dimension,{}):
                    unresolved.append(dimension)
                    conditions.append(dict(offset=at,dimension=dimension,token=token,input=context.get(dimension),matches=None))
                    continue
                ancestors=registry[dimension][context[dimension]]['ancestors']
                ok=token in ancestors;accept &= ok
                conditions.append(dict(offset=at,dimension=dimension,token=token,input=context[dimension],matches=ok))
            if not accept:rejected.append(dict(node=node,conditions=conditions));continue
            if unresolved:raise ValueError('Sprint layer needs unresolved runtime condition '+str(unresolved[0]))
            weights=typed_array(data,node['offset']+16,8,0x8080290C)
            if len(weights)!=1 or struct.unpack_from('<f',data,weights[0]+4)[0]!=1.:
                raise ValueError('Sprint layer weighted clip selection is not implemented')
            matched.append((node,conditions))
        if len(matched)!=1:raise ValueError('Sprint layer fixed source conditions do not select one node')
        node,conditions=matched[0];selected.append(node)
        evidence.append(dict(bank_row=descriptor,dispatch_offset=dispatch[descriptor],route_index=route_index,
            route_offset=route,edge=active[0],node_offset=node['offset'],conditions=conditions,rejected=rejected,
            other_layer_edges=[e for e in edges if e not in active]))
    if len({n['offset'] for n in selected})!=1:
        raise ValueError('Sprint action branches select different layer nodes')
    return selected[0],dict(source_dispatch_resolved=True,fixed_conditions_resolved=True,paths=evidence,
        original_driver_evaluation_recovered=False,other_layer_composition_recovered=False)
