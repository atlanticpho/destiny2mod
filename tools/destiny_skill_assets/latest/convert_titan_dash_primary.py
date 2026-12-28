"""Convert the two item-selected Titan dash primary poses, never another melee.

The selected3427/38D8/20E3 route is checked against the original3696 fallback.
MC lacks the native744 receiver, so the second conditional source is not used.
This restores a conditional TP primary, not independent FP or full composition.
"""
from __future__ import annotations
import argparse,hashlib,json,math,sqlite3,struct,sys
from pathlib import Path

sys.dont_write_bytecode=True
ROOT=Path(__file__).resolve().parents[3]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),str(ROOT/'tools/destiny_skill_assets/latest'),
              'E:/destiny2mod-workspace/toolchains/research-python/weapon']
from workspace_paths import resolve_project_path
import numpy as np
from divinity_current_native_index import CurrentNativeIndex,BASE
from trace_player import resource,pointer,u32
from trace_action_graph import typed
import current_control_codec as decoder
import current_full_weight_prefix as prefix
import solve_current_primary_controls as primary
import retarget_current_marksman_tp_candidate as body

EV=Path(resolve_project_path(ROOT/'art/abilities/d2_skills_245048_20261010'))
IMAGE=Path('E:/destiny2mod-workspace/research/runs/native-weapon-third-person-20261019/native-image/synthetic-image.bin')
IMAGE_SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'

