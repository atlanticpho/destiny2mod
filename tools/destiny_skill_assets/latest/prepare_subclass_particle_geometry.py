"""Bind scene-selected mesh particles through their original hash64/container references.

Run after the menu exporters. Reuse installed model payloads; only export absent
dependencies. No guessed model list or runtime loading is introduced.
"""
import argparse
import copy
import hashlib
import json
import sqlite3
import struct
from pathlib import Path

import prepare_solar_grenade_field_owner as base


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def encoded(value):
    return (json.dumps(value, ensure_ascii=False, separators=(',', ':')) + '\n').encode()


def main():
    parser = argparse.ArgumentParser(__doc__)
    parser.add_argument('--evidence', type=Path, required=True)
    args = parser.parse_args()
    assets = base.ROOT / 'src/main/resources/assets/destiny2mod'
    root = assets / 'native_skills/subclass_scenes'
    catalog = read(root / 'catalog.json')
    export = read(args.evidence / 'menu-particle-models/complete_model_buffers.json')
    models = {v['model']: v for v in export['models']}
    buffers = {v['tag']: v for v in export['buffers']}
    shared = read(assets / 'native_skills/arc/thundercrash_complete/catalog.json')

    def pinned(row):
        assert row['resource'] == row['resource'].lower(), 'Minecraft resource paths must be lowercase'
        data = (assets / row['resource'].split(':', 1)[1]).read_bytes()
        assert len(data) == row['bytes'] and hashlib.sha256(data).hexdigest() == row['sha256']
        return data

    def store(path, data):
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
        return dict(resource='destiny2mod:' + path.relative_to(assets).as_posix(),
                    bytes=len(data), sha256=hashlib.sha256(data).hexdigest())

    scenes = json.loads(pinned(catalog['parameters']['menu_scenes']))
    emitter_names = {v['emitters'] for v in scenes['entries']}
    emitters = {name: json.loads(pinned(catalog['parameters'][name])) for name in sorted(emitter_names)}
    selected = {p['particle'] for v in emitters.values() for w in v['works'] for p in w['particles']}
    particles = {v['tag']: v for v in catalog['particles']}
    bindings, evidence = {}, []
    with sqlite3.connect((base.SK / 'package_index.sqlite3').as_uri() + '?mode=ro', uri=True) as db:
        for tag in sorted(selected):
            row = particles[tag]
            cpu = pinned(catalog['CPU'][row['slots']['0']]['source'])
            if cpu[0x154] != 1:
                continue
            particle = pinned(row['source'])
            hash64 = f'{struct.unpack_from("<Q", particle, 40)[0]:016X}'
            refs = sorted(set(db.execute('select hash32,class from hash64 where hash64=?', (hash64,))))
            assert len(refs) == 1 and refs[0][1] == 0x80806929
            container = f'{refs[0][0]:08X}'
            path = args.evidence / 'menu-particle-containers/raw' / (container + '.bin')
            data = path.read_bytes()
            entry, = base.array(data, 16, 4)
            model = f'{base.u32(data, entry):08X}'
            definition = copy.deepcopy(models[model])
            source = Path(definition['original_model']).read_bytes()
            assert hashlib.sha256(source).hexdigest() == definition['model_sha256']
            mesh = definition['meshes'][0]
            vertex = next(v['tag'] for v in mesh['buffers'] if v['role'] == 'vertex0')
            index = next(v['tag'] for v in mesh['buffers'] if v['role'] == 'indices')
            part = mesh['parts'][0]
            assert buffers[vertex]['stride'] == 32 and part['primitive_type'] == 3
            assert 2 * (part['index_offset'] + part['index_count']) <= buffers[index]['payload_bytes']
            if model in shared['models']:
                installed = json.loads(pinned(shared['models'][model]))
                assert installed['model_sha256'] == definition['model_sha256']
                assert installed['meshes'] == definition['meshes']
                catalog['models'][model] = shared['models'][model]
            else:
                definition['source'] = store(root / 'fx/models' / (model.lower() + '_source.bin'), source)
                for key, offset in [('source_model_scale', 80), ('source_model_translation', 96), ('source_UV_transform', 112)]:
                    definition[key] = list(struct.unpack_from('<4f', source, offset))
                catalog['models'][model] = store(root / 'fx/models' / (model.lower() + '.json'), encoded(definition))
            for mesh in definition['meshes']:
                for buffer in mesh['buffers']:
                    key = buffer['tag']; original = buffers[key]
                    row = dict(stride=original['stride'] or 0)
                    for role in ['header', 'payload']:
                        data = Path(original[role]).read_bytes()
                        assert hashlib.sha256(data).hexdigest() == original[role + '_sha256']
                        if key in shared['model_buffers']:
                            assert pinned(shared['model_buffers'][key][role]) == data
                            row[role] = shared['model_buffers'][key][role]
                        else:
                            row[role] = store(root / 'fx/models' / (key.lower() + '_' + role + '.bin'), data)
                    catalog['model_buffers'][key] = row
            bindings[tag] = model
            evidence.append(dict(particle=tag, hash64=hash64, container=container,
                                 container_source=base.ref(path), model_row=entry, model=model,
                                 vertex=vertex, index=index, index_count=part['index_count']))
    for name, value in emitters.items():
        tags = {p['particle'] for w in value['works'] for p in w['particles']}
        owned = {tag: model for tag, model in bindings.items() if tag in tags}
        if owned:
            value['particle_models'] = owned
        else:
            value.pop('particle_models', None)
        path = assets / catalog['parameters'][name]['resource'].split(':', 1)[1]
        catalog['parameters'][name] = store(path, encoded(value))
    (root / 'catalog.json').write_bytes(encoded(catalog))
    (args.evidence / 'menu-particle-geometry-receipt.json').write_bytes(encoded(dict(
        bindings=bindings, sources=evidence, catalog_sha256=hashlib.sha256((root / 'catalog.json').read_bytes()).hexdigest(),
        runtime_verified=False)))
    print('Bound', len(bindings), 'scene-selected particles to', len(set(bindings.values())), 'original models')


if __name__ == '__main__':
    main()
