"""Reconstruct animated emission atlases from source UV effect surfaces.

These are authored approximations, not extracted Destiny shader animations.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json
import sys
import numpy as np
from PIL import Image, ImageDraw

R=_project_path(Path(__file__)).resolve().parents[1]
out=_project_path(R/'src/main/resources/assets/destiny2mod/class_weapons')
playable='--playable' in sys.argv
if playable:out=_project_path(R/'src/main/resources/assets/destiny2_gunpack/textures/gun/uv')
prefix='destiny2_gunpack:textures/gun/uv/' if playable else 'destiny2mod:class_weapons/'
fx=out/'fx';fx.mkdir(exist_ok=True)
def raster_heat(polygon,world,target,lifetime=None):
    # Evaluate the edge fade in model space so UV island seams do not turn cold.
    for j in range(1,len(polygon)-1):
        ids=[0,j,j+1];p=np.array([polygon[i] for i in ids]);q=np.array([world[i] for i in ids])
        lo=np.maximum(0,np.floor(p.min(0)).astype(int));hi=np.minimum(np.array(target.shape[::-1])-1,np.ceil(p.max(0)).astype(int))
        if (hi<lo).any():continue
        yy,xx=np.mgrid[lo[1]:hi[1]+1,lo[0]:hi[0]+1];xx=xx+.5;yy=yy+.5
        a,b,c=p;den=(b[1]-c[1])*(a[0]-c[0])+(c[0]-b[0])*(a[1]-c[1])
        if abs(den)<1e-8:continue
        u=((b[1]-c[1])*(xx-c[0])+(c[0]-b[0])*(yy-c[1]))/den
        v=((c[1]-a[1])*(xx-c[0])+(a[0]-c[0])*(yy-c[1]))/den;t=1-u-v
        inside=(u>=0)&(v>=0)&(t>=0)
        gy=u*q[0,1]+v*q[1,1]+t*q[2,1];gz=u*q[0,2]+v*q[1,2]+t*q[2,2]
        def smooth(distance,margin,width):
            f=np.clip((distance-margin)/width,0,1);return f*f*(3-2*f)
        strength=smooth(np.minimum(gy-.087,.153-gy),.0025,.0025)*smooth(np.minimum(gz-.127,.446-gz),.003,.004)*inside
        region=target[lo[1]:hi[1]+1,lo[0]:hi[0]+1];np.maximum(region,strength,out=region)
        if lifetime is not None:
            # Conductive cooling from both side edges: 16 ticks at the rim, 60 centrally.
            centre=np.clip(1-np.abs(gy-.120)/.033,0,1)
            duration=(16+44*centre**.65)*inside
            region=lifetime[lo[1]:hi[1]+1,lo[0]:hi[0]+1];np.maximum(region,duration,out=region)
for name in (('sunshot',) if playable else ('sunshot','riskrunner')):
    folder=_project_path(R/'art/class_weapons'/name)
    if playable:folder=_project_path(Path('E:/命运2模型素材/sunshot/raw'))
    emission=np.asarray(Image.open(folder/f'{name}_emissive.png').convert('RGB'),dtype=float)/255
    opacity=np.asarray(Image.open(folder/f'{name}_color.png').getchannel('A'),dtype=float)/255
    h,w=opacity.shape
    y,x=np.mgrid[:h,:w]/np.array([h,w])[:,None,None]
    shell=Image.new('L',(w,h));paint=ImageDraw.Draw(shell)
    barrel=Image.new('L',(w,h));barrel_draw=ImageDraw.Draw(barrel)
    heat=Image.new('L',(w,h));heat_draw=ImageDraw.Draw(heat)
    heat_values=np.zeros((h,w),dtype=float)
    heat_lifetime=np.zeros((h,w),dtype=float)
    if name=='sunshot':
        report=json.loads((folder/('sunshot_source_materials.json' if playable else 'source_material_report.json')).read_text(encoding='utf-8-sig'))
        parts={p['object' if playable else 'part'] for p in report if p['source_material'] in {'80CF6E3B','80D033CC','80D033D0','80D09813'}}
        uv=[];positions=[];active=False;part=""
        for line in (folder/f'{name}.obj').read_text().splitlines():
            fields=line.split()
            if not fields:continue
            if fields[0]=='o':part=fields[1];active=part in parts
            elif fields[0]=='v':positions.append(list(map(float,fields[1:4])))
            elif fields[0]=='vt':uv.append((float(fields[1])*w,(1-float(fields[2]))*h))
            elif fields[0]=='f':
                polygon=[uv[int(token.split('/')[1])-1] for token in fields[1:]]
                if active:
                    paint.polygon(polygon,fill=255)
                    if part=='80CF6E63_Group0_Index6_1_MainGeom0':
                        barrel_draw.polygon(polygon,fill=255)
                        raster_heat(polygon,[positions[int(token.split('/')[0])-1] for token in fields[1:]],heat_values,heat_lifetime)
        assert shell.getbbox(), 'Missing source combustion shells'
    mask=np.asarray(shell,dtype=float)/255
    barrel_mask=np.asarray(barrel,dtype=float)/255
    heat_mask=heat_values  # Broad barrel surface with a model-space cold rim.
    if name=='sunshot':Image.fromarray(np.uint8(heat_mask*255),'L').save(fx/'sunshot_heat_mask.png')
    def hot_barrel(age):
        strength=np.maximum(0,1-age/np.maximum(1,heat_lifetime))**1.5
        return (heat_mask*strength)[:,:,None]*np.array([.85,.035,.004])
    frames=[]
    for frame in range(12):
        phase=frame/12
        if name=='sunshot':
            wave=np.sin(x*113+y*157-phase*17)+np.sin(x*241-y*97+phase*29)
            intensity=np.clip((wave+.5)/2,0,1)*np.maximum(0,mask-barrel_mask)*(1-phase)**1.4
            # Cylinder stays unchanged; long barrel shell only flares at discharge.
            intensity+=barrel_mask*np.clip(.55+np.sin(x*13+y*19-frame*3)*.45,0,1)*max(0,1-frame/2)
            rgb=np.stack([intensity,intensity**2*.47,intensity**4*.09],axis=-1)
            rgb+=emission*opacity[:,:,None]*.2
            rgb+=hot_barrel(frame)
        else:
            level=emission.max(axis=-1)*opacity
            sweep=np.maximum(0,np.sin(x*41+y*29-phase*25))**10
            pulse=(.28+.72*(1-phase)**2)
            rgb=level[:,:,None]*np.array([.18,.65,1.0])*(pulse+sweep[:,:,None]*.75)
        image=Image.fromarray(np.uint8(np.clip(rgb,0,1)*255),'RGB')
        file=f'{name}_fire_{frame:02}.png';image.save(fx/file)
        frames.append(prefix+'fx/'+file)
    idle=emission*opacity[:,:,None]*(.18 if name=='riskrunner' else .3)
    Image.fromarray(np.uint8(np.clip(idle,0,1)*255),'RGB').save(fx/f'{name}_idle.png')
    root={'translucent':True,'fire_ticks':12,
          'idle':{'emission':prefix+f'fx/{name}_idle.png'},
          'firing':{'frame_ticks':1,'loop':False,'emission':frames},
          'powered':{'frame_ticks':1,'loop':True,'emission':frames[:6]}}
    if name=='sunshot':
        cooling=[]
        for frame in range(24):
            file=f'{name}_cool_{frame:02}.png'
            rgb=hot_barrel(12+frame*2)+idle
            Image.fromarray(np.uint8(np.clip(rgb,0,1)*255),'RGB').save(fx/file)
            cooling.append(prefix+'fx/'+file)
        root['cooling_ticks']=48
        root['cooling']={'frame_ticks':2,'loop':False,'emission':cooling}
    (out/(f'{name}.surface.json' if playable else f'{name}_color.surface.json')).write_text(json.dumps(root,indent=2))
    if playable:
        # Combustion shells must not become opaque grey plates at rest.
        base=np.array(Image.open(folder/f'{name}_color.png').convert('RGBA'))
        base[:,:,3]=np.minimum(base[:,:,3],np.uint8((1-mask)*255))
        Image.fromarray(base,'RGBA').save(out/f'{name}.png')
        print(name,'playable 2048 source UV emission and cooling frames',len(frames))
        continue
    values=json.loads((out/f'{name}.json').read_text())['vertices']
    xyz=np.array(values).reshape(-1,8)[:,:3];tip=xyz[xyz[:,2]<xyz[:,2].min()+.012]
    print(name,'muzzle',tip.mean(axis=0).tolist(),'frames',len(frames))
Image.new('RGB',(1,1),'white').save(fx/'white.png')
