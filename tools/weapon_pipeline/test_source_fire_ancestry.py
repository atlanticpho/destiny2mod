import unittest
from source_fire_effects import view_ancestry
from decode_action_selectors import fnv

class FireAncestryTests(unittest.TestCase):
    def test_nested_core_under_first_view(self):
        groups={0:dict(index=0,parent=-1,name_hash=fnv('root'),start=0),
                1:dict(index=1,parent=0,name_hash=fnv('1st'),start=0),
                2:dict(index=2,parent=1,name_hash=fnv('core'),start=0)}
        view,path=view_ancestry(dict(index=3,parent=2),groups)
        self.assertEqual(view,'first');self.assertEqual([n['index'] for n in path],[2,1,0])
        groups[0]['parent']=2
        with self.assertRaises(ValueError):view_ancestry(dict(index=3,parent=2),groups)
