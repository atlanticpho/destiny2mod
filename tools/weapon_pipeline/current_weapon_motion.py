"""Current native complete pose evaluation for an explicit MC single-action actor.

51AD70 -> DC9D80 -> 519D60 -> 16E22C0/1751000 -> 16E0850.
Source defaults fill incompatible suffix groups exactly as the current native
compositor specifies. Additive actions receive this weapon's owned idle base.
Socket conditions and world/controller inputs are the declared MC adapter;
this is not a reconstruction of Destiny's live actor or gameplay scheduler.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys,time
from pathlib import Path
from current_pose_decoder import CurrentPoseDecoder,dependencies,np
from current_auxiliary_job import CurrentAuxiliaryJobVM
from current_pose_selection import resource,groups,reference_mask
from current_auxiliary_pose import parse_source_rows
from source_motion import read,write,sha,skeleton_rows
from inspect_clips import inspect
from source_mounts import discover
from assemble_source_player import resolve_roles
from decode_action_selectors import fnv

class CurrentWeaponMotion:
    def __init__(self,root,*,decoder=None):
        self.root=_project_path(Path(root));r=self.root
        discovery=read(r/'converted/player_motion_discovery.json');resources=discovery['resources']
        admission_path=r/'current_motion_audit/backend_admission.json'
        admission=read(admission_path) if admission_path.exists() else {}
        if set(admission)-{'image','frozen_bootstrap','source_equivalence'}:
            raise ValueError('Unknown offline backend admission field')
        self.decoder=decoder or CurrentPoseDecoder(r/'source/player_motion/raw',resources['control']['tag'],
            resources['skeleton']['tag'],r/'current_motion_audit/current_extraction_receipt.json',**admission)
        if (self.decoder.rig_tag!=resources['control']['tag']
                or self.decoder.skeleton_tag!=resources['skeleton']['tag']):
            raise ValueError('Explicit decoder is not the source-owned Guardian rig')
        self.owned_parts=None
        self.uncomposed_part_events={}
        self.vm=CurrentAuxiliaryJobVM(self.decoder.native,self.decoder.rig,self.decoder.skeleton)
        # Use the same serialized-short-start descriptor contract as BodyVM
        # and OwnedWeaponPartMotion. This is an identity comparison, not an
        # assumed initialized live type handle. parse_clip validates the starts.
        from current_pose_selection import BASE
        image=self.decoder.native.image
        if (struct.unpack_from('<Q',image,0x2A37868)[0]!=BASE+0x3E41C10
                or any(image[0x3E41C10:0x3E41C14])
                or image[0x232B160:0x232B170].hex()!='101ce443010000009847538300000000'):
            raise ValueError('Original int32 starts descriptor identity changed')
        self.vm.globals.extend([(BASE+0x2A37868,BASE+0x2A37870),(BASE+0x3E41C10,BASE+0x3E41C14)])
        self.rig=read(r/'converted/rig.json')
        self.bones=skeleton_rows(self.decoder.skeleton)
        self.roles=resolve_roles(self.bones,self.rig['source'])
        self.sockets=discover(r,self.rig,multi_roles=('primary_trigger',));self.targets={};self.target_sources=[];self.ambiguous_targets=set()
        # Charm strings may omit a leading zero; bone identity is uint32.
        by_hash={int(b['hash'],16):b['index'] for b in self.bones}
        for row in self.sockets['rows']:
            tag=row.get('owner_component') or self.sockets['component']
            p=r/'source/raw'/(tag+'.bin');data=p.read_bytes();meta=read(p.with_suffix('.json'))
            if meta['sha256'].lower()!=sha(data):raise ValueError('Socket source hash changed')
            key=(3,int(row['name_hash'],16));local=np.array(struct.unpack_from('<8f',data,row['offset']),dtype='<f4')
            # Emitters may intentionally share a socket name. Preserve that
            # multiplicity and reject only if a pose request actually uses it.
            if key in self.targets:self.ambiguous_targets.add(key)
            self.targets[key]=(local,by_hash[int(row['parent_hash'],16)])
            self.target_sources.append(dict(key=f'{key[1]:08X}',space=3,component=tag,sha256=sha(data),
                offset=row['offset'],parent_hash=row['parent_hash'],entity=row.get('owner_entity')))
        rootbone=next(b for b in self.rig['source'] if b['parent']==-1)
        self.weapon_root=by_hash[int(rootbone['hash'],16)]
        inventory=read(r/'converted/player_motion_discovery.json')['inventory_hash']
        owned_selectors=r/'converted/native'/f'weapon_{inventory}_owned_selectors.json'
        self.owned_action_hashes=({a['action_hash'] for a in read(owned_selectors)['actions']}
                                  if owned_selectors.is_file() else set())
        self.selectors=read(r/'converted/native'/f'weapon_{inventory}_player_selectors.json')
        idle=next(a for a in self.selectors['evaluations'] if a['action_hash']==fnv('idle'))
        choices=[c for v in idle['variants'] for c in v.get('choices') or []]
        # Coordinate/additive base only; runtime action branch selection remains
        # separately compiled and retains authored weighted alternatives.
        self.base_tag=max(choices,key=lambda c:c['weight'])['clip']
        base=self.decoder.read_raw(self.base_tag)
        if base[0x181]!=0:raise ValueError('Owned idle base is additive')
        self.base_controls,_=self.vm.sample(base,self.decoder.rig,0)
        # The native group-prefix compositor accepts shared Guardian controls,
        # but does not retarget their different authored grip onto this weapon.
        # Preserve the established shared_player_motion contract before FK/IK.
        # A foreign idle is not an owned target hold (notably bows/sidearms);
        # those require their separate holding-reference contract.
        self.shared_holds={}
        own_groups=groups(self.decoder.rig,True)
        if groups(base)==own_groups:
            for choice in choices:
                tag=choice['clip'];raw=self.decoder.read_raw(tag);key=tuple(groups(raw))
                count,_=reference_mask(list(key),own_groups)
                if key!=tuple(own_groups) and count==self.weapon_root and raw[0x181]==0:
                    # Keep source selector order: the first matching idle is
                    # continuous hold; weights here are cumulative thresholds.
                    if key not in self.shared_holds:
                        controls,_=self.vm.sample(raw,self.decoder.rig,0)
                        self.shared_holds[key]=(tag,count,controls)

    def require_owned_parts(self,tag,raw):
        # A shared Guardian prefix says nothing about this weapon's internal
        # suffix. Do not silently export rest bones over a known owned marker.
        # The caller must supply the exact compatible part actor; unsupported
        # actors stay explicit failures rather than being retargeted by index.
        if self.owned_parts is None and self.owned_action_hashes:
            if tag not in self.uncomposed_part_events:
                from bind_mountaintop_audio import clip_events
                accepted,_=reference_mask(groups(raw),groups(self.decoder.rig,True))
                self.uncomposed_part_events[tag]=([
                    event for event in clip_events(raw)
                    if event['type']=='80808C11' and event['event_hash'] in self.owned_action_hashes
                ] if accepted<self.decoder.count else [])
            if self.uncomposed_part_events[tag]:
                raise ValueError('Guardian suffix rejects source-owned part action; configure exact owned actor before export: '+tag)

    def sample(self,tag,frame,poison=0xA5):
        raw=self.decoder.read_raw(tag)
        self.require_owned_parts(tag,raw)
        controls,composition=self.vm.sample(raw,self.decoder.rig,frame,
            initial=self.base_controls if raw[0x181] else None,poison=poison)
        return self.finish_controls(tag,frame,controls,composition,poison)

    def stack_weapon_suffix(self,source_layers):
        """Find an actual complete owned control layer in a native FP stack.

        The part-actor adapter exists to supply an absent weapon suffix to an
        isolated Guardian clip. It must not replace a suffix already authored
        by this FP bank's complete layer route. Group compatibility alone is
        insufficient: a Guardian-only additive layer can declare the same rig
        while supplying no weapon channels at all.
        """
        if source_layers is None:return None
        required=set(range(self.weapon_root,self.decoder.count))
        rig_groups=groups(self.decoder.rig,True)
        for layer in source_layers:
            if layer['weight']!=1. or len(layer['sources'])!=1:continue
            source=layer['sources'][0]
            if source['weight']!=1.:continue
            raw=source['clip']
            accepted,_=reference_mask(groups(raw),rig_groups)
            if accepted!=self.decoder.count:continue
            header=inspect(raw,'complete_original_FP_layer')
            authored={index for block in header['blocks']
                      for mask in block['channel_masks'] for index in mask}
            if not required.issubset(authored):continue
            return dict(layer_id=layer['layer_id'],source_sha256=sha(raw),
                source_frame=source['frame'],accepted_controls=accepted,
                authored_weapon_controls=sorted(required),
                policy='retain original complete FP compositor output; do not apply the MC isolated-Guardian part-suffix adapter afterwards')
        return None

    def finish_controls(self,tag,frame,controls,composition,poison=0xA5,*,source_layers=None,
                        shared_hold_retarget=True):
        """Finish already composed source controls through the existing FK/IK.

        Bank-row layer exporters enter here after the original compositor.
        A supplied source_layers stack is consumed by the original auxiliary
        collector as well. It must be the same stack that composed controls.
        Complete source bank-row exporters explicitly keep the original source
        control space; the old single-clip MC hold correction is not a native
        layer and must not silently run over their authored grip/action stack.
        """
        raw=self.decoder.read_raw(tag)
        suffix=self.stack_weapon_suffix(source_layers)
        if suffix is None:self.require_owned_parts(tag,raw)
        else:composition['native_weapon_suffix']=suffix
        if not shared_hold_retarget and source_layers is None:
            raise ValueError('Original control space requires the complete source stack')
        hold=self.shared_holds.get(tuple(groups(raw))) if shared_hold_retarget else None
        if not shared_hold_retarget:
            composition['shared_hold_retarget']=dict(applied=False,
                policy='complete original bank-row layers enter native FK/IK in source control space; no additional MC single-clip hold transform')
        if hold is not None:
            from complete_mountaintop_motion import rebase_controls
            tag0,count,source_base=hold
            controls[:count]=rebase_controls(controls[:count],source_base[:count],self.base_controls[:count])
            composition['mc_shared_hold_retarget']=dict(source_hold=tag0,target_hold=self.base_tag,
                common_controls=count,policy='target hold * inverse(source hold) * current controls, before native FK and auxiliary IK')
        before,primary=self.decoder.vm.solve(controls)
        part_proof=None
        if self.owned_parts is not None and suffix is None:
            before,part_proof=self.owned_parts.apply(before,tag,frame)
        targets={};preserve=-1
        rows=self.vm.build(raw,frame) if source_layers is None else self.vm.build_stack(source_layers)
        for row in rows:
            parent,space,flags,key=struct.unpack_from('<hBBI',row,16)
            if (space,key) in self.ambiguous_targets:
                raise ValueError(f'Ambiguous requested physical-owner socket {tag} space={space} key={key:08X}')
            if (space,key) not in self.targets:
                raise ValueError(f'Unbound source target {tag} space={space} key={key:08X}')
            local,bone=self.targets[(space,key)]
            targets[(space,key)]=(self.vm.compose_target(before[bone],local),-1)
            endpoint=struct.unpack_from('<h',row,2)[0];ancestor=bone
            while ancestor>=0 and ancestor!=endpoint:ancestor=self.bones[ancestor]['parent']
            if ancestor==endpoint:
                if preserve not in (-1,bone):raise ValueError('Conflicting physical owner pose roots')
                preserve=bone
        if source_layers is None:
            pose,aux=self.vm.solve(raw,frame,before,targets,poison=poison,preserve_bone=preserve)
        else:
            pose,aux=self.vm.solve_stack(source_layers,before,targets,poison=poison,preserve_bone=preserve)
        return pose,dict(composition=composition,primary=primary,auxiliary=aux,
            preserve_bone=preserve,owned_weapon_parts=part_proof)

    def convert(self,tags,output):
        output=_project_path(Path(output));output.mkdir(parents=True,exist_ok=True)
        report=dict(schema=1,backend='current_native_MC_action_actor_v1',provenance=self.decoder.provenance,
            actor_policy='single action; original prefix/default and auxiliary/IK math; no optional procedural cache',
            additive_base=dict(clip=self.base_tag,frame=0,policy='explicit MC owned idle base'),
            socket_sources=self.target_sources,clips=[],failures=[],runtime_installed=False,client_verified=False)
        tools=[_project_path(Path(__file__)),_project_path(Path(sys.modules['current_auxiliary_job'].__file__)),_project_path(Path(sys.modules['current_layer_composition'].__file__))]
        report['tool_sha256']={str(p):sha(p.read_bytes()) for p in tools}
        try:
            for tag in sorted(set(tags)):
                raw=self.decoder.read_raw(tag);header=inspect(raw,tag);frames=header['frames'];start=time.monotonic()
                values=[];checks=[]
                for frame in range(frames):
                    pose,proof=self.sample(tag,float(frame));values.append(pose)
                    if frame in {0,frames//2,frames-1}:
                        other,_=self.sample(tag,float(frame),0x5A)
                        if pose.tobytes()!=other.tobytes():raise ValueError('Complete pose depends on stack poison')
                        checks.append(dict(frame=frame,proof=proof))
                dest=output/(tag+'.npz')
                with dest.open('wb') as stream:np.savez_compressed(stream,object_poses=np.stack(values),source_frame_times=np.arange(frames))
                report['clips'].append(dict(**header,output_sha256=sha(dest.read_bytes()),whole_clip_decoded=True,
                    native_ik_applied=True,checks=checks,elapsed_seconds=round(time.monotonic()-start,2)))
                write(output/'decode_report.json',report)
                print('CURRENT_COMPLETE',self.root.name,tag,frames,round(time.monotonic()-start,2),flush=True)
        except Exception as error:
            report['failures'].append(dict(type=type(error).__name__,error=str(error)));raise
        finally:write(output/'decode_report.json',report)
        if any(sha(p.read_bytes())!=report['tool_sha256'][str(p)] for p in tools):raise ValueError('Motion tools changed during conversion')
        return report

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('--clips',nargs='+',required=True);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();CurrentWeaponMotion(a.root).convert(a.clips,a.output)
