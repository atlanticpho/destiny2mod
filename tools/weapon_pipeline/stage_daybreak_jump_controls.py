"""Publish Daybreak row76's four original directional control layers.

A1ACD60E remains a declared MC binding to actual root-local velocity. The
original weights, interpolation, clips, control rig and default auxiliary
chains are preserved; this does not claim the native property writer.
"""
import argparse,hashlib,json,struct,sys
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
from source_activity_phase import phase_at_source_frame
from stage_daybreak_action_inputs import encode_curve

def run(out):
    old=read(ASSETS/'guardian_animations/warlock/daybreak_row_76.json');plan=old['source_route']
    if (old['source_clip'],plan['bank_row'],plan['route_index'])!=('80A8A6DC',76,66):raise ValueError('Foreign Daybreak double jump')
    active=read(ASSETS/'warlock/daybreak_activation_controls.json')
    expected={27:('80A8AA4D','1:37'),28:('80A8AA4C','1:38'),29:('80A8AA49','1:39'),30:('80A8AA4E','1:40')}
    layers=plan['layers']
    if [(x['id'],x['source_clip'])for x in layers] != [(10,'80A8A812'),(27,'80A8AA4D'),(28,'80A8AA4C'),(29,'80A8AA49'),(30,'80A8AA4E')]:raise ValueError('Different original jump stack')
    for row in layers:
        if row['id']!=10 and (row['source_clip'],row['weight_parameter'])!=expected[row['id']]:raise ValueError('Different original direction weight')
    tags={'80C3AC72','80C3ABDE',old['source_base'],old['source_clip']}|{r['source_clip']for r in layers}
    ArtifactStore().depend_on([EV/'raw',IMAGE.parent,out.parent])
    out.mkdir(parents=True,exist_ok=True);(out/'raw').mkdir(exist_ok=True)
    rows={}
    for manifest in (EV/'raw').glob('extraction_*.json'):
        for r in read(manifest):
            tag=r.get('hash','').upper()
            if tag in tags and r.get('status')=='extracted' and r['sha256']==digest(EV/'raw'/(tag+'.bin')):rows[tag]=r
    if tags-set(rows):raise ValueError('Missing authenticated jump source '+str(tags-set(rows)))
    for tag in tags:(out/'raw'/(tag+'.bin')).write_bytes((EV/'raw'/(tag+'.bin')).read_bytes())
    write(out/'extraction_receipt.json',[rows[k]for k in sorted(rows)]);write(out/'body_action_bindings.json',dict(source_version=old['source_version'],profiles=[]))
    exp=Exporter(out,IMAGE,BOOTSTRAP,publish_contacts=False)
    curves={tag:encode_curve(exp.decoder.read_raw(tag),exp.decoder.rig)for tag in sorted(tags-{'80C3AC72','80C3ABDE'})}
    raw=exp.decoder.read_raw(old['source_clip']);controls0,_=exp.base_pose(old['source_base']);oracles=[]
    for frame,weights in [(0,[0,0,0,0]),(8.25,[.7,0,.2,0]),(17.5,[0,.8,0,.4]),(25,[.2,.1,.3,.6])]:
        phase=phase_at_source_frame(frame,raw)
        stack=[dict(layer_id=0,weight=1.,sources=[dict(clip=raw,frame=frame,weight=1.)])]
        for row in layers:
            data=exp.decoder.read_raw(row['source_clip']);end=struct.unpack_from('<H',data,0x140)[0]-1
            weight=1 if row['id']==10 else weights[row['id']-27]
            stack.append(dict(layer_id=row['id'],weight=weight,sources=[dict(clip=data,frame=phase*end,weight=1.)]))
        controls,_=exp.vm.sample_stack(exp.decoder.rig,stack,initial=controls0 if raw[0x181] else None)
        primary,_=exp.decoder.vm.solve(controls);jobs=exp.vm.build_stack(stack)
        if jobs:raise ValueError('Jump requires authored auxiliary jobs beyond proven default-chain schema')
        full,proof=exp.vm.solve_stack(stack,primary,{},preserve_bone=exp.parent,first_person=False)
        tracks=exp.tracks(np.asarray([full]),np.asarray([frame*20/30]),True)
        oracles.append(dict(frame=frame,time_ticks=frame*20/30,phase=phase,weights=weights,controls=controls.tolist(),completed=full.tolist(),tracks={k:v[0][1:]for k,v in tracks.items()},authored_auxiliary_jobs=len(jobs),auxiliary=proof))
    routes=Routes();keys=['1:36','1:37','1:38','1:39','1:40','1:41','1:42','1:210']
    manifest=dict(schema=1,kind='native_daybreak_double_jump_controls',inventory_hash=2274196886,bank_row=76,route_index=66,
        primary_clip=old['source_clip'],source_frames=struct.unpack_from('<H',raw,0x140)[0],source_rig=active['source_rig'],
        weapon_parent=exp.parent,weapon_locator=exp.locator.tolist(),source_base=old['source_base'],curves=curves,layers=layers,
        parameter_program=dict(parameters={k:routes.program['parameters'][k]for k in keys}),
        MC_bindings={'A1ACD60E':'positive cardinal components of actual normalized root-local horizontal physics velocity; native original property writer NOT recovered',
            'engine5':'actual MC physics velocity converted from blocks/tick to source local units/second once',
            '0:111':'actual selected MC double-jump elapsed normalized to its original source end; native main air scheduler NOT recovered'},
        original_direction_formulas_filters_preserved=True,authored_auxiliary_jobs=0,client_verified=False)
    write(out/'daybreak_jump_controls.json',manifest);write(out/'oracles.json',dict(cases=oracles,source_image_sha256=exp.decoder.native.sha256))
    write(ASSETS/'warlock/daybreak_jump_controls.json',manifest)
    path=ASSETS/'warlock/daybreak_air_profiles.json';profiles=read(path);jump=profiles['profiles'][0]['actions']['double_jump']
    if (jump['source_bank_row'],jump['source_clip'])!=(76,'80A8A6DC'):raise ValueError('Different installed double jump')
    jump['runtime_dynamic']=dict(resource='destiny2mod:warlock/daybreak_jump_controls.json',source_layers=[0,10,27,28,29,30],
        direction_parameters=['1:37','1:38','1:39','1:40'],native_formula_rig_auxiliary=True,native_A1ACD60E_writer_recovered=False,
        MC_binding=manifest['MC_bindings']);write(path,profiles)
    print('DAYBREAK_JUMP_CONTROLS',len(curves),'curves',len(oracles),'original full-output fixtures',flush=True)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);run(p.parse_args().out)
