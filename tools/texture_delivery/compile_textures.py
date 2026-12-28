"""Compile the measured material tiers. Run from the project root. Never rewrites authoring files."""
import concurrent.futures, hashlib, io, json, os, struct, sys, zlib
from pathlib import Path
from PIL import Image
import ispc_texcomp as tex
ROOT=Path(__file__).resolve().parents[2]
S=ROOT/'src/main/resources'
T=ROOT/'src/optimized/resources'
recipe=json.loads(Path(__file__).with_name('recipe.json').read_text('utf8'))
origin=json.loads((ROOT/'docs/bundled-delivery-assets.json').read_text('utf8'))
profiles=[tex.BC7EncSettings.from_profile(n)for n in ('ultrafast','alpha_ultrafast')]
def sha(b):return hashlib.sha256(b).hexdigest()
def publish(name,b):
 p=T/name
 p.parent.mkdir(parents=True,exist_ok=True)
 tmp=p.with_name(p.name+'.new')
 tmp.write_bytes(b)
 os.replace(tmp,p)
 return sha(b)
def png(im):
 out=io.BytesIO();im.save(out,format='PNG',compress_level=6);return out.getvalue()
def header(w,h,fmt,levels):
 size=((w+3)//4)*((h+3)//4)*(8 if fmt==80 else 16)
 return b'DDS '+struct.pack('<36I',124,0x81007|(0x20000 if levels>1 else 0),h,w,size,0,levels,*([0]*11),32,4,0x30315844,*([0]*5),0x401008 if levels>1 else 4096,0,0,0,0,fmt,3,0,1,0)
def encode(im,fmt,alpha):
 w,h=im.size;x=(w+3)&~3;y=(h+3)&~3
 if w!=x or h!=y:
  a=Image.new(im.mode,(x,y));a.paste(im)
  if w<x:a.paste(im.crop((w-1,0,w,h)).resize((x-w,h),0),(w,0))
  if h<y:a.paste(a.crop((0,h-1,x,h)).resize((x,y-h),0),(0,h))
  im=a
 raw=im.tobytes()
 if fmt==80:out=tex.compress_blocks_bc4(tex.RGBASurface(raw,x,y,x))
 else:out=tex.compress_blocks_bc7(tex.RGBASurface(raw,x,y),profiles[alpha])
 assert len(out)==x*y//(2 if fmt==80 else 1)
 return out

def scale(im,role,wh):
 nearest=Image.Resampling.NEAREST
 if role in ('slots','multi'):return im.resize(wh,nearest)
 if im.mode=='RGBA':
  exact={'gstack':[3],'spec':[1,3],'material':[0]}.get(role,[])
  return Image.merge('RGBA',[p.resize(wh,nearest if i in exact else Image.Resampling.LANCZOS) for i,p in enumerate(im.split())])
 return im.resize(wh,Image.Resampling.LANCZOS)

def authored_tail(im):
 w,h=im.size
 level=max(0,(max(w,h)-1).bit_length()-7)
 target=im.resize((max(1,w>>level),max(1,h>>level)),Image.Resampling.BOX).convert('RGBA')
 return struct.pack('>III',w,h,level)+Image.merge('RGBA',[target.getchannel(c) for c in 'ARGB']).tobytes()
def work(n):
 p=recipe[n];kind=p['key'];fmt=p['bc']
 b=(S/n).read_bytes()
 meta={'source':sha(b)}
 name=n
 if kind=='ornament':
  row=origin[n]
  assert meta['source']==row['sha256']
  path=Path(row['source'])
  native=path.parent.parent/'encoded-textures'/(path.name.split('_')[0]+'.full.dds')
  b=native.read_bytes()
  assert b[:4]==b'DDS ' and struct.unpack_from('<4I',b,128)==(fmt,3,0,1)
  h,w=struct.unpack_from('<II',b,12)
  assert (w,h)==Image.open(S/n).size
  count=struct.unpack_from('<I',b,28)[0]
  assert 1<=count<=max(w,h).bit_length()
  assert len(b)==148+sum(((max(1,w>>i)+3)//4)*((max(1,h>>i)+3)//4)*(8 if fmt==72 else 16)for i in range(count))
  name=n[:-4]+'.dds';meta.update(levels=count,dxgi=fmt)
 else:
  im=Image.open(io.BytesIO(b));im.load()
  w,h=p['size'];meta.update(original=list(im.size),size=[w,h])
  out=scale(im,p['role'],(w,h)) if im.size!=(w,h) else im
  if 'pixel' in p:
   x,y=p['pixel'];sample=im.getpixel((x,y))
   assert all(v==sample for v in im.crop((x-4,y-4,x+5,y+5)).get_flattened_data())
   u,v=round(x*w/im.width),round(y*h/im.height)
   out.paste(sample,(max(0,u-1),max(0,v-1),min(w,u+2),min(h,v+2)))
  if 'neutral'in p:
   a=im.crop(tuple(p['neutral']));val=a.getpixel((0,0))
   assert all(v==val for v in a.get_flattened_data()) and w==h==4096
   out.paste(val,(4088,1016,4096,1028))
  if kind=='gun':
   tail=n.replace('gunpack/textures/','gunpack/weapon_body_mips/textures/')+'.bin'
   meta.update(tail=tail,tailSha=publish(tail,authored_tail(out)))
  if fmt:
   if fmt==80:assert out.mode=='L'
   elif out.mode!='RGBA':out=out.convert('RGBA')
   blocks=encode(out,fmt,fmt==98 and out.getextrema()[3]!=(255,255))
   if fmt==98:
    # CPU shader sampling supports the single-subset modes.
    assert all(x&127 and not x&15 for x in set(blocks[::16]))
   if 'neutral'in p and p['role']=='normal':
    assert val==(128,128,255,255)
    blocks=bytearray(blocks)
    for yy in range(1016,1028,4):
     for xx in range(4088,4096,4):
      pos=(yy//4*1024+xx//4)*16
      blocks[pos:pos+16]=bytes.fromhex('20c01ff0f7ffffffafaaaaaa00000000')
   b=header(w,h,fmt,1)+blocks
   name=n[:-4]+'.dds';meta.update(dxgi=fmt)
  else:b=png(out)
  if kind in ('shared','collection'):
   name=name.rsplit('/',1)[0]+'/'+sha(b)+Path(name).suffix
 meta.update(path=name,sha=publish(name,b),bytes=len(b))
 return n,meta
def compile_all():
 T.mkdir(exist_ok=True,parents=True)
 state=T.parent/'assets.json'
 manifest=json.loads(state.read_text('utf8'))if state.exists()else {}
 todo=[n for n in recipe if n not in manifest or not (T/manifest[n]['path']).exists() or sha((S/n).read_bytes())!=manifest[n]['source'] or manifest[n].get('policy')!=recipe[n]]
 def save():
  f=state.with_suffix('.next');f.write_text(json.dumps(manifest,sort_keys=True,indent=1),'utf8');os.replace(f,state)
 print('Compiling',len(todo),flush=True)
 with concurrent.futures.ProcessPoolExecutor(max_workers=6)as pool:
  tasks={pool.submit(work,n):n for n in todo}
  failed=[]
  for i,t in enumerate(concurrent.futures.as_completed(tasks)):
   try:n,r=t.result()
   except Exception as e:
    print('Failed',tasks[t],repr(e),flush=True);failed.append(tasks[t]);continue
   r['policy']=recipe[n];manifest[n]=r
   if i%100==0:save();print(i,flush=True)
  save()
  if failed:raise RuntimeError(len(failed))
 return manifest
if __name__=='__main__':
 compile_all()

