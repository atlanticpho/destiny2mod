"""Read-only bounded current 80802DC4 named-condition interface audit.

Checks formal compiler identity, initializer/method declarations, the actual
bool-query wrapper, and only already-exported owned source files. Does not infer
an accessor ordinal from a wrapper byte offset or construct an actor provider.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import struct

from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from source_named_fields import decode_class, decode_interface_accessor

OUT = _project_path(Path('build/divinity-world-cage-20261008/current-effect-consumer/condition-interface'))
SOURCE = _project_path(Path('E:/A1/weapons/workbench/4103414242/runs/latest_20261007_4103414242/source/raw'))


def sha(data):
    return hashlib.sha256(data).hexdigest()


def audit(out=OUT):
    native = CurrentNativeIndex()
    identity = CurrentSchemaIndex(native).schema(0x80802dc4)
    assert (identity['metadata_rva'], identity['metadata_size'], identity['name_hash'],
            identity['header_type'], identity['declared_value_size']) == (
                '0x46c7760', 216, '869D3CFE', '80809AC3', 40)
    assert len(identity['native_identities']) == 1
    assert identity['native_identities'][0]['descriptor'] == '0x143ed0a30'
    metadata = native.image[0x46c7760:0x46c7760+216]
    assert struct.unpack_from('<q', metadata, 0x30)[0] == 0x30
    assert struct.unpack_from('<I', metadata, 0x5c)[0] == 0x8080010d
    count = struct.unpack_from('<Q', metadata, 0x60)[0]
    assert count == 14
    assert struct.unpack_from('<Q', native.image, 0x2a90248)[0] == BASE+0x3ed0a30
    registry = next(r for r in registrations(native, 0xfa4421, 0xfa6168)
                    if r['descriptor'] == '0x143ed0a30')
    assert registry['table'] == '0x14238ebe0' and len(registry['methods']) == count
    assert all(int(m['callback'], 16) == 0 for m in registry['methods'])

    checks = []
    def require(rva, mnemonic, operands):
        ins = next(native.md.disasm(native.image[rva:rva+15], BASE+rva))
        assert (ins.mnemonic, ins.op_str) == (mnemonic, operands), (hex(rva), ins.mnemonic, ins.op_str)
        checks.append(dict(rva=f'{rva:08X}', instruction=mnemonic+' '+operands,
                           bytes=native.image[rva:rva+ins.size].hex()))
    for row in (
        (0xfa4d5c,'mov','rax, qword ptr [rip + 0x1aeb4e5]'),
        (0xfa4d83,'mov','rax, qword ptr [rip + 0x1aeb4c6]'),
        (0xfa4d8a,'mov','dword ptr [rip + 0x2f2fae8], ecx'),
        (0xfa4d90,'mov','dword ptr [rip + 0x2f2faee], 0xe'),
        (0xfa4d9c,'lea','rax, [rip + 0x13e9f1d]'),
        (0xfa4da3,'mov','qword ptr [rip + 0x2f2faee], rax'),
        (0xc50ee9,'mov','rax, qword ptr [rip + 0x1e3f358]'),
        (0xc50ef4,'mov','edx, dword ptr [rdi + 4]'),
        (0xc50f0e,'mov','r8d, dword ptr [rax]'),
        (0xc50f11,'call','0x1400dd3e0'),
        (0xc50f63,'mov','eax, dword ptr [rsi]'),
        (0xc50f75,'mov','dword ptr [rsp + 0x20], eax'),
        (0xc51011,'call','0x14029cb80'),
        (0xc51016,'test','al, al'),
        (0xc5101e,'movsx','eax, byte ptr [rsi + 4]'),
        (0xc51024,'je','0x140c51058'),
        (0xc51058,'mov','al, 1'),
        (0x29cb84,'mov','rax, qword ptr [rcx]'),
        (0x29cb87,'mov','r8, qword ptr [rax + 0x18]'),
        (0x29cb90,'add','r8, 0x48'),
        (0x29cb94,'add','r8, rax'),
        (0x29cb9f,'mov','eax, dword ptr [rdx]'),
        (0x29cba6,'mov','r8, qword ptr [r8]'),
        (0x29cba9,'mov','rcx, qword ptr [rcx + 8]'),
        (0x29cbb1,'call','r8'),
    ):
        require(*row)

    source_rows, classes, accessors, matches = [], [], [], []
    for path in sorted(SOURCE.glob('*.bin')):
        data = path.read_bytes()
        source_rows.append(dict(tag=path.stem, size=len(data), sha256=sha(data)))
        try:
            declaration = decode_class(data)
        except (ValueError, struct.error, UnicodeDecodeError):
            declaration = None
        if declaration:
            classes.append(dict(tag=path.stem, name=declaration['name']))
            fields = [f for f in declaration['fields'].values()
                      if f['schema'] in ('80802DC4','80802DC5')]
            if fields:
                matches.append(dict(kind='declared_member', tag=path.stem, fields=fields))
        try:
            accessor = decode_interface_accessor(data)
        except (ValueError, struct.error):
            continue
        accessors.append(dict(tag=path.stem, definition=accessor['definition_interface'],
                              instance=accessor['instance_interface'], rows=len(accessor['entries'])))
        if accessor['instance_interface'] == '80802DC4':
            matches.append(dict(kind='accessor', tag=path.stem, accessor=accessor))
    assert len(source_rows) == 252 and len(classes) == 7 and not matches
    condition_path = _project_path(Path('build/divinity-world-cage-20261008/entities/raw/80CF0810.bin'))
    condition = condition_path.read_bytes()
    name, mode = struct.unpack_from('<Ib', condition, 0x90c)
    assert name == 0x71801682 and mode == 0
    parts = {}
    out.mkdir(parents=True, exist_ok=True)
    for rva in (0xc50eb0, 0x29cb80):
        ranges = native.dump(rva, out/(f'{rva:08X}-verified.asm'))
        parts[f'{rva:08X}'] = [dict(start=f'{a:08X}',end=f'{b:08X}',sha256=sha(native.image[a:b]))
                                 for a,b,_ in ranges]
    return dict(schema=1,status='PASS',scope='Current declaration/registry/query plus bounded existing-source check',
        image=dict(path=str(native.path),sha256=native.sha256,
            boundary='Offline partial metadata snapshot, not initialized actor state'),
        identity=identity,registration=registry,verified_instructions=checks,native_function_parts=parts,
        method_declarations=dict(count=count,table_rva='0238EBE0',stride=16,
            sha256=sha(native.image[0x238ebe0:0x238ebe0+count*16]),
            default_callbacks='All 14 declaration callbacks are zero; no default false implementation is established'),
        actual_query=dict(function='C50EB0',enumerator='0DD3E0',interface_schema='80802DC4',
            bool_wrapper='29CB80',data_arg='resolved pair.data',name_arg='pointer to copied 32-bit configured name',
            callback_address='pair.metadata + relative(pair.metadata+18) +48',
            ordinal_assignment_verified=False,
            source_condition=dict(path=str(condition_path),sha256=sha(condition),raw_offset=0x90c,
                configured_name_hash=f'{name:08X}',mode=mode,
                source_meaning='Configured named predicate; no plaintext state name inferred from hash',
                ordinary_mode='mode0 returns true on a provider whose bool(name) is true, without the secondary handle condition')),
        existing_provider_search=dict(folder=str(SOURCE),files=source_rows,classes=classes,accessors=accessors,
            exact_provider_hits=matches,
            boundary='Only already-exported 252 owned source files; not global package or actor provider absence'),
        remaining_unknowns=['Actual actor provider/accessor selected by 0DD3E0 at runtime.',
            'Strict source-owned provider row -> implementation callback for this bool query.',
            'Plaintext state name; named bool predicate identity is preserved as original hash71801682.'],
        audit_tool=dict(path=str(_project_path(Path(__file__))),sha256=sha(_project_path(Path(__file__)).read_bytes())))


if __name__ == '__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--output',type=Path,default=OUT/'receipt.json')
    args=parser.parse_args();result=audit(args.output.parent)
    args.output.parent.mkdir(parents=True,exist_ok=True)
    args.output.write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(status=result['status'],instructions=len(result['verified_instructions']),
        methods=len(result['registration']['methods']),exact_provider_hits=0,
        output=str(args.output),sha256=sha(args.output.read_bytes()))))
