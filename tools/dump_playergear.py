import bpy

OUT = []

def dv_str(inp):
    try:
        if not inp.is_linked and hasattr(inp, "default_value"):
            dv = inp.default_value
            if hasattr(dv, "__len__"):
                return "=".join([inp.name, str(tuple(round(float(c), 4) for c in dv))])
            return "=".join([inp.name, str(round(float(dv), 4))])
    except Exception:
        pass
    return None

def dump_tree(tree, prefix=""):
    OUT.append(f"{prefix}TREE: {tree.name}")
    for n in tree.nodes:
        line = f"{prefix}NODE [{n.type}] '{n.name}'"
        try:
            if n.type == 'MATH':
                line += f" op={n.operation} clamp={n.use_clamp}"
            elif n.type == 'MIX_RGB':
                line += f" blend={n.blend_type}"
            elif n.type == 'MIX':
                line += f" data={n.data_type} blend={n.blend_type}"
            elif n.type == 'VALTORGB':
                stops = [(round(e.position, 4), tuple(round(c, 4) for c in e.color)) for e in n.color_ramp.elements]
                line += f" ramp={stops}"
            elif n.type == 'MAP_RANGE':
                line += (f" from=({round(n.from_min,4)},{round(n.from_max,4)})"
                         f" to=({round(n.to_min,4)},{round(n.to_max,4)}) clamp={n.use_clamp}")
            elif n.type == 'TEX_IMAGE':
                line += f" img={n.image.name if n.image else None}"
                if n.image:
                    line += f" size={list(n.image.size)}"
            elif n.type == 'GROUP':
                line += f" group='{n.node_tree.name}'"
            elif n.type in ('CURVE_RGB', 'CURVE_FLOAT'):
                pts = []
                try:
                    for cv in n.mapping.curves:
                        pts.append([(round(p.location[0], 4), round(p.location[1], 4)) for p in cv.points])
                except Exception:
                    pass
                line += f" curves={pts}"
        except Exception as ex:
            line += f" <dump err: {ex}>"
        vals = [v for v in (dv_str(i) for i in n.inputs) if v]
        line += "  in{" + "; ".join(vals) + "}"
        OUT.append(line)
        if n.type == 'GROUP':
            dump_tree(n.node_tree, prefix + "    ")
    for l in tree.links:
        OUT.append(f"{prefix}LINK {l.from_node.name}::{l.from_socket.name} -> {l.to_node.name}::{l.to_socket.name}")

for g in bpy.data.node_groups:
    if 'D2 PlayerGear' in g.name:
        OUT.append(f"===== NODE GROUP: {g.name} =====")
        try:
            socks = [s for s in g.interface.items_tree if getattr(s, 'item_type', '') == 'SOCKET']
            OUT.append("SOCKETS: " + "; ".join(f"[{i}]{s.name}({s.in_out})" for i, s in enumerate(socks)))
        except Exception as ex:
            OUT.append(f"SOCKETS dump err: {ex}")
        dump_tree(g)

for m in bpy.data.materials:
    if m.use_nodes and m.node_tree:
        for n in m.node_tree.nodes:
            if n.type == 'GROUP' and n.node_tree and 'D2 PlayerGear' in n.node_tree.name:
                OUT.append(f"===== MATERIAL '{m.name}' instance of {n.node_tree.name} =====")
                for i, inp in enumerate(n.inputs):
                    lk = " <LINKED>" if inp.is_linked else ""
                    try:
                        if hasattr(inp, "default_value"):
                            dv = inp.default_value
                            v = tuple(round(float(c), 4) for c in dv) if hasattr(dv, "__len__") else round(float(dv), 4)
                        else:
                            v = "?"
                    except Exception:
                        v = "?"
                    OUT.append(f"  in[{i}] {inp.name} = {v}{lk}")
                for l in m.node_tree.links:
                    if l.to_node == n:
                        OUT.append(f"  LINK {l.from_node.name}::{l.from_socket.name} -> group.{l.to_socket.name}")

with open(r"E:/destiny2mod-template-1.21.10/tools/playergear_dump.txt", "w", encoding="utf-8") as f:
    f.write("\n".join(OUT))
print("DUMP DONE lines=", len(OUT))
