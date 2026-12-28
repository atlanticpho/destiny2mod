import bpy

mat_name = '80CFE814'
for obj in bpy.context.scene.objects:
    if obj.type != 'MESH' or not any(m and m.name == mat_name for m in obj.data.materials):
        continue
    mesh = obj.data
    print("[CMP] obj:", obj.name, "matrix_world:", [tuple(round(c, 4) for c in row) for row in obj.matrix_world])
    print("[CMP] local 前3:", [tuple(round(c, 4) for c in v.co) for v in mesh.vertices[:3]])
    mw = obj.matrix_world
    print("[CMP] world 前3:", [tuple(round(c, 4) for c in (mw @ v.co)) for v in mesh.vertices[:3]])
    uv0 = mesh.uv_layers['uv0'].data
    uv1 = mesh.uv_layers['uv1'].data
    li = mesh.polygons[0].loop_indices[0]
    print("[CMP] loop0 uv0:", tuple(round(c, 4) for c in uv0[li].uv), "uv1:", tuple(round(c, 4) for c in uv1[li].uv))
    break
