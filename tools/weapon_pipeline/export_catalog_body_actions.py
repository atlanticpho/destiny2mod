"""Convert actor-owned TP actions, using the current compositor, rig and IK.

The source selector, physical sockets and MC proportion adapter remain distinct.
No FP arm clip, procedural recoil curve or authored replacement key is used.
"""
import argparse, hashlib, json, math, struct, sys, time
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from scipy.spatial.transform import Rotation
from current_pose_decoder import CurrentPoseDecoder
from current_body_motion import BodyVM
from source_sword_motion import retarget,C
from source_motion import skeleton_rows
from catalog_body_actions import EV,PACK,ASSETS,read,write,digest
from decode_action_selectors import fnv
from trace_action_graph import typed
from trace_player import resource,u32
from inspect_clips import inspect

def srt(matrix):
    m=np.asarray(matrix,float);scale=np.linalg.norm(m[:3,0])
    return np.r_[Rotation.from_matrix(m[:3,:3]/scale).as_quat(),m[:3,3],scale].astype('<f4')

def inverse(a):
    r=Rotation.from_quat(a[:4]).inv()
    return np.r_[r.as_quat(),r.apply(-a[4:7])/a[7],1/a[7]].astype('<f4')

class Exporter:
    def __init__(self,root,image,frozen_bootstrap=None,*,publish_contacts=True):
        self.root=root;self.bindings=read(root/'body_action_bindings.json')
        self.publish_contacts=publish_contacts
        self.decoder=CurrentPoseDecoder(root/'raw','80C3AC72','80C3ABDE',root/'extraction_receipt.json',image=image,frozen_bootstrap=frozen_bootstrap)
        self.vm=BodyVM(self.decoder)
        self.bones=skeleton_rows(self.decoder.skeleton)
        self.ids={b['hash']:b['index'] for b in self.bones}
        raw=(EV/'raw/80C3ACBF.bin').read_bytes();schema,origin=resource(raw,24)
        assert schema==0x8080819D
        self.body_sockets={u32(raw,o+40):(np.array(struct.unpack_from('<8f',raw,o),dtype='<f4'),u32(raw,o+36))
                           for o in typed(raw,origin+0xB8,48,0x808081A9)}
        self.locator,self.parent=self.body_sockets[int(fnv('primary_weapon'),16)]
        assert self.parent==self.ids['EF4BAB19']
        self.cache=root/'poses';self.cache.mkdir(exist_ok=True)
        self.base={};self.primary={};self.finished={}
        self.journal=root/'completed_exports.json'
        self.saved=read(self.journal) if self.journal.exists() else {}

    def base_pose(self,tag):
        if tag not in self.base:
            raw=self.decoder.read_raw(tag);assert raw[0x181]==0
            controls,_=self.vm.sample(raw,self.decoder.rig,0)
            before,_=self.decoder.vm.solve(controls)
            self.base[tag]=(controls,before)
        return self.base[tag]

    def contacts(self,weapon,base):
        if weapon.startswith('super_'):
            from native_super_hold_contacts import contacts
            original=contacts(weapon,publish=self.publish_contacts)
            if original is not None:return original
        path=PACK/'native'/(weapon+'_mounts.json')
        targets={};evidence={'policy':'source_owned_weapon_sockets'}
        if path.exists():
            mount=read(path);evidence.update(path=str(path),sha256=digest(path))
            for row in mount['source'].get('rows',[]):
                if row.get('name_hash') in ('2E085C75','92F2F49E'):
                    key=(3,int(row['name_hash'],16));value=srt(row['object_matrix'])
                    if key in targets and not np.allclose(targets[key],value):raise ValueError('Ambiguous hand socket '+weapon)
                    targets[key]=value
        # Legacy MC models and swords retain their established native hold's
        # contacts; these are host attachment inputs, never new animation keys.
        _,pose=self.base_pose(base)
        owner=self.vm.compose_target(pose[self.parent],self.locator)
        for name,hand in [('grip','b_r_hand'),('support','b_l_hand')]:
            key=(3,int(fnv(name),16))
            if key not in targets:
                targets[key]=self.vm.compose_target(inverse(owner),pose[self.ids[fnv(hand)]])
                evidence.setdefault('native_hold_contact_adapter',[]).append(name)
        return targets,evidence

    def primary_pose(self,base,tag):
        key=base+'_'+tag
        if key in self.primary:return self.primary[key]
        path=self.cache/(key+'_primary.npz')
        raw=self.decoder.read_raw(tag);header=inspect(raw,tag)
        fingerprint=hashlib.sha256(raw+self.decoder.read_raw(base)+self.decoder.rig+self.decoder.skeleton).hexdigest()
        if path.exists():
            with np.load(path) as z:
                assert str(z['fingerprint'])==fingerprint
                values=z['poses'].copy()
        else:
            values=[];controls0,_=self.base_pose(base)
            for frame in range(header['frames']):
                controls,_=self.vm.sample(raw,self.decoder.rig,float(frame),initial=controls0 if raw[0x181] else None)
                pose,_=self.decoder.vm.solve(controls);values.append(pose)
            values=np.array(values)
            np.savez_compressed(path,poses=values,fingerprint=fingerprint)
        self.primary[key]=values
        return values

    def tracks(self,poses,times,source_wrists=False):
        tracks=retarget(poses,self.bones,times)
        upper=np.array(tracks['rightArm.rotation'])[:,1:];joint=np.array(tracks['rightArm.joint_rotation'])[:,1:]
        lower=Rotation.from_euler('xyz',upper,degrees=True).as_matrix()@Rotation.from_euler('xyz',joint,degrees=True).as_matrix()
        native=Rotation.from_quat(poses[:,self.parent,:4]).as_matrix()
        socket_r=native@Rotation.from_quat(self.locator[:4]).as_matrix()
        socket_p=poses[:,self.parent,4:7]+(native@self.locator[4:7,None])[...,0]
        rotation=lower.transpose(0,2,1)@C@socket_r@C.T
        offset=(lower.transpose(0,2,1)@((socket_p-poses[:,self.ids[fnv('b_r_hand')],4:7])@C.T*16)[...,None])[...,0]
        tracks['weapon.rotation']=np.column_stack((times,np.rad2deg(np.unwrap(Rotation.from_matrix(rotation).as_euler('xyz'),axis=0)))).tolist()
        tracks['weapon.position']=np.column_stack((times,offset)).tolist()
        if source_wrists:
            # Both positions are from the same completed original auxiliary/IK
            # pose, never the primary cache or a static prop support locator.
            # Store source lengths*16; the Solar MC consumer converts once.
            wrist_delta=poses[:,self.ids[fnv('b_l_hand')],4:7]-poses[:,self.ids[fnv('b_r_hand')],4:7]
            relative=(lower.transpose(0,2,1)@(wrist_delta@C.T*16)[...,None])[...,0]
            tracks['weapon.left_wrist_position']=np.column_stack((times,relative)).tolist()
            # Consumer-admitted contract: version1, source pixels16/unit,
            # MC wrist8px (proximal end of the actual skin hand block8..10).
            tracks['weapon.wrist_source_contract']=np.column_stack((times,np.tile([1,16,8],(len(times),1)))).tolist()
        assert all(np.isfinite(v).all() for v in tracks.values())
        return tracks

    def completed_pose(self,raw,frame,primary,contacts):
        """Same original per-frame auxiliary/IK path used by body conversion."""
        owner=self.vm.compose_target(primary[self.parent],self.locator);targets={}
        for row in self.vm.build(raw,float(frame)):
            parent,space,flags,key=struct.unpack_from('<hBBI',row,16)
            if space==3:
                if (space,key) not in contacts:raise ValueError(f'Unbound weapon target {key:08X}')
                targets[(space,key)]=(self.vm.compose_target(owner,contacts[(space,key)]),-1)
            elif space==0 and key in self.body_sockets:
                local,bone=self.body_sockets[key]
                targets[(space,key)]=(self.vm.compose_target(primary[bone],local),bone)
            else:raise ValueError(f'Unbound TP target {space}:{key:08X}')
        return self.vm.solve(raw,float(frame),primary,targets,preserve_bone=self.parent,first_person=False)

    def convert(self,weapon,base,tag):
        raw=self.decoder.read_raw(tag);contacts,evidence=self.contacts(weapon,base)
        source_wrists=weapon in ('super_2747500760','super_2747500761')
        # Sharing is legal only for byte-identical source/base/contact inputs.
        fingerprint=hashlib.sha256(base.encode()+raw+b''.join(v.tobytes() for k,v in sorted(contacts.items()))).hexdigest()
        if source_wrists:fingerprint=hashlib.sha256((fingerprint+':completed-source-wrists-v2-two-part-channels').encode()).hexdigest()
        clip='weapons/body_'+fingerprint[:24]
        if fingerprint in self.finished:return self.finished[fingerprint]
        output=ASSETS/'guardian_animations'/(clip+'.json')
        if fingerprint in self.saved and output.exists() and digest(output)==self.saved[fingerprint]['sha256']:
            result=self.saved[fingerprint]
            reference=ASSETS/'guardian_animations'/(result['reference']+'.json')
            if reference.exists() and digest(reference)==result['reference_sha256']:
                self.finished[fingerprint]=result;return result
        before=self.primary_pose(base,tag);poses=[];start=time.monotonic()
        for frame,primary in enumerate(before):
            pose,proof=self.completed_pose(raw,frame,primary,contacts)
            poses.append(pose)
        times=np.arange(len(poses))*20/30
        result=dict(schema=1,length_ticks=max(1,math.ceil(times[-1])),rig='blockbench_local_v2',interpolation='linear',
                    blend_in_ticks=0,blend_out_ticks=0,tracks=self.tracks(np.array(poses),times,source_wrists),
                    source_clip=tag,source_sha256=hashlib.sha256(raw).hexdigest(),source_base=base,
                    source_actor='80C304B0',source_version=self.bindings['source_version'],
                    source_socket=evidence,source_image_sha256=self.decoder.native.sha256,
                    source_composition=True,native_auxiliary_math=True,
                    mc_adapter=('completed original wrist pair; MC Solar4+4 wrist proportions and accepted clocks' if source_wrists
                        else 'accepted action clock; MC connected 4+8 limbs and wrist locator; explicit held-weapon targets'),client_tested=False)
        write(output,result)
        # Reference is the matching original holding pose, so actions can be
        # applied additively to native locomotion without resetting either hand.
        reference=clip+'_reference';_,basepose=self.base_pose(base)
        if source_wrists:basepose,_=self.completed_pose(self.decoder.read_raw(base),0,basepose,contacts)
        write(ASSETS/'guardian_animations'/(reference+'.json'),dict(length_ticks=1,rig='blockbench_local_v2',interpolation='linear',
              blend_in_ticks=0,blend_out_ticks=0,tracks=self.tracks(basepose[None,...],np.array([0.]),source_wrists),source_clip=base))
        result=dict(clip=clip,reference=reference,end=float(times[-1]),source_clip=tag,sha256=digest(output),
                    reference_sha256=digest(ASSETS/'guardian_animations'/(reference+'.json')))
        self.finished[fingerprint]=result
        self.saved[fingerprint]=result;write(self.journal,self.saved)
        print('CONVERTED',weapon,base,tag,len(poses),round(time.monotonic()-start,2),flush=True)
        return result

    def run(self):
        profiles={}
        for p in self.bindings['profiles']:
            index=read(PACK/'index/guns'/(p['weapon']+'.json'))
            data=read(PACK/'data/guns'/(index['data'].split(':')[1]+'.json'))
            required={'ready'}
            if p['type']!='sword':
                required.add('fire_1')
                if data.get('heat_weapon'):required.update(('reload_enter','reload_continue_empty','reload_exit'))
                elif data.get('segmented_reload'):required.update(('reload_enter','reload_continue','reload_continue_empty','reload_exit'))
                else:required.update(('reload_1','reload_empty'))
                if data.get('bolt')=='manual_action':required.add('chamber_1')
            stances={}
            for stance,s in p['stances'].items():
                actions={}
                for action,selection in s['actions'].items():
                    if action not in required:continue
                    actions[action]=[dict(**self.convert(p['weapon'],s['base_clip'],c['clip']),weight=c['weight']) for c in selection['choices']]
                stances[stance]=actions
            profiles['destiny2_gunpack:'+p['weapon']]=dict(stances=stances,type=p['type'],body_family=p['body_family'])
            write(self.root/'export_progress.json',dict(completed=list(profiles),clips=len(self.finished)))
        manifest=dict(schema=1,actor='80C304B0',view='tp',source_version=self.bindings['source_version'],profiles=profiles,
                      scheduler='Minecraft accepted shot/reload/draw; original body tracks',client_tested=False)
        write(ASSETS/'guardian_weapon_actions.json',manifest)
        write(self.root/'runtime_export.json',dict(profiles=len(profiles),clips=len(self.finished),manifest_sha256=digest(ASSETS/'guardian_weapon_actions.json')))

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--root',type=Path,required=True);p.add_argument('--image',type=Path,required=True)
    p.add_argument('--frozen-bootstrap',type=Path)
    a=p.parse_args();Exporter(a.root,a.image,a.frozen_bootstrap).run()
