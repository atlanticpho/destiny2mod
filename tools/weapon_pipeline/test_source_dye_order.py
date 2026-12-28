import copy,unittest
from source_dye_order import ordered
class DyeOrderTests(unittest.TestCase):
    def rows(self):
        return [dict(channel=n,hash=str(i),source_binding=dict(channel=n,dye_tag=str(i),channel_index=i))
                for i,n in enumerate(('SparrowUpper','SparrowLower','SparrowEngine'),10)]
    def test_native_slot_order_is_not_alphabetical(self):
        rows=self.rows();self.assertEqual([r['channel'] for r in ordered(rows)],['SparrowUpper','SparrowLower','SparrowEngine'])
    def test_reordered_and_unbound_collections_rejected(self):
        rows=self.rows()
        with self.assertRaises(ValueError):ordered(list(reversed(rows)))
        rows[0]['source_binding']['dye_tag']='different'
        with self.assertRaises(ValueError):ordered(rows)
    def test_existing_weapon_order_preserved(self):
        self.assertEqual([r['channel'] for r in ordered([{'channel':x} for x in ('Weapon3','Weapon1','Weapon2')])],['Weapon1','Weapon2','Weapon3'])
if __name__=='__main__':unittest.main()
