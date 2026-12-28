import json
import gzip
from pathlib import Path
import struct
import tempfile
import unittest
import numpy as np
from source_motion import discover,write,validate_binding,component_body,validate_destination,source_names,content_group_inputs
from export_animations import local_channels

class SourceMotionTests(unittest.TestCase):
    def test_content_group_tokens_are_typed_rows_not_byte_scan_or_shared_defaults(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);(root/'raw').mkdir();b=bytearray(4096)
            struct.pack_into('<Q',b,0,len(b));struct.pack_into('<q',b,24,104);struct.pack_into('<I',b,124,0x80802cf4)
            at=128+0x318;row=1408
            struct.pack_into('<Qq',b,at,1,row-at-24);struct.pack_into('<I',b,row-16,1);struct.pack_into('<I',b,row-8,0x8080b773)
            struct.pack_into('<III',b,row+16,123,0x11111111,0x22222222)
            struct.pack_into('<III',b,2000,999,0x11111111,0x33333333) # not a table row
            (root/'raw/AAAAAAAA.bin').write_bytes(b);item=dict(resources=['AAAAAAAA'],content_group='0000007B')
            got=content_group_inputs(root,item)
            self.assertEqual('22222222',got['tokens']['18']['hash']);self.assertFalse(got['consumer_mapping_verified'])
            item['content_group']='000003E7';self.assertEqual('no_matching_row',content_group_inputs(root,item)['status'])
            struct.pack_into('<I',b,row-8,0x80801111);(root/'raw/AAAAAAAA.bin').write_bytes(b)
            with self.assertRaisesRegex(ValueError,'row schema'):content_group_inputs(root,item)

    def test_symbol_labels_come_from_hashes_not_weapon_family(self):
        with tempfile.TemporaryDirectory() as tmp:
            path=Path(tmp)/'words.gz'
            with gzip.open(path,'wt',encoding='utf-8') as f:f.write('b_barrel\nreload_enter\nother\n')
            labels=source_names(['752D6334','12CFA0E5','12345678'],path)
            self.assertEqual(['b_barrel'],labels['752D6334'])
            self.assertEqual(['reload_enter'],labels['12CFA0E5'])
            self.assertNotIn('12345678',labels)
    def fixture(self,root,seed=0):
        tags=[f'{0x90000000+seed+i:08X}' for i in range(6)]
        skeleton,rig,action,bank,registry,selector=tags
        write(root/'catalog.json',dict(items=[dict(inventory_hash=seed,pattern='UNREGISTERED',skeleton=skeleton,resources=tags[:3])]))
        for tag,cls in zip(tags,[0x808081de,0x80808b5f,0x808025f8]):
            b=bytearray(512);struct.pack_into('<Q',b,0,len(b));struct.pack_into('<q',b,24,104)
            struct.pack_into('<I',b,124,cls)
            if tag==action:
                struct.pack_into('<I',b,132,0x80802613)
                for offset,value in zip([0xa8,0xac,0xb4],tags[3:]):struct.pack_into('<I',b,128+offset,int(value,16))
            (root/'raw').mkdir(exist_ok=True);(root/'raw'/f'{tag}.bin').write_bytes(b)
            write(root/'raw'/f'{tag}.json',dict(metadata=dict(Reference=dict(Hash32=0x80809b06))))
        return tags

    def test_resource_ids_and_inventory_ids_are_not_allowlists(self):
        for seed in (7,109876):
            with tempfile.TemporaryDirectory() as tmp:
                root=Path(tmp);tags=self.fixture(root,seed);result=discover(root)
                self.assertEqual(tags[3],result['resources']['bank']['tag'])
                self.assertEqual(tags[5],result['resources']['selector']['tag'])
                self.assertFalse(result['identity_allowlist_used'])
                self.assertEqual(128+0xb4,result['edges'][-1]['offset'])

    def test_lookalike_raw_reference_is_not_an_owned_binding(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);tags=self.fixture(root);p=root/'raw'/f'{tags[2]}.bin'
            b=bytearray(p.read_bytes());struct.pack_into('<I',b,124,0x80801111);p.write_bytes(b)
            with self.assertRaisesRegex(ValueError,'Missing source components'):discover(root)

    def test_destination_schema_must_match_even_when_tag_resolves(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);tags=self.fixture(root)
            with self.assertRaisesRegex(ValueError,'expected'):
                validate_destination(root,dict(tag=tags[0],expected_schema='8080289F'))

    def test_bone_mapping_ignores_indices_and_bind_coordinates(self):
        source=[dict(index=0,parent=-1,hash='000000AA'),dict(index=1,parent=0,hash='000000BB'),dict(index=2,parent=0,hash='000000CC')]
        model=[dict(index=0,parent=-1,hash='aa',position=[50,1,2]),dict(index=1,parent=0,hash='CC'),dict(index=2,parent=0,hash='000000BB')]
        self.assertEqual({'0':0,'1':2,'2':1},validate_binding(source,model))
        model[2]['parent']=1
        with self.assertRaisesRegex(ValueError,'ancestry'):validate_binding(source,model)
        model[2]['hash']='000000CC'
        with self.assertRaisesRegex(ValueError,'Ambiguous'):validate_binding(source,model)

    def test_object_space_does_not_subtract_arbitrary_bone_two_as_camera(self):
        bones=[dict(index=i,parent=-1 if i==0 else 0,hash=f'{i:08X}',rotation=[0,0,0,1],position=[i,0,0],scale=1) for i in range(3)]
        poses=np.array([[[0,0,0,1,i,0,0,1] for i in range(3)]],dtype=float)
        rig=dict(source=bones,bone_names={str(i):str(i) for i in range(3)},units_per_metre=38)
        channels,error,_=local_channels(poses,bones,rig,None)
        self.assertLess(error,1e-10)
        for b in channels.values():np.testing.assert_allclose(b['position'],0,atol=1e-10)
        poses[0,2,4]+=2
        channels,error,_=local_channels(poses,bones,rig,None)
        np.testing.assert_allclose(channels['0']['position'],0,atol=1e-10)
        self.assertGreater(np.linalg.norm(channels['2']['position']),70)

    def test_bad_relative_pointer_fails_before_schema_dispatch(self):
        data=bytearray(40);struct.pack_into('<Q',data,0,40);struct.pack_into('<q',data,24,10000)
        with self.assertRaisesRegex(ValueError,'outside'):component_body(data)

if __name__=='__main__':unittest.main()
