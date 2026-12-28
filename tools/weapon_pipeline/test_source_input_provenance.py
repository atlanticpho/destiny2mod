import struct
import unittest
from source_input_provenance import fnv_name, property_records
from source_object_channels import component


class InputProvenanceTests(unittest.TestCase):
    def fixture(self):
        data=bytearray(512); definition=bytearray(128)
        struct.pack_into('<q',data,24,40)  # body=64
        struct.pack_into('<IQQI',definition,0,0x80800073,0x34,64,0xf061ca4e)
        struct.pack_into('<I',data,128,0xf061ca4e)
        struct.pack_into('<IIQ',data,136,0x80cf2b2c,0x80802ecb,256)
        struct.pack_into('<IIQ',data,256,0x80cf2b2c,0x80802ecc,136)
        return data,definition

    def test_exact_names(self):
        for name,hashed in [('error_fraction','F061CA4E'),('recoil_fraction','2292BDBC'),
                            ('','811C9DC5'),('parent','5F6317D5')]:
            self.assertEqual(hashed,fnv_name(name))

    def test_typed_property_resolves_without_global_hash_matches(self):
        d,s=self.fixture()
        struct.pack_into('<I',s,100,0xf061ca4e)  # unrelated matching word
        rows=property_records(d,s,'80CF2B2C',{'F061CA4E'})
        self.assertEqual([128],[r['absolute_offset'] for r in rows])
        self.assertFalse(rows[0]['producer_formula_decoded'])

    def test_stale_or_wrong_field_rejected(self):
        for position,value,error in [(128,0,'identity'),(264,140,'backlink'),(144,900,'bounds')]:
            d,s=self.fixture();struct.pack_into('<I',d,position,value)
            with self.subTest(position=position),self.assertRaisesRegex(ValueError,error):
                property_records(d,s,'80CF2B2C',{'F061CA4E'})

    def channel_fixture(self):
        d=bytearray(2048);body=64
        struct.pack_into('<q',d,24,body-24)
        struct.pack_into('<I',d,body-4,0x80809597)
        def array(field,header,schema,width):
            struct.pack_into('<I',d,field,1)
            struct.pack_into('<q',d,field+8,header-field-8)
            struct.pack_into('<IQI',d,header-4,0x80809fb8,1,schema)
            return header+16
        row=array(body+0x148,512,0x808095a9,112)
        struct.pack_into('<I',d,row,0xf061ca4e)
        struct.pack_into('<BBH',d,row+104,255,254,0)
        p=array(body+0x168,768,0x808095a8,12)
        struct.pack_into('<III',d,p,0x811c9dc5,0xf061ca4e,0)
        return d,row,p

    def test_tail_index_is_namespace_entry_not_engine_enum(self):
        d,row,p=self.channel_fixture()
        graph=component(d,'TEST');c=graph['channels']['F061CA4E']
        self.assertEqual(0,c['forwarding']['entry']['channel_index'])
        self.assertTrue(c['forwarding']['property_range_empty'])
        self.assertFalse(c['runtime_binding_available'])
        for at,value,error in [(p+8,1,'namespace index'),(p+4,123,'identity'),(row+106,8,'forwarding index')]:
            bad=bytearray(d);struct.pack_into('<H' if at==row+106 else '<I',bad,at,value)
            with self.subTest(at=at),self.assertRaisesRegex(ValueError,error): component(bad,'TEST')


if __name__=='__main__':unittest.main()
