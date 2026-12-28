"""Blender review of original map geometry. Diagnostic colours, not restored game materials."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy,json,math
from pathlib import Path
from mathutils import Vector,Quaternion
ROOT=_project_path(Path(__file__).resolve().parents[2]/'art/firing_range/source_24238629')
read=lambda p:json.loads(p.read_text(encoding='utf-8-sig'))
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False)
bounds={(r['map'],r['index']):r for r in read(_project_path(ROOT/'instance_bounds.json'))}
cache={};objects=[]
for group in read(_project_path(ROOT/'static_instances.json')):
    if group['hash']!='80B038C0': continue
    for inst in group['instances']:
        bound=bounds.get((group['hash'],inst['index']))
        if not bound or bound['max'][2]<-260 or bound['min'][2]>-190: continue
        if bound['min'][0]>-120 or bound['max'][0]<-245 or bound['min'][1]>20 or bound['max'][1]<-145:continue
        tag=inst['mesh']
        if tag not in cache:
            vertices=[];faces=[]
            for part in read(_project_path(ROOT/'meshes'/f'{tag}.json'))['parts']:
                ids={v:i+len(vertices) for i,v in enumerate(part['vertex_indices'])}
                vertices+=part['positions'];faces += [[ids[i] for i in tri] for tri in part['triangles']]
            mesh=bpy.data.meshes.new(tag);mesh.from_pydata(vertices,[],faces);mesh.update();cache[tag]=mesh
        obj=bpy.data.objects.new(f"{tag}_{inst['index']}",cache[tag]);bpy.context.collection.objects.link(obj)
        obj.location=inst['position'];q=inst['rotation'];obj.rotation_mode='QUATERNION';obj.rotation_quaternion=Quaternion((q[3],q[0],q[1],q[2]));obj.scale=(inst['scale'],)*3
        obj.color=(.35+(int(tag[-2:],16)%60)/150,.40+(int(tag[-4:-2],16)%50)/150,.45,1)
        obj['source_bounds']=json.dumps(bound);objects.append(obj)
scene=bpy.context.scene
scene.render.engine='BLENDER_WORKBENCH';scene.render.resolution_x=1600;scene.render.resolution_y=1000;scene.render.resolution_percentage=100
sh=scene.display.shading;sh.light='STUDIO';sh.studio_light='paint.sl';sh.color_type='OBJECT';sh.show_shadows=True;sh.show_cavity=True;sh.cavity_type='BOTH';sh.show_specular_highlight=True;sh.background_type='WORLD';scene.world.color=(.025,.028,.035)
scene.view_settings.view_transform='Standard'
camdata=bpy.data.cameras.new('Source review camera');cam=bpy.data.objects.new('Source review camera',camdata);bpy.context.collection.objects.link(cam);scene.camera=cam;camdata.clip_start=.05;camdata.clip_end=500
def camera(position,target):cam.location=position;cam.rotation_euler=(Vector(target)-cam.location).to_track_quat('-Z','Y').to_euler()
camera((-184.5,-30,-234.7),(-184.5,-95,-232));camdata.lens=24
scene.render.filepath=str(_project_path(ROOT/'source_interior.png'));bpy.ops.render.render(write_still=True)
bpy.ops.wm.save_as_mainfile(filepath=str(_project_path(ROOT/'shooting_range_source.blend')))
for obj in objects:
    b=json.loads(obj['source_bounds'])
    if b['min'][2]>-231:obj.hide_render=True
camera((-184.5,-71,-145),(-184.5,-71,-238));camdata.type='ORTHO';camdata.ortho_scale=140
scene.render.filepath=str(_project_path(ROOT/'source_floor_plan.png'));bpy.ops.render.render(write_still=True)
print('Original instances imported:',len(objects))
