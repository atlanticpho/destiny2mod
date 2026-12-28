"""Complete Blade Barrage's own AD86 current body without another held model."""
import argparse,hashlib,json,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(ROOT/'tools'))
from workspace_paths import resolve_project_path
sys.path[:0]=[str(resolve_project_path(ROOT/'build/weapon-tools/python')),str(ROOT/'tools/weapon_pipeline'),str(ROOT/'tools/destiny_skill_assets/latest')]
import numpy as np
from scipy.spatial.transform import Rotation
from stage_golden_look_controls import curve
from source_hunter_golden_export import GoldenExporter,DEFAULT,IMAGE,BOOTSTRAP
from stage_daybreak_air_motion import prepare_mode3
from decode_current_auxiliary_motion import parse_independent_type2
from trace_player import resource
import current_control_codec as codec
import probe_current_default_solver as solver

BASIS=Path('E:/destiny2mod-workspace/research/runs/hunter-skills-20261022/patches/golden-fp-source-hand-scope-review1/tp-hand-basis-review.json')
def run(out,rawpath):
    out.mkdir(parents=True,exist_ok=True);raw=rawpath.read_bytes()
    exp=GoldenExporter(DEFAULT/'activation-converted',IMAGE,BOOTSTRAP,publish_contacts=False);prepare_mode3(exp.vm)
    common=json.loads((ROOT/'src/main/resources/assets/destiny2mod/native_skills/hunter/golden_gun/tp_look_controls.json').read_text())
    basis=json.loads(BASIS.read_text());C=np.asarray(basis['C_TP']);hands=[]
    for row in basis['sides']:
        side=row['side'];H=Rotation.from_quat([0,(-1 if side=='left' else 1)*2**-.5,0,2**-.5])
        hands.append(dict(side=side,bone=row['hand_bone']['index'],semantic_basis=row['fixed_semantic_to_native_Hand_local_quaternion_xyzw'],MC_geometry=H.as_quat().tolist()))
    data=curve(raw,exp.decoder.rig,8);frames=data['source_frames']
    if frames!=60 or raw[0x181]!=0:raise ValueError('Changed own AD86 primary')
    manifest=dict(schema=1,kind='native_blade_current_body',inventory=375052471,source_clip='80A8AD86',source_sha256=hashlib.sha256(raw).hexdigest(),source_version='245114.26.10.13.2000.v500_live.main',authored_auxiliary_requests=0,rig=common['rig'],weapon_parent=exp.parent,weapon_locator=exp.locator.tolist(),curve=data,hands=hands,source_to_MC_basis_quaternion=Rotation.from_matrix(C).as_quat().tolist(),source_hand_basis_receipt=dict(path=str(BASIS),sha256=hashlib.sha256(BASIS.read_bytes()).hexdigest()),MC_policy='Existing body-relative view direction, source default chains, original primary weapon locator, unchanged source Hand semantic basis and one MC geometry H; release/root-motion dispatch not inferred')
    cases=[]
    for direction in ([1,0,0,0],[.9362934,.1897961,.2955202,0]):
        for frame in (0.,12.375,37.25,59.):
            layers=[dict(layer_id=0,weight=1.,sources=[dict(clip=raw,frame=frame,weight=1.)])]
            if exp.vm.build(raw,frame):raise ValueError('AD86 authored auxiliary consumer needed')
            controls,_=exp.vm.sample_stack(exp.decoder.rig,layers);d=np.asarray(direction,dtype='<f4');exp.decoder.vm.u.mem_write(solver.CONTEXT+0x50,d.tobytes()*2)
            primary,_=exp.decoder.vm.solve(controls);completed,_=exp.vm.solve_stack(layers,primary,{},preserve_bone=exp.parent,first_person=False)
            tracks={k:v[0][1:] for k,v in exp.tracks(completed[None,...],np.asarray([0.]),False).items()}
            for row in hands:
                side=row['side'];lower=Rotation.from_euler('xyz',tracks[side+'Arm.rotation'],degrees=True)*Rotation.from_euler('xyz',tracks[side+'Arm.joint_rotation'],degrees=True)
                native=Rotation.from_quat(completed[row['bone'],:4]);semantic=Rotation.from_quat(row['semantic_basis']);H=Rotation.from_quat(row['MC_geometry'])
                tracks[side+'Hand.rotation']=(lower.inv()*Rotation.from_matrix(C)*native*semantic*H).as_euler('xyz',degrees=True).tolist()
            cases.append(dict(time=frame*20/30,direction=direction,primary=primary.tolist(),completed=completed.tolist(),tracks=tracks))
    trajectory=resource(raw,0x60);original=parse_independent_type2(raw,trajectory[1],frames)
    motion=[dict(frame=i,rotation=codec.evaluate(original['tracks'][0],i,frames).tolist(),position=codec.evaluate(original['tracks'][1],i,frames).tolist()) for i in range(frames)]
    (out/'blade_body_controls.json').write_text(json.dumps(manifest,separators=(',',':'))+'\n')
    (out/'blade_body_oracles.json').write_text(json.dumps(dict(cases=cases),separators=(',',':'))+'\n')
    (out/'blade_authored_trajectory.json').write_text(json.dumps(dict(source='80A8AD86',resource_schema=hex(trajectory[0]),samples=motion,production_player_movement_bound=False,original_movement_dispatch_recovered=False),indent=2)+'\n')
    print(json.dumps(dict(cases=len(cases),source='80A8AD86',source_frames=frames,authored_requests=0,body_channels=len(cases[0]['tracks']),root_trajectory_end=motion[-1]['position'],published=False)))
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--out',type=Path,required=True);p.add_argument('--raw',type=Path,required=True);a=p.parse_args();run(a.out,a.raw)
