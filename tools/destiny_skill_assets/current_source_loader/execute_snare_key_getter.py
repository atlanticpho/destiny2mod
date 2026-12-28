"""Run current Snare key getters with an explicit source-backed loader model.

This is a conditional offline loader experiment. The three adapted generic
resolver entries are logged individually; their original bodies are NOT run.
No native descriptor class ID, live actor, or game cache is fabricated.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import struct
import sys

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT / x)) for x in ('build/weapon-tools/python', 'tools/weapon_pipeline',
                                      'tools/destiny_skill_assets/latest')]
import unicorn as u
import unicorn.x86_const as ux
import capstone.x86_const as cx
from divinity_current_native_index import CurrentNativeIndex, BASE, registrations
from current_native_schema_index import CurrentSchemaIndex

IMAGE = 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
PINS = {
    IMAGE: '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
    'build/current-snare-action-publisher-20261011/run3/snare_action_publisher_contract.json':
        '0d14070a19962ce98557f24ef920f006d0391481b1936b2543b5cb3d53d4b8dc',
    'build/current-snare-bomb-source-20261011/raw/80C33B64.bin':
        '794ca27fb608b83df621c7983fa94a2dc6b94871203e418522cdcbcb2c090d4c',
    'build/current-snare-bomb-source-20261011/raw/80C30F9F.bin':
        'df87882c3727b1186b1d019ba29eaca0e0b2a76c644b51512fe68b075725389f',
    'build/current-snare-source-initializer-20261011/root_replay/snare_source_initializer_probe.json':
        None,
    'build/current-snare-source-initializer-20261011/root_replay/conditional_aggregate_0.bin': None,
}
FUNCTIONS = (0x660ED0, 0x6648F0, 0x65EEB0, 0x5243A0, 0x1A95440,
             0x666F30, 0x660130, 0x18836A0)
ADAPTERS = (0x96BB80, 0x1AAD4A0, 0x10F1610)
SOURCE, MODIFIER, MODEL, STACK, STOP = (0x200000000, 0x200100000, 0x210000000,
                                     0x220000000, 0x230000000)
MAIN, NESTED, AGGREGATE = 192, 3424, 4320


def digest(b):
    return hashlib.sha256(b).hexdigest()


def need(value, message):
    if not value:
        raise ValueError(message)


def span(a, size, lo, hi):
    return lo <= a < a + size <= hi


class Experiment:
    def __init__(self, native, schemas, raw, modifier, aggregate, method, mode):
        self.n, self.schemas, self.mode = native, schemas, mode
        self.vm = u.Uc(u.UC_ARCH_X86, u.UC_MODE_64)
        self.instructions, self.code_ranges, self.original_ranges = {}, [], []
        self.reads, self.writes, self.adaptations, self.calls = [], [], [], []
        self.visited, self.parts = Counter(), []
        self.finished, self.stop_reason = False, None
        pages = set()
        for fn in FUNCTIONS:
            e = native.entry(fn)
            need(e is not None, 'Missing owned function')
            for a, z, unwind in native.groups[native.owners[e[0]]]:
                self.parts.append(dict(owner=f'{fn:08X}', start=f'{a:08X}', end=f'{z:08X}',
                                       sha256=digest(native.image[a:z])))
                self.code_ranges.append((BASE + a, BASE + z))
                pages.update(range((BASE + a) & ~4095, (BASE + z + 4095) & ~4095, 4096))
                for ins in native.md.disasm(native.image[a:z], BASE + a):
                    self.instructions[ins.address] = ins
                    for op in ins.operands:
                        if op.type == cx.X86_OP_MEM and op.mem.base == cx.X86_REG_RIP:
                            at = ins.address + ins.size + op.mem.disp
                            self.original_ranges.append((at, at + op.size))
                            pages.update(range(at & ~4095, (at + op.size + 4095) & ~4095, 4096))
                            if op.size == 8:
                                pointer = struct.unpack_from('<Q', native.image, at - BASE)[0]
                                if BASE <= pointer <= BASE + len(native.image) - 4:
                                    self.original_ranges.append((pointer, pointer + 4))
                                    pages.add(pointer & ~4095)
        for a in ADAPTERS:
            pages.add((BASE + a) & ~4095)
        for page in sorted(pages):
            self.vm.mem_map(page, 4096)
            self.vm.mem_write(page, native.image[page - BASE:page - BASE + 4096])
            self.vm.mem_protect(page, 4096, u.UC_PROT_READ | u.UC_PROT_EXEC)
        self.raw, self.modifier = raw, modifier
        self.vm.mem_map(SOURCE, 0x10000)
        self.vm.mem_write(SOURCE, raw)
        self.vm.mem_write(SOURCE + AGGREGATE, aggregate)
        # Explicit offline allocator: own source resource is reused as a model
        # handle. Original main+24 is a sentinel, not a discovered live handle.
        self.vm.mem_write(SOURCE + MAIN + 0x24, struct.pack('<I', 0x80C33B64))
        self.vm.mem_map(MODIFIER, 0x10000)
        self.vm.mem_write(MODIFIER, modifier)
        self.vm.mem_protect(MODIFIER, 0x10000, u.UC_PROT_READ)
        self.vm.mem_map(MODEL, 0x100000)
        records, entries, callback = MODEL + 0x1000, MODEL + 0x40000, MODEL + 0x30000
        self.vm.mem_write(MODEL, struct.pack('<Q', records))
        self.vm.mem_write(MODEL + 0x10, struct.pack('<I', 64))
        pool = records + 0x619 * 64
        self.vm.mem_write(pool + 8, struct.pack('<Q', entries))
        self.vm.mem_write(pool + 0x30, struct.pack('<Ii', 32, -1))
        entry = entries + 0x1B64 * 32
        self.vm.mem_write(entry + 8, struct.pack('<Q', entry - SOURCE))
        self.vm.mem_write(callback, struct.pack('<Q', int(method['callback'], 16)))
        self.callback, self.method = callback, method
        # Rebind only the isolated image's resource-pool global to the declared
        # offline allocation. Do not modify any descriptor or frozen file.
        self.vm.mem_write(BASE + 0x3019600, struct.pack('<Q', MODEL))
        self.vm.mem_map(STACK, 0x10000)
        self.vm.mem_map(STOP, 4096, u.UC_PROT_READ | u.UC_PROT_EXEC)
        self.out = MODEL + 0x90000
        self.vm.hook_add(u.UC_HOOK_CODE, self.on_code)
        self.vm.hook_add(u.UC_HOOK_MEM_READ | u.UC_HOOK_MEM_WRITE, self.on_memory)

    def ancestry(self, tag):
        result = []
        while tag in self.schemas.rows and tag not in result:
            result.append(tag)
            tag = int(self.schemas.rows[tag]['header_type'], 16)
        return result

    def adapted_return(self, value):
        rsp = self.vm.reg_read(ux.UC_X86_REG_RSP)
        ret = struct.unpack('<Q', bytes(self.vm.mem_read(rsp, 8)))[0]
        self.vm.reg_write(ux.UC_X86_REG_RAX, value)
        self.vm.reg_write(ux.UC_X86_REG_RSP, rsp + 8)
        self.vm.reg_write(ux.UC_X86_REG_RIP, ret)

    def on_code(self, vm, address, size, unused):
        rva = address - BASE
        if address == STOP or (self.mode == 'modifier_case' and rva == 0x18837D9):
            self.finished = True
            vm.emu_stop()
            return
        if rva in ADAPTERS:
            rcx, rdx, r8 = [vm.reg_read(x) for x in
                           (ux.UC_X86_REG_RCX, ux.UC_X86_REG_RDX, ux.UC_X86_REG_R8)]
            item = dict(original_function=f'{rva:08X}', original_callee_executed=False,
                        RCX=f'{rcx:X}', RDX=f'{rdx:X}', R8=f'{r8:X}')
            if rva == 0x1AAD4A0:
                need(rcx == 0x808034B1, 'Unconfigured class-valid request')
                item.update(model='strict current registered owner lookup', owner='808034B1',
                            descriptor=self.method['descriptor'], signature=self.method['signature'], result=1)
                result = 1
            elif rva == 0x10F1610:
                owner, selector = struct.unpack('<II', bytes(vm.mem_read(rcx, 8)))
                need((owner, selector) == (0x808034B1, 12), 'Unconfigured method-record request')
                item.update(model='strict current registered owner/selector/signature lookup',
                            owner=f'{owner:08X}', selector=selector, signature=self.method['signature'],
                            callback=self.method['callback'], record=f'{self.callback:X}')
                result = self.callback
            else:
                ref = bytes(vm.mem_read(rcx, 16))
                handle, tag, offset = struct.unpack('<IIQ', ref)
                need((handle, tag, offset) == (0x80C33B64, 0x8080365B, 12432),
                     'Unconfigured active-override reference')
                expected = self.schemas.schema('8080365E')
                need(expected['native_identities'][0]['descriptor'] == '0x143eb7ef0',
                     'Expected override type changed')
                ancestry = self.ancestry(tag)
                need(0x8080365E not in ancestry, 'Unexpected override source ancestry')
                item.update(model='current source schema ancestry rejection, not native type acceptance',
                            ref_hex=ref.hex(), expected_source_schema='8080365E',
                            expected_descriptor='143EB7EF0', descriptor_word_stays_zero=True,
                            ancestry=[f'{x:08X}' for x in ancestry], result=0)
                result = 0
            self.adaptations.append(item)
            self.adapted_return(result)
            return
        need(address in self.instructions and size == self.instructions[address].size,
             f'Unknown executed instruction {address:X}')
        ins = self.instructions[address]
        self.visited[f'{rva:08X}'] += 1
        if ins.mnemonic == 'call':
            self.calls.append(dict(rva=f'{rva:08X}', instruction=ins.op_str))

    def on_memory(self, vm, access, address, size, value, unused):
        write = access == u.UC_MEM_WRITE
        stack = span(address, size, STACK, STACK + 0x10000)
        source = span(address, size, SOURCE, SOURCE + len(self.raw))
        modifier = span(address, size, MODIFIER, MODIFIER + len(self.modifier))
        model = span(address, size, MODEL, MODEL + 0x100000)
        original = any(span(address, size, a, z) for a, z in self.original_ranges)
        allowed_source_write = (span(address, size, SOURCE + AGGREGATE, SOURCE + AGGREGATE + 496))
        need(stack or model or (not write and (source or modifier or original)) or
             (write and allowed_source_write), f'Unadmitted memory {address:X}+{size}')
        if not stack:
            row = dict(rva=f'{vm.reg_read(ux.UC_X86_REG_RIP)-BASE:08X}',
                       address=f'{address:X}', size=size)
            if not write:
                row['raw_hex'] = bytes(vm.mem_read(address, size)).hex()
            (self.writes if write else self.reads).append(row)

    def call(self, rva, rcx, rdx):
        self.finished = False
        rsp = STACK + 0x8000 - 8
        self.vm.mem_write(rsp, struct.pack('<Q', STOP))
        self.vm.reg_write(ux.UC_X86_REG_RSP, rsp)
        self.vm.reg_write(ux.UC_X86_REG_RCX, rcx)
        self.vm.reg_write(ux.UC_X86_REG_RDX, rdx)
        self.vm.emu_start(BASE + rva, STOP + 1, count=4000)
        need(self.finished, 'Original run did not return within bound')

    def report(self):
        return dict(mode=self.mode, original_instruction_count=sum(self.visited.values()),
                    original_instruction_counts=dict(self.visited), original_calls=self.calls,
                    adapted_calls=self.adaptations, nonstack_reads=self.reads,
                    nonstack_writes=self.writes, output_hex=bytes(self.vm.mem_read(self.out, 4)).hex(),
                    returned_key=f'{struct.unpack("<I", bytes(self.vm.mem_read(self.out,4)))[0]:08X}',
                    original_parts=self.parts, finished=self.finished)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    out = args.out.resolve()
    need(not out.exists(), 'Refuse existing output')
    inputs, data = {}, {}
    for path, expected in PINS.items():
        raw = (_project_path(ROOT / path)).read_bytes()
        value = digest(raw)
        need(expected is None or expected == value, 'Input SHA mismatch: ' + path)
        inputs[path] = dict(bytes=len(raw), sha256=value)
        data[path] = raw
    native = CurrentNativeIndex(_project_path(ROOT / IMAGE), expected_sha=PINS[IMAGE])
    schemas = CurrentSchemaIndex(native)
    publisher = json.loads(data[list(PINS)[1]])
    mainreg = [x for x in registrations(native, 0x6D30BC, 0x6D82B9)
               if x['descriptor'] == '0x143ebb610']
    need(len(mainreg) == 1, 'Main current registry not unique')
    method = dict(mainreg[0]['methods'][12], descriptor=mainreg[0]['descriptor'])
    need(method['callback'] == '0x140666f30' and method['signature'] == '2E060467',
         'Embedded selector callback differs')
    raw, modifier, aggregate = data[list(PINS)[2]], data[list(PINS)[3]], data[list(PINS)[5]]
    need(struct.unpack_from('<IIIIQ', raw, NESTED + 0x20) ==
         (0x808034B1,12,0x80C33B64,0x808034B1,192), 'Embedded method ref differs')
    need(len(aggregate) == 496, 'Initializer aggregate size changed')
    initializer = json.loads(data[list(PINS)[4]])
    need(initializer['artifacts'][0]['sha256'] == digest(aggregate), 'Initializer output not pinned by receipt')
    need(struct.unpack_from('<II', aggregate,0) == (0x811C9DC5,)*2,
         'Original cold initializer pair changed')
    need(struct.unpack_from('<II', modifier,10272+0x10) == (0xFC3FDB00,)*2,
         'Actual named modifier pair differs')
    need(struct.unpack_from('<I',raw,NESTED+0x270)[0] == 0xFFFFFFFF,
         'Serialized protected receiver sentinel differs')
    # Verify the exact 367D branch source identity without assigning its native
    # descriptor a serialized class ID. Only its already-typed body is run.
    ins = next(native.md.disasm(native.image[0x18837A9:0x18837B0],BASE+0x18837A9))
    global_address = ins.address + ins.size + ins.operands[1].mem.disp
    descriptor = struct.unpack_from('<Q',native.image,global_address-BASE)[0]
    need(schemas.schema('8080367D')['native_identities'][0]['descriptor'] == hex(descriptor),
         '367D typed branch identity mismatch')
    results = []
    for use_modifier in (False, True):
        ex = Experiment(native, schemas, raw, modifier, aggregate, method,
                        'conditional_367D_applied' if use_modifier else 'initializer_only')
        ex.call(0x660130, SOURCE+NESTED, SOURCE+AGGREGATE)
        binding = bytes(ex.vm.mem_read(SOURCE+AGGREGATE+0x180,16))
        need(struct.unpack('<IIQ',binding) == (0x80C33B64,0x8080365B,12432),
             'Original default-ref binding differs')
        if use_modifier:
            ex.mode = 'modifier_case'
            ex.vm.reg_write(ux.UC_X86_REG_RBX,SOURCE+AGGREGATE)
            ex.vm.reg_write(ux.UC_X86_REG_R11,MODIFIER+10272)
            ex.finished = False
            ex.vm.emu_start(BASE+0x18837B5,BASE+0x18837DA,count=32)
            need(ex.finished, 'Typed modifier body did not reach known branch end')
            need(bytes(ex.vm.mem_read(SOURCE+AGGREGATE,8)) == modifier[10288:10296],
                 'Original modifier writes differ from source pair')
            ex.mode = 'conditional_367D_applied'
        ex.call(0x660ED0,SOURCE+NESTED,ex.out)
        row = ex.report()
        expected = 0xFC3FDB00 if use_modifier else 0x811C9DC5
        need(int(row['returned_key'],16) == expected, 'Original getter result differs')
        need('01A954B4' in row['original_instruction_counts'] and
             '00666FAB' in row['original_instruction_counts'], 'Embedded native callback was not run')
        row.update(original_660130_default_binding_hex=binding.hex(),
                   actual_367D_dispatch_or_guard_executed=False,
                   actual_367D_typed_write_body_executed=use_modifier,
                   active_override_adapter_rejected=True,
                   source_blob_model_edits=[dict(offset=MAIN+0x24, before=raw[MAIN+0x24:MAIN+0x28].hex(),
                                                after='643bc380', reason='explicit offline allocator self-handle')],
                   native_descriptor_words_modified=False,
                   source365C_default_getter_full_dispatch_executed=False)
        results.append(row)
    # Both possible returns in the source365C branch select +30 because +34 is
    # the original basis key. Execute these bounded original return blocks;
    # no unknown owner/accessor condition is invented to reach either block.
    fallback = []
    for entry in (0x661115,0x66111F):
        ex = Experiment(native,schemas,raw,modifier,aggregate,method,'conditional_default_return_block')
        rsp = STACK+0x8000-8-0x68
        ex.vm.mem_write(rsp+0x68,struct.pack('<Q',STOP))
        ex.vm.reg_write(ux.UC_X86_REG_RSP,rsp)
        ex.vm.reg_write(ux.UC_X86_REG_RSI,SOURCE+21344)
        ex.vm.reg_write(ux.UC_X86_REG_RDI,ex.out)
        ex.vm.emu_start(BASE+entry,STOP+1,count=40)
        need(ex.finished,'Default return block did not finish')
        row=ex.report()
        need(row['returned_key']=='A561CF51','Default return pair invariant differs')
        row.update(entry_rva=f'{entry:08X}', branch_entry_is_explicit_condition=True,
                   type_guard_and_owner_condition_executed=False)
        fallback.append(row)
    out.mkdir(parents=True,exist_ok=False)
    result = dict(status='PASS_conditional_current_Snare_source_key_getter_with_explicit_resolver_model',
                  tool=dict(path=str(_project_path(Path(__file__)).resolve()),sha256=digest(_project_path(Path(__file__)).read_bytes())),
                  inputs=inputs, named_source=dict(skill='Snare Bomb',inventory_hash=1139822081,
                     item='80DE108E',wrapper='80C30FA1',main='80C33B64',nested364D_offset=NESTED),
                  registry_method=method, runs=results, default_return_block_checks=fallback,
                  adapter_contract=dict(original_bodies_not_executed=[f'{x:08X}' for x in ADAPTERS],
                     synthetic_pool_global='3019600', synthetic_addresses_are_not_live=True,
                     source_handle_reuses_resource_hash='80C33B64', class_ID_rewritten=False,
                     method_record_copied_from_current_strict_registration=True),
                  typed_modifier_body=dict(source='80C30F9F',payload=10272,type='8080367D',
                     original_guard_rva='018837A9',global_rva=f'{global_address-BASE:08X}',
                     descriptor=f'{descriptor:X}',body_start='018837B5',body_stop='018837D9',
                     original_type_guard_executed=False,actual_application_order_verified=False),
                  protected_receiver_input=dict(nested_plus_hex='270',source_offset=NESTED+0x270,
                     raw32_hex=raw[NESTED+0x270:NESTED+0x290].hex(),
                     first_u32='FFFFFFFF',initializer_writer_verified=False,
                     cannot_substitute_serialized_sentinel_for_materialized_owner=True),
                  boundaries=dict(conditional_original_getter_instructions_executed=True,
                     no_stub_complete_native_execution=False, original_type_guards_verified=False,
                     live_skill_selection=False, actual_actor_lookup_publication=False,
                     view_FP_TP_verified=False, release_event_semantics_verified=False,
                     clock_units_verified=False,cancel_semantics_verified=False,
                     MOD_or_runtime_assets_modified=False),
                  next_input='Materialize the actual main/nested owner reference and modifier order using original postload/initializer; the source getter output is now checked independently of that live selection. Default365C owner guard remains unexecuted.')
    dest=out/'snare_key_getter_execution.json'
    encoded=(json.dumps(result,indent=2)+'\n').encode('utf8')
    dest.write_bytes(encoded)
    print(json.dumps(dict(status='PASS',report=str(dest),sha256=digest(encoded),
                          keys=[x['returned_key'] for x in results],
                          default_key=fallback[0]['returned_key'],live_skill_release=False)))


if __name__ == '__main__':
    main()
