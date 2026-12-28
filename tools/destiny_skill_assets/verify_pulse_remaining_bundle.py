"""Verify the separate color-candidate and raw-buffer HTML study.

Reads original resource bytes and the recorded native CPU/material cases; does
not execute an exporter or modify either frozen preview. Only writes
analysis/html_remaining/bundle_check.json. --require-browser also requires
matching packaged-HTML browser evidence, including output-mode isolation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import base64
import hashlib
import io
import json
import math
import re
import sqlite3
import struct
from pathlib import Path

from PIL import Image

import verify_pulse_layer_bundle as common

ROOT = _project_path(Path(__file__)).resolve().parents[2]
SOURCE = _project_path(ROOT / 'art/abilities/d2_pulse_86657')
BASE = SOURCE / 'analysis/html_layers'
OLD = SOURCE / 'analysis/html_repro'
DEST = SOURCE / 'analysis/html_remaining'
REMAINING = SOURCE / 'analysis/remaining_inputs'
GRAPH = SOURCE / 'analysis/remaining_graph'
FROZEN_BASE_HTML_SHA = '0e0cbc03fe6c326f5ef6a8fe8859c90e5402f750b7f7fcc3bcab0aa216c62367'
FROZEN_OLD_HTML_SHA = 'dae6870881568040d1d8dcf6dd33b95d2eab799518cac81b25245fe4439af680'
BASE_IDS = ['lightning', 'shell', 'core_sheet', 'core_network', 'radial_particles']
ADMITTED = dict(work1=(1, '80F2EFFF', '80F2EFFE', '80FEA024', '80FEB75E', '80FEA023', 8),
                work20=(20, '80FEA2C8', '80C23ABA', '80FEA2CA', '80FEA2CC', '80FEB900', 5))

sha = common.sha
read_json = common.read_json
assignment = common.assignment
records = common.records
check_files = common.check_files
u32 = common.u32
bits = common.bits
f32 = common.f32
finite = common.finite
typed_array = common.typed_array
raw = common.raw
source_work = common.source_work


def frozen_check(assets, manifest):
    """Compare saved baselines and their exact copied assets/data, without writes."""
    assert sha((_project_path(BASE / 'pulse-preview.html')).read_bytes()) == FROZEN_BASE_HTML_SHA
    assert sha((OLD / 'pulse-preview.html').read_bytes()) == FROZEN_OLD_HTML_SHA
    assert manifest['baseline_html_sha256'] == FROZEN_BASE_HTML_SHA
    assert manifest['baseline_bundle_sha256'] == sha((_project_path(BASE / 'bundle_check.json')).read_bytes())
    frozen = read_json(_project_path(BASE / 'bundle_check.json'))
    assert frozen['passed'] and frozen['browser']['verified']
    assert frozen['html_sha256'] == FROZEN_BASE_HTML_SHA
    check_files(frozen['files'], BASE)
    base_manifest = read_json(_project_path(BASE / 'asset_manifest.json'))
    old_manifest = read_json(OLD / 'asset_manifest.json')
    check_files(base_manifest['source_files'], ROOT)
    check_files(old_manifest['source_files'], ROOT)
    check_files(base_manifest['output_files'], BASE)
    native_sources = []
    for path, output_base in [(OLD / 'inputs_manifest.json', ROOT),
                              (_project_path(BASE / 'inputs_manifest.json'), BASE),
                              (_project_path(BASE / 'gpu_inputs_manifest.json'), ROOT)]:
        inputs = read_json(path)
        check_files(inputs['sourceFiles'], ROOT)
        check_files(inputs['tools'], ROOT)
        check_files(inputs['outputs'], output_base)
        native_sources += records(inputs['sourceFiles'])
    baseline = assignment(_project_path(BASE / 'assets.js'), 'D2_PULSE_ASSETS')
    assert [l['id'] for l in baseline['layers']] == BASE_IDS
    assert assets['layers'][:5] == baseline['layers']
    assert assets['mesh'] == baseline['mesh'] and assets['samplers'] == baseline['samplers']
    for group in ('textures', 'shaders', 'materials'):
        for key, record in baseline[group].items():
            assert assets[group][key] == record, 'Frozen asset changed: ' + group + '/' + key
    copies = 0
    for path in sorted((_project_path(BASE / 'assets')).iterdir()):
        if path.is_file():
            assert (DEST / 'assets' / path.name).read_bytes() == path.read_bytes(), path.name
            copies += 1
    for name in ('data.js', 'data-extra.js', 'data-gpu.js'):
        assert (DEST / name).read_bytes() == (_project_path(BASE / name)).read_bytes(), name
    return dict(frozen_html_sha256=FROZEN_BASE_HTML_SHA, frozen_two_layer_html_sha256=FROZEN_OLD_HTML_SHA,
                unchanged_asset_files=copies, unchanged_data_scripts=3), base_manifest['source_files'] + old_manifest['source_files'] + native_sources


def decode_tfx(code, literals):
    """Independent limited stack decoder for the actual admitted TFX opcodes."""
    stack, output, offset = [], [], 0
    while offset < len(code):
        start, opcode = offset, code[offset]
        offset += 1
        if opcode in (0x3c, 0x3d):
            extern, index = code[offset:offset + 2]
            offset += 2
            stack.append(dict(kind='extern_float' if opcode == 0x3c else 'extern_vec4', extern=extern, index=index))
        elif opcode == 0x34:
            index = code[offset]
            offset += 1
            stack.append(dict(kind='constant_vec4', index=index, value=literals[index]))
        elif opcode in (2, 3):
            right, left = stack.pop(), stack.pop()
            stack.append(dict(kind='subtract' if opcode == 2 else 'multiply', left=left, right=right))
        elif opcode in (0x43, 0x49):
            value = code[offset]
            offset += 1
            assert len(stack) == 1
            target = dict(kind='cb0', register=value) if opcode == 0x43 else dict(kind='sampler', encoded=value, stage=value >> 5, slot=value & 31)
            output.append(dict(offset=start, destination=target, source=stack.pop()))
        elif opcode == 0x4c:
            stack.append(dict(kind='sampler_table_entry', index=code[offset]))
            offset += 1
        else:
            raise AssertionError(f'Unsupported source material opcode {opcode:02X} at {start:X}')
    assert not stack
    return output


def vector_array(data, offset):
    return [list(struct.unpack_from('<4f', data, row)) for row in typed_array(data, offset, 16, 0x80800090)]


def sampler_desc(payload):
    fields = struct.unpack('<4IfII6f', payload)
    return dict(filter=fields[0], address_u=fields[1], address_v=fields[2], address_w=fields[3],
                mip_lod_bias=fields[4], max_anisotropy=fields[5], comparison=fields[6],
                border=list(fields[7:11]), min_lod=fields[11], max_lod=fields[12])


def textures_check(assets, source_rows):
    """Check every original mip, including the new uncompressed DXGI28 map."""
    levels = 0
    for tag, texture in assets['textures'].items():
        header = raw(tag, source_rows)
        fmt = u32(header, 4)
        width, height, depth, layers = struct.unpack_from('<4H', header, 14)
        assert fmt in (28, 29, 71, 72, 77, 78, 80, 83) and depth == layers == 1
        assert fmt == texture['dxgi'] and (width, height) == (texture['width'], texture['height'])
        assert header[23] == texture['mip_count'] == len(texture['levels'])
        assert texture['source_large_mip_count'] == header[24]
        assert texture['srgb'] == (fmt in (29, 72, 78))
        assert texture['webgl_internal_format'] == ('SRGB8_ALPHA8' if texture['srgb'] else 'RGBA8')
        assert not texture['mip_generation'] and not texture['vertical_flip'] and not texture['browser_color_conversion']
        large = u32(header, 0x24)
        tags = ([f'{large:08X}'] if large not in (0, 0xffffffff) else []) + [common.package_reference(tag)]
        assert [p['tag'] for p in texture['pieces']] == tags
        parts = []
        for piece in texture['pieces']:
            blob = raw(piece['tag'], source_rows)
            assert len(blob) == piece['bytes'] and sha(blob) == piece['sha256']
            parts.append(blob)
        payload = b''.join(parts)
        assert len(payload) == u32(header, 0)
        original_dds = (DEST / 'assets' / (tag + '.dds')).read_bytes()
        assert original_dds[:4] == b'DDS ' and u32(original_dds, 128) == fmt
        # The historical DDS export retains only a prefix of the mip chain.
        # Read all mip bytes from the original package pieces instead.
        assert original_dds[148:] == payload[:len(original_dds) - 148]
        source_dds = [_project_path(ROOT / r['path']) for r in source_rows if _project_path(Path(r['path'])).name == tag + '.dds' and '/textures/' in r['path'].replace('\\', '/')]
        assert source_dds and all(p.read_bytes() == original_dds for p in source_dds)
        offset, sizes = 0, []
        for index, row in enumerate(texture['levels']):
            w, h = max(1, width >> index), max(1, height >> index)
            size = w * h * 4 if fmt in (28, 29) else max(1, (w + 3) // 4) * max(1, (h + 3) // 4) * (16 if fmt in (77, 78, 83) else 8)
            sizes.append(size)
            assert row['level'] == index and (row['width'], row['height']) == (w, h)
            assert row['encoded_offset'] == offset and row['encoded_bytes'] == size
            blocks = payload[offset:offset + size]
            assert sha(blocks) == row['encoded_sha256']
            rgba = base64.b64decode(row['rgba_base64'], validate=True)
            assert len(rgba) == w * h * 4 and sha(rgba) == row['rgba_sha256']
            if fmt in (28, 29):
                decoded = blocks
            else:
                dds = bytearray(original_dds[:148])
                struct.pack_into('<II', dds, 12, h, w)
                struct.pack_into('<I', dds, 28, 1)
                struct.pack_into('<I', dds, 128, {72: 71, 78: 77}.get(fmt, fmt))
                with Image.open(io.BytesIO(dds + blocks)) as image:
                    image.load()
                    if fmt == 80:
                        red = image.convert('L')
                        zero = Image.new('L', image.size, 0)
                        decoded = Image.merge('RGBA', (red, zero, zero, Image.new('L', image.size, 255))).tobytes()
                    elif fmt == 83:
                        red, green, _, _ = image.convert('RGBA').split()
                        decoded = Image.merge('RGBA', (red, green, Image.new('L', image.size, 0), Image.new('L', image.size, 255))).tobytes()
                    else:
                        decoded = image.convert('RGBA').tobytes()
            assert decoded == rgba, 'Original mip decode differs: ' + tag + '/' + str(index)
            with Image.open(DEST / row['png']) as image:
                assert image.convert('RGBA').tobytes() == rgba
                assert ('srgb' in image.info) == texture['srgb']
            offset += size
            levels += 1
        assert offset == len(payload)
        if len(parts) == 2:
            assert len(parts[0]) == sum(sizes[:header[24]])
    baseline = assignment(_project_path(BASE / 'assets.js'), 'D2_PULSE_ASSETS')
    baseline_mips = sum(t['mip_count'] for t in baseline['textures'].values())
    return dict(textures=len(assets['textures']), mip_levels=levels, frozen_five_layer_mips=baseline_mips,
                additional_mips=levels - baseline_mips, decoded_original_mips_verified=True, generated_mips=False)


def materials_check(assets, source_rows):
    result = {}
    for layer in assets['layers'][5:]:
        name = layer['id']
        path = SOURCE / layer['bindingFile']
        document = read_json(path)
        assert document['liveOriginalInputsVerified'] is False and document['native_vs_cases'] == 3
        check_files(document['source_files'], ROOT)
        source_rows += records(document['source_files'])
        record = next(m for m in document['materials'] if m['tag'] == layer['material'])
        material = raw(layer['material'], source_rows)
        assert sha(material) == record['material_sha256']
        actual = assets['materials'][name]
        assert actual['originalMaterialVmVerified']
        cases_count = 0
        for stage, code_off, literal_off, inline_off, sampler_off, buffer_off in [
                ('vs', 0x68, 0x78, 0x98, 0x88, 0xcc),
                ('ps', 0x2e8, 0x2f8, 0x318, 0x308, 0x34c)]:
            saved = record['stages'][stage]
            code = bytes(material[row] for row in typed_array(material, code_off, 1, 0x80800009))
            literals = vector_array(material, literal_off)
            assert saved['expression_offset'] == code_off and saved['literal_constant_offset'] == literal_off
            assert code.hex() == saved['code_hex'] == actual['bindingCodeHex'][stage]
            assert literals == saved['literal_constants']
            decoded = decode_tfx(code, literals)
            assert decoded == saved['assignments'] == actual['bindings'][stage]
            inline = vector_array(material, inline_off)
            default = saved['shader_cb0_default_source']
            header = u32(material, buffer_off)
            if header not in (0, 0xffffffff):
                assert default['kind'] == 'package_buffer' and default['field_offset'] == buffer_off
                assert default['header'] == f'{header:08X}' and default['inline_array_is_not_shader_cb0']
                assert common.package_reference(default['header']) == default['buffer']
                blob = raw(default['buffer'], source_rows)
                assert len(blob) == default['bytes'] and sha(blob) == default['sha256']
                assert u32(raw(default['header'], source_rows), 0) == len(blob)
                values = [list(v) for v in struct.iter_unpack('<4f', blob)]
                assert values != inline
            else:
                assert default == dict(kind='inline_array', field_offset=inline_off)
                values = inline
            assert len(inline) == saved['inline_default_vectors']
            assert values == saved['shader_cb0_defaults'] == actual[stage]
            native = saved.get('native_execution')
            if native:
                assert stage == 'vs' and native['passed'] and not native['original_code_modified']
                assert native['original_function'] == '0125C830' and native['live_input_capture'] is False
                assert len(native['cases']) == 3
                for section in native['original_section_sources']:
                    assert sha((_project_path(ROOT / 'build/native-d2-probe' / section['file'])).read_bytes()) == section['sha256']
                for case in native['cases']:
                    assert case['bit_equal']
                    outputs = {r['register']: r for r in case['outputs']}
                    assert set(outputs) == {a['destination']['register'] for a in decoded if a['destination']['kind'] == 'cb0'}
                    for item in decoded:
                        value = common.expression(item['source'], case)
                        row = outputs[item['destination']['register']]
                        assert [bits(x) for x in value] == row['bits'] == [bits(x) for x in row['value']]
                    cases_count += 1
            source_samplers = list(typed_array(material, sampler_off, 16, 0x808073F3))
            assert len(source_samplers) == len(saved['samplers'])
            for index, sampler in enumerate(saved['samplers']):
                assert sampler['index'] == index
                assert f'{u32(material, source_samplers[index]):08X}' == sampler['header']
                assert common.package_reference(sampler['header']) == sampler['payload']
                payload = raw(sampler['payload'], source_rows)
                assert sha(payload) == sampler['payload_sha256'] and sampler_desc(payload) == sampler['desc']
                assert sampler['desc']['mip_lod_bias'] == -.5
        ps = record['stages']['ps']
        slots = {a['destination']['slot']: ps['samplers'][a['source']['index']]
                 for a in ps['assignments'] if a['destination']['kind'] == 'sampler'}
        assert layer['textureSamplerHeaders'] == [slots[slot]['header'] for slot in layer['textureSamplerSlots']]
        for slot in layer['textureSamplerSlots']:
            record_sampler = slots[slot]
            assert assets['sourceSamplerDescs'][record_sampler['header']] == record_sampler
        if name == 'work1':
            assert layer['textureSamplerSlots'] == [1, 1]
            assert next(a for a in actual['bindings']['vs'] if a['destination']['register'] == 81)['source'] == dict(kind='extern_float', extern=26, index=77)
            expression = next(a['source'] for a in actual['bindings']['vs'] if a['destination']['register'] == 101)
            assert expression['kind'] == 'subtract' and expression['right']['kind'] == 'multiply'
            assert expression['right']['left'] == dict(kind='extern_float', extern=26, index=71)
            assert expression['left']['value'] == [f32(.3), 1, 1, 1]
            assert expression['right']['right']['value'] == [f32(1.301), 3, 3, 3]
            test = dict(synthetic_extern26_float71=0)
            assert common.expression(expression, test) == [f32(.3), 1, 1, 1]
        else:
            assert name == 'work20' and layer['textureSamplerSlots'] == [1, 2, 1]
            assert layer['textureSamplerHeaders'] == ['80C70B8E', '80C70B99', '80C70B8E']
            clamp = slots[2]
            assert clamp['payload'] == '80C70B98'
            assert clamp['desc']['filter'] == 21
            assert [clamp['desc']['address_' + axis] for axis in 'uvw'] == [3, 3, 3]
            assert record['stages']['ps']['shader_cb0_default_source']['kind'] == 'package_buffer'
        result[name] = dict(native_vs_cases=cases_count, original_tfx_ast_verified=True,
                            shader_cb0_default_source={s: record['stages'][s]['shader_cb0_default_source']['kind'] for s in ('vs', 'ps')},
                            texture_sampler_headers=layer['textureSamplerHeaders'])
    return result


def cpu_check_one(name, layer, samples, check, source_rows):
    program = raw(layer['program'], source_rows)
    particle = source_work(layer, source_rows)
    count = program[0x48]
    assert count == program[0x142] == layer['attributeCount'] == samples['attributeCount'] == check['attributes']
    assert all(u32(particle, offset) == 0xffffffff for offset in (4, 8, 16))
    semantics = {f'{offset:02X}': dict(bank=program[0x80 + offset], scalar=program[0x81 + offset]) for offset in range(0, 0x6e, 2)}
    assert layer['sourceSemantics'] == samples['sourceSemantics'] == semantics
    assert layer['nativeStageByteCounts'] == list(struct.unpack_from('<8H', program, 0x70))
    assert not layer['originalLiveEventVerified'] and not layer['layerRoleVerified']
    assert samples['finite'] and samples['maxAgeError'] == check['maxAgeError'] == 0
    for section in samples['nativeCodeSources']:
        assert sha((_project_path(ROOT / 'build/native-d2-probe' / section['file'])).read_bytes()) == section['sha256']
    defaults = vector_array(program, 8)
    updates = {(r['frame'], r['id']): r for r in samples['nativeUpdates']}
    assert len(updates) == len(samples['nativeUpdates'])
    finite_values = 0
    previous = -1
    seen, alive, birth_times = set(), set(), {}
    maximum = births = 0
    for index, frame in enumerate(layer['frames']):
        assert math.isfinite(frame['time']) and frame['time'] > previous
        assert frame['time'] == index / 240
        previous = frame['time']
        assert math.isfinite(frame['dt']) and 0 <= frame['dt'] <= f32(1 / 240)
        assert frame['nativeBank6'] == defaults and frame['recordWeight'] == 1
        assert isinstance(frame['emitterEnabled'], bool) and len(frame['emitterBank5']) == 7
        for row in frame['emitterBank5']:
            finite(row, 4)
        current = {p['id'] for p in frame['particles']}
        assert len(current) == len(frame['particles'])
        born = current - seen
        assert len(born) == frame['birthCount']
        assert set(frame['retiredIds']) == alive - current
        assert frame['occupancyBeforeBirth'] == len(current) - len(born)
        seen |= current
        alive = current
        births += len(born)
        maximum = max(maximum, len(current))
        for p in frame['particles']:
            assert len(p['attributes']) == count
            assert math.isfinite(p['lifetime']) and p['lifetime'] > 0 and 0 <= p['age'] < 1
            assert p['ageSeconds'] == f32(f32(p['age']) * f32(p['lifetime']))
            finite(p['position'], 3)
            finite(p['velocity'], 3)
            for row in p['attributes']:
                finite(row, 4)
                finite_values += 4
            flat = [value for row in p['attributes'] for value in row]
            for field, offset, width in [('age', 0, 1), ('position', 0x0c, 3), ('velocity', 0x0e, 3)]:
                bank, scalar = program[0x80 + offset:0x82 + offset]
                assert bank == 1
                assert flat[scalar:scalar + width] == ([p[field]] if width == 1 else p[field])
            sample = updates[(index, p['id'])]
            assert sample['attributes'] == p['attributes'] and sample['age'] == p['age']
            assert sample['position'] == p['position'] and sample['velocity'] == p['velocity']
            if p['id'] in born:
                birth_times[p['id']] = frame['time']
                assert p['bornAt'] == frame['time'] and p['age'] == 0
    assert births == check['births'] == samples['totalBirths'] == len(samples['births'])
    assert maximum == check['maxAlive'] == samples['maxAlive']
    assert len(layer['frames']) == check['frames'] and finite_values == check['finiteAttributeValues']
    assert previous == layer['playbackDurationSeconds']
    seed = samples['seedAfterEmitterInitialization']
    rng_draws = 0
    for birth in samples['births']:
        assert birth_times[birth['id']] == birth['bornAt'] and birth['seedBefore'] == seed
        total = 0
        for phase in birth['rngPhases']:
            assert phase['seedBefore'] == seed and phase['rngDraws'] >= 0
            for _ in range(phase['rngDraws']):
                seed = (seed * 1664525 + 1013904223) & 0xffffffff
            assert phase['seedAfter'] == seed
            total += phase['rngDraws']
            snapshot = phase['nativeBankSnapshot']
            assert snapshot['bank6'] == defaults and len(snapshot['attributes']) == count
            for bank in ('attributes', 'bank2', 'bank3', 'bank6'):
                for row in snapshot[bank]:
                    finite(row, 4)
        assert seed == birth['seedAfter'] and total == birth['rngDraws']
        rng_draws += total
    for sample in samples['nativeUpdates']:
        assert [[bits(x) for x in row] for row in sample['attributes']] == sample['attributesBits']
        assert sample['ageError'] == 0 and len(sample['attributes']) == count
    if name == 'work1':
        start = math.ceil(layer['sourceWorkStartField'] * 240) / 240
        assert layer['manualActivationSeconds'] == samples['manualActivationSeconds'] == start
        assert samples['nativeCounterNotCalledBeforeActivation'] and samples['firstCounterDt'] == 0
        for frame in layer['frames']:
            if frame['time'] < start:
                assert not frame['nativeCounterExecuted'] and not frame['birthCount']
            if frame['manualFirstActivation']:
                assert frame['time'] == start and frame['dt'] == 0 and frame['birthCount'] == samples['initialBurst']
    return dict(frames=len(layer['frames']), attribute_vec4_count=count, births=births, maximum_alive=maximum,
                finite_attribute_values=finite_values, native_updates=len(samples['nativeUpdates']), birth_rng_draws=rng_draws,
                original_descriptor_mappings_verified=True, native_samples_bit_checked=True)


def inputs_check(assets, source_rows):
    result = {}
    manifest = read_json(REMAINING / 'inputs_manifest.json')
    assert (DEST / 'remaining_inputs_manifest.json').read_bytes() == (REMAINING / 'inputs_manifest.json').read_bytes()
    check_files(manifest['sourceFiles'], ROOT)
    check_files(manifest['tools'], ROOT)
    check_files(manifest['outputs'], REMAINING)
    data = assignment(DEST / 'data-remaining.js', 'D2_PULSE_REMAINING_DATA')
    assert (DEST / 'data-remaining.js').read_bytes() == (REMAINING / 'data-remaining.js').read_bytes()
    source_rows += records(manifest['sourceFiles'])
    graph_manifest = read_json(GRAPH / 'work20_inputs_manifest.json')
    for group in ('sourceFiles', 'tools', 'outputs'):
        check_files(graph_manifest[group], ROOT)
    source_rows += records(graph_manifest['sourceFiles'])
    original = (GRAPH / 'data-work20.js').read_bytes().decode('utf-8-sig')
    assert original.count('window.D2_PULSE_REMAINING_DATA') == 1
    renamed = original.replace('window.D2_PULSE_REMAINING_DATA', 'window.D2_PULSE_WORK20_DATA')
    # write_text on Windows adds CR to the exporter trailing CRLF. Permit
    # trailing whitespace only; the full JSON payload and global must match.
    assert (DEST / 'data-work20.js').read_bytes().decode('utf-8-sig').strip() == renamed.strip()
    work20 = assignment(DEST / 'data-work20.js', 'D2_PULSE_WORK20_DATA')
    assert list(work20['layers']) == ['work20']
    for doc, metadata in [(data, manifest), (work20, graph_manifest)]:
        assert doc['schemaVersion'] == 1 and doc['dt'] == f32(1 / 240)
        for field in ('originalSkillDispatchVerified', 'originalLiveVisualEquivalenceVerified', 'minecraftRuntimeFilesWritten'):
            assert doc[field] is False and metadata[field] is False
        assert doc['suppliedEnvironment'] == metadata['suppliedEnvironment']
        assert all(row.get('originalLiveInputVerified', False) is False for row in doc['suppliedEnvironment'])
        for row in ('originalExecutable', 'hostRuntime'):
            check_files([metadata['mathImportAdapter'][row]], _project_path(Path()))
    result['work1'] = cpu_check_one('work1', data['layers']['work1'], read_json(REMAINING / 'work1_samples.json'), manifest['checks']['work1'], source_rows)
    result['work20'] = cpu_check_one('work20', work20['layers']['work20'], read_json(GRAPH / 'work20_samples.json'), graph_manifest['checks'], source_rows)
    assert graph_manifest['unmodifiedNativeText'] and graph_manifest['checks']['independentRepeatByteEquivalent']
    assert graph_manifest['nativeBirth'] == '011E7E00' and graph_manifest['nativeCount'] == '011E1760' and graph_manifest['nativeVM'] == '012710D0'
    for name in ADMITTED:
        rendered = next(l for l in assets['layers'] if l['id'] == name)
        sampled = (data if name == 'work1' else work20)['layers'][name]
        for field in ('sequence', 'workIndex', 'particle', 'program', 'material'):
            assert rendered[field] == sampled[field]
        assert rendered['attributes'] == sampled['attributeCount']
    # These inputs are exposed for future study but remain outside this renderer.
    assert not ({'work8', 'work9', 'burst_core', 'shell_rays'} & {l['id'] for l in assets['layers']})
    return result


def shader_check(assets, source_rows):
    for key, shader in assets['shaders'].items():
        assert sha(shader['source'].encode('ascii')) == shader['glsl_sha256']
        assert (DEST / shader['path']).read_text(encoding='ascii') == shader['source']
        blob = (DEST / 'assets' / (shader['tag'] + '.dxbc')).read_bytes()
        assert blob[:4] == b'DXBC' and sha(blob) == shader['dxbc_sha256']
        originals = [_project_path(ROOT / r['path']) for r in source_rows if _project_path(Path(r['path'])).name == shader['tag'] + '.dxbc' and '/shaders/' in r['path'].replace('\\', '/')]
        assert originals and all(p.read_bytes() == blob for p in originals)
    result = {}
    for layer in assets['layers'][5:]:
        material = raw(layer['material'], source_rows)
        assert f'{u32(material, 0x48):08X}' == layer['vs']
        assert f'{u32(material, 0x2c8):08X}' == layer['ps']
        refs = {u32(material, row): f'{u32(material, row + 4):08X}' for row in typed_array(material, 0x2d0, 8, 0x80807211)}
        assert refs == dict(enumerate(layer['textures']))
        for stage, key in [('vertex', 'vs'), ('fragment', 'ps')]:
            shader = assets['shaders'][layer['id'] + '_' + stage]
            assert shader['tag'] == layer[key]
            asm = (DEST / 'assets' / (shader['tag'] + '.asm')).read_text(encoding='ascii')
            source = shader['source']
            assert '#version 300 es' in source
            if stage == 'vertex':
                assert f'uniform vec4 Particle[{layer["attributes"]}];' in source
                assert f'gl_Position=uintBitsToFloat(o{layer["positionOutput"]});' in source
                if layer['id'] == 'work1':
                    assert all(f'cb12[{index}]' in asm for index in (4, 5, 7))
            else:
                samples = re.findall(r'^\s*sample[^\n]*?,\s*t(\d+)\.[xyzw]+,\s*s(\d+)\b', asm, re.M)
                assert samples
                for texture, slot in samples:
                    assert layer['textureSamplerSlots'][int(texture)] == int(slot)
                assert 'fragColor=uintBitsToFloat(o0);' in source
                assert 'texture(' in source and ',-0.5)' in source
                if layer['id'] == 'work20':
                    assert 'max o0.xy, r0.xyxx' in asm and '0xbf800000' in asm
                    assert 'mul o0.z, r0.x, v3.y' in asm and 'mov o0.w, l(0x00000000)' in asm
        result[layer['id']] = dict(vs=layer['vs'], ps=layer['ps'], original_shader_payloads_verified=True)
    return result


def renderer_check(assets, manifest):
    renderer = (DEST / 'renderer.js').read_text(encoding='utf-8-sig')
    assert (DEST / 'renderer.js').read_bytes() == (_project_path(ROOT / 'tools/destiny_skill_assets/pulse_remaining_renderer.js')).read_bytes()
    assert (DEST / 'index.html').read_bytes() == (_project_path(ROOT / 'tools/destiny_skill_assets/pulse_remaining_index.html')).read_bytes()
    assert 'window.D2_PULSE_WORK20_DATA?.layers' in renderer
    assert 'A.sourceSamplerDescs' in renderer and 'sourceSamplers[l.textureSamplerHeaders[i]]' in renderer
    assert 'd.filter===21?gl.LINEAR_MIPMAP_LINEAR:gl.LINEAR_MIPMAP_NEAREST' in renderer
    assert 'v===1?gl.REPEAT:v===3?gl.CLAMP_TO_EDGE' in renderer
    assert not re.search(r'\.\s*generateMipmap\s*\(', renderer)
    assert manifest['color_layers'] == BASE_IDS + ['work1'] and manifest['raw_data_layers'] == ['work20']
    assert [l['id'] for l in assets['layers'] if l.get('outputKind') == 'raw-data'] == ['work20']
    assert 'isRaw?layer===output:descriptor.outputKind!==\'raw-data\'' in renderer
    assert "mode=isRaw?'empty'" in renderer
    assert "output=layers.find(l=>l.id===id).outputKind==='raw-data'?id:'color'" in renderer
    assert 'result.rawDataExcludedFromColorComposite' in renderer
    assert 'result.modeIsolation.colorUnchanged&&result.modeIsolation.rawUnchanged' in renderer
    # Camera axes are supplied view-consistent fixtures. The original VS uses
    # these rows, but the original runtime producer values were not captured.
    assert 'return {eye,right:x,up:y,forward:z,VP:multiply(proj,view)' in renderer
    assert all(text in renderer for text in ('c12.set([...cam.right,0],16)',
                                            'c12.set([...cam.up,0],20)',
                                            'c12.set([...cam.forward,0],24)',
                                            'c12.set([...cam.eye,1],28)'))
    assert 'cameraBasis:' in renderer and 'source live producer not captured' in renderer
    return dict(color_layers=manifest['color_layers'], raw_data_layers=manifest['raw_data_layers'],
                source_sampler_binding_verified=True, raw_data_separated_from_color=True,
                camera_basis_view_consistent_fixture=True, original_camera_inputs_captured=False,
                original_distortion_consumer_reconstructed=False)


def package_check():
    package = read_json(DEST / 'package_manifest.json')
    check_files(package['inputs'], DEST)
    assert {r['path'] for r in package['inputs']} == {'assets.js', 'data.js', 'data-extra.js', 'data-gpu.js', 'data-remaining.js', 'data-work20.js', 'renderer.js'}
    html = (DEST / package['output']).read_bytes()
    assert len(html) == package['output_bytes'] and sha(html) == package['output_sha256']
    assert sha((_project_path(ROOT / 'tools/destiny_skill_assets/package_pulse_html.py')).read_bytes()) == package['analysis_script_sha256']
    text = html.decode('utf-8')
    inline = re.findall(r'<script>\s*(.*?)\s*</script>', text, re.S)
    assert len(inline) == len(package['inputs'])
    for script, record in zip(inline, package['inputs'], strict=True):
        original = (DEST / record['path']).read_bytes().decode('utf-8-sig').strip()
        assert script.strip() == re.sub(r'</script', r'<\\/script', original, flags=re.I)
    assert not re.search(r'<script[^>]+src=', text, re.I)
    assert not package['actual_skill_dispatch_verified'] and not package['ready_to_port']
    assert package['self_contained_scripts'] and not package['external_network_required']
    return package


def browser_check(package, assets, required):
    path = DEST / 'browser_verification.json'
    if not path.is_file():
        assert not required, 'Matching final browser_verification.json required'
        return dict(verified=False, status='static/source checks only; final browser evidence not supplied')
    browser = read_json(path)
    assert browser['passed'] and browser['shaderProgramsLinked'] and browser['cpu']['finite']
    assert browser['html_sha256'] == package['output_sha256']
    assert sha((_project_path(ROOT / browser['html_path'])).read_bytes()) == package['output_sha256']
    assert not browser['glErrors'] and not browser['browser_console_errors']
    ids = BASE_IDS + ['work1', 'work20']
    assert set(browser['layers']) == set(ids) and set(browser['cpu']['frameCounts']) == set(ids)
    assert browser['colorLayers'] == BASE_IDS + ['work1'] and browser['rawDataLayers'] == ['work20']
    assert browser['replay']['identical'] and set(browser['replay']['layers']) == set(ids)
    data = assignment(DEST / 'data.js', 'D2_PULSE_DATA')
    for filename, global_name in [('data-extra.js', 'D2_PULSE_EXTRA_DATA'),
                                  ('data-gpu.js', 'D2_PULSE_GPU_DATA'),
                                  ('data-remaining.js', 'D2_PULSE_REMAINING_DATA'),
                                  ('data-work20.js', 'D2_PULSE_WORK20_DATA')]:
        data.update(assignment(DEST / filename, global_name)['layers'])
    for name in ids:
        assert browser['layers'][name]['changedPixels'] > 0 and browser['cpu']['frameCounts'][name] > 0
        assert browser['cpu']['frameCounts'][name] == len(data[name]['frames'])
        replay = browser['replay']['layers'][name]
        assert replay['identical'] and replay['firstHash'] == replay['secondHash']
    assert browser['depthScene']['changedPixels'] > 0 and browser['depthScene']['baselineSubtracted']
    isolation = browser['modeIsolation']
    assert browser['rawDataExcludedFromColorComposite'] and isolation['colorUnchanged'] and isolation['rawUnchanged']
    assert isolation['colorWithoutRaw'] == isolation['colorWithRaw']
    assert isolation['rawWithoutColor'] == isolation['rawWithColor']
    screenshots = browser.get('screenshots', [])
    assert screenshots, 'Final browser evidence must include a screenshot with SHA'
    for screenshot in screenshots:
        assert sha((DEST / screenshot['path']).read_bytes()) == screenshot['sha256']
    return dict(verified=True, status='final packaged HTML and screenshots matched',
                color_candidates=6, raw_buffer_diagnostics=1, per_output_replay_verified=True,
                bidirectional_output_isolation_verified=True, screenshot_count=len(screenshots))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--require-browser', action='store_true')
    args = parser.parse_args()
    assets = assignment(DEST / 'assets.js', 'D2_PULSE_ASSETS')
    manifest = read_json(DEST / 'asset_manifest.json')
    assert manifest['schema_version'] == 3 and assets['layers'] == manifest['layers']
    assert [l['id'] for l in assets['layers']] == BASE_IDS + ['work1', 'work20']
    assert {l['id'] for l in manifest['admitted_layers']} == set(ADMITTED)
    for layer in assets['layers'][5:]:
        expected = ADMITTED[layer['id']]
        assert (layer['workIndex'], layer['particle'], layer['program'], layer['material'], layer['vs'], layer['ps'], layer['attributes']) == expected
    assert manifest['original_assets_only'] and all(manifest[k] is False for k in (
        'original_skill_dispatch_verified', 'original_live_visual_equivalence_verified', 'minecraft_runtime_modified', 'compositor_reconstructed', 'ready_to_port'))
    assert sha((_project_path(ROOT / 'tools/destiny_skill_assets/build_pulse_remaining_preview.py')).read_bytes()) == manifest['tool_sha256']
    check_files(manifest['source_files'], ROOT)
    check_files(manifest['output_files'], DEST)
    frozen, old_sources = frozen_check(assets, manifest)
    source_rows = manifest['source_files'] + old_sources
    indexes = {r['path'] for r in source_rows if _project_path(Path(r['path'])).name == 'package_index.sqlite3'}
    assert len(indexes) == 1
    common.PACKAGE_DB = sqlite3.connect(f'file:{(_project_path(ROOT / next(iter(indexes)))).as_posix()}?mode=ro', uri=True)
    common.DEST = DEST
    textures = textures_check(assets, source_rows)
    materials = materials_check(assets, source_rows)
    inputs = inputs_check(assets, source_rows)
    shaders = shader_check(assets, source_rows)
    renderer = renderer_check(assets, manifest)
    package = package_check()
    browser = browser_check(package, assets, args.require_browser)
    files = [dict(path=p.relative_to(DEST).as_posix(), bytes=p.stat().st_size, sha256=sha(p.read_bytes()))
             for p in sorted(DEST.rglob('*')) if p.is_file() and p.name != 'bundle_check.json']
    result = dict(passed=True, analysis_script_sha256=sha(_project_path(Path(__file__)).read_bytes()),
                  helper_script_sha256=sha(_project_path(Path(common.__file__)).read_bytes()), source_files_checked=len(common.CHECKED),
                  baseline=frozen, textures=textures, shaders=shaders, cpu=inputs, materials=materials, renderer=renderer,
                  html_sha256=package['output_sha256'], browser=browser, files=files,
                  original_skill_dispatch_verified=False, original_live_visual_equivalence_verified=False,
                  original_distortion_consumer_reconstructed=False, minecraft_runtime_modified=False, ready_to_port=False)
    (DEST / 'bundle_check.json').write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps({k: v for k, v in result.items() if k != 'files'}, ensure_ascii=False))


if __name__ == '__main__':
    main()
