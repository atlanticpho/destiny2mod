"""Compile Shank response rows and the authored 80D8A186 debris into the shared sheet."""
import hashlib,json,struct,sys
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from PIL import Image

root=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(root/'tools/weapon_pipeline'),str(root/'tools/destiny_skill_assets/latest')]
from inspect_clips import array
from source_fire_effects import sequence_nodes
from solar_cpu_opcode_decoder import Machine,decode

def cook(source,extra,art,out):
    files={}
    for d in (source.parent/'captain-projectiles-20261222/current/raw',art/'raw',source/'current/raw',extra/'current/raw'):
        files.update({p.stem:p for p in d.glob('*.bin')})
    refs={}
    for path in (source,art,extra):
        for line in (path/'refs.txt').read_text().splitlines():
            k,o,v,*_=line.split()
            refs[k,int(o)]=v
    hashes={}
    def read(path):
        b=path.read_bytes()
        hashes[path.name]=hashlib.sha256(b).hexdigest()
        return b
    def raw(k):return read(files[k])
    def tag(k,o):return '%08X'%struct.unpack_from('<I',raw(k),o)[0]
    def components(k):return [tag(k,i) for i in array(raw(k),8,12)]
    # These are compound region + permutation tests, present on BOTH barrels.
    barrel={}
    for k,start in [('80E133C1',12376),('80E1CE83',12968)]:
        tests=[[tag(k,j+4) for j in array(raw(k),i+8,8)] for i in array(raw(k),start,24)]
        assert tests[1]==['6DFE676D','72D19A8F']
        barrel[k]=tests
    assert '80E133C1' in components('80E1AF0C') and '80E1CE83' not in components('80E1AF0C')
    assert '80E1CE83' in components('80E1AF0D') and '80E133C1' not in components('80E1AF0D')
    assert tag('80E13433',1800)=='60FECDD4' and tag('80E13433',1796)=='00000007'
    bind=json.loads(read(art/'shank/binding.json'))['schema']['bind'][7]
    muzzle=Rotation.from_quat(bind[:4]).apply(struct.unpack_from('<3f',raw('80E13433'),1776))+bind[4:7]
    np.testing.assert_allclose(muzzle,[.937909,0,.360929],atol=2e-6)
    for side,off,key,action in [('80CF1842',6576,'C1EBA342','80CEAC20'),('80CF1843',6728,'A45AE4F7','80CEAC0E')]:
        assert refs['80E1CDA9',off]==side and tag('80E1CDA9',off+8)==tag(action,2472)==key
        assert {action,'80CF1BC1','80CEABFF','80CF1B9A'}<=set(components(side))
    assert tag('80CEABFF',1940)=='80CEABFE'
    for k in ['80CF1B9D','80CF1B9E','80CF1BA1','80CEABFE','80CF1BC1']:raw(k)
    rows=[
        ('46DF4B41','80D93D18','80D8F117'), # flesh
        ('5BE7C38C','80D93DD4','80D8E7AA'), # thin metal
        ('23A85690','80D93CCB','80D8F1BB'), # soft terrain
        ('7F72E8D4','80D93CDF','80D8F1D4'), # tough terrain
        ('865F9DDA','80D93DA6','80D8F101'), # tough
        ('3441F9C8','80D93D55','80D8F025'), # shield
        ('A244EF96','80D93C91','80D8F1C2'), # energy
        ('54FC684B','80D93C31','80D8E160')]
    evidence={}
    for k in ['80A6DB54','80A6DDC5','80CF1C0C']:
        b=raw(k)
        mapped={tag(k,m):[refs[k,i+8]for i in array(b,m+8,32) if (k,i+8) in refs]
                for g in array(b,152,24)if tag(k,g)=='00000000' for m in array(b,g+8,32)}
        for key,host,p in rows:
            assert host in mapped[key]
            if host not in evidence:
                seq=next(v for v in components(host) if any(p in node.get('particle_references',[]) for node in safe_nodes(raw(v))))
                evidence[host]=[key,seq,p]
    assert any('80D8E33E' in n.get('particles',[]) for n in sequence_nodes(raw('80D8E33F')))
    for k in ['80D8E33E','80D8F1BB','80D8F1D4']:assert raw(k)[40:48].hex()=='0000c816e7dcae81'
    assert tag('80D8A187',64)=='80D8A186'
    model=next(m for m in json.loads(read(extra/'particle_models/models.json'))if m['model']=='80D8A186')
    part=model['parts'][0]
    pos,tri,uv=map(lambda n:np.array(part[n]),('positions','triangles','uv'))
    assert len(tri)==246
    sheet=np.zeros((256,256,4),np.uint8)
    def put(i,rgb):
        row,col=divmod(i,4)
        v=np.clip(np.rint(rgb*255),0,255).astype('u1')
        sheet[64*row:64*row+64,64*col:64*col+64]=np.dstack([v,v.max(axis=2)])
        assert v.max()>0
    mats={}
    for path in [*source.parent.glob('captain-projectiles-20261222/mats*'),source/'mats',extra/'mats']:
        mf=path/'materials/materials.json'
        if mf.exists():
            for m in json.loads(mf.read_bytes()):
                if 'Pixel' in m['stages']:mats[m['material']]=m['stages']['Pixel']
    def tex(p):
        t=mats[tag(p,24)]['textures'][0]
        path=Path(t['file'])
        if not path.exists(): path=next(d/path.name for d in [extra/'textures',source/'textures',source.parent/'captain-projectiles-20261222/textures']if (d/path.name).exists())
        read(path)
        return np.asarray(Image.open(path).convert('RGB'))/255.
    rock=tex('80D8E33E')
    # Rasterize eight orientations offline; an explosion never expands the mesh per fragment.
    for i in range(8):
        v=Rotation.from_rotvec(np.array([.49,.81,.32])*i*np.pi/4).apply(pos)
        v[:,:2]=v[:,:2]*570+32
        z=np.full((64,64),-1.)
        rgb=np.zeros((64,64,3))
        for ix in tri:
            a,b,c=v[ix]
            mat=np.column_stack(((b-a)[:2],(c-a)[:2]))
            if abs(np.linalg.det(mat))<1e-7:continue
            mn=np.clip(np.floor(v[ix,:2].min(0)),0,63).astype(int)
            mx=np.clip(np.ceil(v[ix,:2].max(0)),0,63).astype(int)
            yy,xx=np.mgrid[mn[1]:mx[1]+1,mn[0]:mx[0]+1]
            d=(np.stack((xx,yy),-1)+.5-a[:2])@np.linalg.inv(mat).T
            t=np.dstack([1-d.sum(-1),d]);depth=t@v[ix,2]
            ok=(t.min(-1)>=0)&(depth>z[yy,xx])
            ty,tx=(yy[ok],xx[ok]);z[ty,tx]=depth[ok]
            coords=((t[ok]@uv[ix])*rock.shape[1::-1]).astype(int)%rock.shape[1::-1]
            rgb[ty,tx]=(.32+rock[coords[:,1],coords[:,0]]*.66)*(.64+min(.36,abs(np.linalg.det(mat))*.003))
        put(i,rgb)
    y,x=np.mgrid[0:64,0:64]
    border=np.clip(1-((x-31.5)**2+(y-31.5)**2)/985,0,1)[...,None]
    for i,(_,_,p) in enumerate(rows):
        if i in [2,3]:continue
        a=tex(p);v=a[(y*a.shape[0])//64,(x*a.shape[1])//64,:1]
        mask=v**1.6 if i in (1,5,6) else v*border**1.6
        tint=[[.45,.43,.41],[1,.544732,.158451],[],[],[.58,.58,.3],[.43,.69,1],[.53,.78,1],[.58,.53,.46]][i]
        put(8+i,mask*tint)
    # Evaluate the engine control at both source endpoints. In-game thrust
    # drives the lookup, retaining original rotor animation on both banks.
    samples=[]
    for p,bank,key in [('80E133F6',3,'AD506840'),('80E1310E',4,'E56EB87E'),('80E1311D',5,'E56EB87E')]:
        d=decode(raw(tag(p,0)))
        result=[]
        for speed in (0.,1.):
            channels=json.loads((source/'shank-sources.json').read_bytes())['channels']
            channels[key]=speed
            m=Machine(d,channels,123,host_scalars={0:0,1:0},transforms={0:[[0,0,0,0],[0,0,0,1]]})
            for num in (1,2,5):
                for i in range(12):m.banks[num,i]=np.zeros(4)
            for stage in (7,0,1,6,2,3,4):m.stage(stage)
            result.append(m.banks[5,bank][:3].tolist())
        samples.append(result)
    for i,p in enumerate(['80E1310E','80E1311D']):
        light=tex(p)
        mask=light[(y*light.shape[0])//64,(x*light.shape[1])//64,:1]**2.2*.35
        put(10+i,np.repeat((mask/(1+mask))**(1/2.2),3,axis=2))
    # Validate future rebuilds against the capture, without changing the protected input.
    receipt=json.loads((extra/'assembly-report.json').read_bytes())
    assert receipt['rows']==evidence and receipt['barrelTests']==barrel and receipt['hashes']==hashes
    np.testing.assert_allclose(receipt['muzzle'],muzzle,atol=1e-6)
    np.testing.assert_allclose(receipt['engines'],samples,atol=1e-6)
    (out/'textures/fallen').mkdir(parents=True,exist_ok=True)
    (out/'fallen').mkdir(parents=True,exist_ok=True)
    Image.fromarray(sheet).save(out/'textures/fallen/shank_responses.png')
    (out/'fallen/shank_thrusters.json').write_text(json.dumps(samples,allow_nan=False))
    print('validated',len(rows),'shared surface rows',len(tri),'native shard faces',samples)

def safe_nodes(b):
    from source_motion import component_body
    return sequence_nodes(b) if component_body(b)[1]==0x80808179 else []

if __name__=='__main__':cook(*map(Path,sys.argv[1:]))
