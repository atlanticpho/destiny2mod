"""Source axial flame variants, selected by both GPU programs.

The source atlas, palette, geometry, visibility and particle curves are kept.
MC supplies a muzzle-local birth axis, a confirmed shot and neutral scene
lighting. The palette bake uses the unobstructed-depth row; native soft-depth
palette displacement is not implemented by this adapter.
"""
import numpy as np
from particle_curves import Machine
from shared_textures import import_texture

PROGRAMS = {
    ('26fa0ab2a255bd9c17e63a9c0597a509649bc7182eab6c0f33bde64d7b4431fb',
     '5353e3ae1f66239249f913028d02a9faa04f4865498e84c137e0a9f6b593ebca'): 'modulated',
    ('89023d37a0f86dbd018970871e57cd9b2bc64c7918a1dff1f72548d4cb519e1a',
     '51311fcecf0e44a920061b559e238db4e071f7d136623356871d8269a3d8a1ed'): 'colour',
    ('0bd73a1edf89272e6297219dfe3cbd9c0dc3cdba4beb994a9c10f20e11fb70ce',
     '1f357ac44aee3ee561a0d968dbc79dd3de6613a9a6f7308070bcc48c549b6c1b'): 'near_colour',
    ('1721bc1606e64ddab93fef8f2013b91577907f18e7f839e28652d2a6d343f3f0',
     '929486a7b311463ce5684f3a78cbff0a494edb0eafd49ba66ece192046f3882f'): 'palette',
}


def parameters(mat, layout, shared):
    ps=mat['stages']['Pixel'];vs=mat['stages']['Vertex']
    palette=layout=='palette';near=layout=='near_colour';modulated=layout=='modulated'
    base=109 if modulated else 102 if near else 110;header=3 if palette else 2
    prefix=[91,0,88,33,91,1,88,34]+([91,2,88,35] if palette else [])
    expected=prefix+[97,header,17,82,base,97,header+1,187,82,base+1,98,header+2,0,82,base+4]
    if ps['bytecode']!=expected or vs['bytecode']!=[75,26,0,82,9,74,27,77,82,116 if modulated else 109 if near else 117]:
        raise ValueError('Unsupported thermal material input routing')
    textures={t['slot']:t for t in ps['textures']};mask=textures[2 if palette else 1 if modulated else 0]
    headers=[ps['tile_inputs'][str(i)] for i in range(header,header+3)]
    if mask['srgb'] or mask['dimension']!='D2' or any(h['tag']!=mask['tag'] for h in headers):
        raise ValueError('Unresolved thermal atlas routing')
    start=vs['cbuffer'][98 if near else 106][0];span=vs['cbuffer'][99 if near else 107][0]
    if not 0<=start<start+span<=90 or headers[2]['tile_count']<1:
        raise ValueError('Invalid thermal angular fade/atlas')
    result=dict(additive=True,thermal=True,axial_offset=.8 if modulated else .58,angle_start=start,angle_span=span,
                source_distance_fade=not near,tile_scale=headers[0]['scale_offset'][:2],
                tile_offset=headers[1]['scale_offset'][2:],tile_count=headers[2]['tile_count'])
    if modulated:
        if textures[0]['dimension']!='D2':raise ValueError('Unsupported modulation texture dimension')
        result.update(modulated=True,palette_input=import_texture(textures[0]['file'],shared),
                      palette_input_srgb=textures[0]['srgb'])
    if palette:
        if any(textures[i]['dimension']!='D2' for i in (0,1)):
            raise ValueError('Unsupported thermal palette texture dimension')
        result.update(palette_input=import_texture(textures[0]['file'],shared),
                      palette=import_texture(textures[1]['file'],shared),
                      palette_input_srgb=textures[0]['srgb'],palette_srgb=textures[1]['srgb'],
                      palette_depth_adapter='unobstructed source row; native soft-depth palette shift unresolved')
    return result,mask


def sample(program, aim, seed, layout, damage_type):
    # Host slot 0 is the animated MC muzzle frame. Source stage 1 may derive
    # another birth frame from it. Keep the resource's birth/render selectors.
    identity=np.array([[0,0,0,0],[0,0,0,1]],dtype=np.float32)
    m=Machine(program,{'D9C46BC4':aim,'49FCE899':damage_type},seed,transforms={0:identity})
    for i in range(8):m.banks[5,i]=np.zeros(4)
    for i in range(7):m.banks[2,i]=np.zeros(4)
    m.banks[2,2][:3]=[1,0,0]
    for stage in (7,0,1,6,2,3):m.stage(stage)
    birth=m.transforms.get(program['birth_transform']);render=m.transforms.get(program['render_transform'])
    if birth is None or render is None:raise ValueError('Missing thermal birth/render transform')
    if not np.array_equal(render,identity) or not np.array_equal(birth[1],identity[1]):
        raise ValueError('Unsupported thermal rotated/render frame')
    emitter_offset=birth[0,:3].copy()
    life=m.scalar(10)
    if not .001<life<1:raise ValueError('Unsupported thermal lifetime')
    palette=layout=='palette';modulated=layout=='modulated';rows=[]
    for age in np.linspace(0,.999,64):
        bank,i=program['descriptors'][0];m.banks[bank,i//4][i%4]=age;m.stage(4)
        if not np.array_equal(m.transforms[program['birth_transform']],birth) or not np.array_equal(m.transforms[program['render_transform']],render):
            raise ValueError('Unsupported animated thermal transform')
        direction=m.banks[1,0 if palette else 1][:3]
        position=m.banks[1,1 if palette else 2][:3]
        if not np.allclose(direction,[1,0,0]) or not np.allclose(position,0):
            raise ValueError('Thermal particle requires a moving/different birth axis')
        shape=m.banks[1,2 if palette else 3];mask=m.banks[1,4];light=m.banks[1,5]
        tint=m.banks[1,3 if palette else 0][:3]
        if not palette:tint=np.maximum((tint-2.51188652e-7)*1.00000024,0)
        # VS: shape.xy length/width, shape.w rotation, mask.w overall size.
        # PS: light.x bias, light.y gain, light.z radiance, atlas mask lane.
        if modulated:
            # Source vertex attributes v0..v7 are bank 1 rows 0..7. PS uses
            # t0's transformed red channel as colour, t1 as the frame mask.
            atlas=m.banks[1,6];uv=m.banks[1,0];colour=m.banks[1,4]
            row=[life*age,atlas[1],shape[3],*colour[:3],m.banks[1,7][0],atlas[3],atlas[2],
                 atlas[0],2.2,shape[0],shape[1],float(np.rint(m.banks[1,5][3])),0,*emitter_offset,*uv]
        else:
            row=[life*age,mask[3],shape[3],*tint,light[2],light[1],light[0],
                 mask[1 if palette else 2],2.2,shape[0],shape[1],
                 float(np.rint(mask[0 if palette else 1])),mask[2] if palette else 0,*emitter_offset]
        if not np.all(np.isfinite(row)) or not 0<=row[1]<5 or min(row[11:13])<0:
            raise ValueError('Invalid thermal samples')
        rows.append([round(float(v),7) for v in row])
    return dict(lifetime=float(life),samples=rows)
