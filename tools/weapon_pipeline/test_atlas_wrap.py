import math
import unittest

from convert import split_tiled_uv


class AtlasWrapTests(unittest.TestCase):
    def triangle(self, uvs):
        return dict(uv=uvs,positions=[[0,0,0],[2,0,0],[0,2,0]],
                    normals=[[0,0,1]]*3,vertex_indices=[0,1,2],triangles=[[0,1,2]])

    def test_border_cut_preserves_area_winding_and_seam(self):
        result=split_tiled_uv(self.triangle([[.75,.2],[1.25,.2],[.75,.8]]),[4]*3)
        area=0
        for triangle in result['triangles']:
            a,b,c=[result['positions'][i] for i in triangle]
            area+=((b[0]-a[0])*(c[1]-a[1])-(b[1]-a[1])*(c[0]-a[0]))/2
        self.assertAlmostEqual(area,2)
        self.assertEqual(len(result['triangles']),3)
        self.assertTrue(all(0<=v<=1 for uv in result['uv'] for v in uv))
        self.assertTrue(all(w['indices']==[4] for w in result['weights']))
        seam=[uv[0] for pos,uv in zip(result['positions'],result['uv']) if math.isclose(pos[0],1)]
        self.assertIn(0,seam)
        self.assertIn(1,seam)

    def test_negative_tile_and_already_normalized(self):
        part=self.triangle([[.1,.2],[.7,.2],[.1,.8]])
        self.assertIs(split_tiled_uv(part,[0]*3),part)
        shifted=self.triangle([[-.9,.2],[-.3,.2],[-.9,.8]])
        result=split_tiled_uv(shifted,[0]*3)
        self.assertEqual(result['positions'],part['positions'])
        for a,b in zip(result['uv'],part['uv']):
            for x,y in zip(a,b):self.assertAlmostEqual(x,y)

    def test_cross_bone_triangle_remains_unsupported(self):
        with self.assertRaisesRegex(ValueError,'crosses rigid bones'):
            split_tiled_uv(self.triangle([[.75,.2],[1.25,.2],[.75,.8]]),[0,1,0])


if __name__=='__main__':unittest.main()
