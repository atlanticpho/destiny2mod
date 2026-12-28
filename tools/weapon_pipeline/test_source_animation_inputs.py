import copy
import unittest
from source_animation_inputs import INPUTS,compile_input_routes


class AnimationInputTests(unittest.TestCase):
    def fixture(self):
        program=dict(owner=dict(properties=[]),parameters={})
        graph=dict(component='80ABCDEF',sha256='fixture',channels={},namespace_tables={'parent':[],'external':[]})
        for i,(key,spec) in enumerate(INPUTS.items()):
            program['owner']['properties'].append(dict(offset=100+i*40))
            program['parameters'][f'1:{i}']=dict(status='property_input',property_hash=key,property_index=i)
            graph['channels'][key]=dict(status='engine_leaf',inputs=[],bytecode='',index=i,offset=i*100)
            scope='parent' if 'parent_hash' in spec else 'external'
            graph['namespace_tables'][scope].append(dict(target_hash=key,namespace=spec[scope+'_namespace'],hash=spec[scope+'_hash']))
        return program,[graph],dict(properties=[dict(hash='59E4FF8D',selector=9)])

    def test_owned_routes_keep_mc_boundaries_and_random_unresolved(self):
        args=self.fixture();rows=compile_input_routes(*args)
        self.assertEqual(len(rows),4)
        self.assertIsNone(rows[-1]['mc_adapter'])
        self.assertIn('unresolved',rows[-1])
        self.assertFalse(rows[0]['native_engine_value_formula_verified'])
        self.assertEqual(rows[2]['barrel_interface']['selector'],9)

    def test_same_hash_in_wrong_parent_namespace_rejected(self):
        p,g,i=self.fixture();g[0]['namespace_tables']['parent'][2]['namespace']='811C9DC5'
        with self.assertRaises(ValueError):compile_input_routes(p,g,i)

    def test_adjacent_accessor_selector_rejected(self):
        p,g,i=self.fixture();i['properties'][0]['selector']=10
        with self.assertRaises(ValueError):compile_input_routes(p,g,i)

    def test_ambiguous_owner_rejected(self):
        p,g,i=self.fixture();g.append(copy.deepcopy(g[0]))
        with self.assertRaises(ValueError):compile_input_routes(p,g,i)


if __name__=='__main__':unittest.main()
