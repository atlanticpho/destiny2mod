import unittest
import struct
from hud_cui_composition import compose
from hud_cui_connections import install_connections
from hud_cui_groups import DEFAULT_KEYS
from hud_cui_hierarchy import load_plan
from hud_cui_runtime import ExpressionGraph, endpoint
from hud_cui_links import connection_converter
from test_hud_cui_composition import layout, child


def edge(source, target=2, path=(), port=0x203):
    return dict(source=endpoint(source,0x300),target=endpoint(target,port,path),flags=0)


def fixture(root_links=()):
    inner=layout([1,2],[edge(1)])
    root=layout([3],root_links,[child('inner',0,2)])
    return compose({'root':root,'inner':inner}.__getitem__,'root')


def install(graph, limits=(0,4)):
    return install_connections(graph,load_plan(graph,DEFAULT_KEYS,limits))


class ConnectionTests(unittest.TestCase):
    def test_converter_is_nullable_relative_pointer_and_not_flags(self):
        data=bytearray(64)
        self.assertIsNone(connection_converter(data,32))
        struct.pack_into('<q',data,32,-16)
        struct.pack_into('<I',data,12,0x80803b14)
        data[16:24]=bytes.fromhex('0101000001000000')
        result=connection_converter(data,32)
        self.assertEqual(16,result['offset'])
        self.assertEqual('80803B14',result['schema'])
        self.assertEqual('decoded',result['status'])
        self.assertEqual('ne',result['operation'])
        struct.pack_into('<q',data,32,31)
        with self.assertRaisesRegex(ValueError,'outside'):connection_converter(data,32)

    def test_converter_cannot_be_silently_bypassed(self):
        graph=fixture()
        graph['connections'][0]['converter']=dict(status='uninterpreted')
        with self.assertRaisesRegex(ValueError,'converter'):
            ExpressionGraph(graph).evaluate(endpoint(2,0x203),{(1,(),0x300):4},
                load_context=dict(keys=DEFAULT_KEYS,node_range=[0,4]))

    def test_parent_replaces_inherited_source_and_runtime_follows_it(self):
        graph=fixture([edge(3)])
        result=install(graph)
        self.assertEqual(1,len(result['connections']))
        self.assertEqual(1,len(result['overrides']))
        value=ExpressionGraph(graph).evaluate(endpoint(2,0x203),{(3,(),0x300):9},
              load_context=dict(keys=DEFAULT_KEYS,node_range=[0,4]))
        self.assertEqual(9,value)

    def test_different_path_or_port_is_not_replaced(self):
        graph=fixture([edge(3,path=[7]),edge(3,port=0x204)])
        self.assertEqual(3,len(install(graph)['connections']))
        self.assertEqual([],install(graph)['overrides'])

    def test_same_layout_duplicates_are_not_last_wins(self):
        graph=fixture([edge(3,3),edge(1,3)])
        self.assertEqual(3,len(install(graph)['connections']))
        with self.assertRaisesRegex(ValueError,'Ambiguous CUI input'):
            ExpressionGraph(graph).evaluate(endpoint(3,0x203),{},
                load_context=dict(keys=DEFAULT_KEYS,node_range=[0,4]))

    def test_repeated_parent_write_updates_same_inherited_record(self):
        graph=fixture([edge(3),edge(1)])
        result=install(graph)
        self.assertEqual(1,len(result['connections']))
        self.assertEqual(2,len(result['overrides']))
        self.assertEqual(1,result['connections'][0]['source']['node'])

    def test_sibling_edges_are_not_overridden_by_one_another(self):
        # The second import can reference an earlier node through its own base=0.
        a=layout([1,2],[edge(1)])
        b=layout([3],[edge(3)])
        graph=compose({'root':layout([4],imports=[child('a',0,2),child('b',0,3)]),
                       'a':a,'b':b}.__getitem__,'root')
        self.assertEqual(2,len(install(graph,(0,5))['connections']))
        graph['connections'].append(dict(graph['connections'][0],instance='root'))
        with self.assertRaisesRegex(ValueError,'Ambiguous inherited'):install(graph,(0,5))

    def test_import_range_filters_inherited_edges(self):
        graph=fixture([edge(3)])
        result=install(graph,(3,4))
        self.assertEqual(1,len(result['connections']))
        self.assertEqual([],result['overrides'])

    def test_source_zero_is_ambient_not_import_base(self):
        graph=compose({'root':layout([1],imports=[child('inner',1,1)]),
                       'inner':layout([1],[edge(0,1)])}.__getitem__,'root')
        result=install(graph,(0,3))['connections'][0]
        self.assertEqual(0,result['source']['node'])
        self.assertTrue(result['source']['ambient_source'])
        self.assertEqual(2,result['target']['node'])

    def test_target_raw_node_drives_native_relocation(self):
        graph=fixture()
        graph['connections'][0]['target']['node']=1
        graph['connections'][0]['target']['raw_node']=2
        self.assertEqual(2,install(graph)['connections'][0]['target']['node'])


if __name__=='__main__':unittest.main()
