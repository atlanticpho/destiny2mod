"""Exact optional prism material; an unresolved native input is never a gain.

The two owned six-record programs share the pinned five-texture PS/VS family.
This converter retains the original alpha expression separately from its age
factor. It produces optional_source_layers, not an unconditional projectile
layer: namespace 811C9DC5:9F03B41A still requires its actual native publisher.
Ordinary elemental layers and their admission are unchanged.
"""
import argparse
import copy
from pathlib import Path
import numpy as np
from source_motion import read, write, sha, u32
from particle_curves import decode
from source_projectile_seven_vector import WrittenLaneMachine, pin
from source_projectile_kinetic import SEEDS
from source_prism_flash import uniform_expressions
from source_lens_assets import native_mips
from shared_textures import import_texture, install_references
from source_fire_effects import sequence_nodes
from inspect_clips import array
from decode_action_selectors import fnv

PAIR = ('a210bd88f12a7edc68b4dd038ab148167ea361570aaccab6df3c8df2c7d63441',
        'cc7514c2d302ae21245a4d9598927fcb42c02c0a899f02a6c754805bf4c82b08')
REGISTERS = (0, 1, 2, 3, 4, 5, 7, 8, 11, 12, 13)
OWN = {'80CF1854': (1685137410, '80CF184A', '80CEDB8F', 3, 5672, 3),
       '80CF1886': (4284533075, '80CF1880', '80CEE0F4', 9, 12360, 7)}


def leaves(n):
    yield n
    if 'arg' in n:
        yield from leaves(n['arg'])
    for child in n.get('args', []):
        yield from leaves(child)


def controls(program, seed, element):
    # The full symbolic material route retains host clocks. Only the unused
    # Generic7.w/Generic9 stores are excluded from the visible dependency slice.
    uniforms = uniform_expressions(program, REGISTERS, seed)
    for expression in uniforms:
        if any(n['op'] in ('channel', 'read', 'random') for n in leaves(expression)):
            raise ValueError('Unbound original palette material uniform')
    m = WrittenLaneMachine(program, element, seed)
    for stage in (7, 0):
        for row in program['stages'][stage]:
            if row['target'][:2] == [5, 9]:
                continue  # Actual PS/VS never read Generic9 or Generic7.w.
            m.apply(row)
    for row in program['stages'][6]:
        m.apply(row)
    for row in program['stages'][2]:
        if row['target'] == [2, 6, 2]:
            continue  # Born spherical angles are supplied by the actual host frame.
        m.apply(row)
    life = float(m.scalar(10))
    if not .001 < life < 5:
        raise ValueError('Invalid actual palette lifetime')
    alphas = [r for r in program['stages'][4] if r['target'] == [1, 5, 4]]
    if len(alphas) != 1 or alphas[0]['expression']['op'] != 'multiply':
        raise ValueError('Different owned source alpha expression')
    alpha = alphas[0]['expression']
    age_factor, gain = alpha['args']
    if any(n['op'] == 'channel' for n in leaves(age_factor)) or {
            n['key'] for n in leaves(gain) if n['op'] == 'channel'} != {'9F03B41A'}:
        raise ValueError('Original alpha cannot be separated from its actual named input')
    rows = []
    for age in np.linspace(0, 1, 64, dtype=np.float32):
        m.supply(1, 1, 7, [age])
        for row in program['stages'][4]:
            if row['target'] == [2, 2, 7]:
                continue  # Engine/reference centre, not a material control.
            if row is alphas[0]:
                continue  # Never evaluate the missing gain as one (or zero).
            m.apply(row)
        p = m.banks
        # ABI: half width; radiance/mask gain/bias; polar centre; separate
        # normalized-age gate and actual owned Work77; unmultiplied age alpha.
        values = [float(age * life), p[1, 4][3], 0., 1., 1., 1.,
                  p[1, 5][1], p[1, 3][2], p[1, 3][3], 0.,
                  p[1, 4][0], p[1, 4][1], 0., 0., 1., 1.,
                  float(m.evaluate(age_factor)[0]), 0., 0., 0.]
        if not np.isfinite(values).all() or not 0 < values[1] < 5:
            raise ValueError('Invalid owned palette controls')
        rows.append([float(v) for v in values])
    return dict(seed=seed, lifetime=life, samples=rows,
                uniform_expressions=uniforms), copy.deepcopy(alpha)


