import hashlib
import os
from pathlib import Path
import struct
import unittest
import xml.etree.ElementTree as ET

from source_sound_events import decode, selected_events


class SoundEventTests(unittest.TestCase):
    def fixture(self, entry=1, companion=2):
        data=bytearray(48)
        struct.pack_into('<QII',data,0,len(data),entry,companion)
        struct.pack_into('<I',data,24,0x80abcdef)
        meta=dict(metadata=dict(Reference=dict(Hash32=0x80809738)),
                  sha256=hashlib.sha256(data).hexdigest())
        nodes={i:ET.fromstring('<object name="CAkEvent"/>') for i in (1,2,3)}
        return data,meta,nodes,'80ABCDEF'

    def test_owned_events_exclude_unrelated_bank_event(self):
        args=self.fixture(); binding=decode(*args)
        self.assertEqual([1,2],[i for i,_ in selected_events(args[2],binding)])
        self.assertTrue(binding['event_selection_verified'])
        self.assertFalse(binding['sequence_dispatch_verified'])

    def test_unset_companion_and_duplicate_do_not_add_events(self):
        for value in (0,0xffffffff,0x811c9dc5,1):
            args=self.fixture(companion=value)
            self.assertEqual([1],[i for i,_ in selected_events(args[2],decode(*args))])

    def test_missing_entry_does_not_fall_back_to_other_bank_events(self):
        args=self.fixture(entry=9)
        with self.assertRaisesRegex(ValueError,'entry event absent'):decode(*args)
        args=self.fixture(companion=9)
        with self.assertRaisesRegex(ValueError,'companion event absent'):decode(*args)
        args=self.fixture(entry=0)
        with self.assertRaisesRegex(ValueError,'Missing sound entry'):decode(*args)

    def test_animation_marker_uses_entry_and_does_not_play_companion(self):
        from bind_native_audio import event_root
        args=self.fixture()
        args[2][1].append(ET.fromstring('<field name="ulActionID" value="4"/>'))
        args[2][4]=ET.fromstring('<object name="CAkActionPlay"><field name="idExt" value="5"/></object>')
        with self.assertRaisesRegex(ValueError,'Ambiguous'):event_root(args[2])
        self.assertEqual(5,event_root(args[2],decode(*args)))
        args[2][4].set('name','CAkActionStop')
        with self.assertRaisesRegex(ValueError,'Layered or non-play'):event_root(args[2],decode(*args))

    def test_schema_checksum_envelope_and_bank_are_checked(self):
        args=list(self.fixture());args[1]['metadata']['Reference']['Hash32']=0x80809802
        with self.assertRaisesRegex(ValueError,'schema'):decode(*args)
        args=list(self.fixture());args[0][16]=1
        with self.assertRaisesRegex(ValueError,'checksum'):decode(*args)
        args=list(self.fixture());args[3]='80ABCDE0'
        with self.assertRaisesRegex(ValueError,'bank reference'):decode(*args)
        args=list(self.fixture());struct.pack_into('<Q',args[0],0,100)
        args[1]['sha256']=hashlib.sha256(args[0]).hexdigest()
        with self.assertRaisesRegex(ValueError,'envelope'):decode(*args)

    @unittest.skipUnless(os.environ.get('D2_GAMEPLAY_WORKBENCH'),'Requires original resources')
    def test_real_fusion_owns_charge_entry_companion_fire_and_cooldown(self):
        from source_motion import read
        from bind_mountaintop_audio import field
        source=Path(os.environ['D2_GAMEPLAY_WORKBENCH'])/'1393021133/runs/cbaa1fa68104/source'
        tree=ET.fromstring('<banks>'+(source/'audio_sequences/runtime_banks.xml').read_text(encoding='utf-8')+'</banks>')
        banks={Path(b.get('filename')).stem:{field(n,'ulID'):n for n in b.findall('./object[@name="HircChunk"]/list/object')} for b in tree}
        for sound,entry,companion in [('80A60E40','AADB78D0','30DD91BC'),
                                      ('80A60E43','5FAFAA9D','F5BE559F'),
                                      ('80D4C370','48F8193D',None),
                                      ('80A60E46','BF31AEDA',None)]:
            data=(source/'raw'/f'{sound}.bin').read_bytes()
            bank=f'{struct.unpack_from("<I",data,24)[0]:08X}'
            binding=decode(data,read(source/'raw'/f'{sound}.json'),banks[bank],bank)
            self.assertEqual(entry,binding['entry_event'])
            self.assertEqual(companion,binding['companion_event'])


if __name__=='__main__':unittest.main()
