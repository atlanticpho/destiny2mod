"""Resolve source CUI component resource bindings and evaluate connected expressions.

This executes only the pure expression subgraph. External endpoint values must
be supplied explicitly; gameplay names, variant selection and CUI drawing are
not synthesized. Typed edge converters and source loading order are supported;
ambiguous bindings, unknown converters and cycles fail closed.
"""
from hud_cui_expressions import evaluate
from copy import deepcopy

EXPRESSION_TYPE = '00000000EC981439'
RESOURCE_PORT = 0x20b
OUTPUT_PORT = 0x202
FIRST_INPUT_PORT = 0x203


def endpoint_key(endpoint):
    return (endpoint['node'], tuple(endpoint.get('path', [])), endpoint['port'])


def endpoint(node, port, path=()):
    return dict(node=node, path=list(path), port=port)


def unique_index(rows, key, label):
    result = {}
    for row in rows:
        ident = key(row)
        if ident in result: raise ValueError(f'Duplicate CUI {label}: {ident}')
        result[ident] = row
    return result


def bind_expressions(graph):
    nodes = unique_index(graph['nodes'], lambda n:n['node'], 'node')
    resources = unique_index(graph['inline_resources'], lambda r:(r['instance'], r['index']), 'resource')
    for resource in resources.values(): resource['component_binding_verified'] = False
    bindings = []
    for assignment in graph['assignments']:
        value = assignment['value']; node = nodes.get(assignment['node'], {})
        if (node.get('type_hash') != EXPRESSION_TYPE or assignment['port'] != RESOURCE_PORT
                or value['kind'] != 'inline_resource'):
            continue
        resource = resources[(assignment['instance'], value['index'])]
        row = dict(node=assignment['node'], path=assignment.get('path', []),
                   instance=assignment['instance'], source_layout=assignment['source_layout'],
                   assignment_offset=assignment.get('offset'), group_offset=assignment.get('group_offset'),
                   local_node=assignment.get('local_node',assignment['node']-assignment.get('node_base',0)),
                   resource_index=resource['index'], resource_offset=resource['offset'],
                   payload_offset=resource['payload_offset'], status=resource['status'],
                   source_component_binding_verified=True, latest_native_binding_verified=False,
                   output=endpoint(assignment['node'], OUTPUT_PORT), inputs=[], consumers=[])
        if resource['kind'] != 3: row.update(status='unsupported_resource_kind')
        for index in resource.get('inputs', []):
            target = endpoint(assignment['node'], FIRST_INPUT_PORT + index)
            links = [c for c in graph['connections'] if endpoint_key(c['target']) == endpoint_key(target)]
            row['inputs'].append(dict(index=index, endpoint=target, connections=links,
                assignments=[a for a in graph['assignments'] if endpoint_key(a) == endpoint_key(target)]))
        row['consumers'] = [c for c in graph['connections'] if endpoint_key(c['source']) == endpoint_key(row['output'])]
        bindings.append(row)
        # Source assignments establish ownership even if an instruction is unsupported.
        resource['component_binding_verified'] = True
    return bindings


