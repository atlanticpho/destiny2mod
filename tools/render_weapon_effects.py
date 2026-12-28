"""Offline material sequence check using the exact packaged menu mesh/atlases."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy,json
from pathlib import Path
from mathutils import Vector
R=_project_path(Path(__file__)).resolve().parents[1];assets=_project_path(R/'src/main/resources/assets/destiny2mod/class_weapons')
dest=_project_path(R/'build/weapon-effects');dest.mkdir(exist_ok=True)
for name in ('sunshot','riskrunner'):
 bpy.ops.wm.read_factory_settings(use_empty=True)
 v=json.loads((assets/f'{name}.json').read_text())['vertices']
 coords=[v[i:i+3] for i in range(0,len(v),8)]
 mesh=bpy.data.meshes.new(name);mesh.from_pydata(coords,[],[list(range(i,i+3)) for i in range(0,len(coords),3)])
 uv=mesh.uv_layers.new()
 for loop in mesh.loops:
  i=loop.vertex_index*8;uv.data[loop.index].uv=(v[i+3],1-v[i+4])
 obj=bpy.data.objects.new(name,mesh);bpy.context.collection.objects.link(obj)
 mat=bpy.data.materials.new(name);mat.use_nodes=True;nt=mat.node_tree;bs=nt.nodes.get('Principled BSDF');bs.inputs['Roughness'].default_value=.5
 tex=nt.nodes.new('ShaderNodeTexImage');tex.image=bpy.data.images.load(str(assets/f'{name}_color.png'));nt.links.new(tex.outputs['Color'],bs.inputs['Base Color']);nt.links.new(tex.outputs['Alpha'],bs.inputs['Alpha'])
 glow=nt.nodes.new('ShaderNodeEmission');signal=nt.nodes.new('ShaderNodeTexImage');nt.links.new(signal.outputs['Color'],glow.inputs['Color'])
 add=nt.nodes.new('ShaderNodeAddShader');nt.links.new(bs.outputs[0],add.inputs[0]);nt.links.new(glow.outputs[0],add.inputs[1]);nt.links.new(add.outputs[0],nt.nodes.get('Material Output').inputs['Surface']);obj.data.materials.append(mat)
 center=Vector((0,-.07,-.24));camera=bpy.data.cameras.new('Camera');cam=bpy.data.objects.new('Camera',camera);bpy.context.collection.objects.link(cam);cam.location=center+Vector((1,-.5,-.65));cam.rotation_euler=(center-cam.location).to_track_quat('-Z','Y').to_euler();camera.type='ORTHO';camera.ortho_scale=1.35
 scene=bpy.context.scene;scene.camera=cam;scene.world=bpy.data.worlds.new('World');scene.world.color=(.025,.025,.025)
 light=bpy.data.lights.new('Key','AREA');light.energy=45;light.size=2;ob=bpy.data.objects.new('Key',light);bpy.context.collection.objects.link(ob);ob.location=(1,-2,-1);ob.rotation_euler=(center-ob.location).to_track_quat('-Z','Y').to_euler()
 scene.render.engine='CYCLES';scene.cycles.samples=8;scene.render.resolution_x=700;scene.render.resolution_y=450;scene.render.resolution_percentage=100
 for state in (('idle','fire_00','fire_05','fire_11','cool_00','cool_12','cool_23') if name=='sunshot' else ('idle','fire_00','fire_05','fire_11')):
  effect_folder=_project_path(R/'src/main/resources/assets/destiny2_gunpack/textures/gun/uv/fx') if name=='sunshot' else assets/'fx'
  signal.image=bpy.data.images.load(str(effect_folder/f'{name}_{state}.png'))
  scene.render.filepath=str(dest/f'{name}_{state}.png');bpy.ops.render.render(write_still=True)
