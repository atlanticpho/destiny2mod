"""Record bounded FP attachment findings and an explicitly MC-only hand adapter.

No marker, body contact or decoded weapon tail is promoted to a verified native
skill-prop attachment.  Does not edit runtime assets, exporters or accepted BB.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/p)) for p in ('tools/destiny_skill_assets/latest','tools/weapon_pipeline','build/weapon-tools/python')]
import numpy as np
from scipy.spatial.transform import Rotation as R
from trace_player import array, resource
from trace_action_graph import typed


def ref(path):
    path=_project_path(Path(path)).resolve(); b=path.read_bytes()
    return dict(path=str(path),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--research',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    a=ap.parse_args(); out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    ev=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
    raw=ev/'native_melee_fp_20261012/raw'
    mesh=ev/'remaining_actions_mesh_20261012/mesh/props_run3/raw'
    db=sqlite3.connect(f'file:{ev / "package_index.sqlite3"}?mode=ro',uri=True)
    actor_rows=[]
    for tag, folder in [('80C34923',raw),('80CEC971',mesh),('80C38BC4',mesh)]:
        path=folder/(tag+'.bin'); b=path.read_bytes();components=[]
        for o in typed(b,8,12,0x80809ACD):
            child=f'{struct.unpack_from("<I",b,o)[0]:08X}';p=folder/(child+'.bin')
            data=p.read_bytes(); t=resource(data,24)
            components.append(dict(actor_component_offset=o,tag=child,source=ref(p),
                                   payload_type=f'{t[0]:08X}',payload_offset=t[1]))
        actor_rows.append(dict(actor=tag,source=ref(path),components=components,
            owns_control_rig=any(r['payload_type']=='80808B5F' for r in components),
            owns_action_component=any(r['payload_type']=='808025F8' for r in components),
            owns_named_locator=any(r['payload_type']=='8080819D' for r in components)))
    actions=raw/'80C3E65E.bin';b=actions.read_bytes();rp=resource(b,24)[1];fields=[]
    for i in range(33):
        o=rp+0xA8+i*4; tag=struct.unpack_from('<I',b,o)[0]
        if tag in (0,0xffffffff,0x811c9dc5):continue
        meta=db.execute('select class,size from entries where hash=?',(tag,)).fetchall()
        if len(meta)!=1:raise ValueError('Ambiguous action owner field')
        fields.append(dict(index=i,offset=o,tag=f'{tag:08X}',package_type=f'{meta[0][0]:08X}',bytes=meta[0][1]))
    index=ev/'native_melee_fp_20261012/reference_index.json';owned=json.loads(index.read_bytes())
    routes=[r for r in owned['routes'] if r['candidate']['clip'] in ('80A8A5B3','80A8A5B6')]
    bank=raw/'80C3E647.bin'; bank_data=bank.read_bytes()
    selectors=raw/'80C3E653.bin';selector_data=selectors.read_bytes()
    route_rows=[]
    for route in routes:
        c=route['candidate'];s=route['fp_selector']
        route_rows.append(dict(route=route,
            bank_descriptor_raw48_hex=bank_data[c['bank_offset']:c['bank_offset']+48].hex(),
            selector_candidate_raw48_hex=selector_data[c['offset']:c['offset']+48].hex(),
            source_selected_candidates=len(s['candidates']),
            boundary='Exactly one explicit primary candidate in this selected record; this does not rule out externally dispatched events or procedural attachment.'))
    full=json.loads((a.research/'decoded_full_run1/result.json').read_bytes())
    E=np.array([[0,-1,0],[0,0,1],[-1,0,0]],float)
    C=np.array([[0,1,0],[0,0,-1],[-1,0,0]],float)
    candidates=[]
    for group in full['groups']:
        for clip in group['clips']:
            data=np.load(clip['result']['path']);bind=data['source_bind']
            hand,contact,tail=22,24,72
            bh=R.from_quat(bind[hand,:4]);bc=R.from_quat(bind[contact,:4]);bt=R.from_quat(bind[tail,:4])
            relative=bh.inv()*bc
            hp=data['conditional_object_poses'][:,hand,:4]
            cp=data['conditional_object_poses'][:,contact,:4]
            source_adapter=R.from_quat(hp)*relative
            mc_adapter=R.from_matrix(E@source_adapter.as_matrix()@C.T)
            candidates.append(dict(clip=clip['tag'],source=clip['source'],decoded_source=clip['result'],
                rig=group['rig'],skeleton=group['skeleton'],
                hand=dict(node=hand,name_hash=f'{data["name_hashes"][hand]:08X}',bind_xyzw_xyz_scale=bind[hand].tolist()),
                contact=dict(node=contact,name_hash=f'{data["name_hashes"][contact]:08X}',bind_xyzw_xyz_scale=bind[contact].tolist()),
                weapon_tail_root=dict(node=tail,name_hash=f'{data["name_hashes"][tail]:08X}',bind_xyzw_xyz_scale=bind[tail].tolist()),
                bind_hand_to_contact_rotation_xyzw=relative.as_quat().tolist(),
                bind_contact_to_tail_rotation_xyzw=(bc.inv()*bt).as_quat().tolist(),
                bind_hand_to_contact_translation_hand_local=(bh.inv().apply(bind[contact,4:7]-bind[hand,4:7])).tolist(),
                source_times_frames=data['times_source_frames'].tolist(),
                source_object_hand_rotation_xyzw=hp.tolist(),
                source_object_contact_rotation_xyzw=cp.tolist(),
                mc_camera_basis_hand_adapter_rotation_xyzw=mc_adapter.as_quat().tolist(),
                hand_motion_max_degrees=float(np.rad2deg((R.from_quat(hp)[0].inv()*R.from_quat(hp)).magnitude()).max()),
                contact_motion_max_degrees=float(np.rad2deg((R.from_quat(cp)[0].inv()*R.from_quat(cp)).magnitude()).max()),
                native_prop_attachment_verified=False,native_independent_prop_spin_decoded=False,
                native_game_camera_composition_verified=False,parameter_origin='MC_adapter',
                rotation_formula='E * R_hand_source(t) * R_hand_bind^T * R_contact_bind * C^T',
                use_boundary='An explicit MC hand-following adapter. Source bind relation is evidence; using it for skill prop is an adaptation, not a recovered native attachment.'))
    report=dict(source_version=owned['source_version'],tool=ref(__file__),
        actor_ownership=actor_rows,fp_action_owner=ref(actions),fp_action_owner_tag_fields=fields,
        bank=ref(bank),selectors=ref(selectors),exact_b3_b6_routes=route_rows,
        decoded_tail_report=ref(a.research/'decoded_full_run1/result.json'),
        bounded_findings=[
            'The generic FP actor owns no 819D locator component. The previous primary_weapon marker belongs to the TP body actor.',
            'The exact B3/B6 selector records each reference one primary clip. No second layer is encoded in those selected records.',
            'Both skill prop entities own static locator components, but neither owns an 8B5F control rig or 25F8 action component.',
            'Knife mesh has one C410084A root bone. Equal name to FP weapon-tail root is not proof of a skill-held attachment.',
            'All four fully decoded real-rig weapon tails have constant local quaternion and translation. They do not provide missing independent spin.',
            'A procedural sequence/event could still attach or rotate a prop; this bounded audit does not decode that path.'],
        source_to_mc_camera_basis_E=E.tolist(),source_to_runtime_mesh_basis_C=C.tolist(),
        mc_hand_adapter_candidates=candidates,
        missing=['Native skill prop held locator selection','Native mesh-to-hand static orientation','Any procedural/event independent spin'],
        integrated=False,game_verified=False)
    (out/'result.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(path=str(out/'result.json'),candidates=len(candidates))))


if __name__=='__main__':main()
