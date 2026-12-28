"""Attach the actor-owned, named primary_weapon locator to admitted TP body poses.

Consumes immutable conditional primary samples; never runs or changes the native
decoder. Wrist-relative translation follows the MC forearm/proportions adapter.
This does not recover native live IK, aim/weapon layers or independent FP poses.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import shutil
import struct
import sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
import numpy as np
from scipy.spatial.transform import Rotation
import retarget_current_marksman_tp_candidate as body
from collect_named_melee_actions import ref,save
from decode_action_selectors import fnv
from trace_action_graph import typed
from trace_player import resource,u32


def checked(receipt):
    p=_project_path(Path(receipt['path']));body.require(ref(p)==receipt,'Input fingerprint differs: '+str(p));return p


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--body-receipt',type=Path,required=True)
    ap.add_argument('--raw',type=Path,required=True)
    ap.add_argument('--actor',type=Path,required=True)
    ap.add_argument('--base',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--install',action='store_true');a=ap.parse_args()
    out=a.out.resolve();out.mkdir(parents=True,exist_ok=False);(out/'runtime').mkdir()
    shutil.copy2(__file__,out/'export_native_body_sockets.executed.py')
    receipt=json.loads(a.body_receipt.read_bytes());assets=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
    version=receipt['source_version'];rows={};contracts=[]
    for domain in ('ground','airborne'):
        contract_path=assets/('guardian_'+domain+'_profiles.json')
        body.require(ref(contract_path) in receipt['installed'],'Unpinned body contract')
        contract=json.loads(contract_path.read_bytes());contracts.append(ref(contract_path))
        for batch_ref in contract['conversions']:
            batch=json.loads(checked(batch_ref).read_bytes())
            for row in batch['clips']:
                body.require(row['tag'] not in rows,'Repeated source clip');rows[row['tag']]=row
    extraction_files=list(a.raw.glob('extraction_*.json'));body.require(len(extraction_files)==1,'Ambiguous socket extraction')
    extraction=json.loads(extraction_files[0].read_bytes())
    source=next(r for r in extraction if r['hash']=='80C3ACBF')
    p=a.raw/'80C3ACBF.bin';raw=p.read_bytes()
    body.require(source['status']=='extracted' and source['class']=='80809B06' and source['source_version']==version
        and ref(p)['sha256']==source['sha256'],'Socket source differs')
    schema,origin=resource(raw,24);body.require(schema==0x8080819D,'Unexpected locator component')
    markers=typed(raw,origin+0xB8,48,0x808081A9)
    found=[o for o in markers if u32(raw,o+40)==int(fnv('primary_weapon'),16)]
    body.require(len(found)==1,'Missing or ambiguous primary_weapon marker')
    at=found[0];local=np.array(struct.unpack_from('<8f',raw,at));parent=u32(raw,at+36)
    body.require(abs(local[7]-1)<2e-5,'Unsupported locator scale')
    # The ownership is the current actor's explicit component row, not a nearby hash.
    actor_path=a.actor.resolve()
    actor_extractions=list(actor_path.parent.glob('extraction_*.json'));body.require(len(actor_extractions)==1,'Ambiguous actor extraction')
    actor_record=next(r for r in json.loads(actor_extractions[0].read_bytes()) if r['hash']=='80C304B0')
    body.require(actor_record['status']=='extracted' and actor_record['class']=='80809AD8' and actor_record['source_version']==version
        and actor_record['sha256']==ref(actor_path)['sha256'],'Actor source differs')
    actor=actor_path.read_bytes();owners=[o for o in typed(actor,8,12,0x80809ACD) if u32(actor,o)==0x80C3ACBF]
    body.require(len(owners)==1,'Body actor does not uniquely own locator component')
    evidence=dict(source_version=version,actor=ref(actor_path),actor_component_row=owners[0],component=ref(p),
        extraction=ref(extraction_files[0]),source_package=source['package'],source_patch=source['patch'],
        schema=f'{schema:08X}',marker_schema='808081A9',marker_stride=48,marker_offset=at,
        name='primary_weapon',name_hash=fnv('primary_weapon'),parent_node=parent,local_transform_xyzw_xyz_scale=local.tolist(),
        flags=u32(raw,at+32),source_scale_not_applied_within_float_tolerance=True,
        dictionary_binding='Exact FNV preimage and actor-owned named marker; not inferred from pose appearance.')
    save(out/'socket_source_evidence.json',evidence)
    model=json.loads(a.base.read_bytes());groups=body.target_groups(model)
    elbow=groups['rightArm__bend']['node'];origin=np.array(elbow['origin'],float)-[0,8,0]
    marker=dict(name='weapon',uuid=body.uid('native245048/body/primary_weapon'),origin=origin.tolist(),rotation=[0,0,0],children=[])
    elbow['children'].append(marker);groups['weapon']=dict(node=marker,parent='rightArm__bend')
    animations={z['name']:z for z in model['animations']};manifest=[];report=[];pairs=[]
    for runtime_ref in receipt['installed']:
        runtime_path=checked(runtime_ref)
        if runtime_path.parent.parent.name!='guardian_animations':continue
        relative=runtime_path.relative_to(assets/'guardian_animations').with_suffix('').as_posix()
        runtime=json.loads(runtime_path.read_bytes());tag=runtime['source_clip'];row=rows[tag]
        checked(row['source']);npz=checked(row['primary'])
        with np.load(npz) as z:
            poses=z['conditional_object_poses'].astype(float);times=z['times_source_frames'].astype(float)*20/30
            names={f'{int(h):08X}':i for i,h in enumerate(z['name_hashes'])}
            controls={int(t):i for i,t in enumerate(z['descriptor_output_targets'])}
            admitted=z['selected_primary_presence_scale_rotation_translation']
        wrist=names['EA6B9DDE'];body.require(names['EF4BAB19']==parent,'Named socket parent differs')
        body.require(admitted[:,[controls[wrist],controls[parent]]].all(),'Unaccepted socket/wrist owner')
        upper=np.array(runtime['tracks']['rightArm.rotation']);joint=np.array(runtime['tracks']['rightArm.joint_rotation'])
        body.require(np.array_equal(upper[:,0],times) and np.array_equal(joint[:,0],times),'Body/socket clocks differ')
        lower=Rotation.from_euler('xyz',upper[:,1:],degrees=True).as_matrix()@Rotation.from_euler('xyz',joint[:,1:],degrees=True).as_matrix()
        native=Rotation.from_quat(poses[:,parent,:4]).as_matrix()
        socket_position=poses[:,parent,4:7]+(native@local[4:7,None])[...,0]
        socket_rotation=native@Rotation.from_quat(local[:4]).as_matrix()
        rotation=lower.transpose(0,2,1)@body.C@socket_rotation@body.C.T
        offset=(lower.transpose(0,2,1)@((socket_position-poses[:,wrist,4:7])@body.C.T*16)[...,None])[...,0]
        tracks={'weapon.rotation':np.column_stack((times,body.angles(rotation)[0])).tolist(),
                'weapon.position':np.column_stack((times,offset)).tolist()}
        for values in tracks.values():body.require(np.isfinite(values).all(),'Invalid socket keys')
        name='native_245048_socket_'+runtime_path.stem
        data=dict(length_ticks=runtime['length_ticks'],rig='blockbench_local_v2',interpolation='linear',blend_in_ticks=0,blend_out_ticks=0,
            tracks=tracks,source_clip=tag,source_version=version,source_primary=row['primary'],body_runtime=runtime_ref,
            socket_evidence=ref(out/'socket_source_evidence.json'),target_view='tp',target_scope='native_named_weapon_locator_mc_wrist_relative',
            MC_arm_endpoint_pixels=12,MC_elbow_pixels=4,source_metres_to_offset_pixels=16,
            complete_native_composition=False,native_IK_recovered=False,game_verified=False)
        path=out/'runtime'/(name+'.json');save(path,data)
        socket_clip='body_sockets/'+name
        manifest.append(dict(body_clip=relative,socket_clip=socket_clip,body_sha256=runtime_ref['sha256'],socket_sha256=ref(path)['sha256']))
        pairs.append((path,assets/'guardian_animations'/(socket_clip+'.json')))
        animation=animations.get(runtime_path.stem);body.require(animation is not None,'Body animation missing from editable BB')
        socket_anim=body.blockbench_animation(name,data,groups)
        animation['animators'].update(socket_anim['animators'])
        report.append(dict(tag=tag,body=runtime_ref,primary=row['primary'],socket=ref(path),
            admitted_socket_control=controls[parent],admitted_wrist_control=controls[wrist],source_parent_hash='EF4BAB19',
            maximum_wrist_relative_offset_pixels=float(np.linalg.norm(offset,axis=1).max())))
    body.require(len(report)==receipt['ground']['original_primary_resources']+receipt['airborne']['original_primary_resources'],'Body receipt extent differs')
    bb=out/'guardian_native_body_with_weapon_locator.bbmodel';save(bb,model)
    contract=dict(schema=1,source_version=version,view='tp',policy='native_named_socket_at_MC_articulated_wrist',
        bindings=manifest,source_evidence=ref(out/'socket_source_evidence.json'),
        limitations=['Conditional primary only; native auxiliary/control layers and IK remain unresolved.',
            'MC 4+8 pixel arm proportions and wrist-relative locator adapter are explicit host adaptations.',
            'Native weapon grip/support/fingers and independent FP holding are separate; no live aim/fire/reload graph claim.'])
    contract_path=out/'guardian_body_sockets.json';save(contract_path,contract);pairs.append((contract_path,assets/'guardian_body_sockets.json'))
    for source_path,target in pairs:body.require(not target.exists() or ref(target)['sha256']==ref(source_path)['sha256'],'Refuse modified production file '+str(target))
    installed=[]
    if a.install:
        for source_path,target in pairs:
            target.parent.mkdir(parents=True,exist_ok=True)
            if not target.exists():shutil.copy2(source_path,target)
            installed.append(ref(target))
    save(out/'output_index.json',dict(status='native_TP_weapon_locator_converted_and_source_wired' if a.install else 'native_TP_weapon_locator_converted',
        tool=ref(__file__),body_receipt=ref(a.body_receipt),base=ref(a.base),source_evidence=ref(out/'socket_source_evidence.json'),
        contracts=contracts,clips=report,contract=ref(contract_path),installed=installed,blockbench=ref(bb),
        animations=len(model['animations']),compiled=False,packaged=False,game_verified=False,multiplayer_verified=False,
        native_holding_complete=False,independent_FP_changed=False,source_VM_executed=False))
    print(json.dumps(dict(sockets=len(report),installed=len(installed),animations=len(model['animations']),blockbench=str(bb))))


if __name__=='__main__':main()
