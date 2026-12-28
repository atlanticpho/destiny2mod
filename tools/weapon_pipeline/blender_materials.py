"""Bake generic per-part charts; arguments: ROOT WEAPON SHADER_LIBRARY."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy
import json
import runpy
import sys
from pathlib import Path
sys.path.insert(0,str(_project_path(Path(__file__)).resolve().parent))
from blender_source_color import build as source_color
from blender_source_color import require_color_inputs
from source_texture_free_surface import cold_surface
from source_partial_gear_color import source_surface_recipe
from bake_topology import corners as bake_corners

root=_project_path(Path(sys.argv[sys.argv.index('--')+1]));slug=sys.argv[sys.argv.index('--')+2]
library=_project_path(Path(sys.argv[sys.argv.index('--')+3]));source=_project_path(root/'source');out=_project_path(root/'converted')
plan=json.loads((out/'material_plan.json').read_text(encoding='utf-8'))
width,height=plan['width'],plan['height']
# Validate before loading a PlayerGear template or emitting any bake. A source
# GBuffer stage alone does not mean that its colour samples PlayerGear plates.
for record in plan['charts']:
    if record.get('preserve_runtime_pixels'):continue
    procedural=source_surface_recipe(source,record)
    if procedural is not None:
        record.update(surface_kind='source_procedural',procedural_surface=procedural)
        continue
    if record['part']['render_stage']=='GenerateGbuffer':
        require_color_inputs(source,record)
        surface=record.get('cold_surface') or cold_surface(source,record)
        if surface is not None:
            record['cold_surface']=surface;record['surface_kind']='texture_free_cold'
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False)
with bpy.data.libraries.load(str(library),link=False) as (_,target):target.materials=['D2GearShader']
# The library prepares its normal bake socket for an sRGB image with gamma 2.2.
# Our PNG is Non-Color data, so bypass that display encoding before baking.
gear_tree=bpy.data.materials['D2GearShader'].node_tree.nodes['D2 PlayerGear Shader'].node_tree
normal_output=next(n for n in gear_tree.nodes if n.type=='GROUP_OUTPUT').inputs['Bake_Normal Map']
terminal=normal_output.links[0].from_node
while terminal.type=='REROUTE':terminal=terminal.inputs[0].links[0].from_node
if terminal.type!='GAMMA' or abs(terminal.inputs['Gamma'].default_value-2.2)>1e-5:
    raise ValueError('Unrecognized PlayerGear normal bake encoding')
terminal.inputs['Gamma'].default_value=1.0
runpy.run_path(str(source/'native_shader.py'),run_name='__main__')
groups=[g for g in bpy.data.node_groups if g.name=='mountaintop_native']
if len(groups)!=1:raise ValueError('Expected extracted dye preset group')
objects=[];materials=[];source_colors={};source_native_colors={};source_emission={};source_channels={};source_color_charts=[];bake_topology=[]
for record in plan['charts']:
    if record.get('preserve_runtime_pixels'):continue
    if record.get('surface_kind') in ('texture_free_procedural','source_procedural'):continue
    part=record['part']
    if part['render_stage']!='GenerateGbuffer':continue
    indices,zero_area=bake_corners(part)
    bake_topology.append(dict(chart=record['key'],source_triangles=len(part['triangles']),bake_triangles=len(indices)//3,
        zero_area_source_triangle_ordinals=zero_area,delivered_geometry_changed=False,
        policy='Only the bake mesh separates triangle corners; exact zero-area primitives produce no fragments'))
    mesh=bpy.data.meshes.new(record['key'])
    mesh.from_pydata([part['positions'][i] for i in indices],[],[list(range(i,i+3)) for i in range(0,len(indices),3)]);mesh.update()
    ob=bpy.data.objects.new(record['key'],mesh);bpy.context.collection.objects.link(ob);objects.append(ob)
    for name,values in [('uv0',part['uv']),('uv1',part['uv1'])]:
        layer=mesh.uv_layers.new(name=name)
        for loop,dest in zip(mesh.loops,layer.data):dest.uv=values[indices[loop.vertex_index]]
    target=mesh.uv_layers.new(name='material_atlas');x,y,w,h=record['rect'];cx,cy,cw,ch=record['crop'];pw,ph=record['plate_size']
    for loop,dest in zip(mesh.loops,target.data):
        u,v=part['uv'][indices[loop.vertex_index]]
        dest.uv=((x+(u*pw-cx)*w/cw)/width,1-(y+(cy+ch-v*ph)*h/ch)/height)
    mesh.uv_layers.active=target;target.active_render=True
    attribute=mesh.color_attributes.new(name='slots',type='FLOAT_COLOR',domain='CORNER')
    for loop,dest in zip(mesh.loops,attribute.data):dest.color=part['colour_slots'][indices[loop.vertex_index]]
    for poly in mesh.polygons:poly.use_smooth=True
    mesh.normals_split_custom_set_from_vertices([part['normals'][i] for i in indices])
    uniform=record.get('surface_kind')=='texture_free_cold'
    if uniform:
        # The source shader has no texture/normal-map reads. A fresh material
        # keeps every bake channel independent of the entity's Gear plates.
        mat=bpy.data.materials.new(record['key']);mat.use_nodes=True
    else:
        mat=bpy.data.materials['D2GearShader'].copy();mat.name=record['key']
    mesh.materials.append(mat);materials.append(mat)
    nt=mat.node_tree;nodes=nt.nodes
    if not uniform:
        for name,suffix,space in [('Diffuse Texture','albedo','sRGB'),('Gstack Texture','gstack','Non-Color'),('Normal Map','normal','Non-Color')]:
            image=bpy.data.images.load(str(source/'textures'/f"{record['entity']}_{suffix}.png"),check_existing=True)
            image.colorspace_settings.name=space;image.alpha_mode='CHANNEL_PACKED';nodes[name].image=image
            uv=nodes.new('ShaderNodeUVMap');uv.uv_map='uv0';nt.links.new(uv.outputs[0],nodes[name].inputs['Vector'])
        if nodes.get('Dyemap Texture'):nodes.remove(nodes['Dyemap Texture'])
        preset=nodes['Shader Preset'];preset.node_tree=groups[0];gear=nodes['D2 PlayerGear Shader']
        for socket in preset.outputs:
            if socket.name in gear.inputs:nt.links.new(socket,gear.inputs[socket.name])
        attr=nodes.new('ShaderNodeAttribute');attr.attribute_name='slots'
        nt.links.new(attr.outputs['Color'],preset.inputs['Dyemap Color']);nt.links.new(attr.outputs['Alpha'],preset.inputs['Dyemap Alpha'])
    color=source_color(source,record,mat)
    if color is not None:
        if not uniform and color['preset_color'] is not None:
            nt.links.new(color['preset_color'],preset.inputs['Dyemap Color'])
            for link in list(preset.inputs['Dyemap Alpha'].links):nt.links.remove(link)
            preset.inputs['Dyemap Alpha'].default_value=0
        source_colors[mat.name]=color['color']
        source_native_colors[mat.name]=color['native_color']
        if color['emission'] is not None:source_emission[mat.name]=color['emission']
        if color.get('surface_channels'):source_channels[mat.name]=color['surface_channels']
        if 'base_metallic_constant_cb_index' in color['recipe']:
            from source_dye_materials import base_metallic_scale_bias
            material=next(m for m in json.loads((source/'materials/materials.json').read_text(encoding='utf-8-sig')) if m['material']==part['material'])
            hlsl=(source/'materials'/(part['material']+'_Pixel.hlsl')).read_text(encoding='utf-8-sig')
            _,base_metal=base_metallic_scale_bias(material['stages']['Pixel'],hlsl,color['recipe'])
            def scalar(operation,*values):
                node=nodes.new('ShaderNodeMath');node.operation=operation
                for i,value in enumerate(values):
                    if isinstance(value,bpy.types.NodeSocket):nt.links.new(value,node.inputs[i])
                    else:node.inputs[i].default_value=value
                return node.outputs[0]
            undyed=scalar('LESS_THAN',nodes['Gstack Texture'].outputs['Alpha'],40/255)
            metal=scalar('ADD',scalar('MULTIPLY',gear.outputs['Bake_Metalness'],scalar('SUBTRACT',1,undyed)),
                         scalar('MULTIPLY',max(0,min(1,base_metal)),undyed))
            source_channels.setdefault(mat.name,{})['metal']=metal
        source_color_charts.append(dict(key=record['key'],material=part['material'],
            surface_kind=record.get('surface_kind','textured_source'),
            normal_texture=not uniform,source_texture_reads=[] if uniform else 'owned source material samples',
            output='uniform source surface at MC cold state; no texture reads' if uniform else 'native albedo before scene lighting; AO separate',
            pixel_shader=color['pixel'],recipe=color['recipe'],dynamic_emission_unbaked=color['dynamic_emission_unbaked']))
if not objects:raise ValueError('No supported PlayerGear surfaces')
scene=bpy.context.scene;scene.render.engine='CYCLES';scene.cycles.samples=1
if plan.get('texel_density')=='source_crop_1_to_1':
    # Large source-density atlases are independent bake jobs. Use the existing
    # eight physical cores instead of the legacy two-thread preview budget.
    scene.render.threads_mode='FIXED';scene.render.threads=8
scene.render.bake.use_clear=True;scene.render.bake.margin=3
bpy.ops.object.select_all(action='DESELECT')
for ob in objects:ob.select_set(True)
bpy.context.view_layer.objects.active=objects[0]
dest=out/'textures/gun/uv'
channels=[('color','Bake_Color+AO',True),('alpha','Bake_Transparency',False),('metal','Bake_Metalness',False),
          ('rough','Bake_Roughness',False),('emission','Bake_Emission',True),('normal','Bake_Normal Map',False)]
if '--native-color-evidence' in sys.argv:channels.insert(1,('native_color','Bake_Color+AO',True))
if '--only-normal' in sys.argv:channels=channels[-1:]
if '--only-color' in sys.argv:channels=[c for c in channels if c[0] in ('color','native_color','emission')]
for label,socket,color in channels:
    image=bpy.data.images.new('Target_'+label,width=width,height=height,alpha=True)
    image.colorspace_settings.name='sRGB' if color else 'Non-Color'
    for mat in materials:
        nt=mat.node_tree;gear=nt.nodes.get('D2 PlayerGear Shader');emit=nt.nodes.get('BakeEmission') or nt.nodes.new('ShaderNodeEmission');emit.name='BakeEmission'
        resolved=source_colors if label=='color' else source_native_colors if label=='native_color' else source_emission if label=='emission' else {}
        value=source_channels[mat.name][label] if label in source_channels.get(mat.name,{}) else resolved[mat.name] if mat.name in resolved else gear.outputs[socket]
        nt.links.new(value,emit.inputs['Color']);output=next(n for n in nt.nodes if n.type=='OUTPUT_MATERIAL');nt.links.new(emit.outputs[0],output.inputs['Surface'])
        target=nt.nodes.get('BakeTarget') or nt.nodes.new('ShaderNodeTexImage');target.name='BakeTarget';target.image=image;nt.nodes.active=target
    bpy.ops.object.bake(type='EMIT')
    image.filepath_raw=str(dest/f'{slug}_baked_{label}.png');image.file_format='PNG';image.save();bpy.data.images.remove(image)
    print('BAKED',slug,label,flush=True)
print('GENERIC_MATERIAL_BAKE_COMPLETE',slug,flush=True)
(out/'source_color_bake.json').write_text(json.dumps(dict(charts=source_color_charts,selection='verified program bytecode recipes',
    bake_topology=bake_topology,
    native_color_evidence='--native-color-evidence' in sys.argv,
    source_scene_parity=False,texture_dyemap_edge_filter='source categorical t3 selection; view-dependent derivatives are not baked'),indent=2)+'\n')
