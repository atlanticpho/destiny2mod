"""Finish Hammer of Sol's owned upper attack and export its own locator.

The source selector owns A8AE/bank881. Its FFB7 mapping is absent, and original
authored auxiliary collection has no target rows at any consumed sample. The
original rig still generates default jobs; completed_pose executes those too. Unkeyed controls
retain the existing explicit rig-default reference; this is not a recovered
live locomotion/activity scheduler or original throw-release event.
"""
import argparse,hashlib,json,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools/weapon_pipeline'),str(ROOT/'tools/destiny_skill_assets/latest'),
    'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from export_catalog_body_actions import Exporter,ASSETS,read,write,digest
from source_super_route_composition import Routes
from trace_player import resource
from trace_action_graph import typed
from inspect_clips import inspect

def run(install):
    source=Path('E:/A2/solar_hammer_full_20261018_run1/attack_action')
    work=Path('E:/destiny2mod-workspace/research/runs/user-feedback-20261021/third_person/super_motion')
    out=work/'hammer-upper-attack-v2';out.mkdir(exist_ok=True)
    image=Path('E:/destiny2mod-workspace/research/runs/native-weapon-third-person-20261019/native-image')
    clip='native_245048_priority_action_a18a7702_a8ae'
    target=ASSETS/'guardian_animations'/(clip+'.json');old=read(target)
    contract=read(source/'converted_run1/source/80A8A8AE.source_contract.json')
    raw=(source/'raw/80A8A8AE.bin').read_bytes();header=inspect(raw,'80A8A8AE')
    if hashlib.sha256(raw).hexdigest()!=contract['route']['clip_source']['sha256']:
        raise ValueError('Owned attack source changed')
    if contract['route']['action_key']!='A18A7702' or header['frames']!=48 or old['length_ticks']!=32:
        raise ValueError('Owned attack/action clock changed')
    routes=Routes()
    if routes.mapping[881]!=65535:raise ValueError('The source attack acquired an uncomposed layer route')
    exporter=Exporter(work/'route-composition-v1',image/'synthetic-image.bin',image/'probe.json',publish_contacts=False)
    defaults=np.frombuffer(b''.join(exporter.decoder.rig[p:p+32] for p in typed(exporter.decoder.rig,
        resource(exporter.decoder.rig,24)[1]+0xC8,32,0x80809F4F)),'<f4').reshape(-1,8)
    primary_path=source/'converted_run1/source/80A8A8AE.conditional_primary.npz'
    with np.load(primary_path,allow_pickle=False) as previous:
        if not np.array_equal(defaults,previous['unchanged_C8_source_controls']):
            raise ValueError('Existing upper-body reference is not the current rig default')
        frames=previous['times_source_frames'].copy()
    if len(frames)!=95 or frames[0]!=0 or frames[-1]!=47:
        raise ValueError('Preserve the already admitted source half-frame samples')
    contacts,evidence=exporter.contacts('super_2747500761','80A8A89B')
    poses=[];job_counts=[]
    for frame in frames:
        controls,_=exporter.vm.sample(raw,exporter.decoder.rig,float(frame),initial=defaults)
        primary,_=exporter.decoder.vm.solve(controls)
        if exporter.vm.build(raw,float(frame)):
            raise ValueError('Owned attack gained auxiliary requests requiring their actual targets')
        completed,proof=exporter.completed_pose(raw,float(frame),primary,contacts)
        if proof['source_rows']!=0 or proof['bindings']:
            raise ValueError('Owned attack acquired authored auxiliary targets')
        job_counts.append(proof['requests'])
        poses.append(completed)
    tracks=exporter.tracks(np.array(poses),frames*20/30,source_wrists=True)
    # The action remains upper-only. Its source reference pelvis exists only
    # to place those arms over the current movement pelvis at runtime.
    tracks={k:v for k,v in tracks.items() if not k.startswith(('leftLeg.','rightLeg.','body.'))}
    runtime={k:v for k,v in old.items() if k not in ('tracks','source_coverage','upper_body_reference_adapter','upper_body_geometry','source_auxiliary_requests')}
    runtime.update(tracks=tracks,auxiliary_streams_included=True,
        source_composition=True,native_auxiliary_math=True,complete_clip_decoded=True,
        source_image_sha256=exporter.decoder.native.sha256,source_bank_row=881,
        source_route_mapping=65535,source_authored_auxiliary_target_rows=0,
        source_solver_job_request_range=[min(job_counts),max(job_counts)],
        source_reference='existing current rig C8 defaults for unkeyed controls; runtime keeps current movement pelvis/legs',
        complete_native_locomotion_weapon_composition=False,original_event_semantics_verified=False,
        MC_adapter='own attack wrists and primary_weapon locator replace stale movement channels; same original half-frame clock; Solar MC limb proportion adapter',
        client_tested=False)
    staged=out/(clip+'.json');write(staged,runtime)
    receipt=dict(schema=1,source_clip='80A8A8AE',bank_row=881,source_sha256=hashlib.sha256(raw).hexdigest(),
        source_image_sha256=exporter.decoder.native.sha256,samples=len(frames),frames=48,
        absent_FFB7_route=True,source_authored_auxiliary_target_rows=0,
        source_solver_job_request_range=[min(job_counts),max(job_counts)],unkeyed_reference_unchanged=True,
        own_wrist_and_locator_tracks_exported=True,staged=str(staged),sha256=digest(staged),
        installed=install,client_tested=False,original_release_event_recovered=False,
        native_live_activity_scheduler_recovered=False)
    if install:
        registry=ROOT/'src/main/resources/data/destiny2mod/guardian_native_sequence_actions.json'
        data=read(registry);row=next(a for a in data['actions'] if a['action']==181)
        if row['clip']!=clip:raise ValueError('Runtime attack binding changed')
        # Preserve the former source artifact as a small editable reference,
        # not a client/JAR backup or a claim that it had complete sockets.
        before=out/'prior-upper-only.json'
        if not before.exists():before.write_bytes(target.read_bytes())
        target.write_bytes(staged.read_bytes());row['source_runtime_sha256']=receipt['sha256'];write(registry,data)
        binding_path=ROOT/'src/main/resources/data/destiny2mod/native_hammer_of_sol_attack_action.json'
        binding=read(binding_path)
        binding.setdefault('previous_converted_animation',binding['converted_animation'])
        binding['converted_animation']=dict(path=str(target),bytes=target.stat().st_size,sha256=receipt['sha256'])
        binding['current_source_pose_completion']=receipt
        binding['frozen_FX_catalog_boundary']='Original source_run1 action_binding is retained as historical import evidence; active action resource is pinned by guardian_native_sequence_actions.'
        write(binding_path,binding)
    write(out/'runtime_export.json',receipt)
    print(json.dumps(receipt),flush=True)

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--install',action='store_true')
    run(parser.parse_args().install)
