"""Collect exact owned Blink key -> independent FP selector -> A59E source.

Only produces fresh evidence and conversion inputs. Never publishes a profile.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
from pathlib import Path
import sqlite3
import struct
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/p)) for p in ('tools/destiny_skill_assets/latest','tools/weapon_pipeline')]
from collect_named_melee_actions import ref,save
from decode_action_selectors import decode
from trace_player import resource,u32
from trace_action_graph import typed

EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')


def need(ok,message):
    if not ok:raise ValueError(message)


def collect(read,ownership,body):
    actor=read(ownership['entity']);members={f'{u32(actor,o):08X}':o for o in typed(actor,8,12,0x80809ACD)}
    item=read(ownership['component']);at=ownership['field_offset']
    need(item[at:at+16].hex()==ownership['raw16_hex'],'Independent FP inventory actor field differs')
    components=ownership['components']
    for role in ('actions','skeleton','control'):
        row=components[role];data=read(row['tag'])
        need(row['tag'] in members and resource(data,24)==(int(row['schema'],16),row['body_offset']),'FP component ownership/type differs')
    actions=read(components['actions']['tag']);rp=resource(actions,24)[1]
    need([u32(actions,rp+o) for o in (0xA8,0xAC,0xB4)]==[int(components[k]['tag'],16) for k in ('bank','registry','selector')],'FP action owner references differ')
    read(components['registry']['tag'])
    bank=read(components['bank']['tag']);descs=typed(bank,88,48,0x80808BDE);handles=typed(bank,8,16,0x80808BDF)
    selector=read(components['selector']['tag']);rows=decode(selector,[{} for _ in descs],{})
    row,=[r for r in rows if r['action_hash']=='18057C7B']
    need(row['selector_index']==10 and row['type']==1 and not row['links'] and not row['conditions'],'Blink FP selector differs')
    need(len(row['choices'])==1 and len(row['choices'][0])==1,'Blink FP must have exactly one explicit choice')
    choice=row['choices'][0][0];need(choice['bank_row']==10 and choice['weight']==1,'Blink FP bank choice differs')
    o=descs[choice['bank_row']];handle=handles[u32(bank,o+40)]
    need(o==3552 and bank[o+24:o+40]==bank[handle:handle+16],'Blink FP descriptor/handle differs')
    key=f'{struct.unpack_from("<Q",bank,o+32)[0]:016X}';need(key=='C2B34B1327670000','Blink FP source hash64 differs')
    db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    physical=db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(key,)).fetchall()
    need({(p[0],p[1]) for p in physical}=={(0x80A8A59E,0x80808BE0)},'Blink source physical reference differs')
    owned,=[r for r in body['routes'] if r['inventory_hash']==1237488984 and r['action_key']=='18057C7B']
    need(owned['family_inventory_hashes']==[95544329,1237488984] and owned['binding_scope']=='exact_item_owned_typed334B_request','Owned Blink family differs')
    route=dict(candidate=dict(clip='80A8A59E'),source_view='inventory_owned_first_person',
        action_key='18057C7B',family_inventory_hashes=owned['family_inventory_hashes'],
        body_owned_request=owned,fp_selector=row,
        fp_bank=dict(tag=components['bank']['tag'],row=10,offset=o,name_hash=f'{u32(bank,o+16):08X}',hash64=key,
                     descriptor_raw48_hex=bank[o:o+48].hex(),handle_offset=handle,handle_raw16_hex=bank[handle:handle+16].hex()),
        physical_references=[dict(target=f'{p[0]:08X}',schema=f'{p[1]:08X}',package=p[2],record_offset=p[3]) for p in physical],
        native_live_dispatch_verified=False,whole_composition_verified=False,
        MC_action_id_candidate=42,runtime_profile_bound=False)
    return route,row


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out',type=Path,required=True);ap.add_argument('--finalize',action='store_true');a=ap.parse_args()
    out=a.out.resolve();original=EV/'native_melee_fp_20261012/reference_index.json';old=json.loads(original.read_bytes())
    bodypath=EV/'priority_actions_20261012/owned_run1/conversion_routes.json';body=json.loads(bodypath.read_bytes())
    ownership=old['ownership'];inputs={}
    if not a.finalize:
        out.mkdir(parents=True,exist_ok=False)
        def read(tag):
            p=original.parent/'raw'/(tag+'.bin');inputs[tag]=ref(p)
            need(inputs[tag]['sha256']==old['inputs'][tag]['sha256'],'Original FP source differs')
            return p.read_bytes()
        route,selector=collect(read,ownership,body)
        tags=sorted(set(inputs)|{'80A8A59E'})
        (out/'tags.txt').write_text('\n'.join(tags)+'\n',encoding='ascii')
        save(out/'prepare.json',dict(ownership_reference=ref(original),body_routes=ref(bodypath),
            ownership=ownership,requested_tags=tags,route=route,selector=selector,tool=ref(__file__)))
        print(json.dumps(dict(tags=len(tags),clip='80A8A59E',key='18057C7B')));return
    prepared=json.loads((out/'prepare.json').read_bytes())
    need(prepared['ownership_reference']==ref(original) and prepared['body_routes']==ref(bodypath),'Ownership evidence changed')
    logs=list((out/'raw').glob('extraction_*.json'));need(len(logs)==1,'One new extraction receipt required')
    records={r['hash']:r for r in json.loads(logs[0].read_text('utf-8-sig'))}
    need(set(records)==set(prepared['requested_tags']),'Fresh extraction extent differs')
    def read(tag):
        p=out/'raw'/(tag+'.bin');row=records[tag]
        need(row['status']=='extracted' and row['source_version']==old['source_version'] and ref(p)['sha256']==row['sha256'],'Frozen source differs')
        inputs[tag]=dict(**ref(p),package=row['package'],schema=row['class']);return p.read_bytes()
    route,selector=collect(read,ownership,body);read('80A8A59E')
    save(out/'reference_index.json',dict(status='native_owned_fp_skill_extracted',source_version=old['source_version'],
        source_lock=ref(EV/'source_lock_extended.json'),ownership_reference=ref(original),body_routes=ref(bodypath),
        ownership=ownership,inputs=inputs,routes=[route],selector=selector,tool=ref(__file__),
        extraction_receipt=ref(logs[0]),native_live_dispatch_verified=False,runtime_profile_bound=False,game_verified=False))
    save(out/'action_map.json',{'80A8A59E':[42]})
    print(json.dumps(dict(extracted=len(records),clip='80A8A59E',MC_action_candidate=42,runtime_profile_bound=False)))


if __name__=='__main__':main()
