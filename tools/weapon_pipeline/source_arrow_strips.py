"""Original seven/ten-vector elemental arrow strips, selected by both GPU stages."""
from source_projectile_ribbons import machine, decode, SEEDS
from source_motion import sha, u32
from source_lens_assets import native_mips
from shared_textures import import_texture
import numpy as np

ARROW_LAYOUTS = {
    ('a42dc1e41f5611bddec2e5ccc3b69247673366fa16995b6f7745c2a77e4e7fb2',
     'fd474de84af9f76b36ac01c77a4b1c4c6757726e2c132a16236d37c175591455'): 10,
    ('896554ddb616eafb1ab844d380cc34834af00dac8f63616b676ae2767970200c',
     'ac90691bb725608276d667c68121edb8b31d00785590d07f02c43d755013fd96'): 7,
}


def sample(program, seed, element, vectors):
    m = machine(program, seed, element)
    # Flight adapter only. The MC shot path ends at impact. No target record
    # is supplied during flight. This does not identify native contact semantics.
    m.channels['FCE565B9'] = 0
    for stage in (7, 0, 1, 6, 2, 3):
        m.stage(stage)
    lifetime = m.scalar(10)
    if not .001 < lifetime <= 5 or 'host_scalar' in str(program['stages']):
        raise ValueError('Unexpected arrow timing')
    bank, offset = program['descriptors'][0]
    rows = []
    for age in np.linspace(0, .999, 64):
        m.banks[bank, offset // 4][offset % 4] = age
        m.stage(4)
        p = lambda i: m.banks[1, i]
        if vectors == 10:
            tint, dark, width, alpha, gain, mask = p(5)[:3], p(7)[3], *p(8)[:3], p(1)
        else:
            tint, dark = p(4)[:3], p(5)[3]
            width, alpha = p(6)[:2]
            # Pixel TFX writes material vectors 0 and 4 to b0[9] and b0[13].
            gain, mask = m.banks[5, 4][0], m.banks[5, 0]
        row = [lifetime*age, width, 0, *tint, gain, alpha, 0, dark, *p(0), 1, 1, *mask]
        if len(row) != 20 or not np.isfinite(row).all() or not 0 <= width < 5:
            raise ValueError('Invalid arrow particle record')
        rows.append([round(float(x), 7) for x in row])
    return dict(seed=seed, lifetime=float(lifetime), samples=rows)


def compile_arrow(folder, node, ancestry, tag, materials, shared, element):
    raw = (folder/'raw'/f'{tag}.bin').read_bytes()
    mt = f'{u32(raw, 24):08X}'
    mat = materials[mt]
    pair = tuple(sha((folder/'materials'/f'{mt}_{stage}.bin').read_bytes()) for stage in ('Pixel', 'Vertex'))
    count = ARROW_LAYOUTS[pair]
    ps, vs = mat['stages']['Pixel'], mat['stages']['Vertex']
    expected = [91, 0, 88, 33, 91, 1, 88, 34] + ([75, 26, 0, 82, 9, 75, 26, 4, 82, 13] if count == 7 else [])
    if ps['bytecode'] != expected or vs['bytecode'] != [77,27,0,87,66,74,27,76,82,37,74,27,75,82,38,74,27,74,82,105,74,27,77,82,116]:
        raise ValueError('Arrow TFX routing differs')
    blend = mat['render_states']['blend']['BlendDesc'][0]
    sampler = next(s for s in ps['samplers'] if s['index'] == 1)
    if not mat['render_states']['blend_enabled'] or [blend[k] for k in ('SourceBlend','DestinationBlend','BlendOperation','RenderTargetWriteMask')] != [2,6,1,15]:
        raise ValueError('Arrow blend differs')
    if sampler['filter'] != 21 or sampler['mip_bias'] != -.5:
        raise ValueError('Arrow sampler differs')
    refs = []
    for slot in range(2):
        t = next(t for t in ps['textures'] if t['slot'] == slot)
        ref = import_texture(t['file'], shared)
        mips = native_mips(t, shared)
        if t['dimension'] != 'D2' or not mips or mips[0]['content_sha256'] != ref['content_sha256']:
            raise ValueError('Invalid original arrow mip chain')
        ref.update(mips=mips, srgb=t['srgb'], wrap=[sampler['address_u']==1, sampler['address_v']==1],
                   lod=[-.5, sampler['min_lod'], min(sampler['max_lod'], len(mips)-1), 1.], native_filter=21)
        refs.append(ref)
    pt = f'{u32(raw, 0):08X}'
    program = decode((folder/'raw'/f'{pt}.bin').read_bytes())
    if (program['geometry_mode'],program['birth_transform'],program['render_transform']) != (2,0,1):
        raise ValueError('Arrow source frame differs')
    return dict(mode=16, node=node['index'], particle=tag, material=mt, source_group_path=[r['index'] for r in ancestry],
                pixel_sha256=pair[0], vertex_sha256=pair[1], program=pt, program_sha256=program['source_sha256'],
                textures=refs, mask_exponent=1, source_uv_scale=1, source_distance_fade=False, source_angular_fade=True,
                angle_start=vs['cbuffer'][98][0], angle_span=vs['cbuffer'][99][0], source_trail_record_vectors=count,
                variants=[sample(program, seed, element, count) for seed in SEEDS])
