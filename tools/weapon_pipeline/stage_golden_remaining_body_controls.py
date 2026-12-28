"""Golden's five own airborne routes and three sparse additive actions.

Extend the existing source-control resource; do not replace models, baked
animations, native defaults or the FP rig. Finite fixtures execute the actual
native compositor, primary rig and auxiliary solver before publication.
"""
import argparse, importlib.util, json, math, struct, sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(ROOT/'tools'))
from workspace_paths import resolve_project_path
sys.path[:0]=[str(resolve_project_path(ROOT/'build/weapon-tools/python')),str(ROOT/'tools/weapon_pipeline'),str(ROOT/'tools/destiny_skill_assets/latest')]
import numpy as np
from stage_golden_look_controls import curve
from source_hunter_golden_export import GoldenExporter,DEFAULT,IMAGE,BOOTSTRAP
from source_super_route_composition import Routes
from stage_daybreak_air_motion import prepare_mode3
from current_pose_space import authored_mode,sample as coordinate_sample
from trace_action_graph import typed
from trace_player import resource
from source_activity_phase import phase_at_source_frame,clip_duration
from source_layer_driver import advance
from check_native_hunter_golden_pose_source import selected_rows
from golden_body_route_context import selected_contexts,verify_context
import probe_current_default_solver as solver

RESOURCE=ROOT/'src/main/resources/assets/destiny2mod/native_skills/hunter/golden_gun/tp_look_controls.json'
PREVIOUS=Path('E:/destiny2mod-workspace/research/runs/solar-super-feedback-20261025/continuation-20261026e/golden-tp')
ACTIONS={'ready':(186,'dca2827a_adb5'),'fire_1':(187,'425966ed_ad56'),'put_away':(188,'f38df485_ada9')}
AIR=('double_jump','airborne','glide_activate','glide','glide_deactivate')

