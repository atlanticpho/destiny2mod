"""Compile frozen Cabal artwork and original sampled action palettes into the shared CAP1 format.
Usage: python -B tools/cabal_integration/build_cabal.py <workspace> [one family]
"""
import sys,json,hashlib,struct,zlib,gzip,base64,io
import numpy as np
from pathlib import Path
from scipy.spatial.transform import Rotation
from PIL import Image
project=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(project/'tools/fallen_integration'))
from compile_captain import write_part
root=Path(sys.argv[1]);ca=root/'art/enemies/cabal_20261218'
d=root/'research/runs/enemy-preflight-20261223'
assets=project/'src/main/resources/assets/destiny2mod'
out=assets/'enemy/cabal';tex=assets/'textures/entity/cabal'
for p in (out,tex):p.mkdir(exist_ok=True,parents=True)
def read(p):return json.loads(Path(p).read_bytes())
checks=read(d/'checksums.json')
def raw(name):
    data=(d/name).read_bytes()
    assert hashlib.sha256(data).hexdigest()==checks.get(name,Path(name).stem),name
    return data
def frozen(name):return json.loads(raw(name))
def asset(name):return frozen('assets/cabal/'+name+'.json')
def arrays(name):return dict(np.load(io.BytesIO(raw(name))))
def dependency(b,p):
    key=b['sidecars'].get(str(p))
    return frozen(key) if key else read(p)
motion=frozen('motion.json');mounts=frozen('mounts.json')['actors']
axes=np.array([[0,-1,0],[0,0,1],[-1,0,0]])
# MC loadout and state choices, not native spawn probabilities or AI schedules.
families={
 'legionary':('legionary','cabal-legionary',1,'80A7809A','80A780A8'),
 'phalanx':('phalanx','shield-phalanx',0,'80E1C0E8','80E1C0E6'),
 'psion':('psion','cabal-psion',3,'80E1CEE2','80E1CED9'),
 'centurion':('unit','unit-base',2,'80A7809A','80A780A8'),
 'gladiator':('gladiator','gladiator-gladiator',0,'80E1C38C','80E1C396'),
 'colossus':('heavy','heavy-base',0,'80E1C50A','80E1C50B'),
 'incendior':('flame','flame-base',0,'80E134A1','80A78103'),
 'war_beast':('war_beast',None,0,'80E1C370','80E1C201'),
 'scorpius':('tripod',None,0,'80E1C268','80E1C26A'),
 'barrier_colossus':('barrier-colossus','barrier-colossus',0,'80E1C50A','80E1C50B'),
 'unstoppable_incendior':('unstoppable-incendior','unstoppable-incendior',0,'80E134A1','80A78103'),
 'bracus_zahn':('bracus_zahn','zahn',1,'80A7833D','80A78103'),
 'goliath':('goliath',None,0,'bind','turret'),
 'harvester':('red-80a5a492',None,0,'bind','80A8A4CD')}
ranks=['base','elite','miniboss','boss']
def skin_matrix(q,bind):
    bind=np.array(bind)
    rot=Rotation.from_quat(q[:,:,:4].reshape(-1,4)).as_matrix().reshape(*q.shape[:2],3,3)
    r=axes@rot@Rotation.from_quat(bind[:,:4]).as_matrix().transpose(0,2,1)@axes.T*(q[:,:,7]/bind[:,7])[...,None,None]
    t=q[:,:,4:7]@axes.T-(r@(bind[:,4:7]@axes.T)[...,None])[...,0]
    return np.concatenate((r,t[...,None]),-1)
def take(actor,tag):
    clip=next(i for i in motion[actor]['clips'] if i['tag']==tag)
    data=zlib.decompress(base64.b64decode(Path(clip['stream']).read_text().split('"')[3],validate=True))
    f=clip['frames'];n=clip['shape'][1]
    buf=np.frombuffer(data,'<f4').reshape(-1,3,4)
    return buf[:n*f].reshape(f,n,3,4),buf[n*f:].reshape(f,-1,3,4)
