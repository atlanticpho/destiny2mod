"""Strict conversion of the owned 80CF3119 three-vector axial point layer.

Its stage5 input is source spatial fraction, separately from normalized age.
The original material, Work strength, lifetime, point expansion and curves are
retained. Confirmed MC world history/reference frames and 20Hz emission remain
explicit host adapters; native controlled-start/scene execution is not claimed.
"""
import math
from pathlib import Path
import numpy as np
from source_motion import read,sha,u32
from particle_curves import decode
from inspect_clips import array
from source_projectile_seven_vector import WrittenLaneMachine,pin,_checked_pin
from source_projectile_kinetic import SEEDS
from source_lens_assets import native_mips
from shared_textures import import_texture

PAIR=('5865a642d5400d8a5c28e86140aca4088a3d752681689336909d6af0f2a93c2c',
      '8abf8f9afceb3cdaef635d3ecce4683778aa6df68cca7c6de4025f04d20b0479')
PROGRAM_SHA='e7e8e2b0e8839f12d54b99e606542cfd17c73de7a8f8e35371afe96c9b2b5cf7'
PS_TFX=[91,0,88,33,91,1,88,34,91,2,88,35,75,26,1,82,10,93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12,82,111]
VS_TFX=[74,27,77,82,113]
SOURCE_IMAGE_SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'


def source_contract(folder,node,ancestry,material,element):
    proof_pin=material.get('stretched_source_contract')
    if proof_pin is None:raise ValueError('Actual owned stretched particle producer proof required')
    proof=_checked_pin(proof_pin)
    if (proof['schema'],proof['sequence'],proof['work_index'],proof['work_offset'],proof['particle'],proof['source_image']['sha256'])!=(
        'owned_stretched_particle_source_v1','80CEE0F4',1,7656,'80CF3119',SOURCE_IMAGE_SHA):
        raise ValueError('Different stretched source owner')
    if (node['index'],node['parent'],node['offset'],node['schema'])!=(1,2,7656,'808067B9'):
        raise ValueError('Different actual owned Work1')
    if [(a['index'],a['offset'],a['schema']) for a in ancestry]!=[(2,5680,'808091E3'),(1,5568,'808091E3'),(0,5456,'808091E3')]:
        raise ValueError('Different actual source group path')
    inventory=_checked_pin(proof['own_inventory'])
    if (inventory['hash'],inventory['element'],element)!=(4284533075,7,7):
        raise ValueError('Different owned inventory/element')
    sequence=Path(folder)/'raw/80CEE0F4.bin';data=sequence.read_bytes()
    if pin(sequence)!=proof['source_sequence'] or u32(data,7656+0x138)!=0x80cf3119 or data[7656+0x158:7656+0x15a]!=bytes([2,0]):
        raise ValueError('Different actual Work4 particle/frame mapping')
    for rel in (0x38,0x80,0xc8):
        at=7656+rel
        if bytes(data[o] for o in array(data,at,1))!=bytes.fromhex('42004c00') or [data[o:o+16] for o in array(data,at+16,16)]!=[bytes.fromhex('0000803f')*4]:
            raise ValueError('Actual Work1 envelope/weight changed')
    if any(u32(data,7656+rel) for rel in (0x78,0xc0)):raise ValueError('Actual Work1 fade changed')
    required={'00774277','00774288','00771E75','00771ED3','00771EE2','007732FF','0038EACA','00526EFF',
        '003861B6','003861BF','0038622C','0038627E','018F884E','018F89C8','018F89DD','00778C48','0076F828'}
    if not required.issubset({r['rva'] for r in proof['checked_instructions']}):
        raise ValueError('Original stretched producer/geometry chain incomplete')
    for ref in proof['original_function_pins']:_checked_pin(ref) if ref['path'].endswith('.json') else _checked_source(ref)
    if proof['source77_value']!=1 or proof['original_math_imports']!={'01AAFF0A':'ceilf','01AAFF10':'floorf'}:
        raise ValueError('Original strength/count inputs changed')
    return proof,proof_pin


