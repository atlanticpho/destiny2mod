"""Prepare existing sanctuary focus routes from the local vendor graph and exported inventory icons.
Run after prepare_vendor_widgets and prepare_vendor_paging. This never defines a purchase or a price.
"""
from pathlib import Path
import argparse,json

parser=argparse.ArgumentParser()
parser.add_argument("--research",type=Path,required=True,help="Directory containing native-dispatch and vendor-api-20261210")
parser.add_argument("--export",type=Path,required=True,help="Matching meta.json, all.json and cards/*.png")
args=parser.parse_args()
d,z=args.research,args.export
def read(path):return json.loads(path.read_bytes())
def graph():return read(d/'native-dispatch/composed-selected-child-80C0E3C1.json')
v=read(d/'vendor-api-20261210/zh-chs-DestinyVendorDefinition.json')
roots={'zavala':69482069,'shaxx':3603221665,'banshee44':672118013,'saladin':895295461,'hawthorne':3347378076,'drifter':248695599,'ikora':1976548992}
def entries(n):return v.get(str(n),{}).get("itemList",[])
def cat(n,index):return v[str(n)]['displayCategories'][index]['displayProperties']['name']
def child(id):return meta.get(str(id),{}).get("p",0)
meta=read(z/'meta.json')
def nav(n):
 for r in entries(n):
  i=str(r['itemHash']);c=cat(n,r['displayCategoryIndex'])
  if ('聚焦' in c or '周常：' in c) and child(i) and meta[i]['n']!='Focused Decoding':yield c,i,child(i)
import shutil
src=Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod'
target=src/'textures/gui/sprites/sanctuary/native'
result={r['id']:r for r in read(z/'all.json')}
def sprite(key,folder):
 raw=z/'cards'/f'{key}.png'
 out=folder/(key.lower()+'.png')
 if out.exists() and out.read_bytes()!=raw.read_bytes():raise ValueError(f'Conflicting sprite {out}')
 if not out.exists():shutil.copyfile(raw,out)
 return key.lower()
vendors={}
for k,n in roots.items():
 routes=[]
 for c,i,m in sorted(nav(n),key=lambda e:0 if '周常' in e[0] else 2 if '传承' in e[0] else 1):
  name=meta[i]['n']
  title=v[str(m)]['displayProperties']['name'] or c
  # Keep the localized introduction. The following paragraph advertises tier caps from the live game.
  desc=v[str(m)]['displayProperties']['description'].partition('\n\n')[0]
  # These bindings provide navigation only. Merchandise always comes from the open vendor's server quote.
  inventory={'Armor':'ArmorOffers','Weapons':'WeaponOffers','Legacy Gear':'LegacyOffers',
             'Legacy Focused Decoding':'LegacyOffers','Weekly: Vanguard Arms Rewards':'WeeklyOffers'}[name]
  labels=[category['displayProperties']['name'].split('（{var:')[0] for category in v[str(m)]['displayCategories']]
  routes.append(dict(vendor=n,entry=int(i),preview_vendor=m,category=c,icon=sprite(result[i]['IconPrimaryContainer'],target),
                     title=title,description=desc,inventory=inventory,labels=labels))
 if routes:vendors[k]=routes
p=src/'sanctuary/armor_navigation.json'
p.write_text(json.dumps(vendors,ensure_ascii=False,indent=1)+'\n',encoding='utf8',newline='\n')
g=graph()
p=src/'sanctuary/native_widgets.json'
w=read(p)
for r in g['assignments']:
 if r['node']==759 and r['port']==1027 and not r['path']:w['properties']['759']={'1027':r['value']['value']}
events={};initial=[]
for e in g['animation_groups']:
 if e['node_base']!=708 or e['name_hash']not in ['2EAD1C4E','88309C9F']:continue
 tracks=[]
 for node in e['nodes']:
  if node['node']!=767:continue
  for t in node['tracks']:
   keys=[dict(duration=u['time_word'],target=u['value']['value'],curve=u['reference']) for u in t['keys']]
   tracks.append(dict(node=767,property=t['property_key'],value_kind='float4',flags=0,keys=keys))
   if e['name_hash']=='88309C9F':initial.append(dict(node=767,property=t['property_key'],value=keys[-1]['target']))
 events[e['name_hash']]=tracks
w['transitions']['layouts']['item_focus']=dict(events=events,initial_values=initial)
assert len(events)==2 and len(initial)==2
print('Vendor route counts', {k:len(v)for k,v in vendors.items()})
p.write_text(json.dumps(w,separators=(',',':'),ensure_ascii=False)+'\n',encoding='utf8',newline='\n')
