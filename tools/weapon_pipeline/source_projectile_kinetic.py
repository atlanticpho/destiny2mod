"""Compile the original five-float4 kinetic ribbon family, without weapon IDs.

The source program's host scalar 1 is an engine clock (28800 second period).
Its expressions stay live per variation. MC clock, trail history and emission
scheduling are explicit adapters, not claims of recovered native scheduling.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
import numpy as np
from source_motion import read, write, sha, u32
from particle_curves import decode, Machine
from source_prism_flash import uniform_expressions
from shared_textures import import_texture
from source_lens_assets import native_mips

PAIR = ('31aae034ee737bb2a4f563d8d4f8c6b8be34fc2aa1ccf96ba3d2f8a24afb2f1c',
        '29c9f45f81d2c907697d885bdc8c25cc547f59e883a9f8bbff90d52a3fc1fc85')
PS_TFX = [91,0,88,33,91,1,88,34,91,2,88,35,75,26,0,82,9,75,26,2,82,11,75,26,3,82,12,75,26,5,82,14,93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12,82,120]
VS_TFX = [77,27,0,87,66,74,27,76,82,37,74,27,75,82,38,74,27,74,82,119,74,27,77,82,122]
SEEDS = (123,456,789,1357,2468,31415,27182,65535)
DAMAGE_CHANNEL = {1:0,2:2,3:1,4:3,6:5,7:6}
UNIFORM_REGISTERS = (0,2,3)


def machine(program, seed, element, seconds=0):
    m = Machine(program, {'49FCE899':DAMAGE_CHANNEL[element]}, seed,
                host_scalars={1:float(seconds) % 28800},
                transforms={0:np.array([[0,0,0,0],[0,0,0,1]],np.float32)})
    for bank in (2,5):
        for i in range(12):
            m.banks[bank,i] = np.zeros(4)
    return m


def sample(program, seed, element):
    # Keep stage-4 particle controls in samples; uniform rows are not sampled
    # at clock zero. They are independent closed ASTs with the same seed.
    expressions = uniform_expressions(program, UNIFORM_REGISTERS, seed)
    for stage in (2,3,4,5,6):
        if any(w.get('target',[])[:2] in [[5,i] for i in UNIFORM_REGISTERS]
               for w in program['stages'][stage]):
            raise ValueError('Kinetic uniforms require an additional stage binding')
    m = machine(program, seed, element)
    for stage in (7,0,1,6,2,3):
        m.stage(stage)
    life = m.scalar(10)
    if not .001 < life <= 5:
        raise ValueError('Invalid kinetic lifetime')
    rows, extra = [], []
    for age in np.linspace(0,.999,64):
        bank,index = program['descriptors'][0]
        m.banks[bank,index//4][index%4] = age
        m.stage(4)
        p = lambda i:m.banks[1,i]
        g = lambda i:m.banks[5,i]
        row = [life*age,p(4)[1],0,*g(5)[:3],p(4)[3],p(4)[2],.100000001,
               1 if p(1)[3] <= .999 else 0,*g(0),1,1,*g(2)]
        other = [life*age,*g(3),*p(3)]
        if len(row)!=20 or len(other)!=9 or not np.isfinite(row+other).all() or not 0<=row[1]<5:
            raise ValueError('Invalid kinetic stream')
        rows.append([round(float(v),7) for v in row])
        extra.append([round(float(v),7) for v in other])
    return dict(seed=seed,lifetime=float(life),samples=rows,extra_samples=extra,
                uniform_expressions=expressions)


def compile_layer(folder,node,ancestry,tag,materials,shared,element):
    folder = _project_path(Path(folder))
    raw = (folder/'raw'/f'{tag}.bin').read_bytes()
    if len(raw)!=72 or read(folder/'raw'/f'{tag}.json')['metadata']['Reference']['Hash32']!=0x80806920:
        raise ValueError('Invalid native kinetic particle')
    material = f'{u32(raw,24):08X}'
    mat = materials[material]
    pair = tuple(sha((folder/'materials'/f'{material}_{s}.bin').read_bytes()) for s in ('Pixel','Vertex'))
    if pair != PAIR:
        raise ValueError('Kinetic source shader changed')
    ps,vs = mat['stages']['Pixel'],mat['stages']['Vertex']
    if ps['bytecode']!=PS_TFX or vs['bytecode']!=VS_TFX:
        raise ValueError('Kinetic material TFX changed')
    blend = mat['render_states']['blend']['BlendDesc'][0]
    if not mat['render_states']['blend_enabled'] or any(blend[k]!=v for k,v in
            {'SourceBlend':2,'DestinationBlend':6,'BlendOperation':1,'RenderTargetWriteMask':15}.items()):
        raise ValueError('Kinetic native blend changed')
    sampler = next(s for s in ps['samplers'] if s['index']==0)
    if sampler['filter']!=21 or sampler['address_u']!=1 or sampler['address_v']!=1:
        raise ValueError('Kinetic sampler changed')
    if abs(ps['cbuffer'][98][0]-.1)>1e-7:
        raise ValueError('Kinetic noise amplitude changed')
    refs = []
    for slot in range(3):
        t = next(t for t in ps['textures'] if t['slot']==slot)
        if t['dimension']!='D2' or max(t['width'],t['height'])>2048:
            raise ValueError('Invalid kinetic image')
        ref = import_texture(t['file'],shared)
        mips = native_mips(t,shared)
        if not mips or mips[0]['content_sha256']!=ref['content_sha256']:
            raise ValueError('Kinetic original mip mismatch')
        ref.update(mips=mips,srgb=t['srgb'],wrap=[True,True],
                   lod=[sampler['mip_bias'],sampler['min_lod'],min(sampler['max_lod'],len(mips)-1),1.])
        refs.append(ref)
    pt = f'{u32(raw,0):08X}'
    program = decode((folder/'raw'/f'{pt}.bin').read_bytes())
    if program['geometry_mode']!=2 or (program['birth_transform'],program['render_transform'])!=(0,1):
        raise ValueError('Kinetic original geometry/frame changed')
    return dict(mode=4,node=node['index'],particle=tag,material=material,
        source_group_path=[r['index'] for r in ancestry],pixel_sha256=pair[0],vertex_sha256=pair[1],
        program=pt,program_sha256=program['source_sha256'],textures=refs,
        mask_exponent=2.20000005,angle_start=0,angle_span=0,
        variants=[sample(program,seed,element) for seed in SEEDS],
        uniform_registers=list(UNIFORM_REGISTERS),
        uniform_bindings=['UVTransform','MaskTransform','NoiseTransform'],
        clock_adapter='MC unpaused seconds modulo 28800 -> decoded native host_scalar[1]',
        clock_source='build/weapon-followup-20261007/eyes/particle-host1-native.json',
        source_trail_record_vectors=5,
        geometry_adapter='MC cumulative world distance and camera-facing trail history; native five-float4 control layout',
        scene_light_adapter='neutral exposure/fog/soft-depth; retain MC hard world depth',
        scheduling_adapter='MC projectile birth/update scheduling; native emitter scheduler not recovered',
        native_emitter_complete=False,visual_acceptance=False)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--folder',required=True)
    ap.add_argument('--sequence',default='80A6C9FE')
    ap.add_argument('--particle',default='80A6C9FC')
    ap.add_argument('--element',type=int,default=1)
    ap.add_argument('--shared',required=True)
    ap.add_argument('--output',required=True)
    a = ap.parse_args()
    from source_fire_effects import sequence_nodes
    folder = _project_path(Path(a.folder))
    nodes = sequence_nodes((folder/'raw'/f'{a.sequence}.bin').read_bytes())
    node = next(n for n in nodes if a.particle in n.get('particles',[]))
    groups = {n['index']:n for n in nodes if n['group']=='group'}
    ancestry=[];parent=node['parent']
    while parent>=0:
        if parent in [g['index'] for g in ancestry]:
            raise ValueError('Cyclic source ancestry')
        g=groups[parent];ancestry.append(g);parent=g['parent']
    materials = {m['material']:m for m in read(folder/'materials/materials.json')}
    result = compile_layer(folder,node,ancestry,a.particle,materials,a.shared,a.element)
    result['source_sequence']=a.sequence
    write(_project_path(Path(a.output)),result)
    print({'output':a.output,'node':node['index'],'variants':len(result['variants']),
           'clock':'per-variant live host_scalar[1] expressions'})


if __name__=='__main__':
    main()
