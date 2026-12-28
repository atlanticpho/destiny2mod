from pathlib import Path
import json, hashlib
import numpy as np
from PIL import Image
R=Path(__file__).resolve().parents[2];res=R/'src/main/resources';source=Path('E:/命运2模型素材/sunshot')
for name,digest in json.loads((R/'docs/sunshot-import-sources.json').read_text()).items():
    assert hashlib.sha256(Path(name).read_bytes()).hexdigest()==digest,'User source changed: '+name
geo=res/'assets/destiny2_gunpack/geo_models/gun/sunshot_geo.json';animation=res/'assets/destiny2_gunpack/animations/sunshot.animation.json'
assert geo.read_bytes()==(source/'sunshot.geo.json').read_bytes()
assert animation.read_bytes()==(source/'sunshot.animation.json').read_bytes()
g=json.loads(geo.read_text())['minecraft:geometry'][0];a=json.loads(animation.read_text())['animations']
assert (g['description']['texture_width'],g['description']['texture_height'])==(2048,2048)
names={b['name'] for b in g['bones']};assert {'muzzle_flash','righthand_pos','lefthand_pos','iron_view'}<=names
assert {'shoot','reload','reload_empty','draw','put_away','static_idle'}<=set(a)
for anim in a.values():assert set(anim.get('bones',{}))<=names
for b in g['bones']:
    if b.get('parent'):assert b['parent'] in names
    if 'poly_mesh' not in b:continue
    m=b['poly_mesh']
    for face in m['polys']:
        for pi,ni,ui in face:assert 0<=pi<len(m['positions']) and 0<=ni<len(m['normals']) and 0<=ui<len(m['uvs'])
data=json.loads((res/'data/destiny2_gunpack/data/guns/sunshot_data.json').read_text())
assert data==json.loads((res/'assets/destiny2_gunpack/data/guns/sunshot_data.json').read_text())
assert data['element']=='solar' and data['ammo'].endswith('primary_ammo') and data['ammo_amount']==12 and data['rpm']==150
assert abs(a['reload_empty']['animation_length']-data['reload']['feed']['empty'])<.001
perks={p['id'] for p in json.loads((res/'data/destiny2mod/weapon_perks.json').read_text())['perks']}
pool=json.loads((res/'data/destiny2_gunpack/weapon_perk_pools/sunshot.json').read_text())
for k,v in pool.items():
    for id in ([v] if isinstance(v,str) else v if isinstance(v,list) else []):assert id.split(':')[-1] in perks,id
uv=res/'assets/destiny2_gunpack/textures/gun/uv';profile=json.loads((uv/'sunshot.surface.json').read_text())
def resource(id):
    ns,path=id.split(':');return res/'assets'/ns/path
for state in ('idle','firing','cooling','powered'):
    files=profile[state]['emission'];files=files if isinstance(files,list) else [files]
    for file in files:assert Image.open(resource(file)).size==(2048,2048),file
for file in uv.glob('sunshot*.png'):assert Image.open(file).size==(2048,2048),file
assert np.asarray(Image.open(uv/'sunshot.png'))[:,:,3].min()==0,'Combustion shell must be transparent at rest'
# Sample the actual barrel's source UV triangles in object space, not atlas rows.
v=[];t=[];faces=[];active=False
for line in (source/'raw/sunshot.obj').read_text().splitlines():
    x=line.split()
    if not x:continue
    if x[0]=='v':v.append(list(map(float,x[1:4])))
    elif x[0]=='vt':t.append(list(map(float,x[1:3])))
    elif x[0]=='o':active=x[1]=='80CF6E63_Group0_Index6_1_MainGeom0'
    elif x[0]=='f' and active:faces.append([list(map(int,q.split('/'))) for q in x[1:]])
idle=np.asarray(Image.open(uv/'fx/sunshot_idle.png'),dtype=float)[:,:,0]
early=np.maximum(0,np.asarray(Image.open(uv/'fx/sunshot_cool_00.png'),dtype=float)[:,:,0]-idle)
late=np.maximum(0,np.asarray(Image.open(uv/'fx/sunshot_cool_12.png'),dtype=float)[:,:,0]-idle)
edge=[];centre=[]
for face in faces:
    for j in range(1,len(face)-1):
        ids=[face[0],face[j],face[j+1]];p=np.array([v[z[0]-1] for z in ids]);tex=np.array([t[z[1]-1] for z in ids])
        for i in range(1,40):
            for k in range(1,40-i):
                w=np.array([i,k,40-i-k])/40;pos=w@p;u,vv=w@tex
                x=min(2047,max(0,int(u*2048)));y=min(2047,max(0,int((1-vv)*2048)))
                if early[y,x]<5 or not .15<pos[2]<.42:continue
                ratio=late[y,x]/early[y,x]
                if .005<min(pos[1]-.087,.153-pos[1])<.011:edge.append(ratio)
                if abs(pos[1]-.120)<.006:centre.append(ratio)
assert len(edge)>10 and len(centre)>10,(len(edge),len(centre))
assert np.median(edge)<.02 and np.median(centre)>.15,(np.median(edge),np.median(centre))
for k,entry in json.loads((R/'docs/combat-hud-official-sources.json').read_text()).items():
    assert entry['url'].startswith('https://www.bungie.net/')
    p=res/f'assets/destiny2mod/textures/gui/combat/{k}.png';assert hashlib.sha256(p.read_bytes()).hexdigest()==entry['packagedSha256']
for e in ('kinetic','arc','solar','void','stasis','strand'):assert (res/f'data/destiny2mod/damage_type/gun_{e}.json').exists()
print('PASS: untouched user assets, animation bones, 2048 UV maps, fixed perks, six affinities and official HUD provenance')
print('Cooling at 1.8s / 0.6s: edge=',round(float(np.median(edge)),3),'centre=',round(float(np.median(centre)),3))
