import unittest
import numpy as np
from scipy.spatial.transform import Rotation
from hand_mounts import hand_binding
from export_animations import local_channels,RUNTIME_BASIS,JSON_REFLECTION


class RigidArmAxisTests(unittest.TestCase):
    def test_wrist_flex_cannot_twist_the_entire_mc_forearm(self):
        rows=[dict(index=i,hash=f'{i+1:08X}',parent=-1,rotation=[0,0,0,1],position=p,scale=1)
              for i,p in enumerate(([0,0,1],[0,0,0],[.1,0,0],[0,0,0]))]
        rows[2]['parent']=1
        pose=np.array([[0,0,0,1,*r['position'],1] for r in rows],float)
        current=hand_binding(pose,np.eye(4),'left',1,0,2,source_arm_axis=True)
        self.assertNotIn('source_contact_bind_local',current)
        rig=dict(units_per_metre=38,source=[dict(rows[3],index=0)],bone_names={'0':'gun'},hands={'lefthand':current})
        moved=pose.copy();moved[1,:4]=Rotation.from_euler('z',100,degrees=True).as_quat()
        moved[2,4:7]=[.4,-.2,.5]
        out=local_channels(np.array([moved]),rows,rig,None)[0]['lefthand']
        orientation=Rotation.from_euler('xyz',out['rotation'][0],degrees=True).as_matrix()
        up=RUNTIME_BASIS@(moved[0,4:7]-moved[2,4:7]);up/=np.linalg.norm(up)
        np.testing.assert_allclose(orientation[:,1],up,atol=1e-12)
        endpoint=JSON_REFLECTION@out['position'][0]+JSON_REFLECTION@np.asarray(current['rest_pivot_pixels'])
        np.testing.assert_allclose(endpoint,RUNTIME_BASIS@moved[2,4:7]*38,atol=1e-12)
        old=hand_binding(pose,np.eye(4),'left',1,0,2)
        self.assertNotIn('source_arm_axis_from_elbow_contact',old)


if __name__=='__main__':unittest.main()
