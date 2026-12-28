"""Source-owned uniform GBuffer surfaces at the existing MC cold state.

These programs read material/dye constant buffers, not entity texture plates.
Keep their decoded live expressions alongside the explicit cold export scope;
the snapshot is not a reconstruction of the native engine's live getters.
"""
import copy
import hashlib
import json
import math
import re
from pathlib import Path

from reticle_material import decode, evaluate, thermal_live as live


PIXEL = '4cd2eaed42376a191b1a2eab87f3f5de52dca915ef2a55b5410f5835685416ca'
# Only the compared source emission-selector row differs between these PSes.
THERMAL_PROGRAMS = {
    PIXEL: 1,
    'd54179872f422aedc3342250b70684461757aebc489260689b0e59cb7e1a87b3': 0,
}
STATIC_PROGRAMS = {
    '55de2a2b34ec33a0515a2cfce801307797ba4e1b4a8da44886ef8f743ac0afa5':
        dict(rows=37, smooth=36, metal=35, ao=None),
    'cd346447aeaf8a22877bb38537970845b0c8a093d4ba1e995ff2a2e7fa104230':
        dict(rows=1, smooth=None, metal=None, ao=None),
    '539ee96daa030477af642207f050f02475cc6d905710f85d89a05968cf392f96':
        dict(rows=35, smooth=34, metal=33, ao=3),
    '2ba5ff5512d467965d3ebcab37b562f2e37edea5c079c2090ca11d8cb5599f6f':
        dict(rows=45, smooth=44, metal=None, ao=None),
}
PALETTE_PIXEL = 'c2df94875a2735de910c9852170105ca403f3a07ae1903063c8b9104d94e91c0'
PROGRAMS = frozenset(THERMAL_PROGRAMS) | frozenset(STATIC_PROGRAMS) | {PALETTE_PIXEL}
THERMAL_ALIASES = {
    'CD887E17': 'MC_RENEGADES_HEAT',
    '03961246': 'MC_RENEGADES_OVERHEATED',
    'FAA7B860': 'MC_RENEGADES_VENTING',
}


def read(path):
    return json.loads(Path(path).read_text(encoding='utf-8-sig'))


def sat(value):
    return min(1., max(0., value))


def vector_rows(rows, count, name):
    if len(rows) < count or any(len(row) != 4 or not all(math.isfinite(float(x)) for x in row)
                                for row in rows):
        raise ValueError(f'{name}: source finite float4 rows required')
    return [[float(x) for x in row] for row in rows[:count]]


def expression_inputs(expression):
    result = [expression] if expression.get('op') == 'input' else []
    for arg in expression.get('args', []):
        result += expression_inputs(arg)
    if 'arg' in expression:
        result += expression_inputs(expression['arg'])
    return result


def cold_expression(expression, inputs):
    """Fold the explicit MC cold inputs while retaining every time input."""
    result = copy.deepcopy(expression)
    if result.get('op') == 'input' and result.get('kind') == 'object_channel':
        return dict(op='constant', value=inputs[result['key']][:])
    if 'args' in result:
        result['args'] = [cold_expression(arg, inputs) for arg in result['args']]
    if 'arg' in result:
        result['arg'] = cold_expression(result['arg'], inputs)
    # Native Lerp stack order is target, base, fraction. A cold branch can
    # discard a time pulse without replacing the original live expression.
    if result['op'] == 'lerp' and result['args'][2]['op'] == 'constant':
        fraction = result['args'][2]['value']
        if all(x == 0 for x in fraction):
            return result['args'][1]
        if all(x == 1 for x in fraction):
            return result['args'][0]
    if not expression_inputs(result):
        return dict(op='constant', value=evaluate(result, {}))
    return result


