"""Owned action outputs, identified by independent latest named declarations.

Anonymous tables are resolved through their final program destination, never
through a weapon category, table order, or a duration that looks plausible.
"""
from functools import lru_cache
from pathlib import Path
import math
from source_motion import read, sha, component_body
from source_named_fields import decode_class
from source_gameplay import decode_tables
from source_recoil_program import identity
from source_translation_expressions import lower, conditions, evaluate

FIELDS={'aim':'ads_duration_column','draw':'ready_duration_column','put_away':'put_away_duration_column'}

@lru_cache(maxsize=1)
def destinations():
    folder=Path(__file__).parent/'evidence/native_action_timing'
    registry=read(folder/'registry.json'); found={key:set() for key in FIELDS}; definitions=set()
    for proof in registry['declarations']:
        raw=(folder/(proof['component']+'.bin')).read_bytes()
        declaration=(folder/(proof['definition']+'.bin')).read_bytes()
        if sha(raw)!=proof['component_sha256'] or sha(declaration)!=proof['definition_sha256']:
            raise ValueError('Action timing declaration evidence changed')
        body,schema=component_body(raw)
        if f'{schema:08X}'!=proof['definition']:raise ValueError('Action timing declaration owner mismatch')
        groups=decode_tables(raw,body,decode_class(declaration));definitions.add(proof['definition'])
        local={key:set() for key in FIELDS}
        for group in groups:
            for row in group['program']['records']:
                args=row['inputs']
                if row['kind']!='scalar' or row['operation_raw']!=4 or len(args)!=3 or len(row['outputs'])!=1:continue
                reference=args[0].get('column_reference',{})
                if any(a.get('handle')!=0 or a.get('literal_bits')!='00000000' for a in args[1:]):continue
                for action,name in FIELDS.items():
                    if reference.get('column_name')==name:
                        key=identity(row['outputs'][0])
                        if key[2:]!=(-1,'811C9DC5',0):raise ValueError('Unknown action output interface')
                        local[action].add(key)
        if any(len(keys)!=1 for keys in local.values()):raise ValueError('Ambiguous named action output')
        for action,keys in local.items():found[action].update(keys)
    if len(definitions)<2 or any(len(keys)!=1 for keys in found.values()):
        raise ValueError('Missing independent action output declarations')
    return {key:next(iter(values)) for key,values in found.items()}

def as_curve(expression):
    if expression is None or conditions(expression):return None
    if expression['op']=='curve':return {key:value for key,value in expression.items() if key!='op'}
    if expression['op']=='constant':
        return dict(stat='943549884',minimum=0.,maximum=100.,values=[expression['value']]*2,fixed_input=0.)
    if expression['op']=='multiply':
        args=expression['args'];constants=[a for a in args if a['op']=='constant']
        if len(args)==2 and len(constants)==1:
            curve=as_curve(next(a for a in args if a['op']!='constant'))
            if curve is not None:
                return dict(curve,values=[v*constants[0]['value'] for v in curve['values']])
    return None

def compile_timing(report):
    group=report.get('selected_group')
    candidates=[(owner,g) for owner in report.get('owners',[]) for g in owner['groups'] if g['hash']==group]
    if len(candidates)!=1:return None
    owner,group=candidates[0];state,writers=lower(owner,group);actions={};curves={}
    for action,key in destinations().items():
        expression=state.get(key);curve=as_curve(expression)
        if curve is None:continue
        value=evaluate(expression,{str(k):v for k,v in report['investment_values'].items()})
        if not math.isfinite(value) or not .01<=value<=10 or any(not math.isfinite(v) or v<=0 for v in curve['values']):
            raise ValueError('Invalid owned action duration')
        curves[action]=curve
        actions[action]=dict(seconds=value,destination=list(key),writer_offset=writers[key]['offset'],expression=expression)
    return dict(schema=1,source=dict(component=owner['tag'],sha256=owner['sha256'],group=group['hash']),
        actions=actions,curves=curves,selection='final ordered original output; independent latest named declarations',
        unrelated_fire_mode_blockers_ignored=True)

def apply(report,data,item):
    result=compile_timing(report)
    if not result:return result
    from source_perk_stats import compile_stats
    # Never retain an earlier named-table guess after this program's final
    # writer has invalidated that output.
    extras={key:value for key,value in data.get('source_perk_stats',{}).get('curves',{}).items() if key not in FIELDS}
    extras.update(result['curves'])
    data['source_perk_stats']=compile_stats(item,report,extras)
    # compile_stats also discovers named columns. A named table is not the
    # final output when a later unknown/conditional writer has replaced it.
    for action in FIELDS:
        if action not in result['curves']:
            data['source_perk_stats']['curves'].pop(action,None)
    for action,field in [('aim','aim_time'),('draw','draw_time'),('put_away','put_away_time')]:
        if action in result['actions']:data[field]=round(result['actions'][action]['seconds'],6)
    data['source_action_timing']={key:value for key,value in result.items() if key!='curves'}
    return result
