"""Original transparent optic programs with original typed/plate mip inputs."""
from pathlib import Path
import copy
from source_motion import read,sha
from reticle_material import decode,vector
from source_material_inputs import compile_outputs
from source_entity_plate_mips import reference as plate_reference
from source_gear_pattern import mask_sampler

PIXEL='934d14d961273018dfd436467da68ea83b40fed14d126c658ee5d11a9dfefb0f'
VERTEX='b01c79b15dd57b2684c7494fd62d1a6a1dee90c301049baa01435d9e46484c2f'

def compile_layer(root,chart,material,folder,shared,bones,uv,reference,geo,*,allow_unverified_probe=False):
    tag=material['material'];pixel=sha((folder/f'{tag}_Pixel.bin').read_bytes())
    if pixel!=PIXEL:return None
    # Unmodified original PS admitted by check_trinity_pulse_gpu (30 cases).
    if sha((folder/f'{tag}_Vertex.bin').read_bytes())!=VERTEX:raise ValueError('Changed native transparent rigid skin VS')
    stage=material['stages']['Pixel'];cb=[vector(c) for c in stage['cbuffer']]
    if len(cb)!=15:raise ValueError('Changed native transparent pulse constant layout')
    state=material['render_states'];blend=state['blend']['BlendDesc'][0]
    if not state['blend_enabled'] or any(blend[k]!=v for k,v in dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,DestinationAlphaBlend=6,AlphaBlendOperation=1,RenderTargetWriteMask=15).items()):
        raise ValueError('Changed original transparent pulse blend')
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    from source_world_effects import DAMAGE_CHANNEL
    damage=DAMAGE_CHANNEL[read(root/'api_inventory.json')['element']]
    def element(e):
        if e.get('op')=='input'and e.get('kind')=='object_channel'and e.get('key')=='49FCE899':return dict(op='constant',value=[damage]*4)
        return {k:element(v)if k=='arg'else[element(x)for x in v]if k=='args'else v for k,v in e.items()}
    compiled=copy.deepcopy(vm)
    for value in compiled['outputs'].values():value['expression']=element(value['expression'])
    curves,times,objects,neutral=compile_outputs(compiled,cb)
    neutral=[i for i in neutral if i.get('key')!='49FCE899']
    textures={x['slot']:x['resource']for x in reference['inputs']if x['stage']=='Pixel'}
    if textures[26]['dimension']!='D2':raise ValueError('Native transparent pulse noise must be 2D')
    plate,plate_proof=plate_reference(root,chart['entity'],'GStackPlate',shared)
    wrap,lod,plate_sampler=mask_sampler(stage,vm,1,plate,allow_anisotropic=True)
    noise=textures[26]['image']
    bindings=[x['expression']['index']for x in vm['bindings']if x['kind']=='sampler'and x['encoded_target']==34]
    if len(bindings)!=1:raise ValueError('Missing native transparent pulse sampler binding')
    descriptor=next(x for x in stage['samplers']if x['index']==bindings[0])
    if descriptor['filter']!=21 or any(descriptor['address_'+axis]!=4 for axis in ('u','v','w')) or any(descriptor['border_color']):
        raise ValueError('Changed native transparent pulse linear/zero-border sampler')
    noise_lod=[descriptor['mip_bias'],descriptor['min_lod'],min(descriptor['max_lod'],len(noise['mips'])-1),1]
    layer=dict(program='d2_lens_gear_pattern_v1',gear_variant=53,material=tag,bones=bones,uv_transform=uv,
        cbuffer=cb+[[0.]*4 for _ in range(51-len(cb))],ads_gain=[1.]*1001,
        dynamic_constants=curves,time_constants=times,object_constants=objects,mask=plate,mask_srgb=False,
        mask_lod=lod,mask_anisotropy=plate_sampler['descriptor']['max_anisotropy'],pattern_wrap=wrap,
        flow_textures=[noise],flow_srgb=[textures[26]['srgb']],flow_border=[True,False,False],flow_wrap=[[False,False]],flow_lod=[noise_lod,[0,0,0,0],[0,0,0,0]],
        tangent=[1,0,0,1],faces=[],cube_srgb=False)
    proof=dict(material=tag,variant=53,pixel_sha256=pixel,vertex_sha256=VERTEX,tfx=vm,
        source_plate=plate_proof,samplers=dict(plate=plate_sampler,noise=descriptor),
        adapter=dict(scene_visibility=1,exposure=1,ambient=[1,1,1],native_frame_1_8=0,
            neutral_object_inputs=neutral,element_channel={'49FCE899':damage},element_mapping='Explicit MC weapon palette adapter; native attribute dispatch unresolved',vertex='Original rigid skin/UV0 already converted; no authored vertex displacement'),native_runtime_complete=False)
    return layer,proof
