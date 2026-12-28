"""Build the Captain-only MC draw data from a 245298 Charm capture.

python tools/fallen_integration/compile_captain_shots.py <capture>
Capture contains current/raw, mapping.txt and mats{,2,3,4}/materials.
No game reads or rendering dependencies at runtime beyond the cooked pack.
"""
import argparse
import hashlib
import json
import re
import struct
import sys
from pathlib import Path
import numpy as np
from PIL import Image

root = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(root/'tools/weapon_pipeline'))
from inspect_clips import array
sys.path.insert(0,str(root/'tools/destiny_skill_assets/latest'))
from solar_cpu_opcode_decoder import Machine, decode
from source_motion import component_body
from source_fire_effects import sequence_nodes

parser = argparse.ArgumentParser()
parser.add_argument('capture', type=Path)
parser.add_argument('--out', type=Path, default=root/'src/main/resources/assets/destiny2mod')
parser.add_argument('--report', type=Path, help='Alternate path when the original capture is immutable')
args = parser.parse_args()
folder = args.capture
raw = folder/'current/raw'
aliases = dict(l.split() for l in (folder/'mapping.txt').read_text().splitlines())
materials = {}
for sub in ('mats','mats2','mats3','mats4'):
    path = folder/sub/'materials'
    for m in json.loads((path/'materials.json').read_text()):
        materials[m['material']] = m['stages']['Pixel'] if 'Pixel' in m['stages'] else None

def data(t): return (raw/(t+'.bin')).read_bytes()
def number(b, i): return struct.unpack_from('<I', b, i)[0]
def tag(b, i): return '%08X' % number(b, i)
def scalar(b, i): return struct.unpack_from('<f', b, i)[0]
def resolve(b, i): return aliases['%016X' % struct.unpack_from('<Q', b, i)[0]]
def target(t): return '%08X' % json.loads((raw/(t+'.json')).read_text())['metadata']['Reference']['Hash32']
def components(t):
    b = data(t)
    return [tag(b,i) for i in array(b,8,12)]
def body(t): return component_body(data(t))[0]
def kind(t): return '%08X'%component_body(data(t))[1]
def nodes(t):
    return {p:(x,n) for x in components(t) if kind(x)=='80808179'
            for n in sequence_nodes(data(x)) for p in n.get('particle_references',[]) if p!='FFFFFFFF'}
def responses(t):
    b = data(t)
    return [(tag(b,m),resolve(b,i+8)) for g in array(b,152,24) for m in array(b,g+8,32)
            for i in array(b,m+8,32) if number(b,i)==0xffffffff and number(b,i+4)==0 and any(b[i+8:i+16])]
def rounded(a): return np.asarray(a,dtype=float).round(6).tolist()

# 6F07 indexed geometry. Use source reduced detail when present for the small projectile.
def mesh(model, factor=1):
    b=data(model)
    vb=data(target(tag(b,192)))
    ib=np.frombuffer(data(target(tag(b,208))),dtype='<u2')
    row=352+36*(model=='80A6DD60')
    start,count=number(b,row+8),number(b,row+12)
    indices=ib[start:start+count]
    assert len(indices)==count and count%3==0
    if model=='80D8DB8A':
        v=np.frombuffer(vb,'<f4').reshape(-1,8)[:,:3]
    else:
        v=np.frombuffer(vb,'<i2').reshape(-1,12)[:,:3]/32767.
    v=(v*np.array(struct.unpack_from('<3f',b,80))+np.array(struct.unpack_from('<3f',b,96)))*factor
    if model=='80D8DB8A':
        v=v[:,[1,0,2]]*[-1,1,1]
        shader=(folder/'mats/materials/80CEA9AD_Pixel.hlsl').read_text()
        color=[float(s) for s in re.search(r'float3\((50,[\d.]+,[\d.]+)\)',shader)[1].split(',')]
    else:
        color=materials[tag(b,row)]['cbuffer'][5][:3]
    used,remap=np.unique(indices,return_inverse=True)
    return dict(model=model,xyz=rounded(v[used].flatten()),indices=remap.tolist(),rgb=rounded(color))

def particle(p):
    d=decode(data(tag(data(p),0)))
    # Reproducible sample of the same particle VM used by the player weapon pipeline.
    # Local emitter space, frame origin at zero. No assumed moving transform.
    # 80802AA1 + 0x468 hashes to 'attached'. Flight is the unattached state.
    m=Machine(d,{'FCE565B9':0},123,host_scalars={0:0,1:0},transforms={0:[[0,0,0,0],[0,0,0,1]]})
    for b in (1,2,5):
        for i in range(10):m.banks[b,i]=np.zeros(4)
    for stage in (7,0,1,6,2,3):m.stage(stage)
    if p=='80CEA802':
        assert d['descriptors'][2]==[5,6]
        m.banks[5,1][2]=1 # sample active emitter, independently of per-point age
    return m

