"""Fresh actual auxiliary source rows, original consumers and poisoned output."""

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
import current_auxiliary_pose as current

TAGS=('80A8A19D','80A8A90C','80A8A927','80A8ABB0')


class CurrentAuxiliaryPoseTests(unittest.TestCase):
    artifacts={}
    @classmethod
    def setUpClass(cls):
        from current_pose_decoder import CurrentPoseDecoder
        raw=_project_path(current.PROJECT/'build/weapon-pipe02-20261011/current-source/raw')
        receipts=sorted(raw.glob('extraction_*.json'))
        if not receipts:raise RuntimeError('Fresh current raw extraction is required')
        cls.receipt_path=receipts[-1]
        decoder=CurrentPoseDecoder(raw,'80C3492F','80C3492E',cls.receipt_path)
        cls.native=decoder.native;cls.sources={tag:decoder.read_raw(tag) for tag in TAGS}
        cls.parsed={tag:current.parse_source_rows(data) for tag,data in cls.sources.items()}

    def mutate(self,tag,offset,fmt,value):
        data=bytearray(self.sources[tag]);struct.pack_into(fmt,data,offset,value);return bytes(data)

    def test_four_actual_clips_every_half_frame_and_two_poison_patterns(self):
        total=0
        for tag in TAGS:
            parsed=self.parsed[tag];times=np.arange((parsed['frames']-1)*2+1)/2
            arrays,report=current.sample_source_rows(self.sources[tag],times,self.native)
            self.assertTrue(report['every_sample_two_poison_exact'])
            self.assertTrue(report['original_getters_executed'])
            self.assertTrue(report['original_quaternion_normalization_executed'])
            self.assertLessEqual(report['max_absolute_native_reference_error'],4e-6)
            poses=arrays['auxiliary_source_poses_xyzw_xyzs'];weights=arrays['auxiliary_source_weights_raw38_raw40']
            self.assertEqual(poses.shape,(len(times),parsed['count'],8))
            self.assertEqual(weights.shape,(len(times),parsed['count'],2))
            self.assertTrue(np.isfinite(poses).all() and np.isfinite(weights).all())
            np.testing.assert_allclose(np.sum(poses[:,:,:4]**2,axis=2),1,atol=4e-6,rtol=0)
            if tag=='80A8A927':
                self.assertTrue(np.all(weights[:,0,0]==0))
                self.assertGreater(float(np.max(np.abs(poses[:,0]-poses[0,0]))),.1)
            self.artifacts[tag]=(arrays,report);total+=len(times)
        self.assertEqual(total,344)

    def test_invalid_source_length_is_rejected(self):
        with self.assertRaisesRegex(ValueError,'length'):current.parse_source_rows(self.sources[TAGS[0]][:-1])

    def test_absent_source_streams_are_not_filled_with_identity(self):
        for pointer in (0x30,0x38,0x40,0x48):
            with self.subTest(pointer=pointer),self.assertRaisesRegex(ValueError,'missing|absent'):
                current.parse_source_rows(self.mutate(TAGS[0],pointer,'<q',0))

    def test_negative_or_outside_original_mask_index_is_rejected(self):
        offset=self.parsed[TAGS[0]]['rows'][0]+2
        for value in (-1,1024):
            with self.subTest(value=value),self.assertRaisesRegex(ValueError,'mask bit'):
                current.parse_source_rows(self.mutate(TAGS[0],offset,'<h',value))

    def test_source_row_count_cannot_escape_bounded_requests(self):
        offset=self.parsed[TAGS[0]]['row_collection']
        with self.assertRaisesRegex(ValueError,'row count'):
            current.parse_source_rows(self.mutate(TAGS[0],offset,'<I',0))

    def test_wrong_typed_row_schema_is_rejected(self):
        offset=self.parsed[TAGS[0]]['rows'][0]-8
        with self.assertRaisesRegex(ValueError,'array class'):
            current.parse_source_rows(self.mutate(TAGS[0],offset,'<I',0x8080000A))

    def test_incomplete_srt_components_are_not_filled_from_primary(self):
        p=self.parsed[TAGS[2]]['srt']['payload']
        for relative in (2,4,6):
            with self.subTest(relative=relative),self.assertRaisesRegex(ValueError,'fully supply'):
                current.parse_source_rows(self.mutate(TAGS[2],p+relative,'<H',1))

    def test_scalar_source_count_must_match_actual_row_ordinal_namespace(self):
        p=self.parsed[TAGS[0]]['weights'][0]['payload']
        with self.assertRaisesRegex(ValueError,'row count'):
            current.parse_source_rows(self.mutate(TAGS[0],p+2,'<H',1))

    def test_unknown_scalar_type_and_selector_are_rejected(self):
        stream=self.parsed[TAGS[0]]['weights'][0]
        for offset,value in ((stream['payload'],3),(stream['arrays'][0]['data_offset'],0xc000)):
            with self.subTest(offset=offset),self.assertRaisesRegex(ValueError,'Unsupported'):
                current.parse_source_rows(self.mutate(TAGS[0],offset,'<H',value))

    def test_zero_curve_selector_and_broken_time_coverage_are_rejected(self):
        stream=self.parsed[TAGS[3]]['srt']
        for row,fmt,value in ((stream['arrays'][-1],'<h',0),(stream['arrays'][2],'<B',0)):
            with self.subTest(offset=row['data_offset']),self.assertRaisesRegex(ValueError,'selector|time coverage'):
                current.parse_source_rows(self.mutate(TAGS[3],row['data_offset'],fmt,value))

    def test_dense_selector_cannot_alias_another_source_track(self):
        stream=self.parsed[TAGS[3]]['srt'];p=stream['arrays'][-1]['data_offset']
        # This actual source has rotation selector -1 and translation -91.
        # Pointing the latter at the former must fail exact sample ownership.
        with self.assertRaisesRegex(ValueError,'ownership'):
            current.parse_source_rows(self.mutate(TAGS[3],p+4*2,'<h',-1))

    def test_nonfinite_srt_and_scalar_quantization_are_rejected(self):
        for stream in (self.parsed[TAGS[0]]['weights'][0],self.parsed[TAGS[0]]['srt']):
            for row in stream['arrays']:
                if row['element_class']=='8080000F':
                    with self.subTest(pointer=stream['pointer'],offset=row['data_offset']),self.assertRaisesRegex(ValueError,'Nonfinite'):
                        current.parse_source_rows(self.mutate(TAGS[0],row['data_offset'],'<f',float('nan')))

    def test_bad_times_are_rejected_before_original_consumer(self):
        for values in ([],[-.5],[97],[float('nan')],[float('inf')],[[0,1]]):
            with self.subTest(values=values),self.assertRaisesRegex(ValueError,'times'):
                current.sample_source_rows(self.sources[TAGS[0]],values,self.native)

    def test_changed_current_image_is_rejected(self):
        native=copy.copy(self.native);native.sha256='0'*64
        with self.assertRaisesRegex(ValueError,'image changed'):current.CurrentAuxiliaryPoseVM(native)

    def test_omitted_original_srt_consumer_is_detected(self):
        vm=current.CurrentAuxiliaryPoseVM(self.native);parsed=self.parsed[TAGS[1]]
        vm.bind_rows(self.sources[TAGS[1]],parsed)
        with patch.object(vm,'invoke_srt'),self.assertRaisesRegex(ValueError,'fully written'):
            vm.sample_rows(parsed,.5,0x7fc0a5a5,0xa5)

    def test_physical_mask_selection_and_final_composition_stay_open(self):
        flags=current.capability()
        for key in ('active_mask_selected','runtime_collection_built','primary_control_combination','physical_owner_bound','bone_assignment','whole_clip_decoded'):
            self.assertFalse(flags[key])


