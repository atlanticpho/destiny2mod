"""Blender 5.2: render only the separately filtered intact source BB reference."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
from pathlib import Path

import bpy
from mathutils import Vector

repo = _project_path(Path(__file__)).resolve().parents[1]
folder = _project_path(repo / 'art/enemies/fallen_walker/intact_reference_20260915')
data = json.loads((folder / 'fallen_walker_intact_reference.bbmodel').read_text(encoding='utf8'))
assert {g['name'] for g in data['groups']} == {'normal', 'head', 'engine'}
assert all(e['type'] == 'mesh' and e.get('visibility', True) for e in data['elements'])
assert all(not any(g.get('rotation', [0, 0, 0])) for g in data['groups'])
bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
scene = bpy.context.scene
scene.render.engine = 'BLENDER_EEVEE'
scene.render.resolution_x = 1400
scene.render.resolution_y = 1100
scene.render.resolution_percentage = 100
scene.world.color = (.14, .14, .14)
material = bpy.data.materials.new('Intact source clay')
material.use_nodes = True
shader = next(n for n in material.node_tree.nodes if n.type == 'BSDF_PRINCIPLED')
shader.inputs['Base Color'].default_value = (.48, .56, .63, 1)
shader.inputs['Roughness'].default_value = .7
points = []
for element in data['elements']:
    assert not any(element.get('rotation', [0, 0, 0]))
    keys = list(element['vertices'])
    lookup = {k: i for i, k in enumerate(keys)}
    vertices = [(v[2] / 38, v[0] / 38, v[1] / 38) for v in element['vertices'].values()]
    faces = [tuple(lookup[k] for k in f['vertices']) for f in element['faces'].values()]
    mesh = bpy.data.meshes.new(element['name'])
    mesh.from_pydata(vertices, [], faces)
    mesh.update()
    mesh.materials.append(material)
    obj = bpy.data.objects.new(element['name'], mesh)
    obj['source_uuid'] = element['uuid']
    scene.collection.objects.link(obj)
    points.extend(Vector(v) for v in vertices)
lo = Vector([min(p[j] for p in points) for j in range(3)])
hi = Vector([max(p[j] for p in points) for j in range(3)])
center = (lo + hi) / 2
for name, location, energy, size in [('key', (4, 2, 10), 1600, 7),
                                     ('fill', (-4, 5, 6), 1100, 7),
                                     ('rim', (0, -5, 9), 1300, 7)]:
    light = bpy.data.lights.new(name, 'AREA')
    light.energy, light.shape, light.size = energy, 'DISK', size
    obj = bpy.data.objects.new(name, light)
    scene.collection.objects.link(obj)
    obj.location = location
    obj.rotation_euler = (Vector((3, 2, 2)) - obj.location).to_track_quat('-Z', 'Y').to_euler()
camera = bpy.data.cameras.new('Intact source camera')
camera.type = 'ORTHO'
camera_obj = bpy.data.objects.new('Camera', camera)
scene.collection.objects.link(camera_obj)
scene.camera = camera_obj
views = [('intact_three_quarter', (1, 1, .7)), ('intact_other_side', (-1, 1, .7)),
         ('intact_side', (1, 0, .08)), ('intact_top', (0, 0, 1))]
for name, direction in views:
    camera_obj.location = center + Vector(direction) * 16
    camera_obj.rotation_euler = (center - camera_obj.location).to_track_quat('-Z', 'Y').to_euler()
    rotation = camera_obj.rotation_euler.to_matrix().transposed()
    projected = [rotation @ (p - center) for p in points]
    width = max(p.x for p in projected) - min(p.x for p in projected)
    height = max(p.y for p in projected) - min(p.y for p in projected)
    aspect = scene.render.resolution_x / scene.render.resolution_y
    camera.ortho_scale = max(width, height * aspect) * 1.13
    scene.render.filepath = str(folder / (name + '.png'))
    bpy.ops.render.render(write_still=True)
    (folder / (name + '.camera.json')).write_text(json.dumps({
        'location': list(camera_obj.location), 'rotation': list(camera_obj.rotation_euler),
        'ortho_scale': camera.ortho_scale, 'resolution': [1400, 1100],
        'source': 'fallen_walker_intact_reference.bbmodel',
        'rendered_source_uuids': [e['uuid'] for e in data['elements']],
    }, indent=2), encoding='utf8')
# Save the same intact-only scene on its useful three-quarter camera.
first = json.loads((folder / 'intact_three_quarter.camera.json').read_text())
camera_obj.location = first['location']
camera_obj.rotation_euler = first['rotation']
camera.ortho_scale = first['ortho_scale']
bpy.ops.wm.save_as_mainfile(filepath=str(folder / 'fallen_walker_intact_reference.blend'))