size=64
frames=12
atlas=np.zeros((1024,1024,3),np.uint8)
atlas[:size,:size]=255
slot=1
def load(t,i):
    im=materials[t]['textures'][i]
    src=folder/'textures'/Path(im['file']).name
    a=np.asarray(Image.open(src).convert('RGB'),float)/255
    return a
def sample(a,u,v):
    y=(v*a.shape[0]).astype(int)%a.shape[0]
    x=(u*a.shape[1]).astype(int)%a.shape[1]
    return a[y,x]
def tile_sample(mat,tex,i,x,y,phase):
    # PS cb0 tile scale, UV advance and count come from TFX. A three-tile
    # layout has a half-row advance on the second column.
    t=materials[mat]['textures'][i]
    name=Path(t['file']).name[:8]
    info=next(a for a in materials[mat]['tile_inputs'].values() if a['tag']==name)
    sx,sy,dx,dy=info['scale_offset']
    k=int(info['tile_count']*phase)
    return sample(tex[i],x*sx+k*dx,y*sy+k*dy)

def store(rgb):
    global slot
    assert slot<256 and np.isfinite(rgb).all()
    y,x=divmod(slot,16)
    # MC additive LDR atlas. Reduce supersamples in linear intensity.
    rgb=np.maximum(rgb,0).reshape(size,2,size,2,3).mean((1,3))
    atlas[y*size:(y+1)*size,x*size:(x+1)*size]=np.rint(255*(rgb/(1+rgb))**(1/2.2)).astype('u1')
    slot+=1

