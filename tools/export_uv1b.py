import bpy
import json
import sys

# 导出 corner 级 (3D坐标+uv0) -> uv1 映射（键 = 量化坐标，拓扑无关精确配对）
argv = sys.argv[sys.argv.index("--") + 1:]
out = argv[0]
mats = {'80CFE814': (0.036669627, 0.036669623, 0.036669627, 0.11196326, -7.8231096e-08, 0.18157181),
        '80D0DADE': (0.4153251, 0.4153251, 0.4153251, 0.13969743, 8.940697e-08, 0.053949744),
        '80D0F011': (0.4996408, 0.4996408, 0.49964076, 0.2100155, 0.0010181367, 0.05586937)}
corners = {}
n = 0
for obj in bpy.context.scene.objects:
    if obj.type != 'MESH':
        continue
    part = next((k for k in mats if k in obj.name), None)
    if part is None:
        continue
    if not any(m and m.name == part for m in obj.data.materials):
        continue
    mesh = obj.data
    if 'uv0' not in mesh.uv_layers or 'uv1' not in mesh.uv_layers:
        continue
    uv0 = mesh.uv_layers['uv0'].data
    uv1 = mesh.uv_layers['uv1'].data
    verts = mesh.vertices
    for poly in mesh.polygons:
        for li in poly.loop_indices:
            vi = mesh.loops[li].vertex_index
            co = obj.matrix_world @ verts[vi].co
            u1, v1 = uv1[li].uv
            u0, v0 = uv0[li].uv
            # 工具导出 obj 时做了 Y-up/Z-up 轴交换: obj = (x, z, -y)
            key = "%d,%d,%d" % (round(co.x * 100000), round(co.z * 100000), round(-co.y * 100000))
            corners[key] = [round(u1, 6), round(v1, 6), round(u0, 6), round(v0, 6)]
            n += 1
with open(out, 'w') as f:
    json.dump(corners, f)
print("[EXP] corners:", n, "unique:", len(corners))
