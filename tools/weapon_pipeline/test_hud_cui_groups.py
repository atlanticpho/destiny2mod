import unittest
from hud_cui_groups import DEFAULT_KEYS,GROUP_DOMAIN,candidate_keys,select_groups
from hud_cui_runtime import ExpressionGraph,endpoint
from test_hud_cui_runtime import fixture


class CuiGroupTests(unittest.TestCase):
    def test_default_axes_do_not_duplicate_candidates(self):
        self.assertEqual([0],[r['mask'] for r in candidate_keys(DEFAULT_KEYS)])
        context=(DEFAULT_KEYS[0],42,DEFAULT_KEYS[2])
        self.assertEqual([0,2],[r['mask'] for r in candidate_keys(context)])
        self.assertEqual([2,0],[r['mask'] for r in candidate_keys(context,True)])

    def test_native_order_uses_mask_not_popcount_or_lexical_order(self):
        self.assertEqual(list(range(8)),[r['mask'] for r in candidate_keys([1,2,3])])
        self.assertEqual(list(range(7,-1,-1)),[r['mask'] for r in candidate_keys([1,2,3],True)])

    def test_context_selects_and_overrides_only_matching_groups(self):
        graph=fixture();graph['instances']=[dict(instance='root')]
        context=(DEFAULT_KEYS[0],DEFAULT_KEYS[1],42)
        base=[f'{v:016X}' for v in DEFAULT_KEYS+(GROUP_DOMAIN,)]
        special=[f'{v:016X}' for v in context+(GROUP_DOMAIN,)]
        graph['property_groups']=[dict(instance='root',offset=7,keys=base),dict(instance='root',offset=9,keys=special),
                                  dict(instance='root',offset=11,keys=[f'{v:016X}' for v in (8,9,10,GROUP_DOMAIN)])]
        for row in graph['assignments']:row['group_offset']=7
        graph['connections']=graph['connections'][1:]
        graph['assignments'] += [dict(node=1,path=[],port=0x203,instance='root',group_offset=g,
                                     value=dict(kind='float',value=v)) for g,v in [(7,5),(9,10),(11,99)]]
        self.assertEqual({'root':[7,9]},select_groups(graph,{'root':context}))
        engine=ExpressionGraph(graph)
        self.assertEqual(6,engine.evaluate(endpoint(1,0x202),{},group_contexts={'root':DEFAULT_KEYS}))
        self.assertEqual(11,engine.evaluate(endpoint(1,0x202),{},group_contexts={'root':context}))
        with self.assertRaisesRegex(ValueError,'Ambiguous'):
            engine.evaluate(endpoint(1,0x202),{},active_groups={'root':[7,9]})
        with self.assertRaisesRegex(ValueError,'not both'):
            engine.evaluate(endpoint(1,0x202),{},active_groups={},group_contexts={})

    def test_empty_declared_group_is_valid(self):
        graph=fixture();graph['instances']=[dict(instance='root')]
        graph['property_groups']=[dict(instance='root',offset=7,keys=[f'{v:016X}' for v in DEFAULT_KEYS+(GROUP_DOMAIN,)])]
        self.assertEqual(6,ExpressionGraph(graph).evaluate(endpoint(1,0x202),{(9,(7,),0x300):5},group_contexts={'root':DEFAULT_KEYS}))

    def test_reject_bad_keys_and_unknown_instances(self):
        for value in ([1,2],[1,2,-1],[1,2,1<<64],[1,2,True]):
            with self.assertRaises(ValueError):candidate_keys(value)
        with self.assertRaisesRegex(ValueError,'Unknown'):
            select_groups(dict(instances=[],property_groups=[]),{'missing':DEFAULT_KEYS})
        with self.assertRaisesRegex(ValueError,'metadata missing'):
            select_groups(dict(instances=[dict(instance='root')]),{'root':DEFAULT_KEYS})


if __name__=='__main__':unittest.main()