def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--out',type=Path,required=True);args=parser.parse_args()
    args.out.mkdir(parents=True,exist_ok=False)
    result=unittest.TextTestRunner(verbosity=2).run(unittest.defaultTestLoader.loadTestsFromTestCase(CurrentAuxiliaryPoseTests))
    sources=[]
    for tag,(arrays,report) in CurrentAuxiliaryPoseTests.artifacts.items():
        target=args.out/(tag+'.current_auxiliary_source.npz');np.savez_compressed(target,**arrays)
        report.update(hash=tag,npz_sha256=hashlib.sha256(target.read_bytes()).hexdigest())
        (args.out/(tag+'.json')).write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
        sources.append({k:report[k] for k in ('hash','source_sha256','npz_sha256','samples','rows','max_absolute_native_reference_error')})
    passed=result.wasSuccessful() and len(sources)==4 and not result.skipped
    receipt=dict(status='PASS' if passed else 'FAIL',tests=result.testsRun,samples=sum(s['samples'] for s in sources),
        failures=[dict(test=str(t),traceback=v) for t,v in result.failures],errors=[dict(test=str(t),traceback=v) for t,v in result.errors],
        skipped=[str(t) for t,_ in result.skipped],sources=sources,current_image_sha256=current.IMAGE_SHA,
        extraction_receipt=str(getattr(CurrentAuxiliaryPoseTests,'receipt_path','')),
        tool_sha256={str(p.relative_to(current.PROJECT)):hashlib.sha256(p.read_bytes()).hexdigest() for p in (_project_path(Path(__file__)).resolve(),_project_path(Path(current.__file__)).resolve())},capability=current.capability())
    (args.out/'receipt.json').write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf-8')
    return 0 if passed else 1


if __name__=='__main__':sys.exit(main())
