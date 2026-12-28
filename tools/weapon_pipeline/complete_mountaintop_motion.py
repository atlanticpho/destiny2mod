"""Retarget verified shared player controls onto the original GL02 rig.

The source rigs have byte-identical first 73 control descriptors and rest values,
but their authored holding poses differ. Retarget source motion relative to its
holding pose onto the original GL02 reload holding pose. This is an explicit
Minecraft retarget, not a claim to have recovered the game's pose-layer program.
"""
import argparse
import hashlib
import json
import struct
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from decode_latest import LatestRuntime, array
from inspect_clips import inspect

SHARED = ['80A8A10B', '80A8A0F5', '80A8A0EB', '80A8A0FA', '80A8A108',
          '80A8A0EA', '80A8A112', '80A8A0F1', '80A8A10F']


def control_matrices(values):
    matrices=np.broadcast_to(np.eye(4),(len(values),4,4)).copy()
    matrices[:,:3,:3]=Rotation.from_quat(values[:,:4]).as_matrix()*values[:,7,None,None]
    matrices[:,:3,3]=values[:,4:7]
    return matrices


def rebase_controls(values, source_base, target_base):
    """Constant change of local control basis; preserves every source delta."""
    matrices=control_matrices(target_base)@np.linalg.inv(control_matrices(source_base))@control_matrices(values)
    scale=np.linalg.norm(matrices[:,:3,:3],axis=1)
    if np.max(np.ptp(scale,axis=1))>1e-5:raise ValueError('Control rebase introduced shear')
    result=np.empty_like(values)
    result[:,:4]=Rotation.from_matrix(matrices[:,:3,:3]/scale[:,None,:]).as_quat()
    result[:,4:7]=matrices[:,:3,3];result[:,7]=scale[:,0]
    return result


