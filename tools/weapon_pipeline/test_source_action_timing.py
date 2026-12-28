import unittest
from unittest.mock import patch
from source_action_timing import destinations,compile_timing,as_curve,apply

KEY=(0,4,-1,'811C9DC5',0)

def literal(value):
    return dict(component=0,index=0,selector=0,name_hash='811C9DC5',flags=0,
                handle=0,literal=value,literal_is_sentinel=False,literal_bits='00000000' if value==0 else '3F000000')

def report(override=None):
    ref=dict(component=0,index=0,selector=0,name_hash='811C9DC5',flags=0,handle=-1024,
             literal_is_sentinel=True,column_reference=dict(table_index=0,column_index=0))
    output=dict(component=0,index=4,selector=-1,name_hash='811C9DC5',flags=0)
    rows=[dict(kind='scalar',operation_raw=4,inputs=[ref,literal(0),literal(0)],outputs=[output],offset=12,order=0)]
    if override is not None:rows.append(dict(override,outputs=[output],offset=24,order=1))
    group=dict(hash='owned',tables=[dict(index=0,input_stat_index=14,interpolation='linear',minimum=0,maximum=100,
        rows=[[.6],[.2]],columns=[None])],program=dict(records=rows))
    owner=dict(tag='owned_component',sha256='owned_sha',table_schema='80802BDF',groups=[group])
    return dict(selected_group='owned',owners=[owner],investment_values={943549884:25},blockers=['Unrelated unsupported fire mode'])

class ActionTimingTests(unittest.TestCase):
    def test_independent_latest_named_declarations_agree_on_interface(self):
        self.assertEqual(KEY,destinations()['aim'])
        self.assertEqual(3,len(destinations()))

    def test_anonymous_output_uses_owned_handling_despite_fire_mode_blocker(self):
        with patch('source_action_timing.destinations',return_value={'aim':KEY}):
            result=compile_timing(report())
        self.assertAlmostEqual(.5,result['actions']['aim']['seconds'])
        self.assertEqual('943549884',result['curves']['aim']['stat'])

    def test_final_literal_overrides_earlier_table(self):
        final=dict(kind='scalar',operation_raw=4,inputs=[literal(.3),literal(0),literal(0)])
        with patch('source_action_timing.destinations',return_value={'aim':KEY}):result=compile_timing(report(final))
        self.assertEqual(.3,result['actions']['aim']['seconds'])
        self.assertEqual(24,result['actions']['aim']['writer_offset'])

    def test_unknown_later_writer_poison_does_not_restore_table(self):
        final=dict(kind='scalar',operation_raw=999,inputs=[literal(.3),literal(0),literal(0)])
        with patch('source_action_timing.destinations',return_value={'aim':KEY}):result=compile_timing(report(final))
        self.assertNotIn('aim',result['actions'])

    def apply_unknown_aim(self,with_draw):
        final=dict(kind='scalar',operation_raw=999,inputs=[literal(.3),literal(0),literal(0)])
        source=report(final);group=source['owners'][0]['groups'][0]
        group['tables'][0]['columns']=['ads_duration_column']
        outputs={'aim':KEY}
        if with_draw:
            output=dict(component=0,index=0,selector=-1,name_hash='811C9DC5',flags=0)
            group['program']['records'].append(dict(kind='scalar',operation_raw=4,
                inputs=[literal(.8),literal(0),literal(0)],outputs=[output],offset=36,order=2))
            outputs['draw']=(0,0,-1,'811C9DC5',0)
        retained=dict(stat='155624089',minimum=0,maximum=100,values=[1,.5])
        data=dict(aim_time=.5,draw_time=.9,put_away_time=.4,source_perk_stats=dict(curves={
            'aim':dict(stat='943549884',minimum=0,maximum=100,values=[.6,.2]),'recoil':retained}))
        item=dict(hash=1,sockets=[],investment_stats=[dict(statTypeHash=943549884,value=25)])
        with patch('source_action_timing.destinations',return_value=outputs):result=apply(source,data,item)
        self.assertNotIn('aim',data['source_perk_stats']['curves'])
        self.assertEqual(retained,data['source_perk_stats']['curves']['recoil'])
        self.assertNotIn('aim',data['source_action_timing']['actions'])
        self.assertEqual(.5,data['aim_time'])
        return result,data

    def test_apply_unknown_all_outputs_cannot_restore_named_or_stale_curve(self):
        result,data=self.apply_unknown_aim(False)
        self.assertEqual({},result['actions'])
        self.assertNotIn('draw',data['source_perk_stats']['curves'])

    def test_apply_partial_recovery_keeps_only_final_proven_action_curve(self):
        result,data=self.apply_unknown_aim(True)
        self.assertEqual({'draw'},set(result['actions']))
        self.assertEqual([.8,.8],data['source_perk_stats']['curves']['draw']['values'])
        self.assertEqual(.8,data['draw_time'])

    def test_conditional_and_multiple_curve_inputs_cannot_be_collapsed(self):
        curve=dict(op='curve',stat='943549884',minimum=0,maximum=100,values=[.6,.2])
        self.assertIsNone(as_curve(dict(op='conditional',condition='unbound',if_true=curve,if_false=curve)))
        self.assertIsNone(as_curve(dict(op='multiply',args=[curve,curve])))

    def test_proven_scalar_keeps_the_authored_curve_shape(self):
        curve=dict(op='curve',stat='943549884',minimum=0,maximum=100,values=[.6,.2])
        result=as_curve(dict(op='multiply',args=[curve,dict(op='constant',value=.8)]))
        self.assertEqual([.48,.16000000000000003],result['values'])

if __name__=='__main__':unittest.main()
