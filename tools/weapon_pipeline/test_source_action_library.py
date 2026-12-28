import unittest
import tempfile
from pathlib import Path
from source_action_library import compile_library,build
from source_motion import write,sha
from decode_action_selectors import fnv


class SourceActionLibraryTests(unittest.TestCase):
    def source(self,choices):
        return dict(source_context={'3':'AAAA'},token_registry={},actions=[dict(action_hash=fnv('fire'),names=['fire'],type=1,choices=[choices])])

    def test_mixed_candidate_group_is_not_filtered_to_available_poses(self):
        choices=[dict(clip='ABCDEF01',weight=.2),dict(clip='ABCDEF02',weight=1)]
        library,report,cases=compile_library(self.source(choices),{'native.abcdef01':{}})
        self.assertEqual(choices,library['selectors']['actions'][0]['choices'][0])
        self.assertEqual('missing_clips',cases[0]['status'])
        self.assertEqual(['native.abcdef02'],cases[0]['missing_clips'])
        self.assertFalse(report['runtime_scheduler_ready'])

    def test_empty_source_does_not_become_idle(self):
        _,report,cases=compile_library(self.source([]),{'idle':{}})
        self.assertEqual('source_empty',cases[0]['status'])
        self.assertFalse(report['playable_weapon_ready'])

    def test_all_unknown_action_names_and_explicit_conditions_survive(self):
        source=dict(source_context={},token_registry={},actions=[dict(action_hash='01234567',names=[],type=2,
            links=[[10,0]],conditions=[dict(name_hash='AAAABBBB',less=-1,greater=-1,result=-1,names=[])],
            choices=[[dict(clip='ABCDEF01',weight=1)]])])
        library,report,cases=compile_library(source,{'native.abcdef01':{}})
        self.assertEqual({'10':'AAAABBBB'},cases[0]['context'])
        self.assertEqual('selectable',cases[0]['status'])
        self.assertEqual(['10'],report['conditional_dimensions'])
        self.assertFalse(report['weapon_family_required'])
        self.assertEqual('01234567',library['selectors']['actions'][0]['action_hash'])

    def test_duplicate_source_actions_are_rejected(self):
        s=self.source([]);s['actions']*=2
        with self.assertRaisesRegex(ValueError,'Duplicate'):compile_library(s,{})

    def test_changed_source_bytes_reject_export_before_writing_library(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);out=root/'converted';s=self.source([])
            s.update(source='AAAAAAAA',bank='BBBBBBBB',registry_source='CCCCCCCC',source_sha256={})
            for key in ('source','bank','registry_source'):
                tag=s[key];p=root/'source/player_motion/raw'/f'{tag}.bin';p.parent.mkdir(parents=True,exist_ok=True)
                p.write_bytes(tag.encode());s['source_sha256'][tag]=sha(p.read_bytes())
            write(out/'native/test_player_selectors.json',s)
            (root/'source/player_motion/raw/BBBBBBBB.bin').write_bytes(b'changed')
            with self.assertRaisesRegex(ValueError,'bytes missing or changed'):build(root,'test')
            self.assertFalse((out/'first_person/native/test_action_library.json').exists())


if __name__=='__main__':unittest.main()
