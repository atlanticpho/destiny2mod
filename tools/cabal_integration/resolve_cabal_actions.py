"""Compile native selector paths offline, retaining evidence for every condition and unresolved host input."""
import sys,json,struct
from pathlib import Path
from collections import defaultdict
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'weapon_pipeline'))
from source_motion import component_body
from inspect_clips import array
v,y=map(Path,sys.argv[1:3])
files={p.stem:p for d in (v,y) for p in (d/'current/raw').glob('*.bin')}
def b(k):return files[k].read_bytes()
def t(k,o):return '%08X'%struct.unpack_from('<I',b(k),o)[0]
def body(k):return component_body(b(k))[0]
def kind(k):return '%08X'%component_body(b(k))[1]
def comp(k):return [t(k,i) for i in array(b(k),8,12)]
if len(sys.argv)>3:y=Path(sys.argv[3])
acts=json.loads((v/'action-selector-proof.json').read_bytes())
from decode_action_selectors import decode_registry,select
regs='80E11A49 80E1C0AC 80E1D8A7 80E11A49 80E11A49 80E1C48C 80E12E69 80E11A49 80E11A49 80E1C1DA'.split()
rgs=[decode_registry(b(k),{})for k in regs]
dct={l[:8]:l[9:]for l in (v.parent/'fallen-wards-20261223/dict.txt').read_text().splitlines()}
ns={t['name_hash']for a in acts for x in a['entries']for t in x['conditions']}
actors='80E1B11F 80E1B12E 80E1B0E7 80E1B0CE 80E1B0D3 80E1B0EE 80E1B033 80E2EE5C'.split()
guns='80CF142C 80CF176D 80CF1478 80CF142E 80CF1428 80CF1430 80CF1426 80CF1781 80CF142A 80D0F2DE 80D0F2E2'.split()
def token(k,c,o):
 a=next(i for i in comp(k)if i in files and kind(i)=='8080'+c)
 return t(a,body(a)+o)

config=[[1],[0],[4],[3,5],[6],[7,8],[None],[9,2,10],[None],[None]]
families='legionary phalanx psion centurion incendior colossus scorpius bracus_zahn gladiator war_beast'.split()
report=[];output={}
for i,(name,bank,reg) in enumerate(zip(families,acts,rgs)):
    rows=bank['entries']
    roles=output[name]={}
    actor=token(actors[i],'25F8',176) if i<8 else '811C9DC5'
    for row in rows:
        # Enumerate each authored branch, including actions the MC host does not request.
        visited=set();leaves=set();dimensions=defaultdict(set)
        def walk(link,idx):
            if idx<0 or (link,idx) in visited:return
            visited.add((link,idx))
            node=row['conditions'][idx]
            dim=row['links'][link][0]
            dimensions[dim].add(node['name_hash'])
            for key in ('less','greater'):walk(link,node[key])
            r=node['result']
            if r<0:leaves.add(-r-1)
            elif r:walk(r-1,row['links'][r-1][1])
        if row['links']:walk(0,row['links'][0][1])
        else:leaves.add(0)
        assert len(set(n for l,n in visited))==len(row['conditions'])
        cases={}
        for dim,tokens in dimensions.items():
            cases[dim]={}
            for key in sorted(tokens|set(reg.get(dim,{}))):
                matches=reg.get(dim,{}).get(key,{}).get('ancestors',[key])
                cases[dim][key]=dict(label=dct.get(key),matched_ancestors=[k for k in matches if k in tokens])
        audit=dict(actor=name,action=row['action_hash'],names=row['names'],links=row['links'],nodes=len(visited),
                   conditions=cases,leaves=sorted(leaves),resolved=[])
        report.append(audit)
        for slot,gun in enumerate(config[i]):
            weapon=token(guns[gun],'356E',1516) if gun is not None else '811C9DC5'
            ctx={3:weapon,10:'A4C2F6BD',13:'ACE6F0CE',15:'811C9DC5',16:'40DCC1A1',23:actor}
            for situation,over in [('ground',{}),('pod',{16:'75AB2A3E'}),('alert',{10:'2B059A81'}),('charge',{15:'21B65565'}),('bombard',{15:'A23B1807'})]:
                if over and not set(over)&dimensions.keys():continue
                result=select(row,ctx|over,reg)
                clips=[(x['clip'],x['weight']) for x in result.get('choices') or []]
                audit['resolved'].append(dict(slot=slot,context=ctx|over,scenario=situation,result=result))
                if not clips:continue
                for role in row['names']:
                    if slot and role!='fire_1':continue
                    if situation=='pod' and role=='airborne':roles['drop_pod']=clips
                    if situation=='pod' and role=='jump_up_high_exit':roles['pod_land']=clips
                    if situation=='ground':
                        roles[('fire'+(str(slot) if slot else '')) if role=='fire_1' else role]=clips
for filename,obj in [('selector-report',report),('selection',output)]:
    (y/(filename+'.json')).write_text(json.dumps(obj,separators=(',',':')))
print(len(report),'rows',sum(r['nodes'] for r in report),'conditions',sum(len(r['resolved']) for r in report),'cases')
# Walk the feasible token paths on demand. Only enumerate a new dimension
# when it is actually requested by the tree, never the full registry product.
evidence=[]
for bank,reg in zip(acts,rgs):
    for row in bank['entries']:
        allPaths=set();leaves=set();seen=set()
        def visit(ctx):
            result=select(row,ctx,reg)
            if 'missing_dimension' in result:
                dim=result['missing_dimension']
                start=row['links'][result['missing_link']][1]
                keys=set()
                def collect(n):
                    if n<0:return
                    node=row['conditions'][n]
                    keys.add(node['name_hash'])
                    collect(node['less']);collect(node['greater'])
                collect(start)
                for value in set(reg.get(dim,{}))|keys:
                    visit({**ctx,dim:value})
                return
            if result.get('choices') is None:return
            path=tuple((p['dimension'],p['token'],p['entry_fallback'])for p in result['path'])
            allPaths.add(path)
            seen.update(p[1]for p in path)
            leaves.add(next(i for i,g in enumerate(row['choices'])if g is result['choices']))
        visit({})
        evidence.append(dict(actor=bank['actor'],action=row['action_hash'],paths=len(allPaths),leaves=sorted(leaves),
             missing=sorted(set(range(len(row['choices'])))-leaves),
             unseen=sorted({n['name_hash'] for n in row['conditions']}-seen)))
(y/'selector-coverage.json').write_text(json.dumps(evidence))
print('paths',sum(e['paths']for e in evidence),'leaves',sum(len(e['leaves'])for e in evidence),
      'not selected',sum(len(e['missing'])for e in evidence),'unseen',sum(len(e['unseen'])for e in evidence))
