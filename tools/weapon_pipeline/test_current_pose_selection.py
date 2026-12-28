"""Current native selection: prefix identity, bit boundaries, and source rows."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import struct
import unittest
from pathlib import Path
import current_pose_selection as current


class CurrentSelectionTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        folder=_project_path(current.PROJECT/'build/weapon-pipe02-20261011/current-source/raw')
        if not (folder/'80A8A19D.bin').exists():
            raise unittest.SkipTest('Current source extraction required')
        cls.clip=(folder/'80A8A19D.bin').read_bytes()
        cls.rig=(folder/'80C3492F.bin').read_bytes()
        cls.native=current.CurrentNativeIndex(current.IMAGE,expected_sha=current.IMAGE_SHA)
        cls.vm=current.SelectionVM(cls.native)
        cls.offsets=current.typed(cls.clip,0x170,8,0x80808C5F)

    def check(self,clip,targets):
        count,expected=current.reference_mask(current.groups(clip),targets)
        self.assertEqual(self.vm.select(clip,targets),expected)
        self.assertEqual(self.vm.select(clip,targets,0x5A),expected)
        self.assertEqual(sum(v.bit_count() for v in expected),count)
        return count

    def test_actual_auxiliary_rows_have_native_control_bits(self):
        report=current.select(self.clip,self.rig,self.native,self.vm)
        self.assertEqual(report['admitted_control_count'],79)
        self.assertEqual(report['source_rows'],[
            dict(source_ordinal=0,mask_bit=5,active=True),
            dict(source_ordinal=1,mask_bit=6,active=True)])
        self.assertFalse(report['whole_clip_decoded'])

    def test_first_mismatch_stops_even_if_later_names_match(self):
        targets=list(current.groups(self.rig,True))
        for ordinal in range(len(targets)):
            changed=list(targets)
            name,count,flags=changed[ordinal]
            changed[ordinal]=(name^1,count,flags)
            expected=sum(g[1] for g in current.groups(self.clip)[:ordinal])
            self.assertEqual(self.check(self.clip,changed),expected)

    def test_counts_come_from_clip_not_destination_and_cross_word_boundaries(self):
        for count in (1,31,32,33,63,64,65,79,1022,1023):
            with self.subTest(count=count):
                clip=bytearray(self.clip)
                struct.pack_into('<H',clip,self.offsets[0]+4,count)
                name,_,flags=current.groups(clip)[0]
                self.assertEqual(self.check(bytes(clip),[(name,1,flags)]),count)

    def test_native_mask_clamps_to_1023_and_accepts_empty_prefix(self):
        clip=bytearray(self.clip)
        for offset in self.offsets:struct.pack_into('<H',clip,offset+4,1023)
        self.assertEqual(self.check(bytes(clip),current.groups(clip)),1023)
        self.assertEqual(self.check(self.clip,[]),0)

    def test_inactive_and_invalid_auxiliary_bits_do_not_become_bone_indices(self):
        collection=current.resource(self.clip,0x30)[1]
        row=current.typed(self.clip,collection,64,0x80808B2D)[0]
        clip=bytearray(self.clip)
        struct.pack_into('<h',clip,row+2,79)
        report=current.select(bytes(clip),self.rig,self.native,self.vm)
        self.assertFalse(report['source_rows'][0]['active'])
        for bit in (-1,1024):
            struct.pack_into('<h',clip,row+2,bit)
            with self.assertRaisesRegex(ValueError,'out of mask range'):
                current.select(bytes(clip),self.rig,self.native,self.vm)


if __name__=='__main__':unittest.main()
