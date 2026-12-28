import copy
import tempfile
import unittest
from pathlib import Path
from PIL import Image
from source_motion import read,write,sha
from shared_textures import import_texture
from reticle_pack import build,targets,read_pack_json


class ReticlePackTests(unittest.TestCase):
    def setUp(self):
        self.temp=tempfile.TemporaryDirectory();self.root=Path(self.temp.name)
        self.resources=self.root/'resources';self.shared=self.root/'shared';self.converted=self.root/'converted'
        write(self.resources/'pack.mcmeta',dict(pack=dict(pack_format=34,description='fixture')))
        write(self.resources/'assets/fixture/index/guns/custom.json',dict(data='fixture:custom',display='fixture:custom'))
        write(self.resources/'data/fixture/data/guns/custom.json',dict(source_inventory_hash=123))
        self.base=dict(model='fixture:gun/custom',animation='fixture:original',sounds={'shoot':'fixture:shot'},
            crosshairs=dict(hip={'hide':True},sprint={'layers':[]},ads={'hide':True}))
        self.display=self.resources/'assets/fixture/display/guns/custom.json';write(self.display,self.base)
        png=self.root/'mask.png';Image.new('RGBA',(4,4),'white').save(png)
        self.ref=import_texture(png,self.shared)
        self.doc=dict(schema=1,inventory_hash=123,mc_projection_ready=True,
            display_fragment=dict(crosshairs=dict(ads=dict(layers=[dict(texture=self.ref['texture'],texture_size=[4,4])]))))
        self.manifest=dict(inventory_hash=123,mc_projection_ready=True,surfaces=[dict(textures=[self.ref])])
        self.save();self.output=self.root/'pack'

    def save(self):
        write(self.converted/'reticles.mc_display.json',self.doc)
        self.manifest['mc_projected_display_sha256']=sha((self.converted/'reticles.mc_display.json').read_bytes())
        write(self.converted/'reticles.json',self.manifest)

    def tearDown(self):self.temp.cleanup()

    def test_matches_source_inventory_preserves_display_and_deduplicates(self):
        self.doc['display_fragment']['crosshairs']['ads']['layers']*=2;self.save()
        report=build(self.converted,self.resources,self.shared,self.output)
        result=read(self.output/self.display.relative_to(self.resources))
        self.assertEqual(self.base,read(self.display))
        for key in ('model','animation','sounds'):self.assertEqual(self.base[key],result[key])
        for key in ('hip','sprint'):self.assertEqual(self.base['crosshairs'][key],result['crosshairs'][key])
        self.assertEqual(2,len(result['crosshairs']['ads']['layers']))
        self.assertEqual(1,len(list(self.output.rglob('*.png'))));self.assertEqual(1,report['unique_textures'])
        with self.assertRaisesRegex(ValueError,'already exists'):build(self.converted,self.resources,self.shared,self.output)

    def test_rejects_stale_fragment_without_creating_output(self):
        self.doc['display_fragment']['crosshairs']['ads']['layers'][0]['texture_size']=[16,16]
        write(self.converted/'reticles.mc_display.json',self.doc)
        with self.assertRaisesRegex(ValueError,'digest'):build(self.converted,self.resources,self.shared,self.output)
        self.assertFalse(self.output.exists())

    def test_flow_auxiliary_texture_is_verified_and_installed_once(self):
        path=self.root/'noise.png';Image.new('RGBA',(8,2),'gray').save(path)
        noise=import_texture(path,self.shared)
        self.manifest['surfaces'][0]['textures'].append(noise)
        layer=self.doc['display_fragment']['crosshairs']['ads']['layers'][0]
        layer['native_material']=dict(program='d2_reticle_rgb_flow_v1',flow_texture=noise['texture'])
        self.doc['display_fragment']['crosshairs']['ads']['layers']*=2;self.save()
        report=build(self.converted,self.resources,self.shared,self.output)
        self.assertEqual(2,report['unique_textures']);self.assertTrue((self.output/noise['asset']).exists())
        noise['width']=4;self.save()
        with self.assertRaisesRegex(ValueError,'dimensions mismatch'):
            build(self.converted,self.resources,self.shared,self.root/'invalid')
        self.assertFalse((self.root/'invalid').exists())

    def test_wrong_inventory_or_missing_target_is_not_matched_by_name(self):
        self.doc['inventory_hash']=456;self.save()
        with self.assertRaisesRegex(ValueError,'identity mismatch'):build(self.converted,self.resources,self.shared,self.output)
        self.manifest['inventory_hash']=456;self.save()
        with self.assertRaisesRegex(ValueError,'No installed'):build(self.converted,self.resources,self.shared,self.output)
        self.assertFalse(self.output.exists())

    def test_conflicting_identity_and_shared_display_are_rejected(self):
        data=self.resources/'assets/fixture/data/guns/custom.json';write(data,dict(source_inventory_hash=456))
        with self.assertRaisesRegex(ValueError,'identity conflicts'):targets(self.resources,123)
        write(data,dict(source_inventory_hash=123))
        write(self.resources/'assets/fixture/index/guns/other.json',dict(data='fixture:other',display='fixture:custom'))
        with self.assertRaisesRegex(ValueError,'shared by different'):targets(self.resources,123)

    def test_corrupt_texture_prevents_output(self):
        Image.new('RGBA',(4,4),'black').save(self.shared/self.ref['asset'])
        with self.assertRaisesRegex(ValueError,'identity changed'):build(self.converted,self.resources,self.shared,self.output)
        self.assertFalse(self.output.exists())

    def test_source_readiness_and_path_escape_rejected(self):
        self.doc['mc_projection_ready']=False;self.save()
        with self.assertRaisesRegex(ValueError,'incomplete'):build(self.converted,self.resources,self.shared,self.output)
        self.doc['mc_projection_ready']=True;self.save()
        write(self.resources/'assets/fixture/index/guns/custom.json',dict(data='fixture:custom',display='fixture:../escape'))
        with self.assertRaisesRegex(ValueError,'resource path'):build(self.converted,self.resources,self.shared,self.output)
        self.assertFalse(self.output.exists())

    def test_commented_gson_pack_preserves_strings(self):
        path=self.root/'comments.json'
        expected=dict(url='https://test/a/*b*/',quote='say "//hello"')
        import json
        path.write_text('// comment\n/* block */'+json.dumps(expected),encoding='utf-8')
        self.assertEqual(expected,read_pack_json(path))


if __name__=='__main__':unittest.main()
