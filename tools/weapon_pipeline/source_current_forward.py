"""Bind cataloged current forward PS to source meshes and material inputs."""
import copy,re
from pathlib import Path
from source_motion import read,sha
from reticle_material import decode,vector
from source_material_inputs import compile_outputs
from source_gear_pattern import mask_sampler,body_view_adapter
from shared_textures import import_texture

def compile_layer(root,chart,material,folder,shared,bones,uv,reference,geo,rig):
    root=Path(root);tag=material['material'];pixel=sha((folder/f'{tag}_Pixel.bin').read_bytes())
    catalog=read(Path(__file__).with_name('current_forward_programs.json'))
    if pixel not in catalog:return None
    spec=catalog[pixel];vertex=sha((folder/f'{tag}_Vertex.bin').read_bytes())
    if vertex!=spec['vertex_sha256']:raise ValueError('Current forward vertex identity differs')
    blend=material['render_states']
    if not blend['blend_enabled'] or any(blend['blend']['BlendDesc'][0][k]!=v for k,v in dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,DestinationAlphaBlend=6,AlphaBlendOperation=1,RenderTargetWriteMask=15).items()):raise ValueError('Current forward blend differs')
    stage=material['stages']['Pixel'];cb=[vector(v)for v in stage['cbuffer']]
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']));original=copy.deepcopy(vm);neutral=[]
    # These are D2 scene-only uniforms. They have no MC producer.
    def scene(e):
        e=copy.deepcopy(e)
        if e.get('op')=='input'and ((e.get('kind')=='global_channel'and e.get('key')=='7')or(e.get('kind')=='vec4'and e.get('extern')==1 and e.get('index')==26)):
            neutral.append(e);return dict(op='constant',value=[0.]*4)
        if 'args'in e:e['args']=[scene(a)for a in e['args']]
        if 'arg'in e:e['arg']=scene(e['arg'])
        return e
    for o in vm.get('outputs',{}).values():o['expression']=scene(o['expression'])
    vm['inputs']=[i for i in vm['inputs']if not((i['kind']=='global_channel'and i['key']=='7')or(i['kind']=='vec4'and i.get('extern')==1 and i.get('index')==26))]
    from source_object_channels import load,lower_render_inputs,RENDER_BINDINGS
    graphs=load(root);aliases={}
    def live(e):
        e=copy.deepcopy(e)
        if e.get('op')=='input':
            if e.get('kind')=='object_channel':
                key=e['key']
                if key in RENDER_BINDINGS|{'32CC5402'}:return e
                if key=='6A1C27EE':
                    # Same explicit actual-held policy used by existing source
                    # materials; zero would discard the whole cold reticle.
                    return dict(op='input',kind='object_channel',key='MC_CURRENT_HELD')
                if key in ('CD887E17','03961246','FAA7B860'):
                    # Explicit MC thermal-meter adapter. Source material curves
                    # retain their .85/.90 thresholds; native getter unproven.
                    return dict(op='input',kind='object_channel',key={
                        'CD887E17':'MC_RENEGADES_HEAT','03961246':'MC_RENEGADES_OVERHEATED',
                        'FAA7B860':'MC_RENEGADES_VENTING'}[key])
                owners=[g for g in graphs if key in g['channels']]
                if len(owners)==1:
                    try:
                        lowered,proof=lower_render_inputs(owners[0],key)
                        aliases[key]=proof;return lowered
                    except (KeyError,ValueError):pass
                if key=='49FCE899':
                    from source_world_effects import DAMAGE_CHANNEL
                    return dict(op='constant',value=[DAMAGE_CHANNEL[read(root/'api_inventory.json')['element']]]*4)
                neutral.append(e);return dict(op='constant',value=[0.]*4)
            if e.get('kind')=='float'and e.get('extern')==1:
                if e.get('index')in(0,1):return e
                if e.get('index')==8:return dict(op='constant',value=[0.]*4)
            if e.get('kind')=='global_channel'and e.get('key')=='25':return dict(op='constant',value=[0.]*4)
            raise ValueError('Current material unbound input '+str(e))
        if 'args'in e:e['args']=[live(a)for a in e['args']]
        if 'arg'in e:e['arg']=live(e['arg'])
        return e
    # Keep collapsed bands in the IEEE evaluator; a zero-width source band has
    # an infinite slope. Baking a Python LUT or adding epsilon changes its shape.
    curves={};objects={};times={k:live(o['expression'])for k,o in vm['outputs'].items()}
    if len(cb)>51:raise ValueError('Current forward constant buffer too long')
    entity=chart['entity'];plate=root/'source/textures'
    textures={i['slot']:i['resource']for i in reference.get('inputs',[])if i['stage']=='Pixel'}
    refs=[];srgb=[];wraps=[];lods=[];samplers=[]
    baked={}
    if spec.get('static_screen_dye'):
        from source_gear_forward import bake
        color,tint=bake(root,chart,screen_composite=True)
        baked={4:color,5:tint}
    for slot,sampler in spec['samples']:
        if slot in baked:
            ref=import_texture(baked[slot],shared);is_srgb=True
        elif slot in(0,1,2):
            kind=('albedo','normal','gstack')[slot];ref=import_texture(plate/f'{entity}_{kind}.png',shared);is_srgb=slot==0
        else:
            t=textures[slot]
            if t['dimension']!='D2':raise ValueError('Current forward texture is not 2D')
            ref=t['image'];is_srgb=t['srgb']
        wrap,lod,evidence=mask_sampler(stage,original,sampler,ref,allow_anisotropic=True)
        refs.append(ref);srgb.append(is_srgb);wraps.append(wrap);lods.append(lod);samplers.append(evidence)
    fallback=import_texture(plate/f'{entity}_albedo.png',shared)
    layer=dict(program='d2_lens_gear_pattern_v1',gear_variant=spec['variant'],material=tag,bones=bones,
        uv_transform=uv,cbuffer=cb+[[0.]*4 for _ in range(51-len(cb))],ads_gain=[1.]*1001,
        dynamic_constants=curves,time_constants=times,object_constants=objects,
        mask=fallback,mask_srgb=True,normal=fallback,gstack=fallback,tangent=[1,0,0,1],faces=[],cube_srgb=False,
        pattern_textures=refs,pattern_srgb=srgb,pattern_wraps=wraps,pattern_lods=lods)
    vs=(folder/f'{tag}_Vertex.hlsl').read_text();vertex_proof={}
    if 'TEXCOORD8' in vs:
        from source_vertex_deform import inspect,map_mesh
        from convert import split_tiled_uv,rigid_bones
        vertex_proof=inspect(root,chart,material)
        raw=read(root/'source/models'/f'{entity}.json');raw=raw if isinstance(raw,list)else[raw]
        part=next(p for p in raw if p['index']==chart['part']['index'])
        part=split_tiled_uv(dict(part,colours=vertex_proof['source_colours']),rigid_bones(part,{b['index']for b in rig['source']}))
        layer['source_vertex_colors']=True
        layer['tangents']={b['name']:map_mesh(part,b,rig['units_per_metre'],uv)['colours']for b in geo['bones']if b['name']in bones}
    proof=dict(material=tag,pixel_sha256=pixel,vertex_sha256=vertex,variant=spec['variant'],tfx=original,samplers=samplers,material_parameters_prebound=True,render_aliases=aliases,
        adapter=dict(exposure=1,ambient=[1,1,1],atmosphere=1,screen_visibility=1,neutral_object_inputs=neutral,
        original_vertex_program='MC source-pose skinning; source colour stream; dynamic vertex deformation is not yet reproduced',
        plate_sampling='composed source plate level zero; material mask mip chains preserved',thermal_meter='MC heat fraction supplies CD887E17; material consumer thresholds preserved, native engine getter not decoded',equipped_visibility='MC_CURRENT_HELD supplies 6A1C27EE from actual held instance or item preview; native producer not claimed'),vertex_stream=vertex_proof,native_runtime_complete=False)
    if baked:proof['static_screen_dye']=dict(owned_uv1_and_colour_slot=True,files=[dict(path=str(p),sha256=sha(p.read_bytes()))for p in baked.values()],boundary='Static default source dye/detail preintegrated into 8-bit plate textures; source final HDR overlay and screen pattern remain live; source filtering order is approximated at plate texel resolution')
    part=next(b for b in geo['bones']if b['name']in bones)
    body=body_view_adapter(root,chart,dict(render_stage=chart['part']['render_stage'],source_part=part.get('source_part',{})),layer)
    if body:layer['body_views']=True;proof['body_view_adapter']=body
    return layer,proof
