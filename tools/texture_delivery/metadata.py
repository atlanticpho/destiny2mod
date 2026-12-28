"""Derive runtime material, geometry, decal and logical resource identities."""
from compile_textures import ROOT,S,T,publish,sha,recipe
import json,struct,zlib,math
A='assets/destiny2mod/'
def loc(n):return n[len('assets/'):].replace('/',':',1)
def read(p):return json.loads(p.read_text('utf-8-sig'))
def compact(obj):return json.dumps(obj,ensure_ascii=False,separators=(',',':')).encode()
meta=read(T.parent/'assets.json')
assert set(meta)==set(recipe)
exclude=set(meta)
manifest={}
def emit(name,data):
 b=compact(data)
 manifest[name]=publish(name,b)
 exclude.add(name)
def reference(ref):
 n='assets/'+ref.replace(':','/')
 return loc(meta[n]['path']) if n in meta else ref
def decal(tile,ow,oh,w,h):
 if (ow,oh)==(w,h):return
 n='assets/'+tile['resource'].replace(':','/')
 b=zlib.decompress((S/n).read_bytes())
 tag,x,y,count=struct.unpack_from('>4I',b)
 assert (tag,x,y)==(0x44324431,ow,oh) and len(b)==16+29*count
 source={struct.unpack_from('>I',b,j)[0]:b[j+4:j+29] for j in range(16,len(b),29)}
 out=bytearray()
 for j in range(h):
  v=int((j+.5)*oh/h)
  for i in range(w):
   p=v*ow+int((i+.5)*ow/w)
   if p in source:out.extend(struct.pack('>I',j*w+i)+source[p])
 assert not count or out
 b=zlib.compress(struct.pack('>4I',tag,w,h,len(out)//29)+out,9)
 name='assets/destiny2_shared/decal_inputs/'+sha(b)+'.bin'
 manifest[name]=publish(name,b);tile['resource']=loc(name)
def remap(d,w,h):
 ow,oh=d['width'],d['height']
 sx,sy=w/ow,h/oh
 if (w,h)==(ow,oh):return
 margin=math.floor(min(sx,sy)*d['gutter'])
 d.update(width=w,height=h,gutter=margin,original_density=d.get('texel_density',''),texel_density='scaled_native_atlas')
 def visit(v):
  if isinstance(v,list):
   for t in v:
    if isinstance(t,dict):visit(t)
  if not isinstance(v,dict):return
  rect=v.get('rect')
  if isinstance(rect,list) and len(rect)==4:
   x,y,a,b=rect
   x0=max(margin,min(w-margin-1,round(x*sx)));y0=max(margin,min(h-margin-1,round(y*sy)))
   u=max(1,min(w-margin,round((x+a)*sx))-x0);z=max(1,min(h-margin,round((y+b)*sy))-y0)
   v['rect']=[x0,y0,u,z]
   if 'resource'in v and 'decal_inputs/'in v['resource']:decal(v,a,b,u,z)
   for t in v.get('triangles',[]):
    for j in range(6):t[j]*=sy if j%2 else sx
  for key,t in v.items():
   if key not in ('triangles','bytecode','factory_material_snapshots') and isinstance(t,(list,dict)):visit(t)
 visit(d)
def remap_lens(profile,dye,w,h):
 # A thermal layer uses this rectangle for both glScissor/clear and Cb12.
 # Its mesh UVs and optical transforms are normalized and stay unchanged.
 layers=[l for l in profile['layers'] if 'atlas_rect' in l]
 if not layers or (dye['width'],dye['height'])==(w,h):return False
 charts={(c['material'],tuple(c['rect'])) for group in ('charts','factory_surfaces','thermal_surfaces') for c in dye.get(group,[])}
 patches=[]
 for l in layers:
  rect=l['atlas_rect']
  if charts and (l['material'],tuple(rect)) not in charts:
   raise ValueError(f"Thermal material {l['material']} does not own chart {rect}")
  x,y,u,v=rect
  if x<0 or y<0 or min(u,v)<1 or x+u>dye['width'] or y+v>dye['height']:
   raise ValueError(f"Invalid source thermal chart {rect}")
  patches.append(dict(rect=rect))
 # Some materials use a factory-only atlas without dye triangles.
 remap(dict(width=dye['width'],height=dye['height'],gutter=dye['gutter'],charts=patches),w,h)
 for l,patch in zip(layers,patches):
  l['atlas_rect']=patch['rect']
 return True

def publish_lens(f,dye,w,h):
 p=S/'assets/destiny2_gunpack/native'/(f.name.removesuffix('.dye.json')+'_lens.json')
 if not p.is_file():return
 profile=read(p)
 if remap_lens(profile,dye,w,h):emit(p.relative_to(S).as_posix(),profile)
def transform():
 gpu='assets/destiny2_gunpack/'
 for n,v in meta.items():
  manifest[v['path']]=v['sha']
  if 'tail'in v:
   exclude.add(v['tail']);manifest[v['tail']]=v['tailSha']
 for f in (S/gpu/'textures/gun/uv').glob('*.dye.json'):
  n=f.relative_to(S).as_posix();d=read(f)
  names={'assets/'+s.replace(':','/')for key in ['inputs','factory'] for s in d[key].values() if isinstance(s,str) and s.endswith('.png')}
  if not names&meta.keys():continue
  dims={tuple(meta[s]['size']) if s in meta else (d['width'],d['height']) for s in names}
  assert len(dims)==1,(n,dims)
  w,h=dims.pop()
  publish_lens(f,d,w,h)
  remap(d,w,h)
  for k in ('inputs','factory'):
   for key,s in d[k].items():
    if isinstance(s,str):d[k][key]=reference(s)
  d['source_hash']=sha(compact({k:v for k,v in d.items()if k!='source_hash'}))
  emit(n,d)
 for f in (S/gpu/'textures/gun/uv').glob('*.opaque_fallback.json'):
  d=read(f);n='assets/'+d['texture'].replace(':','/')
  if n not in meta:continue
  v=meta[n]
  assert v['original']==[d['width'],d['height']]
  d['gutter']=0
  remap(d,*v['size'])
  del d['gutter']
  d['source_pixels_resampled']=v['size']!=v['original']
  emit(f.relative_to(S).as_posix(),d)
 for f in (S/gpu/'geo_models/gun').glob('*_geo.json'):
  name=gpu+'textures/gun/uv/'+f.name[:-9]+'.png'
  if name not in meta:continue
  d=read(f);changed=False
  for geo in d['minecraft:geometry']:
   desc=geo['description']
   if [desc.get('texture_width'),desc.get('texture_height')]!=meta[name]['original']:continue
   if any(not b['poly_mesh'].get('normalized_uvs',False) for b in geo['bones'] if 'poly_mesh'in b):continue
   w,h=meta[name]['size'];desc.update(texture_width=w,texture_height=h);changed=True
  if changed:emit(f.relative_to(S).as_posix(),d)
 for f in (S/A/'collections/models').glob('*.json'):
  d=read(f)
  for p in d['parts']:
   for key in ['texture','emission']:
    if p.get(key):p[key]=reference(p[key])
  emit(f.relative_to(S).as_posix(),d)
 n=A+'native_skills/character_scene/inspection_ornaments.json'
 index=read(S/n)
 def adjust(s):
  name=A+'inspection_ornaments/'+s.lower()
  return s[:-4]+'.dds'if name in meta else s
 for item in index['items'].values():
  for piece in item['pieces']:
   for plate in piece['plates'].values():
    for i in plate['images']:i['path']=adjust(i['path'])
  for dye in item['dyes']:
   for k in ('diffuse','normal'):dye[k]=adjust(dye[k])
 emit(n,index)
 # Retire only original, content-addressed export intermediates. Never strip
 # a runtime reference or a newly authored collection texture by directory.
 unbound=read(ROOT/'tools/texture_delivery/unbound-collection-albedos.json')
 import re
 pattern=re.compile(rb'[0-9a-f]{64}');unbound_hashes={n.split('/')[-1][:-4].encode() for n in unbound}
 for folder,ext in ((S/A/'collections','*.json'),(S/A/'native_skills/character_scene','*.json'),(ROOT/'src/main/java','*.java')):
  for f in folder.rglob(ext):
   assert not unbound_hashes.intersection(pattern.findall(f.read_bytes())),f
 for n in unbound:
  assert n.startswith(A+'textures/collections/') and sha((S/n).read_bytes())==n.split('/')[-1][:-4] and n not in meta
  exclude.add(n)
 target=T.parent
 (target/'replaced.txt').write_text('\n'.join(sorted(exclude))+'\n','utf8')
 (target/'outputs.json').write_text(json.dumps(manifest,sort_keys=True,indent=1),'utf8')
 print(len(exclude),'replaced',len(manifest),'outputs')
if __name__=='__main__':transform()

