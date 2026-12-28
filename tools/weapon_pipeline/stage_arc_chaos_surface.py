"""Bind the current AFF7 Work25 non-water closure to the existing Arc catalog.

Membership comes from the resolved Work30 table and child references, never a
preload list. Existing byte-identical particles, programs and textures are reused.
"""
import argparse
import copy
import hashlib
import json
import re
import struct
from pathlib import Path
from stage_arc_warlock_layers import read, pinned, phase, resource


def stage(source, assets):
    follow = source.parent.parent / 'arc-small-abilities/warlock-fx-next/followup'
    original = follow / 'seven-layer-integration'
    target = assets / 'native_skills/arc/warlock_sustain_layers'
    catalog = read(target / 'catalog.json')
    catalogs = [read(p) for p in (assets / 'native_skills').rglob('catalog.json')]
    particles = {p['tag']: p for c in catalogs for p in c.get('particles', [])}
    programs = {k: v for c in catalogs for k, v in c.get('CPU', {}).items()}
    stages = {(p['material'], p['stage']) for c in catalogs for p in c.get('stages', [])}
    written = []

    def store(name, value):
        data = value if isinstance(value, bytes) else (json.dumps(value, ensure_ascii=False, separators=(',', ':'), allow_nan=False) + '\n').encode()
        path = target / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
        pin = dict(resource='destiny2mod:' + path.relative_to(assets).as_posix(), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())
        written.append(pin)
        return pin

    def same_resource(pin, data):
        return hashlib.sha256((assets / pin['resource'].split(':', 1)[1]).read_bytes()).digest() == hashlib.sha256(data).digest()

    for row in read(source / 'dependencies.json'):
        tag = row['tag']
        raw = (source / 'particles/raw' / (tag + '.bin')).read_bytes()
        assert hashlib.sha256(raw).hexdigest() == row['sha256']
        if tag in particles:
            assert same_resource(particles[tag]['source'], raw), ('Particle version changed', tag)
        else:
            entry = dict(tag=tag, slots=row['slots'], source=store('surface/particle/' + tag.lower() + '.bin', raw))
            catalog['particles'].append(entry)
            particles[tag] = entry
        cpu = row['slots']['0']
        raw = (source / 'programs/raw' / (cpu + '.bin')).read_bytes()
        ast = read(source / 'programs' / (cpu + '.json'))
        assert ast['source_sha256'] == hashlib.sha256(raw).hexdigest()
        if cpu in programs:
            assert same_resource(programs[cpu]['source'], raw), ('Program version changed', cpu)
        else:
            entry = dict(source=store('surface/cpu/' + cpu.lower() + '.bin', raw), AST=store('surface/cpu/' + cpu.lower() + '.json', ast))
            catalog['CPU'][cpu] = entry
            programs[cpu] = entry
    translated = read(source / 'glsl/stages.json')
    assert not translated['errors'] and all(row['converted'] for row in translated['rows'])
    for row in translated['rows']:
        key = (row['material'], row['stage'])
        if key in stages:
            continue
        entry = {k: row[k] for k in ('material', 'stage', 'material_stage', 'TFX', 'ABI', 'original_metadata', 'source_DXBC')}
        entry.update(body_sha256=row['translated_body']['sha256'], exact_material_bits_present=True,
                     wrapper=store('surface/shader/' + row['material'].lower() + '_' + row['stage'].lower() + '.glsl', pinned(row['wrapper'])))
        catalog['stages'].append(entry)
        stages.add(key)
    assert set(map(tuple, read(source / 'material-dependencies.json')['required'])) <= stages
    known_textures = {t for c in catalogs for t in c.get('textures', {})}
    assert {t['tag'] for row in translated['rows'] for t in row['material_stage']['textures']} <= known_textures

    timelines = {s['sequence']: s for s in read(source / 'native_timeline_v2.json')['sequences']}
    sources = read(source / 'sources.json')['phases']
    projected = []
    creators = []
    inventory = 1081893461
    report = read(follow / 'chaos-aff7-work25-current-surface.json')
    for wrapper in sources:
        assert len(wrapper['sequences']) == 1
        tag = wrapper['sequences'][0]['sequence']
        if tag == '80D8E6AB':
            # This exact recipient was already bound for Arc grenades. Its
            # orientation expression and particle programs must remain shared.
            grenade = read(assets / 'native_skills/arc/grenades/phase_sequences.json')
            row = copy.deepcopy(next(r for r in grenade['rows'] if r['sequence']['sequence'] == tag))
            assert row['sequence']['source']['sha256'] == timelines[tag]['source']['sha256']
            row.pop('inventories', None)
            row['inventory'] = inventory
        else:
            row = phase(source, tag, inventory, 'surface_child', {w['index'] for w in timelines[tag]['works']})
            row.update(wrapper=wrapper['wrapper'], guardian_body=False)
        raw = (source / 'sequences/raw' / (tag + '.bin')).read_bytes()
        for work in timelines[tag]['works']:
            if work['kind'] == 16:
                at = work['offset']
                b = raw[at:at + 272]
                assert b[0x67] == 2 and b[0x65] == 0
                assert struct.unpack_from('<4f', b, 0x30) == (0, 0, 0, 0)
                assert struct.unpack_from('<4f', b, 0x40) == (0, 0, 0, 1)
                assert struct.unpack_from('<4f', b, 0xb4) == (0, 0, 1, 1)
                assert struct.unpack_from('<Q', b, 0x78)[0] == 0x9015944CB2EE0000
                assert struct.unpack_from('<Q', b, 0x90)[0] == 0 and struct.unpack_from('<Q', b, 0xf0)[0] == 0
                creators.append(dict(seq=tag, work=work['index'], selector=struct.unpack_from('<I', b, 0xb0)[0], related=False))
            elif work['kind'] == 29:
                query = report['powder_snow']['matched_query_controls'][tag]
                row['spatial_query'] = dict(work=work['index'], selector=query['selector'], radius=query['radius'], wrapper='80D8A06A', angle=query['angles'])
        projected.append(row)
    next(r for r in projected if r.get('wrapper') == '80D8A0E6')['creation_works'] = creators

    definitions = read(target / 'phase_sequences.json')
    wrappers = {r.get('wrapper') for r in projected}
    definitions['rows'] = [r for r in definitions['rows'] if not (r.get('inventory') == inventory and r.get('wrapper') in wrappers)]
    main = next(r for r in definitions['rows'] if r['phase'] == 'chaos_main')
    selected = {w['index'] for w in main['sequence']['works']} - set(main['timing_only']) | {25}
    root = phase(original, '80C3AFF7', inventory, 'chaos_main', selected)
    main.update(sequence=root['sequence'], timing_only=root['timing_only'])
    raw = (original / 'sequences/raw/80C3AFF7.bin').read_bytes()
    table = []
    for row in report['surface_rows']:
        refs = []
        for entry in row['entries']:
            if entry['flags'] == 1:
                assert entry['direct'] == 'FFFFFFFF' and entry['hash64'] == '0000000000000000' and not entry['current']
                continue  # Authored empty material selection, not a missing resource.
            assert entry['flags'] == 0 and entry['parameters16_are_zero']
            resolved, = entry['current']
            if row['surface'] == '37F8F0D2':
                continue
            refs.append(dict(offset=entry['offset'], hash64=entry['hash64'], source_parameters16='00' * 16,
                             resolved=dict(target=resolved['tag'], schema=resolved['schema'])))
        table.append(dict(offset=row['offset'], key=row['surface'], effectrefs=refs))
    at = report['caller']['source_offset']
    main['surface_requests'] = {'25': dict(offset=at, raw=raw[at:at + 128].hex(), include_water=False,
        tree=dict(rows=[dict(original_list_head=152, source_selector=1, surface_rows=table)]))}
    definitions['rows'] += projected
    projection = read(source / 'projections.json')
    definitions['surface_projections'] = dict(works=[{k: r[k] for k in ('sequence', 'work', 'offset', 'raw256', 'original_runtime40', 'resource')} for r in projection],
        resources={r['resource']: dict(original112=r['original112'], material=r['material']) for r in projection})
    settings = []
    for tag in sorted({r['sequence'] for r in projection}):
        b = (source / 'sequences/raw' / (tag + '.bin')).read_bytes()
        schema, body = resource(b, 8)
        assert schema == 0x80808172
        _, runtime = resource(b, 16)
        settings.append(dict(sequence=tag, original8172_body24=b[body:body + 24].hex(), original9479_runtime=b[runtime:runtime + 0x3a0].hex()))
    definitions['surface_settings'] = dict(sequences=settings)
    store('phase_sequences.json', definitions)

    emitter = read(target / 'emitters.json')
    used = sorted(set(timelines) - {'80D8E6AB'})
    child_emitters = read(source / 'native_emitters.json')
    child_emitters['works'] = [r for r in child_emitters['works'] if r['sequence'] in used]
    model_rows = read(source / 'model-map/particle_models/models.json')
    required_models = {r['tag'] for r in read(source / 'dependencies.json')
                       if (source / 'programs/raw' / (r['slots']['0'] + '.bin')).read_bytes()[0x154] == 1}
    assert {r['particle'] for r in model_rows} == required_models
    available_models = {k: v for c in catalogs for k, v in c.get('models', {}).items()}
    available_buffers = {k: v for c in catalogs for k, v in c.get('model_buffers', {}).items()}
    extracted_models = read(source / 'model-buffers/complete_model_buffers.json')
    for row in extracted_models['models']:
        existing = read(assets / available_models[row['model']]['resource'].split(':', 1)[1])
        assert existing['model_sha256'] == row['model_sha256'], ('Shared mesh version differs', row['model'])
    for row in extracted_models['buffers']:
        existing = available_buffers[row['tag']]
        assert existing['payload']['sha256'] == row['payload_sha256'], ('Shared buffer version differs', row['tag'])
        assert existing['header']['sha256'] == row['header_sha256'], ('Shared buffer header differs', row['tag'])
    child_emitters['particle_models'] = {r['particle']: r['model'] for r in model_rows}
    catalog['parameters']['arc_warlock_surface_emitters'] = store('surface/emitters.json', child_emitters)
    catalog['parameters']['arc_warlock_surface_dynamic'] = store('surface/dynamic.json', read(source / 'dynamic.json'))
    catalog['parameters']['arc_warlock_surface_projections'] = store('surface/projections.json', definitions['surface_projections'])
    emitter['surface_projections'] = 'arc_warlock_surface_projections'
    emitter['shared_sources'] = [dict(sequences=used, emitters='arc_warlock_surface_emitters',
        dynamic='arc_warlock_surface_dynamic', roots='arc_warlock_surface_dynamic')]
    catalog['parameters']['arc_warlock_layer_emitters'] = store('emitters.json', emitter)
    store('catalog.json', catalog)
    java = assets.parents[2] / 'java/com/atlanticpho/destiny2mod/client/render/NativeSolarSourceAssets.java'
    text = java.read_text(encoding='utf8')
    pattern = r'("destiny2mod:native_skills/arc/warlock_sustain_layers/catalog.json"\),\s*")[0-9a-f]{64}(")'
    text, count = re.subn(pattern, lambda m: m[1] + hashlib.sha256((target / 'catalog.json').read_bytes()).hexdigest() + m[2], text)
    assert count == 1
    java.write_text(text, encoding='utf8')
    (source / 'staged.json').write_text(json.dumps(dict(files=written, sequences=sorted(timelines), water=False, photon_verified=False), indent=2) + '\n')
    return len(written)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=Path, required=True)
    parser.add_argument('--assets', type=Path, required=True)
    args = parser.parse_args()
    print('Staged', stage(args.source.resolve(), args.assets.resolve()), 'resources')
