"""Original three-texture moving-mask additive billboard shader family.

Shader pair, TFX and source samplers identify the layout. MC supplies one
confirmed-shot birth at the existing source muzzle, neutral visibility and
scene exposure. This is a shot adapter, not native perk/portal dispatch.
"""
import numpy as np
from particle_curves import Machine,FIELDS
from shared_textures import import_texture
from source_lens_assets import native_mips

PROGRAM=('e3c0818144dd0b1dbf5e9ad50714cf1059c68842ea1262463e8bbcf33c5e9979',
         '610638240aeb008137acd5c203661989e5e3f97671b15df9e37d74e3db530e5d')

def parameters(material,shared):
    ps,vs=material['stages']['Pixel'],material['stages']['Vertex']
    if ps['bytecode']!=[91,0,88,33,91,1,88,34] or vs['bytecode']!=[75,26,0,82,9,74,27,77,82,122]:
        raise ValueError('Unsupported moving-mask material TFX')
    samplers=ps['samplers']
    sampler=next((s for s in samplers if s['index']==1),None) # original HLSL s2
    if sampler is None or sampler['filter']!=21 or any(sampler[k]!=1 for k in ('address_u','address_v')):
        raise ValueError('Unsupported moving-mask source sampler')
    textures={t['slot']:t for t in ps['textures']}
    def reference(slot):
        t=textures[slot]
        if t['dimension']!='D2':raise ValueError('Invalid moving-mask texture dimension')
        ref=import_texture(t['file'],shared);mips=native_mips(t,shared)
        if len(mips)<2 or mips[0]['content_sha256']!=ref['content_sha256']:
            raise ValueError('Original moving-mask mip chain not preserved')
        ref.update(mips=mips,srgb=t['srgb'],wrap=[True,True],
            lod=[float(sampler['mip_bias']),float(sampler['min_lod']),min(float(sampler['max_lod']),len(mips)-1),1.])
        return ref
    refs=[reference(i) for i in range(3)]
    return dict(moving_mask=True,source_billboard=True,fixed_birth=True,additive=True,
        source_distance_fade=True,texture_srgb=textures[0]['srgb'],
        atlas=refs[1],distortion=refs[2],
        camera_offset=1.1,camera_offset_units='source size multiplier',
        scene_light_adapter='MC neutral cb13 exposure, cb8 environment and unobstructed native soft-depth/atmosphere; world hard depth retained',
        source_sampler=dict(shader_sampler=2,tfx_sampler_index=1,filter=21,wrap=[True,True],mip_bias=sampler['mip_bias'],
                            original_mip_levels=[len(r['mips']) for r in refs]),
        frame_adapter='original birth slot 0 at source muzzle; render slot 1 represented by stationary world frame'),refs[0]

def sample(program,aim,seed):
    if (program['birth_transform'],program['render_transform'],program['geometry_mode'])!=(0,1,0):
        raise ValueError('Unsupported moving-mask source frame/geometry')
    # The source vertex material routes Generic[0].y to opacity. No source
    # particle writer may be replaced by this neutral MC visibility adapter.
    if any(w.get('target',[])[:2]==[5,0] and 1 in FIELDS[w['target'][2]]
           for stage in program['stages'] for w in stage):
        raise ValueError('Moving-mask opacity has an original particle writer')
    m=Machine(program,{},seed)
    for bank,count in ((5,8),(2,8)):
        for i in range(count):m.banks[bank,i]=np.zeros(4)
    m.banks[5,0][1]=1 # explicit MC unobstructed emitter visibility, not perk input
    m.banks[2,2][:3]=[1,0,0]
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10)
    if not .001<life<1:raise ValueError('Unsupported moving-mask lifetime')
    rows=[]
    for age in np.linspace(0,.999,128):
        bank,index=program['descriptors'][0];m.banks[bank,index//4][index%4]=age;m.stage(4)
        position=m.banks[1,3];shape=m.banks[1,4];tint=m.banks[1,5];mask=m.banks[1,8];light=m.banks[1,9]
        visibility=m.banks[5,0][1] if m.banks[1,2][3]<=.999 else 0.
        row=[life*age,mask[2],light[2]*6.282+position[3],*tint[:3],
             light[1],light[0],mask[3],mask[1],visibility,
             *m.banks[1,0],*m.banks[1,1],*position[:3],shape[0],shape[1]]
        if not np.all(np.isfinite(row)) or not 0<=row[1]<5 or min(row[22:24])<0:
            raise ValueError('Invalid source moving-mask samples')
        rows.append([round(float(v),7) for v in row])
    return dict(lifetime=float(life),samples=rows)
