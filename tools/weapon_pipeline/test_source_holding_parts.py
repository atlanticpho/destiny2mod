import unittest
from source_holding_parts import compose,protect_ads_fixed_axes,reconcile_existing_ads_holding
import copy
from source_trigger_mode import apply
from decode_action_selectors import fnv


class EquippedPartsTests(unittest.TestCase):
    def fixture(self):
        channels=lambda x:dict(position={'0':[x,0,0]},rotation={'0':[0,0,0]},scale={'0':[1,1,1]})
        animations={f'native.{t.lower()}':dict(bones=dict(root=channels(2),part=channels(x)))
                    for t,x in [('A',10),('B',0),('C',0)]}
        selectors=dict(evaluations=[dict(action_hash=fnv(a),variants=[dict(choices=[dict(clip=t)])])
                         for a,t in [('idle','A'),('fire','B'),('reload_full','C')]])
        rig=dict(source=[dict(index=0,parent=-1),dict(index=1,parent=0)],bone_names={'0':'root','1':'part'})
        return animations,selectors,rig

    def test_only_static_parts_use_agreeing_owned_combat_pose(self):
        a,s,r=self.fixture();out,proof=compose(a,s,r)
        self.assertEqual(out['native.a']['bones']['part']['position']['0.0000000'],[0,0,0])
        self.assertEqual(out['native.a']['bones']['root'],a['native.a']['bones']['root'])
        self.assertEqual(out['native.b'],a['native.b']);self.assertEqual(len(proof),1)
        self.assertEqual(a['native.a']['bones']['part']['position']['0'],[10,0,0])

    def test_dynamic_holding_parts_and_conflicting_combat_are_preserved(self):
        a,s,r=self.fixture();a['native.a']['bones']['part']['position']['1']=[9,0,0]
        self.assertEqual(compose(a,s,r),(a,[]))
        a,s,r=self.fixture();a['native.c']['bones']['part']['position']['0']=[1,0,0]
        self.assertEqual(compose(a,s,r),(a,[]))

    def test_selected_explicit_trigger_effect_not_candidate_pool(self):
        item=dict(sockets=[dict(index=0,initial=1,plugs=[dict(hash=1,description='可进行全自动射击。'),
                                                       dict(hash=2,description='Other')])])
        data=dict(fire_mode=['semi'],rpm=260);apply(item,data)
        self.assertEqual(data['fire_mode'],['auto']);self.assertEqual(data['rpm'],260)
        item['sockets'][0]['initial']=2;data=dict(fire_mode=['semi']);apply(item,data)
        self.assertEqual(data['fire_mode'],['semi'])

    def test_recoiled_fire_entry_uses_agreeing_stable_endpoints(self):
        a,s,r=self.fixture()
        a['native.b']['bones']['part']['position']={'0':[0,0,3.48],'.5':[-1.09,0,0],'.6':[-1.09,0,0]}
        a['native.c']['bones']['part']['position']={'0':[-1.05,0,0],'2.9':[-1.09,0,0],'3':[-1.09,0,0]}
        out,proof=compose(a,s,r)
        self.assertEqual([-1.09,0,0],out['native.a']['bones']['part']['position']['0.0000000'])
        self.assertEqual('combat_stable_terminal_consensus',proof[0]['equipped_basis'])
        self.assertEqual(a['native.b'],out['native.b'])
        a['native.c']['bones']['part']['position']['2.9']=[-1,0,0]
        self.assertEqual((a,[]),compose(a,s,r))

    def test_folding_sight_rotation_is_not_a_misplaced_magazine(self):
        a,s,r=self.fixture();a['native.a']['bones']['part']['position']['0']=[0,0,0]
        a['native.a']['bones']['part']['rotation']['0']=[-75,0,0]
        self.assertEqual(compose(a,s,r),(a,[]))

    def ads_fixture(self):
        a,s,r=self.fixture()
        channel=lambda x:dict(position={'0':x},rotation={'0':[0,0,0]},scale={'0':[1,1,1]})
        a['native.d']=dict(bones=dict(root=channel([0,0,0]),part=channel([0,-.8,1.68])))
        a['native.e']=dict(bones=dict(root=channel([0,0,0]),part=channel([0,-.8,0])))
        a['native.e']['bones']['part']['position']['1']=[0,-.8,1.71]
        for tag in ('native.b','native.c'):
            a[tag]['bones']['part']=channel([0,0,1.71])
        s['evaluations'].extend([dict(action_hash=fnv(action),variants=[dict(choices=[dict(clip=tag)])])
                                for action,tag in [('iron_sight_idle','D'),('iron_sight_fire','E')]])
        return a,s,r

    def test_ads_fixed_axis_is_not_overridden_by_hip_consensus(self):
        a,s,r=self.ads_fixture();out,proof=compose(a,s,r)
        # No weapon identity, fixed offset, duration, or particular axis is special.
        self.assertEqual([0,-.8,1.71],out['native.d']['bones']['part']['position']['0.0000000'])
        guard=next(p for p in proof if p['clip']=='D')
        self.assertEqual([1],guard['ads_preserved_translation_axes'])
        self.assertEqual(['E'],guard['ads_entry_sources'])
        for clip in ('native.b','native.c','native.e'):
            self.assertEqual(a[clip],out[clip])
        self.assertEqual(out['native.d']['bones']['root'],a['native.d']['bones']['root'])

    def test_ads_guard_requires_all_shots_and_fixed_orientation(self):
        a,s,r=self.ads_fixture()
        a['native.e']['bones']['part']['position']['1'][1]=-.7
        self.assertEqual([0,0,1.71],compose(a,s,r)[0]['native.d']['bones']['part']['position']['0.0000000'])
        a,s,r=self.ads_fixture();a['native.e']['bones']['part']['rotation']['1']=[3,0,0]
        self.assertEqual([0,0,1.71],compose(a,s,r)[0]['native.d']['bones']['part']['position']['0.0000000'])
        a,s,r=self.ads_fixture();s['evaluations'][-1]['variants'][0]['choices'].append(dict(clip='MISSING'))
        self.assertEqual([0,0,1.71],compose(a,s,r)[0]['native.d']['bones']['part']['position']['0.0000000'])

    def test_reconcile_only_recorded_ads_fixed_axes_and_alias(self):
        a,s,r=self.ads_fixture();original=copy.deepcopy(a)
        a['native.d']['bones']['part']['position']={'0':[0,0,1.71]}
        a['idle_aim']=copy.deepcopy(a['native.d'])
        entry=dict(clip='D',bone='part',before={k:v['0'] for k,v in original['native.d']['bones']['part'].items()},
                   after={k:v['0'] for k,v in a['native.d']['bones']['part'].items()})
        runtime=dict(source_ads_fire_dispatch=dict(status='resolved',original_ads_action_dispatch_recovered=True,clips=[dict(tag='E')]),
                     action_evidence=dict(idle_aim=dict(candidates=[dict(clip='D')])),mc_holding_parts=[entry])
        document=dict(animations=a);prior=copy.deepcopy(document)
        changes=reconcile_existing_ads_holding(document,runtime,r)
        self.assertEqual(1,len(changes))
        for name in ('native.d','idle_aim'):
            self.assertEqual([0,-.8,1.71],a[name]['bones']['part']['position']['0'])
            self.assertEqual(a[name]['bones']['root'],prior['animations'][name]['bones']['root'])
        for name in set(a)-{'native.d','idle_aim'}:self.assertEqual(a[name],prior['animations'][name])
        self.assertEqual([],reconcile_existing_ads_holding(document,runtime,r))

    def test_no_unrecorded_or_externally_modified_holding_restore(self):
        a,s,r=self.ads_fixture()
        runtime=dict(source_ads_fire_dispatch=dict(status='resolved',original_ads_action_dispatch_recovered=True,clips=[dict(tag='E')]),
                     action_evidence=dict(idle_aim=dict(candidates=[dict(clip='D')])),mc_holding_parts=[])
        document=dict(animations=a);self.assertEqual([],reconcile_existing_ads_holding(document,runtime,r))
        runtime['mc_holding_parts']=[dict(clip='D',bone='part',before={k:v['0'] for k,v in a['native.d']['bones']['part'].items()},
                                        after=dict(position=[0,0,1.71],rotation=[0,0,0],scale=[1,1,1]))]
        with self.assertRaises(ValueError):reconcile_existing_ads_holding(document,runtime,r)

if __name__ == '__main__':unittest.main()
