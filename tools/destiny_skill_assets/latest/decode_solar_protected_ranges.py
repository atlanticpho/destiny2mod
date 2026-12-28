"""Decode existing 245048 protection metadata as bounded ULEB32 range records.

This reads saved images and source bytes. It does not execute an instruction,
an original callback, a VM, a native emulator, or a protection dispatcher.
Decoded code ranges are not a proof that an entry's protection guards pass.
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
sys.path[:0] = [str(_project_path(ROOT / 'build/weapon-tools/python')), str(_project_path(ROOT / 'tools/weapon_pipeline'))]
from divinity_current_native_index import BASE, CurrentNativeIndex

IMAGE = _project_path(ROOT / 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin')
SHA = '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
TABLES = {0xBD3950: 0x598DBBC, 0xBD7680: 0x605F9B8, 0xBD8690: 0x4F7B4CD,
          0xBDE460: 0x53781DF, 0xBE76B0: 0x80AE8D1}


def pin(path):
    path = _project_path(Path(path))
    data = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def uleb32(data, start):
    value = 0
    for ordinal in range(5):
        byte = data[start + ordinal]
        value |= (byte & 0x7F) << (ordinal * 7)
        if byte < 0x80:
            if ordinal == 4 and byte & 0x70:
                raise ValueError('Source range integer exceeds uint32')
            return value, start + ordinal + 1
    raise ValueError('Unterminated source ULEB32')


def ranges(data, start):
    cursor, previous_start, previous_length = start, 0, 0
    records = []
    for ordinal in range(64):
        begin = cursor
        delta, cursor = uleb32(data, cursor)
        current = (previous_start + previous_length + delta) & 0xFFFFFFFF
        if current == 0xFFFFFFFF:
            return dict(table_rva=hex(start), raw_hex=data[start:cursor].hex(), records=records,
                        terminator=dict(offset=hex(begin), delta=hex(delta), accumulated_start='0xffffffff'))
        length, cursor = uleb32(data, cursor)
        if not length or current + length > len(data):
            raise ValueError('Decoded range outside saved source image')
        records.append(dict(ordinal=ordinal, encoded_offset=hex(begin), raw_hex=data[begin:cursor].hex(),
                            delta=hex(delta), start=hex(current), length=hex(length), end=hex(current + length),
                            stage3_bytes_sha256=hashlib.sha256(data[current:current + length]).hexdigest()))
        previous_start, previous_length = current, length
    raise ValueError('Source range table lacks terminator')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError('Use fresh static evidence output')
    stage2 = CurrentNativeIndex()
    stage3 = CurrentNativeIndex(IMAGE, SHA)
    tables = []
    for entry, at in TABLES.items():
        table = ranges(stage3.image, at)
        table['entry_whose_static_graph_references_table'] = hex(entry)
        table['table_bytes_equal_stage2'] = stage2.image[at:at + len(bytes.fromhex(table['raw_hex']))] == bytes.fromhex(table['raw_hex'])
        for record in table['records']:
            first, end = int(record['start'], 16), int(record['end'], 16)
            record['stage2_bytes_sha256'] = hashlib.sha256(stage2.image[first:end]).hexdigest()
            record['code_bytes_equal_stage2'] = stage2.image[first:end] == stage3.image[first:end]
        tables.append(table)
    original = next(t for t in tables if t['table_rva'] == '0x4f7b4cd')
    if [(r['start'], r['length']) for r in original['records']] != [
            ('0xbd3950', '0x5'), ('0xbd39ec', '0xc49'), ('0x7109a9b', '0xa1')]:
        raise ValueError('BD3950 original range partition changed')
    checks = {
        0x554A0EF: 'mov qword ptr [rbp + 0x30], rcx',
        0x554A0F3: 'mov qword ptr [rbp + 0x38], rdx',
        0x79F99B4: 'movzx eax, byte ptr [rax]',
        0x7A0BD71: 'mov eax, dword ptr [rax + 4]',
        0x7A0BD74: 'add eax, dword ptr [rbp + 0xc]',
        0x7B8FB31: 'add eax, dword ptr [rdx]',
        0x7B8FB37: 'mov dword ptr [rdx], eax',
        0x8894690: 'cmp eax, -1',
        0x783152F: 'mov dword ptr [rbp + 8], 0',
        0x6747507: 'mov dword ptr [rax + 4], edx',
    }
    evidence = []
    for at, expected in checks.items():
        ins = next(stage3.md.disasm(stage3.image[at:at + 15], BASE + at, count=1))
        if ins.mnemonic + ' ' + ins.op_str != expected:
            raise ValueError('Range decoder source instruction changed: ' + hex(at))
        evidence.append(dict(rva=hex(at), instruction=expected, bytes=ins.bytes.hex(), image='stage3'))
    args.out.mkdir(parents=True)
    report = dict(schema=1, tool=pin(__file__), stage2=pin(stage2.path), stage3=pin(stage3.path),
                  provenance=pin(_project_path(ROOT / 'build/current-native-bootstrap-followup-20261011/bootstrap_followup_receipt.json')),
                  original_static_graph=pin('E:/A2/solar_target_entry_cfg_stage3_20261013_run3/static_entry_graph.json'),
                  format='ULEB32 delta then ULEB32 length; nextStart=(oldStart+oldLength+delta) modulo2^32; FFFFFFFF terminates before length',
                  decoder='0554A0DC /079F99AD first integer;07A0BD6D/07B8FB31 accumulate;0783152F second integer;06747507 stores length',
                  tables=tables, instruction_evidence=evidence,
                  confirmed='The BD8690 graph references a three-range table joining BD3950 entry, BD39EC suffix and stage3-only07109A9B prologue',
                  unresolved=['Guard feasibility and actual entry-to-business continuation remain unproved',
                              'A table referenced by a guard can describe a different function; it is not the entry itself',
                              'Protection table consumers and integrity conditions are not reimplemented or executed'],
                  native_code_executed=False, VM_run=False, instruction_emulator_used=False, MC_run=False,
                  GPU_run=False, individual_effect_test_run=False)
    path = args.out / 'protected_ranges.json'
    path.write_text(json.dumps(report, indent=2, ensure_ascii=False) + '\n', encoding='utf8')
    print(json.dumps(dict(receipt=pin(path), tables=len(tables), ranges=sum(len(t['records']) for t in tables))))


if __name__ == '__main__':
    main()
