import json
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch
import numpy as np
from PIL import Image
from reticle_material import decode,evaluate
from source_shell_emission import compile_emission
from source_common_emission import build
from source_dye_materials import plate_chart


class CommonEmissionTest(unittest.TestCase):
    def test_plate_scalar_alpha_does_not_erase_emission_channel(self):
        pixels=np.zeros((8,8,4),np.uint8);pixels[:,:,0]=255;pixels[:,:,1]=128;pixels[:,:,2]=204
        chart=dict(crop=[0,0,8,8],plate_size=[8,8],rect=[0,0,3,3])
        for size in ((8,8),(4,4)):
            result=np.array(plate_chart(Image.fromarray(pixels).resize(size,Image.Resampling.NEAREST),chart))
            self.assertTrue(np.all(result==[255,128,204,0]))

    def test_source_less_than_stack_order(self):
        vm=decode(dict(tfx_bytecode=[66,0,66,1,10,82,0],tfx_constants=[[0,2,3,-1],[1,2,1,0]]))
        self.assertEqual('decoded',vm['status'])
        self.assertEqual([1,0,0,1],evaluate(vm['outputs']['0']['expression'],{}))

    def test_known_emission_closure_does_not_require_unrelated_global(self):
        # A global scene output coexists with an independent ADS-controlled E.
        stage=dict(bytecode=[93,124,82,15,92,121,253,73,138,82,16],cbuffer=[[1]*4]*18,tfx_constants=[])
        with patch('source_shell_emission.load',return_value=[]):
            binding,gap=compile_emission(Path('.'),stage,dict(cb_index=16,multiplier_cb_index=17))
        self.assertIsNone(gap)
        self.assertEqual([.7]*4,evaluate(binding['expression'],{'79FD498A':[.7]*4}))

    def test_unknown_emission_leaf_is_not_forgiven(self):
        stage=dict(bytecode=[92,144,222,58,36,82,16],cbuffer=[[1]*4]*18,tfx_constants=[])
        with patch('source_shell_emission.load',return_value=[]):
            binding,gap=compile_emission(Path('.'),stage,dict(cb_index=16))
        self.assertIsNone(binding)
        self.assertIn('90DE3A24',gap)

    def test_live_mask_matches_source_power_and_static_fallback_keeps_alpha(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);dest=root/'out';dest.mkdir();shared=root/'shared';(shared/'assets/test').mkdir(parents=True)
            (root/'source/materials').mkdir(parents=True);(root/'converted').mkdir()
            (root/'source/materials/materials.json').write_text(json.dumps([dict(material='M',stages={'Pixel':{}})]))
            rgba=np.full((8,8,4),255,np.uint8);rgba[:,:,:3]=64
            for suffix in ('','_s','_i','_emission','_dye_base'):Image.fromarray(rgba).save(dest/('gun'+suffix+'.png'))
            gs=np.zeros((8,8,4),np.uint8);gs[:,:,0]=255;gs[:,:,2]=128
            Image.fromarray(gs).save(shared/'assets/test/gstack.png')
            chart=dict(material='M',source_program='PS',rect=[2,2,4,4],recipe={'emission':{}},
                       emission=dict(kind='fixed',dynamic=True,mask_power=2),triangles=[[2,2,6,2,2,6,0,0,1,0,0,1,0],[6,2,6,6,2,6,1,0,1,1,0,1,0]])
            manifest=dict(charts=[chart],inputs={'gstack':'test:gstack.png'},gutter=0)
            expression=dict(op='constant',value=[.02,2.,1.,0])
            binding=dict(expression=expression,source_cb_slot=16,source_tfx_sha256='TFX',providers=[])
            with patch('source_common_emission.compile_emission',return_value=(binding,None)):
                report=build(root,'gun',manifest,shared,dest)
                before={p.name:p.read_bytes() for p in dest.iterdir()}
                build(root,'gun',manifest,shared,dest)
            self.assertEqual(before,{p.name:p.read_bytes() for p in dest.iterdir()})
            mask=np.array(Image.open(dest/'gun_view.png'));raw=np.array(Image.open(dest/'gun_shell_raw.png'))
            self.assertEqual(16,report['charts'][0]['nonzero_emission_mask_pixels'])
            value=(int(mask[3,3,2])*256+int(raw[3,3,3]))/65535
            self.assertAlmostEqual(((128/255-.156862751)*1.18604648)**2,value,places=5)
            actual=np.array(Image.open(dest/'gun.png'))
            self.assertTrue(np.array_equal(actual[:,:,3],rgba[:,:,3]))
            self.assertTrue(np.array_equal(actual[:2],rgba[:2]))
            self.assertGreater(actual[3,3,1],actual[3,3,0])


if __name__=='__main__':unittest.main()
