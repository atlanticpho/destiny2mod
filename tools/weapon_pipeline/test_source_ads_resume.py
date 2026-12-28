import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch
from source_ads_resume import plan,resume


class SourceAdsResumeTests(unittest.TestCase):
    def test_missing_player_source_is_explicit_and_has_no_side_effects(self):
        with tempfile.TemporaryDirectory() as folder:
            root=Path(folder)
            with self.assertRaisesRegex(ValueError,'source motion stage'):
                plan(root,'fixture',bind=True)
            self.assertEqual([],list(root.iterdir()))

    def test_check_only_never_decodes_or_binds(self):
        with patch('source_ads_resume.plan',return_value={'source_ready':True}),\
             patch('source_ads_fire_native.prepare',side_effect=AssertionError('must not decode')),\
             patch('source_ads_fire_native.prepare_runtime',side_effect=AssertionError('must not remap')),\
             patch('source_ads_fire_native.build',side_effect=AssertionError('must not bind')):
            result=resume(Path('source'),'fixture',None,bind=True,check_only=True)
        self.assertTrue(result['source_ready']);self.assertFalse(result['decoded']);self.assertFalse(result['bound'])

    def test_resume_reprepares_source_then_reference_before_binding(self):
        calls=[]
        with patch('source_ads_resume.plan',return_value={'source_ready':True,'converted_directory':'out'}),\
             patch('source_ads_fire_native.prepare',side_effect=lambda *a:calls.append('original')),\
             patch('source_ads_fire_native.prepare_runtime',side_effect=lambda *a:calls.append('reference')),\
             patch('source_ads_fire_native.build',side_effect=lambda *a:(calls.append('bind') or {'status':'resolved'})):
            result=resume(Path('source'),'fixture',Path('oracle'),bind=True)
        self.assertEqual(['original','reference','bind'],calls);self.assertTrue(result['bound'])


if __name__=='__main__':unittest.main()
