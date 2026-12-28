"""Bounded skill wrapper dependency inventory; raw links remain candidates."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json, sqlite3, struct, sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
OUT=EV/'remaining_actions_mesh_20261012/mesh'
sys.path.insert(0,str(_project_path(Path(__file__)).parent))
from trace_player import u32,resource
from trace_action_graph import typed
TARGETS={'Hammer of Sol','Burning Maul','Sentinel Shield','Shield Throw','Arc Staff','Gathering Storm','Silence and Squall',"Winter’s Wrath","Winter's Wrath",'Weighted Throwing Knife','Knife Trick','Withering Blade','Throwing Hammer','Spectral Blades','Blade Barrage'}
def main():
    OUT.mkdir(parents=True,exist_ok=True)
    db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    meta={h:(c,s,p) for h,c,s,p in db.execute('SELECT hash,class,size,package FROM entries WHERE class IN (2155911896,2155911942)')}
    # Include every small source tag class for candidate inventory, without any inferred binding.
    meta={h:(c,s,p) for h,c,s,p in db.execute('SELECT hash,class,size,package FROM entries WHERE type IN (8,16) AND size<2097152')}
    h64={int(a,16):b for a,b in db.execute('SELECT hash64,hash32 FROM hash64')}
    dirs=[OUT/'raw',EV/'priority_actions_20261012/owned_run1/raw',EV/'raw',EV/'sequence_cast_batch_20261012/owned_run1/raw',EV/'named_melee_batch_20261011/owned_run1/raw']
    cache={};missing=set()
    def read(h):
        if h not in cache:
            cache[h]=next((p.read_bytes() for d in dirs if (p:=d/(h+'.bin')).exists()),None)
            if cache[h] is None:missing.add(h)
        return cache[h]
    join=json.loads((_project_path(ROOT/'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json')).read_bytes())
    rows=[];seen=set()
    for item in join['records']:
        if not any(c['name'] in TARGETS for c in item['catalog_contexts']):continue
        itemrow=dict(inventory_hash=item['inventory_hash'],contexts=item['catalog_contexts'],item_hash=item['source_hash'],wrappers=[])
        for prop in item['property_rows']:
            h=prop['conditional_wrapper'];data=read(h)
            if data is None:continue
            wrapper=dict(hash=h,components=[])
            for o in typed(data,8,12,0x80809ACD):
                c=f'{u32(data,o):08X}';b=read(c)
                comp=dict(hash=c,owner_row=o,resources=[],candidate_links=[])
                if b is not None:
                    comp['resources']=[dict(pointer=o,schema=f'{res[0]:08X}',origin=res[1]) for o in (8,16,24) if (res:=resource(b,o))]
                    for off in range(0,len(b)-3,4):
                        v=u32(b,off)
                        if v in meta and v!=int(c,16):
                            cls,size,pkg=meta[v]
                            tag=f'{v:08X}'
                            comp['candidate_links'].append(dict(offset=off,hash=tag,schema=f'{cls:08X}',bytes=size,package=pkg,confirmed_binding=False))
                            if cls==0x80809AD8:read(tag)
                        if off+8<=len(b) and (big:=struct.unpack_from('<Q',b,off)[0]) in h64 and h64[big] in meta:
                            v=h64[big];cls,size,pkg=meta[v];tag=f'{v:08X}'
                            comp['candidate_links'].append(dict(offset=off,hash=tag,hash64=f'{big:016X}',schema=f'{cls:08X}',bytes=size,package=pkg,confirmed_binding=False))
                            if cls==0x80809AD8:read(tag)
                wrapper['components'].append(comp)
            itemrow['wrappers'].append(wrapper)
        rows.append(itemrow)
    (OUT/'wrapper_candidates.json').write_text(json.dumps(dict(rows=rows,missing=sorted(missing)),ensure_ascii=False,indent=2),encoding='utf-8')
    (OUT/'tags.txt').write_text('\n'.join(sorted(missing))+'\n',encoding='ascii')
    print('items',len(rows),'missing',len(missing))
    for r in rows:
        print(r['contexts'][0]['name'],[(w['hash'],[(c['hash'],[(a['schema'],a['origin']) for a in c['resources']],[(l['hash'],l['offset']) for l in c['candidate_links'] if l['schema']=='80809AD8']) for c in w['components']]) for w in r['wrappers']])
if __name__=='__main__':main()
