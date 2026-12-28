"""Separate editable mobility rig; preserve all existing artist projects."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy,json,uuid
from pathlib import Path
import numpy as np
from revise_arc_reference import rotation,euler_near,key,write
from guardian_blockbench import import_project
R=_project_path(Path(__file__)).resolve().parents[1];art=_project_path(R/'art/guardian_animations')
target=art/'guardian_arc_mobility_mc_rig.bbmodel'
durations={'ballistic_slam':40,'ballistic_land':10,**{'thruster_'+d:8 for d in ['forward','back','left','right']}}
if not target.exists():
    source=json.loads((art/'guardian_fists_mc_rig.bbmodel').read_text(encoding='utf-8'))
    project=copy.deepcopy(source);project['name']='Ballistic Slam and Thruster';project['animations']=[]
    for old,new in [('fists_slam','ballistic_slam'),('fists_land','ballistic_land')]:
        a=copy.deepcopy(next(a for a in source['animations'] if a['name']==old));a.update(name=new,uuid=str(uuid.uuid4()))
        if old=='fists_slam':
            for b in a['animators'].values():
                for k in b.get('keyframes',[]):k['time']=float(np.interp(k['time']*20,[0,12,39,40],[0,3,39,40]))/20
        project['animations'].append(a)
    groups={g['name']:g for g in project['groups']};pivot=np.array([0,12,0])
    for direction in ['forward','back','left','right']:
        a=dict(uuid=str(uuid.uuid4()),name='thruster_'+direction,length=.4,loop='once',animators={},snapping=20)
        previous={n:np.zeros(3) for n in groups}
        for t in np.arange(0,8.01,.5):
            w=float(np.interp(t,[0,1,3,5,8],[0,.7,1,.8,0]));drop=2*w
            lean=(18 if direction=='forward' else -12 if direction=='back' else 8)*w
            roll=(14 if direction=='left' else -14 if direction=='right' else 0)*w
            body=rotation([-lean,0,roll]);thigh=float(np.degrees(np.arccos((12-drop)/12)))
            for n,g in groups.items():
                b=a['animators'].setdefault(g['uuid'],dict(name=n,type='bone',keyframes=[]))
                if n.endswith('__bend'):
                    bend=-2*thigh if 'Leg' in n else 55*w if 'Arm' in n else 0
                    b['keyframes'].append(key(float(t),'rotation',[bend,0,0]));continue
                origin=np.array(g['origin']);pos=pivot+body@(origin-pivot)+np.array([0,-drop,0])-origin;m=body
                if n.endswith('Leg'):pos=np.array([0,-drop,0]);m=rotation([thigh,0,0])
                elif n.endswith('Arm'):m=body@rotation([35*w,0,(-12 if n=='rightArm' else 12)*w])
                elif n=='head':m=body@rotation([lean*.6,0,-roll*.5])
                angles=euler_near(m,previous[n]);previous[n]=angles
                b['keyframes'].extend([key(float(t),'position',pos),key(float(t),'rotation',angles)])
        project['animations'].append(a)
    write(target,project)
import_project(target,_project_path(R/'src/main/resources/assets/destiny2mod/guardian_animations'),durations)
effectArt=_project_path(R/'art/effects/snowstorm');runtime=_project_path(R/'src/main/resources/assets/destiny2mod/guardian_effects')
for name,donor in [('ballistic_impact','super_slam'),('thruster_trail','rocket_trail')]:
    target=effectArt/(name+'.particle.json')
    if not target.exists():
        data=json.loads((effectArt/(donor+'.particle.json')).read_text());e=data['particle_effect'];e['description']['identifier']='destiny2mod:'+name
        if name=='ballistic_impact':
            c=e['components'];c['minecraft:particle_motion_parametric']['relative_position']=[v.replace('(5*','(4*').replace('(5 *','(4 *') for v in c['minecraft:particle_motion_parametric']['relative_position']];c['minecraft:particle_lifetime_expression']['max_lifetime']=.6
        write(target,data)
    (runtime/target.name).write_bytes(target.read_bytes())
