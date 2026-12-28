"""Bounded grenade item/modifier -> exported getter -> owned actor selector routes.

Prepare an exact fresh-source request, extract tags.txt into raw, then --finalize.
No ammo/effect consumer walk, live phase or marker semantics are inferred.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import itertools
import json
import sqlite3
import struct
import subprocess
from pathlib import Path
from collect_named_melee_actions import ROOT, EV, ref, save
from trace_player import resource, pointer, u32
from trace_action_graph import typed
from decode_action_selectors import decode, decode_registry, fnv, select


def need(value, message):
    if not value:
        raise ValueError(message)


def collect(read):
    join_path = _project_path(ROOT/'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json')
    join = json.loads(join_path.read_bytes())
    actor = read('80C304B0'); component = read('80C2FFB0')
    need(0x80C2FFB0 in {u32(actor, o) for o in typed(actor, 8, 12, 0x80809ACD)}, 'Body action owner differs')
    kind, origin = resource(component, 24)
    need(kind == 0x808025F8 and [u32(component, origin+o) for o in (0xA8, 0xAC, 0xB4)] == [0x80C2FF98, 0x80C2FF9B, 0x80C2FF9C], 'Owned actor tables differ')
    bank = read('80C2FF98'); lookup = read('80C2FF9C'); registry_raw = read('80C2FF9B')
    descriptors = typed(bank, 0x58, 48, 0x80808BDE); handles = typed(bank, 8, 16, 0x80808BDF)
    actions = {r['action_hash']:r for r in decode(lookup, [{} for _ in descriptors], {})}
    registry = decode_registry(registry_raw, {fnv(n):[n] for n in ('stand', 'crouch', 'hunter', 'titan', 'warlock')})
    db = sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro', uri=True)
    proof_path = _project_path(ROOT/'build/current-pulse-action-chain-20261010/contract_run3/pulse_action_contract_probe.json')
    proof = json.loads(proof_path.read_bytes())
    getter = EV/'melee_source_batch_20261011/super_exports_run1/asm/00668FE0.asm'
    need('[rdi + 0xd20]' in getter.read_text('utf8') and '[rdi + 0xd24]' in getter.read_text('utf8'), 'Getter fields differ')
    need(proof['conditional_state_key_contract']['read_getter_offsets'] == [0xD20, 0xD24], 'Modifier/getter contract differs')
    routes = []; gaps = []
    for row in join['records']:
        if row['catalog_contexts'][0]['category'] != 'grenade':
            continue
        item = read(row['source_hash'])
        need(u32(item,136) == row['inventory_hash'], 'Named item identity differs')
        count = len(routes)
        for prop in row['property_rows']:
            need(item[prop['source_offset']:prop['source_offset']+40].hex() == prop['raw40_hex'], 'Item selection property differs')
            wrapper = read(prop['conditional_wrapper'])
            exported = []
            for o in typed(wrapper, 0x50, 40, 0x80809AED):
                if u32(wrapper,o+12) != 0x8080364D:
                    continue
                tag = f'{u32(wrapper,o+16):08X}'; main = read(tag); schema, at = resource(main,16)
                need(schema == 0x80803648, 'Unknown grenade action owner')
                method = at+u32(wrapper,o+4)+0x20
                need(struct.unpack_from('<IIII',main,method) == (0x80803648,5,int(tag,16),0x80803648), 'Not the established grenade action getter')
                definition = pointer(main,u32(wrapper,o+24))
                need(struct.unpack_from('<II',main,definition) == (int(tag,16),0x8080364D), 'Not an exported action definition')
                exported.append(dict(main_hash=tag,main_schema='80803648',wrapper_offset=o,wrapper_raw40_hex=wrapper[o:o+40].hex(),
                    definition_offset=definition,method_offset=method,method_raw24_hex=main[method:method+24].hex(),callback='00668FE0',fields=[0xD20,0xD24]))
            need(exported, 'No exact grenade action export')
            modifiers = []
            for member in typed(wrapper,8,12,0x80809ACD):
                tag = f'{u32(wrapper,member):08X}'; data = read(tag)
                if resource(data,16)[0] == 0x8080366D:
                    modifiers.append((tag,data))
            for tag, data in modifiers:
                _, at = resource(data,24)
                for ordinal, o in enumerate(typed(data,at+0xA8,56,0x8080386B)):
                    if f'{u32(data,o+16):08X}' != prop['local_parameter_key']:
                        continue
                    schema, value = resource(data,o+48)
                    if schema != 0x8080367D:
                        continue
                    for key in sorted({f'{x:08X}' for x in struct.unpack_from('<II',data,value+16)}):
                        if key not in actions:
                            continue
                        action = actions[key]
                        for kind, stance in itertools.product(('hunter','titan','warlock'), ('stand','crouch')):
                            if not any(c['character_class']==kind for c in row['catalog_contexts']):
                                continue
                            context = {1:fnv(stance),20:fnv(kind)}
                            selected = select(action,context,registry)
                            if selected['choices'] is None or len(selected['choices']) != 1:
                                gaps.append(dict(inventory_hash=row['inventory_hash'],key=key,kind=kind,stance=stance,selection=selected));continue
                            choice = selected['choices'][0]; index = choice['bank_row']; offset = descriptors[index]
                            handle = handles[u32(bank,offset+40)]
                            need(bank[offset+24:offset+40] == bank[handle:handle+16], 'Actor descriptor/handle differs')
                            h64 = f'{struct.unpack_from("<Q",bank,offset+32)[0]:016X}'
                            physical = db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(h64,)).fetchall()
                            need(len({(p[0],p[1]) for p in physical}) == 1 and physical[0][1] == 0x80808BE0, 'Not a unique physical animation')
                            routes.append(dict(inventory_hash=row['inventory_hash'],catalog_contexts=row['catalog_contexts'],item_hash=row['source_hash'],property=prop,
                                wrapper=prop['conditional_wrapper'],exports=exported,modifier_hash=tag,modifier_ordinal=ordinal,modifier_offset=o,
                                modifier_raw56_hex=data[o:o+56].hex(),value_offset=value,value_raw32_hex=data[value:value+32].hex(),
                                action_key=key,selector=action,selection=selected,MC_context=dict(character_class=kind,stance=stance,tokens=context),
                                bank_index=index,bank_offset=offset,bank_raw48_hex=bank[offset:offset+48].hex(),handle_raw16_hex=bank[handle:handle+16].hex(),
                                hash64=h64,clip_hash=f'{physical[0][0]:08X}',physical_references=[dict(package=p[2],offset=p[3]) for p in physical],
                                binding_scope='exact_named_grenade_static_modifier_and_owned_body_selector',native_live_activation_verified=False,source_phase=None))
        if count == len(routes):
            gaps.append(dict(inventory_hash=row['inventory_hash'],name=row['catalog_contexts'][0]['name'],reason='No exact selected367D action route'))
    return dict(source_version=proof['current_exe']['version'],item_join=ref(join_path),getter_asm=ref(getter),
        state_key_producer_evidence=ref(proof_path),native_image=proof['current_image'],routes=routes,gaps=gaps,
        body_ownership=dict(entity='80C304B0',component='80C2FFB0',bank='80C2FF98',registry='80C2FF9B',selector='80C2FF9C'))


def main():
    ap = argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--finalize',action='store_true');args=ap.parse_args()
    out = args.out.resolve(); consumed = {}
    if not args.finalize:
        out.mkdir(parents=True,exist_ok=False);cache={}
        for name in subprocess.check_output(['rg','--files','art/abilities/d2_skills_245048_20261010','build','-g','8???????.bin'],cwd=ROOT,text=True).splitlines():
            p=_project_path(Path(name))
            if p.parts[0]!='build' or p.parts[1].startswith('current'):
                cache.setdefault(p.stem,_project_path(ROOT/p))
        # The current grenade extraction wins over earlier locator copies.
        for p in (EV/'grenade_action_batch_20261012/raw').glob('*.bin'):cache[p.stem]=p
        def read(tag):
            p=cache[tag];consumed[tag]=ref(p);return p.read_bytes()
        doc=collect(read);tags=sorted(consumed)
        (out/'tags.txt').write_text('\n'.join(tags)+'\n',encoding='ascii')
        save(out/'prepare.json',dict(tool=ref(__file__),inputs=consumed,requested_tags=tags,**doc))
        print(json.dumps(dict(named_grenades=len({r['inventory_hash']for r in doc['routes']}),unique_clips=len({r['clip_hash']for r in doc['routes']}),tags=len(tags),gaps=len(doc['gaps']))));return
    prep=json.loads((out/'prepare.json').read_bytes());logs=list((out/'raw').glob('extraction_*.json'));need(len(logs)==1,'Use one fresh extraction')
    records={r['hash']:r for r in json.loads(logs[0].read_text('utf-8-sig'))};need(set(records)==set(prep['requested_tags']),'Extraction extent differs')
    def read(tag):
        p=out/'raw'/(tag+'.bin');r=records[tag]
        need(r['status']=='extracted' and r['source_version']==prep['source_version'] and ref(p)['sha256']==r['sha256']==prep['inputs'][tag]['sha256'],'Fresh source differs: '+tag)
        consumed[tag]=dict(**ref(p),package=r['package'],schema=r['class']);return p.read_bytes()
    doc=collect(read);need(json.loads(json.dumps(doc['routes']))==prep['routes'],'Authored routes changed')
    tags=sorted({r['clip_hash']for r in doc['routes']});(out/'clip_tags.txt').write_text('\n'.join(tags)+'\n',encoding='ascii')
    save(out/'reference_index.json',dict(status='named_grenade_static_body_routes_resolved',tool=ref(__file__),inputs=consumed,
        source_lock=ref(EV/'source_lock_extended.json'),extraction_receipt=ref(logs[0]),requested_clip_tags=tags,**doc))
    print(json.dumps(dict(named_grenades=len({r['inventory_hash']for r in doc['routes']}),unique_clips=len(tags),gaps=len(doc['gaps']))))


if __name__=='__main__':main()
