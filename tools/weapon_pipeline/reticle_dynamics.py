"""Follow selected weapon HUD primitives to the original scalar input expressions."""
from hud_graphics import evaluate


def inspect(program, contract=None):
    if program.get('primitive_bindings',{}).get('status')!='decoded':
        return dict(status='primitive_bindings_not_decoded')
    if any(e.get('status')!='decoded' for e in program.get('expressions',[])):
        return dict(status='unsupported_expression',native_bloom_accumulator_recovered=False)
    from hud_input_contract import absent_inputs
    all_inputs={i['hash'] for e in program.get('expressions',[]) for i in e.get('inputs',[])}
    absent=absent_inputs(contract,all_inputs)
    bound={'C29096C3','C4255DF6','4EC47F43','A43A8C2E'}
    if all_inputs-bound-absent:return dict(status='unbound_inputs',inputs=sorted(all_inputs-bound-absent))
    rows=[]
    for p in program.get('primitive_bindings',{}).get('primitives',[]):
        indices={k:p[k] for k in ('opacity_expression','thickness_expression','rotation_degrees_expression')}
        for name in ('origin','start','end','half_extent'):
            if p.get(name):
                indices.update({name+'_'+str(i):n for i,n in enumerate(p[name]['expression_indices'])})
        dependencies={k:sorted(i['hash'] for i in program['expressions'][n]['inputs']) for k,n in indices.items()}
        samples=[]
        for bloom in (0.,.01,.02,.035):
            values={h:0. for h in all_inputs};values.update(C29096C3=bloom,**{'4EC47F43':1.})
            samples.append(dict(bloom=bloom,values={k:evaluate(program['expressions'][n],values,
                reference_extent=program['reference_extent']) for k,n in indices.items()}))
        rows.append(dict(offset=p['offset'],kind=p['kind'],dependencies=dependencies,samples=samples,
            bloom_changes=[k for k in indices if len({round(s['values'][k],6) for s in samples})>1]))
    return dict(status='source_expressions_evaluated',program=program['tag'],source_sha256=program['source_sha256'],
        input_names=dict(C29096C3='reticle_bloom',C4255DF6='reticle_autoaim',**{'4EC47F43':'reticle_fov'}),
        absent_widget_inputs=sorted(absent),primitives=rows,native_bloom_accumulator_recovered=False,
        note='Samples are controlled inputs, not native gameplay timing. Shapes and response expressions are source data.')
