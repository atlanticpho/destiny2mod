"""Original six-record, two-mask/palette projectile ribbon; exact source admission.

This family has no angular visibility gate. It is distinct from the thin mode6
trail, and must not be replaced by widening that trail's original 1..2 degree gate.
"""
from pathlib import Path
import numpy as np
from source_motion import read, sha, u32
from particle_curves import decode
from source_projectile_kinetic import machine, SEEDS
from source_prism_flash import uniform_expressions
from shared_textures import import_texture
from source_lens_assets import native_mips

PAIR=('f990eb2a9b3458a58e69114f4ea2dc393d9590b2b89f2872570b6570378b925b',
      '239918b0ec615d885ca915740a3f095a6ae9f8249758b5ff4543eb51d0ea082e')
PS_TFX=[91,0,88,33,91,1,88,34,91,2,88,35,91,3,88,36,91,4,88,37,91,5,88,38,75,26,0,82,9,75,26,2,82,11,75,26,3,82,12,75,26,4,82,13,93,98,41,26,31,82,122,93,83,41,0,82,124,93,41,41,0,66,0,1,85,0,93,9,41,26,93,8,41,0,93,145,41,0,3,66,1,3,40,3,82,121,66,2,84,0,4,93,37,41,0,84,0,4,32,12,82,128]
VS_TFX=[77,27,0,87,66,74,27,76,82,37,74,27,75,82,38,74,27,74,82,119,74,27,77,82,131]
UNIFORM_REGISTERS=(0,2,3)

def sample(program,seed,element):
    expressions=uniform_expressions(program,UNIFORM_REGISTERS,seed)
    for stage in (2,3,4,5,6):
        if any(w.get('target',[])[:2] in [[5,i] for i in UNIFORM_REGISTERS] for w in program['stages'][stage]):
            raise ValueError('Void core material uniform changed outside its original material stage')
    m=machine(program,seed,element)
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10)
    if not .001<life<=5:raise ValueError('Invalid original void core lifetime')
    rows=[];extra=[]
    for age in np.linspace(0,.999,64):
        b,i=program['descriptors'][0];m.banks[b,i//4][i%4]=age;m.stage(4)
        p=lambda i:m.banks[1,i];g=lambda i:m.banks[5,i]
        # VS record4.y/z/w = palette phase/dark offset/world width;
        # record5.x/y = mask gain/intensity, record3 = two mask gain/bias pairs.
        row=[life*age,p(4)[3],0,*g(4)[:3],p(5)[1],p(5)[0],p(4)[1],p(4)[2],
             *g(0),float(p(1)[3]<=.999),1,*g(2)]
        other=[life*age,*g(3),*p(3)]
        if len(row)!=20 or len(other)!=9 or not np.isfinite(row+other).all() or not 0<=row[1]<5:
            raise ValueError('Invalid original void core stream')
        rows.append([round(float(v),7) for v in row]);extra.append([round(float(v),7) for v in other])
    return dict(seed=seed,lifetime=float(life),samples=rows,extra_samples=extra,uniform_expressions=expressions)

def compile_layer(folder,node,ancestry,tag,materials,shared,element):
    folder=Path(folder);raw=(folder/'raw'/f'{tag}.bin').read_bytes()
    if len(raw)!=72 or read(folder/'raw'/f'{tag}.json')['metadata']['Reference']['Hash32']!=0x80806920:
        raise ValueError('Invalid original void core particle')
    mt=f'{u32(raw,24):08X}';mat=materials[mt];ps,vs=mat['stages']['Pixel'],mat['stages']['Vertex']
    pair=tuple(sha((folder/'materials'/f'{mt}_{s}.bin').read_bytes()) for s in ('Pixel','Vertex'))
    if pair!=PAIR or ps['bytecode']!=PS_TFX or vs['bytecode']!=VS_TFX:raise ValueError('Original void core shader/TFX changed')
    blend=mat['render_states']['blend']['BlendDesc'][0]
    if not mat['render_states']['blend_enabled'] or any(blend[k]!=v for k,v in {'SourceBlend':2,'DestinationBlend':6,'BlendOperation':1,'RenderTargetWriteMask':15}.items()):
        raise ValueError('Original void core blend changed')
    if abs(ps['cbuffer'][98][0]-.2)>1e-7:raise ValueError('Original void core noise amplitude changed')
    refs=[]
    for slot in range(4):
        sampler=next(s for s in ps['samplers'] if s['index']==(0 if slot<3 else 5))
        expected_filter=21 if slot<3 else 20;expected_address=1 if slot<3 else 3
        if sampler['filter']!=expected_filter or sampler['address_u']!=expected_address or sampler['address_v']!=expected_address or sampler['mip_bias']!=-.5:
            raise ValueError('Original void core sampler changed')
        t=next(t for t in ps['textures'] if t['slot']==slot)
        if t['dimension']!='D2' or max(t['width'],t['height'])>2048:raise ValueError('Invalid original void core image')
        ref=import_texture(t['file'],shared);mips=native_mips(t,shared)
        if not mips or mips[0]['content_sha256']!=ref['content_sha256']:raise ValueError('Original void core mip mismatch')
        ref.update(mips=mips,srgb=t['srgb'],wrap=[expected_address==1]*2,
                   lod=[sampler['mip_bias'],sampler['min_lod'],min(sampler['max_lod'],len(mips)-1),1.],
                   native_filter=expected_filter,point_mip_in_shader=slot==3)
        refs.append(ref)
    pt=f'{u32(raw,0):08X}';program=decode((folder/'raw'/f'{pt}.bin').read_bytes())
    if program['geometry_mode']!=2 or (program['birth_transform'],program['render_transform'])!=(0,0):raise ValueError('Original void core geometry/frame changed')
    return dict(mode=9,node=node['index'],particle=tag,material=mt,source_group_path=[r['index'] for r in ancestry],
                pixel_sha256=pair[0],vertex_sha256=pair[1],program=pt,program_sha256=program['source_sha256'],textures=refs,
                mask_exponent=1/ps['cbuffer'][130][0],source_uv_scale=.0599999987,source_distance_fade=True,
                source_angular_fade=False,angle_start=0,angle_span=0,
                variants=[sample(program,seed,element) for seed in SEEDS],source_trail_record_vectors=6,
                uniform_registers=list(UNIFORM_REGISTERS),uniform_bindings=['UVTransform','MaskTransform','NoiseTransform'],
                geometry_adapter='MC immutable world path and world-metre width/UV; original six-vector record controls; no source angular fade',
                scene_light_adapter='neutral exposure/white SH/fog/soft depth, original two masks and point-mip palette; MC hard depth',
                scheduling_adapter='MC world path and 20 Hz births with render-head geometry; original scheduler unresolved',
                native_emitter_complete=False,visual_acceptance=False)
