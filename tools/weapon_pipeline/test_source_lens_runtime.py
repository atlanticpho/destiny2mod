import unittest
from source_lens_runtime import source_uv_transform


class LensUvTests(unittest.TestCase):
    def test_source_coordinates_survive_resolution_and_nonuniform_chart_resize(self):
        # Independent forward packing, as used for mesh/texture baking. Check
        # corners and interior samples; the old inverse only handled 1:1 tiles.
        for aw,ah,w,h in [(4096,4096,1200,900),(2048,2048,600,450),(2048,1024,381,217)]:
            plan=dict(width=aw,height=ah)
            chart=dict(rect=[48,64,w,h],crop=[200,300,1200,900],plate_size=[4096,2048])
            t=source_uv_transform(plan,chart)
            for a,b in [(0,0),(1,0),(0,1),(1,1),(.23,.79),(.5,.5)]:
                atlas=[(48+a*w)/aw,1-(64+(1-b)*h)/ah]
                expected=[(200+a*1200)/4096,1-(300+b*900)/2048]
                actual=[atlas[i]*t[i]+t[i+2] for i in (0,1)]
                for got,want in zip(actual,expected):self.assertAlmostEqual(got,want,places=12)

    def test_rejects_degenerate_chart(self):
        with self.assertRaisesRegex(ValueError,'dimensions'):
            source_uv_transform(dict(width=2048,height=2048),dict(rect=[0,0,0,10],crop=[0,0,20,20],plate_size=[32,32]))


if __name__=='__main__':unittest.main()
