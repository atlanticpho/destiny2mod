"""Validate editable/runtime equivalence, state transitions and atlas references."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json,math,base64,io
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2];OUT=_project_path(ROOT/'art/enemies/fallen_walker');checks=0
def require(ok,msg):
    global checks
    checks+=1
    if not ok:raise AssertionError(msg)
d=json.loads((OUT/'fallen_walker.bbmodel').read_text(encoding='utf-8'))
geo=json.loads((OUT/'export/fallen_walker.geo.json').read_text())['minecraft:geometry'][0]
anim=json.loads((OUT/'export/fallen_walker.animation.json').read_text())['animations']
s=json.loads((OUT/'export/fallen_walker.states.json').read_text())
g={b['name']:b for b in d['groups']};buid={b['uuid']:b['name'] for b in d['groups']};e={c['uuid']:c for c in d['elements']};owner={}
def walk(n):
    require(n['uuid'] in buid,'outliner group')
    for c in n['children']:
        if isinstance(c,dict):walk(c)
        else:require(c in e and c not in owner,'exactly one parent per cube');owner[c]=buid[n['uuid']]
for n in d['outliner']:walk(n)
require(len(owner)==len(e),'all cubes reachable')
require(len(s['legs'])==6,'six legs')
for L in s['legs'].values():
    for k in ['upper','lower','ankle','armor','weakpoint']:require(L[k] in g,k)
for name,p in s['sockets'].items():require(p['bone'] in g,name+' socket')
for b in geo['bones']:
    require(b['name'] in g,'runtime bone')
    if 'parent' in b:require(b['parent'] in g,'runtime parent')
    authored=[c for c in d['elements'] if owner[c['uuid']]==b['name']]
    require(len(authored)==len(b['cubes']),'cube count')
    for a,c in zip(authored,b['cubes']):
        require(np.allclose(a['from'],c['origin']),'origin')
        require(np.allclose(np.array(a['to'])-a['from'],c['size'],atol=1e-6),'size')
        require(np.allclose(a['rotation'],c['rotation']),'rotation')
        size=np.array(c['size']);require(np.all(size>=0) and sum(size==0)<=1,'nondegenerate volume/plane')
        for face,uv in a['faces'].items():
            if uv['texture'] is None:require(face not in c['uv'],'disabled plane side');continue
            require(all(math.isfinite(v) and 0<=v<=2048 for v in uv['uv']),'atlas bounds')
            require(face in c['uv'],'runtime face')
require(len(anim)==len(d['animations'])==20,'20 animations')
for a in d['animations']:
    runtime=anim['animation.fallen_walker.'+a['name']]
    require(a['length']==runtime['animation_length'],'clip duration')
    for bn,ba in a['animators'].items():
        require(bn in buid and ba['name']==buid[bn],'animation bone')
        for f in ba['keyframes']:
            require(0<=f['time']<=a['length'],'frame time')
            v=[float(f['data_points'][0][c]) for c in 'xyz'];require(all(math.isfinite(x) for x in v),'finite curve')
            rv=runtime['bones'][ba['name']][f['channel']][str(f['time'])]
            require(np.allclose(v,rv),'BB/runtime values')
    if a['loop']=='loop':
        for bone,chs in runtime['bones'].items():
            for ch,frames in chs.items():
                ordered=sorted(frames,key=float);require(np.allclose(frames[ordered[0]],frames[ordered[-1]],atol=1e-4),'loop seam '+a['name']+'/'+bone)
def endpoint(name,first):
    r=anim['animation.fallen_walker.'+name];out={}
    for b,chs in r['bones'].items():
        for ch,fs in chs.items():k=sorted(fs,key=float)[0 if first else -1];out[(b,ch)]=np.array(fs[k])
    return out
for x,y in [('stagger_open','core_exposed'),('core_exposed','recover')]:
    a,b=endpoint(x,False),endpoint(y,True)
    for key in a.keys()|b.keys():require(np.allclose(a.get(key,np.zeros(3)),b.get(key,np.zeros(3)),atol=1e-5),'state transition '+x+'/'+y+'/'+str(key))
for file in ['fallen_walker.png','fallen_walker_emissive.png','fallen_walker_roughness.png']:
    im=Image.open(OUT/file);require(im.size==(2048,2048),'2048 atlas')
embedded=Image.open(io.BytesIO(base64.b64decode(d['textures'][0]['source'].split(',')[1])))
require(np.array_equal(np.array(embedded),np.array(Image.open(OUT/'fallen_walker.png'))),'embedded texture identical')
require(s['measurements']['max_ik_endpoint_error_pixels']<.01,'IK endpoint accuracy')
result={'checks':checks,'cubes':len(e),'bones':len(g),'animations':len(anim),'single_planes':int(sum(sum(np.array(c['to'])-c['from']==0)==1 for c in e.values())),'passed':True}
(_project_path(ROOT/'build/walker-asset-checks.json')).write_text(json.dumps(result,indent=2));print(json.dumps(result,indent=2))
