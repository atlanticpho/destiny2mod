"""Decode the independent original actor stream; never synthesize sword speed.

Source +X/+Y/+Z are mapped to MC forward/left/up by the host. The current
adapter accepts translation with identity actor rotation only. Source steering,
target warping and the native action graph remain unresolved.
"""
import argparse
import struct
from pathlib import Path
import numpy as np
from source_motion import read, write, sha
from source_sword_holding import raw_path
from source_sword_locomotion import trajectory
from inspect_clips import inspect


def compile_actor(runtime, raw, header):
    if not struct.unpack_from('<q', raw, 0x60)[0]: return None, dict(pointer_offset='0x60', pointer=0)
    proof=trajectory(runtime,raw,header)
    if header['composition_mode_raw']!=0 or header['loop_raw']!=0:
        raise ValueError('Actor movement requires an original absolute nonlooping action')
    if float(np.max(np.linalg.norm(np.asarray(proof['samples'])[:,:3],axis=1)))>1e-5:
        raise ValueError('Original rotating actor movement needs a separate verified adapter')
    poses=np.asarray(proof['samples']);origin=poses[0,4:7]
    # Verify the native decoder's fractional samples before using linear MC
    # clock interpolation between original 30 Hz samples.
    dense=trajectory(runtime,raw,header,120)
    expected=np.stack([np.interp(np.arange(len(dense['samples']))/4,np.arange(len(poses)),poses[:,axis]) for axis in range(4,7)],axis=1)
    error=float(np.max(np.abs(expected-np.asarray(dense['samples'])[:,4:7])))
    if error>2e-6: raise ValueError('Native actor interpolation is not linear: '+str(error))
    rows=[[round(i/30,10),*[round(float(v),9) for v in row[4:7]-origin]] for i,row in enumerate(poses)]
    contract=dict(policy='source_actor_collision_v1',source_sha256=sha(raw),pointer_offset='0x60',
        stream_offset=proof['stream_offset'],codec=proof['codec'],source_frames=header['frames'],sample_rate=30,samples=rows)
    proof['fractional_native_samples_checked']=len(dense['samples']);proof['linear_interpolation_max_error_metres']=error
    return contract,proof


def install(player,output,repo,stage,oracle):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from decode_latest import LatestRuntime
    player,output,repo,stage,oracle=map(Path,(player,output,repo,stage,oracle))
    runtime=LatestRuntime(player,'80C3AC72','80C3ABDE',oracle)
    inventory={};resources=[];profiles=[]
    preserved={p.name:sha(p.read_bytes()) for p in (repo/'src/main/resources/assets/destiny2mod/guardian_animations/swords').glob('*.json')}
    for item in (1270948323,3487253372,3366545721):
        relative=Path('destiny2_gunpack/data/guns')/f'weapon_{item}_data.json'
        profile=read(repo/'src/main/resources/data'/relative)
        source=profile['source_sword']
        uses=[(key,a['clip']) for key,a in source['actions'].items()]
        uses.extend(('guard.'+key,source['guard'][key]) for key in ('clip','enter_clip','exit_clip') if source.get('guard',{}).get(key))
        for key,clip in uses:
            tag=clip[7:].upper()
            if tag not in inventory:
                raw=raw_path(player,tag).read_bytes();header=inspect(raw,tag)
                contract,proof=compile_actor(runtime,raw,header)
                inventory[tag]=dict(source_sha256=sha(raw),header=header,trajectory=proof,contract=contract,uses=[])
            inventory[tag]['uses'].append([item,key])
            if key in source['actions']:
                if inventory[tag]['contract'] is None:source['actions'][key].pop('actor_trajectory',None)
                else:source['actions'][key]['actor_trajectory']=inventory[tag]['contract']
        for base in (repo/'src/main/resources',stage):
            for side in ('assets','data'):
                destination=base/side/relative;write(destination,profile)
                resources.append(dict(path=str(destination),sha256=sha(destination.read_bytes())))
        profiles.append(dict(item=item,actions={key:dict(clip=action['clip'],trajectory=action.get('actor_trajectory') is not None) for key,action in source['actions'].items()}))
    unchanged={name:sha((repo/'src/main/resources/assets/destiny2mod/guardian_animations/swords'/name).read_bytes())==digest for name,digest in preserved.items()}
    if not all(unchanged.values()):raise AssertionError('Existing source animation changed')
    report=dict(provenance=runtime.provenance,clips=inventory,profiles=profiles,
        adaptations=dict(direction='source +X -> action-start MC forward; +Y -> left; +Z -> up',
            clock='native cumulative translation differences; existing native sword action time multiplier changes clock only',
            collision='MC Entity.move for each original collision sample; discard blocked displacement, never catch up',
            authority='vanilla collision-result position sync to owner; no client actor offset and no velocity double application',
            unresolved=['native actor steering/target warping','native graph transitions','latest executable parity','external IK']),
        preserved_animation_resources=unchanged)
    write(output/'all-action-trajectories.json',report);write(output/'resource-list.json',resources)
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('player','output','repo','stage','oracle'):p.add_argument('--'+name,type=Path,required=True)
    a=p.parse_args();install(a.player,a.output,a.repo,a.stage,a.oracle)