class ExpressionGraph:
    def __init__(self, graph):
        # Exported bindings are a report, not authoritative execution state.
        # Rebuild from assignments and snapshot them so stale caches or later
        # caller mutations cannot silently change the selected program.
        self.graph = deepcopy(graph)
        self.bindings = bind_expressions(self.graph)
        self.resources = {(r['instance'], r['index']):r for r in self.graph['inline_resources']}
        self.nodes = {n['node']:n for n in self.graph['nodes']}
        self.groups = {i['instance']:set() for i in self.graph.get('instances',[])}
        for row in self.graph.get('property_groups',[]):
            self.groups.setdefault(row['instance'],set()).add(row['offset'])
        for row in self.graph['assignments']:
            if row.get('group_offset') is not None:
                self.groups.setdefault(row['instance'],set()).add(row['group_offset'])
        for row in self.resources.values():
            if graph.get('profile') and row.get('profile') and graph['profile'] != row['profile']:
                raise ValueError('CUI graph and expression resource profiles differ')

    def evaluate(self, target, external, active_groups=None, group_contexts=None, load_context=None):
        """Evaluate with explicit property groups, never infer their activation.

        external uses (node, tuple(path), port) keys. active_groups maps each
        participating layout instance to its selected group offsets. An empty
        list explicitly disables its groups; omission means unknown selection.
        Alternatively group_contexts supplies three source keys per instance,
        selecting groups in the verified SK2999 iterator order. load_context
        supplies shared keys and a node_range, loading imports in source order
        before their parents and resolving property and connection overrides.
        These three selection modes are mutually exclusive. Runtime meanings
        of the keys and latest native scheduler remain unverified.
        """
        from hud_cui_groups import select_groups
        if sum(v is not None for v in (active_groups,group_contexts,load_context))>1:
            raise ValueError('Choose CUI context keys or explicit groups, not both')
        from hud_cui_hierarchy import load_plan,assignment_in_scope
        plan=load_plan(self.graph,load_context['keys'],load_context['node_range']) if load_context is not None else None
        ordered=plan['selected_groups'] if plan is not None else select_groups(self.graph,group_contexts) if group_contexts is not None else {}
        live={r['instance']:r for r in plan['visited']} if plan is not None else {}
        from hud_cui_connections import install_connections
        installed=install_connections(self.graph,plan) if plan is not None else None
        connections=installed['connections'] if installed is not None else self.graph['connections']
        priority={(r['instance'],r['group_offset']):i for i,r in enumerate(plan['applied'])} if plan is not None else {}
        selected = {instance:set(offsets) for instance,offsets in
                    (ordered if group_contexts is not None or plan is not None else (active_groups or {})).items()}
        for instance,offsets in selected.items():
            if instance not in self.groups or not offsets.issubset(self.groups[instance]):
                raise ValueError(f'Unknown CUI property-group selection: {instance}')
        def active(rows):
            result=[]
            for row in rows:
                if plan is not None:
                    instance=live.get(row['instance'])
                    if instance is None or not assignment_in_scope(row,instance,self.graph['root']):continue
                group=row.get('group_offset')
                if group is not None:
                    if row['instance'] not in selected:
                        raise ValueError(f'CUI property-group selection required: {row["instance"]}')
                    if group not in selected[row['instance']]:continue
                result.append(row)
            if plan is not None and len(result)>1:
                if any(r.get('group_offset') is None for r in result):raise ValueError('CUI assignment group missing')
                last=max(priority[(r['instance'],r['group_offset'])] for r in result)
                return [r for r in result if priority[(r['instance'],r['group_offset'])]==last]
            # Native application is general-to-specific within this instance.
            # Without load_context, imported-layout ordering stays unresolved.
            # Same-group duplicates remain ambiguous in either mode.
            if len(result)>1 and len({r.get('instance') for r in result})==1:
                instance=result[0].get('instance')
                if instance in ordered and all(r.get('group_offset') is not None for r in result):
                    order={offset:index for index,offset in enumerate(ordered[instance])}
                    last=max(order[r['group_offset']] for r in result)
                    result=[r for r in result if order[r['group_offset']]==last]
            return result
        visiting = set(); cache = {}
        def resolve(point):
            key = endpoint_key(point)
            if key in cache: return cache[key]
            if key in visiting: raise ValueError(f'Cyclic CUI expression dependency: {key}')
            visiting.add(key)
            try:
                node = self.nodes.get(point['node'], {})
                links = [c for c in connections if endpoint_key(c['target']) == key]
                assignments = active([a for a in self.graph['assignments'] if endpoint_key(a) == key])
                if node.get('type_hash') == EXPRESSION_TYPE and point['port'] == OUTPUT_PORT and not point.get('path'):
                    if links or assignments:
                        raise ValueError(f'Unsupported CUI expression output override: {key}')
                    bindings = active([b for b in self.bindings if b['node'] == point['node']])
                    if len(bindings) != 1 or bindings[0]['path']:
                        raise ValueError(f'Ambiguous or contextual CUI expression binding: {key}')
                    binding = bindings[0]
                    if binding['status'] != 'decoded': raise ValueError(f'Unsupported CUI expression at {key}')
                    resource = self.resources[(binding['instance'], binding['resource_index'])]
                    inputs = {i: resolve(endpoint(point['node'], FIRST_INPUT_PORT+i)) for i in resource['inputs']}
                    value = evaluate(resource['expression'], inputs)
                else:
                    # Simultaneous constant/connection precedence is not decoded.
                    if len(links) > 1 or len(assignments) > 1 or links and assignments:
                        raise ValueError(f'Ambiguous CUI input sources: {key}')
                    if links:
                        if links[0].get('flags', 0): raise ValueError(f'Unsupported CUI connection flags: {key}')
                        value = resolve(links[0]['source'])
                        if links[0].get('converter') is not None:
                            from hud_cui_converters import apply_converter
                            value=apply_converter(links[0]['converter'],value)
                    elif assignments:
                        if assignments[0]['value']['kind'] != 'float': raise ValueError(f'Unsupported CUI input value: {key}')
                        value = assignments[0]['value']['value']
                    elif key in external: value = external[key]
                    else: raise KeyError(f'Missing CUI external endpoint {key}')
                cache[key] = value
                return value
            finally: visiting.remove(key)
        return resolve(target)


if __name__ == '__main__':
    import argparse
    from pathlib import Path
    from source_motion import read,write
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('graph',type=Path);p.add_argument('request',type=Path)
    p.add_argument('--output',type=Path,required=True);a=p.parse_args()
    graph=read(a.graph);request=read(a.request);external={}
    for row in request['external']:
        key=endpoint_key(row)
        if key in external:raise ValueError(f'Duplicate external endpoint {key}')
        external[key]=row['value']
    engine=ExpressionGraph(graph)
    results=[dict(target=point,value=engine.evaluate(point,external,request.get('active_groups'),request.get('group_contexts'),request.get('load_context'))) for point in request['targets']]
    write(a.output,dict(results=results,active_groups=request.get('active_groups'),
                       group_contexts=request.get('group_contexts'),
                       load_context=request.get('load_context'),
                       group_selection_source='source_hierarchy_sk2999_algorithm' if request.get('load_context') is not None else 'source_keys_sk2999_algorithm' if request.get('group_contexts') is not None else 'caller',
                       latest_native_scheduler_verified=False,gameplay_input_semantics_verified=False))
    print(results)
