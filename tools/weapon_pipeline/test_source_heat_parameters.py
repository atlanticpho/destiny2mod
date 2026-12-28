import copy
import json
from pathlib import Path
import unittest
from source_heat_parameters import bind,bind_active_vent,heat_definition_parameters
from source_named_fields import component_type_pair,decode_class
from source_gameplay import decode_tables,investment
from perk_pools import compile_pool


class SourceHeatTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.root=Path('E:/A1/weapons/renegades_20261018')
        if not (cls.root/'native_heat_audit.json').exists():raise unittest.SkipTest('Current roster extraction required')
        cls.audit=json.loads((cls.root/'native_heat_audit.json').read_text(encoding='utf8'))

    def source(self,identity):
        w=next(w for w in self.audit['weapons'] if w['inventory_hash']==identity)
        owner=w['owned_heat_tables'][0];raw=self.root/'gameplay'/str(identity)/'raw'
        data=(raw/(owner['component']+'.bin')).read_bytes();pair=component_type_pair(data,owner['component'])
        definition=decode_class((raw/(pair['definition']+'.bin')).read_bytes())
        group=next(g for g in decode_tables(data,pair['body_offset'],definition) if g['hash']==w['pattern']['translation_group'])
        item=json.loads((self.root/str(identity)/'api_inventory.json').read_text(encoding='utf8'))
        return group,item

    def test_all_twelve_owned_heat_weapons_have_valid_final_writers(self):
        weapons=[w for w in self.audit['weapons'] if w['heat_profile_required']]
        self.assertEqual(len(weapons),12)
        for w in weapons:
            with self.subTest(weapon=w['inventory_hash']):
                group,item=self.source(w['inventory_hash']);values,_=investment(item)
                rates=bind(group,values)
                self.assertGreater(rates['heat_per_shot']['value'],0)
                self.assertEqual(rates['cooling_per_second']['destination_index'],0)
                self.assertEqual(rates['heat_per_shot']['destination_index'],1)
                vent=bind_active_vent(group,values)
                self.assertGreater(vent['value'],0)
                self.assertEqual(vent['input_binding']['stat_hash'],4188031367)
                raw=self.root/'gameplay'/str(w['inventory_hash'])/'raw'
                self.assertEqual(heat_definition_parameters(w,raw)['target_heat'],0)

    def test_reload_battery_changes_owned_active_vent_curve(self):
        group,item=self.source(3146657388);values,_=investment(item)
        initial=bind_active_vent(group,values)
        self.assertAlmostEqual(initial['value'],2.58,places=5)
        self.assertFalse(initial['includes_enter_exit'])
        values[4188031367]=100
        self.assertLess(bind_active_vent(group,values)['value'],initial['value'])
        changed=copy.deepcopy(group)
        target=next(r for r in changed['program']['records'] if r['offset']==initial['final_writer_offset'])
        target['operation_raw']=99
        with self.assertRaisesRegex(ValueError,'final native vent-duration writer'):bind_active_vent(changed,values)

    def test_b7_raw_inputs_are_not_display_ratings_and_batteries_have_a_real_slot(self):
        group,item=self.source(3146657388);values,_=investment(item)
        rates=bind(group,values)
        self.assertEqual(rates['heat_per_shot']['source_input'],60)
        self.assertEqual(rates['cooling_per_second']['source_input'],40)
        self.assertAlmostEqual(rates['heat_per_shot']['value'],.1,places=6)
        self.assertAlmostEqual(rates['cooling_per_second']['value'],.08,places=6)
        _,_,bindings=compile_pool(item,[])
        battery=next(b for b in bindings if 'batteries' in b['categories'])
        self.assertEqual(battery['column'],'magazines')
        heat=dict(values);heat[3481294762]=100
        cooling=dict(values);cooling[4006394725]=100
        self.assertLess(bind(group,heat)['heat_per_shot']['value'],rates['heat_per_shot']['value'])
        self.assertGreater(bind(group,cooling)['cooling_per_second']['value'],rates['cooling_per_second']['value'])

    def test_heirloom_constant_rates_do_not_invent_missing_investment_inputs(self):
        group,item=self.source(1685137410);values,_=investment(item)
        self.assertNotIn(3481294762,values);self.assertNotIn(4006394725,values)
        rates=bind(group,values)
        self.assertEqual(rates['heat_per_shot']['value'],.125)
        self.assertAlmostEqual(rates['cooling_per_second']['value'],.015,places=7)
        self.assertTrue(all(r['constant'] and r['source_input'] is None for r in rates.values()))

    def test_later_unknown_writer_cannot_be_ignored(self):
        group,item=self.source(3146657388);values,_=investment(item)
        changed=copy.deepcopy(group)
        row=copy.deepcopy(next(r for r in group['program']['records'] if any(o['component']==5 for o in r['outputs'])))
        row['operation_raw']=99;row['order']=max(r['order'] for r in group['program']['records'])+1
        changed['program']['records'].append(row)
        with self.assertRaisesRegex(ValueError,'final native heat operation'):bind(changed,values)
        del values[3481294762]
        with self.assertRaisesRegex(ValueError,'Missing heat investment'):bind(group,values)


if __name__=='__main__':unittest.main()
