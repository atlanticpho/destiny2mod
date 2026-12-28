from pathlib import Path
import json,numpy as np,struct,io,gzip,hashlib,sys
from PIL import Image
def parts(root):
 with (root/'80BEF61B.tmpgeo').open('rb') as s:
  for i in range(6):
   mat,n,k,nt=struct.unpack("<4I",s.read(16))
   uv=np.fromfile(s,'<f4',nt*2).reshape(nt,2)
   pos=np.fromfile(s,'<f4',n*3).reshape(n,3)
   ids=np.fromfile(s,'<i4',n)
   faces=np.fromfile(s,'<i4',k*3).reshape(k,3)
   order=ids.argsort()
   ids2=order[np.searchsorted(ids[order],faces)]
   assert (ids[ids2]==faces).all()
   yield i,json.loads((root/'raw'/('%08X.json'%mat)).read_bytes()),pos,uv,ids2
def image(root,tex):
 _,k,fmt,w,h=tex
 header=struct.pack('<4s36I',b'DDS ',124,0x81007,h,w,0,0,1,*([0]*11),32,4,0x30315844,*([0]*5),4096,0,0,0,0,71 if fmt==72 else fmt,3,0,1,0)
 return Image.open(io.BytesIO(header+(root/'raw'/(k+'.data')).read_bytes())).convert('RGB')

import sys,types
sys.path[:0]=['tools/destiny_skill_assets/latest','tools/weapon_pipeline']
import current_control_codec as codec
# Use the versioned codec with SK resource type IDs, without rewriting source data.
legacy=types.FunctionType(codec.parse_codec.__code__,dict(codec.parse_codec.__globals__,CODEC_CLASSES={1:0x80808F72,2:0x80808F71,3:0x80808F6F}))
def channels(data):
    f,n,s,mode=struct.unpack_from('<4H',data,0x13c)
    assert n==s==6
    tr=dict(channel_span=s,codecs=[q for q in (legacy(data,16,1,s),legacy(data,24,f,s))if q])
    rows=[codec.evaluate_clip(tr,i)for i in range(f)]
    assert all(mask.all() for _,mask in rows)
    return np.stack([q for q,_ in rows])

from solar_cpu_opcode_decoder import Machine
from scipy.ndimage import map_coordinates

def raw(folder,key):
    return (folder/'raw'/(key+'.bin')).read_bytes()

def descent(folder):
    # 80C6A81E[68850102] -> bank slot zero. Bone 4 inherits the root motion.
    assert struct.unpack_from('<I',raw(folder,'80C6A81D'),0xb0)[0]==0x80C6A80F
    assert struct.unpack_from('<II',raw(folder,'80C6A81E'),0x58)==(0x68850102,0)
    q=channels(raw(folder,'80C6A80F'))
    height=q[:,1,6]-q[-1,1,6]
    assert len(height)==15 and np.all(np.diff(height)<=0) and np.argmax(height==0)==12
    assert np.all(np.loadtxt(folder/'weights.txt')==[4,0,0,0,255,0,0,0])
    return height

def dissolve_clock(folder):
    # 80BEF61B connects the writer and consumer. Parent 7 references
    # task 11. Both 8879 writes use 34 00 3e 00 (load constant 0).
    owner=raw(folder,'80BEF61B')
    assert struct.unpack_from('<I',owner,240)[0]==0x80FDA7B4 and struct.unpack_from('<I',owner,252)[0]==0x80FDA7C8
    writer=raw(folder,'80FDA7C8')
    for at,parent,value in ((7000,1,0.),(10504,7,1.)):
        assert struct.unpack_from('<I',writer,at-4)[0]==0x80808879
        assert struct.unpack_from('<H',writer,at+22)[0]==parent
        assert struct.unpack_from('<I',writer,at+120)[0]==0x4AD94F8D
        assert writer[at+152:at+156]==bytes.fromhex('34003e00')
        assert struct.unpack_from('<4f',writer,at+184)==(value,)*4
    lo,hi=struct.unpack_from('<2f',writer,6184+28)
    assert lo==hi and struct.unpack_from('<I',writer,6184+120)[0]==0x000B0001
    consumer=raw(folder,'80FDA7B4')
    assert struct.unpack_from('<I',consumer,25960+16)[0]==0x4AD94F8D
    assert .999 < struct.unpack_from('<f',consumer,25960+88)[0] < 1.
    return lo