v,u=(np.mgrid[0:size*2,0:size*2]+.5)/(size*2)
def layer(p,work):
    global slot
    start=slot
    m=particle(p)
    life=m.scalar(10)
    desc=m.program['descriptors'][0]
    mat=tag(data(p),24)
    tex=[load(mat,i) for i in range(len(materials[mat]['textures']))]
    sizes=[]
    # Dense sampling of the visible part only. The VS clips the remaining zero-radius/zero-strength tail.
    extent={'80D887B8':.38,'80D88805':.22,'80CEA9C1':.21}.get(p,1.)
    for age in np.linspace(.001,.999*extent,frames):
        b,i=desc
        m.banks[b,i//4][i%4]=age
        m.stage(4)
        a,c,d,e,f,g,h,k=[m.banks[1,i] for i in range(8)]
        src=sample(tex[0],u,v)
        # Register layouts differ even for visually related emitters.
        if p in ('80CEA75C','80CEA909','80CEA90E','80CEA0BD'):
            fork=p=='80CEA0BD'
            radius=h[1] if fork else g[3]
            tint=f[:3] if fork else e[:3]
            phase=f[3] if fork else f[2]
            if fork:
                co,si=np.cos(phase*2*np.pi),np.sin(phase*2*np.pi)
                x,y=.5+co*(u-.5)+si*(v-.5),.5+co*(v-.5)-si*(u-.5)
            else:
                x,y=(1-u if round(f[3]) else u),(1-v if round(phase) else v)
            ramp=sample(tex[1],sample(tex[0],x,y)[...,0]**2.2,np.zeros_like(v))
            warp=sample(tex[3],u,v)*(h[0] if fork else g[2])
            noise=sample(tex[2],(u+warp[...,0])*a[0]+a[2],(v+warp[...,1])*a[1]+a[3])
            bias,gain=h[2:4] if fork else h[:2]
            rgb=tint*ramp*np.clip(noise*gain+bias,0,1)*(k[0] if fork else h[2])
        elif p=='80CEA802':
            radius=f[1]
            rgb=src**2.2*e[:3]*f[2]/max(f[0]**2.2,1e-5)
        elif p=='80A6DD6E':
            radius=f[0]
            rgb=np.minimum(src*f[1],1)*f[2]*e[:3]
        elif p=='80CEA97D':
            radius=f[1]
            rgb=src*np.minimum(src*f[2],1)*f[3]*e[:3]
        elif p=='80CEA9C1':
            radius=g[1]
            # t0 is a palette indexed by record 5.x and the scrolling
            # t1 noise. Sampling t0 by ribbon U leaves a gap behind the core.
            palette=sample(tex[0],np.full_like(u,g[0]),sample(tex[1],u,v)[...,0])
            mask=np.minimum(sample(tex[2],u,v)**2.2*g[2],1)
            rgb=palette*e[:3]*f[3]*f[:3]*mask
        elif p=='80CEA984':
            radius=f[1]
            noise=sample(tex[3],u,v)
            mask=sample(tex[0],noise[...,0]*a[0]+a[2],noise[...,1]*a[1]+a[3])
            rgb=sample(tex[1],mask[...,0],v)*sample(tex[2],u,v)
        elif p in ('80D887B8','80D88805'):
            # Fireball PS uses two noise lookups, a palette, an opacity mask
            # and two different VS record layouts. Neutral scene inputs.
            cannon=p=='80D887B8'
            control=m.banks[1,9 if cannon else 8]
            curve=m.banks[1,10 if cannon else 9]
            alpha=m.banks[1,11 if cannon else 10][0]
            radius=curve[3]
            warp=sample(tex[3],u*a[0]+a[2],v*a[1]+a[3])
            turbulence=sample(tex[1],u*d[0]+d[2]+warp[...,0]*c[0]+c[2],v*d[1]+d[3]+warp[...,1]*c[1]+c[3])[...,0]
            index=curve[1]*np.minimum(1,control[3]*turbulence)
            lut=sample(tex[2],np.full_like(u,curve[0]),index)*k[:3]
            detail=sample(tex[1],u*f[0]+f[2]+src[...,0]*e[0]+e[2],v*f[1]+f[3]+src[...,1]*e[1]+e[3])
            rgb=(lut*control[2]+detail)**(1/curve[2])
            if cannon:rgb*=m.banks[1,8][:3]
            mask=tile_sample(mat,tex,4,u,v,control[1])
            rgb*=np.minimum(1,alpha*mask**2.2)
        elif p in ('80D8DF8E','80D887D9'):
            radius=d[3]
            rgb=tile_sample(mat,tex,0,u,v,d[2])**2.2
            rgb*=e[1]*np.array([1,.287440985,.0742139965] if p=='80D8DF8E' else [.25999999,.649999976,1])
        elif p=='80D887DF':
            radius=f[3]
            warp=(sample(tex[1],u,v)-.5)*f[0]
            x,y=u+warp[...,0],v+warp[...,1]
            if round(e[3]):x=1-x
            if round(e[2]):y=1-y
            intensity=tile_sample(mat,tex,0,x,y,f[1])**2.2
            rgb=np.clip(g[0]+intensity,0,1)*d[:3]/max(.001,f[2])
        else:raise ValueError(p)
        sizes.append(max(0,radius))
        store(rgb)
    if m.program['geometry_mode']==2:
        # Interpolate the source VM across trail age before downsampling to the
        # longitudinal UV. All segments meet at one continuous sample.
        def tile(i):
            y,x=divmod(i,16)
            return atlas[y*size:(y+1)*size,x*size:(x+1)*size]
        source=np.stack([tile(i) for i in range(start,slot)])
        for x,t in enumerate(np.linspace(0,frames-1,size)):
            j=min(frames-2,int(t))
            tile(start)[:,x]=np.rint((j+1-t)*source[j,:,x]+(t-j)*source[j+1,:,x])
        for i in range(start+1,slot):tile(i).fill(0)
        slot=start+1
    return dict(source=p,material=mat,first=start,radii=rounded(sizes),life=round(life*extent*20,6),delay=work[1]['start']*20)

def tube_flash():
    assert '80A6DEFB' in components('80A6DEFD')
    component=data('80A6DEFB')
    assert tag(component,1288)=='60FECDD4' and tag(component,808)=='80A6DEFA'
    definition=data('80A6DEFA')
    result=[]
    for row in array(definition,32,12):
        material,params=tag(definition,row),tag(definition,row+4)
        w,h=struct.unpack_from('<ff',data(params),160)
        color=materials[material]['tfx_constants'][0][:3]
        first=slot
        store(sample(load(material,0),u,v)**2.2*color)
        result.append(dict(source='80A6DEFA',material=material,first=first,radii=[w],aspect=h/w,
                           life=20*scalar(definition,16),delay=0))
    return result

def build(weapon,proj,impact,muzzle,trail,hit):
    barrel=next(x for x in components(weapon) if kind(x) in ('80A6DC50','80A6DC4C'))
    b=data(barrel)
    assert all(resolve(b,body(barrel)+4720+offset)==proj for offset in (0xc90,0xca8))
    ctrl=next(x for x in components(proj) if kind(x)=='80802AA1')
    b=data(ctrl)
    i=body(ctrl)
    table=tag(b,i+688)
    assert ('54FC684B',impact) in responses(table) and ('46DF4B41',impact) in responses(table)
    direct=nodes(weapon)
    flight=nodes(proj)
    hits=nodes(impact)
    model=None
    if weapon in ('80A6D809','80A6DBF2'):
        comp=next(t for t in components(proj) if kind(t)=='80806D8F')
        model=mesh(tag(data(comp),1812))
    if weapon=='80A6DFB7':
        ref=resolve(data('80CEA9B4'),40)
        assert '80CEA9B4' in flight
        model=mesh(tag(data(ref),64),particle('80CEA9B4').banks[1,2][1])
    speed,gravity,seconds,distance=[scalar(b,i+k)for k in (240,384,112,124)]
    report[weapon]=dict(barrel=barrel,projectile=proj,controller=ctrl,table=table,impact=impact,
        speed=speed,gravity=round(gravity,6),bounds=[seconds,distance],responses=responses(table),
        muzzle=list(direct),flight=list(flight),impactParticles=list(hits))
    return dict(weapon=weapon,projectile=proj,model=model,
        muzzle=[layer(x,direct[x]) for x in muzzle] if muzzle else tube_flash(),
        trail=layer(trail,flight[trail]),head=layer('80CEA984',flight['80CEA984']) if '80CEA984' in flight else None,
        impact=[layer(x,hits[x]) for x in hit])
def verify(items):
    # The wire ID is an enum ordinal. Check both its order and the source fields
    # against the same capture used to produce the client package.
    path=root/'src/main/java/com/atlanticpho/destiny2mod/enemy/fallen/CaptainRound.java'
    entries=[m for m in re.findall(r'\(\s*"([A-F0-9]{8})",\s*"([A-F0-9]{8})",([^)]*)\)',path.read_text())
             if len(m[2].split(','))==10]
    assert len(entries)==len(items)
    for (weapon,proj,args),item in zip(entries,items,strict=True):
        ref=report[weapon]
        assert weapon==item['weapon'] and proj==item['projectile']
        assert list(map(float,args.split(',')))[:4]==[ref['speed'],ref['gravity'],*ref['bounds']]
        for layer in item['muzzle']+[item['trail']]+item['impact']+([item['head']] if item['head'] else []):
            start=layer['first']
            assert 0<layer['life']<=200 and 0<=layer['delay']<200
            assert len(layer['radii']) and 0<max(layer['radii'])<20
            assert any(atlas[y*size:y*size+size,x*size:x*size+size].any()
                       for y,x in (divmod(i,16) for i in range(start,start+len(layer['radii']))))
        kept=[i['source'] for i in item['muzzle']+[item['trail']]+item['impact']+([item['head']] if item['head'] else [])]
        ref['displayed']=list(dict.fromkeys(kept))
        ref['other_direct_references']={k:[i for i in ref[k] if i not in kept] for k in ('muzzle','flight','impactParticles')}
        ref['native_mesh']=item['model']['model'] if item['model'] else None
        ref['triangles']=len(item['model']['indices'])//3 if item['model'] else 0
        inputs=set([weapon,ref['barrel'],proj,ref['controller'],ref['table'],ref['impact'],*kept])
        if ref['native_mesh']:inputs.add(ref['native_mesh'])
        for i in kept:
            if len(data(i))==72:inputs.update([tag(data(i),0),tag(data(i),24)])
        ref['source_sha256']={t:hashlib.sha256(data(t)).hexdigest() for t in sorted(inputs)}

report={}
items=[
    build('80A6D809','80A6DFE8','80D93145',['80CEA75C'],'80CEA802',['80D887B8']),
    build('80A6DBF2','80A6DC28','80D93339',['80CEA0BD'],'80A6DD6E',['80D8DF8E']),
    build('80A6DEFD','80A6DEE1','80D931B4',[],'80CEA97D',['80D887D9','80D887DF']),
    build('80A6DFB7','80A6DFAD','80D931E4',['80CEA909','80CEA90E'],'80CEA9C1',['80D88805'])]
verify(items)
for item in items:
    record=report[item['weapon']]
    print(item['weapon'],item['projectile'],record['triangles'],'triangles',record['displayed'])
out=args.out
for path in ['atlases','fallen','textures/fallen']:(out/path).mkdir(parents=True,exist_ok=True)
(out/'fallen/captain_shots.json').write_text(json.dumps(items,separators=(',',':'),allow_nan=False))
(out/'atlases/captain_shots.json').write_text(json.dumps({'sources':[{'type':'minecraft:single','resource':'destiny2mod:fallen/captain_shots'},{'type':'minecraft:single','resource':'destiny2mod:fallen/shank_responses'},{'type':'minecraft:single','resource':'destiny2mod:fallen/company_shots'}]}))
# Cells 127..255 belong to compile_shank_effects. Updating either set must
# leave the other's chart untouched, including its alpha channel.
assert slot<=127
dest=out/'textures/fallen/captain_shots.png'
packed=np.dstack([atlas,atlas.max(axis=2)])
if dest.exists() and (out/'fallen/shank_effects.json').exists():
    prior=np.asarray(Image.open(dest).convert('RGBA'))
    assert prior.shape==packed.shape
    packed[448:512,960:]=prior[448:512,960:]
    packed[512:]=prior[512:]
Image.fromarray(packed).save(dest)
(args.report or folder/'shot-sources.json').write_text(json.dumps(report,indent=2))
