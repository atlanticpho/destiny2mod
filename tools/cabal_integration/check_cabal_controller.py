"""Read Colossus schedule references and flight curves without evaluating unknown native AI host inputs.
Run with the first two combat capture roots and a fresh output directory.
"""
from pathlib import Path
import sys,struct,json
sys.path[:0]=['tools/weapon_pipeline','tools/destiny_skill_assets/latest','tools/fallen_integration','tools']
v,y,out=map(Path,sys.argv[1:4])
files={p.stem:p for d in (v,y)for p in (d/'current/raw').glob('*.bin')}
from source_motion import component_body
from hud_transition import decode_scalar_curve
import check_captain_schedule as C
from check_captain_schedule import controller,table,label,uint
def b(k):return files[k].read_bytes()
def body(k):return component_body(b(k))[0]
def t(k,o):return '%08X'%uint(b(k),o)
def link(k,off):
    return next(row[2]for path in (v,y)for line in (path/'refs.txt').read_text().splitlines()
                if (row:=line.split())[0]==k and int(row[1])==body(k)+off)
ai=C.source('80E13E53')
names=table(ai,184,4);values=table(ai,216,4);types=table(ai,232,1)
def read(actor,q):
    h=uint(ai,names[uint(ai,values[q])])
    kind=ai[types[q]]
    keys=controller(b(actor))
    key=keys[h]
    if kind==13:return t(actor,table(b(actor),32,4)[key])
    if kind==14:return struct.unpack_from('<f',b(actor),table(b(actor),64,4)[key])[0]
    assert kind==12
    return key
c='80E15B72'
assert link(c,936)=='80E13E53' and link(c,952)=='80E13E59'
profiles=[]
for i in range(8):
    off=7112+24*i
    assert uint(b(c),body(c)+off-16)==i
    actor=link(c,off)
    stage=read(actor,1244)
    name=next(n for n in ('default_staged_firing','heavy_railgun_staged_firing')if label(n)==int(stage,16))
    row=dict(index=i,controller=actor,stage=stage,stageLabel=name,hold=read(actor,6904),holdUltra=read(actor,6906),
             unresolved=[[read(actor,q),read(actor,q+1)]for q in (6901,6908)])
    for key in ['staged_firing_cooldown_min','staged_firing_cooldown_max','ability_timeout_min','ability_timeout_max','secondary_weapon_cooldown']:
        idx=controller(b(actor))[label(key)]
        row[key]=struct.unpack_from('<f',b(actor),table(b(actor),64,4)[idx])[0]
    profiles.append(row)
assert link('80E15B4C',7936)==link('80E15B4C',7960)=='80E1C609'
k='80E1C5F5'
pr=[decode_scalar_curve(b(k),body(k)+off+16,'latest',input_names=[str(i)for i in range(16)])for off in [88,176,264,368]]

# A nested 8080295A, linked by relative offset from the guidance body.
offset=body(k)+344
speed=offset+struct.unpack_from('<q',b(k),offset)[0]
assert speed==body(k)+1280 and uint(b(k),speed-4)==0x8080295A
assert uint(b(k),speed+28)==0x8080862F
curve=decode_scalar_curve(b(k),speed+40,'latest',input_names=['input0'])
assert curve['bytecode']==list(bytes.fromhex('4a0029004200032a2a290042010f2a290043024c00'))
assert curve['constants']==[[.5,0,0,0],[-2,3,0,0],[3]*4,[18]*4]
assert struct.unpack_from('<f',b('80E1C5F4'),body('80E1C5F4')+240)[0]==3
assert uint(b(k),body(k)-4)==0x80802960 and uint(b(k),body(k)+4)==0x80802D47
assert list(b(k)[body(k)+72:body(k)+77])==[3,0,1,0,0]
assert struct.unpack_from('<f',b(k),speed+0x78)[0]==45
assert abs(struct.unpack_from('<f',b(k),body(k)+0x1c0)[0]-2.61799383)<1e-6
# Separate shape record. Never bind dimensions to a flight rate.
assert uint(b('80E14D89'),body('80E14D89')+620)==0x80809135
(out/'missile-steering.json').write_text(json.dumps(dict(guidance=pr,nested=curve,
    owner=k,relative=344,input='active160 before accumulated step, shared 2960 reader model',
    sharedReader='prepare_swarm_continuation.py B8CE0/B8365/BB01D',
    flags=list(b(k)[body(k)+72:body(k)+77]),hostAcquisition='unverified',
    sources=['age15c','distance164','turnScale','periodic time']),indent=1))

