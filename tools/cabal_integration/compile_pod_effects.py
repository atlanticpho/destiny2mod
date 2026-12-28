"""SK2999 drop event masks on the shared cabal atlas. MC sprite size, exposure
and placements are adaptations. Keep row ownership in compile_cabal_shots."""
from compile_drop_pod import image,raw,parts,dissolve_clock
from pathlib import Path
from PIL import Image
import json,numpy as np,io,struct
from scipy.ndimage import map_coordinates

def stage4(folder,tag):
    # Only lower exact SK2999 age programs. Do not feed these to the
    # 245298 decoder (bank read/write opcodes differ). Normalized ages
    # are MC samples; the color lanes are written to bank 1, vector 2.xyz.
    from particle_curves import Machine
    data=raw(folder if tag=='80C6AFCD' else folder.parent.with_name('cabal-native-combat-20261224-r2')/'pod',tag)
    def array(offset,stride):
        count,relative=struct.unpack_from('<Qq',data,offset)
        start=offset+24+relative
        assert struct.unpack_from('<I',data,start-16)[0]==count
        return data[start:start+count*stride]
    code=array(80,1)
    lens=struct.unpack_from('<8H',data,112)
    assert sum(lens)==len(code) and data[128:130]==b'\x01\x03'
    stage=code[sum(lens[:4]):sum(lens[:5])]
    c=np.frombuffer(array(96,16),'<f4').reshape(-1,4)
    result=[]
    for age in np.linspace(.02,.98,6):
        def cubic(n):return np.clip(np.polyval(c[n],age),0,1)
        def spline(n):return np.clip(Machine._spline_lanes(c[n:n+4],c[n+4],np.full(4,age))[0],0,1)
        if tag=='80C6AFCD':
            assert bytes.fromhex('3e010007232200340f0f23220035103f010201') in stage
            assert bytes.fromhex('34123e010007232200371323033f010404') in stage
            f=cubic(15)
            rgb=c[16,:3]*(1-f)+c[17,:3]*f
            gain=spline(19)
        elif tag=='80C23D84':
            assert bytes.fromhex('3e010007232200370423220035093f010201') in stage
            assert bytes.fromhex('34023e01000723220034030f232200033f010305') in stage
            f=spline(4)
            rgb=c[9,:3]*(1-f)+c[10,:3]*f
            gain=cubic(3)
        else:
            assert tag=='80C23D7D' and bytes.fromhex('3e010007232200370c233f010304') in stage
            rgb=np.array([1,.63,.25])
            gain=spline(12)
        result.append((rgb,float(gain)))
    return result

