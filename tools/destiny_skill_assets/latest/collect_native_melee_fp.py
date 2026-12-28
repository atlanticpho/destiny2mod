"""Preserve the ten separately owned current FP melee routes and actor components.

This consumes the existing view audit rather than inferring view from an audio
path, clip appearance, or a shared action hash. Extract tags.txt with the frozen
current read_tags.ps1, then finalize into a new output directory.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
sys.dont_write_bytecode = True
sys.path.insert(0, str(_project_path(Path(__file__)).parent))
from collect_named_melee_actions import ref, save
from trace_action_graph import typed
from trace_player import u32, resource


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    ap.add_argument('--finalize', action='store_true')
    a = ap.parse_args(); out = a.out.resolve()
    audit_path = EV/'upper_body_audit_20261011/view_audit.json'
    audit = json.loads(audit_path.read_bytes()); owner = audit['FP_ownership']
    old_raw = audit_path.parent/'raw'
    actor = (old_raw/(owner['entity']+'.bin')).read_bytes()
    components = {f'{u32(actor, o):08X}': o for o in typed(actor, 8, 12, 0x80809ACD)}
    tags = set(components)|{owner['entity'], owner['component']}
    tags |= {r['tag'] for r in owner['components'].values()}
    routes = []
    for row in audit['skills']:
        for candidate in row['inventory_FP']['candidates']:
            tags.add(candidate['clip'])
            routes.append(dict(inventory_hash=row['inventory_hash'], skill=row['skill'],
                action_key=row['action_key'], fp_selector=row['inventory_FP'], candidate=candidate,
                distinct_body_route=row['body_actor'], source_view='inventory_owned_first_person',
                native_live_dispatch_verified=False, whole_composition_verified=False))
    if not a.finalize:
        out.mkdir(parents=True, exist_ok=False)
        (out/'tags.txt').write_text('\n'.join(sorted(tags))+'\n', encoding='ascii')
        save(out/'prepare.json', dict(audit=ref(audit_path), tool=ref(__file__), tags=sorted(tags)))
        print(json.dumps(dict(tags=len(tags), clips=len(routes), request=str(out/'tags.txt')))); return
    preparation = json.loads((out/'prepare.json').read_bytes())
    if preparation['audit'] != ref(audit_path) or preparation['tags'] != sorted(tags):
        raise ValueError('Owned source audit changed during collection')
    logs = list((out/'raw').glob('extraction_*.json'))
    if len(logs) != 1: raise ValueError('Use one fresh extraction receipt')
    receipt = json.loads(logs[0].read_text(encoding='utf-8-sig'))
    rows = {r['hash']:r for r in receipt}
    if len(rows) != len(receipt) or set(rows) != tags: raise ValueError('Fresh extraction differs')
    sources = {}
    for tag, row in rows.items():
        path = out/'raw'/(tag+'.bin'); data = path.read_bytes()
        if (row['status'] != 'extracted' or row['source_version'] != '245048.26.10.05.2202.v500_live.main'
                or row['sha256'] != ref(path)['sha256'] or len(data) != row['bytes']):
            raise ValueError('Source extraction identity differs: '+tag)
        sources[tag] = dict(**ref(path), schema=row['class'], package=row['package'], entry_index=row['entry_index'])
    if (out/'raw'/(owner['entity']+'.bin')).read_bytes() != actor:
        raise ValueError('Fresh owned FP actor differs')
    for role in ('skeleton','control','actions'):
        row = owner['components'][role]
        if row['tag'] not in components: raise ValueError('Missing owned FP component')
        data = (out/'raw'/(row['tag']+'.bin')).read_bytes()
        if resource(data,24) != (int(row['schema'],16),row['body_offset']):
            raise ValueError('Owned FP reciprocal body differs')
    save(out/'reference_index.json', dict(status='native_owned_fp_melee_extracted', source_version=rows[owner['entity']]['source_version'],
        source_lock=ref(EV/'source_lock_extended.json'), view_audit=ref(audit_path), extraction_receipt=ref(logs[0]),
        tool=ref(__file__), ownership=owner, actor_components=components, inputs=sources, routes=routes,
        unique_clips=len({r['candidate']['clip'] for r in routes}), converted=0, integrated=0, game_verified=0,
        limitations=['Inventory view route is explicit; native live scheduler is not executed.',
            'Camera ownership, primary group admission, retargeting and runtime binding are separate steps.',
            'Manifest skill labels remain version244213; resource bytes belong to EXE245048.']))
    print(json.dumps(dict(extracted=len(rows), clips=len(routes), report=str(out/'reference_index.json'))))


if __name__ == '__main__': main()
