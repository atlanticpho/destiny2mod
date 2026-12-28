import json
import math
from pathlib import Path
import subprocess
import tempfile
import unittest

from batch import native_animation_status
from convert import rigid_bones, vector
from inspect_clips import inspect
from export_animations import RUNTIME_BASIS, JSON_REFLECTION, transform, continuous_euler, fixed_number
import numpy as np
from scipy.spatial.transform import Rotation

SOURCE=Path('E:/A1/weapons/mountaintop/source')
OUTPUT=SOURCE.parent/'converted'
REPO=Path(__file__).resolve().parents[2]


class PipelineTests(unittest.TestCase):
    def test_rigid_mesh_rejects_weighted_skinning(self):
        part=dict(positions=[[0,0,0]],weights=[dict(indices=[0,1,0,0],values=[128,127,0,0])])
        with self.assertRaisesRegex(ValueError,'Weighted skinning'): rigid_bones(part,{0,1})
        part['weights'][0]['values']=[255,0,0,0]
        self.assertEqual([0],rigid_bones(part,{0,1}))
        with self.assertRaises(ValueError): rigid_bones(part,{1})

    def test_latest_clip_header_and_masks(self):
        data=(SOURCE/'raw/80A8A126.bin').read_bytes()
        clip=inspect(data,'80A8A126')
        self.assertEqual((89,76,76),(clip['frames'],clip['nodes'],clip['channels']))
        bad=bytearray(data);bad[0x140:0x142]=b'\x00\x00'
        with self.assertRaisesRegex(ValueError,'dimensions'):inspect(bad,'bad')
        self.assertFalse(clip['bone_binding_verified'])

    def test_real_geometry_retains_parts_and_scale(self):
        geo=json.loads((OUTPUT/'geo_models/gun/mountaintop_geo.json').read_text())['minecraft:geometry'][0]
        meshes={b['name']:b['poly_mesh'] for b in geo['bones'] if 'poly_mesh' in b}
        self.assertEqual(11,len(meshes))
        self.assertEqual(27652,sum(len(m['polys']) for m in meshes.values()))
        self.assertEqual(22493,sum(len(m['positions']) for m in meshes.values()))
        for f in (SOURCE/'models').glob('*.json'):
            parts=json.loads(f.read_text(encoding='utf-8-sig'))
            if isinstance(parts,dict):parts=[parts]
            for part in parts:
                matching=[m for n,m in meshes.items() if n.startswith(f'mesh_{f.stem.lower()}_{part["index"]}_')]
                expected={tuple(vector(p,38)) for p in part['positions']}
                actual={tuple(p) for m in matching for p in m['positions']}
                self.assertEqual(expected,actual)
        # BedrockPolyMesh flips Y: composite source -> runtime has det +1.
        x,y,z=(vector(v) for v in ([1,0,0],[0,1,0],[0,0,1]))
        for v in (x,y,z):v[1]*=-1
        cross=[x[1]*y[2]-x[2]*y[1],x[2]*y[0]-x[0]*y[2],x[0]*y[1]-x[1]*y[0]]
        self.assertEqual(z,cross)

    def test_audio_groups_and_duration_survive(self):
        report=json.loads((OUTPUT/'audio_report.json').read_text())
        self.assertEqual(126,len(report['files']))
        self.assertEqual(12,len(report['groups']))
        self.assertTrue(all(Path(r['file']).is_file() for r in report['files'].values()))
        self.assertTrue(all(r['frames']>0 and r['sample_rate']>0 and r['duration']>0 for r in report['files'].values()))
        unnamed=[r for r in report['groups'] if r.get('source_kind')=='unnamed_sequence']
        self.assertTrue(all(r['binding']=='unresolved_sequence_event' for r in unnamed))

    def test_missing_or_empty_animation_cannot_pass_export_gate(self):
        geometry=OUTPUT/'geo_models/gun/mountaintop_geo.json'
        with tempfile.TemporaryDirectory() as temp:
            path=Path(temp)/'weapon.animation.json'
            self.assertFalse(native_animation_status(path,geometry)['ready'])
            path.write_text(json.dumps({'animations':{n:{'bones':{}} for n in ('idle','draw','shoot','reload_empty','put_away')}}))
            self.assertFalse(native_animation_status(path,geometry)['ready'])

    def test_native_animation_reconstructs_camera_relative_weapon_vertices(self):
        content=json.loads((OUTPUT/'animations/mountaintop_native.animation.json').read_text())
        clip=content['animations']['native.80a8a126']
        rig=json.loads((OUTPUT/'rig.json').read_text())
        fp=json.loads((SOURCE/'first_person_skeleton.json').read_text())
        mapping={int(b['hash'],16):b['index'] for b in fp}
        poses=np.load(SOURCE.parent/'animation_research/decoded/80A8A126.npz')['object_poses']
        basis=np.eye(4);basis[:3,:3]=RUNTIME_BASIS
        sample=np.array([.234,.025,.12,1.])
        for frame in [0,44,88]:
            pose=poses[frame*4];camera=np.linalg.inv(transform(pose[2,:4],pose[2,4:7],pose[2,7]))
            globals_={}
            for b in rig['source']:
                i=b['index'];parent=b['parent'];track=clip['bones'][rig['bone_names'][str(i)]]
                key=f'{frame/30:.7f}'
                local=np.eye(4);local[:3,:3]=Rotation.from_euler('xyz',np.array(track['rotation'][key],dtype=float),degrees=True).as_matrix()*np.array(track['scale'][key],dtype=float)
                rest=np.array(b['position'])-(np.array(rig['source'][parent]['position']) if parent!=-1 else 0)
                local[:3,3]=RUNTIME_BASIS@rest+JSON_REFLECTION@np.array(track['position'][key],dtype=float)/rig['units_per_metre']
                globals_[i]=globals_[parent]@local if parent!=-1 else local
                vertex=basis@sample;vertex[:3]-=RUNTIME_BASIS@np.array(b['position'])
                rendered=globals_[i]@vertex
                p=pose[mapping[int(b['hash'],16)]]
                expected=basis@np.linalg.inv(rig['reference_camera_gun'])@camera@transform(p[:4],p[4:7],p[7])@np.linalg.inv(transform(b['rotation'],b['position'],b['scale']))@sample
                # Two-decimal local translations accumulate through <= 3 bones;
                # allow 0.002 source metres (0.032 model pixels) including angles.
                np.testing.assert_allclose(rendered,expected,atol=.002,rtol=0)

    def test_sparse_absolute_weapon_channels_use_bind_pose(self):
        animations=json.loads((OUTPUT/'animations/mountaintop_native.animation.json').read_text())['animations']
        for tag in ['80a8a116','80a8a127']:
            barrel=animations['native.'+tag]['bones']['native_34632d75']
            np.testing.assert_allclose(np.array(list(barrel['position'].values()),dtype=float),0,atol=1e-5)
            np.testing.assert_allclose(np.array(list(barrel['rotation'].values()),dtype=float),0,atol=1e-4)
        self.assertNotIn('native.80a8a128',animations)

    def test_rotation_crosses_gimbal_without_branch_jump(self):
        angles=[[17,y,33] for y in np.linspace(80,100,81)]
        mats=Rotation.from_euler('xyz',angles,degrees=True).as_matrix()
        actual=continuous_euler(mats)
        self.assertLess(np.abs(np.diff(actual,axis=0)).max(),1.)
        np.testing.assert_allclose(Rotation.from_euler('xyz',actual,degrees=True).as_matrix(),mats,atol=1e-7)

    def test_no_exponent_literals_reach_molang(self):
        self.assertEqual('0',fixed_number(-7e-7))
        self.assertEqual('1.24',fixed_number(1.236))
        model=json.loads((OUTPUT/'mountaintop_native.bbmodel').read_text())
        for animation in model['animations']:
            for bone in animation['animators'].values():
                for key in bone['keyframes']:
                    if key['channel'] not in ('position','rotation','scale'):continue
                    for value in key['data_points'][0].values():
                        self.assertNotIn('e',value.lower())
                        self.assertNotEqual('-0',value)
                        self.assertLessEqual(len(value.partition('.')[2]),2)

    def test_gun_anchors_and_reticle_are_connected(self):
        geo=json.loads((OUTPUT/'geo_models/gun/mountaintop_geo.json').read_text())['minecraft:geometry'][0]
        bones={b['name']:b for b in geo['bones']}
        required={'camera','idle_view','iron_view','fixed','ground','thirdperson_hand','lefthand','righthand','lefthand_pos','righthand_pos'}
        self.assertTrue(required<=bones.keys())
        self.assertNotEqual(bones['idle_view']['pivot'],bones['iron_view']['pivot'])
        for side,x in [('left',-6),('right',6)]:
            self.assertEqual([x,20,0],bones[side+'hand']['pivot'])
            self.assertEqual([0,8,0],bones[side+'hand_pos']['pivot'])
            self.assertEqual([4,12,4],bones[side+'hand_pos']['cubes'][0]['size'])
        from PIL import Image
        texture=Image.open(OUTPUT/'textures/gun/uv/mountaintop.png').convert('RGBA')
        tile=np.asarray(texture.crop((3200,8,3328,136)))
        self.assertGreater(tile[:,:,3].max(),240);self.assertEqual(tile[:,:,3].min(),0)
        self.assertIn('mesh_80d085cb_15_1_illuminated',bones)
        self.assertIn('mesh_80cf79cd_0_0_illuminated',bones)
        profile=json.loads((OUTPUT/'textures/gun/uv/mountaintop.surface.json').read_text())
        self.assertEqual(['mesh_80cf79cd_0_0_illuminated'],profile['aim_only_bones'])
        # Green mask carries the central aiming marks; ignoring the TFX colour
        # write makes those marks black even though the outer circle still loads.
        plate=np.asarray(Image.open(SOURCE/'textures/80CF79CD_albedo.png').convert('RGB'))
        layout=json.loads((OUTPUT/'atlas_layout.json').read_text())['entities']['80CF79CD']
        x,y,w,h=layout;scope=np.asarray(texture.crop((x,y,x+w,y+h)))
        green=(plate[:,:,1]>80)&(plate[:,:,0]<20)
        self.assertGreater(scope[green,0].mean(),180)

    def test_java_policy_real_source(self):
        java=Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin')
        policy=REPO/'src/main/java/com/atlanticpho/destiny2mod/client/animation/statemachine/NativeWeaponActionPolicy.java'
        harness='''
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeWeaponActionPolicy;
public class PolicyTest {
 static void check(boolean value) { if (!value) throw new AssertionError(); }
 public static void main(String[] args) {
  var p=new NativeWeaponActionPolicy();
  check(p.input("draw")); check(p.finished());
  check(p.input("reload"));check(!p.input("idle"));
  check(p.action()==NativeWeaponActionPolicy.Action.RELOAD);
  check(!p.input("reload"));check(p.input("cancel_reload"));
  check(p.action()==NativeWeaponActionPolicy.Action.IDLE);
  check(p.input("inspect"));check(p.input("shoot"));check(p.input("shoot"));
  check(!p.input("run"));check(p.finished());check(p.movement().equals("run"));
  check(p.input("put_away"));check(!p.finished());check(!p.input("shoot"));
  check(p.action()==NativeWeaponActionPolicy.Action.PUT_AWAY);
  p.reset();check(p.action()==NativeWeaponActionPolicy.Action.IDLE);check(p.movement().equals("idle"));
 }
}
'''
        with tempfile.TemporaryDirectory() as temp:
            test=Path(temp)/'PolicyTest.java';test.write_text(harness)
            subprocess.run([str(java/'javac.exe'),'-d',temp,str(policy),str(test)],check=True,capture_output=True)
            subprocess.run([str(java/'java.exe'),'-cp',temp,'PolicyTest'],check=True,capture_output=True)


if __name__=='__main__':unittest.main(verbosity=2)
