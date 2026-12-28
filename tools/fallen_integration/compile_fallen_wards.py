from pathlib import Path
import json,sys,hashlib
import numpy as np
from PIL import Image
sys.path.insert(0,'tools/weapon_pipeline')
from particle_curves import Machine
y=Path(sys.argv[1])
materials={m['material']:m['stages'] for sub in ('element','bubble','mats','responses','tether') for m in json.loads((y/sub/'materials/materials.json').read_bytes())}
def sat(x):return np.clip(x,0,1)
def registers(key,seconds=0,hit=0,life=1,respawn=1,size=.4,phase=1,role='Pixel',detail=0):
    # 245298. Named channel bytes are big endian in TFX, little endian in components.
    inputs={'BE537B5B':detail,'1612D7AF':hit,'5CB28C53':respawn,'DDB0F48B':life,
        'AD512BFA':0,'270E8F60':1,'8D0CD086':size,'2506462C':phase}
    m=materials[key][role]
    buf=np.asarray(m['cbuffer'],float).copy()
    const=np.asarray(m['tfx_constants'],float)
    stream=iter(m['bytecode'])
    tmp={};stack=[]
    def pop():return stack.pop()
    def vec(x):return np.full(4,x,dtype=float)
    for op in stream:
        if op in (91,88,86):next(stream);continue
        if op==77:next(stream);next(stream);continue
        if op in (74,75):
            tag=(next(stream),next(stream))
            x=vec({(1,0):seconds,(1,1):seconds,(1,7):1,(3,0):1}[tag])
        elif op==93:x=vec({10:1,25:1,26:1,35:1,37:0,41:1000}[next(stream)])
        elif op==92:x=vec(inputs[bytes(next(stream)for i in range(4)).hex().upper()])
        elif op==66:x=const[next(stream)]
        elif op==81:x=buf[next(stream)]
        elif op==82:
            buf[next(stream)]=pop()
            continue
        elif op==84:x=tmp[next(stream)]
        elif op==85:
            tmp[next(stream)]=pop()
            continue
        elif op==41:
            arg=next(stream)
            x=pop()[[(arg>>n)&3 for n in (6,4,2,0)]]
        elif op==42:x=sat(pop())
        elif op==40:x=vec(pop()[0])
        elif op==29:x=pop()%1
        elif op==32:x=-pop()
        elif op==34:x=np.cos(pop()*2*np.pi)
        elif op in (67,69,70,71,72):
            i=next(stream);c=const[i:];v=pop()
            if op==67:x=c[0]+v*(c[1]-c[0])
            if op==69:x=Machine._spline_lanes(c[:4],c[4],v)
            if op==70:x=Machine._spline8(c,v)
            if op==71:
                fallback=pop()
                x=Machine._spline8(c,v) if v[0]>=c[8,0] else fallback
            if op==72:
                span=np.r_[c[5,1:],1]-c[5]
                x=c[0]+c[1:5]@sat(np.divide(v-c[5],span,out=(v>=c[5]).astype(float),where=np.abs(span)>.0001))
        elif op in (19,21):
            c,b,a=pop(),pop(),pop()
            x=b+(a-b)*c if op==19 else a*b+c
        else:
            b,a=pop(),pop()
            if op==4:
                # Unused zero lanes may be 0/0 before a scalar splat.
                with np.errstate(divide='ignore',invalid='ignore'):x=a/b
            elif op in (1,2,3,9):x={1:np.add,2:np.subtract,3:np.multiply,4:np.divide,9:np.maximum}[op](a,b)
            elif op in (12,13,14):x=np.r_[a[:op-11],b[:15-op]]
            elif op==15:x=(b[0]*a+b[1])*a*a+b[2]*a+b[3]
            else:raise ValueError(op)
        stack.append(x)
    assert not stack and np.isfinite(buf).all()
    return buf

