"""Read user Blockbench 5 pose keys without modifying their source projects."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json,math,hashlib
import numpy as np
R=_project_path(Path(__file__)).resolve().parents[1]
SRC=_project_path(R/'art/class_selection_poses/20260912')
OUT=_project_path(R/'src/main/resources/assets/destiny2mod/selection_poses');OUT.mkdir(exist_ok=True)
S=np.array([[16,0,0,0],[0,-16,0,24],[0,0,16,0],[0,0,0,1]],dtype=float)
def translation(v):
 m=np.eye(4);m[:3,3]=v;return m
def rotation(v):
 x,y,z=np.radians(v);cx,sx=np.cos(x),np.sin(x);cy,sy=np.cos(y),np.sin(y);cz,sz=np.cos(z),np.sin(z)
 rx=np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])
 ry=np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])
 rz=np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])
 m=np.eye(4);m[:3,:3]=rz@ry@rx;return m
def read_pose(path):
 raw=path.read_bytes();doc=json.loads(raw)
 if doc['meta']['format_version']!='5.0':raise ValueError('Expected edited Blockbench 5 project')
 groups={g['uuid']:g for g in doc['groups']}
 elements={e['uuid']:e for e in doc['elements']};bounds=[]
 anim=next(a for a in doc['animations'] if a['name']=='selection_pose');keys=anim['animators'];matrices={}
 def walk(nodes,parent):
  for node in nodes:
   if isinstance(node,str):
    e=elements[node]
    if any(e.get('origin',[0,0,0])) or any(e.get('rotation',[0,0,0])):raise ValueError('Mesh transforms changed; import full geometry instead')
    points=np.array([list(v)+[1] for v in e['vertices'].values()]).T
    bounds.append((np.linalg.inv(S)@parent@points).T[:,:3]);continue
   g=groups[node['uuid']];a=keys.get(node['uuid'],{});channels={}
   if a.get('rotation_global'):raise ValueError('Global rotation is not supported')
   for k in a.get('keyframes',[]):
    if k['time']!=0:raise ValueError('Selection pose must have only time-zero keys')
    if k['channel'] in channels:raise ValueError('Duplicate transform key')
    if len(k['data_points'])!=1:raise ValueError('Split keys are not supported')
    channels[k['channel']]=np.array([float(k['data_points'][0][axis]) for axis in ('x','y','z')])
   o=np.array(g['origin']);rot=np.array(g.get('rotation',[0,0,0]))+channels.get('rotation',np.zeros(3));pos=channels.get('position',np.zeros(3))
   scale=np.eye(4);scale[:3,:3]=np.diag(channels.get('scale',np.ones(3)))
   m=parent@translation(o+pos)@rotation(rot)@scale@translation(-o)
   assert np.isfinite(m).all();matrices[g['name']]=m
   walk(node['children'],m)
 walk(doc['outliner'],np.eye(4))
 points=np.concatenate(bounds);doc['_bounds']=[points.min(0).tolist(),points.max(0).tolist()]
 return doc,matrices,hashlib.sha256(raw).hexdigest()
if __name__=='__main__':
 for kind in ('titan','hunter','warlock'):
  doc,matrices,digest=read_pose(SRC/f'{kind}_selection.bbmodel')
  encoded={name:(np.linalg.inv(S)@m@S).T.reshape(-1).round(8).tolist() for name,m in matrices.items()}
  (OUT/f'{kind}.json').write_text(json.dumps({'source_sha256':digest,'bounds':doc['_bounds'],'transforms':encoded},indent=2))
  print(kind,len(encoded),'hierarchical transforms; source',digest[:12])
