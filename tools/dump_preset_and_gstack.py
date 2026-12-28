import bpy

OUT = []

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
        elif n.type == 'VALTORGB':
            line += " ramp=" + str([(round(e.position, 4), tuple(round(c, 4) for c in e.color)) for e in n.color_ramp.elements])
        elif n.type == 'TEX_IMAGE':
            line += f" img={n.image.name if n.image else None}"
            if n.image:
                line += f" size={list(n.image.size)}"
        elif n.type == 'GROUP':
            line += f" group='{n.node_tree.name}'"
    except Exception as ex:
        line += f" <err {ex}>"
    vals = []
    for i in n.inputs:
        try:
            if not i.is_linked and hasattr(i, "default_value"):
                dv = i.default_value
                if hasattr(dv, "__len__"):
                    vals.append(f"{i.name}={tuple(round(float(c),4) for c in dv)}")
                else:
                    vals.append(f"{i.name}={round(float(dv),4)}")
        except Exception:
            pass
    line += "  in{" + "; ".join(vals) + "}"
    return line

def dump_tree(tree, prefix=""):
    for n in tree.nodes:
        OUT.append(prefix + describe(n))
        if n.type == 'GROUP':
            dump_tree(n.node_tree, prefix + "    ")
    for l in tree.links:
        OUT.append(f"{prefix}LINK {l.from_node.name}::{l.from_socket.name} -> {l.to_node.name}::{l.to_socket.name}")

for g in bpy.data.node_groups:
    if 'Mindbender_s Ambition' in g.name:
        OUT.append(f"===== PRESET GROUP: {g.name} =====")
        dump_tree(g)

# 导出三张装备 gstack 贴图（RGBA，包含 Alpha 通道）
import os
outdir = r"E:/destiny2mod-workspace/validation/runs/default/shader_test/mindbender_coneypink"
os.makedirs(outdir, exist_ok=True)
for img in bpy.data.images:
    if 'gstack' in img.name.lower():
        try:
            img.filepath_raw = os.path.join(outdir, img.name.replace('.png', '') + '.png')
            img.file_format = 'PNG'
            img.save()
            OUT.append(f"EXPORTED {img.name} size={list(img.size)} ch={img.channels} -> {img.filepath_raw}")
        except Exception as ex:
            OUT.append(f"EXPORT FAIL {img.name}: {ex}")

with open(r"E:/destiny2mod-template-1.21.10/tools/preset_dump.txt", "w", encoding="utf-8") as f:
    f.write("\n".join(OUT))
print("PRESET DUMP DONE lines=", len(OUT))
