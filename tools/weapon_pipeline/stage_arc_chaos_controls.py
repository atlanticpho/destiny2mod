"""Export source-owned Chaos Reach entry/sustain control layers independently.

Current package bytes must equal the authenticated 245048 decoder inputs. The
native sequence selector and Work completion are source evidence; paid MC beam
admission and new-stage clock allocation remain explicitly separate adapters.
"""
import argparse, struct, sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from artifact_store import ArtifactStore
from catalog_body_actions import EV,ASSETS,read,write,digest
from source_hunter_golden_export import IMAGE,BOOTSTRAP
from export_catalog_body_actions import Exporter
from source_super_route_composition import Routes
from stage_daybreak_action_inputs import encode_curve
from stage_daybreak_air_motion import prepare_mode3
from current_pose_space import sample as pose_sample,authored_mode
from source_control_rig import schema
from source_activity_phase import clip_duration
from source_fire_effects import sequence_nodes
from close_solar_grenade_group_dispatch import predicate
from source_object_channels import decode
from trace_action_graph import typed
from trace_player import resource
from divinity_current_native_index import BASE


def original_contract(out,native):
    root=out.parent
    sequences=[]
    for tag in ('80C3AF8D','80C3AF90'):
        path=root/'current-source/raw'/(tag+'.bin');data=path.read_bytes();nodes=sequence_nodes(data)
        groups={x['index']:x for x in nodes if x['group']=='group'}
        works={x['index']:x for x in nodes if x['group']=='work'}
        g=groups[2]['offset'];children=typed(data,g+32,4,0x808094E9)
        assert data[g+28]==0 and [struct.unpack_from('<HH',data,a)for a in children]==[(1,1),(0,3)]
        w=works[1]['offset'];w2=works[2]['offset']
        assert struct.unpack_from('<I',data,w+36)[0]==0x37F45304 and data[w+40:w+44]==bytes(4)
        assert struct.unpack_from('<I',data,w2+36)[0]==0x28E29FBA and data[w2+40:w2+44]==bytes(4)
        # Original expression vectors, not a scalar field guessed as seconds.
        code=bytes(data[a]for a in typed(data,w+48,1,0x80800009))
        constants=[list(struct.unpack_from('<4f',data,a))for a in typed(data,w+64,16,0x80800090)]
        assert code==bytes.fromhex('42004c00') and constants==[[-1.]*4]
        assert decode(code,constants,[])==dict(op='constant',value=[-1.]*4)
        gate=groups[3]['offset'];start=predicate(data,gate,48);finish=predicate(data,gate,56)
        assert data[gate+28]==1 and data[gate+30]==1 and start['source_channel_index']==finish['source_channel_index']==1
        sequences.append(dict(sequence=tag,sha256=digest(path),entry_work=works[1],sustain_work=works[2],
            serial_group=groups[2],ordered_children=[dict(kind='work',index=1),dict(kind='group',index=3)],
            duration_expression=dict(bytecode=code.hex(),constants=constants,evaluated=-1),start_predicate=start,finish_predicate=finish))
    checks={0xAFFF05:'cmp byte ptr [rcx + 0x6f0], 1',0xAFFF1D:'call 0x140afb5e0',
        0xAFB615:'call 0x140b04280',0xAFB61F:'mov byte ptr [rbx + 0x6f0], 2',
        0xB044E9:'call 0x140afe2b0',0xB044F6:'call 0x140fa6420',0xB0450B:'call 0x140ccaa20',
        0xCCE6AE:'call 0x1400b3420',0xCCE6D4:'call 0x1400b3250',0xCCE6E3:'movss xmm6, dword ptr [rdi + 0x20]',
        0xCCE7DB:'call 0x1410d22e0',0xCCE7EA:'mov qword ptr [rbp + 8], rcx',
        0xB27C0:'movss dword ptr [rbx + 0x20], xmm0',0xB27DD:'mov dword ptr [rbx + 0x1c], 0x3f800000',
        0x3DA18C:'call 0x140d78e20',0x3DA191:'mulss xmm0, dword ptr [rbp + 0x14]',
        0x10EA5BC:'call qword ptr [rdx + rbx + 0x30]',0x10EA5DA:'jbe 0x1410ea632',
        0x10EA6CC:'call r9',0x10EA6D5:'call 0x1410e9a30',0x10EA6F8:'inc byte ptr [rax + 0x19]'}
    instructions=[]
    for rva,want in checks.items():
        i=next(native.md.disasm(native.image[rva:rva+15],BASE+rva));assert i.mnemonic+' '+i.op_str==want,(hex(rva),i.mnemonic,i.op_str)
        instructions.append(dict(rva=f'{rva:08X}',instruction=want,bytes=i.bytes.hex()))
    return dict(sequences=sequences,verified_instructions=instructions,
        native_selector='33D3 methods12/13/14 ->112BF30/1129EC0/1129F70; actual method13 chooses AF8D or AF90 through owner744/CE03E0',
        selector_equivalence='Both original slot13 variants request the same entry and sustain action/row/layers; CE03E0 semantic name not assigned',
        actual_slot13_dispatch='Main AF8B source definition+3D8 ->80A5ADBF entry15 owner33D3 selector13; AFE2B0 ->FA6420 slot+198 ->B04280 ->CCAA20; actual state1 to2 invokes this stage',
        native_gate='AFF9 key8B399753 bound via wrapperF120 to mainAF8B+4128; accessorA598 owner2E05 selector5 ->B05580 signed byte actor+6F0; source start admits1/2, finish admits0',
        work_completion='CCE410 constant -1 does not override row duration: B3420/B26C0/3D9F20/D78E20 sets frames-minus-one/30*rowScale and rate1; work countdown zero ->10EA430 end/remove/increment parent; serial G2 resumes G3',
        native_work_frame_order='Update first; already-zero clock completes; decrement of positive clock alone does not complete in the same native update',
        native_image_version='245048.26.10.05.2202.v500_live.main',native_image_sha256=native.sha256,
        current_245114_native_code_verified=False,complete_D2_scheduler_replayed=False,original_cross_stage_layer_instance_inheritance_recovered=False)


