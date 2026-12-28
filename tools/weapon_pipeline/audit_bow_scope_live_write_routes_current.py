"""Classify actual current graph writers before assigning a bow gameplay value.

The two native scope imports have no recovered publisher.  This narrows the
remaining route with exact current CALL sites and original hash-index lookup;
it neither fills live values nor calls initialization a dynamic producer.
"""
import argparse
import struct
from pathlib import Path

from capstone import x86 as cx

from audit_bow_owned_parent_providers_current import LookupOracle
from audit_bow_scalar_writer_dispatch_current import direct_calls
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from source_material_object_scope import checked, source_objects
from source_motion import write


TARGETS = {'DC11C6CF', '3592477A'}
EXPECTED_KEYS = ('C2AA02EE', '860CE71F', 'E3D183F7', 'D4786BF1',
                 'D8187438', '494979BE', '12944834')


def instruction(native, rva):
    return next(native.md.disasm(native.image[rva:rva + 16], BASE + rva))


def require(native, rva, mnemonic, operands):
    ins = instruction(native, rva)
    if (ins.mnemonic, ins.op_str) != (mnemonic, operands):
        raise ValueError(f'Original argument instruction changed at {rva:X}')
    return dict(rva=f'{rva:08X}', instruction=ins.mnemonic + ' ' + ins.op_str)


