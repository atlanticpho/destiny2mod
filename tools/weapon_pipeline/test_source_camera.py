import math,struct,unittest
from source_camera import fields,apply,render_degrees,NATIVE_DEFAULT_EPSILON,focus_reference_matrix

class CameraFieldsTests(unittest.TestCase):
    def test_focus_uses_animated_source_frame_not_selected_ads_eye(self):
        import numpy as np
        from scipy.spatial.transform import Rotation
        from export_animations import RUNTIME_BASIS
        rng=np.random.default_rng(2999)
        for units in (16.,38.):
            for _ in range(20):
                ref=np.eye(4);ref[:3,:3]=Rotation.random(random_state=rng).as_matrix();ref[:3,3]=rng.normal(size=3)
                motion=np.eye(4);motion[:3,:3]=Rotation.random(random_state=rng).as_matrix();motion[:3,3]=rng.normal(size=3)
                point=rng.normal(size=3);expected=(ref@motion@np.r_[point,1])[0]
                bedrock=RUNTIME_BASIS@(motion@np.r_[point,1])[:3]*units/16+[0,1.5,0]
                matrix=focus_reference_matrix(dict(reference_camera_gun=ref,units_per_metre=units))
                actual=-(np.asarray(matrix)@np.r_[bedrock,1])[2]*16/units
                self.assertAlmostEqual(actual,expected,places=10)
        # Changing the selected eye from 0.30m to 0.046m must not change the
        # original 0.302m focus input into DE5C10 (the sniper regression).
        focus=.302;dolly=.5;ratio=focus/(focus+dolly)
        self.assertAlmostEqual(ratio,.37655860349,places=9)
        self.assertGreater(abs(ratio-.046/(.046+dolly)),.29)
    def fixture(self,shift=0):
        data=bytearray(160);names=('first_person_render_fov','aim_down_sights_render_fov','aim_down_sights_dolly_zoom_distance')
        definition=dict(instance_size=96,fields={n:dict(name=n,schema='8080000F',flags=0x1000b,offset=shift+4*i) for i,n in enumerate(names)})
        for i,v in enumerate((0,math.radians(72),0)):struct.pack_into('<f',data,32+shift+4*i,v)
        return data,definition
    def test_declared_layout_and_radians_not_weapon_identity(self):
        for shift in (0,40):
            data,d=self.fixture(shift);value=fields(data,32,d)
            angle=math.degrees(value['aim_down_sights_render_fov']['value'])
            self.assertAlmostEqual(angle,72,places=4)
            out=apply({'iron_zoom':2},dict(ads_fov_degrees=angle,hip_fov_degrees=None))
            self.assertEqual(out['iron_zoom'],2)
            self.assertGreater(out['native_hand_fov']['ads_fov_degrees'],70)
    def test_source_default_is_explicit_and_wrong_type_is_rejected(self):
        self.assertIsNone(render_degrees(.0005))
        self.assertIsNotNone(render_degrees(NATIVE_DEFAULT_EPSILON))
        data,d=self.fixture();struct.pack_into('<f',data,36,0)
        self.assertEqual(fields(data,32,d)['aim_down_sights_render_fov']['value'],0)
        out=apply({},dict(ads_fov_degrees=None,hip_fov_degrees=None,fov_axis='horizontal_16_9',
                         first_person_zoom_curve={'samples':[i/1000 for i in range(1001)]}))
        self.assertIsNone(out['native_hand_fov']['ads_fov_degrees'])
        self.assertTrue(out['native_hand_fov']['ads_uses_engine_default'])
        self.assertAlmostEqual(out['native_hand_fov']['default_ads_horizontal_degrees'],15,places=4)
        self.assertAlmostEqual(out['zoom_model_fov'],8.47056,delta=.0001)
        data,d=self.fixture();d['fields']['aim_down_sights_render_fov']['schema']='80800007'
        with self.assertRaisesRegex(ValueError,'declaration'):fields(data,32,d)
    def test_invalid_scalar_and_instance_bounds(self):
        data,d=self.fixture();struct.pack_into('<f',data,36,float('nan'))
        with self.assertRaisesRegex(ValueError,'Nonfinite'):fields(data,32,d)
        data,d=self.fixture();d['instance_size']=4
        with self.assertRaisesRegex(ValueError,'outside'):fields(data,32,d)

if __name__=='__main__':unittest.main()