def run(out):
    out=out.resolve();root=out.parent;routes=Routes()
    plans={key:routes.plan(row,{})for key,row in [('entry',1677),('sustain',1669)]}
    assert plans['entry']['layers']==plans['sustain']['layers'] and plans['entry']['secondary_layers']==plans['sustain']['secondary_layers']
    assert plans['entry']['duration_scale']==plans['sustain']['duration_scale']==1
    assert [(r['id'],r['source_clip'])for r in plans['entry']['layers']]==[(14,'80A8AAE3')]
    tags={'80C3AC72','80C3ABDE','80A8AAE2','80A8AAD8','80A8AAE3','80A8AB18','80A8AB1B','80A8AB1E'}
    ArtifactStore().depend_on([EV/'raw',IMAGE.parent,root]);out.mkdir(parents=True,exist_ok=True);(out/'raw').mkdir(exist_ok=True)
    current={}
    for directory in ('current-source','current-control-support'):
        proof=read(root/directory/'verification.json');assert proof['before_after_source_unchanged'] and proof['extraction_returncode']==0
        for row in proof['records']:current[row['tag']]=Path(row['path'])
    equivalent=[]
    for tag in sorted(tags|{'80C304B0','80C3ACBF','80C2FF98','80C2FFB7','80C2FF9B','80C2FF9D'}):
        p=current[tag];assert p.read_bytes()==(EV/'raw'/(tag+'.bin')).read_bytes(),tag
        equivalent.append(dict(tag=tag,path=str(p),sha256=digest(p),bytes=p.stat().st_size,byte_identical_to_frozen_backend_input=True))
    rows={}
    for p in (EV/'raw').glob('extraction_*.json'):
        for row in read(p):
            tag=row.get('hash','').upper()
            if tag in tags and row.get('status')=='extracted' and row['sha256']==digest(EV/'raw'/(tag+'.bin')):rows[tag]=row
    assert tags==set(rows)
    for tag in tags:(out/'raw'/(tag+'.bin')).write_bytes(current[tag].read_bytes())
    write(out/'extraction_receipt.json',[rows[k]for k in sorted(rows)])
    write(out/'body_action_bindings.json',dict(source_version='245048.26.10.05.2202.v500_live.main',profiles=[]))
    exp=Exporter(out,IMAGE,BOOTSTRAP,publish_contacts=False);prepare_mode3(exp.vm)
    contract=original_contract(out,exp.decoder.native);write(root/'source-phase-contract.json',contract)
    curves={tag:encode_curve(exp.decoder.read_raw(tag),exp.decoder.rig)for tag in sorted(tags-{'80C3AC72','80C3ABDE'})}
    layers=[]
    for row in plans['entry']['secondary_layers']:
        assert row['literal_weight']==1 and row['input_kind']==3 and len(row['pool_rows'])==1
        handle=routes.secondary_clip(row['pool_rows'][0]['bank_row']);data=exp.decoder.read_raw(handle['clip']);target=resource(data,0x50)
        assert authored_mode(data)==3
        layers.append(dict(layer_id=row['id'],source_node=row['node_offset'],vector_parameter=row['vector_parameter'],weight=1,**handle,
            source_points=[list(struct.unpack_from('<2f',data,p))for p in typed(data,target[1],8,0x80808B3F)],
            source_triangles=[list(data[p:p+3])for p in typed(data,target[1]+16,6,0x80808B3B)]))
    assert [(r['layer_id'],r['clip'])for r in layers]==[(12,'80A8AB18'),(37,'80A8AB1B'),(38,'80A8AB1E')]
    original_call=exp.vm.call;prepared=[]
    def capture(entry,registers,stack_args=b''):
        result=original_call(entry,registers,stack_args)
        if entry==0x16E22C0:
            count=struct.unpack('<I',exp.vm.u.mem_read(exp.vm.JOB+0x70,4))[0]
            prepared.append([bytes(exp.vm.u.mem_read(exp.vm.JOB+0x80+i*0xD0,0xD0)).hex()for i in range(count)])
        return result
    exp.vm.call=capture;cases=[]
    for sustain,pframe,oframe,directions in [(False,0,0,[[0,0]]*3),(False,12.25,12.25,[[.3,-.4],[.2,-.1],[.2,-.1]]),
        (False,28,28,[[-.7,.3],[-.2,.6],[-.2,.6]]),(True,0,0,[[0,0]]*3),
        (True,1.25,47.5,[[.6,-.2],[.4,-.3],[.4,-.3]]),(True,1.5,99.5,[[-1,1],[-.8,.7],[-.8,.7]])]:
        primary='80A8AAD8' if sustain else '80A8AAE2'
        stack=[dict(layer_id=0,weight=1.,sources=[dict(clip=exp.decoder.read_raw(primary),frame=pframe,weight=1.)]),
               dict(layer_id=14,weight=1.,sources=[dict(clip=exp.decoder.read_raw('80A8AAE3'),frame=oframe,weight=1.)])]
        selected=[]
        for layer,direction in zip(layers,directions):
            data=exp.decoder.read_raw(layer['clip']);samples=pose_sample(exp.vm,data,direction)['samples'];selected.append(samples)
            stack.append(dict(layer_id=layer['layer_id'],weight=1.,sources=[dict(clip=data,**s)for s in samples]))
        controls,_=exp.vm.sample_stack(exp.decoder.rig,stack);before,_=exp.decoder.vm.solve(controls);jobs=exp.vm.build_stack(stack)
        if jobs:raise ValueError('Chaos has authored auxiliary requiring a separately proven live target')
        full,proof=exp.vm.solve_stack(stack,before,{},preserve_bone=exp.parent,first_person=False)
        tracks=exp.tracks(np.asarray([full]),np.asarray([pframe*20/30]),True)
        cases.append(dict(sustain=sustain,primary_frame=pframe,overlay_frame=oframe,primary_seconds=pframe/30,overlay_seconds=oframe/30,
            directions=directions,selected=selected,controls=controls.tolist(),primary=before.tolist(),completed=full.tolist(),
            tracks={k:v[0][1:]for k,v in tracks.items()},auxiliary=proof,prepared_auxiliary_rows=prepared[-1]))
        print('CHAOS_ORIGINAL_CASE',len(cases),sustain,pframe,oframe,flush=True)
    assert all(c['prepared_auxiliary_rows']==cases[0]['prepared_auxiliary_rows']for c in cases)
    rig=schema(exp.decoder.rig,exp.decoder.skeleton);rig['default_auxiliary_rows']=cases[0]['prepared_auxiliary_rows']
    rig['default_auxiliary_proof']=dict(source_collected_rows=0,source_entries=['519D60','16E22C0','16E0850'],
        source_image_sha256=exp.decoder.native.sha256,actual_source_layers=5,original_complete_output_cases=len(cases),MC_external_terrain_and_aim_weights=0)
    clocks={tag:clip_duration(exp.decoder.read_raw(tag))for tag in ('80A8AAE2','80A8AAD8','80A8AAE3')}
    profile=dict(schema=1,kind='native_chaos_reach_entry_sustain_controls',inventory_hash=1081893461,
        source_actor='80C304B0',stages=dict(entry=dict(action='37F45304',bank_row=1677,route_index=1135,clip='80A8AAE2',duration_seconds=clocks['80A8AAE2'],loop=False),
            sustain=dict(action='28E29FBA',bank_row=1669,route_index=1133,clip='80A8AAD8',duration_seconds=clocks['80A8AAD8'],loop=True)),
        overlay=dict(layer_id=14,clip='80A8AAE3',duration_seconds=clocks['80A8AAE3'],clock=plans['entry']['layers'][0]['clock']),
        source_rig=rig,weapon_parent=exp.parent,weapon_locator=exp.locator.tolist(),curves=curves,secondary_layers=layers,
        parameter_program=dict(parameters={k:routes.program['parameters'][k]for k in ('1:209','1:1','1:5')}),source_routes=plans,
        phase_contract=contract,current_source_version=read(root/'current-control-support/source_lock.json')['exe_version'],
        current_source_byte_equivalence=equivalent,authored_auxiliary_jobs=0,
        MC_bindings=dict(admission='actual server-paid Chaos beam lifecycle; this is not the native actor+6F0 state machine',
            stage_time='MC new presentation begins source AAE2 at time0; original28/30s action completion then AAD8, never existing MC release8 timing',
            direction='actual MC forward/left intent to original engine4 input1:209; independent original1:1 and1:5 filters',
            layer_lifetime='MC explicitly allocates new independent AAE3 clock on each presentation stage; native cross-stage shared instance inheritance remains unrecovered'),
        clock_consumer_provenance=dict(raw_mode_speed_flags='Current245114 FFB7 bytes verified equal to245048 source',
            arithmetic='Existing source_layer_driver / NativeAnimationLayerClock adapter; original0104C9D0 reference is SK2999, not245048',
            current_245114_clock_consumer_verified=False),
        admission=dict(production_admitted=False,current_245114_reader_verified=False,
            missing=['Current245114 native main getter registration and actual dispatcher',
                     'Current245114 Work18/action-clock and sequential-group completion readers',
                     'Current245114 clip-layer clock consumer and cross-stage instance lifecycle']),
        client_verified=False,visual_acceptance=False)
    write(out/'chaos_reach_controls.json',profile);write(out/'oracles.json',dict(source_image_sha256=exp.decoder.native.sha256,cases=cases))
    print('CHAOS_CONTROLS_READY',len(curves),len(cases),(out/'chaos_reach_controls.json').stat().st_size,flush=True)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);run(p.parse_args().out)
