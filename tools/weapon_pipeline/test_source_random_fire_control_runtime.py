import copy
import unittest
from unittest.mock import patch
from source_random_fire_control_runtime import validate_owned_random


class RandomLayerAdmissionTests(unittest.TestCase):
    def fixture(self):
        program=dict(parameters={
            '1:14':dict(namespace=1,status='expression',expression_status='decoded',dependencies=['1:28']),
            '1:28':dict(namespace=1,status='property_input',property_hash='FB2E53BC',dependencies=[]),
            '1:53':dict(namespace=1,status='expression',expression_status='decoded',dependencies=['1:50']),
            '1:50':dict(namespace=1,status='property_input',property_hash='0B440DA9',dependencies=[]),
        })
        node=dict(pool=[{}],weight_parameter='1:14',clock=dict(parameter='1:53',mode=2,clock_executable=True))
        row=dict(plans=[dict(action='fire',base_clip='80ABCDEF',conditions={3:'TOKEN'},progressive_layers=[dict(
            name_hash='E4E61EE3',status='resolved',flags=0,selected_node=node)])])
        report=dict(bindings=[dict(clip='80ABCDEF',frame=0,sequence=dict(channel='0B440DA9',mc_adapter='authored_weighted_channel_choice'))])
        runtime=dict(context={'3':'TOKEN'})
        return row,report,runtime,program

    def check(self,row,report,runtime,program,curves=()):
        with patch('source_random_fire_control_runtime.bindings',return_value=copy.deepcopy(report)), \
                patch('source_random_fire_control_runtime.ActivityAssets'), \
                patch('source_action_scalar_runtime.validate'):
            validate_owned_random('unused',row,report,runtime,program,curves)

    def test_route_and_event_are_required_not_a_weapon_whitelist(self):
        row,report,runtime,program=self.fixture();self.check(row,report,runtime,program)
        report['bindings']=[]
        with self.assertRaisesRegex(ValueError,'frame-zero'):self.check(row,report,runtime,program)

    def test_same_property_without_owned_writer_rejected(self):
        row,report,runtime,program=self.fixture();report['bindings'][0]['sequence']['channel']='different'
        with self.assertRaisesRegex(ValueError,'frame-zero'):self.check(row,report,runtime,program)

    def test_action_curve_is_not_replaced_by_firing_weight(self):
        row,report,runtime,program=self.fixture()
        row['plans'][0]['progressive_layers'][0]['selected_node']['weight_parameter']='0:52'
        program['parameters']['0:52']=dict(namespace=0,status='action_input',dependencies=[])
        with self.assertRaisesRegex(ValueError,'action input'):self.check(row,report,runtime,program)

    def test_indexed_random_engine_value_is_not_replaced_by_sequence_output(self):
        row,report,runtime,program=self.fixture()
        program['parameters']['1:53']['dependencies']=['1:200']
        program['parameters']['1:200']=dict(namespace=1,status='engine_input',dependencies=[])
        with self.assertRaisesRegex(ValueError,'Unbound random-fire input: 1:200'):self.check(row,report,runtime,program)

    def test_owned_curve_only_applies_to_its_exact_action_and_clip(self):
        row,report,runtime,program=self.fixture()
        row['plans'][0]['progressive_layers'][0]['selected_node']['weight_parameter']='0:52'
        program['parameters']['0:52']=dict(namespace=0,status='action_input',input_hash='387614CE',dependencies=[])
        curve=dict(action='fire',clip='80ABCDEF',parameter='0:52',input_hash='387614CE')
        self.check(row,report,runtime,program,[curve])
        for field,value in [('action','iron_sight_fire'),('clip','80FFFFFF'),('input_hash','00000000')]:
            wrong={**curve,field:value}
            with self.subTest(field=field),self.assertRaisesRegex(ValueError,'action input'):
                self.check(row,report,runtime,program,[wrong])
        with self.assertRaisesRegex(ValueError,'Duplicate'):
            self.check(row,report,runtime,program,[curve,curve])


if __name__=='__main__':unittest.main()
