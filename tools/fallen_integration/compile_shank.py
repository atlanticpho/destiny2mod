"""Pack verified Shank J4 faces and native keyframes. Never edit the art or motion inputs."""
import csv, gzip, hashlib, io, json, struct, sys
import numpy as np
from pathlib import Path
from scipy.spatial.transform import Rotation
from compile_captain import ROOT, write_part
sys.path.insert(0,str(ROOT/'tools/weapon_pipeline'))
from source_current_body_rig import evaluate

C=np.array([[0,1,0],[0,0,1],[-1,0,0]])
def read(p): return json.loads(p.read_bytes())
def sha(path): return hashlib.sha256(path.read_bytes()).hexdigest()

def world(v):
    m=np.broadcast_to(np.eye(4),(*v.shape[:-1],4,4)).copy()
    m[...,:3,:3]=C@Rotation.from_quat(v[...,:4].reshape(-1,4)).as_matrix().reshape(*v.shape[:-1],3,3)@C.T
    m[...,:3,3]=v[...,4:7]@C.T
    return m

def local(m,parents):
    result=m.copy()
    result[:,1:]=np.linalg.inv(m[:,parents[1:]])@m[:,1:]
    return result

def pack(m):
    rot=Rotation.from_matrix(m[...,:3,:3].reshape(-1,3,3)).as_quat().reshape(*m.shape[:-2],4)
    return np.concatenate((rot,m[...,:3,3]),axis=-1).astype('>f4')

def movement(source,dest):
    schema=read(source/'binding.json')['schema']
    parents=[e['parent'] for e in schema['hierarchy']]
    assert all(-1<=p<i for i,p in enumerate(parents))
    bind=world(np.array(schema['bind']))
    rest=local(world(evaluate(schema,np.asarray(schema['rest'],np.float32)))[None],parents)
    samples={s['tag']:s for s in read(source/'samples.json') if s['primary']}
    layers={s['tag']:s for s in read(source/'layers.json')}
    with (source/'actions.csv').open() as f:
        actions={a['label']:a['clip'] for a in csv.DictReader(f) if a['label']}
    # The bank contains additional anonymous states with no proven driver.
    # Only ship clips with an actual gameplay consumer.
    roles=('idle','new_target','evade_left','evade_right','fire_1')
    frames=0
    data=bytearray(struct.pack('>ii',0x53484b31,len(bind)))
    data+=np.asarray(parents,'i1').tobytes()+pack(np.linalg.inv(bind)).tobytes()
    for role in roles:
        tag=actions[role]
        layer=role=='fire_1'
        info=(layers if layer else samples)[tag]
        path=source/(tag+('.layer.npy' if layer else '.npy'))
        assert sha(path)==info['result' if layer else 'solved']
        assert sha(source.parent/'raw'/(tag+'.bin'))==info['sha']
        m=world(np.load(path))
        assert len(m)==info['frames']
        relative=local(m,parents)
        if layer:relative=np.linalg.inv(rest)@relative
        keys=pack(relative)
        # Recompose all input frames from the packed local bones.
        dec=np.broadcast_to(np.eye(4),m.shape).copy()
        dec[...,:3,:3]=Rotation.from_quat(keys[...,:4].reshape(-1,4)).as_matrix().reshape(*keys.shape[:2],3,3)
        dec[...,:3,3]=keys[...,4:]
        if layer:dec=rest@dec
        for i in range(1,len(parents)):dec[:,i]=dec[:,parents[i]]@dec[:,i]
        np.testing.assert_allclose(dec@np.linalg.inv(bind),m@np.linalg.inv(bind),atol=2e-6)
        data+=struct.pack('>Ii',int(tag,16),len(m))+keys.tobytes()
        frames+=len(m)
        print(source.name,role,tag,len(m))
    dest.write_bytes(gzip.compress(bytes(data),mtime=0))
    return len(bind)

