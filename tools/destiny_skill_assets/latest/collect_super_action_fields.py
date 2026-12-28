"""Resolve authored keys read by four current, exported super action getters.

The key is read at the getter's actual instance field, not inferred from a 365C
default or a matching hash elsewhere. This proves a named family's static
conditional branch, not live activation, phase, view or subtype modifiers.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import sqlite3
import struct
import subprocess
from pathlib import Path
from collect_named_melee_actions import ROOT, EV, ref, save
from trace_player import resource, pointer, u32
from trace_action_graph import typed
from divinity_current_native_index import CurrentNativeIndex, BASE
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields

FAMILIES = {
    '80C2E79F': (2722573683, 'shadowshot_shared', 0x1050, '00429D90'),
    '80A5B6DB': (1656118681, 'nova_bomb_shared', 0x1000, '00674FE0'),
    '80C31029': (3769507632, 'gathering_storm', 0x1000, '00674FE0'),
    '80A5B2AC': (3769507635, 'storms_edge', 0x1000, '00674FE0'),
}


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--exports', type=Path, required=True)
    ap.add_argument('--out', type=Path, required=True)
    a = ap.parse_args(); out = a.out.resolve(); out.mkdir(parents=True, exist_ok=False)
    doc = json.loads(a.exports.read_bytes())
    files = subprocess.check_output(['rg', '--files', 'art/abilities/d2_skills_245048_20261010', 'build', '-g', '8???????.bin'], cwd=ROOT, text=True).splitlines()
    cache = {}
    for f in files:
        p = _project_path(Path(f))
        if p.parts[0] != 'build' or p.parts[1].startswith('current'):
            cache.setdefault(p.stem, _project_path(ROOT/p))
    lookup = cache['80C2FF9C'].read_bytes(); bank = cache['80C2FF98'].read_bytes()
    labels = {u32(lookup,o): (o,u32(lookup,o+4)) for o in typed(lookup,8,8,0x808025DB)}
    defs = typed(lookup,24,16,0x808025DC); banks = typed(bank,0x58,48,0x80808BDE)
    handles = typed(bank,8,16,0x80808BDF)
    db = sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro', uri=True)
    native = CurrentNativeIndex(); schemas = CurrentSchemaIndex(native)
    routes = []; specs = {}
    for wrapper, (inventory, slug, field, callback) in FAMILIES.items():
        rows = [r for r in doc['records'] if r['wrapper'] == wrapper]
        row, = [r for r in rows if r['inventory_hash'] == inventory]
        ex = row['exports'][0]; tag = ex['main_hash']; path = _project_path(Path(doc['sources'][tag]['path']))
        if ref(path) != doc['sources'][tag]: raise ValueError('Source changed: '+tag)
        b = path.read_bytes(); schema, origin = resource(b,16)
        if int(ex['registered_method']['callback'],16)-BASE != int(callback,16): raise ValueError('Registered getter differs')
        asm = _project_path(Path(doc['methods'][str(int(callback,16))]['asm']['path']))
        asm_text = asm.read_text('utf8')
        if f'[rdi + 0x{field:x}]' not in asm_text: raise ValueError('Getter field no longer read')
        key = u32(b,origin+field); lo, di = labels[key]; dd = defs[di]
        if u32(lookup,dd) != 1: raise ValueError('Non-clip action definition')
        target = pointer(lookup,dd+8); choices = typed(lookup,target,8,0x808025E6)
        if len(choices) != 1: raise ValueError('Variant selection needed')
        co = choices[0]; bi = u32(lookup,co); bd = banks[bi]; hi = u32(bank,bd+40)
        if bank[bd+24:bd+40] != bank[handles[hi]:handles[hi]+16]: raise ValueError('Handle differs')
        h64 = f'{struct.unpack_from("<Q",bank,bd+32)[0]:016X}'
        physical, = db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(h64,)).fetchall()
        if physical[1] != 0x80808BE0: raise ValueError('Not a physical animation')
        clip = f'{physical[0]:08X}'; item_evidence = []
        for r in rows:
            item_path = _project_path(Path(r['item_source']['path'])); item = item_path.read_bytes()
            if ref(item_path) != r['item_source'] or u32(item,136) != r['inventory_hash']: raise ValueError('Item differs')
            for p in r['conditional_item_properties']:
                if item[p['source_offset']:p['source_offset']+40].hex() != p['raw40_hex']: raise ValueError('Item property differs')
            item_evidence.append(dict(inventory_hash=r['inventory_hash'],contexts=r['contexts'],source=r['item_source'],properties=r['conditional_item_properties']))
        sc = schemas.schema(f'{schema:08X}')
        route = dict(inventory_hash=inventory, catalog_contexts=row['contexts'], family_inventory_hashes=[r['inventory_hash'] for r in rows],
            binding_scope='named_family_authored_static_getter_branch', item_evidence=item_evidence, wrapper=wrapper, wrapper_source=doc['sources'][wrapper],
            main_hash=tag, main_source=ref(path), main_schema=sc, declared_fields=declared_fields(schemas,sc), instance_origin=origin,
            exports=row['exports'], registered_method=ex['registered_method'], getter_asm=ref(asm),
            getter_field_offset=field, getter_source_offset=origin+field, getter_source_raw16_hex=b[origin+field:origin+field+16].hex(),
            action_key=f'{key:08X}', lookup_label_offset=lo, lookup_definition=di, lookup_definition_offset=dd,
            lookup_source=ref(cache['80C2FF9C']), choice_offset=co, choice_raw8_hex=lookup[co:co+8].hex(),
            bank_source=ref(cache['80C2FF98']), bank_index=bi, bank_offset=bd, bank_raw48_hex=bank[bd:bd+48].hex(), hash64=h64,
            clip_hash=clip, clip_source=ref(cache[clip]), physical_reference=dict(package=physical[2],record_offset=physical[3],declared_class='80808BE0'),
            condition='Authored field read when the exported getter takes its CE03E0-positive branch; branch meaning unassigned.',
            subtype_modifier_selection_verified=False, phase=None, view=None)
        routes.append(route); specs[str(inventory)] = dict(slug=slug, scope='auto', group_policy='original_shared_prefix')
    save(out/'super_action_routes.json', dict(status='four_named_family_static_getter_branches_resolved',source_version=doc['source_version'],
        tool=ref(__file__), native_image=ref(native.path), direct_exports=ref(a.exports), source_lock=ref(EV/'source_lock_extended.json'),routes=routes,
        limitations=['365C defaults remain candidates; none promoted by hash matching.',
            'Shadowshot/Nova Bomb common family branch only; Deadfall/Moebius and Vortex/Cataclysm modifiers not decoded or called equivalent.',
            'Live getter branch, source phase/view, native clock/events and full composition remain unverified.']))
    save(out/'conversion_specs.json', specs)
    print(json.dumps(dict(families=len(routes),catalog_items=sum(len(r['family_inventory_hashes']) for r in routes),clips=[r['clip_hash'] for r in routes])))


if __name__ == '__main__': main()
