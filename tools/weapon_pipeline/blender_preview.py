"""Build a review scene from fresh Charm geometry and dye parameters.

Usage: blender --background --factory-startup --python ... -- source out library
Uses the installed D2MapImporter shader, not an older weapon export.
"""
import bpy
import json
from pathlib import Path
import runpy
import sys
import math
from mathutils import Vector

source, output, library = map(Path, sys.argv[sys.argv.index('--')+1:])
output.mkdir(parents=True, exist_ok=True)
read = lambda p: json.loads(p.read_text(encoding='utf-8-sig'))
bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
with bpy.data.libraries.load(str(library), link=False) as (src, dst):
    dst.materials = ['D2GearShader', 'D2ReticleShader']

catalog = read(source/'catalog.json')['items'][0]
objects = []; materials = []; special = []; uv_warnings = []
for entity in catalog['entities']:
    parts = read(source/'models'/f'{entity}.json')
    if isinstance(parts, dict): parts = [parts]
    for part in parts:
        indices = {int(v): i for i, v in enumerate(part['vertex_indices'])}
        triangles = [[indices[int(i)] for i in t] for t in part['triangles']]
        name = f"{entity}_{part['index']}"
        mesh = bpy.data.meshes.new(name)
        mesh.from_pydata(part['positions'], [], triangles); mesh.update()
        ob = bpy.data.objects.new(name, mesh); bpy.context.collection.objects.link(ob)
        objects.append(ob)
        for uvname, values in [('uv0',part['uv']), ('uv1',part['uv1'])]:
            layer = mesh.uv_layers.new(name=uvname)
            for loop, dest in zip(mesh.loops, layer.data):
                value = values[loop.vertex_index]
                if any(not isinstance(x,(float,int)) or not math.isfinite(x) for x in value):
                    # Review-only fallback, never written over the source export.
                    value = part['uv'][loop.vertex_index]
                    uv_warnings.append((name, loop.vertex_index))
                dest.uv = value
        mesh.uv_layers.active_index = 0; mesh.uv_layers[0].active_render = True
        slots = mesh.color_attributes.new(name='slots', type='FLOAT_COLOR', domain='CORNER')
        for loop, dest in zip(mesh.loops, slots.data):
            dest.color = part['colour_slots'][loop.vertex_index]
        for poly in mesh.polygons: poly.use_smooth = True
        mesh.normals_split_custom_set_from_vertices(part['normals'])
        bpy.context.view_layer.objects.active = ob
        mat = bpy.data.materials['D2GearShader'].copy(); mat.name = name
        mesh.materials.append(mat); materials.append(mat)
        nodes = mat.node_tree.nodes
        for node_name, suffix, colorspace in [('Diffuse Texture','albedo','sRGB'),
                                            ('Gstack Texture','gstack','Non-Color'),
                                            ('Normal Map','normal','Non-Color')]:
            image = bpy.data.images.load(str(source/'textures'/f'{entity}_{suffix}.png'), check_existing=True)
            image.colorspace_settings.name = colorspace
            image.alpha_mode = 'CHANNEL_PACKED'
            nodes[node_name].image = image
            uv = nodes.new('ShaderNodeUVMap'); uv.uv_map = 'uv0'
            mat.node_tree.links.new(uv.outputs[0], nodes[node_name].inputs['Vector'])
        if nodes.get('Dyemap Texture'): nodes.remove(nodes['Dyemap Texture'])
        if not bpy.data.node_groups.get('mountaintop_native'):
            runpy.run_path(str(source/'native_shader.py'), run_name='__main__')
        preset = nodes['Shader Preset']; preset.node_tree = bpy.data.node_groups['mountaintop_native']
        # Reconnect explicitly: assigning a node group can invalidate socket links.
        gear = nodes['D2 PlayerGear Shader']
        for socket in preset.outputs:
            if socket.name in gear.inputs:
                mat.node_tree.links.new(socket, gear.inputs[socket.name])
        # Packed slots are numeric channels and must not be gamma decoded.
        attribute = nodes.new('ShaderNodeAttribute'); attribute.attribute_name = 'slots'
        mat.node_tree.links.new(attribute.outputs['Color'], preset.inputs['Dyemap Color'])
        mat.node_tree.links.new(attribute.outputs['Alpha'], preset.inputs['Dyemap Alpha'])
        if part['render_stage'] == 'Transparents':
            special.append(dict(entity=entity, part=part['index'], material=part['material'],
                                status='custom_shader_not_reconstructed'))
            ob.hide_render = True

scene = bpy.context.scene
scene.render.engine = 'CYCLES'; scene.cycles.samples = 24
scene.render.resolution_x = 1400; scene.render.resolution_y = 850
scene.render.resolution_percentage = 100
scene.world.color = (.12,.12,.12)
target = Vector((.10,0,.09))
camera_data = bpy.data.cameras.new('ReviewCamera')
camera = bpy.data.objects.new('ReviewCamera', camera_data)
scene.collection.objects.link(camera)
camera.location = (1.05,-1.5,.80)
camera.rotation_euler = (target-camera.location).to_track_quat('-Z','Y').to_euler()
camera_data.type = 'ORTHO'; camera_data.ortho_scale = 1.03
scene.camera = camera
for i, (pos,power,size) in enumerate([((0,-1,1.7),85,2), ((-.6,.7,.5),65,1.5), ((1,.5,1),55,1)]):
    lamp = bpy.data.lights.new(f'Light{i}','AREA'); lamp.energy=power; lamp.shape='DISK'; lamp.size=size
    ob=bpy.data.objects.new(f'Light{i}',lamp); scene.collection.objects.link(ob); ob.location=pos
    ob.rotation_euler=(target-ob.location).to_track_quat('-Z','Y').to_euler()
scene.view_settings.view_transform='AgX'
scene.render.image_settings.file_format='PNG'
scene.render.filepath=str(output/'mountaintop_material_review.png')
bpy.ops.wm.save_as_mainfile(filepath=str(output/'mountaintop_source_review.blend'))
(output/'material_review.json').write_text(json.dumps(dict(
    source_inventory=catalog['inventory_hash'], parts=len(objects),
    hidden_custom_surfaces=special, shader_library=str(library),
    detail_uv_preview_fallbacks=len(set(uv_warnings)),
    note='Review uses community D2 PlayerGear reconstruction with freshly extracted dyes. Custom transparent shader surfaces are retained in the scene but excluded from render.'),indent=2))
bpy.ops.render.render(write_still=True)
print('MATERIAL_REVIEW_COMPLETE', output)
