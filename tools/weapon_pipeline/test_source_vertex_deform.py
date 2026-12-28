import copy
import unittest
from source_vertex_deform import displacement, map_mesh


class DeformationTests(unittest.TestCase):
    def test_source_axis_and_independent_clamps(self):
        cb=[[0,0,0,0],[0,.01,0,1],[1,.006,1,0],[-.02,0,0,1],[1,.007,1,0]]
        self.assertEqual(displacement([0,1,0,1],cb),[0,.006,0])
        self.assertEqual(displacement([1,0,0,1],cb),[0,-.007,0])
        self.assertAlmostEqual(displacement([1,1,0,1],cb)[1],-.001)
        self.assertEqual(displacement([0,0,1,1],cb),[0,0,0])

    def test_position_uv_seam_and_runtime_corner_order(self):
        # Same position, different UV/colour, shuffled source vertex order.
        part=dict(positions=[[0,0,0],[0,0,0],[1,0,0]],uv=[[0,0],[1,1],[.5,.5]],
                  colours=[[1,0,0,1],[0,1,0,1],[0,0,0,1]])
        bone=dict(pivot=[1,2,3],poly_mesh=dict(positions=[[0,0,0],[0,0,-38]],
                  uvs=[[0,0],[1,1],[.5,.5]],polys=[[[0,0,1],[1,0,2],[0,0,0]],[[0,0,0],[1,0,2],[0,0,1]]]))
        mesh=map_mesh(part,bone,38,[1,-1,0,1])
        self.assertEqual(mesh['colours'],[[0,1,0,1],[0,0,0,1],[1,0,0,1]])
        self.assertEqual(mesh['positions'],[[-1,2,-3],[-1,2,-41],[-1,2,-3]])
        wrong=copy.deepcopy(bone);wrong['poly_mesh']['positions'][0][0]=.1
        with self.assertRaisesRegex(ValueError,'no source'):map_mesh(part,wrong,38,[1,-1,0,1])

    def test_ambiguous_source_colour_rejected(self):
        part=dict(positions=[[0,0,0],[0,0,0]],uv=[[0,0],[0,0]],colours=[[1,0,0,1],[0,1,0,1]])
        bone=dict(poly_mesh=dict(positions=[[0,0,0]],uvs=[[0,0]],polys=[[[0,0,0]]*3]))
        with self.assertRaisesRegex(ValueError,'Ambiguous'):map_mesh(part,bone,38,[1,-1,0,1])

    def coincident_faces(self):
        positions=[[0,0,0],[1,0,0],[0,1,0]]*2
        part=dict(positions=positions,normals=[[0,0,1]]*6,uv=[[0,0],[1,0],[0,1]]*2,
            colours=[[1,0,0,1]]*3+[[0,1,0,1]]*3,
            vertex_indices=[8,9,10,18,19,20],triangles=[[8,9,10],[18,19,20]])
        bone=dict(poly_mesh=dict(positions=[[0,0,0],[0,0,-38],[38,0,0]]*2,
            normals=[[0,1,0]]*6,uvs=part['uv'],polys=[[[i,i,i]for i in range(3)],[[i,i,i]for i in range(3,6)]]))
        return part,bone

    def test_exact_topology_preserves_coincident_face_colours(self):
        part,bone=self.coincident_faces()
        mesh=map_mesh(part,bone,38,[1,-1,0,1])
        self.assertEqual(mesh['colours'],part['colours'])
        self.assertEqual(len(mesh['positions']),6)

    def test_changed_coincident_topology_is_not_guessed(self):
        part,bone=self.coincident_faces();bone['poly_mesh']['polys'].reverse()
        with self.assertRaisesRegex(ValueError,'Ambiguous'):map_mesh(part,bone,38,[1,-1,0,1])

    def test_coincident_colour_mapping_preserves_user_edits(self):
        part,bone=self.coincident_faces();bone['poly_mesh']['positions'][0][0]=.01
        before=copy.deepcopy(bone)
        with self.assertRaisesRegex(ValueError,'no source'):map_mesh(part,bone,38,[1,-1,0,1])
        self.assertEqual(before,bone)

    def test_changed_coincident_normal_is_not_guessed(self):
        part,bone=self.coincident_faces();bone['poly_mesh']['normals'][0]=[1,0,0]
        with self.assertRaisesRegex(ValueError,'no source'):map_mesh(part,bone,38,[1,-1,0,1])

if __name__=='__main__':unittest.main()
