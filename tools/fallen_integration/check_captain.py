"""Cross-check compiled infantry corners, attachment transforms and Java palette against native pose streams."""
import base64, gzip, hashlib, json, struct, zlib
from pathlib import Path
import numpy as np
from compile_captain import DATA, ACTOR


def verify(ep, out, work, prepare, actor=ACTOR):
    species=actor.split('-')[-1]
    def load(path):
        return json.loads((ep/path).read_bytes())
    def packed(name):
        raw=gzip.decompress((out/'enemy'/species/(name+'.mesh.gz')).read_bytes())
        magic,n,count=struct.unpack_from('>4sii',raw)
        assert magic==b'CAP1'
        pairs=np.frombuffer(raw,'>i4',count=n*2,offset=12).reshape(-1,2)
        table=np.frombuffer(raw,dtype=[('data','>f4',8),('bones','u1',4),('weights','>f4',4)],offset=12+8*n)
        assert len(table)==count
        return pairs,table
    motion=load('motion.json')[actor]
    body=load('assets/'+motion['body']+'.json')
    binding={Path(k).name:ep/v for k,v in body['sidecars'].items()}
    bank=json.loads(gzip.decompress((DATA/(species+'.json.gz')).read_bytes()))
    original=[b['hash'] for b in motion['bones']]
    bank_map=[original.index(bytes.fromhex(n[7:])[::-1].hex().upper()) for n in bank['names']]
    native=[]; drawn=[]
    for clip in motion['clips']:
        raw=zlib.decompress(base64.b64decode(Path(clip['stream']).read_bytes().split(b'"')[3]))
        n=np.prod(clip['shape'])*4
        assert hashlib.sha256(raw[:n]).hexdigest()==clip['nativeSHA']
        native.append(np.frombuffer(raw[:n],'<f4').reshape(clip['shape']))
        drawn.append(np.frombuffer(raw[n:],'<f4').reshape(clip['frames'],-1,3,4))
    native=np.concatenate(native)
    drawn=np.concatenate(drawn)
    pairs,table=packed('body')
    if prepare:
        (work/'reference.bin').write_bytes(struct.pack('>ii',len(native),len(pairs))+pairs.tobytes()+native[:,bank_map].astype('>f4').tobytes())
        return
    mat=np.fromfile(work/'draw.bin','>f4').reshape(len(native),len(pairs),3,4).astype('f')
    assert np.isfinite(mat).all()
    mesh=np.load(ep/body['mesh'])
    elem=mesh['element'][np.load(ep/body['batch'])['order']]
    owner=mesh['owner'][elem]
    group={g['uuid']:i for i,g in enumerate(json.loads(binding['groups.json'].read_bytes()))}
    errors={}
    for i in np.unique(owner):
        g=body['groupSources']['groups'][i]
        slot=np.unique(table['bones'][np.flatnonzero(owner==i)*4,0])
        assert len(slot)==1
        errors[g['name']]=float(abs(mat[:,slot[0]]-drawn[:,group[g['uuid']]]).max())
    print('max draw deviations',sorted(errors.items(),key=lambda z:-z[1])[:4])
    hand=np.load(binding['finger_skin.npz'])
    corners=table[len(owner)*4:].reshape(-1,4)[:,[3,0,2,0,1,2]].reshape(-1)
    np.testing.assert_array_equal(corners['data'][:,:3],hand['triangles'].reshape(-1,5)[:,:3])
    np.testing.assert_array_equal(corners['weights'],hand['weights'].reshape(-1,4))
    active=corners['weights']>0
    decoded=np.asarray(bank_map)[pairs[corners['bones'],0]]
    np.testing.assert_array_equal(decoded[active],hand['indices'].reshape(-1,4)[active])
    pos=np.c_[corners['data'][:,:3],np.ones(len(corners),'f')]
    w=corners['weights'].astype('f')
    gpu=np.floor(w*32767+0.5);gpu/=gpu.sum(1,keepdims=True)
    maxGPU=maxCPU=0
    for start in range(0,len(mat),24):
        sub=slice(start,start+24)
        ref=np.einsum('fntij,nj,nt->fni',native[sub][:,decoded],pos,w)
        transforms=mat[sub][:,corners['bones']]
        for weights,approx in [(w,False),(gpu,True)]:
            v=np.einsum('fntij,nj,nt->fni',transforms,pos,weights)
            d=float(np.linalg.norm(v-ref,axis=2).max())
            if approx:maxGPU=max(maxGPU,d)
            else:maxCPU=max(maxCPU,d)
    mount=0
    for opt in load('mounts.json')['actors'][actor]['options']:
        for side in opt['slots'].values():
            key=side['weapon'].lower()
            p,weapon=packed(key)
            assert np.array_equal(p,pairs)
            socket=side['socket'];slot=next(i for i,(a,b) in enumerate(pairs) if bank_map[a]==socket['bone'] and b==-1)
            points=weapon['data'][weapon['bones'][:,0]==slot,:3]
            src=np.load(ep/load('assets/fallen/weapon/'+key+'.json')['mesh'])['vertices'][:,[2,3,1,0],:3].reshape(-1,3)/16
            target=np.c_[src,np.ones(len(src))]@(np.array(socket['bind'])@side['inverseWeaponBind']).T
            assert np.array_equal(mat[:,slot],native[:,socket['bone']])
            mount=max(mount,float(np.linalg.norm(points-target[:,:3],axis=1).max()))
    report=dict(frames=len(mat),clips=len(native) and len(motion['clips']),groupMax=max(errors.values()),handCPU=maxCPU,handGPUQuantization=maxGPU,attachmentBind=mount)
    print(report)
    (work/'parity.json').write_text(json.dumps(report,indent=2))
    assert max(errors.values())<1e-4 and maxCPU<1e-5 and maxGPU<1e-4 and mount<1e-5

if __name__=='__main__':
    import argparse
    parser=argparse.ArgumentParser()
    parser.add_argument('preflight',type=Path)
    parser.add_argument('out',type=Path)
    parser.add_argument('work',type=Path)
    parser.add_argument('--prepare',action='store_true')
    parser.add_argument('--actor',default=ACTOR)
    args=parser.parse_args()
    verify(args.preflight,args.out,args.work,args.prepare,args.actor)