def _checked_source(ref):
    if pin(ref['path'])!=ref:raise ValueError('Original stretched source listing changed')


def sample(program,seed,element):
    m=WrittenLaneMachine(program,element,seed)
    if any(program['stages'][i] for i in (2,7)):raise ValueError('New stretched birth stage')
    # The stage0 Generic2.z <- inherited Generic1.w store is dead for both
    # exact admitted shaders. It is retained in IR, never supplied as zero.
    for row in program['stages'][1]:m.apply(row)
    for row in program['stages'][6]:m.apply(row)
    life=float(m.scalar(10)) # scalar API takes byte offset: descriptor5.
    span=np.float32(m.scalar(66));density=np.float32(m.scalar(68))
    # Current385FD0/3861B6..38627E: ceilf, integral normalization, [1,96].
    count=min(96,max(1,math.ceil(float(np.float32(span*density)))))
    if (life,span,density,count)!=(float(np.float32(.2)),np.float32(.3),np.float32(6),2):
        raise ValueError('Owned source temporal/spatial extent changed')
    points=[]
    for i in range(count):
        fraction=np.float32(i)/np.float32(count-1) if count>1 else np.float32(0)
        #18F884E/89C8 ->75B300 descriptor35, then C2B050 stage5.
        m.supply(1,0,7,[fraction])
        for row in program['stages'][5]:m.apply(row)
        points.append([float(fraction),float(np.float32(fraction*span)),float(m.banks[1,2][2])])
    rows=[]
    for age in np.linspace(0,1,64,dtype=np.float32):
        m.supply(1,1,7,[age])
        for row in program['stages'][4]:m.apply(row)
        #20-float shared ABI: time,unused radius,source angle,tintRGB,
        #radiance,unused3,identityUV,age compatibility1,source77,unused4.
        rows.append([float(np.float32(age*life)),0,0,*map(float,m.banks[5,1][:3]),
            float(m.banks[1,2][3]),0,0,0,1,1,0,0,1,1,0,0,0,0])
    if any(len(r)!=20 or not np.isfinite(r).all() for r in rows):raise ValueError('Invalid actual stretched controls')
    if any(not np.isfinite(p).all() or not 0<p[2]<5 for p in points):raise ValueError('Invalid actual stretched spatial curve')
    return dict(seed=seed,lifetime=life,samples=rows),points


