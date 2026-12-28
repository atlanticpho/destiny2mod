"""Bounded intersection of the approved Marksman source and known ammo sinks.

No recursive caller/callee traversal, dynamic dispatcher expansion or native
execution. Immediate identifiers are candidates only, never semantic bindings.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT / p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline')]
from capstone import x86 as cx
from divinity_current_native_index import CurrentNativeIndex, BASE

IMAGE = 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
IMAGE_SHA = '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
SOURCE = 'build/current-marksman-ammo-source-crossset-20261011/run1/marksman_source_callback_crossset.json'
XREF = 'build/current-marksman-ammo-sink-cross-20261011/run1/ammo_sink_direct_xrefs.json'
REFERENCE = 'docs/evidence/heritage-current-native-reload-consumer-20261008.json'
FOLLOWUP = ('art/abilities/d2_skills_245048_20261010/marksman_single_sample_20261011/'
            'activation_followup_20261011/source_followup_record.json')
BINDING = 'build/current-hunter-dodge-source-20261011/marksman_source_binding_contract.json'
PINS = {
    SOURCE: '081428b61a6ef69065c06faf723e49c259e650a3b5c6c6d97aa539938404c1d5',
    XREF: 'f93513f0fc61d46d1db1d7d08a3efa0ce3edc6d724d8ddb2e51201a91f40bbc4',
    REFERENCE: '30c6377a6189eb132cc46d0ecda067c8be8319ef9e57c1e874bfb6085284bc11',
    FOLLOWUP: '00abfb79154f7c1aee8bd390dad680d39ab4ddccdc9d8df78fe0a8b17a7cea90',
    BINDING: 'fcde7617447bfaa0d5bde28c0983242376749a87e934ee31e47a352475f518d9',
    'tools/weapon_pipeline/divinity_current_native_index.py':
        '5d2eec9b08621d2d901f8be2f2a47bd93dbe89ea114fff61e969837d5f9b6b87',
}


def ref(path):
    path = _project_path(Path(path)).resolve()
    raw = path.read_bytes()
    return dict(path=str(path), bytes=len(raw), sha256=hashlib.sha256(raw).hexdigest())


def frozen(path, expected):
    item = ref(path)
    assert item['sha256'] == expected, ('Changed input', item)
    return item


def values_at_key(value, key):
    rows = []
    if isinstance(value, dict):
        if key in value:
            rows.append(value[key])
        for child in value.values():
            rows.extend(values_at_key(child, key))
    elif isinstance(value, list):
        for child in value:
            rows.extend(values_at_key(child, key))
    return rows


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    out = parser.parse_args().out.resolve()
    assert not out.exists(), 'Use a new output directory'
    inputs = [frozen(_project_path(ROOT / path), expected) for path, expected in PINS.items()]
    source, xrefs, reference, followup, binding = [
        json.loads((_project_path(ROOT / path)).read_text(encoding='utf-8-sig'))
        for path in (SOURCE, XREF, REFERENCE, FOLLOWUP, BINDING)]
    n = CurrentNativeIndex(_project_path(ROOT / IMAGE), IMAGE_SHA)
    reference_parts = []
    for function in ('0070B980', '00700C50', '00A39BA0', '00A3A5C0', '00700FA0'):
        parts = reference['native_function_parts'][function]
        for part in parts if isinstance(parts, list) else [parts]:
            actual = hashlib.sha256(n.image[int(part['start'], 16):int(part['end'], 16)]).hexdigest()
            assert actual == part['sha256'], (function, part)
            reference_parts.append(dict(function=function, **part, current_bytes_identical=True))

    expected_sites = {
        0x700C98: 'mov ecx, dword ptr [rax + 0x24]',
        0x700C9B: 'call 0x1406f3030', 0x700CA7: 'mov r12d, eax',
        0x700E72: 'lea rcx, [r14 + 0xe0]', 0x700E79: 'call 0x140845f10',
        0x700EB0: 'xor edx, edx', 0x700EB2: 'mov ecx, r12d',
        0x700EB5: 'call 0x140a3fd70', 0x700EBA: 'lea rcx, [r14 + 0x188]',
        0x700EC3: 'call 0x140845f10',
        0x700F53: 'mov edx, esi', 0x700F55: 'mov ecx, r12d',
        0x700F58: 'sub edx, edi', 0x700F5A: 'call 0x140a3a5c0',
        0x700F62: 'movsx edx, bx', 0x700F65: 'mov ecx, r12d',
        0x700F68: 'call 0x140a39ba0',
        0xA3A5E2: 'mov r12d, edx', 0xA3A5E5: 'mov r15d, ecx',
        0xA3A798: 'call 0x140a3fd70', 0xA3A7AA: 'sub eax, r14d',
        0xA3A7AD: 'mov edx, eax', 0xA3A7AF: 'call 0x140a393c0',
    }
    admitted_instructions = {}
    for owner in (0x700C50, 0xA3A5C0):
        for start, end, _ in n.groups[owner]:
            for ins in n.md.disasm(n.image[start:end], BASE + start):
                admitted_instructions[ins.address - BASE] = ins
    abi_sites = []
    for address, expected in expected_sites.items():
        ins = admitted_instructions[address]
        assert ins.mnemonic + ' ' + ins.op_str == expected, (hex(address), ins.op_str)
        abi_sites.append(dict(rva=f'{address:08X}', raw_hex=ins.bytes.hex(), instruction=expected))

    source_rows = []
    for group in source['finite_existing_groups']:
        source_rows.extend(dict(rva=rva, group=group['name'], classification=group['classification'],
                                limit=group['limit']) for rva in group['rvas'])
    source_rows.extend(dict(rva=row['rva'], group='registered_main_callbacks',
                            classification=row['classification'],
                            prior_body_record_available=row['existing_main_asm'] is not None)
                       for row in source['main_registered_callback_table']['callbacks'])
    for row in source_rows:
        entry = n.entry(int(row['rva'], 16))
        row['canonical_owner_rva'] = f'{n.owners[entry[0]]:08X}' if entry else None
    source_owners = {row['canonical_owner_rva'] for row in source_rows if row['canonical_owner_rva']}
    sink_rows = xrefs['direct_xrefs']
    for row in sink_rows:
        site = int(row['callsite_rva'], 16)
        entry = n.entry(site)
        assert entry and f'{n.owners[entry[0]]:08X}' == row['owner_rva']
        assert hashlib.sha256(n.image[entry[0]:entry[1]]).hexdigest() == row['part_sha256']
        ins = next(i for i in n.md.disasm(n.image[entry[0]:entry[1]], BASE + entry[0]) if i.address - BASE == site)
        assert ins.bytes.hex() == row['raw_hex'] and ins.mnemonic + ' ' + ins.op_str == row['instruction']
    direct_intersections = [row for row in sink_rows if row['owner_rva'] in source_owners]

    assert followup['facts']['modifier3861_output']['configured_u32'] == 'C579B652'
    assert followup['facts']['parameter_path']['keys'] == ['461BBBF9', '45C6B607']
    assert 'DB9D3510' in values_at_key(binding, 'program_selector')
    markers = {0xC579B652: 'same-item3861 configured identifier',
               0x461BBBF9: 'Marksman selector / parameter key',
               0x45C6B607: 'same-item second parameter key',
               0xDB9D3510: 'bound animation-program selector'}
    marker_hits, scanned_parts = [], []
    caller_owners = sorted({int(row['owner_rva'], 16) for row in sink_rows})
    # Fixed seven owners already admitted in the direct sink index. No transfer
    # found inside any body becomes another function to investigate.
    for owner in caller_owners:
        for start, end, _ in n.groups[owner]:
            scanned_parts.append(dict(owner=f'{owner:08X}', start=f'{start:08X}', end=f'{end:08X}',
                                      sha256=hashlib.sha256(n.image[start:end]).hexdigest()))
            for ins in n.md.disasm(n.image[start:end], BASE + start):
                for operand in ins.operands:
                    if operand.type == cx.X86_OP_IMM and operand.imm & 0xFFFFFFFF in markers:
                        marker = operand.imm & 0xFFFFFFFF
                        marker_hits.append(dict(owner=f'{owner:08X}', rva=f'{ins.address-BASE:08X}',
                                                identifier=f'{marker:08X}', role=markers[marker],
                                                raw_hex=ins.bytes.hex(), instruction=ins.mnemonic+' '+ins.op_str,
                                                semantic_binding=False))
    out.mkdir(parents=True)
    result = dict(status='bounded_intersection_performed_native_event_unbound', tool=ref(__file__),
                  source_version='245048.26.10.05.2202.v500_live.main',
                  current_image=ref(_project_path(ROOT/IMAGE)), inputs=inputs,
                  known_reference_parts_verified=reference_parts, known_ammo_ABI_sites=abi_sites,
                  known_ammo_ABI=dict(instance='Both calls useECX=the same32bitR12D instance handle, not an object pointer.',
                                     delta='700F5A ->A3A5C0: EDX=newAmmo-oldAmmo.',
                                     new_ammo='700F68 ->A39BA0: EDX=signExtend16(BX=newAmmo).',
                                     reserve_consumption='A3A5C0 retainsECX/EDX then its finite branch passes remaining reserve toA393C0; other branches may consume other handles.',
                                     protected_boundary='700C50/R14 entry setup, A39BA0 input preservation/ref construction and700FA0 final store remain protected/unverified.'),
                  source_callback_rows=source_rows,
                  admitted_direct_sink_calls=sink_rows, direct_source_owner_intersections=direct_intersections,
                  marker_scan=dict(scope='Immediate operands only in the fixed direct-caller owned parts.',
                                   identifiers={f'{key:08X}':value for key,value in markers.items()},
                                   parts=scanned_parts, hits=marker_hits),
                  stopped_frontiers=['The no-PDATA16F7DA candidate is retained in the sink index, not followed.',
                                     'No indirect dispatcher, new caller, queue, registry or protected entry is expanded.',
                                     'No source-bound current weapon-instance handle connects Marksman to the sinks.'],
                  limits=['A finite direct-edge intersection is not transitive call-graph or indirect-call coverage.',
                          'No immediate identifier hit does not exclude data-driven, encoded or runtime-loaded identifiers.',
                          'An identifier hit alone would be only a candidate; actual same-instance/value flow is still required.',
                          'PDATA linear decode and source configuration do not prove live native execution or event timing.'],
                  confirmed=dict(finite_source_owner_to_direct_sink_intersection_completed=True,
                                 selected_source_identifiers_checked_in_fixed_caller_set=True,
                                 source_weapon_instance_to_ammo_sink_verified=False,
                                 native_reload_or_pickup_event_bound=False,
                                 native_release_time_verified=False, native_code_or_game_executed=False,
                                 MOD_or_approved_BB_changed=False, complete_sample=False))
    path = out / 'marksman_ammo_direct_join.json'
    path.write_text(json.dumps(result, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
    print(json.dumps(dict(report=ref(path), direct_calls=len(sink_rows),
                          direct_intersections=len(direct_intersections), marker_hits=len(marker_hits),
                          native_ammo_bound=False, complete_sample=False)))


if __name__ == '__main__':
    main()
