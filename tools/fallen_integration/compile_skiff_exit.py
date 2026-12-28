"""Extend the installed 77-bone banks from their own SK2999 selectors. Offline only.
Run after export_fallen.py. The inherited control solver and curve interpolation are approximations.
"""
import gzip,json,sys
from pathlib import Path
import numpy as np
u=Path(sys.argv[1])
e=Path(sys.argv[2])
q=u/'research'
fd=Path(__file__).resolve().parents[2]/'src/main/resources/data/destiny2mod/fallen'
def read(p):return json.loads(p.read_bytes())
# Import only the two rig math routines. The old assembly module also imports a retired cube authoring script.
import ast,types,warnings
from scipy.spatial.transform import Rotation as R
lib=types.ModuleType('assemble_animated_variants')
lib.__dict__.update(np=np,R=R,warnings=warnings)
tree=ast.parse((u.parent/'blockbench_rigged_weapons/recipe/assemble_animated_variants.py').read_bytes())
tree.body=[i for i in tree.body if isinstance(i,ast.FunctionDef)and i.name in ['align','eulers']]
exec(compile(tree,'rig math','exec'),lib.__dict__)
sys.modules[lib.__name__]=lib
sys.path.insert(0,str(e/'fallen_walker/animation_research_20260920'))
sys.path.insert(0,str(u/'recipe'))
from native_motion import solve_clip,NativeRig

from native_trajectory import read_trajectory
selectors={x['bank']:x for x in read(q/'native_selectors.json') if x['name']=='skiff_exit'}
variants=read(fd/'variants.json')
def bake(source,role="skiff_exit"):
    tag=source['clip']
    name='native.'+role+'.'+tag
    if role!='skiff_exit' and name in bank['clips']:return name
    wp,wr,meta=solve_clip(tag,rig,allow_curve=True)
    assert len(wp)==meta['frames'] and meta['maximum_chain_stretch']<1.08
    tr,rr,_=read_trajectory(tag,len(wp),meta['source_scale_relative_to_rig'])
    # Separate displacement from the body in the same coordinate system as export_fallen.
    heading=np.unwrap(np.arctan2(rr[:,1,0],rr[:,0,0]))
    heading-=heading[0]
    tr-=tr[0].copy()
    inv=R.from_euler('z',-heading[:,None]).as_matrix()
    wm=C@(inv[:,None]@wr[:,ids]@rig.q[ids].transpose(0,2,1))@C.T
    wp=(np.einsum('fij,fbj->fbi',inv,wp[:,ids]-tr[:,None])@C.T)*16*factor
    frames=np.empty((len(wp),77,6))
    for i,pa in enumerate(bank['parents']):
        if pa<0:
            frames[:,i,:3]=wp[:,i]-pivot[i]
            local=wm[:,i]
        else:
            inverse=wm[:,pa].transpose(0,2,1)
            frames[:,i,:3]=np.einsum('fij,fj->fi',inverse,wp[:,i]-wp[:,pa])-(pivot[i]-pivot[pa])
            local=inverse@wm[:,i]
        frames[:,i,3:]=np.deg2rad(lib.eulers(local))
    trajectory=np.column_stack([tr[:,[1,2,0]]*factor,-np.rad2deg(heading)])
    assert np.isfinite(frames).all() and np.isfinite(trajectory).all()
    bank['clips'][name]=dict(length=(len(wp)-1)/30,loop=False,frames=frames.round(7).tolist(),trajectory=trajectory.round(7).tolist())
    if role=='skiff_exit':
        # First non-root joint outside the hatch plane. Occupants stay inside until this sample.
        y=wp[:,2:,1]/16+trajectory[:,1,None]
        bank['clips'][name]['egressFrame']=int(np.flatnonzero(y.min(axis=1)<-.01)[0])
    print(unit,tag,len(wp),trajectory[-1].round(2),flush=True)
    return name
for unit in sorted({v['unit']for v in variants.values()}):
    captain=unit=='captain'
    schema=read(u/'models'/unit/'rig_binding.json')
    rig=NativeRig(schema['source_skeleton'],schema['source_control'])
    C=np.array(schema['source_to_bb'])
    factor=schema['source_to_body_scale']
    ids=[b['native_index'] for b in schema['bones']]
    path=fd/(unit+'.json.gz')
    bank=json.loads(gzip.decompress(path.read_bytes()))
    assert ['native_'+rig.bones[i]['name'].lower() for i in ids]==bank['names']
    pivot=np.array(bank['pivots'])
    assert np.max(abs(rig.p[ids]@C.T*16*factor-pivot))<.001
    row=selectors['80FE32B1' if captain else '80FEF6B7']
    choices={cond['name']:row['choices'][-1-cond['result']][0] for cond in row['conditions']}
    clips={}
    for v in variants.values():
        if v['unit']!=unit:continue
        # MC loadout classes. No knife/staff selector in either bank.
        weapon={'knife':'sword','staff':'sword','charged_staff':'sword'}.get(v['family'],v['family'])
        source=choices.get(weapon,choices['rifle'])
        if source['clip'] not in clips:clips[source['clip']]=bake(source)
        v['roles']['skiff_exit']=[dict(clip=clips[source['clip']],weight=source['weight'],bank_row=source['row'])]
        # Preserve the same weapon branch through airborne and landing. Staff has its own rows here.
        if not captain and v['family'] in ('staff','charged_staff','knife'):
            staff=v['family']!='knife'
            for role,selector_name in [('airborne','airborne'),('airborne_land_high','unknown_D2D5DCDC')]:
                selection=next(x for x in read(q/'native_selectors.json') if x['name']==selector_name and x['bank']=='80FEF6B7')
                native=next(k for c in selection['choices'] for k in c if k['row']==
                            ((487 if staff else 398) if role=='airborne' else (489 if staff else 407)))
                v['roles'][role]=[dict(clip=bake(native,role),weight=native['weight'],bank_row=native['row'])]
    path.write_bytes(gzip.compress(json.dumps(bank,separators=(',',':'),allow_nan=False).encode(),mtime=0))
(fd/'variants.json').write_text(json.dumps(variants,separators=(',',':'),allow_nan=False))
