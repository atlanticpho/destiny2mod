"""Read-only final audit against the first pre-ADS installation snapshot."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
from pathlib import Path
import numpy as np
from source_motion import read,write,sha
from source_ads_fire_native import selection,validate_pose_owner
from source_ads_reference import load_reference
from assemble_source_player import resolve_roles
from export_animations import local_channels,fixed_number
from audit_native_ads_resources import runtime_scope,timelines,part_comparison,vectors,first_differences


def audit(backups,final_backups,inventory,output):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    entries=read(backups);final={r['path']:r for r in read(final_backups)}
    roots={w['weapon']:_project_path(Path(w['root'])) for w in read(inventory)['weapons']}
    rows=[];errors=[];files=[];changed=[];preserved=0;duration_checks=0;sound_checks=0
    mapped=0;native_samples=0;mechanisms=0;folding=[];parts_checked=0
    for at in range(0,len(entries),4):
        group=entries[at:at+4];slug=_project_path(Path(group[0]['path'])).name.removesuffix('.animation.json');root=roots[slug]
        docs=[];hashes=[];row_errors=[]
        for e in group:
            before_bytes=_project_path(Path(e['backup'])).read_bytes();after_bytes=_project_path(Path(e['path'])).read_bytes()
            if sha(before_bytes)!=e['before_sha256']:row_errors.append('original_backup_sha_changed:'+e['path'])
            if sha(after_bytes)!=final[e['path']]['after_sha256']:row_errors.append('final_manifest_sha_mismatch:'+e['path'])
            docs.append((read(e['backup']),read(e['path'])));hashes.append(sha(after_bytes))
            files.append(dict(path=e['path'],sha256=sha(after_bytes)))
        before,after=docs[0];old_runtime,runtime=docs[1];dispatch=runtime['source_ads_fire_dispatch']
        targets={'native.'+c['tag'].lower() for c in dispatch['clips']}
        for j in (0,2):
            old,new=docs[j];old_anim,new_anim=old['animations'],new['animations']
            for name,clip in old_anim.items():
                if name.startswith('mc_ads.'):continue
                preserved+=1
                if name not in new_anim:row_errors.append('old_animation_removed:'+name);continue
                current=new_anim[name]
                duration_checks+=1;sound_checks+=1
                if clip.get('animation_length')!=current.get('animation_length'):row_errors.append('old_duration_changed:'+name)
                if clip.get('sound_effects')!=current.get('sound_effects'):row_errors.append('old_sound_markers_changed:'+name)
                if clip==current:continue
                permitted=copy.deepcopy(clip)
                expected=(slug in {'weapon_531591352','weapon_531591353'} and name in {'native.80a8a177','idle_aim'})
                if expected:
                    channel=permitted['bones']['native_d59da7d7']['position']
                    values=channel.values() if isinstance(channel,dict) else [channel]
                    for value in values:
                        if value[1]!=0:row_errors.append('unexpected_old_Forte_axis')
                        value[1]=-.57
                if not expected or permitted!=current:
                    row_errors.append('unexpected_old_animation_change:'+name)
                changed.append(dict(weapon=slug,scope='installed' if j==0 else 'cache',animation=name,
                                    only_recorded_Forte_Y=expected and permitted==current))
            if set(new_anim)-set(old_anim)-targets:row_errors.append('unexpected_added_animation')
            if any(not n.startswith('mc_ads.') for n in set(old_anim)-set(new_anim)):row_errors.append('unexpected_removed_animation')
            if {k:v for k,v in old.items() if k!='animations'}!={k:v for k,v in new.items() if k!='animations'}:
                row_errors.append('animation_document_metadata_changed')
        for j in (1,3):
            old,new=docs[j];scope=runtime_scope(old,new)
            for issue in scope['errors']:
                if issue['reason']=='unexpected_top_level' and set(issue['fields'])<={'mc_holding_parts','source_ads_holding_basis'}:continue
                row_errors.append('runtime_scope:'+str(issue))
            if old.get('mc_holding_parts')!=new.get('mc_holding_parts'):
                if slug not in {'weapon_531591352','weapon_531591353'}:row_errors.append('unexpected_holding_update')
                proof=new.get('source_ads_holding_basis',{})
                if not proof.get('fire_and_reload_unchanged') or proof.get('source_motion_retimed'):
                    row_errors.append('incomplete_holding_evidence')
                old_parts=copy.deepcopy(old.get('mc_holding_parts',[]));new_parts=new.get('mc_holding_parts',[])
                if len(old_parts)!=len(new_parts):row_errors.append('holding_count_changed')
                for a,b in zip(old_parts,new_parts):
                    if a==b:continue
                    if a.get('clip')!='80A8A177' or a.get('bone')!='native_d59da7d7':row_errors.append('unexpected_holding_entry')
                    if b.get('ads_preserved_translation_axes')!=[1] or b['after']['position']!=[0.,-.57,1.71]:
                        row_errors.append('unexpected_holding_axis')
                    if b.get('ordinary_combat_after')!=a.get('after'):row_errors.append('lost_old_holding_basis')
        if docs[0][1]!=docs[2][1] or docs[1][1]!=docs[3][1]:row_errors.append('installed_cache_data_mismatch')
        chosen=selection(root);reference=load_reference(root)
        if dispatch['source_selection']!=chosen:row_errors.append('installed_selection_not_current_source')
        if dispatch['holding_reference']!=reference.evidence:row_errors.append('holding_reference_changed')
        raw_report=read(_project_path(root/'animation_research/ads_fire_decoded/report.json'));validate_pose_owner(root,raw_report)
        mapped_report=read(_project_path(root/'animation_research/ads_fire_runtime_decoded/report.json'))
        if mapped_report['reference']!=reference.evidence:row_errors.append('runtime_reference_changed')
        if mapped_report['mapping_implementation_sha256']!=sha(_project_path(Path(__file__)).with_name('source_ads_reference.py').read_bytes()):
            row_errors.append('runtime_reference_implementation_changed')
        rig=read(_project_path(Path(group[2]['path'])).parent.parent/'rig.json');roles=resolve_roles(raw_report['skeleton'],rig['source'])
        clips=[]
        for c in dispatch['clips']:
            tag=c['tag'];name='native.'+tag.lower();source=_project_path(root/'animation_research/ads_fire_decoded'/(tag+'.npz'))
            recorded=next(x for x in raw_report['clips'] if x['tag']==tag)
            if sha(source.read_bytes())!=recorded['samples_sha256']:row_errors.append('raw_pose_sha_changed:'+tag)
            if sha((_project_path(root/'source/player_motion/raw'/(tag+'.bin'))).read_bytes())!=recorded['provenance']['source_sha256']:
                row_errors.append('raw_clip_sha_changed:'+tag)
            runtime_ref=next(x for x in mapped_report['clips'] if x['tag']==tag)
            if c['runtime_reference']!=runtime_ref:row_errors.append('installed_runtime_reference_mismatch:'+tag)
            if runtime_ref['source_samples_sha256']!=recorded['samples_sha256'] or runtime_ref['source_provenance']!=recorded['provenance']:
                row_errors.append('runtime_mapping_uses_other_original:'+tag)
            if not runtime_ref['identity']:
                source=_project_path(root/'animation_research/ads_fire_runtime_decoded'/(tag+'.npz'))
                if sha(source.read_bytes())!=runtime_ref['runtime_samples_sha256']:row_errors.append('mapped_pose_sha_changed:'+tag)
                checks=runtime_ref['reference_mapping']['checks'];mapped+=1
                if not checks['tail_bitwise_unchanged'] or checks['relative_control_delta_error']>2e-6:
                    row_errors.append('mapping_changed_source_motion:'+tag)
            elif reference.requires_mapping:row_errors.append('mapping_required_but_missing:'+tag)
            poses=np.load(source)['object_poses'];native_samples+=len(poses)
            channels,roundtrip,_=local_channels(poses,raw_report['skeleton'],rig,roles['camera'])
            duration=(c['frames']-1)/30.;times=np.linspace(0,duration,len(poses))
            expected=dict(loop=False,animation_length=duration,bones={bone:{kind:{f'{times[i]:.7f}':
                [float(fixed_number(v)) for v in sample] for i,sample in enumerate(values)}
                for kind,values in kinds.items()} for bone,kinds in channels.items()})
            if after['animations'][name]!=expected:row_errors.append('installed_ADS_differs_native_mapped_pose:'+tag)
            if roundtrip>1e-5:row_errors.append('export_roundtrip:'+tag)
            clips.append(dict(tag=tag,source_duration_seconds=duration,samples=len(poses),
                              holding_reference=reference.evidence['policy'],native_mapped_channels_equal=after['animations'][name]==expected))
        timing=timelines(after['animations'],root,runtime)
        if timing['anomalies']:row_errors.append('timing_anomalies:'+str(len(timing['anomalies'])))
        parts=part_comparison(after['animations'],runtime,old_runtime,rig);parts_checked+=parts['parts_checked']
        if parts['static_discrepancies']:row_errors.append('persistent_part_offsets')
        part_names={rig['bone_names'][str(b['index'])] for b in rig['source'] if b['parent']!=-1}
        for name in targets:
            for bone in part_names:
                if any(np.max(np.ptp(vectors(v),axis=0))>.002 for v in after['animations'][name]['bones'][bone].values()):mechanisms+=1
        for entry in old_runtime.get('mc_ads_static_parts',[]):
            for part in entry['parts']:
                for name in targets:
                    rotation=vectors(after['animations'][name]['bones'][part['bone']]['rotation'])
                    same=bool(np.max(abs((rotation-np.array(part['ads_rotation'])+180)%360-180))<.002)
                    folding.append(dict(weapon=slug,animation=name,bone=part['bone'],retains_deployed_ADS_rotation=same))
                    if not same:row_errors.append('sight_folds_during_ADS_fire')
        rows.append(dict(weapon=slug,clips=clips,installed_cache_data_equal=docs[0][1]==docs[2][1] and docs[1][1]==docs[3][1],
                         installed_cache_bytes_equal=hashes[0]==hashes[2] and hashes[1]==hashes[3],errors=row_errors))
        errors.extend(dict(weapon=slug,reason=e) for e in row_errors)
        print(slug,'PASS' if not row_errors else row_errors,flush=True)
    result=dict(schema=1,passed=not errors,original_backup_manifest=str(backups),final_manifest=str(final_backups),
        summary=dict(weapons=len(rows),installed_files=len(files)//2,total_installed_and_cache_files=len(files),
            old_non_mc_ads_clips_compared=preserved,permitted_changed_old_clips=len(changed),
            old_clip_durations_unchanged=duration_checks,old_sound_timelines_unchanged=sound_checks,
            native_ADS_source_samples_reexported=native_samples,mapped_ADS_clips=mapped,
            installed_cache_data_equal=all(r['installed_cache_data_equal'] for r in rows),
            installed_cache_bytes_equal=all(r['installed_cache_bytes_equal'] for r in rows),
            weapon_parts_checked=parts_checked,dynamic_source_ADS_mechanism_tracks=mechanisms,
            deployed_folding_sights_checked=len(folding)),
        allowed_old_animation_changes=changed,folding_sights=folding,weapons=rows,files=files,errors=errors,
        limits=['Read-only source-resource audit; original decoded samples and their ownership checked, native machine instructions not rerun.',
                'Does not claim the complete additional-layer schedule is installed or replace client visual validation.'])
    write(output,result);return result


if __name__=='__main__':
    audit(_project_path(Path('build/ads-native-fire-20261006/refresh/backups.json')),
          _project_path(Path('build/ads-native-fire-20261006/refresh-final/backups.json')),
          _project_path(Path('build/weapon-recoil-all-20261005/inventory-verification.json')),
          _project_path(Path('build/ads-native-fire-20261006/final-resource-audit.json')))
