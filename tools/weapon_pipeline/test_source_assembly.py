import copy
import unittest
from assemble_source_player import resolve_roles,reference_pose
from decode_action_selectors import fnv


class SourceAssemblyTests(unittest.TestCase):
    def test_absolute_decoder_rejects_additive_before_emulator_execution(self):
        from decode_latest import LatestRuntime
        runtime=LatestRuntime.__new__(LatestRuntime)
        with self.assertRaisesRegex(ValueError,'Additive clip'):
            runtime.decode(b'',dict(mode_raw=1),0.)

    def fixture(self):
        # Deliberately differs from the source samples' 2/19/20/21/22/72 indices.
        specs=[('b_utility',-1),('b_r_forearm',-1),('b_r_hand',1),('EF4BAB19',2),
               ('b_l_forearm',-1),('b_l_hand',4),('CAA7BCC3',5),('ABCDEF01',3),('ABCDEF02',7)]
        bones=[dict(index=i,hash=fnv(name) if name.startswith('b_') else name,parent=parent) for i,(name,parent) in enumerate(specs)]
        weapon=[dict(index=0,hash='ABCDEF01',parent=-1),dict(index=1,hash='ABCDEF02',parent=0)]
        return bones,weapon

    def test_resolves_different_indices_and_arbitrary_weapon_hashes(self):
        bones,weapon=self.fixture();r=resolve_roles(bones,weapon)
        self.assertEqual(0,r['camera']);self.assertEqual(6,r['hands']['left']['contact'])
        self.assertEqual({0:7,1:8},r['weapon_indices'])

    def test_source_hash_padding_is_not_a_different_bone(self):
        bones,weapon=self.fixture();bones[-1]['hash']='0ABCDEF2';weapon[-1]['hash']='abcdef2'
        self.assertEqual(8,resolve_roles(bones,weapon)['weapon_indices'][1])

    def test_owned_left_hand_root_does_not_retarget_to_right_hand(self):
        bones,weapon=self.fixture();bones[7]['parent']=6
        roles=resolve_roles(bones,weapon)
        self.assertEqual('left',roles['holding_hand'])
        self.assertEqual({0:7,1:8},roles['weapon_indices'])
        bones[8]['parent']=3
        with self.assertRaisesRegex(ValueError,'ancestry'):resolve_roles(bones,weapon)

    def test_root_on_forearm_is_not_admitted_as_a_hand_attachment(self):
        bones,weapon=self.fixture();bones[7]['parent']=4
        with self.assertRaisesRegex(ValueError,'owned Guardian hand'):resolve_roles(bones,weapon)

    def test_rejects_wrong_contact_hierarchy_and_duplicate_identity(self):
        bones,weapon=self.fixture();bones[6]['parent']=2
        with self.assertRaisesRegex(ValueError,'attachment hierarchy'):resolve_roles(bones,weapon)
        bones,weapon=self.fixture();bones.append(copy.deepcopy(bones[0]))
        with self.assertRaisesRegex(ValueError,'Duplicate'):resolve_roles(bones,weapon)

    def test_reference_keeps_weighted_conditions_and_never_substitutes_fire(self):
        s=dict(evaluations=[dict(action_hash=fnv('idle'),variants=[dict(runtime_conditions={'12':'TEST'},choices=[
            dict(clip='A',weight=.2),dict(clip='B',weight=.8)])])])
        r=reference_pose(s,dict(clips=[dict(tag='A'),dict(tag='B')]))
        self.assertEqual('B',r['clip']);self.assertEqual(2,len(r['candidates']))
        s['evaluations'][0]['action_hash']=fnv('fire')
        with self.assertRaisesRegex(ValueError,'No decoded source idle'):reference_pose(s,dict(clips=[dict(tag='A')]))


if __name__=='__main__':unittest.main()
