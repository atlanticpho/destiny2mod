"""Compile the seven authored Blockbench assemblies. Run with the path to the models directory.
Geometry and alpha-cut projections are baked offline, never read Blockbench files at runtime.
"""
import base64, hashlib, io, json, math, sys, zlib
from pathlib import Path
import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / 'src/main'
JAVA = ROOT / 'java/com/atlanticpho/destiny2mod/building/door'
ASSETS = ROOT / 'resources/assets/destiny2mod'
DATA = ROOT / 'resources/data/destiny2mod'
TYPES = [
    ('S','cabin','舱室门','Cabin Door',5,4,0),
    ('M','service','检修门','Service Door',3,4,-1.07),
    ('W','wide','扁宽门','Wide Door',9,4,0),
    ('HA','split','横移重载闸','Sliding Freight Gate',21,10,0),
    ('HB','lift','提升重载闸','Vertical Freight Gate',21,10,0),
    ('G','base','基地大门','Base Gate',31,13,0),
    ('R','tunnel','隧道圆门','Tunnel Door',33,21,0)]
# normal, increasing U and increasing V in Blockbench coordinates
AXES = dict(east=(1,-3,-2),west=(-1,3,-2),up=(2,1,3),down=(-2,1,-3),
            south=(3,1,-2),north=(-3,-1,-2))

def save(p,data):
    p.parent.mkdir(exist_ok=True,parents=True)
    p.write_bytes(data if isinstance(data,bytes) else
                  (json.dumps(data,ensure_ascii=False,separators=(',',':'))+'\n').encode())

def rotation(degrees):
    x,y,z=np.radians(degrees)
    X,Y,Z=np.cos([x,y,z]);u,v,w=np.sin([x,y,z])
    return np.array([[Z*Y,Z*v*u-w*X,Z*v*X+w*u],[w*Y,w*v*u+Z*X,w*v*X-Z*u],[-v,Y*u,Y*X]])

def compile_model(doc):
    bones={g['uuid']:g for g in doc['groups']}
    cubes={c['uuid']:c for c in doc['elements']}
    animations={a['name']:a for a in doc['animations']}
    assert set(animations)=={'open','close'}
    nodes=[]
    def visit(tree,parent,pivot):
        uid=tree['uuid'];g=bones[uid]
        center=np.array(g['origin'])/16
        assert not any(g['rotation'])
        i=len(nodes)
        node=dict(name=g['name'],parent=parent,origin=(center-pivot).tolist(),quads=[])
        nodes.append(node)
        for mode,anim in animations.items():
            keys=anim['animators'].get(uid,{}).get('keyframes',[])
            for channel in ['position','rotation']:
                curve=[]
                for key in keys:
                    if key['channel']!=channel: continue
                    assert key['interpolation']=='linear'
                    point=key['data_points'][0]
                    curve.append([key['time']]+[float(point[d])/(16 if channel=='position' else 1) for d in 'xyz'])
                node[mode+'_'+channel]=sorted(curve)
        for ref in tree['children']:
            if isinstance(ref,dict):
                visit(ref,i,center)
                continue
            c=cubes.pop(ref)
            assert c['type']=='cube'
            half=(np.array(c['to'])-c['from'])/32
            assert np.allclose((np.array(c['from'])+c['to'])/2,c['origin'],atol=.0001)
            pivot_c=np.array(c['origin'])/16-center
            rot=rotation(c['rotation'])
            for key,(n,u,v) in AXES.items():
                face=c['faces'][key]
                if face['texture'] is None:continue
                assert face['texture']==0 and not face.get('rotation')
                def axis(t):return rot[:,abs(t)-1]*np.sign(t)
                normal=axis(n)
                a,b,cx,d=np.array(face['uv'])/512
                q=list(normal)
                for dx,dy in [(-1,-1),(-1,1),(1,1),(1,-1)]:
                    pos=pivot_c+normal*half[abs(n)-1]+dx*axis(u)*half[abs(u)-1]+dy*axis(v)*half[abs(v)-1]
                    q.extend([*pos,a if dx<0 else cx,b if dy<0 else d])
                node['quads'].append(np.round(q,8).tolist())
    for t in doc['outliner']:visit(t,-1,np.zeros(3))
    assert not cubes
    return dict(nodes=nodes,open=animations['open']['length'],close=animations['close']['length'])

