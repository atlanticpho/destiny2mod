import bpy
import json
import sys

# 导出每三角形的 uv0/uv1 坐标对（供 Java 光栅化 uv1 lookup 图）
argv = sys.argv[sys.argv.index("--") + 1:]
out_path = argv[0]

mats = {'80CFE814', '80D0DADE', '80D0F011'}
tris = []
skipped = 0
for obj in bpy.context.scene.objects:
    if obj.type != 'MESH':
        continue
    if not any(m and m.name in mats for m in obj.data.materials):
        continue
    mesh = obj.data
    if 'uv0' not in mesh.uv_layers or 'uv1' not in mesh.uv_layers:
        skipped += 1
        continue
    uv0 = mesh.uv_layers['uv0'].data
    uv1 = mesh.uv_layers['uv1'].data
    for poly in mesh.polygons:
        li = poly.loop_indices
        if len(li) != 3:
            for k in range(1, len(li) - 1):
                idx = [li[0], li[k], li[k + 1]]
                tris.append({
                    "a": [list(uv0[idx[0]].uv), list(uv0[idx[1]].uv), list(uv0[idx[2]].uv)],
                    "b": [list(uv1[idx[0]].uv), list(uv1[idx[1]].uv), list(uv1[idx[2]].uv)],
                })
            continue
        tris.append({
            "a": [list(uv0[li[0]].uv), list(uv0[li[1]].uv), list(uv0[li[2]].uv)],
            "b": [list(uv1[li[0]].uv), list(uv1[li[1]].uv), list(uv1[li[2]].uv)],
        })

with open(out_path, 'w') as f:
    json.dump({"tris": tris}, f)
print("[UV1EXP] tris:", len(tris), "skipped meshes:", skipped)
