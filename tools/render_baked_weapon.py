import bpy,sys
from mathutils import Vector
from pathlib import Path
args=sys.argv[sys.argv.index('--')+1:]
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=str(Path(args[0]).resolve()))
points=[o.matrix_world@Vector(c) for o in bpy.context.scene.objects if o.type=='MESH' for c in o.bound_box]
lo=Vector([min(p[i] for p in points) for i in range(3)]);hi=Vector([max(p[i] for p in points) for i in range(3)]);center=(lo+hi)*.5;extent=max(hi-lo)
cam=bpy.data.cameras.new('Camera');ob=bpy.data.objects.new('Camera',cam);bpy.context.collection.objects.link(ob);ob.location=center+Vector((1.2,-.6,.65))*extent;ob.rotation_euler=(center-ob.location).to_track_quat('-Z','Y').to_euler();cam.type='ORTHO';cam.ortho_scale=extent*1.5;bpy.context.scene.camera=ob
for i,loc in enumerate([(1,-2,3),(-2,1,2)]):
 light=bpy.data.lights.new('Area'+str(i),'AREA');light.energy=120;light.shape='DISK';light.size=2;obj=bpy.data.objects.new(light.name,light);bpy.context.collection.objects.link(obj);obj.location=center+Vector(loc);obj.rotation_euler=(center-obj.location).to_track_quat('-Z','Y').to_euler()
s=bpy.context.scene;s.render.engine='CYCLES';s.cycles.samples=16;s.render.resolution_x=1000;s.render.resolution_y=640;s.render.resolution_percentage=100;s.render.film_transparent=True;s.render.filepath=str(Path(args[1]).resolve());bpy.ops.render.render(write_still=True)