def draw_source(b,actor,tag,groups,rule,layout):
    n=len(groups)
    if actor=='zahn' and tag in ('80A78120','80A78142','80A780FA','80A7808A'):return zahn_primary(tag)
    if actor:return take(actor,tag)
    if kind=='war_beast':
        folder=ca/'cabal_motion/war_beast'
        q=np.load(folder/'primary'/(tag+'.npz'))['object_qxyz_w_txyz_s']
        z=skin_matrix(q,read(folder/'binding.json')['schema']['bind'])
        by_name={g['name']:g['match']['index'] for g in groups}
        m=z[:,[by_name[name] for name in layout['order']]].copy()
        for h in rule['limb_registration']:
            a,c=h['bones'];p,t=np.array(h['rest'])/16
            v=t-p; i=layout['order'].index(h['draw'])
            start=z[:,a,:,:3]@p+z[:,a,:,3]
            end=z[:,c,:,:3]@t+z[:,c,:,3]
            delta=end-start-m[:,i,:,:3]@v
            if h['type']=='shell':
                free=delta*np.minimum(1,h['play']/16/np.maximum(np.linalg.norm(delta,axis=1),1.e-12))[:,None]
                start=start+free*h['share'];delta-=free
            m[:,i,:,:3]+=delta[:,:,None]*v/(v@v)
            m[:,i,:,3]=start-m[:,i,:,:3]@p
        return z,m
    if kind=='scorpius':
        folder=ca/'red_next/tripod';q=np.load(folder/'primary.npy')
        clips=read(folder/'samples.json')['clips'];offset=0
        for c in clips:
            if c['tag']==tag:break
            offset+=c['frames']
        assert c['tag']==tag,tag
        z=skin_matrix(q[offset:offset+c['frames']],read(folder/'binding.json')['schema']['bind'])
        link=dependency(b,b['dependencies']['rig'][1])['bones']
        return z,z[:,[link[g['name']] for g in groups]]
    z=np.broadcast_to(np.eye(4)[:3],(1,n,3,4)).copy()
    if tag!='bind' and kind=='harvester':
        bind=np.fromfile('E:/A1/weapons/mountaintop/base_sandbox/raw/80A5A388.bin','<f4',112,offset=1584).reshape(14,8)
        z=skin_matrix(np.load(ca/'red_vehicles/sampled.npz')[tag],bind)
        inv=np.linalg.inv(z[:,1:2,:,:3])
        z=np.concatenate((inv@z[:,:,:,:3],inv@(z[:,:,:,3:]-z[:,1:2,:,3:])),axis=3)
    return z,z[:,[g['match']['index'] for g in groups]]
def compact(v,ids,w,mat):
    # Reduce support by baking linear combinations of *matrices*, never by dropping weights.
    assert np.allclose(w.sum(-1),1,atol=1.e-5)
    idx=np.zeros((*w.shape[:2],4),int);wt=np.zeros_like(idx,float)
    if w.shape[2]<=4:
        idx[:,:,:w.shape[2]]=ids;wt[:,:,:w.shape[2]]=w
    else:
        order=np.argsort(-w,axis=2)
        w=np.take_along_axis(w,order,axis=2);ids=np.take_along_axis(ids,order,axis=2)
        idx[:]=ids[:,:,:4];wt[:]=w[:,:,:4]
        cache={}
        for i,j in zip(*np.where(w[:,:,4:].sum(2)>0)):
            t=w[i,j,3:];s=t.sum();t=t/s
            key=(tuple(ids[i,j,3:]),tuple(t))
            if key not in cache:
                cache[key]=len(mat)
                mat.append(sum(mat[b]*k for b,k in zip(ids[i,j,3:],t) if k))
            idx[i,j,3]=cache[key];wt[i,j,3]=s
    idx[wt==0]=0
    return v,idx,wt
