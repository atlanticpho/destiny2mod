import bpy

OUT = []
g = None
for gg in bpy.data.node_groups:
    if 'Mindbender_s Ambition' in gg.name:
        g = gg
if g is None:
    print("NO GROUP")
else:
    for n in g.nodes:
        outs = []
        for o in n.outputs:
            try:
                dv = o.default_value
                if hasattr(dv, "__len__"):
                    outs.append(f"{o.name}={tuple(round(float(c),4) for c in dv)}")
                else:
                    outs.append(f"{o.name}={round(float(dv),4)}")
            except Exception:
                pass
        ins = []
        for i in n.inputs:
            try:
                if not i.is_linked and hasattr(i, "default_value"):
                    dv = i.default_value
                    if hasattr(dv, "__len__"):
                        ins.append(f"{i.name}={tuple(round(float(c),4) for c in dv)}")
                    else:
                        ins.append(f"{i.name}={round(float(dv),4)}")
            except Exception:
                pass
        OUT.append(f"[{n.type}] '{n.name}'  OUT{{{'; '.join(outs)}}}  IN-unlinked{{{'; '.join(ins)}}}")
    for l in g.links:
        OUT.append(f"LINK {l.from_node.name}::{l.from_socket.name} -> {l.to_node.name}::{l.to_socket.name}")

with open(r"E:/destiny2mod-template-1.21.10/tools/preset_values.txt", "w", encoding="utf-8") as f:
    f.write("\n".join(OUT))
print("VALUES DONE", len(OUT))
