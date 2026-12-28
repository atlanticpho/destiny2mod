"""Separate editable Hunter/Warlock rig; never rewrites artist-owned Titan projects.

One-off generator: it rebuilds the remaining clips from the table below and therefore destroys
hand-authored keyframes in `guardian_hunter_warlock_mc_rig.bbmodel`. Do NOT re-run it
after editing the project in Blockbench. For hand edits use
`guardian_blockbench.py import --hunter-warlock` instead.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json,uuid,math
import numpy as np
from revise_arc_reference import rotation,euler_near,key,write
from guardian_blockbench import import_project
r=_project_path(Path(__file__)).resolve().parents[1]
p=json.loads((_project_path(r/'art/guardian_animations/guardian_arc_mc_rig.bbmodel')).read_text(encoding='utf-8'));p['name']='Guardian Hunter and Warlock Arc';p['animations']=[]
groups={g['name']:g for g in p['groups']}
# tick, hip drop, pitch, yaw, right arm, elbow, left arm, elbow
poses={
'hunter_dodge':[(0,0,0,0,0,0,0,0),(2,4,-35,0,50,95,65,100),(5,7,-110,0,60,115,70,115),(8,7,-220,0,70,105,65,110),(11,4,-330,0,40,70,45,75),(14,0,-360,0,0,0,0,0)],
'rift_cast':[(0,0,0,0,0,0,0,0),(5,2,-15,18,40,90,30,60),(10,5,-30,8,70,20,45,60),(16,6,-36,0,25,5,45,45),(20,3,-15,0,20,20,20,20),(24,0,0,0,0,0,0,0)],
'combination_blow':[(0,0,0,0,0,0,0,0),(3,1,-10,25,30,95,40,80),(6,2,-18,-32,90,5,35,85),(8,1.5,-12,-20,75,20,40,70),(11,.5,-5,0,25,50,20,35),(14,0,0,0,0,0,0,0)],
'ball_lightning':[(0,0,0,0,0,0,0,0),(3,.5,4,22,30,105,30,50),(6,1,-8,-15,85,45,30,60),(7,1,-12,-20,95,5,25,50),(10,.5,-5,-8,75,20,15,30),(14,0,0,0,0,0,0,0)],
'storm_cast':[(0,0,0,0,0,0,0,0),(5,1,10,0,50,95,50,95),(10,-1,5,0,100,55,100,55),(15,-2,0,0,70,35,70,35),(20,-1,0,0,60,40,60,40)],
'storm_idle':[(0,-1,0,0,60,40,60,40),(20,-1.3,3,0,64,35,56,45),(40,-1,0,0,60,40,60,40)],
'storm_attack':[(0,-1,0,0,60,40,60,40),(3,-1,-8,-8,95,15,85,20),(6,-1,-10,5,90,10,95,12),(10,-1,0,0,60,40,60,40)],
'hunter_jump':[(0,0,0,0,0,0,0,0),(4,1,-8,0,35,50,25,50),(8,.5,0,0,20,25,30,30),(16,0,0,0,0,0,0,0)],
'warlock_glide':[(0,0,0,0,0,0,0,0),(6,-.4,10,0,15,20,15,20),(50,-.4,10,0,15,20,15,20),(60,0,0,0,0,0,0,0)]}
durations={n:pts[-1][0] for n,pts in poses.items()}
for name,pts in poses.items():
 length=durations[name];anim=dict(uuid=str(uuid.uuid4()),name=name,length=length/20,loop='loop' if name.endswith('idle') else 'once',snapping=20,animators={});previous={n:np.zeros(3) for n in groups}
 for t in np.arange(0,length+.01,.5):
  d,pitch,yaw,ra,re,la,le=[np.interp(t,[v[0] for v in pts],[v[i] for v in pts]) for i in range(1,8)]
  body=rotation([pitch,yaw,0]);pivot=np.array([0,12,0]);offset=np.array([0,-d,0])
  for bone,g in groups.items():
   if name.endswith('idle') and 'Leg' in bone:continue
   a=anim['animators'].setdefault(g['uuid'],dict(name=bone,type='bone',keyframes=[]))
   if bone.endswith('__bend'):
    angle=re if bone=='rightArm__bend' else le if bone=='leftArm__bend' else -max(0,d)*9 if 'Leg' in bone else 0
    a['keyframes'].append(key(float(t),'rotation',[angle,0,0]));continue
   origin=np.array(g['origin']);pos=pivot+body@(origin-pivot)+offset-origin;m=body
   if bone.endswith('Leg'):
    if name=='hunter_dodge':m=body@rotation([65*math.sin(math.pi*t/length),0,0])
    else:m=rotation([max(0,d)*5*(1 if bone=='rightLeg' else .7),yaw*.5,0]);pos=offset
   elif bone.endswith('Arm'):
    right=bone=='rightArm';spread=35 if name.startswith('storm') else 25 if name=='warlock_glide' else 9
    m=body@rotation([ra if right else la,-12 if right else 12,spread if right else -spread])
   elif bone=='head' and name!='hunter_dodge':m=body@rotation([-pitch*.6,-yaw*.6,0])
   angles=euler_near(m,previous[bone]);previous[bone]=angles;a['keyframes'].extend([key(float(t),'position',pos),key(float(t),'rotation',angles)])
 p['animations'].append(anim)
out=_project_path(r/'art/guardian_animations/guardian_hunter_warlock_mc_rig.bbmodel');write(out,p);import_project(out,r/'src/main/resources/assets/destiny2mod/guardian_animations',durations)
# Wire only newly authored clips, leave accepted Titan IDs unchanged.
f=r/'src/main/java/com/atlanticpho/destiny2mod/client/GuardianActionClient.java';s=f.read_text(encoding='utf-8').replace('packet.action()>22','packet.action()>35')
line='    private static String clipFor(AbstractClientPlayer player,int action) {'
s=s.replace(line,line+'\n'+''.join(f'        if(action=={i})return "{n}";\n' for i,n in enumerate(poses,23)))
# Two idle/cast pairs already ordered in the project to match action IDs.
s=s.replace('packet.action()!=3&&packet.action()!=4&&packet.action()!=7','packet.action()!=23&&packet.action()!=24&&packet.action()!=3&&packet.action()!=4&&packet.action()!=7')
s=s.replace('if(packet.action()==7||','if(packet.action()==23||packet.action()==24||packet.action()==7||')
s=s.replace('return actionKind(p)==9||','return (actionKind(p)>=23&&actionKind(p)<=33)||actionKind(p)==9||')
f.write_text(s,encoding='utf-8')
f=r/'src/main/java/com/atlanticpho/destiny2mod/client/animation/GuardianMotionClips.java';s=f.read_text(encoding='utf-8').replace('List.of("air_jump",','List.of('+','.join('"'+n+'"' for n in poses)+',"air_jump",');f.write_text(s,encoding='utf-8')
