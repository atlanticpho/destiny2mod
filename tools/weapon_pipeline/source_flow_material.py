"""Native two-noise flowing gear emissive program. Match shader bytes, not guns."""
from pathlib import Path
from source_motion import sha
from reticle_material import decode, evaluate, vector
from shared_textures import import_texture
from source_emissive_mask import RIGID

PIXEL='b3d76e9defa2a411655aa0e69758e3611c3a74194f3e6046cabad25bf049fc5b'
TIME_OUTPUTS={'17','22','25','35'}

def compile_layer(root, chart, material, folder, shared, bones, uv):
    tag=material['material'];pixel=sha((folder/f'{tag}_Pixel.bin').read_bytes())
    if pixel!=PIXEL:return None
    vertex=sha((folder/f'{tag}_Vertex.bin').read_bytes())
    if vertex!=RIGID:raise ValueError('Unsupported flow vertex shader')
    state=material['render_states']
    if not state['blend_enabled'] or any(state['blend']['BlendDesc'][0][k]!=v for k,v in
        dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,DestinationAlphaBlend=6,AlphaBlendOperation=1,RenderTargetWriteMask=15).items()):
        raise ValueError('Unsupported flow blend')
    stage=material['stages']['Pixel'];cb=[vector(v) for v in stage['cbuffer']]
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    if vm['status']!='decoded' or len(cb)!=42 or set(vm['outputs'])!=TIME_OUTPUTS|{'39','41'}:
        raise ValueError('Unsupported flow parameters')
    expected={('float',1,1),('object_channel','5F2736D7'),('object_channel','79FD498A')}
    actual={(v['kind'],v['key']) if v['kind']=='object_channel' else (v['kind'],v['extern'],v['index']) for v in vm['inputs']}
    if actual!=expected:raise ValueError('Unverified flow input')
    expressions={k:vm['outputs'][k]['expression'] for k in TIME_OUTPUTS}
    def validate(e):
        if e['op']=='input' and (e.get('kind'),e.get('extern'),e.get('index'))!=('float',1,1):raise ValueError('Non-time flow input')
        if e['op'] not in {'constant','input','multiply','subtract','saturate','fract','wander','merge'}:raise ValueError('Unsupported time operator')
        for arg in e.get('args',[]):validate(arg)
        if 'arg' in e:validate(e['arg'])
    for e in expressions.values():validate(e)
    curves={k:[evaluate(vm['outputs'][k]['expression'],{'79FD498A':[i/1000]*4,'5F2736D7':[0.]*4}) for i in range(1001)] for k in ('39','41')}
    tex={t['slot']:t for t in stage['textures']};flow=[]
    samplers={s['index']:s for s in stage.get('samplers',[])}
    bindings={b['encoded_target']-32:b['expression']['index'] for b in vm['bindings'] if b['kind']=='sampler' and b['expression']['op']=='sampler'}
    wraps=[]
    for sampler_slot in (1,1,4):
        desc=samplers[bindings[sampler_slot]]
        if desc['address_u'] not in (1,3) or desc['address_v'] not in (1,3) or desc['filter'] not in (21,85):raise ValueError('Unsupported flow sampler')
        wraps.append([desc['address_u']==1,desc['address_v']==1])
    for slot in (26,27,28):
        t=tex[slot]
        if t['dimension']!='D2':raise ValueError('Invalid flow texture')
        flow.append(import_texture(t['file'],shared))
    entity=chart['entity'];source=Path(root)/'source/textures'
    if not bones:raise ValueError('Flow surface missing mesh')
    layer=dict(program='d2_gear_flow_v1',material=tag,bones=bones,uv_transform=uv,cbuffer=cb,
        ads_gain=[1.]*1001,dynamic_constants=curves,time_constants=expressions,
        mask=import_texture(source/f'{entity}_albedo.png',shared),mask_srgb=True,
        gstack=import_texture(source/f'{entity}_gstack.png',shared),faces=[],cube_srgb=False,
        flow_textures=flow,flow_srgb=[tex[i]['srgb'] for i in (26,27,28)],flow_wrap=wraps)
    proof=dict(material=tag,pixel_sha256=pixel,vertex_sha256=vertex,tfx=vm,
        adapter=dict(frame_1_1='Charm Externs.GetExternFloat(Frame,4) = CurrentTime; MC level game-time seconds replaces native epoch',
                     neutral_object_inputs={'5F2736D7':0},exposure=1,ambient=1,fog_visibility=1,
                     flow_sampler='source per-axis address modes; bilinear mip zero, native mip bias/anisotropy omitted'),
        sampler_bindings=bindings,samplers=samplers,native_runtime_complete=False)
    return layer,proof
