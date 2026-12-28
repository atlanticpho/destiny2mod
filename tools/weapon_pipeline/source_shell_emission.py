"""Bind source shell MRT emission only when every runtime leaf has a provider.

The material VM owns the colour and curve. MC adapts the original external
rounds-loaded channel and Frame clock; unbound scene/global inputs stay gaps.
"""
from reticle_material import decode, prune_vector_lanes, vector
from source_object_channels import load


def inputs(expression):
    if expression['op'] == 'input':
        return [expression]
    return sum((inputs(n) for n in expression.get('args', [])), []) + (
        inputs(expression['arg']) if 'arg' in expression else [])


def compile_emission(root, stage, recipe):
    if recipe.get('family') == 'dye_emissive':
        return None, 'Dye-tint emission gain requires its separate source branch'
    decoded = decode(dict(stage, tfx_bytecode=stage.get('bytecode', [])))
    if decoded['status'] != 'decoded':
        return None, decoded.get('reason', 'Undecoded source TFX')
    slot = str(recipe.get('emission_index', recipe.get('cb_index')))
    def source_value(index):
        output = decoded['outputs'].get(str(index))
        return output['expression'] if output else dict(op='constant',value=vector(stage['cbuffer'][int(index)]))
    if slot not in decoded['outputs'] and 'multiplier_cb_index' not in recipe:
        return None, 'No source TFX output for MRT emission'
    expression = source_value(slot)
    if 'multiplier_cb_index' in recipe:
        expression=dict(op='multiply',args=[expression,dict(op='swizzle',components=[0]*4,
            arg=source_value(recipe['multiplier_cb_index']))])
    expression = prune_vector_lanes(expression)
    leaves = inputs(expression)
    graphs = load(root)
    providers = []
    for leaf in leaves:
        if leaf.get('kind') == 'float' and leaf.get('extern') == 1 and leaf.get('index') in (0, 1):
            continue
        if leaf.get('kind') == 'object_channel' and leaf.get('key') == '79FD498A':
            evidence=dict(channel='79FD498A',source='parent.fp_iron_sight; verified source channel identity',
                          adapter='MC rendered ItemStack interpolated ADS fraction')
            if evidence not in providers:providers.append(evidence)
            continue
        if leaf.get('kind') == 'object_channel' and leaf.get('key') == '32CC5402':
            owners = [g for g in graphs if leaf['key'] in g['channels'] and
                      g['channels'][leaf['key']]['status'] == 'engine_leaf' and
                      any(e['hash'] == leaf['key'] for e in g['namespace_tables']['external'])]
            if len(owners) != 1:
                return None, 'Missing or ambiguous original external rounds-loaded provider'
            g = owners[0]
            evidence = dict(component=g['component'], sha256=g['sha256'],
                            channel=leaf['key'], source='external engine_leaf',
                            adapter='MC rendered ItemStack magazine plus chamber')
            if evidence not in providers:
                providers.append(evidence)
            continue
        return None, 'Unbound source emission leaf: ' + str(leaf)
    return dict(expression=expression, source_cb_slot=int(slot),
                source_multiplier_cb_slot=recipe.get('multiplier_cb_index'),
                source_tfx_sha256=decoded['bytecode_sha256'], providers=providers,
                adapter=dict(frame='MC world seconds, same Frame 1:0/1:1 adapter as native material TFX',
                             rounds_loaded='rendered stack magazine plus chamber; snapshot before buffered draw',
                             no_owner='retain exported frozen source material')) , None
