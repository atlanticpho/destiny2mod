"""Repair only derived upper-body FK tracks using retained native pose samples.

Creates a separate BB copy. Original rigs, source animations and native samples
are read-only. --install updates matching generated runtime resources with backups.
No game/BB process, decoder, compile, JAR or deployment is run.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import json
import shutil
import sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
import numpy as np
import retarget_current_marksman_tp_candidate as body
import upper_body_target as upper
from collect_named_melee_actions import ref,save


def inputs():
    records=[]
    for batch in ('melee_source_batch_20261011/converted_run1','super_action_batch_20261011/converted_run2'):
        for r in json.loads((EV/batch/'output_index.json').read_bytes())['clips']:
            clip=json.loads(_project_path(Path(r['runtime']['path'])).read_bytes())
            # Older conversion metadata said "body" even for nine sparse tracks.
            # Inspect the actual channels instead of trusting that stale label.
            if all(k in clip['tracks'] for k in upper.REQUIRED) and not any(k.startswith(('leftLeg.','rightLeg.')) for k in clip['tracks']):
                records.append(dict(name=r['name'],runtime=_project_path(Path(r['runtime']['path'])),primary=_project_path(Path(r['primary']['path']))))
    snare=EV/'source_authoring/snare_conditional_primary_20261011/primary'
    for tag in ('80A8A80A','80A8A8D8'):
        name='native_245048_snare_'+tag[-4:].lower()
        records.append(dict(name=name,runtime=EV/'batch_casts_20261011/run2/runtime'/(name+'.json'),
            primary=snare/(tag+'.shared_prefix_primary_conditional.npz')))
    ball=EV/'batch_next/ball_lightning/run3'
    records.append(dict(name='native_245048_ball_lightning_a926',runtime=ball/'runtime/native_245048_ball_lightning_a926.json',
        primary=ball/'80A8A926.shared_prefix_primary_conditional.npz'))
    return records


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--base',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--view-audit',type=Path,required=True)
    ap.add_argument('--install',action='store_true')
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    (out/'runtime').mkdir()
    base=json.loads(a.base.read_bytes());model=copy.deepcopy(base);groups=body.target_groups(base)
    bones,=json.loads((EV/'player_structure.json').read_bytes())['skeletons'];bones=bones['bones']
    bind=np.array([b['object_rotation_xyzw']+b['object_translation_scale'] for b in bones],float)
    ids={role:{b['name_hash']:b['index'] for b in bones}[h] for role,h in body.ROLE_HASHES.items()}
    view=json.loads(a.view_audit.read_bytes());by_tag={r['body_actor']['candidates'][0]['clip']:r for r in view['skills']}
    prepared=[];index=[];updated_indices=set()
    for item in inputs():
        name=item['name'];old=json.loads(item['runtime'].read_bytes());data=np.load(item['primary'])
        body.require(not any(k in old['tracks'] for k in upper.DERIVED),'Already repaired input '+name)
        poses=data['conditional_object_poses'].astype(float);times=data['times_source_frames'].astype(float)*20/30
        body.require(np.array_equal(data['name_hashes'],np.array([int(b['name_hash'],16) for b in bones],dtype='<u4')),'Source node order differs')
        if 'source_bind' in data:body.require(np.array_equal(data['source_bind'],bind),'Source bind differs')
        all_tracks,_=body.retarget_body(poses,bind,ids,times)
        for k,v in old['tracks'].items():
            body.require(np.allclose(v,all_tracks[k],atol=2e-6,rtol=0),'Original owner tracks no longer reproduce '+name+'/'+k)
        new=copy.deepcopy(old)
        new['tracks']=upper.compose(all_tracks,old['tracks'])
        # Keep every previously exported source-derived key bit-for-bit.
        new['tracks'].update(old['tracks'])
        new['target_scope']='upper_body'
        new['upper_body_reference_adapter']=upper.contract(old['tracks'])
        new['upper_body_geometry']=upper.geometry_report(new['tracks'])
        new['repair_inputs']=dict(original_runtime=ref(item['runtime']),native_primary=ref(item['primary']),
            view_audit=ref(a.view_audit),converter=ref(__file__),reference_adapter=ref(_project_path(Path(upper.__file__))))
        new['source_coverage']['target_derived_tracks']=list(upper.DERIVED)
        for k in ('tracks','target_track_keys'):
            if k in new['source_coverage']:new['source_coverage'][k]=list(new['tracks'])
        if 'excluded_target_track_keys' in new['source_coverage']:
            new['source_coverage']['excluded_target_track_keys']=[k for k in new['source_coverage']['excluded_target_track_keys'] if k not in upper.DERIVED]
        if old['source_clip'] in by_tag:
            native=by_tag[old['source_clip']]
            new['perspective_evidence']=dict(action_key=native['action_key'],body_owner='80C304B0',
                FP_owner=view['FP_ownership']['entity'],distinct_FP_clips=[c['clip'] for c in native['inventory_FP']['candidates']],
                static_routes_confirmed=True,exclusive_live_TP_view_consumer_verified=False)
        if old['source_clip']=='80A8AD81':
            new['source_scope_warning']='49-channel accepted prefix is incomplete decoding, not proof of native upper-body-only intent.'
        body.validate_runtime_shape(new)
        matches=[i for i,z in enumerate(base['animations']) if z['name']==name]
        body.require(len(matches)==1,'BB action missing/ambiguous '+name);i,=matches
        body.require(base['animations'][i]==body.blockbench_animation(name,old,groups),'Existing BB action edited; preserve it and use another base '+name)
        model['animations'][i]=body.blockbench_animation(name,new,groups);updated_indices.add(i)
        dest=out/'runtime'/(name+'.json');save(dest,new)
        production=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations'/(name+'.json'))
        if a.install:
            body.require(production.exists() and ref(production)['sha256']==ref(item['runtime'])['sha256'],'Production action was edited; do not overwrite '+name)
        prepared.append((dest,production))
        index.append(dict(name=name,source_clip=old['source_clip'],old_runtime=ref(item['runtime']),primary=ref(item['primary']),runtime=ref(dest),
            original_source_owner_tracks=len(old['tracks']),derived_target_tracks=len(upper.DERIVED),geometry=new['upper_body_geometry'],
            original_source_tracks_unchanged=True,lower_body_tracks_added=0))
    body.require(len(index)==12,'Expected 12 converted partial-body outputs')
    body.require(all(model[k]==base[k] for k in base if k!='animations'),'Model/rig changed')
    body.require(all(z==model['animations'][i] for i,z in enumerate(base['animations']) if i not in updated_indices),'Unrelated/approved animation changed')
    bb=out/'guardian_skill_release_batch.bbmodel';save(bb,model)
    installs=[]
    if a.install:
        backup=out/'runtime_backups';backup.mkdir()
        for new,production in prepared:
            old=backup/production.name;shutil.copy2(production,old);shutil.copy2(new,production)
            installs.append(dict(destination=str(production),backup=ref(old),installed=ref(production)))
    save(out/'repair_record.json',dict(status='upper_body_reference_FK_repaired',base=ref(a.base),blockbench=ref(bb),
        converter=ref(__file__),reference_adapter=ref(_project_path(Path(upper.__file__))),view_audit=ref(a.view_audit),
        clips=index,installs=installs,BB_animations_total=len(model['animations']),BB_animations_changed_in_new_copy=len(index),
        BB_animations_preserved=len(base['animations'])-len(index),original_model_rig_and_BB_unchanged=True,
        only_actual_animated_source_owners_count_as_source_coverage=True,MC_held_pose_used=False,
        geometry_check='All baked keys: target chest and parallel head/arm pivots share the same pelvis/chest FK, including frame zero.',
        limits=['Source conditional C8 is retained as a reference input, not a recovered complete native weapon/locomotion base.',
            'MC target cannot express every source clavicle/spine/wrist/finger/twist detail.',
            'Independent FP resources are extracted/linked but not decoded or retargeted in this repair.',
            'A80A remains a candidate; AD81 remains partial-prefix decoding.'],
        compiled=False,packaged=False,game_executed=False,Blockbench_executed=False,deployed=False))
    print(json.dumps(dict(repaired=len(index),runtime_resources_updated=len(installs),blockbench=str(bb))))


if __name__=='__main__':main()
