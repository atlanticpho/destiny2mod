import bpy
import os

OUT = r"E:\D2RIPPER\DARE OUTPUT\GearOutput1\bake_out"
scene = bpy.context.scene
scene.render.engine = 'CYCLES'
scene.cycles.device = 'CPU'

mat = bpy.data.materials.get('80CFE814')
nt = mat.node_tree
mo = next(n for n in nt.nodes if n.type == 'OUTPUT_MATERIAL' and n.is_active_output)
grp = next(n for n in nt.nodes if n.type == 'GROUP' and 'D2 PlayerGear' in n.node_tree.name)
albedo_node = next(n for n in nt.nodes if n.type == 'TEX_IMAGE' and n.image and '_albedo' in (n.image.name or ''))

obj = next(o for o in bpy.context.scene.objects if o.type == 'MESH' and mat.name in [m.name for m in o.data.materials])
print("[DBG] obj:", obj.name, "uv_layers:", [uv.name for uv in obj.data.uv_layers])
bpy.ops.object.select_all(action='DESELECT')
obj.select_set(True)
bpy.context.view_layer.objects.active = obj
# D2 模型多 UV 层，烘焙必须用有数据的层（uv0）
for i, uv in enumerate(obj.data.uv_layers):
    print("[DBG] uv layer", i, uv.name, "active_render:", uv.active_render)
if len(obj.data.uv_layers) > 0:
    obj.data.uv_layers[0].active_render = True
    obj.data.uv_layers.active_index = 0
    obj.data.uv_layers[0].active = True

old = [(l.from_socket, l.to_socket) for l in nt.links if l.to_node == mo]

def bake_via(sock, tag, size=1024):
    img = bpy.data.images.new("DBG_" + tag, size, size)
    for l in list(nt.links):
        if l.to_node == mo:
            nt.links.remove(l)
    em = nt.nodes.new('ShaderNodeEmission')
    em.inputs['Strength'].default_value = 1.0
    nt.links.new(sock, em.inputs['Color'])
    nt.links.new(em.outputs[0], mo.inputs['Surface'])
    # Cycles 烘焙目标 = 材质节点树中 active 的 Image Texture 节点，必须挂上目标图
    tn = nt.nodes.new('ShaderNodeTexImage')
    tn.image = img
    for n in nt.nodes:
        n.select = False
    tn.select = True
    nt.nodes.active = tn
    try:
        bpy.ops.object.bake(type='EMIT', use_clear=True)
        px = img.pixels[:]
        nz = sum(1 for i in range(0, len(px), 4) if px[i] > 0.001)
        print("[DBG]", tag, "baked, nonzero px:", nz, "/", len(px)//4, "sample:", [round(px[i],3) for i in range(0, 12, 4)])
    except Exception as e:
        print("[DBG]", tag, "BAKE FAILED:", e)
    for l in list(nt.links):
        if l.to_node == mo:
            nt.links.remove(l)
    nt.nodes.remove(em)
    nt.nodes.remove(tn)
    return img

# 测试1: albedo 直连
img1 = bake_via(albedo_node.outputs['Color'], "albedo_direct")
# 测试2: 组的 Bake_Metalness 输出
sock = next(o for o in grp.outputs if o.name == 'Bake_Metalness')
img2 = bake_via(sock, "group_metalness")
# 测试3: 组的 Final Output
sock3 = next(o for o in grp.outputs if o.name == 'Final Output')
img3 = bake_via(sock3, "group_final")

for img, name in [(img1, "dbg_albedo_direct.png"), (img2, "dbg_group_metalness.png"), (img3, "dbg_group_final.png")]:
    img.filepath_raw = os.path.join(OUT, name)
    img.file_format = 'PNG'
    img.save()
    print("[DBG] saved", name)

# 恢复
for fs, ts in old:
    nt.links.new(fs, ts)
print("[DBG] done")
