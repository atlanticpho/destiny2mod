"""Measure real mesh vertices after their source instance transforms. No assumed map size."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
from pathlib import Path
import numpy as np
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt

ROOT = _project_path(Path(__file__).resolve().parents[2] / 'art/firing_range/source_24238629')
def read(p): return json.loads(p.read_text(encoding='utf-8-sig'))
maps = read(_project_path(ROOT / 'static_instances.json'))
meshes = {p.stem:read(p) for p in (_project_path(ROOT/'meshes')).glob('*.json')}
rows=[]
cloud=[]
for group in maps:
    for instance in group['instances']:
        mesh=meshes[instance['mesh']]
        chunks=[np.asarray(part['positions']) for part in mesh['parts'] if part['positions']]
        if not chunks: continue
        local=np.concatenate(chunks)
        q=np.asarray(instance['rotation']);q=q/np.linalg.norm(q)
        scaled=local*instance['scale']
        twice=2*np.cross(q[:3],scaled)
        world=scaled+q[3]*twice+np.cross(q[:3],twice)+instance['position']
        lo=world.min(axis=0); hi=world.max(axis=0)
        rows.append(dict(map=group['hash'],mesh=instance['mesh'],index=instance['index'],min=lo.tolist(),max=hi.tolist(),size=(hi-lo).tolist(),position=instance['position']))
        if group['hash']=='80B038C0': cloud.append(world[::max(1,len(world)//400)])
(_project_path(ROOT/'instance_bounds.json')).write_text(json.dumps(rows,indent=2),encoding='utf-8')
points=np.concatenate(cloud)
fig,axes=plt.subplots(1,2,figsize=(16,8))
for ax,(x,y) in zip(axes,[(0,1),(1,2)]):
    ax.scatter(points[:,x],points[:,y],s=.08,c=points[:,2],cmap='viridis',vmin=-20,vmax=60,rasterized=True)
    ax.set(xlabel='XYZ'[x]+' (source units)',ylabel='XYZ'[y]+' (source units)',xlim=np.percentile(points[:,x],[1,99]),ylim=np.percentile(points[:,y],[1,99]),title='Original static map 80B038C0 / '+('XY'[x])+('XYZ'[y]))
    ax.grid(alpha=.25);ax.set_aspect('equal')
fig.tight_layout();fig.savefig(_project_path(ROOT/'source_geometry_projections.png'),dpi=150)
print('Measured',len(rows),'instances; sampled',len(points),'points')
