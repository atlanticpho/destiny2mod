import bpy
import os

OUT = r"E:\D2RIPPER\DARE OUTPUT\GearOutput1\bake_out"
os.makedirs(OUT, exist_ok=True)

scene = bpy.context.scene
scene.render.engine = 'CYCLES'
scene.cycles.device = 'CPU'
scene.render.bake.use_selected_to_active = False
scene.render.bake.margin = 8

def find_gear_materials():
    """返回 [(材质, 组节点, 参考图尺寸)]，组节点 = D2 PlayerGear Shader"""
    result = []
    for mat in bpy.data.materials:
        if not mat.use_nodes or not mat.node_tree:
            continue
        grp = None
        for n in mat.node_tree.nodes:
            if n.type == 'GROUP' and n.node_tree and 'D2 PlayerGear' in n.node_tree.name:
                grp = n
                break
        if grp is None:
            continue
        # 用该材质 mesh 的 UV 尺寸：从 albedo 图节点取尺寸，找不到就 1024
        size = 1024
        for n in mat.node_tree.nodes:
            if n.type == 'TEX_IMAGE' and n.image and '_albedo' in (n.image.name or ''):
                size = max(n.image.size[0], 64)
                break
        result.append((mat, grp, size))
    return result

mats = find_gear_materials()
print("[BAKE] gear materials:", [m.name for m, _, _ in mats])

bake_targets = [
    ("Final Output",   True),   # 烘焙后的 diffuse（含 shader 染色）
    ("Bake_Color+AO",  True),   # 仅颜色+AO（不含光照）
    ("Bake_Metalness", False),
    ("Bake_Roughness", False),
]

for mat, grp, size in mats:
    nt = mat.node_tree
    mo = None
    for n in nt.nodes:
        if n.type == 'OUTPUT_MATERIAL' and n.is_active_output:
            mo = n
            break
    if mo is None:
        print("[BAKE] skip (no output):", mat.name)
        continue
    old_links = [(l.from_socket, l.to_socket) for l in nt.links if l.to_node == mo]

    out_sockets = {o.name: o for o in grp.outputs}
    # 找使用此材质的网格对象
    objs = [o for o in bpy.context.scene.objects
            if o.type == 'MESH' and any(m == mat for m in o.data.materials)]
    if not objs:
        print("[BAKE] skip (no mesh obj):", mat.name)
        continue
    bpy.ops.object.select_all(action='DESELECT')
    for o in objs:
        o.select_set(True)
    bpy.context.view_layer.objects.active = objs[0]

    for name, is_color in bake_targets:
        sock = out_sockets.get(name)
        if sock is None:
            print("[BAKE] no output socket:", name, "in", mat.name)
            continue
        img = bpy.data.images.get("BAKE_" + mat.name + "_" + name)
        if img is None:
            img = bpy.data.images.new("BAKE_" + mat.name + "_" + name, size, size)
        img.colorspace_settings.name = 'sRGB' if is_color else 'Non-Color'
        # 清掉到材质输出的旧链接，插入 Emission 节点送出数值；
        # Cycles 烘焙目标是材质节点树中 active 的 Image Texture 节点，必须挂上
        for l in list(nt.links):
            if l.to_node == mo:
                nt.links.remove(l)
        em = nt.nodes.new('ShaderNodeEmission')
        em.inputs['Strength'].default_value = 1.0
        nt.links.new(sock, em.inputs['Color'])
        nt.links.new(em.outputs[0], mo.inputs['Surface'])
        tn = nt.nodes.new('ShaderNodeTexImage')
        tn.image = img
        for n in nt.nodes:
            n.select = False
        tn.select = True
        nt.nodes.active = tn
        bpy.ops.object.bake(type='EMIT', use_clear=True)
        nt.nodes.remove(em)
        nt.nodes.remove(tn)
        fname = mat.name.replace(' ', '_') + "_" + name + ".png"
        img.filepath_raw = os.path.join(OUT, fname)
        img.file_format = 'PNG'
        img.save()
        print("[BAKE] saved", fname, size)

    # 恢复原链接
    for l in list(nt.links):
        if l.to_node == mo:
            nt.links.remove(l)
    for fs, ts in old_links:
        nt.links.new(fs, ts)

print("[BAKE] done")
