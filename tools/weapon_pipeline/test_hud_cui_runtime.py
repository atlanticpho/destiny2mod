import unittest
from hud_cui_expressions import decode
from hud_cui_runtime import bind_expressions, ExpressionGraph, endpoint, endpoint_key, EXPRESSION_TYPE
from test_hud_cui_expressions import instruction


def fixture():
    code=instruction(1,0)+instruction(2,1)+instruction(0,0)
    resources=[dict(instance='root',index=0,offset=100,payload_offset=200,kind=3,status='decoded',
                    **decode(code,'latest'))]
    assignments=[dict(node=n,path=[],port=0x20b,instance='root',source_layout='tag',
                      value=dict(kind='inline_resource',index=0)) for n in (1,2)]
    links=[dict(source=endpoint(9,0x300,[7]),target=endpoint(1,0x203),flags=0),
           dict(source=endpoint(1,0x202),target=endpoint(2,0x203),flags=0),
           dict(source=endpoint(2,0x202),target=endpoint(8,0x100),flags=0)]
    return dict(nodes=[dict(node=n,type_hash=EXPRESSION_TYPE) for n in (1,2)],
                inline_resources=resources,assignments=assignments,connections=links)


class CuiRuntimeTests(unittest.TestCase):
    def test_conditional_bindings_require_explicit_group_selection(self):
        graph=fixture();graph['assignments'][0]['group_offset']=999
        engine=ExpressionGraph(graph);values={(9,(7,),0x300):5}
        with self.assertRaisesRegex(ValueError,'selection required'):
            engine.evaluate(endpoint(1,0x202),values)
        self.assertEqual(6,engine.evaluate(endpoint(1,0x202),values,{'root':[999]}))
        with self.assertRaisesRegex(ValueError,'Ambiguous'):
            engine.evaluate(endpoint(1,0x202),values,{'root':[]})
        with self.assertRaisesRegex(ValueError,'Unknown'):
            engine.evaluate(endpoint(1,0x202),values,{'root':[888]})

    def test_conditional_constant_is_not_an_unconditional_default(self):
        graph=fixture();graph['connections']=graph['connections'][1:]
        graph['assignments'].append(dict(node=1,path=[],port=0x203,instance='root',group_offset=7,
                                         value=dict(kind='float',value=9)))
        engine=ExpressionGraph(graph)
        with self.assertRaisesRegex(ValueError,'selection required'):engine.evaluate(endpoint(1,0x202),{})
        self.assertEqual(10,engine.evaluate(endpoint(1,0x202),{}, {'root':[7]}))
        with self.assertRaises(KeyError):engine.evaluate(endpoint(1,0x202),{}, {'root':[]})

    def test_cached_bindings_cannot_hide_conflicts(self):
        graph=fixture();graph['expression_bindings']=bind_expressions(graph)
        graph['assignments'].append(dict(graph['assignments'][0]))
        with self.assertRaisesRegex(ValueError,'Ambiguous'):
            ExpressionGraph(graph).evaluate(endpoint(1,0x202),{(9,(7,),0x300):5})

    def test_output_override_is_not_silently_ignored(self):
        for mode in ('connection','assignment'):
            graph=fixture()
            if mode=='connection':graph['connections'].append(dict(source=endpoint(9,0x301),target=endpoint(1,0x202),flags=0))
            else:graph['assignments'].append(dict(node=1,path=[],port=0x202,value=dict(kind='float',value=99)))
            with self.assertRaisesRegex(ValueError,'output override'):
                ExpressionGraph(graph).evaluate(endpoint(1,0x202),{(9,(7,),0x300):5})

    def test_duplicate_ids_and_mixed_profiles_are_rejected(self):
        for field in ('nodes','inline_resources'):
            graph=fixture();graph[field].append(dict(graph[field][0]))
            with self.assertRaisesRegex(ValueError,'Duplicate'):ExpressionGraph(graph)
        graph=fixture();graph['profile']='latest';graph['inline_resources'][0]['profile']='sk2999'
        with self.assertRaisesRegex(ValueError,'profiles differ'):ExpressionGraph(graph)

    def test_binds_by_source_reference_and_evaluates_connected_programs(self):
        graph=fixture();bindings=bind_expressions(graph)
        self.assertEqual([1,2],[r['node'] for r in bindings])
        self.assertTrue(graph['inline_resources'][0]['component_binding_verified'])
        self.assertEqual(7,ExpressionGraph(graph).evaluate(endpoint(8,0x100),{(9,(7,),0x300):5}))

    def test_missing_external_does_not_silently_become_zero(self):
        with self.assertRaises(KeyError):ExpressionGraph(fixture()).evaluate(endpoint(2,0x202),{})

    def test_cycle_and_ambiguous_assignment_require_scheduler(self):
        graph=fixture();graph['connections'][0]['source']=endpoint(2,0x202)
        with self.assertRaisesRegex(ValueError,'Cyclic'):ExpressionGraph(graph).evaluate(endpoint(2,0x202),{})
        graph=fixture();graph['assignments'].append(dict(graph['assignments'][0]))
        with self.assertRaisesRegex(ValueError,'Ambiguous'):ExpressionGraph(graph).evaluate(endpoint(1,0x202),{})

    def test_nested_endpoint_path_is_not_ignored(self):
        with self.assertRaises(KeyError):
            ExpressionGraph(fixture()).evaluate(endpoint(1,0x202),{(9,(),0x300):5})

    def test_nonzero_event_flags_and_unknown_programs_are_rejected(self):
        graph=fixture();graph['connections'][0]['flags']=1
        with self.assertRaisesRegex(ValueError,'flags'):ExpressionGraph(graph).evaluate(endpoint(1,0x202),{})
        graph=fixture();graph['inline_resources'][0]['status']='unsupported_expression'
        with self.assertRaisesRegex(ValueError,'Unsupported'):ExpressionGraph(graph).evaluate(endpoint(1,0x202),{})


if __name__=='__main__':unittest.main()
