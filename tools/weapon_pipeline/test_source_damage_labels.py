import os
from pathlib import Path
import struct
import tempfile
import unittest
from source_damage_labels import decode_spec,registry_labels,registry_groups,verify_compiled,decode_3f70
from source_gameplay import damage_owner
from source_named_fields import decode_interface_accessor


def put_array(b,at,head,schema,rows):
    struct.pack_into('<Qq',b,at,len(rows),head-at-8)
    struct.pack_into('<IQII',b,head-4,0x80809FB8,len(rows),schema,0)
    p=head+16
    for row in rows:b[p:p+len(row)]=row;p+=len(row)


def fixture():
    b=bytearray(0x220);struct.pack_into('<Q',b,0,len(b))
    put_array(b,0x20,0x80,0x80809787,[struct.pack('<8I',h,0,0,0,0x80812345,1,0,0) for h in (11,22,33)])
    b[0x100]=7
    r=bytearray(0x180);struct.pack_into('<Q',r,0,len(r))
    put_array(r,8,0x40,0x80800070,[struct.pack('<I',h) for h in (11,22,33)])
    put_array(r,24,0x80,0x808097AC,[struct.pack('<I',44)+bytes([6])+bytes(55)])
    return b,r


class DamageLabelTests(unittest.TestCase):
    def test_multi_label_weapon_preserves_all_rows_and_registry(self):
        b,_=fixture();d=dict(fields=dict(damage_labels_spec=dict(schema='80809785',offset=0x20)))
        rows=damage_owner(b,0,d,'80812346')['labels']
        self.assertEqual([11,22,33],[int(x['hash'],16) for x in rows])
        self.assertEqual([0x90,0xb0,0xd0],[x['offset'] for x in rows])
        self.assertEqual({'80812345'},{x['registry'] for x in rows})

    def test_unknown_reference_encoding_fails(self):
        b,_=fixture();struct.pack_into('<I',b,0x90+20,2)
        with self.assertRaises(ValueError):decode_spec(b,0x20)

    def test_registry_groups_expand_without_becoming_damage_values(self):
        b,r=fixture()
        self.assertEqual([1,2],registry_groups(r)[0]['indices'])
        with tempfile.TemporaryDirectory() as raw:
            Path(raw,'80812345.bin').write_bytes(r)
            rows=decode_spec(b,0x20)
            self.assertEqual('verified',verify_compiled(b,0x100,rows,raw)['status'])
            b[0x100]=6
            self.assertEqual([1,2],verify_compiled(b,0x100,[dict(hash='0000002C',registry='80812345')],raw)['indices'])
            with self.assertRaises(ValueError):verify_compiled(b,0x100,rows,raw)

    def test_missing_registry_is_not_verified(self):
        b,_=fixture()
        with tempfile.TemporaryDirectory() as raw:
            result=verify_compiled(b,0x100,decode_spec(b,0x20),raw)
            self.assertEqual('missing_registries',result['status'])

    def test_group_index_encoding_is_left_unresolved(self):
        b,r=fixture();put_array(b,0x120,0x160,0x80809784,[struct.pack('<I',0)])
        with tempfile.TemporaryDirectory() as raw:
            Path(raw,'80812345.bin').write_bytes(r)
            result=verify_compiled(b,0x120,[dict(hash='0000002C',registry='80812345')],raw,'indices')
            self.assertEqual('partially_verified',result['status'])
            self.assertEqual(0,result['unresolved_groups'][0]['stored_index'])
            self.assertEqual([1,2],result['unresolved_groups'][0]['label']['indices'])

    def test_accessor_keeps_selector_uninterpreted(self):
        data=bytearray(88);struct.pack_into('<QII',data,0,len(data),0x80803F67,0x80803F66)
        put_array(data,16,48,0x80809B25,[struct.pack('<IIQQ',0x80802C1E,56,0,0)])
        d=decode_interface_accessor(data)
        self.assertEqual('80802C1E',d['entries'][0]['owner_schema'])
        self.assertEqual(56,d['entries'][0]['selector'])
        self.assertFalse(d['selector_semantics_verified'])
        struct.pack_into('<Q',data,80,1)
        with self.assertRaises(ValueError):decode_interface_accessor(data)

    @unittest.skipUnless(os.environ.get('D2_DAMAGE_REFERENCE_RAW'),'Requires original package extracts')
    def test_native_consumers_and_registries(self):
        raw=Path(os.environ['D2_DAMAGE_REFERENCE_RAW'])
        for tag in ['80A682F0','80C3A713','80CEA5F8','80E12C98']:
            data=(raw/(tag+'.bin')).read_bytes()
            self.assertEqual(425,len(registry_labels(data)))
            self.assertEqual(35,len(registry_groups(data)))
        count=0
        for p in raw.glob('*.bin'):
            b=p.read_bytes()
            if len(b)<32:continue
            body=24+struct.unpack_from('<q',b,24)[0]
            if not 4<=body<len(b)-0x138 or struct.unpack_from('<I',b,body-4)[0]!=0x80803F70:continue
            decoded=decode_3f70(b,body,raw);count+=1
            self.assertEqual('verified',decoded['primary']['status'])
            self.assertFalse(decoded['predicate_semantics_verified'])
            expected='verified' if p.stem=='80C3FC54' else 'partially_verified'
            self.assertEqual(expected,decoded['secondary']['status'])
        self.assertEqual(9,count)


if __name__=='__main__':unittest.main()
