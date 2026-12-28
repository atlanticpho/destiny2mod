import math
import struct
import unittest
from hud_cui_expressions import decode, evaluate


def instruction(kind, value, profile='latest'):
    row = bytearray(12); row[0] = kind
    if kind == 0: row[1] = value
    elif kind == 1: row[3 if profile == 'latest' else 2] = value
    elif kind == 2: struct.pack_into('<f', row, 4, value)
    else: struct.pack_into('<I', row, 8, value)
    return bytes(row)


class ComponentExpressionTests(unittest.TestCase):
    def test_double_stack_preserves_small_difference_after_large_addition(self):
        code = b''.join(instruction(k, v) for k, v in [(2, 16777216), (2, 1), (0, 0), (2, 16777216), (0, 1)])
        self.assertEqual(1, evaluate(decode(code, 'latest')['expression'], {}))

    def test_version_specific_input_and_missing_input(self):
        for profile in ('latest', 'sk2999'):
            tree = decode(instruction(1, 3, profile), profile)['expression']
            self.assertEqual(7, evaluate(tree, {3: 7}))
            with self.assertRaises(KeyError): evaluate(tree, {})

    def test_division_zero_and_eager_select(self):
        code = instruction(2, 7) + instruction(2, 0) + instruction(0, 3)
        self.assertEqual(0, evaluate(decode(code, 'latest')['expression'], {}))
        code = instruction(2, 1) + instruction(2, 3) + instruction(2, math.nan) + instruction(0, 15)
        self.assertTrue(math.isnan(evaluate(decode(code, 'latest')['expression'], {})))

    def test_remainder_uses_dividend_sign(self):
        code = instruction(2, -5) + instruction(2, 3) + instruction(0, 14)
        self.assertEqual(-2, evaluate(decode(code, 'latest')['expression'], {}))

    def test_latest_kind_three_is_not_old_integer_literal(self):
        with self.assertRaisesRegex(ValueError, 'kind-3'):
            decode(instruction(3, 17), 'latest')
        self.assertEqual(17, evaluate(decode(instruction(3, 17), 'sk2999')['expression'], {}))

    def test_reject_malformed_programs(self):
        for code in (b'', b'123', instruction(0, 0), instruction(1, 8),
                     instruction(2, 1) * 2, instruction(2, 1) * 33, instruction(0, 16)):
            with self.assertRaises(ValueError): decode(code, 'latest')


if __name__ == '__main__': unittest.main()
