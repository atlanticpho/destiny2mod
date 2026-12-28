"""Execute the current original actor codec, independently of bone pose export."""
import struct
from current_layer_composition import CurrentLayerVM,np
from source_motion import sha
from inspect_clips import inspect

class CurrentActorTrajectory:
    def __init__(self): self.vm=CurrentLayerVM()
    def decode(self,raw,sample_rate=30):
        relative=struct.unpack_from('<q',raw,0x60)[0]
        if not relative:return None
        offset=0x60+relative;version,ns,nr,nt=struct.unpack_from('<4H',raw,offset)
        if (ns,nr,nt)!=(0,1,1) or version not in (1,2,3):raise ValueError('Unsupported current actor stream')
        frames=struct.unpack_from('<H',raw,0x140)[0];duration=(frames-1)/30
        vm=self.vm;context=vm.ARENA+0x7000;ranges=context+0x100;indices=context+0x200
        vm.u.mem_write(vm.SOURCE,raw);vm.u.mem_write(indices,struct.pack('<H',0))
        vm.u.mem_write(ranges,b''.join(struct.pack('<iiQQ',0,n-1,0,indices) for n in (ns,nr,nt)))
        poses=[]
        for t in np.linspace(0,1,round(duration*sample_rate)+1):
            # 51A560 receives source FRAME time, as do the body compositor and
            # auxiliary consumers. A normalized 0..1 value sampled only the
            # first frame interval, shrinking each cycle by frames-1.
            frame=float(t)*(frames-1)
            vm.call(0x51A560,dict(RCX=context,R8=frames,XMM1=int.from_bytes(struct.pack('<4f',frame,0,0,0),'little')))
            vm.u.mem_write(vm.OUTPUT,struct.pack('<8f',0,0,0,1,0,0,0,1))
            vm.call({1:0x60E250,2:0x60EFE0,3:0x2115690}[version],dict(RCX=vm.SOURCE+offset,RDX=context,R8=ranges,R9=vm.OUTPUT))
            poses.append(struct.unpack('<8f',vm.u.mem_read(vm.OUTPUT,32)))
        poses=np.asarray(poses)
        if not np.isfinite(poses).all():raise ValueError('Nonfinite current actor stream')
        delta=poses[-1,4:7]-poses[0,4:7];distance=float(np.linalg.norm(delta[:2]))
        return dict(source_sha256=sha(raw),current_image_sha256=vm.n.sha256,stream_offset=offset,codec=version,
            source_frames=frames,sample_rate=sample_rate,duration_seconds=duration,samples=poses.tolist(),
            displacement_metres=delta.tolist(),cycle_distance_metres=distance,speed_metres_per_second=distance/duration,
            direction=(delta[:2]/distance).tolist() if distance>1e-6 else None,
            maximum_rotation_vector=float(np.max(np.linalg.norm(poses[:,:3],axis=1))))
    def action(self,raw):
        proof=self.decode(raw)
        if proof is None:return None,None
        if raw[0x181] or raw[0x180] or proof['maximum_rotation_vector']>1e-5:
            # The host consumes translation only. Keep the entire source proof
            # rather than silently discarding source rotation.
            return None,dict(proof,adapter_status='rotating/additive/loop actor not installed')
        dense=self.decode(raw,120);poses=np.asarray(proof['samples']);actual=np.asarray(dense['samples'])
        expected=np.stack([np.interp(np.arange(len(actual))/4,np.arange(len(poses)),poses[:,axis]) for axis in range(4,7)],axis=1)
        error=float(np.max(np.abs(expected-actual[:,4:7])))
        if error>2e-6:return None,dict(proof,adapter_status='nonlinear original interpolation not installed',linear_error=error)
        rows=[[round(i/30,10),*[float(v) for v in row[4:7]-poses[0,4:7]]] for i,row in enumerate(poses)]
        return dict(policy='source_actor_collision_v1',source_sha256=sha(raw),pointer_offset='0x60',
            stream_offset=proof['stream_offset'],codec=proof['codec'],source_frames=len(poses),sample_rate=30,samples=rows),dict(proof,linear_error=error)
    def locomotion(self,raw_root,holding):
        sets=[];proof=[]
        for source in holding['motion_sets']:
            samples=[];direction=None
            for row in source['samples']:
                raw=(raw_root/(row['clip']+'.bin')).read_bytes();header=inspect(raw,row['clip']);p=self.decode(raw)
                if header['composition_mode_raw'] or header['loop_raw']!=1 or p is None or p['direction'] is None or p['maximum_rotation_vector']>1e-4 or abs(p['displacement_metres'][2])>1e-4:
                    raise ValueError('Not an absolute straight horizontal locomotion cycle')
                if direction is not None and np.linalg.norm(np.asarray(direction)-p['direction'])>1e-4:raise ValueError('Conflicting source directions')
                direction=p['direction'];samples.append(dict(clip='native.'+row['clip'].lower(),source_sha256=sha(raw),
                    duration_seconds=p['duration_seconds'],speed_metres_per_second=p['speed_metres_per_second'],cycle_distance_metres=p['cycle_distance_metres']))
                proof.append(dict(clip=row['clip'],trajectory=p))
            sets.append(dict(source_offset=source['offset'],source_direction=direction,samples=sorted(samples,key=lambda r:r['speed_metres_per_second'])))
        return dict(policy='source_trajectory_mc_velocity_v1',guard_upper_body_policy='source_chest_relative_mc_v1',transition_seconds=.1,minimum_speed=.03,motion_sets=sets),proof
