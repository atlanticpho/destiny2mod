import unittest
import tempfile
import struct
from pathlib import Path
from source_rocket_tracking import compile_profile,target_hud_binding,INTRINSIC,ADAPTIVE_ORDNANCE


class RocketTrackingTests(unittest.TestCase):
    def item(self):
        return dict(hash=2399110176,type=10,sockets=[
            dict(initial=INTRINSIC,plugs=[dict(hash=INTRINSIC,category='intrinsics',description='Track multiple targets')]),
            dict(initial=ADAPTIVE_ORDNANCE,plugs=[dict(hash=ADAPTIVE_ORDNANCE,description='一次连射击败4个或以上战斗人员会提升下一次连射的伤害并退返弹药。')])])
    def test_source_selection_and_explicit_adapter(self):
        p=compile_profile(self.item(),dict(projectile_count=6))
        self.assertEqual(p['adaptive_kill_threshold'],4)
        self.assertEqual(p['maximum_targets'],6)
        self.assertFalse(p['native_guidance_parameters_verified'])
        self.assertEqual(p['adaptive_damage_multiplier'],1.5)
        self.assertTrue(p['source']['adaptive_ordnance']['damage_bonus_implemented'])
        self.assertEqual(p['source']['adaptive_ordnance']['numerical_source']['entry_last_upload'],1768684436352)
        self.assertIn('not original binary',p['source']['adaptive_ordnance']['numerical_source_kind'])
        self.assertEqual(p['parameter_source'],'minecraft_adapter')
    def test_candidate_intrinsic_does_not_enable_another_weapon(self):
        item=self.item();item['sockets'][0]['initial']=0
        self.assertIsNone(compile_profile(item,dict(projectile_count=6)))
        with self.assertRaisesRegex(ValueError,'decoded physical volley'):compile_profile(self.item(),None)
    def test_count_comes_from_selected_description_and_no_bonus_is_guessed(self):
        item=self.item();item['sockets'][1]['plugs'][0]['description']='Defeating multiple combatants refunds ammo.'
        p=compile_profile(item,dict(projectile_count=6))
        self.assertNotIn('adaptive_kill_threshold',p)
    def test_hud_binding_uses_owned_typed_style_and_rejects_truncation(self):
        with tempfile.TemporaryDirectory() as temp:
            root=Path(temp);raw=root/'source/raw';raw.mkdir(parents=True)
            data=bytearray(32+0x559);struct.pack_into('<q',data,24,8);data[32+0x558]=32
            path=raw/'80CED584.bin';path.write_bytes(data)
            evidence=[dict(body_schema='80802B5F',component='80CED584')]
            self.assertEqual(target_hud_binding(root,evidence),'destiny2mod:native_hud/77e00439.json')
            data[32+0x558]=33;path.write_bytes(data);self.assertIsNone(target_hud_binding(root,evidence))
            path.write_bytes(data[:-1])
            with self.assertRaisesRegex(ValueError,'Truncated'):target_hud_binding(root,evidence)
            self.assertIsNone(target_hud_binding(root,[dict(body_schema='00000000',component='80CED584')]))


if __name__=='__main__':unittest.main()
