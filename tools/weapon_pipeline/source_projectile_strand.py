"""Exact five-vector Strand trail, including original radial draw slices.

Admission is by both complete original DXBC hashes and TFX streams. Particle69
is i/program[0x150] in geometry3's original 01913040 draw loop. It is neither a
random rotation nor a neutral unknown. World history, births and scene inputs
are explicit MC adapters; the native sequence scheduler is not restored here.
"""
from pathlib import Path
import numpy as np
from source_motion import read, sha, u32
from particle_curves import decode
from source_projectile_lit import machine, leaves
from source_projectile_kinetic import SEEDS
from source_prism_flash import uniform_expressions
from shared_textures import import_texture
from source_lens_assets import native_mips

PAIR = ('9abdf58bf654bf99b0ae55f0a2585cf69b321004c92359db7dc90aa8850cb92b',
        '18806c19066f98f1140fc1696700d601f39bcad7e1e5bca67ba456753e293958')
PS_TFX = [91,0,88,33,91,1,88,34,91,2,88,35,75,26,2,82,11,75,26,3,82,12,93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12,82,133]
VS_TFX = [77,27,0,87,66,74,27,76,82,37,74,27,75,82,38,74,27,74,82,129,74,27,69,82,131,74,27,77,82,135]
REGISTERS = (2,3)


def sample(program, seed, element, colour, noise):
    expressions = uniform_expressions(program, REGISTERS, seed)
    for si, stage in enumerate(program['stages']):
        for w in stage:
            if any(n['op']=='host_scalar' for n in leaves(w['expression'])) and si!=1:
                raise ValueError('Strand clock escapes the live material stage')
            if si not in (0,1,7) and w.get('target',[])[:2] in [[5,i] for i in REGISTERS]:
                raise ValueError('Strand material transform needs another source stage')
    m=machine(program,seed,element)
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10)
    if not .001<life<=5:raise ValueError('Invalid original Strand lifetime')
    rows=[]
    for age in np.linspace(0,.999,64):
        b,i=program['descriptors'][0];m.banks[b,i//4][i%4]=age;m.stage(4)
        p=lambda i:m.banks[1,i]
        g=lambda i:m.banks[5,i]
        # VS record3.y/z/w = colour blend / world half width / mask gain;
        # record4.x is radiance. Original PS cb98 == cb100 is checked below.
        row=[life*age,p(3)[2],0,*colour,p(3)[1],p(3)[3],p(4)[0],noise,
             *g(2),float(p(1)[3]<=.999),1,*g(3)]
        if len(row)!=20 or not np.isfinite(row).all() or not 0<=row[1]<5:
            raise ValueError('Invalid original Strand record')
        rows.append([round(float(v),7) for v in row])
    return dict(seed=seed,lifetime=float(life),samples=rows,uniform_expressions=expressions)


def compile_layer(folder,node,ancestry,tag,materials,shared,element):
    folder=Path(folder);raw=(folder/'raw'/f'{tag}.bin').read_bytes()
    if len(raw)!=72 or read(folder/'raw'/f'{tag}.json')['metadata']['Reference']['Hash32']!=0x80806920:
        raise ValueError('Invalid original Strand particle')
    material=f'{u32(raw,24):08X}';mat=materials[material]
    pair=tuple(sha((folder/'materials'/f'{material}_{stage}.bin').read_bytes()) for stage in ('Pixel','Vertex'))
    ps,vs=mat['stages']['Pixel'],mat['stages']['Vertex']
    if pair!=PAIR or ps['bytecode']!=PS_TFX or vs['bytecode']!=VS_TFX:
        raise ValueError('Original Strand shader or TFX changed')
    blend=mat['render_states']['blend']['BlendDesc'][0]
    if not mat['render_states']['blend_enabled'] or any(blend[k]!=v for k,v in
            {'SourceBlend':2,'DestinationBlend':6,'BlendOperation':1,'RenderTargetWriteMask':15}.items()):
        raise ValueError('Original Strand blend changed')
    sampler=next(s for s in ps['samplers'] if s['index']==1)
    if (sampler['filter'],sampler['address_u'],sampler['address_v'],sampler['address_w'],
        sampler['mip_bias'],sampler['min_lod'],sampler['max_anisotropy'])!=(20,3,3,3,-.5,0,1):
        raise ValueError('Original Strand sampler changed')
    colour=ps['cbuffer'][98][:3]
    if colour!=ps['cbuffer'][100][:3] or not np.isfinite(colour).all():
        raise ValueError('Strand colour endpoints need a distinct source binding')
    for index,expected in ((107,.08),(110,.2),(114,1)):
        if abs(ps['cbuffer'][index][0]-expected)>1e-7:
            raise ValueError('Strand original pixel constant changed')
    refs=[]
    for slot in range(2):
        t=next(t for t in ps['textures'] if t['slot']==slot)
        if t['dimension']!='D2' or max(t['width'],t['height'])>2048:raise ValueError('Invalid original Strand texture')
        ref=import_texture(t['file'],shared);mips=native_mips(t,shared)
        if not mips or mips[0]['content_sha256']!=ref['content_sha256']:raise ValueError('Strand source mips differ')
        ref.update(mips=mips,srgb=t['srgb'],wrap=[False,False],native_filter=20,point_mip_in_shader=False,
                   lod=[sampler['mip_bias'],sampler['min_lod'],min(sampler['max_lod'],len(mips)-1),1.])
        refs.append(ref)
    pt=f'{u32(raw,0):08X}';program_raw=(folder/'raw'/f'{pt}.bin').read_bytes();program=decode(program_raw)
    if program['geometry_mode']!=3 or (program['birth_transform'],program['render_transform'])!=(0,1):
        raise ValueError('Original Strand geometry/frame changed')
    slices=program_raw[0x150]
    if not 0<slices<=32:raise ValueError('Unsupported original radial slice budget')
    return dict(mode=11,node=node['index'],particle=tag,material=material,
        source_group_path=[r['index'] for r in ancestry],pixel_sha256=pair[0],vertex_sha256=pair[1],
        program=pt,program_sha256=program['source_sha256'],textures=refs,
        mask_exponent=1,source_uv_scale=1,source_distance_fade=True,source_angular_fade=False,
        angle_start=0,angle_span=0,source_radial_slices=slices,source_trail_record_vectors=5,
        variants=[sample(program,seed,element,colour,ps['cbuffer'][110][0]) for seed in SEEDS],
        uniform_registers=list(REGISTERS),uniform_bindings=['UVTransform','MaskTransform'],
        source_slice_provider='geometry3 ->01913040: uint8(program+150); Particle69=float(i)*(1/float(slices)); i=0..slices-1; VS angle=2*3.14100003*Particle69',
        geometry_adapter='MC immutable world-metre history and subdivided ribbon centers; original slice count, axial rotation and world half width',
        scene_light_adapter='MC viewport reciprocal and camera distance; exposure one, fog/atmosphere zero, unobstructed soft intersection; actual hard depth',
        scheduling_adapter='MC confirmed projectile birth and 20Hz history; native controlled-start and emitter scheduling unresolved',
        native_emitter_complete=False,visual_acceptance=False)
