import copy
import unittest
from atlas_budget import layout,native_layout

class AtlasBudgetTests(unittest.TestCase):
    def test_native_density_preserves_all_source_pixels(self):
        rows=[dict(key=str(i),size=list(size)) for i,size in enumerate([(2038,2033),(2048,2048),(1017,513),(64,128)])]
        width,height=native_layout(rows)
        self.assertGreater(width*height,2048**2)
        for i,r in enumerate(rows):
            x,y,w,h=r['rect']
            self.assertEqual([w,h],r['size'])
            self.assertLessEqual(x+w+4,width);self.assertLessEqual(y+h+4,height)
            for b in rows[i+1:]:
                bx,by,bw,bh=b['rect']
                self.assertTrue(x+w+8<=bx or bx+bw+8<=x or y+h+8<=by or by+bh+8<=y)

    def test_native_density_refuses_oversized_source(self):
        with self.assertRaisesRegex(ValueError,'refusing downsampling'):
            native_layout([dict(key='source',size=[8192,8192])])

    def test_2k_charts_keep_gutters_and_aspect(self):
        rows=[dict(key=str(i),size=list(size)) for i,size in enumerate([(2048,1024),(1024,2048),(700,700),(64,128),(2048,2048)])]
        original=copy.deepcopy(rows)
        self.assertEqual(layout(rows),(2048,2048))
        again=copy.deepcopy(original);layout(again);self.assertEqual(rows,again)
        for i,r in enumerate(rows):
            x,y,w,h=r['rect'];sw,sh=r['size']
            self.assertGreaterEqual(x,4);self.assertGreaterEqual(y,4)
            self.assertLessEqual(x+w+4,2048);self.assertLessEqual(y+h+4,2048)
            self.assertLess(abs(w/sw-h/sh),max(1/sw,1/sh))
            for b in rows[i+1:]:
                bx,by,bw,bh=b['rect']
                self.assertTrue(x+w+8<=bx or bx+bw+8<=x or y+h+8<=by or by+bh+8<=y)
