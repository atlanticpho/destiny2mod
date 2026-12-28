"""Offline orthographic cube preview of numeric Blockbench keys (no game launch)."""
import json,math,argparse
from pathlib import Path
import numpy as np
from PIL import Image,ImageDraw
from revise_arc_reference import rotation,sample
from guardian_blockbench import bake_keys

def translation(v):
    m=np.eye(4);m[:3,3]=v;return m
def transform(origin,rot,pos=(0,0,0)):
    r=np.eye(4);r[:3,:3]=rotation(rot)
    return translation(np.array(origin)+np.array(pos))@r@translation(-np.array(origin))
def prepare_animation(animation):
    return {uid:{ch:np.array(bake_keys([k for k in b.get('keyframes',[]) if k['channel']==ch]))
                 for ch in ('position','rotation') if any(k['channel']==ch for k in b.get('keyframes',[]))}
            for uid,b in animation['animators'].items()}

def frame(project,animation,t,facing=False,prepared=None):
    nodes={g['uuid']:g for g in project.get('groups',[])}
    cubes={c['uuid']:c for c in project['elements']}
    poses={}
    if prepared is not None:
        poses={uid:{ch:[float(np.interp(t,keys[:,0],keys[:,j])) for j in (1,2,3)] for ch,keys in channels.items()}
               for uid,channels in prepared.items()}
    elif animation:
        for uid,b in animation['animators'].items():
            poses[uid]={ch:sample([k for k in b.get('keyframes',[]) if k['channel']==ch],t) for ch in ['position','rotation'] if any(k['channel']==ch for k in b.get('keyframes',[]))}
    faces=[]
    def walk(items,parent,part=''):
        for item in items:
            if isinstance(item,dict):
                g=nodes.get(item['uuid'],item);pose=poses.get(item['uuid'],{})
                m=parent@transform(g['origin'],np.array(g.get('rotation',[0,0,0]))+np.array(pose.get('rotation',[0,0,0])),pose.get('position',[0,0,0]))
                walk(item.get('children',[]),m,g.get('name',''))
            elif item in cubes:
                c=cubes[item];m=parent@transform(c.get('origin',[0,0,0]),c.get('rotation',[0,0,0]))
                verts=[]
                for i in range(8):
                    v=np.array([c['to' if i&(1<<j) else 'from'][j] for j in range(3)]+[1]);verts.append((m@v)[:3])
                color=(190,197,215)
                if 'right' in part:color=(226,133,98)
                elif 'left' in part:color=(96,169,220)
                elif part=='head':color=(220,212,167)
                for idx in [(0,1,3,2),(4,6,7,5),(0,4,5,1),(2,3,7,6),(0,2,6,4),(1,5,7,3)]:faces.append(([verts[i] for i in idx],color))
                # Optional preview-only front markers make yaw visible on the
                # otherwise symmetric untextured cubes. No asset geometry changes.
                if facing and c.get('name') in ('head_cube','chest'):
                    z=max(c['from'][2],c['to'][2])+.02
                    if c['name']=='head_cube':
                        marker=[(-2.8,-29.5,z),(2.8,-29.5,z),(2.8,-28.5,z),(-2.8,-28.5,z)];ink=(40,52,62)
                    else:
                        marker=[(-2.8,-22.7,z),(2.8,-22.7,z),(0,-19.2,z)];ink=(55,220,176)
                    faces.append(([(m@np.array([*v,1.]))[:3] for v in marker],ink))
    walk(project['outliner'],np.eye(4))
    return faces

def render(project,name,times,path,direction=None,facing=False):
    a=next(x for x in project['animations'] if x['name']==name)
    prepared=prepare_animation(a)
    im=Image.new('RGB',(len(times)*260,400),(25,29,38));draw=ImageDraw.Draw(im)
    direction=np.array(direction if direction is not None else [.65,.35,-.8],dtype=float);direction/=np.linalg.norm(direction)
    right=np.cross(np.array([0,1,0]),direction);right/=np.linalg.norm(right);up=np.cross(direction,right)
    for col,t in enumerate(times):
        def projection(v):return(col*260+130+float(v@right)*7,310-float(v@up)*7)
        faces=frame(project,a,t,facing=facing,prepared=prepared)
        for verts,color in sorted(faces,key=lambda f:float(np.mean(f[0],axis=0)@direction)):
            n=np.cross(verts[1]-verts[0],verts[2]-verts[0]);n/=max(np.linalg.norm(n),1e-6)
            shade=.6+.4*abs(float(n@direction));draw.polygon([projection(v) for v in verts],fill=tuple(int(c*shade) for c in color),outline=(35,40,48))
        draw.text((col*260+12,12),f'{name}  {t/20:.2f}s',fill='white')
        draw.line([projection(np.array([0,0,0])),projection(np.array([0,0,-8]))],fill=(100,230,155),width=3)
        draw.text((col*260+12,365),'RIGHT = orange / LEFT = blue',fill=(220,220,220))
    path.parent.mkdir(parents=True,exist_ok=True);im.save(path)
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('project');p.add_argument('output')
    p.add_argument('--names',help='Comma separated animation names (default: all)')
    p.add_argument('--times',help='Comma separated ticks (default: 0,2,6,10,14,18)')
    p.add_argument('--direction',help='Camera direction vector (default: 0.65,0.35,-0.8)')
    p.add_argument('--suffix',default='',help='Appended to the output file name')
    p.add_argument('--facing',action='store_true',help='Show preview-only face/chest front markers')
    args=p.parse_args()
    data=json.loads(Path(args.project).read_text(encoding='utf-8'))
    names=args.names.split(',') if args.names else None
    times=[float(t) for t in args.times.split(',')] if args.times else [0,2,6,10,14,18]
    direction=[float(v) for v in args.direction.split(',')] if args.direction else None
    for a in data['animations']:
        if names and a['name'] not in names:continue
        render(data,a['name'],times,Path(args.output)/(a['name']+args.suffix+'.png'),direction,args.facing)