def compile_optional(ir_path, shared):
    ir_path = Path(ir_path)
    ir = read(ir_path)
    inventory, program_tag, sequence, work, offset, element = OWN[ir['particle']]
    if (int(ir['weapon']), ir['program'], ir['material']) != (inventory, program_tag, '80CF184D'):
        raise ValueError('Different owned palette branch')
    for source in [*ir['source_pins'], *ir['original_dx_bytecode']]:
        if pin(source['path']) != source:
            raise ValueError('Pinned original palette resource changed')
    if tuple(p['sha256'] for p in ir['original_dx_bytecode']) != PAIR:
        raise ValueError('Different complete original palette shader family')
    program_path = next(Path(p['path']) for p in ir['source_pins']
                        if Path(p['path']).name == program_tag + '.bin')
    raw = program_path.read_bytes()
    program = decode(raw)
    if program != ir['original_program'] or (program['geometry_mode'], program['birth_transform'],
            program['render_transform'], raw[0x150], program['descriptors'][37]) != (3, 0, 1, 2, [1, 12]):
        raise ValueError('Different complete original six-record/two-slice program')
    folder = program_path.parent.parent
    seq_path = folder / 'raw' / (sequence + '.bin')
    seq_raw = seq_path.read_bytes()
    nodes = sequence_nodes(seq_raw)
    node = next(n for n in nodes if n['group'] == 'work' and n['index'] == work)
    groups = {n['index']: n for n in nodes if n['group'] == 'group'}
    if node['offset'] != offset or node['particles'] != [ir['particle']]:
        raise ValueError('Different actual owned palette Work')
    ancestry = []
    p = node['parent']
    while p >= 0:
        group = groups[p]
        if group['schema'] != '808091E3' or group['start'] != 0:
            raise ValueError('Different original optional prism ancestry')
        ancestry.append(group)
        p = group['parent']
    if [g['name_hash'] for g in ancestry].count(fnv('prism')) != 1:
        raise ValueError('Optional layer has no original prism group')
    # Same current Work envelope/weight consumer as the already admitted mode12
    # and mode14 families; this checks this Work's own three literal curves.
    work_curves = []
    for rel in (0x38, 0x80, 0xc8):
        at = offset + rel
        code = bytes(seq_raw[a] for a in array(seq_raw, at, 1))
        constants = [seq_raw[a:a + 16] for a in array(seq_raw, at + 16, 16)]
        if code != bytes.fromhex('42004c00') or constants != [bytes.fromhex('0000803f') * 4]:
            raise ValueError('Actual palette Work envelope/weight changed')
        work_curves.append(dict(offset=at, bytecode=code.hex(), value=1.))
    if any(u32(seq_raw, offset + rel) for rel in (0x78, 0xc0)):
        raise ValueError('Actual palette Work fade changed')
    ps, vs = [ir['original_material_stages'][stage] for stage in ('Pixel', 'Vertex')]
    textures = []
    for slot in range(5):
        texture = next(t for t in ps['textures'] if t['slot'] == slot)
        sampler = next(s for s in ps['samplers'] if s['index'] == (1 if slot == 1 else 0))
        expected = (20, 3) if slot == 1 else (21, 1)
        if (sampler['filter'], sampler['address_u']) != expected or sampler['address_v'] != expected[1] or sampler['mip_bias'] != -.5 or sampler['max_anisotropy'] != 1:
            raise ValueError('Different original palette sampler')
        if texture['dimension'] != 'D2':
            raise ValueError('Different owned palette image dimension')
        ref = import_texture(texture['file'], shared)
        mips = native_mips(texture, shared)
        ref.update(slot=slot, mips=mips, srgb=texture['srgb'],
                   wrap=[sampler['address_u'] == 1, sampler['address_v'] == 1],
                   native_filter=sampler['filter'],
                   lod=[sampler['mip_bias'], sampler['min_lod'], len(mips) - 1, 1.])
        textures.append(ref)
    variants = []
    for seed in SEEDS:
        variant, alpha = controls(program, seed, element)
        variants.append(variant)
    return dict(mode=15, node=work, particle=ir['particle'], material=ir['material'],
        program=program_tag, program_sha256=program['source_sha256'],
        pixel_sha256=PAIR[0], vertex_sha256=PAIR[1], own_inventory=inventory,
        source_sequence=sequence, source_group_path=[g['index'] for g in ancestry],
        source_optional_qualification=dict(status='unresolved_native_publisher',
            branch='prism', namespace='811C9DC5', key='9F03B41A',
            alpha_expression=alpha, missing_value_is_not_zero=True,
            admission='retained_optional_layer_never_unconditionally_enabled'),
        source_geometry_mode=3, source_trail_record_vectors=6,
        source_birth_angles_required=True, source_birth_angles_descriptor=37,
        source_radial_slices=2, source_normalized_age=True,
        source_age_cutoff=float(np.float32(.999)), source_age_gate_in_samples=False,
        source_distance_fade=True, source_angular_fade=True,
        source_uv_scale=float(np.float32(.06)), angle_start=vs['cbuffer'][152][0],
        angle_span=vs['cbuffer'][153][0], mask_exponent=1.,
        source_particle77=dict(value=1., sequence=sequence, work_index=work,
            independent_from_age_gate=True, own_work_curves=work_curves),
        textures=textures, variants=variants,
        source_palette_tint_a=ps['cbuffer'][98], source_palette_tint_b=ps['cbuffer'][100],
        source_palette_parameters=[ps['cbuffer'][i][0] for i in (101, 108, 111, 122, 124, 125, 129, 135, 139)],
        source_program_ir=program, source_ir=pin(ir_path), source_sequence_pin=pin(seq_path),
        source_render_states=ir['original_render_states'],
        source_material_registers=list(REGISTERS),
        clock_adapter='Existing MC unpaused wrapped game clock for original host0/1; never replace by normalized particle age',
        birth_adapter='Existing actual MC immutable owner born frame and world path; source descriptor37 spherical frame, six records and two radial slices retained',
        scheduling_adapter='Existing accepted own projectile 20Hz births; original full effect-sequence scheduler not replayed',
        scene_light_adapter='Existing explicit isotropic white SH, no direct light, exposure1, fog/atmosphere0 and unobstructed soft intersection; MC world depth retained',
        runtime_material_converted=True, native_qualification_bound=False,
        ordinary_elemental_layer=False, visual_acceptance=False)


