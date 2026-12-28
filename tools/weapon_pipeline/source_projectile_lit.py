"""Compile the source five-float4, lit/two-mask projectile GPU family.

Admission uses the complete original shader pair and exact TFX layout. Source
material colours, masks, noise, curves, clock and mip/sRGB state are preserved.
The native scene and emitter providers are deliberately explicit adapters;
neither the native emitter scheduler nor its Generic4 provider is recovered.
"""
import argparse
from pathlib import Path
import numpy as np
from source_motion import read, write, sha, u32
from particle_curves import decode, Machine
from source_projectile_kinetic import machine as source_machine, SEEDS
from source_prism_flash import uniform_expressions
from shared_textures import import_texture
from source_lens_assets import native_mips

PAIR = ('84ed5865f92a7ea041742ab63989cacab03e4bd4fa3addbf282aeaa381dd8164',
        '0144c36769d82726e04fa5440886e204b0d1a2b892f5234b1cb34421c66d9291')
# Exact original stasis sibling: its PS head ramp is linear at 5/12 rather
# than squared at 1/4; its VS does not multiply the secondary visibility lane.
STASIS_PAIR = ('42bca8293064d63eb8cdb79202eecc7a99512ebfa6e6444d8199d1b8f91919f9',
               '6ca28bbf78c9c09dda843c50f48eb7a2cc5c1b98025778e59a92b03b084caa40')
PAIRS = (PAIR, STASIS_PAIR)
PS_TFX = [91,0,88,33,91,1,88,34,91,2,88,35,91,3,88,36,91,4,88,37,75,26,0,82,9,75,26,2,82,11,75,26,3,82,12,75,26,7,82,16,93,98,41,26,31,82,125,93,83,41,0,82,127,93,41,41,0,66,0,1,85,0,93,9,41,26,93,8,41,0,93,145,41,0,3,66,1,3,40,3,82,124,66,2,84,0,4,93,37,41,0,84,0,4,32,12,82,131]
VS_TFX = [77,27,0,87,66,75,26,4,82,13,74,27,76,82,37,74,27,75,82,38,74,27,74,82,122,74,27,77,82,133]
UNIFORM_REGISTERS = (0,2,3)


class Float32Machine(Machine):
    """Keep original SIMD rounding at every native vector operation."""
    def evaluate(self,n):
        if n['op']=='lerp_const':
            x=self.evaluate(n['arg']);a,b=np.asarray(n['constants'],np.float32)
            return a+x*(b-a)
        if n['op']=='cubic':
            x,c=[self.evaluate(a) for a in n['args']]
            return (c[0]*x+c[1])*(x*x)+(c[2]*x+c[3])
        return np.asarray(super().evaluate(n),np.float32)


def machine(program,seed,element,seconds=0):
    original=source_machine(program,seed,element,seconds)
    result=Float32Machine.__new__(Float32Machine)
    result.__dict__.update(original.__dict__)
    result.banks={k:np.asarray(v,np.float32) for k,v in result.banks.items()}
    return result


def leaves(n):
    yield n
    if 'arg' in n:
        yield from leaves(n['arg'])
    for child in n.get('args',[]):
        yield from leaves(child)


def emitter_colour(program, seed, element, colours, emitter_z):
    """Preserve the unknown producer input so a future producer can bind it."""
    m=machine(program,seed,element)
    m.banks[5,4]=np.array([0,1,emitter_z,0],np.float32)
    for stage in (7,0,1):
        m.stage(stage)
    a,b=np.array(colours,np.float32)
    blend=np.float32(m.banks[5,7][0])
    tint=np.maximum((a+(b-a)*blend-np.float32(2.51188652e-7))
                    *np.float32(1.00000024),np.float32(0))
    return dict(generic4_z=float(emitter_z),blend=float(blend),linear_colour=tint.tolist(),
                normalized_rgb=(tint/np.sum(tint)).tolist())


