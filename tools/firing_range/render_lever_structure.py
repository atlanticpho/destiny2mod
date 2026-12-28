"""Same-scale, untilted source-vs-cube proof of the lever assembly."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy,json,math,sys
from pathlib import Path
from mathutils import Vector,Matrix
ROOT=_project_path(Path(__file__)).resolve().parents[2];sys.path.insert(0,str(_project_path(Path(__file__)).resolve().parent))
from model_geometry_v2 import elements
OUT=_project_path(ROOT/'art/firing_range/block_kit_v2');SRC=_project_path(ROOT/'art/firing_range/lever_structure')
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False)
colors={'bail':(.27,.65,.66,1),'mount':(.9,.52,.18,1),'axle':(.25,.44,.92,1)}
centre=Vector((6.91248,-6.5485,20.70))
content=[]
def add(name,vertices,faces,group,x):
    mesh=bpy.data.meshes.new(name);mesh.from_pydata([Vector(v)-centre for v in vertices],[],faces);mesh.update()
    ob=bpy.data.objects.new(name,mesh);bpy.context.collection.objects.link(ob);ob.location.x=x;ob.color=colors[group];content.append(ob)
for p in json.loads((SRC/'pieces.json').read_text()):
    vertices=[(8+16*w,-(7-16*(d-.4724975777201532)),1+16*h) for w,d,h in p['positions_panel_frame']]
    add('SOURCE '+p['name'],vertices,p['triangles_local'],p['name'],-2.35)
model=json.loads((OUT/'assets/destiny2mod/models/block/range_v2/terminal.json').read_text())
bb=json.loads((OUT/'blockbench/terminal.bbmodel').read_text())
for e,b in zip(elements(model),bb['elements']):
    name=b['name']
    if not name.startswith('lever_'):continue
    group='bail' if name.startswith('lever_bail') else 'axle' if name.startswith('lever_upper_axle') else 'mount'
    x,y,z=e['from'];X,Y,Z=e['to']
    planes={'north':[(X,y,z),(x,y,z),(x,Y,z),(X,Y,z)],'south':[(x,y,Z),(X,y,Z),(X,Y,Z),(x,Y,Z)],'west':[(x,y,z),(x,y,Z),(x,Y,Z),(x,Y,z)],'east':[(X,y,Z),(X,y,z),(X,Y,z),(X,Y,Z)],'up':[(x,Y,Z),(X,Y,Z),(X,Y,z),(x,Y,z)],'down':[(x,y,z),(X,y,z),(X,y,Z),(x,y,Z)]}
    vs=[];fs=[];r=e['rotation'];origin=Vector(r['origin']);rotate=Matrix.Rotation(math.radians(r['angle']),3,r['axis'].upper());undo=Matrix.Rotation(math.radians(-15),3,'X');panel=Vector((8,18,8))
    for f in e['faces']:
        points=[undo@(rotate@(Vector(v)-origin)+origin-panel)+panel for v in planes[f]]
        k=len(vs);vs.extend((p.x,-p.z,p.y) for p in points);fs.append(list(range(k,k+4)))
    add('MC '+name,vs,fs,group,2.35)
sc=bpy.context.scene;sc.render.engine='BLENDER_WORKBENCH';sc.render.resolution_x=1800;sc.render.resolution_y=1000;sc.render.resolution_percentage=100
sc.display.shading.light='STUDIO';sc.display.shading.color_type='OBJECT';sc.display.shading.show_cavity=True;sc.display.shading.cavity_type='BOTH';sc.world.color=(.06,.07,.08);sc.display.shading.background_type='WORLD';sc.view_settings.view_transform='Standard'
d=bpy.data.cameras.new('Comparison');cam=bpy.data.objects.new('Comparison',d);bpy.context.collection.objects.link(cam);sc.camera=cam;d.type='ORTHO';d.ortho_scale=8.8
cam.location=(0,12,0);cam.rotation_euler=(Vector((0,0,0))-cam.location).to_track_quat('-Z','Y').to_euler()
def label(text,pos,size=.19):
    curve=bpy.data.curves.new(text,'FONT');curve.body=text;curve.size=size;curve.align_x='CENTER';curve.align_y='CENTER'
    ob=bpy.data.objects.new(text,curve);bpy.context.collection.objects.link(ob);ob.location=pos;ob.rotation_euler=cam.rotation_euler;ob.color=(.88,.9,.9,1)
label('SOURCE  /  THREE CONNECTED PIECES',(-2.35,.6,-1.95),.14)
label('MC  /  MEASURED CUBE REBUILD',(2.35,.6,-1.95),.14)
label('ORANGE: FIXED MOUNT    BLUE: UPPER AXLE    CYAN: HANGING BAIL',(0,.6,2.15),.14)
sc.render.filepath=str(OUT/'preview/10-lever-structure.png');bpy.ops.render.render(write_still=True)
for name,angle in [('11-lever-structure-oblique.png',45),('12-lever-structure-side.png',90)]:
    for ob in content:ob.rotation_euler.z=math.radians(angle)
    sc.render.filepath=str(OUT/'preview'/name);bpy.ops.render.render(write_still=True)
bpy.ops.wm.save_as_mainfile(filepath=str(OUT/'lever_structure_comparison.blend'))
