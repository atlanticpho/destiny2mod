"""Strict PCM playlist admission using the latest actual Business conversion."""
import copy
import unittest
from pathlib import Path

from source_motion import read
from source_sequence_audio import bind_sample_accurate


LATEST = Path('E:/A1/weapons/workbench/1345867570/runs/latest_20261007_1345867570')


def playlists(profile):
    return [voice for role in profile['voices'] for view in role['views'].values()
            for voice in view['entry']+view['exit'] if voice['kind'] == 'playlist']


class SampleAccurateAdmission(unittest.TestCase):
    def setUp(self):
        root = LATEST/'converted/first_person'
        self.profile = read(root/'native/weapon_1345867570_audio_runtime.json')['sequence_gates']
        self.definitions = read(root/'sounds.json')
        self.voice = playlists(self.profile)[0]
        self.event = self.voice['choices'][0]['sound'].split(':', 1)[1]

    def bind(self):
        bind_sample_accurate(self.profile, self.definitions)

    def reject(self, reason):
        self.bind()
        self.assertFalse(self.voice['sample_accurate'])
        self.assertIn(reason, self.voice['sample_accurate_unexecuted_reason'])
        self.assertTrue(all('resource' not in c for c in self.voice['choices']))

    def test_latest_original_playlist_resources_and_mixes(self):
        source = copy.deepcopy(self.profile)
        self.bind()
        voices = playlists(self.profile)
        self.assertEqual(len(voices), 2)  # Actual local and remote original nodes.
        for before, after in zip(playlists(source), voices):
            self.assertEqual(before['source_node'], 47131382)
            self.assertEqual(len(after['choices']), 4)
            self.assertTrue(after['sample_accurate'])
            self.assertFalse(after['source_native_scheduler_executed'])
            self.assertEqual(before['source_transition'], after['source_transition'])
            self.assertEqual([c['mix'] for c in before['choices']], [c['mix'] for c in after['choices']])
            for choice in after['choices']:
                namespace, path = choice['resource'].split(':', 1)
                self.assertTrue((LATEST/'resourcepack/assets'/namespace/path).is_file(), choice['resource'])
            self.assertIn('MC PCM concatenation', after['adapter'])
        self.bind()  # Rebinding cannot change paths or mix.
        self.assertEqual(voices, playlists(self.profile))

    def test_trigger_rate_is_not_sample_accurate(self):
        self.voice['source_transition']['mode'] = 5
        self.reject('not mode4')

    def test_nonuniform_rtpc_mix_is_not_admitted(self):
        self.voice['choices'][1]['mix']['pitch_cents'] += 1
        self.reject('mixes differ')

    def test_missing_event_is_not_admitted(self):
        self.definitions.pop(self.event)
        self.reject('Missing sound event')

    def test_multi_file_event_is_not_admitted(self):
        entries = self.definitions[self.event]['sounds']
        entries.append(copy.deepcopy(entries[0]))
        self.reject('exactly one file')

    def test_sound_event_indirection_is_not_admitted(self):
        self.definitions[self.event]['sounds'][0]['type'] = 'event'
        self.reject('indirection')

    def test_nondefault_gain_and_pitch_are_not_lost(self):
        for property in ('volume', 'pitch'):
            with self.subTest(property=property):
                self.definitions[self.event]['sounds'][0][property] = 0.9
                self.reject('Non-default sound file '+property)
                self.definitions[self.event]['sounds'][0].pop(property)

    def test_invalid_resource_and_stale_binding_are_not_admitted(self):
        self.bind()
        self.definitions[self.event]['sounds'][0]['name'] = 'destiny2_gunpack:../bad'
        self.reject('canonical sound path')


if __name__ == '__main__':
    unittest.main()
