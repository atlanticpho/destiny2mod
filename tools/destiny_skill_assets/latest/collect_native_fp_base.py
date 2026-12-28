"""Bounded named base-action constituents on the already established owned FP actor.

This follows the inventory WeaponSkeletonEntityD2 field, actor-owned action table,
selector branch, exact pool handle, and physical Hash64 record. It does not choose
a live combat/social/weapon input, or infer a gameplay event from action duration.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import sqlite3
import struct
import sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from collect_named_melee_actions import ref,save
from decode_action_selectors import decode,decode_registry,fnv
from inspect_clips import inspect
from trace_action_graph import typed
from trace_player import resource,u32

NAMES=('idle','iron_sight_idle','jump','sprint_enter','sprint_loop','sprint_exit','land_soft','ready','put_away')


def need(value,message):
    if not value:raise ValueError(message)


def collect(raw,owned):
    sources={}
    def read(tag):
        p=raw/(tag+'.bin');data=p.read_bytes();need(struct.unpack_from('<Q',data)[0]==len(data),'Invalid source '+tag)
        sources[tag]=ref(p);return data
    ownership=owned['ownership'];actor=read(ownership['entity']);members={f'{u32(actor,o):08X}':o for o in typed(actor,8,12,0x80809ACD)}
    components=ownership['components']
    for role in ('actions','control','skeleton'):
        r=components[role];data=read(r['tag']);need(r['tag'] in members and resource(data,24)==(int(r['schema'],16),r['body_offset']),'FP owned role differs: '+role)
    item=read(ownership['component']);field=ownership['field_offset']
    need(item[field:field+16].hex()==ownership['raw16_hex'],'Inventory FP actor field differs')
    action=read(components['actions']['tag']);origin=resource(action,24)[1]
    tags=[components[k]['tag'] for k in ('bank','registry','selector')]
    need([f'{u32(action,origin+o):08X}' for o in (0xA8,0xAC,0xB4)]==tags,'FP actor action-table ownership differs')
    bank=read(tags[0]);registry=read(tags[1]);selector=read(tags[2])
    descriptors=typed(bank,0x58,48,0x80808BDE);handles=typed(bank,8,16,0x80808BDF)
    db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True);pool=[]
    for i,o in enumerate(descriptors):
        hi=u32(bank,o+40);need(hi<len(handles) and bank[o+24:o+40]==bank[handles[hi]:handles[hi]+16],'FP pool handle identity differs')
        h=f'{struct.unpack_from("<Q",bank,o+32)[0]:016X}'
        physical=db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(h,)).fetchall()
        need(len({(r[0],r[1]) for r in physical})==1 and physical[0][1]==0x80808BE0,'FP physical clip differs')
        pool.append(dict(row=i,bank_offset=o,name=f'{u32(bank,o+16):08X}',hash64=h,clip=f'{physical[0][0]:08X}',pool=hi,
            descriptor_raw48_hex=bank[o:o+48].hex(),physical_records=[dict(hash=f'{r[0]:08X}',schema=f'{r[1]:08X}',package=r[2],offset=r[3])for r in physical]))
    rows=decode(selector,pool,{fnv(n):[n] for n in NAMES});routes={};actions=[]
    for name in NAMES:
        matches=[r for r in rows if r['action_hash']==fnv(name)];need(len(matches)==1,'Named FP key missing or ambiguous: '+name)
        row=matches[0];actions.append(row)
        for branch,choices in enumerate(row['choices']):
            for choice in choices:
                routes.setdefault(choice['clip'],[]).append(dict(action=name,action_hash=fnv(name),selector_index=row['selector_index'],
                    selector_offset=row['selector_offset'],branch=branch,choice=choice,live_input_verified=False))
    return dict(ownership=ownership,actor_owned_components=members,inputs=sources,actions=actions,
        registry=decode_registry(registry,{fnv(n):[n]for n in ('combat','alert','social','sniper_rifle')}),
        routes=routes,inventory_scope=[ownership['inventory_hash']],native_live_selection_verified=False)


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--finalize',action='store_true');a=ap.parse_args()
    old_path=EV/'native_melee_fp_20261012/reference_index.json';old=json.loads(old_path.read_bytes());old_raw=old_path.parent/'raw'
    out=a.out.resolve();core={old['ownership']['entity'],old['ownership']['component']}
    core|={r['tag'] for r in old['ownership']['components'].values()}
    if not a.finalize:
        doc=collect(old_raw,old);tags=core|set(doc['routes']);out.mkdir(parents=True,exist_ok=False)
        (out/'tags.txt').write_text('\n'.join(sorted(tags))+'\n',encoding='ascii')
        save(out/'prepare.json',dict(tool=ref(__file__),ownership_reference=ref(old_path),tags=sorted(tags),core=sorted(core),**doc))
        print(json.dumps(dict(requested=len(tags),clips=len(doc['routes']),actions=len(doc['actions']))));return
    prepared=json.loads((out/'prepare.json').read_bytes());need(prepared['ownership_reference']==ref(old_path),'FP ownership reference changed')
    doc=collect(out/'raw',old);logs=list((out/'raw').glob('extraction_*.json'));need(len(logs)==1,'Ambiguous current extraction')
    extracted=json.loads(logs[0].read_text(encoding='utf-8-sig'));need({r['hash'] for r in extracted}==set(prepared['tags']),'FP extraction extent differs')
    sources={}
    for r in extracted:
        p=out/'raw'/(r['hash']+'.bin');need(r['status']=='extracted' and r['source_version']==old['source_version'] and ref(p)['sha256']==r['sha256'],'Fresh FP identity differs')
        sources[r['hash']]=dict(**ref(p),schema=r['class'],package=r['package'],entry_index=r['entry_index'])
    for tag,r in prepared['inputs'].items():need(sources[tag]['sha256']==r['sha256'],'FP source changed between collection and extraction')
    routes=[]
    for tag,bindings in doc['routes'].items():
        raw=(out/'raw'/(tag+'.bin')).read_bytes();header=inspect(raw,tag)
        routes.append(dict(candidate=dict(clip=tag),source_view='inventory_owned_first_person',source_action_names=sorted({r['action']for r in bindings}),
            bindings=bindings,source_frames=header['frames'],source_nodes=header['nodes'],source_loop_raw=raw[0x180],source_composition_raw=raw[0x181],
            native_live_dispatch_verified=False,whole_composition_verified=False))
    save(out/'reference_index.json',dict(status='native_owned_fp_base_extracted',source_version=old['source_version'],source_lock=old['source_lock'],
        tool=ref(__file__),preparation=ref(out/'prepare.json'),extraction_receipt=ref(logs[0]),ownership=doc['ownership'],
        actor_components=doc['actor_owned_components'],inputs=sources,actions=doc['actions'],registry=doc['registry'],routes=routes,
        unique_clips=len(routes),converted=0,integrated=0,game_verified=0,
        limitations=['All named-action source branches retained; live combat/social/weapon input and branch weights not recovered.',
            'Inventory ownership is established for 2990047042; other weapon actors need their own selection and rig.',
            'Native event semantics, auxiliary layers, IK, first-person camera/FOV and weapon tail remain separate.']))
    print(json.dumps(dict(extracted=len(sources),clips=len(routes),compositions={str(i):sum(r['source_composition_raw']==i for r in routes)for i in (0,1,2)})))


if __name__=='__main__':main()
