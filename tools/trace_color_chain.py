import bpy

OUT = []
seen = set()

def describe(n):
    line = f"[{n.type}] '{n.name}'"
    try:
        if n.type == 'MATH':
            line += f" op={n.operation}"
            for i in n.inputs:
                if not i.is_linked and hasattr(i, "default_value"):
                    line += f" {i.name}={round(float(i.default_value), 4)}"
        elif n.type == 'VECT_MATH':
            line += f" op={n.operation}"
            for i in n.inputs:
                if not i.is_linked and hasattr(i, "default_value"):
                    dv = i.default_value
                    if hasattr(dv, "__len__"):
                        line += f" {i.name}={tuple(round(float(c),4) for c in dv)}"
                    else:
                        line += f" {i.name}={round(float(dv),4)}"
        elif n.type == 'MIX_RGB':
            line += f" blend={n.blend_type}"
            if not n.inputs[0].is_linked:
                line += f" Fac={round(n.inputs[0].default_value, 4)}"
        elif n.type == 'MIX':
            line += f" data={n.data_type} blend={n.blend_type}"
        elif n.type == 'VALTORGB':
            line += " ramp=" + str([(round(e.position, 4), tuple(round(c, 4) for c in e.color)) for e in n.color_ramp.elements])
        elif n.type == 'MAP_RANGE':
            line += f" from=({round(n.from_min,4)},{round(n.from_max,4)}) to=({round(n.to_min,4)},{round(n.to_max,4)})"
        elif n.type == 'TEX_IMAGE':
            line += f" img={n.image.name if n.image else None} uv={'linked' if n.inputs['Vector'].is_linked else 'default'}"
            if n.image:
                line += f" size={list(n.image.size)}"
        elif n.type == 'GROUP':
            line += f" group='{n.node_tree.name}'"
        elif n.type == 'CURVE_RGB':
            pts = []
            for cv in n.mapping.curves:
                pts.append([(round(p.location[0], 3), round(p.location[1], 3)) for p in cv.points])
            line += f" curves={pts}"
    except Exception as ex:
        line += f" <err {ex}>"
    return line

def find_input(node, sock):
    for s in node.inputs:
        if s.name == sock.name:
            return s
    return None

def group_out_socket(tree, group_node, inner_sock):
    for n in tree.nodes:
        if n.type == 'GROUP_OUTPUT' and n.is_active_output:
            return find_input(n, inner_sock)
    return None

def trace(sock, tree, depth, ctx):
    """ctx = list of (tree, group_node_instance) for GROUP_INPUT 回溯"""
    if depth > 80 or sock is None:
        return
    while sock.is_linked and sock.links[0].from_node.type == 'REROUTE':
        sock = sock.links[0].from_node.inputs[0]
    if not sock.is_linked:
        try:
            dv = sock.default_value
            if hasattr(dv, "__len__"):
                OUT.append("  " * depth + f"CONST {sock.name} = {tuple(round(float(c),4) for c in dv)}")
            else:
                OUT.append("  " * depth + f"CONST {sock.name} = {round(float(dv),4)}")
        except Exception:
            OUT.append("  " * depth + f"CONST {sock.name} = ?")
        return
    node = sock.links[0].from_node
    from_sock = sock.links[0].from_socket
    pad = "  " * depth
    if node.type == 'GROUP_INPUT' and len(ctx) > 0:
        parent_tree, parent_gnode = ctx[-1]
        outer_sock = find_input(parent_gnode, from_sock)
        OUT.append(pad + f"GROUP-INPUT '{from_sock.name}' -> 回溯到材质树")
        trace(outer_sock, parent_tree, depth + 1, ctx[:-1])
        return
    key = (id(tree), node.name, sock.name)
    if node.type == 'GROUP':
        OUT.append(pad + f"GROUP-ENTER '{node.node_tree.name}' via '{from_sock.name}'")
        if key in seen:
            OUT.append(pad + "  (已追踪)")
            return
        seen.add(key)
        inner = group_out_socket(tree, node, from_sock)
        if inner is not None:
            trace(inner, node.node_tree, depth + 1, ctx + [(tree, node)])
        OUT.append(pad + f"GROUP-EXIT '{node.node_tree.name}'")
        return
    OUT.append(pad + describe(node) + f"  --> '{from_sock.name}'")
    if key in seen:
        OUT.append(pad + "  (已追踪)")
        return
    seen.add(key)
    if node.type == 'TEX_IMAGE':
        if node.inputs['Vector'].is_linked:
            trace(node.inputs['Vector'], tree, depth + 1, ctx)
        return
    for inp in node.inputs:
        if inp.is_linked:
            trace(inp, tree, depth + 1, ctx)

for m in bpy.data.materials:
    if not (m.use_nodes and m.node_tree):
        continue
    gnode = None
    for n in m.node_tree.nodes:
        if n.type == 'GROUP' and n.node_tree and 'D2 PlayerGear' in n.node_tree.name:
            gnode = n
    if gnode is None:
        continue
    OUT.append(f"########## MATERIAL {m.name} ##########")
    go = None
    for n in gnode.node_tree.nodes:
        if n.type == 'GROUP_OUTPUT' and n.is_active_output:
            for s in n.inputs:
                if s.name == 'Bake_Color+AO':
                    go = s
    if go is not None:
        trace(go, gnode.node_tree, 0, [(m.node_tree, gnode)])

with open(r"E:/destiny2mod-template-1.21.10/tools/color_chain_trace.txt", "w", encoding="utf-8") as f:
    f.write("\n".join(OUT))
print("TRACE DONE lines=", len(OUT))
