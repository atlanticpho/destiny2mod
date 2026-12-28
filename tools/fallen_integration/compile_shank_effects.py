"""Cook the Shank J4 effects from a 245298 capture. Usage: capture shank_j4 [asset_root [report]].
No raw files, VM work or shader compilation on the client. This maps the principal
native emitters to the existing additive MC pass, not the complete native compositor.
"""
import hashlib,json,re,struct,sys
from pathlib import Path
from functools import cache
import numpy as np
from PIL import Image

root=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(root/'tools/weapon_pipeline'),str(root/'tools/destiny_skill_assets/latest')]
from source_motion import component_body
from inspect_clips import array
from source_fire_effects import sequence_nodes
from solar_cpu_opcode_decoder import Machine,decode

base,art=map(Path,sys.argv[1:3])
out=Path(sys.argv[3]) if len(sys.argv)>3 else root/'src/main/resources/assets/destiny2mod'
refs={}
for directory in (art,base):
    for line in (directory/'refs.txt').read_text().splitlines():
        owner,offset,key,kind,_,_=line.split()
        refs[owner,int(offset)]=key
materials={m['material']:m['stages']['Pixel'] for m in json.loads((base/'mats/materials/materials.json').read_bytes()) if 'Pixel' in m['stages']}
sources={}
def read(path):
    data=path.read_bytes()
    sources[path.name]=hashlib.sha256(data).hexdigest()
    return data
@cache
def data(key):
    p=base/'current/raw'/(key+'.bin')
    if not p.exists():return read(art/'raw'/(key+'.bin'))
    b=read(p)
    meta=json.loads(p.with_suffix('.json').read_bytes())
    assert meta['source_version'].startswith('245298.') and sources[p.name]==meta['sha256'].lower()
    return b
def tag(k,i):return '%08X'%struct.unpack_from('<I',data(k),i)[0]
def scalar(k,i):return struct.unpack_from('<f',data(k),i)[0]
def components(k):return [tag(k,i) for i in array(data(k),8,12)]
def body(k):return component_body(data(k))[0]
def linked(k,i):return refs[k,i]

# The two Heavy hosts carry the same controller. Its two muzzle entries are
# separate from the projectile's own non-particle work (model 80CEAC47).
assert linked('80E1CDA9',6576)=='80CF1842' and linked('80E1CDA9',6728)=='80CF1843'
assert '80E1CDA9' in components('80E15758')
assert '80E12FD6' in components('80E1AF0A') and linked('80E12FD6',11664)=='80E10EA1'
assert '80E1CEA0' in components('80E10EA1')
assert linked('80E1CEA0',5416)=='80D89EF1' and '80D8E33F' in components('80D89EF1')
assert linked('80E1CEA0',5896)=='80D89FBA' and '80D8E699' in components('80D89FBA')
assert all(tag('80E1CEA0',i)=='80803F24' for i in [6204,10204])
assert not any(n.get('particle_references') for n in sequence_nodes(data('80CEAC4B')))
report={}
java=(root/'src/main/java/com/atlanticpho/destiny2mod/enemy/fallen/CaptainRound.java').read_text()
def verify(host,barrel,fire,proj,controller,impact,flight):
    assert barrel in components(host) and fire in components(host)
    assert all(linked(barrel,body(barrel)+4720+i)==proj for i in (0xc90,0xca8))
    assert controller in components(proj) and flight in components(proj)
    start,schema=component_body(data(controller))
    assert schema==0x80802AA1
    table=tag(controller,start+688)
    b=data(table)
    rows=[(tag(table,m),refs.get((table,i+8))) for g in array(b,152,24) for m in array(b,g+8,32)
          for i in array(b,m+8,32) if tag(table,i)=='FFFFFFFF' and tag(table,i+4)=='00000000']
    assert all((surface,impact) in rows for surface in ['54FC684B','46DF4B41'])
    speed,aux,gravity,seconds,distance=[scalar(controller,start+i) for i in (240,244,384,112,124)]
    assert gravity==0 and ('("%s","%s",%d,%d,%d)'%(host,proj,speed,seconds,distance)) in java
    muzzle=linked(fire,body(fire)+(240 if host.startswith('80CF') else 216))
    report[host]=dict(barrel=barrel,projectile=proj,controller=controller,speed=speed,fieldF4=aux,
        gravity=gravity,seconds=seconds,distance=distance,muzzle=muzzle,flight=flight,table=table,impact=impact,rows=rows)
    return muzzle
