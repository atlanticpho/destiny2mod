"""Bind only the four admitted Maul request poses to their original socket curves.

The existing MC palm/grip host is retained. This recovers the authored locator
motion, not the still unknown native held-factory selection or damage markers.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import hashlib
import json
import struct
from pathlib import Path
import export_native_skill_sockets as sockets

ROOT = sockets.ROOT
RES = _project_path(ROOT/'src/main/resources/assets/destiny2mod')
CONTRACT = RES/'guardian_skill_meshes.json'
REQUESTS = {'8EAC5CAB':182, '7843564F':183, 'D8D0835E':184, '73AC484E':185}


def sha(raw):
    return hashlib.sha256(raw).hexdigest()


def make():
    np, Rotation, body = sockets.np, sockets.Rotation, sockets.body
    raw = (sockets.EV/'native_body_socket_20261012/raw/80C3ACBF.bin').read_bytes()
    _, origin = sockets.resource(raw, 24)
    rows = sockets.typed(raw, origin+0xB8, 48, 0x808081A9)
    at, = [o for o in rows if sockets.u32(raw,o+40)==int(sockets.fnv('primary_weapon'),16)]
    local = np.array(struct.unpack_from('<8f',raw,at))
    parent = sockets.u32(raw,at+36)
    assert parent==24 and abs(local[7]-1)<2e-5
    registry = json.loads((_project_path(ROOT/'src/main/resources/data/destiny2mod/guardian_native_sequence_actions.json')).read_bytes())
    contract = json.loads(CONTRACT.read_bytes())
    donor, = [r for r in contract['bindings'] if r['body_clip']=='native_245048_priority_action_334f4a72_aaf7' and r['view']=='tp']
    evidence = json.loads((RES/donor['socket_curve'].split(':')[1]).read_bytes())['locator_evidence']
    assert sockets.ref(sockets.checked(evidence))==evidence
    assets, bindings = {}, []
    for key, action in REQUESTS.items():
        entry, = [r for r in registry['actions'] if r['action']==action and r['source_key']==key]
        p = RES/'guardian_animations'/(entry['clip']+'.json')
        body_raw = p.read_bytes(); r = json.loads(body_raw)
        assert sha(body_raw)==entry['source_runtime_sha256'] and r['inventory_hash']==2747500760
        c = json.loads(sockets.checked(r['source_contract']).read_bytes())
        primary = r.get('repair_inputs',{}).get('native_primary',c.get('primary'))
        data = np.load(sockets.checked(primary))
        poses = data['conditional_object_poses'].astype(float)
        times = data['times_source_frames'].astype(float)*20/30
        names = {f'{int(h):08X}':i for i,h in enumerate(data['name_hashes'])}
        assert names['EA6B9DDE']==22 and names['EF4BAB19']==parent and poses.shape[1:]==(72,8)
        controls={int(t):i for i,t in enumerate(data['descriptor_output_targets'])}
        assert data['selected_primary_presence_scale_rotation_translation'][:,[controls[22],controls[parent]]].all()
        upper=np.array(r['tracks']['rightArm.rotation']);joint=np.array(r['tracks']['rightArm.joint_rotation'])
        assert np.allclose(upper[:,0],times,atol=1e-7,rtol=0) and np.allclose(joint[:,0],times,atol=1e-7,rtol=0)
        lower=Rotation.from_euler('xyz',upper[:,1:],degrees=True).as_matrix()@Rotation.from_euler('xyz',joint[:,1:],degrees=True).as_matrix()
        native=Rotation.from_quat(poses[:,parent,:4]).as_matrix()
        position=poses[:,parent,4:7]+(native@local[4:7,None])[...,0]
        rotation=native@Rotation.from_quat(local[:4]).as_matrix()
        relative_r=lower.transpose(0,2,1)@body.C@rotation@body.C.T
        relative_p=(lower.transpose(0,2,1)@((position-poses[:,22,4:7])@body.C.T)[...,None])[...,0]
        assert np.abs(lower@relative_r-body.C@rotation@body.C.T).max()<1e-6
        assert np.abs((lower@relative_p[...,None])[...,0]-(position-poses[:,22,4:7])@body.C.T).max()<1e-6
        q=Rotation.from_matrix(relative_r).as_quat()
        for i in range(1,len(q)):
            if np.dot(q[i-1],q[i])<0:q[i]*=-1
        frames=np.column_stack((times,relative_p,q))
        assert np.isfinite(frames).all() and abs(times[-1]-entry['duration_ticks'])<1.01
        name=entry['clip']+'_primary_weapon.json';target=RES/'guardian_skill_sockets'/name
        doc=dict(schema=1,space='MC_wrist_relative_blocks',source_end_ticks=float(times[-1]),frames=frames.tolist(),
            source_version=r['source_version'],target_view='tp',body_clip=entry['clip'],body_resource=sockets.ref(p),
            source_primary=primary,locator='primary_weapon',locator_evidence=evidence,hand='right',
            MC_arm_segments_pixels=[4,8],position_units='source lengths converted by NativeSkillMetric',
            runtime_length_contract=dict(storage='source_wrist_relative_lengths',reader='NativeSkillMeshAssets.curve',
                conversion='NativeSkillMetric.blocks(source_offset)',MC_articulated_wrist_not_scaled=True),
            basis_source_to_MC=body.C.tolist(),native_mesh_attachment_confirmed=False,native_IK_recovered=False,
            complete_native_composition=False,game_verified=False)
        payload=(json.dumps(doc,indent=2,ensure_ascii=False)+'\n').encode('utf8')
        row=copy.deepcopy(donor)
        row.update(body_clip=entry['clip'],body_sha256=sha(body_raw),action=action,
            socket_curve='destiny2mod:guardian_skill_sockets/'+name,socket_sha256=sha(payload),
            visible_end_ticks=float(times[-1]),MC_assignment='Original matching attack locator rotation and existing MC palm/grip host; native factory and visibility timing unresolved.')
        row['source_evidence']['socket']=dict(path=str(target),bytes=len(payload),sha256=sha(payload))
        assets[target]=payload;bindings.append(row)
    return assets,bindings


def main():
    ap=argparse.ArgumentParser();ap.add_argument('--install',action='store_true');args=ap.parse_args()
    assets,bindings=make();raw=CONTRACT.read_bytes();doc=json.loads(raw)
    old=[r for r in doc['bindings'] if r.get('action') not in REQUESTS.values()]
    existing=[r for r in doc['bindings'] if r.get('action') in REQUESTS.values()]
    if not existing:
        assert args.install,'Four attack socket bindings not installed'
        backup=_project_path(ROOT/'build/solar-maul-attacks-20261018/mesh-bindings-before-requested-actions.json')
        if backup.exists():assert backup.read_bytes()==raw
        else:backup.write_bytes(raw)
        # Append without reserializing any previous binding, including user edits.
        text=raw.decode('utf8');nl='\r\n' if '\r\n' in text else '\n'
        marker=nl+'  ],'+nl+'  "limitations": '
        assert text.count(marker)==1
        added=(','+nl).join(nl.join('    '+line for line in json.dumps(r,indent=2,ensure_ascii=False).splitlines()) for r in bindings)
        text=text.replace(marker,','+nl+added+marker,1)
        CONTRACT.write_bytes(text.encode('utf8'))
    current=json.loads(CONTRACT.read_bytes())
    assert [r for r in current['bindings'] if r.get('action') not in REQUESTS.values()]==old
    assert [r for r in current['bindings'] if r.get('action') in REQUESTS.values()]==bindings
    for target,payload in assets.items():
        if target.exists():assert target.read_bytes()==payload
        else:
            assert args.install,('Missing attack socket',target)
            target.write_bytes(payload)
    print(json.dumps(dict(development_binding_check=True,attack_sockets=4,source_locator_motion=True,
        original_native_factory_claimed=False,accepted_actions_changed=False,user_visual_acceptance=False)))


if __name__=='__main__':main()
