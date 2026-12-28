import struct
import unittest
import numpy as np
from source_fp_camera import socket,pose_camera,local_camera,sampling_camera
from decode_action_selectors import fnv


class ActorCameraTests(unittest.TestCase):
    def test_first_person_consumer_uses_local_not_animated_parent(self):
        binding=dict(name_hash=fnv('fp_camera'),provider_default_verified=True,actors=[dict(entity='fixture')],
            local_matrix=np.eye(4).tolist())
        binding['local_matrix'][2][3]=1.66
        poses=np.array([[0,0,0,1,12,34,56,1],[0,0,0,1,8,9,10,1]],float)
        np.testing.assert_allclose(sampling_camera(poses,dict(actor_camera=binding),1)[:3,3],[0,0,1.66])
        np.testing.assert_allclose(sampling_camera(poses,{},1)[:3,3],[8,9,10])
        np.testing.assert_allclose(sampling_camera(poses,dict(actor_camera=binding),None),np.eye(4))

    def test_default_binding_cannot_silently_accept_unverified_or_scaled_camera(self):
        with self.assertRaisesRegex(ValueError,'Unverified'):local_camera({})
        binding=dict(name_hash=fnv('fp_camera'),provider_default_verified=True,actors=[{}],local_matrix=np.eye(4).tolist())
        binding['local_matrix'][0][0]=2
        with self.assertRaisesRegex(ValueError,'Non-rigid'):local_camera(binding)

    def test_weapon_motion_is_not_cancelled_by_unrelated_utility_motion(self):
        from export_animations import local_channels,RUNTIME_BASIS,JSON_REFLECTION
        binding=dict(name_hash=fnv('fp_camera'),provider_default_verified=True,actors=[{}],local_matrix=np.eye(4).tolist())
        poses=np.zeros((2,2,8));poses[:,:,3]=1;poses[:,:,7]=1
        poses[1,0,4:7]=[0,0,.2] # utility moves; stationary weapon must stay stationary
        bones=[dict(index=0,hash='00000001'),dict(index=1,hash='00000002')]
        rig=dict(source=[dict(index=0,parent=-1,hash='00000002',rotation=[0,0,0,1],position=[0,0,0],scale=1)],
            bone_names={'0':'gun'},units_per_metre=38,actor_camera=binding)
        result,error,_=local_channels(poses,bones,rig,0)
        np.testing.assert_allclose(result['gun']['position'],0)
        poses[1,1,4:7]=[.1,0,.05]
        result,error,_=local_channels(poses,bones,rig,0)
        np.testing.assert_allclose(result['gun']['position'][1],JSON_REFLECTION@RUNTIME_BASIS@np.array([.1,0,.05])*38)
        self.assertLess(error,1e-6)

    def test_socket_is_named_and_evaluates_its_parent_not_utility(self):
        d=bytearray(0x280);struct.pack_into('<Q',d,0,len(d))
        struct.pack_into('<qI',d,24,0x80-24,0)
        struct.pack_into('<I',d,0x7c,0x8080819d)
        at=0x80+0xb8;struct.pack_into('<I',d,at,1)
        struct.pack_into('<q',d,at+8,0x200-at-24)
        struct.pack_into('<I',d,0x1f0,1)
        struct.pack_into('<8f4I',d,0x200,0,0,0,1,0,0,1.66,1,0,0,int(fnv('fp_camera'),16),0)
        row=socket(d,'fp_camera');row['parent_hash']='12345678'
        # Skeleton order deliberately differs from the actor source index.
        bones=[dict(index=0,hash='87654321'),dict(index=1,hash='12345678')]
        poses=np.array([[0,0,0,1,9,9,9,1],[0,0,0,1,1,2,3,1]],float)
        np.testing.assert_allclose(pose_camera(poses,bones,row)[:3,3],[1,2,4.66],atol=1e-6)
        struct.pack_into('<I',d,0x228,0)
        with self.assertRaisesRegex(ValueError,'unique'):socket(d,'fp_camera')

    def test_missing_semantic_parent_is_not_root_zero(self):
        with self.assertRaisesRegex(ValueError,'parent identity'):
            pose_camera(np.zeros((1,8)),[dict(index=0,hash='00000000')],dict(parent_hash='12345678'))


if __name__=='__main__':unittest.main()