def append_pod(sheet,folder,out,cell):
    events=[]
    seq=raw(folder,'80FD36A4')
    assert [struct.unpack_from('<I',seq,n)[0] for n in [12384,12408,12432,9712]]==[0x80FD367A,0x80FD368B,0x80FD369F,0x80FD365F]
    def load(tag,offset=20):
        key='%08X'%struct.unpack_from('<I',raw(folder,tag),offset)[0]
        m=json.loads((folder/'raw'/(key+'.json')).read_bytes())
        _,k,fmt,w,h=next(tex for tex in m['tex']if tex[2]==80)
        # Pillow's legacy DDS reader accepts the BC4U header.
        header=struct.pack('<4s31I',b'DDS ',124,0x81007,h,w,0,0,1,*([0]*11),32,4,0x55344342,*([0]*5),4096,0,0,0,0)
        mask=Image.open(io.BytesIO(header+(folder/'raw'/(k+'.data')).read_bytes()))
        return mask,m
    def put(im,color):
        nonlocal cell
        assert cell<128
        a=np.asarray(im.resize((64,64),Image.Resampling.LANCZOS),float)/255
        tile=np.clip(a[:,:,None]*color,0,255).astype('u1')
        assert tile.max()>0
        sheet.paste(Image.fromarray(tile),(cell%16*64,cell//16*64))
        cell+=1
        return 511+cell
    def burst(index,delay,life,x,y,z,size,aspect=1,curve=(.8,1,.76,.49,.22,0)):
        events.append(dict(x=round(x,4),y=round(y,4),z=round(z,4),layer=dict(first=index,radii=size,aspect=aspect,
                        life=life,delay=delay,gain=curve)))
    dust,m=load('80FD367A')
    smoke,_=load('80FD368B')
    flash,_=load('80FD369F')
    spark,_=load('80FD365F')
    for i,(x,z) in enumerate([(-3,0),(3,0),(0,3),(0,-3)]):
        strip=dust.crop((0,(i%3)*256,512,(i%3+1)*256))
        if i%2:strip=strip.transpose(Image.Transpose.FLIP_LEFT_RIGHT)
        burst(put(strip,[140,114,89]),8,10,x,.38,z,[2.4],.5)
    for i,(x,z) in enumerate([(-2,2),(2,-2),(2,2),(-2,-2)]):
        a,b=[(0,0),(512,256),(0,512)][i%3]
        burst(put(smoke.crop((a,b,a+512,b+512)),[82,76,70]),8,18,x,1,z,[2.1])
        burst(put(flash.crop((a,b,a+512,b+512)),[255,149,68]),8,2.5,x,.75,z,[2.6])
    spot=put(spark,[255,208,128])
    for i in range(6):
        burst(spot,8,4,3.6*np.cos(i*np.pi/3),.5,3.6*np.sin(i*np.pi/3),[.35])
    # 80FDA6B9, t3 distortion into BC4 t2. Bake a short animated sequence.
    flame,m=load('80FDA6BC')
    noise=np.asarray(image(folder,m['tex'][3]),float)/255
    y,x=(np.indices((64,64))+.5)/64
    start=512+cell
    for i in range(10):
        u,v=(map_coordinates(noise[:,:,j],[(y+i*.031)*512,x*512],order=1,mode='grid-wrap') for j in range(2))
        px=map_coordinates(np.asarray(flame),[(y+.2*v-.1)*256,(x+.2*u-.1)*256],order=1,mode='grid-wrap')
        put(Image.fromarray(px),[255,163,84])
    seq=raw(folder,'80FDA7B4')
    vertices=list(parts(folder.parent.parent/'cabal-native-combat-20261223-r2/pod'))[2][2]
    bands=np.array([r['Y'] for r in json.loads((folder/'colors.json').read_bytes())])
    gate=round(20*dissolve_clock(folder))
    # Six direct references in each group. The indirect slot is not a
    # material reference. 80FEA180 uses the same t0 as 80FEA18F.
    tasks=[('80FEA1B8',[255,160,63],.3,7),('80FDB77A',[91,63,36],.39,5),None,
           ('80FEA19D',[255,193,99],.47,7),('80FEA1B4',[255,157,57],.53,4),
           ('80FEA1A8',[108,93,85],.78,16),('80FEA1A1',[255,116,51],.16,11)]
    cells={}
    # Two animated color strips; do not cross the decal reservations.
    assert cell==98
    supplement=folder.parent.with_name('cabal-native-combat-20261224-r2')/'pod'
    assert struct.unpack_from('<I',raw(folder,'80FEA1A1'),20)[0]==0x80FEA180
    assert struct.unpack_from('<I',raw(supplement,'80FEA180'),2372)[0]==0x80C70C86
    dynamic={}
    for j,program in [(0,'80C23D7D'),(1,'80C6AFCD'),(4,'80C23D84')]:
        assert struct.unpack_from('<I',raw(folder,tasks[j][0]))[0]==int(program,16)
        dynamic[j]=stage4(folder,program)
    for i,band in enumerate(sorted(set(bands))):
        delay=struct.unpack_from('<f',seq,26320+400*i+28)[0]
        y=float(vertices[bands==band,2].mean()-vertices[:,2].min())
        for j in range(2):
            a=i*2.4+j*np.pi
            burst(start,gate+round(delay*20),13,2.3*np.cos(a),y,2.3*np.sin(a),[1.65]*10,1,(0,.72,1,.66,.3,0))
        for j,task in enumerate(tasks):
            addr=38208+i*4368+j*624
            owner=struct.unpack_from('<I',seq,addr)[0]
            if task is None:
                assert owner==0xFFFFFFFF
                continue
            tag,color,size,life=task
            assert owner==int(tag,16)
            assert struct.unpack_from('<I',seq,addr-348)[0]==0x80806CC6
            if j not in cells:
                im,_=load('80FEA1B8' if j==6 else tag)
                if j in (1,4):
                    if j==4:
                        assert cell<=108
                        cell=112
                    cells[j]=512+cell
                    for rgb,_ in dynamic[j]:put(im,rgb*max(color))
                else:cells[j]=put(im,color)
            a=i*2.4+j*2.39996
            # One representative sprite per direct node, with bounded
            # radial drift. MC velocity, gravity, exposure and scale.
            x,z=np.cos(a),np.sin(a)
            burst(cells[j],gate+round(delay*20),life,x*2.1,y,z*2.1,[size],.25 if j==3 else 1,
                  (.5,1,.79,.53,.23,0))
            if j in dynamic:
                layer=events[-1]['layer']
                layer['gain']=[round(value,5) for _,value in dynamic[j]]
                if j in (1,4):layer['radii']*=6
            events[-1].update(vx=round(.079*x,4),vz=round(.079*z,4),vy=.12 if j in (0,6) else .044,
                              gravity=.01 if j in (0,6) else 0)
    # 6E51 receivers. Bake at normal incidence (no parallax offset), no scene
    # depth readback. Size/lifetime/fade interpretation is MC policy.
    marks=[]
    for slot,owner,at,expected in [(124,'80FD3651',2536,'80FD3650'),(126,'80FD36A4',9080,'80FD3652')]:
        task=raw(folder,owner)
        assert struct.unpack_from('<I',task,at-4)[0]==0x80806E51
        tag='%08X'%struct.unpack_from('<I',task,at+56)[0]
        assert tag==expected and cell<=slot
        obj=raw(folder,tag)
        life,side,fade=[struct.unpack_from('<f',obj,n)[0] for n in (40,80,88)]
        mask,m=load(tag,4)
        alpha=mask.resize((128,128),Image.Resampling.LANCZOS)
        if m['ps']=='815B8EA6':
            srgb=round(255*(1.055*m['vals'][0]**(1/2.4)-.055))
            rgb=Image.new('RGB',alpha.size,(srgb,)*3)
            alpha=alpha.point(lambda a:a*m['vals'][4])
        else:
            assert m['ps']=='80FDB289'
            # PS lines 92..123: t2 height, t3 sRGB albedo + opacity,
            # t4 packed normals. Preserve straight alpha for MC blending.
            slot_id,k,fmt,w,h=m['tex'][1]
            assert (slot_id,fmt)==(3,99)
            hdr=struct.pack('<4s36I',b'DDS ',124,0x81007,h,w,0,0,1,*([0]*11),32,4,0x30315844,*([0]*5),4096,0,0,0,0,98,3,0,1,0)
            rgba=Image.open(io.BytesIO(hdr+(folder/'raw'/(k+'.data')).read_bytes())).convert('RGBA')
            rgba=rgba.resize(alpha.size,Image.Resampling.LANCZOS)
            alpha=rgba.getchannel('A')
            rgb=rgba.convert('RGB')
        rgb.putalpha(alpha)
        sheet.paste(rgb,((slot%16)*64,(slot//16-1)*64))
        marks.append(dict(cell=slot-16,side=side,life=life*20,fade=fade*20,
                     delay=8+round(20*struct.unpack_from('<f',task,at+28)[0])))
    (out/'drop_marks.json').write_text(json.dumps(marks,separators=(',',':')),encoding='utf8')
    (out/'drop_effects.json').write_text(json.dumps(events,separators=(',',':')),encoding='utf8')

if __name__=='__main__':
    import sys
    out=Path('src/main/resources/assets/destiny2mod/cabal')
    file=out.parent/'textures/cabal/shots.png'
    sheet=Image.open(file).convert('RGBA')
    index=max(layer['first']-512 for row in json.loads((out/'shots.json').read_bytes())
              for layer in row['muzzle']+row['contacts']+row['impact']+[row['head'],row['trail']] if layer)+1
    append_pod(sheet,Path(sys.argv[1])/'pod',out,index)
    sheet.save(file)
