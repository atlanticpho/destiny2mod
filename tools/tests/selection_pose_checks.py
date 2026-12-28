"""Validate standalone textured pose projects, including weapon parenting."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,base64,io,math
from pathlib import Path
from PIL import Image
R=_project_path(Path(__file__)).resolve().parents[2]
for kind,gun in [('titan','sweetbusiness'),('hunter','sunshot'),('warlock','riskrunner')]:
 d=json.loads((_project_path(R/f'art/class_selection_poses/20260912/{kind}_selection.bbmodel')).read_text())
 elements={e['uuid']:e for e in d['elements']};seen=set();groups={};parents={}
 def visit(nodes,parent=None):
  for node in nodes:
   if isinstance(node,str):assert node in elements and node not in seen;seen.add(node)
   else:
    assert node['uuid'] not in groups;groups[node['uuid']]=node;parents[node['name']]=parent
    assert all(math.isfinite(v) for v in node['origin']);visit(node['children'],node['name'])
 visit(d['outliner']);assert seen==set(elements)
 assert parents['weapon_'+gun]=='right_forearm'
 assert parents['right_forearm']=='right_upper_arm'
 for t in d['textures']:
  im=Image.open(io.BytesIO(base64.b64decode(t['source'].split(',')[1])))
  assert im.size==(t['uv_width'],t['uv_height'])
 for e in elements.values():
  for p in e['vertices'].values():assert len(p)==3 and all(math.isfinite(v) for v in p)
  for face in e['faces'].values():
   assert len(face['vertices']) in (3,4)
   assert all(v in e['vertices'] and v in face['uv'] for v in face['vertices'])
   assert 0<=face['texture']<len(d['textures'])
 for anim in d['animations']:
  assert set(anim['animators'])<=set(groups)
  assert all(float(v)==0 for a in anim['animators'].values() for k in a['keyframes'] for p in k['data_points'] for v in p.values())
 print('PASS:',kind,'embedded textures, topology, pivots, animation targets and attached',gun)
