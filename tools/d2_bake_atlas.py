import bpy
import os
import sys

# 用法: blender --background Mindbender.blend --python d2_bake_atlas.py -- <obj路径> <输出目录>
argv = sys.argv[sys.argv.index("--") + 1:]
obj_path = argv[0]
OUT = argv[1]
os.makedirs(OUT, exist_ok=True)

scene = bpy.context.scene
scene.render.engine = 'CYCLES'
scene.cycles.device = 'CPU'
# EMIT 烘焙不需要高采样：默认采样数过高会烘焙极慢
scene.cycles.samples = 8
scene.cycles.use_adaptive_sampling = False

# 1) 导入重排 UV 的 obj
bpy.ops.wm.obj_import(filepath=obj_path)

# 导入后物体名形如 "Mindbender_s_Ambition"（单物体或多物体）
imported = [o for o in bpy.context.scene.objects if o.type == 'MESH' and o.select_get() or
            (o.type == 'MESH' and 'Mindbender' in o.name)]
print("[ATLAS] imported meshes:", [o.name for o in imported])

# 2) 收集原 blend 中的 D2 gear 材质（按名字）
gear_mats = {}
for mat in bpy.data.materials:
    if mat.use_nodes and mat.node_tree:
        for n in mat.node_tree.nodes:
            if n.type == 'GROUP' and n.node_tree and 'D2 PlayerGear' in n.node_tree.name:
                gear_mats[mat.name] = mat
                break
print("[ATLAS] gear materials:", list(gear_mats.keys()))

def find_gear_mat_for(obj_name):
    """按物体名中的部件哈希匹配材质名"""
    for mat_name, mat in gear_mats.items():
        key = mat_name  # 材质名即部件哈希，如 80CFE814
        if key in obj_name:
            return mat
    return None

bake_targets = [
    ("Bake_Color+AO",  True,  "shader_diffuse"),   # 纯反照率+AO（Final Output 含光照会过曝）
    ("Bake_Metalness", False, "shader_metal"),
    ("Bake_Roughness", False, "shader_rough"),
]

results = []
for obj in imported:
    mat = find_gear_mat_for(obj.name)
    if mat is None:
        print("[ATLAS] no gear material for", obj.name, "- skip")
        continue
    # 材质赋给导入物体
    obj.data.materials.clear()
    obj.data.materials.append(mat)
    # UV 层：确保 active（导入的 obj UV 在第 0 层）
    if len(obj.data.uv_layers) == 0:
        print("[ATLAS] no uv:", obj.name)
        continue
    obj.data.uv_layers[0].active_render = True
    obj.data.uv_layers.active_index = 0

    nt = mat.node_tree
    mo = next((n for n in nt.nodes if n.type == 'OUTPUT_MATERIAL' and n.is_active_output), None)
    if mo is None:
        continue
    grp = next(n for n in nt.nodes if n.type == 'GROUP' and n.node_tree and 'D2 PlayerGear' in n.node_tree.name)
    out_sockets = {o.name: o for o in grp.outputs}
    # 贴图节点的 UV 输入：断开显式 UV 绑定，让其用 mesh active UV（重排后）
    for n in nt.nodes:
        if n.type == 'TEX_IMAGE':
            for l in list(nt.links):
                if l.to_node == n and l.to_socket.name == 'Vector':
                    nt.links.remove(l)

    # 烘焙尺寸：与工具整合 atlas 一致（2048），否则 UV 坐标错位
    size = 2048

    old = [(l.from_socket, l.to_socket) for l in nt.links if l.to_node == mo]
    bpy.ops.object.select_all(action='DESELECT')
    obj.select_set(True)
    bpy.context.view_layer.objects.active = obj

    for sock_name, is_color, out_name in bake_targets:
        sock = out_sockets.get(sock_name)
        if sock is None:
            print("[ATLAS] missing socket:", sock_name)
            continue
        # 同材质多个子物体共享一张图累积烘焙（各占 atlas 不同区域）
        img = bpy.data.images.get("ATLAS_" + out_name + "_" + mat.name)
        if img is None:
            img = bpy.data.images.new("ATLAS_" + out_name + "_" + mat.name, size, size)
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
        bpy.ops.object.bake(type='EMIT', use_clear=False)
        px = img.pixels[:]
        nz = sum(1 for i in range(0, len(px), 16) if px[i] > 0.001)
        print("[ATLAS][dbg]", mat.name, out_name, "baked nonzero~", nz, "/", len(px) // 16)
        nt.nodes.remove(em)
        nt.nodes.remove(tn)
        fname = mat.name + "_" + out_name + ".png"
        img.filepath_raw = os.path.join(OUT, fname)
        img.file_format = 'PNG'
        img.save()
        results.append(fname)
        print("[ATLAS] saved", fname, size)

    for l in list(nt.links):
        if l.to_node == mo:
            nt.links.remove(l)
    for fs, ts in old:
        nt.links.new(fs, ts)

print("[ATLAS] done:", results)

# 合成三个材质各自的 atlas（每材质只覆盖自己的部件区域）：取非黑像素合并成最终 diffuse
def combine(out_name):
    imgs = [i for i in bpy.data.images if i.name.startswith("ATLAS_" + out_name + "_")]
    if not imgs:
        return None
    size = imgs[0].size[0]
    base = bpy.data.images.new("ATLAS_COMBINED_" + out_name, size, size)
    out_px = [0.0] * (size * size * 4)
    for img in imgs:
        px = img.pixels[:]
        for i in range(0, len(px), 4):
            r, g, b = px[i], px[i+1], px[i+2]
            if r + g + b > out_px[i] + out_px[i+1] + out_px[i+2]:
                out_px[i], out_px[i+1], out_px[i+2], out_px[i+3] = r, g, b, 1.0
    base.pixels = out_px
    path = os.path.join(OUT, "combined_" + out_name + ".png")
    base.filepath_raw = path
    base.file_format = 'PNG'
    base.save()
    print("[ATLAS] combined ->", path)
    return path

combine("shader_diffuse")
