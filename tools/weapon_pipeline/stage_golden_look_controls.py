"""Golden's actual selected body, original 41/42 look controls and primary rig.

Store sparse source-control curves, not a Cartesian body-time/look output grid.
Original source composition and body descriptors remain runtime consumers.
"""
import argparse, base64, hashlib, importlib.util, json, math, os, struct, subprocess, sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from source_hunter_golden_export import GoldenExporter,DEFAULT,IMAGE,BOOTSTRAP
from check_native_hunter_golden_pose_source import selected_rows
from golden_body_route_context import selected_contexts,verify_context
from catalog_body_actions import EV,ASSETS
from current_pose_space import sample as coordinate_sample,authored_mode
from source_activity_phase import phase_at_source_frame,clip_duration
from source_layer_driver import advance
from source_current_body_rig import evaluate
from trace_action_graph import typed
from trace_player import resource
from current_pose_selection import groups,reference_mask
from source_control_rig import schema
from stage_daybreak_air_motion import prepare_mode3
from artifact_store import ArtifactStore
import current_control_codec as codec
import probe_current_default_solver as solver

PREVIOUS=Path('E:/destiny2mod-workspace/research/runs/solar-super-feedback-20261025/continuation-20261026e/golden-tp')

def digest(raw):return hashlib.sha256(raw).hexdigest()
def write(path,value):path.write_text(json.dumps(value,ensure_ascii=False,separators=(',',':'))+'\n',encoding='utf8')

def curve(raw,rig,density=4):
    parsed=codec.parse_clip(raw);frames=parsed['frames'];axis=np.linspace(0,1,max(1,(frames-1)*density+1))
    values=[];presence=None
    for phase in axis:
        value,mask=codec.evaluate_clip(parsed,float(phase*(frames-1)))
        if presence is None:presence=mask
        elif not np.array_equal(presence,mask):raise ValueError('Source mask changed through curve')
        values.append(value)
    values=np.stack(values).astype('<f4');components={}
    for kind,(name,selection) in enumerate((('scale',slice(7,8)),('rotation_xyzw',slice(0,4)),('translation',slice(4,7)))):
        indices=np.flatnonzero(presence[kind]).tolist()
        components[name]=dict(control_indices=indices,values_f32_le_base64=base64.b64encode(values[:,indices,selection].tobytes()).decode())
    return dict(schema=1,source_header=dict(channels=parsed['channel_span'],composition_mode_raw=raw[0x181]),
        source_duration_seconds=(frames-1)/30,phase_axis=axis.tolist(),components=components,
        absent_components_omitted=True,codec_component_order=list(components),source_frames=frames,
        source_sha256=digest(raw),accepted_controls=reference_mask(groups(raw),groups(rig,True))[0],samples_per_source_frame=density)

