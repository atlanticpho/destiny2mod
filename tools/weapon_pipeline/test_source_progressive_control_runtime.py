import copy
import tempfile
import unittest
from pathlib import Path
from source_motion import read,write,sha
from source_progressive_control_runtime import (build,pack_curve,copy_shared_curves,
    preserve_on_runtime_rebuild,reconcile,resource_copies,semantic_sha256,verify_sampling,validate_activity_inputs)


def bundle():
    row={key:{} for key in ('parameters','input_routes','providers','source_rig','weapon_rig')}
    row.update(schema=2,runtime_enabled=False,camera_index=1,ads_reference_matrices=[],
               plans=[dict(action='fire',base_clip='ABCD1234',layers=[])],provenance={'source':'fixture'},
               clips=[dict(tag='ABCD1234',source_sha256='a'*64,accepted_controls=1,source_control_count=1,
                           composition_mode=0,resource='destiny2_gunpack:native/controls/'+'a'*64+'.json',
                           resource_sha256='b'*64,path='old/place/curve.json',sha256='c'*64)])
    return row


def proof(digest):
    return dict(status='native_codec_verified',policy='native_codec_adaptive_v1',source_sha256='a'*64,
        document_sha256=digest,sampler_backend_sha256='native',samples_per_source_frame=4,
        limits=dict(position_mc38=.005,rotation_degrees=.02,scale=.00001),
        max_errors=dict(position_mc38=0,rotation_degrees=.001,scale=0))


