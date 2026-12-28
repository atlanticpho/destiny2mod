"""Execute the current native RTPC -> sparse FX-slot bypass consumer.

The fixture supplies a sparse one-item slot-1 effect chain, matching the current
Sweet Business bank. No enum names, old executable, or rewritten DSP is used.
"""
import argparse
import hashlib
import json
import struct
from pathlib import Path

import unicorn as uc
from unicorn import x86_const as x

from bind_mountaintop_audio import field
from divinity_current_native_index import CurrentNativeIndex, BASE
from source_tail_dsp import source_binding


class NativeSparseBypass:
    def __init__(self, native):
        self.n = native
        self.u = u = uc.Uc(uc.UC_ARCH_X86, uc.UC_MODE_64)
        u.mem_map(BASE, (len(native.image) + 4095) & ~4095)
        u.mem_write(BASE, native.image)
        self.h, self.stack, self.stop = 0x10000000, 0x20000000, 0x30000000
        for p in (self.h, self.stack, self.stop):
            u.mem_map(p, 0x100000)
        self.obj = self.h
        self.chain = self.h + 0x1000
        self.entries = self.h + 0x2000
        self.fx = self.h + 0x3000
        self.owner = self.h + 0x4000
        self.dummy = self.h + 0x5000
        self.plugin = self.h + 0x7000
        self.plugin_vtable = self.h + 0x7100
        self.reset_calls = 0
        self.full_bypass = False
        self.put(self.obj + 0x1b8, '<Q', self.dummy)
        self.put(self.obj + 0x278, '<Q', self.chain)
        self.put(self.chain + 0xb0, '<QII', self.entries, 1, 1)
        self.put(self.entries, '<B7xQ', 1, self.fx)
        self.put(self.fx + 0x30, '<Q', self.owner)
        self.put(self.owner + 8, '<Q', self.obj)
        self.put(self.fx + 0xe0, '<Q', self.plugin)
        self.put(self.plugin, '<Q', self.plugin_vtable)
        self.put(self.plugin_vtable + 0x10, '<Q', self.stop + 0x100)
        u.mem_write(self.stop + 0x100, b'\xc3')
        u.hook_add(uc.UC_HOOK_CODE, self.reset_boundary,
                   begin=self.stop + 0x100, end=self.stop + 0x100)
        self.path = None
        for p, label in ((BASE + 0x1e393b3, 'process_plugin'),
                         (BASE + 0x1e394dc, 'bypass_plugin')):
            u.hook_add(uc.UC_HOOK_CODE, self.branch, label, begin=p, end=p)

    def put(self, p, fmt, *values):
        self.u.mem_write(p, struct.pack(fmt, *values))

    def word(self, p):
        return struct.unpack('<H', self.u.mem_read(p, 2))[0]

    def branch(self, u, addr, size, label):
        self.path = label
        if not self.full_bypass:
            u.emu_stop()

    def reset_boundary(self, u, addr, size, data):
        # Only records the plugin Reset dispatch. Original Reset DSP arithmetic
        # is independently checked by the FutzBox PCM oracle, not this fixture.
        self.reset_calls += 1

    def registers(self, rcx, rdx=0, r8=0, r9=0):
        sp = self.stack + 0xf0008
        self.put(sp, '<Q', self.stop)
        for reg, v in ((x.UC_X86_REG_RSP, sp), (x.UC_X86_REG_RCX, rcx),
                       (x.UC_X86_REG_RDX, rdx), (x.UC_X86_REG_R8, r8),
                       (x.UC_X86_REG_R9, r9)):
            self.u.reg_write(reg, v)
        return sp

    def update(self, key, delta):
        sp = self.registers(self.obj, r8=key)
        self.put(sp + 0x28, '<f', 0.)
        self.put(sp + 0x30, '<f', delta)
        self.u.emu_start(BASE + 0x1d85270, self.stop, count=2000)
        if self.u.reg_read(x.UC_X86_REG_RIP) != self.stop:
            raise AssertionError('Original RTPC callback did not return')
        return self.word(self.fx + 0xda), self.word(self.obj + 0x128)

    def processing_branch(self):
        self.path = None
        self.registers(self.fx, self.h + 0x6000)
        self.u.emu_start(BASE + 0x1e39370, self.stop, count=2000)
        if self.path is None:
            raise AssertionError('Original plugin branch did not execute')
        return self.path

    def bypass_edge_cases(self):
        self.full_bypass = True
        self.put(self.fx + 0xda, '<H', 1)
        self.put(self.fx + 0xdc, '<B', 0)
        result = []
        for label in ('active_to_bypass', 'still_bypassed', 'still_bypassed_again'):
            self.registers(self.fx, self.h + 0x6000)
            self.u.emu_start(BASE + 0x1e39370, self.stop, count=2000)
            assert self.u.reg_read(x.UC_X86_REG_RIP) == self.stop
            result.append(dict(phase=label, reset_calls=self.reset_calls,
                               bypass_latched=self.u.mem_read(self.fx + 0xdc, 1)[0]))
        assert [r['reset_calls'] for r in result] == [1, 1, 1]
        # Execute the original active-path instruction that clears +DC.
        self.u.emu_start(BASE + 0x1e393b3, BASE + 0x1e393ba, count=1)
        assert self.u.mem_read(self.fx + 0xdc, 1)[0] == 0
        self.registers(self.fx, self.h + 0x6000)
        self.u.emu_start(BASE + 0x1e39370, self.stop, count=2000)
        assert self.reset_calls == 2
        result.append(dict(phase='active_to_bypass_again', reset_calls=2,
                           bypass_latched=self.u.mem_read(self.fx + 0xdc, 1)[0]))
        self.full_bypass = False
        return result


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('root', type=Path)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    native = CurrentNativeIndex()
    bindings, effects = source_binding(args.root)
    effect, definition, node, bank = effects[0]
    fx = node.find('.//object[@name="NodeInitialFxParams"]')
    slots = fx.findall('.//object[@name="FXChunk"]')
    source = dict(**effect, count=field(fx, 'uNumFx'),
                  slot_indices=[field(s, 'uFXIndex') for s in slots],
                  bypass_all=field(fx, 'bBypassAll'),
                  bypass=[field(s, 'bBypass') for s in slots],
                  rendered=[field(s, 'bRendered') for s in slots])
    bank_path = args.root / 'source/audio_sequences' / bank.get('filename')
    source['bank_sha256'] = hashlib.sha256(bank_path.read_bytes()).hexdigest()
    source['rtpc_keys'] = [field(c, 'ParamID') for c in node.findall(
        './/object[@name="InitialRTPC"]/list/object[@name="RTPC"]')]
    assert source['count'] == 1 and source['slot_indices'] == [1]
    assert 304 in source['rtpc_keys']
    test = NativeSparseBypass(native)
    cases = []
    for key, delta, expected in ((304, 1., (1, 0, 'bypass_plugin')),
                                 (304, -1., (0, 0, 'process_plugin')),
                                 (48, 1., (0, 0, 'process_plugin')),
                                 (560, 1., (0, 0, 'process_plugin')),
                                 (304, .999, (0, 0, 'process_plugin')),
                                 (304, 1.999, (1, 0, 'bypass_plugin')),
                                 (304, -1.999, (0, 0, 'process_plugin')),
                                 (305, 1., (0, 1, 'bypass_plugin')),
                                 (305, -1., (0, 0, 'process_plugin'))):
        count, all_count = test.update(key, delta)
        branch = test.processing_branch()
        actual = count, all_count, branch
        assert actual == expected, (key, delta, actual, expected)
        cases.append(dict(param_id=key, delta=delta, actual_slot=1,
                          bypass_count=count, all_bypass_count=all_count,
                          branch=branch, pass_=True))
    edge_cases = test.bypass_edge_cases()
    for rva in (0x1d85270, 0x1deed40, 0x1dec9f0, 0x1e39370,
                0x1dfd6c0, 0x1dfe1f0, 0x1dfe3f0):
        native.dump(rva, args.out / f'{rva:08X}.asm')
    report = dict(current_image_sha256=native.sha256, source=source,
                  original_instructions_executed=True, original_dsp_executed=False,
                  sparse_slot_dynamic_consumer_verified=True,
                  consumer_rva='01D85270', slot_update_rva='01DEED40',
                  slot_lookup_rva='01DEC9F0', processing_gate_rva='01E39370',
                  initial_cache_ordinal_loop_rva='01DFE3F0',
                  initial_cache_loop_used_for_admission=False,
                  initial_cache_ordinal_caveat='EDI is a compact list ordinal; not a source uFXIndex.',
                  cases=cases, bypass_reset_edge_cases=edge_cases,
                  plugin_reset_call_recorded_at_boundary=True,
                  passed=True)
    (args.out / 'report.json').write_text(json.dumps(report, indent=2) + '\n', encoding='utf8')
    print(f'CURRENT_TAIL_BYPASS: {len(cases)} RTPC/slot/gate + {len(edge_cases)} original Reset edge cases PASS')


if __name__ == '__main__':
    main()
