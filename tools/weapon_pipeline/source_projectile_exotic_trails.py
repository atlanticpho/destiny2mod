"""Two exact original six-vector trail siblings, selected by full DXBC hashes.

No inventory-name/element resemblance routes a shader. Original particle curves,
TFX bindings, texture formats/mips and sampler state remain source inputs. The
host explicitly supplies world history, births and neutral scene/emitter inputs;
this does not restore controlled sequence starts or native emission scheduling.
"""
from pathlib import Path
import numpy as np
from source_motion import read, sha, u32
from particle_curves import decode
from source_projectile_lit import machine, leaves
from source_projectile_kinetic import SEEDS
from source_prism_flash import uniform_expressions
from source_lens_assets import native_mips
from shared_textures import import_texture

CROSSBOW_PAIR = ('593d74599023fccc6aa877c6d203463aa51d35342d242c8c7fa50dc1ea74f73d',
                 '0881d3e07816885c6041b7819a9b51074ce7244fbbfbc8bf2c8902719069492e')
LIT_PAIR = ('c13f73c819fc3ae5063eb606f420d78aac399b4131052d66a50bf929ae8803ff',
            '3604ed45a787e62619671f85b42754ea5f53e78154ed96e9e83c4bbd33fd5c4d')
PAIRS = (CROSSBOW_PAIR, LIT_PAIR)
ENV = [93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12]
CROSSBOW_PS = [91,0,88,33,91,1,88,34,91,2,88,35,75,26,1,82,10]+ENV+[82,114]
CROSSBOW_VS = [77,27,0,87,66,74,27,76,82,37,74,27,75,82,38,74,27,74,82,113,74,27,77,82,126]
LIT_PS = [91,0,88,33,91,1,88,34,91,2,88,35,91,3,88,36,91,4,88,37,75,26,0,82,9,75,26,2,82,11,75,26,3,82,12,75,26,5,82,14,75,26,6,82,15,75,26,9,82,18,93,98,41,26,31,82,125,93,83,41,0,82,127,93,41,41,0,66,0,1,85,0,93,9,41,26,93,8,41,0,93,145,41,0,3,66,1,3,40,3,82,124,66,2,84,0,4,93,37,41,0,84,0,4,32,12,82,131]
LIT_VS = [77,27,0,87,66,75,26,6,82,15,74,27,76,82,37,74,27,75,82,38,74,27,74,82,122,74,27,77,82,133]


