"""Check packed material data against its baked source, ignoring preview alpha."""
import json
import unittest
from pathlib import Path
import numpy as np
from PIL import Image

ROOT=Path('E:/A1/weapons/mountaintop/converted')

class LabPbrTests(unittest.TestCase):
    def test_material_channels_match_source_and_nonemission_is_visible(self):
        tex=ROOT/'textures';uv=tex/'gun/uv'
        read=lambda path:np.asarray(Image.open(path).convert('RGBA'))
        color=read(uv/'mountaintop.png');s=read(uv/'mountaintop_s.png')
        rough=read(tex/'mountaintop_baked_rough.png')[...,0]
        metal=read(tex/'mountaintop_baked_metal.png')[...,0]
        mask=color[...,3]>127
        assembly=json.loads((ROOT/'assembly_report.json').read_text())
        layout=json.loads((ROOT/'atlas_layout.json').read_text())
        for x,y,w,h in [assembly['body_lights']['atlas_rect'],layout['entities']['80CF79CD']]:
            mask[y:y+h,x:x+w]=False
        np.testing.assert_array_equal(s[...,0][mask],255-rough[mask])
        np.testing.assert_array_equal(s[...,1][mask],np.where(metal[mask]>=128,255,10))
        self.assertGreater(len(np.unique(s[...,0][mask])),100)
        self.assertGreater((s[...,1][mask]==255).sum(),100000)
        self.assertGreater((s[...,1][mask]==10).sum(),100000)
        emission=read(uv/'mountaintop_emission.png')[...,:3].max(axis=2)
        self.assertTrue(np.all(s[...,3][emission==0]==255))
        self.assertTrue(np.any((s[...,3]>0)&(s[...,3]<255)))
        self.assertEqual((8192,4096,4),s.shape)

if __name__=='__main__':unittest.main(verbosity=2)
