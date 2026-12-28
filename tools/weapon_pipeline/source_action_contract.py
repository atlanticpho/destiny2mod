"""Describe owned firing/reload actions before selecting an MC scheduler.

Presence is evaluated with this weapon's fixed source context. A similarly
named action in a different weapon branch does not satisfy the contract.
This report does not synthesize a reload exit or admit an unsupported scheduler.
"""
from decode_action_selectors import fnv


def inspect(selectors):
    actions=[]
    for row in selectors['evaluations']:
        names=row.get('names',[])
        relevant=any(n.startswith(('reload','charge')) or n in ('fire','fire_1','fire_2') for n in names)
        if not relevant:continue
        variants=row.get('variants',[])
        clips=sorted({c['clip'] for v in variants for c in v.get('choices') or []})
        actions.append(dict(action_hash=row['action_hash'],names=names,clips=clips,
            selectable=bool(clips),variants=variants))
    resolved={row['action_hash'] for row in selectors['evaluations']
        if any(v.get('choices') for v in row.get('variants',[]))}
    magazine=all(fnv(name) in resolved for name in ('reload_empty','reload_full'))
    segmented=any(a['selectable'] and any(n.startswith(('reload_enter','reload_continue','reload_exit'))
                  for n in a['names']) for a in actions)
    # A generic reload_empty/full entry fallback can coexist with the actual
    # per-round actions. Only the owned gameplay constant may prefer those
    # stages over the magazine compatibility path.
    per_round=selectors.get('source_reload_contract',{}).get('rounds_per_loop',0)>0
    heat=selectors.get('source_heat_contract')
    if heat:layout='heat_vent'
    elif per_round:layout='segmented' if segmented else 'unresolved'
    else:layout='magazine' if magazine else 'segmented' if segmented else 'unresolved'
    missing=[]
    if layout in ('segmented','heat_vent'):
        for prefix in ('reload_enter','reload_continue','reload_exit'):
            if not any(a['selectable'] and any(n.startswith(prefix) for n in a['names']) for a in actions):
                missing.append(prefix)
    elif layout=='unresolved':missing=['reload_empty','reload_full']
    return dict(schema=1,reload_layout=layout,actions=actions,missing_reload_stages=missing,
        mc_reload_supported=layout=='magazine' or layout=='segmented' and not (set(missing)-{'reload_exit'}) or layout=='heat_vent' and not missing,source_context=selectors.get('source_context',{}),
        per_round_source=selectors.get('source_reload_contract'),
        heat_source=heat,
        complete_source_scheduler_recovered=False,
        reason='Owned heat vent requires its own entry/active/exit scheduler; magazine and per-round feed are not applicable'
            if heat else None if layout=='magazine' else
            'Owned segmented stages use MC loop-completion feed and interruption; missing exit blends to owned idle'
            if segmented else 'No resolved reload actions under the weapon source context')


def extra_export_actions(selectors):
    contract=inspect(selectors)
    if contract['reload_layout'] not in ('segmented','heat_vent'):return set()
    return {a['action_hash'] for a in contract['actions'] if a['selectable']
            and any(n.startswith('reload_') for n in a['names'])}


def runtime_aliases(selectors):
    from build_native_runtime import ALIASES
    result=dict(ALIASES)
    contract=inspect(selectors)
    if contract['reload_layout']=='heat_vent':
        resolved={name for a in contract['actions'] if a['selectable'] for name in a['names']}
        result.pop('reload_empty');result.pop('reload_tactical')
        for alias,names in [('vent_enter',('reload_enter',)),('vent_loop',('reload_continue','reload_continue_empty')),('vent_exit',('reload_exit',))]:
            available=[n for n in names if n in resolved]
            if len(available)!=1:raise ValueError('Missing or ambiguous owned heat stage '+alias)
            result[alias]=available[0]
        return result
    if contract['reload_layout']!='segmented':return result
    resolved={name for a in contract['actions'] if a['selectable'] for name in a['names']}
    result.pop('reload_empty');result.pop('reload_tactical')
    for alias,names in [('reload_intro',('reload_enter',)),
                        ('reload_loop',('reload_continue','reload_continue_empty')),
                        ('reload_end',('reload_exit',))]:
        available=[name for name in names if name in resolved]
        if len(available)>1:raise ValueError('Distinct segmented reload conditions need an explicit source branch: '+alias)
        if available:result[alias]=available[0]
        elif alias!='reload_end':raise ValueError('Missing owned segmented reload stage '+alias)
    return result