def tri(a):
    # Keep the two source triangles on the same diagonal. Unpaired cloth uses one degenerate half.
    return a[:,[0,2,1,1]]
sys.path.insert(0,str(project/'tools/destiny_skill_assets/latest'))
import current_control_codec as codec
capture=root/'research/runs/cabal-native-combat-20261223'
extra=capture.with_name(capture.name+'-r2')
sequence_root=capture.with_name('cabal-native-combat-20261224')
selection=read(sequence_root/'selection.json')
crew_only=sys.argv[2:]==['--pod-crew']
unmapped=set()
options=dict(centurion=[4],colossus=[1],barrier_colossus=[1],bracus_zahn=[0,2])
def parent_asset(b):
    return asset({'barrier_colossus':'heavy-base','unstoppable_incendior':'flame-base'}.get(kind)) if kind in ('barrier_colossus','unstoppable_incendior') else b
def zahn_primary(tag):
    # Shared Legionary actions use the same primary chain. The 19 accessory channels are incompatible.
    # Use the matched primary chain only. Carry the boss-only children with their
    # animated parent, preserving the baked grip and attachments from the boss stance.
    sys.path.insert(0,str(project/'tools/weapon_pipeline'))
    from source_current_body_rig import evaluate
    rig=read(root/'art/enemies/bracus_zahn_20261220/binding.json')
    s=rig['schema']
    def controls(name):
        clip=codec.parse_clip((ca/'cabal_motion/raw'/(name+'.bin')).read_bytes())
        q=np.stack([codec.evaluate_clip(clip,float(i))[0]for i in range(clip['frames'])])
        q[:,:,4:7]*=1.35
        return q
    base=controls('80A7833D');incoming=controls(tag)
    z,_=take('zahn','80A7833D')
    def pose(v):return skin_matrix(np.stack([evaluate(s,row) for row in v]),s['bind'])
    same=np.max(np.abs(pose(base)-z),axis=(0,2,3))<.0001
    assert same[:32].all()
    ix=np.arange(len(incoming))%len(z)
    q=base[ix].copy();q[:,:50]=incoming[:,:50]
    solved=pose(q)
    delta=np.broadcast_to(np.eye(4),(len(ix),69,4,4)).copy()
    old=delta.copy();old[:,:,:3]=z[ix]
    delta[:,:,:3]=solved
    delta=delta@np.linalg.inv(old)
    for i,h in enumerate(s['hierarchy']):
        if not same[i]:delta[:,i]=delta[:,h['parent']]
    return (delta@old)[:,:,:3].astype('f'),np.empty((len(ix),0,3,4),'f')
shared_legionary={'80A783A0','80A78331','80A78324','80A78328','80A7839A','80A78344','80A7831E'}
def action_tracks(b,actor):
    roles={}
    if kind=='phalanx':roles.update(deploy='80E1C0EB',field='80E1C0EF',recover='80E1C0F4',down='80E1C0EA')
    family={'barrier_colossus':'colossus','unstoppable_incendior':'incendior'}.get(kind,kind)
    table=selection.get(family,{})
    for n in ('fire','fire1','fire2','flinch'):
        if n in table and not (kind=='gladiator' and n=='flinch'):
            roles[n]=table[n][0][0]
    if not actor and kind!='war_beast':return roles
    known={c['tag'] for c in motion[actor]['clips']} if actor else {p.stem for p in (ca/'cabal_motion/war_beast/primary').glob('*.npz')}
    if actor=='zahn':known.update(('80A78120','80A78142','80A780FA','80A7808A'))
    if kind=='legionary':known.update(shared_legionary)
    names=['new_target','melee','surprise_front','airborne','jump_up_high_exit','stun_exit','melee_close','melee_alt','melee_leap','evade_left','evade_right','brace','ultra_aoe','jump_up_high_enter','victory_taunt','throw_grenade']
    if kind in ('psion','incendior'):names.extend(('drop_pod','pod_land'))
    for name in names:
        choices=table.get(name,[])
        for index,(tag,weight) in enumerate(choices):
            if tag not in known:
                unmapped.add((kind,name,tag));continue
            if index and name not in ('new_target','melee_close','melee'):continue
            if index:assert abs(weight-(index+1)/len(choices))<1e-5
            roles[name+(str(index) if index else '')]=tag
    return roles
