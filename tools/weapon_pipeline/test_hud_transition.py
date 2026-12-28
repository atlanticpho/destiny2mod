import struct
import unittest
from hud_transition import decode_scalar_curve,advance_sk2999,opacity_pair_sk2999,sample_sk2999


def curve(value):return dict(expression=dict(op='constant',value=[value]*4))


class HudTransitionTests(unittest.TestCase):
    def test_reverse_keeps_current_progress(self):
        mid=advance_sk2999(0,0.0625,0.25,True)
        self.assertEqual(dict(phase=0.25,active=True),mid)
        self.assertEqual(dict(phase=0.125,active=True),advance_sk2999(mid['phase'],0.03125,0.25,False))

    def test_curves_are_independent_with_forced_endpoints(self):
        curves=[curve(0.2),curve(0.3)]
        self.assertEqual((0.2,0.3),opacity_pair_sk2999(0.5,curves))
        self.assertEqual((1,0),opacity_pair_sk2999(0,curves))
        self.assertEqual((0,1),opacity_pair_sk2999(1,curves))
        self.assertEqual((1,0),opacity_pair_sk2999(1,None))

    def test_visibility_cutoff_does_not_change_selected_program(self):
        state=sample_sk2999(0.5,[curve(0),curve(0.00001)])
        self.assertEqual(1,state['slot']);self.assertIsNone(state['display_slot'])
        self.assertEqual(1,sample_sk2999(0.5,[curve(0),curve(0.001)])['display_slot'])

    def test_nonfinite_other_lane_zeros_entire_result(self):
        x=dict(expression=dict(op='constant',value=[0.7,float('inf'),0,0]))
        self.assertEqual((0,0.2),opacity_pair_sk2999(0.4,[x,curve(0.2)]))

    def test_unsupported_fast_path_and_input_are_not_zero_filled(self):
        data=bytearray(100);struct.pack_into('<I',data,44,1)
        with self.assertRaisesRegex(ValueError,'fast path'):decode_scalar_curve(data,0,'sk2999')
        with self.assertRaises(ValueError):advance_sk2999(0.5,-1,1,True)
        with self.assertRaises(ValueError):opacity_pair_sk2999(0.5,[])


if __name__=='__main__':unittest.main()
