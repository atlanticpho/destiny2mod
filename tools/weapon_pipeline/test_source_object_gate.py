import struct
import unittest

from inspect_source_object_gate import self_provider


class SelfProviderTests(unittest.TestCase):
    def blob(self):
        data = bytearray(256)
        struct.pack_into('<Q', data, 0, len(data))
        struct.pack_into('<q', data, 24, 64-24)
        struct.pack_into('<I', data, 60, 0x80802B5F)
        struct.pack_into('<IIQ', data, 64, 0x80CED584, 0x80802B63, 32)
        struct.pack_into('<IIQ', data, 32, 0x80CED584, 0x80802B5F, 64)
        struct.pack_into('<qII', data, 128, 64-128, 0x80A6D536, 0)
        struct.pack_into('<II', data, 160, 0x7B8F8685, 0)
        return data

    def test_self_owner_resolves_without_invented_nested_field(self):
        row = self_provider(self.blob(), '80CED584', '7B8F8685', 160)
        self.assertEqual(row['interface_offset'], 128)
        self.assertEqual(row['instance_schema'], '80802B63')
        self.assertFalse(row['runtime_scalar_mapping_verified'])

    def test_nested_owner_is_not_admitted_as_self(self):
        data = self.blob(); struct.pack_into('<q', data, 128, 80-128)
        with self.assertRaisesRegex(ValueError, 'own component'):
            self_provider(data, '80CED584', '7B8F8685', 160)

    def test_changed_back_reference_rejected(self):
        data = self.blob(); struct.pack_into('<Q', data, 40, 72)
        with self.assertRaisesRegex(ValueError, 'reciprocal'):
            self_provider(data, '80CED584', '7B8F8685', 160)

    def test_reserved_property_is_not_treated_as_matching_hash(self):
        data = self.blob(); data[144] = 1
        with self.assertRaisesRegex(ValueError, 'layout'):
            self_provider(data, '80CED584', '7B8F8685', 160)


if __name__ == '__main__': unittest.main()
