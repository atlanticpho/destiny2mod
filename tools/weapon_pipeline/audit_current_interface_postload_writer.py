"""Execute the current getter postload writer against unchanged owned rows.

The original lookup, validity checks, row loop and phase wrapper all run.  Only
resource-cache allocation, salt and residency are explicit scratch fixtures;
callbacks and signatures come from the frozen current native method tables.
No callback, game API, actor factory or operating-system function is executed.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import struct

from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE, UC_HOOK_MEM_WRITE
import unicorn.x86_const as xr

from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from source_named_fields import decode_interface_accessor

OUT = _project_path(Path('build/weapon-interface-20261008/postload-writer'))
SOURCES = {
    '80CEBB71': _project_path(Path('build/sword-acceptance-20261008/current-provider/raw/80CEBB71.bin')),
    '80CEB644': _project_path(Path('build/heritage-segmented-20261008/current-consumer/target/raw/80CEB644.bin')),
    '80CEBBFD': _project_path(Path('build/sword-acceptance-20261008/owned-input-getters/raw/80CEBBFD.bin')),
}
BLOCKS = [(0x6D30BC, 0x6D82B9), (0x93F78C, 0x9414D3), (0xFA4421, 0xFA6168)]


def sha(data):
    return hashlib.sha256(data).hexdigest()


def source_rows(native, schemas, groups):
    def registry(schema):
        identities = schemas.schema(schema)['native_identities']
        candidates = [g for g in groups if any(g['descriptor'] == i['descriptor'] for i in identities)]
        if len(candidates) != 1:
            raise ValueError('Ambiguous or missing native method registry: '+schema)
        return candidates[0]
    owners = {}
    result = []
    for tag, path in SOURCES.items():
        data = path.read_bytes()
        meta = json.loads(path.with_suffix('.json').read_text(encoding='utf-8-sig'))
        assert sha(data) == meta['sha256'].lower(), path
        decoded = decode_interface_accessor(data)
        interface = registry(decoded['instance_interface'])
        assert len(interface['methods']) == len(decoded['entries'])
        rows = []
        for ordinal, row in enumerate(decoded['entries']):
            owner = owners.setdefault(row['owner_schema'], registry(row['owner_schema']))
            actual = owner['methods'][row['selector']]
            declaration = interface['methods'][ordinal]
            assert actual['signature'] == declaration['signature'], (tag, ordinal)
            assert int(actual['callback'], 16), (tag, ordinal)
            rows.append(dict(row=ordinal, offset=row['offset'], owner=row['owner_schema'],
                selector=row['selector'], callback=actual['callback'], method_entry_rva=actual['entry_rva'],
                owner_registry_record=owner['registry_record'], owner_method_table=owner['table'],
                signature=actual['signature'], interface_signature=declaration['signature'],
                native_flags=actual['raw_flags'], interface_flags=declaration['raw_flags'],
                signature_equal=True))
        assert struct.unpack_from('<q', data, 0x18)[0] == 0x18
        assert all(row['offset'] == 0x40 + i*24 for i, row in enumerate(rows))
        result.append(dict(tag=tag, path=str(path), sha256=sha(data), bytes=len(data),
            definition_interface=decoded['definition_interface'], instance_interface=decoded['instance_interface'],
            interface_method_table=interface['table'], rows=rows, data=data))
    return result, owners


class WriterFixture:
    """Minimum decoded cache ABI; allocations are fixtures, not live handles."""
    HEAP = 0x70000000
    STACK = 0x73000000

    def __init__(self, native, owners):
        self.native = native
        self.u = Uc(UC_ARCH_X86, UC_MODE_64)
        self.u.mem_map(BASE, (len(native.image)+4095)&~4095)
        self.u.mem_write(BASE, native.image)
        self.u.mem_map(self.HEAP, 0x2000000)
        self.u.mem_map(self.STACK, 0x20000)
        self.cursor = self.HEAP
        cache = self.alloc(0x40)
        self.tables = self.alloc(0x4000*0x40)
        self.pack(cache, '<Q', self.tables)
        self.pack(cache+0x10, '<I', 0x40)
        self.pack(BASE+0x3019600, '<Q', cache)
        self.raw = self.alloc(0x1000)
        self.status = self.alloc(0x20)
        self.copy = self.alloc(0x20)
        self.single_source = self.alloc(0x20)
        self.table(9, self.raw, 0x1000)
        self.source_handle = 9 << 13
        self.owner_ordinals = {owner: i for i, owner in enumerate(sorted(owners))}
        native_records = self.alloc(max(1, len(owners))*0x10)
        native_flags = self.alloc(max(1, len(owners))*0x10)
        metadata_records = self.alloc(max(1, len(owners))*0x10)
        self.table(0, native_records, 0x10)
        self.table(8, metadata_records, 0x10)
        self.pack(BASE+0x27DBB48, '<Q', native_flags)
        self.pack(BASE+0x27DBB5C, '<I', 0)
        self.pack(BASE+0x27DBB60, '<I', 0x10)
        self.pack(BASE+0x27DBB64, '<I', 0)
        self.pack(BASE+0x27DBB74, '<Q', 0)
        source_banks = {}
        for bank in range(0x400, 0x406):
            records = self.alloc(8192*0x40)
            descriptor = self.alloc(0x40)
            self.pack(descriptor+0x34, '<I', bank)
            self.table(bank, records, 0x40, descriptor)
            book = self.alloc(0x20)
            header = self.alloc(0x20)
            bitmap = self.alloc(8192//8)
            self.pack(book+8, '<Q', header)
            self.pack(header+8, '<I', 8192)
            self.pack(header+0x10, '<Q', bitmap)
            pool = BASE+0x2AB08D0+(bank-0x400)*0xA0
            self.u.mem_write(pool, bytes(0xA0))
            self.pack(pool, '<Q', book)
            self.pack(pool+0x34, '<I', bank)
            source_banks[bank] = (records, bitmap)
        for owner, registry in owners.items():
            value = int(owner, 16)
            bank, entry = (value >> 13) & 0x3FFF, value & 0x1FFF
            records, bitmap = source_banks[bank]
            ordinal = self.owner_ordinals[owner]
            self.pack(records+entry*0x40+0x14, '<I', (8 << 13) | ordinal)
            self.pack(metadata_records+ordinal*0x10+4, '<H', ordinal)
            self.pack(native_records+ordinal*0x10, '<Q', int(registry['table'], 16))
            at = bitmap+(entry >> 5)*4
            word = struct.unpack('<I', self.u.mem_read(at, 4))[0]
            self.pack(at, '<I', word | (1 << (entry & 31)))
        self.allowed = []
        for rva in (0x160D2C0, 0x1418B10, 0x5243A0, 0x10F1610, 0x1AAD4A0, 0x1AAD550):
            entry = native.entry(rva)
            self.allowed.extend((BASE+a, BASE+b) for a, b, _ in native.groups[native.owners[entry[0]]])
        self.allowed += [(BASE+0x143FF00, BASE+0x143FF90),
                         (BASE+0x293290, BASE+0x2932D0),
                         (BASE+0x2932D0, BASE+0x293310)]
        self.stop = self.STACK+0x100

    def alloc(self, length):
        address = self.cursor
        self.cursor = (self.cursor+length+15)&~15
        assert self.cursor <= self.HEAP+0x2000000
        return address

    def pack(self, address, fmt, *values):
        self.u.mem_write(address, struct.pack(fmt, *values))

    def table(self, bank, records, stride, descriptor=0):
        at = self.tables+bank*0x40
        self.pack(at+8, '<Q', records)
        self.pack(at+0x10, '<Q', descriptor)
        self.pack(at+0x30, '<II', stride, 0)

    def run(self, rva, rcx, rdx, r8=0, permitted=()):
        sp = self.STACK+0x1F008
        self.pack(sp, '<Q', self.stop)
        for reg in (xr.UC_X86_REG_RAX, xr.UC_X86_REG_RBX, xr.UC_X86_REG_RBP,
                    xr.UC_X86_REG_RSI, xr.UC_X86_REG_RDI, xr.UC_X86_REG_R9,
                    xr.UC_X86_REG_R10, xr.UC_X86_REG_R11, xr.UC_X86_REG_R14):
            self.u.reg_write(reg, 0)
        self.u.reg_write(xr.UC_X86_REG_RSP, sp)
        self.u.reg_write(xr.UC_X86_REG_RCX, rcx)
        self.u.reg_write(xr.UC_X86_REG_RDX, rdx)
        self.u.reg_write(xr.UC_X86_REG_R8, r8)
        instructions = 0
        visited = set()
        writes = []
        def code(machine, address, size, ignored):
            nonlocal instructions
            if not any(a <= address < b for a, b in self.allowed):
                raise ValueError(f'Unapproved original instruction/callee: {address:#x}')
            instructions += 1
            visited.add(address)
        def write(machine, access, address, size, value, ignored):
            if self.STACK <= address and address+size <= self.STACK+0x20000:
                return
            if not any(a <= address and address+size <= b for a, b in permitted):
                raise ValueError(f'Unexpected original memory write: {address:#x}/{size}')
            writes.append(dict(address=hex(address), bytes=size, value=hex(value)))
        h1 = self.u.hook_add(UC_HOOK_CODE, code)
        h2 = self.u.hook_add(UC_HOOK_MEM_WRITE, write)
        try:
            self.u.emu_start(BASE+rva, self.stop, timeout=3_000_000, count=200000)
            assert self.u.reg_read(xr.UC_X86_REG_RIP) == self.stop, 'Original writer did not return'
        finally:
            self.u.hook_del(h1)
            self.u.hook_del(h2)
        return dict(instructions=instructions, original_callback_executed=False,
            visited_function_entries=[hex(a-BASE) for a, _ in self.allowed if a in visited],
            writes=writes, returned=hex(self.u.reg_read(xr.UC_X86_REG_RAX)))

    def controls(self, item):
        data = item['data']
        rows = item['rows']
        self.u.mem_write(self.raw, data)
        self.pack(self.status, '<Q', 0x1122334455667788)
        allowed = [(self.raw+r['offset']+8, self.raw+r['offset']+24) for r in rows]
        run = self.run(0x160D2C0, self.status, 4, self.source_handle,
            allowed+[(self.status, self.status+8)])
        actual = bytes(self.u.mem_read(self.raw, len(data)))
        expected = bytearray(data)
        for row in rows:
            struct.pack_into('<QQ', expected, row['offset']+8, int(row['callback'],16), 0)
            row['postload_callback'] = hex(struct.unpack_from('<Q', actual, row['offset']+8)[0])
            row['postload_exact'] = row['postload_callback'] == row['callback']
            assert row['postload_exact']
        assert actual == expected, 'Postload modified a source owner/selector or other payload'
        assert bytes(self.u.mem_read(self.status,8)) == bytes(8)
        assert run['returned'] == hex(self.status)
        result = dict(phase4=run, postload_output_sha256=sha(actual), exact_rows=len(rows),
            owner_selector_and_other_payload_unchanged=True, nonphase4=[], single_row_copies=[])
        for phase in (0, 3, 5):
            self.u.mem_write(self.raw, data)
            self.pack(self.status, '<Q', 0x1122334455667788)
            guard = self.run(0x160D2C0, self.status, phase, self.source_handle,
                [(self.status, self.status+8)])
            assert bytes(self.u.mem_read(self.raw,len(data))) == data
            assert bytes(self.u.mem_read(self.status,8)) == bytes(8)
            result['nonphase4'].append(dict(phase=phase, source_unchanged=True, **guard))
        for row in rows:
            rawrow = data[row['offset']:row['offset']+24]
            self.u.mem_write(self.single_source, rawrow)
            self.u.mem_write(self.copy, bytes([0xA5])*24)
            copied = self.run(0x5243A0, self.copy, self.single_source,
                permitted=[(self.copy,self.copy+24)])
            target = bytes(self.u.mem_read(self.copy,24))
            expectedrow = rawrow[:8]+struct.pack('<QQ',int(row['callback'],16),0)
            assert target == expectedrow
            assert bytes(self.u.mem_read(self.single_source,24)) == rawrow
            result['single_row_copies'].append(dict(row=row['row'], callback=row['callback'],
                signature=row['signature'], exact=True, **copied))
        return result


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    native = CurrentNativeIndex()
    schemas = CurrentSchemaIndex(native)
    groups = [entry for start,end in BLOCKS for entry in registrations(native,start,end)]
    sources, owners = source_rows(native, schemas, groups)
    fixture = WriterFixture(native, owners)
    for item in sources:
        item['execution'] = fixture.controls(item)
        del item['data']
    for rva in (0x1418B10,0x10F1610,0x5243A0,0x160D2C0,0x160CED0,
                0x1403A20,0x1AAD4A0,0x1AAD550):
        native.dump(rva, OUT/f'{rva:#x}.asm')
    from capstone import x86 as cx
    checks = []
    for rva, mnemonic, target in ((0x16C5771,'lea',0x27CB450),
                                 (0x16C5778,'mov',0x32BAAE8),
                                 (0x160CF49,'mov',0x27CB450),
                                 (0x160CF65,'lea',0x160D2C0),
                                 (0x160CF7B,'call',0x1403A20)):
        ins = next(native.md.disasm(native.image[rva:rva+15],BASE+rva))
        assert ins.mnemonic == mnemonic
        assert any((op.type == cx.X86_OP_MEM and op.mem.base == cx.X86_REG_RIP and
                    ins.address+ins.size+op.mem.disp == BASE+target) or
                   (op.type == cx.X86_OP_IMM and op.imm == BASE+target) for op in ins.operands)
        checks.append(dict(rva=hex(rva),instruction=ins.mnemonic+' '+ins.op_str,target_rva=hex(target)))
    getter_schema = schemas.schema(0x80809B23)
    assert any(int(i['descriptor'],16) == BASE+0x32BAAD0 for i in getter_schema['native_identities'])
    assert struct.unpack_from('<QQ',native.image,0x27CB450) == (0,0xC0000020)
    receipt = dict(status='PASS', image=dict(path=str(native.path),sha256=native.sha256,
        base=hex(BASE),kind='partial offline bootstrap snapshot, not initialized game'),
        schemas=[schemas.schema(value) for value in (0x80809B23,0x80809B25)],
        original_writer=dict(phase_wrapper_rva='0x160d2c0', required_phase=4,
            row_loop_rva='0x1418b10', method_lookup_rva='0x10f1610',
            callback_load_rva='0x1418b73', callback_write_rva='0x1418b76',
            row_layout='getter+0x28 + qword(getter+0x18) + row*24; owner+0, selector+4, callback+8, reserved+16',
            single_row_copy_rva='0x5243a0', constructor_write_rva='0x5243d9',
            registration_site_rva='0x160cf7b', registration_holder_rva='0x27cb450',
            registration_field_or_index='0x10',
            schema_holder_join='16C5771/16C5778 writes &27CB450 to 80809B23 descriptor+0x18; 160CF49 reads same holder',
            schema_holder_template_qwords=['0x0','0xc0000020'],
            registration_holder_in_frozen_image='0; actual hook-table installation is not executed',
            instruction_checks=checks),
        fixture=dict(cache_global_rva='0x3019600',native_pool_rva='0x27dbb30',
            source_pools_rva='0x2ab08d0', source_banks='0x400..0x405',
            owner_ordinals=fixture.owner_ordinals,
            explicit_adapters=['scratch cache/record allocations','scratch native pool allocation ordinal',
                'zero record adjustment/salt','source residency bitmap for exact actual owners only'],
            original_callees_stubbed=[], callbacks_executed=False,
            unknown_callee_or_nonfixture_write='fail immediately',
            game_world_or_live_actor_constructed=False),
        totals=dict(source_rows=sum(len(i['rows']) for i in sources),
            matching_signatures=sum(len(i['rows']) for i in sources),
            original_postload_writes=sum(i['execution']['exact_rows'] for i in sources),
            original_single_row_copies=sum(len(i['execution']['single_row_copies']) for i in sources),
            phase_guards=sum(len(i['execution']['nonphase4']) for i in sources)),
        sources=sources,
        boundaries=['This proves current original writer and exact owned row->native callback/signature joins.',
            'Minimum cache fixture does not recover game resource loading or actor property-table construction.',
            'This does not identify a Judgment world FX callback/material/emitter; renderer is unchanged.'])
    path = OUT/'receipt.json'
    path.write_text(json.dumps(receipt,indent=2,ensure_ascii=False)+'\n',encoding='utf8')
    print(json.dumps(dict(status=receipt['status'],receipt=str(path),sha256=sha(path.read_bytes()),
        totals=receipt['totals']),ensure_ascii=False))


if __name__ == '__main__':
    main()
