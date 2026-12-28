"""Render the vertices exported by EffectGeometryChecks, not a mockup renderer."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy,json
from pathlib import Path
from mathutils import Vector
ROOT=_project_path(Path(__file__)).resolve().parents[2];OUT=_project_path(ROOT/'art/enemies/fallen_walker/preview')
data=json.loads((_project_path(ROOT/'build/walker-effects-checks/meshes.json')).read_text())
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False)
scene=bpy.context.scene;scene.render.engine='CYCLES';scene.cycles.samples=16;scene.cycles.transparent_max_bounces=32;scene.render.resolution_x=1500;scene.render.resolution_y=900;scene.render.resolution_percentage=100
scene.world.use_nodes=True;scene.world.node_tree.nodes.get('Background').inputs[0].default_value=(.015,.022,.036,1);scene.world.node_tree.nodes.get('Background').inputs[1].default_value=.4
for i,profile in enumerate(data['profiles']):
    center=Vector(((i%3-1)*5.4,(1-i//3)*5.8,0));verts=[];faces=[];colors=[]
    for q in profile['quads']:
        start=len(verts);verts += [Vector((v[0],v[2],v[1]))+center for v in q[:4]];faces.append(tuple(range(start,start+4)));colors.append(q[4])
    me=bpy.data.meshes.new(profile['name']);me.from_pydata(verts,[],faces);me.update();o=bpy.data.objects.new(profile['name'],me);scene.collection.objects.link(o)
    palette={}
    for face,color in zip(me.polygons,colors):
        k=tuple(color)
        if k not in palette:
            m=bpy.data.materials.new(profile['name']+str(len(palette)));m.use_nodes=True;n=m.node_tree.nodes;n.clear();bs=n.new('ShaderNodeEmission');bs.inputs[0].default_value=(*color[:3],1);bs.inputs[1].default_value=2;out=n.new('ShaderNodeOutputMaterial');transparent=n.new('ShaderNodeBsdfTransparent');mix=n.new('ShaderNodeMixShader');mix.inputs[0].default_value=color[3];m.node_tree.links.new(transparent.outputs[0],mix.inputs[1]);m.node_tree.links.new(bs.outputs[0],mix.inputs[2]);m.node_tree.links.new(mix.outputs[0],out.inputs['Surface']);palette[k]=len(me.materials);me.materials.append(m)
        face.material_index=palette[k]
    font=bpy.data.curves.new('Label','FONT');font.body=profile['name'];font.size=.32;font.align_x='CENTER';label=bpy.data.objects.new('Label',font);scene.collection.objects.link(label);label.location=center+Vector((0,-2.35,.02));label.rotation_euler=(0,0,0)
    mat=bpy.data.materials.new('label');mat.diffuse_color=(.55,.7,.8,1);font.materials.append(mat)
bpy.ops.mesh.primitive_plane_add(size=200,location=(0,0,-1.1));mat=bpy.data.materials.new('dark stage');mat.diffuse_color=(.012,.020,.029,1);bpy.context.object.data.materials.append(mat);mat.use_nodes=True;nodes=mat.node_tree.nodes;nodes.clear();bs=nodes.new('ShaderNodeBsdfPrincipled');bs.inputs['Base Color'].default_value=(.012,.020,.029,1);bs.inputs['Roughness'].default_value=.85;output=nodes.new('ShaderNodeOutputMaterial');mat.node_tree.links.new(bs.outputs[0],output.inputs['Surface'])
light=bpy.data.lights.new('Studio','AREA');light.energy=1800;light.size=20;o=bpy.data.objects.new('Studio',light);scene.collection.objects.link(o);o.location=(0,0,12)
cam=bpy.data.cameras.new('Effects');co=bpy.data.objects.new('Effects',cam);scene.collection.objects.link(co);scene.camera=co;co.location=(9,-16,21);co.rotation_euler=(Vector((0,3,0))-co.location).to_track_quat('-Z','Y').to_euler();cam.type='ORTHO';cam.ortho_scale=19
scene.render.filepath=str(OUT/'geometry_effects.png');bpy.ops.render.render(write_still=True)
bpy.ops.wm.save_as_mainfile(filepath=str(OUT/'geometry_effects.blend'))