def heavy_guns(source,art,vertices,nodes,image):
    from PIL import Image
    from scipy.spatial import cKDTree
    def raw(key):
        q=source/'current/raw'/f'{key}.bin'
        if not q.exists():q=art/'raw'/f'{key}.bin'
        if not q.exists():q=source.parents[2]/'research/runs/shank-assembly-20261223/current/raw'/f'{key}.bin'
        return q.read_bytes()
    def tr(tag,offset):
        return np.array(struct.unpack_from('<8f',raw(tag),offset))
    def mat(v):
        t=np.eye(4)
        t[:3,:3]=Rotation.from_quat(v[:4]).as_matrix()*v[7]
        t[:3,3]=v[4:7]
        return t
    hull=mat(read(art/'heavy/binding.json')['schema']['bind'][1])
    weapon=raw('80CF1BC1')
    assert struct.unpack_from('<II',weapon,1236)==(2,0xF2A071CC)
    fire=mat(tr('80CF1B9A',1120))@mat(tr('80CF1BC1',1200))
    trigger=mat(tr('80CF1B9A',1120))@mat(tr('80CF1BC1',864))
    np.testing.assert_allclose(fire[:3,3],trigger[:3,3],atol=1e-5)
    transforms=[]
    for ofs,side,attachment in [(6880,0xC1EBA342,0x9EA6A5F6),(6960,0xA45AE4F7,0x4DF05504)]:
        owner=raw('80E1CDA9')
        assert struct.unpack_from('<II',owner,ofs+36)==(1,attachment)
        assert struct.unpack_from('<II',owner,6584 if ofs==6880 else 6736)[0]==side
        base=hull@mat(tr('80E1CDA9',ofs))
        transforms.append(base)
        muzzle=C@(base@fire)[:3,3]
        np.testing.assert_allclose(muzzle,[-1.021838 if ofs==6880 else 1.027610,1.199281,-1.628759],atol=2e-6)
        print(hex(side),muzzle)
    # Rigid cube sections measured on 80CEABFE: pedestal, receiver and barrel.
    # Use normalised source UV samples, with a gutter on each patch in unused J4 texels.
    model=raw('80CEABFE')
    vb=np.frombuffer(raw('80CF1B9D'),'<i2').reshape(-1,12)
    positions=vb[:,:3]/32767*tr('80CEABFE',80)[:3]+tr('80CEABFE',80)[4:7]
    assert abs(positions[:,0].max()-1.17511)<.0001
    uv=np.frombuffer(raw('80CF1B9E'),'<i2').reshape(-1,2)/32767
    st=np.frombuffer(model,'<f4',4,112)
    uv=uv*st[:2]+st[2:]
    source_dir=source.parents[2]/'research/runs/shank-assembly-20261223'
    albedo=np.asarray(Image.open(next((source_dir/'textures').glob('80E10999_*[0-9a-f].png'))).convert('RGB'))
    assert albedo.shape==(512,512,3)
    # Interpolate within actual triangle strips, excluding restart and degenerate triangles.
    idx=np.frombuffer(raw('80CF1BA1'),'<u2',4538)
    tri=np.lib.stride_tricks.sliding_window_view(idx,3)
    tri=tri[(tri<65535).all(1)]
    a=positions[tri]
    tri=tri[np.linalg.norm(np.cross(a[:,1]-a[:,0],a[:,2]-a[:,0]),axis=1)>1e-9]
    weights=np.array([(i,j,6-i-j) for i in range(7) for j in range(7-i)])/6
    tree=cKDTree((weights@positions[tri]).reshape(-1,3))
    coords=((weights@uv[tri]).reshape(-1,2)*512).astype(int)%512
    tex=np.array(Image.open(io.BytesIO(image)).convert('RGBA'))
    empty=~tex[:,:,3].reshape(64,16,64,16).any((1,3))
    available=iter(np.argwhere(empty))
    faces=[]
    def box(center,dims,roll=0,ends=(True,True)):
        rot=Rotation.from_rotvec([roll,0,0]).as_matrix()
        for axis in range(3):
            for side in (0,1):
                if axis==0 and not ends[side]:continue
                sign=2*side-1
                d=np.eye(3)*np.array(dims)[:,None]*.5
                u,v=d[(axis+1)%3],d[(axis+2)%3]*sign
                mid=d[axis]*sign
                # The conversion matrix C reverses handedness.
                q=(mid+np.array([-u-v,-u+v,u+v,u-v]))@rot.T+center
                row,col=next(available)*16
                sy,sx=np.mgrid[0:12,0:12]/11
                samples=q[0]+(q[3]-q[0])*sx[...,None]+(q[1]-q[0])*sy[...,None]
                _,ii=tree.query(samples)
                pixels=albedo[coords[ii,1],coords[ii,0]]
                tex[row:row+16,col:col+16,:3]=np.pad(pixels,((2,2),(2,2),(0,0)),mode='edge')
                tex[row:row+16,col:col+16,3]=255
                st=np.array([[2.5,2.5],[2.5,13.5],[13.5,13.5],[13.5,2.5]])+[col,row]
                st[:,1]=1024-st[:,1]
                for parent in transforms:
                    xyz=(q@parent[:3,:3].T+parent[:3,3])@C.T
                    faces.append(np.column_stack([xyz,st/1024]))
    box([.061,-.03,-.082],[.337,.28,.34])
    box([.148,0,-.29],[.23,.244,.26])
    for start,end,width,depth in [(.081,.38,.29,.36),(.38,.57,.26,.31),(.57,.674,.272,.32),(.674,1.175,.18,.18)]:
        box([(start+end)/2,.005,-.461],[end-start,width,depth],ends=(start==.081,True))
    for angle in np.arange(4)*np.pi/2:
        box([.907,.005-.093*np.sin(angle),-.461+.093*np.cos(angle)],[.47,.078,.056],angle)
    for a in (.71,1.065):
        box([a,.005,-.461],[.063,.186,.186],np.pi/4,ends=(True,True))
    buf=io.BytesIO()
    Image.fromarray(tex).save(buf,format='PNG')
    return np.concatenate([vertices,np.array(faces,dtype='f')]),np.append(nodes,np.ones(len(faces),dtype=int)),buf.getvalue()