def sequence(folder,root,m,uv,faces):
    # 80FDB225: sample green at the shell UV, multiply by the per-vertex
    # section mask. Bake first clip frame per triangle, sharing a visibility
    # slot between all triangles clipped on that frame. No per-frame remesh.
    data=raw(folder,'80FDA69E')
    code=bytes.fromhex('4C0049214D002200232200380023350A43064D002200232200380C2335164307')
    assert data.index(code)==0x720
    c=np.frombuffer(data,'<f4',100,0x770).reshape(-1,4)
    seq=raw(folder,'80FDA7B4')
    assert struct.unpack_from('<I',seq,35608+16)[0]==0x0130BE8F
    start,_,duration=struct.unpack_from('<3f',seq,35608+28)
    colors=np.array([r['Y'] for r in json.loads((folder/'colors.json').read_bytes())])[faces]
    assert np.all(np.ptp(colors,axis=1)==0) and len(np.unique(colors))==10
    mask=np.asarray(image(root,m['tex'][1]))[:,:,1].astype(float)/255
    u,v=uv[faces].mean(axis=1).T
    green=map_coordinates(mask,[v*mask.shape[0]-.5,u*mask.shape[1]-.5],order=1,mode='grid-wrap')
    gate=round(30*dissolve_clock(folder))
    frames=gate+round((start+duration)*30)
    first=np.full(len(faces),frames)
    # MC: drive material input 0 from the reversed 0130BE8F ramp after
    # the delayed 8879 write. Alignment of the effect root is MC policy.
    for frame in range(frames,-1,-1):
        value=np.full(4,np.clip(1-((frame-gate)/30-start)/duration,0.,1.))
        bias=(Machine._spline8(c,value)*c[10]+c[11])[0]
        cut=(Machine._spline8(c[12:],value)*c[22]+c[23])[0]
        first[(1-colors[:,0])*(green+bias)<cut]=frame
    assert first.min()>=gate and first.max()<=frames
    return frames,np.unique(first,return_inverse=True)

def compile_pod(root,out,tex,write_part):
    folder=root.parent.parent/'cabal-native-combat-20261224/pod'
    height=descent(folder)

    # SK2999 model 80FD364A. Only the opaque shell writes albedo. Other
    # partitions are effect volumes/overlays, not additional metal panels.
    i,m,p,uv,faces=list(parts(root))[2]
    assert m['mat']=='80FDA69E' and m['tex'][0][1]=='80C6B0A9'
    buf=io.BytesIO()
    image(root,m['tex'][0]).save(buf,'PNG')
    texture=hashlib.sha256(buf.getvalue()).hexdigest()[:20]
    (tex/(texture+'.png')).write_bytes(buf.getvalue())
    xyz=np.stack([-p[:,1],p[:,2]-p[:,2].min(),-p[:,0]],axis=1)
    pts=np.concatenate([xyz,uv],axis=1)[faces]
    a,b,c=pts[:,:,:3].transpose(1,0,2)
    keep=np.linalg.norm(np.cross(b-a,c-a),axis=1)>1.e-9
    vs=pts[keep][:,[1,1,2,0]]
    frames,(cuts,ids)=sequence(folder,root,m,uv,faces[keep])
    assert 1<len(cuts)<=76
    weights=np.zeros((*vs.shape[:2],4),np.float32)
    weights[:,:,0]=1
    indices=np.zeros_like(weights,dtype=np.uint8)
    indices[:,:,0]=ids[:,None]
    mesh='cabal_drop_pod_shell'
    write_part(out/(mesh+'.mesh.gz'),[(i,-1) for i in range(len(cuts))],vs,indices,weights)
    def pose(count):
        pal=np.tile(np.eye(4)[:3],(count,len(cuts),1,1))
        # Vanishingly small triangle areas; keep the normal transform invertible.
        pal[np.arange(count)[:,None]>=cuts]*=1.e-6
        blob=struct.pack('>ii',count,len(cuts))+pal.astype('>f4').tobytes()
        name='pose_'+hashlib.sha256(blob).hexdigest()[:20]
        (out/(name+'.pose.gz')).write_bytes(gzip.compress(blob,mtime=0))
        return name
    java=Path('src/main/java/com/atlanticpho/destiny2mod/enemy/cabal/CabalDropSequence.java')
    java.write_text("""package com.atlanticpho.destiny2mod.enemy.cabal;

// Generated by compile_drop_pod.py. SK2999 clip 80C6A80F, 30 Hz.
// 80FDA7C8 writes dissolve. Crew dispatch on shell retirement is MC policy.
final class CabalDropSequence {
    private static final float[] HEIGHT={"""+','.join(f'{x:.6f}f'for x in height)+"""};
    static final int IMPACT=8,RELEASE="""+str(round(frames/1.5))+""";
    static float height(float age){
        float f=Math.clamp(age*1.5f,0,HEIGHT.length-1);
        int i=Math.min((int)f,HEIGHT.length-2);
        return HEIGHT[i]+(f-i)*(HEIGHT[i+1]-HEIGHT[i]);
    }
}
""",encoding='utf8')
    return dict(tracks=dict(idle=pose(1),delivery=pose(frames+1)),origin=0,
                source=dict(idle='80FD364A',delivery='80C6A80F'),parts=dict(body=[mesh,texture]))

if __name__=='__main__':
    sys.path.insert(0,'tools/fallen_integration')
    from compile_captain import write_part
    base=Path('src/main/resources/assets/destiny2mod')
    out=base/'enemy/cabal'
    path=out/'catalog.json'
    catalog=json.loads(path.read_bytes())
    catalog['cabal_drop_pod']=compile_pod(Path(sys.argv[1])/'pod',out,base/'textures/entity/cabal',write_part)
    path.write_text(json.dumps(catalog,separators=(',',':')),encoding='utf8')