def compile_heat_timing(proof,animations):
    if 'vent_enter' not in proof:return None
    result=dict(schema=1,actions={},clock='server_heat_state',ammunition_feed=False)
    for alias in ('vent_enter','vent_loop','vent_exit'):
        row=proof[alias];result['actions'][alias]=row['action']
        lengths={round(animations['native.'+c['clip'].lower()]['animation_length'],6) for c in row['candidates']}
        if len(lengths)!=1:raise ValueError('Heat stage candidates have different durations: '+alias)
        seconds=lengths.pop()
        if not .01<=seconds<=10:raise ValueError('Invalid authored heat stage duration')
        result[alias+'_seconds']=seconds
    return result


def compile_segmented_timing(proof,animations):
    if 'reload_loop' not in proof:return None
    seconds={};actions={}
    for alias in ('reload_intro','reload_loop','reload_end'):
        if alias not in proof:seconds[alias]=0.;continue
        row=proof[alias];actions[alias]=row['action']
        lengths={round(animations['native.'+c['clip'].lower()]['animation_length'],6) for c in row['candidates']}
        if len(lengths)!=1:raise ValueError('Segmented stage candidates have different lengths: '+alias)
        length=lengths.pop()
        if not .05<=length<=10:raise ValueError('Invalid segmented reload stage length')
        seconds[alias]=length
    return dict(schema=1,intro_seconds=seconds['reload_intro'],loop_seconds=seconds['reload_loop'],
        end_seconds=seconds['reload_end'],feed_seconds=seconds['reload_loop'],rounds_per_loop=1,
        actions=actions,feed_policy='MC feed at source loop completion; native feed consumer not recovered',
        exit_policy='source reload_exit' if 'reload_end' in actions else 'MC transition to owned idle; no authored exit clip')


def bind_segmented_rounds(timeline,report):
    """Bind the owned translation constant, never a weapon-class shell count."""
    import math
    row=report.get('selected_constants',{}).get('rounds_reload_at_a_time',{})
    value=row.get('value')
    if not isinstance(value,(int,float)) or not math.isfinite(value) or value!=int(value) or not 1<=value<=8:
        raise ValueError('Missing reliable native rounds_reload_at_a_time')
    group=report.get('selected_group')
    owners=[o for o in report.get('owners',[]) if any(g['hash']==group for g in o['groups'])]
    if len(owners)!=1:raise ValueError('Ambiguous segmented reload translation owner')
    result=dict(timeline,rounds_per_loop=int(value))
    result['rounds_source']=dict(inventory_hash=report['inventory_hash'],component=owners[0]['tag'],
        sha256=owners[0]['sha256'],group=group,offset=row['offset'])
    return result


def qualify_source_reload(selectors,report):
    """Classify heat before per-round reload or generic magazine fallbacks."""
    from source_reload_outputs import per_round
    selectors={key:value for key,value in selectors.items()
               if key not in ('source_reload_contract','source_heat_contract')}
    heat=report.get('heat_owners',[])
    if heat:
        if len(heat)!=1:raise ValueError('Ambiguous owned heat component')
        owner=heat[0]
        if (owner.get('heat_schema'),owner.get('reloader_schema'))!=('80802BB8','8080AE86'):
            raise ValueError('Unrecognized heat action owner')
        return dict(selectors,source_heat_contract=dict(inventory_hash=report['inventory_hash'],owner=owner,
            selection='owned heat/reloader pair supersedes generic magazine entries',
            full_scheduler_bound=False,ammunition_feed=False))
    if not per_round(report):return dict(selectors)
    binding=bind_segmented_rounds({},report)
    return dict(selectors,source_reload_contract=dict(rounds_per_loop=binding['rounds_per_loop'],
        rounds_source=binding['rounds_source'],
        selection='owned rounds_reload_at_a_time supersedes generic magazine entry fallback'))
