import copy
import tempfile
import unittest
from pathlib import Path
from PIL import Image
from shared_textures import import_texture,install_references
from reticle_resources import convert
from source_motion import write,read


class SharedTextureTests(unittest.TestCase):
    def setUp(self):
        self.tmp=tempfile.TemporaryDirectory();self.root=Path(self.tmp.name);self.shared=self.root/'shared'
        self.a=self.root/'weapon_a.png';self.b=self.root/'different_source_hash.png'
        image=Image.new('RGBA',(16,8),(25,50,100,170));image.save(self.a,compress_level=0);image.save(self.b,compress_level=9)
    def tearDown(self):self.tmp.cleanup()

    def test_equal_pixels_with_different_names_and_compression_share_one_file(self):
        self.assertNotEqual(self.a.read_bytes(),self.b.read_bytes())
        a=import_texture(self.a,self.shared);b=import_texture(self.b,self.shared)
        self.assertEqual(a,b);self.assertEqual(1,len(list(self.shared.rglob('*.png'))))
        install_references([a,b],self.shared,self.root/'installed')
        install_references([b],self.shared,self.root/'installed')
        self.assertEqual(1,len(list((self.root/'installed').rglob('*.png'))))

    def test_dimensions_and_alpha_are_part_of_identity(self):
        a=import_texture(self.a,self.shared)
        Image.new('RGBA',(8,16),(25,50,100,170)).save(self.b)
        self.assertNotEqual(a['texture'],import_texture(self.b,self.shared)['texture'])
        Image.new('RGBA',(16,8),(25,50,100,171)).save(self.b)
        self.assertNotEqual(a['texture'],import_texture(self.b,self.shared)['texture'])

    def test_corrupt_shared_asset_is_not_silently_reused(self):
        a=import_texture(self.a,self.shared);Image.new('RGBA',(16,8)).save(self.shared/a['asset'])
        with self.assertRaisesRegex(ValueError,'Corrupt'):import_texture(self.a,self.shared)

    def test_two_consumers_keep_uv_and_source_slots_without_guessing_hud_state(self):
        source=dict(schema=1,inventory_hash=123,pattern='SOURCE',ownership='inventory -> entity -> mesh Reticle range -> material stage/texture slot',
            parts=[dict(render_stage='Reticle',uv=[[.25,.75]],textures=[dict(file=str(self.a),tag='SOURCE_A',source_sha256='A',dimension='D2',srgb=False,stage='Pixel',slot=6)])])
        write(self.root/'a.json',source);a=convert(self.root/'a.json',self.root/'out_a.json',self.shared)
        source['inventory_hash']=456;source['parts'][0]['uv']=[[.5,.25]];source['parts'][0]['textures'][0].update(file=str(self.b),tag='SOURCE_B',slot=9)
        write(self.root/'b.json',source);b=convert(self.root/'b.json',self.root/'out_b.json',self.shared)
        self.assertEqual(a['surfaces'][0]['textures'][0]['texture'],b['surfaces'][0]['textures'][0]['texture'])
        self.assertNotEqual(a['surfaces'][0]['uv'],b['surfaces'][0]['uv'])
        self.assertEqual(9,b['surfaces'][0]['textures'][0]['slot']);self.assertFalse(b['runtime_ready'])
        self.assertEqual({'hip','sprint','ads'},set(b['states']))
        self.assertTrue(all(s['status']=='unresolved' for s in b['states'].values()))
        fragments=read(self.root/'reticles.mc_materials.json')
        self.assertFalse(fragments['placement_ready'])
        self.assertEqual([],fragments['materials'])


if __name__=='__main__':unittest.main()
