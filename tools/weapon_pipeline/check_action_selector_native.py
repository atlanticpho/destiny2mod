"""Execute the SK2999 selector tree and its entry fallback in isolation.

Latest masks have six words; the old routine has four. Compact the occupied
bits per case, preserving every equality/subset relation and the validity bit.
This verifies the selector operation, not latest engine input assignment.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import struct
from pathlib import Path
from check_hud_graphics_native import NativeVm


class NativeSelector(NativeVm):
    def choice_index(self, row, context, registry):
        if row['type'] == 1:
            return 0
        dimensions = {d for d, _ in row['links']}
        if dimensions - context.keys():
            raise ValueError('Native comparison requires explicit dimension inputs')
        def input_record(d):
            return registry.get(d, {}).get(context[d], {'packed_fields': [0]*6})
        entries = [input_record(d) for d in sorted(dimensions)]
        records = row['conditions'] + entries
        bits = sorted({w * 32 + bit for r in records
                       for w, value in enumerate(r['packed_fields'])
                       for bit in range(32) if value & (1 << bit)} - {191})
        if len(bits) > 127:
            raise ValueError('Case cannot fit the old mask width')
        remap = {bit: i for i, bit in enumerate(bits)}

        def mask(record):
            value = sum(1 << remap[w * 32 + bit]
                        for w, word in enumerate(record['packed_fields'])
                        for bit in range(32)
                        if word & (1 << bit) and w * 32 + bit != 191)
            if record['packed_fields'][5] & 0x80000000:
                value |= 1 << 127
            return [(value >> (32 * i)) & 0xffffffff for i in range(4)]

        data = bytearray(0x10000)
        nodes, links, inputs = 0x1000, 0x4000, 0x6000
        if len(row['conditions']) * 28 >= links - nodes:
            raise ValueError('Too many native condition nodes')
        struct.pack_into('<q', data, 0x18, nodes - 0x28)
        struct.pack_into('<q', data, 0x28, links - 0x38)
        for i, n in enumerate(row['conditions']):
            struct.pack_into('<5I3hH', data, nodes + i * 28,
                             *mask(n), int(n['name_hash'], 16),
                             n['greater'], n['less'], n['result'], n['flags'])
        for i, (dimension, entry) in enumerate(row['links']):
            struct.pack_into('<hh', data, links + i * 4, dimension, entry)
        for dimension in dimensions:
            token = context[dimension]
            struct.pack_into('<5I', data, inputs + 8 + dimension * 20,
                             *mask(input_record(dimension)), int(token, 16))
        self.uc.mem_write(self.heap, bytes(data))
        rsp = self.stack + 0xf0008
        self.uc.mem_write(rsp, struct.pack('<Q', self.stop))
        for register, value in ((self.reg.UC_X86_REG_RSP, rsp),
                                (self.reg.UC_X86_REG_RCX, self.heap),
                                (self.reg.UC_X86_REG_RDX, self.heap + links),
                                (self.reg.UC_X86_REG_R8, self.heap + inputs),
                                (self.reg.UC_X86_REG_R9, 0)):
            self.uc.reg_write(register, value)
        self.uc.emu_start(self.base + 0xf67330, self.stop, count=100000)
        if self.uc.reg_read(self.reg.UC_X86_REG_RIP) != self.stop:
            raise ValueError('Native selector did not return')
        result = self.uc.reg_read(self.reg.UC_X86_REG_EAX)
        return None if result == 0xffffffff else result


def check(cases, image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    from decode_action_selectors import select
    from check_hud_graphics_native import IMAGE_SHA
    oracle=NativeSelector(image);failures=[]
    for index,case in enumerate(cases):
        doc=case['selectors'];row=next(r for r in doc['actions'] if r['action_hash']==case['action'])
        context={int(k):v for k,v in case['context'].items()}
        registry={int(k):v for k,v in doc.get('token_registry',{}).items()}
        group=oracle.choice_index(row,context,registry)
        original=row['choices'][group] if group is not None else None
        actual=select(row,context,registry).get('choices')
        if actual!=original or original!=case['choices']:
            failures.append(dict(case=index,action=case['action'],native_group=group))
    return dict(cases=len(cases),failures=failures,native_build='SK2999',
        native_image_sha256=IMAGE_SHA,native_entry_rva='00F67330',
        mask_adapter='Compact occupied bits preserving equality/subset and validity',
        latest_native_execution_verified=False,native_input_assignment_verified=False)


if __name__=='__main__':
    import argparse
    from source_motion import read,write
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('cases',type=Path);p.add_argument('--image',type=Path,required=True)
    p.add_argument('--output',type=Path,required=True);a=p.parse_args()
    result=check(read(a.cases),a.image);write(a.output,result);print(result)
    if result['failures']:raise SystemExit(1)
