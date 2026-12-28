import struct
import tempfile
import unittest
from pathlib import Path
from hud_program_links import overrides,discover,content_overrides,graphic_program,image_texture_references
from source_motion import write,sha


class HudProgramLinkTests(unittest.TestCase):
    def test_original_ed2_image_keeps_all_four_16_byte_variant_rows(self):
        # Current package 80DE286F: four ED2 rows at 0x60/70/80/90.
        image=bytes.fromhex(
            '24010000000000000000000000000000'
            '100000000000000000000000cd3e8080'
            '04000000000000002800000000000000'
            '00000000000000000000000000000000'
            '000000000000000000000000b89f8080'
            '0400000000000000d23e808000000000'
            '01000000000000004800000000000000'
            '01000000000000005800000000000000'
            '01000000000000006800000000000000'
            '01000000000000007800000000000000'
            '000000000000000000000000b89f8080'
            '0100000000000000d53e808000000000'
            '6d28de800000000000000000b89f8080'
            '0100000000000000d53e808000000000'
            'b327de800000000000000000b89f8080'
            '0100000000000000d53e808000000000'
            'b627de800000000000000000b89f8080'
            '0100000000000000d53e808000000000'
            'b127de80')
        self.assertEqual([
            dict(tag='80DE286D',offset=0xC0),
            dict(tag='80DE27B3',offset=0xE0),
            dict(tag='80DE27B6',offset=0x100),
            dict(tag='80DE27B1',offset=0x120),
        ],image_texture_references(image))

    def source(self):
        b=bytearray(1024);struct.pack_into('<Q',b,0,len(b));struct.pack_into('<q',b,24,104)
        struct.pack_into('<I',b,124,0x80802cf4)
        for at in (128+0x270,128+0x288):struct.pack_into('<IIQ',b,at,0xffffffff,1,0)
        return b

    def test_null_fields_do_not_become_hidden_or_guessed_states(self):
        rows=overrides(self.source());self.assertEqual(2,len(rows))
        self.assertTrue(all(r['target'] is None and r['status']=='absent' for r in rows))
        self.assertEqual(['field_270','field_288'],[r['field'] for r in rows])

    def test_only_typed_component_and_known_reference_encoding(self):
        b=self.source();struct.pack_into('<I',b,124,0x8080356e);self.assertEqual([],overrides(b))
        b=self.source();struct.pack_into('<I',b,128+0x270+4,0)
        with self.assertRaisesRegex(ValueError,'encoding'):overrides(b)

    def test_direct_chain_requires_wrapper_schema_and_digest(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);raw=root/'raw';raw.mkdir();b=self.source()
            struct.pack_into('<I',b,128+0x270,0x80a00001);(raw/'80A00000.bin').write_bytes(b)
            wrapper=bytearray(104);struct.pack_into('<Q',wrapper,0,len(wrapper));struct.pack_into('<I',wrapper,24,0x80a00002)
            (raw/'80A00001.bin').write_bytes(wrapper)
            meta=dict(sha256=sha(wrapper),metadata=dict(Reference=dict(Hash32=0x8080325a)));write(raw/'80A00001.json',meta)
            item=dict(inventory_hash=123,pattern='80A00003',resources=['80A00000'])
            report=discover(root,item);self.assertEqual('80A00002',report['program_overrides'][0]['program'])
            self.assertFalse(report['state_binding_verified']);self.assertFalse(report['texture_binding_verified'])
            meta['metadata']['Reference']['Hash32']=0;write(raw/'80A00001.json',meta)
            with self.assertRaisesRegex(ValueError,'schema'):discover(root,item)

    def grouped_source(self):
        b=self.source()+bytearray(1800)
        struct.pack_into('<Q',b,0,len(b))
        header=128+0x318;start=1104
        struct.pack_into('<Qq',b,header,2,start-header-24)
        struct.pack_into('<II',b,start-16,2,0)
        struct.pack_into('<I',b,start-8,0x8080b773)
        for i,key in enumerate((0x12345678,0xabcdef01)):
            at=start+i*0x2a8;struct.pack_into('<I',b,at+0x10,key)
            for relative in (0x200,0x218):struct.pack_into('<IIQ',b,at+relative,0xffffffff,1,0)
        struct.pack_into('<I',b,start+0x200,0x80a00001)
        struct.pack_into('<I',b,start+0x2a8+0x200,0x80a00002)
        return b

    def test_selected_variant_is_read_even_when_component_defaults_are_null(self):
        b=self.grouped_source()
        self.assertTrue(all(x['target'] is None for x in overrides(b)))
        a=content_overrides(b,'ABCDEF01')
        self.assertEqual('matched',a['status'])
        self.assertEqual('80A00002',a['links'][0]['target'])
        self.assertEqual('field_200',a['links'][0]['field'])
        self.assertIsNone(a['links'][1]['target'])
        self.assertEqual([],content_overrides(b,'76543210')['links'])

    def test_duplicate_or_wrong_variant_schema_fails_instead_of_borrowing_a_sibling(self):
        b=self.grouped_source();struct.pack_into('<I',b,1104+0x2a8+0x10,0x12345678)
        with self.assertRaisesRegex(ValueError,'Ambiguous'):content_overrides(b,'12345678')
        b=self.grouped_source();struct.pack_into('<I',b,1104-8,0)
        with self.assertRaisesRegex(ValueError,'schema'):content_overrides(b,'12345678')

    def test_graphics_texture_reference_is_decoded_from_typed_tables(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);(root/'raw').mkdir()
            def save(tag,b,schema):
                struct.pack_into('<Q',b,0,len(b));(root/'raw'/f'{tag}.bin').write_bytes(b)
                write(root/'raw'/f'{tag}.json',dict(sha256=sha(b),metadata=dict(Reference=dict(Hash32=schema))))
            b=bytearray(232);struct.pack_into('<Qq',b,0x20,1,176-0x20-24)
            struct.pack_into('<I',b,160,1);struct.pack_into('<I',b,168,0x80803bd7)
            struct.pack_into('<I',b,176+24,0x80a00002);save('80A00001',b,0x80803bc8)
            image=bytearray(148);struct.pack_into('<Qq',image,32,1,40)
            struct.pack_into('<I',image,80,1);struct.pack_into('<I',image,88,0x80803ed2)
            struct.pack_into('<Qq',image,96,1,24);struct.pack_into('<I',image,128,1)
            struct.pack_into('<I',image,136,0x80803ed5);struct.pack_into('<I',image,144,0x80a00003)
            save('80A00002',image,0x80803ecf)
            g=graphic_program(root,'80A00001')
            self.assertEqual([dict(tag='80A00003',offset=144)],g['layers'][0]['textures'])
            self.assertEqual([],g['required_tags']);self.assertFalse(g['render_semantics_verified'])
            # The same graphics layer can reference the other image format.
            struct.pack_into('<I',image,88,0x80803ed0)
            struct.pack_into('<I',image,136,0x80803ed4)
            save('80A00002',image,0x80803ecf)
            alternate=graphic_program(root,'80A00001')
            self.assertEqual(g['layers'][0]['textures'],alternate['layers'][0]['textures'])
            # A mismatched pair is corruption/unknown format, never a fallback.
            struct.pack_into('<I',image,136,0x80803ed5)
            with self.assertRaisesRegex(ValueError,'schema'):
                image_texture_references(image)
            struct.pack_into('<I',image,88,0x80803eff)
            with self.assertRaisesRegex(ValueError,'variant schema'):
                image_texture_references(image)


if __name__=='__main__':unittest.main()
