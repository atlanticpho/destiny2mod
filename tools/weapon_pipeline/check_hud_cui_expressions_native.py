"""Execute source CUI component programs against pinned SK2999 014F5710.

Latest instructions explicitly adapt the input-index field to SK2999.
Only dirty notification and imported CRT fmod are hooks. No game-input
meaning or latest native execution is established by this comparison.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import math
from pathlib import Path
import random
import struct
from check_hud_graphics_native import NativeVm, IMAGE_SHA
from hud_cui_composition import from_index
from hud_cui_expressions import evaluate
from source_motion import write


class NativeComponentVm(NativeVm):
    def __init__(self, image):
        super().__init__(image)
        from unicorn import UC_HOOK_CODE
        self.uc.hook_add(UC_HOOK_CODE, self.external, begin=self.base + 0x1362110, end=self.base + 0x1362110)
        self.uc.hook_add(UC_HOOK_CODE, self.external, begin=self.base + 0x187e9d0, end=self.base + 0x187e9d0)

    def external(self, uc, address, size, userdata):
        if address == self.base + 0x187e9d0:
            def read(reg): return struct.unpack('<d', (uc.reg_read(reg) & ((1 << 64) - 1)).to_bytes(8, 'little'))[0]
            try: value = math.fmod(read(self.reg.UC_X86_REG_XMM0), read(self.reg.UC_X86_REG_XMM1))
            except ValueError: value = math.nan
            uc.reg_write(self.reg.UC_X86_REG_XMM0, int.from_bytes(struct.pack('<d', value), 'little'))
        rsp = uc.reg_read(self.reg.UC_X86_REG_RSP)
        uc.reg_write(self.reg.UC_X86_REG_RIP, struct.unpack('<Q', uc.mem_read(rsp, 8))[0])
        uc.reg_write(self.reg.UC_X86_REG_RSP, rsp + 8)

    def run(self, row, values):
        code = bytearray.fromhex(row['code_hex'])
        if len(code) > 0x2000: raise ValueError('CUI component fixture exceeds buffer')
        if row['profile'] == 'latest':
            for i in range(0, len(code), 12):
                if code[i] == 1: code[i + 2] = code[i + 3]
        data = bytearray(0x8000)
        struct.pack_into('<I', data, 0x98, 0xffffffff)
        # Exercise the actual property-20B setter, not a direct component write.
        struct.pack_into('<Q', data, 0x1000, self.base + 0x1ff96e8)
        struct.pack_into('<IIq', data, 0x1028, 0, 0, -0x4000)
        for i in range(8): struct.pack_into('<f', data, 0xa8 + 4 * i, values.get(i, 0))
        struct.pack_into('<f', data, 0xc8, -123.0)
        struct.pack_into('<Qq', data, 0x2008, len(code) // 12, 0x20)
        data[0x2040:0x2040 + len(code)] = code
        struct.pack_into('<Q', data, 0x5000, self.heap + 0x5100)
        struct.pack_into('<Q', data, 0x5108, self.heap + 0x6000)
        struct.pack_into('<I', data, 0x5130, 0x40)
        self.uc.mem_write(self.heap, bytes(data))
        self.uc.mem_write(self.base + 0x2439c70, struct.pack('<Q', self.heap + 0x5000))
        rsp = self.stack + 0xf0008
        self.uc.mem_write(rsp, struct.pack('<Q', self.stop))
        self.uc.reg_write(self.reg.UC_X86_REG_RSP, rsp)
        self.uc.reg_write(self.reg.UC_X86_REG_RCX, self.heap)
        self.uc.reg_write(self.reg.UC_X86_REG_R8, self.heap + 0x1000)
        self.uc.emu_start(self.base + 0x14f49f0, self.stop, count=100000)
        if self.uc.reg_read(self.reg.UC_X86_REG_RIP) != self.stop: raise ValueError('Native binding setter did not return')
        if struct.unpack('<q', self.uc.mem_read(self.heap + 0xa0, 8))[0] != -0x4000:
            raise ValueError('Native binding setter did not install the resource')
        self.uc.reg_write(self.reg.UC_X86_REG_RSP, rsp)
        self.uc.reg_write(self.reg.UC_X86_REG_RCX, self.heap)
        self.uc.emu_start(self.base + 0x14f5710, self.stop, count=100000)
        if self.uc.reg_read(self.reg.UC_X86_REG_RIP) != self.stop: raise ValueError('Native component did not return')
        return struct.unpack('<f', self.uc.mem_read(self.heap + 0xc8, 4))[0]


def check(graph, oracle):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    programs = {}; skipped = {}
    for row in graph['inline_resources']:
        key = (row['source_layout'], row['index'])
        if row['status'] == 'decoded': programs[key] = row
        elif row['kind'] == 3: skipped[key]=dict(layout=key[0], index=key[1], reason=row['reason'])
    rng = random.Random(20261001); failures = []; count = 0
    edge = [0, 1, -1, 2, 10, 11, 0.5, math.nan, math.inf, -math.inf]
    for key, row in programs.items():
        for case in range(30):
            values = {i: (edge[case] if case < len(edge) else rng.choice(edge[:7]) if case < 20 else rng.uniform(-20, 20))
                      for i in row['inputs']}
            expected = oracle.run(row, values); actual = evaluate(row['expression'], values); count += 1
            if not (expected == actual or math.isnan(expected) and math.isnan(actual)):
                failures.append(dict(layout=key[0], index=key[1], case=case, actual=repr(actual), expected=repr(expected)))
    return dict(profile=graph['profile'], expressions=len(programs), cases=count, failures=failures,
                skipped=list(skipped.values()), native_image_sha256=IMAGE_SHA, native_entry_rva='014F5710',
                native_resource_setter_rva='014F49F0',
                hooks=['1362110 dirty notification', '187E9D0 CRT fmod via host math.fmod'],
                latest_native_execution_verified=False, native_resource_setter_verified=True,
                source_component_bindings=len(graph['expression_bindings']),
                source_bound_components=len({b['node'] for b in graph['expression_bindings']}),
                latest_native_binding_verified=False,
                sources={i['source_layout']:i['source_sha256'] for i in graph['instances']})


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('source', type=Path); p.add_argument('layout'); p.add_argument('--profile', default='latest', choices=['latest', 'sk2999'])
    p.add_argument('--image', type=Path, required=True); p.add_argument('--output', type=Path, required=True)
    a = p.parse_args(); result = check(from_index(a.source, a.layout, a.profile), NativeComponentVm(a.image))
    write(a.output, result); print({k: result[k] for k in ('expressions', 'cases', 'failures', 'skipped')})
    if result['failures']: raise SystemExit(1)
