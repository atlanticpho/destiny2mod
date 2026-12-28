"""Source connection installation from SK2999 013C1540 / 013B5CB0.

This builds the static incoming-edge graph. It does not simulate notifications,
property setters or native UI component lifetimes. Converter records are kept
on the winning edge and evaluated separately by hud_cui_runtime.
"""
from collections import defaultdict


def endpoint_key(point):
    return point['node'], tuple(point.get('path', [])), point['port']


def install_connections(graph, plan):
    live = {r['instance']: r for r in plan['visited']}
    known = {n['node'] for n in graph['nodes']} | {0}
    children = defaultdict(list)
    rows = defaultdict(list)
    for ident, instance in live.items():
        if instance['parent_instance'] is not None:
            children[instance['parent_instance']].append(ident)
    for ids in children.values():
        ids.sort(key=lambda ident: live[ident]['import_index'])
    for row in graph['connections']:
        if row['instance'] in live:
            rows[row['instance']].append(row)
    overrides = []
    excluded = []

    def normalized(row, instance):
        result = dict(row)
        for side in ('source', 'target'):
            point = dict(row[side])
            local = point.get('raw_node', point.get('local_node', point['node']-instance['node_base']))
            node = instance['node_base'] + local
            if side == 'source' and local == 0:
                # Native context +48 is the ambient source, not import base+0.
                node = 0
                point['ambient_source'] = True
            elif not 0 <= local <= instance['node_count'] or not 0 <= node < 32767:
                return None
            if node not in known:
                # Native fallback lookup may instantiate missing components;
                # retain this explicitly rather than inventing a source value.
                return None
            point['node'] = node
            result[side] = point
        return result

    def visit(ident):
        installed = []
        for child in children[ident]:
            installed.extend(visit(child))
        # 013C1540 snapshots descendants before applying the current layout.
        # Newly appended local edges are NOT candidates for replacement here.
        inherited = defaultdict(list)
        for index, row in enumerate(installed):
            inherited[endpoint_key(row['target'])].append(index)
        for row in rows[ident]:
            item = normalized(row, live[ident])
            if item is None:
                excluded.append(dict(instance=ident, offset=row.get('offset'),
                                     reason='endpoint_outside_static_node_scope'))
                continue
            matches = inherited.get(endpoint_key(item['target']), [])
            if len(matches) > 1:
                raise ValueError('Ambiguous inherited CUI connection target')
            if matches:
                index = matches[0]
                overrides.append(dict(previous=installed[index], replacement=item))
                installed[index] = item
            else:
                installed.append(item)
        return installed

    return dict(connections=visit(graph['root']), overrides=overrides, excluded=excluded,
                native_algorithm_profile='sk2999', latest_native_scheduler_verified=False,
                notifications_verified=False)
