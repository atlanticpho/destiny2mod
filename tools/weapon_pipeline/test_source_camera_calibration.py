import math,unittest
from source_camera_calibration import horizontal_from_aperture
from source_camera import apply

class ReferenceProjectionTests(unittest.TestCase):
    def test_uniform_scale_cancels_and_reference_fraction_matches(self):
        points=[[.4,0,-.03],[.4,0,.03]];fraction=.66
        angle=horizontal_from_aperture(points,fraction)
        self.assertAlmostEqual(angle,horizontal_from_aperture([[v*38 for v in p] for p in points],fraction))
        actual=(.03/.4-(-.03/.4))/2/(math.tan(math.radians(angle)/2)/(16/9))
        self.assertAlmostEqual(actual,fraction)
    def test_authored_fov_and_world_zoom_are_not_replaced(self):
        calibration=dict(method='source_mesh_reference_image',ads_horizontal_degrees=15,native_formula_recovered=False)
        for angle in (None,72):
            result=apply({'iron_zoom':2},dict(ads_fov_degrees=angle,hip_fov_degrees=None,
                mc_projection_calibration=calibration,fov_axis='horizontal_16_9',
                first_person_zoom_curve={'samples':[i/1000 for i in range(1001)]}))
            self.assertEqual(result['iron_zoom'],2)
            self.assertEqual(result['native_hand_fov']['ads_fov_degrees'],angle)
            self.assertEqual('mc_projection_calibration' in result['native_hand_fov'],angle is None)
    def test_invalid_reference_cannot_generate_a_lens(self):
        for points,fraction in (([[0,0,0]],.5),([[1,0,1],[1,0,-1]],0),([[1,0,float('nan')]],.5)):
            with self.assertRaises(ValueError):horizontal_from_aperture(points,fraction)

if __name__=='__main__':unittest.main()
