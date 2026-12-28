"""Current actual listener/relation bindings; reject a same-hash nonbinding."""
import copy
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path
from source_object_channels import load
from source_audio_listener_inputs import global_channel, relation_binding
from source_audio_rtpc import decode
from bind_mountaintop_audio import field

LATEST = Path('E:/A1/weapons/workbench/1345867570/runs/latest_20261007_1345867570')


class OriginalAudioListenerInputs(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.graph = next(g for g in load(LATEST) if 'D6FA8024' in g['channels'])
        cls.tree = ET.fromstring('<banks>'+(LATEST/'source/audio_sequences/runtime_banks.xml').read_text(encoding='utf8')+'</banks>')

    def test_actual_parent_relation_import_and_owned_alias(self):
        result = relation_binding(self.graph)
        self.assertEqual(result['parent_import']['hash'], 'E729F6E8')
        self.assertEqual(result['parent_import']['target_hash'], 'D6FA8024')
        self.assertEqual(result['source_actor_relation_getter_rva'], '01814C70')
        self.assertFalse(result['original_game_engine_executed'])

    def test_same_hash_without_parent_binding_is_rejected(self):
        for change in ['remove', 'namespace', 'target', 'index', 'alias']:
            graph = copy.deepcopy(self.graph)
            entry = next(r for r in graph['namespace_tables']['parent'] if r['hash'] == 'E729F6E8')
            if change == 'remove': graph['namespace_tables']['parent'].remove(entry)
            elif change == 'namespace': entry['namespace'] = '811C9DC5'
            elif change == 'target': entry['target_hash'] = '00000000'
            elif change == 'index': entry['channel_index'] += 1
            else: graph['channels']['E729F6E8']['inputs'] = ['59E4FF8D']
            with self.subTest(change=change), self.assertRaises(ValueError): relation_binding(graph)

    def test_audio_owner_global_is_not_an_invented_owned_channel(self):
        self.assertNotIn('39FD3B24', self.graph['channels'])
        row = global_channel('39FD3B24', 1000)
        self.assertEqual(row['source_kind'], 'audio_object_global_parameter')
        self.assertEqual(row['source_float_table'], [1., 0.])
        self.assertFalse(row['original_game_engine_executed'])
        self.assertIsNone(global_channel('FFFFFFFF', 1001))

    def test_bank150_typeblend_replaces_stale_aux_annotation(self):
        bank = next(b for b in self.tree if Path(b.get('filename')).stem == '80D53DA0')
        curves = [r for r in bank.findall('.//object[@name="RTPC"]')
                  if field(r,'RTPCID') == 0x39fd3b24 and field(r,'ParamID') == 42]
        self.assertEqual(len(curves), 2)
        for row in curves:
            curve = decode(row, 150)
            self.assertEqual(curve['property_name'], 'positioning_type_blend_percent')
            self.assertEqual(curve['accumulation'], 1)
            self.assertEqual(curve['scaling'], 0)
            self.assertEqual(curve['points'][0], dict(x=0., y=100., interpolation=9))
            self.assertEqual(curve['points'][1]['x'], 1.)
            self.assertEqual(curve['points'][1]['y'], 0.)


if __name__ == '__main__': unittest.main()
