"""Sampler contracts for source forward decals and numerical glyphs."""
import copy
import json
from pathlib import Path
import tempfile
import unittest
from source_gear_pattern import body_view_adapter,mask_sampler


class SourceBodyViewTests(unittest.TestCase):
    def test_body_admission_preserves_aim_only_optics_and_reticle_exclusions(self):
        with tempfile.TemporaryDirectory() as temp:
            root=Path(temp);(root/'source').mkdir()
            regions=[dict(selector=0,selected_index=0,alternatives=[dict(position=0,entity='BODY')]),
                     dict(selector=17,selected_index=0,alternatives=[dict(position=0,entity='SIGHT')])]
            (root/'source/catalog.json').write_text(json.dumps(dict(items=[dict(
                entities=['BODY','SIGHT'],all_entities=['BODY','SIGHT'],art_regions=dict(regions=regions))])))
            chart=dict(entity='BODY');part=dict(render_stage='Transparents',
                source_part=dict(stage='Transparents',flags=0x4015))
            layer=dict(material='DECAL')
            evidence=body_view_adapter(root,chart,part,layer)
            self.assertIsNotNone(evidence)
            self.assertFalse(evidence['native_third_person_visibility_bitmap_verified'])
            aim=copy.deepcopy(part);aim['source_part']['flags']=0x4014
            self.assertIsNone(body_view_adapter(root,chart,aim,layer))
            self.assertIsNone(body_view_adapter(root,dict(entity='SIGHT'),part,layer))
            self.assertIsNone(body_view_adapter(root,chart,part,dict(layer,aim_anchor=dict(bone='sight'))))
            reticles=root/'source/reticle_materials/materials';reticles.mkdir(parents=True)
            (reticles/'materials.json').write_text(json.dumps([dict(material='DECAL')]))
            self.assertIsNone(body_view_adapter(root,chart,part,layer))
            (root/'source/catalog.json').unlink()
            self.assertIsNone(body_view_adapter(root,chart,part,layer))


class SourceMaskSamplerTests(unittest.TestCase):
    def fixture(self):
        sampler=dict(index=2,filter=21,address_u=1,address_v=3,mip_bias=-.5,
                     min_lod=0,max_lod=3.4028235e38,tag='source')
        stage=dict(samplers=[dict(index=0,filter=20),sampler,dict(index=3,filter=128)])
        vm=dict(bindings=[dict(kind='sampler',encoded_target=35,
                              expression=dict(op='sampler',index=2))])
        return stage,vm,dict(mips=[{}]*4)

    def test_source_binding_address_modes_and_native_mip_count(self):
        stage,vm,texture=self.fixture()
        wrap,lod,proof=mask_sampler(stage,vm,3,texture)
        self.assertEqual([True,False],wrap)
        self.assertEqual([-.5,0.,3.,1.],lod)
        self.assertEqual((3,2,4),(proof['shader_sampler'],proof['tfx_sampler_index'],proof['exported_mip_levels']))

    def test_single_mip_preserves_bias_but_clamps_level(self):
        stage,vm,texture=self.fixture()
        stage['samplers'][1]['filter']=20
        self.assertEqual([-.5,0.,0.,0.],mask_sampler(stage,vm,3,{})[1])

    def test_anisotropy_requires_original_limit_and_explicit_supported_path(self):
        stage,vm,texture=self.fixture();stage['samplers'][1]['filter']=85
        with self.assertRaises(ValueError):mask_sampler(stage,vm,3,texture,allow_anisotropic=True)
        stage['samplers'][1]['max_anisotropy']=4
        with self.assertRaises(ValueError):mask_sampler(stage,vm,3,texture)
        wrap,lod,proof=mask_sampler(stage,vm,3,texture,allow_anisotropic=True)
        self.assertEqual([-.5,0.,3.,1.],lod)
        self.assertEqual(4,proof['descriptor']['max_anisotropy'])

    def test_missing_ambiguous_and_unsupported_source_bindings_fail(self):
        for field,value in [('filter',128),('address_u',2),('address_v',4),
                            ('mip_bias',float('nan')),('min_lod',4),('max_lod',-1)]:
            stage,vm,texture=self.fixture();stage['samplers'][1][field]=value
            with self.subTest(field=field),self.assertRaises(ValueError):mask_sampler(stage,vm,3,texture)
        stage,vm,texture=self.fixture()
        for bindings in [[],vm['bindings']*2]:
            changed=copy.deepcopy(vm);changed['bindings']=bindings
            with self.assertRaises(ValueError):mask_sampler(stage,changed,3,texture)


if __name__=='__main__':unittest.main()
