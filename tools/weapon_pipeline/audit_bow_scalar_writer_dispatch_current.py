"""Audit the current Trinity scalar writer registration and calling boundary.

This distinguishes native scalar 80808764 from vector 80808760. Only direct
CALL/JMP instructions and full-width callback pointers are counted. An exposed
entity interface or a getter is never promoted to an actual gameplay writer.
"""
import argparse
import json
from pathlib import Path
import struct

from capstone import x86 as cx
import numpy as np

from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from source_motion import read, sha, write


def direct_calls(index, targets, start=0x1000, end=0x215C000):
    blob = index.image[start:end]
    cache = {}
    result = {}
    for target in targets:
        candidates = []
        for alignment in range(4):
            count = (len(blob)-alignment)//4
            values = np.frombuffer(blob, '<i4', count=count, offset=alignment).astype('i8')
            positions = np.arange(count, dtype='i8')*4+alignment+start
            candidates.extend(positions[np.flatnonzero(values+positions+4 == target)].tolist())
        rows = []
        for displacement in sorted(candidates):
            entry = index.entry(displacement)
            if entry is None:
                continue
            if entry[0] not in cache:
                cache[entry[0]] = list(index.md.disasm(index.image[entry[0]:entry[1]], BASE+entry[0]))
            for instruction in cache[entry[0]]:
                if not instruction.address <= BASE+displacement < instruction.address+instruction.size:
                    continue
                if instruction.mnemonic not in ('call', 'jmp'):
                    continue
                if not any(op.type == cx.X86_OP_IMM and op.imm == BASE+target for op in instruction.operands):
                    continue
                rows.append(dict(site=f'{instruction.address-BASE:08X}',
                    owner=f'{index.owners[entry[0]]:08X}',
                    instruction=instruction.mnemonic+' '+instruction.op_str))
        result[f'{target:08X}'] = rows
    return result


def run(root, out):
    root, out = Path(root), Path(out)
    out.mkdir(parents=True, exist_ok=True)
    native = CurrentNativeIndex()
    schemas = CurrentSchemaIndex(native)
    groups = registrations(native, 0xDBFACC, 0xDC0CA6)
    resolved = []
    expected = {'80808764': [0x8ECD0, 0x1649B30, 0x8F090, 0x8EE40, 0x8EE80],
                '80808768': [0x1649BD0, 0x16CAD70]}
    for schema, callbacks in expected.items():
        identity = schemas.schema(schema)
        descriptors = {r['descriptor'] for r in identity['native_identities']}
        matched = [r for r in groups if r['descriptor'] in descriptors]
        if len(matched) != 1:
            raise ValueError('Scalar current registry is ambiguous: '+schema)
        registration = matched[0]
        if [int(m['callback'], 16)-BASE for m in registration['methods']] != callbacks:
            raise ValueError('Scalar current callback order changed')
        resolved.append(dict(schema=identity, registration=registration))
    targets = [0x8ECD0, 0x8F090, 0x8EE40, 0x8EE80, 0x1649B30]
    calls = direct_calls(native, targets)
    if [(r['owner'], r['site']) for r in calls['0008F090']] != [('0008EE40', '0008EE6D'), ('0008EE80', '0008F02C')]:
        raise ValueError('Review newly discovered scalar writer callers')
    if any(calls[f'{r:08X}'] for r in (0x8ECD0, 0x8EE40, 0x8EE80)):
        raise ValueError('Review newly discovered external direct scalar caller')
    pointers = {}
    for rva in targets+[0x1649BD0, 0x16CAD70]:
        needle = struct.pack('<Q', BASE+rva)
        offsets, at = [], 0
        while True:
            at = native.image.find(needle, at)
            if at < 0:
                break
            offsets.append(f'{at:08X}')
            at += 1
        pointers[f'{rva:08X}'] = offsets
    source_hits, package_class_hits = [], []
    wanted = ('8080876A', '8080876B', '80808764', '80808766', '80CEA4CC', '80CEA4CB')
    for path in sorted((root/'source/raw').glob('*.bin')):
        data = path.read_bytes()
        hits = {}
        for key in wanted:
            needle = struct.pack('<I', int(key, 16))
            at, found = 0, []
            while True:
                at = data.find(needle, at)
                if at < 0:
                    break
                found.append(at)
                at += 1
            if found:
                hits[key] = found
        if not hits:
            continue
        metadata = read(path.with_suffix('.json'))
        if sha(data) != metadata['sha256'].lower():
            raise ValueError('Owned source SHA mismatch')
        reference = f"{metadata['metadata']['Reference']['Hash32']:08X}"
        row = dict(tag=path.stem, reference=reference, sha256=sha(data), bytes=len(data), hits=hits)
        source_hits.append(row)
        if reference == '80800000':
            package_class_hits.append(row)
    for rva in targets:
        if native.entry(rva):
            native.dump(rva, out/f'current-{rva:08X}.asm')
    report = dict(status='scalar_dispatch_located_actual_weapon_writer_unresolved',
        current_image_sha256=native.sha256, current_image_is_partial_bootstrap=True,
        registrations=resolved, direct_call_scan=dict(start_rva='00001000', end_rva='0215C000',
            unwind_instruction_validated=True, calls=calls), callback_pointer_offsets=pointers,
        owned_source=root.as_posix(), source_interface_hits=source_hits,
        owned_package_class_interface_hits=package_class_hits,
        actual_scalar_group='80808764', excluded_vector_group='80808760',
        method_roles=dict(index_lookup='01649B30', index_float_write='0008F090',
            hash_float_write='0008EE40', restoration_table='0008ECD0', delta_apply='0008EE80'),
        actual_weapon_writer_recovered=False, production_value_changed=False,
        boundary='External scalar writes require registered indirect interface dispatch. No actual Trinity caller/target value is established by this bounded image and selected owned source review. No global absence claim or MC draw substitution.')
    write(out/'report.json', report)
    print(report['status'], 'scalar_methods', len(resolved[0]['registration']['methods']),
          'direct_write_callers', len(calls['0008F090']), 'owned_BScript_interface_refs', len(package_class_hits))
    return report


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root'); parser.add_argument('--out', required=True)
    args = parser.parse_args(); run(args.root, args.out)
