import struct
import unittest
from hud_primitives import primitives, parameters


def fixture():
    data=bytearray(448)
    def arena(header,start,count,stride,schema):
        struct.pack_into('<Qq',data,header,count,start-header-24)
        struct.pack_into('<II',data,start-16,count,0)
        struct.pack_into('<I',data,start-8,schema)
    arena(0x10,176,1,72,0x80803bd8)
    arena(0x30,272,1,16,0x80803bdd)
    arena(0x50,320,1,16,0x80803be4)
    arena(0x60,368,3,16,0x80803bdd)
    struct.pack_into('<2Q',data,272,0,1)
    struct.pack_into('<2Q',data,320,2,3)
    for i in range(3):struct.pack_into('<2Q',data,368+i*16,4+i*2,5+i*2)
    for off,dest in [(0,272),(32,320),(48,368),(56,384),(64,400)]:
        struct.pack_into('<q',data,176+off,dest-176-off)
    struct.pack_into('<Q',data,176+16,10)
    return data


class HudPrimitivesTests(unittest.TestCase):
    def test_line_style_and_neighbor_indices_are_preserved(self):
        row=primitives(fixture(),11)['primitives'][0]
        self.assertEqual(2,row['thickness_expression'])
        self.assertEqual(3,row['opacity_expression'])
        self.assertEqual([6,7],row['end']['expression_indices'])
        self.assertEqual([8,9],row['following']['expression_indices'])
        self.assertIsNone(row['previous'])

    def test_pointer_to_wrong_typed_arena_is_rejected(self):
        data=fixture();struct.pack_into('<q',data,176+32,272-176-32)
        with self.assertRaisesRegex(ValueError,'typed arena'):primitives(data,11)

    def test_expression_outside_table_is_rejected(self):
        with self.assertRaisesRegex(ValueError,'expression outside'):primitives(fixture(),10)

    def test_failed_decode_cannot_be_evaluated_as_an_empty_success(self):
        with self.assertRaisesRegex(ValueError,'Unsupported'):
            parameters(dict(primitive_bindings=dict(status='unsupported')), {})


if __name__=='__main__':unittest.main()
