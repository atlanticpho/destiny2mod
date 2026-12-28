import unittest
from bake_topology import corners

class BakeTopologyChecks(unittest.TestCase):
    def test_preserves_every_nonzero_corner_and_source(self):
        part=dict(vertex_indices=[10,20,30,40],positions=[[0,0,0],[1,0,0],[0,1,0],[2,0,0]],
                  triangles=[[10,20,30],[30,20,10],[10,20,40],[20,20,30]])
        selected,zero=corners(part)
        self.assertEqual(selected,[0,1,2,2,1,0])
        self.assertEqual(zero,[2,3])
        self.assertEqual(len(part['triangles']),4)
    def test_tiny_rasterizable_triangle_is_not_thresholded(self):
        part=dict(vertex_indices=[0,1,2],positions=[[0,0,0],[1e-12,0,0],[0,1e-12,0]],triangles=[[0,1,2]])
        self.assertEqual(corners(part),([0,1,2],[]))

if __name__=='__main__':unittest.main()
