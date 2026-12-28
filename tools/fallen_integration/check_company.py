"""Check the complete generated catalog, including remapped weighted palettes and enlarged rigs."""
from pathlib import Path
import json, gzip, struct
import numpy as np

assets=Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod'
base=assets/'enemy/company'
catalog=json.loads((base/'catalog.json').read_text())
dtype=np.dtype([('vertex','>f4',8),('j','u1',4),('w','>f4',4)])
poses={}
for name,model in catalog.items():
    clips={}
    for tag,key in model['tracks'].items():
        data=gzip.decompress((base/(key+'.pose.gz')).read_bytes())
        frames,bones=struct.unpack('>ii',data[:8])
        assert 0<frames<=2000 and 0<bones<=128
        v=np.frombuffer(data,'>f4',offset=8).reshape(frames,bones,3,4)
        assert np.isfinite(v).all()
        clips[tag]=v
    poses[name]=clips
    assert len(set(c.shape[1] for c in clips.values()))==1
    weighted=count=0
    lo=np.full(3,np.inf);hi=-lo
    for part,(key,tex) in model['parts'].items():
        assert (assets/'textures/entity/fallen/company'/(tex+'.png')).is_file()
        data=gzip.decompress((base/(key+'.mesh.gz')).read_bytes())
        magic,slots,n=struct.unpack('>4sii',data[:12])
        assert magic==b'CAP1' and 0<slots<=76 and 0<n<=65536 and n%4==0
        indices=np.frombuffer(data,'>i4',count=slots*2,offset=12).reshape(slots,2)
        assert np.all(indices[:,1]==-1) and np.all((indices[:,0]>=0)&(indices[:,0]<bones))
        a=np.frombuffer(data,dtype,offset=12+slots*8)
        assert len(a)==n and np.isfinite(a['vertex']).all()
        np.testing.assert_allclose(a['w'].sum(1),1,atol=1e-5)
        assert np.all(a['j']<slots)
        if part=='light':continue
        weighted+=int(((a['w']>0).sum(1)>1).sum())
        xyz=np.c_[a['vertex'][:,:3],np.ones(n)]
        m=clips['idle'][0,indices[a['j'],0]]
        posed=np.einsum('nbij,nj,nb->ni',m,xyz,a['w'])
        posed[:,1]+=model["origin"]
        lo=np.minimum(lo,posed.min(0));hi=np.maximum(hi,posed.max(0))
        count+=n//4
    print(name,count,weighted,lo.round(2),hi.round(2))
    if 'servitor' in name:
        assert lo[1]>-.15 and abs((lo[1]+hi[1])/2-(3.46 if name in ['exile_servitor','prime_servitor'] else 1.38))<.45
    if name in ['overload_captain','avarokk','prime_servitor','special3_wretch']:assert weighted>0
    if name in ['walker','scorn_walker']:
        assert set('leg'+str(i) for i in range(6))<=model['parts'].keys()
for key in ('factory_brig','exile_brig'):
    for tag,v in poses[key].items():
        small=poses['brig'][tag].copy()
        small[...,3]*=2.5
        np.testing.assert_allclose(v,small,atol=1e-5)
assert len(catalog)==23
print('validated',len(catalog),'skins')
