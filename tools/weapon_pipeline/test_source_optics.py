import unittest
import numpy as np
from source_optics import uv_point
from shared_player_motion import holding_reference

class SourceOpticsTests(unittest.TestCase):
    def test_center_uses_uv_mapping_not_vertex_mean(self):
        part=dict(vertex_indices=[7,8,9],uv=[[0,0],[1,0],[0,1]],positions=[[2,3,4],[2,13,4],[2,3,24]],triangles=[[7,8,9]])
        np.testing.assert_allclose(uv_point(part,[.2,.4]),[2,5,12])
        with self.assertRaises(ValueError):uv_point(part,[1,1])
    def test_airborne_and_landing_have_their_own_neutral_boundary(self):
        self.assertEqual(0,holding_reference({'jump'}))
        self.assertEqual(1,holding_reference({'land_soft'}))
        self.assertEqual(0,holding_reference({'iron_sight_idle'}))
        self.assertIsNone(holding_reference({'ready'}))

if __name__=='__main__':unittest.main()
