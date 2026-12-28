"""Build the right-shoulder reference revision and the editable pulse grenade cube asset.

Uses the accepted barricade's local poses, including independently positioned shoulders.
Run once per revision; a timestamped backup is made before replacing the arc project.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
import json
import math
import shutil
import uuid
from datetime import datetime
from pathlib import Path
import numpy as np
from guardian_blockbench import bake_keys, import_project

ROOT=_project_path(Path(__file__)).resolve().parents[1]
ART=_project_path(ROOT/'art/guardian_animations')
CLIPS=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations')

def write(path,data):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(data,indent=2)+'\n',encoding='utf-8')

def rotation(v):
    x,y,z=map(math.radians,v)
    rx=np.array([[1,0,0],[0,math.cos(x),-math.sin(x)],[0,math.sin(x),math.cos(x)]])
    ry=np.array([[math.cos(y),0,math.sin(y)],[0,1,0],[-math.sin(y),0,math.cos(y)]])
    rz=np.array([[math.cos(z),-math.sin(z),0],[math.sin(z),math.cos(z),0],[0,0,1]])
    return rz@ry@rx

def sample(keys,t):
    frames=bake_keys(keys)
    return [float(np.interp(t,[f[0] for f in frames],[f[i] for f in frames])) for i in range(1,4)]

def key(t,channel,v):
    return dict(uuid=str(uuid.uuid4()),channel=channel,time=t/20,interpolation='linear',data_points=[dict(zip(('x','y','z'),map(float,v)))])

def euler_near(matrix,previous):
    # Rz Ry Rx, matching Blockbench free. Select equivalent angles continuously.
    y=math.asin(float(np.clip(-matrix[2,0],-1,1)))
    x=math.atan2(matrix[2,1],matrix[2,2]);z=math.atan2(matrix[1,0],matrix[0,0])
    base=np.degrees([x,y,z]);alternative=np.array([base[0]+180,180-base[1],base[2]+180])
    options=[v+360*np.round((previous-v)/360) for v in [base,alternative]]
    return min(options,key=lambda v:np.linalg.norm(v-previous))

def forward_strike(strike,groups):
    """Whole body pitches about the pelvis; legs trail until the landing phase.

    Bake the common transform into each root bone instead of animating the unsafe
    PlayerRenderer world root. Knee flexion remains local to the thigh.
    """
    lean_times=[0,2,4,6,9,11,14,18,22]
    lean_angles=[0,-24,-44,-52,-50,-44,-25,-8,0]
    pivot=np.array([0,12,0])
    for b in strike['animators'].values():
        name=b['name'];old=copy.deepcopy(b['keyframes']);new=[];previous=np.zeros(3)
        bend=name.endswith('__bend')
        if bend and not name.endswith('Leg__bend'):continue
        for t in np.arange(0,22.01,.5):
            w=min(1,t/2,max(0,(15-t)/4));w=w*w*(3-2*w)
            rkeys=[k for k in old if k['channel']=='rotation'];rot=np.array(sample(rkeys,t))
            if bend:
                target=np.array([-55 if name.startswith('right') else -75,0,0])
                new.append(key(float(t),'rotation',rot*(1-w)+target*w));continue
            pos=np.array(sample([k for k in old if k['channel']=='position'],t))
            if name.endswith('Leg'):
                right=name.startswith('right')
                rot=rot*(1-w)+np.array([-20 if right else -35,-8 if right else 8,8 if right else -8])*w
                pos=pos*(1-w)+np.array([0,-1.5,2 if right else 1])*w
            origin=np.array(groups[name]['origin'])
            lean=rotation([np.interp(t,lean_times,lean_angles),0,0])
            translated=pivot+lean@(origin+pos-pivot)-origin
            angles=euler_near(lean@rotation(rot),previous)
            if t==22:angles=np.zeros(3) # Exact neutral endpoint for the runtime fade.
            previous=angles
            new.extend([key(float(t),'position',translated),key(float(t),'rotation',angles)])
        b['keyframes']=new

def animations():
    current=ART/'guardian_arc_mc_rig.bbmodel'
    backup=ART/'backups'/('arc-revision-'+datetime.now().strftime('%Y%m%d-%H%M%S'))
    backup.mkdir(parents=True)
    for p in [current,CLIPS/'pulse_throw.json',CLIPS/'seismic_strike.json']:shutil.copy2(p,backup/p.name)
    project=json.loads(current.read_text(encoding='utf-8'))
    accepted=json.loads((ART/'guardian_barricades_mc_rig.bbmodel').read_text(encoding='utf-8'))
    reference=next(a for a in accepted['animations'] if a['name']=='barricade')
    by_name={g['name']:g for g in accepted['groups']}
    # Copy the accepted rig too: UUIDs, elbow pivots and scene structure remain identical.
    project['groups']=copy.deepcopy(accepted['groups']);project['outliner']=copy.deepcopy(accepted['outliner']);project['elements']=copy.deepcopy(accepted['elements'])
    strike=copy.deepcopy(reference);strike.update(uuid=str(uuid.uuid4()),name='seismic_strike',length=1.1,animators={})
    def mirror_name(name):return name.replace('left','RIGHT').replace('right','left').replace('RIGHT','right')
    # Short gather, shoulder drive, planted recovery. No authored world-space teleport.
    dest=[0,2,4,6,9,12,17,22];source=[0,6,9,13,16,18,24,30]
    for animator in reference['animators'].values():
        name=mirror_name(animator['name']);new=dict(name=name,type='bone',keyframes=[])
        for channel in ('position','rotation'):
            keys=[k for k in animator['keyframes'] if k['channel']==channel]
            if not keys:continue
            for t in np.arange(0,22.01,.5):
                v=sample(keys,float(np.interp(t,dest,source)))
                v=[-v[0],v[1],v[2]] if channel=='position' else [v[0],-v[1],-v[2]]
                new['keyframes'].append(key(float(t),channel,v))
        strike['animators'][by_name[name]['uuid']]=new
    forward_strike(strike,by_name)
    throw=copy.deepcopy(next(a for a in project['animations'] if a['name']=='pulse_throw'))
    torso=next(a for a in throw['animators'].values() if a['name']=='torso')
    t_rot=[k for k in torso['keyframes'] if k['channel']=='rotation'];t_pos=[k for k in torso['keyframes'] if k['channel']=='position']
    pivot=np.array([0,24,0])
    # The preview uses six independent root groups. Rotating the chest does NOT move
    # shoulders automatically: bake their attachments, not just upper-arm angles.
    for animator in throw['animators'].values():
        if animator['name'] not in ('head','leftArm','rightArm'):continue
        origin=np.array(by_name[animator['name']]['origin'])
        animator['keyframes']=[k for k in animator['keyframes'] if k['channel']!='position']
        for t in np.arange(0,26.01,.5):
            new=pivot+rotation(sample(t_rot,t))@(origin-pivot)+np.array(sample(t_pos,t))
            animator['keyframes'].append(key(float(t),'position',new-origin))
    project['animations']=[throw,strike];project['name']='Guardian Arc - reference shoulder / attached joints'
    write(current,project)
    import_project(current,CLIPS,{'pulse_throw':26,'seismic_strike':22})
    print('Backup:',backup)

def grenade():
    cubes=[]
    def cube(name,lo,hi,rot,color):
        cubes.append(dict(name=name,**{'from':lo,'to':hi},origin=[0,0,0],rotation=rot,color=color))
    cube('white_hot_core',[-.8,-.8,-.8],[.8,.8,.8],[35,45,20],[.88,.95,1,1])
    cube('blue_crystal',[-1,-1,-1],[1,1,1],[0,45,45],[.24,.48,1,.65])
    for i in range(4):
        cube('conductor_'+str(i),[-1.35,-.35,-.25],[1.35,.35,.25],[0,i*45,35],[.3,.5,.78,1])
        cube('charged_tip_'+str(i),[1.1,-.4,-.32],[1.65,.4,.32],[0,i*90,35],[.65,.85,1,1])
    cube('top_collar',[-.65,1,-.65],[.65,1.35,.65],[0,45,0],[.36,.54,.76,1])
    cube('bottom_collar',[-.65,-1.35,-.65],[.65,-1,.65],[0,45,0],[.36,.54,.76,1])
    write(_project_path(ROOT/'src/main/resources/assets/destiny2mod/models/effect/pulse_grenade.json'),dict(cubes=cubes))
    elements=[]
    for i,c in enumerate(cubes):
        el=copy.deepcopy(c);el['uuid']=str(uuid.uuid4());el['type']='cube';el['color']=i%8
        el['faces']={f:dict(uv=[0,0,4,4],texture=False) for f in ['north','south','east','west','up','down']};elements.append(el)
    write(_project_path(ROOT/'art/abilities/pulse_grenade.bbmodel'),dict(meta=dict(format_version='4.10',model_format='free',box_uv=False),name='Pulse Grenade - luminous core',resolution=dict(width=16,height=16),elements=elements,outliner=[e['uuid'] for e in elements],textures=[]))
    print('Pulse grenade:',len(cubes),'cubes')

if __name__=='__main__':animations();grenade()
