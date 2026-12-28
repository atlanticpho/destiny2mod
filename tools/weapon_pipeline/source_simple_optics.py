"""Exact forward equations admitted by source program identity, not weapon ID."""
from pathlib import Path
from source_motion import sha,read
from reticle_material import decode,vector
from source_material_inputs import compile_outputs
from source_gear_pattern import mask_sampler,body_view_adapter
from shared_textures import import_texture
from source_lens_assets import FACES

RIGID='751225b24009dbd19cdc791645afb78130ea227acbe222ec5137e2beed021942'
SIMPLE='22a6592c3d9bfc96ef6f2aa19a0aa148fe1a77e46429bf1bf79410baa06e3198'
PROGRAMS={
 '727d28358b75a4795497dfb212fbd9fe432913347fc1b871468dbf5aca431fd7':(40,15,'7eb9932e1f8252e9c3a53b5b67231b4ee6b90ab96028195ebd96a6c15c6d8b18'),
 '408d6fefe27c6c06097fee2701e4ce43c3e634b7bdc1d9533fe87f32d46c53c6':(41,16,RIGID),
 '2d161242007cfd671220c41cd10f497dc37778e5380c1921005f47ec7fe8d5c4':(42,13,RIGID),
 '4fbe6d15550f110ff222f648ab74c1f7ad84b5622a5266ee9b35837c33ed3e05':(43,15,SIMPLE),
 '93cfd22de2a1b7f315399a5e7812a9895f95ea20aa94b6fbb67c685c13d6a14a':(44,45,SIMPLE),
 '3cd25298866fd3828c6b8740298dd281cccded6b03c3aac0e26d680415f6ef6b':(45,45,SIMPLE),
 'c00e77aae00c82e63f5a7e862708a25b7abe9081aa425d2772be7d9bcf8e83f8':(48,29,'df23c818fa5d6f2c55d378a99c6a3d1eebc27a2bdebd3786729213c9dc6b173a'),
}

