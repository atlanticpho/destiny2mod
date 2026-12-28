"""Stage Daybreak's owned glide-activation controls and named action input.

Uses the retained current executable and authenticated source bytes. This is
not a body-time/direction image grid: the three original direction filters and
their source control curves remain separate until the runtime compositor.
"""
import argparse, base64, hashlib, json, struct, sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),
             str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from artifact_store import ArtifactStore
from catalog_body_actions import EV,ASSETS,read,write,digest
from source_hunter_golden_export import IMAGE,BOOTSTRAP
from export_catalog_body_actions import Exporter
from source_super_route_composition import Routes
from current_auxiliary_channels import parse_named_channels,CurrentNamedChannelsVM,evaluate_named_channels
from current_auxiliary_pose import parse_source_rows,evaluate_rows
from current_pose_space import sample as pose_space_sample,authored_mode
from current_pose_selection import groups,reference_mask
from source_activity_layers import parameter
from source_activity_phase import phase_at_source_frame,clip_duration
from source_layer_driver import advance
from source_control_rig import schema
from trace_action_graph import typed
from trace_player import resource
import current_control_codec as codec
from stage_daybreak_air_motion import prepare_mode3

def encode_curve(data,rig):
    parsed=codec.parse_clip(data);frames=parsed['frames'];axis=np.linspace(0,1,max(1,(frames-1)*4+1))
    values=[];presence=None
    for phase in axis:
        value,mask=codec.evaluate_clip(parsed,float(phase*(frames-1)))
        if presence is None:presence=mask
        elif not np.array_equal(presence,mask):raise ValueError('Source component ownership changed')
        values.append(value)
    values=np.stack(values).astype('<f4');components={}
    for k,(name,selection) in enumerate((('scale',slice(7,8)),('rotation_xyzw',slice(0,4)),('translation',slice(4,7)))):
        ids=np.flatnonzero(presence[k]).tolist()
        payload=values[:,ids,selection].tobytes()
        components[name]=dict(control_indices=ids,values_f32_le_base64=base64.b64encode(payload).decode())
    accepted=reference_mask(groups(data),groups(rig,True))[0]
    return dict(schema=1,source_header=dict(channels=parsed['channel_span'],composition_mode_raw=data[0x181]),
        source_duration_seconds=(frames-1)/30,phase_axis=axis.tolist(),components=components,
        absent_components_omitted=True,codec_component_order=list(components),source_frames=frames,
        source_sha256=hashlib.sha256(data).hexdigest(),accepted_controls=accepted)