def run(out):
    ArtifactStore().depend_on([out.parent.parent,PREVIOUS,IMAGE.parent])
    out.mkdir(parents=True,exist_ok=True)
    spec=importlib.util.spec_from_file_location('golden_tp_native_probe',PREVIOUS/'golden_tp_look_probe.py')
    probe=importlib.util.module_from_spec(spec);spec.loader.exec_module(probe)
    selected,rows,routes=selected_rows();contexts=selected_contexts(selected);raw_look={p.stem:p.read_bytes() for p in(PREVIOUS/'current-source/raw').glob('*.bin')}
    exp=GoldenExporter(DEFAULT/'activation-converted',IMAGE,BOOTSTRAP,publish_contacts=False)
    prepare_mode3(exp.vm)
    source={};curves={};domain={};families={}
    def get(tag):
        if tag not in source:
            source[tag]=raw_look.get(tag) or exp.decoder.read_raw(tag)
        return source[tag]
    installed=json.loads((ASSETS/'guardian_super_motion_routes.json').read_text(encoding='utf8'))
    for name,row in installed['clips'].items():
        if row.get('inventory_hash')!=375052468 or row['bank_row'] not in rows:continue
        bank=row['bank_row'];selected_row=rows[bank]
        if bank==1492:continue # Its independent ADC2 sprint source remains its existing runtime owner.
        # The original normal-look two-family selector has no invented gun-type
        # aliases: execute B1's actual bank mapping for this selected source.
        picked=[probe.family(raw_look['80C2FFB1'],routes,bank,which) for which in (0,1)]
        if any(value is None for value in picked):continue
        family=[]
        for layer_id,value in zip((41,42),picked):
            raw=get(value['clip']);target=resource(raw,0x50)
            if authored_mode(raw)!=3:raise ValueError('Unsupported Golden current normal-look sampling mode')
            family.append(dict(layer_id=layer_id,**value,
                source_points=[list(struct.unpack_from('<2f',raw,p)) for p in typed(raw,target[1],8,0x80808B3F)],
                source_triangles=[list(raw[p:p+3]) for p in typed(raw,target[1]+16,6,0x80808B3B)]))
        domain[str(bank)]=dict(bank=bank,clip=name,primary=selected_row['source_clip'],duration_scale=selected_row['plan']['duration_scale'],
                              layers=selected_row['plan']['layers'],look_layers=family)
        verify_context(domain[str(bank)],contexts[bank],routes)
        get(selected_row['source_clip'])
        for layer in selected_row['plan']['layers']:get(layer['source_clip'])
    primaries={row['primary'] for row in domain.values()}
    looks={layer['clip'] for row in domain.values() for layer in row['look_layers']}
    # Actual body clocks can land between source frames. Only those curves
    # need the denser interpolation; look clips always select authored integer
    # pose knots through 3E0870 and do not need repeated intermediate samples.
    for tag,raw in source.items():curves[tag]=curve(raw,exp.decoder.rig,1 if tag in looks else 8 if tag in primaries else 4)
    contacts,sockets=exp.contacts('super_375052468','80A8A62E')
    # Keep one independent source-complete fixture for aux/IK, and nine finite
    # cases for Java primary-rig parity. Nothing here launches a client.
    cases=[];complete=[];composition=[];prepared=[];original_call=exp.vm.call
    def capture(entry,registers,stack_args=b''):
        value=original_call(entry,registers,stack_args)
        if entry==0x16E22C0:
            count=struct.unpack('<I',exp.vm.u.mem_read(exp.vm.JOB+0x70,4))[0]
            prepared.append([bytes(exp.vm.u.mem_read(exp.vm.JOB+0x80+i*0xD0,0xD0)).hex() for i in range(count)])
        return value
    exp.vm.call=capture
    points=((36,0.,0.,-.7,7.25,0.),(36,1.,.2,0.,7.25,5.),(64,1.,0.,.7,7.25,5.),(37,0.,-.3,.1,7.25,0.),
            (37,.4,1.6,1.8,19.375,2.25),(67,.65,-1.3,-1.7,12.125,3.375),(64,.35,.2,.15,17.37,4.125))
    for bank,ads_weight,yaw,pitch,source_frame,ads_frame in points:
        ads=ads_weight>0
        row=domain[str(bank)];raw=get(row['primary']);frame=min(source_frame,curves[row['primary']]['source_frames']-1)
        progress=phase_at_source_frame(frame,raw,duration_scale=row['duration_scale'])
        layers=[dict(layer_id=0,weight=1.,sources=[dict(clip=raw,frame=frame,weight=1.)])]
        for layer in row['layers']:
            if layer['id']==47:
                if not ads:continue
                time=ads_frame;weight=ads_weight
            else:
                data=get(layer['source_clip']);time=min(curves[layer['source_clip']]['source_frames']-1,advance(layer['clock'],0,clip_duration(data),0,new=True,parameter=progress)*30);weight=layer['effective_weight']
            layers.append(dict(layer_id=layer['id'],weight=weight,sources=[dict(clip=get(layer['source_clip']),frame=time,weight=1.)]))
        for layer in row['look_layers']:
            data=get(layer['clip']);picked=coordinate_sample(exp.vm,data,[yaw,pitch])['samples']
            layers.append(dict(layer_id=layer['layer_id'],weight=1.,sources=[dict(clip=data,**v) for v in picked]))
        controls,_=exp.vm.sample_stack(exp.decoder.rig,layers)
        by_hash={digest(data):tag for tag,data in source.items()}
        composition.append(dict(bank=bank,layers=[dict(id=l['layer_id'],weight=l['weight'],sources=[dict(tag=by_hash[digest(v['clip'])],frame=v['frame'],weight=v['weight']) for v in l['sources']]) for l in layers],expected=controls.tolist()))
        if bank==37:
            for stop in range(1,len(layers)):
                prefix=layers[:stop];value,_=exp.vm.sample_stack(exp.decoder.rig,prefix)
                composition.append(dict(bank=bank,prefix_layers=stop,layers=[dict(id=l['layer_id'],weight=l['weight'],sources=[dict(tag=by_hash[digest(v['clip'])],frame=v['frame'],weight=v['weight']) for v in l['sources']]) for l in prefix],expected=value.tolist()))
        # 22E510(angles) is an actual direction (forward cos(yaw)cos(pitch),
        # left sin(yaw)cos(pitch), up sin(pitch)), not an xyzw quaternion.
        direction=np.asarray([math.cos(yaw)*math.cos(pitch),math.sin(yaw)*math.cos(pitch),math.sin(pitch),0],dtype='<f4')
        exp.decoder.vm.u.mem_write(solver.CONTEXT+0x50,direction.tobytes()*2)
        before,proof=exp.decoder.vm.solve(controls);portable=evaluate(schema(exp.decoder.rig,exp.decoder.skeleton),controls,direction,direction)
        portable[np.sum(before[:,:4]*portable[:,:4],axis=1)<0,:4]*=-1
        error=float(np.max(np.abs(before-portable)))
        if error>1e-5:raise ValueError('Current pure body math differs '+str(error))
        owner=exp.vm.compose_target(before[exp.parent],exp.locator);targets={}
        jobs=exp.vm.build_stack(layers)
        for job in jobs:
            parent,space,flags,key=struct.unpack_from('<hBBI',job,16)
            if space==3 and (space,key) in contacts:targets[(space,key)]=(exp.vm.compose_target(owner,contacts[(space,key)]),-1)
            elif space==0 and key in exp.body_sockets:
                local,bone=exp.body_sockets[key];targets[(space,key)]=(exp.vm.compose_target(before[bone],local),bone)
            else:raise ValueError('Unbound Golden source auxiliary target')
        after,aux=exp.vm.solve_stack(layers,before,targets,preserve_bone=exp.parent,first_person=False)
        aligned=after.copy();aligned[np.sum(before[:,:4]*after[:,:4],axis=1)<0,:4]*=-1
        tracks=exp.tracks(np.asarray([after]),np.asarray([frame*20/30]),True)
        complete.append(dict(bank=bank,ads=ads,yaw=yaw,pitch=pitch,jobs=[j.hex() for j in jobs],prepared_auxiliary_rows=prepared[-1],preserve_bone=exp.parent,
            targets=[dict(space=k[0],key=f'{k[1]:08X}',srt=v[0].tolist(),parent=v[1]) for k,v in targets.items()],
            primary_completed_max_component=float(np.max(np.abs(aligned-before))),changed_bones=np.flatnonzero(np.max(np.abs(aligned-before),axis=1)>1e-6).tolist(),
            primary=before.tolist(),completed=after.tolist(),tracks={k:v[0][1:] for k,v in tracks.items()},auxiliary=aux))
        cases.append(dict(bank=bank,ads=ads,ads_weight=ads_weight,ads_phase=ads_frame/(curves['80A8A724']['source_frames']-1),yaw=yaw,pitch=pitch,frame=frame,direction=direction.tolist(),controls=controls.tolist(),expected=before.tolist(),
                          python_max_error=error,proof=proof))
    for weight in (0.,.4,1.):
        layers=[dict(layer_id=0,weight=1.,sources=[dict(clip=get('80A8A62E'),frame=0.,weight=1.)]),
                dict(layer_id=10,weight=weight,sources=[dict(clip=get('80A8AD36'),frame=0.,weight=1.)])]
        controls,_=exp.vm.sample_stack(exp.decoder.rig,layers)
        composition.append(dict(mode2_weight=weight,layers=[dict(id=l['layer_id'],weight=l['weight'],sources=[dict(tag=by_hash[digest(v['clip'])],frame=v['frame'],weight=v['weight']) for v in l['sources']]) for l in layers],expected=controls.tolist()))
    body_rig=schema(exp.decoder.rig,exp.decoder.skeleton)
    if any(rows!=prepared[0] for rows in prepared):raise ValueError('Golden default auxiliary schema changed with pose')
    body_rig['default_auxiliary_rows']=prepared[0]
    body_rig['default_auxiliary_proof']=dict(source_collected_rows=0,source_entries=['519D60','16E22C0','16E0850'],source_image_sha256=exp.decoder.native.sha256,original_complete_output_cases=len(complete),MC_external_terrain_and_aim_weights=0)
    manifest=dict(schema=1,kind='native_golden_current_look_controls',inventories=[375052468,375052469],
        rig=body_rig,weapon_parent=exp.parent,weapon_locator=exp.locator.tolist(),
        curves=curves,routes=domain,
        parameter_program=json.loads((ASSETS/'native_skills/hunter/golden_gun/aim.json').read_text(encoding='utf8'))['parameter_program'],
        physical_contacts=[dict(space=k[0],key=f'{k[1]:08X}',local_srt=v.tolist()) for k,v in contacts.items()],
        source_version=selected['source_version'],native_actor_controller_weights_recovered=False,
        MC_input_policy='Actual Golden owner and selected native body cycle own active normal-look endpoint; entity body-relative actual view direction; source controller-transition producer remains unresolved')
    write(out/'golden_look_controls.json',manifest)
    write(out/'current_body_rig_oracles.json',dict(schema=1,rig=manifest['rig'],cases=cases))
    write(out/'golden_auxiliary_oracles.json',dict(source_rig=body_rig,cases=complete))
    write(out/'golden_control_stack_oracles.json',dict(cases=composition))
    print(json.dumps(dict(routes=len(domain),curves=len(curves),bytes=(out/'golden_look_controls.json').stat().st_size,
        max_primary_error=max(v['python_max_error'] for v in cases),auxiliary_changed=[dict(bank=v['bank'],jobs=len(v['jobs']),max_error=v['primary_completed_max_component']) for v in complete])))

