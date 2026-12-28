"""Read material pipeline bits and compare exported winding with source normals."""
import json,struct
from pathlib import Path
import numpy as np
root=Path('E:/A1/loot')
read=lambda p:json.loads(p.read_text(encoding='utf-8-sig'))
rows=[]
for p in read(root/'source/80C31379/mesh.json'):
    if p['index'] not in [5,8,46,51,15,55,70]:continue
    xyz=np.array(p['positions']);n=np.array(p['normals']);lookup={v:i for i,v in enumerate(p['vertex_indices'])}
    tri=np.array([[lookup[v] for v in t] for t in p['triangles']]);points=xyz[tri]
    dot=(np.cross(points[:,1]-points[:,0],points[:,2]-points[:,0])*n[tri].mean(1)).sum(1)
    b=(root/f'source/raw/{p["material"]}.bin').read_bytes()
    state=struct.unpack_from('<4B',b,0x30)
    rows.append(dict(part=p['index'],material=p['material'],stage=p['render_stage'],state_bytes=state,
        pipeline=dict(zip(['blend','depth_stencil','rasterizer','depth_bias'],[s&127 if s&128 else None for s in state])),
        triangles_aligned_with_normals=int((dot>0).sum()),triangles_opposite_normals=int((dot<0).sum())))
out=Path(__file__).resolve().parents[2]/'docs/loot/render_state_audit.json'
out.write_text(json.dumps(rows,indent=2)+'\n');print(json.dumps(rows,indent=2))
