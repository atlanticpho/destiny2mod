import copy
import os
from pathlib import Path
import unittest

from source_translation_program import copied_barrel_columns


class BarrelAssignmentsTests(unittest.TestCase):
    def fixture(self):
        records = []
        for index in (0, 1, 2, 3, 22, 23, 24, 25):
            ref = dict(table_index=0, column_index=0 if index < 4 else 1)
            records.append(dict(kind='scalar', operation_raw=4, offset=100 + index,
                outputs=[dict(component=2, index=index, selector=-1, flags=0, name_hash='811C9DC5')],
                inputs=[dict(column_reference=ref, literal_is_sentinel=True),
                        dict(handle=0, literal_bits='00000000'), dict(handle=0, literal_bits='00000000')]))
        program = dict(component='TEST', source_sha256='test', group='G', records=records)
        tables = [dict(index=0, offset=16, input_stat_index=10, rows=[[30, 5], [30, 7], [30, 9]])]
        return program, tables

    def test_constant_rate_does_not_resolve_variable_count(self):
        p, t = self.fixture(); result = copied_barrel_columns(p, t, [])
        rate, count = result['assignments']['rate'], result['assignments']['count']
        self.assertEqual((30, 'constant'), (rate['value'], rate['status']))
        self.assertIsNone(count['value'])
        self.assertEqual([5, 7, 9], count['samples'])
        self.assertFalse(result['runtime_installed'])

    def test_duplicate_writer_or_different_lane_is_not_accepted(self):
        for mode in ('duplicate', 'different_column', 'flags', 'unused_operand', 'opcode', 'selector'):
            p, t = self.fixture(); row = p['records'][0]
            if mode == 'duplicate': p['records'].append(copy.deepcopy(row))
            elif mode == 'different_column': row['inputs'][0]['column_reference']['column_index'] = 1
            elif mode == 'flags': row['outputs'][0]['flags'] = 1
            elif mode == 'selector': row['outputs'][0]['selector'] = 0
            elif mode == 'unused_operand': row['inputs'][1]['literal_bits'] = '3F800000'
            else: row['operation_raw'] = 8
            with self.subTest(mode=mode):
                r = copied_barrel_columns(p, t, [])
                self.assertEqual('unsupported_assignment', r['assignments']['rate']['status'])

    def test_named_channel_at_different_column_cannot_replace_rate(self):
        p, t = self.fixture()
        r = copied_barrel_columns(p, t, [dict(table_index=0, column_index=1, value=7)])
        self.assertEqual(30, r['assignments']['rate']['value'])
        self.assertEqual(7, r['assignments']['count']['value'])

    def test_bad_rows_and_conflicting_values_fail_closed(self):
        p, t = self.fixture()
        for bad in (float('nan'), float('inf')):
            broken = copy.deepcopy(t); broken[0]['rows'][0][0] = bad
            with self.assertRaises(ValueError): copied_barrel_columns(p, broken, [])
        with self.assertRaisesRegex(ValueError, 'disagrees'):
            copied_barrel_columns(p, t, [dict(table_index=0, column_index=0, value=1.25)])
        with self.assertRaisesRegex(ValueError, 'Invalid barrel'):
            copied_barrel_columns(p, t, [dict(table_index=0, column_index=1, value=6.5)])

    @unittest.skipUnless(os.environ.get('D2_GAMEPLAY_WORKBENCH'), 'Requires original resources')
    def test_real_fusion_and_single_fire_use_distinct_source_columns(self):
        from source_gameplay import inspect
        from source_motion import read
        base = Path(os.environ['D2_GAMEPLAY_WORKBENCH'])
        for weapon, run, expected in [('1393021133', 'cbaa1fa68104', 30),
                                      ('4138415948', '7da8c736c3e7', 1.1)]:
            root = base / weapon / 'runs' / run
            report = inspect(root, read(root / 'api_inventory.json'))
            assignments = report['barrel_assignments']['assignments']
            self.assertAlmostEqual(expected, assignments['rate']['value'])
            if weapon == '1393021133':
                charge = report['charge_trigger']
                self.assertIsNone(charge['native_bolts_per_volley'])
                self.assertAlmostEqual(1000 / 30, charge['native_barrel_interval_ms'])
                self.assertFalse(charge['ready_to_install'])
                self.assertIn('owned volley count', charge['remaining'])
                self.assertNotIn('owned intra-volley cadence', charge['remaining'])


if __name__ == '__main__': unittest.main()
