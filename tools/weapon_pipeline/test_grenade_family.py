import copy
import unittest
from grenade_family import classify,policy,FRAMES

def item(frame,ammo=2):
    return dict(hash=123,type=23,ammo=ammo,sockets=[dict(index=8,initial=frame,
        plugs=[dict(hash=frame,category='intrinsics',name='arbitrary translated name')])])

class GrenadeFamilyTests(unittest.TestCase):
    def test_hash_based_not_name_ammo_or_socket_position(self):
        a=item(474269988);b=copy.deepcopy(a);b.update(hash=999,name='The Mountaintop',ammo=3)
        self.assertEqual(classify(a)['family'],classify(b)['family'])
        self.assertEqual('breach',classify(b)['family'])

    def test_all_registered_frames_have_explicit_status(self):
        for frame,(family,_,ready) in FRAMES.items():
            result=classify(item(frame));self.assertEqual(family,result['family'])
            self.assertEqual(ready,result['gameplay_adapter'])
            if ready:
                self.assertIn(policy(family)['mode'],['impact','bounce'])
                self.assertEqual(.3,policy(family)['collision_radius'])
            else:
                with self.assertRaises(ValueError):policy(family)

    def test_ambiguous_and_unknown_do_not_get_micro_missile_fallback(self):
        a=item(474269988);a['sockets']+=item(3758615625)['sockets']
        self.assertFalse(classify(a)['gameplay_adapter'])
        self.assertFalse(classify(item(123))['gameplay_adapter'])
        with self.assertRaises(ValueError):classify(dict(type=10))

    def test_distinct_ballistics_and_double_fire_ammo_semantics(self):
        breach=policy('breach');micro=policy('micro_missile');drum=policy('drum');double=policy('double_fire')
        self.assertTrue(breach['remote_release']);self.assertGreater(breach['gravity'],0)
        self.assertEqual(0,micro['gravity']);self.assertFalse(micro['remote_release'])
        self.assertEqual('impact',drum['mode']);self.assertGreater(drum['gravity'],0)
        self.assertEqual(2,double['projectiles']);self.assertGreater(double['spread_degrees'],0)
        self.assertEqual(1,breach['projectiles'])

if __name__=='__main__':unittest.main()
