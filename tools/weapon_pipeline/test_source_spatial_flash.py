import os
import unittest
from pathlib import Path
import numpy as np
from particle_curves import decode
from source_motion import read
from source_spatial_flash import point_count,parameters,sample,longitudinal_size


class SpatialFlashTests(unittest.TestCase):
    def test_source_count_uses_ceiling_and_engine_limits(self):
        self.assertEqual(4,point_count(.25,15))
        self.assertEqual(2,point_count(.11,10)) # rounding would lose a point
        self.assertEqual(1,point_count(0,10));self.assertEqual(96,point_count(2,100))
        with self.assertRaises(ValueError):point_count(float('nan'),10)

    @unittest.skipUnless(os.environ.get('D2_EFFECT_SOURCE_ROOT'),'Set source fixture root')
    def test_source_spatial_input_controls_points_not_time(self):
        root=Path(os.environ['D2_EFFECT_SOURCE_ROOT'])/'source/fire_effects'
        p=decode((root/'raw/80CFB331.bin').read_bytes())
        mat=next(m for m in read(root/'materials/materials.json') if m['material']=='80CFB2FA')
        params,tex=parameters(mat);self.assertEqual('80D8A448',tex['tag'])
        self.assertTrue(params['view_stretched'])
        t=sample(p,0,123);s=np.array(t['spatial_samples'])
        self.assertEqual(4,len(s));self.assertAlmostEqual(.1,t['lifetime'])
        np.testing.assert_allclose(s[:,15],np.linspace(0,.25,4),atol=1e-7)
        np.testing.assert_array_equal(s[:,16:],0)
        np.testing.assert_allclose(s[:,6],50*(2*np.linspace(0,1,4)**3-3*np.linspace(0,1,4)**2+1),atol=1e-5)
        self.assertGreater(s[0,3],s[0,4]);self.assertGreater(s[0,4],s[0,5])
        self.assertTrue(np.all((s[:,12]>=.01-1e-7)&(s[:,12]<=.03+1e-7)))
        self.assertEqual(t,sample(p,1,456))
        self.assertEqual(t['samples'][0][1:],t['samples'][1][1:])
        p['geometry_mode']=6
        with self.assertRaisesRegex(ValueError,'geometry'):sample(p,0,123)

    def test_longitudinal_size_depends_on_view_not_weapon_id(self):
        self.assertAlmostEqual(.7,longitudinal_size(.02,0))
        self.assertAlmostEqual(.19,longitudinal_size(.02,1))
        self.assertEqual(longitudinal_size(.02,1),longitudinal_size(.02,-1))


if __name__=='__main__':unittest.main()
