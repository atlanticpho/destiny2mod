"""Inspect and render the user's unmodified DARE Walker import in Blender."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy, json, math
from pathlib import Path
from mathutils import Vector

OUT=_project_path(Path(__file__).resolve().parents[2]/'art/enemies/fallen_walker/reference')
OUT.mkdir(parents=True,exist_ok=True)
meshes=[o for o in bpy.data.objects if o.type=='MESH' and o.data.polygons]
report={'blender':bpy.app.version_string,'meshes':[],'armatures':[],'actions':[]}
points=[]
for o in meshes:
    vs=[o.matrix_world@v.co for v in o.data.vertices];points+=vs
    lo=[min(v[i] for v in vs) for i in range(3)];hi=[max(v[i] for v in vs) for i in range(3)]
    report['meshes'].append({'name':o.name,'vertices':len(vs),'faces':len(o.data.polygons),'min':lo,'max':hi,
        'materials':[m.name if m else None for m in o.data.materials],
        'vertex_groups':[g.name for g in o.vertex_groups]})
for o in bpy.data.objects:
    if o.type=='ARMATURE':
        report['armatures'].append({'name':o.name,'bones':[{'name':b.name,'parent':b.parent.name if b.parent else None,
            'head':list(o.matrix_world@b.head_local),'tail':list(o.matrix_world@b.tail_local)} for b in o.data.bones]})
report['actions']=[a.name for a in bpy.data.actions]
lo=Vector([min(v[i] for v in points) for i in range(3)]);hi=Vector([max(v[i] for v in points) for i in range(3)])
report['bounds']={'min':list(lo),'max':list(hi)}
(OUT/'source_inventory.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
print('WALKER_INVENTORY',len(meshes),'bounds',list(lo),list(hi),'armatures',len(report['armatures']),'actions',report['actions'],flush=True)
center=(lo+hi)/2;size=max(hi-lo)
scene=bpy.context.scene
scene.render.engine='CYCLES';scene.cycles.samples=24
scene.render.resolution_x=1200;scene.render.resolution_y=900;scene.render.resolution_percentage=100
scene.world.color=(.2,.2,.2)
world=scene.world;world.use_nodes=True;world.node_tree.nodes.get('Background').inputs[0].default_value=(.12,.15,.20,1)
world.node_tree.nodes.get('Background').inputs[1].default_value=.6
for o in list(bpy.data.objects):
    if o.type in ('CAMERA','LIGHT'):bpy.data.objects.remove(o,do_unlink=True)
for name,offset,power,scale in [('key',(1,-1.5,2),1800,1),('fill',(-1,.3,1),1400,1.2),('rim',(0,1.4,2),2200,.7)]:
    data=bpy.data.lights.new(name,'AREA');data.energy=power*size*size/9;data.shape='DISK';data.size=size*scale
    o=bpy.data.objects.new(name,data);scene.collection.objects.link(o);o.location=center+Vector(offset)*size
    o.rotation_euler=(center-o.location).to_track_quat('-Z','Y').to_euler()
camera=bpy.data.cameras.new('Reference camera');obj=bpy.data.objects.new('Reference camera',camera);scene.collection.objects.link(obj);scene.camera=obj
camera.type='ORTHO';camera.ortho_scale=size*1.2
for label,offset in [('source_three_quarter',(1.15,-1.5,.9)),('source_top',(0,0,2)),('source_other_side',(-1.3,1.4,.7))]:
    obj.location=center+Vector(offset)*size;obj.rotation_euler=(center-obj.location).to_track_quat('-Z','Y').to_euler()
    scene.render.filepath=str(OUT/(label+'.png'));bpy.ops.render.render(write_still=True)
