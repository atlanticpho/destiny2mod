"""Read-only source/installed delta audit for the bounded stage append."""
import argparse
import copy
from pathlib import Path
import struct
from source_motion import read,write,sha
from decode_action_selectors import fnv,select
from inspect_clips import inspect
from install_owned_segmented_reload import extend_required


def audit(repo,scratch):
    repo,scratch=Path(repo),Path(scratch);receipt=read(scratch/'installed.json');slug=receipt['weapon'];root=Path(receipt['root'])
    assets=Path('src/main/resources/assets/destiny2_gunpack');backup=scratch/'backup'
    def current(path):return read(repo/path)
    oldprofile=read(backup/assets/'native'/f'{slug}_runtime.json');profile=current(assets/'native'/f'{slug}_runtime.json')
    timeline=receipt['timeline']
    native_install=scratch/'native-clock-install/installation.json'
    if profile.get('segmented_reload',{}).get('phase_clock')=='native_independent':
        from audit_heritage_native_reload_install import audit as native_audit
        native_audit(native_install)
        timeline=read(native_install)['stage']
    stages={k:v['candidates'][0]['clip'] for k,v in receipt['stages'].items()}
    assert profile['required_clips']==extend_required(oldprofile,stages)
    for source,target in profile.get('mc_ads_fire_clips',{}).items():assert source in profile['required_clips'] and target in profile['required_clips']
    selectors=current(assets/'native'/f'{slug}_player_selectors.json');context={int(k):v for k,v in profile['context'].items()};registry={int(k):v for k,v in selectors['token_registry'].items()}
    raw_rounds=receipt['timeline']['rounds_source'];raw=(root/'source/raw'/f"{raw_rounds['component']}.bin").read_bytes()
    assert sha(raw)==raw_rounds['sha256'] and struct.unpack_from('<f',raw,raw_rounds['offset'])[0]==1.0
    for alias,tag in stages.items():
        evidence=profile['action_evidence'][alias];action=next(a for a in selectors['actions'] if a['action_hash']==fnv(evidence['action']))
        selected=select(action,{int(k):v for k,v in evidence['context'].items()},registry)
        assert selected['choices']==evidence['candidates'] and not any(p.get('entry_fallback') for p in selected['path'])
        path=root/'source/player_motion/raw'/f'{tag}.bin';header=inspect(path.read_bytes(),tag)
        assert header['sha256']==receipt['poses'][tag]['source_sha256']
        assert (header['frames']-1)/30==receipt['poses'][tag]['full_seconds']
    for key,value in oldprofile.items():
        if key not in ('required_clips','animation_sha256','action_evidence','action_contexts'):assert profile[key]==value
    for key,value in oldprofile['action_evidence'].items():
        if not key.startswith('reload_'):assert profile['action_evidence'][key]==value
    for key,value in oldprofile['action_contexts'].items():
        if not key.startswith('reload_'):assert profile['action_contexts'][key]==value
    for ending in ('_native.animation.json','.animation.json'):
        path=assets/'animations'/(slug+ending);old=read(backup/path)['animations'];new=current(path)['animations']
        for name,value in old.items():
            if not name.startswith('reload_'):assert new[name]==value
        for alias,tag in stages.items():
            clip=new['native.'+tag.lower()];assert len(clip['sound_effects'])==2
            if ending=='.animation.json':assert new[alias]==clip
    native=repo/assets/'animations'/(slug+'_native.animation.json');assert sha(native.read_bytes())==profile['animation_sha256']
    for base in (assets,Path('src/main/resources/data/destiny2_gunpack')):
        path=base/'data/guns'/(slug+'_data.json');old=read(backup/path);new=current(path)
        assert new['segmented_reload']==timeline
        clean=copy.deepcopy(new);clean.pop('segmented_reload');clean['reload']=old['reload']
        if timeline.get('phase_clock')=='native_independent':clean.pop('source_reload_timing',None)
        assert clean==old
        assert ('source_reload_timing' in new)==(timeline.get('phase_clock')=='native_independent')
    path=assets/'sounds.json';old=read(backup/path);sounds=current(path)
    for key,value in old.items():assert sounds[key]==value
    assert set(sounds)-set(old)==set(receipt['audio'])
    path=assets/'native'/(slug+'_audio_runtime.json');old=read(backup/path);audio=current(path)
    for key,value in old.items():
        if key not in ('remote_reload','reload_length','remote_reload_complete','unresolved_remote_reload'):assert audio[key]==value
    for stage in stages:
        voices=audio['remote_reload_stages'][stage];assert len(voices)==2
        for marker in voices:
            effect=marker['effect'].removeprefix('destiny2_gunpack:');assert receipt['audio'][effect]['mono']
            for sound in sounds[effect]['sounds']:
                name=sound['name'].removeprefix('destiny2_gunpack:');assert (repo/assets/'sounds'/(name+'.ogg')).is_file()
    result=dict(schema=1,weapon=slug,passed=True,owned_rounds_offset=raw_rounds['offset'],stage_tags=stages,
        original_required_clips_retained=len(oldprofile['required_clips']),required_clips=len(profile['required_clips']),
        pose_roundtrip_max=max(r['matrix_roundtrip_error'] for r in receipt['poses'].values()),
        local_markers_per_stage=2,remote_markers_per_stage=2,new_sound_definitions=len(receipt['audio']),
        non_reload_animations_profile_data_audio_and_existing_sound_definitions_unchanged=True,
        source_sequence_feed_callback_recovered=False,
        gameplay_output_phase_origin_recovered=timeline.get('phase_clock')=='native_independent',
        resource_sha256={r['path']:sha(Path(r['path']).read_bytes()) for r in receipt['resources']})
    write(scratch/'isolation-audit.json',result);print(result);return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--repo',type=Path,required=True);p.add_argument('--scratch',type=Path,required=True)
    a=p.parse_args();audit(a.repo,a.scratch)
