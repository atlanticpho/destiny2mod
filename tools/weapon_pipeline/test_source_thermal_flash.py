import os
import tempfile
import unittest
from pathlib import Path
import numpy as np
from source_motion import read,write
from particle_curves import decode
from source_thermal_flash import parameters,sample


class ThermalSourceTests(unittest.TestCase):
    @unittest.skipUnless(os.environ.get('D2_EFFECT_SOURCE_ROOT'),'Set D2_EFFECT_SOURCE_ROOT for source-data integration')
    def test_modulated_source_keeps_separate_colour_uv_and_atlas(self):
        import copy
        root=Path(os.environ['D2_EFFECT_SOURCE_ROOT'])/'source/fire_effects'
        mat=next(m for m in read(root/'materials/materials.json') if m['material']=='80CFB384')
        with tempfile.TemporaryDirectory() as shared:
            params,mask=parameters(mat,'modulated',shared)
            self.assertEqual('80D89DE1',mask['tag']);self.assertEqual(4,params['tile_count'])
            self.assertEqual([1,.25],params['tile_scale']);self.assertEqual(.8,params['axial_offset'])
            self.assertTrue(params['palette_input_srgb']);self.assertNotIn('palette',params)
            bad=copy.deepcopy(mat);bad['stages']['Pixel']['tile_inputs']['2']['tag']='wrong'
            with self.assertRaisesRegex(ValueError,'atlas routing'):parameters(bad,'modulated',shared)
        program=decode((root/'raw/80CFB37C.bin').read_bytes())
        for aim in (0,.5,1):
            a=np.asarray(sample(program,aim,123,'modulated',1)['samples'])
            self.assertEqual((64,22),a.shape)
            # Independent VS/PS field expectations from the source program.
            np.testing.assert_allclose(a[0,[1,6,7,9,11,12]],[.1200000066,3.18049897,1.75,.359426261,2.66848249,.558293634],atol=1e-6)
            np.testing.assert_allclose(a[:,18:],np.tile([1,.43756162,0,.283726253],(64,1)),atol=1e-6)
            self.assertGreater(a[-1,6],a[0,6]);self.assertLess(a[-1,7],.00002)

    @unittest.skipUnless(os.environ.get('D2_EFFECT_SOURCE_ROOT'),'Set D2_EFFECT_SOURCE_ROOT for source-data integration')
    def test_remote_source_colour_evolves_and_uses_material_opacity(self):
        import source_additive_flash as additive
        root=Path(os.environ['D2_EFFECT_SOURCE_ROOT'])/'source/fire_effects'
        mat=next(m for m in read(root/'materials/materials.json') if m['material']=='80CFB365')
        opacity,gamma=additive.parameters(mat,'remote_colour')
        self.assertEqual((1,2.2),(opacity,gamma))
        a=np.asarray(additive.sample(decode((root/'raw/80CFB35C.bin').read_bytes()),0,123,'remote_colour',opacity,1)['samples'])
        self.assertEqual((64,12),a.shape)
        self.assertLess(a[0,3],a[0,5]);self.assertGreater(a[-1,3],a[-1,5])
        self.assertGreater(a[-1,1],a[0,1]);self.assertLess(a[-1,6],a[0,6])
        np.testing.assert_array_equal(a[:,7],1)

    @unittest.skipUnless(os.environ.get('D2_EFFECT_SOURCE_ROOT'),'Set D2_EFFECT_SOURCE_ROOT for source-data integration')
    def test_source_flame_is_warm_and_keeps_atlas_and_palette_routing(self):
        root=Path(os.environ['D2_EFFECT_SOURCE_ROOT'])/'source/fire_effects'
        materials={m['material']:m for m in read(root/'materials/materials.json')}
        with tempfile.TemporaryDirectory() as shared:
            for mat,program,layout in [('80CFB317','80CFB316','colour'),('80CFB32D','80CFB328','palette')]:
                params,mask=parameters(materials[mat],layout,shared)
                self.assertEqual('80D89A60',mask['tag']);self.assertEqual(3,params['tile_count'])
                self.assertEqual([.5,.5],params['tile_scale']);self.assertEqual([.5,.25],params['tile_offset'])
                self.assertEqual(.58,params['axial_offset'])
                if layout=='palette':
                    self.assertNotEqual(params['palette']['texture'],params['palette_input']['texture'])
                    self.assertTrue(params['palette_srgb'])
                for aim in (0,1):
                    track=sample(decode((root/'raw'/f'{program}.bin').read_bytes()),aim,123,layout,1)
                    a=np.asarray(track['samples'])
                    self.assertEqual((64,18),a.shape);self.assertTrue(np.all(np.diff(a[:,0])>0))
                    np.testing.assert_array_equal(a[:,15:],0)
                    self.assertGreater(a[0,3],a[0,4]);self.assertGreater(a[0,4],a[0,5])
                    self.assertGreater(np.max(a[:,1]*a[:,11]),.05)

    @unittest.skipUnless(os.environ.get('D2_EFFECT_SOURCE_ROOT'),'Set D2_EFFECT_SOURCE_ROOT for source-data integration')
    def test_source_local_transform_is_preserved_for_both_views(self):
        root=Path(os.environ['D2_EFFECT_SOURCE_ROOT'])
        from particle_curves import Machine
        for tag,layout in [('80CFB31B','near_colour'),('80CFB346','colour')]:
            program=decode((root/f'source/fire_effects/raw/{tag}.bin').read_bytes())
            self.assertEqual(1,program['birth_transform']);self.assertEqual(0,program['render_transform'])
            with self.assertRaisesRegex(ValueError,'Missing particle transform 0'):
                Machine(program,{},123).stage(1)
            for aim in (0,1):
                track=sample(program,aim,123,layout,1)
                np.testing.assert_allclose(np.asarray(track['samples'])[:,15:],np.tile([-.3,0,0],(64,1)),atol=1e-7)

    def test_coverage_accounts_for_unknown_names_without_filtering(self):
        from source_effect_coverage import build
        from decode_action_selectors import fnv
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp)
            write(root/'converted/source_fire_effects.json',dict(component='source',nodes=[
                dict(group='group',index=0,name_hash=fnv('1st'),parent=-1,start=0),
                dict(group='work',index=3,name_hash='12345678',parent=0,start=0,particles=['80801234'])]))
            result=build(root)
            self.assertEqual({'converted':0,'missing':1,'excluded':0},result['by_view']['first'])
            self.assertEqual(3,result['nodes'][0]['node'])
            self.assertIn('decode_error',result['nodes'][0]['resources'][0])

if __name__=='__main__':unittest.main()
