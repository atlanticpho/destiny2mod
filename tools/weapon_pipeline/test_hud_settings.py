import struct
import unittest
from hud_settings import decode_wrapper,merge_sk2999,select_content_wrapper_sk2999,transition_slot_sk2999
from hud_cui_links import decode_layout


class HudSettingsTests(unittest.TestCase):
    def test_property_only_wrapper_preserves_program(self):
        data=bytearray(68);struct.pack_into('<Q',data,0,len(data))
        struct.pack_into('<Qq',data,8,1,32);struct.pack_into('<Ii',data,24,0xffffffff,0)
        struct.pack_into('<I',data,48,1);struct.pack_into('<I',data,56,0x80805b30)
        struct.pack_into('<HH',data,64,0x10b,0)
        incoming=decode_wrapper(data)
        old=dict(properties=[(0x102,1),(0x10b,1)],program='80A00001',program_guard=-1)
        self.assertEqual(dict(properties=[(0x102,1),(0x10b,0)],program='80A00001',program_guard=-1),merge_sk2999(old,incoming))

    def test_selected_null_does_not_borrow_defaults(self):
        self.assertIsNone(select_content_wrapper_sk2999(['default0','default1'],[None,'variant1'],0))
        self.assertEqual('default0',select_content_wrapper_sk2999(['default0','default1'],None,0))

    def test_equal_transition_and_no_visible_transition_are_distinct(self):
        self.assertEqual(1,transition_slot_sk2999(0.5,0.5)['slot'])
        self.assertIsNone(transition_slot_sk2999(0,0)['display_slot'])
        with self.assertRaisesRegex(ValueError,'Non-finite'):transition_slot_sk2999(float('nan'),0)

    def test_versioned_cui_tag_arrays_do_not_share_stride(self):
        old=bytearray(400);struct.pack_into('<Q',old,0,len(old))
        struct.pack_into('<Qq',old,0x108,2,384-0x108-24)
        struct.pack_into('<I',old,368,2)
        struct.pack_into('<I',old,376,0x80804690)
        struct.pack_into('<II',old,384,0x80a00001,0x80a00002)
        self.assertEqual('sk2999',decode_layout(old,'sk2999')['profile'])
        with self.assertRaises(ValueError):decode_layout(old,'latest')
        with self.assertRaises(ValueError):decode_layout(old,'unknown')


if __name__=='__main__':unittest.main()
