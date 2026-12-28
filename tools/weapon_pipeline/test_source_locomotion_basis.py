import unittest
import numpy as np
from source_locomotion_basis import compose_controls,response_clips
from decode_action_selectors import fnv


class LocomotionTests(unittest.TestCase):
    def test_response_returns_to_hold_and_preserves_control_delta(self):
        source=np.zeros((3,2,8));source[:,:,3]=source[:,:,7]=1
        source[0,:,4]=.05;source[1,:,5]=.1
        hold=source[-1].copy();hold[:,4:7]=[.35,-.1,-.2]
        result,error=compose_controls(source,hold)
        np.testing.assert_allclose(result[-1],hold)
        np.testing.assert_allclose(result[0,:,4],.4)
        self.assertLess(error,1e-6)
        self.assertEqual(0,source[-1,0,4])

    def test_already_held_response_is_not_offset_twice(self):
        source=np.zeros((3,2,8));source[:,:,3]=source[:,:,7]=1;source[:,:,4]=.35
        source[0,:,5]=.08
        result,error=compose_controls(source,source[-1])
        np.testing.assert_allclose(result,source)

    def test_action_semantics_not_weapon_or_clip_ids(self):
        row=lambda action:dict(action_hash=fnv(action),variants=[dict(choices=[dict(clip='arbitrary')])])
        s=dict(evaluations=[row('jump')])
        self.assertEqual({'arbitrary':['jump']},response_clips(s,{'arbitrary'}))
        s['evaluations'].extend([row('double_jump'),row('unknown_native_action')])
        self.assertEqual({'arbitrary':['jump']},response_clips(s,{'arbitrary'}))
        s['evaluations'].append(row('fire'))
        with self.assertRaisesRegex(ValueError,'non-locomotion'):response_clips(s,{'arbitrary'})


if __name__=='__main__':unittest.main()