def run(out):
    out.mkdir(parents=True,exist_ok=True)
    manifest=json.loads(RESOURCE.read_text());selected=json.loads((DEFAULT/'selection/golden-selected-routes.json').read_text())
    spec=importlib.util.spec_from_file_location('golden_original_family',PREVIOUS/'golden_tp_look_probe.py')
    probe=importlib.util.module_from_spec(spec);spec.loader.exec_module(probe)
    family_raw=(PREVIOUS/'current-source/raw/80C2FFB1.bin').read_bytes();routes=Routes()
    exp=GoldenExporter(DEFAULT/'activation-converted',IMAGE,BOOTSTRAP,publish_contacts=False);prepare_mode3(exp.vm)
    raws={};actions={};air_banks=[]
    def get(tag):
        if tag not in raws:
            current=PREVIOUS/'current-source/raw'/(tag+'.bin')
            raws[tag]=current.read_bytes() if current.exists() else exp.decoder.read_raw(tag)
        return raws[tag]
    def add(tag,density=8):
        raw=get(tag)
        if tag not in manifest['curves']:manifest['curves'][tag]=curve(raw,exp.decoder.rig,density)
        return raw
    for request in selected['actions']:
        if request['sex']!='male' or request['stance']!='stand':continue
        name=request['action']
        if request['phase']=='ground' and name in ACTIONS:
            if len(request['routes'])!=1 or request['routes'][0]['plan'] is not None:raise ValueError('Changed own sparse action route')
            row=request['routes'][0];tag=row['source_clip'];raw=add(tag)
            if raw[0x181]!=1:raise ValueError('Golden action is not original additive controls')
            for frame in (0.,2.375,(manifest['curves'][tag]['source_frames']-1)*.7):
                if exp.vm.build(raw,frame):raise ValueError('Golden action needs authored auxiliary jobs')
            action,suffix=ACTIONS[name];key='native_245114_priority_action_'+suffix
            actions[key]=dict(action=action,source_clip=tag,bank=row['bank_row'],source_route_absent=True,authored_auxiliary_requests=0)
        elif request['phase']=='airborne' and name in AIR:
            if len(request['routes'])!=1:raise ValueError('Ambiguous Golden airborne request')
            row=request['routes'][0];bank=row['bank_row'];plan=routes.plan(bank,{int(k):v for k,v in request['context'].items()})
            if [l['source_clip'] for l in plan['layers']]!=[l['source_clip'] for l in row['plan']['layers']]:raise ValueError('Golden own air layers changed')
            look=[]
            for layer_id,which in ((41,0),(42,1)):
                original=probe.family(family_raw,routes,bank,which)
                if original is None:raise ValueError('No original Golden air look family')
                raw=add(original['clip'],1);target=resource(raw,0x50)
                if authored_mode(raw)!=3:raise ValueError('Golden air look needs another source coordinate consumer')
                look.append(dict(layer_id=layer_id,**original,source_points=[list(struct.unpack_from('<2f',raw,p)) for p in typed(raw,target[1],8,0x80808B3F)],source_triangles=[list(raw[p:p+3]) for p in typed(raw,target[1]+16,6,0x80808B3B)]))
            add(row['source_clip'])
            for layer in plan['layers']:add(layer['source_clip'])
            manifest['routes'][str(bank)]=dict(bank=bank,clip=f'super_layered/solar_375052468_row_{bank}',primary=row['source_clip'],duration_scale=plan['duration_scale'],layers=plan['layers'],look_layers=look,source_action=name,unprovided_secondary_requests=plan['secondary_layers'])
            air_banks.append(bank)
    manifest['actions']=actions
    if len(actions)!=3 or len(air_banks)!=5:raise ValueError('Changed selected Golden action domain')
    sprint_group=next(g for g in selected['ground'] if g['sex']=='male' and g['stance']=='stand')
    sprint_rows=[sample['sprint'] for motion in sprint_group['motions'] for sample in motion['samples'] if sample['sprint']['bank_row']==1492]
    if len(sprint_rows)!=1:raise ValueError('Changed own Golden sprint primary selection')
    sprint=sprint_rows[0];plan=routes.plan(1492,{**{int(k):v for k,v in sprint_group['context'].items()},12:'DC094287'});raw=add('80A8ADC2',1)
    if [l['source_clip'] for l in plan['layers']]!=[l['source_clip'] for l in sprint['plan']['layers']] or [l['id'] for l in plan['layers']]!=[1,10,13]:
        raise ValueError('Golden sprint must use its actual sprint layer context')
    previous=json.loads((DEFAULT/'converted/assets/destiny2mod/guardian_animations/super_layered/solar_375052468_row_1492.json').read_text())
    secondary=[r for r in previous['source_route']['secondary_layers'] if r.get('node_offset')==102456]
    if sprint['source_clip']!='80A8B51E' or plan['route_index']!=978 or authored_mode(raw)!=1 or len(secondary)!=1 or secondary[0]['vector_parameter']!='1:61':
        raise ValueError('Changed Golden actual sprint coordinate reader')
    coordinate=resource(raw,0x50);points=[list(struct.unpack_from('<2f',raw,p)) for p in typed(raw,coordinate[1],8,0x80808B3F)]
    axis=[v[0] for v in points]
    if len(axis)!=5 or axis!=sorted(set(axis)) or axis[2]!=0 or any(v[1]!=0 for v in points):raise ValueError('Changed original Golden sprint axis')
    add(sprint['source_clip'])
    for layer in plan['layers']:add(layer['source_clip'])
    manifest['routes']['1492']=dict(bank=1492,clip='super_layered/solar_375052468_row_1492',primary=sprint['source_clip'],duration_scale=plan['duration_scale'],layers=plan['layers'],look_layers=[],
        coordinate_layer=dict(layer_id=32,clip='80A8ADC2',parameter='1:61.x',source_mode=1,source_axis=axis,source_handle=routes.secondary_clip(656)),
        normal_look_layers_original_condition_false=True,unprovided_secondary_requests=plan['secondary_layers'])
    contexts=selected_contexts(selected)
    context_proof=[verify_context(route,contexts[int(bank)],routes) for bank,route in manifest['routes'].items()]
    # Existing completed source controls are the actual input to the sparse
    # independent action. Its absent FFB7 route is not replaced by a new layer.
    cases=[]
    for bank,frame,ads,yaw,pitch in [(36,11.375,.0,.2,-.3),(67,7.125,.65,-.4,.35),*[(b,5.625,.8,.3,-.4) for b in air_banks],(1492,4.375,0.,.1,-.15),(1492,9.625,0.,-.1,.25)]:
        row=manifest['routes'][str(bank)];base=get(row['primary']);n=manifest['curves'][row['primary']]['source_frames']
        frame=min(frame,n-1);phase=phase_at_source_frame(frame,base,duration_scale=row['duration_scale'])
        layers=[dict(layer_id=0,weight=1.,sources=[dict(clip=base,frame=frame,weight=1.)])]
        for layer in row['layers']:
            tag=layer['source_clip'];raw=get(tag)
            if layer['id']==47:time=ads*(manifest['curves'][tag]['source_frames']-1);weight=ads
            else:time=min(manifest['curves'][tag]['source_frames']-1,advance(layer['clock'],0,clip_duration(raw),0,new=True,parameter=phase)*30);weight=layer['effective_weight']
            if weight<=.0001:continue
            layers.append(dict(layer_id=layer['id'],weight=weight,sources=[dict(clip=raw,frame=time,weight=1.)]))
        for layer in row['look_layers']:
            raw=get(layer['clip']);picked=coordinate_sample(exp.vm,raw,[yaw,pitch])['samples'];layers.append(dict(layer_id=layer['layer_id'],weight=1.,sources=[dict(clip=raw,**v) for v in picked]))
        sprint_coordinate=axis[1]*.35+axis[2]*.65 if frame<5 else axis[2]*.3+axis[3]*.7
        if bank==1492:
            raw=get('80A8ADC2');picked=coordinate_sample(exp.vm,raw,[sprint_coordinate,0])['samples']
            layers.append(dict(layer_id=32,weight=1.,sources=[dict(clip=raw,**v) for v in picked]))
        controls,_=exp.vm.sample_stack(exp.decoder.rig,layers)
        # Original rows may exist in the source. The actual collector submits
        # no request in this admitted context; keep the default aux consumer.
        if exp.vm.build_stack(layers):raise ValueError('Golden base needs authored auxiliary jobs')
        variants=[('',0.,0.)] if bank in air_banks or bank==1492 else []
        variants += [(key,3.75,w) for key in actions for w in (0.,.4,1.)] if bank in (36,67,372,1492) else []
        direction=np.asarray([math.cos(yaw)*math.cos(pitch),math.sin(yaw)*math.cos(pitch),math.sin(pitch),0],dtype='<f4')
        for key,at,weight in variants:
            current=controls;full=list(layers)
            if key:
                raw=get(actions[key]['source_clip']);current,_=exp.vm.sample(raw,exp.decoder.rig,at*1.5,initial=controls,weight=weight)
                full.append(dict(layer_id=65534,weight=weight,sources=[dict(clip=raw,frame=at*1.5,weight=1.)]))
            exp.decoder.vm.u.mem_write(solver.CONTEXT+0x50,direction.tobytes()*2)
            primary,_=exp.decoder.vm.solve(current)
            completed,_=exp.vm.solve_stack(full,primary,{},preserve_bone=exp.parent,first_person=False)
            tracks=exp.tracks(completed[None,...],np.asarray([0.]),True)
            cases.append(dict(bank=bank,elapsed_ticks=frame*20/30,ADS_phase=ads,ADS_weight=ads,yaw=yaw,pitch=pitch,sprint_coordinate=sprint_coordinate if bank==1492 else None,direction=direction.tolist(),action=key,action_time=at,action_weight=weight,controls=current.tolist(),primary=primary.tolist(),completed=completed.tolist(),tracks={k:v[0][1:] for k,v in tracks.items()}))
    (out/'golden_remaining_controls.json').write_text(json.dumps(manifest,separators=(',',':'))+'\n')
    (out/'golden_route_contexts.json').write_text(json.dumps(dict(actor=selected['actor'],category=selected['category'],
        routes=context_proof,selection_conditions_verified=True,native_actor_ADS_property_writer_recovered=False),ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    (out/'golden_remaining_oracles.json').write_text(json.dumps(dict(cases=cases,action_banks={k:v['bank'] for k,v in actions.items()},air_banks=air_banks),separators=(',',':'))+'\n')
    print(json.dumps(dict(air_banks=air_banks,actions=actions,source_complete_fixtures=len(cases),published=False)))

if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('--out',type=Path,required=True);run(parser.parse_args().out)
