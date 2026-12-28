"""Render source poses on original geometry; no authored motion or hand IK."""
from source_export_guards import require_current_pose_decoder
require_current_pose_decoder()
import bpy
import json
import math
import numpy as np
from pathlib import Path
import sys
from mathutils import Matrix, Quaternion, Vector

root=Path(sys.argv[sys.argv.index('--')+1]);tag=sys.argv[sys.argv.index('--')+2]
source=root/'source';out=root/'review'/tag;out.mkdir(exist_ok=True)
read=lambda p:json.loads(p.read_text(encoding='utf-8-sig'))
rig=read(root/'converted/rig.json')['source'];fp=read(source/'first_person_skeleton.json')
hashes={int(b['hash'],16):b['index'] for b in fp}
indices=[hashes[int(b['hash'],16)] for b in rig]
poses=np.load(root/'animation_research/decoded'/f'{tag}.npz')['object_poses']
def matrix(q,p,s=1):
    m=Quaternion((q[3],q[0],q[1],q[2])).to_matrix().to_4x4()
    for i in range(3):
        for j in range(3):m[i][j]*=s
    m.translation=Vector(p);return m
bind=[matrix(b['rotation'],b['position'],b['scale']).inverted() for b in rig]
parts=[]
for path in (source/'models').glob('*.json'):
    rows=read(path)
    if isinstance(rows,dict):rows=[rows]
    for part in rows:
        ob=bpy.data.objects.get(f'{path.stem}_{part["index"]}')
        if ob and not ob.hide_render:parts.append((ob,part))
scene=bpy.context.scene;scene.cycles.samples=8
scene.render.resolution_x=700;scene.render.resolution_y=500
scene.camera.location=(0,0,0)
scene.camera.rotation_euler=Vector((1,0,0)).to_track_quat('-Z','Y').to_euler()
scene.camera.data.type='PERSP';scene.camera.data.angle=math.radians(80)
for frame in sorted(set([0,len(poses)//5,2*len(poses)//5,3*len(poses)//5,4*len(poses)//5,len(poses)-1])):
    pose=poses[frame];cam=matrix(pose[2,:4],pose[2,4:7],pose[2,7]).inverted()
    deform=[cam@matrix(pose[i,:4],pose[i,4:7],pose[i,7])@b for i,b in zip(indices,bind)]
    for ob,part in parts:
        for vertex,p,weight in zip(ob.data.vertices,part['positions'],part['weights']):
            bone=next(int(i) for i,w in zip(weight['indices'],weight['values']) if w>0)
            vertex.co=deform[bone]@Vector(p)
        ob.data.update()
    scene.render.filepath=str(out/f'frame_{frame:03d}.png');bpy.ops.render.render(write_still=True)
print('NATIVE_REVIEW_COMPLETE',out)
