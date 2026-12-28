"""Narrow current CALL chain behind the two configured graph factory writes.

This preserves a missing binding, rather than guessing a live bow input from
the six generic append call sites.  Only actual typed owned work nodes are
inventoried; no neighboring bytes are reinterpreted as factory keys.
"""
import argparse
import hashlib
import struct
from pathlib import Path

from audit_bow_scalar_writer_dispatch_current import direct_calls
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex
from source_fire_effects import sequence_nodes
from source_material_object_scope import checked
from source_motion import read, write


def declared_fields(schemas, key):
    row = schemas.schema(key)
    image = schemas.native.image
    at = int(row['metadata_rva'], 16)
    if row['metadata_size'] < 0x58:
        return []
    table = at + 0x50 + struct.unpack_from('<q', image, at + 0x50)[0]
    if not at <= table < at + row['metadata_size']:
        return []
    if struct.unpack_from('<I', image, table - 4)[0] != 0x8080012F:
        return []
    count = struct.unpack_from('<Q', image, table)[0]
    # 16-byte base declaration follows the count.  It is not member zero.
    start = table + 24
    if count > 4096 or start + count * 12 > at + row['metadata_size']:
        raise ValueError('Compiler field declaration exceeds source metadata')
    return [dict(name_hash=f'{name:08X}', schema=f'{kind:08X}', offset=offset)
            for name, kind, offset in
            (struct.unpack_from('<III', image, start + i * 12) for i in range(count))]


def run(roots, out):
    out = Path(out)
    out.mkdir(parents=True, exist_ok=True)
    native = CurrentNativeIndex()
    schemas = CurrentSchemaIndex(native)
    targets = [0x172C0C0, 0x17296B0, 0x17291B0]
    callers = direct_calls(native, targets)
    expected = {
        '0172C0C0': {0x1729BD1},
        '017296B0': {0x17293E2, 0x1729AE3},
        '017291B0': {0x1725B11, 0x1725EFB, 0x1726113, 0x17269B0, 0x172702E},
    }
    for key, sites in expected.items():
        actual = {int(row['site'], 16) for row in callers[key]}
        if actual != sites:
            raise ValueError('Current configured-append call chain differs: ' + key)
    owners = set(targets)
    owners.update(int(row['owner'], 16) for rows in callers.values() for row in rows)
    for owner in sorted(owners):
        native.dump(owner, out / f'current-caller-{owner:08X}.asm')
    for rva, end in ((0x10F10C0, 0x10F1125), (0x10F1130, 0x10F1153)):
        text = '\n'.join(f'{ins.address:X}: {ins.mnemonic} {ins.op_str}'
                         for ins in native.md.disasm(native.image[rva:end], BASE + rva))
        (out / f'current-source-reference-{rva:08X}.asm').write_text(text + '\n', encoding='utf8')
    definition = schemas.schema('80808179')
    work_fields = [row for row in declared_fields(schemas, '80808179')
                   if row['offset'] == 0x1D8]
    if len(work_fields) != 1 or work_fields[0]['schema'] != '8080816B':
        raise ValueError('Source sequence work array declaration changed')
    owned = []
    for root in map(Path, roots):
        owners_path = root / 'source/effect_owners.json'
        for owner in read(owners_path)['owners']:
            data, metadata = checked(root / 'source/raw', owner['component'])
            nodes = []
            for node in sequence_nodes(data):
                if node['group'] != 'work':
                    continue
                schema = schemas.schema(node['schema'])
                fields = declared_fields(schemas, node['schema'])
                nodes.append(dict(node, declared_size=schema['declared_value_size'],
                    header_type=schema['header_type'], fields=fields,
                    original_factory_config_identity_proven=False))
            owned.append(dict(root=str(root), owner=owner,
                sha256=hashlib.sha256(data).hexdigest(), work_nodes=nodes))
    dispatch = []
    for key, slot in (('80803F32', 0x2A78440), ('80803F31', 0x2A78448)):
        row = schemas.schema(key)
        address = struct.unpack_from('<Q', native.image, slot)[0]
        if address not in {int(x['descriptor'], 16) for x in row['native_identities']}:
            raise ValueError('Current entity-effect dispatch type changed')
        dispatch.append(dict(schema=row, descriptor_slot_rva=f'{slot:08X}'))
    report = dict(schema=1, status='source_caller_narrowed_owned_configuration_binding_unresolved',
        current_image_sha256=hashlib.sha256(native.image).hexdigest(),
        production_modified=False, dynamic_writer_recovered=False,
        source_caller_chain=callers, selected_factory_dispatch=dispatch,
        source_definition_identity=definition, source_work_array_declaration=work_fields[0],
        actual_source_reference_layout=dict(definition_array_count_offset=0x1D8,
            definition_array_relative_offset=0x1E0, entry_stride=24,
            entry_pointer_offset_from_definition_and_relative=0x200),
        actual_factory_keys=dict(first_config_offset=0x170, second_config_offset=0x174,
            source_configuration_instance_resolved=False),
        owned_sequences=owned,
        missing=['Actual selected effect configuration instance at 172C0C0 RDX',
                 'Typed connection from owned work payload to factory common configuration',
                 'Same-instance DC11C6CF or 3592477A key and value delivery'],
        prohibited_inference=['Owned neighboring bytes are not factory parameter keys',
            'A generic append entry point is not a recovered bow producer',
            'Serialized object-graph zero is not a recovered dynamic value'])
    write(out / 'report.json', report)
    print('BOW_FACTORY_SOURCE_CALLERS: 8 exact upstream CALL sites; '
          f'{sum(len(row["work_nodes"]) for row in owned)} typed owned work nodes; '
          'actual bow configuration binding unresolved')
    return report


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('roots', nargs='+', type=Path)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    run(args.roots, args.out)


if __name__ == '__main__':
    main()
