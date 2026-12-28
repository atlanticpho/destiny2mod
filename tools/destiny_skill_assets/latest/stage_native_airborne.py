"""Stage admitted airborne body poses and exact static action selections.

No original decoder is rerun. Source phases stay separate; the client owns the
explicit MC timing adapter. No clip or existing contract may be overwritten.
"""
import argparse
import json
import shutil
import sys
from pathlib import Path

ROOT=Path(__file__).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(ROOT/'tools/destiny_skill_assets/latest'),str(ROOT/'tools/weapon_pipeline')]
import numpy as np
import current_control_codec as decoder
from collect_named_melee_actions import ref,save
from retarget_current_marksman_tp_candidate import require,validate_runtime_shape


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--conversion',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True);ap.add_argument('--install',action='store_true');a=ap.parse_args()
    report=json.loads(a.conversion.read_bytes());require(report['source_domain']=='airborne','Wrong conversion domain')
    index_path=Path(report['input_index']['path']);require(ref(index_path)==report['input_index'],'Index differs')
    index=json.loads(index_path.read_bytes());refs_path=Path(index['references']['path']);require(ref(refs_path)==index['references'],'References differ')
    refs=json.loads(refs_path.read_bytes());out=a.out.resolve();out.mkdir(parents=True,exist_ok=False);(out/'runtime').mkdir()
    shutil.copy2(__file__,out/'stage_native_airborne.executed.py');ready={};audit=[]
    for row in report['clips']:
        source=Path(row['source']['path']);require(ref(source)==row['source'],'Source SHA differs')
        clip=decoder.parse_clip(source.read_bytes());authored=np.zeros((3,clip['channel_span']),bool)
        for codec in clip['codecs']:
            for lane,channels in zip(authored,codec['maps']):lane[channels]=True
        pp=Path(row['primary']['path']);require(ref(pp)==row['primary'],'Primary SHA differs')
        with np.load(pp) as data:accepted=data['selected_primary_presence_scale_rotation_translation'].copy()
        require(accepted.shape==authored.shape and not (accepted&~authored).any(),'Accepted outside authored maps')
        groups=row['source_group_raw8_hex']==row['target_group_raw8_hex'];body=all(all(x['lanes']) for x in row['source_roles'].values())
        audit.append(dict(tag=row['tag'],groups_match=groups,all_mc_body_role_lanes_accepted=body,
            authored_counts=authored.sum(axis=1).tolist(),accepted_counts=accepted.sum(axis=1).tolist(),
            unauthored_channels=np.flatnonzero(~authored.any(axis=0)).tolist(),
            authored_but_unaccepted_channels=[np.flatnonzero(x&~y).tolist() for x,y in zip(authored,accepted)]))
        if not groups or not body:continue
        runtime=Path(row['runtime']['path']);require(ref(runtime)==row['runtime'],'Runtime SHA differs')
        validate_runtime_shape(json.loads(runtime.read_bytes()),max_length_ticks=1200)
        shutil.copy2(runtime,out/'runtime'/runtime.name)
        ready[row['tag']]=dict(clip='airborne/'+runtime.stem,source_end_ticks=(row['source_frames']-1)*20/30,
            source_loop_raw=row['source_loop_raw'],all_mc_body_role_lanes_accepted=True,
            source_primary_complete=bool(accepted.all()),source=row['source'],runtime=row['runtime'])
    by_hash64={r['hash64']:r['clip'] for r in refs['routes']};labels={r['action_key']:r['label'] for r in refs['routes']}
    profiles=[];gaps=[];bound=set()
    for weapon in ('unarmed','bow'):
        actions={};selected={}
        for label in ('double_jump','airborne','glide_activate','glide','glide_deactivate'):
            probes=[p for p in refs['static_context_probes'] if p['labels']['3']==weapon and labels[p['action_key']]==label]
            choices={tuple(by_hash64[c['hash64']] for c in p['selection']['choices']) for p in probes}
            require(len(probes)==6 and len(choices)==1 and len(next(iter(choices)))==1,'Class/sex selection differs')
            tag=next(iter(choices))[0];selected[label]=tag
            if tag in ready:actions[label]=ready[tag];bound.add(tag)
            else:gaps.append(dict(context=weapon,action=label,selected_tag=tag,reason='ordered_source_group_or_body_owner_not_admitted'))
        profiles.append(dict(context=weapon,actions=actions,selected_source_tags=selected,
            class_and_sex_static_probes_agree=True,source_contexts=['stand','combat','airborne'],live_assignment_verified=False))
    contract=dict(schema=1,source_version=report['source_version'],conversion=ref(a.conversion),references=index['references'],profiles=profiles,
        scheduler=dict(phase_transition_ticks=2,action_blend_in_ticks=2,action_blend_out_ticks=3),
        adaptation=['Hunter double_jump maps to existing authoritative HUNTER_JUMP lifetime; normalized source time.',
            'Normal Warlock action38 maps to glide_activate then glide; phase boundary uses source-frame*20/30 and two-tick MC quaternion transition.',
            'Only source loop=1 may repeat. Nonloop glide holds its final frame until the existing server action ends.',
            'Existing action39 maps to glide_deactivate over its existing server lifetime; no server timing is derived from clip duration.',
            'Bow airborne uses elapsed observed time since leaving ground and holds last frame; native airborne sampling parameter is not recovered.',
            'Body-only local TP and tracked-player presentation; local FP remains independent.'],
        unbound_runtime_resources=[dict(tag=tag,**row) for tag,row in ready.items() if tag not in bound],
        context_gaps=gaps,source_keys_without_phase_binding=[r for r in refs['routes'] if r['label'] is None or r['label']=='land_hard'],
        complete_native_composition=False,native_runtime_inputs_verified=False,compiled=False,packaged=False,game_verified=False,multiplayer_verified=False)
    save(out/'guardian_airborne_profiles.json',contract);installs=[]
    if a.install:
        assets=ROOT/'src/main/resources/assets/destiny2mod'
        pairs=[(p,assets/'guardian_animations/airborne'/p.name) for p in (out/'runtime').glob('*.json')]
        pairs.append((out/'guardian_airborne_profiles.json',assets/'guardian_airborne_profiles.json'))
        require(all(not t.exists() or ref(s)['sha256']==ref(t)['sha256'] for s,t in pairs),'Existing different output; refusing overwrite')
        for source,target in pairs:
            target.parent.mkdir(parents=True,exist_ok=True)
            if not target.exists():shutil.copy2(source,target)
            installs.append(ref(target))
    save(out/'body_owner_audit.json',dict(status='airborne_body_resources_staged_with_explicit_gaps',tool=ref(__file__),conversion=ref(a.conversion),
        audit=audit,body_resources=len(ready),source_bound_distinct_clips=len(bound),unbound_runtime_resources=len(ready)-len(bound),
        contract=ref(out/'guardian_airborne_profiles.json'),installs=installs,game_verified=False))
    print(json.dumps(dict(body_resources=len(ready),source_bound=len(bound),unbound=len(ready)-len(bound),installed=len(installs))))


if __name__=='__main__':main()
