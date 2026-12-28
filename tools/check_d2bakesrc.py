import bpy
found = False
for obj in bpy.context.scene.objects:
    if obj.type == 'MESH':
        names = [uv.name for uv in obj.data.uv_layers]
        if 'D2BakeSrc' in names:
            found = True
            print("[UVCHK]", obj.name, names)
            break
if not found:
    print("[UVCHK] D2BakeSrc not found; first mesh example:")
    for obj in bpy.context.scene.objects:
        if obj.type == 'MESH':
            print("[UVCHK]", obj.name, [uv.name for uv in obj.data.uv_layers])
            break
