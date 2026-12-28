"""Run in Blender: verify exported opacity, emission and material payloads."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy,sys,runpy,json,struct
from pathlib import Path
from types import SimpleNamespace
r=_project_path(Path(__file__)).resolve().parents[2];out=_project_path(r/'build/bake-material-checks');out.mkdir(parents=True,exist_ok=True)
api=runpy.run_path('D:/D2BakeTool/d2_bake.py',run_name='d2_bake_tests')
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.mesh.primitive_cube_add();obj=bpy.context.object;m=bpy.data.materials.new('Transparent test');m.use_nodes=True;obj.data.materials.append(m);bsdf=m.node_tree.nodes.get('Principled BSDF');bsdf.inputs['Alpha'].default_value=.35;bsdf.inputs['Emission Color'].default_value=(.2,.4,.8,1);bsdf.inputs['Emission Strength'].default_value=2
node,socket=api['find_bake_socket'](m,['Bake_Transparency']);assert abs(socket.default_value-.35)<1e-6
node,socket=api['find_bake_socket'](m,['Bake_Emission']);assert node.operation=='SCALE' and node.inputs[3].default_value==2
for suffix,color in [('color',(.3,.5,.7,.5)),('alpha',(.4,.4,.4,1)),('emissive',(.2,.3,.4,1)),('rough',(.6,.6,.6,1)),('metal',(.2,.2,.2,1)),('normal',(.5,.5,1,1))]:
 im=bpy.data.images.new(suffix,8,8,alpha=True);im.colorspace_settings.name='sRGB' if suffix in ('color','emissive') else 'Non-Color';im.pixels[:]=list(color)*64;im.filepath_raw=str(out/('test_'+suffix+'.png'));im.file_format='PNG';im.save();bpy.data.images.remove(im)
assert api['compose_alpha'](str(out/'test_color.png'),str(out/'test_alpha.png'))
im=bpy.data.images.load(str(out/'test_color.png'));assert .19<im.pixels[3]<.21,im.pixels[3]
api['setup_export_material']([obj],str(out/'test_color.png'));mat=obj.active_material;b=next(n for n in mat.node_tree.nodes if n.type=='BSDF_PRINCIPLED');assert b.inputs['Alpha'].is_linked and b.inputs['Emission Color'].is_linked and b.inputs['Normal'].is_linked
api['export'](SimpleNamespace(export='glb'),[obj],str(out),'test',str(out/'test_color.png'))
raw=(out/'test.glb').read_bytes();length,kind=struct.unpack_from('<II',raw,12);d=json.loads(raw[20:20+length]);assert d['materials'] and d['textures'];assert d['materials'][0].get('alphaMode')=='BLEND';assert 'emissiveTexture' in d['materials'][0]
print('PASS: Principled fallback, linear opacity, alpha coverage, PBR links and GLB materials')

# Source UVs must survive island packing; linked mapping/LUT coordinates must survive baking.
bpy.ops.wm.read_factory_settings(use_empty=True)
objects=[]
for i in range(2):
 bpy.ops.mesh.primitive_cube_add(location=(i*2,0,0));objects.append(bpy.context.object)
api['unify_uv_names'](objects)
before={o.name:[tuple(d.uv) for d in o.data.uv_layers[api['SRC_UV']].data] for o in objects}
api['pack_islands_per_object'](objects,.02);api['pack_uv'](objects,.02)
for o in objects:assert before[o.name]==[tuple(d.uv) for d in o.data.uv_layers[api['SRC_UV']].data], 'packing mutated source UV'
m=bpy.data.materials.new('Coordinate preservation');m.use_nodes=True;nt=m.node_tree
tex=nt.nodes.new('ShaderNodeTexImage');mapping=nt.nodes.new('ShaderNodeMapping');nt.links.new(mapping.outputs[0],tex.inputs['Vector'])
implicit=nt.nodes.new('ShaderNodeTexImage');api['force_source_uv']([m],api['SRC_UV'])
assert tex.inputs['Vector'].links[0].from_node==mapping
assert implicit.inputs['Vector'].links[0].from_node.uv_map==api['SRC_UV']
print('PASS: source UV invariance, atlas isolation, existing mapping preservation')

obj=objects[0];attr=obj.data.color_attributes.new(name='slots',type='BYTE_COLOR',domain='CORNER')
for c in attr.data:c.color_srgb=(1/3,2/3,0,0)
assert abs(attr.data[0].color[0]-1/3)>.1
api['preserve_dye_slot_ids']([obj])
assert abs(obj.data.color_attributes['slots'].data[0].color[0]-1/3)<.005
assert abs(obj.data.color_attributes['slots'].data[0].color[1]-2/3)<.005
print('PASS: packed numeric dye IDs survive Blender color conversion')