def surface_channels(cb0, cb7, emission_selector_index=1):
    """The identified PS colour/material equations, with no UV texture input.

    Base and emission add back to source o0.rgb. Coverage is opaque geometry;
    source o0.w encodes a material index and must not become texture alpha.
    """
    cb0 = vector_rows(cb0, 8, 'cb0')
    cb7 = vector_rows(cb7, 8, 'cb7')
    raw_color = [cb7[3][i] * sat(cb0[2][i] * 4) + sat(cb0[2][i] - .25) for i in range(3)]
    selected = 5 if abs(cb0[7][0] - cb0[emission_selector_index][0]) < 9.99999975e-6 else 6
    raw_emission = cb0[selected][:3]
    gain = 1 - sat(max(a + b for a, b in zip(raw_color, raw_emission)) - 1)
    combined = [a * gain + b for a, b in zip(raw_color, raw_emission)]
    divisor = max(1., max(combined))
    base = [a * gain / divisor for a in raw_color]
    emission = [b / divisor for b in raw_emission]
    native = [v / divisor for v in combined]
    metal = sat(cb7[5][3])
    smooth = sat(cb0[1][0])
    smooth = sat(cb7[7][1] * smooth + cb7[7][0])
    smooth = sat(cb7[7][3] * smooth + cb7[7][2])
    aa = sat(cb7[6][1])
    if cb7[6][1] > 9.99999975e-5:
        smooth = min(smooth, ((-2 * aa - .200000003) * smooth) * -5.00250101 - 2 * aa)
    material_index = (cb7[6][0] + 128.5) / 256 if cb7[6][0] >= 0 and metal <= .0500000007 else 0.
    o2y = .5 * (1 + sat(math.log2(max(raw_emission) + .0078125) * .0769230798 + .538461566))
    intensity = 2 ** (sat(o2y * 2 - 1.00784314) * 13 - 7) - .0078125
    return dict(color=base, native_color=native, raw_color=raw_color, raw_emission=raw_emission,
                alpha=1., metal=metal, rough=1 - smooth, smoothness=smooth,
                emission=emission, native_emission=[v * intensity for v in native],
                o2y=o2y, emission_intensity=intensity, normal=[.5, .5, 1.], ao=1.,
                source_material_index=material_index, selected_emission_row=selected)


def rgba8_channels(channels):
    """The eight existing native-GBuffer PNG channels, without a plate read.

    RGB colour files use sRGB storage. Material/normal/specular/scalar files
    contain numeric data. The native emission fallback uses the existing
    o0/o2y reconstruction; the source emission vector remains separate above.
    """
    def byte(value):
        return int(math.floor(sat(value) * 255 + .5))
    def rgb(values):
        return [byte(v * 12.92 if v <= .0031308 else 1.055 * max(0., v) ** (1 / 2.4) - .055)
                for v in values]
    rough = byte(channels['rough'])
    metal = byte(channels['metal'])
    emission = rgb(channels['native_emission'])
    intensity = channels['emission_intensity']
    coverage=byte(channels['alpha'])
    return dict(color=rgb(channels['native_color']) + [coverage],
                n=[byte(channels['normal'][0]), byte(channels['normal'][1]), byte(channels['ao']), 255],
                s=[byte(channels['smoothness']), 255 if channels['metal'] >= .5 else 10, 0,
                   max(1, int(math.floor(sat(intensity) * 254 + .5))) if intensity > 0 else 255],
                r=[rough, rough, rough, 255], m=[metal, metal, metal, 255],
                i=[byte(channels['source_material_index']), metal, byte(channels['o2y']), coverage],
                emission=emission + [255 if max(emission) > 0 else 0],
                dye_base=rgb(channels['raw_color']) + [byte(channels['ao'])])


