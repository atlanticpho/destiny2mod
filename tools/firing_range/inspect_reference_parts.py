"""Render native geometry separately so silhouette decisions have inspectable evidence."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy,json,math,sys
from pathlib import Path
from mathutils import Vector
ROOT=_project_path(Path(__file__).resolve().parents[2]/'art/firing_range/source_24238629')
OUT=_project_path(ROOT/'parts_review');OUT.mkdir(exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False)
args=sys.argv[sys.argv.index('--')+1:] if '--' in sys.argv else []
tags=args[1:] if args else ['80B03168','80B02E69','80B02E72','80B03618','80B02DFD','80B02B69']
folder='entities_review' if args and args[0]=='entities' else 'meshes'
if args:OUT=OUT/args[0];OUT.mkdir(exist_ok=True)
for i,tag in enumerate(tags):
    d=json.loads((_project_path(ROOT/folder/f'{tag}.json')).read_text(encoding='utf-8-sig'));vs=[];fs=[]
    for p in d['parts']:
        ids={v:k+len(vs) for k,v in enumerate(p['vertex_indices'])};vs+=p['positions'];fs += [[ids[v] for v in tri] for tri in p['triangles']]
    lo=Vector(tuple(min(v[a] for v in vs) for a in range(3)));hi=Vector(tuple(max(v[a] for v in vs) for a in range(3)))
    scale=4/max(hi-lo);centre=(lo+hi)*.5
    vs=[tuple((Vector(v)-centre)*scale) for v in vs]
    m=bpy.data.meshes.new(tag);m.from_pydata(vs,[],fs);m.update();o=bpy.data.objects.new(tag,m);bpy.context.collection.objects.link(o)
    o.location=((i%3)*6,(i//3)*6,2);o.color=(.58,.64,.65,1)
    t=bpy.data.curves.new(tag,'FONT');t.body=tag;t.size=.35;t.align_x='CENTER'
    label=bpy.data.objects.new(tag+' label',t);bpy.context.collection.objects.link(label);label.location=(i%3*6,i//3*6-2.5,0)
    print(tag,'native dimensions',list(hi-lo))
s=bpy.context.scene;s.render.engine='BLENDER_WORKBENCH';s.render.resolution_x=1800;s.render.resolution_y=1200;s.render.resolution_percentage=100
s.display.shading.light='STUDIO';s.display.shading.color_type='OBJECT';s.display.shading.show_cavity=True;s.display.shading.cavity_type='BOTH'
s.world.color=(.04,.045,.05);s.display.shading.background_type='WORLD';s.view_settings.view_transform='Standard'
c=bpy.data.cameras.new('Reference');o=bpy.data.objects.new('Reference',c);bpy.context.collection.objects.link(o);s.camera=o;c.type='ORTHO';c.ortho_scale=21
for name,pos in [('front',(12,-19,18)),('rear',(-5,26,17))]:
    o.location=pos;o.rotation_euler=(Vector((6,3,1))-o.location).to_track_quat('-Z','Y').to_euler();s.render.filepath=str(OUT/f'{name}.png');bpy.ops.render.render(write_still=True)
bpy.ops.wm.save_as_mainfile(filepath=str(OUT/'reference_parts.blend'))
