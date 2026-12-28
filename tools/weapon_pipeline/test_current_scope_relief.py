"""The MC eye-relief adapter must preserve an authored optical ray."""
import unittest
import numpy as np
from scipy.spatial.transform import Rotation
from source_mounts import composed_ads_view


class ScopeReliefTest(unittest.TestCase):
    def test_tilted_scope_keeps_lateral_axis(self):
        reference=np.eye(4);reference[:3,:3]=Rotation.from_euler('xyz',[.1,.3,-.2]).as_matrix()
        aim=np.eye(4);aim[:3,:3]=Rotation.from_euler('xyz',[.01,-.0559,.02]).as_matrix()
        aim[:3,3]=[.306,-.00005,-.19357]
        eye=np.eye(4);eye[:3,3]=[-.0883,0,.19511]
        view,adjusted=composed_ads_view({'reference_camera_gun':reference},
            {'camera_gun':aim,'mc_preserve_actor_eye_relief':True},eye)
        original=aim@eye;actual=reference@view
        self.assertAlmostEqual(actual[0,3],0,places=12)
        np.testing.assert_allclose(actual[:3,:3],original[:3,:3],atol=1e-12)
        np.testing.assert_allclose(np.cross(actual[:3,3]-original[:3,3],original[:3,0]),0,atol=1e-12)
        # A point on the source optical ray remains at the centre of the eye.
        point=original@np.array([.5,0,0,1])
        np.testing.assert_allclose((np.linalg.inv(actual)@point)[1:3],0,atol=1e-12)

    def test_legacy_eye_is_unchanged(self):
        aim=np.eye(4);aim[:3,3]=[.3,.1,.2]
        eye=np.eye(4);eye[:3,3]=[-.1,0,.2]
        view,_=composed_ads_view({'reference_camera_gun':np.eye(4)},{'camera_gun':aim},eye)
        np.testing.assert_allclose(view,aim@eye)


if __name__=='__main__':unittest.main()
