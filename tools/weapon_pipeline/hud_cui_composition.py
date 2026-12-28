"""Expand CUI layout instances with source-defined node relocation.

Retains property groups and connection records; does not execute their
selection/override semantics or interpret numeric gameplay ports.
"""
import argparse
from pathlib import Path
from hud_cui_links import decode_layout,LAYOUT_SCHEMAS
from source_motion import read, write


def compose(loader, root):
    nodes=[];assignments=[];connections=[];instances=[];resources=[];groups=[];cache={}
    node_names=[];name_overrides=[];animation_groups=[]
    def visit(tag,base,path,ancestors,parent=None,import_row=None,import_index=None):
        if tag in ancestors:raise ValueError(f'Cyclic CUI layout import: {tag}')
        if len(instances)>=4096:raise ValueError('CUI composition exceeds instance limit')
        if tag not in cache:cache[tag]=loader(tag)
        layout=cache[tag]
        instance='/'.join(path)
        origin=dict(source_layout=tag,node_base=base,instance=instance)
        instances.append(dict(**origin,source_sha256=layout['source_sha256'],parent_instance=parent,
            import_index=import_index,node_count=None if import_row is None else import_row['node_count'],
            import_range=None if import_row is None else [base,base+import_row['secondary_count']]))
        for row in layout.get('property_groups',[]):groups.append(dict(row,**origin))
        def relocated(node):
            # 7FFF/FFFF are external/sentinel references, never local nodes.
            return node if node in (0x7fff,0xffff) else node+base
        names=layout.get('source_name_table',[])
        if names:
            # Current 195D4E0 walks the name and declaration arrays together
            # and stores the name at constructed_object+24 (195D69A..69C).
            if len(names)!=len(layout['nodes']):
                raise ValueError('CUI declaration/name count mismatch')
            for name,node in zip(names,layout['nodes']):
                node_names.append(dict(name,**origin,local_node=node['node'],node=relocated(node['node'])))
        for row in layout.get('source_name_overrides',[]):
            name_overrides.append(dict(row,**origin,local_node=row['node'],node=relocated(row['node'])))
        # Preserve the selected-state candidates and original timing words.
        # Composition does not choose active groups or invent clock units.
        for group in layout.get('animation_tracks',{}).get('groups',[]):
            animation_groups.append(dict(group,**origin,nodes=[
                dict(row,local_node=row['node'],node=relocated(row['node']))
                for row in group['nodes']]))
        for row in layout['nodes']:
            nodes.append(dict(row,**origin,local_node=row['node'],node=relocated(row['node'])))
        for row in layout['assignments']:
            item=dict(row,**origin,local_node=row['node'],node=relocated(row['node']))
            if row['value']['kind']=='node_reference':
                item['value']=dict(row['value'],local_node=row['value']['node'],node=relocated(row['value']['node']))
            assignments.append(item)
        for row in layout.get('inline_resources',[]):
            resources.append(dict(row,**origin))
        for row in layout['connections']:
            item=dict(row,**origin)
            for end in ('source','target'):
                endpoint=row[end]
                item[end]=dict(endpoint,local_node=endpoint['node'],node=relocated(endpoint['node']))
            connections.append(item)
        for i,child in enumerate(layout['imports']):
            if (child['node_base'],child['node_count'])!=(child['secondary_base'],child['secondary_count']):
                raise ValueError('Unsupported split CUI relocation ranges')
            visit(child['layout'],base+child['node_base'],path+[f"{i}:{child['layout']}"],ancestors+[tag],instance,child,i)
    visit(root,0,[root],[])
    ids=[n['node'] for n in nodes]
    instances[0]['node_count']=max(ids,default=0)
    if len(set(ids))!=len(ids):raise ValueError('Overlapping CUI declared node ranges')
    known=set(ids)
    unresolved=sorted({e[end]['node'] for e in connections for end in ('source','target')
                       if e[end]['node'] not in known and e[end]['node'] not in (0,0x7fff,0xffff)})
    graph=dict(root=root,instances=instances,nodes=nodes,assignments=assignments,connections=connections,
               inline_resources=resources,property_groups=groups,unresolved_connection_nodes=unresolved,state_semantics_verified=False)
    graph.update(node_names=node_names,node_name_overrides=name_overrides,
                 animation_groups=animation_groups)
    from hud_cui_runtime import bind_expressions
    graph['expression_bindings']=bind_expressions(graph)
    from collections import Counter
    from hud_cui_runtime import EXPRESSION_TYPE
    counts=Counter(b['node'] for b in graph['expression_bindings'])
    expression_nodes={n['node'] for n in nodes if n.get('type_hash')==EXPRESSION_TYPE}
    graph['expression_binding_summary']=dict(assignments=sum(counts.values()),
        expression_components=len(expression_nodes),bound_components=len(counts),
        unbound_nodes=sorted(expression_nodes-counts.keys()),
        multiple_binding_nodes=[dict(node=node,assignments=count) for node,count in sorted(counts.items()) if count>1],
        property_group_selection_verified=False)
    return graph


def from_index(source,root,profile='latest'):
    if profile not in LAYOUT_SCHEMAS:raise ValueError('Unknown CUI layout profile')
    index={r['hash']:r for r in read(source/'index.json')}
    def loader(tag):
        if index.get(tag,{}).get('reference')!=f'{LAYOUT_SCHEMAS[profile]:08X}':raise ValueError(f'Unknown CUI schema: {tag}')
        data=(source/'raw'/f'{tag}.bin').read_bytes()
        if len(data)!=index[tag]['size']:raise ValueError(f'CUI resource size changed: {tag}')
        return decode_layout(data,profile)
    from hud_property_registry import PROFILES,decode_registry
    registries=[]
    for tag,row in index.items():
        if row.get('reference')!=PROFILES[profile]['schema']:continue
        data=(source/'raw'/f'{tag}.bin').read_bytes()
        if len(data)!=row['size']:raise ValueError(f'HUD property registry size changed: {tag}')
        registries.append(dict(tag=tag,**decode_registry(data,profile)))
    return dict(profile=profile,property_registries=registries,
                property_registry_association_verified=False,**compose(loader,root))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('source',type=Path);p.add_argument('layout')
    p.add_argument('--profile',choices=LAYOUT_SCHEMAS,default='latest')
    p.add_argument('--output',type=Path,required=True);a=p.parse_args()
    result=from_index(a.source,a.layout,a.profile);write(a.output,result)
    print({k:len(result[k]) for k in ('instances','nodes','connections','unresolved_connection_nodes')})