def trs(q):
    a=np.broadcast_to(np.eye(4),(*q.shape[:-1],4,4)).copy()
    a[...,:3,:3]=axes@Rotation.from_quat(q[...,:4].reshape(-1,4)).as_matrix().reshape(*q.shape[:-1],3,3)@axes.T*q[...,7,None,None]
    a[...,:3,3]=q[...,4:7]@axes.T
    return a
def recoil(b,tag,source,draw,groups,layout,actor,primary=False):
    # Native layer 1 local deltas composed at the animated joint. Preserve the
    # source deformation and authored component registration on the right.
    use=parent_asset(b)
    rig=read(next(t for t in use['dependencies']['rig'] if Path(t).name=='binding.json'))
    path=next(folder/(tag+'.bin') for folder in (ca/'cabal_motion/raw',ca/'shield_trace/raw',capture/'current/raw') if (folder/(tag+'.bin')).exists())
    tr=codec.parse_clip(path.read_bytes())
    q=np.stack([codec.evaluate_clip(tr,float(i))[0] for i in range(tr['frames'])])
    if kind=='bracus_zahn':q[:,:,4:7]*=1.35
    sche=rig['schema'];bind=trs(np.array(sche['bind']));n=len(bind)
    ix=np.arange(len(q))%len(source)
    if kind=='phalanx':ix[:]=len(source)-1
    z=source[ix].astype(float);m=draw[ix].astype(float)
    world=np.broadcast_to(np.eye(4),(len(ix),n,4,4)).copy()
    world[:,:,:3]=z[:,:n]@bind
    local=np.broadcast_to(np.eye(4),world.shape).copy()
    # Never map a same-length, unrelated accessory group by position.
    count=21 if kind=='psion' else min(q.shape[1],len(rig['channel_to_bone']))
    if kind in ('legionary','centurion','bracus_zahn','incendior','unstoppable_incendior'):
        raw_clip=path.read_bytes()
        assert struct.pack('<II',0xFFCA31D7,50) in raw_clip
        if kind=='centurion':
            count=60 if struct.pack('<II',0xE4D52C17,10) in raw_clip else 50
        elif kind=='legionary' or struct.pack('<II',0x8472F619,19) not in raw_clip:count=50
    local[:,rig['channel_to_bone'][:count]]=trs(q[:,:count])
    delta=world@local@np.linalg.inv(world)
    for i,h in enumerate(sche['hierarchy']):
        p=h['parent']
        if p>=0:
            assert p<i
            delta[:,i]=delta[:,p]@delta[:,i]
    if primary:
        # Reconstruct from original primary controls and the existing accessory
        # stance. Cloth stays relative to the animated pelvis.
        sys.path.insert(0,str(project/'tools/weapon_pipeline'))
        from source_current_body_rig import evaluate
        idle=codec.parse_clip((ca/'cabal_motion/raw/80A7809A.bin').read_bytes())
        base=np.stack([codec.evaluate_clip(idle,float(i))[0]for i in ix])
        base[:,:count]=q[:,:count]
        # The unused bone 42 reads bone 24 ahead of its writer, as in the
        # frozen dependency-order bake. Defer its evaluation, not its channel.
        assert sche['descriptors'][55]['bone']==42 and sche['descriptors'][55]['reference']==24
        order=[i for i in range(69) if i!=55]+[55]
        ordered=dict(sche,descriptors=[sche['descriptors'][i]for i in order])
        incoming=skin_matrix(np.stack([evaluate(ordered,row[order])for row in base]),sche['bind'])
        old=np.broadcast_to(np.eye(4),world.shape).copy()
        old[:,:,:3]=z[:,:n]
        new=old.copy();new[:,:,:3]=incoming
        delta=new@np.linalg.inv(old)
        core=set(rig['channel_to_bone'][:count])
        for i,h in enumerate(sche['hierarchy']):
            if i not in core and h['parent']>=0:delta[:,i]=delta[:,h['parent']]
    def apply(a,d):
        out=d[:,:,:3,:3]@a
        out[:,:,:,3]+=d[:,:,:3,3]
        return out
    z[:,:n]=apply(z[:,:n],delta)
    if m.shape[1]:
        lut={g['name']:g['match']['index'] for g in groups if g.get('match') and 'index'in g['match']}
        if kind=='scorpius':lut=dependency(b,b['dependencies']['rig'][1])['bones']
        order=layout.get('order',[g['name'] for g in groups])
        if kind=='centurion':
            base=asset('unit-base');order=dependency(base,base['dependencies']['rig'][1])['order']
        if 'skin' not in b['dependencies']:
            assert len(order)==m.shape[1],(kind,len(order),m.shape)
            m=apply(m,delta[:,[lut.get(k,0)for k in order]])
    return z.astype(source.dtype),m.astype(draw.dtype),ix

