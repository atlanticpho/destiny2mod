"""Batch the independently owned current FP melee primary on its own typed rig.

The actual current original prefix compares group identities. Python transcribes
the already audited serialized codec; original DC9D80 solves admitted controls.
Unselected weapon controls retain exact C8, never count as decoded animation.
No TP pose, old cache, live scheduler, auxiliary blend or camera is substituted.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import shutil
import struct
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/p)) for p in ('tools/destiny_skill_assets/latest','tools/weapon_pipeline','build/weapon-tools/python')]
import numpy as np
from current_bounded_prefix import BoundedPrefixVM
from current_pose_decoder import CurrentPrimaryVM, dependencies
from divinity_current_native_index import CurrentNativeIndex
import current_control_codec as codec
from collect_named_melee_actions import ref, save
from trace_action_graph import typed
from trace_player import resource, u32
from solve_current_primary_controls import POISON_B


def need(condition, message):
    if not condition: raise ValueError(message)


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--references', type=Path, required=True)
    ap.add_argument('--out', type=Path, required=True)
    a = ap.parse_args(); references = json.loads(a.references.read_bytes())
    out = a.out.resolve(); out.mkdir(parents=True, exist_ok=False)
    executed = out/'decode_native_melee_fp.executed.py'; shutil.copy2(__file__,executed)
    base_domain=references['status']=='native_owned_fp_base_extracted'
    need(base_domain or references['status'] in ('native_owned_fp_melee_extracted','native_owned_fp_skill_extracted'),'Explicit FP extraction required')
    lock = json.loads(_project_path(Path(references['source_lock']['path'])).read_bytes())
    need(ref(references['source_lock']['path'])==references['source_lock'],'Source lock changed')
    with (_project_path(Path(lock['game_path']))/'destiny2.exe').open('rb') as stream:
        need(hashlib.file_digest(stream,'sha256').hexdigest()==lock['exe_sha256'],'Current executable changed')
    raw = a.references.resolve().parent/'raw'; rows = references['inputs']
    def read(tag):
        data = (raw/(tag+'.bin')).read_bytes()
        need(ref(raw/(tag+'.bin'))['sha256']==rows[tag]['sha256'],'Fresh source changed: '+tag)
        return data
    rig_tag = references['ownership']['components']['control']['tag']
    skeleton_tag = references['ownership']['components']['skeleton']['tag']
    rig, skel = read(rig_tag), read(skeleton_tag)
    rp,sp = resource(rig,24)[1], resource(skel,24)[1]
    desc = typed(rig,rp+0xB8,52,0x80808C56); defaults = typed(rig,rp+0xC8,32,0x80809F4F)
    groups = typed(rig,rp+0xA8,8,0x80808C5F)
    nodes = typed(skel,sp+0x90,16,0x80808642); binds = typed(skel,sp+0xA0,32,0x80809F4F)
    inverses = typed(skel,sp+0xB0,32,0x80809F4F); count = len(nodes)
    need(count==76 and {len(x) for x in (desc,defaults,binds,inverses)}=={count},'Owned FP arrays changed')
    targets = np.array([struct.unpack_from('<h',rig,o+0x2C)[0] for o in desc],dtype='<i2')
    need(sorted(targets.tolist())==list(range(count)),'FP output targets are not a permutation')
    parents = np.array([struct.unpack_from('<i',skel,o+4)[0] for o in nodes],dtype='<i4')
    names = np.array([u32(skel,o) for o in nodes],dtype='<u4')
    # FP hands deliberately have control parents distinct from node ancestry.
    # Feed both real arrays to the original solver; never rewrite either tree.
    control_parent_differences = [dict(control=i,target=int(target),
        descriptor_parent=struct.unpack_from('<h',rig,o+4)[0],skeleton_parent=int(parents[target]),
        raw_descriptor_hex=rig[o:o+52].hex()) for i,(o,target) in enumerate(zip(desc,targets))
        if struct.unpack_from('<h',rig,o+4)[0]!=parents[target]]
    bind = np.stack([np.frombuffer(skel[o:o+32],'<f4') for o in binds])
    c8 = np.stack([np.frombuffer(rig[o:o+32],'<f4') for o in defaults])
    native = CurrentNativeIndex(); vm = CurrentPrimaryVM(native,rig,skel,desc,defaults,nodes,binds,inverses)
    prefix = BoundedPrefixVM(native,rig,groups,count)
    report = dict(status='started',source_version=references['source_version'],references=ref(a.references),
        tool=ref(__file__),executed_tool=ref(executed),dependencies=dependencies(),
        bounded_prefix_tool=ref(_project_path(Path(__file__)).with_name('current_bounded_prefix.py')),
        native_image_sha256=native.sha256,rig=rows[rig_tag],skeleton=rows[skeleton_tag],
        typed_nodes=count,control_parent_differences=control_parent_differences,
        clips=[],failures=[],converted=0,integrated=0,game_verified=0,
        codec_execution='Audited Python serialized codec; current original prefix and rig math execute offline.',
        limitations=['Explicit full-weight constituent and original default solver context only.',
            'Independent inventory FP ownership does not prove native live dispatch.',
            'Unmatched four/six weapon-tail controls are not decoded or renamed.',
            'FP control parents differ from skeleton ancestry at controls2/5/6; original arrays are retained.',
            'Auxiliary blend, initialized dynamic starts, IK, camera and events remain separate.'])
    if base_domain:
        report['limitations'][2]='Selected extent is recorded per clip; this actor can admit all76 controls when both source groups match. Composition1 is not coerced into absolute poses.'
    checked_poison = False
    for route in references['routes']:
        tag = route['candidate']['clip']
        try:
            data = read(tag); clip = codec.parse_clip(data)
            need(data[0x181:0x183]==b'\0\0','Unsupported source composition')
            prefix.load_source(data,count); bounds = prefix.source_bounds_and_prefix()
            selection,_ = prefix.build_original_views(bounds,data)
            selected = np.zeros((3,count),dtype=bool)
            for view in selection['views']:
                for lane,record in zip(selected,view): lane[record['selected_source_channels']] = True
            accepted=bounds['accepted_prefix_count']
            need(accepted in (72,76) and selected[:,:accepted].all() and not selected[:,accepted:].any(), 'FP prefix domain differs')
            source_groups = [data[o:o+8].hex() for o in typed(data,0x170,8,0x80808C5F)]
            times = np.arange((clip['frames']-1)*2+1,dtype='<f4')*.5
            controls,poses,audits = [],[],[]
            for time in times:
                pure,presence = codec.evaluate_clip(clip,float(time))
                need(presence[:,:accepted].all(),'Missing accepted source fields')
                value = c8.copy()
                for lane,columns in zip(selected,(slice(7,8),slice(0,4),slice(4,7))):
                    value[lane,columns] = pure[np.flatnonzero(lane),columns]
                need(value[accepted:].tobytes()==c8[accepted:].tobytes(),'Unselected weapon C8 changed')
                pose,audit = vm.solve(value)
                if not checked_poison:
                    other,_ = vm.solve(value,POISON_B)
                    need(other.tobytes()==pose.tobytes(),'Output depends on poison')
                    checked_poison = True
                controls.append(value); poses.append(pose); audits.append(audit)
            path = out/(tag+'.conditional_fp_primary.npz')
            np.savez_compressed(path,times_source_frames=times,primary_controls=np.stack(controls),
                conditional_object_poses=np.stack(poses),selected_primary_presence_scale_rotation_translation=selected,
                unchanged_C8_source_controls=c8,parents=parents,name_hashes=names,descriptor_output_targets=targets,source_bind=bind)
            report['clips'].append(dict(tag=tag,source=rows[tag],primary=ref(path),route=route,
                source_nodes=clip['model_nodes'],source_frames=clip['frames'],source_loop_raw=data[0x180],
                source_groups=source_groups,target_groups=[rig[o:o+8].hex() for o in groups],
                source_bounds=bounds,original_selection=selection,accepted_primary_counts=selected.sum(axis=1).tolist(),
                source_unaccepted_tail=list(range(accepted,clip['channel_span'])),target_unchanged_C8=list(range(accepted,count)),
                samples=len(times),audits=audits,whole_clip_decoded=False))
            print(json.dumps(dict(decoded=tag,accepted=selected.sum(axis=1).tolist(),samples=len(times))),flush=True)
        except Exception as error:
            report['failures'].append(dict(tag=tag,error=repr(error)))
            print(json.dumps(dict(failed=tag,error=repr(error))),flush=True)
        save(out/(tag+'.receipt.json'),report['clips'][-1] if report['clips'] and report['clips'][-1]['tag']==tag else report['failures'][-1])
    report.update(status='conditional_independent_fp_base_primary_batch' if base_domain else 'conditional_independent_fp_primary_batch',
        decoded=len(report['clips']),poison_independence_checked=checked_poison)
    save(out/'output_index.json',report)
    print(json.dumps(dict(decoded=report['decoded'],failed=len(report['failures']),report=str(out/'output_index.json'))))


if __name__ == '__main__': main()
