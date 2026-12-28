import copy
import unittest
from source_ads_fire import preserve_ads_static_parts,within_duration,repair_static_part_timelines


class AdsPartTests(unittest.TestCase):
    def test_holding_timeline_cannot_extend_shot_or_retime_bolt(self):
        part=lambda a:dict(position={'0':[0,0,0],'3.2':[0,0,0]},
            rotation={'0':[a,0,0],'3.2':[a,0,0]},scale={'0':[1,1,1],'3.2':[1,1,1]})
        shot=dict(animation_length=.8,bones={'sight':part(-75),'bolt':part(0)})
        shot['bones']['bolt']['position']={'0':[0,0,0],'.1':[0,0,3],'.8':[0,0,0]}
        aim=dict(bones={'sight':part(0),'bolt':part(0)})
        before=copy.deepcopy(shot['bones']['bolt'])
        preserve_ads_static_parts(shot,aim,['sight','bolt'])
        self.assertEqual(before,shot['bones']['bolt'])
        self.assertTrue(all(float(t)<=.8 for v in shot['bones']['sight'].values() for t in v))
        self.assertIn('3.2',aim['bones']['sight']['rotation'])

    def test_clipping_preserves_interior_times_and_boundary_interpolation(self):
        original={'position':{'0':[0,0,0],'.4':[1,0,0],'1.2':[3,0,0]}}
        clipped=within_duration(original,.8)['position']
        self.assertEqual([1,0,0],clipped['.4'])
        self.assertAlmostEqual(2,clipped['0.8000000'][0])
        self.assertIn('1.2',original['position'])

    def test_migration_is_scoped_and_idempotent(self):
        bone={'position':{'0':[0,0,0],'3.2':[0,0,0]}}
        document={'animations':{'mc_ads.shot':{'animation_length':.8,'bones':{'sight':copy.deepcopy(bone),'root':copy.deepcopy(bone)}}}}
        runtime={'mc_ads_fire_clips':{'native.shot':'mc_ads.shot'},'mc_ads_static_parts':[
            {'animation':'mc_ads.shot','parts':[{'bone':'sight'}]}]}
        self.assertEqual(1,len(repair_static_part_timelines(document,runtime)))
        self.assertIn('3.2',document['animations']['mc_ads.shot']['bones']['root']['position'])
        self.assertEqual([],repair_static_part_timelines(document,runtime))

    def test_sight_stays_deployed_but_bolt_motion_survives(self):
        def part(angle):return dict(position={'0':[0,0,0]},rotation={'0':[angle,0,0]},scale={'0':[1,1,1]})
        shot=dict(bones=dict(sight=part(-75),bolt=part(0),root=part(0)))
        shot['bones']['bolt']['position']['.1']=[0,0,3]
        aim=dict(bones=dict(sight=part(0),bolt=part(0),root=part(10)))
        before=copy.deepcopy(shot)
        proof=preserve_ads_static_parts(shot,aim,['sight','bolt'])
        self.assertEqual(['sight'],[p['bone'] for p in proof])
        self.assertEqual(aim['bones']['sight'],shot['bones']['sight'])
        self.assertEqual(before['bones']['bolt'],shot['bones']['bolt'])
        self.assertEqual(before['bones']['root'],shot['bones']['root'])

    def test_moving_sight_and_displaced_parts_are_not_frozen(self):
        shot=dict(bones={'part':dict(position={'0':[1,0,0]},rotation={'0':[-75,0,0]},scale={'0':[1,1,1]})})
        aim=copy.deepcopy(shot);aim['bones']['part']['position']['0']=[0,0,0]
        self.assertEqual([],preserve_ads_static_parts(shot,aim,['part']))
        aim=copy.deepcopy(shot);shot['bones']['part']['rotation']['.1']=[0,0,0]
        self.assertEqual([],preserve_ads_static_parts(shot,aim,['part']))