def compile_layer(folder,node,ancestry,tag,materials,shared,element):
    folder=Path(folder);particle=folder/'raw'/f'{tag}.bin';raw=particle.read_bytes()
    if tag!='80CF3119' or len(raw)!=72 or read(particle.with_suffix('.json'))['metadata']['Reference']['Hash32']!=0x80806920 or (u32(raw,0),u32(raw,24))!=(0x80cf3115,0x80cf3118):
        raise ValueError('Unowned stretched source particle')
    mat=materials['80CF3118'];ps,vs=mat['stages']['Pixel'],mat['stages']['Vertex']
    shaders=[folder/'materials'/f'80CF3118_{s}.bin' for s in ('Pixel','Vertex')]
    if tuple(sha(p.read_bytes()) for p in shaders)!=PAIR or (ps['bytecode'],vs['bytecode'])!=(PS_TFX,VS_TFX):
        raise ValueError('Different full original stretched shader pair/TFX')
    proof,proof_pin=source_contract(folder,node,ancestry,mat,element)
    state=mat['render_states'];expected={'SourceBlend':2,'DestinationBlend':6,'BlendOperation':1,'SourceAlphaBlend':2,'DestinationAlphaBlend':6,'AlphaBlendOperation':1,'RenderTargetWriteMask':15}
    if state['raw']!=8519816 or state['blend_index']!=8 or not state['blend_enabled'] or any(r.get(k)!=v for r in state['blend']['BlendDesc'][:4] for k,v in expected.items()):
        raise ValueError('Different original stretched premult blend')
    blend=_checked_pin(proof['global_blend_row'])
    if blend['index']!=8 or blend['u32']!=[8]+[1,2,6,1,2,6,1,15]*4:raise ValueError('Different actual global blend row')
    _checked_source(blend['row'])
    sampler=next(s for s in ps['samplers'] if s['index']==2) # Original DXBC s3.
    if (sampler['filter'],sampler['address_u'],sampler['address_v'],sampler['address_w'],sampler['mip_bias'],sampler['min_lod'],sampler['max_anisotropy'])!=(21,1,1,1,-.5,0,1):
        raise ValueError('Different original stretched sampler')
    texture=next(t for t in ps['textures'] if t['slot']==0)
    if (texture['dimension'],texture['width'],texture['height'],texture['format'],texture['srgb'])!=('D2',256,256,80,False):
        raise ValueError('Different original stretched BC4 mask')
    ref=import_texture(texture['file'],shared);mips=native_mips(texture,shared)
    if len(mips)!=9 or mips[0]['content_sha256']!=ref['content_sha256']:raise ValueError('Missing original stretched mip chain')
    ref.update(mips=mips,srgb=False,wrap=[True,True],native_filter=21,lod=[-.5,0,8.,1.])
    program_raw=(folder/'raw/80CF3115.bin').read_bytes();program=decode(program_raw)
    if program['source_sha256']!=PROGRAM_SHA or (program['geometry_mode'],program['birth_transform'],program['render_transform'])!=(5,0,0):
        raise ValueError('Different original stretched particle program')
    if [program['descriptors'][i] for i in (0,5,27,33,34,35)]!=[[1,7],[6,16],[1,8],[6,11],[6,7],[1,3]]:
        raise ValueError('Different original stretched descriptor mapping')
    variants=[];points=None
    for seed in SEEDS:
        variant,current=sample(program,seed,element);variants.append(variant)
        if points is not None and current!=points:raise ValueError('Spatial curve now depends on a birth variant')
        points=current
    return dict(mode=13,node=1,particle=tag,material='80CF3118',program='80CF3115',
        source_sequence='80CEE0F4',source_group_path=[r['index'] for r in ancestry],
        own_inventory=4284533075,own_inventory_element=element,source_inventory_proof=proof['own_inventory'],
        pixel_sha256=PAIR[0],vertex_sha256=PAIR[1],program_sha256=PROGRAM_SHA,textures=[ref],
        mask_exponent=1,source_uv_scale=1,angle_start=0,angle_span=0,source_distance_fade=True,
        source_normalized_age=True,source_age_cutoff=float(np.float32(.999)),source_age_gate_in_samples=False,
        source_age_descriptor=[1,7],source_trail_record_vectors=3,source_spatial_points=points,
        source_spatial_fraction_descriptor=35,source_geometry_mode=5,
        source_particle77=dict(value=1.,sequence='80CEE0F4',work_index=1,independent_from_age_gate=True,proof=proof_pin),
        variants=variants,source_producer_contract=proof_pin,source_shader_pins=[pin(s) for s in shaders],
        source_program_ir=program,source_blend_proof=proof['global_blend_row'],
        source_geometry='Original geometry5 spatial fractions, own stage5 sizes; three-vector VS stretch, -.7 anchor and .5 half extent. No age-to-spatial substitution.',
        scheduling_adapter='MC confirmed own projectile/trace immutable20Hz birth history; actual native controlled-start and emission seed schedule unresolved',
        world_reference_adapter='Actual accepted MC birth position/direction is the source world reference. Work4 original selectors[2,0] retained as provenance; native transform-provider handles/particle physics are not replayed.',
        scene_light_adapter='Existing neutral MC exposure/fog/atmosphere and white ambient; hard world depth. This shader has no material soft-depth term.',
        curve_sampling_adapter='Original float32 stage4 at64 age knots for8 existing host seed variants; original independent stage5 at the exact2 spatial points. Complete source AST retained.',
        native_sequence_execution=False,native_emitter_complete=False,partial_effect=True,visual_acceptance=False)