class SourceControlPackagingTests(unittest.TestCase):
    def test_only_new_unimplemented_flags_allow_explicit_base_clip_fallback(self):
        from unittest.mock import patch
        with tempfile.TemporaryDirectory() as folder:
            out=Path(folder);path=out/'native/fixture_runtime.json';write(path,{})
            reason='Unimplemented original progressive source selection/flags'
            with patch('source_progressive_controls.export',side_effect=ValueError(reason)):
                result=build(out,'fixture',out,Path('configured'),allow_unimplemented=True)
                self.assertFalse(result['runtime_enabled']);self.assertEqual('blocked_source_controls',result['status'])
                self.assertNotIn('source_progressive',read(path))
                write(path,dict(source_progressive=bundle()))
                with self.assertRaisesRegex(ValueError,'selection/flags'):
                    build(out,'fixture',out,Path('configured'),allow_unimplemented=True)
                self.assertTrue(read(path)['source_progressive_revalidation_required'])
            write(path,{})
            with patch('source_progressive_controls.export',side_effect=ValueError('Progressive runtime requires the recovered absolute parameter clock')):
                result=build(out,'fixture',out,Path('configured'),allow_unimplemented=True)
                self.assertFalse(result['runtime_enabled'])
                self.assertNotIn('source_progressive',read(path))
                write(path,dict(source_progressive=bundle()))
                with self.assertRaisesRegex(ValueError,'absolute parameter clock'):
                    build(out,'fixture',out,Path('configured'),allow_unimplemented=True)
            write(path,{})
            with patch('source_progressive_controls.export',side_effect=ValueError('Changed native bytes')):
                with self.assertRaisesRegex(ValueError,'Changed native'):
                    build(out,'fixture',out,Path('configured'),allow_unimplemented=True)

    def test_rebuild_preserves_enabled_and_blocks_stale_install(self):
        old=bundle();old['runtime_enabled']=True;old['delivery_proof']={'passed':True,'id':'existing'}
        runtime={};preserve_on_runtime_rebuild({'source_progressive':old},runtime)
        self.assertEqual(old,runtime['source_progressive'])
        with self.assertRaisesRegex(ValueError,'regeneration'):
            resource_copies(runtime,Path('unused'),Path('unused'))
        fresh=bundle();fresh['clips'][0]['path']='new/place/curve.json'
        current=reconcile(old,fresh)
        self.assertTrue(current['runtime_enabled'])
        self.assertEqual(old['delivery_proof'],current['delivery_proof'])
        self.assertEqual('new/place/curve.json',current['clips'][0]['path'])

    def test_changed_holding_basis_curve_or_owner_cannot_reuse_enabled_proof(self):
        old=bundle();old['runtime_enabled']=True
        for key,value in (('ads_reference_matrices',[[1,2,3,4]]),('camera_index',2),
                          ('source_rig',{'changed':True}),('providers',{'changed':True})):
            fresh=bundle();fresh[key]=value
            with self.subTest(key=key),self.assertRaisesRegex(ValueError,'fresh source/Java'):
                reconcile(old,fresh)
        fresh=bundle();fresh['clips'][0]['resource_sha256']='d'*64
        with self.assertRaisesRegex(ValueError,'fresh source/Java'):reconcile(old,fresh)
        self.assertFalse(reconcile(None,fresh)['runtime_enabled'])

    def test_packed_shared_resource_checked_and_copied_from_own_run(self):
        with tempfile.TemporaryDirectory() as folder:
            root=Path(folder);source=root/'curve.json'
            curve=dict(source_header={'sha256':'a'*64},components={'translation':{'values':[[.1,.2,.3]]}},
                       sampler_backend_sha256='native',samples_per_source_frame=4)
            write(source,curve)
            report=dict(weapons=[dict(status='original_control_curves_exported',clips=[dict(
                source_sha256='a'*64,path=str(source),sha256=sha(source.read_bytes()),sampling_verification=proof(sha(source.read_bytes())))])])
            rows=copy_shared_curves(report,root/'unrelated',namespace_directory=root/'run')
            c=bundle();c['clips'][0]['resource_sha256']=rows['a'*64]['sha256']
            pairs=resource_copies({'source_progressive':c},root/'run',root/'pack')
            self.assertEqual(1,len(pairs));self.assertIn('run',pairs[0][0].parts)
            self.assertFalse((root/'unrelated').exists())
            packed=read(pairs[0][0]);self.assertNotIn('values',packed['components']['translation'])
            pairs[0][0].write_bytes(b'changed')
            with self.assertRaisesRegex(ValueError,'changed owned'):resource_copies({'source_progressive':c},root/'run',root/'pack')

    def test_action_curve_or_phase_domain_changes_invalidate_enabled_receipt(self):
        old=bundle();old['runtime_enabled']=True
        old['action_inputs']=[dict(action='fire',clip='ABCD1234',parameter='0:52',
            input_hash='387614CE',source_frames=25,sample_frames=[0,24,25],values=[0,1,0])]
        self.assertTrue(reconcile(old,copy.deepcopy(old))['runtime_enabled'])
        for field,value in [('values',[0,.5,0]),('source_frames',24),('clip','ABCD0000'),('action','iron_sight_fire')]:
            fresh=copy.deepcopy(old);fresh['action_inputs'][0][field]=value
            with self.subTest(field=field),self.assertRaisesRegex(ValueError,'fresh source/Java'):
                reconcile(old,fresh)

    def test_other_layer_cannot_borrow_same_bank_parameter_from_another_activity(self):
        curve=dict(action='fire',clip='ABCD1234',parameter='0:52',input_hash='387614CE')
        program=dict(parameters={'0:52':dict(namespace=0,status='action_input',input_hash='387614CE',dependencies=[])})
        plans=[dict(action='fire',base_clip='ABCD1234',layers=[dict(weight_parameter='0:52',clock={'parameter':None})])]
        validate_activity_inputs(plans,program,[curve])
        plans.append(dict(action='iron_sight_fire',base_clip='ABCD5678',layers=plans[0]['layers']))
        with self.assertRaisesRegex(ValueError,'owned by this activity'):
            validate_activity_inputs(plans,program,[curve])

    def test_invalid_content_path_rejected(self):
        c=bundle();c['clips'][0]['source_sha256']='../escape'
        with self.assertRaisesRegex(ValueError,'content hash'):resource_copies({'source_progressive':c},Path('unused'),Path('unused'))

    def test_sampling_proof_must_match_current_curve_and_actual_error_limit(self):
        row=dict(source_sha256='a'*64,sha256='digest',sampling_verification=proof('digest'))
        document=dict(sampler_backend_sha256='native',samples_per_source_frame=4)
        verify_sampling(row,document)
        row['sampling_verification']['document_sha256']='old'
        with self.assertRaisesRegex(ValueError,'current native codec'):verify_sampling(row,document)
        row['sampling_verification']=proof('digest');row['sampling_verification']['max_errors']['rotation_degrees']=.025
        with self.assertRaisesRegex(ValueError,'exceeds native codec'):verify_sampling(row,document)

    def test_failed_generation_keeps_old_data_and_blocks_install(self):
        with tempfile.TemporaryDirectory() as folder:
            out=Path(folder);path=out/'native/fixture_runtime.json'
            old=bundle();old['runtime_enabled']=True
            write(path,dict(source_progressive=old))
            with self.assertRaisesRegex(ValueError,'configured original codec'):
                build(out,'fixture',out,None)
            current=read(path)
            self.assertEqual(old,current['source_progressive'])
            self.assertTrue(current['source_progressive_revalidation_required'])
            self.assertEqual('blocked_source_controls',read(out/'source_control_export/package_report.json')['status'])


if __name__=='__main__':unittest.main()
