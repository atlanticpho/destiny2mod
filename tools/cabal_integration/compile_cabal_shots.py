"""Cook 245298 primary emitters, lower source LOD, native field surfaces and response map.
Run from repository root with cabal-native-combat-20261223 and a separate receipt directory as arguments.
"""
import sys
from PIL import Image
sys.path.insert(0,sys.argv[1])
from util import *

guns='80CF142C 80CF176D 80CF1478 80CF142E 80CF1428 80CF1430 80CF1426 80CF1781 80CF142A 80D0F2DE 80D0F2E2'.split()
hosts='80E1B033 80E1B12E 80E2EE5C 80C6061E 80D0F133 80D0F19F 80D0F17B 80D0F19B 80D0F197 80D0F24E 80D0F2B9 80D0F2B8 80E1B0CE 80E1B0E7 80E1B0EE 80E1B11F 80E1B0D3 80E1B7B0 80E1B74F'.split()
def schema(k,s):return [c for c in comp(k) if c in files and kind(c)=='8080'+s]
def ent(k):return [c for c in comp(k) if c in files]
pairs={}
for k in guns+hosts:
 for c in ent(k):
  if (p:=link(c,'80809AD8').get(body(c)+7936)):
   ms=[v for x in schema(k,'2CF4')for o,v in link(x,'80809AD8').items() if o-body(x) in (216,240)]
   pairs[k]=(c,p,ms)
pp=list(dict.fromkeys(p for c,p,m in pairs.values()))
seq=list(dict.fromkeys(x for c,p,m in pairs.values() for x in m))
def particles(k):return [v for c in schema(k,'8179') for v in link(c,'80806920').values()]
def impacts(x):
 return {t(x,m):link(x).get(i+8) for g in array(b(x),152,24) for m in array(b(x),g+8,32) for i in array(b(x),m+8,32) if t(x,i)=='FFFFFFFF' and t(x,i+4)=='00000000'}
def ctl(p):return schema(p,'2AA1')[0]
def table(p):return t(ctl(p),body(ctl(p))+688)
used=pp[:12]+[pp[12],pp[15],pp[-1]]
surfaces='46DF4B41 5BE7C38C 23A85690 7F72E8D4 865F9DDA 3441F9C8 A244EF96 54FC684B'.split()
hits=sorted({v for p in used for k,v in impacts(table(p)).items() if k in surfaces and v})
models={p:x for p in used for i in schema(p,'6D8F')for x in link(i,'80806F07').values()}
def gun(p):return next(k for k,v in pairs.items()if v[1]==p)
def muzzle(p):return pairs[gun(p)][2][0]
mats={m['material']:m['stages']for m in json.loads((y/'mats/materials/materials.json').read_bytes())}

mats.update({m['material']:m['stages'] for m in json.loads((y/'more/materials/materials.json').read_bytes())})
# 616C throwing component. No barrel or muzzle emitter.
pairs['80E2EE5C']=('80E1C04B',link('80E1C04B')[1520],[None])
used.append('80E1C09F')
models[used[-1]]='80E14597'
from solar_cpu_opcode_decoder import Machine,decode
from scipy.ndimage import map_coordinates
from functools import lru_cache
root=Path('src/main/resources/assets/destiny2mod')
out=root/'cabal';tex=root/'textures/cabal'
for folder in (out,tex):folder.mkdir(exist_ok=True)
sheet=Image.new('RGBA',(1024,1024))
names='CABAL_SLUG CABAL_RIFLE CABAL_HEAVY CABAL_SNIPER CABAL_LAUNCHER CABAL_FLAME CABAL_ROTARY CABAL_RAIL ZAHN_SNIPER ZAHN_HEAVY CABAL_SCORPIUS GOLIATH_MAIN GOLIATH_MORTAR GOLIATH_MG CABAL_MISSILE CABAL_GRENADE'.split()
def positions(m):
    return np.frombuffer(b(refs[m][192][1]),'<i2').reshape(-1,12)[:,:3]/32767*f(m,80,3)+f(m,96,3)
def picture(row):
    return Image.open(y/'textures'/Path(row['file']).name).convert('RGB')
def tint(mat):
    if mat not in mats:return
    r=mats[mat]['Pixel']
    for v in r['cbuffer']+r['tfx_constants']:
        if min(v[:3])>0 and max(v[:3])<=1 and v[0]>v[2]*1.5:return np.array(v[:3])/max(v[:3])
    shader=next(y.glob('*/materials/'+mat+'_Pixel.hlsl')).read_text()
    for a,c in re.findall(r'\.yz = float2\(([0-9.]+),([0-9.]+)\)',shader):
        if 0<float(a)<1 and 0<float(c)<1:return np.array([1,float(a),float(c)])
