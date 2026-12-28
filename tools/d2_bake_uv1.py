import bpy
import os
import sys

# 把 uv1 层的坐标烘成 uv0 空间的查找图（R=U, G=V），供运行时合成器采样 detail 贴图。
# 用法: blender --background Mindbender.blend --python d2_bake_uv1.py -- <输出目录>
argv = sys.argv[sys.argv.index("--") + 1:]
OUT = argv[0]
os.makedirs(OUT, exist_ok=True)

scene = bpy.context.scene
scene.render.engine = 'CYCLES'
scene.cycles.device = 'CPU'

mats = {'80CFE814', '80D0DADE', '80D0F011'}
objs = [o for o in bpy.context.scene.objects
        if o.type == 'MESH' and any(m and m.name in mats for m in o.data.materials)]
print("[UV1] objects:", [o.name for o in objs])
if not objs:
    raise SystemExit("no objects")

bpy.ops.object.select_all(action='DESELECT')
for o in objs:
    o.select_set(True)
bpy.context.view_layer.objects.active = objs[0]

for o in objs:
    names = [uv.name for uv in o.data.uv_layers]
    if 'uv1' not in names:
        print("[UV1][warn] no uv1 on", o.name)

size = 2048
img = bpy.data.images.new("UV1_LOOKUP", size, size)
img.colorspace_settings.name = 'Non-Color'

# 目标 image 节点挂在第一个 gear 材质上
mat = bpy.data.materials.get('80CFE814')
nt = mat.node_tree
mo = next(n for n in nt.nodes if n.type == 'OUTPUT_MATERIAL' and n.is_active_output)
old = [(l.from_socket, l.to_socket) for l in nt.links if l.to_node == mo]
tn = nt.nodes.new('ShaderNodeTexImage')
tn.image = img
for n in nt.nodes:
    n.select = False
tn.select = True
nt.nodes.active = tn

# UV pass 烘焙：uv_layer 指定被烘的 UV 层（写入 mesh 的 active UV = uv0 布局）
bpy.ops.object.bake(type='UV', uv_layer="uv1", use_clear=True, margin=0)

px = img.pixels[:]
nz = sum(1 for i in range(0, len(px), 64) if px[i] > 0.001 or px[i + 1] > 0.001)
print("[UV1] baked, nonzero samples:", nz, "/", len(px) // 64)

img.filepath_raw = os.path.join(OUT, "Mindbender_uv1_lookup.png")
img.file_format = 'PNG'
img.save()
print("[UV1] saved", img.filepath_raw)

for l in list(nt.links):
    if l.to_node == mo:
        nt.links.remove(l)
for fs, ts in old:
    nt.links.new(fs, ts)
nt.nodes.remove(tn)
print("[UV1] done")
