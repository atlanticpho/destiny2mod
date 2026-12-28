"""Detailed BB edition: rotated cutout panels + solid mechanics/weakpoints.

Each source surface patch is represented by a zero-thickness Blockbench cube.
Binary atlas alpha trims it to the measured polygon (no blended transparency).
This keeps complex curved silhouettes editable in Bedrock/BB cube format.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json, math, uuid, base64, io, copy
from collections import defaultdict
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2];OUT=_project_path(ROOT/'art/enemies/fallen_walker')
def uid(s):return str(uuid.uuid5(uuid.NAMESPACE_URL,'d2-walker-detail/'+s))
def dump(p,d):p.write_text(json.dumps(d,ensure_ascii=False,indent=2),encoding='utf-8')
def unit(x):return x/max(np.linalg.norm(x),1e-10)
def euler(m):
    y=math.asin(float(np.clip(-m[2,0],-1,1)));x=math.atan2(m[2,1],m[2,2]);z=math.atan2(m[1,0],m[0,0]);return np.degrees([x,y,z]).tolist()
def rnd(x):return [round(float(v),6) for v in x]
d=json.loads((OUT/'fallen_walker.bbmodel').read_text(encoding='utf-8'));state=json.loads((OUT/'export/fallen_walker.states.json').read_text())
tri=json.loads((OUT/'reference/detail_surface.json').read_text())['triangles']
for t in tri:
    t['p']=np.array(t['p']);t['uv']=np.array(t['uv']);t['n']=unit(np.cross(t['p'][1]-t['p'][0],t['p'][2]-t['p'][0]))
    if t['source'].startswith('80CC07D1'):
        forward=-np.mean(t['p'][:,2])/8;t['bone']='turret' if forward<.80 else 'cannon_pitch' if forward<1.75 else 'cannon_recoil'
edges=defaultdict(list)
for i,t in enumerate(tri):
    for a,b in [(0,1),(1,2),(2,0)]:
        edge=tuple(sorted((tuple(np.round(t['p'][a],4)),tuple(np.round(t['p'][b],4)))))
        edges[edge].append(i)
neighbors=defaultdict(set)
for ids in edges.values():
    if len(ids)==2:neighbors[ids[0]].add(ids[1]);neighbors[ids[1]].add(ids[0])
used=set();patches=[]
for i,t in enumerate(tri):
    if i in used:continue
    part=[i];used.add(i)
    for j in sorted(neighbors[i]):
        q=tri[j]
        if j not in used and q['bone']==t['bone'] and q['texture']==t['texture'] and np.dot(q['n'],t['n'])>.99995:
            part.append(j);used.add(j);break
    pts=np.concatenate([tri[k]['p'] for k in part]);a,b=max(((a,b) for a in pts for b in pts),key=lambda ab:np.linalg.norm(ab[1]-ab[0]))
    u=unit(b-a);n=t['n'];v=unit(np.cross(n,u));u=unit(np.cross(v,n));R=np.stack([u,v,n],axis=1)
    projected=(pts-a)@R;lo=projected[:,:2].min(0);hi=projected[:,:2].max(0);size=hi-lo
    if min(size)<.004:continue
    origin=a+u*lo[0]+v*lo[1]
    patches.append({'triangles':part,'origin':origin,'R':R,'size':size,'bone':t['bone'],'texture':t['texture']})

# Shelf packing gives the visible surface most of the 2048 atlas. Solid infill
# swatches live in the last 384 rows, at half their original pixel dimensions.
def packing(density):
    dims=[(max(5,math.ceil(p['size'][0]*density)+4),max(5,math.ceil(p['size'][1]*density)+4),i) for i,p in enumerate(patches)]
    dims.sort(key=lambda z:(-z[1],-z[0]));x=y=row=0;placements={}
    for w,h,i in dims:
        if w>2048 or h>1664:return None
        if x+w>2048:y+=row;x=0;row=0
        if y+h>1664:return None
        placements[i]=(x,y,w,h);x+=w;row=max(row,h)
    return placements
lo,hi=.01,25
for _ in range(28):
    mid=(lo+hi)/2
    if packing(mid):lo=mid
    else:hi=mid
packed=packing(lo*.994)
atlas=np.zeros((2048,2048,4),dtype=np.uint8);em=np.zeros_like(atlas);em[:,:,3]=255
old=np.array(Image.open(OUT/'fallen_walker.png').resize((1024,1024),Image.Resampling.LANCZOS));atlas[1664:2048,:1024]=old[:384]
old_em=np.array(Image.open(OUT/'fallen_walker_emissive.png').resize((1024,1024),Image.Resampling.LANCZOS));em[1664:2048,:1024]=old_em[:384]
images={name:np.array(Image.open(_project_path(Path('E:/D2RIPPER/DARE OUTPUT/80CC0759/Textures'))/(name+'.png')).convert('RGB')) for name in {t['texture'] for t in tri}}
elements=[];cube_bone={};matmap={}
for i,p in enumerate(patches):
    x,y,w,h=packed[i];pw,ph=w-4,h-4
    xx,yy=np.meshgrid((np.arange(pw)+.5)/pw*p['size'][0],(1-(np.arange(ph)+.5)/ph)*p['size'][1]);samples=np.stack([xx,yy],axis=-1)
    tile=np.zeros((ph,pw,4),dtype=np.uint8)
    for ti in p['triangles']:
        t=tri[ti];tp=(t['p']-p['origin'])@p['R'];A=np.stack([tp[1,:2]-tp[0,:2],tp[2,:2]-tp[0,:2]],axis=1)
        if abs(np.linalg.det(A))<1e-12:continue
        bary=(samples-tp[0,:2])@np.linalg.inv(A).T;weights=np.stack([1-bary.sum(-1),bary[:,:,0],bary[:,:,1]],axis=-1)
        # Half texel conservative coverage closes microscopic panel seams.
        ok=np.all(weights>=-max(.003,.45/min(pw,ph)),axis=-1)
        uv=weights@t['uv'];source=images[t['texture']];H,W=source.shape[:2]
        tx=np.clip((np.mod(uv[:,:,0],1)*W).astype(int),0,W-1);ty=np.clip(((1-np.mod(uv[:,:,1],1))*H).astype(int),0,H-1)
        tile[ok,:3]=source[ty[ok],tx[ok]];tile[ok,3]=255
    atlas[y+2:y+h-2,x+2:x+w-2]=tile
    # Transparent gutter stores nearby RGB; alpha stays zero.
    pad=np.pad(tile,((2,2),(2,2),(0,0)),mode='edge');pad[:2,:,3]=0;pad[-2:,:,3]=0;pad[:,:2,3]=0;pad[:,-2:,3]=0
    atlas[y:y+h,x:x+w]=pad
    center=p['origin']+p['R'][:,0]*p['size'][0]/2+p['R'][:,1]*p['size'][1]/2
    size=np.array([p['size'][0],p['size'][1],0]);identity=uid('panel/'+str(i));UV=[x+2,y+2,x+w-2,y+h-2]
    faces={f:{'uv':[0,0,0,0],'texture':None} for f in ['east','west','up','down']}
    faces['south']={'uv':UV,'texture':0};faces['north']={'uv':[UV[2],UV[1],UV[0],UV[3]],'texture':0}
    elements.append({'name':p['bone']+'_surface_%04d'%i,'type':'cube','uuid':identity,'from':rnd(center-size/2),'to':rnd(center+size/2),'origin':rnd(center),'rotation':rnd(euler(p['R'])),'box_uv':False,'autouv':0,'color':3,'export':True,'faces':faces})
    cube_bone[identity]=p['bone'];matmap[identity]='source_surface'

oldbone={}
byuuid={g['uuid']:g['name'] for g in d['groups']}
def oldtree(n):
    for c in n['children']:
        if isinstance(c,dict):oldtree(c)
        else:oldbone[c]=byuuid[n['uuid']]
for n in d['outliner']:oldtree(n)
# Only functional solid layers are retained, not the coarse shell prototype.
for e in d['elements']:
    bn=oldbone[e['uuid']];mat=state['emission']['material_by_cube'][e['uuid']]
    keep=bn in ('engine_core','engine_neck') or bn.startswith('weakpoint_') or e['name'] in ('optic_mount','optic_lens','leg_target_mount','leg_target_lamp','coolant_line','coolant_clamp')
    if not keep:continue
    e=copy.deepcopy(e)
    for face in e['faces'].values():
        uv=face['uv'];face['uv']=[uv[0]/2,uv[1]/2+1664,uv[2]/2,uv[3]/2+1664]
    elements.append(e);cube_bone[e['uuid']]=bn;matmap[e['uuid']]=mat
def tree(name):
    return {'uuid':next(g['uuid'] for g in d['groups'] if g['name']==name),'isOpen':False,'children':[e['uuid'] for e in elements if cube_bone[e['uuid']]==name]+[tree(n) for n,b in state['bones'].items() if b['parent']==name]}
d['elements']=elements;d['outliner']=[tree('root')];d['name']='Fallen Walker — detailed articulated panels';d['meta']['model_format']='bedrock'
im=Image.fromarray(atlas);im.save(OUT/'fallen_walker_detail.png');Image.fromarray(em).save(OUT/'fallen_walker_detail_emissive.png')
buf=io.BytesIO();im.save(buf,format='PNG');d['textures'][0].update({'name':'fallen_walker_detail.png','render_mode':'default','source':'data:image/png;base64,'+base64.b64encode(buf.getvalue()).decode()})
dump(OUT/'fallen_walker_detail.bbmodel',d)
geo=json.loads((OUT/'export/fallen_walker.geo.json').read_text());lookup={b['name']:b for b in geo['minecraft:geometry'][0]['bones']}
for b in lookup.values():b['cubes']=[]
for e in elements:
    lookup[cube_bone[e['uuid']]]['cubes'].append({'origin':e['from'],'size':rnd(np.array(e['to'])-e['from']),'pivot':e['origin'],'rotation':e['rotation'],'uv':{f:{'uv':v['uv'][:2],'uv_size':[v['uv'][2]-v['uv'][0],v['uv'][3]-v['uv'][1]]} for f,v in e['faces'].items() if v['texture'] is not None}})
dump(OUT/'export/fallen_walker_detail.geo.json',geo)
state['emission']['material_by_cube']=matmap;state['emission']['texture']='fallen_walker_detail_emissive.png'
state['render_contract']={'surface_pass':'cutout, alpha test >=0.5, depth test/write enabled; never translucent blending','planes':'Zero-depth rotated cubes with north/south faces; reject their zero-area side faces.','emission_pass':'Only state-enabled bones; depth-equal or same-geometry additive pass, no duplicate opaque body.','normals':'Face normals derive from the rotated plane, not zero-thickness AABB.','texture_filter':'Nearest or alpha-coverage-preserving mipmaps. Test distant seams under Iris/Photon.','rig':'Rigid source weights reduced to dominant bone per surface; joint seam validation required in game.'}
state['measurements'].update({'surface_panels':len(patches),'cubes':len(elements),'atlas_pixels_per_model_pixel':lo*.994,'source_triangles':len(tri),'solid_cubes':len(elements)-len(patches)})
dump(OUT/'export/fallen_walker_detail.states.json',state)
print(json.dumps(state['measurements'],indent=2))
