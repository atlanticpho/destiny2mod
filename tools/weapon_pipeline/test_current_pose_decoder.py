"""Current raw admission and bounded solver checks; never uses old outputs."""
import copy
import json
from pathlib import Path
import struct
import tempfile
import unittest
from unittest.mock import patch

import numpy as np
import current_pose_decoder as current


class CurrentPoseAdmissionTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.raw=current.PROJECT/'build/weapon-pipe02-20261011/current-source/raw'
        receipts=sorted(cls.raw.glob('extraction_*.json'))
        if not receipts:
            raise unittest.SkipTest('Fresh current extraction is required for source-backed checks')
        cls.decoder=current.CurrentPoseDecoder(cls.raw,'80C3492F','80C3492E',receipts[-1])

    def mutated_decoder(self, folder, tag, change):
        decoder=copy.copy(self.decoder)
        decoder.raw=Path(folder)
        decoder.rows=copy.deepcopy(decoder.rows)
        data=bytearray(self.decoder.read_raw(tag))
        change(data)
        data=bytes(data)
        (decoder.raw/(tag+'.bin')).write_bytes(data)
        decoder.rows[tag]['sha256']=current.sha(data)
        decoder.rows[tag]['bytes']=len(data)
        return decoder

    def test_current_actual_79_source_controls_and_original_math_are_finite(self):
        arrays,report=self.decoder.sample('80A8A19D',[0,.5,96],include_named_channels=True,include_auxiliary_source_rows=True)
        self.assertEqual(arrays['conditional_primary_object_poses_xyzw_xyzs'].shape,(3,79,8))
        self.assertTrue(np.isfinite(arrays['conditional_primary_object_poses_xyzw_xyzs']).all())
        self.assertTrue(report['poison_independence'])
        self.assertTrue(all(a['output_bytes_written']==79*32 and a['live_nonroot_reads_before_write']==0 for a in report['audits']))
        self.assertTrue(report['auxiliary_streams'])
        self.assertFalse(report['whole_clip_decoded'])
        self.assertFalse(self.decoder.provenance['whole_weapon_export_allowed'])
        self.assertEqual(arrays['named_source_values_xyzw'].shape[0],3)
        self.assertTrue(report['named_source_channels']['every_sample_two_poison_exact'])
        self.assertEqual(report['named_source_channels']['max_absolute_native_reference_error'],0)
        self.assertTrue(report['source_auxiliary_rows_requested'])
        self.assertEqual(arrays['auxiliary_source_poses_xyzw_xyzs'].shape,(3,2,8))
        self.assertEqual(arrays['auxiliary_source_weights_raw38_raw40'].shape,(3,2,2))
        self.assertTrue(report['source_auxiliary_rows']['every_sample_two_poison_exact'])
        self.assertLessEqual(report['source_auxiliary_rows']['max_absolute_native_reference_error'],4e-6)
        self.assertFalse(report['source_auxiliary_rows']['capability']['active_mask_selected'])
        self.assertFalse(report['source_auxiliary_rows']['capability']['primary_control_combination'])
        self.assertEqual(arrays['auxiliary_source_active_mask'].tolist(),[True,True])
        self.assertEqual(report['source_auxiliary_selection']['admitted_control_count'],79)
        self.assertTrue(report['source_auxiliary_selection']['native_reference_exact'])
        self.assertFalse(report['source_auxiliary_selection']['source_row_selection_applied_to_final_pose'])
        self.assertTrue(all(not row['applied'] for row in report['auxiliary_streams']))

    def test_nonfinite_negative_and_out_of_source_times_are_rejected(self):
        for times in ([],[-.1],[96.001],[float('nan')],[float('inf')],[[0,1]]):
            with self.subTest(times=times),self.assertRaises(ValueError):
                self.decoder.sample('80A8A19D',times)

    def test_source_hash_mismatch_and_path_like_identity_are_rejected(self):
        with tempfile.TemporaryDirectory() as folder:
            decoder=self.mutated_decoder(folder,'80A8A19D',lambda data:data.__setitem__(0x120,data[0x120]^1))
            decoder.rows['80A8A19D']['sha256']=self.decoder.rows['80A8A19D']['sha256']
            with self.assertRaisesRegex(ValueError,'differs from extraction'):
                decoder.read_raw('80A8A19D')
            for tag in ('../80A8A19D','C:/80A8A19D','80A8A19D.bin'):
                with self.assertRaises(ValueError):decoder.read_raw(tag)

    def test_actual_composition_flag_does_not_inherit_stream_mode_semantics(self):
        with tempfile.TemporaryDirectory() as folder:
            decoder=self.mutated_decoder(folder,'80A8A19D',lambda data:data.__setitem__(0x181,1))
            with self.assertRaisesRegex(NotImplementedError,'composition'):
                decoder.inspect('80A8A19D')
        # Changing only the stream encoding mode must not invent an additive
        # classification; the actual composition byte remains independent.
        with tempfile.TemporaryDirectory() as folder:
            decoder=self.mutated_decoder(folder,'80A8A19D',lambda data:struct.pack_into('<H',data,0x146,1))
            _,header=decoder.inspect('80A8A19D')
            self.assertEqual(header['mode_raw'],1)

    def test_equal_counts_do_not_admit_wrong_ordered_source_groups(self):
        decoder=copy.copy(self.decoder)
        decoder.groups=list(reversed(decoder.groups))
        with self.assertRaisesRegex(ValueError,'ordered'):
            decoder.inspect('80A8A19D')

    def test_sparse_lanes_are_not_filled_from_defaults_or_identity(self):
        actual=current.codec.evaluate_clip
        def sparse(*args,**kwargs):
            values,mask=actual(*args,**kwargs)
            mask[1,0]=False
            return values,mask
        with patch.object(current.codec,'evaluate_clip',side_effect=sparse):
            with self.assertRaisesRegex(NotImplementedError,'Sparse primary'):
                self.decoder.inspect('80A8A19D')

    def test_solver_rejects_invalid_extent_before_original_execution(self):
        before=self.decoder.vm.count
        for values in (np.zeros((78,8)),np.zeros((79,7)),np.full((79,8),np.nan)):
            with self.assertRaises(ValueError):self.decoder.vm.solve(values)
        self.assertEqual(before,self.decoder.vm.count)

    def test_existing_output_is_never_replaced_even_if_it_looks_compatible(self):
        with tempfile.TemporaryDirectory() as folder:
            output=Path(folder)/'user'
            output.mkdir()
            sentinel=output/'80A8A19D.current_primary.npz'
            sentinel.write_bytes(b'user-edited')
            with self.assertRaises(FileExistsError):
                current.run(None,None,None,None,['80A8A19D'],output)
            self.assertEqual(sentinel.read_bytes(),b'user-edited')
        # Validate the optional auxiliary inputs before even creating a new
        # destination, while preserving default and named-only output contracts.
        with tempfile.TemporaryDirectory() as folder:
            decoder=self.mutated_decoder(folder,'80A8A19D',lambda data:struct.pack_into('<q',data,0x40,0))
            output=Path(folder)/'must-not-exist'
            with patch.object(current,'CurrentPoseDecoder',return_value=decoder),self.assertRaisesRegex(ValueError,'absent'):
                current.run(None,None,None,None,['80A8A19D'],output,include_named_channels=True,include_auxiliary_source_rows=True)
            self.assertFalse(output.exists())


class CurrentPoseRetirementTests(unittest.TestCase):
    def test_no_compatibility_implementation_remains_in_latest_api(self):
        import decode_latest
        text=Path(decode_latest.__file__).read_text(encoding='utf-8-sig')
        for token in ('native_original_oracle','OriginalOracle','0xF61420','0xB21650','mem_write','np.load'):
            self.assertNotIn(token,text)
        with self.assertRaisesRegex(NotImplementedError,'PIPE-02'):
            decode_latest.LatestRuntime(None,None,None,None)

    def test_capability_distinguishes_primary_from_whole_weapon_install(self):
        from source_export_guards import pipeline_status
        status=pipeline_status()
        self.assertTrue(status['current_primary_decoder_available'])
        self.assertTrue(status['current_named_channels_available'])
        self.assertTrue(status['source_auxiliary_rows_available'])
        self.assertFalse(status['current_pose_decoder_available'])
        self.assertFalse(status['whole_clip_blend_aux_available'])
        self.assertTrue(status['blocked_pose_jobs'])


if __name__=='__main__':
    unittest.main()
