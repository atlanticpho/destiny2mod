"""Full-tree group application plan from SK2999 013C1540 traversal.

The caller supplies context keys and node-range inputs. This is layout property
loading, not frame/event scheduling or discovery of gameplay input meanings.
"""
from hud_cui_groups import select_groups


def load_plan(graph,context,node_range):
    if len(node_range)!=2 or any(type(v) is not int for v in node_range):
        raise ValueError('CUI load range requires two integer bounds')
    low,high=node_range
    if not 0<=low<=high<=32767:raise ValueError('CUI load range exceeds signed node limits')
    instances={};children={}
    for row in graph['instances']:
        if not all(k in row for k in ('parent_instance','import_index','node_count','import_range')):
            raise ValueError('CUI hierarchy metadata missing; re-export the layout')
        ident=row['instance']
        if ident in instances:raise ValueError('Duplicate CUI instance')
        instances[ident]=row;children[ident]=[]
        if not 0<=row['node_base']<=32767 or not 0<=row['node_count']<=32767-row['node_base']:
            raise ValueError('CUI instance exceeds signed node limits')
    roots=[]
    for ident,row in instances.items():
        parent=row['parent_instance']
        if parent is None:roots.append(ident)
        else:
            if parent not in children:raise ValueError('Unknown CUI parent instance')
            if row['import_range']!=[row['node_base'],row['node_base']+row['node_count']]:
                raise ValueError('Unsupported split CUI hierarchy ranges')
            if type(row['import_index']) is not int or row['import_index']<0:
                raise ValueError('Invalid CUI import index')
            children[parent].append(ident)
    if roots!=[graph['root']]:raise ValueError('CUI hierarchy must have one declared root')
    for parent,ids in children.items():
        indices=[instances[i]['import_index'] for i in ids]
        if len(set(indices))!=len(indices):raise ValueError('Duplicate CUI sibling import index')
        ids.sort(key=lambda i:instances[i]['import_index'])
    # Validate even the branches excluded by the requested range.
    checked=set()
    def validate(ident,ancestors):
        if ident in ancestors:raise ValueError('Cyclic CUI hierarchy')
        checked.add(ident)
        for child in children[ident]:validate(child,ancestors|{ident})
    validate(graph['root'],set())
    if len(checked)!=len(instances):raise ValueError('Disconnected or cyclic CUI hierarchy')
    visited=[]
    def visit(ident):
        for child in children[ident]:
            start,end=instances[child]['import_range']
            # 013C164D jl / 013C1659 jge: inclusive end versus low.
            if end>=low and start<high:visit(child)
        visited.append(instances[ident])
    visit(graph['root'])
    selected=select_groups(graph,{r['instance']:context for r in visited})
    applied=[dict(instance=r['instance'],layout=r['source_layout'],node_base=r['node_base'],
                  node_count=r['node_count'],group_offset=offset)
             for r in visited for offset in selected[r['instance']]]
    return dict(visited=visited,applied=applied,selected_groups=selected,node_range=list(node_range),
                native_algorithm_profile='sk2999',latest_native_scheduler_verified=False,
                context_input_semantics_verified=False)


def assignment_in_scope(row,instance,root):
    """Static subset of 013B5540 owner guards before property dispatch.

    UI-vector length and component existence are native runtime checks; this
    portable graph has no instantiated native UI vector.
    """
    local=row.get('local_node',row['node']-instance['node_base'])
    if local in (0x7fff,0xffff) or not 0<=local<=instance['node_count']:return False
    if local==0 and instance['instance']!=root:return False
    return row['node']==instance['node_base']+local and row['node']<32767