def mesh(m,rgb):
    if not m:return
    o=388 if t(m,388)==t(m,352) else 352
    st=u(m,o+8);count=u(m,o+12)
    ids=np.frombuffer(b(refs[m][208][1]),'<u2')[st:st+count]
    idx,order=np.unique(ids,return_inverse=True)
    assert count==len(ids) and count%3==0
    return dict(source=m,xyz=positions(m)[idx].round(6).ravel().tolist(),indices=order.ravel().tolist(),rgb=rgb.tolist())
from solar_cpu_opcode_decoder import Machine,decode
def channel(name):
    h=2166136261
    for x in name.encode('ascii'):h=(h*16777619&0xffffffff)^x
    return '%08X'%h

def emitter(p,age=None,owner=0,damage=0):
    # NPCs are remote, never the local player's ADS view. Damage value here
    # only probes invariant geometry/lifetime; keep the per-round tint.
    inputs={channel(name):[value]*4 for name,value in (
        ('damage_owner_is_local_player',owner),('iron_sights',0),('damage_type',damage))}
    vm=Machine(decode(b(t(p,0))),inputs,123,host_scalars={0:0,1:0},transforms={0:[[0,0,0,0],[0,0,0,1]]})
    for bank in (1,2,5):
        for i in range(12):vm.banks[bank,i]=np.zeros(4)
    for stage in (7,0,1,6,2,3):vm.stage(stage)
    if age is None:return vm
    bank,i=vm.program['descriptors'][0];vm.banks[bank,i//4][i%4]=age
    vm.stage(4)
    return vm

# Per-emitter output lanes in the original stage-4 particle VM. Sizes and
# energy are normalized to the shared MC additive atlas, not raw HDR units.
curves={
 '80A6DED7':(31,32),'80CF43A5':(14,16),'80D87638':(12,13),
 '80CF3D31':(12,13),'81292D14':(14,16),'80CF457D':(21,22),
 '80CF4520':(30,31),'80E14D71':(12,13),'80D8E7AA':(8,15),
 '80D8F025':(8,15),'80D8F1C2':(8,15),'80D8E160':(10,14),
 '80D8EC7F':(32,34),'80D8EA4C':(32,34),'80E14D8D':(32,33),
 '80CF440D':(23,24),'80A6DE66':(31,33),'80CEA055':(16,17),
 '80E145A5':(20,21),'80CF3D95':(28,30)}
audit=[]
def dynamic(row,p,mode,mat):
    vs=mats[mat]['Vertex'];code=bytes(vs['bytecode'])
    age=np.linspace(.02,.97,6)
    gain=np.ones(6)
    detail=dict(particle=p,mode=mode,material=mat,vertex=vs['shader'],pixel=mats[mat]['Pixel']['shader'])
    audit.append(detail)
    if p in curves and mode!='head':
        width,alpha=curves[p]
        samples=[]
        for x in age:
            m=emitter(p,x)
            samples.append([m.banks[1,k//4][k%4]for k in (width,alpha)])
        values=np.asarray(samples).T
        assert np.isfinite(values).all() and values.min()>=-1e-4 and values.max(1).min()>0,(p,values)
        w,gain=values/values.max(1)[:,None]
        row['widths']=np.round(.24+.94*np.clip(w,0,1),5).tolist()
        detail['stage4']=curves[p]
    if p in ('80A6DE8E','80D8E634'):
        lane=13 if p=='80A6DE8E' else 11
        def sizes(damage):
            return np.array([emitter(p,x,damage=damage).banks[1,lane//4][lane%4] for x in age])
        w=sizes(0)
        assert w.min()>0 and all(np.allclose(sizes(d),w) for d in range(1,8))
        row['widths']=(w/w.max()).round(5).tolist()
        detail['stage4Size']=lane
        if p=='80A6DE8E':
            light=np.array([emitter(p,x).banks[1,3][3] for x in age])
            gain*=light/light.max()
    if p in ('80D8F1BB','80D8F1D4','80CF43E5'):
        # These streams have no positive scalar-10 sprite lifetime. Preserve
        # the authored remote/local emission ratio in the single MC billboard.
        remote,local=(float(emitter(p,owner=o).banks[2,0][3]) for o in (0,1))
        assert 0<remote<local
        gain*=np.sqrt(remote/local)
        detail['ownerEmission']=[remote,local]
    # Only admit matching TFX writes with their actual HLSL consumer.
    # Shared 27:71=0 (highest LOD); 27:77 is applied once in nearLight.
    fade=bytes.fromhex('42004a1b474201030252')
    if fade in code:
        slot=code[code.index(fade)+len(fade)]
        vsfile=next(d/(mat+'_Vertex.hlsl') for d in [y/'mats/materials',y/'more/materials']if(d/(mat+'_Vertex.hlsl')).exists())
        shader=vsfile.read_text()
        if 'cb0[%d].x'%slot in shader and '3.33333302' in shader:
            c=vs['tfx_constants']
            bias=c[0][0]-0*c[1][0]
            gain*=np.clip((1+bias-age)*3.33333302,0,1)
            detail['fade']=slot
    if not np.allclose(gain,1):
        row['gain']=np.round(np.clip(gain,0,1),5).tolist()
    if bytes.fromhex('4a1b4d52') in code:detail['visibility']=code[code.index(bytes.fromhex('4a1b4d52'))+4]

cells={}
@lru_cache(None)
def sources(k):
    return [p for p in particles(k) if t(p,24) in mats and mats[t(p,24)]['Pixel']['textures']]
# Convert tiled masks to bounded MC additive sprites. Exposure, size and
# ribbon taper are presentation parameters. Shared slot per tint and input.
def layer(k,mode,rgb,idx=0):
    if not k or not sources(k):return
    p=sources(k)[idx%len(sources(k))]
    mat=t(p,24);color=tint(mat)
    if color is None:color=rgb
    tint_id=tuple(np.round(color,5));key=(p,mode,tint_id)
    if key in cells:return cells[key]
    tex0=mats[mat]['Pixel']['textures'][0]
    a=np.array(picture(tex0).resize((64,64),Image.Resampling.LANCZOS),float)[:,:,0]
    assert a.max()>0,mat
    if mode=='trail':a=a.mean(1)[:,None]*np.linspace(1,.025,64)
    edge=np.clip((1-np.abs(np.linspace(-1,1,64)))*2.8,0,1)
    a=(a/a.max())**1.6*edge[:,None]
    if mode!='trail':a*=edge
    cell=len(cells);assert cell<128
    px=np.clip(a[:,:,None]*np.sqrt(color)*240,0,255).astype('u1')
    sheet.paste(Image.fromarray(px),((cell%16)*64,(cell//16)*64))
    native=float(emitter(p).scalar(10))
    if p=='80D8E634':
        assert all(emitter(p,damage=i).scalar(10)==native for i in range(1,8))
    length={'head':2,'trail':4,'flash':3,'impact':7}[mode]
    radius={'head':.16,'trail':.075,'flash':.37,'impact':.46}[mode]
    duration=length if mode=='head' or not 0<native<20 else max(1.5,min(length,native*20))
    row=dict(first=512+cell,life=round(duration,4),radii=[radius],delay=0)
    dynamic(row,p,mode,mat)
    cells[key]=row
    return row
result=[];evidence=[]
for name,p in zip(names,used,strict=True):
    m=models.get(p);k=muzzle(p) if p!='80CF1026' else '80D8EB9E'
    contact=[impacts(table(p)).get(x)for x in surfaces]
    palette=[t(m,352)] if m else []
    palette+=[t(s,24)for entity in [p,k] if entity for s in sources(entity)]
    color=next((v for h in palette if (v:=tint(h)) is not None),None)
    if color is None:color=tint('80A6DE68') # MC shared Cabal emission when host tint unavailable
    row=dict(weapon=gun(p),projectile=p,model=mesh(m,color),muzzle=[layer(k,'flash',color)] if k else [],
             head=layer(p,'head',color),trail=layer(p,'trail',color,1),
             contacts=[layer(h,'impact',color)for h in contact])
    row['impact']=[next(x for x in row['contacts'] if x)]
    assert (not k or row['muzzle'][0]) and (row['model'] or row['head'] and row['trail']),p
    result.append(row)
    vals=[f(ctl(p),body(ctl(p))+i)[0]for i in [240,384,112,124]]
    print(f'{name}("{gun(p)}","{p}",{vals[0]:g},{vals[1]:g},{vals[2]:g},{vals[3]:g}),')
    evidence.append(dict(name=name,weapon=gun(p),barrel=pairs[gun(p)][0],projectile=p,control=ctl(p),values=vals,model=m,
       flash=k,table=table(p),responses=contact,materials=palette))
(out/'shots.json').write_text(json.dumps(result,separators=(',',':')))
(Path(sys.argv[2])/'dynamic.json').write_text(json.dumps(audit,indent=1))
(Path(sys.argv[2])/'cooked.json').write_text(json.dumps(dict(barrels=evidence,layers=[(a,b,c,l) for (a,b,c),l in cells.items()]),indent=1))
# 80E14A4B uses a 32-bit strip with restart. Keep one shared position table
# for ray tests and rendering. The portable shell uses the hand mount in C0E8.
import gzip
dir=root/'enemy/cabal'
profile=json.loads((dir/'catalog.json').read_bytes())['cabal_phalanx_base']
track=gzip.decompress((dir/(profile['tracks']['idle']+'.pose.gz')).read_bytes())
hand=np.frombuffer(track,'>f4',offset=8).reshape(-1,3,4)[90]
m='80E14A4B'
v=positions(m)[:,[1,2,0]]
uv=np.frombuffer(b(refs[m][196][1]),'<i2').reshape(-1,2)/32767*f(m,112,2)+f(m,120,2)
ib=np.frombuffer(b(refs[m][208][1]),'<u4')
java=['package com.atlanticpho.destiny2mod.enemy.cabal;','','// Generated by compile_cabal_shots.py. Interleaved local xyz and source UV.','final class PhalanxSurfaces {']
for name,i in [('SMALL',527),('LARGE',519)]:
    o=352+36*i;st=u(m,o+8);indices=ib[st:st+u(m,o+12)]
    rows=[];strip=[]
    for n in indices:
        if n==0xffffffff:strip.clear();continue
        strip.append(n)
        if len(strip)>=3 and len(set(strip[-3:]))==3:rows.extend(strip[-3:] if len(strip)%2 else strip[-3:][::-1])
    idx,order=np.unique(rows,return_inverse=True)
    xyz=v[idx]
    if i==527:xyz=((xyz*[-1,1,-1])@hand[:,:3].T+hand[:,3])*[-1,1,-1]
    print(name,xyz.min(0),xyz.max(0),len(rows)//3)
    java+=['    static final PhalanxField '+name+'=new PhalanxField(new float[]{']
    for row in np.hstack((xyz,uv[idx])):
        java+=['        '+','.join(f'{x:.6f}f'for x in row)+',']
    java+=['    },new int[]{']
    for j in range(0,len(order),24):java+=['        '+','.join(map(str,order[j:j+24]))+',']
    java+=['    });']
# Rotate the same 527 vertices with the live recoil mount. The idle anchor
# is the raised start of C0E8. Mounted coordinates are already right-handed.
fire=gzip.decompress((dir/(profile['tracks']['fire']+'.pose.gz')).read_bytes())
motion=np.frombuffer(fire,'>f4',offset=8).reshape(*struct.unpack_from('>ii',fire),3,4)[:,90]
sign=np.diag([-1,1,-1,1])
java+=['    static final PhalanxField[] RECOIL={']
for mat in motion:
    rel=sign@np.vstack((mat,[0,0,0,1]))@np.linalg.inv(np.vstack((hand,[0,0,0,1])))@sign
    java+=['        SMALL.follow('+','.join(f'{n:.7f}f'for n in rel[:3].ravel())+'),']
java+=['    };','}']
Path('src/main/java/com/atlanticpho/destiny2mod/enemy/cabal/PhalanxSurfaces.java').write_text('\n'.join(java)+'\n')
# Two scrolling masks in the lower half of the same atlas. Retain HLSL
# distortion, green base, red product and emission constants. MC clock and LDR.
def sample(im,u,v,ch):
    return map_coordinates(im[:,:,ch],[(v%1)*len(im),(u%1)*im.shape[1]],order=1,mode='grid-wrap')
for j,tag in enumerate(['80E14A1C','80E14A1A']):
    pix=mats[tag]['Pixel'];cb=np.array(pix['cbuffer'])
    noise,mask=[np.array(picture(s),float)/255 for s in pix['textures'][:2]]
    Y,X=(np.indices((256,256))+.5)/256
    for frame in range(4):
        t0=frame/4
        a=X+cb[4,0]*(sample(noise,X+t0,Y,0)-cb[5,0])
        b0=Y+cb[4,0]*(sample(noise,X+t0,Y,1)-cb[5,1])
        green=sample(mask,a,b0,1)
        prod=sample(mask,a*4,b0*4,0)*sample(mask,a+t0,b0,0)*sample(mask,a,b0-t0,0)
        mix=np.clip(green+2*prod,0,1)
        rgba=cb[21,:3]*green[:,:,None]+cb[31,:3]*mix[:,:,None]
        sheet.paste(Image.fromarray(np.clip(rgba*192,0,255).astype('u1')),(frame*256,512+256*j))
from compile_pod_effects import append_pod
append_pod(sheet,Path(sys.argv[1]).with_name('cabal-native-combat-20261224')/'pod',out,len(cells))
sheet.save(tex/'shots.png')
