import unittest
from convert import mesh_owners, normalized_weights, split_tiled_uv


class WeightedWeaponMeshTests(unittest.TestCase):
    def part(self):
        return dict(positions=[[0,0,0],[2,0,0],[0,2,0]],normals=[[0,0,1]]*3,
            uv=[[0,0],[2,0],[0,1]],vertex_indices=[0,1,2],triangles=[[0,1,2]],
            weights=[dict(indices=[0,1],values=[255,0]),dict(indices=[0,1],values=[0,255]),
                     dict(indices=[0,1],values=[127.5,127.5])])

    def test_uv_cut_interpolates_weights_instead_of_dropping_smaller_influence(self):
        part=self.part()
        self.assertIsNone(mesh_owners(part,{0,1}))
        result=split_tiled_uv(part,None)
        self.assertGreater(len(result['triangles']),1)
        weights=normalized_weights(result,{0,1})
        for position,row in zip(result['positions'],weights):
            self.assertAlmostEqual(1,sum(w for _,w in row))
            # Original barycentric interpolation: bone1 = x/2 + y/4.
            self.assertAlmostEqual(position[0]/2+position[1]/4,dict(row).get(1,0))

    def test_cross_bone_rigid_vertices_still_require_weighted_triangle(self):
        part=self.part();part['weights'][2]=dict(indices=[0],values=[255])
        self.assertIsNone(mesh_owners(part,{0,1}))
        part['weights']=[dict(indices=[0],values=[255]) for _ in range(3)]
        self.assertEqual([0,0,0],mesh_owners(part,{0,1}))

    def test_unknown_bone_and_invalid_weights_fail(self):
        part=self.part()
        with self.assertRaisesRegex(ValueError,'absent bone'):mesh_owners(part,{0})
        part['weights'][0]['values'][0]=254
        with self.assertRaisesRegex(ValueError,'normalization'):mesh_owners(part,{0,1})


if __name__=='__main__':unittest.main()
