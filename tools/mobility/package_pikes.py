"""Package two source vehicle bodies. python package_pikes.py <pike-heavy-pike-assets-20261218>"""
import gzip, hashlib, io, json, struct, sys
from pathlib import Path
import numpy as np
from PIL import Image

root=Path(sys.argv[1])
out=Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod'
mesh=out/'models/pike'
textures=out/'textures/entity/pike'
for folder in mesh,textures: folder.mkdir(parents=True,exist_ok=True)
def index(name): return json.loads((root/(name+'.json')).read_bytes())
refs=index('known-textures')
materials={r['material']:r for r in index('material-stages') if r['stage']=='Pixel'}
models={r['tag']:r for r in index('delivery-model-index')}
def image(tag):
    file=root/'encoded-textures'/(tag+'.full.dds')
    if not file.exists():file=Path(refs[tag]['full_dds'])
    data=bytearray(file.read_bytes())
    # Pillow's BC1 decoder recognises UNORM but not its byte-identical sRGB layout.
    if data[84:88]==b'DX10' and data[128]==72:data[128]=71
    im=Image.open(io.BytesIO(data)).convert('RGBA')
    # Channels are independent data, never premultiply RGB by a dye mask.
    return np.stack([np.asarray(ch.resize((1024,1024),Image.Resampling.LANCZOS),np.float32)/255
                     for ch in im.split()],axis=2)

def blend(a,b,t): return a+(b-a)*t
def rgb(linear):
    v=np.clip(linear,0,1)
    return np.rint(np.where(v<=.0031308,12.92*v,1.055*v**(1/2.4)-.055)*255).astype('uint8')

def texture(tag,material,slots):
    stage=materials[material]
    shader=stage['shader']
    base=image(slots[0])
    x=base[:,:,:3]
    if shader not in ('80C3EBD7','80C2F22C','80C2F234'):
        result=np.rint(x*255).astype('uint8')
    else:
        # Reproduce static o0.rgb, including the tile tests before wrap.
        c=np.asarray(stage['constants'],dtype=np.float32)[:,:3]
        a=base[:,:,3:]
        g=image(slots[1])
        v=np.where(x<=.04045,x/12.92,((x+.055)/1.055)**2.4)
        if shader=='80C3EBD7':
            paint=c[1]*np.minimum(4*v,1)+np.maximum(v-.25,0)
            result=rgb(blend(blend(v,paint,a),c[0],c[2,0]+c[2,1]*g[:,:,3:]))
        elif shader=='80C2F22C':
            # Underbody uses U>0,V>1 on both model levels.
            result=rgb(blend(v,c[2],g[:,:,3:]*(c[4]+c[5]*a)))
        else:
            strength=c[6]+c[7]*a
            mask=c[3]+c[4]*g[:,:,3:]
            # x<=0, x>0 / y<=1, y>1. Keep the complete original UV island.
            result=np.vstack([np.hstack([rgb(blend(v,c[1],strength)),rgb(blend(v,c[0],a*strength))]),
                              np.hstack([rgb(blend(v,c[5],mask*strength)),rgb(blend(v,c[2],mask*strength))])])
    Image.fromarray(result).save(textures/(tag.lower()+'.png'))


def package(name,entity,scale,base):
    entry=models[entity]
    data=Path(entry['file']).read_bytes()
    assert hashlib.sha256(data).hexdigest()==entry['sha256']
    source=json.loads(data)
    buf=io.BytesIO()
    for lod in ['MainGeom0','LowPolyGeom2']:
        groups={}
        for p in source['parts']:
            if p['LodCategory']!=lod or p['RenderStage']!='GenerateGbuffer':continue
            material=p['material']
            slots={s['slot']:s['tag'] for s in materials[material]['textures']}
            # 80A5A8C7 and 80C2F9D1 share t0. Only the second one applies dye.
            tag=material if material=='80C2F9D1' else slots.get(0)
            if not tag:continue # non-albedo pass
            pos=np.array(p['positions'])[:,[1,2,0]]*scale
            pos[:,1]+=base
            n=np.array(p['normals'])[:,[1,2,0]]
            uv=np.array(p['uv'])
            uv[:,1]=1-uv[:,1]
            if material=='80C2F23A':
                uv[:,0]+=1
                uv*=.5
                assert uv.min()>-.01 and uv.max()<1.01
            if material=='80C2F233':
                assert uv[:,0].min()>=-.001 and uv[:,1].min()>=.999
            v=np.column_stack([pos,n,uv])
            assert np.isfinite(v).all()
            f=np.array(p['triangles'])
            a,b,c=pos[f].transpose(1,0,2)
            faces=f[np.linalg.norm(np.cross(b-a,c-a),axis=1)>1e-10]
            if faces.size:
                if tag not in groups and lod=='MainGeom0':texture(tag,material,slots)
                groups.setdefault(tag,[]).append((v,faces))
        buf.write(struct.pack('>i',len(groups)))
        count=0
        for tag,parts in sorted(groups.items()):
            offset=0
            indices=[]
            for v,f in parts:
                indices.append(f+offset)
                offset+=len(v)
            faces=np.concatenate(indices)
            count+=len(faces)
            buf.write(tag.lower().encode('ascii'))
            buf.write(struct.pack('>ii',offset,len(faces)))
            buf.write(np.concatenate([v for v,_ in parts]).astype('>f4').tobytes())
            buf.write(faces.astype('>i4').tobytes())
        print(name,entry['model'],lod,count,sorted(groups))
    (mesh/(name+'.bin.gz')).write_bytes(gzip.compress(buf.getvalue(),mtime=0))
package('pike','80C2FABE',.59,.08)
package('heavy_pike','80C2F306',.62,.19)
