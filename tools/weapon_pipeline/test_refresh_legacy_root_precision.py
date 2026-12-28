import copy
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import numpy as np

from refresh_legacy_root_precision import equal_samples, refresh
from source_motion import read, sha, write


class LegacyPrecisionTests(unittest.TestCase):
    def fixture(self, base):
        root = base / 'run'; resources = base / 'resources'; asset = resources / 'assets/destiny2_gunpack'
        write(root / 'converted/rig.json', dict(source=[dict(index=0,parent=-1)], bone_names={'0':'root'}))
        write(root / 'animation_research/ads_fire_decoded/report.json', {'clips':[]})
        sample = root / 'animation_research/decoded/80ABCDEF.npz'; sample.parent.mkdir(parents=True)
        np.savez(sample, object_poses=np.zeros((2,1,8)), normalized_times=[0.,1.])
        values = dict(position=np.asarray([[.004]*3,[.006]*3]), rotation=np.zeros((2,3)), scale=np.ones((2,3)))
        track = {kind:{'0.0000000':np.round(value[0],2).tolist(),'1.0000000':np.round(value[1],2).tolist()}
            for kind,value in values.items()}
        animation = dict(animation_length=1.,bones={'root':track})
        document = dict(animations={'native.80abcdef':animation,'idle':copy.deepcopy(animation),'jump':copy.deepcopy(animation)})
        folders = [asset,root / 'converted',root / 'resourcepack/assets/destiny2_gunpack']
        for i, folder in enumerate(folders):
            data = copy.deepcopy(document)
            for action in data['animations'].values():
                action['bones']['lefthand'] = dict(position={'0.0000000':[i,5,6]})
                action['bones']['barrel'] = dict(rotation={'0.0000000':[i,8,9]})
                action['sound_effects'] = {'0.0000000':dict(effect='source'+str(i))}
            for filename in ('fixture.animation.json','fixture_native.animation.json'):
                write(folder / 'animations' / filename,data)
        write(asset / 'native/fixture_runtime.json', dict(action_evidence={'idle':dict(candidates=[{'clip':'80ABCDEF'}])},
            source_progressive={'runtime_enabled':True,'source':'unchanged'}))
        write(asset / 'display/guns/fixture_display.json', {'animation':'destiny2_gunpack:fixture'})
        replay = {'80ABCDEF':dict(source=str(sample),sample_sha256=sha(sample.read_bytes()),native_replay_value_error=0.)}
        return root,resources,folders,values,replay

    def run_refresh(self, root, resources, values, replay, output, actions=None):
        with patch('refresh_legacy_root_precision.replay_legacy',return_value=(replay,[],{})), \
                patch('refresh_legacy_root_precision.local_channels',return_value=({'root':values},0.,[])):
            return refresh(root,'fixture',resources,output,'unused fixture oracle',True,actions)

    def test_replay_is_exact_and_rejects_one_float_ulp(self):
        original = np.asarray([1.],np.float32)
        equal_samples(original,original.copy(),'fixture')
        changed = np.nextafter(original,np.float32(2))
        with self.assertRaisesRegex(ValueError,'replay differs'):
            equal_samples(original,changed,'fixture')

    def test_legacy_mapping_restores_owned_copies_and_preserves_all_other_fields(self):
        with tempfile.TemporaryDirectory() as temporary:
            base = Path(temporary); root,res,folders,values,replay = self.fixture(base)
            profile = folders[0] / 'native/fixture_runtime.json'; before = profile.read_bytes()
            result = self.run_refresh(root,res,values,replay,base / 'output')
            self.assertEqual(result['files'],6); self.assertFalse(result['rejected'])
            self.assertEqual(profile.read_bytes(),before)
            for i,folder in enumerate(folders):
                for file in (folder / 'animations').glob('*.json'):
                    actions = read(file)['animations']
                    self.assertEqual(actions['idle']['bones']['root']['position']['0.0000000'],[.004]*3)
                    self.assertEqual(actions['jump']['bones']['root']['position']['0.0000000'],[0.]*3)
                    for action in actions.values():
                        self.assertEqual(action['bones']['lefthand']['position']['0.0000000'],[i,5,6])
                        self.assertEqual(action['bones']['barrel']['rotation']['0.0000000'],[i,8,9])
                        self.assertEqual(action['sound_effects']['0.0000000']['effect'],'source'+str(i))
                        self.assertEqual(action['animation_length'],1.)

    def test_actual_mapping_mismatch_aborts_before_any_mutation(self):
        with tempfile.TemporaryDirectory() as temporary:
            base = Path(temporary); root,res,folders,values,replay = self.fixture(base)
            active = folders[0] / 'animations/fixture.animation.json'; data = read(active)
            data['animations']['native.80abcdef']['bones']['root']['position']['1.0000000'] = [9]*3
            write(active,data); paths = [p for folder in folders for p in folder.rglob('*.json')]
            fingerprints = {str(p):sha(p.read_bytes()) for p in paths}
            with self.assertRaisesRegex(ValueError,'complete source equivalence'):
                self.run_refresh(root,res,values,replay,base / 'output')
            self.assertEqual(fingerprints,{str(p):sha(p.read_bytes()) for p in paths})

    def test_wrong_time_grid_aborts_without_retiming(self):
        with tempfile.TemporaryDirectory() as temporary:
            base = Path(temporary); root,res,folders,values,replay = self.fixture(base)
            active = folders[0] / 'animations/fixture.animation.json'; data = read(active)
            position = data['animations']['native.80abcdef']['bones']['root']['position']
            position['0.5000000'] = position.pop('1.0000000'); write(active,data); before = active.read_bytes()
            with self.assertRaisesRegex(ValueError,'complete source equivalence'):
                self.run_refresh(root,res,values,replay,base / 'output')
            self.assertEqual(active.read_bytes(),before)

    def test_display_mismatch_is_rejected_instead_of_patching_unloaded_copy(self):
        with tempfile.TemporaryDirectory() as temporary:
            base = Path(temporary); root,res,folders,values,replay = self.fixture(base)
            write(folders[0] / 'display/guns/fixture_display.json', {'animation':'destiny2_gunpack:another'})
            active = folders[0] / 'animations/fixture.animation.json'; before = active.read_bytes()
            with self.assertRaisesRegex(ValueError,'matched display animation'):
                self.run_refresh(root,res,values,replay,base / 'output')
            self.assertEqual(active.read_bytes(),before)

    def test_optional_movement_scope_does_not_touch_idle_alias(self):
        with tempfile.TemporaryDirectory() as temporary:
            base = Path(temporary); root,res,folders,values,replay = self.fixture(base)
            for folder in folders:
                for path in (folder / 'animations').glob('*.json'):
                    data=read(path); data['animations']['draw']=copy.deepcopy(data['animations']['idle']); write(path,data)
            profile=folders[0] / 'native/fixture_runtime.json'; data=read(profile)
            data['action_evidence']['draw']={'candidates':[{'clip':'80ABCDEF'}]}; write(profile,data)
            result=self.run_refresh(root,res,values,replay,base / 'output',('draw',))
            self.assertEqual(result['requested_actions'],['draw'])
            for folder in folders:
                for path in (folder / 'animations').glob('*.json'):
                    data=read(path)['animations']
                    self.assertEqual(data['draw']['bones']['root']['position']['0.0000000'],[.004]*3)
                    self.assertEqual(data['idle']['bones']['root']['position']['0.0000000'],[0.]*3)


if __name__ == '__main__': unittest.main()
