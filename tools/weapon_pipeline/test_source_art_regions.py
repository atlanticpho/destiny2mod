import tempfile
import unittest
import json
from pathlib import Path
from source_art_regions import filter_geometry, selection, selected_charts, default_zoom, zoom_profile


class ArtRegionTests(unittest.TestCase):
    def test_zoom_counts_only_equipped_unconditional_plug_once(self):
        stat=lambda value,conditional=False:dict(statTypeHash=3555269338,value=value,isConditionallyActive=conditional)
        item=dict(investment_stats=[stat(21)],stats=[dict(hash=3555269338,value=21)],sockets=[
            dict(index=1,initial=123,plugs=[dict(hash=123,stats=[stat(6),stat(10,True)]),dict(hash=456,stats=[stat(2)])])])
        self.assertEqual(27,default_zoom(item)['value'])
        item['sockets'][0]['initial']=456
        self.assertEqual(23,default_zoom(item)['value'])
    def test_zoom_profile_preserves_alternatives_and_zero_contribution(self):
        stat=lambda value,conditional=False:dict(statTypeHash=3555269338,value=value,isConditionallyActive=conditional)
        item=dict(hash=1,investment_stats=[stat(21)],sockets=[dict(index=1,initial=123,plugs=[
            dict(hash=123,name='A',category='barrels',stats=[stat(6),stat(10,True)]),
            dict(hash=456,name='B',category='barrels',stats=[]),
            dict(hash=789,name='C',category='barrels',stats=[stat(2)])])])
        profile=zoom_profile(item)
        self.assertEqual(21,profile['base'])
        self.assertEqual('barrels',profile['slots'][0]['column'])
        self.assertEqual({'123':6,'456':0,'789':2},profile['slots'][0]['values'])
        for p in item['sockets'][0]['plugs']:p['category']='scopes'
        self.assertEqual('barrels',zoom_profile(item)['slots'][0]['column'])
    def test_split_meshes_and_overlays_follow_selection_without_losing_transforms(self):
        bones=[dict(name=n,parent='view',pivot=[1,2,3],poly_mesh={'positions':[[1,2,3]]}) for n in
               ['mesh_80abcdef_0_1','mesh_80abcdef_1_4_emissive','mesh_80bbbbbb_0_1']]
        doc={'minecraft:geometry':[{'bones':bones}]}
        state=dict(selected={'80BBBBBB'},all={'80ABCDEF','80BBBBBB'})
        result,removed=filter_geometry(doc,state)
        self.assertEqual(2,len(removed));self.assertTrue(all('poly_mesh' in b for b in bones))
        self.assertEqual([1,2,3],result['minecraft:geometry'][0]['bones'][0]['pivot'])
        self.assertIn('poly_mesh',result['minecraft:geometry'][0]['bones'][2])
        with self.assertRaises(ValueError):filter_geometry(doc,dict(state,all={'80BBBBBB'}))

    def test_duplicate_assignment_is_retained_at_both_source_positions(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);(root/'source').mkdir()
            art=dict(regions=[dict(selector=3,selected_index=1,alternatives=[
                dict(position=0,entity='80ABCDEF'),dict(position=1,entity='80ABCDEF')])])
            item=dict(entities=['80ABCDEF'],all_entities=['80ABCDEF'],art_regions=art)
            path=root/'source/catalog.json';path.write_text(json.dumps(dict(items=[item])))
            self.assertEqual({'80ABCDEF'},selection(root)['selected'])
            self.assertEqual([dict(entity='80ABCDEF')],selected_charts(root,[dict(entity='80ABCDEF'),dict(entity='80BBBBBB')]))
            art['regions'][0]['selected_index']=2
            path.write_text(json.dumps(dict(items=[item])))
            with self.assertRaises(ValueError):selection(root)

    def test_legacy_geometry_is_unchanged(self):
        doc={'minecraft:geometry':[{'bones':[dict(name='legacy',poly_mesh={})]}]}
        result,removed=filter_geometry(doc,None)
        self.assertEqual(doc,result);self.assertEqual([],removed)

    def test_arrow_adapter_requires_exact_equipped_original_stat_and_keeps_source(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);(root/'source').mkdir()
            region=dict(selector=5,selected_index=None,alternatives=[dict(position=0,entity='80AAAAAA'),dict(position=1,entity='80BBBBBB')])
            original=json.dumps(dict(items=[dict(entities=['80AAAAAA','80BBBBBB'],all_entities=['80AAAAAA','80BBBBBB'],
                art_regions=dict(regions=[region],unresolved_regions=[5]))]))
            catalog=root/'source/catalog.json';catalog.write_text(original)
            stat=dict(statTypeHash=3291498659,value=1,isConditionallyActive=False)
            api=dict(type=31,sockets=[dict(index=3,initial=123,plugs=[dict(hash=123,stats=[stat])])])
            path=root/'api_inventory.json';path.write_text(json.dumps(api))
            state=selection(root);self.assertEqual({'80BBBBBB'},state['selected'])
            self.assertEqual([],state['metadata']['unresolved_regions'])
            self.assertEqual(123,state['metadata']['mc_adapters'][0]['source']['plug'])
            self.assertEqual(original,catalog.read_text())
            for value,conditional in [(2,False),(0,False),(1,True)]:
                stat.update(value=value,isConditionallyActive=conditional);path.write_text(json.dumps(api))
                self.assertEqual([5],selection(root)['metadata']['unresolved_regions'])
            path.unlink();self.assertEqual([5],selection(root)['metadata']['unresolved_regions'])


if __name__=='__main__':unittest.main()
