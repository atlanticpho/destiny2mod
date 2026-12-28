"""Explicit display reconstruction for these two supplied exports, in memory only.

Preserve the plated albedo instead of applying the unassigned default dye preset.
Custom effects are not opaque steel: retain a separate transparent/emissive surface.
These adapters approximate the custom shader; they do not decode its bytecode.
"""
import bpy,json
from pathlib import Path

cfg=json.loads(Path(cfg_path).read_text(encoding='utf-8'))
parts={k:v for part in cfg['Parts'].values() for k,v in part['PartMaterials'].items()}
# BYTE_COLOR stores sRGB bytes, but these channels encode numeric dye-slot IDs.
# Preserve raw IDs in a FLOAT_COLOR attribute so Attribute nodes do not gamma-decode them.
for obj in bpy.data.objects:
    if obj.type!='MESH':continue
    attr=obj.data.color_attributes.get('slots')
    if attr and attr.data_type=='BYTE_COLOR':
        values=[tuple(c.color_srgb) for c in attr.data]
        obj.data.color_attributes.remove(attr)
        attr=obj.data.color_attributes.new(name='slots',type='FLOAT_COLOR',domain='CORNER')
        for c,value in zip(attr.data,values):c.color=value
seen=set()
for obj in bpy.data.objects:
    if obj.type!='MESH' or obj.name not in parts:continue
    source=parts[obj.name]
    for slot in obj.material_slots:
        old=slot.material
        if not old:continue
        # Shared imported materials sometimes cover both opaque and special-effect parts.
        key=(old.name,source)
        cache_name='D2Display_'+old.name+'_'+source
        existing=bpy.data.materials.get(cache_name)
        if existing:slot.material=existing;continue
        mat=old.copy();mat.name=cache_name;slot.material=mat;nt=mat.node_tree
        pgs=next((n for n in nt.nodes if n.type=='GROUP' and 'Bake_Color+AO' in n.outputs),None)
        diffuse=next((n for n in nt.nodes if n.type=='TEX_IMAGE' and n.name=='Diffuse Texture'),None)
        out=next((n for n in nt.nodes if n.type=='OUTPUT_MATERIAL'),None)
        bs=nt.nodes.new('ShaderNodeBsdfPrincipled')
        nt.links.new(bs.outputs[0],out.inputs['Surface'])
        if diffuse:
            nt.links.new(diffuse.outputs['Color'],bs.inputs['Base Color'])
        if pgs:
            if cfg.get('MeshName')!='Sunshot':
                nt.links.new(pgs.outputs['Bake_Color+AO'],bs.inputs['Base Color'])
            for output,input in [('Bake_Roughness','Roughness'),('Bake_Metalness','Metallic')]:
                nt.links.new(pgs.outputs[output],bs.inputs[input])
            normal=nt.nodes.new('ShaderNodeNormalMap')
            nt.links.new(pgs.outputs['Bake_Normal Map'],normal.inputs['Color']);nt.links.new(normal.outputs[0],bs.inputs['Normal'])
            nt.links.new(pgs.outputs['Bake_Emission'],bs.inputs['Emission Color'])
        if source=='80CFCC9C':
            # Glass-specific adapter, not the packed albedo alpha channel.
            bs.inputs['Base Color'].default_value=(.08,.16,.19,1)
            bs.inputs['Alpha'].default_value=.18
            bs.inputs['Roughness'].default_value=.12
            bs.inputs['Metallic'].default_value=0
        if source in ('80CF6E3B','80CFCC7E'):
            tint=(1,.13476,.03,1) if source=='80CF6E3B' else (.462077,.7156935,1,1)
            bs.inputs['Base Color'].default_value=tint
            bs.inputs['Emission Color'].default_value=tint
            bs.inputs['Emission Strength'].default_value=1.2
            bs.inputs['Alpha'].default_value=.65
            bs.inputs['Metallic'].default_value=0
            tex=next((n for n in nt.nodes if n.type=='TEX_IMAGE' and n.image and n.image.name.startswith('80D8A3AB')),None)
            if tex:nt.links.new(tex.outputs['Color'],bs.inputs['Alpha'])
        if source in ('80CF6E3B','80D033CC','80D033D0','80D09813'):
            # Animated combustion shells are dormant in the idle class-selection pose.
            bs.inputs['Alpha'].default_value=0
            bs.inputs['Emission Strength'].default_value=0
        # The bake tool prefers named PGS outputs. Hide only those export aliases,
        # retaining PGS internally for normal/roughness/metallic computations.
        if pgs:
            pgs.node_tree=pgs.node_tree.copy()
            for item in list(pgs.node_tree.interface.items_tree):
                if getattr(item,'in_out','')=='OUTPUT' and item.name.startswith('Bake_'):
                    item.name='Source_'+item.name
        bs.name='D2Display_Principled'
        for node in list(nt.nodes):
            if node.type=='BSDF_PRINCIPLED' and node!=bs:nt.nodes.remove(node)
print('[restore] plated albedo, glass and idle effect surfaces reconstructed')
