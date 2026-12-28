"""Original 80CF3114 four-record colour/mask trail.

Descriptor2 is emitter age, separate from descriptor0 particle age. Source
stage4 clock jitter stays live; it is never baked with a zero clock. The host
still supplies confirmed MC world history and the existing scene adapters.
"""
import copy
import struct
from pathlib import Path
import numpy as np
from source_motion import read, sha, u32
from particle_curves import decode
from source_projectile_seven_vector import WrittenLaneMachine, pin, _checked_pin
from source_projectile_kinetic import SEEDS
from source_lens_assets import native_mips
from shared_textures import import_texture

PAIR = ('37cb6dc3292223b4075d805f410709ac4157fc9fcfa53984bab6098de5d5aa68',
        '33311ea4ab8686993170bcce92516dce7b94f712dcfd4698f0d560bcb5807dd5')
PROGRAM_SHA = '77b086c24d92d2b597ee12d5860e6042103b3f2b07027eac8d018390c69c2b64'
SOURCE_IMAGE_SHA = '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
PS_TFX = [91,0,88,33,91,1,88,34,91,2,88,35,75,26,0,82,9,75,26,2,82,11,93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12,82,114]
VS_TFX = [77,27,0,87,66,74,27,76,82,37,74,27,75,82,38,74,27,74,82,113,74,27,77,82,124]


def expressions(program):
    # Only the source UV slice is symbolic. No uninitialized generic lanes.
    banks = {(5,3,7): dict(op='projectile_input',key='normalized_emitter_age')}
    def resolve(n):
        if n['op']=='read':
            return copy.deepcopy(banks[tuple(n['address'])])
        result=copy.deepcopy(n)
        if 'arg' in n:result['arg']=resolve(n['arg'])
        if 'args' in n:result['args']=[resolve(a) for a in n['args']]
        return result
    for row in program['stages'][1]:
        if row['target'] in ([5,4,4],[5,3,2],[5,0,0]):
            value=resolve(row['expression'])
            # The source xy store discards zw before the next read.
            if row['target']==[5,3,2]:
                value=dict(op='select',arg=value,components=[0,1],splat=False)
            banks[tuple(row['target'])]=value
    intensity=next(r['expression'] for r in program['stages'][4] if r['target']==[1,3,7])
    if intensity['op']!='multiply' or intensity['args'][1]['op']!='lerp_const':
        raise ValueError('Original stage4 radiance factor changed')
    return banks[5,0,0],copy.deepcopy(intensity['args'][1])


def sample(program,seed,element):
    m=WrittenLaneMachine(program,element,seed)
    # Stage0 copies scene sample.w into a dead lane; it has no reader in this
    # exact PS/VS slice. The full source IR is retained, not zero-evaluated.
    for row in program['stages'][1]:
        if row['target'] in ([5,1,0],[5,2,1]):m.apply(row)
    life=float(m.scalar(10))
    if life!=float(np.float32(.15)):raise ValueError('Original particle lifetime changed')
    rows=[]
    for age in np.linspace(0,1,64,dtype=np.float32):
        m.supply(1,1,7,[age])
        for row in program['stages'][4]:
            if row['target'] in ([1,3,5],[1,3,6]):m.apply(row)
            elif row['target']==[1,3,7]:
                # Factor only the actual independent clock term. The source
                # age polynomial remains untouched and is sampled in float32.
                m.supply(1,3,7,m.evaluate(row['expression']['args'][0]))
            elif row['target']!=[2,2,7]:raise ValueError('New four-record source store')
        rows.append([float(age*life),float(m.banks[1,3][1]),0,
            *map(float,m.banks[5,2][:3]),float(m.banks[1,3][3]),
            float(m.banks[1,3][2]),0,0,1,1,0,0,1,1,0,0,0,0])
    if any(len(r)!=20 or not np.isfinite(r).all() for r in rows):
        raise ValueError('Invalid four-record source controls')
    return dict(seed=seed,lifetime=life,samples=rows,
        uniform_expressions=[expressions(program)[1]])