def geom(b,actor,roles):
    q=arrays(b['mesh'])
    groups=b['groupSources']['groups']
    names=[g['name'] for g in groups]
    dep=b['dependencies']
    rule=dependency(b,dep['rig'][0])
    layout=dependency(b,dep['rig'][1]) if 'layout.json' in dep['rig'][1] else {}
    z=[];m=[];frames=[];indices=[]
    for role,tag in roles.items():
        primary=kind=='legionary' and tag in shared_legionary
        orig=roles['idle'] if primary or role in ('fire','fire1','fire2','flinch') else tag
        source,component=draw_source(b,actor,orig,groups,rule,layout)
        ix=np.arange(len(source))
        if primary or role in ('fire','fire1','fire2','flinch'):source,component,ix=recoil(b,tag,source,component,groups,layout,actor,primary)
        z.append(source);m.append(component);frames.append(len(source))
        if 'cloth' in rule:
            idx=layout['timecodes'].index([orig,0])
            assert layout['timecodes'][idx+ix.max()]==[orig,ix.max()]
            indices.extend(idx+ix)
    z=np.concatenate(z);m=np.concatenate(m)
    mat=list(z.swapaxes(0,1));base=len(mat);mat.extend(m.swapaxes(0,1))
    layers=[]
    if 'skin' in dep:
        p=Path(dep['skin'][0]);t=np.load(p)
        v=t['triangles'].copy()
        v[:,:,4]=1-v[:,:,4]
        ids=t['indices'].astype(int); w=t['weights'].astype(float)
        assert ids[w>0].max()<base
        # All primary face pairs share their diagonal. Cloth and tubes also contain isolated triangles.
        eq=(np.abs(v[::2,1]-v[1::2,0]).max(-1)<1e-6)&(np.abs(v[::2,2]-v[1::2,2]).max(-1)<1e-6)
        def pair(arr):return np.concatenate((arr[::2][eq][:,[0,2,1]],arr[1::2][eq,1:2]),axis=1)
        for a in (pair,lambda arr:tri(arr[np.repeat(~eq,2)])):
            if len(a(v)):layers.append(('body',a(v),a(ids),a(w)))
    else:
        order=layout.get('order',names)
        if kind=='centurion':order=dependency(asset('unit-base'),asset('unit-base')['dependencies']['rig'][1])['order']
        owners=q['owner'][q['element']]
        ids=np.array([base+order.index(names[i]) if names[i] in order else -1 for i in owners])
        for i,g in enumerate(groups):
            if g['name'] in ('inner_L','inner_R') and kind=='centurion':ids[owners==i]=g['match']['index']
        for name,bone in rule.get('draw_bone_override',{}).items():
            if name in names:ids[owners==names.index(name)]=bone
        rest=q['vertices'].astype(float);rest[:,:,:3]/=16
        mask=q['initial']&q['valid']
        u=np.repeat(ids[:,None,None],4,axis=1)
        w=np.ones_like(u,float)
        skins=list(rule.get('component_skin',{}).values())
        if 'carapace_skin'in rule:skins.append(rule['carapace_skin'])
        # The static mesh order is keyed by UUID, not by vertex value.
        if 'baseRows' in layout:
            uid=[i[0]for i in frozen(b['tree'])['elements']]
            faces={};counters={}
            for i,e in enumerate(q['element']):faces.setdefault(uid[e],[]).append(i)
            face_index=[]
            for row in layout['baseRows']:
                key=row['uuid'];start=counters.get(key,0);n=row['triangles']//2
                face_index.extend(faces.get(key,[])[start:start+n])
                counters[key]=start+n
            by=np.asarray(face_index)
            assert len(by)==len(mask) and len(set(face_index))==len(mask),b['id']
        else:by=np.arange(len(mask))
        def selected(rows):
            t=np.asarray(rows);assert np.array_equal(t[1::2],t[::2]+1) and not (t[::2]%2).any()
            return by[t[::2]//2]
        for s in skins:
            faces=selected(s['triangles'])
            ix=np.array(s['indices']).reshape(-1,6)[:,[0,2,1,4]]
            assert np.max(abs(np.array(s['rest'])[ix]/16-rest[faces,:,:3]))<.001
            weights=np.array(s['weights'])[ix];bones=np.broadcast_to(s['bones'],weights.shape)
            layers.append(('body',*compact(rest[faces],bones,weights,mat)));mask[faces]=False
        for h in rule.get('heel',[]):
            faces=selected(h['triangles']);t=np.array(h['ankle_weight']).reshape(-1,6)[:,[0,2,1,4]]
            wt=np.stack((1-t,t),axis=2)
            bones=np.broadcast_to([base+order.index(k+h['side']) for k in ['shin','ankle']],wt.shape)
            layers.append(('body',*compact(rest[faces],bones,wt,mat)));mask[faces]=False
        if 'cloth'in rule:
            c=rule['cloth'];tab=c['layout'];folder=Path(b['baseFolder'])
            mask[selected(tab['triangles'])]=False
            v=np.array(tab['faces']);v[:,:,:3]/=16
            bb=np.load(folder/c['replay'])['bb'][indices]+np.load(folder/c['support'])['delta'][indices]
            delta=(bb-np.load(folder/c['cage'])['P'])/16
            pelvis=m[:,order.index('pelvis')]
            off=len(mat)
            for dx in delta.swapaxes(0,1):
                f=pelvis.copy();f[:,:,3]+=np.einsum('fij,fj->fi',pelvis[:,:,:3],dx);mat.append(f)
            wi=np.array(tab['weights']).reshape(len(v),3,-1)
            ii=np.array(tab['indices']).reshape(wi.shape)+off
            layers.append(('body',*compact(tri(v),tri(ii),tri(wi),mat)))
        assert ids[mask].min()>=0 and ids[mask].max()<base+m.shape[1],(b['id'],ids[mask].min(),ids[mask].max(),base,m.shape)
        for t in np.unique(q['texture'][mask]):
            ok=mask&(q['texture']==t)
            layers.insert(0,('body' if t==0 else 'layer1',*compact(rest[ok],u[ok],w[ok],mat)))
    if actor:
        for hand,slot in mounts[actor]['options'][families[kind][2]]['slots'].items():
            wb=frozen('assets/'+slot['asset']+'.json')
            wq=arrays(wb['mesh'])
            v=wq['vertices'][wq['valid']&wq['initial']].astype(float);v[:,:,:3]/=16
            a=slot['socket'];transform=z[:,a['bone']]@np.array(a['bind'])@np.array(slot['inverseWeaponBind'])
            idx=np.full(v.shape[:2]+(1,),len(mat));mat.append(transform)
            layers.append(('weapon'+hand,*compact(v,idx,np.ones_like(idx),mat)))
            b['maps']['weapon'+hand]=wb['maps']['base']
            for index,opt in enumerate(options.get(kind,[]),1):
                other=mounts[actor]['options'][opt]['slots'][hand]
                assert other['socket']['bone']==a['bone']
                label='alt'+str(index)
                ob=frozen('assets/'+other['asset']+'.json')
                oq=arrays(ob['mesh'])
                v=oq['vertices'][oq['valid']&oq['initial']].astype(float);v[:,:,:3]/=16
                delta=np.linalg.inv(np.array(a['bind'])@np.array(slot['inverseWeaponBind']))@np.array(other['socket']['bind'])@np.array(other['inverseWeaponBind'])
                v[:,:,:3]=v[:,:,:3]@delta[:3,:3].T+delta[:3,3]
                oj=np.full(v.shape[:2]+(1,),idx[0,0,0])
                layers.append((label,*compact(v,oj,np.ones_like(oj),mat)))
                b['maps'][label]=ob['maps']['base']
    return layers,np.stack(mat,axis=1),frames
def emission(b,layers):
    # Mask the original emission map to valid base pixels, then submit only intersecting faces.
    rgb=np.array(Image.open(io.BytesIO(raw(b['maps']['emission']['blob']))).convert('RGB'))
    base=np.array(Image.open(io.BytesIO(raw(b['maps']['base']['blob']))).convert('RGBA'))
    mask=(rgb.max(2)>8)&(base[:,:,3]>=128)
    pixels=np.dstack((np.maximum(rgb,base[:,:,:3]),mask.astype(np.uint8)*255))
    texbuf=io.BytesIO()
    Image.fromarray(pixels).save(texbuf,format='PNG')
    data=texbuf.getvalue()
    hh,ww=mask.shape
    jj=np.pad(mask.astype(np.int32).cumsum(0).cumsum(1),((1,0),(1,0)))
    for label,v,idx,wt in list(layers):
        if label!='body':continue
        uv=v[:,:,3:5].copy();uv[:,:,1]=1-uv[:,:,1]
        x,y=np.floor(uv.min(1)*[ww,hh]).astype(int).clip(0,[ww-1,hh-1]).T
        X,Y=np.ceil(uv.max(1)*[ww,hh]).astype(int).clip(1,[ww,hh]).T
        overlap=(jj[Y,X]-jj[Y,x]-jj[y,X]+jj[y,x])>0
        if overlap.any():layers.append(('light',v[overlap],idx[overlap],wt[overlap]))
    return data
def emit(name,b,actor,roles):
    layers,m,frames=geom(b,actor,roles)
    light=emission(b,layers) if 'emission'in b['maps'] else None
    result=dict(tracks={},parts={},origin=6.02 if kind=='harvester' else 0,source=roles)
    assert np.isfinite(m).all()
    start=0
    for role,f in zip(roles,frames):
        a=m[start:start+f].astype('>f4');start+=f
        blob=struct.pack('>ii',*a.shape[:2])+a.tobytes()
        tag='pose_'+hashlib.sha256(blob).hexdigest()[:20]
        if tag not in written_tracks:
            (out/(tag+'.pose.gz')).write_bytes(gzip.compress(blob,mtime=0))
            written_tracks.add(tag)
        result['tracks'][role]=tag
    if crew_only:return result
    for label in dict.fromkeys(v[0] for v in layers):
        png=light if label=='light' else raw(b['maps']['base' if label=='body' else label]['blob'])
        texture_id=hashlib.sha256(png).hexdigest()[:20]
        (tex/(texture_id+'.png')).write_bytes(png)
        v,j,w=[np.concatenate([a[i]for a in layers if a[0]==label]) for i in (1,2,3)]
        v=v[:,[2,3,1,0]];j=j[:,[2,3,1,0]];w=w[:,[2,3,1,0]]
        # Group adjacent faces by their required palette. Reuse immutable matrices across material sections.
        blocks=[];active=set();indices=[]
        for i,face in enumerate(j):
            use=set(face[w[i]>0].tolist())
            if len(active|use)>76:
                blocks.append((indices,sorted(active)));indices=[];active=set()
            active.update(use);indices.append(i)
        blocks.append((indices,sorted(active)))
        for index,(faces,bones) in enumerate(blocks):
            key=label+('_'+str(index) if index else '')
            assert max(bones)<m.shape[1]
            lut=np.zeros(m.shape[1],int);lut[bones]=np.arange(len(bones))
            data=(v[faces],lut[j[faces]],w[faces])
            h=hashlib.sha256(np.array(bones,'>i4').tobytes())
            for attr,dtype in zip(data,['>f4','u1','>f4']):
                h.update(attr.astype(dtype).tobytes())
            code=h.hexdigest()
            if code not in meshes:
                meshes[code]=(name+'_'+key).lower()
                write_part(out/(meshes[code]+'.mesh.gz'),[(i,-1)for i in bones],*data)
            result['parts'][key]=[meshes[code],texture_id]
    print(name,frames,m.shape[1],list(result['parts']),flush=True)
    return result
meshes={}
written_tracks=set()
catalog=read(out/'catalog.json') if crew_only else {}
for kind,(stem,actor,weapon,idle,attack) in families.items():
    if crew_only:
        if kind not in ('incendior','psion'):continue
    elif len(sys.argv)>2 and kind not in sys.argv[2:]:continue
    for rank in (['boss'] if kind=='bracus_zahn' else ['base'] if kind in ('goliath','harvester') else ranks):
        key=stem+('/'+rank if '-' in stem and actor or kind=='bracus_zahn' else '-'+rank if kind not in ('goliath','harvester') else '')
        k='cabal_'+kind+('_'+rank if kind not in ('goliath','harvester','bracus_zahn') else '')
        who='barrier-colossusXL' if actor=='barrier-colossus' and rank in ('miniboss','boss') else actor
        roles={'idle':idle}
        if kind in ('war_beast','gladiator','scorpius','harvester'):roles['attack']=attack
        move={'80A7809A':'80A78097','80E1CEE2':'80E1CEDF','80E1C38C':'80E1C3BA',
              '80E1C50A':'80E1C509','80E134A1':'80A78375','80A7833D':'80A78379','80E1C370':'80E1C1F9'}
        if idle in move:roles['move']=move[idle]
        roles.update(action_tracks(asset(key),who))
        if crew_only:
            before=catalog[k]
            cooked=emit(k,asset(key),who,{r:roles[r] for r in ('idle','drop_pod','pod_land')})
            assert all(before['tracks'][r]==cooked['tracks'][r] for r in ('idle','drop_pod'))
            for field in ('source','tracks'):before[field]['pod_land']=cooked[field]['pod_land']
        else:catalog[k]=emit(k,asset(key),who,roles)
if crew_only:
    (out/'catalog.json').write_text(json.dumps(catalog,separators=(',',':')),encoding='utf8')
if len(sys.argv)==2:
    from compile_drop_pod import compile_pod
    catalog['cabal_drop_pod']=compile_pod(extra/'pod',out,tex,write_part)
    (sequence_root/'unmapped.json').write_text(json.dumps(sorted(unmapped)))
    assert len(catalog)==48 and all(part[0]==part[0].lower()for p in catalog.values()for part in p['parts'].values())
    (out/'catalog.json').write_text(json.dumps(catalog,separators=(',',':')),encoding='utf8')
