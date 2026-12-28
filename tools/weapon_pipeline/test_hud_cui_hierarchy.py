import unittest
from hud_cui_composition import compose
from hud_cui_hierarchy import load_plan,assignment_in_scope
from hud_cui_groups import DEFAULT_KEYS,GROUP_DOMAIN
from hud_cui_runtime import ExpressionGraph,EXPRESSION_TYPE,endpoint
from hud_cui_expressions import decode
from test_hud_cui_expressions import instruction
from test_hud_cui_composition import layout,child


def hierarchy_fixture():
    keys=[f'{v:016X}' for v in DEFAULT_KEYS+(GROUP_DOMAIN,)]
    inner=layout([1]);parent=layout([2],imports=[child('inner',0,1)])
    root=layout([3],imports=[child('parent',0,2)])
    inner['nodes'][0]['type_hash']=EXPRESSION_TYPE
    for resource,value in [(inner,1),(parent,2),(root,3)]:
        resource['property_groups']=[dict(offset=100,keys=keys)]
        resource['inline_resources']=[dict(index=0,offset=200,payload_offset=300,kind=3,status='decoded',
                                          **decode(instruction(2,value),'latest'))]
        resource['assignments']=[dict(node=1,path=[],port=0x20b,group_offset=100,value=dict(kind='inline_resource',index=0))]
    return compose({'root':root,'parent':parent,'inner':inner}.__getitem__,'root')


class CuiHierarchyTests(unittest.TestCase):
    def test_postorder_parent_overrides_imported_expression(self):
        graph=hierarchy_fixture();plan=load_plan(graph,DEFAULT_KEYS,[0,4])
        self.assertEqual(['inner','parent','root'],[r['source_layout'] for r in plan['visited']])
        self.assertEqual(3,ExpressionGraph(graph).evaluate(endpoint(1,0x202),{},load_context=dict(keys=DEFAULT_KEYS,node_range=[0,4])))

    def test_boundary_inclusive_end_and_exclusive_start_match_native(self):
        graph=hierarchy_fixture()
        self.assertEqual(['inner','parent','root'],[r['source_layout'] for r in load_plan(graph,DEFAULT_KEYS,[1,2])['visited']])
        self.assertEqual(['parent','root'],[r['source_layout'] for r in load_plan(graph,DEFAULT_KEYS,[2,3])['visited']])
        self.assertEqual(['root'],[r['source_layout'] for r in load_plan(graph,DEFAULT_KEYS,[3,4])['visited']])

    def test_source_import_order_is_not_reversed(self):
        graph=compose({'root':layout([3],imports=[child('one',0,1),child('two',1,1)]),
                       'one':layout([1]),'two':layout([1])}.__getitem__,'root')
        self.assertEqual(['one','two','root'],[r['source_layout'] for r in load_plan(graph,DEFAULT_KEYS,[0,4])['visited']])

    def test_reject_missing_metadata_disconnected_tree_and_overflow(self):
        graph=hierarchy_fixture();del graph['instances'][1]['parent_instance']
        with self.assertRaisesRegex(ValueError,'metadata missing'):load_plan(graph,DEFAULT_KEYS,[0,4])
        graph=hierarchy_fixture();graph['instances'][1]['parent_instance']=graph['instances'][2]['instance']
        with self.assertRaisesRegex(ValueError,'Disconnected'):load_plan(graph,DEFAULT_KEYS,[0,4])
        with self.assertRaises(ValueError):load_plan(hierarchy_fixture(),DEFAULT_KEYS,[0,32768])

    def test_owner_scope_keeps_root_zero_but_excludes_import_zero_and_sentinels(self):
        root=dict(instance='root',node_base=0,node_count=5)
        imported=dict(instance='child',node_base=5,node_count=2)
        self.assertTrue(assignment_in_scope(dict(node=0,local_node=0),root,'root'))
        self.assertFalse(assignment_in_scope(dict(node=5,local_node=0),imported,'root'))
        self.assertTrue(assignment_in_scope(dict(node=7,local_node=2),imported,'root'))
        self.assertFalse(assignment_in_scope(dict(node=8,local_node=3),imported,'root'))
        self.assertFalse(assignment_in_scope(dict(node=0x7fff,local_node=0x7fff),root,'root'))


if __name__=='__main__':unittest.main()
