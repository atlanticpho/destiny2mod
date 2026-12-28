import unittest
from hud_cui_composition import compose


def layout(nodes=(),links=(),imports=()):
    return dict(source_sha256='fixture',nodes=[dict(node=n) for n in nodes],
                connections=list(links),assignments=[],imports=list(imports))


def child(tag,base,count):
    return dict(layout=tag,node_base=base,node_count=count,secondary_base=base,secondary_count=count)


class CuiCompositionTests(unittest.TestCase):
    def test_node_reference_values_and_inline_resources_keep_instance_ownership(self):
        shared=layout([1,2]);shared['assignments']=[dict(node=1,value=dict(kind='node_reference',node=2))]
        shared['inline_resources']=[dict(index=0,status='decoded',component_binding_verified=False)]
        root=layout([5],imports=[child('shared',0,2),child('shared',2,2)])
        graph=compose({'root':root,'shared':shared}.__getitem__,'root')
        self.assertEqual([2,4],[a['value']['node'] for a in graph['assignments']])
        self.assertEqual(2,shared['assignments'][0]['value']['node'])
        self.assertNotEqual(graph['inline_resources'][0]['instance'],graph['inline_resources'][1]['instance'])
        self.assertFalse(graph['inline_resources'][0]['component_binding_verified'])

    def test_reused_layout_has_distinct_node_instances_and_relocated_links(self):
        shared=layout([1,2],[dict(source=dict(node=1,path=[0x805],port=0x27e),
                                     target=dict(node=2,path=[],port=0x400))])
        root=layout([5],imports=[child('shared',0,2),child('shared',2,2)])
        graph=compose({'root':root,'shared':shared}.__getitem__,'root')
        self.assertEqual(5,len(graph['nodes']))
        self.assertEqual([2,4],[e['target']['node'] for e in graph['connections']])
        self.assertNotEqual(graph['connections'][0]['instance'],graph['connections'][1]['instance'])
        self.assertEqual([],graph['unresolved_connection_nodes'])

    def test_recursive_import_and_overlap_are_not_silently_flattened(self):
        with self.assertRaisesRegex(ValueError,'Cyclic'):
            compose({'root':layout(imports=[child('root',0,1)])}.__getitem__,'root')
        with self.assertRaisesRegex(ValueError,'Overlapping'):
            compose({'root':layout([1],imports=[child('child',0,1)]),'child':layout([1])}.__getitem__,'root')

    def test_unknown_split_relocation_is_rejected(self):
        imported=child('child',0,1);imported['secondary_base']=5
        with self.assertRaisesRegex(ValueError,'split'):
            compose({'root':layout(imports=[imported]),'child':layout([1])}.__getitem__,'root')


if __name__=='__main__':unittest.main()
