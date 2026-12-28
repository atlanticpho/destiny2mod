import copy
import unittest
from install_owned_segmented_reload import extend_required


class SegmentedAppendClosureTests(unittest.TestCase):
    def test_append_keeps_composed_ads_progressive_and_layer_requirements(self):
        # These composed outputs are absent from ordinary source candidates.
        # Rebuilding required from action_evidence caused an actual MC resource
        # load failure: NativeSourceProfile rejected the ADS target declaration.
        profile=dict(required_clips=['native.fire','native.ads_composed','native.progressive_composed','native.sprint'],
            action_evidence={'shoot':dict(candidates=[dict(clip='FIRE')])},
            mc_ads_fire_clips={'native.fire':'native.ads_composed'},
            source_progressive=dict(runtime_enabled=True,composed_clip='native.progressive_composed'),
            motion_overrides={'sprint_loop':'native.sprint'})
        before=copy.deepcopy(profile)
        required=set(extend_required(profile,dict(reload_intro='INTRO',reload_loop='LOOP')))
        self.assertEqual(before,profile)
        self.assertTrue(set(profile['required_clips'])<=required)
        self.assertTrue(set(profile['mc_ads_fire_clips'])<=required)
        self.assertTrue(set(profile['mc_ads_fire_clips'].values())<=required)
        self.assertIn(profile['source_progressive']['composed_clip'],required)
        self.assertIn(profile['motion_overrides']['sprint_loop'],required)
        self.assertEqual(set(profile['required_clips'])|{'native.intro','native.loop'},required)
        self.assertEqual(required,set(extend_required(dict(profile,required_clips=sorted(required)),dict(reload_intro='INTRO',reload_loop='LOOP'))))


if __name__=='__main__':unittest.main()
