"""Side-on shoulder roll with staged head/back/leg ground contact.

Only the two side-dodge clips are replaced. Original-frame SVG traces and
continuous video frames guide the phase landmarks; this is hand-authored 3D.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
from datetime import datetime
import copy,json,shutil
import numpy as np
from revise_arc_reference import rotation,euler_near,key,write
from preview_guardian_rig import translation
from hunter_body_articulation import refine_sockets
from guardian_blockbench import import_project
from build_hunter_reference_20260913 import gambler_side_arms

ROOT=_project_path(Path(__file__)).resolve().parents[1]
ART=_project_path(ROOT/'art/guardian_animations')
PROJECT=ART/'guardian_hunter_reference_20260913.bbmodel'
RUNTIME=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations')
C=np.diag([1.,-1.,-1.])
NAMES=('gambler_dodge_left','gambler_dodge_right')
# tick, heading, forward roll, waist curl, hip flexion, knee, head tuck, clearance
STAGES=np.array([
    [0,0,0,0,0,0,0,0],
    [1.5,12,-12,-4,12,-24,0,.3],
    [3.5,44,-42,-5,0,-16,0,1.6],
    [5,70,-65,-6,-8,-12,0,2.1],
    [6.5,89,-82,-8,-4,-20,-3,1.0],
    [20/3,90,-90,-10,0,-24,-5,.6],
    [7.5,90,-120,-20,24,-46,-15,.15],
    [8.5,90,-155,-28,60,-76,-22,.15],
    [9.5,90,-194,-35,94,-105,-25,.15],
    [10.5,90,-230,-36,107,-105,-20,.15],
    [35/3,90,-265,-30,105,-95,-14,.15],
    [13,90,-283,-24,90,-87,-8,.15],
    [14.5,88,-298,-20,65,-78,-4,.15],
    [16,80,-315,-18,48,-68,0,.15],
    [18,55,-332,-14,32,-48,0,.15],
    [21,20,-351,-6,12,-20,0,.1],
    [24,0,-360,0,0,0,0,0],
],dtype=float)

def around(origin,rot):
    m=np.eye(4);m[:3,:3]=rot
    return translation(origin)@m@translation(-np.array(origin))

def make_clip(project,old):
    groups={g['name']:g for g in project['groups'] if g['name']!='rig'}
    vertices={};owners={}
    def walk(items,parent=None):
        by_id={g['uuid']:g for g in groups.values()}
        for item in items:
            if isinstance(item,dict):walk(item.get('children',[]),by_id[item['uuid']]['name'] if item['uuid'] in by_id else parent)
            else:owners[item]=parent
    walk(project['outliner'])
    for c in project['elements']:
        vertices[c['name']]=(owners[c['uuid']],np.array([C@np.array([c['to' if i&(1<<j) else 'from'][j] for j in range(3)]) for i in range(8)]))
    anim=copy.deepcopy(old);rebuilt={n:[] for n in groups};previous={n:np.zeros(3) for n in groups}
    sign=1 if anim['name'].endswith('right') else -1
    original_times=[round(k['time']*20,5) for a in old['animators'].values() for k in a['keyframes']]
    times=sorted(set([*np.arange(0,24.001,.125),*STAGES[:,0],*original_times]))
    contact=[]
    for t in times:
        heading,pitch,waist,hip,knee,neck,gap=[float(np.interp(t,STAGES[:,0],STAGES[:,i])) for i in range(1,8)]
        # Turn first, then roll about a single transverse axis. Do not layer a
        # 360-degree world-Z cartwheel onto a world-Y spin.
        body=around([0,12,0],rotation([0,sign*heading,0])@rotation([pitch,0,0]))
        u=rotation([waist,0,0]);chest=body@around([0,18,0],u)
        matrices={'torso':body,'body__bend':chest}
        if t<=6.5:arms=gambler_side_arms('right' if sign>0 else 'left',t)
        else:
            arm_t=[6.5,7.5,8.5,9.5,10.5,35/3,14.5,18,21,24]
            def arm(values):return float(np.interp(t,arm_t,values))
            arms={'la':(arm([168,140,102,75,58,45,38,24,10,0]),0,arm([10,12,16,18,18,15,12,8,4,0])),
                  'le':arm([2,45,100,118,108,96,70,45,20,0]),
                  'ra':(arm([-12,5,28,48,55,50,36,23,10,0]),0,-arm([10,10,12,14,14,12,10,8,4,0])),
                  're':arm([10,20,55,90,100,90,65,40,18,0])}
        locals={'head':(neck,0,0),'leftArm':arms['la'],'rightArm':arms['ra'],
                'leftLeg':(hip+3*np.sin(t*np.pi/24),0,3*np.sin(t*np.pi/24)),
                'rightLeg':(hip-3*np.sin(t*np.pi/24),0,-3*np.sin(t*np.pi/24))}
        for name,v in locals.items():
            parent=body if name.endswith('Leg') else chest
            origin=C@np.array(groups[name]['origin'])
            matrices[name]=parent@around(origin,rotation(v))
        bends={'leftArm__bend':arms['le'],'rightArm__bend':arms['re'],
               'leftLeg__bend':knee-3*np.sin(t*np.pi/24),'rightLeg__bend':knee+3*np.sin(t*np.pi/24)}
        for name,value in bends.items():
            matrices[name]=matrices[name.removesuffix('__bend')]@around(C@np.array(groups[name]['origin']),rotation([value,0,0]))
        lows={name:min((matrices[owner]@np.array([*v,1]))[1] for v in verts) for name,(owner,verts) in vertices.items()}
        # Evaluate the entire rig. A head-only clamp raised the whole old pose
        # into midair while the back and feet should have received the landing.
        low=min(lows.values());lift=gap-low
        contact.append({'tick':float(t),'lowest':min(lows,key=lows.get),
                        'heights':{n:float(y+lift) for n,y in lows.items()}})
        for name,g in groups.items():
            if name=='body__bend':r=C@u@C
            elif name in bends:r=C@rotation([bends[name],0,0])@C
            else:r=C@matrices[name][:3,:3]@C
            angles=euler_near(r,previous[name]);previous[name]=angles
            rebuilt[name].append(key(float(t),'rotation',angles))
            if not name.endswith('__bend'):
                o=C@np.array(g['origin']);p=(matrices[name]@np.array([*o,1]))[:3]+[0,lift,0]-o
                rebuilt[name].append(key(float(t),'position',C@p))
    error=refine_sockets(rebuilt,groups)
    for animator in anim['animators'].values():animator['keyframes']=rebuilt[animator['name']]
    anim.setdefault('destiny2_reference',{}).update({
        'ground_roll_revision':'2026-09-13: side-on heading by .333s, one transverse roll axis, head/back/leg contact, whole-rig ground bounds',
        'socket_interpolation_error_pixels':error,
        'pose_method':'Manual 3D adaptation after original-frame tracing; occluded joints remain estimates.'})
    return anim,contact

def revise_project(project):
    reports={}
    for i,a in enumerate(project['animations']):
        if a['name'] in NAMES:project['animations'][i],reports[a['name']]=make_clip(project,a)
    project.setdefault('destiny2_reference',{})['side_ground_roll_revision']='2026-09-13 side-on, sequential contact'
    return reports

def main():
    project=json.loads(PROJECT.read_text(encoding='utf-8'));old=copy.deepcopy(project)
    backup=ART/'backups'/('gambler-ground-'+datetime.now().strftime('%Y%m%d-%H%M%S'));backup.mkdir(parents=True)
    for path in [PROJECT]+[RUNTIME/(n+'.json') for n in NAMES]:shutil.copy2(path,backup/path.name)
    reports=revise_project(project)
    # Other animator UUIDs, tracks, user work and clip metadata must stay intact.
    for a,b in zip(old['animations'],project['animations']):
        if a['name'] not in NAMES:assert a==b
    stage=_project_path(ROOT/'build/hunter-reference-checks/ground-roll');stage.mkdir(parents=True,exist_ok=True)
    source=stage/'revised.bbmodel';write(source,project)
    import_project(source,stage,{a['name']:round(a['length']*20) for a in project['animations']})
    write(PROJECT,project)
    for n in NAMES:shutil.copy2(stage/(n+'.json'),RUNTIME/(n+'.json'))
    write(stage/'contact-heights.json',reports)
    write(stage/'revision.json',{'backup':str(backup),'modified':NAMES,'unchanged_clips':16})
    print('Updated two side rolls; preserved other 16 clips. Backup:',backup)

if __name__=='__main__':main()
