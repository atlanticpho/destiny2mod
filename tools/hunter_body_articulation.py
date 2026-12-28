"""Add authored waist articulation/heading to the current Hunter reference rig.

The runtime bends the upper chest at the six-pixel waist, so the BB helper must
contain the chest, not the pelvis. Head and shoulder transforms are flattened
around that same hinge for the runtime's independent root-bone layout.
Landmarks approximate the visible action phases; they are not motion capture.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
from datetime import datetime
import argparse,copy,json,shutil
import numpy as np
from revise_arc_reference import rotation,sample,key,euler_near,write
from preview_guardian_rig import transform,translation
from guardian_blockbench import import_project

ROOT=_project_path(Path(__file__)).resolve().parents[1]
ART=_project_path(ROOT/'art/guardian_animations')
PROJECT=ART/'guardian_hunter_reference_20260913.bbmodel'
RUNTIME=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations')
C=np.diag([1.,-1.,-1.])

def refine_sockets(rebuilt,groups):
    """Adapt only the intervals whose Euler interpolation separates sockets."""
    roots=('head','leftArm','rightArm','leftLeg','rightLeg')
    for iteration in range(9):
        tracks={name:{ch:np.array([[k['time']*20,*[float(k['data_points'][0][a]) for a in ('x','y','z')]] for k in keys if k['channel']==ch])
                      for ch in ('rotation','position') if any(k['channel']==ch for k in keys)} for name,keys in rebuilt.items()}
        def values(name,ch,t):
            keys=tracks[name].get(ch)
            return np.array([np.interp(t,keys[:,0],keys[:,j]) for j in (1,2,3)]) if keys is not None else np.zeros(3)
        def sockets(t):
            torso=transform(groups['torso']['origin'],values('torso','rotation',t),values('torso','position',t))
            chest=torso@transform(groups['body__bend']['origin'],values('body__bend','rotation',t))
            return {n:((chest if n in roots[:3] else torso)@np.array([*groups[n]['origin'],1.]))[:3]-groups[n]['origin'] for n in roots}
        ticks=tracks['torso']['rotation'][:,0];extra=[];largest=0.
        for a,b in zip(ticks,ticks[1:]):
            error=0.
            for fraction in (.25,.5,.75):
                t=a+(b-a)*fraction
                expected=sockets(t)
                error=max(error,max(float(np.linalg.norm(values(n,'position',t)-expected[n])) for n in roots))
            largest=max(largest,error)
            if error>.02:extra.append(float((a+b)/2))
        if not extra:return largest
        if iteration==8:raise ValueError('Socket refinement did not converge')
        for t in extra:
            expected=sockets(t)
            for name,channels in tracks.items():
                for ch in channels:
                    v=expected[name] if ch=='position' and name in expected else values(name,ch,t)
                    rebuilt[name].append(key(t,ch,v))
        for keys in rebuilt.values():keys.sort(key=lambda k:(k['time'],k['channel']))

def profile(name):
    # Entries: tick, waist pitch/yaw/roll (author Y-up), extra world heading.
    if name in ('gambler_dodge_left','gambler_dodge_right'):
        sign=1 if name.endswith('right') else -1
        return [(t,p,sign*y,sign*r,sign*h) for t,p,y,r,h in [
            (0,0,0,0,0),(1.5,-6,4,1,6),(3.5,-8,10,3,22),
            (6.5,-14,20,4,42),(8,-32,28,6,60),(11,-48,36,8,85),
            (14,-40,20,4,100),(17,-30,-12,0,65),(20,-15,-8,0,24),(24,0,0,0,0)]]
    if name=='gambler_dodge_forward':
        return [(t,p,0,0,0) for t,p in [(0,0),(2,-8),(5,-14),(8,-42),(11,-64),(14,-56),(17,-30),(20,-12),(24,0)]]
    if name=='gambler_dodge_back':
        return [(t,p,0,0,0) for t,p in [(0,0),(2,-30),(5,-38),(8,18),(11,12),(14,5),(17,-12),(20,-8),(24,0)]]
    if name.startswith('marksman'):
        sign=-1 if name.endswith(('left','forward')) else 1
        # Pelvis lags chest into the half turn, and leads it back out again.
        return [(t,p,sign*y,0,-sign*y) for t,p,y in [
            (0,0,0),(1,-3,6),(3,-12,16),(5,-26,24),(7,-34,18),
            (9,-38,0),(11,-35,0),(13,-25,-18),(15,-20,-20),(17,-8,-10),(20,0,0)]]
    if name=='hunter_blink_fp':return []  # This is a hand-only first-person clip.
    if name=='hunter_jump':return [(t,p,0,0,0) for t,p in [(0,0),(2,-5),(5,-12),(9,-8),(14,0)]]
    if name=='hunter_blink':return [(t,p,y,0,0) for t,p,y in [(0,0,0),(2,-6,-5),(4,-15,-12),(7,-18,-8),(10,-10,-4),(14,0,0)]]
    if name=='skip_throw':return [(t,p,y,0,0) for t,p,y in [(0,0,0),(3,5,8),(6,10,14),(8,-18,-12),(10,-20,-16),(14,-6,-5),(20,0,0)]]
    raise ValueError('Missing articulation profile: '+name)

def articulate_project(project):
    if project.get('destiny2_reference',{}).get('waist_articulation_revision'):
        raise ValueError('Already articulated; edit/import the BB source instead of applying twice.')
    groups={g['name']:g for g in project['groups']}
    cubes={c['name']:c for c in project['elements']}
    def node(items,uid):
        for item in items:
            if not isinstance(item,dict):continue
            if item['uuid']==uid:return item
            found=node(item.get('children',[]),uid)
            if found:return found
    torso_node=node(project['outliner'],groups['torso']['uuid'])
    helper_node=node(project['outliner'],groups['body__bend']['uuid'])
    torso_node['children']=[helper_node,cubes['waist']['uuid']]
    helper_node['children']=[cubes['chest']['uuid']]
    for anim in project['animations']:
        points=profile(anim['name'])
        if not points:continue
        old=copy.deepcopy(anim['animators'])
        by_name={b['name']:b for b in old.values()}
        waist_keys=by_name['body__bend']['keyframes']
        assert all(abs(float(p.get(c,0)))<.0001 for k in waist_keys for p in k['data_points'] for c in ('x','y','z')),'Existing waist work must not be overwritten'
        # Extra evaluation keys preserve attachment positions between the original
        # decoded-frame landmarks while fast rotations use Euler interpolation.
        times=sorted(set([round(k['time']*20,5) for b in old.values() for k in b['keyframes']]+[p[0] for p in points]+list(np.arange(0,anim['length']*20+.001,.125))))
        previous={name:np.zeros(3) for name in by_name}
        rebuilt={name:[] for name in by_name if not name.endswith('__bend') or name=='body__bend'}
        def channel(name,ch,t):
            keys=[k for k in by_name[name]['keyframes'] if k['channel']==ch]
            return np.array(sample(keys,t)) if keys else np.zeros(3)
        for t in times:
            p,y,r,heading=[float(np.interp(t,[v[0] for v in points],[v[i] for v in points])) for i in range(1,5)]
            u=C@rotation([p,y,r])@C
            yaw=transform([0,-12,0],[0,-heading,0])
            matrices={name:yaw@transform(groups[name]['origin'],channel(name,'rotation',t),channel(name,'position',t)) for name in rebuilt if name!='body__bend'}
            torso=matrices['torso'];hinge=np.array(groups['body__bend']['origin'])
            local=np.eye(4);local[:3,:3]=u
            chest=torso@translation(hinge)@local@translation(-hinge)
            upper=chest@np.linalg.inv(torso)
            for name in ('head','leftArm','rightArm','leftLeg','rightLeg'):
                if name in ('head','leftArm','rightArm'):matrices[name]=upper@matrices[name]
                parent=chest if name in ('head','leftArm','rightArm') else torso
                origin=np.array(groups[name]['origin'])
                # Root bones remain attached to their chest/pelvis sockets even
                # between sparse input keys. Their independent rotations remain.
                socket=(parent@np.array([*origin,1.]))[:3]
                matrices[name][:3,3]=socket-matrices[name][:3,:3]@origin
            if anim['name'].startswith('gambler'):
                h=cubes['head_cube']
                low=min((C@(matrices['head']@np.array([*[h['to' if i&(1<<j) else 'from'][j] for j in range(3)],1.]))[:3])[1] for i in range(8))
                if low<.15:
                    lift=translation([0,-(.15-low),0])
                    matrices={n:lift@m for n,m in matrices.items()}
            for name,m in matrices.items():
                angles=euler_near(m[:3,:3],previous[name]);previous[name]=angles
                origin=np.array(groups[name]['origin'])
                pos=(m@np.array([*origin,1.]))[:3]-origin
                rebuilt[name].extend([key(t,'rotation',angles),key(t,'position',pos)])
            angles=euler_near(u,previous['body__bend']);previous['body__bend']=angles
            rebuilt['body__bend'].append(key(t,'rotation',angles))
        socket_error=refine_sockets(rebuilt,groups)
        for uid,b in anim['animators'].items():
            if b['name'] in rebuilt:b['keyframes']=rebuilt[b['name']]
        anim.setdefault('destiny2_reference',{})['waist_articulation']='Independent upper-chest hinge, head/shoulders follow waist; pelvis heading is separate. Hand-authored visible-phase approximation.'
        anim['destiny2_reference']['socket_interpolation_error_pixels']=socket_error
    project.setdefault('destiny2_reference',{})['waist_articulation_revision']='2026-09-13 upper-chest hinge / opposite side-dodge heading'

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source',type=Path,default=PROJECT,help='Explicit pre-articulation source for revising this pass; current output is backed up.')
    args=parser.parse_args()
    project=json.loads(args.source.read_text(encoding='utf-8'));updated=copy.deepcopy(project)
    articulate_project(updated)
    backup=ART/'backups'/('hunter-waist-'+datetime.now().strftime('%Y%m%d-%H%M%S'));backup.mkdir(parents=True)
    for path in [PROJECT]+[RUNTIME/(a['name']+'.json') for a in project['animations']]:shutil.copy2(path,backup/path.name)
    stage=_project_path(ROOT/'build/hunter-reference-checks/waist-revision');stage.mkdir(parents=True,exist_ok=True)
    source=stage/'articulated.bbmodel';write(source,updated)
    import_project(source,stage,{a['name']:round(a['length']*20) for a in updated['animations']})
    write(PROJECT,updated)
    for a in updated['animations']:shutil.copy2(stage/(a['name']+'.json'),RUNTIME/(a['name']+'.json'))
    write(stage/'revision.json',{'backup':str(backup),'updated':17,'hand_only_unchanged':'hunter_blink_fp'})
    print('Upper chest waist articulation and heading updated; backup:',backup)

if __name__=='__main__':main()
