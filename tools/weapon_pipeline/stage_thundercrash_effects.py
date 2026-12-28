"""Assemble the verified Thundercrash source closure without launching a client.

The output is a reviewable resource tree. Publication is separate: extracting
every dependency does not assert that its runtime consumers are connected.
"""
import argparse
import copy
import hashlib
import json
import struct
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / 'src/main/resources/assets/destiny2mod'
PREFIX = 'native_skills/arc/thundercrash_complete/'


def read(path):
    return json.loads(Path(path).read_text(encoding='utf-8-sig'))


def digest(data):
    return hashlib.sha256(data).hexdigest()


def pinned(entry):
    data = Path(entry['path']).read_bytes()
    if digest(data) != entry['sha256'] or len(data) != entry['bytes']:
        raise ValueError('Changed source: ' + entry['path'])
    return data


def stage(source, output, base_source=None):
    files = []

    def store(name, value):
        data = value if isinstance(value, bytes) else (json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + '\n').encode('utf8')
        target = output / 'assets/destiny2mod' / PREFIX / name
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(data)
        entry = dict(resource='destiny2mod:' + PREFIX + name, sha256=digest(data), bytes=len(data))
        files.append(dict(entry, path=str(target)))
        return entry

    def catalog_bytes(entry):
        data = (ASSETS.parent / Path(*entry['resource'].split(':'))).read_bytes()
        assert digest(data) == entry['sha256'] and len(data) == entry['bytes']
        return data

    catalogs = [read(p) for p in (ASSETS / 'native_skills').rglob('catalog.json') if PREFIX not in p.as_posix()]
    known_stages = {(s['material'], s['stage']): s for c in catalogs for s in c.get('stages', [])}
    known_textures = {t: v for c in catalogs for t, v in c.get('textures', {}).items()}
    known_parameters = {t: v for c in catalogs for t, v in c.get('parameters', {}).items()}
    inventory = read(source / 'particle-inventory.json')
    timeline = read(source / 'native_timeline_v2.json')
    auxiliaries = read(source / 'auxiliary-source.json')
    required_materials = set(read(source / 'remaining-material-coverage.json')['materials'])
    if (source / 'surface-projection.json').exists():
        required_materials.update(r['material'] for r in read(source / 'surface-projection.json')['resources'].values())
    catalog = dict(format=1, item=119041298, family='arc_thundercrash_owned_main_contact',
                   runtime_admitted=False, whole_skill_test_allowed=False,
                   CPU={}, particles=[], stages=[], textures={}, parameters={}, models={}, model_buffers={})
    for tag, program in inventory['programs'].items():
        raw = pinned(program['source'])
        assert program['decoded']['source_sha256'] == digest(raw), tag
        catalog['CPU'][tag] = dict(source=store('cpu/' + tag.lower() + '.bin', raw),
                                   AST=store('cpu/' + tag.lower() + '.json', program['decoded']))
    for particle in inventory['particles']:
        tag = particle['tag']
        catalog['particles'].append(dict(tag=tag, slots=particle['slots'],
            source=store('particle/' + tag.lower() + '.bin', pinned(particle['source']))))
    stages = {}
    folders = (source, source / 'remaining') if base_source is None else (base_source, base_source / 'remaining', source / 'remaining')
    if base_source is not None and (base_source.parent / 'thunder-surface-materials/glsl/stages.json').exists():
        folders += (base_source.parent / 'thunder-surface-materials',)
    if base_source is not None:
        base_timelines = {s['sequence']: s['source']['sha256'] for s in read(base_source / 'native_timeline_v2.json')['sequences']}
        current_timelines = {s['sequence']: s['source']['sha256'] for s in timeline['sequences']}
        assert all(current_timelines.get(k) == v for k, v in base_timelines.items()), 'Changed parent source generation'
    for folder in folders:
        converted = read(folder / 'glsl/stages.json')
        assert not converted['errors'] and converted['converted'] == len(converted['rows'])
        for row in converted['rows']:
            key = (row['material'], row['stage'])
            assert key not in stages, key
            stages[key] = dict(material=row['material'], stage=row['stage'], material_stage=row['material_stage'],
                TFX=row['TFX'], ABI=row['ABI'], original_metadata=row['original_metadata'],
                source_DXBC=row['source_DXBC'], body_sha256=row['translated_body']['sha256'], exact_material_bits_present=True,
                wrapper=store('shader/' + row['material'].lower() + '_' + row['stage'].lower() + '.glsl', pinned(row['wrapper'])))
    for key, row in known_stages.items():
        if key[0] in required_materials and key not in stages:
            selected = copy.deepcopy(row)
            selected['wrapper'] = store('shader/' + key[0].lower() + '_' + key[1].lower() + '.glsl', catalog_bytes(row['wrapper']))
            stages[key] = selected
    assert {key[0] for key in stages} == required_materials
    catalog['stages'] = [stages[k] for k in sorted(stages)]
    coverage = read(source / 'texture-coverage.json')
    for tag in coverage['reused']:
        catalog['textures'][tag] = copy.deepcopy(known_textures[tag])
    uploads = source / 'texture-upload/complete-report.json'
    for row in read(uploads if uploads.exists() else source / 'texture-upload/report.json')['rows']:
        entry = copy.deepcopy(row)
        entry['upload_payload'] = store('texture/' + row['tag'].lower() + '.bin', pinned(row['upload_payload']))
        catalog['textures'][row['tag']] = entry
    # Referenced, previously integrated materials retain their actual native
    # texture entries; this is dependency discovery, not an ability preload list.
    for row in catalog['stages']:
        for texture in row['material_stage'].get('textures', []):
            tag = texture['tag']
            if tag not in catalog['textures']:
                catalog['textures'][tag] = copy.deepcopy(known_textures[tag])
    for tag, texture in catalog['textures'].items():
        if not texture['upload_payload']['resource'].startswith('destiny2mod:' + PREFIX):
            texture['upload_payload'] = store('texture/' + tag.lower() + '.bin', catalog_bytes(texture['upload_payload']))
    models = read(source / 'geometry-models.json' if (source / 'geometry-models.json').exists() else source / 'model-buffers/complete_model_buffers.json')
    assert models['all_source_parts_included'] and not models['GL_run']
    for model in models['models']:
        model = copy.deepcopy(model)
        raw = Path(model['original_model']).read_bytes()
        assert digest(raw) == model['model_sha256']
        model['source'] = store('model/' + model['model'].lower() + '_source.bin', raw)
        model.update(source_model_scale=list(struct.unpack_from('<4f', raw, 80)),
                     source_model_translation=list(struct.unpack_from('<4f', raw, 96)),
                     source_UV_transform=list(struct.unpack_from('<4f', raw, 112)),
                     transforms_applied=False, UV_flipped=False)
        catalog['models'][model['model']] = store('model/' + model['model'].lower() + '.json', model)
    for buffer in models['buffers']:
        header, payload = Path(buffer['header']).read_bytes(), Path(buffer['payload']).read_bytes()
        assert digest(header) == buffer['header_sha256'] and digest(payload) == buffer['payload_sha256']
        stride = buffer['stride']
        if stride is None:
            roles = {b['role'] for m in models['models'] for mesh in m['meshes'] for b in mesh['buffers'] if b['tag'] == buffer['tag']}
            assert roles == {'indices'}, 'Missing vertex stride ' + buffer['tag']
            stride = 0  # Index buffers have no vertex stride in this catalog.
        catalog['model_buffers'][buffer['tag']] = dict(stride=stride,
            header=store('model_buffer/' + buffer['tag'].lower() + '_header.bin', header),
            payload=store('model_buffer/' + buffer['tag'].lower() + '_payload.bin', payload))
    inherited = source if base_source is None else base_source
    bodies = [copy.deepcopy(r) for r in auxiliaries['works'] if r['kind'] == 5]
    for body in bodies:
        raw = bytes.fromhex(body['original_resource'])
        base = 0x88 + struct.unpack_from('<q', raw, 0x78)[0]
        materials = set()
        for stage_number in (0, 7, 8):
            if not struct.unpack_from('<I', raw, 8)[0] & (1 << stage_number):
                continue
            first = struct.unpack_from('<h', raw, (0x40 if stage_number == 0 else 0x10) + stage_number * 2)[0]
            if first == -1:
                continue
            assert first >= 0
            materials.update(f'{v:08X}' for v in struct.unpack_from('<5I', raw, base + first * 4))
        body['source_resource'] = body['tag']
        body['original_definition'] = body['original_resource']
        body['required_object_channel_keys'] = sorted({i['key'] for row in catalog['stages']
            if row['material'] in materials for i in row['TFX']['inputs'] if i['kind'] == 'object_channel'})
    parameters = {
        'arc_thundercrash_timeline': timeline,
        'arc_thundercrash_emitters': read(source / 'native_emitters.json'),
        'arc_thundercrash_routes': read(source / 'pose-routes.json'),
        'arc_thundercrash_graph': read(inherited / 'visual-graph.json'),
        'arc_thundercrash_geometry': read(source / 'geometry-bindings.json'),
        'arc_thundercrash_auxiliary': dict(works=[r for r in auxiliaries['works'] if r['kind'] != 5]),
        'arc_thundercrash_body_materials': dict(works=bodies),
        'arc_thundercrash_children': read(inherited / 'owned-children.json'),
    }
    if base_source is not None:
        parameters['arc_thundercrash_owned_domains'] = read(source / 'owned-wrapper-domains.json')
        parameters['arc_thundercrash_work_contracts'] = read(source / 'work-contracts.json')
        for work in parameters['arc_thundercrash_work_contracts']['works']:
            if work['kind'] != 19:
                continue
            component = Path(work['source']['path']).read_bytes()
            assert digest(component) == work['source']['sha256']
            runtime = work['original_runtime']
            offset = runtime['offset']
            assert runtime['schema'] == '80803727' and offset + 28 <= len(component)
            assert component[offset:offset + 20].hex() == runtime['raw']
            work['actual_runtime_28'] = component[offset:offset + 28].hex()
        parameters['arc_thundercrash_surface_response'] = read(source / 'surface-response.json')
        parameters['arc_thundercrash_surface_projection'] = read(source / 'surface-projection.json')
        parameters['arc_thundercrash_instance_inputs'] = read(source / 'instance-inputs.json')
        parameters['arc_thundercrash_feedback'] = read(source / 'feedback.json')
        parameters['arc_thundercrash_contacts'] = read(source / 'contacts.json')
        parameters['arc_thundercrash_view_requests'] = read(source / 'view-requests.json')
        # These components are actual members of the selected child wrappers.
        # Reuse their pinned source declarations, not the Fists runtime owner.
        local = json.loads(catalog_bytes(known_parameters['arc_fists_surface_local_channels']))
        work = next(w for w in parameters['arc_thundercrash_work_contracts']['works']
                    if w['sequence'] == local['sequence'] and w['work'] == local['work'])
        assert work['original_work_bytes'] == local['original_work_bytes']
        parameters['arc_thundercrash_local_channels'] = local
        timers = json.loads(catalog_bytes(known_parameters['arc_fists_visual_lifetimes']))
        selected = {w['wrapper']: w for w in parameters['arc_thundercrash_owned_domains']['wrappers']}
        timers['wrappers'] = [w for w in timers['wrappers'] if w['wrapper'] in selected]
        assert {w['wrapper'] for w in timers['wrappers']} == {'80C3A390'}
        # The component bytes must be the exact dependency extracted for Thundercrash.
        for timer in timers['wrappers']:
            assert timer['component'] in selected[timer['wrapper']]['members']
            assert digest((source / 'wrapper-components/raw' / (timer['component'] + '.bin')).read_bytes()) == timer['source']['sha256']
        parameters['arc_thundercrash_lifetimes'] = timers
        audio_assets=base_source.parent/'thunder-audio-stage/assets/destiny2mod'
        for kind,folder in (('audio','thundercrash_audio'),('surface_audio','thundercrash_surface_audio')):
            profile=read(audio_assets/'native_skills/arc'/folder/'profile.json')
            for media in profile['media']:
                raw=(audio_assets/media['resource'].split(':',1)[1]).read_bytes()
                assert digest(raw)==media['converted_OGG']['sha256'] and len(raw)==media['converted_OGG']['bytes']
                media['resource']=store('audio/'+media['id'].lower()+'.ogg',raw)['resource']
            parameters['arc_thundercrash_'+kind]=profile
    parameters.update({tag: dict(value, tag=tag) for tag, value in auxiliaries['parameters'].items()})
    for key, value in parameters.items():
        previous = known_parameters.get(key)
        if previous is not None:
            old_path = ASSETS.parent / Path(*previous['resource'].split(':'))
            old_bytes = old_path.read_bytes()
            assert digest(old_bytes) == previous['sha256'] and len(old_bytes) == previous['bytes']
            old = json.loads(old_bytes)
            # The catalog key supplies identity. Some older publishers also
            # duplicated it inside the decoded parameter. Compare all runtime
            # data and original-byte pins before retaining that existing entry.
            def comparable(item):
                item = copy.deepcopy(item)
                if 'tag' in item:
                    assert item.pop('tag') == key
                if 'source' in item and set(item['source']) == {'path', 'bytes', 'sha256'}:
                    item['source'].pop('path')
                return item
            assert comparable(old) == comparable(value), 'Changed shared parameter ' + key
            catalog['parameters'][key] = store('parameter/' + key.lower() + '.json', old)
            continue
        catalog['parameters'][key] = store('parameter/' + key.lower() + '.json', value)
    catalog_entry = store('catalog.json', catalog)
    # Each declared Work remains present. This report deliberately does not
    # turn a complete resource census into a runtime/visual acceptance claim.
    receipt = dict(catalog=catalog_entry, files=files, source_sequences=[s['sequence'] for s in timeline['sequences']],
        declared_works=sum(len(s['works']) for s in timeline['sequences']),
        particle_works=len(read(source / 'native_emitters.json')['works']), particles=len(catalog['particles']),
        CPU=len(catalog['CPU']), materials=len(required_materials), shader_stages=len(stages),
        auxiliary_works=len(parameters['arc_thundercrash_auxiliary']['works']),
        body_works=len(parameters['arc_thundercrash_body_materials']['works']),
        models=len(catalog['models']), textures=len(catalog['textures']),
        runtime_admitted=False, client_run=False, visual_acceptance=False)
    (output / 'manifest.json').write_text(json.dumps(receipt, indent=2) + '\n', encoding='utf8')
    print(json.dumps({k: v for k, v in receipt.items() if k != 'files'}))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', required=True, type=Path)
    parser.add_argument('--out', required=True, type=Path)
    parser.add_argument('--base-source', type=Path)
    args = parser.parse_args()
    stage(args.source, args.out, args.base_source)
