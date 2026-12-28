"""Restore original row1425 sustained glide layers with an explicit MC clock.

64460169 is adapted from the actual paid movement action's normalized elapsed
time; its native writer remains unknown. The authored complementary spline,
four original pose spaces, control rig and default auxiliary remain intact.
"""
import argparse,hashlib,struct,sys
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
from source_activity_layers import parameter
from current_pose_space import sample as pose_sample,authored_mode
from stage_daybreak_action_inputs import encode_curve
from stage_daybreak_air_motion import prepare_mode3
from trace_action_graph import typed
from trace_player import resource
def run(out):
    old=read(ASSETS/'guardian_animations/warlock/daybreak_row_1425.json');active=read(ASSETS/'warlock/daybreak_activation_controls.json');routes=Routes();table=routes.table
    if (old['source_clip'],old['source_route']['route_index'])!=('80A8A6A6',929):raise ValueError('Different sustained glide route')
    families=typed(table,24,24,0x808028F6);layers=[]
    for index,node in [(6,104488),(7,108032),(8,110768),(9,112864)]:
        handles=typed(table,node+16,8,0x8080290C)
        if len(handles)!=1 or table[node+48]!=3:raise ValueError('Different sustained direction node')
        handle=routes.secondary_clip(struct.unpack_from('<I',table,handles[0])[0]);layers.append(dict(layer_id=struct.unpack_from('<H',table,families[index]+20)[0],source_node=node,
            weight_parameter=parameter(table,node+40),vector_parameter=parameter(table,node+50),**handle))
    clock_layers=[dict(id=0,clip=old['source_clip'],weight=1.0)]
    for row in old['source_route']['layers']:
        if row['clock']['parameter']!='0:111' or row['weight_parameter'] is not None:
            raise ValueError('Selected glide clock or blend needs a different producer')
        clock_layers.append(dict(id=row['id'],clip=row['source_clip'],weight=row['effective_weight']))
    tags={'80C3AC72','80C3ABDE',old['source_base']}|{x['clip'] for x in clock_layers+layers}
    ArtifactStore().depend_on([EV/'raw',IMAGE.parent,out.parent]);out.mkdir(parents=True,exist_ok=True);(out/'raw').mkdir(exist_ok=True);rows={}
    for manifest in (EV/'raw').glob('extraction_*.json'):
        for r in read(manifest):
            tag=r.get('hash','').upper()
            if tag in tags and r.get('status')=='extracted' and r['sha256']==digest(EV/'raw'/(tag+'.bin')):rows[tag]=r
    if tags-set(rows):raise ValueError('Missing authenticated sustained source '+str(tags-set(rows)))
    for tag in tags:(out/'raw'/(tag+'.bin')).write_bytes((EV/'raw'/(tag+'.bin')).read_bytes())
    write(out/'extraction_receipt.json',[rows[k]for k in sorted(rows)]);write(out/'body_action_bindings.json',dict(source_version=old['source_version'],profiles=[]))
    exp=Exporter(out,IMAGE,BOOTSTRAP,publish_contacts=False);prepare_mode3(exp.vm)
    curves={tag:encode_curve(exp.decoder.read_raw(tag),exp.decoder.rig)for tag in sorted(tags-{'80C3AC72','80C3ABDE'})}
    for layer in layers:
        data=exp.decoder.read_raw(layer['clip']);target=resource(data,0x50)
        if authored_mode(data)!=3:raise ValueError('Different original sustained pose-space mode')
        layer['source_points']=[list(struct.unpack_from('<2f',data,p))for p in typed(data,target[1],8,0x80808B3F)]
        layer['source_triangles']=[list(data[p:p+3])for p in typed(data,target[1]+16,6,0x80808B3B)]
    primary=exp.decoder.read_raw(old['source_clip']);oracles=[]
    for phase,weight,directions in [(0.,0.,[[0.,0.]]*3),(.35,.25,[[.4,-.3],[.2,-.1],[.1,-.2]]),(.85,1.,[[-.7,.3],[-.2,.6],[-.3,.1]])]:
        stack=[]
        for clock in clock_layers:
            ident,tag=clock['id'],clock['clip']
            data=exp.decoder.read_raw(tag);end=struct.unpack_from('<H',data,0x140)[0]-1;stack.append(dict(layer_id=ident,weight=clock['weight'],sources=[dict(clip=data,frame=phase*end,weight=1.)]))
        for layer in layers:
            data=exp.decoder.read_raw(layer['clip']);coordinate=directions[('1:1','1:3','1:4').index(layer['vector_parameter'])];samples=pose_sample(exp.vm,data,coordinate)['samples']
            stack.append(dict(layer_id=layer['layer_id'],weight={'1:44':weight,'1:45':1-weight}[layer['weight_parameter']],sources=[dict(clip=data,**s)for s in samples]))
        controls,_=exp.vm.sample_stack(exp.decoder.rig,stack);before,_=exp.decoder.vm.solve(controls);jobs=exp.vm.build_stack(stack)
        if jobs:raise ValueError('Sustained glide requires authored auxiliary beyond proven defaults')
        full,proof=exp.vm.solve_stack(stack,before,{},preserve_bone=exp.parent,first_person=False);tracks=exp.tracks(np.asarray([full]),np.asarray([phase*40]),True)
        oracles.append(dict(phase=phase,time_ticks=phase*40,weight_1_44=weight,directions=directions,tracks={k:v[0][1:]for k,v in tracks.items()},auxiliary=proof))
    keys=['1:209','1:1','1:3','1:4','1:43','1:44','1:45']
    manifest=dict(schema=1,kind='native_daybreak_sustained_glide_controls',inventory_hash=2274196886,bank_row=1425,route_index=929,primary_clip='80A8A6A6',
        source_frames=curves[old['source_clip']]['source_frames'],clock_layers=clock_layers,source_rig=active['source_rig'],weapon_parent=exp.parent,weapon_locator=exp.locator.tolist(),curves=curves,secondary_layers=layers,
        parameter_program=dict(parameters={k:routes.program['parameters'][k]for k in keys}),authored_auxiliary_jobs=0,
        MC_bindings={'64460169':'actual same paid glide movement action elapsed/duration, clamped0..1; native35F8+1EC writer NOT recovered',
            '1:209':'actual MC forward/left movement intent; original three independent filters',
            '0:111':'actual selected row1425 source time normalized by original40tick source end; original D2 main scheduler NOT recovered'},client_verified=False)
    write(out/'daybreak_glide_controls.json',manifest);write(out/'oracles.json',dict(cases=oracles,source_image_sha256=exp.decoder.native.sha256));write(ASSETS/'warlock/daybreak_glide_controls.json',manifest)
    path=ASSETS/'warlock/daybreak_air_profiles.json';profiles=read(path);profiles['profiles'][0]['actions']['glide']['runtime_dynamic']=dict(resource='destiny2mod:warlock/daybreak_glide_controls.json',source_layer_ids=[0,5,10,36,37,38,39],
        MC_binding=manifest['MC_bindings'],native_64460169_writer_recovered=False);write(path,profiles)
    print('DAYBREAK_SUSTAINED_GLIDE',len(curves),'curves',len(oracles),'original full-output fixtures',flush=True)
if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);run(p.parse_args().out)
