import math
import struct
import unittest
from hud_cui_converters import decode_converter,apply_converter,SCHEMAS


def row(kind,op=0,constant=0,profile='latest'):
    payload=bytearray(struct.pack('<IBB2x',SCHEMAS[profile][kind],kind,op))
    if kind:payload.extend(struct.pack({1:'<i',2:'<f',3:'<I'}[kind],constant))
    return decode_converter(payload,4,profile)


class ConverterTests(unittest.TestCase):
    def test_boolean_not_and_strict_type(self):
        self.assertFalse(apply_converter(row(0),True))
        self.assertTrue(apply_converter(row(0),False))
        with self.assertRaises(ValueError):apply_converter(row(0),1)

    def test_signed_and_unsigned_are_distinct(self):
        self.assertTrue(apply_converter(row(1,2,0),-1))
        self.assertFalse(apply_converter(row(3,2,0),0xffffffff))
        with self.assertRaises(ValueError):apply_converter(row(3),-1)
        with self.assertRaises(ValueError):apply_converter(row(1),1.2)

    def test_all_relations_and_float_unordered_results(self):
        for kind in (1,2,3):
            self.assertEqual([True,False,False,True,True,False],
                             [apply_converter(row(kind,op,1),1) for op in range(6)])
        self.assertEqual([False,True,False,False,False,False],
                         [apply_converter(row(2,op,1),math.nan) for op in range(6)])

    def test_float32_rounding_matches_source_precision(self):
        self.assertTrue(apply_converter(row(2,0,1),1+1e-9))

    def test_profile_schema_mismatch_and_unknown_operator_rejected(self):
        source=bytes.fromhex('dc4680800100000001000000')
        self.assertEqual('decoded',decode_converter(source,4,'sk2999')['status'])
        self.assertEqual('unsupported',decode_converter(source,4,'latest')['status'])
        with self.assertRaises(ValueError):apply_converter(row(1,6),0)


if __name__=='__main__':unittest.main()
