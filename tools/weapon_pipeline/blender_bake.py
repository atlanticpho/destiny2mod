"""Bake the staged material review to the exact poly_mesh atlas layout.

This preserves the review's limitations in bake_report.json. It does not mark
custom transparent shaders or invalid source detail UVs as reconstructed.
"""
import bpy
import json
from pathlib import Path
import sys

output=Path(sys.argv[sys.argv.index('--')+1])
layout=json.loads((output/'atlas_layout.json').read_text())
width,height=layout['width'],layout['height']
objects=[o for o in bpy.data.objects if o.type=='MESH' and not o.hide_render]
for ob in objects:
    entity=ob.name.split('_')[0]
    x,y,w,h=layout['entities'][entity]
    source=ob.data.uv_layers['uv0']
    atlas=ob.data.uv_layers.new(name='native_atlas')
    for src,dest in zip(source.data,atlas.data):
        u,v=src.uv
        dest.uv=((x+u*w)/width,1-(y+(1-v)*h)/height)
    ob.data.uv_layers.active=atlas;atlas.active_render=True
materials=list({m for o in objects for m in o.data.materials})
scene=bpy.context.scene;scene.render.engine='CYCLES';scene.cycles.samples=1
scene.render.bake.use_clear=True;scene.render.bake.margin=3
bpy.ops.object.select_all(action='DESELECT')
for ob in objects:ob.select_set(True)
bpy.context.view_layer.objects.active=objects[0]
dest=output/'textures';dest.mkdir(exist_ok=True)
channels=[('color','Bake_Color+AO',True),('alpha','Bake_Transparency',False),
          ('metal','Bake_Metalness',False),('rough','Bake_Roughness',False),
          ('emissive','Bake_Emission',True)]
for filename,socket,color in channels:
    image=bpy.data.images.new('NativeBake_'+filename,width=width,height=height,alpha=True)
    image.colorspace_settings.name='sRGB' if color else 'Non-Color'
    for mat in materials:
        nt=mat.node_tree;gear=nt.nodes['D2 PlayerGear Shader']
        emit=nt.nodes.get('NativeBakeEmission') or nt.nodes.new('ShaderNodeEmission');emit.name='NativeBakeEmission'
        nt.links.new(gear.outputs[socket],emit.inputs['Color'])
        out=next(n for n in nt.nodes if n.type=='OUTPUT_MATERIAL')
        nt.links.new(emit.outputs[0],out.inputs['Surface'])
        node=nt.nodes.get('NativeBakeTarget') or nt.nodes.new('ShaderNodeTexImage');node.name='NativeBakeTarget'
        node.image=image;nt.nodes.active=node
    bpy.ops.object.bake(type='EMIT')
    image.filepath_raw=str(dest/f'mountaintop_baked_{filename}.png');image.file_format='PNG';image.save()
    bpy.data.images.remove(image)
    print('BAKED',filename,flush=True)
report=json.loads((output.parent/'review/material_review.json').read_text())
report.update(baked_channels=[c[0] for c in channels],size=[width,height],material_complete=False)
(output/'bake_report.json').write_text(json.dumps(report,indent=2))
