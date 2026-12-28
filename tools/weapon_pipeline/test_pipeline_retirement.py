"""Admission tests execute public routes without loading any old exporter backend."""
import importlib
import inspect
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import threading
import unittest
from unittest.mock import Mock, patch
import urllib.error
import urllib.request

REPO=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(REPO));sys.path.insert(0,str(Path(__file__).parent))
from source_export_guards import POSE_JOB_KINDS,RETIRED_JOB_KINDS,pipeline_status
from tools.weapon_workbench.jobs import Jobs
from tools.weapon_workbench.server import App,Handler,ThreadingHTTPServer


def snapshot(root):
    return {p.relative_to(root).as_posix():p.read_bytes() for p in root.rglob('*') if p.is_file() and '__pycache__' not in p.parts}


def call_uninitialized(fn):
    args=[];kwargs={}
    for p in inspect.signature(fn).parameters.values():
        if p.default is not inspect.Parameter.empty:continue
        if p.kind in (p.POSITIONAL_ONLY,p.POSITIONAL_OR_KEYWORD):args.append(None)
        elif p.kind==p.KEYWORD_ONLY:kwargs[p.name]=None
    return fn(*args,**kwargs)


class PipelineRetirementTests(unittest.TestCase):
    def test_camera_metadata_does_not_enable_sampled_calibration(self):
        calibration=importlib.import_module('source_camera_calibration')
        report=dict(inventory_hash=1,ads_fov_degrees=None)
        with patch.object(calibration,'read',return_value=dict(entries={})):
            self.assertIsNone(calibration.compile_reference(Path('unused'),'weapon_1',report))
        with patch.object(calibration,'read',return_value=dict(entries={'1':dict(source_entity='unused')})):
            with self.assertRaisesRegex(NotImplementedError,'PIPE-02'):
                calibration.compile_reference(Path('unused'),'weapon_1',report)

    def test_public_retired_and_pose_entries_fail_before_accessing_inputs(self):
        groups={
          'PIPE-01':{'assemble_mountaintop':['main'],'complete_mountaintop_motion':['main'],
            'calibrate_mountaintop_ads':['calibrate'],'bind_mountaintop_actions':['main'],
            'fetch_native_actions':['main'],'build_native_runtime':['build'],
            'native_family':['verify','anchors'],'refresh_legacy_root_precision':['replay_legacy','refresh']},
          'PIPE-02':{'export_animations':['main'],'source_weapon_package':['build'],
            'direct_package':['build','checked_package','install','install_locked'],
            'assemble_source_player':['assemble'],'shared_player_motion':['convert'],
            'source_player_layers':['compose'],'check_source_ads_reference_native':['audit']}}
        groups['PIPE-02'].update(source_player_runtime=['build'],player_motion=['export_channels'])
        groups['PIPE-02'].update({'source_ads_fire': ['legacy_hip_rebase'], 'source_fp_camera': ['compare'], 'source_progressive_overlay': ['build'], 'source_progressive_controls': ['export'], 'source_firing_pose': ['prepare'], 'source_ads_fire_native': ['prepare', 'prepare_runtime', 'build']})
        groups['PIPE-02'].update({'repair_bow_hand_contacts': ['repair'], 'audit_bow_hand_contacts': ['audit'], 'repair_bow_cycle': ['prepare', 'install'], 'source_sword_locomotion': ['compile', 'install'], 'source_sword_package': ['build'], 'source_sword_motion': ['export'], 'source_sword_actor': ['install'], 'check_sword_actor': ['check'], 'check_sword_locomotion': ['audit'], 'audit_final_native_ads_resources': ['audit'], 'audit_native_ads_resources': ['source_boundary_evidence'], 'audit_legacy_root_precision': ['audit'], 'export_trace_reload_client_fixture': ['export'], 'refresh_actor_camera': ['refresh'], 'refresh_idle_precision': ['refresh'], 'refresh_native_hand_axes': ['refresh'], 'install_owned_segmented_reload': ['install', 'sync_converted'], 'verify_shared_player_motion': ['verify'], 'source_locomotion_basis': ['verify'], 'source_ads_reference': ['load_reference'], 'source_holding_parts': ['load_ads_source_animations'], 'source_mounts': ['source_ads_camera']})
        for code,modules in groups.items():
            for module,names in modules.items():
                obj=importlib.import_module(module)
                for name in names:
                    with self.subTest(module=module,entry=name),self.assertRaisesRegex((ValueError,NotImplementedError),code):
                        call_uninitialized(getattr(obj,name))
        for name in ('source_convert','source_ads','complete_source_player','resume_source_direct',
                     'source_runtime','source_package','finish_source_package','prepare_direct','finish_direct','direct','publish_source_package'):
            with self.subTest(entry='Jobs.'+name),self.assertRaisesRegex(NotImplementedError,'PIPE-02'):
                call_uninitialized(getattr(Jobs,name))
        for name in ('install_grenade','install','rebuild','grenade'):
            with self.subTest(entry='Jobs.'+name),self.assertRaisesRegex(ValueError,'PIPE-01'):
                call_uninitialized(getattr(Jobs,name))
        with self.assertRaisesRegex(NotImplementedError,'PIPE-02'):
            importlib.import_module('player_motion').convert(None,None,None,None,None,None,decode_clips=True)
        for kind in RETIRED_JOB_KINDS:
            with self.assertRaisesRegex(ValueError,'PIPE-01'):Jobs.generalize(None,None,None,kind)

    def test_cli_new_and_every_resume_mode_do_not_mutate_state(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);state=root/'state';state.mkdir();(state/'sentinel').write_bytes(b'keep hand-edited content')
            before=snapshot(root)
            common=['--catalog',str(root/'missing.db'),'--state',str(state)]
            cases=[['-m','tools.weapon_workbench.direct','1',*common,*mode]
                for mode in ([],['--prepare-only'],['--resume-prepare'],['--resume-source'],['--resume-bindings'],['--resume-package'],['--kind','source_package'],['--kind','source_runtime'])]
            cases += [['-m','tools.weapon_workbench.batch_direct',*common,'--settings',str(root/'missing.json'),*mode] for mode in ([],['--resume'])]
            cases += [[str(REPO/'tools/weapon_pipeline/export_blockbench.py'),str(root/'missing')],
                      [str(REPO/'tools/weapon_pipeline/blender_animation_review.py')]]
            for args in cases:
                with self.subTest(args=args):
                    result=subprocess.run([sys.executable,*args],cwd=REPO,capture_output=True,text=True,encoding='utf-8',errors='replace')
                    self.assertNotEqual(0,result.returncode);self.assertIn('PIPE-02',result.stderr)
                    self.assertEqual(before,snapshot(root))
            # Empty destinations are blocked too, prior to catalog copies.
            result=subprocess.run([sys.executable,'-m','tools.weapon_workbench.direct','1','--catalog',str(root/'missing.db'),'--state',str(root/'new')],cwd=REPO,capture_output=True,text=True)
            self.assertIn('PIPE-02',result.stderr);self.assertFalse((root/'new').exists())

    def test_material_stage_extracts_current_source_without_copying_historical_animation(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp)/'123';root.mkdir()
            old=root/'old';old.mkdir();(old/'hand-model').write_bytes(b'keep')
            (root/'latest.json').write_text(json.dumps(dict(root=str(old),id='old')))
            jobs=Jobs.__new__(Jobs);jobs.app=Mock(settings={});jobs.stage=Mock();jobs.bridge=Mock();jobs.source_materials=Mock()
            result=jobs.generalize('fresh',root,'materials')
            work=root/'runs/fresh'
            jobs.bridge.assert_called_once_with('fresh','extract',work/'source',123)
            jobs.source_materials.assert_called_once_with('fresh',work,'weapon_123')
            self.assertFalse((work/'hand-model').exists());self.assertEqual(b'keep',(old/'hand-model').read_bytes())

    def test_actual_http_rejects_without_jobs_or_outputs_and_retains_metadata(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);app=App(REPO,root/'state');app.settings['output_root']=str(root/'output')
            server=ThreadingHTTPServer(('127.0.0.1',0),Handler);server.app=app
            thread=threading.Thread(target=server.serve_forever,daemon=True);thread.start()
            url=f'http://127.0.0.1:{server.server_port}'
            try:
                with urllib.request.urlopen(url+'/api/health') as response:health=json.load(response)
                self.assertEqual(pipeline_status(),health['pipeline'])
                before=snapshot(root)
                for kind in sorted(RETIRED_JOB_KINDS|POSE_JOB_KINDS):
                    req=urllib.request.Request(url+'/api/jobs',data=json.dumps(dict(kind=kind,weapon=1)).encode(),headers={'Content-Type':'application/json','X-Workbench-Token':app.token})
                    with self.subTest(kind=kind),self.assertRaises(urllib.error.HTTPError) as error:urllib.request.urlopen(req)
                    self.assertEqual(400,error.exception.code)
                    self.assertIn('PIPE-',json.load(error.exception)['error'])
                self.assertEqual([],app.jobs.list());self.assertEqual(before,snapshot(root))
                # A configured original Mountaintop project no longer becomes
                # the default preview/acceptance source for any inventory id.
                source=root/'historical';source.mkdir();app.settings['mountaintop_source']=str(source)
                self.assertEqual((root/'output/1','weapon_1',False),app.artifact_root(1))
            finally:
                server.shutdown();server.server_close();thread.join();app.jobs.pool.shutdown()

    def test_retired_native_comparison_clis_stop_before_parsing_or_loading_old_vm(self):
        # No arguments or optional research dependencies are needed to reject.
        # Running the retired VM body or argparse would fail differently.
        for name in ['audit_native_camera_defaults', 'audit_native_camera_math', 'audit_native_part_visibility', 'audit_native_recoil_dispatch', 'audit_native_recoil_math', 'audit_native_translation_math', 'audit_native_weapon_leaf_inputs', 'audit_recoil_providers', 'audit_sprint_reticle_source', 'audit_sword_activity_gate_native', 'audit_sword_event_lookup_native', 'check_action_selector_native', 'check_bow_ads_alias_gpu', 'check_bow_channel_sources', 'check_hud_cui_connections_native', 'check_hud_cui_converters_native', 'check_hud_cui_expressions_native', 'check_hud_cui_groups_native', 'check_hud_cui_hierarchy_native', 'check_hud_graphics_native', 'check_hud_missing_inputs_native', 'check_hud_primitives_native', 'check_hud_settings_native', 'check_hud_transition_native', 'check_hud_weapon_curves_native', 'check_object_channel_native', 'check_projectile_lit_gpu', 'check_random_fire_engine_native', 'check_source_activity_accumulator_native', 'check_source_activity_dispatch_native', 'check_source_animation_engine_inputs_native', 'check_source_firing_input_native', 'check_source_firing_lifecycle_native', 'check_source_layer_driver_native', 'check_source_pose_layers_native', 'export_material_firing_inputs']:
            with self.subTest(entry=name):
                result=subprocess.run([sys.executable,str(REPO/'tools/weapon_pipeline'/(name+'.py'))],cwd=REPO,capture_output=True,text=True,encoding='utf-8',errors='replace')
                self.assertNotEqual(0,result.returncode)
                self.assertIn('PIPE-01',result.stderr)
                self.assertNotIn('SyntaxError',result.stderr)

    def test_analysis_never_merges_old_converted_graph(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);app=App(REPO,root/'state');app.settings['output_root']=str(root/'output')
            try:
                weapon=root/'output/1';old=weapon/'converted';old.mkdir(parents=True)
                (old/'native_family.json').write_text('{"untrusted_historical_graph":true}')
                app.catalog.get=Mock(return_value=dict(hash=1))
                app.jobs.bridge=Mock()
                app.jobs.rows['analysis']=dict(id='analysis',kind='analyze',weapon=1,status='queued',stage='queued',created=0,logs=[])
                app.jobs.run('analysis')
                row=app.jobs.rows['analysis'];self.assertEqual('completed',row['status'])
                graph=json.loads((weapon/'resource_graph.json').read_text(encoding='utf-8'))
                self.assertEqual(str(weapon/'runs/analysis/source'),graph['source'])
                self.assertNotIn('verified_profile_graph',graph)
                self.assertEqual('{"untrusted_historical_graph":true}',(old/'native_family.json').read_text())
            finally:app.jobs.pool.shutdown()

if __name__=='__main__':unittest.main()

