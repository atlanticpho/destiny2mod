"""Regression checks against original latest-build selector/bank/registry bytes."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
import json
import struct
import unittest
from pathlib import Path

from decode_action_selectors import (KNOWN_WORDS, decode, decode_bank, decode_layer_links,
                                     decode_registry, fnv, read_tag, select)

ROOT = _project_path(Path('E:/A1/weapons/mountaintop/source'))


class ActionSelectorTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.words = json.loads((_project_path(ROOT / 'action_word_matches.json')).read_text())['matches']
        cls.words.update({fnv(word): [word] for word in KNOWN_WORDS})
        cls.links = {x['hash64']: x['target'] for path in
                     [_project_path(ROOT / 'hash64_links.json'), _project_path(ROOT / 'action_search/hash64_links.json')]
                     for x in json.loads(path.read_text(encoding='utf-8-sig'))}
        cls.registry = decode_registry(read_tag(ROOT, '80C3C18B'), cls.words)
        cls.tables = {}
        for tag, bank in [('80C3E6A2', '80C3E6A1'), ('80C3E71E', '80C3E71D'),
                          ('80CECC4A', '80CECC47')]:
            rows = decode_bank(read_tag(ROOT, bank), cls.links, lambda t: read_tag(ROOT, t))
            cls.tables[tag] = decode(read_tag(ROOT, tag), rows, cls.words)

    def action(self, name, tag='80C3E6A2'):
        return next(x for x in self.tables[tag] if x['action_hash'] == fnv(name))

    def clips(self, name, context, tag='80C3E6A2'):
        return [x['clip'] for x in select(self.action(name, tag), context,
                                         self.registry)['choices']]

    def test_all_three_real_tables_parse(self):
        self.assertEqual([117, 126, 8], [len(x) for x in self.tables.values()])

    def test_all_185_registry_masks_equal_parent_chains(self):
        self.assertEqual(185, len(self.registry[3]))
        self.assertEqual(['429656BC', '7227540F', '6312A690'],
                         self.registry[3]['429656BC']['ancestors'][:3])
        bad = bytearray(read_tag(ROOT, '80C3C18B'))
        bad[0xfd0] ^= 4
        with self.assertRaisesRegex(ValueError, 'bitset'):
            decode_registry(bad, self.words)

    def test_classic_family_inherits_fire_and_burst_overrides(self):
        for tag in ('80C3E6A2', '80C3E71E'):
            self.assertEqual(['80A8A133'], self.clips('fire', {3: '7227540F'}, tag))
            self.assertEqual(['80A8A125'], self.clips('fire', {3: '429656BC'}, tag))

    def test_missing_reload_input_is_not_silently_defaulted(self):
        result = select(self.action('reload_full'), {3: '7227540F'}, self.registry)
        self.assertIsNone(result['choices'])
        self.assertEqual(4, result['missing_dimension'])

    def test_empty_and_full_reload_share_same_selector(self):
        self.assertEqual(self.action('reload_full')['selector_index'],
                         self.action('reload_empty')['selector_index'])
        for name in ('reload_full', 'reload_empty'):
            self.assertEqual(['80A8A126'], self.clips(name, {3: '7227540F', 4: '811C9DC5'}))
            self.assertEqual(['80A8A136'], self.clips(name, {3: '7227540F', 4: '723776BC'}))

    def test_weapon_body_uses_separate_four_node_clips(self):
        self.assertEqual(['80A8B718'], self.clips('idle', {3: '7227540F'}, '80CECC4A'))
        self.assertEqual(['80A8B71A'], self.clips('reload_1', {3: '7227540F'}, '80CECC4A'))
        row = select(self.action('reload_1', '80CECC4A'), {3: '7227540F'}, self.registry)
        self.assertEqual((89, 4), (row['choices'][0]['frames'], row['choices'][0]['nodes']))

    def test_127_is_a_layer_reference_in_both_player_banks(self):
        for tag in ('80C3E6AE', '80C3E720'):
            layers = decode_layer_links(read_tag(ROOT, tag), self.links, self.words)
            layer = next(x for x in layers if x['name_hash'] == fnv('progressive'))
            expected = ['80A8A127'] if tag == '80C3E6AE' else ['80A8A127', '80A8A131']
            self.assertEqual(expected, [n['clip'] for g in layer['groups'] for n in g['nodes']])
            self.assertFalse(layer['blend_evaluation_recovered'])

    def test_wrong_old_condition_layout_is_rejected(self):
        bank = decode_bank(read_tag(ROOT, '80C3E6A1'), self.links, lambda t: read_tag(ROOT, t))
        bad = bytearray(read_tag(ROOT, '80C3E6A2'))
        struct.pack_into('<I', bad, 0xd10 - 8, 0)
        with self.assertRaisesRegex(ValueError, 'schema'):
            decode(bad, bank, self.words)

    def test_cycle_and_unknown_weapon_are_not_selected(self):
        row = copy.deepcopy(self.action('fire'))
        row['conditions'][0]['greater'] = 0
        with self.assertRaisesRegex(ValueError, 'cycle'):
            select(row, {3: '7227540F'}, self.registry)
        result = select(self.action('fire'), {3: 'DEADBEEF'}, self.registry)
        self.assertIsNone(result['choices'])
        self.assertEqual('DEADBEEF', result['unknown_token'])


if __name__ == '__main__':
    unittest.main(verbosity=2)
