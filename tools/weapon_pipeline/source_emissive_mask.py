"""Source t0 RGB / t2 green forward materials with explicit MC input adapters.

Program identity selects equations, never weapon identity. Unknown object inputs
use declared neutral values; source colour-driven displacement keeps that boundary.
"""
from pathlib import Path
from reticle_material import decode, evaluate, vector
from shared_textures import import_texture
from source_motion import sha

RIGID = '751225b24009dbd19cdc791645afb78130ea227acbe222ec5137e2beed021942'
DEFORM = '8f65a6396bdbf64b111b6efcc17e287c0a6595dd62563d1b46746b54d5102de7'
X_DEFORM = 'd3a5d1336b90e46525f35e1c77054e4077e21031922eea668c8c9a5292902777'
PROGRAMS = {
    'a6915c4edf889112f1277a2d4b84a93fc4a9bc17deeab85bdd8101d53da828a8': ('d3a5d1336b90e46525f35e1c77054e4077e21031922eea668c8c9a5292902777',18,[13,14,15,None,16,17]),
    '2ecb9ee847c810ae9e6cda9dfda2b288b11ca86a508d05275d65ec1147de277f': (RIGID, 11, [6,6,7,8,9,10]),
    '986c399a111e4a5c8a28130980ee9903ff950a1c604113a06fa92905819304d4': (DEFORM, 16, [11,12,12,13,14,15]),
    'f21562b74786216cc139ea5848ad96aab073981e42e02faf30677dee19c9db38': (DEFORM, 17, [11,12,13,14,15,16]),
}

def compile_layer(root, chart, material, folder, shared, bones, uv, geo=None):
    tag=material['material']; pixel=sha((folder/f'{tag}_Pixel.bin').read_bytes())
    if pixel not in PROGRAMS: return None
    vertex=sha((folder/f'{tag}_Vertex.bin').read_bytes())
    expected,length,indices=PROGRAMS[pixel]
    if vertex!=expected: raise ValueError('Unverified emissive vertex program')
    blend=material['render_states']
    if not blend['blend_enabled'] or any(blend['blend']['BlendDesc'][0][k]!=v for k,v in
        dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,DestinationAlphaBlend=6,AlphaBlendOperation=1,RenderTargetWriteMask=15).items()):
        raise ValueError('Unverified emissive blend state')
    stage=material['stages']['Pixel']; cb=[vector(v) for v in stage['cbuffer']]
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    if len(cb)!=length or vm['status']!='decoded': raise ValueError('Unsupported emissive parameters')
    from source_material_inputs import compile_outputs
    curves,times,objects,unresolved=compile_outputs(vm,cb,dict(enumerate(indices,6)))
    if not bones: raise ValueError('Emissive surface has no runtime mesh')
    entity=chart['entity'];tex=Path(root)/'source/textures'
    layer=dict(program='d2_emissive_mask_v1',material=tag,bones=bones,uv_transform=uv,
        cbuffer=[[0.]*4 for _ in range(12)],ads_gain=[1.]*1001,dynamic_constants=curves,time_constants=times,object_constants=objects,
        mask=import_texture(tex/f'{entity}_albedo.png',shared),mask_srgb=True,
        gstack=import_texture(tex/f'{entity}_gstack.png',shared),faces=[],cube_srgb=False)
    proof=dict(material=tag,pixel_sha256=pixel,vertex_sha256=vertex,tfx=vm,
        parameter_indices=indices,adapter=dict(exposure=1,ambient=1,fog_visibility=1,frame_1_8=0,
        neutral_object_inputs=unresolved,vertex_buffer_displacement='omitted' if vertex in (DEFORM,X_DEFORM) else 'not used'),
        native_runtime_complete=False)
    if vertex in (DEFORM,X_DEFORM):
        from source_vertex_deform import inspect, compile_profile, bind_source_scope
        try:
            if geo is None:proof['vertex_deformation_source']=inspect(root,chart,material)
            else:
                layer['vertex_deformation'],proof['vertex_deformation_source']=compile_profile(root,chart,material,geo,uv,program='colour_x_clamp_v1' if vertex==X_DEFORM else 'colour_clamp_v1')
                bind_source_scope(root,chart,layer,proof['vertex_deformation_source'])
                proof['adapter']['vertex_buffer_displacement']=('source colour-clamp program with selected-owner input scope'
                    if layer.get('object_scope') else 'source colour-clamp program; unbound engine inputs explicitly neutral')
        except (KeyError,ValueError,FileNotFoundError) as e:proof['vertex_deformation_source']=dict(runtime_enabled=False,reason=str(e))
    return layer,proof
