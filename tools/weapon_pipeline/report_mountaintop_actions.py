"""Reproduce Mountaintop action findings from extracted resources and selectors."""
import argparse
import hashlib
import json
import struct
from pathlib import Path

from decode_action_selectors import (KNOWN_WORDS, decode_layer_links, fnv,
                                     read_tag, select)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root', type=Path)
    root = parser.parse_args().root
    source, research = root / 'source', root / 'animation_research'
    tables = {name: json.loads((research / file).read_text(encoding='utf-8'))
              for name, file in [('player', 'action_selectors.json'),
                                 ('alternate_player', 'alternate_player_action_selectors.json'),
                                 ('weapon', 'weapon_action_selectors.json')]}
    for table in tables.values():
        for tag, digest in [(table['source'], table['sha256']),
                            (table['bank'], table['bank_sha256']),
                            (table['registry_source'], table['registry_sha256'])]:
            if hashlib.sha256(read_tag(source, tag)).hexdigest() != digest:
                raise ValueError('Stale selector export: ' + tag)
    words = json.loads((source / 'action_word_matches.json').read_text())['matches']
    words.update({fnv(word): [word] for word in KNOWN_WORDS})
    hash64 = {x['hash64']: x['target'] for path in
              [source / 'hash64_links.json', source / 'action_search/hash64_links.json']
              for x in json.loads(path.read_text(encoding='utf-8-sig'))}
    layers = {}
    for tag in ('80C3E6AE', '80C3E720'):
        data = read_tag(source, tag)
        layers[tag] = dict(sha256=hashlib.sha256(data).hexdigest(),
                           layers=decode_layer_links(data, hash64, words))
    item = json.loads((source / 'catalog.json').read_text(encoding='utf-8-sig'))['items'][0]
    if item['inventory_hash'] != 3993415705:
        raise ValueError('This report targets the classic Crucible Mountaintop')
    # Content-group keyed weapon configuration; retain exact byte evidence.
    data = read_tag(source, '80CED54B')
    group = int(item['content_group'], 16)
    key = struct.pack('<III', group, int(fnv('rifle'), 16), int(fnv('grenade_launcher_2'), 16))
    offset = data.find(key)
    if offset < 0 or data.find(key, offset + 1) >= 0:
        raise ValueError('Cannot uniquely establish the classic weapon family')
    family = dict(source='80CED54B', sha256=hashlib.sha256(data).hexdigest(),
                  content_group=item['content_group'], record_offset=offset,
                  family_offset=offset+8, family_hash=fnv('grenade_launcher_2'),
                  family_name='grenade_launcher_2', selector_dimension=3)
    evaluations = []
    cases = [('player', 'fire', {3: '7227540F'}),
             ('player', 'reload_full', {3: '7227540F'}),
             ('player', 'reload_full', {3: '7227540F', 4: '811C9DC5'}),
             ('player', 'reload_full', {3: '7227540F', 4: '723776BC'}),
             ('weapon', 'idle', {3: '7227540F'}),
             ('weapon', 'fire_1', {3: '7227540F'}),
             ('weapon', 'reload_1', {3: '7227540F'})]
    for table_name, action, context in cases:
        table = tables[table_name]
        row = next(x for x in table['actions'] if x['action_hash'] == fnv(action))
        registry = {int(k): v for k, v in table['token_registry'].items()}
        evaluations.append(dict(table=table_name, action=action, context=context,
                                dimension_4_runtime_value_known=False,
                                result=select(row, context, registry)))
    clips = []
    for tag in ('80A8A116', '80A8A125', '80A8A126', '80A8A127', '80A8A12C', '80A8A133', '80A8A136'):
        uses = []
        for table in tables.values():
            for action in table['actions']:
                for index, choices in enumerate(action['choices']):
                    if any(c['clip'] == tag for c in choices):
                        uses.append(dict(source=table['source'], action_hash=action['action_hash'],
                                         names=action['names'], selector_index=action['selector_index'],
                                         choice_group=index, name_offset=action['name_offset']))
        layer_uses = []
        for source_tag, table in layers.items():
            for layer in table['layers']:
                for group in layer['groups']:
                    for node in group['nodes']:
                        if node['clip'] == tag:
                            layer_uses.append(dict(source=source_tag, names=layer['names'],
                                                   name_hash=layer['name_hash'], **node))
        clips.append(dict(clip=tag, action_uses=uses, layer_uses=layer_uses))
    result = dict(inventory_hash=item['inventory_hash'], family=family, clips=clips,
                  evaluations=evaluations, layer_resources=layers,
                  decoded_action_entries=sum(len(t['actions']) for t in tables.values()),
                  original_native_selector_execution_verified=False,
                  original_transition_timing_recovered=False,
                  playable_weapon_ready=False,
                  unresolved=['dimension 4 token 723776BC meaning and runtime input',
                              'action 2D375B36 name and trigger',
                              'progressive layer weights, controls and trigger',
                              '78/79-node shared action binding to matching source rigs',
                              'original transition timing, input scheduling and sound events'])
    output = research / 'mountaintop_action_map.json'
    output.write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding='utf-8')
    print(output)
    print('251 action entries; 7 clip usages traced; complete state machine remains false')


if __name__ == '__main__':
    main()
