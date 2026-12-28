"""Audit installed sword motion sets against source bytes and native samples.

This checks source binding, articulated limb/socket reconstruction and host
resource parity. It does not assert latest EXE parity, source gameplay scheduler
recovery or full visual/IK fidelity.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import struct
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from source_motion import read,write,sha
from source_sword_holding import resolve,raw_path
from source_sword_motion import C
from inspect_clips import array,inspect


def audit(player,output,repo,oracle):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from decode_latest import LatestRuntime
    from check_source_pose_layers_native import create
    player,output,repo=map(Path,(player,output,repo))
    proof=read(output/'locomotion-evidence.json');rows={r['clip']:r for p in proof.values() for r in p['clips']}
    sources={tag:raw_path(player,tag).read_bytes() for tag in rows}
    runtime=LatestRuntime(player,'80C3AC72','80C3ABDE',_project_path(Path(oracle)))
    stack=create(runtime,raw_path(player,'80C3AC72').read_bytes(),sources)
    ids={r['hash']:r['index'] for r in runtime.skeleton_rows}
    from decode_action_selectors import fnv
    native_checks=[];articulation=[];loop_boundaries=[];total=0
    for tag,row in rows.items():
        header=inspect(sources[tag],tag)
        path=_project_path(repo/'src/main/resources/assets/destiny2mod/guardian_animations/swords'/f'{tag.lower()}.json')
        clip=read(path);tracks={k:np.asarray(v) for k,v in clip['tracks'].items()}
        assert clip['source_sha256']==row['sha256']==sha(sources[tag])
        assert header['loop_raw']==1 and header['composition_mode_raw']==0
        assert not {'body.position','body.rotation'}&tracks.keys()
        with np.load(player/'decoded'/f'{tag}.npz') as saved: poses=saved['object_poses'].copy()
        count=len(poses);times=np.linspace(0,header['frames']-1,count)
        assert all(len(v)==count and np.isfinite(v).all() and np.all(np.diff(v[:,0])>0) for v in tracks.values())
        assert abs(tracks['weapon.position'][-1,0]-(header['frames']-1)*20/30)<1e-6
        total+=count
        for index in sorted({0,count//4,count//2,count*3//4,count-1}):
            stack.begin();stack.append(0,1.,[(tag,float(times[index]),1.)]);stack.finalize()
            actual=runtime.evaluate(stack.evaluate());expected=poses[index]
            qerror=np.minimum(np.max(abs(actual[:,:4]-expected[:,:4]),axis=1),np.max(abs(actual[:,:4]+expected[:,:4]),axis=1)).max()
            error=max(float(qerror),float(np.max(abs(actual[:,4:]-expected[:,4:]))))
            assert error<1e-6,(tag,index,error)
            native_checks.append(dict(clip=tag,index=index,error=error))
        def rotation(part):return Rotation.from_euler('xyz',tracks[part][:,1:],degrees=True).as_matrix()
        for part,prefix in [('rightArm','b_r_'),('leftArm','b_l_'),('rightLeg','b_r_'),('leftLeg','b_l_')]:
            labels=('upperarm','forearm','hand') if part.endswith('Arm') else ('thigh','calf','foot')
            indices=[ids[fnv(prefix+label)] for label in labels]
            upper=(poses[:,indices[1],4:7]-poses[:,indices[0],4:7])@C.T
            lower=(poses[:,indices[2],4:7]-poses[:,indices[1],4:7])@C.T
            upper/=np.linalg.norm(upper,axis=1)[:,None];lower/=np.linalg.norm(lower,axis=1)[:,None]
            arm=rotation(part+'.rotation');joint=rotation(part+'.joint_rotation')
            error=max(float(np.max(abs(arm[:,:,1]-upper))),float(np.max(abs((arm@joint)[:,:,1]-lower))))
            assert error<1e-6,(tag,part,error)
            articulation.append(dict(clip=tag,part=part,maximum_direction_error=error))
        lower=rotation('rightArm.rotation')@rotation('rightArm.joint_rotation')
        recovered=(lower@tracks['weapon.position'][:,1:,None])[...,0]
        expected=(poses[:,ids['EF4BAB19'],4:7]-poses[:,ids[fnv('b_r_hand')],4:7])@C.T*16
        error=float(np.max(abs(recovered-expected)));assert error<1e-6,(tag,'socket',error)
        articulation.append(dict(clip=tag,part='weapon.position',maximum_position_error_pixels=error))
        # Original loops can have small endpoint differences. Keep them; never
        # synthesize closing keys and call the result original animation.
        a,b=poses[0],poses[-1]
        loop_boundaries.append(dict(clip=tag,source_loop_raw=header['loop_raw'],
            maximum_position_difference_metres=float(np.max(abs(a[:,4:7]-b[:,4:7]))),
            maximum_quaternion_difference=float(np.minimum(np.max(abs(a[:,:4]-b[:,:4]),axis=1),np.max(abs(a[:,:4]+b[:,:4]),axis=1)).max())))
        # These caches were created by this export and are now independently
        # spot-checked against native decode/composition at five source times.
        np.savez_compressed(player/'decoded'/f'{tag}.npz',object_poses=poses,normalized_times=np.linspace(0,1,count),
            source_sha256=sha(sources[tag]),rig_sha256=runtime.provenance['rig_sha256'],
            skeleton_sha256=runtime.provenance['skeleton_sha256'],backend_sha256=runtime.backend_sha256)
    source_bank=raw_path(player,'80C2FF9D').read_bytes();schemas=[]
    holding=resolve(player,'924E78C4');group=array(source_bank,24,96)[holding['bank_group']]
    for at,width,expected in [(24,96,0x80802522),(group,32,0x80802538),(group+32,48,0x80802535),(group+48,72,0x80802527)]:
        start=array(source_bank,at,width)[0];actual=struct.unpack_from('<I',source_bank,start-8)[0]
        assert actual==expected;schemas.append(dict(array_offset=at,stride=width,schema=f'{actual:08X}'))
    for motion in holding['motion_sets']:
        start=array(source_bank,motion['offset']+40,56)[0]
        assert struct.unpack_from('<I',source_bank,start-8)[0]==0x8080252a
    profiles=[]
    for item in (1270948323,3487253372,3366545721):
        bases=[_project_path(repo/'src/main/resources'),_project_path(repo/'build/requested-weapons-20261006/sword-install')]
        paths=[base/side/'destiny2_gunpack/data/guns'/f'weapon_{item}_data.json' for base in bases for side in ('assets','data')]
        contents=[read(p) for p in paths];assert all(c==contents[0] for c in contents)
        assert sum(len(s['samples']) for s in contents[0]['source_sword']['locomotion']['motion_sets'])==19
        profiles.append(dict(inventory_hash=item,client_server_stage_equal=True))
    preserved=read(output/'installation.json')['preserved_existing_resources'];assert all(preserved.values())
    result=dict(status='PASS',**runtime.provenance,original_clips=len(rows),source_pose_samples=total,
        native_sample_checks=native_checks,articulation_checks=articulation,source_loop_boundary_differences=loop_boundaries,
        source_array_schemas=schemas,profiles=profiles,preserved_existing_resources=preserved,
        original_direction_names_recovered=False,original_scheduler_recovered=False,
        scope='Source byte binding, pre-IK native sample and articulated socket/limb parity; not full source graph or visual fidelity')
    write(output/'numeric-acceptance.json',result)
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--player',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    p.add_argument('--repo',type=Path,required=True);p.add_argument('--oracle',type=Path,required=True)
    a=p.parse_args();r=audit(a.player,a.output,a.repo,a.oracle)
    print('PASS',r['original_clips'],'source clips',r['source_pose_samples'],'poses',len(r['native_sample_checks']),'native checks')
