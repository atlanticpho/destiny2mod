"""Measure the panel's front-facing source triangles, not a perspective image."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json, math
import numpy as np

root=_project_path(Path(__file__)).resolve().parents[2]
source=_project_path(root/'art/firing_range/source_24238629/meshes/80B03618.json')
data=json.loads(source.read_text(encoding='utf-8-sig'))
part=data['parts'][1]
v=np.asarray(part['positions']);index={v:i for i,v in enumerate(part['vertex_indices'])}
t=np.asarray([[index[i] for i in tri] for tri in part['triangles']])
cross=np.cross(v[t[:,1]]-v[t[:,0]],v[t[:,2]]-v[t[:,0]])
area=np.linalg.norm(cross,axis=1)/2
normal=cross/np.maximum(2*area[:,None],1e-15)
selected=(area>.01)&(normal[:,0]>.9)&(normal[:,2]>.1)&(normal[:,2]<.4)
n=np.average(normal[selected],axis=0,weights=area[selected]);n=n/np.linalg.norm(n)
result={'source_build':'24238629 local export','source_mesh':'80B03618','part_index':1,
        'selected_large_front_triangles':int(selected.sum()),'area_weighted_front_normal':n.tolist(),
        'upward_normal_angle_degrees':math.degrees(math.atan2(n[2],math.hypot(n[0],n[1]))),
        'coordinate_mapping':'source (x,y,z) -> MC (-y,z,-x)',
        'model_rotation':{'axis':'x','angle':15,'origin':[8,18,8]},
        'previous_error':'-22.5 pointed the front normal downward; now +15 points upward',
        'loader_evidence':'NeoForge 21.1.233 sources: CompositeModel.Loader, ExtendedBlockModelDeserializer, TransformationHelper.Deserializer',
        'runtime_tested':False}
out=_project_path(root/'art/firing_range/block_kit_v2/panel_source_measurement.json')
out.write_text(json.dumps(result,indent=2),encoding='utf-8');print(json.dumps(result))
