"""Build remaining Fallen CAP1 meshes and original sample palettes from the frozen preflight and J4."""
import base64, gzip, hashlib, io, json, struct, sys, zlib
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from PIL import Image
from compile_captain import write_part, ROOT

d, ca = map(Path,sys.argv[1:3])
assets=ROOT/'src/main/resources/assets/destiny2mod'
out=assets/'enemy/company'
tex=assets/'textures/entity/fallen/company'
for p in (out,tex): p.mkdir(parents=True,exist_ok=True)
checks=json.loads((d/'checksums.json').read_bytes())
def raw(name):
    data=(d/name).read_bytes()
    assert hashlib.sha256(data).hexdigest()==checks.get(name,Path(name).stem),name
    return data
def get(name): return json.loads(raw(name))
def asset(key): return get('assets/fallen/'+key+'.json')
def arrays(name): return dict(np.load(io.BytesIO(raw(name)),allow_pickle=False))
def quad(a):
    np.testing.assert_array_equal(a[::2,1],a[1::2,0])
    np.testing.assert_array_equal(a[::2,2],a[1::2,2])
    return np.concatenate([a[1::2],a[::2,:1]],axis=1)
def skin(path,exclude=()):
    m=arrays(path)
    ok=~np.isin(m['element'],exclude)
    v,i,w=[quad(m[k][ok]) for k in ('triangles','indices','weights')]
    v[:,:,4]=1-v[:,:,4]
    return v,i,w
def rigid(m,ids,ok):
    v=m['vertices'][ok][:,[2,3,1,0]].copy()
    v[:,:,:3]/=16
    i=np.zeros((*v.shape[:2],4),int)
    i[:,:,0]=ids[ok,None]
    w=np.zeros_like(i,float);w[:,:,0]=1
    return v,i,w
def cables(m,data,c):
    v,ids,w=data
    count=0
    for row,element in enumerate(m['element']):
        face=c['faces'].get(str(element))
        if not face: continue
        run=c['runs'][face['run']]['sections']
        corners=face['corners']
        for col,xyz in enumerate(v[row,:,:3]*16):
            j=np.argmin(np.linalg.norm(np.array([q['xyz'] for q in corners])-xyz,axis=1))
            np.testing.assert_allclose(xyz,corners[j]['xyz'],atol=1e-4)
            weights=run[corners[j]['section']]
            w[row,col]=0
            for k,(bone,val) in enumerate(weights.items()):
                ids[row,col,k]=int(bone);w[row,col,k]=val
        count+=1
    assert count==len(c['faces'])
def base(key,b,side):
    m=arrays(b['mesh'])
    exclude=(b.get('patch') or {}).get('elements',[])
    if 'baked.npz' in side:
        data=skin(side['baked.npz'],exclude)
    else:
        ids=np.zeros(len(m['vertices']),int)
        groups=(b.get('groupSources') or {}).get('groups',[])
        parts=np.full(len(ids),'body',dtype='<U16')
        for j,g in enumerate(groups):
            if not g['used']:continue
            bone=g['match']['index']
            sel=m['owner'][m['element']]==j
            if key in ('walker/walker','walker/scorn'):
                if 4<=j<=7:bone=2
                if 54<=j<=57:bone=1
                if 58<=j<=62 or j>=69:
                    bone=1;parts[sel]='barrel' if j in (60,61) else 'turret'
                if j==3:parts[sel]='core'
                if 63<=j<=68:
                    bone=groups[[10,18,23,29,37,42][j-63]]['match']['index']
                    parts[sel]='leg'+str(j-63)
            if key.startswith('brig/') and g['name']=='faceplate':parts[sel]='plate'
            ids[sel]=bone
        ok=m['initial'].astype(bool)&m['valid'].astype(bool)&~np.isin(m['element'],exclude)
        for part in sorted(set(parts)-{'body'}):
            yield part,rigid(m,ids,ok&(parts==part))
        data=rigid(m,ids,ok&(parts=='body'))
        if 'cables.json' in side:cables(m,data,get(side['cables.json']))
    if exclude:
        fingers=skin(side['finger_skin.npz'])
        data=tuple(np.concatenate(pair) for pair in zip(data,fingers))
    yield 'body',data

