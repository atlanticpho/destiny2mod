import struct
import unittest
from source_interface_inputs import properties, attach_accessor


def fixture(profile='latest'):
    old=profile=='sk2999';instance=0x80803889 if old else 0x80802A9B
    definition=0x80803865 if old else 0x8080BD8B
    data=bytearray(768);decl=bytearray(640);accessor=bytearray(88)
    struct.pack_into('<Q',data,0,len(data));struct.pack_into('<q',data,24,104)
    struct.pack_into('<I',data,124,0x80c00002)
    struct.pack_into('<IIQ',data,192,0x80c00001,instance,64)
    struct.pack_into('<IIQ',data,64,0x80c00001,definition,192)
    interface=376 if old else 368
    struct.pack_into('<qII',data,interface,192-interface,0x80c00003,0)
    struct.pack_into('<II',data,400,0x59e4ff8d,0)
    # A valid *different* interface follows the name. It must not be joined.
    struct.pack_into('<qII',data,408,192-408,0x80c00004,0)
    struct.pack_into('<Q',decl,0,len(decl));struct.pack_into('<q',decl,40,128-40)
    struct.pack_into('<I',decl,124,0x808000ef)
    struct.pack_into('<q',decl,128,320-128);decl[320:327]=b'weapon\0'
    struct.pack_into('<q',decl,168,192-168);struct.pack_into('<I',decl,188,0x8080010f)
    struct.pack_into('<QI',decl,192,1,512)
    struct.pack_into('<q4I',decl,216,352-216,definition,64,31,0);decl[352:359]=b'barrel\0'
    struct.pack_into('<IQQI',decl,384,0x80800073,20,272,0x59e4ff8d)
    struct.pack_into('<IIqI',decl,404,0x59e4ff8d,0,0,0xffffffff)
    struct.pack_into('<QIIQq',accessor,0,88,0x80809ae1 if old else 0x808098d2,
                     0x80809ae2 if old else 0x808098d3,1,24)
    struct.pack_into('<IQII',accessor,44,0x80809fbd if old else 0x80809fb8,1,
                     0x80809c56 if old else 0x80809b25,0)
    struct.pack_into('<IIQQ',accessor,64,instance,9,0,0)
    return data,decl,accessor


class InterfaceInputsTests(unittest.TestCase):
    def test_owned_typed_property_and_both_versioned_accessors(self):
        for profile in ('latest','sk2999'):
            d,s,a=fixture(profile)
            row=attach_accessor(properties(d,s,'80C00001',{'59E4FF8D'},profile)[0],a,profile)
            self.assertEqual((row['owner']['field'],row['selector']),('barrel',9))
            self.assertEqual(row['accessor'],'80C00003')
            self.assertEqual(row['interface_offset'],376 if profile=='sk2999' else 368)
            self.assertFalse(row['producer_formula_decoded'])
            self.assertFalse(row['runtime_input_bound'])

    def test_untyped_hash_and_other_width_are_not_properties(self):
        d,s,a=fixture();struct.pack_into('<I',s,500,0x59e4ff8d)
        self.assertEqual(1,len(properties(d,s,'80C00001',{'59E4FF8D'})))
        struct.pack_into('<Q',s,388,52)
        self.assertEqual([],properties(d,s,'80C00001',{'59E4FF8D'}))

    def test_wrong_owner_backlink_identity_and_instance_bounds_fail(self):
        for at,value in ((192,0),(72,196),(400,0),(368,0x7fffffff),(376,0),(380,1),(392,1)):
            d,s,a=fixture();struct.pack_into('<I',d,at,value)
            with self.subTest(at=at),self.assertRaises(ValueError):
                properties(d,s,'80C00001',{'59E4FF8D'})

    def test_accessor_owner_signature_and_reserved_words_are_checked(self):
        for at,value in ((8,0x80800001),(64,0x80800001),(72,1)):
            d,s,a=fixture();struct.pack_into('<I',a,at,value)
            with self.subTest(at=at),self.assertRaises(ValueError):
                attach_accessor(properties(d,s,'80C00001',{'59E4FF8D'})[0],a)

    def test_cross_version_layout_rejected(self):
        d,s,a=fixture('sk2999')
        with self.assertRaises(ValueError):
            attach_accessor(properties(d,s,'80C00001',{'59E4FF8D'})[0],a)

    def test_old_coalesced_default_uses_payload_relative_offset(self):
        d,s,a=fixture('sk2999');default=bytes(s[404:424])
        s[404:440]=bytes(36)
        struct.pack_into('<QQ',s,388,64,256)
        s[420:440]=default
        row=properties(d,s,'80C00001',{'59E4FF8D'},'sk2999')[0]
        self.assertEqual((row['offset'],row['default_payload_offset']),(400,420))
        struct.pack_into('<I',s,424,2) # Not a property name/flag declaration.
        self.assertEqual([],properties(d,s,'80C00001',{'59E4FF8D'},'sk2999'))


if __name__=='__main__':unittest.main()
