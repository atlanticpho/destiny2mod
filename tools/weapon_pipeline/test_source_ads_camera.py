from pathlib import Path
from tempfile import TemporaryDirectory
import unittest
import numpy as np
from source_motion import write,sha
from source_mounts import mounts_from_source
from package_current_weapon import current_ads_camera


class SourceAdsCameraTests(unittest.TestCase):
    def test_dolly_scope_cannot_replace_eye_without_coupled_camera(self):
        import struct
        from unittest.mock import patch
        from source_mounts import selected_scope_eye
        with TemporaryDirectory() as tmp:
            source=Path(tmp);(source/'raw').mkdir()
            data=bytearray(0x300)
            struct.pack_into('<Q',data,0,len(data));struct.pack_into('<q',data,24,0x80-24)
            struct.pack_into('<I',data,0x7c,0x80802b93)
            struct.pack_into('<I',data,0x80+0x154,0x80802ba4)
            eye=dict(name='iron_sight',source_component='81234567')
            for distance,accepted in ((0,True),(.5,False)):
                struct.pack_into('<f',data,0x164,distance)
                (source/'raw/81234567.bin').write_bytes(data)
                with patch('source_scope.discover',return_value=[eye]):
                    result,audit=selected_scope_eye(source,{},allow_dolly=False)
                self.assertEqual(result is not None,accepted)
                self.assertEqual(audit['dolly_metres'],distance)
                with patch('source_scope.discover',return_value=[eye]):
                    self.assertIsNotNone(selected_scope_eye(source,{})[0])

    def test_equipped_scope_overrides_pattern_eye_for_view_and_projectile(self):
        pattern=np.eye(4);pattern[:3,3]=[-.2,.08,.2]
        selected=np.eye(4);selected[:3,3]=[-.49,0,.24]
        muzzle=np.eye(4);muzzle[0,3]=.8
        rig=dict(units_per_metre=38,bone_names={'0':'root'},reference_camera_gun=np.eye(4),source=[dict(parent=-1,rotation=[0,0,0,1],position=[0,0,0],scale=1)])
        geo={'minecraft:geometry':[dict(bones=[dict(name='root',poly_mesh=dict(positions=[[0,0,0],[1,1,1]])),dict(name='view')])]}
        evidence=dict(rows=[dict(name='primary_trigger',name_hash='60FECDD4',parent_index=0,object_matrix=muzzle),
                            dict(name='iron_sight',name_hash='eye',parent_index=0,object_matrix=pattern)],
                      native_ads_camera=dict(camera_gun=np.eye(4)),selected_scope_eye=dict(object_matrix=selected,parent_index=0,local_matrix=selected))
        mounts,profile=mounts_from_source(geo,rig,evidence)
        np.testing.assert_allclose(mounts['iron_view']['pivot'],[0,.24*38,.49*38])
        np.testing.assert_allclose(profile['ads'],[0,-.24*38/16,-1.29*38/16])
        # An optical-mask fallback cannot replace an explicit scope marker.
        evidence['optical_axis']=dict(lateral_center=[.1,.1])
        self.assertEqual(mounts_from_source(geo,rig,evidence)[0]['iron_view'],mounts['iron_view'])

    def test_rotated_eye_maps_muzzle_to_its_own_camera_basis(self):
        from scipy.spatial.transform import Rotation
        socket=np.eye(4);socket[:3,3]=[.8,0,.1]
        eye=np.eye(4);eye[:3,:3]=Rotation.from_euler('z',10,degrees=True).as_matrix();eye[:3,3]=[-.1,0,.2]
        rig=dict(units_per_metre=38,bone_names={'0':'root'},reference_camera_gun=np.eye(4),source=[dict(parent=-1,rotation=[0,0,0,1],position=[0,0,0],scale=1)])
        geo={'minecraft:geometry':[dict(bones=[dict(name='root',poly_mesh=dict(positions=[[0,0,0],[1,1,1]])),dict(name='view')])]}
        evidence=dict(rows=[dict(name='primary_trigger',name_hash='60FECDD4',parent_index=0,object_matrix=socket),
                            dict(name='iron_sight',name_hash='eye',parent_index=0,object_matrix=eye)])
        mounts,profile=mounts_from_source(geo,rig,evidence)
        projected=np.linalg.solve(eye,socket[:,3])
        np.testing.assert_allclose(profile['ads'],[-projected[1]*38/16,projected[2]*38/16,-projected[0]*38/16],atol=1e-5)
        self.assertNotEqual(mounts['iron_view']['rotation'],[0,0,0])
        # Named sockets need the same animated ADS compensation as providers.
        aim=np.eye(4);aim[:3,:3]=Rotation.from_euler('z',15,degrees=True).as_matrix();aim[:3,3]=[.2,.1,0]
        evidence['native_ads_camera']=dict(camera_gun=aim)
        corrected,neutral=mounts_from_source(geo,rig,evidence)
        from source_mounts import composed_ads_view
        from convert import vector
        expected,_=composed_ads_view(rig,evidence['native_ads_camera'],eye)
        np.testing.assert_allclose(corrected['iron_view']['pivot'],vector(expected[:3,3],38),atol=1e-7)
        self.assertNotEqual(corrected['iron_view']['pivot'],mounts['iron_view']['pivot'])
        np.testing.assert_allclose(neutral['ads'],profile['ads'],atol=1e-5)

    def test_missing_socket_uses_authored_camera_and_keeps_existing_view_basis(self):
        socket=np.eye(4);socket[0,3]=.5;camera=np.eye(4);camera[0,3]=.1
        rig=dict(units_per_metre=16,bone_names={'0':'root'},reference_camera_gun=np.eye(4),source=[dict(parent=-1,rotation=[0,0,0,1],position=[0,0,0],scale=1)])
        anchor=dict(name='idle_view',parent='view',pivot=[1,2,3],rotation=[4,5,6])
        geo={'minecraft:geometry':[dict(bones=[dict(name='root',poly_mesh=dict(positions=[[0,0,0],[1,1,1]])),dict(name='view'),anchor])]}
        evidence=dict(rows=[dict(name='primary_trigger',name_hash='60FECDD4',parent_index=0,object_matrix=socket)],
            native_ads_camera=dict(camera_gun=camera))
        mounts,profile=mounts_from_source(geo,rig,evidence)
        self.assertEqual({k:anchor[k] for k in ('parent','pivot','rotation')},mounts['iron_view'])
        self.assertEqual([0,0,-.6],profile['ads'])
        evidence.pop('native_ads_camera')
        with self.assertRaisesRegex(ValueError,'iron_sight'):mounts_from_source(geo,rig,evidence)

    def test_source_camera_rejects_changed_samples_and_disagreeing_candidates(self):
        with TemporaryDirectory() as tmp:
            root=Path(tmp);decoded=root/'current_complete_motion/runtime_v2';decoded.mkdir(parents=True)
            rig=dict(source=[dict(index=0,parent=-1)],source_roles=dict(camera=0,weapon_indices={'0':1}))
            rows=[]
            for tag,x in [('AAAA',.2),('BBBB',.3)]:
                poses=np.zeros((1,2,8));poses[:,:,3]=1;poses[:,:,7]=1;poses[0,1,4]=x
                path=decoded/f'{tag}.npz';np.savez_compressed(path,object_poses=poses)
                rows.append(dict(tag=tag,sha256='source',output_sha256=sha(path.read_bytes())))
            write(decoded/'decode_report.json',dict(clips=rows,actor_policy='synthetic_test'))
            def runtime(tags):return dict(scheduler='native_full_pose_v1',
                action_evidence=dict(idle_aim=dict(candidates=[dict(clip=t) for t in tags])))
            result=current_ads_camera(root,runtime(['AAAA']),rig)
            self.assertAlmostEqual(.2,result['camera_gun'][0][3])
            with self.assertRaisesRegex(ValueError,'Distinct ADS neutral'):current_ads_camera(root,runtime(['AAAA','BBBB']),rig)
            (decoded/'AAAA.npz').write_bytes(b'changed')
            with self.assertRaisesRegex(ValueError,'Current ADS pose changed'):current_ads_camera(root,runtime(['AAAA']),rig)
