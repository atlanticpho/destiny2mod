"""Stage source-owned body arcs and terminal world Works into the Arc catalog.

Preserves native Work/selector indices, programs and material bits. Shared
feedback/HUD branches are outside these actor-owned world projections.
"""
import argparse
import copy
import hashlib
import json
import struct
from pathlib import Path
from stage_arc_warlock_layers import read, pinned, phase


def stage(source, assets):
    base = assets / 'native_skills/arc'
    target = base / 'warlock_sustain_layers'
    catalog = read(target / 'catalog.json')
    written = []

    def store(relative, value):
        data = value if isinstance(value, bytes) else (json.dumps(value, ensure_ascii=False, separators=(',', ':'), allow_nan=False) + '\n').encode()
        path = base / relative
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
        pin = dict(resource='destiny2mod:native_skills/arc/' + relative,
                   bytes=len(data), sha256=hashlib.sha256(data).hexdigest())
        written.append(pin)
        return pin

    def local(relative, value):
        return store('warlock_sustain_layers/' + relative, value)

    for row in read(source / 'dependencies.json'):
        tag = row['tag']
        raw = (source / 'particles/raw' / (tag + '.bin')).read_bytes()
        assert hashlib.sha256(raw).hexdigest() == row['sha256']
        catalog['particles'] = [p for p in catalog['particles'] if p['tag'] != tag]
        catalog['particles'].append(dict(tag=tag, slots=row['slots'], source=local('particle/' + tag.lower() + '.bin', raw)))
        cpu = row['slots']['0']
        raw = (source / 'programs/raw' / (cpu + '.bin')).read_bytes()
        ast = read(source / 'programs' / (cpu + '.json'))
        assert ast['source_sha256'] == hashlib.sha256(raw).hexdigest()
        catalog['CPU'][cpu] = dict(source=local('cpu/' + cpu.lower() + '.bin', raw), AST=local('cpu/' + cpu.lower() + '.json', ast))
    translated = read(source / 'glsl/converted/stages.json')
    assert not translated['errors'] and all(r['converted'] for r in translated['rows'])
    for row in translated['rows']:
        catalog['stages'] = [r for r in catalog['stages'] if (r['material'], r['stage']) != (row['material'], row['stage'])]
        entry = {k:row[k] for k in ('material','stage','material_stage','TFX','ABI','original_metadata','source_DXBC')}
        entry.update(body_sha256=row['translated_body']['sha256'], exact_material_bits_present=True,
                     wrapper=local('shader/' + row['material'].lower() + '_' + row['stage'].lower() + '.glsl', pinned(row['wrapper'])))
        catalog['stages'].append(entry)
    for row in read(source / 'texture-upload/report.json')['rows']:
        entry = dict(row)
        entry['upload_payload'] = local('texture/' + row['tag'].lower() + '.bin', pinned(row['upload_payload']))
        entry['source_header_payload'] = local('texture/' + row['tag'].lower() + '_header.bin', pinned(row['source_header']))
        catalog['textures'][row['tag']] = entry

    emitters = read(source / 'native_emitters.json')['works']
    body_specs = [('stormtrance_body', '80C36154', 1081893460, {17,35,36,37,38,41,42}, 'arc_storm_sustain_emitters'),
                  ('chaos_reach_work13', '80C3AF8C', 1081893461, {13,31,32,33,34,37,38}, 'arc_chaos_particle_emitters')]
    for folder, tag, inventory, selected, parameter in body_specs:
        old = read(base / folder / 'phase_sequences.json')
        row = phase(source, tag, inventory, 'roaming_body', selected)
        row['auxiliary_works'] = [41,42] if tag == '80C36154' else [37,38]
        # Native imports retain their initial 0 when their parent export misses.
        # CPU programs map this input; zero is not a visibility switch.
        row['flight_inputs']['AA44923D'] = [0,0,0,0]
        row['flight_inputs']['4CB26149'] = [0,0,0,0]
        old['rows'] = [row]
        old['scope'] = 'Source chest, hand/foot arcs and body lights. Native actor phase 2; no shared HUD branch.'
        store(folder + '/phase_sequences.json', old)
        body_catalog = read(base / folder / 'catalog.json')
        body_catalog['parameters'][parameter] = store(folder + '/parameter/emitters.json', dict(format=1,works=[r for r in emitters if r['sequence']==tag and r['work_index'] in selected]))
        store(folder + '/catalog.json', body_catalog)

    selected_end = {24,25,26,27,28}
    phases = read(target / 'phase_sequences.json')
    phases['rows'] = [r for r in phases['rows'] if r['phase'] != 'super_terminal']
    for tag, inventory in [('80C36176',1081893460),('80C3AF8E',1081893461)]:
        row = phase(source, tag, inventory, 'super_terminal', selected_end)
        row['auxiliary_works'] = [25]
        phases['rows'].append(row)
    local('phase_sequences.json', phases)
    all_emitters = read(target / 'emitters.json')
    terminal_tags = {'80C36176','80C3AF8E'}
    all_emitters['works'] = [r for r in all_emitters['works'] if r['sequence'] not in terminal_tags]
    all_emitters['works'] += [r for r in emitters if r['sequence'] in terminal_tags and r['work_index'] in selected_end]
    catalog['parameters']['arc_warlock_layer_emitters'] = local('emitters.json', all_emitters)
    auxiliary = read(source / 'terminal-lights.json')
    # Existing auxiliary registration owns all Warlock body and ending lights.
    body_catalog = read(base / 'stormtrance_body/catalog.json')
    pin = body_catalog['parameters']['arc_storm_sustain_lights']
    path = assets / pin['resource'].split(':',1)[1]
    lights = read(path)
    lights['works'] = [r for r in lights['works'] if r['sequence'] not in terminal_tags] + auxiliary['works']
    relative = path.relative_to(base).as_posix()
    body_catalog['parameters']['arc_storm_sustain_lights'] = store(relative,lights)
    store('stormtrance_body/catalog.json',body_catalog)
    local('catalog.json',catalog)
    (source / 'staged-resources.json').write_text(json.dumps(dict(files=written, runtime_verified=False),indent=2)+'\n',encoding='utf8')
    return len(written)


if __name__ == '__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source',type=Path,required=True)
    parser.add_argument('--assets',type=Path,required=True)
    args=parser.parse_args()
    print('Staged',stage(args.source.resolve(),args.assets.resolve()),'resource files')
