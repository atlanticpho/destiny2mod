import json
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch
from source_export_guards import require_legacy_export_safe


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value), encoding='utf-8')


def snapshot(root):
    return {str(p.relative_to(root)): p.read_bytes() for p in root.rglob('*') if p.is_file()}


class SourceExportGuardTests(unittest.TestCase):
    def test_pose_compatibility_and_cache_fail_before_oracle_or_destination_access(self):
        from decode_latest import LatestRuntime
        from source_motion import convert
        from verified_sample_cache import seed
        import sys
        with tempfile.TemporaryDirectory() as folder:
            root=Path(folder);before=snapshot(root);search_path=list(sys.path)
            with patch.dict(sys.modules,{'native_original_oracle':None}):
                for action in (lambda:LatestRuntime(root,'rig','skeleton',root/'oracle'),
                               lambda:convert(root/'missing','fixture',root,root,root,'unused'),
                               lambda:seed(root,root,'rig','skeleton',root/'output')):
                    with self.assertRaisesRegex(NotImplementedError,'PIPE-02'):action()
            self.assertEqual(search_path,sys.path);self.assertEqual(before,snapshot(root))

    def test_workbench_pose_preflight_precedes_catalog_job_or_staging_writes(self):
        from tools.weapon_workbench.jobs import Jobs,require_current_pose_job
        jobs=Jobs.__new__(Jobs)  # No app or filesystem: submission must fail first.
        for kind in ('source','source_actions','source_runtime','source_package','direct'):
            with self.assertRaisesRegex(NotImplementedError,'PIPE-02'):jobs.submit(kind,1)
        with self.assertRaisesRegex(NotImplementedError,'PIPE-02'):jobs.source_convert(None,None,None)
        for kind in ('catalog','assets','materials','reticles','reticle_pack'):
            require_current_pose_job(kind)

    def test_workbench_retires_old_stages_before_any_catalog_or_export(self):
        from tools.weapon_workbench.jobs import require_current_job, RETIRED_JOBS
        for kind in RETIRED_JOBS:
            with self.subTest(kind=kind), self.assertRaisesRegex(ValueError, '已停用'):
                require_current_job(kind)
        for kind in ('source','source_actions','source_runtime','source_package','direct','materials','assets','reticles'):
            require_current_job(kind)

    def test_fresh_legacy_export_is_retired_without_inspecting_previous_outputs(self):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            write(root/'converted/native/fixture_runtime.json', {'scheduler': 'legacy'})
            before = snapshot(root)
            with patch('source_export_guards.native_runtime_evidence', side_effect=AssertionError('No old-export comparison allowed')):
                with self.assertRaisesRegex(ValueError, 'source/direct'):
                    require_legacy_export_safe(root, 'fixture')
            self.assertEqual(before, snapshot(root))

    def test_native_source_or_installed_evidence_prevents_all_writes(self):
        from install_mountaintop import install
        for relative, value in (
            ('run/converted/native/mountaintop_runtime.json', {'source_ads_fire_dispatch': {}}),
            ('run/converted/first_person/native/mountaintop_runtime.json', {'source_ads_fire_dispatch': {}}),
            ('resources/assets/destiny2_gunpack/native/mountaintop_runtime.json', {'source_ads_fire_dispatch': {}}),
            ('resources/data/destiny2_gunpack/data/guns/mountaintop_data.json', {'source_recoil': {}}),
            ('run/converted/first_person/native/mountaintop_runtime.json', {'source_progressive': {'runtime_enabled': True}}),
        ):
            with self.subTest(relative=relative), tempfile.TemporaryDirectory() as folder:
                root = Path(folder)
                write(root/relative, value)
                before = snapshot(root)
                with patch('install_mountaintop.shutil.copy2', side_effect=AssertionError('No copy allowed')):
                    with self.assertRaisesRegex(ValueError, 'source/direct'):
                        install(root/'run', root/'resources')
                self.assertEqual(before, snapshot(root))

    def test_native_audio_rebind_preserves_existing_timeline_without_decoding(self):
        from bind_mountaintop_audio import bind
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            write(root/'converted/native/mountaintop_runtime.json', {'source_ads_fire_dispatch': {}})
            write(root/'converted/animations/mountaintop.animation.json', {'animations': {
                'fire': {'sound_effects': {'0.0': {'effect': 'shot'}}},
                'native.new_ads': {'animation_length': .25},
            }})
            before = snapshot(root)
            with patch('bind_mountaintop_audio.subprocess.run', side_effect=AssertionError('No decoder allowed')):
                with self.assertRaisesRegex(ValueError, 'source/direct'):
                    bind(root, Path('unused'), Path('unused'))
            self.assertEqual(before, snapshot(root))

    def test_legacy_grenade_assembly_rejects_before_geometry_changes(self):
        from assemble_grenade import assemble, install
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            write(root/'converted/native/fixture_runtime.json', {'source_ads_fire_dispatch': {}})
            before = snapshot(root)
            with self.assertRaisesRegex(ValueError, 'source/direct'):
                assemble(root, 'fixture', {}, root/'repo')
            with self.assertRaisesRegex(ValueError, 'source/direct'):
                install(root, 'fixture', {}, root/'resources')
            self.assertEqual(before, snapshot(root))
            # A historical source-package filename is not permission to install
            # compatibility poses through the shared file-staging helper.
            with self.assertRaisesRegex(NotImplementedError, 'PIPE-02'):
                install(root, 'fixture', {}, root/'resources', root/'converted/first_person', 'source_weapon_package.json')


if __name__ == '__main__':
    unittest.main()
