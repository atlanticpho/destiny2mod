import probe_native_idle as p
import json, numpy as np
from scipy.spatial.transform import Rotation
from probe_original_clip_layer import OriginalClipLayer

rows=json.loads((p.STAGE/'animation_bindings.json').read_text(encoding='utf8'))
report=[];cache={}
for row in rows:
    key=(row['control'],row['skeleton'])
    if key in cache:
        report.append(dict(id=row['id'],**cache[key]));continue
    try:
        r=p.prepare(*key);layer=OriginalClipLayer(r)
        rest,_=layer.ik.solve_selected(r.solve(r.rest))
        pe=float(np.max(abs(rest[:,4:7]-r.bind[:,4:7])))
        qe=float(np.degrees((Rotation.from_quat(r.bind[:,:4]).inv()*Rotation.from_quat(rest[:,:4])).magnitude()).max())
        clip='80A86596';f=p.adapt_clip(clip)
        a,meta=layer.sample(clip,0);a,_=layer.ik.solve_selected(r.solve(a))
        b,_=layer.sample(clip,f-1);b,_=layer.ik.solve_selected(r.solve(b))
        result=dict(control=key[0],skeleton=key[1],bones=r.bone_count,groups=r.schema['groups'],rest_position_error=pe,rest_rotation_error_degrees=qe,clip=clip,prefix=meta['accepted_channel_range'],loop_error=float(np.max(abs(a-b))),finite=bool(np.isfinite(a).all()))
        print(row['id'],result,flush=True);cache[key]=result;report.append(dict(id=row['id'],**result))
        if row['id']=='shaxx':
            for clip in ['80BFD360','80BFD361','80BFD362','80BFD363','80BFD364','80BFD365']:
                f=p.adapt_clip(clip);a,m=layer.sample(clip,0);a,_=layer.ik.solve_selected(r.solve(a));b,_=layer.sample(clip,f-1);b,_=layer.ik.solve_selected(r.solve(b))
                print('SHAXX',clip,f,m,'loop',np.max(abs(a-b)),flush=True)
    except Exception as e:
        print(row['id'],type(e).__name__,str(e),flush=True);report.append(dict(id=row['id'],error=str(e)))
(p.STAGE/'rig_audit.json').write_text(json.dumps(report,indent=2),encoding='utf8')
