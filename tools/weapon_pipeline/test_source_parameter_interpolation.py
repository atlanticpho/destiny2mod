import math
import struct
import unittest
from source_parameter_interpolation import decode_interpolator,exponential,step,step_state,f32


class ParameterInterpolationTests(unittest.TestCase):
    def spec(self,response=(.05,.2)):
        count=len(response);b=bytearray(24+8*count);struct.pack_into('<I',b,0,count+5)
        values=[f32(x) for x in response]
        cooked=[0. if x>=1 else f32(-math.log(2)/math.log(f32(1-x))/30) for x in values]
        struct.pack_into('<'+'f'*(count*2),b,24,*(values+cooked))
        return b,exponential(b,0,'808095B5' if count==1 else '808095B4')

    def test_stored_response_is_not_used_as_half_life(self):
        raw,spec=self.spec()
        self.assertAlmostEqual(.45044684,spec['half_lives'][0],6)
        self.assertAlmostEqual(.10354280,spec['half_lives'][1],6)
        self.assertAlmostEqual(.05,step(spec,[0.]*4,[1.]*4,1/30)[0],6)
        self.assertAlmostEqual(.8,step(spec,[1.]*4,[0.]*4,1/30)[0],6)

    def test_elapsed_time_not_render_frame_count(self):
        _,spec=self.spec((.05,))
        values=[]
        for fps in (30,60,144):
            v=[0.]*4
            for _ in range(fps):v=step(spec,v,[1.]*4,1/fps)
            values.append(v[0])
        self.assertLess(max(values)-min(values),2e-6)
        self.assertAlmostEqual(1-.95**30,values[0],5)

    def test_asymmetric_each_lane_and_immediate_response(self):
        _,spec=self.spec((1.,.2))
        value=step(spec,[0.,1.,-1.,.5],[1.,0.,0.,-.5],1/30)
        self.assertEqual((1.,0.),(value[0],value[2]))
        self.assertAlmostEqual(.8,value[1],6)
        self.assertAlmostEqual(.3,value[3],6)

    def test_corrupted_coefficients_and_layout_are_rejected(self):
        raw,spec=self.spec()
        for offset,value in ((8,1),(32,0),(0,6)):
            b=bytearray(raw);struct.pack_into('<I',b,offset,value)
            with self.subTest(offset=offset),self.assertRaises(ValueError):exponential(b,0,'808095B4')

    def test_invalid_runtime_time_and_vectors_are_rejected(self):
        _,spec=self.spec()
        for dt in (-1.,float('nan')):
            with self.assertRaises(ValueError):step(spec,[0.]*4,[1.]*4,dt)

    def typed(self,mode,values):
        data=bytearray(24+4*len(values));struct.pack_into('<I',data,0,mode)
        for i,v in enumerate(values):
            struct.pack_into('<I' if mode in (3,4) and i==0 else '<f',data,24+4*i,v)
        return decode_interpolator(data,0,f'{0x808095BB-mode:08X}')

    def test_bounded_linear_uses_units_per_second_and_direction(self):
        spec=self.typed(2,[3.,6.])
        state=step_state(spec,[0.,1.,1.,0.],[1.,0.,0.,1.],.1)
        for actual,expected in zip(state['value'],[.3,.4,.4,.3]):self.assertAlmostEqual(expected,actual,6)
        self.assertTrue(state['active'])
        state=step_state(spec,[0.]*4,[.00005]*4,0.)
        self.assertFalse(state['active']);self.assertEqual([f32(.00005)]*4,state['value'])

    def test_acceleration_retains_velocity_and_can_reset_reverse_motion(self):
        keep=self.typed(3,[0,3.]);reset=self.typed(3,[1,3.])
        original=step_state(keep,[0.]*4,[1.]*4,.1,[-1.]*4)
        reset_state=step_state(reset,[0.]*4,[1.]*4,.1,[-1.]*4)
        self.assertLess(original['value'][0],0.)
        self.assertGreater(reset_state['value'][0],0.)
        self.assertAlmostEqual(.3,reset_state['velocity'][0],6)
        self.assertAlmostEqual(.045,reset_state['value'][0],6)
        continued=step_state(reset,reset_state['value'],[1.]*4,.1,reset_state['velocity'])
        self.assertGreater(continued['velocity'][0],reset_state['velocity'][0])

    def test_asymmetric_zero_acceleration_completes_with_zero_velocity(self):
        spec=self.typed(4,[0,0.,0.])
        result=step_state(spec,[0.]*4,[1.]*4,1/60,[2.]*4)
        self.assertEqual(dict(value=[1.]*4,velocity=[0.]*4,active=False),result)

    def test_spring_critical_damping_matches_closed_form(self):
        spec=self.typed(5,[1.,2.]);result=step_state(spec,[0.]*4,[1.]*4,.1)
        omega=4*math.pi
        self.assertAlmostEqual(1-(1+omega*.1)*math.exp(-omega*.1),result['value'][0],6)
        self.assertAlmostEqual(omega*omega*.1*math.exp(-omega*.1),result['velocity'][0],5)
        self.assertTrue(result['active'])

    def test_spring_under_and_over_damping_converge_with_persisted_velocity(self):
        for damping in (.5,1.,2.):
            spec=self.typed(5,[damping,2.]);state=dict(value=[0.]*4,velocity=[0.]*4)
            for frame in range(300):state=step_state(spec,state['value'],[1.]*4,1/60,state['velocity'])
            self.assertEqual([1.]*4,state['value']);self.assertFalse(state['active'])

    def test_source_decode_rejects_unknown_flag_and_truncation(self):
        with self.assertRaises(ValueError):self.typed(3,[2,3.])
        with self.assertRaises(ValueError):decode_interpolator(b'\x01'*24,0,'808095BA')


if __name__=='__main__':unittest.main()
