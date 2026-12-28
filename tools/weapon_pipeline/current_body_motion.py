"""Current Guardian body composition for explicit MC actor input policy."""
import argparse,struct,time
from pathlib import Path
from current_pose_decoder import CurrentPoseDecoder,np,dependencies
from current_auxiliary_job import CurrentAuxiliaryJobVM
from current_pose_selection import BASE
from source_motion import read,write,sha,skeleton_rows
from source_sword_motion import retarget,raw_events
from inspect_clips import inspect
from current_control_codec import parse_codec

class BodyVM(CurrentAuxiliaryJobVM):
    def __init__(self,decoder):
        super().__init__(decoder.native,decoder.rig,decoder.skeleton)
        # Read-only descriptor from the locked current partial image. Admission
        # below requires serialized short starts (80800006); the compared
        # descriptor's immutable identity row is the distinct int32 source type.
        if struct.unpack_from('<Q',self.n.image,0x2A37868)[0]!=BASE+0x3E41C10 or any(self.n.image[0x3E41C10:0x3E41C14]):
            raise ValueError('Current starts descriptor snapshot differs')
        if self.n.image[0x232B160:0x232B170].hex()!='101ce443010000009847538300000000':
            raise ValueError('Current int32 descriptor identity row differs')
        self.globals.extend([(BASE+0x2A37868,BASE+0x2A37870),(BASE+0x3E41C10,BASE+0x3E41C14),
                             (BASE+0x2882374,BASE+0x2882378)])
    def call(self,entry,regs,stack_args=b''):
        if entry==0x16E22C0:
            self.u.mem_write(self.JOB+0x64,b'\x00')
            # 17CAC0 returns control-owner+30. 16E27AE/16E2806 read its
            # 48-byte external target rows, with weight at +20. MC supplies no
            # terrain/aim correction; default source chains and authored rows
            # are still collected and evaluated by original 16E22C0/16E0850.
            at=self.CONTROL_OWNER+0x30;dest=self.ARENA+0xB000
            self.u.mem_write(at,struct.pack('<Qq',64,dest-at-24))
            self.u.mem_write(dest,b''.join(struct.pack('<12f',0,0,0,1,0,0,0,1,0,0,0,0) for _ in range(64)))
        return super().call(entry,regs,stack_args)

def convert(root,holding=False,*,decoder=None):
    root=Path(root);discovery=read(root/'converted/body_motion_discovery.json')
    if decoder is None:
        decoder=CurrentPoseDecoder(root/'source/body_motion/raw','80C3AC72','80C3ABDE',root/'current_body_motion_audit'/('holding_extraction_receipt.json' if holding else 'current_extraction_receipt.json'))
    vm=BodyVM(decoder);bones=skeleton_rows(decoder.skeleton)
    tags=sorted({c['clip'] for a in discovery['actions'] for v in a['variants'] for c in v.get('choices') or []})
    base=None
    if holding:
        holding_data=read(root/'converted/current_body_holding.json');tags=holding_data['tags']
        base=decoder.read_raw(holding_data['holding']['standing']['clip'])
        if base[0x181]:raise ValueError('Owned standing base must be absolute')
    out=root/'current_complete_body'/('holding_v3' if holding else 'runtime_v3')
    if out.exists():raise ValueError('Preserve previous body conversion; use a new version')
    out.mkdir(parents=True);reports=[]
    report=dict(schema=1,inventory_hash=int(root.name),backend='current_native_MC_body_actor_v1',
        provenance=decoder.provenance,tool_sha256=sha(Path(__file__).read_bytes()),
        actor_policy='source body clips; original compositor, primary rig and auxiliary/IK; MC external terrain/aim target weights zero',
        type_contract='verified serialized short starts; current read-only int32 descriptor comparison follows inequality branch; live type registration not executed',
        clips=reports,failures=[],client_verified=False)
    try:
        for tag in tags:
            raw=decoder.read_raw(tag);header=inspect(raw,tag)
            # The complete compositor, unlike the primary-only admission
            # helper, resolves the rig's compatible prefix and default tail.
            # sample() checks the ordered groups through original native code.
            if raw[0x181] and base is None:raise ValueError('Body additive action requires an owned holding base')
            # decoder.inspect already validates both constant (one-frame) and
            # animated streams through parse_clip, including short starts.
            poses=[];checks=[];begin=time.monotonic()
            for frame in range(header['frames']):
                results=[]
                for poison in ([0xA5,0x5A] if frame in {0,header['frames']//2,header['frames']-1} else [0xA5]):
                    initial=vm.sample(base,decoder.rig,0.,poison=poison)[0] if raw[0x181] else None
                    controls,composition=vm.sample(raw,decoder.rig,float(frame),initial=initial,poison=poison)
                    if raw[0x181]:composition['mc_additive_base']=dict(clip=holding_data['holding']['standing']['clip'],frame=0)
                    primary,proof=decoder.vm.solve(controls,poison=poison)
                    pose,aux=vm.solve(raw,float(frame),primary,{},poison=poison)
                    results.append(pose)
                if len(results)>1:
                    if results[0].tobytes()!=results[1].tobytes():raise ValueError('Body pose depends on stack poison')
                    checks.append(dict(frame=frame,composition=composition,primary=proof,auxiliary=aux))
                poses.append(results[0])
            poses=np.stack(poses);times=np.arange(len(poses))/30
            path=out/(tag+'.npz');np.savez_compressed(path,object_poses=poses,source_frame_times=times*30)
            target=out/'guardian_animations/swords'/(tag.lower()+'.json')
            write(target,dict(length_ticks=max(1,int(np.ceil(times[-1]*20))),rig='blockbench_local_v2',
                blend_in_ticks=0,blend_out_ticks=0,source_clip=tag,source_sha256=sha(raw),source_strategy='DESTINY2_LATEST',
                tracks=retarget(poses,bones,times*20)))
            reports.append(dict(tag=tag,frames=len(poses),source_sha256=sha(raw),output_sha256=sha(path.read_bytes()),
                runtime_sha256=sha(target.read_bytes()),checks=checks,events=raw_events(raw),whole_clip_decoded=True))
            write(out/'decode_report.json',report);print('CURRENT_BODY',tag,len(poses),round(time.monotonic()-begin,2),flush=True)
    except Exception as e:report['failures'].append(dict(error=str(e)));raise
    finally:write(out/'decode_report.json',report)
    if dependencies()!=decoder.provenance['tool_sha256']:raise ValueError('Body decoder dependency changed during conversion')
    return report

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('--holding',action='store_true');a=p.parse_args();convert(a.root,a.holding)