assert verify('80E1AF0C','80E133C1','80E10DF0','80A6DB57','80A6DB55','80D8575D','80CEA22C')=='80A6DB64'
assert verify('80E1AF0D','80E1CE83','80E10E00','80A6DDDB','80A6DDC6','80D855F8','80CEA615')=='80A6DDF6'
for host in ('80CF1842','80CF1843'):
    assert verify(host,'80CEAC05','80CF1BA9','80CF1C10','80CF1C0D','80D853F9','80CEAC4B')=='80CF1BF8'

# Source time samples, unit transform and an active engine/channel sample.
# Unresolved host dynamics (pixel exposure, distance, depth fade, turbulence)
# stay out of the LDR bake. Bank 5 feeds the TFX extern 26 registers.
channels={key:1 for key in 'CB89D934 200777D3 AD506840 AD50685E B58647C3 270E8F60 A543232B A23B3CAC E56EB87E ED8750E2'.split()}
channels['FCE565B9']=0
def emitter(p):
    d=decode(data(tag(p,0)))
    m=Machine(d,channels,123,host_scalars={0:0,1:0},transforms={0:[[0,0,0,0],[0,0,0,1]]})
    for bank in (1,2,5):
        for i in range(12):m.banks[bank,i]=np.zeros(4)
    for stage in (7,0,1,6,2,3):m.stage(stage)
    return m

size=64
atlas=np.zeros((1024,1024,3),np.uint8)
atlas[:64,:64]=255
slot=127
y,x=(np.mgrid[0:128,0:128]+.5)/128
def sat(v):return np.clip(v,0,1)
def put(rgb,exposure):
    global slot
    assert slot<256 and np.isfinite(rgb).all()
    row,col=divmod(slot,16)
    light=exposure*np.maximum(rgb,0).reshape(64,2,64,2,3).mean((1,3))
    atlas[row*64:row*64+64,col*64:col*64+64]=np.rint(255*(light/(1+light))**(1/2.2)).astype('u1')
    slot+=1
@cache
def image(name):
    import io
    return np.asarray(Image.open(io.BytesIO(read(base/'textures'/name))).convert('RGB'),float)/255
