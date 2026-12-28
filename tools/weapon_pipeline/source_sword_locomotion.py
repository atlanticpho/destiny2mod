"""Latest sword bank locomotion, with native-decoded root trajectory evidence.

No direction names are guessed from hashes or bank order. MC local forward and
left correspond to source +X and +Y. Host speed/direction interpolation and a
two-tick changeover are explicit MC scheduling adaptations, not native graph
recovery. Cumulative root translation is measured, never applied to the actor.
"""
import argparse
import shutil
import struct
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from source_motion import read, write, sha
from inspect_clips import inspect
from source_sword_holding import resolve, raw_path


def trajectory(runtime, raw, header, sample_rate=30):
    relative=struct.unpack_from('<q',raw,0x60)[0]
    if not relative: raise ValueError('Clip has no original cumulative actor trajectory')
    offset=0x60+relative
    codec,ns,nr,nt=struct.unpack_from('<4H',raw,offset)
    if codec not in runtime.CODECS or (ns,nr,nt)!=(0,1,1):
        raise ValueError('Unsupported original trajectory stream')
    runtime.oracle._load_source(raw)
    samples=[]
    duration=(header['frames']-1)/30
    for time in np.linspace(0,1,round(duration*sample_rate)+1):
        context=runtime.oracle.time_context(header['frames'],float(time))
        runtime.u.mem_write(runtime.oracle.CONTEXT,struct.pack('<fiiI8f',context['frame_time'],
            context['first'],context['second'],0,*([context['next_weight']]*4),*([context['first_weight']]*4)))
        for kind,count in enumerate((ns,nr,nt)):
            ptr=runtime.IDS+kind*0x1000
            runtime.u.mem_write(ptr,struct.pack('<H',0))
            runtime.u.mem_write(runtime.RANGES+kind*24,struct.pack('<iiQQ',0,count-1,count,ptr))
        runtime.u.mem_write(runtime.CHANNELS,struct.pack('<8f',0,0,0,1,0,0,0,1))
        runtime.oracle._call(runtime.CODECS[codec],runtime.oracle.SOURCE+offset,
                            runtime.oracle.CONTEXT,runtime.RANGES,runtime.CHANNELS)
        samples.append(struct.unpack('<8f',runtime.u.mem_read(runtime.CHANNELS,32)))
    samples=np.asarray(samples)
    if not np.isfinite(samples).all(): raise ValueError('Nonfinite original root trajectory')
    delta=samples[-1,4:7]-samples[0,4:7]
    distance=float(np.linalg.norm(delta[:2]))
    yaw=Rotation.from_quat(samples[:,:4]).as_euler('xyz')[:,2]
    return dict(pointer_offset='0x60',stream_offset=offset,codec=codec,
        duration_seconds=duration,sample_rate=sample_rate,source_frames=header['frames'],displacement_metres=delta.tolist(),cycle_distance_metres=distance,
        speed_metres_per_second=distance/duration,
        direction=(delta[:2]/distance).tolist() if distance>1e-6 else None,
        maximum_root_yaw_radians=float(np.max(np.abs(yaw))),
        samples=np.round(samples,9).tolist())


