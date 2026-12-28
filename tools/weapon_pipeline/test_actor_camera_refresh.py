import copy,unittest
import numpy as np
from scipy.spatial.transform import Rotation
from refresh_actor_camera import merge_camera_tracks,rebase_animation
from export_animations import local_channels,fixed_number,runtime_number


class CachePreservationTests(unittest.TestCase):
    def test_own_event_timeline_and_part_tracks_survive(self):
        cached={'animations':{'native.example':{'animation_length':2,'sound_effects':{'1':'own event'},
            'bones':{'gun':{'position':{'0':[0,0,0],'2':[1,0,0]}},'magazine':{'position':[7,8,9]}}}}}
        changed=copy.deepcopy(cached['animations'])
        changed['native.example']['sound_effects']={'0':'other event'}
        changed['native.example']['bones']['magazine']['position']=[50,50,50]
        changed['native.example']['bones']['gun']['position']={'0':[2,0,0],'1':[3,0,0]}
        actual=merge_camera_tracks(cached,changed,['gun'])['animations']['native.example']
        self.assertEqual(actual['sound_effects'],{'1':'own event'})
        self.assertEqual(actual['bones']['magazine']['position'],[7,8,9])
        self.assertEqual(actual['bones']['gun']['position'],{'0':[2,0,0],'2':[3,0,0]})
        self.assertEqual(cached['animations']['native.example']['bones']['gun']['position']['0'],[0,0,0])

    def test_unverified_cached_camera_edit_is_rejected(self):
        cached={'animations':{'native.example':{'bones':{'gun':{'position':{'0':[0,0,0]}}}}}}
        previous=copy.deepcopy(cached['animations']);previous['native.example']['bones']['gun']['position']['0']=[1,0,0]
        with self.assertRaisesRegex(ValueError,'differs from checked source'):
            merge_camera_tracks(cached,previous,['gun'],previous)


class RebasePrecisionTests(unittest.TestCase):
    def fixture(self,precise):
        bones=[{'index':0,'hash':'00000001'},{'index':1,'hash':'00000002'}]
        source={'index':0,'hash':'00000002','parent':-1,
            'rotation':[0,0,0,1],'position':[0,0,0],'scale':1}
        old={'source':[source],'bone_names':{'0':'gun'},'hands':{},
            'source_roles':{'camera':0},'units_per_metre':38}
        new=copy.deepcopy(old);reference=np.eye(4);reference[0,3]=-.000003
        new['reference_camera_gun']=reference.tolist()
        poses=np.zeros((3,2,8));poses[:,:,3]=1;poses[:,:,7]=1
        poses[:,1,4:7]=[[.000001,.000003,0],[.000002,.000004,0],[.000003,.000005,0]]
        poses[:,1,:4]=Rotation.from_euler('xyz',[[0,.00004,0],[0,.00005,0],[0,.00006,0]]).as_quat()
        channels,_,_=local_channels(poses,bones,old,0)
        keys=['0','0.0333333','0.0666667'];number=runtime_number if precise else lambda v:float(fixed_number(v))
        animation={'animation_length':.0666667,'loop':False,'sound_effects':{'0.0333333':'own event'},
            'bones':{'gun':{kind:{k:[number(v)for v in row]for k,row in zip(keys,values)}
                for kind,values in channels['gun'].items()},'magazine':{'position':[7,8,9]}}}
        return animation,poses,bones,old,new

    def test_old_two_decimal_and_precise_inputs_keep_source_micro_motion(self):
        for precise in (False,True):
            with self.subTest(precise=precise):
                animation,poses,bones,old,new=self.fixture(precise);before=copy.deepcopy(animation)
                actual,proof=rebase_animation(animation,poses,bones,old,new)
                expected,_,_=local_channels(poses,bones,new,0)
                for kind,values in expected['gun'].items():
                    np.testing.assert_allclose(list(actual['bones']['gun'][kind].values()),values,rtol=0,atol=5.1e-9)
                self.assertNotEqual(actual['bones']['gun']['position']['0'],actual['bones']['gun']['position']['0.0333333'])
                self.assertEqual(list(actual['bones']['gun']['rotation']),['0','0.0333333','0.0666667'])
                self.assertEqual(actual['sound_effects'],before['sound_effects'])
                self.assertEqual(actual['bones']['magazine'],before['bones']['magazine'])
                self.assertEqual(actual['animation_length'],before['animation_length'])
                self.assertEqual(animation,before)
                self.assertLess(proof['roundtrip_error'],1e-5)

    def test_foreign_mapping_or_shortened_source_is_rejected(self):
        animation,poses,bones,old,new=self.fixture(True)
        animation['bones']['gun']['position']['0'][0]+=.2
        with self.assertRaisesRegex(ValueError,'differs from decoded source'):
            rebase_animation(animation,poses,bones,old,new)
        animation,poses,bones,old,new=self.fixture(False)
        with self.assertRaisesRegex(ValueError,'differs from decoded source'):
            rebase_animation(animation,poses[:-1],bones,old,new)


if __name__=='__main__':unittest.main()
