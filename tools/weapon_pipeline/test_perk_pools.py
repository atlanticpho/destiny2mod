import unittest
from perk_pools import compile_pool


class PerkPoolTests(unittest.TestCase):
    def socket(self,index,category,hash):return dict(index=index,initial=hash,plugs=[dict(hash=hash,name='source',category=category)])
    def test_nonconsecutive_reordered_sockets_use_source_categories(self):
        item=dict(hash=99,sockets=[self.socket(8,'frames',8),self.socket(1,'shader',1),
            self.socket(3,'magazines_gl',3),self.socket(11,'origins',11),self.socket(7,'frames',7),
            self.socket(2,'tubes',2),self.socket(0,'intrinsics',0)])
        definitions=[dict(inventory_hash=h,id='p'+str(h)) for h in (2,3,7,8,11)]
        pool,missing,bindings=compile_pool(item,definitions)
        self.assertEqual(['destiny2mod:p2'],pool['barrels']);self.assertEqual(['destiny2mod:p3'],pool['magazines'])
        self.assertEqual(['destiny2mod:p7'],pool['trait1']);self.assertEqual(['destiny2mod:p8'],pool['trait2'])
        self.assertEqual(['destiny2mod:p11'],pool['origin']);self.assertEqual([0],[p['hash'] for p in missing])
        self.assertEqual('destiny2mod:p2',pool['initial_plugs']['barrel']);self.assertEqual(7,len(bindings))

    def test_same_name_does_not_enable_unknown_gameplay(self):
        pool,missing,_=compile_pool(dict(hash=1,sockets=[self.socket(0,'frames',3)]),[dict(id='source',name='source')])
        self.assertFalse(pool['trait1']);self.assertEqual(3,missing[0]['hash'])

    def test_independent_columns_are_never_silently_collapsed(self):
        with self.assertRaisesRegex(ValueError,'Multiple sockets'):
            compile_pool(dict(hash=1,sockets=[self.socket(1,'tubes',2),self.socket(5,'tubes',3)]),[])

    def test_sword_blade_and_guard_use_separate_source_sockets(self):
        item=dict(hash=1,sockets=[self.socket(2,'guards',12),self.socket(1,'blades',11)])
        pool,missing,bindings=compile_pool(item,[dict(inventory_hash=11,id='blade'),dict(inventory_hash=12,id='guard')])
        self.assertEqual(['destiny2mod:blade'],pool['barrels'])
        self.assertEqual(['destiny2mod:guard'],pool['magazines'])
        self.assertEqual({'barrel':'destiny2mod:blade','magazine':'destiny2mod:guard'},pool['initial_plugs'])
        self.assertFalse(missing)

    def test_crafting_placeholder_stays_in_source_record_without_fake_perk(self):
        socket=self.socket(8,'frames',11)
        socket['plugs'].append(dict(hash=2542427991,name='Empty Socket',category='crafting.recipes.empty_socket'))
        pool,missing,bindings=compile_pool(dict(hash=1,sockets=[socket]),[dict(inventory_hash=11,id='trait')])
        self.assertEqual(['destiny2mod:trait'],pool['trait1'])
        self.assertFalse(missing)
        self.assertEqual([11,2542427991],bindings[0]['source_plugs'])
