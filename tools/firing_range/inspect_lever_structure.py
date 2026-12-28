"""Inspect the three connected source pieces of the actual control lever."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy,json,math
from pathlib import Path
from mathutils import Vector
ROOT=_project_path(Path(__file__)).resolve().parents[2]
OUT=_project_path(ROOT/'art/firing_range/lever_structure');OUT.mkdir(parents=True,exist_ok=True)
part=json.loads((_project_path(ROOT/'art/firing_range/source_24238629/meshes/80B03618.json')).read_text(encoding='utf-8-sig'))['parts'][4]
v=part['positions'];ids={x:i for i,x in enumerate(part['vertex_indices'])};tri=[[ids[x] for x in f] for f in part['triangles']]
parent=list(range(len(v)))
def find(a):
    while parent[a]!=a:parent[a]=parent[parent[a]];a=parent[a]
    return a
def join(a,b):parent[find(a)]=find(b)
seen={}
for i,p in enumerate(v):
    key=tuple(round(x,5) for x in p)
    if key in seen:join(i,seen[key])
    seen[key]=i
for t in tri:
    for i in t[1:]:join(t[0],i)
groups={}
for t in tri:groups.setdefault(find(t[0]),[]).append(t)
groups=sorted(groups.values(),key=len,reverse=True)
# Undo the panel's 15-degree tilt. +Y is towards the operator; +Z is up.
c=math.cos(math.radians(15));s=math.sin(math.radians(15))
def plane(p):return [-p[1],c*p[0]+s*p[2],-s*p[0]+c*p[2]]
pv=[plane(p) for p in v];lo=[min(p[k] for p in pv) for k in range(3)];hi=[max(p[k] for p in pv) for k in range(3)];centre=[(a+b)/2 for a,b in zip(lo,hi)]
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False)
report=[]
for ts,name,color in zip(groups,['bail','mount','axle'],[(.27,.65,.66,1),(.9,.52,.18,1),(.25,.44,.92,1)]):
    indices=sorted({i for t in ts for i in t});lookup={old:i for i,old in enumerate(indices)}
    vertices=[pv[i] for i in indices]
    report.append({'name':name,'triangles':len(ts),'bounds_panel_frame':[[min(p[k] for p in vertices) for k in range(3)],[max(p[k] for p in vertices) for k in range(3)]],'positions_panel_frame':vertices,'triangles_local':[[lookup[i] for i in t] for t in ts]})
    mesh=bpy.data.meshes.new(name);mesh.from_pydata([[(p[k]-centre[k])*16 for k in range(3)] for p in vertices],[],[[lookup[i] for i in t] for t in ts]);mesh.update()
    obj=bpy.data.objects.new(name,mesh);bpy.context.collection.objects.link(obj);obj.color=color
(OUT/'pieces.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
measurement={
    'source_mesh':'80B03618','part':4,'source_build':'24238629',
    'panel_frame':['width=-source_y','outward_depth=cos15*x+sin15*z','height=-sin15*x+cos15*z'],
    'components':[{k:p[k] for k in ['name','triangles','bounds_panel_frame']} for p in report],
    'roles':'fixed upper backplate and ears; hexagonal transverse axle; hanging U-bail with lower octagonal grip',
    'motion_status':'Static source geometry only. Pivot follows axle centre; original animation and travel have not been inspected.',
    'omissions':['small top chamfers on bail arms','small lower chamfers on mounting ears'],
}
kit=_project_path(ROOT/'art/firing_range/block_kit_v2');kit.mkdir(parents=True,exist_ok=True)
(kit/'lever_source_measurement.json').write_text(json.dumps(measurement,indent=2),encoding='utf-8')
sc=bpy.context.scene;sc.render.engine='BLENDER_WORKBENCH';sc.render.resolution_x=1100;sc.render.resolution_y=1000;sc.render.resolution_percentage=100
sc.display.shading.light='STUDIO';sc.display.shading.color_type='OBJECT';sc.display.shading.show_cavity=True;sc.display.shading.cavity_type='BOTH';sc.world.color=(.06,.07,.08);sc.display.shading.background_type='WORLD';sc.view_settings.view_transform='Standard'
d=bpy.data.cameras.new('Inspection');cam=bpy.data.objects.new('Inspection',d);bpy.context.collection.objects.link(cam);sc.camera=cam;d.type='ORTHO';d.ortho_scale=4
for name,p in [('front',(0,10,0)),('side',(10,0,0)),('oblique',(5,10,5))]:
    cam.location=p;cam.rotation_euler=(-Vector(p)).to_track_quat('-Z','Y').to_euler();sc.render.filepath=str(OUT/f'{name}.png');bpy.ops.render.render(write_still=True)
bpy.ops.wm.save_as_mainfile(filepath=str(OUT/'source_lever.blend'))
print([(p['name'],p['triangles'],p['bounds_panel_frame']) for p in report])