def install_optional(ir_paths, shared, resources, receipt):
    layers = [compile_optional(p, shared) for p in ir_paths]
    changed = []
    refs = []
    for layer in layers:
        path = Path(resources) / 'assets/destiny2_gunpack/native' / f"weapon_{layer['own_inventory']}_projectile_effects.json"
        profile = read(path)
        before = copy.deepcopy(profile['layers'])
        pending = [r for r in profile.get('optional_source_layers', [])
                   if r.get('particle') != layer['particle']]
        pending.append(layer)
        profile['optional_source_layers'] = pending
        profile['omitted'] = [r for r in profile.get('omitted', []) if r.get('particle') != layer['particle']]
        if profile['layers'] != before:
            raise AssertionError('Ordinary source layers changed')
        write(path, profile)
        changed.append(str(path))
        for t in layer['textures']:
            refs.extend([t, *t['mips']])
    textures = install_references(refs, shared, resources)
    result = dict(schema=1, converted_optional_layers=[dict(inventory=l['own_inventory'],
        particle=l['particle'], source_sequence=l['source_sequence'],
        source_optional_qualification=l['source_optional_qualification'],
        textures=len(l['textures']), variants=len(l['variants'])) for l in layers],
        changed_profiles=changed, installed_textures=textures,
        ordinary_layers_unchanged=True, mode14_unchanged=True,
        qualification_bound=False, client_started=False, GL_run=False, compiled=False)
    write(receipt, result)
    return result


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('ir', nargs=2, type=Path)
    p.add_argument('--shared', type=Path, required=True)
    p.add_argument('--resources', type=Path, required=True)
    p.add_argument('--receipt', type=Path, required=True)
    a = p.parse_args()
    result = install_optional(a.ir, a.shared, a.resources, a.receipt)
    print('Converted optional owned prism layers:', len(result['changed_profiles']), 'native input remains unbound')
