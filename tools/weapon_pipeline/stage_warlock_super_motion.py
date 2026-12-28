"""Stage Daybreak's own body routes; never overwrite shared runtime tables.

Source query-miss branches stay explicitly incomplete. Complete selected control
layers are composed before the rig and auxiliary solver and MC retargeting.
"""
import argparse
import hashlib
import math
import shutil
import struct
import sys
from pathlib import Path

ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from artifact_store import ArtifactStore
from catalog_body_actions import EV, ASSETS, read, write, digest
from decode_current_auxiliary_motion import parse_independent_type2
import current_control_codec as codec
from export_catalog_body_actions import Exporter
from inspect_clips import inspect
from source_activity_phase import phase_at_source_frame, clip_duration
from source_layer_driver import advance
from current_pose_space import sample as pose_space_sample, authored_mode
from trace_player import resource


def run(source,out,image,bootstrap,reuse_installed=False):
    selection=read(source)
    if selection['inventory_hash']!=2274196886 or selection['category']!='1F6E2C2C':
        raise ValueError('Foreign held actor selection')
    ArtifactStore().depend_on([source,EV/'raw',image,bootstrap])
    out.mkdir(parents=True,exist_ok=True)
    ground=[];requests={};bases={}

    def request(row,base):
        key=row['bank_row']
        if key in requests and requests[key]['row']!=row:
            raise ValueError('One bank row has multiple selected routes; keep context explicit')
        requests[key]=dict(row=row,base=base)
        return f'warlock/daybreak_row_{key}'

    def header(tag):return inspect((EV/'raw'/(tag+'.bin')).read_bytes(),tag)
    def cycle(row,base):
        tag=row['source_clip'];raw=(EV/'raw'/(tag+'.bin')).read_bytes();h=header(tag)
        frames=h['frames'];end=(frames-1)*20/30;closure=20/30 if h['loop_raw']==1 else 0
        trajectory=resource(raw,0x60);distance=0;direction=None
        if trajectory:
            kind,at=trajectory
            if kind!=0x80808B42:raise ValueError('Unsupported own travel trajectory')
            p=parse_independent_type2(raw,at,frames)
            first=codec.evaluate(p['tracks'][1],0,frames);last=codec.evaluate(p['tracks'][1],frames-1,frames)
            delta=last-first;distance=float(np.linalg.norm(delta[:2]))
            if distance>1e-6:direction=(delta[:2]/distance).tolist()
        return dict(clip=request(row,base),source_clip=tag,source_end_ticks=end,source_loop_raw=h['loop_raw'],
                    period_ticks=end+closure,loop_closure_ticks=closure,cycle_distance_blocks=distance,
                    direction_source_forward_left=direction,source_bank_row=row['bank_row'],
                    source_actor='80C304B0',source_sha256=digest(EV/'raw'/(tag+'.bin')),
                    native_composition=True,route_layers_recovered=row.get('route_layers_recovered',False),
                    complete_source_route=row.get('complete_source_route',False),
                    remaining_inputs=row.get('remaining_inputs',[]))

    def turn(row,base):
        from scipy.spatial.transform import Rotation
        result=cycle(row,base)
        raw=(EV/'raw'/(row['source_clip']+'.bin')).read_bytes()
        kind,offset=resource(raw,0x60)
        if kind!=0x80808B42:raise ValueError('Unsupported turn trajectory')
        frames=header(row['source_clip'])['frames']
        track=parse_independent_type2(raw,offset,frames)['tracks'][0]
        rotations=Rotation.from_quat([codec.evaluate(track,i,frames) for i in range(frames)])
        angles=(rotations[0].inv()*rotations).as_euler('xyz')
        yaw=-np.degrees(np.unwrap(angles[:,2]))
        if np.abs(angles[:,:2]).max()>1e-5 or np.min(np.diff(yaw)*np.sign(yaw[-1]))<-.001:
            raise ValueError('Turn does not have a monotone up-axis trajectory')
        times=np.arange(frames)*20/30
        result.update(duration_ticks=float(times[-1]),facing_delta_degrees=float(yaw[-1]),
                      root_yaw_ticks_degrees=np.column_stack((times,yaw)).tolist(),playback='mc_once_per_stationary_turn')
        return result

    for g in selection['ground']:
        if g['sex']!='male':continue
        female=next(x for x in selection['ground'] if x['sex']=='female' and x['stance']==g['stance'])
        if any(female[key]!=g[key] for key in ('standing','motions','turns')):
            raise ValueError('Separate sex-specific source routes required')
        if len(g['standing'])!=1:raise ValueError('Ambiguous standing')
        base=g['standing'][0]['source_clip'];bases[g['stance']]=base
        motions=[]
        for motion in g['motions']:
            candidates=[]
            for sample in motion['samples']:
                tag=sample['normal']['source_clip'];h=header(tag)
                if h['loop_raw']!=1:continue
                c=cycle(sample['normal'],base)
                if c['cycle_distance_blocks']>0:candidates.append((sample,c))
            if not candidates:continue
            speed=lambda r:r[1]['cycle_distance_blocks']/r[1]['period_ticks']
            candidates.sort(key=speed)
            direction=candidates[0][1]['direction_source_forward_left']
            selected=[c for _,c in candidates];sprint_cycle=None
            if g['stance']=='stand' and direction[0]>.9:
                sprint=max(candidates,key=speed)
                # The same primary bank row has distinct original layer routes
                # under the actual sprint token. Do not mix its sprint output
                # into ordinary speed interpolation or discard all walk tiers.
                selected=[c for c in selected if c['source_bank_row']!=sprint[0]['normal']['bank_row']]
                requests.pop(sprint[0]['normal']['bank_row'],None)
                sprint_cycle=cycle(sprint[0]['sprint'],base)
            motion=dict(direction_source_forward_left=direction,cycles=selected)
            if sprint_cycle is not None:motion['sprint_cycle']=sprint_cycle
            motions.append(motion)
        ground.append(dict(context='daybreak'+('_crouch' if g['stance']=='crouch' else ''),
                           compact_movement=False,standing=cycle(g['standing'][0],base),motion_sets=motions,
                           turns=[turn(row,base) for row in g['turns']]))
    used={c['source_bank_row'] for g in ground for c in [g['standing']]+g['turns']+[c for m in g['motion_sets'] for c in m['cycles']]+[m['sprint_cycle'] for m in g['motion_sets'] if 'sprint_cycle' in m]}
    requests={k:v for k,v in requests.items() if k in used}
    air={};equipment={}
    for a in selection['actions']:
        if a['sex']!='male' or a['stance']!='stand' or a['phase']!='airborne':continue
        if len(a['routes'])!=1:raise ValueError('Ambiguous own body action '+a['action'])
        c=cycle(a['routes'][0],bases['stand'])
        if a['action'] in ('ready','put_away','fire_1'):equipment[a['action']]=c
        else:air[a['action']]=c
    wanted={'80C3AC72','80C3ABDE'}|{r['base'] for r in requests.values()}|{r['row']['source_clip'] for r in requests.values()}
    wanted|={l['source_clip'] for r in requests.values() for l in (r['row'].get('plan') or {}).get('layers',[])}
    wanted|={s['clip'] for r in requests.values() for l in (r['row'].get('plan') or {}).get('secondary_layers',[])
             for s in l.get('secondary_handle_sources',[])}
    receipts={}
    for manifest in (EV/'raw').glob('extraction_*.json'):
        for row in read(manifest):
            tag=row.get('hash','').upper()
            if tag in wanted and row.get('status')=='extracted' and (EV/'raw'/(tag+'.bin')).exists():
                if digest(EV/'raw'/(tag+'.bin'))!=row['sha256']:raise ValueError('Source digest changed '+tag)
                receipts[tag]=row
    if wanted-set(receipts):raise ValueError('Missing authenticated sources '+','.join(sorted(wanted-set(receipts))))
    (out/'raw').mkdir(exist_ok=True)
    for tag in sorted(wanted):shutil.copyfile(EV/'raw'/(tag+'.bin'),out/'raw'/(tag+'.bin'))
    write(out/'extraction_receipt.json',[receipts[t] for t in sorted(wanted)])
    write(out/'body_action_bindings.json',dict(source_version=selection['source_version'],profiles=[]))
    exporter=Exporter(out,image,bootstrap,publish_contacts=False)
    converted=[]
    for bank,request_data in requests.items():
        row=request_data['row'];tag=row['source_clip'];base=request_data['base']
        raw=exporter.decoder.read_raw(tag);h=header(tag);plan=row.get('plan')
        installed=ASSETS/'guardian_animations/warlock'/f'daybreak_row_{bank}.json'
        if reuse_installed and installed.exists():
            old=read(installed)
            if (old.get('source_clip')==tag and old.get('source_base')==base
                and old.get('source_bank_row')==bank and old.get('source_route')==plan
                and old.get('source_sha256')==digest(out/'raw'/(tag+'.bin'))
                and old.get('source_image_sha256')==exporter.decoder.native.sha256
                and old.get('source_composition') is True and old.get('native_auxiliary_math') is True
                and 'weapon.wrist_source_contract' in old.get('tracks',{})):
                converted.append(dict(bank_row=bank,source_clip=tag,path=str(installed),sha256=digest(installed),unchanged_installed_source=True))
                print('DAYBREAK_UNCHANGED_SOURCE',bank,tag,flush=True);continue
        contacts,contact_evidence=exporter.contacts('super_2274196886',base)
        base_controls,_=exporter.base_pose(base)
        secondary_samples=[]
        for layer in (plan or {}).get('secondary_layers',[]):
            if layer['status'] in ('disabled_by_original_unavailable_weight_query','original_literal_zero'):continue
            if (layer['status']!='active_pose_space_consumer_not_restored' or layer['node_offset']!=102456
                or layer['vector_parameter']!='1:61' or layer['input_kind']!=3
                or layer['secondary_handle_sources']!=[dict(handle_index=656,hash64='C5FC38ED61290000',clip='80A8ADC2')]):
                raise ValueError('Unbound own secondary input')
            sr=exporter.decoder.read_raw('80A8ADC2')
            if authored_mode(sr)==-1:continue
            # Exact existing current query-miss initialization, never a claim
            # that a real player's aim velocity is zero. Runtime grid follows.
            sampled=pose_space_sample(exporter.vm,sr,[0.,0.])
            secondary_samples.append(dict(layer_id=layer['id'],weight=layer['literal_weight'],
                sources=[dict(clip=sr,frame=s['frame'],weight=s['weight']) for s in sampled['samples']]))
        poses=[]
        for frame in range(h['frames']):
            stack=[dict(layer_id=0,weight=1.,sources=[dict(clip=raw,frame=float(frame),weight=1.)])]
            phase=phase_at_source_frame(float(frame),raw,duration_scale=plan['duration_scale'] if plan else 1)
            for layer in sorted((plan or {}).get('layers',[]),key=lambda l:l['id']):
                if layer['effective_weight']<=0:continue # actual source query-miss branch, recorded in remaining_inputs
                lr=exporter.decoder.read_raw(layer['source_clip']);clock=layer['clock']
                if clock['mode']==1:raise ValueError('Independent clock requires live composition: '+tag)
                value=phase if layer.get('clock_input_binding') else layer.get('clock_input')
                sample=min(struct.unpack_from('<H',lr,0x140)[0]-1,advance(clock,0,clip_duration(lr),0,new=True,parameter=value)*30)
                stack.append(dict(layer_id=layer['id'],weight=layer['effective_weight'],sources=[dict(clip=lr,frame=sample,weight=1.)]))
            stack.extend(secondary_samples)
            controls,composition=exporter.vm.sample_stack(exporter.decoder.rig,stack,initial=base_controls if raw[0x181] else None)
            before,_=exporter.decoder.vm.solve(controls)
            owner=exporter.vm.compose_target(before[exporter.parent],exporter.locator);targets={}
            for auxiliary in exporter.vm.build_stack(stack):
                parent,space,flags,key=struct.unpack_from('<hBBI',auxiliary,16)
                if space==3 and (space,key) in contacts:
                    targets[(space,key)]=(exporter.vm.compose_target(owner,contacts[(space,key)]),-1)
                elif space==0 and key in exporter.body_sockets:
                    local,bone=exporter.body_sockets[key]
                    targets[(space,key)]=(exporter.vm.compose_target(before[bone],local),bone)
                else:raise ValueError(f'Unbound own auxiliary target {space}:{key:08X}')
            pose,auxiliary=exporter.vm.solve_stack(stack,before,targets,preserve_bone=exporter.parent,first_person=False)
            poses.append(pose)
        times=np.arange(h['frames'])*20/30
        value=dict(schema=1,length_ticks=max(1,math.ceil(times[-1])),rig='blockbench_local_v2',interpolation='linear',
                   blend_in_ticks=0,blend_out_ticks=0,tracks=exporter.tracks(np.array(poses),times,True),
                   source_clip=tag,source_sha256=digest(out/'raw'/(tag+'.bin')),source_bank_row=bank,
                   source_base=base,source_actor='80C304B0',source_version=selection['source_version'],
                   source_image_sha256=exporter.decoder.native.sha256,source_composition=True,native_auxiliary_math=True,
                   source_route=plan,source_socket=contact_evidence,remaining_inputs=row.get('remaining_inputs',[]),
                   mc_adapter='MC distance/air phase; exact own category layered source; original query-miss branches remain incomplete; native hold-derived attachment targets',
                   client_tested=False)
        path=out/'guardian_animations/warlock'/f'daybreak_row_{bank}.json'
        write(path,value);converted.append(dict(bank_row=bank,source_clip=tag,path=str(path),sha256=digest(path)))
        print('DAYBREAK_SOURCE_ROUTE',bank,tag,h['frames'],flush=True)
    write(out/'daybreak-ground-profiles.json',dict(profiles=ground))
    write(out/'daybreak-air-profile.json',dict(context='daybreak',sex_static_probes_agree=True,actions=air))
    write(out/'daybreak-equipment-actions.json',equipment)
    write(out/'runtime_export.json',dict(converted=converted,installed=False,client_verified=False,source_selection=selection['evidence']))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('source','out','image','bootstrap'):p.add_argument('--'+name,type=Path,required=True)
    p.add_argument('--reuse-installed',action='store_true',help='Reuse only identical authenticated installed source compositions, without copying their tracks')
    a=p.parse_args();run(a.source,a.out,a.image,a.bootstrap,a.reuse_installed)
