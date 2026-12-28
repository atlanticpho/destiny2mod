"""Execute exact current time helpers and guarded Snare marker1 windows.

rate1 is an explicit numerical fixture, not an observed game rate. No physical
unit is assigned to673200 or30. Missing markers skip original threshold writes.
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
sys.path[:0] = [str(_project_path(ROOT / p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline')]
import capstone.x86_const as cx
import unicorn as u
import unicorn.x86_const as ux
from divinity_current_native_index import CurrentNativeIndex, BASE, registrations

IMAGE = 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
PINS = {
    IMAGE: '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
    'build/current-snare-kind28-event-20261011/run1/snare_kind28_event_contract.json':
        'da276b1a448f57b95007a70615c9542fcee654a96625a36104bddd9be201c58e',
    'build/current-marksman-context-clock-writer-20261011/run1/context_clock_writer_contract.json':
        'a75852105ca93221966baf2a82c54ed3cbd570cb98fdb241c3c6de5c97d8c8b2',
    'build/current-snare-time-conversion-20261011/inspect1/conversion_inspection.json':
        '5e983a9a8d6ae035f251055525122c73bd895ff81447e80942c0164ce0e9569a',
    'build/current-snare-time-conversion-20261011/inspect1/010D22E0.asm':
        '2152633c48d80f5541df7d44c2619e76de4d74d2d6d7dcee07726cb888d90a98',
    'art/abilities/d2_skills_245048_20261010/raw/80A8A80A.bin':
        'ac03900fe302ecb6cdaf09374b08adf8cba466b7176cde1ebef3fb142481bcee',
    'art/abilities/d2_skills_245048_20261010/raw/80A8A8D8.bin':
        'd195b37f48cb8aece2b47b4794fc06d149161a864244dc9d46922ea43569a05a',
}
LEAVES = {0x10D2220: 0x10D2257, 0x10D22E0: 0x10D2323,
          0x6DAB60: 0x6DAB69, 0x6DAB70: 0x6DAB7B}
WINDOWS = ((0x17BCD37, 0x17BCD3F), (0x17BCD5F, 0x17BCD83), (0x17BCDB8, 0x17BCDD5))
DATA, STACK, STOP = 0x200000000, 0x210000000, 0x220000000


def sha(raw):
    return hashlib.sha256(raw).hexdigest()


def need(ok, message):
    if not ok:
        raise ValueError(message)


def within(a, size, begin, end):
    return begin <= a < a + size <= end


def f32(raw):
    return struct.unpack('<f', raw)[0]


class Experiment:
    def __init__(self, native):
        self.n, self.vm = native, u.Uc(u.UC_ARCH_X86, u.UC_MODE_64)
        self.instructions, self.known, self.reads, self.writes = {}, [], [], []
        self.visited, self.stopped = Counter(), False
        pages, self.references = set(), []
        for begin, end in list(LEAVES.items()) + list(WINDOWS):
            code = list(native.md.disasm(native.image[begin:end], BASE + begin))
            need(code[-1].address + code[-1].size == BASE + end, 'Unclosed exact native window')
            for ins in code:
                self.instructions[ins.address] = ins
                for op in ins.operands:
                    if op.type == cx.X86_OP_MEM and op.mem.base == cx.X86_REG_RIP:
                        address = ins.address + ins.size + op.mem.disp
                        self.references.append(dict(instruction=f'{ins.address-BASE:08X}',
                                                    target=f'{address-BASE:08X}', size=op.size,
                                                    raw_hex=native.image[address-BASE:address-BASE+op.size].hex()))
                        self.known.append((address, address + op.size))
                        pages.add(address & ~4095)
            pages.update(range((BASE + begin) & ~4095, (BASE + end + 4095) & ~4095, 4096))
        for page in pages:
            self.vm.mem_map(page, 4096, u.UC_PROT_ALL)
            self.vm.mem_write(page, native.image[page-BASE:page-BASE+4096])
            self.vm.mem_protect(page, 4096, u.UC_PROT_READ | u.UC_PROT_EXEC)
        self.vm.mem_map(DATA, 4096)
        self.vm.mem_map(STACK, 0x10000)
        self.vm.mem_map(STOP, 4096)
        self.vm.hook_add(u.UC_HOOK_CODE, self.on_code)
        self.vm.hook_add(u.UC_HOOK_MEM_READ | u.UC_HOOK_MEM_WRITE, self.on_memory)

    def initialize(self, at, raw):
        self.vm.mem_write(at, raw)
        self.known.append((at, at + len(raw)))

    def on_code(self, vm, at, size, unused):
        if at == self.stop_at:
            self.stopped = True
            vm.emu_stop()
            return
        need(at in self.instructions and self.instructions[at].size == size,
             f'Unknown original instruction {at:X}')
        self.visited[f'{at-BASE:08X}'] += 1

    def on_memory(self, vm, access, at, size, value, unused):
        write = access == u.UC_MEM_WRITE
        writable = within(at, size, STACK, STACK+0x10000) or within(at, size, DATA, DATA+4096)
        known = any(within(at, size, begin, end) for begin, end in self.known)
        need((write and writable) or (not write and known), f'Unknown native data {at:X}+{size}')
        row = dict(rva=f'{vm.reg_read(ux.UC_X86_REG_RIP)-BASE:08X}', address=f'{at:X}', bytes=size)
        if write:
            self.known.append((at, at+size))
            row['value_hex'] = f'{value & ((1 << (size*8))-1):0{size*2}X}'
        else:
            row['raw_hex'] = bytes(vm.mem_read(at, size)).hex()
        (self.writes if write else self.reads).append(row)

    def run(self, entry, stop=None):
        self.stop_at, self.stopped = (BASE + stop if stop else STOP), False
        before = sum(self.visited.values())
        if stop is None:
            self.vm.reg_write(ux.UC_X86_REG_RSP, STACK+0x8000-8)
            self.initialize(STACK+0x8000-8, struct.pack('<Q', STOP))
        self.vm.emu_start(BASE + entry, self.stop_at+1, count=128)
        need(self.stopped, 'Original helper/window did not stop within bound')
        return sum(self.visited.values()) - before

    def marker_window(self, frame):
        # This is the caller-local stack layout, not a constructed full kind28.
        rsp = STACK+0x8000
        self.vm.reg_write(ux.UC_X86_REG_RSP, rsp)
        self.vm.reg_write(ux.UC_X86_REG_R15, DATA)
        self.vm.reg_write(ux.UC_X86_REG_RSI, 0x7F)
        self.vm.reg_write(ux.UC_X86_REG_XMM6, int.from_bytes(struct.pack('<f', 1.0)+bytes(12), 'little'))
        self.vm.reg_write(ux.UC_X86_REG_XMM8, 0x11111111)
        self.initialize(rsp+0x64, struct.pack('<i', frame))
        self.initialize(DATA+0x298, bytes.fromhex('a5a5a5a5a5a5a5a5'))
        counts = [self.run(0x17BCD37, 0x17BCD3F), self.run(0x17BCD5F, 0x17BCD83)]
        scalar_bits = self.vm.reg_read(ux.UC_X86_REG_XMM8) & 0xFFFFFFFF
        flag = self.vm.reg_read(ux.UC_X86_REG_RSI) & 0xFF
        writes_before = len(self.writes)
        counts.append(self.run(0x17BCDB8, 0x17BCDD5))
        raw = bytes(self.vm.mem_read(DATA+0x298, 8))
        return dict(marker1_frame=frame, explicit_rate_fixture=1.0,
                    scalar_raw4_hex=struct.pack('<I', scalar_bits).hex(),
                    scalar_f32=f32(struct.pack('<I', scalar_bits)), exists_flag_SIL=flag,
                    threshold_state298_raw8_hex=raw.hex(),
                    threshold_uint64=struct.unpack('<Q', raw)[0] if flag else None,
                    original_instruction_counts=counts,
                    original_helper_called=any(x['rva']=='010D231C' for x in self.writes[writes_before:]),
                    original_threshold_written=any(x['address']==f'{DATA+0x298:X}' for x in self.writes[writes_before:]))

    def inverse_and_delta(self, encoded):
        self.initialize(DATA+0x48, struct.pack('<Q', encoded))
        self.vm.reg_write(ux.UC_X86_REG_RCX, DATA)
        inverse_count = self.run(0x6DAB60)
        inverse_bits = self.vm.reg_read(ux.UC_X86_REG_XMM0) & 0xFFFFFFFF
        self.vm.reg_write(ux.UC_X86_REG_RCX, DATA)
        self.vm.reg_write(ux.UC_X86_REG_RDX, DATA+0x100)
        copy_count = self.run(0x6DAB70)
        copied = struct.unpack('<Q', bytes(self.vm.mem_read(DATA+0x100, 8)))[0]
        need(copied == encoded, 'Original raw delta getter changed qword')
        return dict(encoded_qword_fixture=encoded, inverse_raw4_hex=struct.pack('<I', inverse_bits).hex(),
                    inverse_f32=f32(struct.pack('<I', inverse_bits)), raw_delta_copy=copied,
                    original_instruction_counts=[inverse_count, copy_count])

    def helper_negative(self, value):
        self.vm.reg_write(ux.UC_X86_REG_RCX, DATA+0x180)
        self.vm.reg_write(ux.UC_X86_REG_XMM1, int.from_bytes(struct.pack('<f', value)+bytes(12), 'little'))
        count = self.run(0x10D22E0)
        output = struct.unpack('<Q', bytes(self.vm.mem_read(DATA+0x180, 8)))[0]
        need(output == 0, 'Original helper negative clamp differs')
        return dict(explicit_scalar_fixture=value, original_helper_output=output,
                    original_instruction_count=count, actual_missing_marker_path=False)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    out = parser.parse_args().out.resolve()
    need(not out.exists(), 'Refuse existing output')
    data = {}
    for path, expected in PINS.items():
        data[path] = (_project_path(ROOT/path)).read_bytes()
        need(sha(data[path]) == expected, 'Frozen evidence differs: '+path)
    n = CurrentNativeIndex(_project_path(ROOT/IMAGE), PINS[IMAGE])
    old = json.loads(data['build/current-snare-kind28-event-20261011/run1/snare_kind28_event_contract.json'])
    source_frames = []
    for clip in old['original_marker_queries']:
        item, = [row for row in clip['queries'] if row['marker']==1]
        need(item['source_frames'] == [item['original_return_frame']], 'Source marker fixture differs')
        source_frames.append(dict(hash=clip['hash'], sha256=clip['sha256'], marker=1,
                                  frame=item['original_return_frame'], actual_selected_clip=False))
    need([x['frame'] for x in source_frames] == [5,8], 'Expected current source marker frames differ')
    receiver_registry, = [r for r in registrations(n, 0x6D30BC, 0x6D82B9)
                           if r['descriptor']=='0x143eb8170']
    receiver_method = receiver_registry['methods'][4]
    need(receiver_method['callback']=='0x140660c00' and receiver_method['signature']=='28CC0BD4',
         'Actual364D scheduler method identity differs')
    receiver_row = int(receiver_method['entry_rva'], 16)
    manager_row = 0x234F190
    need(struct.unpack_from('<QI', n.image, manager_row)==(BASE+0xBA93F0, 0x28CC0BD4),
         'Existing actual653A dispatcher registry row differs')
    need(struct.unpack_from('<QI', n.image, receiver_row)==(BASE+0x660C00, 0x28CC0BD4),
         'Actual364D scheduler registry row bytes differ')
    same_signature = dict(signature='28CC0BD4',
                          receiver_owner_descriptor='143EB8170', receiver_owner_schema='8080364D',
                          receiver_method=receiver_method,
                          receiver_row_rva=f'{receiver_row:08X}',
                          receiver_row_raw16_hex=n.image[receiver_row:receiver_row+16].hex(),
                          dispatcher_owner_schema='8080653A', dispatcher_method=5,
                          dispatcher_callback='00BA93F0', dispatcher_row_rva=f'{manager_row:08X}',
                          dispatcher_row_raw16_hex=n.image[manager_row:manager_row+16].hex(),
                          meaning='Same exact registered ABI signature, not proof of the same inputrecord instance or physical unit.',
                          same_actual_inputrecord_verified=False)
    vm = Experiment(n)
    need(n.image[0x21DDF04:0x21DDF08].hex() == '005b2449', 'Actual conversion constant differs')
    present = [vm.marker_window(x['frame']) for x in source_frames]
    need([x['threshold_uint64'] for x in present] == [112200,179520], 'Actual marker fixture arithmetic differs')
    need(all(x['original_helper_called'] and x['original_threshold_written'] for x in present),
         'Present marker must call original helper and write threshold')
    missing = vm.marker_window(-1)
    need(missing['exists_flag_SIL']==0 and not missing['original_helper_called'] and
         not missing['original_threshold_written'] and
         missing['threshold_state298_raw8_hex']=='a5a5a5a5a5a5a5a5',
         'Missing marker failed to skip original conversion/write')
    paired = [vm.inverse_and_delta(x['threshold_uint64']) for x in present]
    high = vm.inverse_and_delta(1 << 63)
    negatives = [vm.helper_negative(-1.0), vm.helper_negative(-1.0/30.0)]
    owner = n.groups[n.owners[n.entry(0x17BC050)[0]]]
    guards = [dict(rva=f'{i.address-BASE:08X}', raw_hex=i.bytes.hex(),
                   instruction=i.mnemonic+' '+i.op_str)
              for a,z,_ in owner for i in n.md.disasm(n.image[a:z],BASE+a)
              if 0x17BCD37 <= i.address-BASE < 0x17BCDF3]
    out.mkdir(parents=True)
    functions = []
    for begin,end in list(LEAVES.items())+list(WINDOWS):
        path=out/f'{begin:08X}.asm'
        ins=list(n.md.disasm(n.image[begin:end],BASE+begin))
        path.write_text('\n'.join(f'{i.address-BASE:08X}: {i.bytes.hex()} {i.mnemonic} {i.op_str}' for i in ins)+'\n')
        functions.append(dict(start=f'{begin:08X}',end=f'{end:08X}',
                              original_sha256=sha(n.image[begin:end]),
                              assembly_path=str(path.relative_to(ROOT)),assembly_sha256=sha(path.read_bytes())))
    report=dict(
        status='PASS_paired_time_helpers_and_guarded_source_marker_fixture',
        tool=dict(path=str(_project_path(Path(__file__)).relative_to(ROOT)),sha256=sha(_project_path(Path(__file__)).read_bytes())),
        pins=PINS,
        dependencies={'tools/weapon_pipeline/divinity_current_native_index.py':
                      sha((_project_path(ROOT/'tools/weapon_pipeline/divinity_current_native_index.py')).read_bytes())},
        functions=functions, original_RIP_references=vm.references,
        current_shared_input_ABI_signature=same_signature,
        source_marker_inputs=source_frames, present_marker_fixture_execution=present,
        missing_marker_original_guard_execution=missing, paired_inverse_and_raw_delta_fixture=paired,
        unsigned_high_bit_inverse_fixture=high, helper_only_negative_clamp_fixture=negatives,
        original_marker_guards=guards, original_instruction_count=sum(vm.visited.values()),
        original_nonstack_reads=[x for x in vm.reads if not STACK<=int(x['address'],16)<STACK+0x10000],
        original_writes=vm.writes,
        current_time_chain=[
            '10D22E0 multiplies max(scalar,0) by the float32 constant673200 and truncates to unsigned64 with an explicit2^63 split.',
            '10D2220 reads unsigned64[RCX], handles the high bit by half/lowbit then double, and divides by the same exact21DDF04 constant.',
            '6DAB60 tails to10D2220 withRCX=context+48;6DAB70 copies that sameqword unchanged. Kind28 BFDE30 calls6DAB70 and adds its output tostate288, compared toconvertedmarker thresholdstate298.',
            'The frozen actual dispatcher writes context48 from BA93F0.RDX inputrecordqword0. Physical frequency and qword0 producer remain unknown.',
            '660C00 instead preserves originalRDX inRBP and adds float32[RBP+8] tostate27C. No proved caller aliases thisRDX to BA93F0.RDX, and no paired conversion here joins its floatunit tocontext48.'
        ],
        boundaries=dict(actual_original_helper_and_guard_windows_executed=True,
                        native_functions_adapted=0, source_marker_selection_observed=False,
                        rate1_is_explicit_fixture=True, actual_rate_verified=False,
                        missing_marker_clamped_to_zero_by_actual_kind28=False,
                        physical_seconds_verified=False, FPS_verified=False,
                        common_660C00_and_context48_rate_source_verified=False,
                        source_record_time_unit_verified=False, marker1_named_release=False,
                        full_kind28_or_scheduler_executed=False, live_game_executed=False,
                        source_or_MOD_or_user_assets_modified=False),
        shortest_missing_inputs=['Actual producer/frequency of BA93F0 method5 inputrecordqword0.',
                                 'Actual caller and typed input of364Dmethod4/660C00 RDX, specificallyfloat32+8, plus a proved relation tothat qword0 or itsinverse.',
                                 'Actual kind28 scalar rate input; no source/live rate is inferred from fixture1.'])
    path=out/'time_helper_contract.json'
    path.write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(status='PASS',report=str(path.relative_to(ROOT)),sha256=sha(path.read_bytes()),
                          marker_thresholds=[x['threshold_uint64'] for x in present],
                          missing_marker_skips_helper=True, original_instructions=report['original_instruction_count'],
                          physical_units_verified=False),indent=2))


if __name__=='__main__':
    main()
