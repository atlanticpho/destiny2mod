from pathlib import Path
import json
from PIL import Image
import numpy as np
root=Path(__file__).resolve().parents[2]/'src/main/resources/assets'
for name in ('sunshot','riskrunner'):
 folder=root/'destiny2mod/class_weapons'
 profile=json.loads((folder/f'{name}_color.surface.json').read_text())
 frames=profile['firing']['emission'];assert len(frames)==12
 arrays=[]
 for ref in [profile['idle']['emission']]+frames+profile['powered']['emission']:
  namespace,path=ref.split(':');im=Image.open(root/namespace/path);assert im.size==(1024,1024)
 for ref in frames:
  namespace,path=ref.split(':');arrays.append(np.asarray(Image.open(root/namespace/path),dtype=float))
 assert len({a.tobytes() for a in arrays})==12, 'frozen animation'
 assert arrays[0].sum()>arrays[-1].sum(), 'no firing decay'
 assert all(np.count_nonzero(a)>0 for a in arrays), 'blank frame'
 assert not profile['firing']['loop'] and profile['powered']['loop']
 if name=='sunshot':
  cooling=profile['cooling']['emission'];assert len(cooling)==24
  heat=[]
  for ref in cooling:
   namespace,path=ref.split(':');heat.append(np.asarray(Image.open(root/namespace/path),dtype=float))
  assert all(a.sum()>=b.sum() for a,b in zip(heat,heat[1:])), 'barrel reheats without a shot'
  assert heat[0][:,:,0].sum()>heat[0][:,:,1].sum()*3, 'afterglow is not red'
  assert heat[-1].sum()<heat[0].sum()*.03, 'barrel does not cool'
  print('PASS: red barrel afterglow decays through 24 cooling frames')
 print('PASS:',name,'all references, 12 distinct frames, decay, loop states')
