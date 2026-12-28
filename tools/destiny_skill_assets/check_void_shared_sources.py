"""Offline audit of the Void Rift selection records and the Hunter cast exclusion."""
import hashlib
import json
from pathlib import Path
import sys

RESOURCES = Path(__file__).resolve().parents[2] / 'src/main/resources'
SKILLS = RESOURCES / 'assets/destiny2mod/native_skills'


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def check(src):
    def raw(tag):
        return (src / 'raw' / (tag + '.bin')).read_bytes()

    items = {i['inventory_hash']: i for i in read(src / 'coverage/void-skills.json')}
    edges = {(e['owner'], e['target']) for e in read(src / 'asset-dependency-graph.json')['edges']}
    contract = read(SKILLS / 'arc_rift/shared_field_source_contract.json')
    identical = {x['tag']: x['sha256'] for x in contract['byte_identical_resources']}
    actors = {a['property_raw40']: a for a in contract['shared_source_actors']}
    bank = SKILLS / 'solar_rift/field_source/parameter'
    projection = {a['sequence']: a for a in read(bank / 'solar_rift_projection.json')['sources']}
    selected = {a['sequence']: a['selected_particle_works']
                for a in read(bank / 'solar_rift_admission.json')['sequences']}
    gameplay = read(RESOURCES / 'data/destiny2mod/guardian_native_class_gameplay.json')
    expected = {'healing_rift': ('80C370DC', '80C32C70', '80C370D6'),
                'empowering_rift': ('80C371D6', '80C32BEE', '80C3717A')}
    found = set()
    for skill in gameplay['entries']:
        mode = skill['mode']
        if skill['element'] != 'void' or mode not in expected:
            continue
        item = items[skill['inventory_hash']]
        row, = item['rows']
        pos = row['source_offset']
        selector = raw(item['item'])[pos:pos + 40].hex()
        assert selector == row['raw40_hex']
        actor = actors[selector]
        assert actor['modifier_key'] == row['parameter_key']
        assert (row['wrapper'], actor['modifier']) in edges
        assert (row['wrapper'], '80C323CC') in edges
        key = bytes.fromhex(row['parameter_key'])[::-1]
        assert key == bytes.fromhex(selector)[4:8]
        for tag in (row['wrapper'], actor['modifier'], '80C323CC'):
            assert hashlib.sha256(raw(tag)).hexdigest() == identical[tag]
        assert key in raw(actor['modifier']) and key in raw('80C323CC')
        common, field = actor['field_sequences']
        assert common == '80C32B1D' and selected[common] and selected[field]
        assert (actor['field_wrapper'], field, projection[field]['material']) == expected[mode]
        assert mode not in found
        found.add(mode)
        print(mode, skill['inventory_hash'], row['parameter_key'], *expected[mode])
    assert found == set(expected)

    # The shared component is not a sufficient selection rule. Every particle
    # work is underneath either the Trick or the Weighted predicate.
    timeline = read(SKILLS / 'hunter_solar_knives_full/source_run1/parameter/timeline.json')
    seq, = [s for s in timeline['sequences'] if s['sequence'] == '80C33BCE']
    assert hashlib.sha256(raw(seq['sequence'])).hexdigest() == seq['source']['sha256']
    assert ('80C30FA1', seq['sequence']) in edges
    for inv in (1139822081, 1139822080):
        assert items[inv]['wrappers'] == ['80C30FA1']
    gated = {}
    for work in seq['works']:
        if not work.get('particles'):
            continue
        parent = work['parent']
        while parent >= 0:
            group = seq['groups'][parent]
            predicate = group.get('start_predicate')
            if predicate:
                key = seq['bound_keys'][predicate['source_channel_index']]
                assert key in ('9E20CC5F', '0C697E26') and predicate['minimum'] > 0.5
                gated.setdefault(key, set()).update(work['particles'])
                break
            parent = group['parent']
        else:
            raise ValueError('Re-evaluate ungated particle work ' + str(work['index']))
    assert set.union(*gated.values()) == set(items[1139822081]['particle_tags']) == set(items[1139822080]['particle_tags'])
    print('Excluded Hunter cast particle tags by predicate', {k: len(v) for k, v in gated.items()})


if __name__ == '__main__':
    check(Path(sys.argv[1]))
