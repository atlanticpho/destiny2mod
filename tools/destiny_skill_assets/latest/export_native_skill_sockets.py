"""Derive skill socket curves from admitted source poses without resampling.

The actor-owned named locator is evidence for its transform, not evidence that
a particular mesh belongs there. Mesh/attachment/visibility bindings stay separate.
Original body resources, rigs, animations and BB projects are read-only.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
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

EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
PROP_NAMES={
    'Shield Throw','Weighted Throwing Knife','Knife Trick','Throwing Hammer',
    'Hammer of Sol','Burning Maul','Sentinel Shield','Twilight Arsenal',
    'Blade Barrage','Spectral Blades','Arc Staff','Gathering Storm',"Storm's Edge",
    'Silence and Squall',"Winter's Wrath",'Golden Gun: Deadshot','Golden Gun: Marksman',
    'Shadowshot: Deadfall','Shadowshot: Moebius Quiver','Daybreak','Well of Radiance',
}
LOCATORS={'primary_weapon':('right','EA6B9DDE','EF4BAB19'),
          'secondary_weapon':('left','67CB838C',None),
          'right_hand':('right','EA6B9DDE','EA6B9DDE'),
          'left_hand':('left','67CB838C','67CB838C')}


def checked(r):
    p=_project_path(Path(r['path']));body.require(ref(p)==r,'Input fingerprint differs: '+str(p));return p


def extracted(p,expected_schema,version):
    receipts=list(p.parent.glob('extraction_*.json'));body.require(len(receipts)==1,'Ambiguous extraction receipt')
    entries=json.loads(receipts[0].read_text('utf-8-sig'));row,=[r for r in entries if r['hash']==p.stem]
    body.require(row['status']=='extracted'and row['class']==expected_schema and row['source_version']==version
        and row['sha256']==ref(p)['sha256'],'Source resource does not match extraction')
    return dict(resource=ref(p),receipt=ref(receipts[0]),package=row['package'],patch=row['patch'],source_version=version)


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--actor',type=Path,default=EV/'priority_actions_20261012/owned_run1/raw/80C304B0.bin')
    ap.add_argument('--locator',type=Path,default=EV/'native_body_socket_20261012/raw/80C3ACBF.bin')
    ap.add_argument('--body-dir',type=Path,default=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations'))
    ap.add_argument('--include-all',action='store_true',help='Research only; default keeps requested skill-prop families.')
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False);(out/'curves').mkdir()
    lock=json.loads((EV/'source_lock_extended.json').read_bytes());version=lock['exe_version']
    actor_receipt=extracted(a.actor,'80809AD8',version);locator_receipt=extracted(a.locator,'80809B06',version)
    actor=a.actor.read_bytes();owned=[o for o in typed(actor,8,12,0x80809ACD)if u32(actor,o)==int(a.locator.stem,16)]
    body.require(len(owned)==1,'Actor does not uniquely own locator component')
    raw=a.locator.read_bytes();schema,origin=resource(raw,24);body.require(schema==0x8080819D,'Locator component schema differs')
    marker_rows=typed(raw,origin+0xB8,48,0x808081A9);markers={}
    for name,(hand,wrist,parent_hash)in LOCATORS.items():
        found=[o for o in marker_rows if u32(raw,o+40)==int(fnv(name),16)]
        body.require(len(found)==1,'Named locator ambiguous: '+name);at=found[0];local=np.array(struct.unpack_from('<8f',raw,at))
        body.require(abs(local[7]-1)<2e-5,'Animated/scaled locator unsupported')
        markers[name]=dict(hand=hand,wrist_hash=wrist,parent_hash=parent_hash,parent_node=u32(raw,at+36),offset=at,
            raw48_hex=raw[at:at+48].hex(),local_xyzw_xyz_scale=local.tolist(),name_hash=fnv(name))
    evidence=out/'locator_source_evidence.json';save(evidence,dict(source_version=version,actor=actor_receipt,
        actor_component_offset=owned[0],locator_component=locator_receipt,markers=markers,
        meaning='Exact actor ownership/named-locator transform; no skill mesh attachment or visibility inferred.'))
    catalogue=json.loads((EV/'coverage.json').read_bytes());wanted={r['inventory_hash']for r in catalogue if r['name']in PROP_NAMES}
    sequence=json.loads((_project_path(ROOT/'src/main/resources/data/destiny2mod/guardian_native_sequence_actions.json')).read_bytes())
    wanted_clips={act['clip']for act in sequence['actions']if any(b['inventory_hash']in wanted and b['action']==act['action']for b in sequence['bindings'])}
    converted=[];gaps=[]
    for p in sorted(a.body_dir.glob('native_*.json')):
        r=json.loads(p.read_bytes())
        if not a.include_all and r.get('inventory_hash')not in wanted and p.stem not in wanted_clips:continue
        try:
            if 'source_contract' in r:
                contract=checked(r['source_contract']);c=json.loads(contract.read_bytes());primary=r.get('repair_inputs',{}).get('native_primary',c.get('primary'))
            else:primary=r.get('repair_inputs',{}).get('native_primary')
            body.require(primary is not None,'No fingerprinted source primary pose')
            data=np.load(checked(primary));poses=data['conditional_object_poses'].astype(float)
            times=data['times_source_frames'].astype(float)*20/30
            names={f'{int(h):08X}':i for i,h in enumerate(data['name_hashes'])}
            controls={int(t):i for i,t in enumerate(data['descriptor_output_targets'])}
            accepted=data['selected_primary_presence_scale_rotation_translation']
            body.require(r['source_version']==version and poses.shape[1:]==(72,8),'Unexpected source version/rig')
            for name,m in markers.items():
                try:
                    wrist=names[m['wrist_hash']];parent=m['parent_node']
                    if m['parent_hash']is not None:body.require(names[m['parent_hash']]==parent,'Named parent differs')
                    body.require(accepted[:,[controls[wrist],controls[parent]]].all(),'Wrist/contact control absent in accepted source lanes')
                    part=m['hand']+'Arm';upper=np.array(r['tracks'][part+'.rotation']);joint=np.array(r['tracks'][part+'.joint_rotation'])
                    body.require(np.allclose(upper[:,0],times,atol=1e-7,rtol=0)and np.allclose(joint[:,0],times,atol=1e-7,rtol=0),'Body/socket clocks differ')
                    lower=Rotation.from_euler('xyz',upper[:,1:],degrees=True).as_matrix()@Rotation.from_euler('xyz',joint[:,1:],degrees=True).as_matrix()
                    local=np.array(m['local_xyzw_xyz_scale']);native=Rotation.from_quat(poses[:,parent,:4]).as_matrix()
                    position=poses[:,parent,4:7]+(native@local[4:7,None])[...,0]
                    rotation=native@Rotation.from_quat(local[:4]).as_matrix()
                    relative_r=lower.transpose(0,2,1)@body.C@rotation@body.C.T
                    relative_p=(lower.transpose(0,2,1)@((position-poses[:,wrist,4:7])@body.C.T)[...,None])[...,0]
                    # This checks the transform equation once, not the native pose again.
                    err_r=float(np.abs(lower@relative_r-body.C@rotation@body.C.T).max())
                    err_p=float(np.abs((lower@relative_p[...,None])[...,0]-(position-poses[:,wrist,4:7])@body.C.T).max())
                    body.require(max(err_r,err_p)<1e-6,'Socket transform reconstruction error')
                    q=Rotation.from_matrix(relative_r).as_quat()
                    for i in range(1,len(q)):
                        if np.dot(q[i-1],q[i])<0:q[i]*=-1
                    frames=np.column_stack((times,relative_p,q));body.require(np.isfinite(frames).all(),'Nonfinite socket curve')
                    target=out/'curves'/(p.stem+'_'+name+'.json')
                    doc=dict(schema=1,space='MC_wrist_relative_blocks',source_end_ticks=float(times[-1]),frames=frames.tolist(),
                        source_version=version,target_view='tp',body_clip=p.stem,body_resource=ref(p),source_primary=primary,
                        locator=name,locator_evidence=ref(evidence),hand=m['hand'],MC_arm_segments_pixels=[4,8],
                        position_units='source lengths under legacy MC_wrist_relative_blocks storage; converted by runtime NativeSkillMetric',
                        runtime_length_contract=dict(storage='source_wrist_relative_lengths',reader='NativeSkillMeshAssets.curve',conversion='NativeSkillMetric.blocks(source_offset)',MC_articulated_wrist_not_scaled=True),
                        basis_source_to_MC=body.C.tolist(),native_mesh_attachment_confirmed=False,
                        native_IK_recovered=False,complete_native_composition=False,game_verified=False)
                    save(target,doc);converted.append(dict(body_clip=p.stem,body=ref(p),hand=m['hand'],locator=name,curve=ref(target),
                        source_primary=primary,source_contact_parent_node=parent,wrist_node=wrist,
                        max_matrix_error=err_r,max_position_error=err_p,mesh_binding_confirmed=False))
                except Exception as e:gaps.append(dict(body_clip=p.stem,locator=name,error=repr(e)))
        except Exception as e:gaps.append(dict(body_clip=p.stem,error=repr(e)))
    save(out/'socket_index.json',dict(tool=ref(__file__),source_version=version,source_lock=ref(EV/'source_lock_extended.json'),
        locator_evidence=ref(evidence),curves=converted,gaps=gaps,installed=False,mesh_bindings=0,
        compiled=False,packaged=False,game_verified=False,multiplayer_verified=False))
    print(json.dumps(dict(body_clips=len({r['body_clip']for r in converted}),curves=len(converted),gaps=len(gaps),index=str(out/'socket_index.json'))))


if __name__=='__main__':main()
