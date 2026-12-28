"""Bounded batch of exact item modifier -> exported conditional action -> clip routes.

Only the already decoded 34B1/364D:8 action-export protocol is accepted.
No gameplay/ammo consumer walk, live activation or native event meaning is inferred.
Run --prepare, extract missing_tags.txt with read_tags.ps1, then run --resolve.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import sqlite3
import struct
import subprocess
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline')]
from trace_player import resource, pointer, u32
from trace_action_graph import typed


def ref(p):
    p = _project_path(Path(p)).resolve(); b = p.read_bytes()
    return dict(path=str(p), bytes=len(b), sha256=hashlib.sha256(b).hexdigest())


def save(p, d):
    with p.open('x', encoding='utf8') as f:
        json.dump(d, f, ensure_ascii=False, indent=2, allow_nan=False); f.write('\n')


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    ap.add_argument('--resolve', action='store_true')
    ap.add_argument('--prepare', action='store_true', help='Explicit alias for default preparation')
    ap.add_argument('--categories', default='melee', help='Comma-separated catalogue categories; protocol remains bounded to 34B1/364D')
    a = ap.parse_args(); out = a.out.resolve(); out.mkdir(parents=True, exist_ok=True)
    # rg inventory is bounded to the current research caches; old-game files excluded.
    files = subprocess.check_output(['rg', '--files', 'art/abilities/d2_skills_245048_20261010', 'build', '-g', '8???????.bin'], cwd=ROOT, text=True).splitlines()
    cache = {}
    for f in files:
        p = _project_path(ROOT/f)
        # Do not mix old-game caches from other pipelines into current resources.
        if p.relative_to(ROOT).parts[0]=='build' and not p.relative_to(ROOT).parts[1].startswith('current'): continue
        cache.setdefault(p.stem.upper(), p)
    # Newly extracted batch bytes take precedence, with all consumed bytes hashed below.
    for p in (out/'raw').glob('*.bin'): cache[p.stem.upper()] = p
    missing = set(); inputs = {}

    def read(h):
        p = cache.get(h)
        if p is None: missing.add(h); return None
        inputs[str(p)] = ref(p); return p.read_bytes()

    jp = _project_path(ROOT/'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json')
    join = json.loads(jp.read_bytes()); inputs[str(jp)] = ref(jp)
    categories=set(a.categories.split(','))
    rows = [r for r in join['records'] if r['catalog_contexts'][0]['category'] in categories]
    wrappers = {}; members = {}
    for r in rows:
        for p in r['property_rows']:
            h = p['conditional_wrapper']
            if h in wrappers: continue
            b = read(h)
            if b is None: continue
            wrappers[h] = b; members[h] = []
            for o in typed(b, 8, 12, 0x80809ACD):
                tag = f'{u32(b,o):08X}'; data = read(tag)
                if data is not None: members[h].append((tag, data))
    if not a.resolve:
        (out/'missing_tags.txt').write_text('\n'.join(sorted(missing))+'\n', encoding='ascii')
        save(out/'prepare.json', dict(inputs=list(inputs.values()), missing_tags=sorted(missing), wrappers=list(wrappers)))
        print(json.dumps(dict(missing=len(missing), tags=str(out/'missing_tags.txt')))); return
    lookup = read('80C2FF9C'); bank = read('80C2FF98')
    labels = {u32(lookup,o): (o,u32(lookup,o+4)) for o in typed(lookup,8,8,0x808025DB)}
    definitions = typed(lookup,24,16,0x808025DC); descriptors = typed(bank,0x58,48,0x80808BDE)
    handles = typed(bank,8,16,0x80808BDF)
    db = sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro', uri=True)
    accessor = read('80C36AC1')
    if struct.unpack_from('<II',accessor,664) != (0x8080364D,8): raise ValueError('Established action accessor changed')
    routes = []; gaps = []
    for r in rows:
        item = read(r['source_hash'])
        if item is None or u32(item,136) != r['inventory_hash']: raise ValueError('Item identity differs')
        found = 0
        for prop in r['property_rows']:
            if item[prop['source_offset']:prop['source_offset']+40].hex() != prop['raw40_hex']: raise ValueError('Item property changed')
            wrapper = wrappers[prop['conditional_wrapper']]
            mains = [(h,b) for h,b in members[prop['conditional_wrapper']] if resource(b,16)[0] == 0x808034B1]
            mods = [(h,b) for h,b in members[prop['conditional_wrapper']] if resource(b,24)[0] == 0x808034BA]
            for mh, mb in mains:
                _, origin = resource(mb,16); _, definition_origin = resource(mb,24)
                embedded = definition_origin+0x8F0
                if struct.unpack_from('<II', mb, embedded) != (int(mh,16),0x8080364D): continue
                method = origin+0xCA0+0x20
                if struct.unpack_from('<IIII',mb,method) != (0x808034B1,12,int(mh,16),0x808034B1): continue
                exports = []
                for ordinal,o in enumerate(typed(wrapper,0x50,40,0x80809AED)):
                    if struct.unpack_from('<IIII',wrapper,o+4) != (0xCA0,0,0x8080364D,int(mh,16)): continue
                    t = u32(wrapper,o+24)
                    if pointer(mb,t) != embedded or u32(wrapper,o+32) != 0x80C36AC1: continue
                    exports.append(dict(ordinal=ordinal,offset=o,raw40_hex=wrapper[o:o+40].hex(),main_export_offset=t,main_export_raw24_hex=mb[t:t+24].hex(),accessor='80C36AC1',protocol='2BBF ordinal25 -> 364D:8/660ED0 -> 34B1:12/666F30'))
                if not exports: continue
                for modh, mod in mods:
                    _, mo = resource(mod,24)
                    for ordinal,o in enumerate(typed(mod,mo+0xA8,56,0x8080386B)):
                        if u32(mod,o+16) != int(prop['local_parameter_key'],16): continue
                        cls,t = resource(mod,o+48)
                        if cls != 0x8080367D: continue
                        for key in sorted(set(struct.unpack_from('<II',mod,t+16))):
                            if key not in labels: continue
                            lo,di = labels[key]; d = definitions[di]
                            if u32(lookup,d) != 1: continue
                            target = pointer(lookup,d+8)
                            if u32(lookup,target-4) != 0x808025E1: continue
                            choices = typed(lookup,target,8,0x808025E6)
                            for co in choices:
                                bi = u32(lookup,co); bd = descriptors[bi]; hi = u32(bank,bd+40); handle = handles[hi]
                                if bank[bd+24:bd+40] != bank[handle:handle+16]: raise ValueError('Descriptor/handle differ')
                                h64 = struct.unpack_from('<Q',bank,bd+32)[0]
                                physical = db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(f'{h64:016X}',)).fetchall()
                                if len(physical) != 1 or physical[0][1] != 0x80808BE0: raise ValueError('Physical animation reference not unique')
                                tag = f'{physical[0][0]:08X}'
                                payload = read(tag)
                                routes.append(dict(inventory_hash=r['inventory_hash'],catalog_contexts=r['catalog_contexts'],item_hash=r['source_hash'],property=prop,
                                    main_hash=mh,modifier_hash=modh,modifier_ordinal=ordinal,modifier_offset=o,modifier_raw56_hex=mod[o:o+56].hex(),value_offset=t,value_raw32_hex=mod[t:t+32].hex(),
                                    action_key=f'{key:08X}',embedded_definition_offset=embedded,main_method_offset=method,main_method_raw24_hex=mb[method:method+24].hex(),exports=exports,
                                    lookup_label_offset=lo,lookup_definition=di,lookup_definition_offset=d,choice_offset=co,choice_raw8_hex=lookup[co:co+8].hex(),bank_index=bi,bank_offset=bd,bank_raw48_hex=bank[bd:bd+48].hex(),hash64=f'{h64:016X}',clip_hash=tag,
                                    physical_reference=dict(hash32=tag,declared_class='80808BE0',package=physical[0][2],record_offset=physical[0][3]),clip_source=ref(cache[tag]) if payload is not None else None))
                                found += 1
        if not found: gaps.append(dict(inventory_hash=r['inventory_hash'],name=r['catalog_contexts'][0]['name'],status='no_exact_367D_exported_route_in_bounded_34B1_protocol'))
    tables = db.execute("SELECT name,sql FROM sqlite_master WHERE type='table'").fetchall()
    (out/'missing_tags.txt').write_text('\n'.join(sorted(missing))+'\n',encoding='ascii')
    save(out/'named_melee_action_routes.json',dict(status='static_conditional_routes_resolved',categories=sorted(categories),source_version='245048.26.10.05.2202.v500_live.main',tool=ref(__file__),inputs=list(inputs.values()),routes=routes,gaps=gaps,missing_tags=sorted(missing),database_tables=tables,
        limitations=['Named static conditional export only; no live activation/profile/phase/view/native event time claimed.','No gameplay or ammo consumer search.','No original FP ownership inferred from channel groups.']))
    print(json.dumps(dict(routes=len(routes),skills=len({r['inventory_hash'] for r in routes}),missing=len(missing))))


if __name__ == '__main__': main()
