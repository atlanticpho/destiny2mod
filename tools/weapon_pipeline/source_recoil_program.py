"""Resolve angular input columns through ordered native destination writes.

Only the scalar copy/product assignment subset is lowered. Unknown operations,
ambiguous owners, unproven inputs and later overwrites fail closed. This is not
the continuous native recoil spring/recovery executor.
"""
from pathlib import Path
import math
from source_motion import read
from source_translation_inputs import input_bindings


def identity(value):
    return tuple(value[k] for k in ('component','index','selector','name_hash','flags'))


def resolve(owner,group):
    registry=read(Path(__file__).with_name('native_recoil_destinations.json'))
    inputs=input_bindings(owner.get('table_schema'))
    if owner.get('table_schema')!=registry['table_schema']:
        raise ValueError('Unsupported recoil destination layout')
    tables={t['index']:t for t in group['tables']};state={};writes={}
    def operand(a):
        if a.get('column_reference') and a.get('literal_is_sentinel'):
            if identity(a)!=(0,0,0,'811C9DC5',0):return None
            ref=a['column_reference'];return [(ref['table_index'],ref['column_index'])]
        if a.get('handle')==0 and a.get('literal_is_sentinel'):
            return state.get(identity(a))
        return None
    def zero(a):
        return a.get('handle')==0 and a.get('literal_bits')=='00000000' and identity(a)==(0,0,0,'811C9DC5',0)
    for rec in sorted(group['program']['records'],key=lambda r:r['order']):
        args=rec['inputs'];expr=None
        if rec['kind']=='scalar' and len(args)==3 and len(rec['outputs'])==1:
            if rec['operation_raw']==4 and zero(args[1]) and zero(args[2]):expr=operand(args[0])
            elif rec['operation_raw']==2 and zero(args[2]):
                a,b=operand(args[0]),operand(args[1])
                if a is not None and b is not None:expr=a+b
        for dest in rec['outputs']:
            key=identity(dest);state[key]=expr;writes[key]=rec
    curves={};bindings={};shared=None
    def curve(ref):
        ti,ci=ref;t=tables[ti]
        entry=inputs.get(t['input_stat_index'])
        if not entry:raise ValueError('Unproven recoil investment input')
        values=[r[ci] for r in t['rows']]
        if t['interpolation']!='linear' or len(values)<2 or t['maximum']<=t['minimum'] or not all(math.isfinite(v) for v in values):
            raise ValueError('Unsupported recoil curve')
        result=dict(stat=str(entry['stat_hash']),minimum=t['minimum'],maximum=t['maximum'],values=values)
        overrides=[v['value'] for scope in (owner,group) for v in scope.get('input_overrides',[]) if v['input_stat_index']==t['input_stat_index']]
        if len(set(overrides))>1:raise ValueError('Conflicting recoil input overrides')
        if any(not math.isfinite(v) for v in overrides):raise ValueError('Nonfinite recoil input override')
        if overrides:result['fixed_input']=overrides[0]
        return result
    for name,binding in registry['destinations'].items():
        if len({e['definition'] for e in binding['evidence']})<2:raise ValueError('Unproven recoil output')
        dest=identity(binding['destination']);expr=state.get(dest)
        if expr is None:raise ValueError('Unsupported or missing final recoil writer: '+name)
        directions=[ref for ref in expr if tables[ref[0]]['input_stat_index']==18]
        scales=[ref for ref in expr if tables[ref[0]]['input_stat_index']!=18]
        if len(directions)!=1 or not scales:raise ValueError('Ambiguous recoil product')
        if shared is not None and shared!=scales:raise ValueError('Recoil destinations disagree on scale expression')
        shared=scales
        ref=directions[0];declared=tables[ref[0]]['columns'][ref[1]]
        if declared is not None and declared!=name:raise ValueError('Recoil named declaration disagrees with destination')
        key='recoil_'+name.removeprefix('recoil_dir_').removesuffix('_column')
        # Public runtime names are axis_endpoint. Both adapters share these
        # bindings; the angular-motion adapter also consumes the radial lanes.
        parts=key.split('_');key='recoil_'+('_'.join(parts[2:]))+'_'+parts[1]
        curves[key]=curve(ref)
        bindings[key]=dict(destination=binding['destination'],record_offset=writes[dest]['offset'],
            order=writes[dest]['order'],direction_column=list(ref),scale_columns=[list(x) for x in scales])
    stability=[r for r in shared if tables[r[0]]['input_stat_index']==5]
    if len(stability)!=1:raise ValueError('Missing unique stability factor')
    curves['recoil']=curve(stability[0]);extras=[]
    for ref in shared:
        if ref==stability[0]:continue
        key='recoil_factor_'+str(len(extras));curves[key]=curve(ref);extras.append(key)
    return dict(curves=curves,extra_scale_curves=extras,assignments=bindings,
                source_component=owner['tag'],source_sha256=owner['sha256'],group=group['hash'],
                native_full_program_executed=False)