def compile_layer(folder,node,ancestry,tag,materials,shared,element):
    folder=Path(folder);raw=(folder/'raw'/f'{tag}.bin').read_bytes()
    if tag!='80CF3114' or len(raw)!=72 or (u32(raw,0),u32(raw,24))!=(0x80cf3110,0x80cf3111):
        raise ValueError('Unowned four-record colour trail')
    mat=materials['80CF3111'];ps,vs=mat['stages']['Pixel'],mat['stages']['Vertex']
    pair=tuple(sha((folder/'materials'/f'80CF3111_{s}.bin').read_bytes()) for s in ('Pixel','Vertex'))
    if pair!=PAIR or (ps['bytecode'],vs['bytecode'])!=(PS_TFX,VS_TFX):
        raise ValueError('Different original four-record shader/TFX')
    # Ordinary workbench material extraction has no hand-added proof field.
    # Keep this exact recovered producer with the converter so re-exporting
    # the same source does not silently omit the newly supported layer.
    proof_pin=mat.get('colour_head_source_contract')
    if proof_pin is None:proof_pin=pin(Path(__file__).with_name('source_projectile_colour_head_contract.json'))
    proof=_checked_pin(proof_pin)
    if (proof['schema'],proof['sequence'],proof['work_index'],proof['work_offset'],proof['particle'],proof['duration_seconds'])!=(
        'owned_colour_head_source_v1','80CEE0F4',0,7056,tag,1.):
        raise ValueError('Different original emitter owner/clock')
    if proof['source_image']['sha256']!=SOURCE_IMAGE_SHA:
        raise ValueError('Different original emitter producer build')
    if (node['index'],node['parent'],node['offset'],element)!=(0,2,7056,7):
        raise ValueError('Different original Work or Strand element')
    sequence=folder/'raw/80CEE0F4.bin';data=sequence.read_bytes()
    expected_sequence=proof['source_sequence']
    if (sha(data),len(data))!=(expected_sequence['sha256'],expected_sequence['bytes']) or struct.unpack_from('<I4f',data,7056+8)!=(0,0.,0.,1.,1.):
        raise ValueError('Original Work clock changed')
    state=mat['render_states'];blend=state['blend']['BlendDesc'][0]
    if state['raw']!=8519816 or not state['blend_enabled'] or any(blend[k]!=v for k,v in
        {'SourceBlend':2,'DestinationBlend':6,'BlendOperation':1,'RenderTargetWriteMask':15}.items()):
        raise ValueError('Different original premultiplied blend')
    sampler=next(s for s in ps['samplers'] if s['index']==2)
    if tuple(sampler[k] for k in ('filter','address_u','address_v','address_w','mip_bias','min_lod','max_anisotropy'))!=(21,1,1,1,-.5,0,1):
        raise ValueError('Different original colour-head sampler')
    refs=[]
    for slot,expected in [(0,('80D8D7D0',72,True)),(1,('80D8A2EB',80,False))]:
        t=next(t for t in ps['textures'] if t['slot']==slot)
        if (t['tag'],t['format'],t['srgb'])!=expected:raise ValueError('Different original colour-head texture')
        ref=import_texture(t['file'],shared);mips=native_mips(t,shared)
        ref.update(mips=mips,srgb=t['srgb'],wrap=[True,True],native_filter=21,
            lod=[-.5,0,len(mips)-1,1.]);refs.append(ref)
    program=decode((folder/'raw/80CF3110.bin').read_bytes())
    if program['source_sha256']!=PROGRAM_SHA or (program['geometry_mode'],program['birth_transform'],program['render_transform'])!=(2,0,1):
        raise ValueError('Different original colour-head program')
    if [program['descriptors'][i] for i in (0,2,5,32,40)]!=[[1,7],[5,15],[6,17],[5,14],[5,11]]:
        raise ValueError('Different original age/scene descriptor mapping')
    return dict(mode=14,node=0,particle=tag,material='80CF3111',program='80CF3110',
        source_sequence='80CEE0F4',source_group_path=[r['index'] for r in ancestry],
        pixel_sha256=PAIR[0],vertex_sha256=PAIR[1],program_sha256=PROGRAM_SHA,
        textures=refs,mask_exponent=1,source_uv_scale=1,source_distance_fade=True,
        source_angular_fade=True,angle_start=vs['cbuffer'][106][0],angle_span=vs['cbuffer'][107][0],
        source_trail_record_vectors=4,source_geometry_mode=2,
        source_normalized_age=True,source_age_cutoff=float(np.float32(.999)),
        source_age_gate_in_samples=False,source_emitter_duration=1.,
        source_emitter_uv_expression=expressions(program)[0],
        source_particle77=dict(value=1.,sequence='80CEE0F4',work_index=0,independent_from_age_gate=True),
        variants=[sample(program,seed,element) for seed in SEEDS],
        source_program_ir=program,source_producer_contract=proof_pin,
        scheduling_adapter='MC confirmed own projectile birth starts Work0; own authored one-second emitter clock, existing20Hz births and world history; native controlled-start and emission scheduler not replayed',
        scene_light_adapter='Existing neutral MC exposure/fog/atmosphere and soft-depth; original hard world depth retained',
        clock_adapter='Original stage4 host_scalar0 jitter evaluated once per track/frame from existing wrapped unpaused MC seconds',
        native_sequence_execution=False,native_emitter_complete=False,partial_effect=True,visual_acceptance=False)
