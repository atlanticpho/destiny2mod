import struct
import unittest
from source_animation_parameters import decode, dependency_slice, layer_parameter_links
from hud_graphics import vector_evaluate


class AnimationParameterTests(unittest.TestCase):
    def fixture(self):
        data = bytearray(1024)
        struct.pack_into('<Q', data, 0, len(data))
        def array(field, start, count, schema):
            struct.pack_into('<Qq', data, field, count, start-field-24)
            struct.pack_into('<QI', data, start-16, count, schema)
        array(8, 80, 3, 0x80802811)
        array(24, 192, 1, 0x80802811)
        # State slot zero reads exposed property 0, not action slot zero.
        struct.pack_into('<IBBHqq', data, 80, 0x100, 21, 1, 0, 256-88, 0)
        struct.pack_into('<III', data, 252, 0x80802816, 0x43A361CE, 0)
        # Engine leaf is intentionally unresolved, never defaulted to zero.
        struct.pack_into('<IBBHqq', data, 104, 0x200, 17, 2, 0, 0, 0)
        # State slot 2 = state slot 0 * state slot 1.
        struct.pack_into('<IBBHqq', data, 128, 0x300, 23, 1, 0, 320-136, 0)
        struct.pack_into('<I', data, 316, 0x80802814)
        struct.pack_into('<i',data,384,-1)
        array(320, 416, 2, 0x80802911)
        struct.pack_into('<4H', data, 416, 0, 1, 1, 1)
        array(336, 464, 7, 0x80800009)
        data[464:471] = bytes.fromhex('4a004a01034c00')
        # Action slot 0 reads state slot 2.
        struct.pack_into('<IBBHqq', data, 192, 0x400, 23, 1, 0, 544-200, 0)
        struct.pack_into('<I', data, 540, 0x80802814)
        struct.pack_into('<i',data,608,-1)
        array(544, 640, 1, 0x80802911)
        struct.pack_into('<2H', data, 640, 2, 1)
        array(560, 688, 4, 0x80800009)
        data[688:692] = bytes.fromhex('4a004c00')
        owner = dict(target='80000001', expected_schema='8080280D',
                     properties=[dict(hash='43A361CE')])
        return data, owner

    def test_two_namespaces_and_property_backreference(self):
        data, owner = self.fixture(); result = decode(data, owner['target'], owner)
        self.assertEqual(['1:0', '1:1'], result['parameters']['1:2']['dependencies'])
        self.assertEqual('43A361CE', result['parameters']['1:0']['property_hash'])
        self.assertEqual(['1:0', '1:1'], dependency_slice(result, '0:0')['leaves'])
        expr = result['parameters']['1:2']['expression']
        self.assertEqual([0.25]*4, vector_evaluate(expr, {'1:0':0.5,'1:1':0.5}))
        with self.assertRaises(KeyError): vector_evaluate(expr, {'1:0':1.0})
        self.assertFalse(result['runtime_installed'])

    def test_missing_and_wrong_namespace_are_rejected(self):
        for index, namespace in [(65535,1), (2,0), (0,2)]:
            data, owner = self.fixture(); struct.pack_into('<HH',data,640,index,namespace)
            with self.assertRaisesRegex(ValueError,'dependency outside'): decode(data,owner['target'],owner)

    def test_property_mismatch_and_payload_schema(self):
        data, owner = self.fixture(); struct.pack_into('<I',data,256,0)
        with self.assertRaisesRegex(ValueError,'owned property'):decode(data,owner['target'],owner)
        data, owner = self.fixture(); struct.pack_into('<I',data,316,0)
        result = decode(data,owner['target'],owner)
        self.assertEqual(['1:2'],dependency_slice(result,'0:0')['unsupported'])

    def test_unknown_math_is_preserved_as_unsupported(self):
        data, owner = self.fixture(); data[468] = 0xfe
        result=decode(data,owner['target'],owner)
        self.assertEqual('unsupported',result['parameters']['1:2']['expression_status'])
        self.assertEqual(['1:2'],dependency_slice(result,'0:0')['unsupported'])

    def test_fallback_is_not_the_expression_interpolator(self):
        data,owner=self.fixture()
        # The row's third pointer owns the fallback; its expression owns a
        # different pointer to the live interpolation definition.
        struct.pack_into('<q',data,144,900-144)
        struct.pack_into('<I4f',data,896,0x8080282A,0.,0.,0.,0.)
        struct.pack_into('<q',data,392,720-392)
        struct.pack_into('<II',data,716,0x808095B4,7)
        struct.pack_into('<4f',data,744,1.,1.,0.,0.)
        result=decode(data,owner['target'],owner);row=result['parameters']['1:2']
        self.assertEqual(900,row['fallback']['offset'])
        self.assertEqual([0.]*4,row['fallback']['value_raw'])
        self.assertEqual((720,7),(row['interpolation']['offset'],row['interpolation']['mode']))
        self.assertEqual(['1:2'],dependency_slice(result,'0:0')['interpolated'])
        struct.pack_into('<q',data,392,0)
        row=decode(data,owner['target'],owner)['parameters']['1:2']
        self.assertIn('fallback',row)
        self.assertNotIn('interpolation',row)

    def test_interpolation_type_disagreement_fails(self):
        data,owner=self.fixture();struct.pack_into('<q',data,392,720-392)
        struct.pack_into('<II',data,716,0x808095B4,6)
        with self.assertRaisesRegex(ValueError,'type/mode'):decode(data,owner['target'],owner)

    def test_all_seven_modes_and_auxiliary_velocity_index(self):
        values={1:[3.],2:[3.,6.],3:[0,44.],4:[1,3.,6.],5:[.5,2.],6:[1.,0.],7:[1.,1.,0.,0.]}
        for mode,payload in values.items():
            data,owner=self.fixture();struct.pack_into('<q',data,392,720-392)
            struct.pack_into('<II',data,716,0x808095BB-mode,mode)
            if mode in (3,4,5):struct.pack_into('<i',data,384,9)
            for i,value in enumerate(payload):
                fmt='<I' if mode in (3,4) and i==0 else '<f'
                struct.pack_into(fmt,data,744+i*4,value)
            row=decode(data,owner['target'],owner)['parameters']['1:2']
            self.assertEqual(mode,row['interpolation']['mode'])
            self.assertTrue(row['interpolation']['execution_recovered'])
            expected=9 if mode in (3,4,5) else None
            self.assertEqual(expected,row['auxiliary_velocity_index'])
            self.assertEqual(expected,row['interpolation']['auxiliary_velocity_index'])

    def test_stateful_interpolation_requires_velocity_storage(self):
        data,owner=self.fixture();struct.pack_into('<q',data,392,720-392)
        struct.pack_into('<II',data,716,0x808095B6,5);struct.pack_into('<2f',data,744,.5,2.)
        with self.assertRaisesRegex(ValueError,'auxiliary velocity'):decode(data,owner['target'],owner)
        struct.pack_into('<iI',data,384,0,1)
        with self.assertRaisesRegex(ValueError,'state index'):decode(data,owner['target'],owner)

    def test_feedback_is_reported_without_recursion_or_default(self):
        data, owner = self.fixture(); struct.pack_into('<HH',data,416,0,0)
        result=decode(data,owner['target'],owner)
        self.assertEqual([['0:0','1:2','0:0']],dependency_slice(result,'0:0')['cycles'])

    def test_flags_and_out_of_bounds_arrays_fail(self):
        data, owner = self.fixture(); struct.pack_into('<H',data,86,1)
        with self.assertRaisesRegex(ValueError,'flags'):decode(data,owner['target'],owner)
        data, owner = self.fixture(); struct.pack_into('<q',data,328,999999)
        with self.assertRaises(ValueError):decode(data,owner['target'],owner)

    def test_layer_fields_keep_namespaces_and_absent_references(self):
        data, owner = self.fixture(); program=decode(data,owner['target'],owner)
        layers=[dict(name_hash='01234567',groups=[dict(nodes=[dict(offset=800,clip='80000002')])])]
        struct.pack_into('<HH',data,840,0,0)
        struct.pack_into('<HH',data,854,0,1)
        result=layer_parameter_links(data,layers,program)
        self.assertEqual(['0:0','1:0'],[r['key'] for r in result['nodes'][0]['references']])
        struct.pack_into('<HH',data,854,0xffff,99)
        self.assertEqual(1,len(layer_parameter_links(data,layers,program)['nodes'][0]['references']))
        struct.pack_into('<HH',data,840,0,2)
        with self.assertRaisesRegex(ValueError,'Unknown animation parameter'):
            layer_parameter_links(data,layers,program)


if __name__=='__main__':unittest.main()