motion=get('motion.json')
mounts=get('mounts.json')['actors']
def weapon(actor,tag):
    entry=next(o['slots']['R'] for o in mounts[actor]['options'] if o['slots']['R']['weapon']==tag)
    b=asset('weapon/'+tag.lower());m=arrays(b['mesh'])
    data=rigid(m,np.full(len(m['vertices']),entry['socket']['bone']),m['valid']&m['initial'])
    mat=np.asarray(entry['socket']['bind'])@np.asarray(entry['inverseWeaponBind'])
    v=data[0][:,:,:3]
    v[:]=v@mat[:3,:3].T+mat[:3,3]
    return b,data

def sample(actor,tag):
    c=next(x for x in motion[actor]['clips'] if x['tag']==tag)
    path=Path(c['stream'])
    assert path.read_text().split(chr(34))[1]==path.stem
    buf=zlib.decompress(base64.b64decode(path.read_text().split('"')[3]))
    return np.frombuffer(buf,np.float32).reshape(c['frames'],-1,3,4)

def j4(folder,tag,side):
    p=ca/folder
    bind=np.asarray(get(side['binding.json'])['schema']['bind'])
    axis=np.array([[0,1,0],[0,0,1],[-1,0,0]])
    scale=16;offset=np.zeros(3)
    if folder.startswith('brig'):
        # All solved clips are authored on the small rig. Convert displacement once.
        ref=asset('brig/brig')['sidecars']
        bind=np.asarray(get(next(f for s,f in ref.items() if s.endswith('brig\\binding.json')))['schema']['bind'])
        p=p/'solved';offset[1]=.25
    if folder.startswith('walker'):scale=8
    if folder.startswith('cargo'):
        scale=10.5;offset[2]=45.15;axis[[0,2]]*=-1
    if folder.startswith('turret'):offset[1]=13.83 if folder.endswith('tripod') else .624*2.15
    if folder.startswith('fallen'):
        axis[0]*=-1
        solved=np.load(p/'body'/(tag+'.npz'))
        v=np.tile(bind,(len(solved['object_pose']),1,1))
        v[:,solved['bones']]=solved['object_pose']
    else:v=np.load(p/(tag+'.npy'))
    def pt(a):return (a[...,4:7]@axis.T*scale+offset)/16
    def rot(a):return Rotation.from_quat(a[...,:4].reshape(-1,4)).as_matrix().reshape(*a.shape[:-1],3,3)
    r=axis@rot(v)@rot(bind).transpose(0,2,1)@axis.T
    if folder.startswith(('eye','turret')):r*= (v[:,:,7]/bind[:,7])[...,None,None]
    return np.concatenate([r,pt(v)[...,None]-r@pt(bind)[...,None]],axis=3)
def rest(count):return np.tile(np.eye(4)[:3],(1,count,1,1))
def palette(name,v):
    assert np.isfinite(v).all()
    assert len(v)<2000
    (out/(name+'.pose.gz')).write_bytes(gzip.compress(struct.pack('>ii',*v.shape[:2])+v.astype('>f4').tobytes(),mtime=0))
    return v.shape[1]
def texture(key,b):
    blob=b['maps']['base']['blob']
    path=tex/(key+'.png')
    data=raw(blob)
    if not path.exists() or path.read_bytes()!=data:path.write_bytes(data)
    path.with_suffix('.png.mcmeta').write_text('{"texture":{"blur":true,"clamp":true}}\n')
def mesh(name,data,n):
    v,i,w=data
    used=np.unique(i[w>0])
    assert 0<=min(used)<=max(used)<n and len(used)<=76,(name,used,n)
    write_part(out/(name+'.mesh.gz'),[(int(b),-1) for b in used],v.copy(),np.searchsorted(used,np.where(w>0,i,used[0])),w)

