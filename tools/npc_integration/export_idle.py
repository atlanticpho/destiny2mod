"""Bake original Destiny 2 controls/IK, then retarget to fixed MC-length limbs.

No sine waves, synthesized breathing, preview idles, or procedural noise.
Resource layout adaptation is audited separately by audit_idle_rigs.py.
"""
from pathlib import Path
from types import SimpleNamespace
import sys
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from workspace_paths import resolve_project_path
p=SimpleNamespace(REPO=Path(__file__).resolve().parents[2])
p.STAGE=resolve_project_path(p.REPO/'art/npcs/tower_runtime_20261018')
sys.path.insert(0,str(p.STAGE/'python_deps'))
import json, hashlib, warnings
import numpy as np
from scipy.spatial.transform import Rotation as R

ASSETS=p.REPO/'src/main/resources/assets/destiny2mod'
# D2: +X forward, +Y left, +Z up. Blockbench: -Z forward, -X left, +Y up.
C=np.array([[0.,-1,0],[0,0,1],[-1,0,0]])
HASH=dict(hips=0x6EBAC0C7,waist=0xA2A652A1,chest=0xA2A652A3,head=0x40D6927E,
 upperarm_L=0xA22B23D1,forearm_L=0x04157A89,hand_L=0x67CB838C,palm_L=0xCAA7BCC3,
 upperarm_R=0x505F0217,forearm_R=0xCD1D78A3,hand_R=0xEA6B9DDE,palm_R=0xEF4BAB19,
 thigh_L=0x09AF5D69,shin_L=0x1B4DB135,foot_L=0x5D508B0F,toe_L=0x3AE77E9D,
 thigh_R=0x8CD20F9F,shin_R=0x3F4AD48B,foot_R=0x5DE0B9B9,toe_R=0x3284136B)

def align(a,b):
    # Callers also use these endpoint vectors for the following joint. Never
    # normalize their arrays in place (it changes elbow length to one unit).
    a=np.array(a,dtype=float,copy=True);b=np.array(b,dtype=float,copy=True)
    a/=np.linalg.norm(a);b/=np.linalg.norm(b)
    cross=np.cross(a,b);cos=float(a@b)
    assert cos>-.99999
    k=np.array([[0,-cross[2],cross[1]],[cross[2],0,-cross[0]],[-cross[1],cross[0],0]])
    return np.eye(3)+k+k@k/(1+cos)

def write(path,data):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(data,ensure_ascii=False,separators=(',',':'),allow_nan=False),encoding='utf8')

def native(row,clip):
    import probe_native_idle as p
    from probe_original_clip_layer import OriginalClipLayer
    cache=p.STAGE/'decoded'/f"{row['control']}_{row['skeleton']}_{clip}.npz"
    if cache.exists():
        d=np.load(cache);return d['poses'],d['bind'],d['bone_hashes'],json.loads(cache.with_suffix('.json').read_text(encoding='utf8'))
    r=p.prepare(row['control'],row['skeleton']);layer=OriginalClipLayer(r)
    f=p.adapt_clip(clip);poses=[]
    for i in range(f):
        controls,meta=layer.sample(clip,float(i))
        pose,_=layer.ik.solve_selected(r.solve(controls))
        assert np.isfinite(pose).all()
        poses.append(pose)
    poses=np.asarray(poses)
    assert np.max(abs(poses[0]-poses[-1]))<.0001,'Source is not a closed cycle'
    n,start=p.array(r.skeleton,r.skbase+0x80)
    hashes=np.array([p.struct.unpack_from('<I',r.skeleton,start+16*i)[0] for i in range(n)],dtype=np.uint32)
    metadata=dict(source=clip,frames=f,fps=30,accepted_control_range=meta['accepted_channel_range'],
       control=row['control'],skeleton=row['skeleton'],source_sha256=hashlib.sha256((p.RAW/(clip+'.bin')).read_bytes()).hexdigest(),
       source_groups=r.schema['groups'],first_last_native_error=float(np.max(abs(poses[0]-poses[-1]))),
       original_decoder='E:/A1/fallen/blockbench_native_animation/recipe/native_original_animation_runtime.py',
       original_code_sha256='05e1003488d03739f2e9dd7f563f751a8f77bcfe6deee77a8439530ef3b6e26c',
       execution='Original codec, clip-layer, control-rig and selected-endpoint IK instructions; current resource header offset adapter')
    cache.parent.mkdir(exist_ok=True);np.savez(cache,poses=poses,bind=r.bind,bone_hashes=hashes);write(cache.with_suffix('.json'),metadata)
    return poses,r.bind,hashes,metadata