idx=table(ai,184,4);values=table(ai,216,4);types=table(ai,232,1);expr=table(ai,56,8);vm=table(ai,72,8);defs=table(ai,88,36);tree=table(ai,248,8)
def ops(i):
 off,count=struct.unpack_from('<IB',ai,expr[i])
 for j in range(off,off+count):
  base,indirect=struct.unpack_from('<II',ai,vm[j])
  if indirect:yield -1,base
  else:
   q,op=struct.unpack_from('<II',ai,vm[base]);yield op,q

exits=table(ai,120,4)
def graph(i):
    if i==0xffffffff:return None
    return dict(index=i,mode=ai[expr[i]+5],ops=[graph(q) if op==-1 else [op,q] for op,q in ops(i)])
def slots(row):
    d=defs[row]
    enter,gate,write,update,end=struct.unpack_from('<5I',ai,d+12)
    return [enter,uint(ai,exits[gate]),write,update,end]
def token(i):
    assert ai[types[i]] in (7,12,13,14)
    return uint(ai,names[uint(ai,values[i])])
assert token(559)==label('staged_firing') and token(3222)==label('secondary_weapon')
assert token(6771)==0x18C64C65 and token(6780)==0x6B987518
assert list(ops(3516))==[(-1,284),(-1,3515)] and list(ops(3517))==[(23,559),(2,6771)]
assert list(ops(284))==[(23,559)] and list(ops(3515))==[(2,6771)]
assert [graph(i)['mode']for i in (284,3515,3516,3517,3518)]==[1,1,2,2,3]
assert list(ops(3518))==[(-1,3516),(-1,3517)]
assert list(ops(3524))==[(38,0),(66,158),(95,3222)]
assert list(ops(3534))==[(38,0),(95,3222)]
assert uint(b(c),body(c)+6656)==label('secondary_weapon')
for profile in profiles:
    actor=profile['controller']
    assert read(actor,6771)==read(actor,6780)==0
    assert read(actor,158)=='%08X'%label('default')
    profile.update(gate18C64C65=0,gate6B987518=0)
nodes={}
for i in (1244,1742,2686,3429,1246,1247,1744,2688,3431,1258,1261):
    row=slots(i)
    if i in (1244,1742,2686,3429):
        assert row[2]==3524
        op,q=list(ops(row[0]))[-1]
        assert op==19 and token(q+2)==label('secondary_weapon_cooldown')
        assert list(ops(row[1]))[:2]==[(-1,3520),(-1,3521)]
    nodes[i]=dict(zip(('slot12','slot16Indirect','slot20','slot24','slot28'),map(graph,row)))
assert slots(1258)[2]==3610 and (90,559)in ops(3610)
assert slots(1261)[4]==1772 and all((27,q)in ops(1772)for q in (2131,1761))
data=dict(controller=c,profiles=profiles,definitions=nodes,barrel='80E15B4C',projectile='80E1C609',
    scope='Static slot order. op19, op80, host writer clocks and linkage to a specific firing port not proven.')
(out/'controller-evidence.json').write_text(json.dumps(data,indent=1))
print('controllers',len(profiles),'definitions',len(nodes),'speed',speed-body(k))

# Cross-index all selector tokens against literal name operands of the AI
# graph. A tag in a condition is not by itself a writer for the selector.
from collections import defaultdict, Counter
rows=json.loads((out/'selector-report.json').read_bytes())
tokens=defaultdict(set)
for row in rows:
    for dim,condition in row['conditions'].items():
        for name,meta in condition.items():
            if name!='811C9DC5' and name in meta['matched_ancestors']:
                tokens[name].add(int(dim))
slots_by_expr=defaultdict(list)
for i in range(len(defs)):
    for off,ref in zip((12,16,20,24,28),slots(i)):
        slots_by_expr[ref].append([i,off])
parents=defaultdict(set)
hits=defaultdict(list)
for i in range(len(expr)):
    for op,q in ops(i):
        if op==-1:parents[q].add(i)
        elif ai[types[q]]==7:
            name='%08X'%token(q)
            if name in tokens:
                hits[name].append(dict(expression=i,mode=ai[expr[i]+5],opcode=op,operand=q))
def contexts(root):
    found=set()
    todo=[root]
    while todo:
        i=todo.pop()
        if i in found:continue
        found.add(i)
        todo.extend(parents[i])
    return [[j,off,i] for i in sorted(found) for j,off in slots_by_expr[i]]
for records in hits.values():
    for row in records:row['definitionSlotRoot']=contexts(row['expression'])
assert {s for s in hits}=={'21B65565','A4C2F6BD','A23B1807','FE13412D'}
assert [1200,20,3365] in contexts(3365)
index=[dict(token=n,dimensions=sorted(tokens[n]),operations=hits.get(n,[])) for n in sorted(tokens)]
(out/'selector-host.json').write_text(json.dumps(index,indent=1))
print('literal tokens',len(tokens),'matches',[(k,len(rows))for k,rows in hits.items()])

