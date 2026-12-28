"""The actual Golden selector context belongs to each selected body route.

The same primary bank can have different normal/sprint FFB7 layers. Never infer
the context from its bank number or silently reuse standing's condition map.
This consumes the retained own-actor selector records, not installed poses.
"""

AIR_ACTIONS={'double_jump','airborne','glide_activate','glide','glide_deactivate'}


def selected_contexts(selected):
    result={}
    for group in selected['ground']:
        if group['sex']!='male':
            continue
        context={int(k):v for k,v in group['context'].items()}
        identity=dict(kind='ground',sex=group['sex'],stance=group['stance'],phase='ground',
                      category=group['category'],travel_group=group['group'])
        for row in group['standing']:
            result[row['bank_row']]=dict(row=row,context=context,selection={**identity,'entry':'standing'})
        for motion in group['motions']:
            for sample in motion['samples']:
                row=sample['normal']
                result[row['bank_row']]=dict(row=row,context=context,selection={**identity,'entry':'normal',
                    'motion_offset':motion['source_offset'],'sample_offset':sample['source_offset']})
                sprint=sample['sprint']
                if sprint['bank_row']==1492:
                    if group['stance']!='stand':
                        raise ValueError('Golden sprint changed its actual stance selection')
                    result[1492]=dict(row=sprint,context={**context,12:'DC094287'},selection={**identity,'entry':'sprint',
                        'motion_offset':motion['source_offset'],'sample_offset':sample['source_offset']})
    for request in selected['actions']:
        if (request['sex']!='male' or request['stance']!='stand'
                or request['phase']!='airborne' or request['action'] not in AIR_ACTIONS):
            continue
        if len(request['routes'])!=1:
            raise ValueError('Ambiguous Golden own airborne selection')
        row=request['routes'][0]
        result[row['bank_row']]=dict(row=row,context={int(k):v for k,v in request['context'].items()},
            selection=dict(kind='action',entry=request['action'],sex=request['sex'],stance=request['stance'],
                           phase=request['phase'],category=selected['category']))
    return result


def verify_context(route,selected,routes):
    """Re-run original conditional layers in this route's actual context."""
    row=selected['row'];bank=row['bank_row'];context=selected['context']
    if row['plan'] is None:
        raise ValueError('Golden body route has no original layer plan: '+str(bank))
    plan=routes.plan(bank,context)
    if plan['layers']!=row['plan']['layers']:
        raise ValueError('Golden own selected conditional layers changed: '+str(bank))
    if (route['primary']!=row['source_clip'] or route['layers']!=plan['layers']
            or route['duration_scale']!=plan['duration_scale']):
        raise ValueError('Golden exported body uses a different source context: '+str(bank))
    route['source_context']={str(k):v for k,v in sorted(context.items())}
    route['source_selection']=selected['selection']
    route['source_route_index']=plan['route_index']
    return dict(bank=bank,primary=route['primary'],source_context=route['source_context'],
                source_selection=route['source_selection'],route_index=plan['route_index'],
                layers=[dict(id=layer['id'],source_clip=layer['source_clip']) for layer in plan['layers']],
                original_selector_and_layer_conditions_match=True)