def publish(out):
    """Publish only after the actual reusable Java consumer passes this source.

    The check uses the just-generated original complete poses and source clocks,
    not a saved screenshot, prior acceptance flag or compiled MOD candidate.
    """
    finite=out/'finite';finite.mkdir(exist_ok=True)
    java=Path(os.environ.get('JAVA_HOME','C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot'))/'bin'
    jars=list((Path.home()/'.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson').rglob('gson-*.jar'))
    if not jars:raise ValueError('Existing build Gson dependency missing')
    gson=jars[0]
    package=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/animation/statemachine'
    files=[package/(name+'.java') for name in ('NativeControlCompositor','NativeControlClip','NativeCurrentBodyRig',
        'NativeCurrentBodyAuxiliary','NativeCurrentBodyRetarget','NativeCurrentBodyPoseSpace','NativeHunterGoldenBodyControls')]
    files.append(ROOT/'tools/destiny_skill_assets/latest/GoldenCurrentFullChainCheck.java')
    compile=subprocess.run([str(java/'javac.exe'),'-encoding','UTF-8','-cp',str(gson),'-d',str(finite),*map(str,files)],capture_output=True,text=True,encoding='utf8')
    (finite/'publish-compile.log').write_text(compile.stdout+compile.stderr,encoding='utf8')
    if compile.returncode:raise ValueError('Actual current Golden source consumer did not compile')
    check=subprocess.run([str(java/'java.exe'),'-cp',str(finite)+os.pathsep+str(gson),'GoldenCurrentFullChainCheck',
        str(out/'golden_look_controls.json'),str(out/'current_body_rig_oracles.json'),str(out/'golden_auxiliary_oracles.json')],capture_output=True,text=True,encoding='utf8')
    (finite/'golden-current-full-chain-check.log').write_text(check.stdout+check.stderr,encoding='utf8')
    if check.returncode:raise ValueError('Current Golden whole-source consumer differs from original; resource not published')
    result=json.loads(check.stdout.strip().splitlines()[-1])
    if result.get('passed') is not True:raise ValueError('Missing Golden whole-source success result')
    payload=(out/'golden_look_controls.json').read_bytes()
    target=ASSETS/'native_skills/hunter/golden_gun/tp_look_controls.json';target.parent.mkdir(parents=True,exist_ok=True);target.write_bytes(payload)
    write(out/'publication-receipt.json',dict(resource=str(target),bytes=len(payload),sha256=digest(payload),finite=result,
        source_files={str(p.relative_to(ROOT)):digest(p.read_bytes()) for p in files},MC_launched=False,visual_acceptance=False,
        native_actor_controller_weights_recovered=False))
    print(json.dumps(dict(published=str(target),bytes=len(payload),finite=result)))

if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('--out',type=Path,required=True);parser.add_argument('--publish',action='store_true')
    args=parser.parse_args();run(args.out)
    if args.publish:publish(args.out)
