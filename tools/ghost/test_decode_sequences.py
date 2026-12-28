"""Regression checks against locally extracted, SHA-checked native sequences."""
import copy
import struct
import unittest
from pathlib import Path
if __package__:
    from .decode_sequences import Source, graph
else:
    from decode_sequences import Source, graph


ROOT = Path('E:/A1/mobility/sparrow/presentation/wayfarer-exhaust')


@unittest.skipUnless((ROOT / 'raw/80C457F5.json').exists(), 'Local Wayfarer source extract required')
class SequenceTests(unittest.TestCase):
    def setUp(self):
        self.source = Source(ROOT, '80C457F5')

    def test_conditional_children_are_retained_without_claiming_they_all_play(self):
        parsed = graph(self.source, {})
        gates = [f for f in parsed['flows'] if f['node_class'] == '808091D9']
        self.assertEqual([len(f['children']) for f in gates], [5, 1])
        self.assertTrue(all(f['branch_evaluation_verified'] is False for f in gates))
        self.assertTrue(all(len(f['conditional_payload_hex']) == 80 for f in gates))

    def test_empty_particle_references_are_not_resource_requests(self):
        works = graph(self.source, {})['works']
        self.assertEqual(sum(len(w.get('particle_tags', [])) for w in works), 7)
        self.assertEqual(works[0]['particle_tags'], [])
        self.assertEqual(works[0]['particle_entries'][0]['particle'], 'FFFFFFFF')
        self.assertFalse(works[0]['particle_entries'][0]['enabled_reference'])

    def test_unknown_flow_layout_is_rejected(self):
        source = copy.copy(self.source)
        parsed = graph(source, {})
        source.data = bytearray(source.data)
        struct.pack_into('<I', source.data, parsed['flows'][1]['node_offset'] - 4, 0xDEADBEEF)
        with self.assertRaisesRegex(ValueError, 'unknown flow layout'):
            graph(source, {})

    def test_conditional_child_must_reference_an_existing_node(self):
        source = copy.copy(self.source)
        parsed = graph(source, {})
        child = source.array(parsed['flows'][1]['node_offset'] + 32, 0x808094E9, 4)[0]
        source.data = bytearray(source.data)
        struct.pack_into('<I', source.data, child, 0xFFFF0000)
        with self.assertRaisesRegex(ValueError, 'invalid graph child'):
            graph(source, {})


if __name__ == '__main__': unittest.main()