def run(roots, out):
    out = Path(out)
    out.mkdir(parents=True, exist_ok=True)
    native = CurrentNativeIndex()
    schemas = CurrentSchemaIndex(native)
    writers = direct_calls(native, [0xE0710])['000E0710']
    if len(writers) != 22:
        raise ValueError('Current direct graph write call set changed')
    groups = {
        'namespace_binding_or_propagation_or_unbinding': {0xE08F0, 0xE1480, 0xE2370, 0xE4150},
        'factory_creation_parameter_application': {0xE2680},
        'seven_named_attachment_slots': {0x40F8E0, 0x411B40, 0x177C990, 0x177F090},
        'configured_boolean_slot': {0xBEF340},
    }
    for row in writers:
        matches = [name for name, owners in groups.items() if int(row['owner'], 16) in owners]
        if len(matches) != 1:
            raise ValueError('Unclassified original graph writer ' + row['owner'])
        row['route'] = matches[0]
    for owner in sorted({int(row['owner'], 16) for row in writers} | {0x177EA60, 0xDC0D20, 0x1814540}):
        native.dump(owner, out / f'current-{owner:08X}.asm')

    # 177EA60 requests the original 808095CE named-index interface.  The
    # configured interface callback, not a spelling guess, determines whether
    # it searches all channels or local exports. Both current graph methods are
    # retained as evidence; the test below executes the original all-row lookup.
    slot = 0x2879C70
    identity = schemas.schema('808095CE')
    if struct.unpack_from('<Q', native.image, slot)[0] not in {
            int(row['descriptor'], 16) for row in identity['native_identities']}:
        raise ValueError('Current attachment named-index interface changed')
    registry = registrations(native, 0xDBFACC, 0xDC0CA6)
    graph_descriptor = schemas.schema('808095B1')['native_identities'][0]['descriptor']
    graph_registration = next(row for row in registry if row['descriptor'] == graph_descriptor)
    if [int(graph_registration['methods'][i]['callback'], 16) - BASE for i in (13, 14)] != [0xE0800, 0xE4330]:
        raise ValueError('Current original graph lookup callbacks changed')
    key_rows = []
    for rva in (0x177EB79, 0x177EB99, 0x177EBB2, 0x177EBCB,
                0x177EBE4, 0x177EBFD, 0x177EC16):
        ins = instruction(native, rva)
        if ins.mnemonic != 'mov' or ins.operands[1].type != cx.X86_OP_MEM or ins.operands[1].mem.base != cx.X86_REG_RIP:
            raise ValueError('Original named-slot key read changed')
        storage = ins.address + ins.size + ins.operands[1].mem.disp - BASE
        key_rows.append(dict(instruction_rva=f'{rva:08X}', storage_rva=f'{storage:08X}',
                             hash=f'{struct.unpack_from("<I", native.image, storage)[0]:08X}'))
    if tuple(row['hash'] for row in key_rows) != EXPECTED_KEYS or TARGETS & set(EXPECTED_KEYS):
        raise ValueError('Original attachment lookup keys differ')

    # This source-argument chain was previously described too loosely. The
    # nested factory receives 17296B0's incoming R9, not its runtime-table row.
    argument_chain = [
        require(native, 0x17296E0, 'mov', 'r10, r9'),
        require(native, 0x1729BC0, 'mov', 'rdx, r10'),
        require(native, 0x172C114, 'mov', 'r15, rdx'),
        require(native, 0x172C2A3, 'mov', 'ecx, dword ptr [r15 + 0x170]'),
        require(native, 0x172C2D3, 'mov', 'eax, dword ptr [r15 + 0x174]'),
    ]
    oracle = LookupOracle(native)
    cases, consumers, source_files = [], [], []
    for root in map(Path, roots):
        objects, selection = source_objects(root)
        for obj in objects:
            keys = TARGETS & obj['channels'].keys()
            if not keys:
                continue
            data, metadata = checked(root / 'source/raw', obj['component'])
            oracle.prepare(data)
            for key in sorted(keys | set(EXPECTED_KEYS)):
                result = oracle.invoke(0xE0800, key)
                expected = obj['channels'][key]['index'] if key in obj['channels'] else -1
                if result != expected:
                    raise AssertionError((obj['id'], key, result, expected))
                cases.append(dict(object=obj['id'], key=key, native_index=result,
                                  target_scope_index=result in {obj['channels'][k]['index'] for k in keys}))
            consumers.append(dict(root=root.as_posix(), selected_art=selection, object=obj['id'],
                                  component=obj['component'], sha256=metadata['sha256'].lower(),
                                  target_indices={key:obj['channels'][key]['index'] for key in sorted(keys)}))
        # Bounded current weapon closure only. A negative literal result is not
        # a claim that no protected live association can supply the input.
        for path in sorted((root / 'source/raw').glob('*.bin')):
            data, metadata = checked(root / 'source/raw', path.stem)
            hits = []
            for key in sorted(TARGETS):
                needle = struct.pack('<I', int(key, 16))
                start = 0
                while True:
                    pos = data.find(needle, start)
                    if pos < 0:
                        break
                    hits.append(dict(hash=key, offset=pos))
                    start = pos + 1
            source_files.append(dict(root=root.as_posix(), component=path.stem,
                                     sha256=metadata['sha256'].lower(), target_literals=hits))
    if {key for row in consumers for key in row['target_indices']} != TARGETS or len(cases) != 16:
        raise ValueError('Both original scope consumers were not checked')
    report = dict(schema=1, status='passed', production_modified=False, dynamic_writer_recovered=False,
        current_image_sha256=native.sha256, current_image_is_partial_bootstrap=True,
        direct_write_calls=writers, route_classes={name:sorted(f'{x:08X}' for x in owners) for name, owners in groups.items()},
        attachment_named_index_interface=identity, named_keys=key_rows,
        original_graph_lookup_registration=graph_registration,
        original_lookup_cases=cases, original_lookup_case_count=len(cases),
        original_instructions_unmodified=True, lookup_runtime_stubs=[],
        lookup_loader_fixture='Explicit immutable current source resource pool; no native gameplay instance is synthesized.',
        configured_factory_argument_chain=argument_chain,
        configured_boolean_route=dict(rva='00BEF340', source_hash_offset='0xB0',
            calling_wrapper='01814540', same_bow_source_owner_recovered=False),
        source_consumers=consumers, checked_current_source_files=source_files,
        original_live_namespace_association_and_publisher_recovered=False,
        conclusion='The seven concrete attachment keys do not select either missing scope input. The internal E0710 calls copy a bound provider or apply explicit creation parameters; they do not generate a bow draw/ADS value. The same-instance external namespace publisher/configuration is still not recovered. No zero, cross-weapon publisher or guessed draw input is installed.')
    write(out / 'report.json', report)
    print('BOW_SCOPE_LIVE_WRITE_ROUTES: 22 original CALLs, 7 actual named keys, 16 unchanged native lookup cases PASS; live provider unresolved')
    return report


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('roots', nargs='+', type=Path)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    run(args.roots, args.out)