def compile(player, holding, oracle):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from decode_latest import LatestRuntime
    player=Path(player)
    runtime=LatestRuntime(player,'80C3AC72','80C3ABDE',Path(oracle))
    sets=[];proof=[]
    for source_set in holding['motion_sets']:
        candidates=[];direction=None
        for row in source_set['samples']:
            raw=raw_path(player,row['clip']).read_bytes();header=inspect(raw,row['clip'])
            if header['composition_mode_raw']!=0 or header['loop_raw']!=1:
                raise ValueError('Locomotion is not an original absolute cycle')
            path=trajectory(runtime,raw,header)
            if path['direction'] is None or path['maximum_root_yaw_radians']>1e-4 or abs(path['displacement_metres'][2])>1e-4:
                raise ValueError('Locomotion requires a straight, horizontal source trajectory')
            if direction is not None and np.linalg.norm(np.array(direction)-path['direction'])>1e-4:
                raise ValueError('One source motion set contains conflicting root directions')
            direction=path['direction']
            candidates.append(dict(clip='native.'+row['clip'].lower(),source_sha256=row['sha256'],
                duration_seconds=path['duration_seconds'],speed_metres_per_second=path['speed_metres_per_second'],
                cycle_distance_metres=path['cycle_distance_metres']))
            proof.append(dict(**row,trajectory=path))
        candidates.sort(key=lambda r:r['speed_metres_per_second'])
        if not candidates: raise ValueError('Empty source motion set')
        sets.append(dict(source_offset=source_set['offset'],source_direction=direction,samples=candidates))
    if len(sets)<2: raise ValueError('Insufficient original directional motion sets')
    contract=dict(policy='source_trajectory_mc_velocity_v1',guard_upper_body_policy='source_chest_relative_mc_v1',
        transition_seconds=.1,minimum_speed=.03,motion_sets=sets)
    evidence=dict(**runtime.provenance,holding=holding,clips=proof,contract=contract,
        direction_mapping='trajectory-derived: source +X -> MC forward; source +Y -> MC left',
        original_direction_names_recovered=False,original_scheduler_recovered=False,
        adaptations=dict(selection='interpolate source speed samples and adjacent source directions from actual MC horizontal velocity',
            phase='continuous normalized cycle; original cycle distance controls speed; source timing_fields_raw retained but not interpreted',
            transition='two MC ticks of quaternion interpolation between original sampled poses',
            root_motion='trajectory measured only; entity position and collision remain owned by MC',
            unresolved=['native motion-set timing/phase algorithm','full upper-body layer combination and external IK','native actor lunge']))
    return contract,evidence


def install(player, output, repo, stage, oracle):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from source_sword_motion import export
    player,output,repo,stage=map(Path,(player,output,repo,stage))
    profiles=[];tags=set();evidence={}
    for item in (1270948323,3487253372,3366545721):
        slug=f'weapon_{item}'
        report=read(stage/'reports'/f'{slug}.json')
        holding=resolve(player,report['subtype']['token'])
        group=str(holding['bank_group'])
        if group not in evidence:
            contract,proof=compile(player,holding,oracle);evidence[group]=proof
        contract=evidence[group]['contract']
        for source_set in contract['motion_sets']:
            tags.update(r['clip'][7:].upper() for r in source_set['samples'])
        profiles.append((slug,contract,holding))
    animations=output/'assets/destiny2mod/guardian_animations/swords'
    preserved={p.name:sha(p.read_bytes()) for p in (repo/'src/main/resources/assets/destiny2mod/guardian_animations/swords').glob('*.json')}
    export(player,output,sorted(tags),Path(oracle))
    for path in animations.glob('*.json'):
        for base in (repo/'src/main/resources',stage):
            target=base/'assets/destiny2mod/guardian_animations/swords'/path.name
            target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,target)
    for slug,contract,holding in profiles:
        for base in (repo/'src/main/resources',stage):
            for side in ('assets','data'):
                path=base/side/'destiny2_gunpack/data/guns'/f'{slug}_data.json'
                profile=read(path);profile['source_sword']['locomotion']=contract;write(path,profile)
        path=stage/'reports'/f'{slug}.json';report=read(path)
        report['source_holding']=holding;report['source_locomotion']=evidence[str(holding['bank_group'])]
        report['adaptations']['holding']='original selected standing and cyclic motion-set clips; trajectory-derived MC speed/direction scheduler; two-tick sampled-pose transitions'
        write(path,report)
    unchanged={name:sha((repo/'src/main/resources/assets/destiny2mod/guardian_animations/swords'/name).read_bytes())==digest for name,digest in preserved.items()}
    if not all(unchanged.values()): raise AssertionError('An existing original action/standing resource changed')
    write(output/'locomotion-evidence.json',evidence)
    write(output/'installation.json',dict(status='PASS',clips=sorted(tags),profile_count=len(profiles),
        preserved_existing_resources=unchanged,latest_executable_parity_verified=False,ik_applied=False))
    return evidence


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--player',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    p.add_argument('--repo',type=Path,required=True);p.add_argument('--stage',type=Path,required=True)
    p.add_argument('--oracle',type=Path,required=True);a=p.parse_args()
    install(a.player,a.output,a.repo,a.stage,a.oracle)
