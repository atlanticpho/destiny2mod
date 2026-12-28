"""Convert decoded native object poses to this gun pack's Bedrock channels.

Exports anonymous source clips for review, without inventing action aliases.
The compatibility decoder and preview sample rate remain explicit provenance.
"""
import argparse
import hashlib
import json
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
import warnings

# Source -> runtime. Model geometry and position channels have one extra Y
# reflection applied by BedrockPolyMesh/ModelTranslateListener respectively.
RUNTIME_BASIS=np.array([[0,1,0],[0,0,-1],[-1,0,0]],dtype=float)
JSON_REFLECTION=np.diag([1,-1,1])


def continuous_euler(matrices):
    """Choose equivalent XYZ branches closest to the previous orientation.

    Per-component unwrap alone cannot resolve the coupled X/Z flip at Y=90.
    No filtering, clipping or modification of the source orientation is used.
    """
    values=[]
    for matrix in matrices:
        with warnings.catch_warnings():
            warnings.simplefilter('ignore',UserWarning)
            e=Rotation.from_matrix(matrix).as_euler('xyz')
        if values:
            previous=values[-1]
            candidates=[e,np.array([e[0]+np.pi,np.pi-e[1],e[2]+np.pi])]
            candidates=[x+2*np.pi*np.round((previous-x)/(2*np.pi)) for x in candidates]
            if abs(abs(e[1])-np.pi/2)<1e-6:
                sign=1 if e[1]>0 else -1
                delta=(e[0]-(previous[0]-sign*previous[2])+np.pi)%(2*np.pi)-np.pi
                candidates.append(np.array([previous[0]+delta/2,e[1],previous[2]-sign*delta/2]))
            e=min(candidates,key=lambda x:np.linalg.norm(x-previous))
        if not np.allclose(Rotation.from_euler('xyz',e).as_matrix(),matrix,atol=2e-5):
            raise ValueError('Euler branch changed source orientation')
        values.append(e)
    return np.degrees(values)


def fixed_number(value):
    # Bedrock values may be Molang strings. Blockbench's Molang parser does not
    # evaluate exponent literals like JS/Python: '-7e-07' can become -7 degrees.
    # Quantize pose channels to the requested two decimals. Time keys retain
    # their precision so subframe samples do not collapse onto the same key.
    value=f'{float(value):.2f}'.rstrip('0').rstrip('.')
    return '0' if value in ('','-0') else value


def runtime_number(value):
    """Keep subpixel source motion in runtime JSON; BB uses fixed_number.

    Runtime Gson reads exponent literals correctly. Quantizing runtime pose
    channels to the editor's two-decimal display precision creates visible
    staircase motion in otherwise smooth source breathing/hand animation.
    """
    result=round(float(value),8)
    if not np.isfinite(result):raise ValueError('Nonfinite runtime pose channel')
    return 0.0 if result==0 else result


def transform(rotation,position,scale=1.):
    m=np.eye(4);m[:3,:3]=Rotation.from_quat(rotation).as_matrix()*scale;m[:3,3]=position
    return m