def sample(program, seed, element, colours, noise):
    expressions = uniform_expressions(program, UNIFORM_REGISTERS, seed)
    colour_expression = uniform_expressions(program, [7], seed)[0]
    # Tint is an age curve, while the three transforms stay live at render.
    # A new clock-dependent colour requires another runtime uniform binding.
    if any(n['op']=='host_scalar' for n in leaves(colour_expression)):
        raise ValueError('Lit colour requires a live clock binding')
    for stage in (2,3,4,5,6):
        if any(w.get('target',[])[:2] in [[5,i] for i in UNIFORM_REGISTERS]
               for w in program['stages'][stage]):
            raise ValueError('Lit material transform changed outside its original stage')
    m = machine(program, seed, element)
    # Native Generic4 provider is unresolved. MC explicitly supplies an
    # unobstructed emitter (y=1), zero inherited age/control (x/z/w=0).
    # In particular z=0 selects the source colour curve at neutral emitter age.
    m.banks[5,4] = np.array([0,1,0,0],np.float32)
    for stage in (7,0,1,6,2,3):
        m.stage(stage)
    life = m.scalar(10)
    if not .001 < life <= 5:
        raise ValueError('Invalid original lit ribbon lifetime')
    a,b = np.array(colours,np.float32)
    rows,extra,blends = [],[],[]
    for age in np.linspace(0,.999,64):
        bank,index = program['descriptors'][0]
        m.banks[bank,index//4][index%4] = age
        m.stage(4)
        p = lambda i:m.banks[1,i]
        g = lambda i:m.banks[5,i]
        blend = np.float32(g(7)[0])
        tint = np.maximum((a+(b-a)*blend-np.float32(2.51188652e-7))
                          *np.float32(1.00000024),np.float32(0))
        # VS record4.yzw -> PS v5.xyz = width / mask gain / intensity;
        # record3 carries two mask gain/bias pairs. No angular gate exists.
        row = [life*age,p(4)[1],0,*tint,p(4)[3],p(4)[2],noise,
               float(p(1)[3]<=.999),*g(0),1,1,*g(2)]
        other = [life*age,*g(3),*p(3)]
        if len(row)!=20 or len(other)!=9 or not np.isfinite(row+other).all() or not 0<=row[1]<5:
            raise ValueError('Invalid original lit ribbon stream')
        rows.append([round(float(v),7) for v in row])
        extra.append([round(float(v),7) for v in other])
        blends.append(float(blend))
    return dict(seed=seed,lifetime=float(life),samples=rows,extra_samples=extra,
                uniform_expressions=expressions,source_colour_blend=blends)


def compile_layer(folder,node,ancestry,tag,materials,shared,element):
    folder = Path(folder)
    raw = (folder/'raw'/f'{tag}.bin').read_bytes()
    if len(raw)!=72 or read(folder/'raw'/f'{tag}.json')['metadata']['Reference']['Hash32']!=0x80806920:
        raise ValueError('Invalid original lit ribbon particle')
    material = f'{u32(raw,24):08X}'
    mat = materials[material]
    ps,vs = mat['stages']['Pixel'],mat['stages']['Vertex']
    pair = tuple(sha((folder/'materials'/f'{material}_{s}.bin').read_bytes()) for s in ('Pixel','Vertex'))
    vertex_tfx=VS_TFX if pair==PAIR else [77,27,0,87,66,74,27,76,82,37,74,27,75,82,38,74,27,74,82,122,74,27,77,82,133]
    if pair not in PAIRS or ps['bytecode']!=PS_TFX or vs['bytecode']!=vertex_tfx:
        raise ValueError('Original lit ribbon shader/TFX changed')
    blend = mat['render_states']['blend']['BlendDesc'][0]
    if not mat['render_states']['blend_enabled'] or any(blend[k]!=v for k,v in
            {'SourceBlend':2,'DestinationBlend':6,'BlendOperation':1,'RenderTargetWriteMask':15}.items()):
        raise ValueError('Original lit ribbon blend changed')
    sampler = next(s for s in ps['samplers'] if s['index']==0)
    if (sampler['filter'],sampler['address_u'],sampler['address_v'],sampler['address_w'],
        sampler['mip_bias'],sampler['min_lod'],sampler['max_anisotropy'])!=(21,1,1,1,-.5,0,1):
        raise ValueError('Original lit ribbon sampler changed')
    refs = []
    for slot in range(3):
        t = next(t for t in ps['textures'] if t['slot']==slot)
        if t['dimension']!='D2' or max(t['width'],t['height'])>2048:
            raise ValueError('Invalid original lit ribbon image')
        ref = import_texture(t['file'],shared)
        mips = native_mips(t,shared)
        if not mips or mips[0]['content_sha256']!=ref['content_sha256']:
            raise ValueError('Original lit ribbon mip mismatch')
        ref.update(mips=mips,srgb=t['srgb'],wrap=[True,True],native_filter=21,
                   lod=[sampler['mip_bias'],sampler['min_lod'],min(sampler['max_lod'],len(mips)-1),1.])
        refs.append(ref)
    colours = [ps['cbuffer'][i][:3] for i in (97,98)]
    noise = ps['cbuffer'][101][0]
    if not np.isfinite(colours).all() or not np.isfinite(noise) or noise<0:
        raise ValueError('Invalid original lit ribbon colour/noise constants')
    pt = f'{u32(raw,0):08X}'
    program = decode((folder/'raw'/f'{pt}.bin').read_bytes())
    if program['geometry_mode']!=2 or (program['birth_transform'],program['render_transform'])!=(0,1):
        raise ValueError('Original lit ribbon geometry/frame changed')
    return dict(mode=10,node=node['index'],particle=tag,material=material,
        source_group_path=[r['index'] for r in ancestry],pixel_sha256=pair[0],vertex_sha256=pair[1],
        program=pt,program_sha256=program['source_sha256'],textures=refs,
        mask_exponent=1,angle_start=0,angle_span=0,source_uv_scale=.0599999987,
        source_distance_fade=True,source_angular_fade=False,source_trail_record_vectors=5,
        source_linear_head_fade=pair==STASIS_PAIR,
        variants=[sample(program,seed,element,colours,noise) for seed in SEEDS],
        source_colour_constants=colours,source_noise_amplitude=noise,
        uniform_registers=list(UNIFORM_REGISTERS),
        uniform_bindings=['UVTransform','MaskTransform','NoiseTransform'],
        clock_adapter='MC unpaused seconds modulo 28800 -> decoded native host_scalar[1]',
        emitter_input_adapter={'Generic4':[0,1,0,0],
            'scope':'explicit MC unobstructed emitter and neutral inherited controls; native provider semantics unresolved; z=0 drives native Generic7.x colour curve'},
        source_colour_provider={'register':[5,7,0],
            'stage_1_writes':[w for w in program['stages'][1] if w.get('target',[])[:2]==[5,7]],
            'sensitivity':[emitter_colour(program,SEEDS[0],element,colours,z) for z in (0,.5,1)],
            'binding':'future producer can supply Generic4.z through emitter_colour; current MC adapter is explicitly zero'},
        geometry_adapter='MC world-metre camera-facing immutable trail history; original five-vector controls and distance attenuation; source VS tessellation unresolved',
        scene_light_adapter='white isotropic SH coefficients (0,0,0,1), direct light zero, exposure one, fog/atmosphere zero, unobstructed soft depth; MC hard world depth',
        scheduling_adapter='MC 20 Hz births; native emitter scheduler/provider unresolved',
        native_emitter_complete=False,visual_acceptance=False)


if __name__=='__main__':
    ap=argparse.ArgumentParser()
    ap.add_argument('--folder',required=True);ap.add_argument('--particle',default='80A6CA1D')
    ap.add_argument('--element',type=int,default=1);ap.add_argument('--shared',required=True)
    ap.add_argument('--output',required=True)
    a=ap.parse_args();folder=Path(a.folder)
    materials={m['material']:m for m in read(folder/'materials/materials.json')}
    result=compile_layer(folder,{'index':-1},[],a.particle,materials,a.shared,a.element)
    write(Path(a.output),result)
    print({'output':a.output,'mode':result['mode'],'variants':len(result['variants'])})
