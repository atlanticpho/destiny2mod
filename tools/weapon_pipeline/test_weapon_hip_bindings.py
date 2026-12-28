import copy
import math
import unittest
from unittest.mock import patch
from source_perk_stats import anonymous_autoaim
from hud_mc_reticles import selected_empty_hip, compile_states
from restore_rigid_bindings import restore


class HipBindingChecks(unittest.TestCase):
    def setUp(self):
        self.table=dict(columns=[None],input_stat_index=17,interpolation='linear',
                        minimum=0,maximum=100,rows=[[i*.01] for i in range(11)])
        props=dict(properties=[[258,1],[267,1]],program_guard=0)
        self.wrapper=dict(component='C',row_offset=24,scope='content_group',target='empty',
                          status='wrapper_decoded',settings=dict(props,program=None),program=None,
                          wrapper_sha256='a'*64)
        self.report=dict(content_group='A',content_selection=[dict(component='C',row_offset=24,
                         status='matched',content_group='A')],program_overrides=[self.wrapper],
                         graphics_programs=[],source_state_signature_contract={
                         'hud_state':dict(props,witnesses=[dict(component='witness')])})

    def angle(self, tables):
        with patch('source_perk_stats.input_binding',side_effect=lambda key:
                   {'stat_hash':1345609583} if key==17 else None):
            return anonymous_autoaim(dict(table_schema='80802BDF'),dict(tables=tables))

    def test_unambiguous_curve(self):
        self.assertEqual(self.angle([self.table])['values'],[x[0] for x in self.table['rows']])
        self.assertIsNone(self.angle([self.table,self.table]))
        self.assertIsNone(self.angle([dict(self.table,columns=['different'])]))
        self.assertIsNone(self.angle([dict(self.table,input_stat_index=18)]))
        self.assertIsNone(self.angle([dict(self.table,columns=[None,None])]))

    def test_bad_values(self):
        for v in (math.nan,math.inf,-1,math.pi):
            with self.assertRaises(ValueError):self.angle([dict(self.table,rows=[[v]]*11)])

    def test_final_keyboard_branch(self):
        from source_translation_expressions import NATIVE_CONDITION
        base=dict(op='curve',**self.angle([self.table]))
        expr=dict(op='conditional',condition=NATIVE_CONDITION,if_false=base,
                  if_true=dict(op='multiply',args=[base,dict(op='constant',value=1.25)]))
        with patch('source_translation_expressions.lower',return_value=({(0,12,-1,'811C9DC5',0):expr},{})):
            group=dict(tables=[self.table],program={'records':[]})
            def compile_angle():
                return anonymous_autoaim(dict(table_schema='80802BDF'),group)
            with patch('source_perk_stats.input_binding',return_value={'stat_hash':1345609583}):
                self.assertEqual(compile_angle()['values'],[v*1.25 for v in base['values']])
                expr['condition']='unknown'
                with self.assertRaises(ValueError):compile_angle()

    def test_shared_geometry_is_hip_only(self):
        shared=dict(program=dict(source_tag='dot'),source_link=dict(node=125),resource='test:dot')
        states,_,details=compile_states(self.report,shared_dot=shared)
        self.assertEqual(states,{'hip':{'source_program_ref':'test:dot'}})
        self.assertFalse(details['hip']['native_visibility_verified'])

    def test_missing_or_ambiguous_program_is_not_an_explicit_null(self):
        self.assertIs(selected_empty_hip(self.report),self.wrapper)
        for change in (dict(program='other'),dict(row_offset=32),dict(status='missing'),
                       dict(settings={}),dict(wrapper_sha256=None)):
            self.assertIsNone(selected_empty_hip(dict(self.report,program_overrides=[dict(self.wrapper,**change)])))
        self.assertIsNone(selected_empty_hip(dict(self.report,required_tags=['unknown'])))
        self.assertIsNone(selected_empty_hip(dict(self.report,program_overrides=[self.wrapper]*2)))

    def test_mesh_partition(self):
        pos=[[i,0,0] for i in range(6)]
        weights=[dict(indices=[i//3,0,0,0],values=[255,0,0,0]) for i in range(6)]
        source=dict(positions=pos,weights=weights,vertex_indices=list(range(6)),
                    triangles=[[0,1,2],[3,4,5]],source_part=dict(entity='AB',part=1))
        mesh=dict(positions=[[0,0,-i] for i in range(6)],uvs=[[i,0]for i in range(6)],
                  normals=[[1,0,0]]*6,normalized_uvs=True,polys=[[[v]*3 for v in tri] for tri in source['triangles']])
        bones=[dict(name='a'),dict(name='b'),dict(name='mesh_ab_1',parent='a',pivot=[0]*3,poly_mesh=mesh)]
        geo={'minecraft:geometry':[dict(bones=bones)]}
        rig=dict(bone_names={'0':'a','1':'b'})
        bad=copy.deepcopy(source)
        bad['weights'][2]['indices'][0]=1
        with self.assertRaises(ValueError):restore(geo,bad,rig,1)
        restore(geo,source,rig,1)
        self.assertEqual([b['parent'] for b in bones[2:]],['a','b'])
        self.assertEqual([uv for b in bones[2:] for uv in b['poly_mesh']['uvs']],mesh['uvs'])