# 80E13E53 contains shared subtrees. A type-8 operand is an ordinal in
# the expanded group, never a global node index or a dictionary token.
groups=table(ai,40,20)
def node(j):return struct.unpack_from('<Hhhh',ai,tree[j])
def g(j):return struct.unpack_from('<II4HI',ai,groups[j])
def expand(j,parent=-1):
    yield j,parent
    child=node(j)[1]
    while child>=0:
        yield from expand(child,j)
        child=node(child)[2]
paths=[list(expand(g(n)[4])) for n in range(len(groups))]
assert all(len(p)==g(n)[3] for n,p in enumerate(paths))
def ref(q,kind):
    assert ai[types[q]]==kind
    return uint(ai,values[q])
def entry(p,i):
    j,parent=p[i]
    d=node(j)[0]
    return dict(local=i,node=j,parent=parent,definition=d,slots=slots(d))
result=[]
for group in range(len(paths)):
    p=paths[group]
    for i,(j,parent) in enumerate(p):
        d=node(j)[0]
        a,bx,cx,rx,zx=slots(d)
        if cx!=3524:continue
        enter=list(ops(a))
        assert enter[0]==(-1,3518) and enter[1][0]==19
        q=enter[1][1]
        assert ref(q,8)==i and ref(q+1,4)==2 and token(q+2)==label('secondary_weapon_cooldown')
        assert all(read(row['controller'],q+2)==1 for row in profiles)
        last=list(ops(bx))[-1][1]
        op,child=list(ops(last))[0]
        assert op==16 and ref(child,8)==i+1 and p[i+1][1]==j
        assert p[i-6][0]==parent and slots(node(parent)[0])[2]==3505
        assert [slots(node(p[i+x][0])[0])[2]for x in [3,14,17]]==[3534,3610,3624]
        alt=slots(node(p[i+3][0])[0])[0]
        op,q2=list(ops(alt))[0]
        assert op==19 and ref(q2,8)==i+3 and ref(q2+1,4)==3
        assert ref(q2+2,2)==0x3f800000
        result.append(dict(group=group,key='%08X'%g(group)[0],size=len(p),root=entry(p,0),
             fight=entry(p,i-6),secondary=entry(p,i),selfOperand=q,child=entry(p,i+1),
             exitOperand=child,alternate=entry(p,i+3),alternateSelf=q2,primary=entry(p,i+14),
             primaryChild=entry(p,i+17),guard=graph(a),leave=graph(bx),alternateGuard=graph(alt)))
assert len(result)==4 and list(ops(3505))==[(97,1812)] and token(1812)==label('fight_open')
assert g(450)[1]==label('secondary_weapon') and slots(node(paths[450][1][0])[0])[2]==4854
(out/'tactical-transitions.json').write_text(json.dumps(dict(groups=len(groups),occurrences=sum(map(len,paths)),
    transitions=result,separateGroup=[entry(paths[450],i)for i in range(3)],separateWrites=graph(4854),
    unresolved=['op19 comparator and timebase','op80 provider','shoulder port selection','host AI frame order']),indent=1))
print('verified groups, expanded nodes, secondary paths',len(groups),sum(map(len,paths)),len(result))


# Keep each occurrence rather than collapsing all identical definition
# rows. Mode-sensitive ops (such as 19) must not be counted as predicates
# in command slots.
def walkOps(i):
    if i==0xffffffff:return
    for opcode,operand in ops(i):
        if opcode==-1:yield from walkOps(operand)
        else:yield i,opcode,operand
commands=[]
clockRefs=[]
for gi,p in enumerate(paths):
    for local,(j,parent) in enumerate(p):
        d=node(j)[0]
        for slot,ex in zip((12,16,20,24,28),slots(d)):
            for where,op,q in walkOps(ex):
                if slot in (12,16) and op==19:
                    to=ref(q,8)
                    assert 0<=to<len(p)
                    clockRefs.append([gi,local,slot,where,to,ref(q+1,4)])
                if op in (90,95,97) and ai[types[q]]==7 and token(q) in {label(name) for name in
                   ('combat','fight_open','staged_firing','secondary_weapon','bab_ability_active','melee_charge_approach','jetpack_bombardment')}:
                    commands.append(dict(group=gi,local=local,node=j,parent=parent,definition=d,slot=slot,
                                      expression=where,opcode=op,token='%08X'%token(q)))
sec=[e for e in commands if e['opcode']==95 and e['token']=='%08X'%label('secondary_weapon')]
assert len(sec)==23 and {e['slot'] for e in sec}=={20}
(out/'condition-writes.json').write_text(json.dumps(dict(commands=commands,
    op19Columns=['group','local','slot','expression','reference','comparison'],op19=clockRefs),indent=1))
print('op19',len(clockRefs),'self',sum(x[1]==x[4]for x in clockRefs),'secondary entries',len(sec))
