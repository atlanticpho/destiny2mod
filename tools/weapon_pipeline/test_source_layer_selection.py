import copy
import struct
import unittest
from decode_action_selectors import fnv
from source_layer_selection import select_sprint_node


class LayerSelectionTests(unittest.TestCase):
    def fixture(self):
        raw=bytearray(2048)
        def arr(field,start,count,stride,schema):
            struct.pack_into('<I',raw,field,count)
            struct.pack_into('<q',raw,field+8,start-field-24)
            struct.pack_into('<I',raw,start-16,count)
            struct.pack_into('<I',raw,start-8,schema)
        arr(40,128,2,2,0x80800006);struct.pack_into('<2H',raw,128,0,1)
        arr(56,192,2,32,0x808026A0)
        arr(192,288,1,4,0x808026A2);struct.pack_into('<2H',raw,288,0,0)
        arr(224,336,1,4,0x808026A2);struct.pack_into('<2H',raw,336,1,0)
        nodes=[]
        for i,(dimension,token) in enumerate([(3,1),(3,2),(3,2)]):
            at=400+i*80;condition=768+i*64;weight=1024+i*64
            arr(at,condition,1,8,0x8080290B);struct.pack_into('<II',raw,condition,dimension,token)
            arr(at+16,weight,1,8,0x8080290C);struct.pack_into('<If',raw,weight,i,1.)
            nodes.append(dict(offset=at,clip=str(i)))
        layers=[dict(name_hash=fnv('sprint'),groups=[dict(nodes=nodes[:2]),dict(nodes=nodes[2:])])]
        selectors=dict(source_context={'3':'00000003'},token_registry={'3':{'00000003':dict(ancestors=['00000003','00000002'])}},
            evaluations=[dict(action_hash=fnv('sprint_loop'),variants=[dict(choices=[dict(bank_row=0)])])])
        return raw,layers,selectors

    def test_dispatch_and_fixed_ancestry_select_only_the_referenced_group(self):
        raw,layers,selectors=self.fixture()
        node,evidence=select_sprint_node(raw,layers,selectors)
        self.assertEqual('1',node['clip'])
        self.assertEqual(0,evidence['paths'][0]['edge']['group'])
        self.assertEqual(1,len(evidence['paths'][0]['rejected']))
        self.assertFalse(evidence['original_driver_evaluation_recovered'])
        struct.pack_into('<H',raw,128,1)
        self.assertEqual('2',select_sprint_node(raw,layers,selectors)[0]['clip'])

    def test_unresolved_condition_never_falls_back_to_another_group(self):
        raw,layers,selectors=self.fixture();struct.pack_into('<I',raw,832,12)
        with self.assertRaisesRegex(ValueError,'unresolved runtime'):select_sprint_node(raw,layers,selectors)

    def test_rejected_fixed_branch_does_not_require_its_runtime_inputs(self):
        raw,layers,selectors=self.fixture()
        struct.pack_into('<I',raw,400,2);struct.pack_into('<I',raw,752,2)
        struct.pack_into('<II',raw,776,12,5)
        self.assertEqual('1',select_sprint_node(raw,layers,selectors)[0]['clip'])

    def test_ambiguous_conditions_and_weighted_nodes_are_rejected(self):
        raw,layers,selectors=self.fixture();struct.pack_into('<I',raw,772,2)
        with self.assertRaisesRegex(ValueError,'one node'):select_sprint_node(raw,layers,selectors)
        raw,layers,selectors=self.fixture();struct.pack_into('<f',raw,1092,.5)
        with self.assertRaisesRegex(ValueError,'weighted'):select_sprint_node(raw,layers,selectors)

    def test_multiple_action_branches_must_agree_on_selected_node(self):
        raw,layers,selectors=self.fixture()
        selectors['evaluations'][0]['variants'][0]['choices'].append(dict(bank_row=1))
        with self.assertRaisesRegex(ValueError,'different layer'):select_sprint_node(raw,layers,selectors)

    def test_invalid_routes_and_array_schemas_fail(self):
        for field,value in [(128,65535),(288,5)]:
            raw,layers,selectors=self.fixture();struct.pack_into('<H',raw,field,value)
            with self.assertRaises(ValueError):select_sprint_node(raw,layers,selectors)
        raw,layers,selectors=self.fixture();struct.pack_into('<I',raw,120,0)
        with self.assertRaisesRegex(ValueError,'schema'):select_sprint_node(raw,layers,selectors)


if __name__=='__main__':unittest.main()