def run(out):
    old=read(ASSETS/'guardian_animations/warlock/daybreak_row_1426.json');plan=old['source_route'];routes=Routes();table=routes.table
    if (old['source_clip'],plan['bank_row'],plan['route_index'])!=('80A8A738',1426,930):raise ValueError('Foreign source activity')
    layers=[];families=typed(table,24,24,0x808028F6)
    for index,node,vector in ((6,104760,'1:1'),(7,108160,'1:3'),(8,110896,'1:4')):
        handles=typed(table,node+16,8,0x8080290C);handle=routes.secondary_clip(struct.unpack_from('<I',table,handles[0])[0])
        if len(handles)!=1 or table[node+32]!=2 or parameter(table,node+40)!='0:27' or table[node+48]!=3 or parameter(table,node+50)!=vector:
            raise ValueError('Changed selected activation secondary')
        layers.append(dict(layer_id=struct.unpack_from('<H',table,families[index]+20)[0],source_node=node,vector_parameter=vector,**handle))
    tags={'80C3AC72','80C3ABDE',old['source_base'],old['source_clip']}|{r['source_clip'] for r in plan['layers']}|{r['clip'] for r in layers}
    ArtifactStore().depend_on([EV/'raw',IMAGE.parent,out.parent.parent])
    out.mkdir(parents=True,exist_ok=True);(out/'raw').mkdir(exist_ok=True)
    rows={}
    for manifest in (EV/'raw').glob('extraction_*.json'):
        for r in read(manifest):
            if r.get('hash','').upper() in tags and r.get('status')=='extracted':
                tag=r['hash'].upper()
                if r['sha256']==digest(EV/'raw'/(tag+'.bin')):rows[tag]=r
    if tags-set(rows):raise ValueError('Unauthenticated source '+str(tags-set(rows)))
    for tag in tags:(out/'raw'/(tag+'.bin')).write_bytes((EV/'raw'/(tag+'.bin')).read_bytes())
    write(out/'extraction_receipt.json',[rows[k] for k in sorted(rows)])
    write(out/'body_action_bindings.json',dict(source_version=old['source_version'],profiles=[]))
    exp=Exporter(out,IMAGE,BOOTSTRAP,publish_contacts=False);prepare_mode3(exp.vm)
    raw=exp.decoder.read_raw(old['source_clip']);named=parse_named_channels(raw)
    scalar=named['names'].tolist().index(int('114CDC1E',16))
    vm=CurrentNamedChannelsVM(exp.decoder.native);vm.bind(raw,named)
    scalar_values=[];errors=[]
    for frame in range(named['frames']):
        actual=vm.sample_named(named,float(frame),0x7FC0A5A5);expected=evaluate_named_channels(named,float(frame))
        error=float(np.max(np.abs(actual-expected)));errors.append(error)
        if error>2e-7:raise ValueError('Current native named curve differs')
        scalar_values.append(float(actual[scalar,0]))
    body_rig=schema(exp.decoder.rig,exp.decoder.skeleton)
    curves={}
    for tag in sorted(tags-{'80C3AC72','80C3ABDE'}):
        data=exp.decoder.read_raw(tag);curves[tag]=encode_curve(data,exp.decoder.rig)
    for layer in layers:
        data=exp.decoder.read_raw(layer['clip']);target=resource(data,0x50)
        if authored_mode(data)!=3:raise ValueError('Activation direction is not original mode3')
        layer['source_points']=[list(struct.unpack_from('<2f',data,p)) for p in typed(data,target[1],8,0x80808B3F)]
        layer['source_triangles']=[list(data[p:p+3]) for p in typed(data,target[1]+16,6,0x80808B3B)]
    contacts,evidence=exp.contacts('super_2274196886',old['source_base'])
    checks=[];base_controls,_=exp.base_pose(old['source_base'])
    original_call=exp.vm.call;prepared=[]
    def capture(entry,registers,stack_args=b''):
        result=original_call(entry,registers,stack_args)
        if entry==0x16E22C0:
            count=struct.unpack('<I',exp.vm.u.mem_read(exp.vm.JOB+0x70,4))[0]
            prepared.append([bytes(exp.vm.u.mem_read(exp.vm.JOB+0x80+i*0xD0,0xD0)).hex() for i in range(count)])
        return result
    exp.vm.call=capture
    for frame,direction in ((0,[0.,0.]),(19.25,[.3,-.4]),(40.5,[-.6,.2]),(70,[1.,0.])):
        phase=phase_at_source_frame(frame,raw);weight=float(evaluate_named_channels(named,min(70.,phase*71))[scalar,0])
        stack=[dict(layer_id=0,weight=1.,sources=[dict(clip=raw,frame=frame,weight=1.)])]
        for layer in plan['layers']:
            data=exp.decoder.read_raw(layer['source_clip']);sample=min(struct.unpack_from('<H',data,0x140)[0]-1,advance(layer['clock'],0,clip_duration(data),0,new=True,parameter=phase)*30)
            stack.append(dict(layer_id=layer['id'],weight=layer['effective_weight'],sources=[dict(clip=data,frame=sample,weight=1.)]))
        for i,layer in enumerate(layers):
            data=exp.decoder.read_raw(layer['clip']);coordinate=[v/(i+1) for v in direction]
            selected=pose_space_sample(exp.vm,data,coordinate)['samples']
            stack.append(dict(layer_id=layer['layer_id'],weight=float(np.clip(weight,0,1)),sources=[dict(clip=data,**r) for r in selected]))
        controls,_=exp.vm.sample_stack(exp.decoder.rig,stack,initial=base_controls if raw[0x181] else None)
        before,_=exp.decoder.vm.solve(controls);owner=exp.vm.compose_target(before[exp.parent],exp.locator);targets={}
        auxiliary=exp.vm.build_stack(stack)
        for row in auxiliary:
            parent,space,flags,key=struct.unpack_from('<hBBI',row,16)
            if space==3 and (space,key) in contacts:targets[(space,key)]=(exp.vm.compose_target(owner,contacts[(space,key)]),-1)
            elif space==0 and key in exp.body_sockets:
                local,bone=exp.body_sockets[key];targets[(space,key)]=(exp.vm.compose_target(before[bone],local),bone)
            else:raise ValueError('Unbound original owned auxiliary target')
        after,proof=exp.vm.solve_stack(stack,before,targets,preserve_bone=exp.parent,first_person=False)
        tracks=exp.tracks(np.asarray([after]),np.asarray([frame*20/30]),True)
        checks.append(dict(frame=frame,phase=phase,action_curve=weight,directions=[[v/(i+1) for v in direction] for i in range(3)],controls=controls.tolist(),primary=before.tolist(),completed=after.tolist(),tracks={k:v[0][1:] for k,v in tracks.items()},auxiliary_rows=[r.hex() for r in auxiliary],prepared_auxiliary_rows=prepared[-1],auxiliary=proof))
        if len(checks)==1:
            executed={}
            for function in (0x9E57A0,0x16E81B0,0x16E8380):
                blocks=exp.vm.n.groups[function];code=[]
                for begin,end,_ in blocks:
                    for ins in exp.vm.n.md.disasm(exp.vm.n.image[begin:end],0x140000000+begin):
                        rva=ins.address-0x140000000;count=exp.vm.instructions[rva]
                        if count:code.append(dict(rva=f'{rva:08X}',count=count,raw_hex=ins.bytes.hex(),instruction=ins.mnemonic+' '+ins.op_str))
                executed[f'{function:08X}']=code
            write(out/'first-case-executed-default-post.json',dict(frame=frame,functions=executed,source_image_sha256=exp.decoder.native.sha256))
    current=out.parent/'current-activation-source'
    verification=read(current/'verification.json')
    if verification['extraction_returncode'] or not verification['before_after_source_unchanged']:
        raise ValueError('Current selected source extraction is not verified')
    equivalent=[]
    for tag in sorted(curves):
        current_bytes=(current/'raw'/(tag+'.bin')).read_bytes()
        if current_bytes!=exp.decoder.read_raw(tag):raise ValueError('Current source changed relative to original executable backend '+tag)
        equivalent.append(dict(tag=tag,bytes=len(current_bytes),sha256=hashlib.sha256(current_bytes).hexdigest(),identical=True))
    if any(c['prepared_auxiliary_rows']!=checks[0]['prepared_auxiliary_rows'] for c in checks):
        raise ValueError('Default auxiliary task schema changed with source inputs')
    body_rig['default_auxiliary_rows']=checks[0]['prepared_auxiliary_rows']
    body_rig['default_auxiliary_proof']=dict(source_collected_rows=0,source_entries=['519D60','16E22C0','16E0850'],
        source_image_sha256=exp.decoder.native.sha256,actual_source_layers=6,original_complete_output_cases=len(checks),
        MC_external_terrain_and_aim_weights=0)
    manifest=dict(schema=1,kind='native_daybreak_glide_activation_controls',inventory_hash=2274196886,bank_row=1426,route_index=930,
        primary_clip=old['source_clip'],source_rig=body_rig,weapon_parent=exp.parent,weapon_locator=exp.locator.tolist(),
        parameter_program=dict(parameters={k:routes.program['parameters'][k] for k in ('1:209','1:1','1:3','1:4')}),
        action_input=dict(parameter='0:27',input_hash='114CDC1E',source_frames=71,values=scalar_values,
            source_time='min(clamp(selected_activity_phase,0,1)*source_frame_count,source_frame_count-1)',
            current_consumers=['51CBA0','51A9D0','60F270'],current_native_executed=True,maximum_error=max(errors)),
        base_layers=plan['layers'],secondary_layers=layers,curves=curves,
        physical_contacts=[dict(space=space,key=f'{key:08X}',local_srt=val.tolist()) for (space,key),val in contacts.items()],
        current_source_version=verification['source_version'],current_source_byte_equivalence=equivalent,
        original_air_scheduler_recovered=False,physics_coefficients_recovered=False,client_verified=False)
    write(out/'daybreak_activation_controls.json',manifest)
    write(out/'original-control-auxiliary-oracles.json',dict(source_image_sha256=exp.decoder.native.sha256,cases=checks))
    write(out/'README.txt.json',dict(output_bytes=sum(p.stat().st_size for p in out.rglob('*') if p.is_file()),source_identity='retained authenticated current source and executable',MC_launched=False))
    print('DAYBREAK_ACTIVATION',len(curves),'source control curves',len(checks),'original full rig/auxiliary cases',flush=True)

