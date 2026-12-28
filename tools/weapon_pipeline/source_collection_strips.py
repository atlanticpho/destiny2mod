"""Offline particle VM bindings for direct barrel and effective content trails."""
from source_projectile_kinetic import machine
from source_projectile_effects import SEEDS
from source_motion import sha, u32
from source_lens_assets import native_mips
from shared_textures import import_texture
from particle_curves import decode
import numpy as np


# Exact PS and VS bytes. Vector counts come from the t2 particle stride.
LAYOUTS = {
    ('49539e791d696fa6de69d74b351a126fd99711393ea6254130c6fcc772c94908', 'f26767962b481657be681a1147a7b19bc609e6e6a3c30cbcb23e806ad47c1973'): (23, 8, 'e31364eb20754c709cdd459cc1e701822ce948926a659cc3a00a5ffbb6390897'),
    ('932c97729a189a92a58f2ab1ff2d242825f3ffe6ab6edabe2d85e41af38c2a39', '2037c146981c70b7acae3343b2611ac5c221e35851668894de2b277e4fda55a1'): (17, 7, "953f674c4510bfd21a2d72967c3e9209dac2e71c98fb3cf1af9c5c7523623848"),
    ('ea209a1e8d167c0e801d7dfec2cc1ac574d1b68a00c79f50147704b917578a08', 'ed21eea134959b7f4f76ed4ec01e97688144408d3a7b960cdc71e3371d7a6d81'): (20, 7, "af3babb553423a5aac57d2ca7e59a3d98e27ef20aa028d407469945d6a8c3343"),
    ('34a51329a27ca605855012c04823de8281d3bc8ef2b8ed927ecda6b2afd13356', 'aca3e55621b487f85a2e850d04082f4f57e4b7067ba88450b759f8564c6d2f4c'): (21, 5, "c2e1af9fcb81aed8c0e401b336d55153d9007c45eaa75b239776cf9880c1c373"),
    ('2c7fe0d263d8ed17be694f775aea776b0e4d480dc0f2d5302b7e3317f5ae977d', '267762a26346d064169f1f5f4c949399ef0b3dba346508e53f73dd5715bbd65a'): (16, 7, "9b1aae512d789cd823fc2d73695d0f8bba8548c575af13d204010f5d43fe3afd"),
    ('d5072496d64dbe087aee2a9ea7295d1fea1e974198f1f0c8403e2ea582076308', 'a434780ad4f1e332fdd09149c1026527ec83019bd9b4561a34a285fc8188fdaa'): (18, 7, "a99c5f271c6c7a65a2adea506de6cd3b67e2707c9e08ed3f4073395168aa47db"),
    ('1f0ca73c403cdf2abaa7ca755773b4f0b96576e19475ea3727e41e106e0a4e5f', '138ff155dbcc61e904be1c6d2666f90e9492a0ea8d7053cff5c506dc3ef95f89'): (19, 5, "042cba6db6b4b4f4bb90d624da4ba0de0b177f02571a8e586441e301fb4cf383"),
    ('feb1406e2586fe9b6f0b92b222aa97b2730e997e95aa84a731d2f2b440848e16', '6750b765bd82ff60e0f50a73bf1f692651650162c90817bbec2bf62ef2b3a65e'): (22, 10, "4db1a78e90eb5a1d2f56b83c062e0c7881f8661c68dc268a54f87fb09673c513"),
}