def local_channels(poses, fp_skeleton, weapon_rig, camera_index=2):
    from source_fp_camera import sampling_camera
    hashes={int(b['hash'],16):b['index'] for b in fp_skeleton}
    if len(hashes)!=len(fp_skeleton):raise ValueError('Ambiguous source bone hashes')
    selected=[hashes[int(b['hash'],16)] for b in weapon_rig['source']]
    c=np.eye(4);c[:3,:3]=RUNTIME_BASIS
    bind={b['index']:transform(b['rotation'],b['position'],b['scale']) for b in weapon_rig['source']}
    names=weapon_rig['bone_names'];positions={};rotations={};scales={}
    reference=np.array(weapon_rig.get('reference_camera_gun',np.eye(4)))
    reference_inverse=np.linalg.inv(reference)
    model_scale=weapon_rig.get('units_per_metre',16)
    max_error=0.
    for pose in poses:
        camera=np.linalg.inv(sampling_camera(pose,weapon_rig,camera_index))
        globals_={};locals_={}
        for b,index in zip(weapon_rig['source'],selected):
            i=b['index'];a=pose[index]
            native=reference_inverse@camera@transform(a[:4],a[4:7],a[7])
            # Runtime bone axes are flat object-bind axes, not native bind axes.
            pivot=np.eye(4);pivot[:3,3]=b['position']
            globals_[i]=c@native@np.linalg.inv(bind[i])@pivot@c.T
        for b in weapon_rig['source']:
            i=b['index'];parent=b['parent'];name=names[str(i)]
            local=np.linalg.inv(globals_[parent])@globals_[i] if parent!=-1 else globals_[i]
            size=np.linalg.norm(local[:3,:3],axis=0)
            rot=local[:3,:3]/size
            if not np.allclose(rot.T@rot,np.eye(3),atol=2e-5):raise ValueError('Unsupported sheared pose')
            with warnings.catch_warnings():
                warnings.simplefilter('ignore',UserWarning)
                angles=Rotation.from_matrix(rot).as_euler('xyz')
            rest=np.array(b['position'])-(np.array(weapon_rig['source'][parent]['position']) if parent!=-1 else 0)
            offset=local[:3,3]-RUNTIME_BASIS@rest
            positions.setdefault(name,[]).append(JSON_REFLECTION@offset*model_scale)
            rotations.setdefault(name,[]).append(rot)
            scales.setdefault(name,[]).append(size)
            # Reconstruct the exact runtime listener/pivot hierarchy, then check
            # the transform back against independently evaluated object poses.
            reconstructed=np.eye(4)
            reconstructed[:3,:3]=Rotation.from_euler('xyz',angles).as_matrix()*size
            reconstructed[:3,3]=RUNTIME_BASIS@rest+offset
            locals_[i]=(locals_[parent]@reconstructed if parent!=-1 else reconstructed)
            max_error=max(max_error,float(np.max(np.abs(locals_[i]-globals_[i]))))
        for name,hand in weapon_rig.get('hands',{}).items():
            a=pose[hand['source_bone']]
            native=reference_inverse@camera@transform(a[:4],a[4:7],a[7])
            if 'source_contact_bind_local' in hand:
                contact_position=(native@np.r_[hand['source_contact_bind_local'],1])[:3]
            else:
                contact=pose[hand.get('source_contact_bone',hand['source_bone'])]
                contact_position=(reference_inverse@camera@np.r_[contact[4:7],1])[:3]
            orientation=native
            if 'source_rotation_bone' in hand:
                a=pose[hand['source_rotation_bone']]
                orientation=reference_inverse@camera@transform(a[:4],a[4:7],a[7])
            rotation=c[:3,:3]@orientation[:3,:3]@c[:3,:3].T@np.array(hand['runtime_rotation_correction'])
            if hand.get('source_arm_axis_from_elbow_contact'):
                elbow=(reference_inverse@camera@np.r_[pose[hand['source_elbow'],4:7],1])[:3]
                up=RUNTIME_BASIS@(elbow-contact_position);up/=np.linalg.norm(up)
                z=rotation[:,2].copy();z-=up*np.dot(z,up);z/=np.linalg.norm(z)
                rotation=np.column_stack([np.cross(up,z),up,z])*np.linalg.norm(rotation,axis=0)
            size=np.linalg.norm(rotation,axis=0)
            if hand.get('mc_forearm_length_adapter'):
                # The rigid Minecraft arm represents the authored forearm.
                # Keep its terminal face at the grip while fitting its length
                # to elbow/contact distance; a full 0.75m arm crosses the eye.
                elbow=(reference_inverse@camera@np.r_[pose[hand['source_elbow'],4:7],1])[:3]
                fit=float(np.linalg.norm(elbow-contact_position))*model_scale/12
                if not .05<fit<2:raise ValueError('Invalid current forearm adapter length')
                rotation*=fit;size*=fit
            if 'rest_pivot_pixels' in hand:
                # Translate the rigid MC arm endpoint onto the native hand contact,
                # accounting for rotation about
                # the fixed editor pivot. The player's arm keeps its vanilla size.
                rest=JSON_REFLECTION@np.array(hand['rest_pivot_pixels'])
                wrist=JSON_REFLECTION@np.array(hand['wrist_point_pixels'])
                position=RUNTIME_BASIS@contact_position*model_scale-rest-rotation@(wrist-rest)
            else:
                position=RUNTIME_BASIS@(native[:3,3]-np.array(hand['pivot_source']))*model_scale
            positions.setdefault(name,[]).append(JSON_REFLECTION@position)
            rotations.setdefault(name,[]).append(rotation/size)
            scales.setdefault(name,[]).append(size)
    result={name:dict(position=np.asarray(positions[name]),
                      rotation=continuous_euler(rotations[name]),
                      scale=np.asarray(scales[name])) for name in positions}
    return result,max_error,selected


