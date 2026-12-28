
# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,hashlib,zipfile
from pathlib import Path
import numpy as np
from mathutils import Euler
import math
R=_project_path(Path(__file__)).resolve().parents[2]
S=np.array([[16,0,0,0],[0,-16,0,24],[0,0,16,0],[0,0,0,1.]])
def T(p):
 m=np.eye(4);m[:3,3]=p;return m
for kind in ('titan','hunter','warlock'):
 p=_project_path(R/f'art/class_selection_poses/20260912/{kind}_selection.bbmodel');raw=p.read_bytes();doc=json.loads(raw)
 saved=json.loads((_project_path(R/f'src/main/resources/assets/destiny2mod/selection_poses/{kind}.json')).read_text())
 assert saved['source_sha256']==hashlib.sha256(raw).hexdigest(), 'user project was changed or stale import'
 groups={g['uuid']:g for g in doc['groups']};keys=doc['animations'][0]['animators']
 def walk(nodes,parent=np.eye(4),parent_origin=np.zeros(3)):
  for node in nodes:
   if isinstance(node,str):continue
   g=groups[node['uuid']];origin=np.array(g['origin']);channels={k['channel']:np.array([float(k['data_points'][0][a]) for a in 'xyz']) for k in keys[node['uuid']]['keyframes']}
   rot=np.eye(4);rot[:3,:3]=np.array(Euler(tuple(math.radians(v) for v in channels.get('rotation',[0,0,0])),'XYZ').to_matrix())
   world=parent@T(origin-parent_origin+channels.get('position',np.zeros(3)))@rot
   packed=np.array(saved['transforms'][g['name']]).reshape(4,4).T
   assert np.allclose(S@packed@np.linalg.inv(S),world@T(-origin),atol=2e-6), g['name']+' hierarchy/axis mismatch'
   assert np.isclose(np.linalg.det(packed[:3,:3]),1,atol=1e-6)
   walk(node['children'],world,origin)
 walk(doc['outliner'])
 with zipfile.ZipFile(_project_path(R/'art/class_selection_poses/guardian_selection_with_weapons_20260912.zip')) as z:
  original={e['name']:e for e in json.loads(z.read(p.name))['elements']}
  for e in doc['elements']:
   for k,v in e['vertices'].items():assert np.allclose(v,original[e['name']]['vertices'][k],atol=6e-6)
 lo,hi=np.array(saved['bounds']);size=min(145,307/(hi[0]-lo[0]),309/(hi[1]-lo[1]));center=np.array([161.5,170.5])-size*(lo[:2]+hi[:2])/2
 assert (center+size*lo[:2]>=np.array([8,16])-.01).all() and (center+size*hi[:2]<=np.array([315,325])+.01).all()
 print('PASS:',kind,'source hash, independent hierarchy conversion, unchanged geometry and framing')