catalog={}
def build(name,key,folder='',tags=(),actor='',gun='',factor=1):
    b=asset(key)
    side={Path(k).name:f for k,f in b['sidecars'].items() if not k.endswith('j4\\binding.json')}
    poses={}
    for action,tag in tags:
        v=sample(actor,tag) if actor else j4(folder,tag,side)
        if actor=='fallen-Special3-wretch':v=v[:,:len(motion[actor]['bones'])]
        if factor!=1:v[:,:,:,3]*=factor
        poses[action]=v
    if folder.startswith('eye'):
        # fire_1 is an additive layer evaluated against the native reference by J4.
        # Compose its bind-space delta with the idle body, never display the reference as a physical origin.
        layer=poses['attack']
        idle=poses['idle'][np.arange(len(layer))%len(poses['idle'])]
        poses['attack']=np.concatenate([idle[...,:3]@layer[...,:3],
            idle[...,:3]@layer[...,3:]+idle[...,3:]],axis=-1)
        for k in ('pulse','blink'):
            if k in poses:poses[k][:,:,:,3]+=poses['idle'][0,1,:,3]-poses[k][0,1,:,3]
    if 'idle' not in poses:poses['idle']=rest(next(iter(poses.values())).shape[1] if poses else 1)
    if 'mesh_binding.json' in side:
        # Draw-only limb alignment. Never replace a socket, parent, or digit in the action itself.
        groups=b['groupSources']['groups']
        bones={g['uuid']:g['match']['index'] for g in groups if g['match']}
        for rule in get(side['mesh_binding.json'])['segments']:
            a,z=(bones[rule[t]] for t in ('start','end'))
            p,q=(np.asarray(rule[t])/16 for t in ('pivot','target'))
            index=poses['idle'].shape[1]
            for action,v in poses.items():
                r=v[:,a,:,:3]
                start=r@p+v[:,a,:,3]
                end=v[:,z,:,:3]@q+v[:,z,:,3]
                old,new=r@(q-p),end-start
                cross=np.cross(old,new)
                angle=np.arctan2(np.linalg.norm(cross,axis=1),(old*new).sum(1))
                delta=Rotation.from_rotvec(cross*(angle/np.maximum(np.linalg.norm(cross,axis=1),1e-12))[:,None]).as_matrix()
                t=delta@r
                extra=np.concatenate([t,(start-t@p)[...,None]],axis=-1)
                poses[action]=np.concatenate([v,extra[:,None]],axis=1)
            for g in groups:
                if g['uuid'] in rule['draw_groups']:g['match']['index']=index
    tracks={}
    for action,v in poses.items():
        ref=(actor.replace('-','_').lower() or name)+'_'+action
        n=palette(ref,v)
        assert n==poses['idle'].shape[1]
        tracks[action]=ref
    if '--tracks' in sys.argv:
        prev=catalog[name]
        assert prev['tracks'].items()<=tracks.items()
        prev['tracks']=tracks
        return
    texture(name,b)
    parts={}
    for slot,data in base(key,b,side):
        mesh(name+'_'+slot,data,n);parts[slot]=[name+'_'+slot,name]
        if slot=='body' and 'emission' in b['maps']:
            # The overlay has its own alpha. Only submit quads touching an emissive texel.
            rgb=np.asarray(Image.open(io.BytesIO(raw(b['maps']['emission']['blob']))).convert('RGB'))
            alpha=rgb.max(2)
            mask=np.zeros(len(data[0]),bool)
            uv=data[0][:,:,3:].copy();uv[:,:,1]=1-uv[:,:,1]
            for row,u in enumerate(uv):
                x,y=np.maximum(0,(u.min(0)*alpha.shape[0]).astype(int)-1)
                X,Y=(u.max(0)*alpha.shape[0]).astype(int)+2
                mask[row]=np.any(alpha[y:Y,x:X]>8)
            if mask.any():
                em=name+'_light'
                Image.fromarray(np.dstack([rgb,alpha])).save(tex/(em+'.png'))
                mesh(em,tuple(x[mask] for x in data),n);parts['light']=[em,em]
    if gun:
        wb,data=weapon(actor,gun)
        ref='gun_'+gun.lower()
        texture(ref,wb);mesh(ref,data,n);parts['weapon']=[ref,ref]
    # Entity coordinates are the feet of the collision box. Keep the source
    # motion untouched, including its vertical excursion about the idle eye.
    origin=0.
    if folder.startswith('eye'):
        origin=-float(poses['idle'][0,1,1,3])
    catalog[name]=dict(tracks=tracks,parts=parts,origin=origin)
    print(name,n,list(parts),flush=True)

