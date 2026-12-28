import struct,unittest
import numpy as np
from source_scope import markers,camera_overrides
from decode_action_selectors import fnv

class ScopeProviderTests(unittest.TestCase):
    def test_scope_dolly_is_separate_from_angle_and_aim_target_distance(self):
        d=bytearray(0x300);struct.pack_into('<Q',d,0,len(d));struct.pack_into('<q',d,24,0x80-24)
        struct.pack_into('<I',d,0x7c,0x80802b93)
        struct.pack_into('<I',d,0x80+0x154,0x80802ba4)
        struct.pack_into('<f',d,0x100,-.017453292)
        struct.pack_into('<2f',d,0x160,.68383,.2)
        r=camera_overrides(d)
        self.assertAlmostEqual(r['dolly_metres'],.2)
        self.assertLess(r['angle_radians'],0)
        struct.pack_into('<f',d,0x164,-1)
        self.assertEqual(camera_overrides(d)['dolly_metres'],-1)
        struct.pack_into('<f',d,0x164,float('nan'))
        with self.assertRaisesRegex(ValueError,'dolly'):camera_overrides(d)

    def fixture(self):
        d=bytearray(0x380);struct.pack_into('<Q',d,0,len(d))
        struct.pack_into('<q',d,24,0x80-24);struct.pack_into('<I',d,0x7c,0x80802b93)
        def array(at,start,schema,width):
            struct.pack_into('<I',d,at,1);struct.pack_into('<q',d,at+8,start-at-24)
            struct.pack_into('<I',d,start-16,1);struct.pack_into('<I',d,start-8,schema)
        array(0x40,0x100,0x8080907c,16)
        struct.pack_into('<qI',d,0x100,0x140-0x100,0x80808202)
        tag=0x81234567;config=0x180;name=int(fnv('iron_sight'),16)
        struct.pack_into('<IIQ',d,0x140,tag,0x80808201,config)
        struct.pack_into('<IIQ',d,config,tag,0x80808202,0x140)
        struct.pack_into('<I',d,config+0x30,2)
        struct.pack_into('<II',d,config+0x40,0x80809ac9,name)
        array(config+0x50,0x280,0x80809ac9,48)
        struct.pack_into('<8f4I',d,0x280,0,0,0,1,.2,0,.1,1,0,0,name,0)
        bone=dict(rotation=[0,0,0,1],position=[.4,0,0],scale=1,hash='ROOT')
        return d,[bone]
    def test_parent_transform_and_unverified_camera_semantics(self):
        d,b=self.fixture();r=markers(d,'81234567',b)[0]
        np.testing.assert_allclose(np.array(r['object_matrix'])[:3,3],[.6,0,.1],atol=1e-7)
        self.assertFalse(r['camera_use_verified'])
        self.assertFalse(r['provider_execution_recovered'])
    def test_uniform_provider_scale_preserves_eye_position_without_double_zoom(self):
        from source_mounts import composed_ads_view
        d,b=self.fixture();struct.pack_into('<f',d,0x29c,1.37)
        row=markers(d,'81234567',b)[0]
        self.assertAlmostEqual(row['source_uniform_scale'],1.37,places=5)
        view,eye=composed_ads_view(dict(reference_camera_gun=np.eye(4)),dict(camera_gun=np.eye(4)),row['object_matrix'])
        np.testing.assert_allclose(eye[:3,:3],np.eye(3),atol=1e-7)
        np.testing.assert_allclose(view[:3,3],[.6,0,.1],atol=1e-7)
        bad=np.eye(4);bad[0,0]=2
        with self.assertRaisesRegex(ValueError,'Non-uniform'):composed_ads_view(dict(reference_camera_gun=np.eye(4)),dict(camera_gun=np.eye(4)),bad)
    def test_broken_owner_and_parent_fail(self):
        d,b=self.fixture();struct.pack_into('<Q',d,0x188,0x141)
        with self.assertRaisesRegex(ValueError,'reciprocal'):markers(d,'81234567',b)
        d,b=self.fixture();struct.pack_into('<I',d,0x2a4,3)
        with self.assertRaisesRegex(ValueError,'frame'):markers(d,'81234567',b)
    def test_unknown_provider_mode_and_nonrigid_defaults_fail(self):
        d,b=self.fixture();struct.pack_into('<I',d,0x1b0,7)
        with self.assertRaisesRegex(ValueError,'provider'):markers(d,'81234567',b)
        d,b=self.fixture();struct.pack_into('<f',d,0x280,float('nan'))
        with self.assertRaisesRegex(ValueError,'frame'):markers(d,'81234567',b)

if __name__=='__main__':unittest.main()
