"""Bind source clip scalar C9759679 to the eye's authored t4 threshold.

The name table is partitioned by scalar/vector masks: scalar track 0 is NOT
name-table entry 0. Only exact dense codec-2 samples are accepted here.
"""
import hashlib
import json
import shutil
import struct
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
ROOT = Path('E:/A1/ghost')
ASSETS = REPO / 'src/main/resources/assets/destiny2mod'
TAGS = dict(summon='80A8A445', idle='80A8A444', recall='80A8A446',
            scan_start='80A8A45D', scan_loop='80A8A45E', scan_end='80A8A45F')

def read(path): return json.loads(path.read_text(encoding='utf-8-sig'))
def sha(path): return hashlib.sha256(path.read_bytes()).hexdigest()
def write(path, data): path.write_text(json.dumps(data, indent=2, allow_nan=False) + '\n', encoding='utf-8')

def array(data, field, fmt, type_id):
    count, reserved, relative = struct.unpack_from('<IIq', data, field)
    start = field + 24 + relative
    size = struct.calcsize('<' + fmt)
    if reserved or not 20 <= start <= len(data) - count * size:
        raise ValueError('Array outside source resource')
    if struct.unpack_from('<5I', data, start - 20) != (0x80809FB8, count, 0, type_id, 0):
        raise ValueError('Unexpected typed array header')
    return list(struct.unpack_from('<' + str(count) + fmt, data, start))

def decode(data):
    if struct.unpack_from('<Q', data)[0] != len(data): raise ValueError('Clip length mismatch')
    names = array(data, 0x90, 'I', 0x80800070)
    scalar, vector = struct.unpack_from('<II', data, 0x118)
    if vector != 1 or scalar != (1 << len(names)) - 2 or len(set(names)) != len(names):
        raise ValueError('Unverified name-table partition')
    scalar_names = [n for i, n in enumerate(names) if scalar & (1 << i)]
    base = 0x20 + struct.unpack_from('<q', data, 0x20)[0]
    codec, count = struct.unpack_from('<HH', data, base)
    frames = struct.unpack_from('<H', data, 0x140)[0]
    if codec != 2 or count != len(scalar_names) or struct.unpack_from('<I', data, base + 12)[0] != frames:
        raise ValueError('Unverified scalar stream dimensions or codec')
    selectors = array(data, base + 16, 'H', 0x80808B52)
    packed = array(data, base + 32, 'H', 0x8080000A)
    ranges = array(data, base + 48, 'f', 0x8080000F)
    offsets = array(data, base + 64, 'f', 0x8080000F)
    if not len(selectors) == len(ranges) == len(offsets) == count: raise ValueError('Descriptor count mismatch')
    dynamic = sorted(s & 0x3fff for s in selectors if s >> 14 == 1)
    constant = sorted(s & 0x3fff for s in selectors if s >> 14 == 2)
    if dynamic != list(range(len(dynamic))) or constant != list(range(len(constant))) or len(dynamic) + len(constant) != count:
        raise ValueError('Unknown selector mode')
    if len(packed) != len(dynamic) * frames: raise ValueError('Unaccounted packed samples')
    result = {}
    for name, selector, scale, bias in zip(scalar_names, selectors, ranges, offsets):
        if selector >> 14 == 2:
            if scale != 0: raise ValueError('Nonzero constant-channel range')
            values = [bias] * frames
        else:
            at = (selector & 0x3fff) * frames
            values = [value / 65535 * scale + bias for value in packed[at:at + frames]]
        result[f'{name:08X}'] = values
    return result

def export():
    material = next(m for m in read(ROOT / 'eye/materials/materials.json') if m['material'] == '80CF64DF')['stages']['Pixel']
    code = bytes(material['bytecode'])
    # TFX reads C9759679 and the external additive override, then applies the
    # authored identity cubic and writes cb0[10]. Do not confuse particle opcodes.
    binding = bytes.fromhex('5cc97596795c5f98e6fd0129002a290042060f2a290015520a')
    if binding not in code or material['tfx_constants'][6] != [0, 0, 1, 0]:
        raise ValueError('Eye threshold binding changed; re-audit material TFX')
    if material['cbuffer'][8] != [0, 0, 0, 1] or material['cbuffer'][9] != [1, 1, 1, 1]:
        raise ValueError('Source eyelid comparison colours changed')
    timelines, evidence = {}, {}
    for role, tag in TAGS.items():
        path = ROOT / 'source/raw' / (tag + '.bin')
        if sha(path).upper() != read(path.with_suffix('.json'))['sha256'].upper(): raise ValueError('Source SHA mismatch')
        channels = decode(path.read_bytes()); values = channels['C9759679']
        if not all(0 <= v <= 1 for v in values): raise ValueError('Eye threshold outside verified domain')
        timelines[role] = dict(duration=(len(values) - 1) / 30, eyelid=values)
        evidence[role] = dict(clip=tag, sha256=sha(path), samples=len(values), scalar_channel=0,
                              name_table_index=1, minimum=min(values), maximum=max(values))
    inputs = next(m for m in read(ROOT / 'vfx/material_inputs.json') if m['material'] == '80CF64DF')['stages']['Pixel']
    textures = {}
    for slot, tag, name in [(4, '80CEAA53', 'generalist_eye_lid'), (5, '80CEAA51', 'generalist_eye_lid_secondary')]:
        spec = next(t for t in inputs['textures'] if t['slot'] == slot)
        source = ROOT / 'vfx/textures' / (tag + '.png')
        if spec['tag'] != tag or sha(source).upper() != spec['png_sha256']: raise ValueError('Eyelid texture source mismatch')
        destination = ASSETS / 'textures/entity/ghost' / (name + '.png')
        shutil.copy2(source, destination)
        textures[str(slot)] = dict(tag=tag, sha256=sha(destination))
    output = ASSETS / 'animations/ghost/eye.json'; write(output, dict(timelines=timelines))
    report = dict(material='80CF64DF', shader='80CF64E1', channel='C9759679', cbuffer_output=10,
                  source_clips=evidence, textures=textures, runtime_sha256=sha(output),
                  material_tfx_sha256=hashlib.sha256(code).hexdigest(), binding_bytecode= binding.hex(),
                  adaptations=['30 FPS and linear interpolation between original dense samples match the existing MC pose clock.',
                               '16-bit threshold packed in per-vertex colour RG; different Ghosts never share a mutable uniform.',
                               'External blink/additive override channels remain zero; secondary threshold remains source cb0[11]=0.',
                               'Exposure, emotional colour TFX, HDR/Bloom and scan particles remain outside this change.',
                               'Dense storage is checked; latest executable sampling parity is not claimed.'])
    write(REPO / 'docs/ghost/eye_channel_manifest.json', report)
    return report

if __name__ == '__main__': print(json.dumps(export(), indent=2))
