import bpy
for obj in bpy.context.scene.objects:
    if obj.type == 'MESH':
        uvs = [(uv.name, uv.active_render) for uv in obj.data.uv_layers]
        print("[UV]", obj.name, uvs)
