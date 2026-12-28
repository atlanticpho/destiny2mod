"""Author the dedicated 2026-09-13 reference rig. Never regenerates other rigs.

The input is hand-authored pose landmarks checked against every decoded frame,
not automatic motion capture. Numeric keys are also placed at the original
video timestamps. Re-run requires --replace-generated and backs up every target.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,copy,json,math,shutil,uuid
from datetime import datetime
import numpy as np
from revise_arc_reference import rotation,euler_near,key,write
from guardian_blockbench import import_project

ROOT=_project_path(Path(__file__)).resolve().parents[1]
ART=_project_path(ROOT/'art/guardian_animations')
OUT=ART/'guardian_hunter_reference_20260913.bbmodel'
CLIPS=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations')
FRAMES=_project_path(ROOT/'art/motion_reference/hunter_20260913/fullframes')
# Author in a Y-up drawing space; convert into the CURRENT inverted editor rig.
# The exporter then copies the numbers unchanged, exactly as the current rig requires.
C=np.diag([1.,-1.,-1.])

def pose(drop=0,pitch=0,yaw=0,roll=0,ra=(0,0,0),re=0,la=(0,0,0),le=0,
         rl=(0,0,0),rk=0,ll=(0,0,0),lk=0,head=(0,0,0),rise=0):
    return dict(drop=drop,pitch=pitch,yaw=yaw,roll=roll,ra=ra,re=re,la=la,le=le,
        rl=rl,rk=rk,ll=ll,lk=lk,head=head,rise=rise)

NEUTRAL=pose()
READY=pose(1,-6,ra=(35,-18,-12),re=50,la=(40,20,12),le=65,rl=(12,0,-7),rk=-20,ll=(8,0,7),lk=-16)


def interp(points,t):
    times=[p[0] for p in points];result={}
    for name,value in points[0][1].items():
        if isinstance(value,(tuple,list)):
            result[name]=[float(np.interp(t,times,[p[1][name][j] for p in points])) for j in range(3)]
        else:result[name]=float(np.interp(t,times,[p[1][name] for p in points]))
    return result

SIDE_REACH_TICKS=(0.,1.5,3.5,6.5,8.,11.)

def gambler_side_arms(direction,t):
    """Raise the LEFT hand past the head in BOTH side dodges, then tuck.

    Reviewed consecutive frames: left 54.318--54.494s, right 154.836--155.048s.
    User's final frame review: the body turns in opposite directions, not the
    arms swapping roles. The right arm stays by the flank through the fall.
    Angles are local to the torso in the author's Y-up space.
    """
    assert direction in ('left','right')
    sign=1 if direction=='right' else -1
    outer=1
    landmarks=[]
    for tick,lift,splay,elbow,back,spread,other_elbow in [
        (0,0,0,0,0,0,0),(1.5,80,40,40,-6,6,10),
        (3.5,166,12,0,-10,8,8),(6.5,168,10,2,-12,10,10),
        (8,145,18,32,5,12,25)]:
        lead=(lift,0,outer*splay);trail=(back,0,-outer*spread)
        p=pose(ra=trail,la=lead,re=other_elbow,le=elbow)
        landmarks.append((tick,p))
    # Rejoin the existing tucked-roll pose exactly, including the other arm.
    landmarks.append((11,pose(ra=(85,-sign*22,-35),re=112,
                              la=(93,sign*22,35),le=112)))
    p=interp(landmarks,t)
    return {n:p[n] for n in ('ra','re','la','le')}

def gambler(direction):
    points=[]
    # These landmarks separate dive, tuck, shoulder contact, feet-over-hip and rise.
    for t,turn,drop,arm,elbow,hip,knee in [
        (0,0,0,5,12,0,0),(2,18,1.5,45,65,25,-42),
        (5,65,2.5,85,35,-12,-36),(8,105,4,110,88,45,-108),
        (11,170,5.5,85,112,95,-130),(14,235,5,50,110,100,-120),
        (17,300,5,45,70,65,-105),(20,340,3,30,40,35,-70),
        (22,356,1,12,15,12,-20),(24,360,0,0,0,0,0)]:
        p=pose(drop,ra=(arm,0,-20),re=elbow,la=(arm+5,0,24),le=elbow,
            rl=(hip,0,-10),rk=knee,ll=(hip+12,0,16),lk=knee-5)
        if direction in ('forward','back'):
            p['pitch']=(-1 if direction=='forward' else 1)*turn
            if direction=='back':
                # 93.95s already has feet above the hips; backward dodge tucks
                # immediately, unlike the forward dive's extended opening.
                p['pitch']=float(np.interp(t,[0,2,5,8,11,14,17,20,22,24],[0,90,200,250,290,320,340,352,358,360]))
                p['rl']=(-hip,0,-10);p['ll']=(-hip+12,0,16)
                p['ra']=(arm+20,0,-20);p['la']=(arm+15,0,24)
                # Back handspring: legs extend after the initial tuck, while
                # both hands reach behind the shoulders to receive the landing.
                if 8<=t<=14:
                    extend={8:(-20,-30),11:(-5,-12),14:(25,-45)}[t]
                    p['rl']=(extend[0],0,-9);p['ll']=(extend[0]+8,0,12)
                    p['rk']=extend[1];p['lk']=extend[1]-8
                    p['ra']=(150,0,-18);p['la']=(145,0,23)
                    p['re']=25;p['le']=30
        else:
            sign=1 if direction=='right' else -1
            p['roll']=turn*sign;p['pitch']=-20*math.sin(math.pi*t/24)
            p['yaw']=sign*18*math.sin(math.pi*t/24)
            p['ra']=(arm,sign*-22,-35);p['la']=(arm+8,sign*22,35)
        if t==0:p=copy.deepcopy(NEUTRAL)
        if t==24:
            p=copy.deepcopy(NEUTRAL)
            # Keep the completed turn numerically unwrapped. Resetting to zero
            # here would interpolate a full reverse revolution during recovery.
            if direction in ('forward','back'):p['pitch']=(-360 if direction=='forward' else 360)
            else:p['roll']=(360 if direction=='right' else -360)
        points.append((t,p))
    if direction in ('left','right'):
        body_points=points
        points=[]
        for t in sorted(set([t for t,_ in body_points]+list(SIDE_REACH_TICKS))):
            p=interp(body_points,t)
            if t<=11:p.update(gambler_side_arms(direction,t))
            points.append((t,p))
    return points

def marksman(direction):
    # A half-turn with the weapon, not a lateral slide. The return is a separate
    # recovery phase after the tucked-knee silhouette has reached 180 degrees.
    sign=-1 if direction in ('left','forward') else 1
    points=[]
    for t,yaw,drop,lean,knee,hip in [
        (0,0,0,0,0,0),(1,10,1,6,-20,10),(3,42,4,22,-55,35),
        (5,95,5,30,-95,65),(7,155,3,18,-120,95),
        (9,180,2,8,-125,100),(11,180,2,5,-112,85),
        (13,128,3,12,-95,68),(15,64,4,18,-75,50),
        (17,20,2,10,-38,28),(20,0,0,0,0,0)]:
        side=1 if direction=='left' else -1 if direction=='right' else 0
        p=pose(drop,-lean if direction!='back' else lean*.55,sign*yaw,side*12*math.sin(math.pi*t/20),
            ra=(48,-18,-10),re=55,la=(50,25,15),le=75,
            rl=(hip,0,-12),rk=knee,ll=(hip*.55,0,15),lk=knee*.85,
            head=(lean*.2,-sign*min(20,yaw*.15),0),rise=1.8*math.sin(math.pi*t/20)**2)
        if t in (0,20):p=copy.deepcopy(NEUTRAL)
        points.append((t,p))
    return points

def clips():
    d={}
    offsets={'gambler_forward':18.2825,'gambler_left':54.1765,'gambler_back':93.7765,'gambler_right':154.8,
        'marksman_left':345.8134,'marksman_forward':376.343,'marksman_right':412.308,'marksman_back':473.4023}
    for kind,fn,length in [('gambler',gambler,24),('marksman',marksman,20)]:
        for direction in ('forward','back','left','right'):
            ref=kind+'_'+direction;d[kind+'_dodge_'+direction]=(length,fn(direction),ref,offsets[ref])
    d['hunter_jump']=(14,[(0,READY),(2,pose(0,-10,ra=(25,0,-22),re=35,la=(30,0,24),le=40,rl=(68,0,-8),rk=-105,ll=(25,0,10),lk=-65)),
        (5,pose(0,-5,ra=(22,0,-18),re=25,la=(30,0,24),le=30,rl=(72,0,-8),rk=-105,ll=(12,0,12),lk=-25)),
        (9,pose(0,2,ra=(8,0,-12),re=15,la=(12,0,16),le=22,rl=(35,0,-6),rk=-55,ll=(8,0,8),lk=-18)),(14,NEUTRAL)],'triple_jump',2.9294)
    d['hunter_blink']=(14,[(0,READY),(2,pose(0,-10,ra=(25,0,-22),re=42,la=(130,-15,20),le=25,rl=(65,0,-10),rk=-100,ll=(25,0,15),lk=-70)),
        (4,pose(0,-24,ra=(35,0,-28),re=50,la=(155,0,12),le=5,rl=(80,0,-12),rk=-120,ll=(45,0,18),lk=-90)),
        (7,pose(0,-18,ra=(55,0,-20),re=55,la=(100,0,20),le=25,rl=(70,0,-10),rk=-105,ll=(40,0,15),lk=-80)),
        (10,pose(0,-10,ra=(30,0,-18),re=30,la=(45,0,15),le=40,rl=(35,0,-8),rk=-55,ll=(20,0,10),lk=-40)),(14,READY)],'blink_third',929.9647)
    # First-person uses the same upper-arm origin as the accepted fp editor.
    d['hunter_blink_fp']=(14,[(0,NEUTRAL),(.7,pose(la=(80,-18,22),le=25)),
        (1.5,pose(la=(145,-5,12),le=3)),(3.5,pose(la=(132,-12,18),le=12)),
        (5,pose(la=(95,-10,20),le=20)),(9,pose(la=(30,0,8),le=65)),(14,NEUTRAL)],'blink_first',955.946)
    d['skip_throw']=(20,[(0,NEUTRAL),(3,pose(.5,4,18,ra=(15,0,-10),re=40,la=(65,-25,28),le=95)),
        (6,pose(1,8,24,ra=(20,0,-12),re=50,la=(145,-20,22),le=70)),
        (8,pose(1,-14,-18,ra=(15,0,-10),re=40,la=(115,5,12),le=8)),
        (10,pose(1,-16,-22,ra=(15,0,-10),re=30,la=(68,8,14),le=12)),
        (14,pose(.5,-5,-8,ra=(8,0,-5),re=15,la=(25,0,10),le=25)),(20,NEUTRAL)],'skip_grenade',230.27)
    return d

def author(project,name,length,points,ref,start):
    groups={g['name']:g for g in project['groups'] if g['name']!='rig'}
    frames=json.loads((FRAMES/ref/'frames.json').read_text())['frames']
    # Dense source-timestamp keys retain quick pose transitions; no 2/4/8-fps shortcut.
    ticks=sorted(set([0.,float(length)]+[round((f['time_seconds']-start)*20,5) for f in frames
        if start<f['time_seconds']<start+length/20]+[float(t) for t,p in points]))
    anim=dict(uuid=str(uuid.uuid4()),name=name,length=length/20,loop='loop' if name.endswith(('idle','guard')) else 'once',
        snapping=120,override=False,animators={},destiny2_reference={'segment':ref,'source_start_seconds':start,
            'pose_method':'manually authored landmarks after sequential frame review; numeric keyframes at decoded timestamps'})
    previous={n:np.zeros(3) for n in groups}
    for tick in ticks:
        p=interp(points,tick);body=rotation([p['pitch'],p['yaw'],p['roll']]);pivot=np.array([0,12,0.])
        offset=np.array([0,-p['drop']+p['rise'],0]);rotations={};positions={}
        for bone,g in groups.items():
            if name.endswith('_fp') and not bone.endswith(('Arm','Arm__bend')):continue
            if bone.endswith('__bend'):
                v={'rightArm__bend':p['re'],'leftArm__bend':p['le'],'rightLeg__bend':p['rk'],'leftLeg__bend':p['lk']}.get(bone,0)
                rotations[bone]=C@rotation([v,0,0])@C
                continue
            origin=C@np.array(g['origin'],dtype=float)
            limb={'rightArm':'ra','leftArm':'la','rightLeg':'rl','leftLeg':'ll'}.get(bone)
            local=rotation(p[limb]) if limb else rotation(p['head']) if bone=='head' else np.eye(3)
            matrix=body@local;positions[bone]=C@(pivot+body@(origin-pivot)+offset-origin)
            rotations[bone]=C@matrix@C
        # Keep roll poses above the floor; this is MODEL displacement, no world teleport.
        # Eight head corners bound the deepest shoulder-roll contact.
        if name.startswith('gambler'):
            head_o=np.array([0.,24.,0.]);head_pos=pivot+body@(head_o-pivot)+offset
            low=min((head_pos+body@np.array([x,y,z]))[1] for x in (-4,4) for y in (0,8) for z in (-4,4))
            if low<.15:
                for bone in positions:positions[bone]+=C@np.array([0,.15-low,0])
        for bone,matrix in rotations.items():
            g=groups[bone];a=anim['animators'].setdefault(g['uuid'],dict(name=bone,type='bone',keyframes=[]))
            angles=euler_near(matrix,previous[bone]);previous[bone]=angles
            # Explicit neutral end values; the last segment never interpolates 360->0.
            a['keyframes'].append(key(tick,'rotation',angles))
            if bone in positions:a['keyframes'].append(key(tick,'position',positions[bone]))
    return anim

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--replace-generated',action='store_true');args=parser.parse_args()
    if OUT.exists() and not args.replace_generated:raise SystemExit('Existing artist-editable file: refusing to overwrite. Import it with guardian_blockbench.py --hunter-reference.')
    specs=clips();backup=ART/'backups'/('hunter-reference-'+datetime.now().strftime('%Y%m%d-%H%M%S'));backup.mkdir(parents=True)
    for path in [OUT]+[CLIPS/(name+'.json') for name in specs]:
        if path.exists():shutil.copy2(path,backup/path.name)
    project=json.loads((ART/'guardian_arc_mc_rig.bbmodel').read_text(encoding='utf-8'))
    project['name']='Hunter | 2026-09-13 video reference';project['animations']=[]
    project['destiny2_reference']={'source':'Destiny 2 2026-09-13 15-51-57.mp4','frames':'../motion_reference/hunter_20260913/fullframes',
        'note':'Current inverted rig, identity export. Keep rig static; edit named bones.'}
    for name,(length,points,ref,start) in specs.items():project['animations'].append(author(project,name,length,points,ref,start))
    from hunter_body_articulation import articulate_project
    articulate_project(project)
    from revise_gambler_ground_roll import revise_project
    revise_project(project)
    write(OUT,project);import_project(OUT,CLIPS,{n:s[0] for n,s in specs.items()})
    print('Backup:',backup)

if __name__=='__main__':main()