def retarget(row,poses,bind,hashes,*,animation_name='animation.npc.idle',prepare_geometry=True,report_directory=None,palm_targets=False):
    ids={int(h):i for i,h in enumerate(hashes)}
    source={key:ids[value] for key,value in HASH.items()}
    path=ASSETS/'geo/npc'/f"{row['id']}.geo.json"
    geo=json.loads(path.read_text(encoding='utf8'));bones=geo['minecraft:geometry'][0]['bones']
    if prepare_geometry:
        bones[:]=[b for b in bones if b['name']!='npc_root']
        # Only the original idle conversion owns this structural migration.
        for b in bones:
            if b['name'] in ('body','waist','rig_root') or b['name'].startswith('thigh_'):
                b['parent']='npc_root'
            if b['name']=='waist':b['pivot']=[0,12,0]
            if b['name']=='body':
                b['pivot']=[0,18,0]
                b['parent']='waist'
        bones.insert(0,dict(name='npc_root',pivot=[0,12,0]))
        write(path,geo)
    targets={b['name']:b for b in bones}
    mapping={'npc_root':'hips','body':'chest','waist':'waist','head_mount':'head'}
    for side in ['L','R']:
        for segment in ['upperarm','forearm','hand','thigh','shin','foot']:
            target=segment+'_'+side
            if target not in targets:target=target.replace('upperarm','upper_arm')
            mapping[target]=segment+'_'+side
    assert set(mapping)<=set(targets)
    frames=len(poses);desired={};bb_tracks={};binding=[]
    child=dict(upperarm='forearm',forearm='hand',hand='palm',thigh='shin',shin='foot',foot='toe')
    for target,src in mapping.items():
        i=source[src];rest_adjust=np.eye(3)
        if src in ('waist','chest'):
            # A rest spine is not perfectly upright in the D2 bind pose.
            endpoint=source['chest'] if src=='waist' else ids[0x10BB4E0D]
            rest_adjust=align([0,1,0],C@(bind[endpoint,4:7]-bind[i,4:7]))
        if '_' in src:
            segment,side=src.split('_')
            if segment in child:
                v=C@(bind[source[child[segment]+'_'+side],4:7]-bind[i,4:7])
                if segment=='foot':
                    # The source ankle is above its toe joint. This is foot
                    # anatomy, not sole pitch: preserve the horizontal heading
                    # and let the native rotation delta animate the planted boot.
                    v[1]=0
                rest_adjust=align([0,0,-1] if segment=='foot' else [0,-1,0],v)
        delta=np.einsum('ij,fjk,kl,lm->fim',C,R.from_quat(poses[:,i,:4]).as_matrix(),R.from_quat(bind[i,:4]).as_matrix().T,C.T)
        desired[target]=delta@rest_adjust
        binding.append(dict(target=target,source_name=src,source_bone=i,source_hash=f'{HASH[src]:08X}'))
    def world(name):
        if name in desired:return desired[name]
        parent=targets[name].get('parent')
        return world(parent) if parent else np.repeat(np.eye(3)[None],frames,axis=0)
    palm_report=[]
    if palm_targets:
        # MC adapter: retain the source palm endpoint, rather than treating
        # the wrist joint as the visual hand centre. Scale comes only from
        # the two measured chains; rotations retain the source twist.
        for side in ['L','R']:
            arm=next(t for t,s in mapping.items() if s=='upperarm_'+side)
            fore='forearm_'+side;hand='hand_'+side
            a,b,w,palm=[source[s+'_'+side] for s in ['upperarm','forearm','hand','palm']]
            pa,pb,pw=[np.array(targets[t]['pivot'])*[-1,1,1] for t in [arm,fore,hand]]
            palm_cube=max(targets[hand]['cubes'],key=lambda c:np.prod(c['size']))
            centre=(np.array(palm_cube['origin'])+np.array(palm_cube['size'])/2)*[-1,1,1]
            assert not any(palm_cube.get('rotation',[0,0,0]))
            palm_offset=centre-pw
            upper=float(np.linalg.norm(pb-pa));lower=float(np.linalg.norm(pw-pb))
            source_length=sum(np.linalg.norm(bind[j,4:7]-bind[i,4:7]) for i,j in [(a,b),(b,w),(w,palm)])
            scale=(upper+lower+np.linalg.norm(palm_offset))/source_length
            palm_relative=(poses[:,palm,4:7]-poses[:,a,4:7])@C.T*scale
            wrist_relative=palm_relative-np.einsum('fij,j->fi',desired[hand],palm_offset)
            errors=[];unreachable=0
            for f in range(frames):
                distance=np.linalg.norm(wrist_relative[f]);axis=wrist_relative[f]/distance
                reach=float(np.clip(distance,abs(upper-lower)+1e-7,upper+lower-1e-7))
                unreachable+=abs(distance-reach)>1e-5
                pole=C@(poses[f,b,4:7]-poses[f,a,4:7]);pole-=axis*(pole@axis)
                # A straight source chain has no elbow plane. Its actual
                # forearm basis supplies the plane, not a per-NPC angle.
                if np.linalg.norm(pole)<1e-7:
                    pole=desired[fore][f,:,2].copy();pole-=axis*(pole@axis)
                pole/=np.linalg.norm(pole)
                along=(upper*upper-lower*lower+reach*reach)/(2*reach)
                elbow=axis*along+pole*np.sqrt(max(0,upper*upper-along*along))
                wrist=axis*reach
                desired[arm][f]=align(desired[arm][f]@(pb-pa),elbow)@desired[arm][f]
                desired[fore][f]=align(desired[fore][f]@(pw-pb),wrist-elbow)@desired[fore][f]
                actual=desired[arm][f]@(pb-pa)+desired[fore][f]@(pw-pb)+desired[hand][f]@palm_offset
                errors.append(float(np.linalg.norm(actual-palm_relative[f])))
            palm_report.append(dict(side=side,source_wrist=w,source_palm=palm,
                model_palm_offset=palm_offset.tolist(),measured_chain_scale=float(scale),
                max_palm_error=max(errors),unreachable_frames=int(unreachable)))
    clearance=[]
    if palm_targets:
        from fit_hand_clearance import fit
        clearance=fit(targets,desired,align)
    for target in mapping:
        parent=targets[target].get('parent')
        local=desired[target] if parent is None else np.transpose(world(parent),(0,2,1))@desired[target]
        with warnings.catch_warnings():
            warnings.simplefilter('error')
            e=R.from_matrix(local).as_euler('xyz')
        bb_tracks[target]={'rotation':np.degrees(np.unwrap(e,axis=0))}
    hip=source['hips']
    scale=12/float(bind[hip,6])
    root_translation=(poses[:,hip,4:7]-poses[0,hip,4:7])@C.T*scale
    bb_tracks['npc_root']['position']=root_translation
    # Uniform vertical support correction after fixed-length limb retargeting.
    # Ground is computed from all actual shoe cube corners, not a guessed ankle.
    def pivot_bb(b):
        return np.array(b['pivot'])*[-1,1,1]
    positions={}
    def position(name):
        if name in positions:return positions[name]
        b=targets[name];parent=b.get('parent');pivot=pivot_bb(b)
        if parent:
            result=position(parent)+np.einsum('fij,j->fi',world(parent),pivot-pivot_bb(targets[parent]))
        else:result=np.repeat(pivot[None],frames,axis=0)+root_translation
        positions[name]=result;return result
    floor=np.full(frames,np.inf)
    for side in ['L','R']:
        name='foot_'+side;b=targets[name]
        for cube in b.get('cubes',[]):
            lo=np.array(cube['origin']);hi=lo+cube['size']
            points=np.array([[x,y,z] for x in [lo[0],hi[0]] for y in [lo[1],hi[1]] for z in [lo[2],hi[2]]])*[-1,1,1]
            origin=np.array(cube.get('pivot',[0,0,0]))*[-1,1,1]
            angle=np.array(cube.get('rotation',[0,0,0]))*[-1,-1,1]
            points=R.from_euler('xyz',angle,degrees=True).apply(points-origin)+origin
            transformed=np.einsum('fij,kj->fki',world(name),points-pivot_bb(b))+position(name)[:,None,:]
            floor=np.minimum(floor,transformed[:,:,1].min(1))
    assert np.isfinite(floor).all()
    root_translation[:,1]-=floor
    output={}
    for name,channels in bb_tracks.items():
        output[name]={}
        for channel,values in channels.items():
            sign=np.array([-1,-1,1] if channel=='rotation' else [-1,1,1])
            output[name][channel]={f'{f/30:.8f}'.rstrip('0').rstrip('.') or '0':[round(float(v),7) for v in value*sign] for f,value in enumerate(values)}
    animation_path=ASSETS/'animations/npc'/f"{row['id']}.animation.json"
    anim=json.loads(animation_path.read_text(encoding='utf8')) if animation_path.exists() else dict(format_version='1.8.0',animations={})
    anim['animations'][animation_name]=dict(loop=True,animation_length=(frames-1)/30,bones=output)
    write(animation_path,anim)
    write((report_directory or p.STAGE/'retarget')/f"{row['id']}.json",dict(binding=binding,animation=animation_name,palm_endpoint_adapter=palm_report,body_clearance_adapter=clearance,units_per_block=16,limb_lengths_unchanged=True,root_vertical_correction=[float(floor.min()),float(floor.max())],bb_tracks={n:{c:v.tolist() for c,v in cs.items()} for n,cs in bb_tracks.items()}))
    return dict(id=row['id'],frames=frames,length_seconds=(frames-1)/30,animated_bones=len(output),geometry_sha256=hashlib.sha256(path.read_bytes()).hexdigest(),ground_correction_range=[float(floor.min()),float(floor.max())])

def main():
    rows=json.loads((p.STAGE/'animation_bindings.json').read_text(encoding='utf8'));report=[]
    for row in rows:
        clip='80BFD360' if row['id']=='shaxx' else '80A86596'
        poses,bind,hashes,meta=native(row,clip)
        result=retarget(row,poses,bind,hashes)
        result['source']=meta
        result['selection']='bound_shaxx_bank_row_0' if row['id']=='shaxx' else 'bound_default_cycle' if row['bank']=='80A86D17' else 'shared_D2_default_cycle_retargets_static_base_pose'
        report.append(result);print(row['id'],result['frames'],result['selection'],result['ground_correction_range'],flush=True)
    write(p.STAGE/'idle_exports.json',report)

if __name__=='__main__':main()
