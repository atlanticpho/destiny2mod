"""Authored player adaptations, not a copy of Mindbender's gun rig.

Mindbender melee_stock: hand dips/retracts at .125s, drives inward/up/forward
at .292s with forearm roll, then drops/retracts by .54-.625s. Reinterpret that
path on MC shoulders/elbows. Shoulder hips rotate with the torso; ground slam
has a separate server-triggered landing clip. Back up artist sources first.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy,json,math,sys,uuid,shutil
from pathlib import Path
from datetime import datetime
import numpy as np
from revise_arc_reference import rotation,euler_near,sample,key,write
from guardian_blockbench import import_project
R=_project_path(Path(__file__)).resolve().parents[1];ART=_project_path(R/'art/guardian_animations');OUT=_project_path(R/'src/main/resources/assets/destiny2mod/guardian_animations')
if '--author' not in sys.argv and '--poses-only' not in sys.argv:
 raise SystemExit('Use guardian_blockbench.py import to bake artist edits. This one-time authoring tool requires --author or --poses-only; --author adds a relative pelvis turn and must not be repeated.')
backup=ART/'backups'/('arc-expansion-'+datetime.now().strftime('%Y%m%d-%H%M%S'));backup.mkdir(parents=True)
for p in [ART/'guardian_arc_mc_rig.bbmodel',ART/'guardian_fists_mc_rig.bbmodel']:
 shutil.copy2(p,backup/p.name)
arc=json.loads((ART/'guardian_arc_mc_rig.bbmodel').read_text(encoding='utf-8'));combat=json.loads((ART/'guardian_fists_mc_rig.bbmodel').read_text(encoding='utf-8'))
groups={g['name']:g for g in arc['groups']}
strike=next(a for a in arc['animations'] if a['name']=='seismic_strike');bones={b['name']:b for b in strike['animators'].values()}
torso=copy.deepcopy(bones['torso']);pivot=np.array([0,12,0])
if '--poses-only' not in sys.argv:
 for name in ['leftLeg','rightLeg']:
  b=bones[name];old=copy.deepcopy(b['keyframes']);new=[];previous=np.zeros(3);origin=np.array(groups[name]['origin']);right=name=='rightLeg'
  for t in np.arange(0,22.01,.5):
   # Turn pelvis beneath the torso, then lead with the right hip/foot and let the left trail.
   w=float(np.interp(t,[0,2,4,9,12,17,22],[0,.35,1,1,.8,.25,0]));w=w*w*(3-2*w)
   yaw=-44*w;turn=rotation([0,yaw,0]);pos=np.array(sample([k for k in old if k['channel']=='position'],t));rot=sample([k for k in old if k['channel']=='rotation'],t)
   translated=pivot+turn@(origin+pos-pivot)-origin
   translated+=np.array([-.65 if right else .25,0,-1.05 if right else .45])*w
   angles=euler_near(turn@rotation(rot),previous);previous=angles
   if t==22:translated=np.zeros(3);angles=np.zeros(3)
   new.extend([key(float(t),'position',translated),key(float(t),'rotation',angles)])
  b['keyframes']=new
write(ART/'guardian_arc_mc_rig.bbmodel',arc)
import_project(ART/'guardian_arc_mc_rig.bbmodel',OUT,{'pulse_throw':26,'seismic_strike':22})
# Rapid super charge follows the corrected pelvis movement too.
rapid=copy.deepcopy(strike);rapid.update(name='fists_punch',length=.6,uuid=str(uuid.uuid4()))
for b in rapid['animators'].values():
 old=copy.deepcopy(b['keyframes']);b['keyframes']=[]
 for ch in ['position','rotation']:
  frames=[k for k in old if k['channel']==ch]
  if frames:
   for t in np.arange(0,12.01,.5):b['keyframes'].append(key(float(t),ch,sample(frames,float(np.interp(t,[0,1.5,5,8,12],[0,6,9,14,22])))))

# t, hip drop, torso lean, torso yaw, right arm pitch/elbow, left arm pitch/elbow.
poses={
 'fists_cast':[(0,0,0,0,0,0,0,0),(3,1,5,0,135,50,135,50),(5,.8,-8,0,155,25,155,25),(8,5.8,63,0,35,0,35,0),(10,5.8,60,0,35,0,35,0),(14,1.5,15,0,35,60,35,60),(18,0,0,0,0,0,0,0)],
 'basic_melee':[(0,0,0,0,0,0,0,0),(2,.3,4,8,24,85,22,65),(3,.7,8,12,36,95,28,65),(6,1,18,-22,106,18,32,78),(7,.8,15,-18,96,22,28,70),(10,.3,5,-5,28,65,18,35),(12,0,0,0,0,0,0,0)],
 'fists_slam':[(0,0,0,0,30,65,30,65),(2,.4,4,0,125,45,125,45),(5,0,-8,0,165,15,165,15),(9,.8,16,0,125,25,125,25),(12,2.5,40,0,56,8,56,8),(16,3,48,0,40,5,40,5),(39,3,48,0,40,5,40,5),(40,0,0,0,0,0,0,0)],
 'fists_land':[(0,3,48,0,40,5,40,5),(1.5,5.8,63,0,35,0,35,0),(3,5.8,60,0,35,0,35,0),(5,4.5,40,0,35,30,35,30),(8,1,12,0,32,65,32,65),(10,0,0,0,0,0,0,0)],
 'thunderclap_charge':[(0,0,0,0,0,0,0,0),(4,1.6,10,22,20,105,55,80),(10,2,14,30,18,115,60,85),(38,2.2,16,33,16,118,62,85),(40,2.2,16,33,16,118,62,85)],
 'thunderclap_release':[(0,2.2,16,33,16,118,62,85),(2,3,30,-25,110,8,45,80),(4,3,28,-22,105,12,42,75),(7,1.8,15,-10,65,50,38,70),(11,.5,5,0,30,60,25,45),(14,0,0,0,0,0,0,0)]}
lengths={'basic_melee':12,'fists_cast':18,'fists_punch':12,'fists_slam':40,'fists_land':10,'fists_idle':40}
extra=[]
for name,rows in poses.items():
 length=rows[-1][0];a=dict(uuid=str(uuid.uuid4()),name=name,length=length/20,loop='once',animators={},snapping=20);previous={n:np.zeros(3) for n in groups}
 for t in np.arange(0,length+.01,.5):
  drop,lean,yaw,r,re,l,le=[float(np.interp(t,[p[0] for p in rows],[p[i] for p in rows])) for i in range(1,8)]
  body=rotation([-lean,yaw,0]);offset=np.array([0,-drop,0]);neutral=not any([drop,lean,yaw,r,re,l,le])
  thigh=math.degrees(math.acos(max(.1,(12-drop)/12)))
  for bone,g in groups.items():
   b=a['animators'].setdefault(g['uuid'],dict(name=bone,type='bone',keyframes=[]))
   if bone.endswith('__bend'):
    angle=re if bone=='rightArm__bend' else le if bone=='leftArm__bend' else -2*thigh if 'Leg' in bone else 0
    b['keyframes'].append(key(float(t),'rotation',[angle,0,0]));continue
   origin=np.array(g['origin'])
   if bone.endswith('Leg'):
    m=rotation([thigh,0,0]);pos=offset.copy()
   else:
    pos=pivot+body@(origin-pivot)+offset-origin;m=body
    if bone.endswith('Arm'):
     right=bone=='rightArm';roll=float(np.interp(t,[0,3,6,10,12],[0,-10,32,8,0])) if name=='basic_melee' and right else 0
     m=body@rotation([r if right else l,-8 if right else 8,roll])
    elif bone=='head':m=body@rotation([lean*.4,-yaw*.4,0])
   angles=euler_near(m,previous[bone]);previous[bone]=angles
   if neutral:pos=np.zeros(3);angles=np.zeros(3)
   b['keyframes'].extend([key(float(t),'position',pos),key(float(t),'rotation',angles)])
 if name.startswith('thunderclap'):extra.append(a)
 else:combat['animations']=[x for x in combat['animations'] if x['name']!=name]+[a]
combat['animations']=[rapid if a['name']=='fists_punch' else a for a in combat['animations']]
write(ART/'guardian_fists_mc_rig.bbmodel',combat);import_project(ART/'guardian_fists_mc_rig.bbmodel',OUT,lengths)
thunder=copy.deepcopy(arc);thunder['name']='Thunderclap charge and release';thunder['animations']=extra
# Keep the historical editor project separate from the source-bound in-game clips.
write(ART/'guardian_thunderclap_mc_rig.bbmodel',thunder)
print('Backed up authored sources:',backup)
