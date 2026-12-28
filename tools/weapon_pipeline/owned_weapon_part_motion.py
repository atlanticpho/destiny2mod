"""Original owned part actor, composed before Guardian auxiliary IK.

Only an authored clip-event hash selected by this weapon's own selector can
activate the actor. The existing MC single-action clock supplies event time;
this module does not claim to reconstruct the full live native actor scheduler.
"""
import struct
import numpy as np
from scipy.spatial.transform import Rotation
from current_layer_composition import CurrentLayerVM
from current_pose_selection import groups,reference_mask,BASE
from current_control_codec import parse_clip
from source_owned_weapon_parts import action_events
from source_motion import skeleton_rows,sha
from complete_mountaintop_motion import control_matrices


class OwnedWeaponPartMotion:
    def __init__(self,motion,decoder,selectors,context,*,retain_root_only=False):
        self.retain_root_only=retain_root_only
        self.motion=motion;self.decoder=decoder;self.selectors=selectors;self.context=context
        self.vm=CurrentLayerVM(decoder.native);self.bones=skeleton_rows(decoder.skeleton)
        # Same current serialized-short-start contract used by BodyVM. The
        # compiler identity proves this is the distinct int32 descriptor; no
        # initialized live handle is inferred from the snapshot's zero value.
        image=decoder.native.image
        if (struct.unpack_from('<Q',image,0x2A37868)[0]!=BASE+0x3E41C10
                or any(image[0x3E41C10:0x3E41C14])
                or image[0x232B160:0x232B170].hex()!='101ce443010000009847538300000000'):
            raise ValueError('Original current int32 starts descriptor identity changed')
        self.vm.globals.extend([(BASE+0x2A37868,BASE+0x2A37870),(BASE+0x3E41C10,BASE+0x3E41C14)])
        target={int(b['hash'],16):b for b in motion.bones};model={int(b['hash'],16) for b in motion.rig['source']}
        if {int(b['hash'],16) for b in self.bones}!=model:
            raise ValueError('Owned actor skeleton is not this exact equipped weapon')
        self.mapping={b['index']:target[int(b['hash'],16)]['index'] for b in self.bones}
        roots=[b['index'] for b in self.bones if b['parent']==-1]
        if len(roots)!=1:raise ValueError('Owned part actor has no unique root')
        self.root=roots[0]
        for bone in self.bones:
            if bone['parent']>=0 and motion.bones[self.mapping[bone['index']]]['parent']!=self.mapping[bone['parent']]:
                raise ValueError('Owned part ancestry differs from equipped Guardian suffix')
        self.events={};self.samples={};self.idle_controls=None
        self.source_proof=dict(rig=decoder.provenance,skeleton_hash_mapping=self.mapping,
            policy='exact owned typed event -> owned selector -> source part rig; preserve Guardian weapon root; before native auxiliary IK',
            native_actor_receiver_scheduler_reconstructed=False)

    def selected_events(self,tag):
        if tag not in self.events:
            raw=self.motion.decoder.read_raw(tag)
            accepted,_=reference_mask(groups(raw),groups(self.motion.decoder.rig,True))
            if accepted>=self.motion.decoder.count:
                self.events[tag]=[]
            else:
                self.events[tag]=action_events(raw,self.selectors,self.context)
                for row in self.events[tag]:
                    choices=row['selection']['choices']
                    if len(choices)!=1:raise ValueError('Part action has a weighted choice requiring live selection')
                    source=self.decoder.read_raw(choices[0]['clip'])
                    count,_=reference_mask(groups(source),groups(self.decoder.rig,True))
                    # A root-only match contributes no internal transforms.
                    # The Guardian owns that root. Keep the event (including its
                    # timing) and never map the foreign suffix onto these parts.
                    if self.retain_root_only and count==1 and self.root==0:
                        row['root_only']=True
                        continue
                    if count!=self.decoder.count:raise ValueError('Part clip does not match its complete original rig')
                    if source[0x181]:raise ValueError('Part additive action needs its exact authored base selection')
                    for codec in parse_clip(source)['codecs']:
                        if codec['version']==1:
                            starts=next(r for r in codec['array_records'] if r['header_offset']==codec['payload_offset']+112)
                            if starts['element_class']!='80800006':raise ValueError('Part starts require a different native type contract')
        return self.events[tag]

    def apply(self,before,tag,frame):
        active=[r for r in self.selected_events(tag) if r['event']['frame']<=frame]
        if not active:return before,None
        event=max(active,key=lambda r:r['event']['frame']);clip=event['selection']['choices'][0]['clip']
        if event.get('root_only'):
            return before,dict(event=event,part_clip=clip,proof=self.source_proof,
                internal_parts_applied=False,reason='only root accepted, Guardian owns root')
        source=self.decoder.read_raw(clip);frames=struct.unpack_from('<H',source,0x140)[0]
        part_frame=min(float(frames-1),float(frame-event['event']['frame']))
        key=(clip,part_frame)
        if key not in self.samples:
            controls,composition=self.vm.sample(source,self.decoder.rig,part_frame)
            poses,primary=self.decoder.vm.solve(controls)
            self.samples[key]=(poses,composition,primary)
        part_pose,composition,primary=self.samples[key]
        # Only internal local transforms are copied. The source Guardian clip
        # keeps the original view, gun root, wrists and action timing. Native
        # auxiliary IK then resolves hands against these actual moving sockets.
        target_root=control_matrices(before[[self.mapping[self.root]]])[0]
        local=control_matrices(part_pose)
        world=target_root@np.linalg.inv(local[self.root])@local
        scale=np.linalg.norm(world[:,:3,:3],axis=1)
        if np.max(np.ptp(scale,axis=1))>1e-5:raise ValueError('Part mapping introduced shear')
        result=before.copy()
        for own,destination in self.mapping.items():
            if own==self.root:continue
            result[destination,:4]=Rotation.from_matrix(world[own,:3,:3]/scale[own,None,:]).as_quat()
            result[destination,4:7]=world[own,:3,3];result[destination,7]=scale[own,0]
        return result,dict(event=event,part_clip=clip,part_frame=part_frame,source_sha256=sha(source),
            composition=composition,primary=primary,proof=self.source_proof)
