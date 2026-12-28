"""Source-backed named-channel checks; no game, old exporter or cached poses."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import hashlib
import json
from pathlib import Path
import struct
import sys
import unittest
from unittest.mock import patch

import numpy as np
import current_auxiliary_channels as current

TAGS=('80A8A19D','80A8A90C','80A8A927','80A8ABB0')


class CurrentNamedChannelTests(unittest.TestCase):
    artifacts={}

    @classmethod
    def setUpClass(cls):
        raw=_project_path(current.PROJECT/'build/weapon-pipe02-20261011/current-source/raw')
        receipts=sorted(raw.glob('extraction_*.json'))
        if not receipts:raise unittest.SkipTest('Fresh current raw extraction is required')
        cls.receipt_path=receipts[-1]
        # The same receipt admission as the main decoder keeps these tests tied
        # to the current package extraction, not a historical sample oracle.
        from current_pose_decoder import CurrentPoseDecoder
        decoder=CurrentPoseDecoder(raw,'80C3492F','80C3492E',cls.receipt_path)
        cls.native=decoder.native
        cls.sources={tag:decoder.read_raw(tag) for tag in TAGS}
        cls.parsed={tag:current.parse_named_channels(data) for tag,data in cls.sources.items()}

    def mutate(self,tag,offset,fmt,value):
        data=bytearray(self.sources[tag]);struct.pack_into(fmt,data,offset,value)
        return bytes(data)

    def test_all_four_actual_clips_every_half_frame_match_current_instructions(self):
        total=0
        for tag in TAGS:
            parsed=self.parsed[tag];times=np.arange((parsed['frames']-1)*2+1)/2
            arrays,report=current.sample_named_channels(self.sources[tag],times,self.native)
            total+=len(times)
            self.assertTrue(report['every_sample_two_poison_exact'])
            self.assertTrue(report['original_request_padding_poison_independent'])
            self.assertEqual(report['max_absolute_native_reference_error'],0.)
            self.assertEqual(arrays['named_source_values_xyzw'].shape,(len(times),len(parsed['names']),4))
            values=arrays['named_source_values_xyzw']
            self.assertTrue(np.isfinite(values).all())
            self.assertTrue(np.all(values[:,0,:]==0))
            if tag=='80A8A19D':
                self.assertEqual(report['named_hashes'],['2930A79C','6DA2A16C','E59BE3BD','88FB52AB'])
                self.assertTrue(np.all(values==0))
            else:
                self.assertEqual(report['named_hashes'],['2930A79C','BF5B9FCE'])
                self.assertGreater(float(values[:,1,:].max()),.1)
                self.assertTrue(np.all(values[:,1,:]==values[:,1,:1]))
            self.artifacts[tag]=(arrays,report)
        self.assertEqual(total,344)

    def test_bad_source_length_is_rejected(self):
        with self.assertRaisesRegex(ValueError,'length'):
            current.parse_named_channels(self.sources[TAGS[0]][:-1])

    def test_overlapping_missing_or_outside_namespace_mask_is_rejected(self):
        for value in (15,6,30):
            with self.subTest(mask=value),self.assertRaisesRegex(ValueError,'mask'):
                current.parse_named_channels(self.mutate(TAGS[0],0x118,'<I',value))

    def test_duplicate_names_are_rejected(self):
        from trace_action_graph import typed
        data=self.sources[TAGS[0]];rows=typed(data,0x90,4,0x80800070)
        with self.assertRaisesRegex(ValueError,'unique hashes'):
            current.parse_named_channels(self.mutate(TAGS[0],rows[1],'<I',int(self.parsed[TAGS[0]]['names'][0])))

    def test_compact_scalar_count_must_match_named_mask(self):
        p=self.parsed[TAGS[0]]['streams'][0]['payload']
        with self.assertRaisesRegex(ValueError,'ordinals'):
            current.parse_named_channels(self.mutate(TAGS[0],p+2,'<H',2))

    def test_wrong_scalar_version_and_source_frames_are_rejected(self):
        p=self.parsed[TAGS[1]]['streams'][0]['payload']
        for offset,fmt,value in ((p,'<H',1),(p+12,'<I',24)):
            with self.subTest(offset=offset),self.assertRaisesRegex(ValueError,'version/frame'):
                current.parse_named_channels(self.mutate(TAGS[1],offset,fmt,value))

    def test_unknown_scalar_selector_mode_is_rejected(self):
        p=self.parsed[TAGS[1]]['streams'][0]['arrays'][0]['data_offset']
        for selector in (0,0xc000):
            with self.subTest(selector=selector),self.assertRaisesRegex(ValueError,'selector mode'):
                current.parse_named_channels(self.mutate(TAGS[1],p,'<H',selector))

    def test_scalar_block_cannot_escape_source_samples(self):
        p=self.parsed[TAGS[1]]['streams'][0]['arrays'][0]['data_offset']
        with self.assertRaisesRegex(ValueError,'samples exceed'):
            current.parse_named_channels(self.mutate(TAGS[1],p,'<H',0x4001))

    def test_unreferenced_source_samples_are_not_silently_dropped(self):
        p=self.parsed[TAGS[1]]['streams'][0]['arrays'][0]['data_offset']
        with self.assertRaisesRegex(ValueError,'ownership'):
            current.parse_named_channels(self.mutate(TAGS[1],p,'<H',0x8000))

    def test_nonfinite_scalar_or_vector_quantization_is_rejected(self):
        for stream in self.parsed[TAGS[1]]['streams']:
            for row in stream['arrays']:
                if row['element_class']=='8080000F':
                    with self.subTest(pointer=stream['pointer'],offset=row['data_offset']),self.assertRaisesRegex(ValueError,'Nonfinite'):
                        current.parse_named_channels(self.mutate(TAGS[1],row['data_offset'],'<f',float('nan')))

    def test_wrong_array_schema_is_rejected_before_native_execution(self):
        # The serialized array header stores its element schema at payload-8.
        p=self.parsed[TAGS[1]]['streams'][0]['arrays'][0]['data_offset']-8
        with self.assertRaises((ValueError,AssertionError)):
            current.parse_named_channels(self.mutate(TAGS[1],p,'<I',0x8080000A))

    def test_vector_selector_and_time_must_match_bounded_source_contract(self):
        rows=self.parsed[TAGS[1]]['streams'][1]['arrays']
        for offset,fmt,value in ((rows[6]['data_offset'],'<h',2),(rows[2]['data_offset'],'<B',23)):
            with self.subTest(offset=offset),self.assertRaisesRegex(ValueError,'Named vector'):
                current.parse_named_channels(self.mutate(TAGS[1],offset,fmt,value))

    def test_nonfinite_empty_negative_or_outside_source_time_is_rejected(self):
        for times in ([],[-.1],[96.01],[float('nan')],[float('inf')],[[0,1]]):
            with self.subTest(times=times),self.assertRaisesRegex(ValueError,'times'):
                current.sample_named_channels(self.sources[TAGS[0]],times,self.native)

    def test_changed_current_native_image_identity_is_rejected(self):
        native=copy.copy(self.native);native.sha256='0'*64
        with self.assertRaisesRegex(ValueError,'image changed'):
            current.CurrentNamedChannelsVM(native)

    def test_missing_original_consumer_cannot_pass_as_zero_source_vector(self):
        vm=current.CurrentNamedChannelsVM(self.native);parsed=self.parsed[TAGS[1]]
        vm.bind(self.sources[TAGS[1]],parsed);execute=vm.execute
        def omit_vector(function,args,xmm=None):
            if function!=0x60DD60:return execute(function,args,xmm)
        with patch.object(vm,'execute',side_effect=omit_vector),self.assertRaisesRegex(ValueError,'fully and exactly written'):
            vm.sample_named(parsed,.5,0x7fc0a5a5)

    def test_unknown_physical_and_gameplay_bindings_remain_explicitly_open(self):
        flags=current.capability()
        for flag in ('physical_named_owner','bone_assignment','gameplay_semantics','auxiliary_pose_combination','whole_clip_decoded'):
            self.assertFalse(flags[flag])


def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--out',type=Path)
    args=parser.parse_args()
    if args.out:args.out.mkdir(parents=True,exist_ok=False)
    suite=unittest.defaultTestLoader.loadTestsFromTestCase(CurrentNamedChannelTests)
    result=unittest.TextTestRunner(verbosity=2).run(suite)
    if args.out:
        records=[]
        for tag,(arrays,report) in CurrentNamedChannelTests.artifacts.items():
            target=args.out/(tag+'.current_named_source.npz');np.savez_compressed(target,**arrays)
            report['npz_sha256']=hashlib.sha256(target.read_bytes()).hexdigest();report['hash']=tag
            (args.out/(tag+'.json')).write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
            records.append(dict(hash=tag,samples=report['samples'],source_sha256=report['source_sha256'],
                native_error=report['max_absolute_native_reference_error'],npz_sha256=report['npz_sha256']))
        receipt=dict(status='PASS' if result.wasSuccessful() else 'FAIL',tests=result.testsRun,
            failures=[dict(test=str(t),traceback=v) for t,v in result.failures],
            errors=[dict(test=str(t),traceback=v) for t,v in result.errors],skipped=[str(t) for t,_ in result.skipped],
            original_image_sha256=current.IMAGE_SHA,samples=sum(r['samples'] for r in records),sources=records,
            tools={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in (_project_path(Path(__file__)),_project_path(Path(current.__file__)))},
            extraction_receipt=str(getattr(CurrentNamedChannelTests,'receipt_path','')),
            capability=current.capability())
        (args.out/'receipt.json').write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf-8')
    return 0 if result.wasSuccessful() else 1


if __name__=='__main__':sys.exit(main())
