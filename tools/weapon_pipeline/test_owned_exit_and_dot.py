import unittest
from continuous_reload_stages import bind_chamber_stage
from hud_shared_reticle import shared_dot_inputs,LAYOUT


class OwnedExit(unittest.TestCase):
    def setUp(self):
        choice=dict(clip='sample',frames=37,bank_row=81)
        selector=dict(choices=[[choice]],payload_offset=12,selector_index=2)
        self.profile=dict(action_contexts={'reload_exit':{}},
            action_evidence={'reload_end':dict(candidates=[choice])},
            selectors=dict(actions=[
                dict(action_hash='BA850479',names=['reload_exit'],**selector),
                dict(action_hash='FACB2E5D',names=['chamber_1'],**selector)]))
        self.time=dict(actions={'reload_end':'reload_exit'},source_end_seconds=1.2)

    def test_independent_end(self):
        bind_chamber_stage(self.profile,self.time,{(3,1,-1,'811C9DC5',0):dict(op='constant',value=.3)})
        self.assertEqual(1.2,self.time['end_seconds'])
        self.assertEqual('chamber_1',self.time['actions']['reload_end'])

    def test_explicit_override(self):
        bind_chamber_stage(self.profile,self.time,{(3,0,-1,'811C9DC5',0):dict(op='constant',value=.8)})
        self.assertEqual(.8,self.time['end_seconds'])
        self.assertEqual(1.2,self.time['source_end_seconds'])

    def test_no_alias(self):
        self.profile['selectors']['actions'][1]['selector_index']=3
        with self.assertRaises(ValueError):bind_chamber_stage(self.profile,self.time,{})

    def test_unresolved_override(self):
        with self.assertRaises(ValueError):
            bind_chamber_stage(self.profile,self.time,{(3,0,-1,'811C9DC5',0):dict(op='curve')})


class GlobalReticle(unittest.TestCase):
    def setUp(self):
        self.layout=dict(assignments=[dict(node=110,port=0x801,value=dict(hash64='1FE69DE10F5124D1'))],
            connections=[dict(target=dict(node=125,path=[],port=port),
                source=dict(node=src,path=path,port=p)) for port,src,path,p in
                [(0x201,110,[0x805],0x292),(0x205,110,[0x805],0x287),(0x20c,138,[],4)]])
        self.root=dict(imports=[dict(layout=LAYOUT,node_base=1662)],connections=[],assignments=[])

    def test_enable(self):
        self.assertEqual(shared_dot_inputs(self.layout,self.root,125)['enabled']['port'],0x292)

    def test_program_absence_is_not_visibility(self):
        self.layout['connections'][0]['source']['port']=0x27f
        with self.assertRaises(ValueError):shared_dot_inputs(self.layout,self.root,125)

    def test_parent(self):
        self.root['assignments'].append(dict(node=1787,port=0x201))
        with self.assertRaises(ValueError):shared_dot_inputs(self.layout,self.root,125)
