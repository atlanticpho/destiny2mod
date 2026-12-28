"""Permanent source plan export keeps native ownership and branch coverage."""
from pathlib import Path
import unittest
from decode_action_selectors import fnv
from source_firing_assets import plans,refresh_routes


FORTE=Path('E:/A1/weapons/workbench/531591352/runs/794de7ba8596')
PULSE=Path('E:/A1/weapons/workbench/3361694402/runs/251134a567f0')


class FiringAssetsTests(unittest.TestCase):
    def test_stale_evaluation_is_recomputed_without_editing_selector(self):
        path=next((PULSE/'converted/native').glob('*_player_selectors.json'));before=path.read_bytes()
        result=plans(PULSE)
        ads=[p for p in result['plans'] if p['action_hash']==fnv('iron_sight_fire')]
        self.assertEqual({p['clip'] for p in ads},{'80A8A32E'})
        self.assertEqual(before,path.read_bytes())

    def test_names_do_not_authorize_or_hide_a_source_action(self):
        assets=refresh_routes(FORTE)
        for action in assets.routes['actions']:action['names']=[]
        result=plans(FORTE,assets)
        self.assertEqual(result['unresolved_plans'],0)
        self.assertEqual(sum(a['choices'] for a in result['scope']),len(result['plans']))
        self.assertEqual({p['clip'] for p in result['plans'] if p['action_hash']==fnv('iron_sight_fire')},{'80A8A179'})
        self.assertTrue(all(p['runtime_executable'] is False for p in result['plans']))

    def test_unresolved_variant_stays_in_coverage(self):
        assets=refresh_routes(FORTE)
        action=next(a for a in assets.routes['actions'] if a['action_hash']==fnv('fire'))
        action['variants'].append(dict(runtime_conditions={'999':'UNKNOWN'},choices=[],source_action_unresolved=True))
        result=plans(FORTE,assets)
        unresolved=[p for p in result['plans'] if p['status']=='unresolved_variant']
        self.assertEqual(len(unresolved),1)
        self.assertEqual(unresolved[0]['runtime_conditions'],{'999':'UNKNOWN'})
        self.assertFalse(unresolved[0]['runtime_executable'])


if __name__=='__main__':unittest.main()
