"""Offline payload checks. Run from repo root, passing the original cargo_j4 parent folder."""
import gzip, struct, io, json, sys
from pathlib import Path
import numpy as np
from PIL import Image

root=Path('src/main/resources')
assets=root/'assets/destiny2mod'
data=root/'data/destiny2mod/fallen'
company=assets/'enemy/company'
def read(p):return json.loads(p.read_bytes())
def poses(k):
    raw=gzip.decompress((company/(k+'.pose.gz')).read_bytes())
    count,joints=struct.unpack_from('>ii',raw)
    out=np.frombuffer(raw,'>f4',offset=8).reshape(count,joints,3,4)
    assert np.isfinite(out).all()
    return out
def check():
    report={}
    catalog=read(company/'catalog.json')
    for name,entry in catalog.items():
        tracks=entry['tracks']
        n=poses(tracks['idle']).shape[1]
        for tag in tracks.values():assert poses(tag).shape[1]==n
        if name.startswith('overload_captain'):assert {'stun','pulse','blink'}<=tracks.keys()
        if name in ('prime_servitor','exile_servitor'):assert {'pulse','blink'}<=tracks.keys()
        if name in ('walker','scorn_walker'):
            assert {'spawn_in','spawn_hold','spawn_out','fire_in','fire_hold','fire_out'}<=tracks.keys()
            assert np.allclose(poses(tracks['exit'])[-1],poses(tracks['air'])[0],atol=.02)
    report['company_bodies']=len(catalog)
    report['walker_exit_samples']=len(poses('walker_exit'))
    assert report['walker_exit_samples']==57
    ports=read(Path(sys.argv[1])/'cargo_j4/verified.json')['ports']
    assert len({p['station'] for p in ports})==8
    raw=gzip.decompress((company/'skiff_body.mesh.gz').read_bytes())
    pairs,count=struct.unpack_from('>ii',raw,4)
    xyz=np.frombuffer(raw,offset=12+pairs*8,dtype='>f4').reshape(count,13)[:,:3]
    scale=16/10.5
    dims=np.ptp(xyz,axis=0)*scale
    np.testing.assert_allclose(dims,[13.298,11.753,31.990],atol=.01)
    report['skiff_bind_dimensions_xyz']=dims.tolist()
    for p in ports:
        x,y,z=p['transform'][4:7]
        np.testing.assert_allclose(np.array(p['body'])*scale/16,[-x,y,z+4.3],atol=.0001)
    report['arms']=[len(poses('skiff_'+k)) for k in ('drop','close')]
    assert report['arms']==[43,41]
    report['infantry']={}
    variants=read(data/'variants.json')
    for file in sorted(data.glob('*.json.gz')):
        bank=json.loads(gzip.decompress(file.read_bytes()))
        if file.name in ('dreg.json.gz','vandal.json.gz'):
            for name in ('mc.pike','mc.heavy_pike'):
                frames=np.array(bank['clips'][name]['frames'])
                assert frames.shape==(2,77,6) and np.isfinite(frames).all()
        for key,v in variants.items():
            if v['unit']+'.json.gz'!=file.name:continue
            rows=[]
            for role in ('skiff_exit','airborne','airborne_land_high'):
                for option in v['roles'][role]:
                    clip=bank['clips'][option['clip']]
                    xyz=np.asarray(clip['trajectory'])
                    frames=np.asarray(clip['frames'])
                    assert frames.shape==(len(xyz),77,6) and xyz.shape[1]==4
                    assert np.isfinite(frames).all() and np.isfinite(xyz).all()
                    if role=='skiff_exit':
                        assert 0<clip['egressFrame']<len(xyz)
                        assert not clip['loop'] and (len(xyz)-1)/30==clip['length']
                        assert xyz[-1,1]<-1 and xyz[-1,2]>1
                    rows.append(option['clip'])
            report['infantry'][key]=rows
    assert len(report['infantry'])==len(variants)
    report['bikes']={}
    for file in sorted((assets/'models/pike').glob('*.bin.gz')):
        stream=io.BytesIO(gzip.decompress(file.read_bytes()))
        counts=[]
        for lod in range(2):
            total=0;tags=set()
            for _ in range(struct.unpack('>I',stream.read(4))[0]):
                tag=stream.read(8).decode();tags.add(tag)
                with Image.open(assets/'textures/entity/pike'/(tag+'.png')) as im:
                    assert im.mode=='RGB'
                    im.verify()
                n,m=struct.unpack('>II',stream.read(8))
                v=np.frombuffer(stream.read(n*32),'>f4').reshape(n,8)
                f=np.frombuffer(stream.read(m*12),'>u4').reshape(m,3)
                assert f.max()<n and np.isfinite(v).all()
                total+=m
            if file.name=='pike.bin.gz':assert {'80c3eff0','80c2f9d1'}<=tags
            counts.append(total)
        assert counts[0]>counts[1]>0 and not stream.read()
        report['bikes'][file.name]=counts
    assert len(report['bikes'])==2
    return report
if __name__=='__main__':print(json.dumps(check(),indent=2))