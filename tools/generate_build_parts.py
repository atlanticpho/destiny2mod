"""Build the static construction resources from the same quarter-grid intervals as WoolLayerBlock."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources'
A = ROOT / 'assets/destiny2mod'
D = ROOT / 'data/destiny2mod'
MOD = 'destiny2mod:'
P = 'red_armor_plate'
colors = 'white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()
zh = '白 橙 品红 淡蓝 黄 黄绿 粉红 灰 淡灰 青 紫 蓝 棕 绿 红 黑'.split()
cuts = [(start, size) for size in range(1,4) for start in range(5-size)]

def write(path, text):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(text+'\n',encoding='utf8',newline='\n')

def emit(path, obj):
    write(path.with_suffix('.json'), json.dumps(obj,indent=2,ensure_ascii=False))

def recipe(name, rows, keys, result, count):
    emit(D/'recipe'/name,dict(type='minecraft:crafting_shaped',category='building',pattern=rows,
        key={k:{'item':v} for k,v in keys.items()},result={'id':result,'count':count}))

def loot(name, wool=False):
    funcs=[]
    if wool:
        for i,(_,size) in enumerate(cuts,1):
            if size==1: continue
            cond=dict(condition='minecraft:block_state_property',block=MOD+name,properties=dict(cut=str(i)))
            funcs.append(dict(function='minecraft:set_count',count=size,conditions=[cond]))
    funcs.append(dict(function='minecraft:explosion_decay'))
    entry=dict(type='minecraft:item',name=MOD+name,functions=funcs)
    emit(D/'loot_table/blocks'/name,dict(type='minecraft:block',pools=[dict(rolls=1,entries=[entry])]))

def unlock(name, materials):
    criteria={k:{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':v}]}} for k,v in materials.items()}
    emit(D/'advancement/recipes/building_blocks'/name,dict(parent='minecraft:recipes/root',criteria=criteria,rewards=dict(recipes=[MOD+name])))

for i,(start,size) in enumerate(cuts,1):
    bottom, top = 4*start,4*(start+size)
    faces={}
    for f in 'west east north south up down'.split():
        data={'texture':'#all'}
        if f not in ['up','down'] or (f=='up' and top==16) or (f=='down' and bottom==0):data['cullface']=f
        faces[f]=data
    emit(A/f'models/block/layers/cut_{i}',dict(parent='minecraft:block/block',textures=dict(particle='#all'),
        elements=[{'from':[0,bottom,0],'to':[16,top,16],'faces':faces}]))

for color in colors:
    name=color+'_wool_layer'
    base='minecraft:'+color+'_wool'
    variants={}
    for i in range(1,10):
        model=f'block/layers/{color}_{i}'
        emit(A/'models'/model,dict(parent=MOD+f'block/layers/cut_{i}',textures=dict(all='minecraft:block/'+color+'_wool')))
        variants['cut='+str(i)]={'model':MOD+model}
    emit(A/'blockstates'/name,{'variants':variants})
    emit(A/'models/item'/name,{'parent':variants['cut=1']['model']})
    recipe(name,['WL'],{'W':base,'L':'minecraft:leather'},MOD+name,4)
    recipe(name+'_packed',['WW','WW'],{'W':MOD+name},base,1)
    unlock(name,{'wool':base})
    unlock(name+'_packed',{'layer':MOD+name})
    loot(name, True)

# North is -Z. Corner shapes meet the north- and east-facing runs.
def ring(t,join):
    if join=='straight':return [(0,1-t),(1,1-t),(1,1),(0,1)]
    if join=='outer':return [(0,1-t),(t,1-t),(t,1),(0,1)]
    return [(0,0),(t,0),(t,1-t),(1,1-t),(1,1),(0,1)]

def obj(join,a,b):
    out=['mtllib plate.mtl','usemtl red']
    count=0
    def face(points,uv):
        nonlocal count
        pts=list(dict.fromkeys(points))
        if len(pts)<3:return
        ids=[]
        for p in pts:
            x,y,z=p
            u,v=uv(x,y,z)
            out.extend([f'v {x:g} {y:g} {z:g}',f'vt {u:g} {v:g}'])
            count+=1
            ids.append(f'{count}/{count}')
        out.append('f '+' '.join(ids))
    def cap(t,y):
        if join=='inner':
            # Split the horizontal L into two rectangles.
            rects=[(0,0,t,1),(t,1-t,1,1)]
        else:rects=[(0,1-t,t if join=='outer' else 1,1)]
        for x,z,X,Z in rects:
            p=[(x,y,z),(X,y,z),(X,y,Z),(x,y,Z)]
            face(p[::-1] if y else p,lambda x,y,z:(x,z))
    cap(a,0)
    cap(b,1)
    low=[(x,0,z) for x,z in ring(a,join)]
    high=[(x,1,z) for x,z in ring(b,join)]
    for i in range(len(low)):
        k=(i+1)%len(low)
        pts=[low[i],high[i],high[k],low[k]]
        face(pts,(lambda x,y,z:(x,1-y)) if i%2==0 else (lambda x,y,z:(z,1-y)))
    return '\n'.join(out)

variants={}
write(A/'models/block/plate/plate.mtl','newmtl red\nKa 0 0 0\nKd 1 1 1\nmap_Kd minecraft:block/red_terracotta')
for join in ['straight','outer','inner']:
    for inward in [False,True]:
        for phase in range(4):
            a,b=phase/4,(phase+1)/4
            if inward:a,b=1-a,1-b
            model='block/plate/'+join+('_in_' if inward else '_out_')+str(phase)
            write(A/('models/'+model+'.obj'),obj(join,a,b))
            emit(A/'models'/model,{'parent':'minecraft:block/block','loader':'neoforge:obj',
                'model':MOD+'models/'+model+'.obj','emissive_ambient':False,
                'textures':{'particle':'minecraft:block/red_terracotta'}})
            for i,d in enumerate(['north','east','south','west']):
                state=f'facing={d},inward={str(inward).lower()},join={join},phase={phase}'
                variants[state]={'model':MOD+model,'y':90*i}
assert len(variants)==96
emit(A/'blockstates'/P,{'variants':variants})
# Item inherits transforms, explicit loader for the custom geometry.
item=json.loads((A/'models/block/plate/straight_out_2.json').read_text())
emit(A/'models/item'/P,item)
emit(D/'recipe'/P,{'type':'minecraft:crafting_shapeless','category':'building',
    'ingredients':[{'item':'minecraft:red_terracotta'},{'item':'minecraft:iron_nugget'}],'result':{'id':MOD+P}})
loot(P)
unlock(P,{'clay':'minecraft:red_terracotta'})