def sample(program, seed, element, mode):
    m = machine(program, seed, element)
    # Zero-initialized particle output, independent for every emission.
    for slot in range(10):
        m.banks[1, slot] = np.zeros(4)
    if mode == 23:
        # MC ordinary shot, full work strength, no special FF04497C multiplier.
        if program['descriptors'][2] != [5, 6]:
            raise ValueError('Unexpected emitter strength binding')
        m.channels['FF04497C'] = 0
        m.banks[5, 1][2] = 1.
    if mode == 19:
        m.channels['E729F6E8'] = 0  # neutral MC flight input, publisher unresolved
    for stage in (7, 0, 1, 6, 2, 3):
        m.stage(stage)
    lifetime = m.scalar(10)
    if not .001 < lifetime <= 5:
        raise ValueError('Invalid trail lifetime')
    bank, offset = program['descriptors'][0]
    rows = []
    for age in np.linspace(0, .999, 64):
        m.banks[bank, offset // 4][offset % 4] = age
        m.stage(4)
        p = lambda i: m.banks[1, i]
        u = lambda i: m.banks[5, i]
        uv, mask = p(0), [1, 1, 0, 0]
        strength, bias, dark = 1, 0, 0
        if mode == 17:
            tint = [.301696986, .507008016, .170847997]
            dark, width, gain = p(5)[:3]
        elif mode == 20:
            tint, dark = p(4)[:3], p(5)[3]
            width, gain = p(6)[:2]
        elif mode == 21:
            tint, uv = p(3)[:3], mask
            width, gain = p(4)[:2]
        elif mode == 16:
            tint, dark, width = p(4)[:3], p(5)[3], p(6)[0]
            gain, mask = u(3)[0], u(0)
        elif mode == 18:
            tint, dark, width = p(4)[:3], p(5)[3], u(2)[3]
            strength, gain = u(3)[:2]
            bias, uv, mask = p(6)[0], u(0), p(0)
        elif mode == 19:
            tint, uv = p(3)[:3], mask
            width, bias, strength, gain = p(4)
            dark = u(1)[3]  # original power divisor
        elif mode == 23:
            tint, width = p(4)[:3], p(6)[3]
            strength, gain = p(7)[:2]
            bias, dark = p(6)[1:3]  # distortion and white point
            mask = [1, 1, 0, 0]
        elif mode == 22:
            tint, mask = p(5)[:3], p(1)
            dark, width = p(8)[2:]
            strength, gain = p(9)[:2]
        else:
            raise ValueError(mode)
        row = [lifetime*age, width, 0, *tint, gain, strength, bias, dark, *uv, 1, 1, *mask]
        if len(row) != 20 or not np.isfinite(row).all() or not 0 <= width < 5:
            raise ValueError(('Invalid trail record', row))
        rows.append([round(float(x), 7) for x in row])
    return dict(seed=seed, lifetime=float(lifetime), samples=rows)


def compile_strip(folder, node, ancestry, tag, materials, shared, element):
    raw = (folder/'raw'/f'{tag}.bin').read_bytes()
    mt = f'{u32(raw, 24):08X}'
    mat = materials[mt]
    pair = tuple(sha((folder/'materials'/f'{mt}_{stage}.bin').read_bytes()) for stage in ('Pixel', 'Vertex'))
    mode, count, binding = LAYOUTS[pair]
    ps, vs = mat['stages']['Pixel'], mat['stages']['Vertex']
    if sha(bytes(ps['bytecode'] + vs['bytecode'])) != binding:
        raise ValueError('Different trail register routing')
    blend = mat['render_states']['blend']['BlendDesc'][0]
    sampler = ps['samplers'][-1]
    if not mat['render_states']['blend_enabled'] or [blend[k] for k in ('SourceBlend','DestinationBlend','BlendOperation','RenderTargetWriteMask')] != [2,6,1,15]:
        raise ValueError('Unexpected trail blend')
    if sampler['filter'] != 21 or sampler['mip_bias'] != -.5:
        raise ValueError('Unexpected trail sampler')
    refs = []
    for slot in range(1 if mode in (17, 20, 21) else 2):
        t = next(t for t in ps['textures'] if t['slot'] == slot)
        ref = import_texture(t['file'], shared)
        mips = native_mips(t, shared)
        if t['dimension'] != 'D2' or not mips or mips[0]['content_sha256'] != ref['content_sha256']:
            raise ValueError('Invalid original trail mip chain')
        ref.update(mips=mips, srgb=t['srgb'], wrap=[sampler['address_u']==1, sampler['address_v']==1],
                   lod=[-.5, sampler['min_lod'], min(sampler['max_lod'], len(mips)-1), 1.], native_filter=21)
        refs.append(ref)
    pt = f'{u32(raw, 0):08X}'
    program = decode((folder/'raw'/f'{pt}.bin').read_bytes())
    if (program['geometry_mode'],program['birth_transform'],program['render_transform']) != (4 if mode == 23 else 2,0,1):
        raise ValueError('Unexpected trail source frame')
    return dict(mode=mode, node=node['index'], particle=tag, material=mt, source_group_path=[r['index'] for r in ancestry],
                pixel_sha256=pair[0], vertex_sha256=pair[1], program=pt, program_sha256=program['source_sha256'],
                textures=refs, mask_exponent=1, source_uv_scale=1, source_distance_fade=mode == 23,
                source_angular_fade=mode != 23 and vs['cbuffer'][107][0] > 0,
                angle_start=0 if mode == 23 else vs['cbuffer'][106][0], angle_span=0 if mode == 23 else vs['cbuffer'][107][0], source_trail_record_vectors=count,
                variants=[sample(program, seed, element, mode) for seed in SEEDS])
