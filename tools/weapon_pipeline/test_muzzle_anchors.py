import unittest
import numpy as np
from muzzle_anchors import neutral_profile


class MuzzleAnchorsTest(unittest.TestCase):
    def test_authored_ads_camera_retains_rotation_and_translation(self):
        ads=np.eye(4);ads[:2,:2]=[[0,-1],[1,0]];ads[0,3]=1
        rig=dict(units_per_metre=16,reference_camera_gun=np.eye(4))
        profile=neutral_profile(rig,[0,0,-8],ads_camera_gun=ads)
        self.assertEqual(profile['hip'],[0,0,-.5])
        self.assertEqual(profile['ads'],[-.5,0,-1])
        with self.assertRaisesRegex(ValueError,'source ADS camera'):
            neutral_profile(rig,[0,0,-8],ads_camera_gun=np.eye(3))

    def test_scales_and_lengths_follow_each_weapon(self):
        for scale in (16,38,64):
            for length in (.3,.8,1.5):
                rig=dict(units_per_metre=scale,reference_camera_gun=np.eye(4).tolist())
                expected=length*scale/16
                if expected>4.5:continue
                profile=neutral_profile(rig,[0,0,-length*scale],[0,0,0])
                self.assertAlmostEqual(profile['hip'][2],-expected,places=4)
                self.assertEqual(profile['hip'],profile['ads'])

    def test_source_camera_moves_hip_without_changing_ads(self):
        camera=np.eye(4);camera[1,3]=.1
        p=neutral_profile(dict(units_per_metre=16,reference_camera_gun=camera),[0,0,-16],[0,0,0])
        self.assertEqual(p['hip'],[-.1,0,-1])
        self.assertEqual(p['ads'],[0,0,-1])

    def test_missing_nonfinite_and_out_of_bounds_are_not_guessed(self):
        with self.assertRaises(KeyError):neutral_profile({},[0,0,-16],[0,0,0])
        for muzzle in ([0,0,1],[0,0,-100],[float('nan'),0,-16]):
            with self.assertRaises(ValueError):neutral_profile(dict(units_per_metre=16,reference_camera_gun=np.eye(4)),muzzle,[0,0,0])


if __name__=='__main__':unittest.main()
