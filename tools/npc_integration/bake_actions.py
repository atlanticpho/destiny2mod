"""Bake decoded absolute D2 bones to the current B4 local rig. Run from repository root."""
import sys, struct, json, hashlib
from pathlib import Path
REPO=Path.cwd()
sys.path.insert(0,str(REPO/'tools/npc_integration'))
from export_idle import C, HASH, R, align, np, ASSETS
D=Path(sys.argv[1]);F=Path(sys.argv[2]);I=D/'in'
read=lambda p: json.loads(p.read_text('utf-8-sig'))
a=read(F/'audit.json')
ev=read(F.parent/'npc-action-audit-20261220/evidence.json')['npcs']
ix=read(F/'track-index.json')
ps=read(F/'poses.json')+read(F/'extra-poses.json')
at=read(F/'attachments.json')
for r in at:
    if r['npc'] not in ['drifter','saint14']:continue
    b=(I/(r['sequence']+'.bin')).read_bytes()
    slot=b.rfind(bytes.fromhex('f1918080'))+24*(1+r['track'])
    ptr=slot+struct.unpack_from('<I',b,slot)[0]
    r['lifetime']=struct.unpack_from('<f',b,ptr+20)[0]
out=ASSETS/'sanctuary/actions';out.mkdir(parents=True,exist_ok=True)
manifest={};used=set()
def data(p):
    used.add(p['key'])
    return np.load(F/'poses'/(p['key']+'.npz'))
def u(v): file.write(struct.pack('>I',v))
def f(v): file.write(struct.pack('>f',v))
def string(s):
    b=s.encode('ascii');file.write(struct.pack('>H',len(b))+b)
def array(v):
    assert np.isfinite(v).all()
    file.write(v.astype('>f').tobytes())
