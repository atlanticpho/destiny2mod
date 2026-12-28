import copy
import unittest
from source_reload_timing import compile_timing, STAT


class SourceReloadTimingTests(unittest.TestCase):
    def setUp(self):
        self.item = dict(hash=42, investment_stats=[dict(statTypeHash=STAT, value=50)], sockets=[
            dict(index=0, initial=100, plugs=[dict(hash=100, name='original', category='magazines',
                 stats=[dict(statTypeHash=STAT, value=-20)]), dict(hash=101, name='other', category='magazines',
                 stats=[dict(statTypeHash=STAT, value=10)])])])
        table = dict(name='reload_table', index=0, columns=['reload_empty_duration_column', 'reload_duration_column'],
                     minimum=0, maximum=100, interpolation='linear', input_stat_index=9,
                     rows=[[4,3],[2,1]], offset=128)
        self.report = dict(inventory_hash=42, installed_fields=['reload.feed/cooldown'], selected_group='ABCD',
                           investment_values={str(STAT):30}, owners=[dict(tag='80000001', sha256='hash', table_schema='80802BDF',
                           groups=[dict(hash='ABCD', tables=[table], program=dict(records=[]))])])

    def test_original_input_and_candidate_contributions(self):
        result = compile_timing(self.item, self.report)
        self.assertEqual(50, result['base'])
        self.assertEqual({'100':-20,'101':10}, result['slots'][0]['values'])
        self.assertEqual('magazines', result['slots'][0]['column'])
        self.assertEqual([4,2], result['empty'])

    def test_conditional_stats_are_not_permanent_bonuses(self):
        self.item['sockets'][0]['plugs'][1]['stats'].append(dict(statTypeHash=STAT,value=500,isConditionallyActive=True))
        self.assertEqual(10, compile_timing(self.item,self.report)['slots'][0]['values']['101'])

    def test_missing_decode_does_not_generate_a_template(self):
        self.report['installed_fields']=[]
        self.assertIsNone(compile_timing(self.item,self.report))

    def test_ambiguous_table_and_input_mismatch_are_rejected(self):
        bad=copy.deepcopy(self.report);bad['owners'].append(copy.deepcopy(bad['owners'][0]))
        with self.assertRaises(ValueError):compile_timing(self.item,bad)
        self.report['investment_values'][str(STAT)]=31
        with self.assertRaises(ValueError):compile_timing(self.item,self.report)

    def test_incompatible_interpolation_is_rejected(self):
        self.report['owners'][0]['groups'][0]['tables'][0]['interpolation']='unknown'
        with self.assertRaises(ValueError):compile_timing(self.item,self.report)

    def test_normal_export_installs_dynamic_curve(self):
        from pathlib import Path
        from unittest.mock import patch
        from source_gameplay import apply
        self.item.update(stats=[],tier=3)
        self.report.update(single_shot_table_ready=True, blockers=[], damage_binding=dict(status='unresolved'),
                           values=dict(reload_empty_duration_column=dict(value=3.4),reload_duration_column=dict(value=2.4)))
        data=dict(source_stats={},reload=dict(type='magazine',feed=dict(empty=4,tactical=3)),inaccuracy={},
                  bullet=dict(damage=4))
        with patch('source_gameplay.inspect',return_value=self.report),patch('source_gameplay.write'),patch(
                'source_reload_completion.compile_completion',return_value=dict(schema=1,inventory_hash=42)):
            apply(Path('unused'),self.item,data)
        self.assertEqual(50,data['source_reload_timing']['base'])
        self.assertEqual(42,data['source_reload_timing']['completion']['inventory_hash'])
        self.assertIn('source_reload_timing',data['source_gameplay']['installed_fields'])

    def test_barrel_blocker_preserves_reload_without_enabling_fire_or_damage(self):
        from pathlib import Path
        from unittest.mock import patch
        from source_gameplay import apply
        self.item.update(stats=[],tier=3)
        self.report.update(single_shot_table_ready=False,supported_fire_table_ready=False,
                           blockers=['unresolved intrinsic repeat'],damage_binding=dict(status='unresolved'),
                           values=dict(reload_empty_duration_column=dict(value=3.4),
                                       reload_duration_column=dict(value=2.4)))
        data=dict(source_stats={},reload=dict(type='magazine',feed=dict(empty=4,tactical=3)),
                  inaccuracy={},bullet=dict(damage=17),rpm=123,fire_mode=['auto'])
        with patch('source_gameplay.inspect',return_value=self.report),patch('source_gameplay.write'),patch(
                'source_reload_completion.compile_completion',return_value=dict(schema=1,inventory_hash=42)):
            apply(Path('unused'),self.item,data)
        self.assertEqual(dict(empty=3.4,tactical=2.4),data['reload']['feed'])
        self.assertEqual(self.report['blockers'],data['source_gameplay']['blockers'])
        self.assertEqual((123,['auto'],17),(data['rpm'],data['fire_mode'],data['bullet']['damage']))
        self.assertIn('source_reload_timing',data['source_gameplay']['installed_fields'])
        self.assertNotIn('rpm',data['source_gameplay']['installed_fields'])
        self.assertNotIn('bullet.damage',data['source_gameplay']['installed_fields'])

    def test_named_per_round_source_is_also_excluded_from_whole_reload(self):
        from pathlib import Path
        from unittest.mock import patch
        from source_gameplay import apply
        self.item.update(stats=[],tier=3)
        self.report.update(single_shot_table_ready=True,blockers=[],damage_binding=dict(status='unresolved'),
            selected_constants=dict(rounds_reload_at_a_time=dict(value=1.,offset=1940)),
            values=dict(reload_empty_duration_column=dict(value=3.4),reload_duration_column=dict(value=2.4)))
        self.assertIsNone(compile_timing(self.item,self.report))
        data=dict(source_stats={},reload=dict(type='magazine',feed=dict(empty=4,tactical=3)),
                  inaccuracy={},bullet=dict(damage=17),source_reload_timing=dict(stale=True))
        with patch('source_gameplay.inspect',return_value=self.report),patch('source_gameplay.write'):
            apply(Path('unused'),self.item,data)
        self.assertEqual(dict(empty=4,tactical=3),data['reload']['feed'])
        self.assertNotIn('source_reload_timing',data)
        self.assertNotIn('reload.feed/cooldown',self.report['installed_fields'])


if __name__=='__main__':unittest.main()