def cook():
    assets=Path('src/main/resources/assets/destiny2mod')
    atlas=np.zeros((1024,1024,4),'uint8')
    atlas[:,:,3]=255
    def image(tag,size):
        p=next((y/'textures').glob(tag+'_*.png'))
        with Image.open(p) as im:
            return np.asarray(im.convert('RGB').resize(size,Image.Resampling.LANCZOS))
    def raw(k):
        p=y/'current/raw'/f'{k}.bin'
        meta=json.loads(p.with_suffix('.json').read_bytes())
        data=p.read_bytes()
        assert meta['source_version'].startswith('245298.') and hashlib.sha256(data).hexdigest()==meta['sha256'].lower()
        return data
    # Arc PS t0 is a BC4 64^3 volume. Its top mip is 64 contiguous 2 KiB planes.
    hdr,vol=raw('80D8A178'),raw('80D8A179')
    volume=materials['80E1DFF5']['Pixel']['textures'][0]
    assert hdr[4]==80 and hashlib.sha256(hdr+vol).hexdigest()==volume['source_sha256']
    for i in range(64):
        x=512+(i%8)*64;v=i//8*64
        plane=Image.frombytes('L',(64,64),vol[i*2048:(i+1)*2048],'bcn',(4,'BC4'))
        atlas[v:v+64,x:x+64,:3]=np.asarray(plane)[:,:,None]
    # Volume fetches only R. G holds the three 80E1D221 inputs. B holds
    # animated coverage of 80D8A2E9, including the source mesh's strip UVs.
    for j,k in enumerate(('80D89FD7','80D89F54','80D8A384')):
        atlas[j*128:j*128+128,512:,1]=image(k,(512,128))[:,:,0]
    def coverage():
        from scipy.ndimage import map_coordinates
        mesh=raw('80D8A2E8')
        verts=np.frombuffer(raw('80D8A2E4'),'<f4').reshape(-1,8)
        tris=np.frombuffer(raw('80D8A2E7'),'<u2').reshape(-1,3)
        assert verts.shape==(486,8) and tris.shape==(640,3) and tris.max()==485
        scale=np.frombuffer(mesh,'<f4',4,112)
        uv=verts[:,3:5]*scale[:2]+scale[2:]
        # Three emitters use the same spiral, with a quarter turn in 907AA/C2.
        # Store angular coverage, so the contact follows a world direction
        # instead of projecting the same crescent onto every camera-facing quad.
        size=384
        def project(position):
            x,y,z=position.T
            theta=np.arctan2(y,z)/(2*np.pi)+.5
            phi=np.arccos(np.clip(x/np.linalg.norm(position,axis=1),-1,1))/np.pi
            fragments=[]
            for ids in tris:
                angle=theta[ids]
                if np.ptp(angle)>.5:angle=np.where(angle<.5,angle+1,angle)
                xy=np.column_stack((angle,phi[ids]))*size-.5
                a,b,c=xy
                e=np.array([b-a,c-a])
                if abs(np.linalg.det(e))<1e-5:continue
                x0,y0=np.ceil(xy.min(0)).astype(int)
                x1,y1=np.floor(xy.max(0)).astype(int)
                iy,ix=np.mgrid[y0:y1+1,x0:x1+1]
                st=(np.stack((ix,iy),axis=-1)-a)@np.linalg.inv(e)
                mask=(st.min(-1)>=0)&(st.sum(-1)<=1)
                st=st[mask]
                coords=np.column_stack((1-st.sum(-1),st))@uv[ids]
                fragments.append(np.column_stack((iy[mask]*size+ix[mask]%size,coords)))
            idx,u,v=np.concatenate(fragments).T
            return idx.astype(int),u,v
        p=verts[:,:3]
        turned=p[:,[2,1,0]]*[1,1,-1]
        layers=[project(p),project(turned),project(turned*[1,-1,-1])]
        ramp=image('80D8A2FC',(256,16))[:,:,0].astype(float)/255
        grain=image('80D8A39D',(512,512))[:,:,0].astype(float)/255
        for n,age in enumerate(np.linspace(0,1,16)):
            acc=np.zeros(size*size)
            for j,(idx,u,v) in enumerate(layers):
                # 80D90797/AD/C3 output lanes 0 and 1 -> VS o3/o4.
                # Use representative offsets of each layer's random UV inputs.
                band=map_coordinates(ramp,[v*15,(u-.7*age)*255],order=1,mode='constant')
                tex=map_coordinates(grain,[(v*.2+.25*j)*512,(u*2+.33*j-.1*age)*512],order=1,mode='grid-wrap')
                acc+=np.bincount(idx,weights=band**2.2*tex,minlength=size*size)
            frame=acc.reshape(128,3,128,3).mean(axis=(1,3))
            x,z=512+(n%4)*128,n//4*128
            atlas[z:z+128,x:x+128,2]=np.rint(sat(frame)*255)
    coverage()
    sources=['80E135AA','8108947D','80D8A475','80D8A43B','80A683D8','80D8A39F','80A683AB','80D8A42A','80D8A441','80D8A448','80D8A0B0']
    for tile,tag in enumerate(sources):
        x,v=((tile%2)*256,tile//2*256) if tile<4 else (tile%4*256,512+(tile-4)//4*256)
        atlas[v:v+256,x:x+256,:3]=image(tag,(256,256))
    # Compact tables for the vertex program. Source float curves are normalized
    # here and decoded before interpolating, never evaluated per fragment.
    lut=atlas[768:,768:,:3]
    lut[:16]=image('80C3A49B',(256,16))
    for i in range(256):
        x=i/255
        def row(j,*values):
            a=np.array(values)
            assert np.isfinite(a).all()
            lut[j,i,:len(a)]=np.rint(sat(a)*255)
        c=registers('80E1DFF5',life=x,hit=1)
        row(16,c[38,0],c[38,2]/8,c[35,0])
        row(17,c[41,0]/75,c[59,0]/7,c[37,0])
        c=registers('80E1DFF5',hit=x)
        row(18,(c[38,1]+4)/5,-c[38,3]/100,c[58,0])
        row(19,registers('80E1DFF5',hit=1,respawn=x)[58,0])
        c=registers('80E15BD3',phase=x)
        row(20,-c[12,0]/8,c[12,1]/8,c[19,0]/8)
        row(21,c[18,0]/20,(1-c[18,1])/20,c[23,0]/10)
        row(22,*registers('80E15BD3',seconds=x*1.25)[14,:3]*5)
        row(25,-c[19,1]/2)
    # Stage 4 response envelopes. The host replaces full emitters by one quad per
    # visible response, preserving time, normalized size, opacity and emission.
    sys.path.insert(0,'tools/destiny_skill_assets/latest')
    from solar_cpu_opcode_decoder import Machine as Particle,decode
    for index,(particle,lanes,seconds) in enumerate([
            ('80D9068F',(9,10,11),.17),('80D9091F',(16,17,18),.366),
            ('80E15BDB',(17,18,19),.50),('80D86642',(12,14,8),.8)]):
        program=decode(raw(raw(particle)[:4][::-1].hex().upper()))
        samples=[]
        for age in np.linspace(0,1,256):
            inst=Particle(program,{},123,host_scalars={0:0,1:0},transforms={0:[[0,0,0,0],[0,0,0,1]]})
            for bank in (1,2,5):
                for j in range(12):inst.banks[bank,j]=np.zeros(4)
            for stage in (7,0,1,6,2,3):inst.stage(stage)
            bank,lane=inst.program['descriptors'][0]
            inst.banks[bank,lane//4][lane%4]=age
            inst.stage(4)
            assert abs(inst.scalar(10)-seconds)<.001
            samples.append([inst.banks[1,j//4][j%4] for j in lanes])
        data=np.asarray(samples)
        assert np.all(np.isfinite(data)) and data.max(axis=0).min()>0
        lut[26+index]=np.rint(sat(data/data.max(axis=0))*255)
    # 80E1D221 is shared. Particle stage 5 supplies four distinct colour lanes.
    for column,cpu in enumerate(('80E12C38','80E1261A','80E12A69')):
        prog=decode(raw(cpu))
        assert prog['geometry_mode']==6
        for i in range(256):
            inst=Particle(prog,{'414428AF':1},123,host_scalars={0:1,1:0},transforms={0:[[0,0,0,0],[0,0,0,1]]})
            for bank in (1,2,5):
                for j in range(12):inst.banks[bank,j]=np.zeros(4)
            for stage in (7,0,1,6,2,3,4):inst.stage(stage)
            inst.banks[1,1][3]=i/255  # longitudinal coordinate of a ribbon vertex
            inst.stage(5)
            for j in (0,2,3):
                assert np.allclose(inst.banks[5,j],{0:[-.1,1,.2,0],2:[-.75,2,.5,-.5],3:[.5,2,0,-.5]}[j])
            for rowno,j in enumerate((3,4,5,6)):
                rgb=inst.banks[1,j][:3]
                assert np.isfinite(rgb).all()
                lut[30+column*6+rowno,i]=np.rint(sat(rgb)*255)
            power=[inst.banks[1,5][3]/32,inst.banks[1,7][0]/2,inst.banks[1,7][1]]
            lut[34+column*6,i]=np.rint(sat(power)*255)
            lut[35+column*6,i,0]=round(sat(inst.banks[1,6][3]/5)*255)
    # The same curves drive all three health surfaces, but tint and UV differ.
    for j,(tag,base) in enumerate([('80E1DFF5',37),('80E1DFF3',33),('80E1DFF6',30)]):
        c=registers(tag,hit=1)
        lut[23,j]=np.rint(c[base+3,:3]*255)
        lut[24,j]=np.rint(c[base+6,:3]*255)
        assert np.allclose(c[base+1],registers('80E1DFF5',hit=1)[38])
    for i,tag in enumerate(['80D8A39D','80D8A2FC','80D8A177','80D8A452','80D89FD7','80D8A3A7','80D8A435','80D8A41E','80D8A041','80A68322','80D8A384','80D89C4D']):
        x,v=i%4*64,64+i//4*64
        lut[v:v+64,x:x+64]=image(tag,(64,64))
    Image.fromarray(atlas).save(assets/'textures/fallen/wards.png')
    print('Wards 1024, 64 BC4 slices, three elemental rows, barrier, responses')
if __name__=='__main__':cook()
