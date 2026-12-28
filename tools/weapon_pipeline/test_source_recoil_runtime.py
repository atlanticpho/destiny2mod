import copy
import unittest
from source_recoil_runtime import compile_motion


class RuntimeCompilation(unittest.TestCase):
    def fixture(self):
        e=dict(op='constant',value=.2)
        state={f'fraction_growth_{i}':dict(expression=e) for i in range(4)}
        state['fraction_recovery_time']=dict(expression=dict(op='curve',stat='rate',minimum=0,maximum=100,values=[1,2]))
        p=dict(state_parameters=state,barrel_resources=dict(fraction_provider_curves=[dict(expression=dict(op='saturate',args=[dict(op='input',hash='previous_recoil_fraction')])) for _ in range(4)],fraction_bounds=dict(lower=0,upper=1)),
               parameters={k:dict(scope_expression=e) for k in ['angle_cap','outward_speed','return_speed']},
               state_fraction_input=dict(source_curve_provider_epsilon=.0001))
        curves={f'recoil_{axis}_{end}':{} for axis in ['yaw','pitch','radial_yaw','radial_pitch'] for end in ['min','max']}
        return p,curves
    def test_equivalent_branches_compile_without_gun_identity(self):
        p,c=self.fixture();r=compile_motion(p,c)
        self.assertEqual(r['selection'],'source_branches_identical')
        self.assertEqual(r['aim_policy'],'mc_source_shot_delta_v1')
        self.assertEqual(c[r['recovery_time']['curve']]['stat'],'rate')
    def test_distinct_providers_preserved_with_explicit_mc_policy(self):
        p,c=self.fixture();p['barrel_resources']['fraction_provider_curves'][3]['expression']=dict(op='constant',value=0)
        result=compile_motion(p,c)
        self.assertEqual(result['selection'],'mc_ads_grounded_crouch_v1')
        self.assertFalse(result['selector_evidence']['second_native_semantics_verified'])
        self.assertEqual(result['provider_branches'][3],dict(op='constant',value=[0]*4))
        self.assertEqual(result['provider_branches'][0]['op'],'saturate')
    def test_unknown_condition_is_not_false(self):
        p,c=self.fixture();p['parameters']['angle_cap']['scope_expression']=dict(op='conditional')
        before=copy.deepcopy(c)
        with self.assertRaisesRegex(ValueError,'conditional'):compile_motion(p,c)
        self.assertEqual(c,before)
    def test_existing_stat_keys_are_not_overwritten(self):
        p,c=self.fixture();c['recoil_motion_curve_0']={'old':'keep'}
        r=compile_motion(p,c)
        self.assertEqual(c['recoil_motion_curve_0'],{'old':'keep'})
        self.assertEqual(r['recovery_time']['curve'],'recoil_motion_curve_1')
