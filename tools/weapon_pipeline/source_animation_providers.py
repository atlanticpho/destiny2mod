"""Owned, dynamic barrel provider program; export does not mutate gun resources.

The initial investment evaluation below is an audit sample only. Java consumes
the expression and NativePerkStats selected sockets / live SharedPerkEffects.
Unresolved writes cannot use defaults, including a valid typed default.
"""
import argparse
import json
import math
from collections import Counter
from pathlib import Path
from source_firing_lifecycle import source_provider_program
from source_motion import read
from source_translation_expressions import children, conditions, evaluate, leaves

REQUIRED=(4,5,22,23,24,25,28,29)
# Deliberately reflects the currently compiled Java evaluator. Extend only when
# its implementation and native arithmetic verification are both available.
JAVA_OPS={'constant','curve','multiply','divide_zero_safe','burst_interval','conditional','bounded_complement'}


def operations(expr):
    return {expr['op']}.union(*(operations(c) for c in children(expr)))


def compile_program(lifecycle,stats,required=REQUIRED):
    source=stats.get('source',{})
    expected=dict(component=lifecycle['source_component'],sha256=lifecycle['source_sha256'],group=lifecycle['group'])
    if any(str(source.get(k))!=str(v) for k,v in expected.items()) or 'inventory_hash' not in source:
        raise ValueError('Provider / socket investment owner mismatch')
    if stats.get('schema')!=1 or not isinstance(stats.get('base'),dict) or not isinstance(stats.get('slots'),list):
        raise ValueError('Missing owned investment inputs')
    coverage=set(stats['base'])
    initial=dict(stats['base'])
    for slot in stats['slots']:
        if str(slot['initial']) not in slot['values']:raise ValueError('Missing initial owned plug')
        for values in slot['values'].values():coverage.update(values)
        for key,value in slot['values'][str(slot['initial'])].items():initial[key]=initial.get(key,0)+value
    rows=[]
    for original in lifecycle['providers']:
        index=original['index']
        if index not in required:continue
        expr=original.get('expression');writer='writer_offset' in original
        row=dict(index=index,writer_present=writer,default=original['default'])
        if writer:row['writer_offset']=original['writer_offset']
        if expr is not None:
            missing=sorted({e['stat'] for e in leaves(expr) if e['op']=='curve'
                            and 'fixed_input' not in e and e['stat'] not in coverage})
            if missing:
                row.update(status='blocked',reason='owned_investment_stat_not_exported',missing_stats=missing)
            else:
                row.update(status='expression',expression=expr,conditions=conditions(expr),operations=sorted(operations(expr)))
                if not row['conditions']:
                    sample=evaluate(expr,initial)
                    if not math.isfinite(sample):raise ValueError('Nonfinite initial provider sample')
                    row['initial_audit_sample']=sample
        elif writer:
            row.update(status='blocked',reason='unresolved_original_writer')
        else:
            default=original['default'];kind=default.get('literal_type');value=default.get('value')
            valid=type(value) in (int,float) and math.isfinite(value)
            valid=valid and kind in (0,1,2) and (kind==0 or value==int(value))
            valid=valid and (kind!=1 or -(2**31)<=value<2**31) and (kind!=2 or -128<=value<=127)
            row.update(status='typed_default' if valid else 'blocked')
            if not valid:row['reason']='no_writer_and_no_verified_typed_default'
        row['java_ready']=row['status']!='blocked' and not (set(row.get('operations',[]))-JAVA_OPS) and not row.get('conditions')
        rows.append(row)
    found={r['index'] for r in rows}
    if found!=set(required):raise ValueError('Provider range missing or duplicated')
    blocked=[r['index'] for r in rows if r['status']=='blocked']
    native_conditions=sorted({c for r in rows for c in r.get('conditions',[])})
    return dict(schema=1,kind='native_barrel_animation_providers',source=source,
        barrel_source=dict(component=lifecycle['barrel_component'],sha256=lifecycle['barrel_source_sha256']),
        providers=rows,required_slots=list(required),blocked_slots=blocked,required_native_conditions=native_conditions,
        source_expressions_ready=not blocked and not native_conditions,java_ready=all(r['java_ready'] for r in rows),
        dynamic_inputs='NativePerkStats current selected plugs plus SharedPerkEffects, evaluated every call',
        initial_samples_are_runtime_defaults=False,
        effective_rate=dict(source_consumer='00CB3FC0',mc_adapter='current accepted inter-shot / inter-bolt interval',
            native_final_modifier_chain_complete=False,burst_min_interval_is_not_inter_bolt_rate=True),
        runtime_installed=False)


def export(root,stats,output=None):
    root=Path(root)
    result=compile_program(source_provider_program(root),stats)
    if output is not None:
        output=Path(output);output.parent.mkdir(parents=True,exist_ok=True)
        output.write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    return result


def audit_inventory(inventory,output,progressive=None,resources=Path('src/main/resources')):
    output=Path(output);output.mkdir(parents=True,exist_ok=True)
    statuses={r['weapon']:r['status'] for r in read(Path(progressive))['weapons']} if progressive else {}
    rows=[];ops=Counter();defaults=Counter()
    for weapon in read(Path(inventory))['weapons']:
        stats=read(Path(resources)/'assets/destiny2_gunpack/data/guns'/(weapon['weapon']+'_data.json'))['source_perk_stats']
        result=export(weapon['root'],stats,output/(weapon['weapon']+'.json'))
        for provider in result['providers']:
            ops.update(provider.get('operations',[]));defaults.update([str(provider['default'].get('literal_type'))])
        rows.append(dict(weapon=weapon['weapon'],root=weapon['root'],
            source_expressions_ready=result['source_expressions_ready'],java_ready=result['java_ready'],
            blocked_slots=result['blocked_slots'],unbound_conditions=result['required_native_conditions'],
            progressive_status=statuses.get(weapon['weapon'])))
    result=dict(schema=1,weapons=rows,counts=dict(weapons=len(rows),
        source_expressions_ready=sum(r['source_expressions_ready'] for r in rows),java_ready=sum(r['java_ready'] for r in rows)),
        operations=dict(ops),default_types=dict(defaults),runtime_installed=False)
    (output/'audit.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('inventory',type=Path)
    p.add_argument('--output',type=Path,required=True);p.add_argument('--progressive',type=Path)
    a=p.parse_args();print(audit_inventory(a.inventory,a.output,a.progressive)['counts'])
