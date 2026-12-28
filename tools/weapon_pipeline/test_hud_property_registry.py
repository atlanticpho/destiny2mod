import struct
import unittest
from hud_property_registry import decode_registry,compare_registries,lookup_sk2999


def resource(groups,profile='sk2999'):
    b=bytearray(512);struct.pack_into('<Q',b,0,len(b))
    start=64;struct.pack_into('<Qq',b,8,len(groups),start-32)
    struct.pack_into('<I',b,start-16,len(groups));struct.pack_into('<I',b,start-8,0x80809f7f if profile=='sk2999' else 0x80809f78)
    pos=128
    for i,values in enumerate(groups):
        at=start+16*i;dest=pos+16
        struct.pack_into('<Qq',b,at,len(values),dest-at-24)
        struct.pack_into('<I',b,pos,len(values));struct.pack_into('<I',b,pos+8,0x80800070)
        for j,value in enumerate(values):struct.pack_into('<I',b,dest+4*j,value)
        pos+=16+4*len(values)
    return b


class PropertyRegistryTests(unittest.TestCase):
    def test_ids_continue_across_groups_not_global_sort(self):
        r=decode_registry(resource([[10,30],[20,40]]),'sk2999')
        self.assertEqual(130,lookup_sk2999(r,'00000014'))
        self.assertIsNone(lookup_sk2999(r,'00000015'))

    def test_version_join_uses_key_and_does_not_invent_latest_id(self):
        old=decode_registry(resource([[10,30],[40]]),'sk2999')
        latest=decode_registry(resource([[5,10,30],[40]],'latest'),'latest')
        row=compare_registries(old,latest)[2]
        self.assertEqual((129,1,2,None),(row['old_native_id'],row['old_ordinal'],row['new_ordinal'],row['new_native_id']))
        with self.assertRaisesRegex(ValueError,'verified SK2999'):lookup_sk2999(latest,'0000001E')

    def test_reject_unsorted_and_ambiguous_groups(self):
        for groups in ([[30,10]],[[10],[10]]):
            with self.assertRaises(ValueError):decode_registry(resource(groups),'sk2999')


if __name__=='__main__':unittest.main()
