"""Authored Fists of Havoc / basic punch poses, with attached joints in the flat MC rig."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy,json,uuid
from pathlib import Path
import numpy as np
from revise_arc_reference import rotation,euler_near,key,write
from guardian_blockbench import import_project
ROOT=_project_path(Path(__file__)).resolve().parents[1]
# Artist-edited projects are authoritative: rebake without regenerating poses.
existing=_project_path(ROOT/'art/guardian_animations/guardian_fists_mc_rig.bbmodel')
if existing.exists():
    import_project(existing, _project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations'), {'basic_melee':12,'fists_cast':18,'fists_punch':12,'fists_slam':40,'fists_land':10,'fists_idle':40})
    raise SystemExit(0)
durations={'basic_melee':12,'fists_cast':18,'fists_punch':12,'fists_slam':20,'fists_idle':40}
# time, hip drop, forward lean, torso yaw, right upper arm, right elbow, left upper arm, left elbow
poses={
 'basic_melee':[(0,0,0,0,0,0,0,0),(2,.3,6,12,20,85,25,55),(4,.7,15,-24,88,5,35,75),(6,.5,10,-18,72,15,30,60),(9,0,0,0,20,30,15,25),(12,0,0,0,0,0,0,0)],
 'fists_punch':[(0,.4,4,5,25,75,35,75),(2,1,15,10,35,85,40,80),(4,1.3,28,-28,90,5,45,80),(6,1.1,22,-20,82,15,40,70),(8,.5,8,-5,45,55,35,65),(10,0,0,0,0,0,0,0)],
 'fists_cast':[(0,0,0,0,0,0,0,0),(3,1,5,0,135,50,135,50),(5,1,10,0,150,35,150,35),(8,5,36,0,72,5,72,5),(10,5,32,0,60,15,60,15),(14,1,8,0,30,70,30,70),(18,0,0,0,0,0,0,0)],
 'fists_slam':[(0,.5,4,0,30,65,30,65),(3,.2,0,0,150,25,150,25),(5,.5,8,0,160,15,160,15),(8,6,38,0,78,0,78,0),(11,6,34,0,60,10,60,10),(15,2,18,0,35,50,35,50),(20,0,0,0,0,0,0,0)],
 'fists_idle':[(0,.5,4,0,30,70,30,70),(20,.6,5,0,32,68,28,72),(40,.5,4,0,30,70,30,70)]}

project=json.loads((_project_path(ROOT/'art/guardian_animations/guardian_arc_mc_rig.bbmodel')).read_text(encoding='utf-8'))
project['name']='Guardian basic melee and Fists of Havoc';project['animations']=[]
groups={g['name']:g for g in project['groups']}
for name,length in durations.items():
    anim=dict(uuid=str(uuid.uuid4()),name=name,length=length/20,loop='loop' if name=='fists_idle' else 'once',animators={},snapping=20)
    previous={n:np.zeros(3) for n in groups}
    for t in np.arange(0,length+.01,.5):
        d,lean,yaw,r,re,l,le=[np.interp(t,[p[0] for p in poses[name]],[p[i] for p in poses[name]]) for i in range(1,8)]
        body=rotation([-lean,yaw,0]);pivot=np.array([0,12,0]);offset=np.array([0,-d,0])
        for bone,g in groups.items():
            if name=='fists_idle' and 'Leg' in bone:continue
            a=anim['animators'].setdefault(g['uuid'],dict(name=bone,type='bone',keyframes=[]))
            if bone.endswith('__bend'):
                angle=re if bone=='rightArm__bend' else le if bone=='leftArm__bend' else -d*11 if 'Leg' in bone else 0
                a['keyframes'].append(key(float(t),'rotation',[angle,0,0]));continue
            origin=np.array(g['origin']);m=body
            if bone.endswith('Leg'):
                m=rotation([d*6,0,0]);pos=offset
            else:
                pos=pivot+body@(origin-pivot)+offset-origin
                if bone.endswith('Arm'):
                    right=bone=='rightArm';m=body@rotation([r if right else l,-12 if right else 12,8 if right else -8])
                    if name!='fists_idle' and t in (0,length) and not any(poses[name][0 if t==0 else -1][1:]):m=np.eye(3)
                elif bone=='head':m=body@rotation([lean*.65,-yaw*.65,0])
            angles=euler_near(m,previous[bone]);previous[bone]=angles
            a['keyframes'].extend([key(float(t),'position',pos),key(float(t),'rotation',angles)])
    project['animations'].append(anim)
# Preserve the artist-edited rapid shoulder charge when regenerating the other sample clips.
existing=_project_path(ROOT/'art/guardian_animations/guardian_fists_mc_rig.bbmodel')
if existing.exists():
    accepted=json.loads(existing.read_text(encoding='utf-8'))
    charge=next((a for a in accepted['animations'] if a['name']=='fists_punch'),None)
    if charge is not None:
        project['animations']=[copy.deepcopy(charge) if a['name']=='fists_punch' else a for a in project['animations']]
write(existing,project)
import_project(_project_path(ROOT/'art/guardian_animations/guardian_fists_mc_rig.bbmodel'),_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations'),durations)
