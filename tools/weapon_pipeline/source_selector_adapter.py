"""MC action binding when every authored selector result is identical.

The original selector and missing input remain evidence. This adapter does not
infer an original runtime token or replace divergent/missing source actions.
"""
import copy
import math
from build_native_runtime import ALIASES
from decode_action_selectors import fnv


def adapt_actions(actions,context,registry,expand):
    needed={fnv(a) for a in (*ALIASES.values(),'sprint_loop')}
    result=[];proof=[]
    for original in actions:
        row=copy.deepcopy(original);result.append(row)
        if row['type']!=2 or row.get('action_hash') not in needed:continue
        variants=expand(original,context,registry)
        if not variants or any(v.get('choices') is not None for v in variants):continue
        groups=row['choices']
        if not groups or any(not group for group in groups):continue
        # Keep order and weights as authored. Bank-row aliases may differ but
        # must resolve to exactly the same clip sequence and probability data.
        signatures=[[(c['clip'],c['weight']) for c in group] for group in groups]
        if any(not math.isfinite(w) or w<0 for group in signatures for _,w in group):continue
        if sum(w for _,w in signatures[0])<=0 or any(s!=signatures[0] for s in signatures):continue
        proof.append(dict(action_hash=row['action_hash'],names=row.get('names',[]),
            policy='MC requested action uses identical authored weighted outcomes; native gates are not executed',
            original_selector=copy.deepcopy(original),unresolved_variants=variants,
            native_input_assignment_recovered=False))
        row.update(type=1,choices=[groups[0]],conditions=[],links=[])
    return result,proof
