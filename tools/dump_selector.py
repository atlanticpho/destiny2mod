import bpy

OUT = []
g = None
for gg in bpy.data.node_groups:
    if 'Mindbender_s Ambition' in gg.name:
        g = gg

OUT.append("== 预设组接口 ==")
try:
    for s in g.interface.items_tree:
        if getattr(s, 'item_type', '') == 'SOCKET' and s.in_out == 'INPUT':
            dv = None
            try:
                d = s.default_value
                dv = tuple(round(float(c), 4) for c in d) if hasattr(d, "__len__") else round(float(d), 4)
            except Exception:
                pass
            OUT.append(f"INPUT '{s.name}' default={dv}")
except Exception as ex:
    OUT.append(f"interface err: {ex}")

for n in g.nodes:
    if n.type == 'ATTRIBUTE':
        OUT.append(f"ATTRIBUTE '{n.name}' attribute_name='{n.attribute_name}' type={n.attribute_type}")
    if n.type == 'GROUP_INPUT':
        outs = []
        for o in n.outputs:
            try:
                dv = o.default_value
                outs.append(f"{o.name}={tuple(round(float(c),4) for c in dv) if hasattr(dv,'__len__') else round(float(dv),4)}")
            except Exception:
                outs.append(f"{o.name}=?")
        OUT.append(f"GROUP_INPUT '{n.name}' OUT{{{'; '.join(outs)}}}")
    if n.type == 'VALUE':
        try:
            OUT.append(f"VALUE '{n.name}' = {round(float(n.outputs[0].default_value), 4)}")
        except Exception:
            pass
    if n.type == 'RGB':
        try:
            OUT.append(f"RGB '{n.name}' = {tuple(round(float(c),4) for c in n.outputs[0].default_value)}")
        except Exception:
            pass

# 区域选择子链的连接
targets = {'运算.005', '运算.006', '运算.007', '运算.008', '运算.009', '运算.010', '运算.011', '运算.012',
           '运算.013', '运算.014', '运算.015', '属性', '组输入', '运算', '运算.001', '运算.002', '运算.003', '运算.004'}
OUT.append("== 区域选择子链 LINKS ==")
for l in g.links:
    if l.to_node.name in targets or l.from_node.name in targets:
        OUT.append(f"LINK {l.from_node.name}::{l.from_socket.name} -> {l.to_node.name}::{l.to_socket.name}")

with open(r"E:/destiny2mod-template-1.21.10/tools/selector_dump.txt", "w", encoding="utf-8") as f:
    f.write("\n".join(OUT))
print("SEL DONE", len(OUT))
