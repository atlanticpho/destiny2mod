"""Read-only narrow audit of current 0182EFB0 direct caller owners.

No package sweep, native execution, production installation, or inferred RPM
value. Registration, self-relative property operands and source binding are
checked against the current immutable image.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import struct
from pathlib import Path

from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex
from audit_divinity_overload_modifier_current import fields


OUT = _project_path(Path('build/business-rate-modifier-20261009/attached-callers'))


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    native = CurrentNativeIndex()
    schemas = CurrentSchemaIndex(native)
    checks = []

    def instruction(at, mnemonic, operands):
        ins = next(native.md.disasm(native.image[at:at+15], BASE+at, count=1))
        assert (ins.mnemonic, ins.op_str) == (mnemonic, operands), (
            hex(at), ins.mnemonic, ins.op_str)
        checks.append(dict(rva=hex(at), instruction=mnemonic+' '+operands))

    owners = []
    for callback, table, ordinal, slot, descriptor, schema, register, load in (
        (0xFD6B60, 0x23911A0, 2, 0x2A90CD0, 0x143ED3910, 0x80802B84,
         0xFA5C15, 0xFA5BFC),
        (0x1088780, 0x2391C50, 0, 0x2A8F898, 0x143ECD570, 0x80802E91,
         0xFA45B0, 0xFA4597),
    ):
        assert struct.unpack_from('<Q', native.image, table+ordinal*16)[0] == BASE+callback
        assert struct.unpack_from('<Q', native.image, slot)[0] == descriptor
        for at, target, mnemonic in ((register, table, 'lea'), (load, slot, 'mov')):
            ins = next(native.md.disasm(native.image[at:at+15], BASE+at, count=1))
            assert ins.mnemonic == mnemonic
            assert ins.address+ins.size+ins.disp == BASE+target
            checks.append(dict(rva=hex(at), instruction=ins.mnemonic+' '+ins.op_str,
                               referenced_rva=hex(target)))
        row = schemas.schema(schema)
        assert any(int(identity['descriptor'], 16) == descriptor
                   for identity in row['native_identities'])
        row['fields'] = fields(native, row)
        row['runtime_callback'] = hex(callback)
        row['method_table_rva'] = hex(table)
        row['method_ordinal'] = ordinal
        row['registration_owner_rva'] = '0xfa43d0'
        row['base_schema'] = schemas.schema(row['header_type'])
        owners.append(row)

    assert owners[0]['name_hash'] == 'A9F1AD9F'
    assert owners[1]['name_hash'] == '22BF041D'
    # FD6B60: all property and modifier arguments retain the same rbp owner.
    for args in (
        (0xFD6C56, 'lea', 'rdx, [rbp + 0x580]'),
        (0xFD6C5D, 'lea', 'rcx, [rbp + 0x68]'),
        (0xFD6C61, 'call', '0x14182efb0'),
        (0xFD6C66, 'lea', 'rcx, [rbp + 0x90]'),
        (0xFD6C6D, 'lea', 'rdx, [rbp + 0x5d0]'),
        (0xFD6C74, 'call', '0x14182efb0'),
        (0xFD6C79, 'lea', 'rcx, [rbp + 0xb8]'),
        (0xFD6C80, 'lea', 'rdx, [rbp + 0x620]'),
        (0xFD6C87, 'call', '0x14182efb0'),
        (0xFD6C8C, 'lea', 'rdx, [rbp + 0x670]'),
        (0xFD6C93, 'lea', 'rcx, [rbp + 0x180]'),
        (0xFD6CB4, 'jmp', '0x14182efb0'),
        # 1088780 registers a four-element own-property/own-modifier loop.
        (0x10887A7, 'lea', 'rdi, [rbp + 0x70]'),
        (0x10887B0, 'lea', 'rbx, [rbp + 0x150]'),
        (0x10887D1, 'call', '0x14182efb0'),
        (0x10887D6, 'add', 'rbx, 0x50'),
        (0x10887DA, 'add', 'rdi, 0x38'),
    ):
        instruction(*args)

    for callback in (0xFD6B60, 0xFD6D50, 0xFD7580, 0xFD6B30, 0xFD6680,
                     0x1088780, 0x10885F0, 0x10889A0, 0x10888D0, 0x1088AC0):
        native.dump(callback, OUT/f'current-{callback:08X}.asm')
    result = dict(
        status='passed', image_sha256=native.sha256,
        direct_caller_owners=owners, instruction_checks=checks,
        fd6b60_own_property_modifier_pairs=[
            dict(property=hex(p), modifier=hex(m)) for p, m in
            ((0x68, 0x580), (0x90, 0x5D0), (0xB8, 0x620), (0x180, 0x670))],
        caller1088780_own_property_modifier_pairs=[
            dict(property=hex(0x70+i*0x38), modifier=hex(0x150+i*0x50))
            for i in range(4)],
        original_barrel_owner_schema='80802A9B',
        these_direct_calls_bind_external_barrel_property_1=False,
        native_max_rate_recovered=False,
        boundary='These two call sites register self-relative properties only. '
                 'This does not exclude another runtime caller or parent/perk entity.')
    (OUT/'caller-owner-review.json').write_text(json.dumps(result, indent=2), encoding='utf-8')
    print(json.dumps(dict(status=result['status'], owners=[r['schema'] for r in owners],
                          exact_instruction_checks=len(checks),
                          native_max_rate_recovered=False)))


if __name__ == '__main__':
    main()
