import json,unittest
import numpy as np
from source_ads_fire_native import runtime_pose_channels
from export_animations import fixed_number,runtime_number


class AdsRuntimePrecisionTests(unittest.TestCase):
    def test_subpixel_position_and_rotation_survive_runtime_json(self):
        values=np.array([[-7e-7,4.4e-5,0.],[3e-7,5.6e-5,.123456789]])
        source={'gun':{'position':values,'rotation':values*.5,'scale':np.ones((2,3))}}
        result=json.loads(json.dumps(runtime_pose_channels(source,[0.,1/120.])))
        track=result['gun'];self.assertEqual(list(track['position']),['0.0000000','0.0083333'])
        self.assertEqual(track['position']['0.0000000'],[-.0000007,.000044,0.])
        self.assertEqual(track['position']['0.0083333'],[.0000003,.000056,.12345679])
        self.assertEqual(track['rotation']['0.0000000'][0],-.00000035)
        self.assertNotEqual(track['position']['0.0000000'],track['position']['0.0083333'])
        np.testing.assert_array_equal(source['gun']['position'],values)

    def test_runtime_normalizes_negative_zero_and_rejects_nonfinite(self):
        self.assertEqual(runtime_number(-4e-10),0.0)
        self.assertEqual(json.dumps(runtime_number(-4e-10)),'0.0')
        with self.assertRaisesRegex(ValueError,'Nonfinite'):
            runtime_pose_channels({'gun':{'position':[[float('nan'),0,0]]}},[0.])

    def test_editor_display_rule_stays_two_decimals_without_exponents(self):
        self.assertEqual(fixed_number(-7e-7),'0')
        self.assertEqual(fixed_number(1.236),'1.24')
        self.assertEqual(fixed_number(-0.0),'0')
        self.assertNotIn('e',fixed_number(-7e-7))

if __name__=='__main__':unittest.main()
