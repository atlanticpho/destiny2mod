import copy
import unittest
from source_reload_outputs import declarations, resolve
from source_reload_timing import compile_timing, STAT


class SourceReloadOutputTests(unittest.TestCase):
    def setUp(self):
        proof=declarations()
        def operand():
            return dict(component=0,index=0,selector=0,name_hash='811C9DC5',flags=0,
                        handle=0,literal_bits='00000000',literal=0.,literal_is_sentinel=False)
        records=[]
        for index,(kind,key) in enumerate(proof['destinations'].items()):
            value=operand();value.update(handle=-1024+index,literal_bits='7F7FFFFF',
                literal_is_sentinel=True,column_reference=dict(table_index=0,column_index=index,
                table_offset=128,table_name=None,column_name=None,input_stat_index=9))
            records.append(dict(kind='scalar',operation_raw=4,order=index,offset=256+index*112,
                outputs=[dict(zip(('component','index','selector','name_hash','flags'),key))],
                inputs=[value,operand(),operand()]))
        table=dict(name=None,index=0,columns=[None,None],minimum=0.,maximum=100.,
                   interpolation='linear',input_stat_index=9,rows=[[4.,3.],[2.,1.]],offset=128)
        self.report=dict(inventory_hash=42,installed_fields=['reload.feed/cooldown'],
            selected_group='12345678',investment_values={str(STAT):50},owners=[
                dict(tag='80000001',definition='80000002',sha256='a'*64,table_schema='80802BDF',
                    reload_interface=dict(reciprocal_reference_verified=True),groups=[
                        dict(hash='12345678',tables=[table],program=dict(records=records))])])
        self.item=dict(hash=42,investment_stats=[dict(statTypeHash=STAT,value=50)],sockets=[])

    def test_independent_original_named_interfaces_agree(self):
        proof=declarations()
        self.assertGreaterEqual(len({r['definition'] for r in proof['evidence']}),2)
        self.assertEqual((3,2,-1,'811C9DC5',0),proof['destinations']['empty'])
        self.assertEqual((3,1,-1,'811C9DC5',0),proof['destinations']['tactical'])

    def test_anonymous_names_remain_null_and_use_final_original_outputs(self):
        result=resolve(self.report)
        self.assertEqual(dict(empty=3.,tactical=2.),result['seconds'])
        self.assertIsNone(result['table']['name'])
        profile=compile_timing(self.item,self.report)
        self.assertEqual([4.,2.],profile['empty'])
        self.assertEqual([3.,1.],profile['tactical'])
        self.assertEqual('final_ordered_original_reload_output',profile['source']['binding'])
        self.assertIsNone(profile['source']['output_bindings']['empty']['declared_column_name'])

    def test_later_unknown_writer_invalidates_duration(self):
        group=self.report['owners'][0]['groups'][0]
        later=copy.deepcopy(group['program']['records'][0]);later.update(order=9,operation_raw=999,offset=999)
        group['program']['records'].append(later)
        self.assertIsNone(resolve(self.report))
        with self.assertRaisesRegex(ValueError,'Missing bound original'):compile_timing(self.item,self.report)

    def test_missing_owned_interface_and_wrong_investment_input_fail_closed(self):
        foreign=copy.deepcopy(self.report);foreign['owners'][0].pop('reload_interface')
        self.assertIsNone(resolve(foreign))
        self.report['owners'][0]['groups'][0]['tables'][0]['input_stat_index']=5
        self.assertIsNone(resolve(self.report))

    def test_per_round_output_cannot_complete_a_whole_magazine(self):
        self.report['selected_constants']=dict(rounds_reload_at_a_time=dict(value=1.,offset=1940))
        self.assertIsNotNone(resolve(self.report))
        self.assertIsNone(compile_timing(self.item,self.report))

    def test_unresolved_fixed_input_is_not_a_dynamic_selected_plug_curve(self):
        self.report['owners'][0]['input_overrides']=[dict(input_stat_index=9,value=75.)]
        self.assertIsNone(resolve(self.report))


if __name__=='__main__':unittest.main()
