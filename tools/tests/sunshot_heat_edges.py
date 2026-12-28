"""Sample the delivered heat mask through source surface UVs, including cold rims."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import numpy as np
from PIL import Image
R=_project_path(Path(__file__)).resolve().parents[2]
image=_project_path(np.asarray(Image.open(R/'src/main/resources/assets/destiny2mod/class_weapons/fx/sunshot_heat_mask.png'))/255)
positions=[];uv=[];part='';cold=[];hot=[]
for line in (_project_path(R/'art/class_weapons/sunshot/sunshot.obj')).read_text().splitlines():
 f=line.split()
 if not f:continue
 if f[0]=='o':part=f[1]
 elif f[0]=='v':positions.append(list(map(float,f[1:4])))
 elif f[0]=='vt':uv.append(list(map(float,f[1:3])))
 elif f[0]=='f' and part=='80CF6E63_Group0_Index6_1_MainGeom0':
  p=np.array([positions[int(t.split('/')[0])-1] for t in f[1:]]);t=np.array([uv[int(t.split('/')[1])-1] for t in f[1:]])
  for a in range(1,10):
   for b in range(1,10-a):
    weights=np.array([a,b,10-a-b])/10;world=weights@p;coord=weights@t
    x,y=np.clip((coord*np.array([1024,-1024])+[0,1024]).astype(int),0,1023);value=image[y,x]
    if world[1]<.089 or world[1]>.151:cold.append(value)
    if .097<world[1]<.143 and .15<world[2]<.42:hot.append(value)
assert len(cold)>10 and len(hot)>10
assert np.mean(cold)<.12,(len(cold),np.mean(cold))
assert np.mean(hot)>.85,np.mean(hot)
print('PASS: barrel cold rim mean',round(float(np.mean(cold)),3),'interior heat mean',round(float(np.mean(hot)),3))