def compile_layer(root,chart,material,folder,shared,bones,uv,reference,geo):
    tag=material['material'];pixel=sha((folder/f'{tag}_Pixel.bin').read_bytes())
    if pixel not in PROGRAMS:return None
    variant,length,expected=PROGRAMS[pixel];vertex=sha((folder/f'{tag}_Vertex.bin').read_bytes())
    if vertex!=expected:raise ValueError('Unverified simple optical vertex program')
    state=material['render_states'];blend=state['blend']['BlendDesc'][0]
    if not state['blend_enabled'] or any(blend[k]!=v for k,v in dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,DestinationAlphaBlend=6,AlphaBlendOperation=1,RenderTargetWriteMask=15).items()):
        raise ValueError('Unverified simple optical blend')
    stage=material['stages']['Pixel'];cb=[vector(v) for v in stage['cbuffer']]
    if len(cb)!=length:raise ValueError('Changed simple optical constant layout')
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    curves,times,objects,neutral=compile_outputs(vm,cb)
    if not bones:raise ValueError('Simple optical geometry missing')
    textures={i['slot']:i['resource'] for i in reference.get('inputs',[]) if i['stage']=='Pixel'}
    plate=Path(root)/'source/textures';entity=chart['entity']
    layer=dict(program='d2_lens_gear_pattern_v1',gear_variant=variant,material=tag,bones=bones,
        uv_transform=uv,cbuffer=cb+[[0.]*4 for _ in range(51-length)],ads_gain=[1.]*1001,
        dynamic_constants=curves,time_constants=times,object_constants=objects,
        mask=import_texture(plate/f'{entity}_albedo.png',shared),mask_srgb=True,
        normal=import_texture(plate/f'{entity}_normal.png',shared),gstack=import_texture(plate/f'{entity}_gstack.png',shared),
        tangent=[1,0,0,1],faces=[],cube_srgb=False)
    sampler_proof={}
    if variant==40:
        cube=textures[4]
        if cube['dimension']!='CUBE':raise ValueError('Native optical environment must be cube')
        layer.update(faces=[cube['faces'][f] for f in FACES],cube_srgb=cube['srgb'])
        _,layer['cube_lod'],sampler_proof['cube']=mask_sampler(stage,vm,3,layer['faces'][0])
        # This VS gates geometry by CB3.x; the source constant is not a new
        # authored visibility curve. Do not accept an inactive source part.
        if vector(material['stages']['Vertex']['cbuffer'][3])[0]<=0:raise ValueError('Native simple cube vertex visibility inactive')
    if variant in (43,48):
        if any(textures[s]['dimension']!='D2' for s in (4,5)):raise ValueError('Native two-mask program needs two 2D inputs')
        layer.update(mask=textures[4]['image'],mask_srgb=textures[4]['srgb'],gstack=textures[5]['image'],gstack_srgb=textures[5]['srgb'])
        for field in ('mask','gstack'):
            wrap,lod,evidence=mask_sampler(stage,vm,3,layer[field],allow_anisotropic=True)
            if variant==48 and evidence['descriptor']['filter']!=21:raise ValueError('Bow dependent sampler needs verified native MIN_MAG_MIP_LINEAR')
            layer[field+'_lod']=lod;sampler_proof[field]=evidence
            if field=='mask':layer['pattern_wrap']=wrap
            elif wrap!=layer['pattern_wrap']:raise ValueError('Independent mask wraps not supported')
    if variant==48:
        from reticle_material import evaluate
        vertex_stage=material['stages']['Vertex'];vertex_vm=decode(dict(vertex_stage,tfx_bytecode=vertex_stage['bytecode']))
        if (vertex_vm['status']!='decoded' or set(vertex_vm['outputs'])!={'0'}
                or vertex_vm['inputs']!=[dict(kind='object_channel',key='D9ED22AC',name=None)]):
            raise ValueError('Unverified native source-axis vertex translation')
        value=evaluate(vertex_vm['outputs']['0']['expression'],{'D9ED22AC':[0.]*4})
        if value[0]!=0:raise ValueError('Native vertex neutral is not identity')
        sampler_proof['vertex']=dict(tfx=vertex_vm,neutral_axis_translation=value[0],
            adapter='Original source X translation evaluates to zero at the explicitly unbound D9ED22AC neutral; native live vertex producer remains unresolved')
    if variant in (44,45):
        slots=(4,5,6,7,8,9,26)
        if any(textures[s]['dimension']!='D2' for s in slots):raise ValueError('Native layered-flow requires seven 2D inputs')
        layer['pattern_textures']=[textures[s]['image'] for s in slots]
        layer['pattern_srgb']=[textures[s]['srgb'] for s in slots]
        layer['pattern_wraps']=[];layer['pattern_lods']=[]
        for slot in slots:
            wrap,lod,evidence=mask_sampler(stage,vm,4 if slot==6 else 5 if slot==7 else 3,textures[slot]['image'])
            layer['pattern_wraps'].append(wrap);layer['pattern_lods'].append(lod);sampler_proof[str(slot)]=evidence
    proof=dict(material=tag,pixel_sha256=pixel,vertex_sha256=vertex,tfx=vm,variant=variant,
        adapter=dict(exposure=1,ambient=[1,1,1],atmosphere=1,screen_visibility=1,
          neutral_object_inputs=neutral,plate_mips='legacy plate level zero for entity inputs; typed material inputs retain source mip chain'),samplers=sampler_proof,native_runtime_complete=False)
    part=next(b for b in geo['bones'] if b['name'] in bones)
    body=body_view_adapter(Path(root),chart,dict(render_stage=chart['part']['render_stage'],source_part=part.get('source_part',{})),layer)
    if body:layer['body_views']=True;proof['body_view_adapter']=body
    return layer,proof
