"""Publish a pinned FP wrist upgrade, preserving previous artist/source outputs.

Only the named twelve installed independent FP files may change. Their first
fourteen columns, tracks, original source identity and clocks must match the
previous pinned runtime. Original socket keys are copied without modification
to fresh metadata-rebound resources; original socket files remain untouched.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import hashlib
import json
from pathlib import Path
import shutil
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
import numpy as np
from collect_named_melee_actions import ref,save

ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod')


def read(path): return json.loads(path.read_text(encoding='utf-8-sig'))
def need(value,message):
    if not value: raise ValueError(message)
def encode(value): return (json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf-8')
def resource(value):
    need(value.startswith('destiny2mod:') and '..'not in value,'Unexpected resource')
    return ASSETS/value.split(':',1)[1]


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--conversion',type=Path,action='append',required=True)
    ap.add_argument('--previous-audit',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--install',action='store_true')
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    audit_input=out/'previous_audit.input.json';shutil.copy2(a.previous_audit,audit_input)
    previous={row['source_clip']:row for row in read(audit_input)['clips']}
    need(len(previous)==12,'Expected twelve independently audited FP sources')
    pending={};body_updates={};conversions=[];checks=[]
    for index in a.conversion:
        conversion=read(index);conversions.append(ref(index))
        need(conversion['arm_constraint']=='mc_two_bone'and conversion['hand_articulation'],'Wrong conversion mode')
        for row in conversion['clips']:
            src=_project_path(Path(row['runtime']['path']));need(ref(src)==row['runtime'],'New conversion changed')
            new=read(src);tag=new['source_clip'];old_ref=previous[tag]['runtime'];dst=_project_path(Path(old_ref['path']))
            need(ref(dst)==old_ref,'Preserve a user-modified existing FP resource: '+str(dst))
            old=read(dst)
            need(new['native_fp_schema']==2 and new['target_geometry']['policy']=='MC_centered_4_4_2_v1','Missing wrist/bind contract')
            for key in ('tracks','source_primary_sha256','source_clip','source_version','source_end_ticks','retarget_arm_constraint','all_arm_owner_lanes_accepted','target_view','source_view'):
                need(new[key]==old[key],'Existing FP motion/source changed: '+key)
            for side in ('left','right'):
                frames=np.array(new['segment_frames'][side+'Arm']);prior=np.array(old['segment_frames'][side+'Arm'])
                need(frames.shape==(len(prior),18)and np.max(np.abs(frames[:,:14]-prior))<1e-8,'Existing source shoulder/elbow/wrist changed')
                expected=np.array(previous[tag]['arms'][side]['hand_target_adapter']['frames_tick_quaternion_xyzw'])
                need(np.allclose(frames[:,0],expected[:,0],atol=1e-8,rtol=0),'Hand clock differs')
                dots=np.abs(np.sum(frames[:,14:18]*expected[:,1:],axis=1))
                need(np.max(np.abs(dots-1))<1e-7,'Hand R differs from independent audit')
            need(dst not in pending,'Duplicate FP output')
            pending[dst]=src.read_bytes();body='fp/'+dst.stem
            body_updates[body]=dict(destination=str(dst),previous=old_ref,current=ref(src))
            checks.append(dict(source_clip=tag,first_fourteen_columns_unchanged=True,independent_hand_audit_agrees=True))
    need(len(body_updates)==12,'Incomplete wrist batch')
    registry_path=ASSETS/'guardian_skill_meshes.json';registry=read(registry_path)
    proof_hash={binding['source_evidence']['item_prop']['sha256']:
        read(ASSETS/'guardian_animations'/(binding['body_clip']+'.json'))['inventory_hash']
        for binding in registry['bindings']if binding['view']=='tp'}
    adapter_paths=[ASSETS/'guardian_skill_grip_adapters.json',ASSETS/'guardian_skill_shield_mounts.json']
    adapters={path:read(path)for path in adapter_paths};rebound={}
    for binding in registry['bindings']:
        if binding['view']!='fp':continue
        update=body_updates[binding['body_clip']]
        need(binding['body_sha256']==update['previous']['sha256'],'Existing FP prop pin differs')
        old_curve_path=resource(binding['socket_curve']);old_curve=read(old_curve_path)
        need(ref(old_curve_path)['sha256']==binding['socket_sha256'],'Existing FP prop curve differs')
        need(old_curve['body_resource']['sha256']==update['previous']['sha256'],'Old curve body pin differs')
        curve=copy.deepcopy(old_curve);new_body=_project_path(Path(update['destination']))
        curve['body_resource']=dict(path=str(new_body),bytes=len(pending[new_body]),sha256=hashlib.sha256(pending[new_body]).hexdigest())
        curve['MC_hand_upgrade']=dict(parameter_origin='MC_adapter',schema=2,
            previous_socket=ref(old_curve_path),source_frames_unchanged=True,
            rotation_policy='lower * original socket R; source Hand R already included, never apply wrist R twice')
        new_curve_path=old_curve_path.with_stem(old_curve_path.stem+'_hand_v2')
        payload=encode(curve)
        need(not new_curve_path.exists()or new_curve_path.read_bytes()==payload,'Preserve differing new socket resource')
        pending[new_curve_path]=payload
        binding.update(body_sha256=curve['body_resource']['sha256'],socket_curve='destiny2mod:'+new_curve_path.relative_to(ASSETS).as_posix(),
            socket_sha256=hashlib.sha256(payload).hexdigest())
        binding['source_evidence']['MC_hand_articulation_upgrade']=dict(previous_audit=ref(a.previous_audit),conversions=conversions,
            previous_socket=ref(old_curve_path),original_socket_keys_unchanged=True,native_complete_composition_verified=False)
        inventory=proof_hash[binding['source_evidence']['item_prop']['sha256']]
        key=(binding['view'],binding['body_clip'],inventory,binding['hand'])
        rebound[key]=binding
    need(len(rebound)==4,'Expected four independent FP prop bindings')
    for path,adapter in adapters.items():
        for row in adapter['bindings']:
            key=row['key'];identity=(key['view'],key['body_clip'],key['inventory_hash'],key['hand'])
            if identity not in rebound:continue
            binding=rebound[identity]
            for field in ('body_sha256','socket_sha256'):row[field]=binding[field]
            if 'socket_curve'in row:row['socket_curve']=binding['socket_curve']
            row['MC_FP_hand_bind_policy']='MC_centered_4_4_2_v1; articulated palm after source wrist'
        pending[path]=encode(adapter)
    pending[registry_path]=encode(registry)
    files=[]
    # Resolve all target paths and stage/backup everything before mutation.
    for dst,payload in pending.items():
        need(dst.resolve().is_relative_to(ASSETS.resolve()),'Target escaped owned asset tree')
        rel=dst.relative_to(ASSETS);stage=out/'staged'/rel;stage.parent.mkdir(parents=True,exist_ok=True);stage.write_bytes(payload)
        old=ref(dst)if dst.exists()else None
        if old:
            backup=out/'previous'/rel;backup.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(dst,backup)
        files.append(dict(destination=str(dst),previous=old,staged=ref(stage),installed=a.install))
    if a.install:
        for row in files:
            dst=_project_path(Path(row['destination']));need((ref(dst)if dst.exists()else None)==row['previous'],'Target changed during batch')
        for row in files:
            dst=_project_path(Path(row['destination']));dst.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(row['staged']['path'],dst)
    save(out/'installation.json',dict(tool=ref(__file__),previous_audit=ref(audit_input),previous_audit_source_path=str(a.previous_audit.resolve()),conversions=conversions,
        files=files,checks=checks,installed=a.install,source_clips=12,FP_prop_bindings=4,original_socket_keys_unchanged=True,
        original_models_and_artist_projects_modified=False,camera_depth_modified=False,compiled=False,game_verified=False,
        complete_native_composition_verified=False,full_skill_acceptance=False))
    print(json.dumps(dict(runtime_clips=12,FP_props=4,installed=a.install,receipt=str(out/'installation.json'))))


if __name__=='__main__':main()