def compile_air(ep,source,out):
    folder=out/'enemy/shank'
    texture=out/'textures/entity/fallen/shank'
    for p in (folder,texture):p.mkdir(parents=True,exist_ok=True)
    sums=read(ep/'checksums.json')
    def blob(key):
        path=ep/key
        assert sha(path)==(path.stem if key.startswith('objects/') else sums[key])
        return path.read_bytes()
    rigs={rig:movement(source/rig,folder/(rig+'.poses.gz')) for rig in ('shank','heavy')}
    for k in ('shank','heavy','tracer','exploder','repeater'):
        v=json.loads(blob('assets/fallen/shank/'+k+'.json'))
        audit=read(source/k/'j4/audit.json')
        assert audit['sha']==v['sha256']==sha(source/k/'j4'/(k+'_j4.bbmodel'))
        rig='heavy' if k=='heavy' else 'shank'
        src=source/('shank' if k=='repeater' else k)
        assert audit['bank']==v['native']['bank']
        assert audit['source']==read(source/rig/'binding.json')['entity']
        assert read(src/'binding.json')['entity']==v['native']['entity']
        assert read(src/'binding.json')['schema']==read(source/rig/'binding.json')['schema']
        assert read(src/'bank.json')['clips']==read(source/rig/'bank.json')['clips']
        mapping={b['uuid']:b['node'] for b in audit['binding']}
        g=v['groupSources']['groups']
        assert all(mapping[x['uuid']]==x['match']['index'] for x in g)
        mesh=np.load(io.BytesIO(blob(v['mesh'])))
        order=np.load(io.BytesIO(blob(v['batch'])))['order']
        assert sorted(order)==list(range(len(mesh['vertices']))) and np.all(mesh['valid']) and np.all(mesh['initial'])
        vertices=mesh['vertices'][order][:,[2,3,1,0]].copy()
        vertices[:,:,:3]/=16
        owner=mesh['owner'][mesh['element'][order]]
        nodes=np.array([mapping[g[i]['uuid']] for i in owner])
        image=blob(v['maps']['base']['blob'])
        if k=='heavy':
            capture=ep.parents[2]/'validation/runs/shank-fx-20261223'
            vertices,nodes,image=heavy_guns(capture,source,vertices,nodes,image)
        used,slots=np.unique(nodes,return_inverse=True)
        assert min(used)>=0 and max(used)<rigs['heavy' if k=='heavy' else 'shank']
        indices=np.zeros((*vertices.shape[:2],4),np.uint8)
        indices[:,:,0]=slots.reshape(-1,1)
        weights=np.zeros_like(indices,dtype='f');weights[:,:,0]=1
        write_part(folder/(k+'.mesh.gz'),[(i,-1) for i in used],vertices,indices,weights)
        (texture/(k+'.png')).write_bytes(image)
        print(k,len(vertices),used)
if __name__=='__main__':
    compile_air(*map(Path,sys.argv[1:]))