def install(out):
    row=read(out/'daybreak_activation_controls.json');proof=read(out.parent/'finite/activation-runtime-check.json')
    if (row['inventory_hash'],row['bank_row'],row['route_index'],row['primary_clip'])!=(2274196886,1426,930,'80A8A738'):
        raise ValueError('Foreign activation publication')
    if not proof['all_original_comparison_passed'] or proof['original_cases']!=4 or proof['original_output_values']!=324:
        raise ValueError('Actual Java source control/rig/auxiliary consumer has not passed its independent reference')
    destination=ASSETS/'warlock/daybreak_activation_controls.json';write(destination,row)
    path=ASSETS/'warlock/daybreak_air_profiles.json';profiles=read(path);activation=profiles['profiles'][0]['actions']['glide_activate']
    if (activation['source_bank_row'],activation['source_clip'])!=(1426,'80A8A738'):
        raise ValueError('Different actual source activation profile')
    activation['runtime_dynamic']=dict(resource='destiny2mod:warlock/daybreak_activation_controls.json',
        source_layer_ids=[0,5,10,36,37,38],action_parameter='0:27',action_input_hash='114CDC1E',
        direction_parameters=['1:1','1:3','1:4'],consumer='NativeWarlockSuperMotion.dynamicCycle',
        native_current_rig_and_auxiliary=True,original_D2_input_publisher_replayed=False,
        host_binding='actual selected glide activation elapsed; actual MC forward/left input; source curves, independent filters, controls, rig and default auxiliary')
    activation['remaining_inputs']=[dict(kind='original_airborne_clock',reason='Actual selected MC glide action elapsed is bound; original D2 main activity scheduler remains unrecovered'),
        dict(kind='original_input_publisher',parameter='1:209',reason='Actual MC forward/left intent is bound; D2 character input publisher is not replayed')]
    activation['dynamic_control_layers_installed']=True;write(path,profiles)
    dynamic_path=ASSETS/'warlock/daybreak_air_motion.json';dynamic=read(dynamic_path)
    dynamic['remaining_inputs']=[value for value in dynamic.get('remaining_inputs',[]) if 'action0:27' not in value]
    write(dynamic_path,dynamic)
    write(out/'installation.json',dict(installed_resources=['warlock/daybreak_activation_controls.json','warlock/daybreak_air_profiles.json','warlock/daybreak_air_motion.json'],
        payload_bytes=destination.stat().st_size,payload_sha256=digest(destination),preserved_existing_model_and_action_tracks=True,MC_launched=False,client_verified=False))

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);p.add_argument('--install-only',action='store_true');args=p.parse_args()
    (install if args.install_only else run)(args.out)
