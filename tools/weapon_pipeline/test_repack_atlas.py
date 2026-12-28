import json
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest
from PIL import Image
from source_motion import write
from repack_installed_atlas import repack,remap_lens
from source_plates import plate

class RepackTests(unittest.TestCase):
    def test_native_lens_coordinates_survive_atlas_repack(self):
        def geo(uv):return {'minecraft:geometry':[dict(bones=[dict(name='glass',poly_mesh=dict(uvs=uv))])]}
        old=[[.2,.3],[.4,.3],[.2,.7],[.4,.7]]
        new=[[.5,.1],[.6,.1],[.5,.3],[.6,.3]]
        layer=dict(bones=['glass'],uv_transform=[4,-4,-.3,2])
        mapped=remap_lens(dict(layers=[layer]),geo(old),geo(new))['layers'][0]['uv_transform']
        for a,b in zip(old,new):
            for axis in range(2):self.assertAlmostEqual(a[axis]*layer['uv_transform'][axis]+layer['uv_transform'][axis+2],b[axis]*mapped[axis]+mapped[axis+2],places=6)

    def test_uv_and_packed_channels_follow_same_chart(self):
        with TemporaryDirectory() as tmp:
            root=Path(tmp);resources=root/'pack';tex=resources/'assets/g/textures/gun';tex.mkdir(parents=True)
            Image.new('RGBA',(4096,4096),(100,150,200,255)).save(tex/'gun.png')
            Image.new('RGBA',(4096,4096),(120,255,0,255)).save(tex/'gun_s.png')
            display=resources/'display.json';write(display,dict(texture='g:gun/gun',model='g:gun'))
            mesh=dict(normalized_uvs=True,positions=[[0,0,0],[1,0,0],[0,1,0]],
                uvs=[[.25,.25],[.5,.25],[.25,.5]],polys=[[[0,0,0],[1,0,1],[2,0,2]]])
            write(resources/'assets/g/geo_models/gun.json',{'minecraft:geometry':[dict(description={},bones=[dict(name='mesh',poly_mesh=mesh)])]})
            result=repack(resources,display,root/'out')
            doc=json.loads((root/'out/resources/assets/g/geo_models/gun.json').read_text())
            uv=doc['minecraft:geometry'][0]['bones'][0]['poly_mesh']['uvs']
            center=[sum(v[a] for v in uv)/3 for a in (0,1)]
            point=(int(center[0]*2048),int((1-center[1])*2048))
            with Image.open(root/'out/resources/assets/g/textures/gun/gun.png') as im:
                self.assertEqual(im.size,(2048,2048));self.assertEqual(im.getpixel(point),(100,150,200,255))
            with Image.open(root/'out/resources/assets/g/textures/gun/gun_s.png') as im:
                self.assertEqual(im.getpixel(point),(120,255,0,255))
            self.assertTrue((root/'out/before/assets/g/geo_models/gun.json').exists())
            self.assertEqual(result['charts'],1)

    def test_forward_only_has_no_opaque_coverage_but_missing_opaque_fails(self):
        with TemporaryDirectory() as tmp:
            root=Path(tmp);(root/'textures').mkdir()
            Image.new('RGBA',(32,16),(255,0,0,255)).save(root/'textures/TEX.png')
            part=dict(render_stage='Transparents',textures=[dict(hash='TEX')])
            with plate(root,'entity','albedo',[part]) as im:
                self.assertEqual(im.size,(32,16));self.assertEqual(im.getbbox(),None)
            with self.assertRaisesRegex(ValueError,'opaque'):plate(root,'entity','albedo',[dict(part,render_stage='GBuffer')])
