import copy
import struct
import unittest
from unittest.mock import patch
from source_barrel_recoil import owned_pair,decode,fraction_provider,property_default,clamped_scalar,bound_expression,PROVIDER_EPSILON
from hud_graphics import f32,decode as expression,vector_evaluate


class BarrelRecoilTests(unittest.TestCase):
    def test_reciprocal_owner_is_required(self):
        data=bytearray(128)
        struct.pack_into('<IIQ',data,0,0x80abcdef,0x80802a83,64)
        struct.pack_into('<IIQ',data,64,0x80abcdef,0x80802a84,0)
        self.assertEqual(owned_pair(data,0,'80ABCDEF',0x80802a83,0x80802a84)['configuration_offset'],64)
        for at,value in ((0,0x80abcdef+1),(4,0),(64,0),(68,0),(72,16)):
            damaged=bytearray(data);struct.pack_into('<I',damaged,at,value)
            with self.assertRaises(ValueError):owned_pair(damaged,0,'80ABCDEF',0x80802a83,0x80802a84)

    def fixture(self):
        data=bytearray(0x4000);tag='80ABCDEF';config=0x2800
        def pair(at,instance,definition):
            nonlocal config
            struct.pack_into('<IIQ',data,at,int(tag,16),instance,config)
            struct.pack_into('<IIQ',data,config,int(tag,16),definition,at)
            config+=32
        pair(0,0x80802a9b,0x8080bd8b);pair(0x11c0,0x80802a8b,0x80802a8c)
        pair(0x1850,0x80802a83,0x80802a84)
        for at in (0xbe8,0x1aa8,0x1af0):
            pair(at,0x80802ecb,0x80802ecc)
            struct.pack_into('<4f',data,at+16,0,1,-2,3)
        struct.pack_into('<I',data,0xc28,0x2292bdbc)
        for at in (0x1870,0x18c8,0x1958,0x19e8):pair(at,0x80808631,0x80808632)
        for i in range(4):pair(0x11c0+0x2b8+i*0x48,0x8080862d,0x8080862e)
        struct.pack_into('<2f',data,0x1860,.75,4)
        declaration=dict(instance_size=0x1fc0,fields={'barrel':dict(offset=0,schema='8080BD8B',flags=31)})
        return data,declaration,tag

    def test_barrel_offsets_require_correct_typed_objects(self):
        data,definition,tag=self.fixture()
        with patch('source_barrel_recoil.decode_scalar_curve',return_value={}):
            result=decode(data,0,definition,tag)
            self.assertEqual(result['spring']['damping_ratio'],.75)
            self.assertEqual(result['spring']['frequency_hz'],4)
            self.assertTrue(result['spring']['caps_bound'])
            struct.pack_into('<I',data,0x11c4,0x80802a83)
            with self.assertRaisesRegex(ValueError,'schema'):decode(data,0,definition,tag)

    def test_out_of_bounds_and_nonfinite_spring_rejected(self):
        for hz in (-1,float('inf'),float('nan')):
            data,definition,tag=self.fixture();struct.pack_into('<f',data,0x1864,hz)
            with patch('source_barrel_recoil.decode_scalar_curve',return_value={}):
                with self.assertRaises(ValueError):decode(data,0,definition,tag)
        data,definition,tag=self.fixture();definition['instance_size']-=8
        with self.assertRaises(ValueError):decode(data,0,definition,tag)

    def test_provider_epsilon_slot_and_all_lane_finite_rule(self):
        curve=dict(op='input',hash='previous_recoil_fraction')
        report=dict(fraction_provider_curves=[dict(index=i,expression=copy.deepcopy(curve)) for i in range(4)])
        self.assertEqual(fraction_provider(report,2,.3),f32(f32(.3)+PROVIDER_EPSILON))
        for index in (-1,4,True):
            with self.assertRaises(ValueError):fraction_provider(report,index,.3)
        report['fraction_provider_curves'][2]['expression']=dict(op='constant',value=[.3,0,float('inf'),0])
        self.assertEqual(fraction_provider(report,2,.3),0)

    def test_cubic_coefficients_are_vector_lanes_not_four_polynomials(self):
        node=expression(bytes([0x4a,0,0x42,0,0x0f,0x4c,0]),[[2,3,5,7]],['x'])['expression']
        self.assertEqual(vector_evaluate(node,{'x':2}),[45]*4)

    def test_lerp_preserves_endpoints_and_rejects_missing_constants(self):
        code=bytes([0x4a,0,0x43,0,0x4c,0])
        constants=[[1,2,3,4],[5,6,7,8]]
        node=expression(code,constants,['x'])['expression']
        for x,value in ((0,constants[0]),(1,constants[1]),(.5,[3,4,5,6])):
            self.assertEqual(vector_evaluate(node,{'x':x}),value)
        with self.assertRaises(ValueError):expression(code,constants[:1],['x'])

    def test_spline8_selects_second_bank_at_its_first_knot(self):
        code=bytes([0x4a,0,0x46,0,0x4c,0])
        constants=[[0]*4]*3+[[10,20,30,40]]+[[0]*4]*3+[[50,60,70,80]]+[[0,1,2,3],[4,5,6,7]]
        node=expression(code,constants,['x'])['expression']
        for x,value in ((-1,0),(0,10),(1,20),(3.99,40),(4,50),(7,80),(8,80)):
            self.assertEqual(vector_evaluate(node,{'x':x}),[value]*4)
        with self.assertRaises(ValueError):expression(code,constants[:-1],['x'])

    def test_impulse_extra_input_must_be_supplied(self):
        node=expression(bytes([0x4a,1,0x4c,0]),[],['angle','native_extra'])['expression']
        with self.assertRaises(KeyError):vector_evaluate(node,{'angle':30})

    def test_expression_dependency_is_ordered_owned_and_not_a_runtime_default(self):
        data,_,tag=self.fixture();at=0x18c8;row=0x3600;config=0x3700
        struct.pack_into('<Qq',data,at+0x40,1,row-16-(at+0x48))
        struct.pack_into('<I',data,row-16,1)
        struct.pack_into('<I',data,row-8,0x80809591)
        struct.pack_into('<IIQ',data,row,int(tag,16),0x80809590,config)
        struct.pack_into('<IIQ',data,config,int(tag,16),0x80809591,row)
        struct.pack_into('<I4xI',data,row+0x18,0x808095ce,0x79fd498a)
        def program(data,offset,profile,*,input_names):
            return expression(bytes([0x4a,1,0x4c,0]),[],input_names)
        with patch('source_barrel_recoil.decode_scalar_curve',side_effect=program):
            value=bound_expression(data,at,tag)
            self.assertEqual(value['required_inputs'],['native_dependency_0'])
            self.assertEqual(value['dependencies'][0]['path_preimage'],'parent.fp_iron_sight')
            self.assertFalse(value['runtime_inputs_bound'])
            with self.assertRaises(KeyError):vector_evaluate(value['expression'],{'native_clock':0})
            self.assertEqual(vector_evaluate(value['expression'],{'native_dependency_0':.4}),[f32(.4)]*4)
            struct.pack_into('<Q',data,config+8,row+8)
            with self.assertRaisesRegex(ValueError,'reciprocal'):bound_expression(data,at,tag)

    def test_recenter_function_does_not_consume_adjacent_channel_reference(self):
        data,definition,tag=self.fixture()
        # Use a separately owned fixture expression with no dependencies.
        definition['fields']['simulated_input_recoil_recenter_rate_expression']=dict(
            schema='80808632',offset=0x1870)
        definition['fields']['simulated_input_recoil_recenter_rate_function']=dict(
            schema='80809B9A',offset=0x1b80)
        struct.pack_into('<I',data,0x1b90,0x80a6dc77)
        with patch('source_barrel_recoil.decode_scalar_curve',return_value={}):
            row=decode(data,0,definition,tag)['recenter_rate_expression']
        self.assertEqual(row['required_inputs'],[])
        self.assertTrue(row['runtime_inputs_bound'])
        self.assertTrue(row['function_field']['is_null'])
        self.assertEqual(row['function_field']['width'],8)

    def test_fraction_slot_order_is_not_property_order(self):
        from source_recoil_parameters import STATE_PARAMETERS
        self.assertEqual([STATE_PARAMETERS[f'fraction_growth_{i}'][0] for i in range(4)],[10,12,11,13])

    def test_native_property_defaults_and_bad_pointers(self):
        data=bytearray(128);struct.pack_into('<f',data,12,3.5)
        self.assertEqual(property_default(data,0)['value'],3.5)
        struct.pack_into('<q',data,0,64)
        for kind,value,fmt in ((0,2.5,'f'),(1,-30,'i')):
            data[64]=kind;struct.pack_into('<'+fmt,data,68,value)
            self.assertEqual(property_default(data,0)['value'],value)
        data[64]=2;data[65]=255
        self.assertEqual(property_default(data,0)['value'],-1)
        data[64]=3
        with self.assertRaises(ValueError):property_default(data,0)
        struct.pack_into('<q',data,0,125)
        with self.assertRaises(ValueError):property_default(data,0)

    def test_state_and_notification_ranges_are_independent(self):
        data,_,tag=self.fixture()
        row=clamped_scalar(data,0xbe8,tag,label=0x2292bdbc)
        self.assertEqual((row['lower'],row['upper']),(0,1))
        self.assertEqual((row['notification_lower'],row['notification_upper']),(-2,3))
        for offset,value in ((0xc28,0),(0xbf8,float('inf')),(0xbf8,2.)):
            changed=bytearray(data)
            struct.pack_into('<I' if offset==0xc28 else '<f',changed,offset,value)
            with self.assertRaises(ValueError):clamped_scalar(changed,0xbe8,tag,label=0x2292bdbc)

    def test_impulse_accumulates_velocity_without_changing_position(self):
        from source_recoil_math import spring_impulse
        position=[0.,0.,0.];velocity=[2.,3.,4.]
        curves=lambda name,x:dict(direction=0.,roll=2.,magnitude=1.,phase=x,opposition=.5)[name]
        result=spring_impulse(position,velocity,0,1,.5,.5,1,2,3,[0,1],.2,[0,1],True,curves)
        self.assertEqual(position,[0.,0.,0.]);self.assertEqual(velocity,[2.,3.,4.])
        self.assertEqual(result['velocity'],[0.,3.,-2.])
        self.assertEqual(result['phase'],0)
        self.assertEqual(result['evaluated_phase'],1)


if __name__=='__main__':unittest.main()