def cold_surface(source, record):
    """Return a uniform surface recipe, or None for another original program.

    b7 comes from the actual selected raw dye's slot, rather than the different
    63-row PlayerGear packing. The MC cold state is HeatWeaponState.COLD; the
    original thermal curves are evaluated before computing any output channel.
    """
    source = Path(source)
    part = record['part']
    tag = part['material']
    binary = source / 'materials' / f'{tag}_Pixel.bin'
    if not binary.exists():
        return None
    pixel = hashlib.sha256(binary.read_bytes()).hexdigest()
    if pixel not in PROGRAMS:
        return None
    text = (source / 'materials' / f'{tag}_Pixel.hlsl').read_text(encoding='utf-8-sig')
    if re.search(r'register\s*\(\s*[ts]\d+\s*\)|\.(?:Sample\w*|Load|Gather\w*)\s*\(', text):
        raise ValueError(f'{tag}: original texture-free shader declarations differ')
    materials = read(source / 'materials' / 'materials.json')
    rows = [m for m in materials if m['material'] == tag]
    if len(rows) != 1:
        raise ValueError(f'{tag}: unique owned material required')
    stage = rows[0]['stages']['Pixel']
    if stage['buffer_slot'] != 0 or stage['textures'] or stage['samplers']:
        raise ValueError(f'{tag}: texture-free material input layout differs')
    vm = decode(dict(stage, tfx_bytecode=stage['bytecode']))
    if pixel in STATIC_PROGRAMS or pixel == PALETTE_PIXEL:
        indices = STATIC_PROGRAMS.get(pixel, dict(rows=5, smooth=None, metal=None, ao=None))
        cb0 = vector_rows(stage['cbuffer'], indices['rows'], tag + ' static material cb0')
        snapshot=dict(policy='source_static_constants')
        if pixel == PALETTE_PIXEL:
            expected={('vec4',None,1,26),('object_channel','49FCE899',None,None)}
            actual={(x['kind'],x.get('key'),x.get('extern'),x.get('index')) for x in vm.get('inputs',[])}
            if vm['status']!='decoded' or set(vm['outputs'])!={'1','4'} or actual!=expected:
                raise ValueError(f'{tag}: source element/Frame26 material program differs')
            from source_world_effects import DAMAGE_CHANNEL
            api=read(source.parent/'api_inventory.json');element=api['element']
            # Reuse the existing static weapon export palette and its neutral
            # scene Frame26 policy; this does not recover native screen dither.
            inputs={'49FCE899':[float(DAMAGE_CHANNEL[element])]*4,'1:26:vec4':[0.]*4}
            for key,row in vm['outputs'].items():cb0[int(key)]=evaluate(row['expression'],inputs)
            snapshot=dict(policy='existing_MC_element_palette_and_offline_Frame26_neutral',
                          element=element,inputs=inputs,native_frame26_producer_recovered=False,
                          source_screen_dither_recovered=False)
        elif stage['bytecode'] or vm.get('inputs') or vm.get('outputs'):
            raise ValueError(f'{tag}: static source material unexpectedly has a live program')
        color = [cb0[0][i]+cb0[1][i] for i in range(3)] if pixel==PALETTE_PIXEL else cb0[0][:3]
        alpha=float(cb0[2][0]>=cb0[3][0]) if pixel==PALETTE_PIXEL else 1.
        smooth = sat(cb0[indices['smooth']][0]) if indices['smooth'] is not None else 0.
        metal = sat(cb0[indices['metal']][0]) if indices['metal'] is not None else 0.
        ao = sat(cb0[indices['ao']][0]) if indices['ao'] is not None else 1.
        channels = dict(color=color[:], native_color=color[:], raw_color=color[:], raw_emission=[0., 0., 0.],
                        alpha=alpha, metal=metal, rough=1-smooth, smoothness=smooth,
                        emission=[0., 0., 0.], native_emission=[0., 0., 0.],
                        o2y=.5*ao, emission_intensity=0., normal=[.5, .5, 1.], ao=ao,
                        source_material_index=0., selected_emission_row=None)
        recipe = dict(kind='texture_free_static', source_pixel_sha256=pixel, source_texture_reads=[],
                      source_rows=dict(color=[0,1] if pixel==PALETTE_PIXEL else 0,
                                       smoothness=indices['smooth'], metal=indices['metal'], ao=indices['ao']),
                      source_tfx=vm, normal_source='geometry normal only; no normal-map texture read',
                      coverage='opaque source geometry; source o0.w is a material index, not opacity',
                      snapshot=snapshot,
                      scope='Original material constants and explicit existing MC palette snapshot; no texture input')
        return dict(pixel=pixel, channels=channels, rgba8=rgba8_channels(channels), recipe=recipe,
                    constant_buffers={0: cb0}, source_texture_reads=[], normal_texture=False, uniform=True)
    cb0 = vector_rows(stage['cbuffer'], 8, tag + ' material cb0')
    expected = {('object_channel', key, None, None) for key in THERMAL_ALIASES}
    expected.add(('float', None, 1, 1))
    actual = {(x['kind'], x.get('key'), x.get('extern'), x.get('index')) for x in vm.get('inputs', [])}
    if vm['status'] != 'decoded' or set(vm['outputs']) != {'5', '6', '7'} or actual != expected:
        raise ValueError(f'{tag}: original thermal material program differs')
    dye_source = read(source / 'dye_source.json')
    dyes = [d for d in dye_source['weapon_dyes'] if d['stages']['Pixel']['buffer_slot'] == 7]
    if len(dyes) != 1:
        raise ValueError(f'{tag}: unique selected dye bound to source b7 required')
    dye = dyes[0]
    dye_stage = dye['stages']['Pixel']
    if dye_stage['bytecode']:
        raise ValueError(f'{tag}: selected dye has an unevaluated live b7 program')
    cb7 = vector_rows(dye_stage['cbuffer'], 8, tag + ' selected dye b7')
    for index, field in ((3, 'PrimaryAlbedoTint'), (5, 'PrimaryMaterialParams'),
                         (6, 'PrimaryMaterialAdvancedParams'), (7, 'PrimaryRoughnessRemap')):
        if cb7[index] != [float(x) for x in dye['fields'][field]]:
            raise ValueError(f'{tag}: selected dye b7 field layout differs')
    # This is the existing per-stack MC adapter's actual initialization, not
    # source_material_inputs.compile_outputs' neutral-input folding policy.
    inputs = {name: [0.] * 4 for name in THERMAL_ALIASES.values()}
    inputs['1:1:float'] = 0.
    lowered = {key: live(row['expression']) for key, row in vm['outputs'].items()}
    for key, expression in lowered.items():
        cb0[int(key)] = evaluate(expression, inputs)
    selector = THERMAL_PROGRAMS[pixel]
    channels = surface_channels(cb0, cb7, selector)
    selected = str(channels['selected_emission_row'])
    # The cold branch selects row6. Its RGB has no Frame/time input, while the
    # unused row5 pulse remains preserved in the live expressions below.
    selected_cold = cold_expression(lowered[selected], inputs)
    if any(x['kind'] == 'float' for x in expression_inputs(selected_cold)):
        raise ValueError(f'{tag}: cold exported colour unexpectedly depends on time')
    snapshot = dict(policy='existing_MC_HeatWeaponState_COLD', heat=0., overheated=False,
                    venting=False, frame_seconds=0., native_live_getters_recovered=False,
                    cold_colour_time_independent=True,
                    producer='HeatWeapons.state(stack) -> HeatWeaponState.COLD when GUN_HEAT is absent')
    recipe = dict(kind='texture_free_cold', source_pixel_sha256=pixel, source_texture_reads=[],
                  emission_selector_cb_index=selector,
                  normal_source='geometry normal only; no normal-map texture read',
                  coverage='opaque source geometry; source o0.w is a material index, not opacity',
                  selected_dye=dict(hash=dye['hash'], channel=dye['channel'], buffer_slot=7,
                                    source_binding=copy.deepcopy(dye['source_binding'])),
                  snapshot=snapshot, source_tfx=vm, mc_live_outputs=lowered,
                  cold_selected_emission_expression=selected_cold,
                  thermal_aliases=THERMAL_ALIASES.copy(),
                  scope='Uniform source surface at the existing MC cold state; full heat/vent appearance is not exported')
    return dict(pixel=pixel, channels=channels, rgba8=rgba8_channels(channels), recipe=recipe,
                constant_buffers={0: cb0, 7: cb7}, source_texture_reads=[],
                normal_texture=False, uniform=True)
