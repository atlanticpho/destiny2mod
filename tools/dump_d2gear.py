import bpy

mat = bpy.data.materials.get('D2GearShader')
if mat is None:
    print("[DG] material not found")
else:
    print("[DG] found:", mat.name, "use_nodes:", mat.use_nodes)
    if mat.node_tree:
        print("[DG] images referenced:")
        for n in mat.node_tree.nodes:
            if n.type == 'TEX_IMAGE' and n.image:
                print("  TEX:", n.image.name, n.image.size[:])
        for n in mat.node_tree.nodes:
            if n.type == 'GROUP' and n.node_tree:
                print("  GROUP:", n.node_tree.name)
                print("  inputs:")
                for i, inp in enumerate(n.inputs):
                    v = ""
                    try:
                        if hasattr(inp, "default_value"):
                            v = str(tuple(round(c, 4) for c in inp.default_value)) if hasattr(inp.default_value, "__len__") else str(round(inp.default_value, 4))
                    except Exception:
                        pass
                    lk = " <linked>" if inp.is_linked else ""
                    print(f"    [{i}] {inp.name} = {v}{lk}")
for o in bpy.context.scene.objects:
    if o.type == 'MESH':
        for m in o.data.materials:
            if m and 'D2GearShader' in m.name:
                print("[DG] used by mesh:", o.name)
print("[DG] all materials:", [m.name for m in bpy.data.materials])
