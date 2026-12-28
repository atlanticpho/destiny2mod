"""Transition boundaries must agree, not merely round-trip to the same bad input."""
import json
import unittest
from pathlib import Path
import numpy as np
from export_animations import transform
from complete_mountaintop_motion import SHARED, control_matrices

ROOT=Path('E:/A1/weapons/mountaintop')
DECODED=ROOT/'animation_research/decoded'


def camera_relative(pose,index):
    return np.linalg.inv(transform(pose[2,:4],pose[2,4:7],pose[2,7]))@transform(
        pose[index,:4],pose[index,4:7],pose[index,7])


class SharedHoldingTests(unittest.TestCase):
    def test_original_sprint_loop_moves_and_matches_entry(self):
        data=np.load(DECODED/'80A8A111.npz');poses=data['object_poses']
        # Exit is authored from a different phase and uses runtime crossfade.
        for tag,frame in [('80A8A112',-1)]:
            boundary=np.load(DECODED/(tag+'.npz'))['object_poses'][frame]
            for bone in [21,22,23,24,72]:
                np.testing.assert_allclose(camera_relative(poses[0],bone),
                    camera_relative(boundary,bone),atol=.0001,rtol=0)
        np.testing.assert_allclose(poses[0],poses[-1],atol=1e-6,rtol=0)
        gun=np.asarray([camera_relative(p,72)[:3,3]*38 for p in poses])
        self.assertGreater(np.ptp(gun,axis=0).max(),3.)
        for i in range(1,len(poses)):
            original=data['shared_original_controls'][:,:73];result=data['controls'][:,:73]
            np.testing.assert_allclose(np.linalg.inv(control_matrices(original[i-1]))@control_matrices(original[i]),
                np.linalg.inv(control_matrices(result[i-1]))@control_matrices(result[i]),atol=4e-6,rtol=0)

    def test_idle_boundaries_match_original_reload_hold(self):
        baseline=np.load(DECODED/'80A8A126.npz')['object_poses'][0]
        boundaries={'80A8A10B':[0,-1],'80A8A0F5':[0,-1],
                    '80A8A0FA':[-1],'80A8A0EA':[0], '80A8A112':[0],
                    '80A8A0F1':[-1],'80A8A10F':[-1]}
        for tag,frames in boundaries.items():
            poses=np.load(DECODED/(tag+'.npz'))['object_poses']
            for frame in frames:
                for bone in [21,22,23,24,72]:
                    with self.subTest(tag=tag,frame=frame,bone=bone):
                        expected=camera_relative(baseline,bone)
                        actual=camera_relative(poses[frame],bone)
                        self.assertLess(np.linalg.norm((actual[:3,3]-expected[:3,3])*38),.012)
                        np.testing.assert_allclose(actual[:3,:3],expected[:3,:3],atol=.001,rtol=0)

    def test_all_native_control_deltas_survive_retarget(self):
        for tag in SHARED:
            data=np.load(DECODED/(tag+'.npz'))
            original=data['shared_original_controls'][:,:73]
            result=data['controls'][:,:73]
            for i in range(1,len(result)):
                before=np.linalg.inv(control_matrices(original[i-1]))@control_matrices(original[i])
                after=np.linalg.inv(control_matrices(result[i-1]))@control_matrices(result[i])
                np.testing.assert_allclose(after,before,atol=4e-6,rtol=0,err_msg=f'{tag} sample {i}')

    def test_shoulder_mount_stays_parented_to_contact_controller(self):
        geo=json.loads((ROOT/'converted/geo_models/gun/mountaintop_geo.json').read_text())
        bones={b['name']:b for b in geo['minecraft:geometry'][0]['bones']}
        for side in ['left','right']:
            shoulder=bones[side+'hand_pos'];contact=bones[side+'hand']
            self.assertEqual(side+'hand',shoulder['parent'])
            self.assertNotEqual(contact['pivot'],shoulder['pivot'])
            self.assertEqual([4,12,4],shoulder['cubes'][0]['size'])

    def test_jump_and_ads_have_the_reload_holding_basis(self):
        base=np.load(DECODED/'80A8A126.npz')['object_poses'][0]
        for tag in ['80A8A116','80A8A0EB']:
            data=np.load(DECODED/(tag+'.npz'))
            for bone in [21,22,23,24,72,73]:
                np.testing.assert_allclose(camera_relative(data['object_poses'][0],bone),
                    camera_relative(base,bone),atol=2e-5,rtol=0,err_msg=tag)
            # Changing a basis must not erase the original jump's movement.
            original=data['shared_original_controls']
            count=data['controls'].shape[1] if tag=='80A8A116' else 73
            for i in range(1,len(original)):
                before=np.linalg.inv(control_matrices(original[i-1,:count]))@control_matrices(original[i,:count])
                after=np.linalg.inv(control_matrices(data['controls'][i-1,:count]))@control_matrices(data['controls'][i,:count])
                np.testing.assert_allclose(after,before,atol=4e-6,rtol=0)


if __name__=='__main__':unittest.main(verbosity=2)
