"""Rebuild release sockets from preflight meshes and the unmodified attack palettes. Run from repo root."""
from pathlib import Path
import sys,numpy as np,gzip,json
d,ca,capture=map(Path,sys.argv[1:4])
from scipy.spatial.transform import Rotation
import struct
def socket(name,g,bone,local):
 family,key=('brig',name.split('_')[0]) if name.endswith('brig') else ('turret',name.split('_')[0]) if name.endswith('turret') else ('eye',name.split('_')[0])
 folder=ca/(family+'_j4')
 if g=='launcher':return bone,local
 large=key in ('exile','factory') and family=='brig'
 unit='80E122AD' if large else '80E12366'
 mount='80E122A9' if large else '80E12364'
 tag,offset,h={
  'probe_L':(unit,29248,'60FECDD4'),'probe_R':(unit,29200,'60FECDD4'),
  'muzzle':(mount,2528,'746FFE9C'),'bore':(mount,2736,'D3BF589B'),
  'barrel':('80CB8569' if key=='tripod' else '80CCCED7',27744,'60FECDD4'),
  'lens':(*dict(servitor=('80E1D1D9',31184),barrier=('80E1D1D9',31184),prime=('80E13543',31216),exile=('80E12953',29120)).get(key,('',0)),'60FECDD4')
 }[g]
 buf=next((p/(tag+'.bin')).read_bytes() for p in [folder/'raw',capture/'current/raw'] if (p/(tag+'.bin')).exists())
 *delta,scale,_,parent,hash32=struct.unpack_from('<4fIII',buf,offset+16)
 assert f'{hash32:08X}'==h and abs(scale-1)<1e-4
 pose=read(folder/key/'binding.json')['schema']['bind'][parent]
 x,y,z=Rotation.from_quat(pose[:4]).apply(delta)+pose[4:7]
 dy=(.25*(2.5 if large else 1) if family=='brig' else (13.83 if key=='tripod' else .624*2.15) if family=='turret' else 0)/16
 anchor=np.array([y,z+dy,-x])
 print(name,g,tag,offset,h,parent,np.round(anchor,3),'rim delta',round(np.linalg.norm(anchor-local),3))
 return parent,anchor
read=lambda p:json.loads(p.read_bytes())
a=lambda k:read(d/('assets/fallen/'+k+'.json'))
ar=lambda x:np.load(d/x,allow_pickle=False)
base=Path('src/main/resources/assets/destiny2mod/enemy/company')
catalog=read(base/'catalog.json')
def sample(k):
 b=a(k);m=ar(b['mesh'])
 name=k.split('/')[-1];name=('barrier_servitor' if k.startswith('barrier') else name if name in ['servitor','brig'] else name+'_'+dict(eye='servitor',brig='brig',turret='turret')[k.split('/')[0]])
 cfg=catalog[name]
 for i,g in enumerate(b['groupSources']['groups']):
  if not g['used'] or g['name'] not in ('muzzle','lens','barrel','bore','probe_L','probe_R','launcher'):continue
  if g['name']=='launcher' and name not in ('factory_brig','exile_brig'):continue
  p=m['vertices'][m['owner'][m['element']]==i,:,:3].reshape(-1,3)/16
  bone=g['match']['index']
  file=base/(cfg['tracks']['attack']+'.pose.gz')
  data=gzip.decompress(file.read_bytes())
  tr=np.frombuffer(data,dtype='>f4',offset=8).reshape(*np.frombuffer(data,dtype='>i4',count=2),3,4)
  yield name,bone,p,tr,g["name"]
keys='eye/servitor eye/exile eye/prime barrier-servitor/base brig/brig brig/exile brig/factory turret/tripod turret/rotary'.split()
ports={}
for k in keys:
 for name,bone,p,tr,g in sample(k):
  axis,end={'launcher':(1,1),'muzzle':(0,-1),'bore':(1,1),'lens':(2,-1),'probe_L':(2,-1),'probe_R':(2,-1),'barrel':(2,-1)}[g]
  sc=2.5 if name in ('exile_brig','factory_brig') else 1
  ring=p[p[:,axis]*end>(p[:,axis]*end).max()-.045*sc]
  local=(ring.max(0)+ring.min(0))/2
  if g=='lens':local[0]=0
  origin=catalog[name]['origin']
  bone,local=socket(name,g,bone,local)
  anchor=tr[0,bone]@np.r_[local,1.]
  suffix={'launcher':'_RACK','muzzle':'','barrel':'','lens':'','bore':'_TOP','probe_L':'_LEFT','probe_R':'_RIGHT'}[g]
  key=name.upper()+suffix
  assert key not in ports and np.isfinite(anchor).all() and np.isfinite(tr).all()
  ports[key]=dict(bone=bone,local=local.tolist(),release=anchor.tolist(),origin=origin)
assert len(ports)==20
defs=''
origins={}
for k,v in ports.items():
  args=str(v['bone'])+','+','.join(f"{x:.6f}f" for x in [*v['local'],*v['release'],v['origin']])
  target=origins.setdefault(args,k)
  value='new Socket('+args+')' if target==k else target
  defs+='    private static final Socket '+k+'='+value+';\n'
path=Path('src/main/java/com/atlanticpho/destiny2mod/enemy/fallen/CompanySockets.java')
path.write_text("""package com.atlanticpho.destiny2mod.enemy.fallen;

// Source mounts at attack sample zero. RACK uses the converted launcher rim (MC adapter).
public final class CompanySockets {
    private CompanySockets(){}
    public record Socket(int bone,float x,float y,float z,float rx,float ry,float rz,float origin){}
"""+defs+"""    public static Socket port(FallenUnitEntity.Kind kind,CaptainRound shot){
        boolean top=shot==CaptainRound.BRIG_SHELL||shot==CaptainRound.LARGE_SHELL;
        boolean lower=shot==CaptainRound.BRIG||shot==CaptainRound.LARGE_BRIG;
        boolean right=shot==CaptainRound.BRIG_RIGHT||shot==CaptainRound.LARGE_RIGHT;
        return switch(kind){
            case SERVITOR -> SERVITOR;
            case EXILE_SERVITOR -> EXILE_SERVITOR;
            case PRIME_SERVITOR -> PRIME_SERVITOR;
            case BARRIER_SERVITOR -> BARRIER_SERVITOR;
            case BRIG -> top?BRIG_TOP:lower?BRIG_LEFT:right?BRIG_RIGHT:BRIG;
            case EXILE_BRIG -> shot==CaptainRound.LARGE_RACK?EXILE_BRIG_RACK:top?EXILE_BRIG_TOP:lower?EXILE_BRIG_LEFT:right?EXILE_BRIG_RIGHT:EXILE_BRIG;
            case FACTORY_BRIG -> shot==CaptainRound.LARGE_RACK?FACTORY_BRIG_RACK:top?FACTORY_BRIG_TOP:lower?FACTORY_BRIG_LEFT:right?FACTORY_BRIG_RIGHT:FACTORY_BRIG;
            case TRIPOD_TURRET -> TRIPOD_TURRET;
            case ROTARY_TURRET -> ROTARY_TURRET;
            default -> null;
        };
    }
}
""",encoding='utf8',newline='\n')