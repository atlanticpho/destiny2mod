import copy
import unittest
from source_charge_grenade import compile_profile,apply,INTRINSIC,SHATTER_TRAIT,MC_ADAPTER
from grenade_family import classify,policy


class ChargeGrenadeTests(unittest.TestCase):
    def item(self):
        return dict(hash=370712896,type=23,element=6,sockets=[
            dict(initial=INTRINSIC,plugs=[dict(hash=INTRINSIC,category='intrinsics')]),
            dict(initial=SHATTER_TRAIT,plugs=[dict(hash=SHATTER_TRAIT,category='traits')])])

    def test_admission_requires_selected_intrinsic_and_selected_trait(self):
        item=self.item()
        self.assertTrue(classify(item)['gameplay_adapter'])
        p=policy(classify(item)['family'])
        self.assertEqual((p['mode'],p['projectiles'],p['remote_release']),('impact',1,False))
        data={};apply(item,data)
        self.assertEqual(data['charge_trigger']['duration_ms'],1000)
        self.assertTrue(data['charge_trigger']['fire_on_release'])
        self.assertFalse(data['source_charge_grenade']['native_numeric_parameters_verified'])
        self.assertEqual(data['source_charge_grenade']['parameter_source'],'minecraft_adapter')
        # Another weapon merely having the exotic in its candidate pool cannot inherit it.
        item['sockets'][0]['initial']=123
        self.assertIsNone(compile_profile(item))

    def test_no_fabricated_or_borrowed_trait(self):
        item=self.item();item['sockets'][1]['initial']=0
        with self.assertRaisesRegex(ValueError,'selected shatter'):compile_profile(item)
        item=self.item();item['element']=3
        with self.assertRaisesRegex(ValueError,'owned Stasis'):compile_profile(item)

    def test_parameters_are_independent_per_export_and_clearly_marked(self):
        a=compile_profile(self.item());b=compile_profile(self.item());a['crystal_count']=99
        self.assertEqual(b['crystal_count'],MC_ADAPTER['crystal_count'])
        self.assertTrue(any('charge-time' in gap for gap in b['remaining']))


if __name__=='__main__':unittest.main()
