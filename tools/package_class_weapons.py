
# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json,shutil
r=_project_path(Path(__file__)).resolve().parents[1];dest=r/'src/main/resources/assets/destiny2mod';out=dest/'class_weapons';out.mkdir(exist_ok=True)
for name in ('riskrunner','sunshot'):
 folder=_project_path(r/'art/class_weapons'/name);p=next(folder.glob('*.obj'));positions=[];uvs=[];normals=[];vertices=[]
 for line in p.read_text(encoding='utf-8').splitlines():
  a=line.split()
  if not a:continue
  if a[0]=='v':positions.append(list(map(float,a[1:4])))
  elif a[0]=='vt':uvs.append(list(map(float,a[1:3])))
  elif a[0]=='vn':normals.append(list(map(float,a[1:4])))
  elif a[0]=='f':
   assert len(a)==4
   for token in a[1:]:
    vi,ti,ni=map(int,token.split('/'));x,y,z=positions[vi-1];u,v=uvs[ti-1];nx,ny,nz=normals[ni-1];vertices.extend(round(v,6) for v in (x*1.2,-y*1.2,-z*1.2,u,1-v,nx,-ny,-nz))
 (out/(name+'.json')).write_text(json.dumps({'vertices':vertices},separators=(',',':')),encoding='utf-8')
 for suffix in ('color','emissive','alpha'):
  shutil.copy2(next(folder.glob('*_'+suffix+'.png')),out/(name+'_'+suffix+'.png'))
 print(name,len(vertices)//24,'triangles')

# Static menu mesh: use the authored gun geometry at its grip locator, without item-render transforms.
model=json.loads((r/'src/main/resources/assets/destiny2_gunpack/geo_models/gun/sweetbusiness_geo.json').read_text())
vertices=[]
for bone in model['minecraft:geometry'][0]['bones']:
 if 'poly_mesh' not in bone or bone['name']=='shell_casing':continue
 mesh=bone['poly_mesh']
 for face in mesh['polys']:
  if face[-1]==face[0]:face=face[:-1]
  for j in range(1,len(face)-1):
   for pi,ni,ui in (face[0],face[j],face[j+1]):
    x,y,z=mesh['positions'][pi];nx,ny,nz=mesh['normals'][ni];u,v=mesh['uvs'][ui]
    vertices.extend((x*.6/16,(4.325-y)*.6/16,(z-2.425)*.6/16,u,1-v,nx,-ny,nz))
(out/'sweetbusiness.json').write_text(json.dumps({'vertices':vertices},separators=(',',':')))
