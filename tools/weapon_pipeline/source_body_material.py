"""Verified procedural and PlayerGear forward programs; no weapon-ID dispatch."""
from pathlib import Path
from source_motion import sha,read
from reticle_material import decode,evaluate,vector
from shared_textures import import_texture
from source_emissive_mask import RIGID
from source_lens_runtime import VERTEX

PROGRAMS={
 'f0ebde75ed4de6df0fdc44d5016a415e5ddc3cb471594debb6dd4a488f74b59b':(VERTEX,18,'d2_body_band_depth_v1',17),
 '9e29a2a5c129c9179a6cc2127de96bc141efc3881bd8d932fdd86322d64b9451':(VERTEX,16,'d2_body_band_v1',15),
 '1cdd84ddf8008ad629a17c1483928456258cccfe9a59048cc54d104b3a5ceec0':(RIGID,10,'d2_body_gear_add_v1',9),
 '5edd1395270b6ca0dd247b46e0e814a92a79f579f464be4928c11d65d59de965':(RIGID,24,'d2_body_gear_depth_v1',23),
}


def compile_layer(root,chart,material,folder,shared,bones,uv):
    tag=material['material'];pixel=sha((folder/f'{tag}_Pixel.bin').read_bytes())
    if pixel not in PROGRAMS:return None
    expected,length,program,gain=PROGRAMS[pixel];vertex=sha((folder/f'{tag}_Vertex.bin').read_bytes())
    if vertex!=expected:raise ValueError('Unsupported body vertex program')
    state=material['render_states']
    if not state['blend_enabled'] or any(state['blend']['BlendDesc'][0][k]!=v for k,v in dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,DestinationAlphaBlend=6,AlphaBlendOperation=1,RenderTargetWriteMask=15).items()):
        raise ValueError('Unsupported body blend')
    stage=material['stages']['Pixel'];cb=[vector(v) for v in stage['cbuffer']];vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    if vm['status']!='decoded' or len(cb)!=length or str(gain) not in vm['outputs']:raise ValueError('Unsupported body parameter layout')
    keys={v['key'] for v in vm['inputs'] if v['kind']=='object_channel'}
    # These source keys remain explicit gaps: do not invent firing/heat mappings.
    if keys-{'F273304A','5F2736D7','271D5FA3'}:raise ValueError('Unverified body channel layout')
    inputs={k:[0.]*4 for k in keys};cb[gain]=evaluate(vm['outputs'][str(gain)]['expression'],inputs)
    root=Path(root);source=root/'source/textures';extra={}
    from source_object_channels import ammo_constants
    ammo,channel_evidence=ammo_constants(root,keys,vm['outputs'][str(gain)]['expression'])
    if 'gear' in program:
        from source_gear_forward import bake
        mask=import_texture(bake(root,chart),shared)
        extra['gstack']=import_texture(source/f"{chart['entity']}_gstack.png",shared)
    else:mask=import_texture(source/f"{chart['entity']}_albedo.png",shared) # bound but not sampled
    if not bones:raise ValueError('Body surface has no runtime mesh')
    layer=dict(program=program,material=tag,bones=bones,uv_transform=uv,cbuffer=cb,
        ads_gain=[1.]*1001,dynamic_constants={},mask=mask,mask_srgb=True,faces=[],cube_srgb=False,
        model_units_per_metre=read(root/'converted/first_person/rig.json')['units_per_metre'],**extra)
    if ammo:layer['rounds_loaded_constants']={str(gain):ammo}
    proof=dict(material=tag,pixel_sha256=pixel,vertex_sha256=vertex,tfx=vm,
        adapter=dict(exposure=1,ambient=1,fog_visibility=1,neutral_object_inputs={k:v for k,v in inputs.items() if k not in {e['channel'] for e in channel_evidence}},
                     scene_depth='MC nearest opaque surface: world and hand depth reconstructed with their own projection matrices'),
        object_channel_bindings=channel_evidence,
        unresolved_object_channels=sorted(keys-{e['channel'] for e in channel_evidence}),
        unresolved_object_program={str(gain):vm['outputs'][str(gain)]['expression']},native_runtime_complete=False)
    return layer,proof