def mesh(texture,parts):
    stream=[]
    for part in parts:
        path=sorted(I.glob(part+'-*.txt'))[0]
        for line in path.read_text('utf-8-sig').splitlines():
            t=line.split()
            if t[0]=='p':
                mat=t[1];vertices={};stage=t[2]
                tile={'80A86D71':0,'80A86D75':0,'80A86D74':1,'80A86D78':1,
                      '80A86C28':0,'80A86C34':1,'80A86C33':2,'80BFFC26':0,
                      '80C45BD5':0,'80C45BDC':1,'80BFFA25':0,'80BFFA26':0}.get(mat)
                tint={'80CF122E':0x626770,'80CF1297':0x383a43,'80CF1258':0x989693,
                      '80CF126F':0x403f3e,'80CF1264':0x605f61,'80CF123F':0x9cb2cc,
                      '80BFD94E':0x88e9cb if tile!=None else 0xe9bd77}.get(part,0xffffff)
            if t[0]=='v':
                v=np.array(t[2:],float);uv=v[3:]
                if tile==None:uv=np.array([.001,.002])
                else:uv=(np.clip(uv,.002,.998)+[tile%2,tile//2])/[2,2 if texture=='rahool' else 1]
                vertices[t[1]]=(C@v[:3],uv)
            if t[0]=='f' and (stage!='Transparents' or part=='80CF123F'):
                tri=[vertices[key] for key in t[1:]]
                x,y,z=[v[0] for v in tri];norm=np.cross(y-x,z-x)
                if np.linalg.norm(norm)<1e-12:continue
                norm/=np.linalg.norm(norm)
                for pos,uv in tri:stream.append([*pos,*uv,*norm,tint])
    string(texture);u(len(stream));array(np.array(stream))
    return len(stream)//3
def root(q):
    return q[:,src['hips'],4:7]
def retarget(p,shop,role):
    global src
    o=data(p);bind=o['bind'];q=o['poses'];m=len(q)
    ids={int(h):i for i,h in enumerate(o['bone_hashes'])}
    src={k:ids[h] for k,h in HASH.items()}
    world={};pos={};rot=[]
    scale=12/bind[src['hips'],6]
    delta=(root(q)-anchor)@C.T*scale
    for name,key in bones.items():
        b=src[key];adj=np.eye(3)
        if key in ['chest','waist']:
            end=ids[0x10BB4E0D] if key=='chest' else src['chest']
            adj=align([0,1,0],C@(bind[end,4:7]-bind[b,4:7]))
        if '_' in key:
            segment,s=key.split('_')
            child=dict(upperarm='forearm',forearm='hand',thigh='shin',shin='foot',hand='palm',foot='toe')[segment]
            # Weapon mounts only define the hand rest axis. Never follow their animated location.
            v=C@(bind[src[child+'_'+s],4:7]-bind[b,4:7])
            if segment=='foot': v[1]=0
            adj=align([0,0,-1] if segment=='foot' else [0,-1,0],v)
        world[name]=C@R.from_quat(q[:,b,:4]).as_matrix()@R.from_quat(bind[b,:4]).as_matrix().T@C.T@adj
        parent=targets[name].get('parent')
        while parent and parent not in bones:parent=targets[parent].get('parent')
        if parent:
            local=world[parent].transpose(0,2,1)@world[name]
            pos[name]=pos[parent]+world[parent]@(pivot[name]-pivot[parent])
        else:
            local=world[name];pos[name]=pivot[name]+delta
        rot.append(R.from_matrix(local).as_quat())
    floor=np.full(m,np.inf)
    for name in ['foot_L','foot_R']:
        points=np.array(targets[name]['poly_mesh']['positions']).reshape(-1,3)*16-pivot[name]
        floor=np.minimum(floor,(world[name][:,1]@points.T).min(1)+pos[name][:,1])
    delta[:,1]-=floor
    for v in pos.values():v[:,1]-=floor
    props=[]
    clip=p['key'][-8:]
    def prop(num,xyz,mat,start=0,end=m):
        end=min(m,end);start=max(0,start)
        if start>=end:return
        if mat.ndim==2:mat=np.broadcast_to(mat,(m,3,3))
        props.append((num,start,np.c_[xyz[start:end],R.from_matrix(mat[start:end]).as_quat()]))
    def marker(b,base,ref,offset=np.zeros(3),orient=np.eye(3)):
        mat=R.from_quat(q[:,b,:4]).as_matrix()
        xyz=q[:,b,4:7]+mat@offset
        return pos[base]+(xyz-q[:,src[ref],4:7])@C.T*16,C@mat@orient@C.T
    if n=='rahool' or (n=='banshee44' and shop):
        xyz,mat=marker(22,'hand_L','hand_L')
        if n=='banshee44':xyz += [1.2,-.35,-.95]
        prop(int(n=='banshee44'),xyz,mat)
    # No physical workbench in MC. Only draw the rifle while he works on it.
    if n=='banshee44' and not shop and role=='idle':
        xyz,mat=marker(22,'body','chest')
        prop(0,xyz+[0,0,1.55],mat)
    if n=='zavala' and shop:
        # Actor slot 5 has no independent motion track. Local MC attachment, not a source transform.
        prop(0,pos['head_mount']+[-8.6,1.7,-1.2],np.eye(3))
    if n=='crow' and shop:
        z=(I/'80A86D0C.bin').read_bytes()
        i=z.index(bytes.fromhex('93314ad1'))
        v=np.frombuffer(z[i-40:i-8],'<f')
        assert struct.unpack_from('<I',z,i-4)[0]==10
        xyz,mat=marker(10,'body','chest',v[4:7],R.from_quat(v[:4]).as_matrix())
        prop(0,xyz+[0,0,2.4],mat)
    if n=='drifter' and not shop:
        track=next((t['track'] for t in tracks if t['tag']==clip and t['track']<100),None)
        if track in coins:
            spawn=coins[track];start=round(spawn['at']*30)
            xyz,mat=marker(23,'hand_R','hand_R')
            toss=next((t for t in writes if t['dest']=='6AD05C09' and t['value'] and track<t['track']<track+5),None)
            # D6A3 includes its own release motion and a discontinuous reset.
            if clip=='80BFD6A3':
                xyz=pos['npc_root']+(q[:,23,4:7]-root(q))@C.T*16
                prop(0,xyz,mat,start,105)
            elif toss:
                k=round(toss['time']*30)
                prop(0,xyz,mat,start,k)
                for j in range(5):
                    aa=aux['80BFD6A'+hex(11+j)[2:].upper()][:,2]
                    x=xyz.copy();r=mat.copy();l=min(len(aa),m-k)
                    x[k:k+l]=xyz[k]+(aa[:l,4:7]-aa[0,4:7])@C.T*16
                    r[k:k+l]=C@R.from_quat(aa[:l,:4]).as_matrix()@C.T
                    prop(0,x,r,k,k+l)
                    props[-1]=(*props[-1],j+1)
            else:prop(0,xyz,mat,start,start+round(spawn["lifetime"]*30))
        elif clip=='80BFD6B9':
            aa=aux['80BFD6BB'][:,2]
            xyz=np.zeros((m,3));mat=np.tile(np.eye(3),(m,1,1));l=min(len(aa),m)
            xyz[:l]=(aa[:l,4:7]-anchor)@C.T*scale+[0,12,0]
            mat[:l]=C@R.from_quat(aa[:l,:4]).as_matrix()@C.T
            prop(0,xyz,mat,0,l)
    if n=='saint14' and clip in scatter:
        t=next(x['track'] for x in tracks if x['tag']==clip)
        for event in at:
            if event['npc']!=n or not t<event['track']<=t+5:continue
            i=round(event['at']*30)
            aa=aux[scatter[clip]][:,event['bone']]
            # Return tracks have empty helper references. Match their timed release to the hand.
            if clip in ['80BFD346','80BFD347']:
                j=np.argmax(aa[:,6]<aa[0,6]-.02)
                aa=aa[max(0,j-10):]
                l=min(len(aa),m-i)
                xyz=np.zeros((m,3));mat=np.tile(np.eye(3),(m,1,1))
                xyz[i:i+l]=pos['hand_R'][i]+(aa[:l,4:7]-aa[0,4:7])@C.T*scale
                mat[i:i+l]=C@R.from_quat(aa[:l,:4]).as_matrix()@C.T
            else:
                xyz=(aa[:,4:7]-anchor)@C.T*scale+[0,12,0];mat=C@R.from_quat(aa[:,:4]).as_matrix()@C.T
                l=min(len(aa),m)-i
            l=min(l,round(event["lifetime"]*30))
            stop=next((j for j in range(i,i+l) if xyz[j,1]<0),i+l)
            prop(0,xyz,mat,i,stop)
    return np.column_stack([delta,*rot]),props

aux={p['key'][-8:]:data(p)['poses'] for p in ps if p['count']==8}
scatter={'80BFD'+s:'80BFD'+t for s,t in [('336','337'),('338','339'),('33A','33B'),('33C','33D'),('346','337'),('347','339')]}
for n,x in a.items():
    targets={b['name']:b for b in read(ASSETS/f'geo/npc/{n}.geo.json')['minecraft:geometry'][0]['bones']}
    pivot={k:np.array(v.get('pivot',[0]*3))*[-1,1,1] for k,v in targets.items()}
    bones=dict(npc_root='hips',waist='waist',body='chest',head_mount='head')
    for side in 'LR':
        for s in ['upperarm','forearm','hand','thigh','shin','foot']:
            key=s+'_'+side;name=key if key in targets else key.replace('upperarm','upper_arm')
            bones[name]=key
    path=out/(n+'.bin')
    with path.open('wb') as file:
        u(0x4E504302);u(len(bones))
        for name in bones:string(name)
        models={'zavala':[('zavala',['80C3FA49'])],'rahool':[('rahool',['80A8644B'])],'crow':[('rifle',['80A86103'])],
            'banshee44':[('rifle',['80A86180']),('rifle',['80CF12'+j for j in ['2E','97','58','6F','64','3F']])],
            'saint14':[('saint14',['80BFD930'])],'drifter':[('drifter',['80BFD94E'])]}.get(n,[])
        u(len(models));report={'models':[(tex,parts,mesh(tex,parts))for tex,parts in models],'branches':[]}
        u(len(x['world']))
        for w in x['world']:
            bank=[];groups=[];tracks=[t for t in ix[n]if t['component']==w['key']]
            writes=x['details'][w['key']]['writes']
            def lookup(owner,clip):
                return next((p for p in ps if p['key'].endswith(clip) and [n,owner] in p['uses']),None)
            def add(tag,shop=False,event=-1,hold=0):
                p=lookup(vendor if shop else w['entity'],tag)
                assert p,(n,tag)
                key=(p['key'],shop,event,hold,mode if not shop and event<0 else '')
                if key not in bank:bank.append(key)
                return bank.index(key)
            idle=lookup(w['entity'],w['aware'])
            o=data(idle);hip=list(o['bone_hashes']).index(HASH['hips']);anchor=o['poses'][0,hip,4:7]
            coins={}
            if n=='drifter':
                for z in at:
                    if z['npc']==n and z['sequence']==w['key'] and z['bone']==23 and z['track']<100:
                        coins[max(t['track'] for t in tracks if t['track']<z['track'])]=z
            workclips=set()
            for mode in ['idle','aware']:
                group=[add(w[mode])]
                for t in tracks:
                    if t['actor']!=255 or 'E959AF4F' not in str(t['paths']) or 'FB3517A' not in str(t['paths']):continue
                    if ('8BF2A9AA' in str(t['paths']))!=(mode=='idle'):continue
                    if lookup(w['entity'],t['tag']):group.append(add(t['tag']))
                groups.append(list(dict.fromkeys(group)))
                if mode=='idle':workclips={bank[j][0][-8:] for j in group}
            for value in [1,0]:
                group=[]
                for t in w['transitions']:
                    if t['value']!=value:continue
                    end=next((z['time'] for z in writes if z['track']>t['write'] and z['dest']==('785D4F69' if value else '54E91FEB') and z['value']==value),0)
                    group.append(add(t['clip'],False,t['seconds'],max(t['seconds'],end)))
                groups.append(group)
            group=[]
            if ev[n]['vendor']:
                v=ev[n]['vendor'][0];tt=next(t for t in v['tracks'] if t['subtarget']=='body')
                vendor=tt['target'];group.append(add(tt['clip'],True))
                for t in ix[n]:
                    if t['component']==v['sequence'] and t['actor']==tt['actor'] and lookup(vendor,t['tag']):group.append(add(t['tag'],True))
            groups.append(list(dict.fromkeys(group)))
            string(w['key'])
            for dest,time in [('F2F77D48',.5),('54E91FEB',1),('F2F77D48',.1)]:
                f(next(y['time'] for y in writes if y['dest']==dest and y['value']==1 and abs(y['time']-time)<.01))
            f(next(y['time'] for y in writes if y['dest']=='54E91FEB' and y['value']==1 and y['time']>1))
            u(len(bank));clips=[]
            bases={}
            for ordinal,(key,shop,event,hold,role) in enumerate(bank):
                old=anchor
                p=next(p for p in ps if p['key']==key)
                if shop:
                    o=data(p);anchor=o['poses'][0,list(o['bone_hashes']).index(HASH['hips']),4:7]
                tr,props=retarget(p,shop,role)
                anchor=old
                # Body actions used in two different poses need separate entry/exit blends.
                if ordinal in [g[0] for g in groups if g]:bases[ordinal]=tr
                for g in [groups[0],groups[1],groups[4]]:
                    if ordinal not in g[1:]:continue
                    ref=bases[g[0]][0]
                    # First/last poses blend only over the ends. Retain source frames and track time.
                    q0=ref[3:].reshape(-1,4)
                    q=tr[:,3:].reshape(len(tr),-1,4)
                    angle=np.max(2*np.arccos(np.clip(abs((q[[0,-1]]*q0).sum(2)),0,1)))
                    span=min(len(tr)//4,int(np.ceil(angle*10)))
                    if span>0:
                        for i in range(span):
                            a0=i/span; weight=a0*a0*(3-2*a0)
                            for k in (i,-1-i):
                                tr[k,:3]=ref[:3]*(1-weight)+tr[k,:3]*weight
                                r=q[k]*weight+np.where((q[k]*q0).sum(1,keepdims=True)<0,-q0,q0)*(1-weight)
                                q[k]=r/np.linalg.norm(r,axis=1,keepdims=True)
                string(key[-8:]);f(event);f(hold);u(len(tr));array(tr);u(len(props))
                for num,start,arr,*var in props:
                    u(num);u(start);u(len(arr));u(var[0] if var else 0);array(arr)
                clips.append(dict(source=key,event=event,hold=hold,frames=len(tr),props=[[z[1],len(z[2])]for z in props]))
            for group in groups:
                u(len(group))
                for j in group:u(j)
            report['branches'].append(dict(sequence=w['key'],groups=groups,clips=clips))
            print(n,w['key'],list(map(len,groups)),sum(len(z['props'])for z in clips))
    report['sha256']=hashlib.sha256(path.read_bytes()).hexdigest()
    manifest[n]=report
(D/'index.json').write_text(json.dumps(manifest,indent=2))
print('Used',len(used),'unassigned',[(p['key'],p['uses'][0]) for p in ps if p['key']not in used])
