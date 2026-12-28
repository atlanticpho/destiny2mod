"""Lower verified ordered copy/product, quotient and burst interval operations.

SK2999 E86390/E867E0 dispatch these operators. E85B50 reads the scalar
operation's second byte as a conditional-write flag. Keep that condition as an
unbound native input; never discard it or assume it is mouse/keyboard mode.
Latest records are decoded by source_translation_program, not read at old
binary offsets. Unknown writes poison the destination and all later uses.
"""
import math
from pathlib import Path
from source_motion import read
from source_recoil_program import identity
from source_recoil_math import f32
from source_translation_inputs import input_bindings

NATIVE_CONDITION='native_owner_entity_flag_38c'


def lower(owner,group,*,current_accuracy_multi=False,initial_state=None):
    if owner.get('table_schema')!='80802BDF':raise ValueError('Unknown translation expression schema')
    # A caller may supply authenticated native property defaults as the state
    # preceding the ordered program. Later unsupported writes still poison
    # that destination; a conditional write retains the actual prior value.
    state=dict(initial_state or {});writers={};tables={t['index']:t for t in group['tables']}
    inputs=input_bindings(owner['table_schema'])
    empty=(0,0,0,'811C9DC5',0)
    def operand(a):
        if a.get('handle')==0 and not a.get('literal_is_sentinel') and identity(a)==empty:
            value=a['literal']
            if not math.isfinite(value):raise ValueError('Nonfinite translation literal')
            return dict(op='constant',value=value)
        if a.get('column_reference') and a.get('literal_is_sentinel') and identity(a)==empty:
            ref=a['column_reference'];table=tables[ref['table_index']]
            values=[row[ref['column_index']] for row in table['rows']]
            if (table['interpolation']!='linear' or len(values)<2 or table['maximum']<=table['minimum']
                    or not all(math.isfinite(v) for v in values)):return None
            # A constant column is independent of its investment input. This
            # also permits stripped charge-input tables without guessing their
            # API stat mapping; variable columns remain unresolved.
            if all(v==values[0] for v in values):return dict(op='constant',value=values[0])
            entry=inputs.get(table['input_stat_index'])
            if not entry:return None
            curve=dict(op='curve',stat=str(entry['stat_hash']),minimum=table['minimum'],maximum=table['maximum'],values=values)
            fixed={v['value'] for scope in (owner,group) for v in scope.get('input_overrides',[])
                   if v['input_stat_index']==table['input_stat_index']}
            if len(fixed)>1:raise ValueError('Conflicting translation inputs')
            if fixed:
                selected=next(iter(fixed))
                if not math.isfinite(selected):raise ValueError('Nonfinite translation input')
                curve['fixed_input']=selected
            return curve
        if a.get('handle')==0 and a.get('literal_is_sentinel'):return state.get(identity(a))
        return None
    for row in sorted(group['program']['records'],key=lambda r:r['order']):
        value=None;args=row['inputs'];operation=row['operation_raw']
        if row['kind']=='scalar' and len(args)==3 and len(row['outputs'])==1:
            a,b,c=map(operand,args);zero=dict(op='constant',value=0.)
            if operation==4 and b==c==zero:value=a
            elif operation in (2,258) and c==zero and a is not None and b is not None:
                value=dict(op='multiply',args=[a,b])
                if operation==258:
                    previous=state.get(identity(row['outputs'][0]))
                    value=(dict(op='conditional',condition=NATIVE_CONDITION,if_true=value,if_false=previous)
                           if previous is not None else None)
            elif current_accuracy_multi and operation==3 and c==zero and a is not None and b is not None:
                # FD9980 scalar division has no zero guard. Keep it distinct
                # from multi operation 8's authored zero-safe division.
                value=dict(op='divide',args=[a,b])
        elif row['kind']=='multi' and operation==8 and len(args)==2:
            a,b=map(operand,args)
            if a is not None and b is not None:value=dict(op='divide_zero_safe',args=[a,b])
        elif row['kind']=='multi' and operation==0 and len(args)==3:
            resolved=list(map(operand,args))
            if all(a is not None for a in resolved):value=dict(op='burst_interval',args=resolved)
        elif row['kind']=='multi' and operation==1 and len(args)==1:
            a=operand(args[0])
            # E82DE9, executed by audit_native_translation_math: this is a
            # bounded complement, not a reciprocal of the recovery duration.
            if a is not None:value=dict(op='bounded_complement',args=[a])
        elif current_accuracy_multi and row['kind']=='multi' and operation in (3,4):
            # Current 245048 FD79F0's exact jump-table branches: FD7D0D
            # multiplies A*B then divides C; FD7DCF clamps A/B to 0..1.
            # Both return zero for a zero denominator. This explicit current
            # option does not reinterpret retired/other operation tables.
            resolved=list(map(operand,args));arity=3 if operation==3 else 2
            if len(resolved)==arity and all(a is not None for a in resolved):
                value=dict(op='multiply_divide_zero_safe' if operation==3 else 'saturating_divide_zero_safe',args=resolved)
        for output in row['outputs']:
            key=identity(output);state[key]=value;writers[key]=row
    return state,writers


def children(expr):
    if expr['op']=='conditional':return [expr['if_true'],expr['if_false']]
    return expr.get('args',[])


def leaves(expr):
    nodes=children(expr)
    return sum((leaves(n) for n in nodes),[]) if nodes else [expr]


def conditions(expr):
    result={expr['condition']} if expr['op']=='conditional' else set()
    for child in children(expr):result.update(conditions(child))
    return sorted(result)


def evaluate(expr,stats=None,runtime_inputs=None):
    stats={} if stats is None else stats;runtime_inputs={} if runtime_inputs is None else runtime_inputs
    op=expr['op']
    if op=='constant':return expr['value']
    if op=='curve':
        x=expr['fixed_input'] if 'fixed_input' in expr else stats[expr['stat']]
        if not math.isfinite(x):raise ValueError('Nonfinite translation curve input')
        values=expr['values'];at=max(0.,min(len(values)-1,(x-expr['minimum'])/(expr['maximum']-expr['minimum'])*(len(values)-1)))
        i=int(at);return values[i]+(values[min(i+1,len(values)-1)]-values[i])*(at-i)
    if op=='conditional':
        value=runtime_inputs[expr['condition']] # missing is NOT false
        if type(value) is not bool:raise ValueError('Native condition requires explicit boolean input')
        return evaluate(expr['if_true'] if value else expr['if_false'],stats,runtime_inputs)
    values=[evaluate(v,stats,runtime_inputs) for v in expr['args']]
    if op=='bounded_complement':result=min(f32(.95),max(f32(.05),f32(1.-f32(values[0]))))
    elif op=='burst_interval':
        a,b,c=values
        result=(1/b-((1/a)*c if c>1 and a>0 else 0.)) if b!=0 else 0.
    elif op=='multiply':result=values[0]*values[1]
    elif op=='divide':result=f32(values[0]/values[1])
    elif op=='divide_zero_safe':result=values[0]/values[1] if values[1]!=0 else 0.
    elif op=='multiply_divide_zero_safe':
        result=f32(f32(values[0]*values[1])/values[2]) if values[2]!=0 else 0.
    elif op=='saturating_divide_zero_safe':
        result=min(1.,max(0.,f32(values[0]/values[1]))) if values[1]!=0 else 0.
    else:raise ValueError('Unsupported lowered translation operation')
    if not math.isfinite(result):raise ValueError('Translation expression overflow')
    return result