def main():
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('root',type=Path);p.add_argument('--fps',type=float,required=True)
    p.add_argument('--weapon',default='mountaintop')
    p.add_argument('--camera-index',type=int,default=2)
    p.add_argument('--object-space',action='store_true',help='Export weapon-owned motion without a first-person camera transform')
    args=p.parse_args()
    if args.fps<=0:raise ValueError('FPS must be positive')
    read=lambda path:json.loads(path.read_text(encoding='utf-8-sig'))
    decoded=args.root/'animation_research/decoded';report=read(decoded/'decode_report.json')
    fp=read(args.root/'source/first_person_skeleton.json');rig=read(args.root/'converted/rig.json')
    animations={};rows=[];quarantined=[]
    for clip in report['clips']:
        if clip['mode_raw']!=0:continue # Additive streams require their original base/layer contract.
        poses=np.load(decoded/f'{clip["tag"]}.npz')['object_poses']
        controls=np.load(decoded/f'{clip["tag"]}.npz')['controls']
        # GL02 barrel is a hinge at a fixed origin. A pool can also contain
        # other weapon rigs with the same node count: count alone is not binding.
        family=read(args.root/'converted/native_family.json') if (args.root/'converted/native_family.json').exists() else {}
        if args.weapon=='mountaintop' or family.get('id')=='gl02_native':
            expected=np.array(rig['source'][1]['position'])
            if np.max(np.linalg.norm(controls[:,73,4:7]-expected,axis=1))>.001:
                quarantined.append(dict(tag=clip['tag'],reason='barrel hinge origin differs from selected weapon rig'))
                continue
        channels,error,indices=local_channels(poses,fp,rig,None if args.object_space else args.camera_index)
        if error>1e-5:raise ValueError(f'Runtime pose round trip failed: {error}')
        seconds=np.linspace(0,(clip['frames']-1)/args.fps,len(poses))
        bones={name:{kind:{f'{seconds[i]:.7f}':[runtime_number(v) for v in value] for i,value in enumerate(values)}
                     for kind,values in kinds.items()} for name,kinds in channels.items()}
        name='native.'+clip['tag'].lower()
        animations[name]=dict(loop=False,animation_length=(clip['frames']-1)/args.fps,bones=bones)
        rows.append(dict(name=name,source_clip=clip['tag'],source_sha256=clip['sha256'],frames=clip['frames'],samples=len(poses),
                         runtime_roundtrip_error=error,fp_bone_indices=indices,role_verified=False,
                         retarget={k:clip[k] for k in ('source_rig','source_skeleton','retarget_rig',
                                   'common_controls','shared_descriptor_sha256','retarget_policy',
                                   'source_hold_clip','source_hold_time','target_hold_clip','target_hold_time',
                                   'original_pose_layer_program_recovered') if k in clip}))
    out=args.root/'converted/animations';out.mkdir(exist_ok=True)
    if not args.weapon.replace('_','').isalnum():raise ValueError('Invalid weapon identifier')
    path=out/f'{args.weapon}_native.animation.json'
    path.write_text(json.dumps(dict(format_version='1.8.0',animations=animations),separators=(',',':')))
    evidence=dict(**{k:v for k,v in report.items() if k not in ('clips','failures')},
        animation_sha256=hashlib.sha256(path.read_bytes()).hexdigest(),clips=rows,quarantined_clips=quarantined,
        camera_bone=None if args.object_space else args.camera_index,camera_relative=not args.object_space,fps=args.fps,fps_origin='explicit_preview_setting',
        pose_decimal_places=8,editor_pose_decimal_places=2,time_decimal_places=7,negative_zero_normalized=True,model_scale=rig.get('units_per_metre',16),
        hand_ik_exported=False,hand_anchors_animated=bool(rig.get('hands')),
        hand_contact_bindings=rig.get('hands',{}),
        action_selection_complete=False,playable_weapon_ready=False)
    path.with_suffix('.provenance.json').write_text(json.dumps(evidence,indent=2))
    print(json.dumps(dict(file=str(path),clips=len(rows),frames=sum(r['frames'] for r in rows),
                         max_runtime_roundtrip_error=max(r['runtime_roundtrip_error'] for r in rows))))


if __name__=='__main__':main()
