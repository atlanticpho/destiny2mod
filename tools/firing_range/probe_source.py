"""Ray measurements against the imported source triangles, in unscaled D2 coordinates."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy,json
from pathlib import Path
from mathutils import Vector
ROOT=_project_path(Path(__file__).resolve().parents[2]/'art/firing_range/source_24238629')
bpy.ops.wm.open_mainfile(filepath=str(_project_path(ROOT/'shooting_range_source.blend')))
scene=bpy.context.scene;dg=bpy.context.evaluated_depsgraph_get();rows=[]
def ray(label,start,direction):
    hit,p,n,i,obj,_=scene.ray_cast(dg,Vector(start),Vector(direction),distance=160)
    rows.append(dict(label=label,start=start,hit=list(p) if hit else None,mesh=obj.name if hit else None,distance=(p-Vector(start)).length if hit else None))
for y in [-30,-40,-45,-48,-50,-55,-60,-70,-80,-90,-100,-110,-120,-125]:
    for x in [-184.5,-190,-199,-207,-162]:ray(f'floor x={x} y={y}',(x,y,-232),(0,0,-1))
for y in [-35,-55,-75,-100,-115]:
    ray(f'ceiling {y}',(-187,y,-232),(0,0,1))
    ray(f'left wall {y}',(-184.5,y,-231),(-1,0,0));ray(f'right wall {y}',(-184.5,y,-231),(1,0,0))
(_project_path(ROOT/'ray_measurements.json')).write_text(json.dumps(rows,indent=2),encoding='utf-8')
print(json.dumps(rows[:10],indent=2))