def main():
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None, None, operation='complete_mountaintop_motion.main')
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('root', type=Path)
    p.add_argument('--oracle-directory', type=Path, required=True)
    p.add_argument('--sprint-only', action='store_true')
    args = p.parse_args(); source = args.root / 'source'
    decoded = args.root / 'animation_research/decoded'
    source_rig, source_skel = '80C34945', '80C34944'
    target_rig, target_skel = '80C3496C', '80C3496B'
    descriptors = []
    for tag in (source_rig, target_rig):
        data = (source / 'raw' / (tag + '.bin')).read_bytes()
        body = 24 + struct.unpack_from('<q', data, 24)[0]
        at = array(data, body + 0xb8)
        descriptors.append(data[at:at + 73 * 52])
    if descriptors[0] != descriptors[1]:
        raise ValueError('Shared control descriptors changed; refusing index retarget')
    src = LatestRuntime(source, source_rig, source_skel, args.oracle_directory)
    dst = LatestRuntime(source, target_rig, target_skel, args.oracle_directory)
    if not np.array_equal(src.rest[:73], dst.rest[:73]):
        raise ValueError('Common control rest differs')
    if src.skeleton_rows[:73] != dst.skeleton_rows[:73]:
        raise ValueError('Common skeleton binding differs')
    base_data=(source/'raw/80A8A10B.bin').read_bytes()
    common_base=src.decode(base_data,inspect(base_data,'80A8A10B'),0.)[0][:73]
    target_base=np.load(decoded/'80A8A126.npz')['controls'][0,:73]
    report = json.loads((decoded / 'decode_report.json').read_text())
    if not args.sprint_only:
        report['clips'] = [x for x in report['clips'] if x['tag'] not in SHARED]
    for tag in ([] if args.sprint_only else SHARED):
        data = (source / 'raw' / (tag + '.bin')).read_bytes(); header = inspect(data, tag)
        if header['mode_raw'] != 0:
            raise ValueError('Shared additive stream requires a separate base contract')
        for block in header['blocks']:
            if block['dynamic'] and any(i >= 73 for mask in block['channel_masks'] for i in mask):
                raise ValueError('Cannot discard animated shared weapon internals')
        times = np.linspace(0, 1, (header['frames'] - 1) * 4 + 1)
        # The landing response has a different neutral root/hand basis. Its
        # settled endpoint is the semantic return-to-hold reference, not a rifle
        # idle frame. ADS and sprint retain their intentional motion from idle.
        # MC's iron_view supplies ADS placement. Import only the source ADS
        # motion around its own holding basis; applying its absolute rifle
        # placement as well moves the sight sideways a second time.
        source_base=(src.decode(data,header,1.)[0][:73] if tag=='80A8A10F'
                     else src.decode(data,header,0.)[0][:73] if tag=='80A8A0EB'
                     else common_base)
        controls, poses, originals = [], [], []
        for time in times:
            original, _ = src.decode(data, header, float(time))
            values = dst.rest.copy(); values[:73] = rebase_controls(original[:73],source_base,target_base)
            originals.append(original)
            controls.append(values); poses.append(dst.evaluate(values))
        np.savez_compressed(decoded / (tag + '.npz'), normalized_times=times,
                            controls=np.asarray(controls), object_poses=np.asarray(poses),
                            shared_original_controls=np.asarray(originals),
                            source_base_controls=source_base,target_base_controls=target_base)
        report['clips'].append(dict(tag=tag, frames=header['frames'], samples=len(times),
            mode_raw=0, sha256=hashlib.sha256(data).hexdigest(), samples_per_frame=4,
            source_rig=source_rig, source_skeleton=source_skel,
            retarget_rig=target_rig, common_controls=73,
            shared_descriptor_sha256=hashlib.sha256(descriptors[0]).hexdigest(),
            retarget_policy='target_hold * inverse(source_hold) * original_control; GL02 internal rest',
            source_hold_clip=tag if tag in ('80A8A10F','80A8A0EB') else '80A8A10B',
            source_hold_time=1. if tag=='80A8A10F' else 0.,
            target_hold_clip='80A8A126',target_hold_time=0.,
            original_pose_layer_program_recovered=False,
            embedded_event_paths=header['embedded_event_paths']))
        print(tag, header['frames'], 'frames retargeted', flush=True)
    # The sprint selector's 109 is a constant holding pose. The original
    # 80C3E6AE sprint layer (node 576, reference 648) supplies motion via 111.
    # Compose those source controls before evaluating the GL02 control rig.
    tag='80A8A111'; data=(source/'raw'/f'{tag}.bin').read_bytes(); header=inspect(data,tag)
    base_data=(source/'raw/80A8A109.bin').read_bytes()
    # This adapter explicitly uses the shared rig rest as the sparse channel
    # basis. Read controls only: 109 is a layer and cannot be evaluated as an
    # independent absolute pose. Compose into GL02's hold before evaluation.
    sprint_base=src.decode_controls(base_data,inspect(base_data,'80A8A109'),0.,missing_controls=src.rest)[:73]
    layer_base=src.decode_controls(data,header,0.,missing_controls=src.rest)[:73]
    target_sprint=rebase_controls(sprint_base,common_base,target_base)
    for block in header['blocks']:
        if block['dynamic'] and any(i>=73 for mask in block['channel_masks'] for i in mask):
            raise ValueError('Sprint layer animates unmatched weapon internals')
    times=np.linspace(0,1,(header['frames']-1)*4+1)
    controls=[];poses=[];originals=[]
    for time in times:
        original=src.decode_controls(data,header,float(time),missing_controls=src.rest)
        values=dst.rest.copy();values[:73]=rebase_controls(original[:73],layer_base,target_sprint)
        controls.append(values);poses.append(dst.evaluate(values));originals.append(original)
    np.savez_compressed(decoded/(tag+'.npz'),normalized_times=times,controls=np.asarray(controls),
        object_poses=np.asarray(poses),shared_original_controls=np.asarray(originals),
        source_base_controls=layer_base,target_base_controls=target_sprint)
    report['clips']=[x for x in report['clips'] if x['tag']!=tag]
    report['clips'].append(dict(tag=tag,frames=header['frames'],samples=len(times),mode_raw=0,
        sha256=hashlib.sha256(data).hexdigest(),samples_per_frame=4,source_rig=source_rig,
        source_skeleton=source_skel,retarget_rig=target_rig,common_controls=73,
        shared_descriptor_sha256=hashlib.sha256(descriptors[0]).hexdigest(),
        retarget_policy='retargeted original 109 hold * inverse(111 start) * original 111 control',
        source_hold_clip='80A8A109',source_hold_time=0.,target_hold_clip='80A8A126',target_hold_time=0.,
        layer_source='80C3E6AE',layer_node_offset=576,layer_clip_reference_offset=648,
        missing_channel_basis='shared control rig rest; explicitly composed before skeleton evaluation',
        layer_name='sprint',original_pose_layer_program_recovered=False))
    print(tag,header['frames'],'frames composed over original sprint holding pose',flush=True)
    if args.sprint_only:
        (decoded/'decode_report.json').write_text(json.dumps(report,indent=2));return
    # Jump is authored around a neutral origin, even though mode_raw is zero.
    # Its missing weapon channels inherit rig rest, not the equipped hold pose.
    # Preserve the original deltas and use the same GL02 hold as reload/idle.
    tag='80A8A116';data=(source/'raw'/f'{tag}.bin').read_bytes();header=inspect(data,tag)
    source_base=dst.decode(data,header,0.)[0]
    target=np.load(decoded/'80A8A126.npz')['controls'][0]
    times=np.linspace(0,1,(header['frames']-1)*4+1)
    originals=[];controls=[];poses=[]
    for time in times:
        original,_=dst.decode(data,header,float(time))
        values=rebase_controls(original,source_base,target)
        originals.append(original);controls.append(values);poses.append(dst.evaluate(values))
    np.savez_compressed(decoded/(tag+'.npz'),normalized_times=times,controls=np.asarray(controls),
        object_poses=np.asarray(poses),shared_original_controls=np.asarray(originals),
        source_base_controls=source_base,target_base_controls=target)
    row=next(x for x in report['clips'] if x['tag']==tag)
    row.update(retarget_policy='target_hold * inverse(source_jump_start) * original_control',
        source_hold_clip=tag,source_hold_time=0.,target_hold_clip='80A8A126',target_hold_time=0.,
        original_pose_layer_program_recovered=False)
    (decoded / 'decode_report.json').write_text(json.dumps(report, indent=2))


if __name__ == '__main__':
    main()
