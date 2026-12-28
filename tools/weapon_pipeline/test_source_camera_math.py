import math,struct,unittest
from source_camera_math import first_person_curve,vertical_degrees


class SourceCameraMathTests(unittest.TestCase):
    def fixture(self):
        data=bytearray(0x240)
        definition=dict(instance_size=0x220,fields=dict(aim_down_sights_parameters=dict(schema='808038F3',offset=0x20)))
        row=dict(index=2,offset=0x20+0x20+0x78,status='decoded',expression=dict(op='constant',value=[0.25]*4))
        return data,definition,[dict(field='aim_down_sights_parameters',curves=[row])]

    def test_reference_horizontal_preserves_projected_size(self):
        for h in (35,50,72):
            v=vertical_degrees(h)
            self.assertAlmostEqual(math.tan(math.radians(h)/2)/math.tan(math.radians(v)/2),16/9,places=6)
            self.assertLess(v,h)

    def test_uses_owned_curve_and_forces_native_endpoints(self):
        b,d,o=self.fixture();r=first_person_curve(b,0x20,d,o)
        self.assertEqual((r['samples'][0],r['samples'][250],r['samples'][-1]),(0,.25,1))
        self.assertEqual(r['native_member_hash'],'28077B83')

    def test_does_not_ignore_function_override_or_wrong_curve(self):
        b,d,o=self.fixture();struct.pack_into('<Q',b,0x40+0x70,8)
        with self.assertRaisesRegex(ValueError,'function'):first_person_curve(b,0x20,d,o)
        struct.pack_into('<Q',b,0x40+0x70,0);o[0]['curves'][0]['offset']+=56
        with self.assertRaisesRegex(ValueError,'declared offset'):first_person_curve(b,0x20,d,o)
        d['instance_size']=0x100
        with self.assertRaisesRegex(ValueError,'outside'):first_person_curve(b,0x20,d,o)

    def test_dolly_uses_its_own_curve_instead_of_fov_curve(self):
        b,d,o=self.fixture()
        o[0]['curves'].append(dict(index=3,offset=0x40+0xb0,status='decoded',expression=dict(op='constant',value=[.7]*4)))
        r=first_person_curve(b,0x20,d,o,3)
        self.assertEqual(r['samples'][500],.7)
        self.assertEqual(r['consumer_rva'],'00DE4B00')
        self.assertEqual(first_person_curve(b,0x20,d,o)['samples'][500],.25)

    def test_pose_curve_does_not_borrow_fov_or_dolly_weights(self):
        b,d,o=self.fixture()
        o[0]['curves'].append(dict(index=0,offset=0x48,status='decoded',expression=dict(op='constant',value=[.6]*4)))
        r=first_person_curve(b,0x20,d,o,0)
        self.assertEqual(r['consumer_rva'],'00DE4980')
        self.assertEqual((r['samples'][0],r['samples'][500],r['samples'][-1]),(0,.6,1))
        self.assertEqual(first_person_curve(b,0x20,d,o)['samples'][500],.25)
        struct.pack_into('<Q',b,0x40,8)
        with self.assertRaisesRegex(ValueError,'function'):first_person_curve(b,0x20,d,o,0)


if __name__=='__main__':unittest.main()
