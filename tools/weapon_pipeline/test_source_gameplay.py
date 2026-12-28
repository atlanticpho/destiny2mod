import os
from pathlib import Path
import unittest
from source_gameplay import investment, interpolate, inspect, apply, burst_binding
from source_motion import read


class GameplayTests(unittest.TestCase):
    def test_supported_repeat_and_rocket_bindings_keep_owned_handling_and_reload_tables(self):
        from unittest.mock import patch
        for ready in (True,False):
            data=dict(source_stats={},reload=dict(type='magazine',feed=dict(empty=4,tactical=3)),inaccuracy={})
            report=dict(inventory_hash=0,investment_values={},owners=[],blockers=[],
                single_shot_table_ready=False,supported_fire_table_ready=ready,
                damage_binding=dict(status='unresolved'),values=dict(
                    reload_empty_duration_column=dict(value=2.6),reload_duration_column=dict(value=2.1),
                    ads_duration_column=dict(value=.4),ready_duration_column=dict(value=.3),
                    initial_error_column=dict(value=.01)))
            with patch('source_gameplay.inspect',return_value=report),patch('source_gameplay.write'), \
                    patch('source_reload_timing.compile_timing',return_value=None):
                apply(Path('unused'),dict(hash=0,stats=[]),data)
            self.assertEqual(ready,'aim_time' in data)
            self.assertEqual(ready,'draw_time' in data)
            self.assertIn('reload_binding',report)
            self.assertEqual(ready,'stand' in data['inaccuracy'])

    def test_named_inline_constants_are_shared_without_a_stack_header(self):
        import struct
        from tempfile import TemporaryDirectory
        from unittest.mock import patch
        from source_gameplay import decode_constants
        data=bytearray(24);struct.pack_into('<2f',data,8,1.25,9.5)
        definition=dict(fields=dict(constants=dict(flags=0x1c,schema='type',offset=8)))
        declaration=dict(instance_size=8,fields={name:dict(schema='8080000F',flags=0xb,offset=off)
                                               for name,off in [('precision_damage_scalar',0),('range',4)]})
        with TemporaryDirectory() as temp:
            raw=Path(temp);(raw/'type.bin').write_bytes(b'original declaration')
            with patch('source_gameplay.decode_class',return_value=declaration):
                result=decode_constants(data,0,definition,raw,3)
                self.assertEqual(result['storage'],'shared_inline_structure')
                self.assertEqual(len(result['groups']),3)
                self.assertEqual(result['groups'][2]['precision_damage_scalar']['value'],1.25)
                struct.pack_into('<f',data,8,float('nan'))
                with self.assertRaisesRegex(ValueError,'Nonfinite'):decode_constants(data,0,definition,raw,3)

    def test_apply_installs_rarity_policy_without_native_target_response(self):
        from unittest.mock import patch
        data=dict(source_stats={},bullet=dict(damage=6,extra_damage=dict(head_shot_multiplier=1.6)),inaccuracy={})
        report=dict(inventory_hash=0,investment_values={},owners=[],blockers=[],selected_group='native_group',single_shot_table_ready=True,
            damage_binding=dict(status='unresolved',runtime_installed=False),
            values=dict(damage_per_bullet_column=dict(value=44.5),precision_damage_scalar_column=dict(value=1.8)))
        with patch('source_gameplay.inspect',return_value=report),patch('source_gameplay.write'), patch('source_reload_timing.compile_timing', return_value=None), patch('source_perk_stats.compile_stats',return_value=None):
            apply(Path('unused'),dict(hash=0,stats=[],tier=3),data)
        self.assertEqual(8.9,data['bullet']['damage'])
        self.assertEqual('user_rarity_policy_on_native_base',data['source_gameplay']['damage_provenance'])
        self.assertIn('bullet.damage',report['installed_fields'])
        self.assertNotIn('PvE/PvP target damage and scaling',report['remaining'])

    def test_initial_plugs_once_and_conditional_stats_excluded(self):
        stat=lambda v,conditional=False:dict(statTypeHash=1240592695,value=v,isConditionallyActive=conditional)
        item=dict(investment_stats=[stat(31)],sockets=[dict(index=2,initial=7,
            plugs=[dict(hash=7,stats=[stat(10),stat(50,True)]),dict(hash=8,stats=[stat(99)])])])
        values,contributions=investment(item)
        self.assertEqual(41,values[1240592695]);self.assertEqual(1,len(contributions))

    def test_translation_domain_clamps_and_interpolates(self):
        rows=[[1,10],[3,20],[7,80]]
        self.assertEqual([2,15],interpolate(rows,0,100,25))
        self.assertEqual(rows[0],interpolate(rows,0,100,-5))
        self.assertEqual(rows[-1],interpolate(rows,0,100,105))

    def test_burst_requires_both_count_and_internal_rate_and_possible_cycle(self):
        values=dict(shots_per_fire_column=dict(value=3))
        self.assertIsNone(burst_binding(values,{},491))
        constants=dict(burst_rate_of_fire=dict(value=10))
        self.assertIsNone(burst_binding(values,constants,900))
        self.assertIsNone(burst_binding(dict(shots_per_fire_column=dict(value=2.5)),constants,400))
        burst=burst_binding(values,constants,491)
        self.assertEqual((3,600,False),(burst['count'],burst['bpm'],burst['continuous_shoot']))
        self.assertAlmostEqual(491,180/(.2+burst['min_interval']),3)

    def test_unresolved_damage_never_overwrites_existing_damage_or_critical(self):
        from unittest.mock import patch
        data=dict(source_stats={},bullet=dict(damage=23.75,extra_damage=dict(head_shot_multiplier=2.3)),inaccuracy={})
        report=dict(inventory_hash=0,investment_values={},owners=[],blockers=[],single_shot_table_ready=True,
            damage_binding=dict(status='unresolved',runtime_installed=False),
            values=dict(damage_per_bullet_column=dict(value=44.5),precision_damage_scalar_column=dict(value=1.8)))
        with patch('source_gameplay.inspect',return_value=report),patch('source_gameplay.write'), patch('source_reload_timing.compile_timing', return_value=None):
            apply(Path('unused'),dict(hash=0,stats=[]),data)
        self.assertEqual(23.75,data['bullet']['damage'])
        self.assertEqual(2.3,data['bullet']['extra_damage']['head_shot_multiplier'])
        self.assertFalse(any('damage' in key for key in report['installed_fields']))

    @unittest.skipUnless(os.environ.get('D2_GAMEPLAY_WORKBENCH'),'Source integration requires workbench')
    def test_real_source_guns_differ_and_overrides_are_not_silently_installed(self):
        reports={}
        for h in [2907129557,3185293912,1310413525,3185293915,3361694400,3361694403,3504336176]:
            root=Path(read(Path(os.environ['D2_GAMEPLAY_WORKBENCH'])/str(h)/'latest.json')['root'])
            reports[h]=inspect(root,read(root/'api_inventory.json'))
        sun=reports[2907129557];hc=reports[3185293912]
        self.assertTrue(sun['single_shot_table_ready']);self.assertTrue(hc['single_shot_table_ready'])
        self.assertEqual(42,sun['values']['damage_per_bullet_column']['value'])
        self.assertEqual(44.5,hc['values']['damage_per_bullet_column']['value'])
        self.assertAlmostEqual(1.85,sun['values']['precision_damage_scalar_column']['value'],5)
        self.assertEqual(3,reports[1310413525]['values']['shots_per_fire_column']['value'])
        self.assertFalse(reports[1310413525]['single_shot_table_ready'])
        self.assertEqual(600,reports[1310413525]['burst_binding']['data']['bpm'])
        self.assertEqual(10,reports[1310413525]['selected_constants']['burst_rate_of_fire']['value'])
        self.assertNotIn('burst_binding',reports[3185293915])
        self.assertTrue(reports[3185293915]['single_shot_table_ready'])
        self.assertEqual('BEE93385',reports[3185293915]['selected_group'])
        self.assertEqual(1,reports[3185293915]['values']['shots_per_fire_column']['value'])
        self.assertAlmostEqual(120,reports[3185293915]['values']['rate_of_fire_column']['value']*60)
        for h,rpm in [(3361694400,150),(3361694403,180),(3504336176,200)]:
            self.assertTrue(reports[h]['single_shot_table_ready'])
            self.assertEqual('8DF21A25',reports[h]['selected_group'])
            self.assertAlmostEqual(rpm,reports[h]['values']['rate_of_fire_column']['value']*60,delta=.03)

    def test_reload_base_requires_verified_tables_and_valid_both_durations(self):
        from unittest.mock import patch
        for ready,empty,tactical,installed in [(True,2.6,2.1,True),(False,2.6,2.1,True),
                (True,float('nan'),2.1,False),(True,2.6,None,False),(True,-1,2.1,False)]:
            with self.subTest(ready=ready,empty=empty,tactical=tactical):
                data=dict(source_stats={},reload=dict(type='magazine',feed=dict(empty=4,tactical=3)),inaccuracy={})
                report=dict(inventory_hash=0,investment_values={},owners=[],blockers=[],single_shot_table_ready=ready,
                    damage_binding=dict(status='unresolved'),values=dict(
                        reload_empty_duration_column=dict(value=empty),reload_duration_column=dict(value=tactical)))
                with patch('source_gameplay.inspect',return_value=report),patch('source_gameplay.write'), patch('source_reload_timing.compile_timing', return_value=None):
                    apply(Path('unused'),dict(hash=0,stats=[]),data)
                self.assertEqual(dict(empty=2.6,tactical=2.1) if installed else dict(empty=4,tactical=3),data['reload']['feed'])
                self.assertEqual(installed,'reload_binding' in report)

    @unittest.skipUnless(os.environ.get('D2_GAMEPLAY_WORKBENCH'),'Source integration requires workbench')
    def test_no_content_group_fallback_when_authored_pattern_is_missing(self):
        from unittest.mock import patch
        root=Path(read(Path(os.environ['D2_GAMEPLAY_WORKBENCH'])/'2907129557/latest.json')['root'])
        with patch('source_gameplay_patterns.inspect',return_value=dict(status='missing')):
            report=inspect(root,read(root/'api_inventory.json'))
        self.assertTrue(report['blockers'])
        self.assertNotIn('selected_group',report)
        self.assertEqual({},report['values'])


if __name__=='__main__':unittest.main()
