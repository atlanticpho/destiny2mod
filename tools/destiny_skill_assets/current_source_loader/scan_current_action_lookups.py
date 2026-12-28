"""Scan actual current 2612 lookup key rows; hits remain unbound candidates.

This consumes an exclusive strict-reader extraction and validates every available
raw file against its receipt and current package-index metadata. It never treats
an unreadable resource or a key-only hit as a confirmed skill animation.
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
import sys
from pathlib import Path

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT / p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline', 'tools/destiny_skill_assets/latest')]
from trace_action_graph import typed
from trace_player import resource

EV = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010')


def sha(p):
    return hashlib.sha256(_project_path(Path(p)).read_bytes()).hexdigest()


def ref(p):
    p = _project_path(Path(p)).resolve()
    return dict(path=str(p), bytes=p.stat().st_size, sha256=sha(p))


def load(p):
    return json.loads(_project_path(Path(p)).read_text('utf-8-sig'))


def need(v, message):
    if not v:
        raise ValueError(message)


def run(rawdir, extraction, out):
    need(not out.exists(), 'Refuse existing output')
    index = EV / 'package_index.sqlite3'
    with sqlite3.connect('file:' + index.as_posix() + '?mode=ro', uri=True) as db:
        db.row_factory = sqlite3.Row
        inventory = {f"{r['hash']:08X}": dict(r) for r in db.execute('select * from entries where class=? order by hash', (0x80802612,))}
    rows = load(extraction)
    need(len(rows) == len(inventory) == 3435, 'Current complete outer-class inventory changed')
    need(len({r['hash'] for r in rows}) == len(rows), 'Duplicate extraction records')
    need(set(r['hash'] for r in rows) == set(inventory), 'Extraction does not cover exact current class inventory')
    lock = load(EV / 'source_lock_extended.json')
    strategy = load(rawdir / 'current_tiger_strategy.json')
    need(strategy['game_version'] == lock['exe_version'] and strategy['game_sha256'] == lock['exe_sha256'], 'Wrong game version')
    need(strategy['tiger_sha256'] == lock['tiger_sha256'] and strategy['enum_value'] == 20000, 'Wrong strict-reader backend')
    sequence = _project_path(ROOT / 'build/current-thunderclap-sequence-20261011/root_corrected_replay/thunderclap_sequence_contract.json')
    need(sha(sequence) == '90c38dbd1ab976166d04fcf1b05cf89eb9538b24e635002734da49e32020d780', 'Changed source work')
    work, = [r for r in load(sequence)['action_works'] if r['index'] == 26]
    need((work['schema'], work['node_offset'], work['action_key'], work['source_bytes_28_29_2A_2B']) ==
         ('8080334B', 33320, '13D833A4', [1, 0, 0, 0]), 'Changed actual source key/branch')
    targets = {0x13D833A4: 'Thunderclap work26 actual source request', 0x607690F8: 'Thunderclap work6 positive lookup control'}
    available, failed, rejected, hits = [], [], [], []
    key_count = 0
    for r in rows:
        m = inventory[r['hash']]
        if r['status'] != 'extracted':
            failed.append(dict(extraction=r, index_metadata=m))
            continue
        p = rawdir / (r['hash'] + '.bin')
        b = p.read_bytes()
        need(len(b) == r['bytes'] == m['size'] and sha(p) == r['sha256'], 'Raw fingerprint/length mismatch: ' + r['hash'])
        need(r['class'] == '80802612' and r['type'] == m['type'] == 8 and r['subtype'] == m['subtype'] == 0, 'Wrong outer class/type')
        need(r['source_version'] == lock['exe_version'] and struct.unpack_from('<Q', b)[0] == len(b), 'Wrong source header/version')
        rr = dict(hash=r['hash'], bytes=len(b), sha256=r['sha256'], source_package=r['package'], patch=r['patch'])
        try:
            keys = typed(b, 8, 8, 0x808025DB)
            defs = typed(b, 24, 16, 0x808025DC)
            rr.update(key_rows=len(keys), definition_rows=len(defs))
            key_count += len(keys)
            for kp in keys:
                key, idx = struct.unpack_from('<II', b, kp)
                need(idx < len(defs), 'Key definition index out of bounds')
                if key not in targets:
                    continue
                dp = defs[idx]
                typ, target = resource(b, dp + 8)
                hit = dict(hash=r['hash'], source=rr, raw_file=ref(p), key=f'{key:08X}', source_request=targets[key],
                           key_row_offset=kp, key_raw8_hex=b[kp:kp+8].hex(), definition_index=idx,
                           definition_offset=dp, definition_raw16_hex=b[dp:dp+16].hex(),
                           variant_word=struct.unpack_from('<I', b, dp)[0], payload_type=f'{typ:08X}',
                           payload_offset=target, actual_runtime_owner_bound=False)
                if typ == 0x808025E1:
                    choices = typed(b, target, 8, 0x808025E6)
                    hit['choices'] = [dict(offset=cp, bank_row=struct.unpack_from('<I', b, cp)[0],
                                           weight=struct.unpack_from('<f', b, cp+4)[0], raw8_hex=b[cp:cp+8].hex()) for cp in choices]
                hits.append(hit)
            available.append(rr)
        except Exception as exc:
            rejected.append(dict(source=rr, error=type(exc).__name__ + ': ' + str(exc)))
    need(not rejected, 'Typed source scan rejected resources; preserve diagnostics before claiming completeness')
    need(any(r['hash'] == '80C2FF9C' and r['key'] == '607690F8' for r in hits), 'Known actual positive control not found')
    report = dict(status='PASS_bounded_current_typed_key_scan', tool=ref(__file__),
                  source_version=lock['exe_version'], source_lock=ref(EV/'source_lock_extended.json'),
                  derivative_package_index=ref(index), strict_reader=ref(_project_path(ROOT/'tools/destiny_skill_assets/current_source_loader/read_current_structured_tags.ps1')),
                  extraction_receipt=ref(extraction), current_strategy_receipt=ref(rawdir/'current_tiger_strategy.json'),
                  actual_source_work_receipt=ref(sequence), actual_work=work,
                  imports=[ref(_project_path(Path(sys.modules[m].__file__))) for m in ('trace_action_graph', 'trace_player')],
                  counts=dict(outer_class_inventory=len(inventory), inventory_bytes=sum(r['size'] for r in inventory.values()),
                              strict_reader_available=len(available), strict_reader_failed=len(failed), typed_parse_rejected=len(rejected),
                              keys_scanned=key_count, work26_key_candidates=sum(r['key']=='13D833A4' for r in hits),
                              positive_control_candidates=sum(r['key']=='607690F8' for r in hits)),
                  available=available, failed=failed, rejected=rejected, candidate_key_hits=hits,
                  confirmed=dict(actual_source_key=True, exact_current_outer_class_inventory=True,
                                 available_raw_fingerprints_verified=True, candidate_lookup_keys_scanned=True,
                                 all_inventory_decoded=not failed, actual_secondary_owner_lookup_bound=False,
                                 actual_secondary_clip_bound=False, actual_named_skill_activation=False,
                                 FP_TP_verified=False, converted=False, MOD_integrated=False, in_game_verified=False),
                  boundaries=['Only actual outer class80802612 files and typed25DB key rows were scanned.',
                              'Five strict-reader failures are unresolved; their absence is not evidence of missing keys.',
                              'A key hit is a candidate until the actual secondary host/controller/actor source points to that lookup.',
                              'This does not execute protected globals, materialize an actor/cache or label a view/phase/release.'])
    out.mkdir(parents=True)
    p = out/'current_action_lookup_scan_contract.json'
    p.write_text(json.dumps(report, ensure_ascii=False, indent=2)+'\n', encoding='utf8')
    print(json.dumps(dict(report=str(p), sha256=sha(p), counts=report['counts'],
                          candidates=[dict(hash=r['hash'], key=r['key'], payload_type=r['payload_type']) for r in hits])))


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--rawdir', type=Path, required=True)
    p.add_argument('--extraction', type=Path, required=True)
    p.add_argument('--out', type=Path, required=True)
    a = p.parse_args()
    run(a.rawdir.resolve(), a.extraction.resolve(), a.out.resolve())
