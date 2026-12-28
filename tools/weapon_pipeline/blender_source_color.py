"""Bytecode-identified PlayerGear albedo and emissive reconstruction.

The generic Blender library also adds AO/iridescence/extra diffuse to its bake
socket. Those are not o0.rgb in this program. Use bytecode identity, not a gun ID.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib,json,re
from pathlib import Path

from source_dye_recipes import PIXEL, PROGRAMS
from source_texture_free_surface import PROGRAMS as TEXTURE_FREE_COLOR_PROGRAMS, cold_surface
from source_partial_gear_color import source_surface_recipe


def require_color_inputs(source,record):
    """Admit an owned uniform recipe before any entity texture is copied."""
    source=_project_path(Path(source));tag=record['part']['material']
    path=source/'materials'/f'{tag}_Pixel.bin'
    pixel=hashlib.sha256(path.read_bytes()).hexdigest() if path.exists() else None
    if pixel in PROGRAMS:return pixel
    if source_surface_recipe(source,record) is not None:return pixel
    hlsl=source/'materials'/f'{tag}_Pixel.hlsl'
    text=hlsl.read_text(encoding='utf-8-sig') if hlsl.exists() else None
    texture_free=text is not None and not re.search(r'register\s*\(\s*[ts]\d+\s*\)|\.(?:Sample\w*|Load|Gather\w*)\s*\(',text)
    if pixel in TEXTURE_FREE_COLOR_PROGRAMS:
        cold_surface(source,record)
        return pixel
    if texture_free:
        raise ValueError(f"{record['key']}/{tag}: source Pixel program does not read textures; its own surface exporter is required. Refusing unrelated entity albedo/normal/gstack atlas copies")
    return pixel


def build(source,record,mat):
    import bpy
    pixel=require_color_inputs(source,record)
    if source_surface_recipe(source,record) is not None:
        raise ValueError('Owned source UV surfaces must use their CPU material baker, never a Gear material')
    if pixel in TEXTURE_FREE_COLOR_PROGRAMS:
        surface=record.get('cold_surface') or cold_surface(source,record)
        nt=mat.node_tree
        channels={}
        for name in ('color','native_color','alpha','metal','rough','emission','normal'):
            value=surface['channels'][name]
            if isinstance(value,(list,tuple)):
                node=nt.nodes.new('ShaderNodeRGB');node.outputs[0].default_value=(*value,1)
            else:
                node=nt.nodes.new('ShaderNodeValue');node.outputs[0].default_value=value
            node.name='SourceCold_'+name;channels[name]=node.outputs[0]
        return dict(color=channels['color'],native_color=channels['native_color'],emission=channels['emission'],
                    surface_channels=channels,uniform_surface=surface,pixel=pixel,recipe=surface['recipe'],
                    preset_color=None,dynamic_emission_unbaked=bool(surface['recipe'].get('mc_live_outputs')))
    recipe=PROGRAMS.get(pixel)
    if recipe is None:return None
    rows=json.loads((_project_path(Path(source))/'dyes.json').read_text(encoding='utf-8-sig'))
    from source_dye_order import ordered
    rows=ordered(rows)
    nt=mat.node_tree
    def node(typ):return nt.nodes.new(typ)
    def connect(value,socket):
        if isinstance(value,bpy.types.NodeSocket):nt.links.new(value,socket)
        else:socket.default_value=(value,)*3 if isinstance(value,(int,float)) and socket.type=='VECTOR' else value
    def math(op,*args):
        n=node('ShaderNodeMath');n.operation=op
        for i,v in enumerate(args):connect(v,n.inputs[i])
        return n.outputs[0]
    def vec(op,*args):
        n=node('ShaderNodeVectorMath');n.operation=op
        for i,v in enumerate(args):connect(v,n.inputs[i])
        return n.outputs[0]
    def clamp(v):return math('MINIMUM',1,math('MAXIMUM',0,v))
    def sat(v):return vec('MINIMUM',(1,1,1),vec('MAXIMUM',(0,0,0),v))
    def mix(a,b,f):return vec('ADD',a,vec('MULTIPLY',vec('SUBTRACT',b,a),f))
    def overlay(a,b):return sat(vec('ADD',vec('MULTIPLY',a,sat(vec('MULTIPLY',b,(4,4,4)))),sat(vec('SUBTRACT',b,(.25,.25,.25)))))
    albedo=nt.nodes['Diffuse Texture'].outputs['Color'];gs=nt.nodes['Gstack Texture'];alpha=gs.outputs['Alpha']
    uv=node('ShaderNodeUVMap');uv.uv_map='uv1'
    if recipe['dye_selection']=='texture':
        image=node('ShaderNodeTexImage');image.image=bpy.data.images.load(str(_project_path(Path(source))/'textures'/f"{record['entity']}_dyemap.png"),check_existing=True)
        image.image.colorspace_settings.name='Non-Color';image.image.alpha_mode='CHANNEL_PACKED';image.extension='REPEAT'
        uv0=node('ShaderNodeUVMap');uv0.uv_map='uv0';nt.links.new(uv0.outputs[0],image.inputs['Vector'])
        sep=node('ShaderNodeSeparateXYZ');nt.links.new(image.outputs['Color'],sep.inputs[0])
        # Original PS first repairs B when G-B < 1.2/255. Consequently (0,0,1)
        # is slot 0, whereas pair 4 is encoded by G=B=1. This is independent of
        # the derivative edge step and must run before selecting paired dyes.
        repair_blue=math('LESS_THAN',math('SUBTRACT',sep.outputs[1],sep.outputs[2]),.00470588217)
        blue=math('ADD',math('MULTIPLY',sep.outputs[1],repair_blue),math('MULTIPLY',sep.outputs[2],math('SUBTRACT',1,repair_blue)))
        # R >= .5 selects the secondary tint. Pixel derivative edge reconstruction
        # is view-dependent and intentionally not baked into a fixed atlas.
        steps=[math('GREATER_THAN',s,.4999999) for s in (sep.outputs[0],sep.outputs[1],blue)]
        pair=math('ADD',math('MULTIPLY',4,steps[2]),math('MULTIPLY',math('MULTIPLY',2,steps[1]),math('SUBTRACT',1,steps[2])))
        slot_value=math('ADD',pair,steps[0]);weights=[math('COMPARE',slot_value,i,.01) for i in range(6)]
    elif recipe['dye_selection']=='vertex':
        attr=node('ShaderNodeAttribute');attr.attribute_name='slots';sep=node('ShaderNodeSeparateXYZ');nt.links.new(attr.outputs['Color'],sep.inputs[0])
        weights=[math('COMPARE',sep.outputs[0 if i<3 else 1],.333*((i%3)+1),.02) for i in range(6)]
    else:raise ValueError('Unverified native dye selection')
    preset_color=None
    if recipe['dye_selection']=='texture':
        preset_color=(0,0,0)
        for i,weight in enumerate(weights):
            encoded=[0,0,0];encoded[0 if i<3 else 1]=.333*((i%3)+1)
            preset_color=vec('ADD',preset_color,vec('MULTIPLY',tuple(encoded),weight))
    colors=[];emissive=[]
    emissive_recipe=recipe.get('emission')
    material=next(m for m in json.loads((_project_path(Path(source))/'materials/materials.json').read_text(encoding='utf-8-sig')) if m['material']==record['part']['material'])
    cb=material['stages']['Pixel']['cbuffer']
    gs_channels=node('ShaderNodeSeparateXYZ');nt.links.new(gs.outputs['Color'],gs_channels.inputs[0])
    emissive_mask=clamp(math('MULTIPLY',1.18604648,math('SUBTRACT',gs_channels.outputs[2],.156862751)))
    if emissive_recipe and emissive_recipe.get('mask_power',1)!=1:
        emissive_mask=math('POWER',emissive_mask,emissive_recipe['mask_power'])
    if emissive_recipe and 'multiplier_cb_index' in emissive_recipe:
        emissive_mask=math('MULTIPLY',emissive_mask,cb[emissive_recipe['multiplier_cb_index']][0])
    for slot in range(6):
        row=rows[slot//2];f=row['fields'];pre='Primary' if slot%2==0 else 'Secondary'
        t=f['DetailDiffuseTransform'];image=node('ShaderNodeTexImage')
        image.image=bpy.data.images.load(str(_project_path(Path(source))/'textures'/(row['textures'][0]+'.png')),check_existing=True)
        image.image.colorspace_settings.name='sRGB';image.image.alpha_mode='CHANNEL_PACKED';image.extension='REPEAT'
        nt.links.new(vec('ADD',vec('MULTIPLY',uv.outputs[0],(*t[:2],1)),(*t[2:],0)),image.inputs['Vector'])
        detail=image.outputs['Color']
        def tint(worn):
            base=tuple(f[pre+('WornAlbedoTint' if worn else 'AlbedoTint')][:3])
            weight=max(0,min(1,f[pre+('WornMaterialParameters' if worn else 'MaterialParams')][0]))
            return overlay(mix(base,overlay(base,detail),weight),albedo)
        a,b,c,d=f[pre+'WearRemap']
        wear=clamp(math('MULTIPLY',1.231884,math('SUBTRACT',alpha,.188235298)))
        wear=clamp(math('ADD',a,math('MULTIPLY',b,wear)))
        wear=clamp(math('ADD',c,math('MULTIPLY',d,wear)))
        colors.append(mix(tint(True),tint(False),wear))
        if emissive_recipe and not emissive_recipe.get('dynamic',False) and emissive_recipe['kind']=='dye':
            tint=f[pre+'EmissiveTintColorAndIntensityBias']
            gain=cb[emissive_recipe['cb_index']][0] if tint[3]!=0 else 0
            emissive.append(vec('MULTIPLY',tuple(tint[:3]),math('MULTIPLY',gain,math('MULTIPLY',emissive_mask,wear))))
    result=(0,0,0)
    for slot,color in enumerate(colors):
        # Charm's export encoding of the original integer dye slot (w & 7).
        weight=weights[slot]
        result=vec('ADD',result,vec('MULTIPLY',color,weight))
    active=math('GREATER_THAN',alpha,39.99999/255)
    color=mix(albedo,result,active)
    base_color=color
    emission=None
    if emissive_recipe and not emissive_recipe.get('dynamic',False):
        if emissive_recipe['kind']=='fixed':
            emission=vec('MULTIPLY',tuple(cb[emissive_recipe['cb_index']][:3]),emissive_mask)
        elif emissive_recipe['kind']=='dye':
            emission=(0,0,0)
            for i,e in enumerate(emissive):emission=vec('ADD',emission,vec('MULTIPLY',e,weights[i]))
            emission=vec('MULTIPLY',emission,active)
        else:raise ValueError('Unverified native emission recipe')
        def maximum(v):
            n=node('ShaderNodeSeparateXYZ');connect(v,n.inputs[0]);return math('MAXIMUM',math('MAXIMUM',n.outputs[0],n.outputs[1]),n.outputs[2])
        gain=math('SUBTRACT',1,clamp(math('SUBTRACT',maximum(vec('ADD',color,emission)),1)))
        color=vec('ADD',vec('MULTIPLY',color,gain),emission)
        color=vec('DIVIDE',color,math('MAXIMUM',1,maximum(color)))
        # EYES adds emission separately in Minecraft. Do not put it in the base
        # atlas a second time. Preserve HDR chromaticity in the LDR glow texture.
        emission=vec('DIVIDE',emission,math('MAXIMUM',1,maximum(emission)))
    elif emissive_recipe and emissive_recipe.get('dynamic',False):
        # A changing source cbuffer is not a static dye-library emission. Its
        # original runtime layer must supply this contribution; never substitute
        # the library's unrelated default and report it as decoded source light.
        emission=node('ShaderNodeCombineXYZ').outputs[0]
    return dict(color=base_color,native_color=color,emission=emission,pixel=pixel,recipe=recipe,preset_color=preset_color,
                dynamic_emission_unbaked=bool(emissive_recipe and emissive_recipe.get('dynamic',False)))
