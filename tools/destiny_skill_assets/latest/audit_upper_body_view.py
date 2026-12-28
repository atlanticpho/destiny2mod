"""Compare exact skill keys on the body owner and an inventory-owned FP rig.

--prepare uses a previous weapon export only to locate tags for fresh extraction.
--audit consumes freshly extracted, version-locked bytes. It never infers view
from clip names, audio path names, the absence of legs, or shared hash presence.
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

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
sys.path[:0] = [str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent)]
from collect_named_melee_actions import ref, save
from player_motion import first_person_reference
from source_motion import component_body
from trace_action_graph import typed
from trace_player import u32
from decode_action_selectors import decode
from inspect_clips import inspect


def require(value, message):
    if not value:
        raise ValueError(message)


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--weapon-root', type=Path, required=True)
    ap.add_argument('--out', type=Path, required=True)
    ap.add_argument('--audit', action='store_true')
    ap.add_argument('--prepare', action='store_true', help='Alias for default tag request preparation')
    a = ap.parse_args()
    out = a.out.resolve()
    db = sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro', uri=True)
    routes_path = EV/'melee_source_batch_20261011/resolved_run2/named_melee_action_routes.json'
    routes_doc = json.loads(routes_path.read_bytes())
    routes = routes_doc['routes']

    def resolve(key):
        rows = db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?', (key,)).fetchall()
        require(len({(r[0],r[1]) for r in rows}) == 1, 'Ambiguous current hash64 '+key)
        return f'{rows[0][0]:08X}', [dict(target=f'{h:08X}',schema=f'{c:08X}',package=p,offset=o) for h,c,p,o in rows]

    if not a.audit:
        out.mkdir(parents=True, exist_ok=False)
        source = a.weapon_root/'source'
        catalog = json.loads((source/'catalog.json').read_bytes())
        item, = catalog['items']
        fp = first_person_reference(source, item)
        previous = json.loads((a.weapon_root/'converted/player_motion_discovery.json').read_bytes())
        entity, resolution = resolve(fp['hash64'])
        require(previous['pattern'] == entity, 'Current hash64 no longer matches locator')
        selectors = json.loads((a.weapon_root/f'converted/native/weapon_{item["inventory_hash"]}_player_selectors.json').read_bytes())
        tags = {fp['component'], entity, '80C304B0', '80C2FFB0', '80C2FF98', '80C2FF9C', '80C3AC72', '80C3ABDE'}
        tags.update(r['tag'] for r in previous['resources'].values())
        keys = {r['action_key'] for r in routes}
        for row in selectors['actions']:
            if row['action_hash'] in keys:
                tags.update(c['clip'] for group in row['choices'] for c in group)
        tags.update(r['clip_hash'] for r in routes)
        (out/'tags.txt').write_text('\n'.join(sorted(tags))+'\n', encoding='ascii')
        save(out/'prepare.json', dict(locator_only=ref(a.weapon_root/'converted/player_motion_discovery.json'),
            catalog_locator=ref(source/'catalog.json'), item=item, fp_locator=fp, resources_locator=previous['resources'],
            current_hash64_resolution=resolution, expected_entity=entity, requested_tags=sorted(tags),
            source_lock=ref(EV/'source_lock_extended.json'), routes=ref(routes_path)))
        print(json.dumps(dict(tags=len(tags),request=str(out/'tags.txt'))))
        return

    prep = json.loads((out/'prepare.json').read_bytes())
    logs = list((out/'raw').glob('extraction_*.json'))
    require(len(logs) == 1, 'Use exactly one fresh extraction log')
    extracted = json.loads(logs[0].read_text(encoding='utf-8-sig'))
    records = {r['hash']:r for r in extracted}
    require(set(records) == set(prep['requested_tags']), 'Extraction request differs')
    require(all(r['status']=='extracted' and r['source_version']==routes_doc['source_version'] for r in records.values()), 'Incomplete/wrong-version extraction')
    consumed = {}

    def raw(tag, schema=None):
        p = out/'raw'/(tag+'.bin')
        receipt = ref(p)
        require(receipt['sha256'] == records[tag]['sha256'], 'Extracted bytes changed '+tag)
        if schema is not None:
            require(records[tag]['class'] == schema, 'Wrong class '+tag)
        consumed[tag] = dict(**receipt, package=records[tag]['package'], schema=records[tag]['class'])
        return p.read_bytes()

    fp = prep['fp_locator']
    b = raw(fp['component'], '80809B06')
    body, schema = component_body(b)
    require(schema == 0x8080356E, 'Not an inventory FP skeleton component')
    rows = typed(b, body+0x680, 0x128, 0x8080319B)
    selected = [r for r in rows if u32(b,r)==int(prep['item']['content_group'],16)]
    require(len(selected)==1 and selected[0]==fp['row_offset'], 'Current content group differs')
    row, = selected
    direct,flags,key = struct.unpack_from('<IIQ', b, row+0xA0)
    require((direct,flags)==(0xFFFFFFFF,0), 'Unsupported FP entity reference')
    entity,resolution = resolve(f'{key:016X}')
    require(entity==prep['expected_entity'], 'FP owner changed')
    eb = raw(entity, '80809AD8')
    owned = {f'{u32(eb,o):08X}':o for o in typed(eb,8,12,0x80809ACD)}
    resources = prep['resources_locator']
    for role, expected in [('skeleton',0x808081DE),('control',0x80808B5F),('actions',0x808025F8)]:
        tag = resources[role]['tag']
        require(tag in owned, 'FP component is not owned '+role)
        require(component_body(raw(tag,'80809B06'))[1]==expected, 'Wrong owned FP payload '+role)
    action_tag = resources['actions']['tag']
    ab = raw(action_tag)
    origin, _ = component_body(ab)
    for role,offset,expected in [('bank',0xA8,'8080289F'),('selector',0xB4,'80802612')]:
        tag = f'{u32(ab,origin+offset):08X}'
        require(tag == resources[role]['tag'], 'Current owned action link changed '+role)
        raw(tag, expected)

    def bank(tag):
        data = raw(tag,'8080289F')
        return [dict(row=i,bank_offset=o,name=f'{u32(data,o+16):08X}',
            hash64=f'{struct.unpack_from("<Q",data,o+32)[0]:016X}', handle=u32(data,o+40))
            for i,o in enumerate(typed(data,0x58,48,0x80808BDE))]

    fp_actions = {r['action_hash']:r for r in decode(raw(resources['selector']['tag']),bank(resources['bank']['tag']),{})}
    actor = raw('80C304B0','80809AD8')
    require(0x80C2FFB0 in {u32(actor,o) for o in typed(actor,8,12,0x80809ACD)}, 'Body actor no longer owns selector component')
    main = raw('80C2FFB0','80809B06'); at,cl = component_body(main)
    require(cl==0x808025F8 and u32(main,at+0xA8)==0x80C2FF98 and u32(main,at+0xB4)==0x80C2FF9C, 'Body action ownership differs')
    body_actions = {r['action_hash']:r for r in decode(raw('80C2FF9C','80802612'),bank('80C2FF98'),{})}
    result=[]
    for route in routes:
        key=route['action_key']
        sides={}
        for perspective,actions in [('body_actor',body_actions),('inventory_FP',fp_actions)]:
            action=actions[key]
            require(action['type']==1 and len(action['choices'])==1, 'Runtime conditions require separate review')
            candidates=[]
            for choice in action['choices'][0]:
                tag,resolved=resolve(choice['hash64'])
                info=inspect(raw(tag,'80808BE0'),tag)
                candidates.append(dict(**choice,clip=tag,hash64_resolution=resolved,frames=info['frames'],nodes=info['nodes'],
                    embedded_event_paths=info['embedded_event_paths']))
            sides[perspective]=dict(selector_index=action['selector_index'],selector_offset=action['selector_offset'],
                name_offset=action['name_offset'],payload_offset=action['payload_offset'],candidates=candidates)
        require([r['clip'] for r in sides['body_actor']['candidates']]==[route['clip_hash']], 'Body route changed')
        result.append(dict(inventory_hash=route['inventory_hash'],skill=route['catalog_contexts'][0],action_key=key,**sides,
            same_clip_on_these_two_owned_routes=False,
            interpretation='Body-actor partial action and a distinct inventory-owned FP action; not evidence that the body clip is FP-only.',
            exclusive_source_TP_consumer_executed=False))
        require({c['clip'] for c in sides['body_actor']['candidates']}.isdisjoint({c['clip'] for c in sides['inventory_FP']['candidates']}), 'Shared clip requires different interpretation')
    save(out/'view_audit.json',dict(status='current_typed_FP_vs_body_routes_compared',source_version=routes_doc['source_version'],
        tool=ref(__file__),prepare=ref(out/'prepare.json'),source_lock=prep['source_lock'],extraction_log=ref(logs[0]),routes_source=ref(routes_path),
        FP_ownership=dict(inventory_hash=prep['item']['inventory_hash'],content_group=prep['item']['content_group'],component=fp['component'],
            row_offset=row,field='WeaponSkeletonEntityD2',field_offset=row+0xA0,raw16_hex=b[row+0xA0:row+0xB0].hex(),
            hash64_resolution=resolution,entity=entity,components=resources),
        body_ownership=dict(entity='80C304B0',component='80C2FFB0',bank='80C2FF98',selector='80C2FF9C'),
        skills=result,consumed_sources=consumed,
        limitations=['One exact inventory-owned FP rig is compared; other weapon rigs/stances may have variants.',
            'Static typed ownership and exact skill-key choice confirmed; no live selector/view consumer executed.',
            'FP audio path is shared with some body clips and cannot identify perspective by itself.',
            'Nova Bomb partial-prefix output is not proof that its original complete animation is upper-body-only.'],
        FP_clips_extracted=len(result),FP_clips_converted=0,game_executed=False))
    print(json.dumps(dict(compared=len(result),report=str(out/'view_audit.json'))))


if __name__=='__main__':
    main()