if '--tracks' in sys.argv:catalog=json.loads((out/'catalog.json').read_bytes())
for i,name in enumerate(('servitor','exile_servitor','prime_servitor','barrier_servitor')):
    k=('servitor','exile','prime','servitor')[i]
    build(name,'eye/'+k if i!=3 else 'barrier-servitor/base','eye_j4/'+k,[('idle','80E10740'),('attack','80E10741')]+([('pulse','80E10765'),('blink','80E10764')] if i in (1,2) else []))
for k in ('brig','factory','exile'):
    build(k+'_brig' if k!='brig' else 'brig','brig/'+k,'brig_j4/brig',[('idle','80E15E2E'),('attack','80E15DED'),('evade_left','80E15E0B'),('evade_right','80E15E0A')],factor=1 if k=='brig' else 2.5)
for k,tag in [('rotary','80CC0ADB'),('tripod','80A71E82')]:
    build(k+'_turret','turret/'+k,'turret_j4/'+k,[('attack',tag)])
for k in ('hauler','standard','treasure'):
    build(k+'_hauler' if k!='hauler' else k,'cargo/'+k)
for k in ('base','elite','miniboss','boss'):
    build('overload_captain'+('' if k=='base' else '_'+k),'overload-captain/'+k,
          tags=[('idle','80E11626'),('attack','80E11243'),('blink','80E11414'),('pulse','80E11619'),('stun','80E11622')],actor='overload-captain',gun='80A6DEFD')
build('avarokk','avarokk/boss',tags=[('idle','80E11626'),('attack','80E11243'),('pulse','80E1160D'),('rally','80E11619')],actor='avarokk',gun='80A6DBF2')
build('special3_wretch','fallen-special3-wretch/base',tags=[('idle','80E11057'),('attack','80E11013')],actor='fallen-Special3-wretch',gun='80A6DCED')
build('special3_vandal','fallen/special3-vandal','fallen_j4/Special3-vandal',[('idle','80E185CE'),('attack','80E185DF')])
build('skiff','cargo/skiff','cargo_j4/skiff',[('idle','80A8A4E2'),('drop','80A8A4DE'),('close','80A8A4E5')])
for k in ('walker','scorn'):
    build('walker' if k=='walker' else 'scorn_walker','walker/'+k,'walker_j4/'+k,
          [('idle','80A8AF52'),('move','80A8AF53'),('death','80A8AF5B'),('air','80A8AF62'),('seat','80A8AF69'),('exit','80A8AF66'),
           ('collapse','80A8AF65'),('exposed','80A8AF5D'),('recover','80A8AF60'),
           ('emp','80A8AF67'),('land','80A8AF61'),('back','80A8AF6E'),('left','80A8AF54'),('right','80A8AF56'),
           ('turn_l','80A8AF55'),('turn_r','80A8AF51'),('fire_in','80A8AF5F'),('fire_hold','80A8AF68'),('fire_out','80A8AF63'),
           ('spawn_in','80A8AF5E'),('spawn_hold','80A8AF64'),('spawn_out','80A8AF74')])
build('wreck','walker/wreck')
(out/'catalog.json').write_text(json.dumps(catalog,indent=2)+'\n')
