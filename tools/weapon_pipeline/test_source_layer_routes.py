import struct
import unittest
import test_source_layer_selection
from source_layer_routes import resolve


class ActionLayerRoutesTests(unittest.TestCase):
    def fixture(self):
        raw,layers,selectors=test_source_layer_selection.LayerSelectionTests().fixture()
        action=selectors['evaluations'][0];action['names']=['fire']
        variant=action['variants'][0];variant['runtime_conditions']={}
        variant['choices']=[dict(bank_row=0,clip='shared',weight=1.),
                            dict(bank_row=1,clip='shared',weight=1.)]
        program=dict(tag='program',layer_links=dict(nodes=[dict(node_offset=n['offset'])
                     for layer in layers for group in layer['groups'] for n in group['nodes']]))
        return raw,layers,selectors,program

    def choices(self,*fixture):
        return resolve(*fixture)['actions'][0]['variants'][0]['choices']

    def test_same_clip_preserves_distinct_action_bank_routes(self):
        result=self.choices(*self.fixture())
        self.assertEqual([0,1],[c['bank_row'] for c in result])
        self.assertEqual([480,560],[c['clip_layers'][0]['selected_node_offset'] for c in result])

    def test_source_order_is_preserved_for_matching_nodes(self):
        raw,layers,selectors,program=self.fixture()
        struct.pack_into('<I',raw,772,2)
        layer=self.choices(raw,layers,selectors,program)[0]['clip_layers'][0]
        self.assertEqual(400,layer['selected_node_offset'])
        self.assertEqual(['matched','matched'],[n['condition_verdict'] for n in layer['nodes']])

    def test_unknown_earlier_branch_does_not_fall_through(self):
        raw,layers,selectors,program=self.fixture()
        struct.pack_into('<I',raw,768,12)
        layer=self.choices(raw,layers,selectors,program)[0]['clip_layers'][0]
        self.assertIsNone(layer['selected_node_offset'])
        self.assertEqual('unresolved',layer['selection_status'])

    def test_known_rejection_ignores_unknown_inputs_in_same_node(self):
        raw,layers,selectors,program=self.fixture()
        struct.pack_into('<I',raw,400,2);struct.pack_into('<I',raw,752,2)
        struct.pack_into('<II',raw,776,12,5)
        layer=self.choices(raw,layers,selectors,program)[0]['clip_layers'][0]
        self.assertEqual(480,layer['selected_node_offset'])

    def test_missing_route_and_unresolved_action_are_explicit(self):
        raw,layers,selectors,program=self.fixture();struct.pack_into('<H',raw,128,65535)
        self.assertEqual('no_layer_route',self.choices(raw,layers,selectors,program)[0]['status'])
        selectors['evaluations'][0]['variants'][0]['choices']=None
        result=resolve(raw,layers,selectors,program)['actions'][0]['variants'][0]
        self.assertTrue(result['source_action_unresolved'])

    def test_bad_bank_and_secondary_route_are_rejected(self):
        raw,layers,selectors,program=self.fixture()
        selectors['evaluations'][0]['variants'][0]['choices'][0]['bank_row']=2
        with self.assertRaisesRegex(ValueError,'bank row'):resolve(raw,layers,selectors,program)
        raw,layers,selectors,program=self.fixture()
        struct.pack_into('<I',raw,208,1);struct.pack_into('<q',raw,216,1200-208-24)
        struct.pack_into('<I',raw,1184,1);struct.pack_into('<I',raw,1192,0x808026A2)
        with self.assertRaisesRegex(ValueError,'Secondary layer'):resolve(raw,layers,selectors,program)


if __name__=='__main__':unittest.main()
