"""Source-authored random outputs: ownership, old/latest parity, native VM."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import struct
import unittest
from source_animation_random import decode_sequence, bindings


ROOT=_project_path(Path(__file__)).resolve().parents[2]
EVIDENCE=_project_path(ROOT/'build/ads-fire-live-blend-20261006/firing-input')


class SequenceTests(unittest.TestCase):
    def setUp(self):
        self.raw=(EVIDENCE/'random-sequence/raw/80C44E6C.bin').read_bytes()
        self.report=decode_sequence(self.raw,'80C44E6C')

    def test_old_latest_preserve_each_authored_output_and_weight(self):
        old=decode_sequence((EVIDENCE/'old-random-writers/80EFB1F6.bin').read_bytes(),'80EFB1F6')
        signature=lambda r:[(c['child_index'],c['channel'],c['value'],c['weight_bits']) for c in r['choices']]
        self.assertEqual(signature(self.report),signature(old))
        self.assertFalse(self.report['native_sequence_scheduler_verified'])

    def test_wrong_group_child_rejected(self):
        raw=bytearray(self.raw);struct.pack_into('<H',raw,self.report['choices'][0]['child_offset'],0)
        with self.assertRaisesRegex(ValueError,'child reference'):decode_sequence(raw,'80C44E6C')

    def test_nonfinite_weight_rejected(self):
        raw=bytearray(self.raw);struct.pack_into('<f',raw,self.report['choices'][0]['weight_offset'],float('nan'))
        with self.assertRaisesRegex(ValueError,'weight'):decode_sequence(raw,'80C44E6C')

    def test_forte_owned_clip_event_and_grenade_absence(self):
        folder=EVIDENCE/'random-sequence'
        forte=bindings('E:/A1/weapons/workbench/531591352/runs/794de7ba8596',folder)
        grenade=bindings('E:/A1/weapons/workbench/3993415705/runs/c9cd61ebf1cf',folder)
        self.assertEqual([r['clip'] for r in forte['bindings']],['80A8A16F','80A8A179'])
        self.assertEqual(grenade['bindings'],[])


if __name__=='__main__':unittest.main()
