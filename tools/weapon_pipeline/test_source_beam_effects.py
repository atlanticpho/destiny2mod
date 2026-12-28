import unittest
import copy
import numpy as np
from source_beam_effects import expressions
from particle_curves import Machine

class BeamExpressionsTest(unittest.TestCase):
    def program(self):
        def c(x):return {'op':'constant','value':x}
        stages=[[] for _ in range(8)]
        stages[1]=[
            {'target':[5,0,0],'expression':c([.5,1,0,0])},
            {'target':[5,5,5],'expression':{'op':'multiply','args':[{'op':'host_scalar','index':0},c([.02,0,0,0])]}}
        ]
        stages[2]=[{'target':[1,3,1],'expression':c([.2,.4,1,0])}]
        stages[4]=[{'target':[1,4,6],'expression':{'op':'read','address':[1,3,7]}}]
        stages[5]=[
            {'target':[1,4,7],'expression':{'op':'read','address':[1,2,7]}},
            {'target':[1,5,4],'expression':{'op':'channel','key':'D9C46BC4'}}]
        return {'defaults':[], 'stages':stages}
    def test_retains_runtime_clock_ads_age_and_position(self):
        p=self.program();before=copy.deepcopy(p);j=expressions(p,5,1)
        self.assertEqual(before,p)
        self.assertIn('host_scalar',str(j['width']))
        self.assertIn('aim',str(j['intensity']))
        self.assertIn('age',str(j['mask_bias']))
        self.assertIn('longitudinal',str(j['mask_gain']))
    def test_missing_used_lane_rejected_not_zero_filled(self):
        p=self.program();p['stages'][5][0]['expression']={'op':'read','address':[5,9,5]}
        with self.assertRaisesRegex(ValueError,'Unclosed'):expressions(p,5,1)
    def test_unknown_channel_rejected(self):
        p=self.program();p['stages'][5][1]['expression']['key']='AAAAAAAA'
        with self.assertRaisesRegex(ValueError,'Unsupported source beam channel'):expressions(p,5,1)
    def test_read_lane_is_source_splat_not_component_offset(self):
        p=self.program();p['stages'][5][0]['expression']={'op':'read','address':[5,0,5]}
        j=expressions(p,5,1)
        m=Machine(p,{},1)
        self.assertAlmostEqual(float(m.evaluate(j['mask_gain'])[0]),1)

if __name__=='__main__':unittest.main()
