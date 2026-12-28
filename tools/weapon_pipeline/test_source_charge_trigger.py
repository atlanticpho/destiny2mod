import unittest
from source_charge_trigger import inspect, CHARGE_TIME, count_from_charge_relation


class ChargeTriggerTests(unittest.TestCase):
    def relation(self,times,counts):
        return dict(barrel_assignments=dict(source_component='owner',source_sha256='digest',group='group',
            assignments=dict(count=dict(value=None,table_index=2,column_index=3,input_stat_index=10,samples=counts))),
            selected_channels=[dict(component='owner',group='group',table_index=2,column_index=0,input_stat_index=10,
                members=[dict(name='standard_charge_time_channel')],samples=times)])

    def test_relation_requires_count_constant_over_rounding_interval(self):
        g=self.relation([1,.8,.5],[7,7,7])
        self.assertEqual(7,count_from_charge_relation(g,800)['count'])
        self.assertFalse(count_from_charge_relation(self.relation([1,.8,.5],[5,7,9]),800)['resolved'])
        self.assertFalse(count_from_charge_relation(g,1200)['resolved'])

    def test_relation_considers_plateaus_and_all_nonmonotonic_preimages(self):
        self.assertFalse(count_from_charge_relation(self.relation([1,.8,.8,.5],[7,7,9,9]),800)['resolved'])
        self.assertFalse(count_from_charge_relation(self.relation([1,.5,1],[5,5,9]),800)['resolved'])
        self.assertEqual(5,count_from_charge_relation(self.relation([1,.5,1],[5,5,5]),800)['count'])

    def test_relation_cannot_borrow_another_table_or_owner(self):
        g=self.relation([1,.5],[7,7]);g['selected_channels'][0]['component']='other'
        with self.assertRaisesRegex(ValueError,'owned input'):count_from_charge_relation(g,800)

    def test_real_fusion_relation_without_assigning_native_index(self):
        import os
        if not os.environ.get('D2_GAMEPLAY_WORKBENCH'):self.skipTest('Requires original resources')
        from pathlib import Path
        from source_motion import read
        from source_gameplay import inspect as gameplay
        root=Path(os.environ['D2_GAMEPLAY_WORKBENCH'])/'1393021133/runs/cbaa1fa68104'
        item=read(root/'api_inventory.json');r=inspect(item,gameplay(root,item))
        self.assertEqual(7,r['native_bolts_per_volley'])
        self.assertFalse(r['native_input_mapping_verified'])
        self.assertAlmostEqual(1000/30,r['candidate_volley_profile']['interval_ms'])
        self.assertEqual(1.25,r['native_cycle_rate_per_second'])

    def item(self, value=800):
        return dict(hash=1393021133, type=11, stats=[dict(hash=CHARGE_TIME,value=value)],
                    investment_stats=[dict(statTypeHash=CHARGE_TIME,value=40)])

    def test_displayed_duration_is_not_investment_points_or_rate(self):
        r=inspect(self.item(),{})
        self.assertEqual(r['duration_ms'],800)
        self.assertTrue(r['timing_ready'])
        self.assertFalse(r['ready_to_install'])
        self.assertFalse(r['native_input_mapping_verified'])
        self.assertEqual(r['provenance']['units'],'milliseconds')
        self.assertNotIn('rpm',r['candidate_profile'])

    def test_each_weapon_uses_its_own_displayed_value(self):
        for duration in (500,800,1000):
            item=self.item(duration); item['hash']+=duration
            r=inspect(item,{})
            self.assertEqual((r['inventory_hash'],r['duration_ms']),(item['hash'],duration))

    def test_missing_api_value_never_falls_back_to_investment_or_class_default(self):
        item=self.item(); item['stats']=[]
        self.assertFalse(inspect(item,{})['timing_ready'])
        for invalid in (0,-1,60001,float('nan'),float('inf'),True,'800'):
            self.assertFalse(inspect(self.item(invalid),{})['timing_ready'])
        item=self.item(); item['stats']*=2
        self.assertFalse(inspect(item,{})['timing_ready'])

    def test_non_charge_weapon_not_enabled_by_stat_alone(self):
        item=self.item(); item['type']=6
        self.assertIsNone(inspect(item,{}))

    def test_keeps_unresolved_native_channel_without_fitting_input(self):
        native=dict(members=[dict(name='standard_charge_time_channel')],value=None,
                    status='unresolved_input_stat',input_stat_index=10)
        r=inspect(self.item(),dict(channel_evaluation=[native]))
        self.assertEqual(r['native_channels'],[native])
        self.assertEqual(native['status'],'unresolved_input_stat')

    def test_volley_requires_resolved_count_and_preserves_fractional_interval(self):
        def gameplay(count):
            return dict(barrel_assignments=dict(assignments=dict(rate=dict(value=30),count=dict(value=count))))
        r=inspect(self.item(),gameplay(None))
        self.assertNotIn('candidate_volley_profile',r)
        self.assertTrue(r['timed_volley_adapter_available'])
        r=inspect(self.item(),gameplay(7))
        self.assertEqual(7,r['candidate_volley_profile']['projectile_count'])
        self.assertAlmostEqual(1000/30,r['candidate_volley_profile']['interval_ms'])
        self.assertFalse(r['ready_to_install'])
        self.assertIn('owned charge action/audio dispatch',r['remaining'])
        self.assertNotIn('candidate_volley_profile',inspect(self.item(),gameplay(1)))
        for invalid in (0,6.5,129):
            with self.assertRaises(ValueError):inspect(self.item(),gameplay(invalid))


if __name__=='__main__':unittest.main()
