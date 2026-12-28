import copy
import unittest
import numpy as np
from scipy.spatial.transform import Rotation
from export_animations import local_channels,JSON_REFLECTION,RUNTIME_BASIS,runtime_number
from hand_mounts import hand_binding


class BowHandContactTests(unittest.TestCase):
    def fixture(self):
        rows=[dict(index=i,hash=f'{i+1:08X}',parent=-1,rotation=[0,0,0,1],position=p,scale=1)
              for i,p in enumerate(([0,0,1],[0,0,0],[.1,0,0],[0,0,0]))]
        rows[2]['parent']=1
        pose=np.array([[0,0,0,1,*r['position'],1] for r in rows],float)
        hand=hand_binding(pose,np.eye(4),'left',1,0,2,bind_skeleton=rows)
        rig=dict(units_per_metre=38,source=[dict(rows[3],index=0)],bone_names={'0':'gun'},hands={'lefthand':hand})
        return rows,pose,rig

    def test_weapon_locator_motion_cannot_drag_physical_hand(self):
        rows,pose,rig=self.fixture();changed=pose.copy();changed[2,4:7]=[25,-10,2]
        first=local_channels(np.array([pose]),rows,rig,None)[0]['lefthand']
        second=local_channels(np.array([changed]),rows,rig,None)[0]['lefthand']
        for kind in first:np.testing.assert_allclose(first[kind],second[kind],atol=1e-12)

    def test_terminal_contact_and_source_forearm_axis_survive_wrist_flex(self):
        rows,pose,rig=self.fixture();pose[1,:4]=Rotation.from_euler('z',100,degrees=True).as_quat();pose[1,4:7]=[.3,.1,-.2]
        channels=local_channels(np.array([pose]),rows,rig,None)[0]['lefthand'];h=rig['hands']['lefthand']
        palm=pose[1,4:7]+Rotation.from_quat(pose[1,:4]).apply(h['source_contact_bind_local'])
        actual=JSON_REFLECTION@channels['position'][0]+JSON_REFLECTION@np.array(h['rest_pivot_pixels'])
        np.testing.assert_allclose(actual,RUNTIME_BASIS@palm*38,atol=1e-10)
        up=RUNTIME_BASIS@(pose[0,4:7]-palm);up/=np.linalg.norm(up)
        rotation=Rotation.from_euler('xyz',channels['rotation'][0],degrees=True).as_matrix()
        np.testing.assert_allclose(rotation[:,1],up,atol=1e-10)

    def test_legacy_contact_contract_is_unchanged_without_opt_in(self):
        rows,pose,rig=self.fixture();h=hand_binding(pose,np.eye(4),'left',1,0,2)
        self.assertNotIn('source_contact_bind_local',h)
        self.assertNotIn('source_arm_axis_from_elbow_contact',h)

    def test_runtime_precision_preserves_subpixel_motion_and_rejects_nan(self):
        self.assertEqual(.000095,runtime_number(.000095))
        self.assertEqual(0.0,runtime_number(-1e-12))
        with self.assertRaises(ValueError):runtime_number(float('nan'))


if __name__=='__main__':unittest.main()
