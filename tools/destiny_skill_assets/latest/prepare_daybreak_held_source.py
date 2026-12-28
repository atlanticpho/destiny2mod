"""Publish Daybreak's original sword material and selected bone-zero geometry.

The retained rigid mesh/actions are not rewritten. The material's A98CE5CA
input remains required at the consumer; exporting it does not invent a value.
"""
from __future__ import annotations
import argparse
import copy
import hashlib
import json
import struct
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
PREFIX = 'native_skills/daybreak/held_source/'


def encoded(value):
    return (json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + '\n').encode()


def read(path):
    return json.loads(Path(path).read_text(encoding='utf-8-sig'))


def checked(ref):
    data = Path(ref['path']).read_bytes()
    assert len(data) == ref['bytes'] and hashlib.sha256(data).hexdigest() == ref['sha256'], ref['path']
    return data


def build(folder, install):
    files = {}

    def store(name, data):
        name = name.lower()
        assert name not in files or files[name] == data
        files[name] = data
        return dict(resource='destiny2mod:' + PREFIX + name, bytes=len(data), sha256=hashlib.sha256(data).hexdigest())

    converted = read(folder / 'converted/stages.json')
    assert converted['converted'] == converted['stage_count'] == 2 and not converted['errors']
    stages = []
    for row in converted['rows']:
        assert row['material'] == '80C34CDD'
        checked(row['source_DXBC'])
        checked(row['translated_body'])
        stages.append(dict(material=row['material'], stage=row['stage'], material_stage=row['material_stage'],
            TFX=row['TFX'], ABI=row['ABI'], original_metadata=row['original_metadata'],
            source_DXBC=row['source_DXBC'], body_sha256=row['translated_body']['sha256'], exact_material_bits_present=True,
            wrapper=store('shader/80c34cdd_' + row['stage'] + '.glsl', checked(row['wrapper']))))
    vertex = next(r for r in stages if r['stage'] == 'Vertex')
    assert vertex['source_DXBC']['sha256'] == 'b2125e3c0fa292771f6fef8ac943f58b973777828ee1ab7853de7a0375016482'
    assert vertex['ABI']['cbuffers']['C_cb1'] == 24
    pixel = next(r for r in stages if r['stage'] == 'Pixel')
    assert pixel['TFX']['inputs'] == [dict(kind='object_channel', key='A98CE5CA', name=None)]
    exported = read(folder / 'model-buffers/complete_model_buffers.json')
    model = copy.deepcopy(exported['models'][0])
    assert len(exported['models']) == 1 and model['model'] == '80C34CE1' and len(model['meshes']) == 1
    raw_model = Path(model['original_model']).read_bytes()
    assert hashlib.sha256(raw_model).hexdigest() == model['model_sha256']
    model.update(source=store('model/80c34ce1_source.bin', raw_model),
        source_model_scale=list(struct.unpack_from('<4f', raw_model, 80)),
        source_model_translation=list(struct.unpack_from('<4f', raw_model, 96)),
        source_UV_transform=list(struct.unpack_from('<4f', raw_model, 112)))
    buffers, raw = {}, {}
    for row in exported['buffers']:
        header = Path(row['header']).read_bytes()
        payload = Path(row['payload']).read_bytes()
        assert hashlib.sha256(header).hexdigest() == row['header_sha256']
        assert hashlib.sha256(payload).hexdigest() == row['payload_sha256']
        raw[row['tag']] = payload
        if row['tag'] == '80C3A649':
            assert payload == b'\xff' * 4
            continue
        buffers[row['tag']] = dict(stride=row['stride'] or 0,
            header=store('model_buffer/' + row['tag'] + '_header.bin', header),
            payload=store('model_buffer/' + row['tag'] + '_payload.bin', payload))
    mesh = model['meshes'][0]
    assert mesh['buffers'] == [dict(tag=t, role=r) for t, r in [('80A5A9DC', 'vertex0'),
        ('80A5A9DF', 'vertex1'), ('80A5A9E0', 'indices'), ('80C3A649', 'single_pass_skinning')]]
    selected = [p for p in mesh['parts'] if p['lod'] == 'MainGeom0' and p['render_stage'] == 0]
    assert len(selected) == 1 and selected[0]['material'] == '80C34CDD'
    part = selected[0]
    vb = raw['80A5A9DC']
    ib = raw['80A5A9E0']
    assert len(vb) % 24 == 0 and len(ib) % 2 == 0
    indices = struct.unpack('<' + 'H' * (len(ib) // 2), ib)
    used = [i for i in indices[part['index_offset']:part['index_offset'] + part['index_count']] if i != 65535]
    assert used and all(i < len(vb) // 24 and struct.unpack_from('<h', vb, i * 24 + 6)[0] == 0 for i in used)
    proof = dict(item=2274196886, actor='80A5AA11', model='80C34CE1', material='80C34CDD',
        vertex_buffer='80A5A9DC', index_buffer='80A5A9E0', vertex_stride=24, vertex_count=len(vb) // 24,
        selected_part=part, selected_indices=len(used), selected_bone=0, bone_rows=[8, 9, 10],
        required_input='A98CE5CA', unknown_input_substituted=False,
        policy='ORIGINAL_DAYBREAK_BONE0_AND_MATERIAL_ON_ACTUAL_CURRENT_HELD_AFFINE')
    textures = {}
    for row in read(folder / 'texture-upload/report.json')['rows']:
        row = copy.deepcopy(row)
        assert row['all_original_mips_preserved'] and row['no_vertical_flip'] and not row['generated_mips']
        header = checked(row['source_header'])
        checked(row['original_native_payload'])
        payload = checked(row['upload_payload'])
        row['source_header_payload'] = store('texture/' + row['tag'] + '_header.bin', header)
        row['upload_payload'] = store('texture/' + row['tag'] + '.bin', payload)
        textures[row['tag']] = row
    assert set(textures) == {'80A5ABCA', '80A5ABCD', '80A5ABCE', '80A5ABD1'}
    pins = ROOT / 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeThrowingHammerSourceAssetPins.java'
    import re
    dependency = re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"', pins.read_text('utf-8'))[1]
    catalog = dict(item=2274196886, format=1, stages=stages, CPU={}, particles=[], textures=textures,
        models={'80C34CE1': store('model/80c34ce1.json', encoded(model))}, model_buffers=buffers,
        parameters={'daybreak_held_model': store('parameter/held_model.json', encoded(proof))}, skeletons={}, scene={},
        dependencies={'NativeThrowingHammerSourceAssetPins': dependency}, runtime_admitted=True,
        source_only=True, whole_skill_test_allowed=False, visual_acceptance_passed=False)
    data = encoded(catalog)
    store('catalog.json', data)
    sha = hashlib.sha256(data).hexdigest()
    java = ('package com.atlanticpho.destiny2mod.client.render;\n'
        '/** Original sword material; source object input remains mandatory. */\n'
        'final class NativeDaybreakHeldSourceAssetPins {\n'
        ' static final String CATALOG="destiny2mod:' + PREFIX + 'catalog.json";\n'
        ' static final String SHA256="' + sha + '";\n'
        ' private NativeDaybreakHeldSourceAssetPins(){}\n}\n')
    destinations = [folder / 'runtime-assets']
    if install:
        destinations.append(ROOT / 'src/main/resources/assets/destiny2mod' / PREFIX)
    for destination in destinations:
        for name, content in files.items():
            path = destination / name
            path.parent.mkdir(parents=True, exist_ok=True)
            if path.exists():
                assert path.read_bytes() == content, ('Changed owned immutable asset', path)
            else:
                path.write_bytes(content)
    if install:
        (pins.parent / 'NativeDaybreakHeldSourceAssetPins.java').write_text(java, encoding='utf-8', newline='\n')
    receipt = dict(files=len(files), bytes=sum(len(b) for b in files.values()), catalog_sha256=sha,
        original_model_sha256=model['model_sha256'], selected_part=part,
        required_object_input='A98CE5CA', unknown_input_substituted=False, installed=install)
    (folder / 'held-publication.json').write_bytes(encoded(receipt))
    print(receipt)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--root', type=Path, required=True)
    parser.add_argument('--install', action='store_true')
    args = parser.parse_args()
    build(args.root, args.install)
