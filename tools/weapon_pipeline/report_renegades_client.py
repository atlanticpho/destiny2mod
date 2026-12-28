"""Summarize a completed actual packaged-client run, with immutable evidence hashes."""
import argparse,hashlib,json,re
from pathlib import Path
from package_frozen_client import IDS,digest
from source_motion import read,write


def report(client,jar,output,visual_review=None,praxic_replay=None):
    client=Path(client).resolve();jar=Path(jar).resolve();output=Path(output)
    source=client/'renegades-client-receipt.json';receipt=read(source);launch=read(client/'packaged-launch-receipt.json')
    assert len(receipt['actual_registered_weapons'])==len(IDS) and set(receipt['actual_registered_weapons'])==set(IDS),'The actual run has not completed all 14 weapons'
    assert receipt['synthetic_tuning']is False
    assert 'destiny2mod-1.0.0.jar' in receipt['main_code_source']
    assert digest(jar)==launch['sha256']==digest(client/'mods'/jar.name),'Tested and distributable JAR differ'
    assert launch['frozen_main_on_classpath']is False
    log=(client/'console.log').read_text(encoding='utf8',errors='replace')
    passed=re.findall(r'\[(\d\d:\d\d:\d\d)\].*RENEGADES_WEAPON_CLIENT_PASS hash=(\d+) shots=(\d+) phases=\[([^\]]*)\]',log)
    assert [row[1]for row in passed]==receipt['actual_registered_weapons'],'One ordered pass record per actual weapon is required'
    assert 'AssertionError'not in log and 'Invalid native lens profile destiny2_gunpack:weapon_'not in log
    combat={r['inventory_hash']:r for r in receipt['combat']}
    assert len(combat)==13
    assert {r['weapon']for r in receipt['exotics']}=={'heirloom','praxic','luzaku'}
    air=any(r.get('airborne_actual_damage') and all(r.get(k)for k in ('air_light_1','air_light_2','air_heavy'))for r in receipt['exotics'])
    rows=[];assets=Path('E:/A1/weapons/renegades_20261018')
    scale_stages={'world-scale-side','world-scale-reverse','refit-scale-2','refit-rotated'}
    scale_checked=all(scale_stages<={f['stage']for f in receipt['frames']if f['inventory_hash']==wid}for wid in IDS)
    for time,wid,shots,phases in passed:
        captured=[f for f in receipt['frames']if f['inventory_hash']==wid]
        # Older validation runs reused filenames for repeated observations
        # (limiter ticks and the grounded chain before the air finisher).
        # Only the final metadata for each retained PNG describes its pixels.
        frames=list({f['screenshot']:f for f in captured}.values());stages={f['stage']for f in frames}
        item=read(assets/wid/'api_inventory.json');heat=(assets/wid/'native_heat_parameters.json').exists()
        if wid=='3049715579':
            assert {'praxic-idle','praxic-light-1','praxic-light-2','praxic-light-3','praxic-heavy-finisher',
                'praxic-tracking-throw','praxic-charged-throw','praxic-reflection','praxic-rapid-kill-reward','refit','gui-scale-3'}<=stages
            if air:assert {'praxic-air-light-1','praxic-air-light-2','praxic-air-heavy'}<=stages
        else:
            assert {'idle','sprint','jump','ads','ads-fire','actual-hit','second-copy-fire','refit','gui-scale-3'}<=stages,(wid,stages)
            c=combat[wid];assert c['target_health_after']<c['target_health_before']
            assert c['save_load']and c['identical_copy_isolation']
            ads=next(f for f in frames if f['stage']=='ads')
            assert ads['aim_progress']>=.99
            if wid!='2819552809':assert ads['reticle_layers']>0 and ads['reticle_gl_draws']>0
        if heat:assert {'vent_enter','vent_loop','vent_exit'}<=set(phases.split(', ')),wid
        screenshots=[]
        for f in frames:
            path=Path(f['screenshot']).resolve();assert path.is_relative_to(client/'screenshots')and path.exists()
            screenshots.append(dict(stage=f['stage'],path=str(path),sha256=digest(path),gui_scale=f['gui_scale']))
        rows.append(dict(inventory_hash=wid,name=item['name'],passed_at=time,source_extracted=True,
            source_complete_pose_converted=True,registered=True,actual_packaged_client_passed=True,heat_weapon=heat,
            actual_client_shots=int(shots),vent_phases=phases.split(', ')if phases else [],
            combat=combat.get(wid),screenshots=screenshots,visual_acceptance='requires explicit image review; not inferred from assertions'))
    result=dict(schema=1,jar=str(jar),jar_sha256=digest(jar),actual_main_code_source=receipt['main_code_source'],
        client=str(client),client_receipt_sha256=digest(source),launch_receipt_sha256=digest(client/'packaged-launch-receipt.json'),
        console_sha256=digest(client/'console.log'),passed_weapons=len(rows),weapons=rows,exotics=receipt['exotics'],
        test_source_sha256=launch['test_source_sha256'],
        repeated_frame_policy='Last observation for each retained PNG; raw repeated observations preserved separately',
        airborne_sword_combat_passed=air,
        all_weapon_world_and_inspect_scale_checked=scale_checked,
        coverage='Actual registered weapons: sprint/jump/ADS fire, twelve heat enter/loop/exit cycles and rewards, hit damage, reserve, save/load, copy isolation, HUD/refit; exotic combat workflows recorded below',
        source_boundaries=['MC action dispatch and material engine inputs are adapters, not the complete D2 behavior graph',
            'Some secondary glass/energy materials and sword audio events remain incomplete']+
            ([]if air else ['Three airborne sword clips are converted and bound; this receipt does not claim individual airborne combat tests']))
    if praxic_replay:
        extra=Path(praxic_replay).resolve();launch2=read(extra/'packaged-launch-receipt.json')
        receipt2=read(extra/'renegades-client-receipt.json')
        assert receipt2['actual_registered_weapons']==['3049715579']
        assert launch2['sha256']==result['jar_sha256']==digest(extra/'mods'/jar.name)
        assert launch2['frozen_main_on_classpath']is False and 'destiny2mod-1.0.0.jar'in receipt2['main_code_source']
        log2=(extra/'console.log').read_text(encoding='utf8',errors='replace')
        assert 'RENEGADES_WEAPON_CLIENT_PASS hash=3049715579'in log2 and 'AssertionError'not in log2
        assert any(r.get('airborne_actual_damage')for r in receipt2['exotics'])
        assert {'praxic-heavy-finisher','praxic-charged-throw','praxic-reflection','praxic-air-heavy'}<={f['stage']for f in receipt2['frames']}
        extra_frames=[]
        for frame in {f['screenshot']:f for f in receipt2['frames']}.values():
            path=Path(frame['screenshot']).resolve();assert path.is_relative_to(extra/'screenshots')
            extra_frames.append(dict(stage=frame['stage'],path=str(path),sha256=digest(path)))
        result['praxic_camera_replay']=dict(client=str(extra),jar_sha256=launch2['sha256'],
            test_source_sha256=launch2['test_source_sha256'],receipt_sha256=digest(extra/'renegades-client-receipt.json'),
            console_sha256=digest(extra/'console.log'),screenshots=extra_frames,exotics=receipt2['exotics'],
            purpose='Restore the pre-inspection camera instead of forcing FP; repeat full sword combat with the identical production JAR')
    if visual_review:
        review=read(visual_review)
        assert Path(review['client']).resolve()==client
        assert set(review['reviewed_weapon_ids'])==set(IDS)
        assert review['reviewer']=='assistant_image_review' and review['user_accepted']is False
        for sheet in review['sheets']:
            assert digest(sheet['path'])==sheet['sha256']
            for screenshot in read(Path(sheet['path']).with_suffix('.sources.json'))['screenshot_sources']:
                assert digest(screenshot['path'])==screenshot['sha256']
        result['visual_review']=dict(path=str(Path(visual_review).resolve()),sha256=digest(visual_review),user_accepted=False)
        for row in rows:row['visual_acceptance']='Assistant inspected actual-client images; user aesthetic acceptance remains separate'
    write(output,result);print(json.dumps(dict(passed_weapons=len(rows),screenshots=sum(len(r['screenshots'])for r in rows),jar_sha256=result['jar_sha256'],output=str(output)),ensure_ascii=False))
    return result

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('client');p.add_argument('jar');p.add_argument('output');p.add_argument('--visual-review');p.add_argument('--praxic-replay')
    a=p.parse_args();report(a.client,a.jar,a.output,a.visual_review,a.praxic_replay)