def ref(path):
    path=Path(path);data=path.read_bytes()
    return dict(path=str(path),bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
def save(path,value):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf-8')

def select(native):
    raw=(EV/'priority_actions_20261012/owned_run1/raw/80C37AB6.bin').read_bytes()
    lookup=(EV/'raw/80C2FF9C.bin').read_bytes();bank=(EV/'raw/80C2FF98.bin').read_bytes()
    labels={u32(lookup,a):u32(lookup,a+4)for a in typed(lookup,8,8,0x808025DB)}
    definitions=typed(lookup,24,16,0x808025DC);descriptors=typed(bank,88,48,0x80808BDE)
    checks={0x1136F52:'mov edx, dword ptr [rbx + 0xb38]',0x1136F98:'mov r8, qword ptr [rbx + 0xb40]',
            0x1136FB6:'mov ecx, dword ptr [rbx + 0xb28]',0x1136FC8:'mov r8, qword ptr [rbx + 0xb30]',
            0x17F31C7:'mov rbp, qword ptr [rdx + 0x10]',0x17F323B:'mov rbp, qword ptr [rdx + 0x18]'}
    instructions=[]
    for at,expected in checks.items():
        ins=next(native.md.disasm(native.image[at:at+16],BASE+at))
        assert ins.mnemonic+' '+ins.op_str==expected
        instructions.append(dict(rva=f'{at:X}',bytes=ins.bytes.hex(),instruction=expected))
    routes=[]
    with sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)as db:
        for item,key,expected_value,tag,slug,name,element in [
            (4220332375,0xF9EA302D,25152,'80A8A964','shield_bash','Shield Bash','void'),
            (2708585277,0x0DABCB37,32064,'80A8A6A7','seismic_strike','Seismic Strike','arc')]:
            definition=resource(raw,24)[1]
            matches=[(at,resource(raw,at+48)[1])for at in typed(raw,definition+0xa8,56,0x8080386B)
                     if u32(raw,at+16)==key and resource(raw,at+48)[0]==0x80803427]
            assert len(matches)==1 and matches[0][1]==expected_value
            choices=[]
            for field in(16,24):
                schema,d=resource(raw,expected_value+field);assert schema==0x808038D8
                rows=typed(raw,d+72,384,0x808020E3);assert len(rows)==1
                action=u32(raw,rows[0]);a=definitions[labels[action]];assert u32(lookup,a)==1
                indices=typed(lookup,pointer(lookup,a+8),8,0x808025E6);assert len(indices)==1
                index=u32(lookup,indices[0]);descriptor=descriptors[index]
                h=struct.unpack_from('<Q',bank,descriptor+32)[0]
                physical=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{h:016X}',))))
                assert len(physical)==1 and physical[0][1]==0x80808BE0
                choices.append(dict(field=field,definition=d,row=rows[0],action_key=f'{action:08X}',bank_row=index,clip=f'{physical[0][0]:08X}'))
            assert choices[0]['clip']==tag
            routes.append(dict(inventory_hash=item,local_key=f'{key:08X}',modifier_offset=matches[0][0],value_offset=expected_value,
                selected=choices[0],conditional_second_not_selected=choices[1],slug=slug,name=name,element=element))
    return routes,instructions

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--current-comparison',type=Path,required=True);ap.add_argument('--publish',action='store_true')
    ap.add_argument('--item',type=int,choices=[4220332375,2708585277],help='Convert only this independently selected source')
    args=ap.parse_args();out=args.out.resolve();out.mkdir(parents=True,exist_ok=False)
    current=json.loads(args.current_comparison.read_text(encoding='utf-8-sig'))
    assert current['source_before_after_unchanged']and len(current['compared'])==10 and all(r['byte_identical_to_frozen']for r in current['compared'])
    native=CurrentNativeIndex(IMAGE,expected_sha=IMAGE_SHA);routes,instructions=select(native)
    if args.item is not None:routes=[r for r in routes if r['inventory_hash']==args.item]
    rig=(EV/'raw/80C3AC72.bin').read_bytes();skel=(EV/'raw/80C3ABDE.bin').read_bytes()
    rp=resource(rig,24)[1];sp=resource(skel,24)[1]
    descriptors=typed(rig,rp+0xb8,52,0x80808C56);defaults_at=typed(rig,rp+0xc8,32,0x80809F4F);groups=typed(rig,rp+0xa8,8,0x80808C5F)
    nodes=typed(skel,sp+0x90,16,0x80808642);binds=typed(skel,sp+0xa0,32,0x80809F4F);inverses=typed(skel,sp+0xb0,32,0x80809F4F)
    targets=np.array([struct.unpack_from('<h',rig,o+0x2c)[0]for o in descriptors]);assert sorted(targets.tolist())==list(range(72))
    skeleton,=json.loads((EV/'player_structure.json').read_bytes())['skeletons'];bones=skeleton['bones']
    names=[u32(skel,o)for o in nodes];assert names==[int(b['name_hash'],16)for b in bones]
    bind=np.array([b['object_rotation_xyzw']+b['object_translation_scale']for b in bones],float)
    ids={role:{b['name_hash']:b['index']for b in bones}[h]for role,h in body.ROLE_HASHES.items()}
    inverse={int(target):i for i,target in enumerate(targets)}
    defaults=b''.join(rig[o:o+32]for o in defaults_at);converted=[]
    for route in routes:
        tag=route['selected']['clip'];raw=(EV/'raw'/f'{tag}.bin').read_bytes();clip=decoder.parse_clip(raw)
        assert clip['channel_span']==72 and raw[0x181:0x183]in(bytes([2,0]),bytes([0,0]))
        vm=prefix.PrefixVM(native,rig,groups);vm.load_source(raw,72)
        bounds=vm.source_bounds_and_prefix();selection,views=vm.build_original_views(bounds,raw)
        selected=np.zeros((3,72),bool)
        for view in selection['views']:
            for lane,row in zip(selected,view):lane[row['selected_source_channels']]=True
        # Seismic's original shared prefix selects49 controls, including pelvis
        # and both upper legs. Keep its absent C8 controls unchanged and report
        # the partial primary rather than borrowing forearm/calf animation.
        core=all(selected[:,inverse[ids[role]]].all()for role in('pelvis','leftLeg','rightLeg'))
        assert core,(tag,selected.sum(axis=1).tolist())
        scope='body'if selected.all()else'body_partial'
        untouched=np.flatnonzero(~selected.any(axis=0))
        solver=primary.PrimarySolver(native,rig,skel,descriptors,defaults_at,nodes,binds,inverses)
        context=solver.initialize_root_pair();solver.initialize_masks()
        times=np.arange((clip['frames']-1)*2+1,dtype=np.float32)*.5;poses=[]
        for time in times:
            controls=vm.sample_selected(clip,float(time),defaults,views)
            for channel in untouched:assert controls[channel*32:channel*32+32]==defaults[channel*32:channel*32+32]
            pose,_=solver.solve_primary(controls);value=np.frombuffer(pose,'<f4').reshape(72,8).copy()
            assert np.isfinite(value).all();poses.append(value)
        poses=np.stack(poses);assert float(np.abs(poses[:,:,7]-1).max())<2e-5
        ticks=times.astype(float)*20/30;tracks,metrics=body.retarget_body(poses.astype(float),bind,ids,ticks)
        pose_sha=hashlib.sha256(poses.tobytes()).hexdigest();name='native_245048_'+route['slug']+'_'+tag[-4:].lower()
        contract=out/(tag+'.source_contract.json')
        save(contract,dict(source_version='245048.26.10.05.2202.v500_live.main',current_data_comparison=ref(args.current_comparison),
            native_image=dict(path=str(IMAGE),sha256=IMAGE_SHA),route=route,instructions=instructions,source_clip=ref(EV/'raw'/f'{tag}.bin'),
            rig=ref(EV/'raw/80C3AC72.bin'),skeleton=ref(EV/'raw/80C3ABDE.bin'),original_selection=selection,source_bounds=bounds,
            default_root_context=context.hex(),primary_counts=selected.sum(axis=1).tolist(),absent_control_indices=untouched.tolist(),pose_sha256=pose_sha,samples=len(times),
            MC_selection='No native744 scene receiver: select the actual3696 first fallback. Never label second source FP or an exit.',
            limits=['Original configured72-node conditional primary only; native active rig/view and complete composition unproven.',
                    'Original auxiliary streams, IK/fingers and native gameplay clocks are not restored.',
                    'Current245114 resource bytes equal the frozen sources; current executable-code equality is not claimed.']))
        target=dict(length_ticks=int(math.ceil(ticks[-1])),rig='blockbench_local_v2',interpolation='linear',blend_in_ticks=0,blend_out_ticks=0,
            tracks=tracks,source_clip=tag,source_version='245048.26.10.05.2202.v500_live.main',inventory_hash=route['inventory_hash'],
            character_class='titan',element=route['element'],skill=route['name'],view=None,phase=None,target_view='tp',target_scope=scope,
            condition='item_selected3427_first20E3_original_primary',source_contract=ref(contract),source_pose_sha256=pose_sha,
            time_policy=dict(formula='MC tick = source frame *20/30',meaning='MC/editor adapter; native clock unknown'),
            source_coverage=dict(primary_counts=selected.sum(axis=1).tolist(),absent_control_indices=untouched.tolist(),tracks=list(tracks)),
            complete_clip_decoded=False,source_FP_TP_verified=False,original_event_semantics_verified=False,auxiliary_streams_included=False)
        if scope=='body_partial':
            target['partial_body_reference_policy']='Actual selected pelvis/upper-leg body primary; unselected controls retain original C8. Derived target tracks do not add source animation coverage.'
            target['source_scope_warning']='Independent forearm/calf source controls49..71 are not selected; complete native composition is not restored.'
        body.validate_runtime_shape(target);path=out/(name+'.json');save(path,target)
        if args.publish:
            destination=ROOT/'src/main/resources/assets/destiny2mod/guardian_animations'/path.name
            assert not destination.exists(),'Do not overwrite an existing edited clip'
            destination.write_bytes(path.read_bytes())
        converted.append(dict(name=name,route=route,runtime=ref(path),source_contract=ref(contract),samples=len(times),metrics=metrics))
        print(json.dumps(dict(converted=name,length_ticks=target['length_ticks'],primary_counts=selected.sum(axis=1).tolist())),flush=True)
        del vm,solver
    save(out/'output_index.json',dict(tool=ref(__file__),converted=converted,published=args.publish,MC_started=False,Gradle_started=False,
        independent_FP_restored=False,native_complete_composition=False,game_verified=False,visual_acceptance=False))

if __name__=='__main__':main()
