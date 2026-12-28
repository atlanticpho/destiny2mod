"""Cross-check staged sockets against separately decoded full-rig Hand results.

Scope is matrix/clock wiring only. This is not a BB, visual or game acceptance.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path.insert(0,str(_project_path(ROOT/'build/weapon-tools/python')))
import numpy as np
from scipy.spatial.transform import Rotation as R


def ref(path):
    path=_project_path(Path(path)).resolve();b=path.read_bytes()
    return dict(path=str(path),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())


def read_pin(value):
    p=_project_path(Path(value['path']))
    assert ref(p)==value,'Pinned input changed: '+str(p)
    return json.loads(p.read_bytes())


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--independent',type=Path,required=True)
    ap.add_argument('--overrides',type=Path,required=True)
    ap.add_argument('--conversion',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    independent=json.loads(a.independent.read_bytes())
    overrides=json.loads(a.overrides.read_bytes())
    conversion=json.loads(a.conversion.read_bytes())
    known={r['clip']:r for r in independent['mc_hand_adapter_candidates']}
    bodies={r['tag']:r for r in conversion['clips']}
    results=[]
    for binding in overrides['bindings']:
        tag=binding['body_clip'].rsplit('_',1)[1].upper()
        if tag not in known:
            results.append(dict(tag=tag,status='not_compared',reason='No independently matched full-rig decode for this clip in this bounded research batch.'))
            continue
        candidate=known[tag];body=read_pin(bodies[tag]['runtime']);socket=read_pin(binding['curve'])
        rows=np.array(body['segment_frames']['rightArm'],float)
        s=np.array(socket['frames'],float)
        expected=np.array(candidate['mc_camera_basis_hand_adapter_rotation_xyzw'],float)
        times=np.array(candidate['source_times_frames'],float)*20/30
        assert len(rows)==len(s)==len(expected)
        clock=float(max(np.max(np.abs(rows[:,0]-times)),np.max(np.abs(s[:,0]-times))))
        assert clock<1e-8,'Source/frame clocks differ'
        lower=R.from_quat(rows[:,4:8]).as_matrix()@R.from_quat(rows[:,8:12]).as_matrix()
        actual=lower@R.from_quat(s[:,4:8]).as_matrix()
        want=R.from_quat(expected).as_matrix()
        error=float(np.max(np.abs(actual-want)))
        angular=float(np.rad2deg(R.from_matrix(actual.transpose(0,2,1)@want).magnitude()).max())
        assert error<1e-6 and angular<1e-4,'Independent MC adapter matrix differs'
        native_false=all(not socket.get(k,False) for k in ('native_prop_rotation_recovered','native_FP_prop_attachment_verified','native_mesh_attachment_confirmed','original_prop_independent_spin_recovered'))
        assert native_false,'MC adapter must not upgrade native restoration claims'
        results.append(dict(tag=tag,status='matrix_clock_crosscheck_passed',samples=len(s),
            independent_source=candidate['decoded_source'],body=bodies[tag]['runtime'],socket=binding['curve'],
            max_clock_ticks_error=clock,max_rotation_matrix_absolute_error=error,max_rotation_angular_error_degrees=angular,
            native_attachment_and_independent_spin_flags_false=native_false))
    assert sum(r['status']=='matrix_clock_crosscheck_passed' for r in results)==2
    result=dict(scope='Staged newLower * socketR versus independently decoded full-rig Hand-bind MC adapter, B3/B6 only.',
        source_version=independent['source_version'],tool=ref(__file__),independent=ref(a.independent),
        overrides=ref(a.overrides),conversion=ref(a.conversion),results=results,
        four_matching_source_group_primary_clips_decoded=True,
        native_held_prop_attachment_verified=False,native_independent_prop_spin_verified=False,
        blockbench_verified=False,visual_verified=False,game_verified=False,live_files_modified=False)
    p=out/'result.json';p.write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(path=str(p),results=results),ensure_ascii=False))


if __name__=='__main__':main()