def project(model,atlas,w,h,offset,mode,time,res=2):
    # Orthographic alpha-tested silhouette. Four collision samples per occupied cell.
    size=(h*res,w*res)
    depth=np.full(size,-np.inf)
    rgba=np.zeros((*size,4),np.uint8)
    transforms=[]
    for node in model['nodes']:
        def sample(channel):
            keys=np.array(node[mode+'_'+channel])
            if not len(keys):return np.zeros(3)
            return np.array([np.interp(time,keys[:,0],line) for line in keys[:,1:].T])
        r,b=transforms[node['parent']] if node['parent']>=0 else (np.eye(3),np.array([w/2+offset,0,0]))
        b=b+r@(node['origin']+sample('position'))
        r=r@rotation(sample('rotation'))
        transforms.append((r,b))
        if not node['quads']:continue
        quads=np.array(node['quads'])
        for q in quads[quads[:,:3]@r[2]>.00001]:
            pts=q[3:].reshape(4,5)
            p=pts[:,:3]@r.T+b
            x0,y0=np.maximum(0,np.floor(p[:,:2].min(0)*res).astype(int))
            x1,y1=np.minimum(size[::-1],np.ceil(p[:,:2].max(0)*res).astype(int))
            if x1<=x0 or y1<=y0:continue
            Y,X=np.mgrid[y0:y1,x0:x1]
            a,c=p[3]-p[0],p[1]-p[0]
            det=a[0]*c[1]-a[1]*c[0]
            if abs(det)<1e-10:continue
            dx=(X+.5)/res-p[0,0];dy=(Y+.5)/res-p[0,1]
            u=(dx*c[1]-dy*c[0])/det;v=(dy*a[0]-dx*a[1])/det
            z=p[0,2]+u*a[2]+v*c[2]
            ok=(u>=0)&(v>=0)&(u<=1)&(v<=1)&(z>=depth[Y,X])
            if not np.any(ok):continue
            xx,yy=X[ok],Y[ok]
            tex=pts[0,3:]+u[ok,None]*(pts[3,3:]-pts[0,3:])+v[ok,None]*(pts[1,3:]-pts[0,3:])
            col=atlas[tuple(np.clip(tex*512,0,511).astype(int).T[::-1])]
            vis=col[:,3]>=128
            rgba[yy[vis],xx[vis]]=col[vis]
            depth[yy[vis],xx[vis]]=z[ok][vis]
    return rgba

def main(directory):
    compiled=[]
    for code,key,zh,en,w,h,offset in TYPES:
        source=(directory/(code+'.bbmodel')).read_bytes()
        doc=json.loads(source)
        assert len(doc['textures'])==1 and doc['resolution']==dict(width=512,height=512)
        png=base64.b64decode(doc['textures'][0]['source'].split(',')[1])
        img=np.array(Image.open(io.BytesIO(png)).convert('RGBA'))
        assert img.shape==(512,512,4)
        model=compile_model(doc)
        model['sha256']=hashlib.sha256(source).hexdigest()
        model['offset']=offset
        save(ASSETS/'cabal_doors'/(key+'.json'),model)
        save(ASSETS/'textures/block/cabal_door'/(key+'.png'),png)
        # Render a small orthographic item sprite from the same masked surfaces.
        icon=Image.fromarray(project(model,img,w,h,offset,'open',0,math.ceil(112/w))[::-1].copy())
        icon.thumbnail((60,60),Image.Resampling.LANCZOS)
        canvas=Image.new('RGBA',(64,64))
        canvas.paste(icon,((64-icon.width)//2,(64-icon.height)//2))
        kit='cabal_'+key+'_kit'
        path=ASSETS/'textures/item'/(kit+'.png')
        path.parent.mkdir(exist_ok=True,parents=True)
        canvas.save(path)
        save(ASSETS/'models/item'/(kit+'.json'),dict(parent='minecraft:item/generated',textures={'layer0':'destiny2mod:item/'+kit}))
        frames=[]
        for mode in ['open','close']:
            count=math.ceil(model[mode]*20)
            for tick in range(count+1):
                cells=project(model,img,w,h,offset,mode,min(tick/20,model[mode]))[:,:,3]>0
                bits=cells.reshape(h,2,w,2).transpose(0,2,1,3).reshape(h,w,4)@[1,2,4,8]
                frames.append(bits.astype(np.uint8))
        assert np.array_equal(frames[0],frames[-1])
        payload=base64.b64encode(zlib.compress(np.array(frames).tobytes(),9)).decode()
        compiled.append(f'    {code}("{key}", {w}, {h}, {model["open"]}f, {model["close"]}f,\n            "{payload}")')
        print(code,len(doc['elements']),sum(len(n['quads']) for n in model['nodes']),len(frames),flush=True)
    output=JAVA/'DoorType.java'
    original=output.read_text(encoding='utf-8')
    a='    // Generated profiles begin\n';b='    // Generated profiles end'
    output.write_text(original.split(a)[0]+a+',\n'.join(compiled)+';\n'+b+original.split(b)[1],encoding='utf-8')

if __name__=='__main__':
    main(Path(sys.argv[1]))