def layer(owner,p):
    first=slot
    seq=next(c for c in components(owner) if component_body(data(c))[1]==0x80808179 and
             any(p in n.get('particle_references',[]) for n in sequence_nodes(data(c))))
    node=next(n for n in sequence_nodes(data(seq)) if p in n.get('particle_references',[]))
    m=emitter(p)
    life=m.scalar(10)
    mat=tag(p,24)
    ps=materials[mat]
    for stage in ('Vertex','Pixel'):read(base/'mats/materials'/(mat+'_'+stage+'.hlsl'))
    def tex(i,u=x,v=y,tile=None):
        entry=ps['textures'][i]
        a=image(Path(entry['file']).name)
        if tile is not None:
            t=next(t for t in ps['tile_inputs'].values() if t['tag']==entry['tag'])
            sx,sy,dx,dy=t['scale_offset']
            index=int(t['tile_count']*tile)
            u,v=u*sx+dx*index,v*sy+dy*index
        return a[(v*a.shape[0]).astype(int)%a.shape[0],(u*a.shape[1]).astype(int)%a.shape[1]]
    r=tex(0)[...,0:1]
    jet=p in ('80E133F6','80E1310E','80E1311D')
    # MC additive pass has no HDR resolve. Avoid burning the entire bell into
    # the sky. Source sprites are clipped to the J4 exit aperture.
    bound={'80E133EF':.205,'80E130D3':.50,'80E13117':.35}
    exposure=.115 if p in bound else .35 if jet else .65
    radii=[]
    gains=[]
    trail=p in ('80CEA182','80CEA613')
    frames=1 if p in ('80CEA161','80CEA60E','80E133EF','80E130D3','80E13117','80E13134','80E1310E','80E1311D') else 12
    for age in np.linspace(.001,.999,frames):
        bank,i=m.program['descriptors'][0]
        m.banks[bank,i//4][i%4]=age
        m.stage(4)
        a,b,c,d,e,f,g,h,k=[m.banks[1,i] for i in range(9)]
        reg=lambda index:m.banks[5,index]
        if p in ('80CEA161','80CEA60E'):
            radius=m.program['defaults'][2][3]
            tint=[.120605,.657687,1] if p=='80CEA161' else [.072891,.381881,1]
            rgb=r**2.2*tint
        elif p=='80CEA182':
            radius=e[0]
            gains.append(e[2])
        elif p=='80CEA613':
            radius=e[1]
            gains.append(e[2]*e[3])
        elif p=='80CEA1D8':
            radius=c[1]
            rgb=r**2.2*reg(0)[:3]*reg(1)[3]
        elif p=='80CEA663':
            radius=d[0]
            rgb=r**2.2*c[:3]*d[1]
        elif p=='80CEAC27':
            radius=c[1]
            rgb=sat(r**2.2*c[2])*[3.50041986,1.39084506,5]
        elif p=='80D883EE':
            radius=d[2]
            mask=tex(0,tile=age)
            rgb=mask[...,0:1]**2.2*sat(np.ones_like(r)*e[0]+d[3])*c[:3]*e[1]
        elif p=='80D88466':
            radius=e[2]
            rgb=r*d[:3]*sat(tex(1)[...,0:1]*f[0]+e[3])*f[1]
        elif p=='80D8823C':
            radius=h[0]
            threshold=max(.001,g[3])**2.2
            cloud=tex(0,x*a[0]+a[2],y*a[1]+a[3])**2.2
            mask=sat(tex(1)[...,0:1]**2.2*h[1])
            rgb=np.maximum(0,(cloud-threshold)/max(1e-5,1-threshold))*e[:3]*mask*h[2]
        elif jet:
            radius={'80E133F6':.095,'80E1310E':.245,'80E1311D':.146}[p]
            rgb=r**2.2*reg({'80E133F6':3,'80E1310E':4,'80E1311D':5}[p])[:3]
            if p=='80E133F6':
                rgb*=sat(tex(1,x*a[0]+a[2],y*a[1]+a[3])[...,0:1]*reg(4)[3]-.1)*10
        elif p in ('80E133EF','80E130D3','80E13117'):
            radius=min(m.program['defaults'][2][3],bound[p])
            rgb=r**2.2*reg(4 if p=='80E13117' else 3)[:3]
        elif p=='80E1CE6C':
            radius=c[1]
            rgb=sat(r**2.2*c[2])*[1,.201556,.038204]*c[3]
        elif p=='80D8E5AC':
            radius=d[2]
            uv=tex(2)
            mask=tex(1,x+d[1]*(uv[...,0]-.5),y+d[1]*(uv[...,1]-.5),age)
            rgb=tex(0)**2.2*c[:3]*sat(mask[...,0:1]*e[0]+d[3])*e[1]
        elif p=='80D8E337':
            radius=e[0]
            # Flat MC-facing approximation of the native expanding sheet.
            mask=sat(d[1]*np.abs(d[2]+x)+d[0])[...,None]
            rgb=sat(h[1]*sat(mask*r*g[2]+g[3]))*f[:3]*h[2]
        else:raise KeyError(p)
        radii.append(round(float(max(radius,0)),6))
        if not trail:put(rgb,exposure)
    if trail:
        # The whole lifetime is one stretched ribbon, not twelve overlapping particles.
        put(tex(0)[...,0:1]**(2.2 if p=='80CEA182' else 1)*d[:3]*
            (tex(1)[...,0:1] if p=='80CEA182' else 1)*np.interp(x[...,None],np.linspace(0,1,frames),gains),exposure)
    peak=max(atlas[(i//16)*64:(i//16+1)*64,(i%16)*64:(i%16+1)*64].max()for i in range(first,slot))
    print(p,first,round(life,3),max(radii),peak)
    assert peak and 0<max(radii)<20 and 0<life<=100
    return dict(source=p,material=mat,sequence=seq,first=first,radii=radii,life=round(life*20,6),delay=round(node['start']*20,5))

def heavy():
    k='80CEAC47'
    assert linked('80CEAC4A',1940)==k
    vb=np.frombuffer(data('80CF1C04'),'<i2').reshape(-1,12)[:,:3]/32767.
    v=vb*np.array(struct.unpack_from('<3f',data(k),80))+np.array(struct.unpack_from('<3f',data(k),96))
    start,count=struct.unpack_from('<II',data(k),388+8)
    ib=np.frombuffer(data('80CF1C07'),'<u2')[start:start+count]
    used,ix=np.unique(ib,return_inverse=True)
    mat=tag(k,388)
    color=materials[mat]['cbuffer'][19][:3]
    assert len(ib)==141 and mat=='80CEAC42'
    return dict(model=k,xyz=v[used].round(6).flatten().tolist(),indices=ix.flatten().tolist(),rgb=color)

def shot(key,flash,trail,head,hit,model=None):
    spec=report[key]
    return dict(weapon=key,projectile=spec['projectile'],model=model,muzzle=[layer(spec['muzzle'],flash)],
        trail=layer(spec['projectile'],trail) if trail else None,head=layer(spec['projectile'],head) if head else None,
        impact=[layer(spec['impact'],hit)])
rounds=[shot('80E1AF0C','80CEA1D8','80CEA182','80CEA161','80D883EE'),
        shot('80E1AF0D','80CEA663','80CEA613','80CEA60E','80D88466'),
        shot('80CF1842','80CEAC27',None,None,'80D8823C',heavy()),
        dict(weapon='80E1AF0A',projectile='80E10EA1',muzzle=[],impact=[layer('80D89EF1',p) for p in ('80D8E5AC','80D8E337')])]
engines=[layer(o,p) for o,p in [('80E1AF0C','80E133EF'),('80E15758','80E130D3'),('80E15758','80E13117'),('80E1AF0A','80E1CE6C'),
        ('80E1AF0C','80E133F6'),('80E15758','80E1310E'),('80E15758','80E1311D')]]
for k,p in [('80E1AF0D','80E1342B'),('80E1AF0A','80E1342B')]:assert p in components(k)
(out/'fallen/shank_effects.json').write_text(json.dumps(dict(rounds=rounds,engines=engines),separators=(',',':'),allow_nan=False))
# Captain cells 0..126 are frozen. One sprite avoids a 2048-square stitch.
assert slot==256
dest=out/'textures/fallen/captain_shots.png'
packed=np.array(Image.open(dest).convert('RGBA'))
assert packed.shape==(1024,1024,4)
ground=json.loads((out/'fallen/captain_shots.json').read_bytes())
for item in ground:
    for part in item['muzzle']+item['impact']+[item['head'],item['trail']]:
        if part:assert part['first']+(1 if part is item['trail'] else len(part['radii']))<=127
pixels=np.dstack([atlas,atlas.max(axis=2)])
packed[448:512,960:]=pixels[448:512,960:]
packed[512:]=pixels[512:]
Image.fromarray(packed).save(dest)
(Path(sys.argv[4]) if len(sys.argv)>4 else base/'shank-sources.json').write_text(json.dumps(dict(hosts=report,channels=channels,sha256=sources),indent=2))
