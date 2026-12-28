import struct
import tempfile
import unittest
from unittest.mock import patch
from pathlib import Path
from source_named_fields import decode_class,hud_fields,component_type_pair
from source_motion import write,sha
from hud_program_links import discover,export_reports
from hud_graphics import decode,vector_evaluate


def declaration(offsets=(96,128)):
    b=bytearray(512);struct.pack_into('<Q',b,0,len(b))
    struct.pack_into('<q',b,0x28,0x80-0x28);struct.pack_into('<I',b,0x7c,0x808000ef)
    struct.pack_into('<q',b,0x80,320-0x80);b[320:327]=b'weapon\0'
    struct.pack_into('<q',b,0xa8,0xc0-0xa8);struct.pack_into('<I',b,0xbc,0x8080010f)
    struct.pack_into('<QI',b,0xc0,2,160)
    for i,(name,offset) in enumerate(zip(('hud_state','hud_state_ironsights'),offsets)):
        at=0xd8+24*i;dest=352+32*i
        struct.pack_into('<q4I',b,at,dest-at,0x80809fc3,offset,0x10009,0)
        s=name.encode()+b'\0';b[dest:dest+len(s)]=s
    return b


class NamedWeaponFieldsTests(unittest.TestCase):
    def test_configuration_and_instance_types_are_distinct_owned_declarations(self):
        b=bytearray(256);struct.pack_into('<Q',b,0,len(b))
        struct.pack_into('<q',b,24,104);struct.pack_into('<I',b,124,0x80c00001)
        struct.pack_into('<IIQ',b,128,0x80c00010,0x80c00002,64)
        struct.pack_into('<IIQ',b,64,0x80c00010,0x80c00001,128)
        result=component_type_pair(b,'80C00010')
        self.assertEqual((result['definition'],result['instance']),('80C00001','80C00002'))
        for at,value in ((128,0),(132,0x80800000),(64,0),(68,0x80c00002),(72,129),(136,252)):
            damaged=bytearray(b);struct.pack_into('<I',damaged,at,value)
            with self.assertRaises(ValueError):component_type_pair(damaged,'80C00010')

    def test_native_spline_mask_combines_bits_not_a_sum(self):
        constants=[[0]*4,[0]*4,[0]*4,[1,2,4,8],[0,0.8,0.2,1]]
        curve=decode(bytes([0x4a,0,0x45,0,0x4c,0]),constants,['x'])
        self.assertEqual([0.5]*4,vector_evaluate(curve['expression'],{'x':0.5}))
        with self.assertRaisesRegex(ValueError,'spline constants'):decode(bytes([0x4a,0,0x45,1,0x4c,0]),constants,['x'])

    def test_swizzle_lane_order_and_saturation(self):
        curve=decode(bytes([0x42,0,0x29,0xe4,0x2a,0x4c,0]),[[-1,0.25,0.75,2]],[])
        self.assertEqual([1,0.75,0.25,0],vector_evaluate(curve['expression'],{}))

    def test_declared_offsets_not_one_weapon_layout(self):
        for offsets in ((96,128),(48,80)):
            d=decode_class(declaration(offsets))
            self.assertEqual(list(offsets),[x['offset'] for x in hud_fields(d)])

    def test_type_and_instance_bounds_checked(self):
        b=declaration();struct.pack_into('<I',b,0xbc,0)
        with self.assertRaisesRegex(ValueError,'member table'):decode_class(b)
        with self.assertRaisesRegex(ValueError,'declared instance'):hud_fields(decode_class(declaration((150,128))))
        b=declaration();struct.pack_into('<I',b,0xd8+8,0x80800004)
        with self.assertRaisesRegex(ValueError,'HUD state member'):hud_fields(decode_class(b))

    def test_dependency_extraction_follows_owned_type_and_named_references(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);raw=root/'raw';raw.mkdir()
            component=bytearray(256);struct.pack_into('<Q',component,0,len(component))
            struct.pack_into('<q',component,24,40);struct.pack_into('<I',component,60,0x80c00001)
            for offset,target in ((96,0x80c00002),(128,0xffffffff)):
                struct.pack_into('<IIQ',component,64+offset+8,target,1,0)
            (raw/'80C00000.bin').write_bytes(component)
            item=dict(pattern='80C00003',inventory=123,components=['80C00000'])
            self.assertEqual(['80C00001'],discover(root,item)['required_tags'])
            batches=[]
            def extract(tags):
                batches.append(tags)
                if '80C00001' in tags:
                    b=declaration();(raw/'80C00001.bin').write_bytes(b)
                    write(raw/'80C00001.json',dict(sha256=sha(b),metadata=dict(Reference=dict(Hash32=0x80800000))))
            # This test isolates weapon-owned declarations; shared HUD input
            # dependencies have their own contract tests and are not fixture assets.
            with patch('hud_input_contract.extract',return_value=dict(required_tags=[])):
                report=export_reports(root,[item],extract)[0]
            self.assertEqual([['80C00001'],['80C00002']],batches)
            self.assertEqual(['hud_state','hud_state_ironsights'],[x['field'] for x in report['program_overrides']])
            self.assertIsNone(report['program_overrides'][1]['target'])
            self.assertFalse(report['state_binding_verified'])
            self.assertEqual(['80C00002'],report['required_tags'])


if __name__=='__main__':unittest.main()
