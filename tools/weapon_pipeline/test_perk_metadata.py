import unittest
from perk_metadata import compile_metadata_pool


class SourceMetadataTests(unittest.TestCase):
    def item(self):
        return dict(hash=42,tier=6,sockets=[dict(index=i,initial=i+1,plugs=[dict(hash=i+1,name='plug',description='source text',category=category,stats=[dict(value=10)])])
            for i,category in enumerate(('intrinsics','barrels','magazines','frames','grips'))])

    def test_inert_registration_populates_fixed_exotic_slots_and_keeps_extra_socket(self):
        pool,missing,bindings=compile_metadata_pool(self.item(),[])
        self.assertFalse(missing);self.assertEqual(5,len(pool['source_perks']))
        self.assertEqual('destiny2mod:source_1',pool['fixed_archetype'])
        self.assertEqual(['destiny2mod:source_4'],pool['fixed_traits'])
        self.assertEqual('destiny2mod:source_2',pool['initial_plugs']['barrel'])
        self.assertEqual(5,len(pool['source_sockets']))
        self.assertEqual(['destiny2mod:source_5'],pool['source_extra_perks'])
        self.assertTrue(all(p['type']=='SOURCE_METADATA' and not p['params'] for p in pool['source_perks']))

    def test_existing_effect_identity_is_reused_without_replacement(self):
        original=dict(id='existing',inventory_hash=4,type='DAMAGE',params={'damage':.1})
        pool,missing,_=compile_metadata_pool(self.item(),[original])
        self.assertEqual(['destiny2mod:existing'],pool['fixed_traits'])
        self.assertNotIn(4,[p['inventory_hash'] for p in pool['source_perks']])
        self.assertEqual('DAMAGE',original['type'])

    def test_hash_is_shared_between_weapons(self):
        item=self.item();first,_,_=compile_metadata_pool(item,[]);item['hash']=99
        second,_,_=compile_metadata_pool(item,[])
        self.assertEqual(first['source_perks'],second['source_perks'])


if __name__=='__main__':unittest.main()
