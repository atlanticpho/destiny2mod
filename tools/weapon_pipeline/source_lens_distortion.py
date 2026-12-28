"""Compile the source normal/depth distortion program, independently of gun IDs.

The native output is a MAX-blended positive/negative offset field. MC's resolve
is a partial adapter: the near-lens result was accepted by the user, while the
far scope rim and native frame-dependent resolve scale remain unresolved.
"""
from source_motion import sha
from reticle_material import vector
from pathlib import Path


def compile_layer(material, folder, bones, scale):
    tag=material['material'];folder=Path(folder)
    pixel=sha((folder/f'{tag}_Pixel.bin').read_bytes())
    vertex=sha((folder/f'{tag}_Vertex.bin').read_bytes())
    if pixel!=PIXEL or vertex!=VERTEX:raise ValueError('Unsupported lens distortion GPU program')
    ps=material['stages']['Pixel'];vs=material['stages']['Vertex']
    if ps['bytecode']!=[77,3,15,86,36] or vs['bytecode'] or ps['buffer_slot']!=0:
        raise ValueError('Unsupported distortion inputs; expected Deferred linear depth at t4')
    cb=[vector(v) for v in ps['cbuffer']]
    if len(cb)!=6 or not bones or not 0<scale<1024:raise ValueError('Invalid distortion geometry/parameters')
    blend=material['render_states']['blend']['BlendDesc'][0]
    if not material['render_states']['blend_enabled'] or any(blend[k]!=v for k,v in dict(
        SourceBlend=2,DestinationBlend=2,BlendOperation=5,SourceAlphaBlend=2,
        DestinationAlphaBlend=2,AlphaBlendOperation=5,RenderTargetWriteMask=15).items()):
        raise ValueError('Distortion requires original MAX blend')
    return dict(program='d2_normal_depth_distortion_v1',material=tag,bones=bones,runtime_enabled=True,
        strength=cb[3][0]*cb[5][0],depth_scale=cb[4][0],depth_bias=cb[4][1],
        model_units_per_metre=scale,pixel_sha256=pixel,vertex_sha256=vertex,
        resolve_adapter='MC viewport-height UV; native frame resolve scale not recovered')


PIXEL='f4f7a0a8d861ae7388a917045d5c473394ada836ca402cb90f51d552d268e0bf'
VERTEX='b2125e3c0fa292771f6fef8ac943f58b973777828ee1ab7853de7a0375016482'
