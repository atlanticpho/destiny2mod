"""Build a small original-source fixture for GoldenFpOriginalRootCheck.

Expected gun roots/rotations come from the original composed 80-bone NPZ,
not from the fitted MC arm or a replay of its placement formula.
"""
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys

ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools/weapon_pipeline'),str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from scipy.spatial.transform import Rotation
from source_hunter_golden_fp import WORK,source
from source_fp_camera import socket
from retarget_native_melee_fp import E
from source_sword_motion import C
from trace_action_graph import typed
from trace_player import resource,u32


def run(out):
    if not out.is_dir():raise ValueError('Use the registered current Golden research directory')
    assets=ROOT/'src/main/resources/assets/destiny2mod'
    held=json.loads((assets/'native_skills/hunter/golden_gun/held.json').read_text())
    bindings=json.loads((assets/'native_skills/hunter/golden_gun/held_bindings.json').read_text())['bindings']
    origin=np.array(socket(source('80C3ACBF'),'fp_camera')['local_matrix'])[:3,3]
    contact=source('80C2E042');o=resource(contact,24)[1]
    grips=[at for at in typed(contact,o+0xB8,48,0x808081A9)if u32(contact,at+40)==0x2E085C75]
    if len(grips)!=1 or u32(contact,grips[0]+36)!=0:raise ValueError('Changed source grip owner')
    grip=np.array(struct.unpack_from('<8f',contact,grips[0]))[4:7]
    scale=38/16
    rows=[];pins=[]
    for state in held['states']:
        tag=state['source_clip'];native_path=WORK/'fp-composed'/(tag+'.npz')
        z=np.load(native_path);poses=z['object_poses'].astype(float)
        path=assets/state['body']['resource'].split(':')[1]
        raw=path.read_bytes()
        if hashlib.sha256(raw).hexdigest()!=state['body']['sha256']:raise ValueError('Changed owned source body pin')
        body=json.loads(raw);frames=body['segment_frames']['rightArm']
        matches=[b for b in bindings if b['view']=='fp' and b['body_clip']==body.get('body_clip','fp/native_245114_golden_'+tag.lower())]
        if len(matches)!=1 or not np.array_equal(np.asarray(matches[0]['mesh_to_locator']).reshape(4,4),np.eye(4)):
            raise ValueError('Changed original FP mesh-to-locator binding; update the actual placement contract')
        palette_path=assets/state['palette']['resource'].split(':')[1]
        palette_raw=palette_path.read_bytes()
        if hashlib.sha256(palette_raw).hexdigest()!=state['palette']['sha256']:raise ValueError('Changed actual palette pin')
        palette=json.loads(palette_raw);ib=palette['own_inverse_bind_srt'][0]
        def matrix(v):
            m=np.eye(4);m[:3,:3]=Rotation.from_quat(v[:4]).as_matrix()*v[7];m[:3,3]=v[4:7];return m
        if any(not np.allclose(matrix(f['relative_object_srt'][0])@matrix(ib),np.eye(4),atol=1e-6,rtol=0)
               for f in palette['frames']):raise ValueError('Changed original root palette; include it in the independent expected root')
        curve_path=assets/'guardian_skill_sockets'/('native_245114_golden_fp_'+tag.lower()+'.json')
        curve=json.loads(curve_path.read_text())['frames']
        if not len(poses)==len(frames)==len(curve):raise ValueError('Same original source time required')
        pins.append(dict(phase=state['phase'],source=tag,raw_composed_pose_sha256=hashlib.sha256(native_path.read_bytes()).hexdigest(),
                         body_sha256=hashlib.sha256(raw).hexdigest(),socket_sha256=hashlib.sha256(curve_path.read_bytes()).hexdigest(),
                         palette_sha256=hashlib.sha256(palette_raw).hexdigest(),root_palette_identity_all_source_frames=True))
        for p,a,s in zip(poses,frames,curve):
            if abs(a[0]-s[0])>1e-6:raise ValueError('Changed source frame pairing')
            q=E@Rotation.from_quat(p[72,:4]).as_matrix()@C.T
            root=E@(p[72,4:7]-origin)*scale
            arm=np.array(a[1:],float);arm[:3]*=scale;arm[11:13]*=scale
            rows.append(dict(phase=state['phase'],source=tag,source_tick=a[0],arm=arm.tolist(),
                socket=[*(np.array(s[1:4])*scale),*s[4:]],grip=(C@grip*scale).tolist(),
                raw_root=root.tolist(),raw_rotation=Rotation.from_matrix(q).as_quat().tolist()))
    target=out/'golden-fp-original-root-fixture.json'
    target.write_text(json.dumps(dict(schema=1,expected_from='original same-frame FP object pose bone72, common original fp_camera origin',
        camera_or_FOV_changed=False,source_pins=pins,rows=rows),ensure_ascii=False,separators=(',',':'))+'\n',encoding='utf8')
    print(json.dumps(dict(output=str(target),rows=len(rows),phases=len(pins),bytes=target.stat().st_size)))


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--out',type=Path,required=True)
    run(parser.parse_args().out)
