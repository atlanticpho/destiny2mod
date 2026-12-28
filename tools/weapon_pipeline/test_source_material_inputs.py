import unittest
from source_material_inputs import compile_outputs
from reticle_material import evaluate


class MaterialInputTests(unittest.TestCase):
    def test_live_clock_and_ammo_are_not_frozen(self):
        clock=dict(op='input',kind='float',extern=1,index=0)
        ammo=dict(op='input',kind='object_channel',key='32CC5402')
        # Independent programs retain each input for the runtime evaluators.
        vm=dict(status='decoded',inputs=[dict(kind='float',extern=1,index=0),dict(kind='object_channel',key='32CC5402')],
                outputs={'6':dict(expression=clock),'7':dict(expression=ammo)})
        curves,times,objects,neutral=compile_outputs(vm,[[0]*4]*8)
        self.assertEqual(set(times),{'6'});self.assertEqual(set(objects),{'7'});self.assertFalse(neutral)
        self.assertEqual(evaluate(times['6'],{'1:0:float':.25}),[.25]*4)
        self.assertEqual(evaluate(objects['7'],{'32CC5402':[73]*4}),[73]*4)

    def test_unproved_channel_is_explicit_and_remaps_constants(self):
        vm=dict(status='decoded',inputs=[dict(kind='object_channel',key='DEADBEEF')],outputs={'2':dict(expression=dict(op='input',kind='object_channel',key='DEADBEEF'))})
        curves,times,objects,neutral=compile_outputs(vm,[[0]*4]*3,{6:2,7:None})
        self.assertEqual(curves['6'][0],[0]*4);self.assertEqual(curves['7'][0],[1]*4)
        self.assertEqual(neutral[0]['key'],'DEADBEEF');self.assertFalse(times);self.assertFalse(objects)

if __name__=='__main__':unittest.main()