def sample(program, seed, element, lit, mask_gain, noise):
    registers = (0,2,3) if lit else ()
    expressions = uniform_expressions(program, registers, seed)
    for stage in (2,3,4,5,6):
        if any(w.get('target',[])[:2] in [[5,i] for i in registers]
               for w in program['stages'][stage]):
            raise ValueError('Original exotic material uniforms changed outside stage one')
    # A clock may affect exported transforms, but never a sampled control/tint.
    for si, stage in enumerate(program['stages']):
        for w in stage:
            if any(n['op']=='host_scalar' for n in leaves(w['expression'])) and si!=1:
                raise ValueError('Exotic clock escapes live material transforms')
    m=machine(program,seed,element)
    if lit:
        # Generic6.w is retained by the source RGB partial store and multiplies
        # VS visibility. The actual producer is not restored: MC supplies an
        # unobstructed emitter. Generic5.w / Generic7.x stay explicit zeroes.
        m.banks[5,6][3]=1
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10)
    if not .001<life<=5:raise ValueError('Invalid original exotic trail lifetime')
    rows,extra=[],[]
    for age in np.linspace(0,.999,64):
        bank,index=program['descriptors'][0];m.banks[bank,index//4][index%4]=age;m.stage(4)
        p=lambda i:m.banks[1,i]
        g=lambda i:m.banks[5,i]
        if lit:
            # Source PS lerps Generic6.rgb -> Generic5.rgb by Generic9.z.
            # Source VS reads record4.yzw, record3 masks and Generic6.w.
            blend=np.float32(g(9)[2])
            tint=np.maximum((g(6)[:3]+blend*(g(5)[:3]-g(6)[:3])
                    -np.float32(2.51188652e-7))*np.float32(1.00000024),np.float32(0))
            row=[life*age,p(4)[1],0,*tint,p(4)[3],p(4)[2],noise,
                 float(p(1)[3]<=.999),*g(0),g(6)[3],1,*g(2)]
            extra.append([round(float(v),7) for v in [life*age,*g(3),*p(3)]])
        else:
            # Original VS literally adds normalized world-side * +/-0.12.
            # PS v5.y is record5.x (the DXBC resource swizzle is yzwx),
            # not particle5.y. Preserve source cb129.x mask gain as well.
            row=[life*age,.119999997,0,*g(1)[:3],p(5)[0],mask_gain,0,0,
                 *p(0),float(p(2)[3]<=.999),1,0,0,0,0]
        if len(row)!=20 or not np.isfinite(row).all() or not 0<=row[1]<5:
            raise ValueError('Invalid original exotic trail controls')
        rows.append([round(float(v),7) for v in row])
    result=dict(seed=seed,lifetime=float(life),samples=rows)
    if lit:result.update(extra_samples=extra,uniform_expressions=expressions)
    return result


def compile_layer(folder,node,ancestry,tag,materials,shared,element):
    folder=Path(folder);raw=(folder/'raw'/f'{tag}.bin').read_bytes()
    if len(raw)!=72 or read(folder/'raw'/f'{tag}.json')['metadata']['Reference']['Hash32']!=0x80806920:
        raise ValueError('Invalid original exotic trail particle')
    material=f'{u32(raw,24):08X}';mat=materials[material]
    pair=tuple(sha((folder/'materials'/f'{material}_{s}.bin').read_bytes()) for s in ('Pixel','Vertex'))
    if pair not in PAIRS:raise ValueError('Unimplemented original exotic GPU pair')
    lit=pair==LIT_PAIR;ps,vs=mat['stages']['Pixel'],mat['stages']['Vertex']
    if ps['bytecode']!=(LIT_PS if lit else CROSSBOW_PS) or vs['bytecode']!=(LIT_VS if lit else CROSSBOW_VS):
        raise ValueError('Original exotic trail TFX changed')
    blend=mat['render_states']['blend']['BlendDesc'][0]
    if not mat['render_states']['blend_enabled'] or any(blend[k]!=v for k,v in
            {'SourceBlend':2,'DestinationBlend':6,'BlendOperation':1,'RenderTargetWriteMask':15}.items()):
        raise ValueError('Original exotic trail blend changed')
    sampler=next(s for s in ps['samplers'] if s['index']==(0 if lit else 2))
    if (sampler['filter'],sampler['address_u'],sampler['address_v'],sampler['address_w'],
        sampler['mip_bias'],sampler['min_lod'],sampler['max_anisotropy'])!=(21,1,1,1,-.5,0,1):
        raise ValueError('Original exotic trail sampler changed')
    refs=[]
    for slot in range(3 if lit else 2):
        t=next(t for t in ps['textures'] if t['slot']==slot)
        if t['dimension']!='D2' or max(t['width'],t['height'])>2048:raise ValueError('Invalid original exotic image')
        ref=import_texture(t['file'],shared);mips=native_mips(t,shared)
        if not mips or mips[0]['content_sha256']!=ref['content_sha256']:raise ValueError('Original exotic mip mismatch')
        ref.update(mips=mips,srgb=t['srgb'],wrap=[True,True],native_filter=21,
                   lod=[sampler['mip_bias'],sampler['min_lod'],min(sampler['max_lod'],len(mips)-1),1.])
        refs.append(ref)
    pt=f'{u32(raw,0):08X}';program=decode((folder/'raw'/f'{pt}.bin').read_bytes())
    if program['geometry_mode']!=2 or (program['birth_transform'],program['render_transform'])!=(0,1):
        raise ValueError('Original exotic trail geometry/frame changed')
    mask_gain=1 if lit else ps['cbuffer'][129][0];noise=ps['cbuffer'][101][0] if lit else 0
    result=dict(mode=10 if lit else 6,node=node['index'],particle=tag,material=material,
        source_group_path=[r['index'] for r in ancestry],pixel_sha256=pair[0],vertex_sha256=pair[1],
        program=pt,program_sha256=program['source_sha256'],textures=refs,
        mask_exponent=1 if lit else 1/ps['cbuffer'][125][0],
        source_uv_scale=.0599999987 if lit else .00499999989,
        source_distance_fade=True,source_angular_fade=not lit,
        angle_start=0 if lit else vs['cbuffer'][106][0],angle_span=0 if lit else vs['cbuffer'][107][0],
        source_linear_head_fade=lit,source_trail_record_vectors=6,
        variants=[sample(program,seed,element,lit,mask_gain,noise) for seed in SEEDS],
        scheduling_adapter='MC confirmed projectile world path and 20Hz births; original controlled starts/emitter scheduler unresolved',
        geometry_adapter='MC immutable world-metre history and camera-facing ribbons; source six-vector controls',
        scene_light_adapter='neutral exposure/fog/soft depth and white isotropic SH; MC hard world depth',
        native_emitter_complete=False,visual_acceptance=False)
    if lit:result.update(uniform_registers=[0,2,3],uniform_bindings=['UVTransform','MaskTransform','NoiseTransform'],
        emitter_input_adapter={'Generic6.w':1,'Generic5.w':0,'Generic7.x':0,
            'scope':'explicit MC unobstructed visibility and neutral inherited controls; actual native producers unresolved'})
    return result
