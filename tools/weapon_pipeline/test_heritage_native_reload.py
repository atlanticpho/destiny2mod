import copy
import unittest
from pathlib import Path

from install_heritage_native_reload import SOURCE, PROOF, compile_contract, compile_loop_curve, isolation
from source_motion import read
from source_gameplay import inspect
from source_reload_timing import compile_timing


class HeritageNativeClockTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.proof=read(PROOF)
        cls.before=read('src/main/resources/assets/destiny2_gunpack/native/weapon_4248569242_runtime.json')['segmented_reload']
        cls.stage=compile_contract(cls.before,cls.proof)
        cls.item=read(SOURCE/'api_inventory.json')
        cls.report=inspect(SOURCE,cls.item)

    def test_native_curve_uses_own_live_socket_investments_only_in_loop(self):
        timing=compile_loop_curve(self.item,self.report,self.stage)
        self.assertEqual('native_segmented_loop_only',timing['scope'])
        self.assertEqual(45,timing['base'])
        self.assertEqual(.5333333611488342,self.stage['intro_seconds'])
        self.assertEqual(.5,self.stage['source_intro_seconds'])
        self.assertEqual(.9,self.stage['source_loop_seconds'])
        self.assertAlmostEqual(.7214999794960022,(timing['empty'][4]+timing['empty'][5])/2)
        magazine=next(s for s in timing['slots'] if s['column']=='magazines')
        self.assertEqual(0,magazine['values'][magazine['initial']])
        self.assertEqual(10,magazine['values']['106909392'])
        self.assertEqual(-20,magazine['values']['2420895100'])
        self.assertEqual(.4,self.stage['feed_fraction'])
        self.assertEqual(self.stage['loop_seconds']*.4,self.stage['feed_seconds'])

    def test_default_whole_mag_compiler_still_rejects_real_per_round_source(self):
        report=copy.deepcopy(self.report)
        report['installed_fields']=['reload.feed/cooldown']
        self.assertIsNone(compile_timing(self.item,report))
        wrong=copy.deepcopy(self.stage);wrong['schema']=1
        with self.assertRaises(ValueError):compile_loop_curve(self.item,self.report,wrong)

    def test_isolation_rejects_changed_composed_clip_and_sound_marker(self):
        original=dict(segmented_reload=self.before,required_clips=['native.ads_composed'],
            mc_ads_fire_clips={'native.fire':'native.ads_composed'},remote_reload_stages={'reload_loop':[dict(time=.3,effect='source')]})
        changed=copy.deepcopy(original);changed['segmented_reload']=self.stage
        isolation(original,changed,'runtime')
        changed['required_clips']=[]
        with self.assertRaises(ValueError):isolation(original,changed,'runtime')
        changed=copy.deepcopy(original);changed['remote_reload_stages']['reload_loop'][0]['time']=.2
        with self.assertRaises(ValueError):isolation(original,changed,'runtime')

    def test_compilation_is_idempotent_and_does_not_modify_old_contract(self):
        original=copy.deepcopy(self.before)
        self.assertEqual(self.stage,compile_contract(self.stage,self.proof))
        self.assertEqual(original,self.before)
        wrong=copy.deepcopy(self.proof);wrong['bulk_setter']['property_offsets']=[0xe0,0x150,0x118]
        with self.assertRaises(ValueError):compile_contract(self.before,wrong)


if __name__=='__main__':unittest.main()
