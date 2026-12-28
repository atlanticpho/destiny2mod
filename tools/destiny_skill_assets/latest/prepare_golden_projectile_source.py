"""Publish Golden's actual barrel-owned two-point shot scene.

The MC trace supplies two immutable world endpoints. Original Work4/CPU,
geometry3/4, raster shaders and source lifetimes supply the visible effect.
No weapon-family approximation or authored tracer replaces these materials.
"""
from __future__ import annotations
import argparse
import copy
import hashlib
import json
from pathlib import Path
import re
import struct
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
from trace_player import resource, array

ROOT = Path(__file__).resolve().parents[3]
PREFIX = 'native_skills/hunter_golden/projectile_source/'
ASSETS = ROOT / 'src/main/resources/assets/destiny2mod'
PINS = ROOT / 'src/main/java/com/atlanticpho/destiny2mod/client/render'
PARTICLES = ('80C354C8', '80C354D7', '80C354E0')


def encode(value):
    return (json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + '\n').encode()


def read(path):
    return json.loads(Path(path).read_text(encoding='utf-8-sig'))


def check(ref):
    data = Path(ref['path']).read_bytes()
    assert len(data) == ref['bytes'] and hashlib.sha256(data).hexdigest() == ref['sha256']
    return data


def build(folder, install, contact=False):
    prefix = 'native_skills/hunter_golden/contact_source/' if contact else PREFIX
    particles_expected = ('80C354EB', '80C354F4') if contact else PARTICLES
    sequence_expected = '80C354F7' if contact else '80C354E1'
    parameter_prefix = 'golden_contact' if contact else 'golden_projectile'
    pin_class = 'NativeGoldenContactSourceAssetPins' if contact else 'NativeGoldenProjectileSourceAssetPins'
    files = {}

    def store(name, data):
        name = name.lower()
        assert name not in files
        files[name] = data
        return dict(resource='destiny2mod:' + prefix + name, bytes=len(data), sha256=hashlib.sha256(data).hexdigest())

    stages = []
    conversion = read(folder / 'converted/stages.json')
    assert conversion['stage_count'] == conversion['converted'] == (4 if contact else 6) and not conversion['errors']
    for row in conversion['rows']:
        check(row['source_DXBC'])
        check(row['translated_body'])
        assert row['material'] in (('80C33A48', '80C354F3') if contact else ('80C354C7', '80C354D2', '80C354DB'))
        stages.append(dict(material=row['material'], stage=row['stage'], material_stage=row['material_stage'],
            TFX=row['TFX'], ABI=row['ABI'], original_metadata=row['original_metadata'], source_DXBC=row['source_DXBC'],
            body_sha256=row['translated_body']['sha256'], exact_material_bits_present=True,
            wrapper=store(f'shader/{row["material"]}_{row["stage"]}.glsl', check(row['wrapper']))))
    particles, cpus = [], {}
    for tag in particles_expected:
        raw = (folder / 'raw' / (tag + '.bin')).read_bytes()
        assert len(raw) == 72
        slots = {str(at): '%08X' % struct.unpack_from('<I', raw, at)[0] for at in (0, 8, 12, 20, 24)}
        assert all(slots[str(at)] == 'FFFFFFFF' for at in (8, 12, 20))
        particles.append(dict(tag=tag, source=store('particle/' + tag + '.bin', raw), slots=slots))
        program = slots['0']
        source = (folder / 'raw' / (program + '.bin')).read_bytes()
        ast = (folder / (program + '_cpu.json')).read_bytes()
        decoded = json.loads(ast)
        assert decoded['source_sha256'] == hashlib.sha256(source).hexdigest()
        assert decoded['stages'][5] == []
        cpus[program] = dict(source=store('cpu/' + program + '.bin', source), AST=store('cpu/' + program + '.json', ast))
    timeline = read(folder / 'native_timeline_v2.json')
    assert len(timeline['sequences']) == 1 and timeline['sequences'][0]['sequence'] == sequence_expected
    emitter = read(folder / 'native_emitters.json')
    assert len(emitter['works']) == (2 if contact else 3)
    for work in emitter['works']:
        assert len(work['particles']) == 1 and work['particles'][0]['selectors'] == ([1, 2] if contact else [0, 1])
        assert work['particles'][0]['source_location_count'] == 2
    existing = []
    for name in ('NativeSolarSourceAssetPins', 'NativeThermiteSourceAssetPins', 'NativeHammerOfSolCastHeldSourceAssetPins', 'NativeThrowingHammerSourceAssetPins'):
        text = (PINS / (name + '.java')).read_text('utf-8')
        location = re.search(r'CATALOG\s*=\s*"destiny2mod:([^\"]+)"', text)[1]
        sha = re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"', text)[1]
        raw = (ASSETS / location).read_bytes()
        assert hashlib.sha256(raw).hexdigest() == sha
        existing.append((name, sha, json.loads(raw)))
    textures, dependencies, reused = {}, {}, []
    reused_stages, unique_stages = [], []
    for row in stages:
        matches = [(name, sha, old) for name, sha, cat in existing for old in cat['stages']
                   if (old['material'], old['stage']) == (row['material'], row['stage'])]
        if not matches:
            unique_stages.append(row)
            continue
        name, sha, old = matches[0]
        # Extraction paths are provenance. Compare actual state, bytecode and
        # translated wrapper, and reuse the existing owned raster definition.
        state, prior = copy.deepcopy(row['material_stage']), copy.deepcopy(old['material_stage'])
        state.pop('textures', None)
        prior.pop('textures', None)
        assert state == prior
        for key in ('TFX', 'ABI', 'original_metadata', 'body_sha256'):
            assert row[key] == old[key], (row['material'], row['stage'], key)
        assert row['wrapper']['sha256'] == old['wrapper']['sha256']
        def bindings(stage):
            return [{k:v for k,v in t.items() if k in ('tag','slot','width','height','dimension','srgb')}
                    for t in stage.get('textures', [])]
        assert bindings(row['material_stage']) == bindings(old['material_stage'])
        dependencies[name] = sha
        reused_stages.append(dict(material=row['material'], stage=row['stage'], owner=name,
            body_sha256=row['body_sha256'], wrapper_sha256=row['wrapper']['sha256']))
        del files[f'shader/{row["material"]}_{row["stage"]}.glsl'.lower()]
    stages = unique_stages
    for original in read(folder / 'texture-upload/report.json')['rows']:
        row = copy.deepcopy(original)
        assert row['all_original_mips_preserved'] and not row['generated_mips']
        source = check(row['upload_payload'])
        matches = [(name, sha, cat['textures'][row['tag']]) for name, sha, cat in existing if row['tag'] in cat['textures']]
        if matches:
            name, sha, old = matches[0]
            assert old['upload_payload']['sha256'] == hashlib.sha256(source).hexdigest()
            for key in ('width', 'height', 'depth', 'original_DXGI_format', 'original_mip_count'):
                assert row[key] == old[key], (row['tag'], key)
            dependencies[name] = sha
            reused.append(dict(tag=row['tag'], owner=name, payload_sha256=old['upload_payload']['sha256']))
        else:
            row['source_header_payload'] = store('texture/' + row['tag'] + '_header.bin', check(row['source_header']))
            row['upload_payload'] = store('texture/' + row['tag'] + '.bin', source)
            textures[row['tag']] = row
    catalog = dict(item=375052468, items=[375052468, 375052469], format=1, stages=stages, CPU=cpus, particles=particles,
        parameters={parameter_prefix + '_timeline': store('parameter/timeline.json', encode(timeline)),
            parameter_prefix + '_emitters': store('parameter/emitters.json', encode(emitter))},
        textures=textures, models={}, model_buffers={}, skeletons={}, scene={}, dependencies=dependencies,
        reused_textures=reused, reused_stages=reused_stages, source_only=True, runtime_admitted=False, whole_skill_test_allowed=False,
        MC_adapter=('Accepted Golden contact position/normal -> original owner frame; original routes1/2 and Work/CPU lifetime retained' if contact else
            'Accepted Golden hitscan immutable origin/end -> original two locations0/1; source Work/CPU lifetime retained'),
        source_entity='80A5A664' if contact else '80A5A534', source_sequence=sequence_expected, visual_acceptance_passed=False)
    if contact:
        raw = (folder / 'raw/80C354F7.bin').read_bytes()
        runtime, definition = resource(raw, 16)[1], resource(raw, 24)[1]
        cache = runtime + 0x260
        routes = dict(sequence='80C354F7', groups=[dict(offset=a, values=list(struct.unpack_from('<4BH', raw, a)))
            for a in array(raw, definition + 0x230, 6)], routes=[dict(offset=a,
                values=list(struct.unpack_from('<4BH', raw, a)), name=struct.unpack_from('<I', raw, a+8)[0], actor=raw[a+12])
            for a in array(raw, definition + 0x240, 16)],
            poses=[list(struct.unpack_from('<8I', raw, a)) for a in array(raw, cache + 0x30, 32)],
            flags=[struct.unpack_from('<H', raw, a)[0] for a in array(raw, cache + 0x40, 2)],
            external=[list(struct.unpack_from('<8I', raw, a)) for a in array(raw, cache + 0x20, 32)])
        assert [r['values'][0] for r in routes['routes']] == [0, 0, 1]
        catalog['parameters']['golden_contact_routes'] = store('parameter/routes.json', encode(routes))
        catalog['unimplemented_work_kinds'] = [29]
    data = encode(catalog)
    store('catalog.json', data)
    sha = hashlib.sha256(data).hexdigest()
    for destination in [folder / 'runtime-assets'] + ([ASSETS / prefix] if install else []):
        for name, payload in files.items():
            path = destination / name
            path.parent.mkdir(parents=True, exist_ok=True)
            if path.exists() and name != 'catalog.json':
                assert path.read_bytes() == payload, ('Changed immutable source', path)
            else:
                path.write_bytes(payload)
        for row in reused_stages:
            obsolete = destination / f'shader/{row["material"]}_{row["stage"]}.glsl'.lower()
            assert obsolete.resolve().is_relative_to(destination.resolve())
            if obsolete.exists():
                assert hashlib.sha256(obsolete.read_bytes()).hexdigest() == row['wrapper_sha256']
                obsolete.unlink()
    if install:
        (PINS / (pin_class + '.java')).write_text(
            'package com.atlanticpho.destiny2mod.client.render;\n'
            '/** Golden actual barrel-owned source scene. */\n'
            'final class ' + pin_class + ' {\n'
            ' static final String CATALOG="destiny2mod:' + prefix + 'catalog.json";\n'
            ' static final String SHA256="' + sha + '";\n'
            ' private ' + pin_class + '(){}\n}\n', encoding='utf-8', newline='\n')
    result = dict(files=len(files), bytes=sum(len(p) for p in files.values()), stages=len(stages), CPU=len(cpus),
        particles=len(particles), new_textures=list(textures), reused_textures=reused, catalog_sha256=sha, installed=install)
    (folder / 'publication.json').write_bytes(encode(result))
    print(result)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--root', type=Path, required=True)
    parser.add_argument('--install', action='store_true')
    parser.add_argument('--contact', action='store_true', help='Publish the actual2AA1 contact scene80A5A664')
    args = parser.parse_args()
    build(args.root, args.install, args.contact)
