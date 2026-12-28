import unittest
from source_projectile_effects import selected_nodes, ELEMENTS
from decode_action_selectors import fnv

class SourceProjectileEffectsTests(unittest.TestCase):
    def chain(self, element='thermal', schema='808091E3', gate=None, view='3rd'):
        g=[dict(group='group',index=0,parent=-1,schema='808091E3',name_hash=fnv('base'),start=0),
           dict(group='group',index=1,parent=0,schema=schema,name_hash=fnv(element),start=0),
           dict(group='group',index=2,parent=1,schema='808091E3',name_hash=fnv(view),start=0),
           dict(group='work',index=3,parent=2,schema='808067B9',name_hash=fnv('trail'),start=0,particles=['80ABCDEF'])]
        if gate:g[1]['scalar_gate']=gate
        return g
    def test_element_and_world_view_are_independent(self):
        self.assertEqual(len(selected_nodes(self.chain(),3)),1)
        self.assertEqual(selected_nodes(self.chain(),2),[])
        self.assertEqual(selected_nodes(self.chain(view='1st'),3),[])
    def test_only_proven_damage_gate_is_evaluated(self):
        gate=dict(channel='49FCE899',lower=4.9999,upper=5.9999)
        self.assertEqual(len(selected_nodes(self.chain('stasis','808091D9',gate),6)),1)
        gate['channel']='12345678'
        self.assertEqual(selected_nodes(self.chain('stasis','808091D9',gate),6),[])
    def test_boundaries_delay_and_cycle_fail_closed(self):
        gate=dict(channel='49FCE899',lower=0,upper=5)
        self.assertEqual(selected_nodes(self.chain('stasis','808091D9',gate),6),[])
        rows=self.chain();rows[1]['start']=.1
        self.assertEqual(selected_nodes(rows,3),[])
        rows=self.chain();rows[0]['parent']=2
        with self.assertRaises(ValueError):selected_nodes(rows,3)

if __name__=='__main__':unittest.main()
