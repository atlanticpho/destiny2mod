import copy,unittest
from pathlib import Path
import numpy as np
from source_motion import read
from source_mounts import composed_ads_view
from export_animations import local_channels

class CurrentActorAdapters(unittest.TestCase):
    def test_lateral_sight_alignment_keeps_actor_depth_and_old_exports_unchanged(self):
        rig={'reference_camera_gun':np.eye(4).tolist()};aim=np.eye(4);aim[:3,3]=[.5,.1,-.2]
        eye=np.eye(4);eye[:3,3]=[.03,0,.18]
        old,_=composed_ads_view(rig,{'camera_gun':aim.tolist()},eye)
        np.testing.assert_allclose(old,aim@eye)
        view,marker=composed_ads_view(rig,{'camera_gun':aim.tolist(),'mc_preserve_actor_eye_relief':True},eye)
        np.testing.assert_allclose(view[1:],old[1:])
        self.assertAlmostEqual(view[0,3],0)
        np.testing.assert_allclose(np.linalg.inv(view)@aim,np.linalg.inv(marker))
        self.assertGreater((np.linalg.inv(view)@aim)[0,3],.4)

    def test_mc_arm_ends_at_original_grip_and_elbow(self):
        root=Path('E:/A1/weapons/renegades_20261018/1685137410')
        if not root.exists():self.skipTest('Current owned actor fixtures unavailable')
        rig=read(root/'converted/current_runtime/rig.json');rig['source']=[];rig['bone_names']={}
        pose=np.load(root/'current_complete_motion/runtime_v2/80A8A0EB.npz')['object_poses'][:1]
        fitted,_,_=local_channels(pose,[],rig,rig['source_roles']['camera'])
        old=copy.deepcopy(rig)
        for hand in old['hands'].values():hand.pop('mc_forearm_length_adapter',None)
        original,_,_=local_channels(pose,[],old,rig['source_roles']['camera'])
        for name,hand in rig['hands'].items():
            np.testing.assert_allclose(fitted[name]['position'],original[name]['position'],atol=1e-6)
            np.testing.assert_allclose(fitted[name]['rotation'],original[name]['rotation'],atol=1e-6)
            length=np.linalg.norm(pose[0,hand['source_elbow'],4:7]-pose[0,hand['source_contact_bone'],4:7])
            actual=fitted[name]['scale'][0,1]*12/rig['units_per_metre']
            self.assertAlmostEqual(actual,length,places=5)
            self.assertLess(actual,.5)

if __name__=='__main__':unittest.main()
