"""Translate Work39 placement and spatial bounds; never evaluate the translated formulas."""
import argparse
import json
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, ROOT, BASE, pin
from capstone import x86 as cx


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args(); args.out.mkdir(parents=True, exist_ok=False)
    n = CurrentNativeIndex(); initializers = {}; constants = {}; proofs = []
    for start in range(0x39600, 0x399F0, 16):
        ins = list(n.md.disasm(n.image[start:start + 32], BASE + start))
        if len(ins) < 3: continue
        a, b, c = ins[:3]
        if a.mnemonic not in ('movaps', 'movdqa') or b.mnemonic != a.mnemonic or c.mnemonic != 'ret': continue
        if (a.operands[1].type != cx.X86_OP_MEM or b.operands[0].type != cx.X86_OP_MEM
                or a.operands[1].mem.base != cx.X86_REG_RIP or b.operands[0].mem.base != cx.X86_REG_RIP): continue
        src = a.address + a.size + a.operands[1].mem.disp - BASE
        dst = b.address + b.size + b.operands[0].mem.disp - BASE
        initializers[dst] = (src, start, c.address + c.size - BASE)

    def operand(i, op, inputs):
        if op.type == cx.X86_OP_REG: return i.reg_name(op.reg)
        if op.type != cx.X86_OP_MEM: raise ValueError(i.op_str)
        if op.mem.base == cx.X86_REG_RIP:
            target = i.address + i.size + op.mem.disp - BASE; literal = target
            if target >= 0x276A000:
                literal, start, end = initializers[target]
                proofs.append(dict(global_rva=f'{target:08X}', literal=f'{literal:08X}',
                                   initializer=f'{start:08X}', end=f'{end:08X}'))
            constants[target] = list(struct.unpack_from('<4I', n.image, literal))
            return f'C_{target:X}'
        return inputs[(i.reg_name(op.mem.base), op.mem.disp)]

    methods = []; native = []
    for name, start, end, inputs, outputs, skipped, parameters in [
        ('startRoute', 0x18FA65D, 0x18FA70F,
         {('rsp', 64): 'q', ('rsp', 80): 'p', ('rdi', 48): 'offset'},
         {('rbx', 48): 0, ('rbx', 64): 1}, set(), 'float[] q,float[] p,float[] offset'),
        ('tickRoute', 0x18FA8E9, 0x18FA9A8,
         {('rsp', 80): 'q', ('rsp', 96): 'p', ('rdi', 48): 'offset'},
         {('rbx', 48): 0, ('rbx', 64): 1}, {0x18FA989, 0x18FA998}, 'float[] q,float[] p,float[] offset'),
        ('sphere', 0xB63C30, 0xB63D25,
         {('r8', 0): 'q', ('r8', 16): 'p', ('rdx', 0): 'localSphere'},
         {('rcx', 0): 0}, {0xB63C5E, 0xB63C6D, 0xB63D04, 0xB63D13}, 'float[] q,float[] p,float[] localSphere'),
        ('bounds', 0x18FA3F2, 0x18FA47D,
         {('rax', 0): 'sphere'}, {('rsp', 112): 0, ('rsp', 128): 1},
         {0x18FA421, 0x18FA46D}, 'float[] sphere'),
        ('inflate', 0xD69F10, 0xD69F39,
         {('rdx', 0): 'sphere', ('r8', 0): 'inflation'}, {('rcx', 0): 0},
         set(), 'float[] sphere,float[] inflation'),
        ('frameRoute', 0x1F0362, 0x1F0414,
         {('rbp', -0x60): 'q', ('rbp', -0x50): 'p', ('r14', 0x20): 'offset'},
         {('rbp', -0x70): 0, ('rbp', -0x50): 1}, set(),
         'float[] q,float[] p,float[] offset'),
        ('frameRows', 0x1F0419, 0x1F047E,
         {('rbp', -0x50): 'p', ('rax', 0): 'axis0', ('rax', 16): 'axis1', ('rax', 32): 'axis2'},
         {('rsi', 0): 0, ('rsi', 16): 1, ('rsi', 32): 2, ('rsi', 48): 3}, set(),
         'float[] p,float[] axis0,float[] axis1,float[] axis2'),
    ]:
        instructions = list(n.md.disasm(n.image[start:end], BASE + start))
        if instructions[-1].address + instructions[-1].size != BASE + end: raise ValueError('Bounds changed')
        lines = []; assigned = set(); registers = set()
        for i in instructions:
            if i.address - BASE in skipped: continue
            op = i.operands
            # General-purpose address/pool operations are handled by the lifecycle.
            if not any(o.type == cx.X86_OP_REG and i.reg_name(o.reg).startswith('xmm') for o in op): continue
            if op[0].type == cx.X86_OP_MEM:
                key = (i.reg_name(op[0].mem.base), op[0].mem.disp)
                if key not in outputs: raise ValueError('Unexpected source SIMD output ' + i.op_str)
                lines.append(f'        out[{outputs[key]}]={operand(i,op[1],inputs)}.clone(); //{i.address-BASE:X}')
                continue
            d = operand(i, op[0], inputs); registers.add(d); reads = []
            if i.mnemonic in ('movaps', 'movups', 'movdqa'):
                value = operand(i, op[1], inputs) + '.clone()'; reads = op[1:2]
            elif i.mnemonic == 'xorps' and op[0].reg == op[1].reg:
                value = 'new float[4]'
            elif i.mnemonic == 'shufps':
                value = f'shuffle({d},{operand(i,op[1],inputs)},{op[2].imm})'; reads = op[:2]
            elif i.mnemonic in ('psrld', 'pslld'):
                value = f'{i.mnemonic}({d},{op[1].imm})'; reads = op[:1]
            elif i.mnemonic in ('andps', 'andnps', 'orps', 'mulps', 'addps', 'subps', 'maxps', 'minps'):
                value = f'{i.mnemonic}({d},{operand(i,op[1],inputs)})'; reads = op[:2]
            else: raise ValueError('Untranslated SIMD ' + i.mnemonic)
            for read in reads:
                if read.type == cx.X86_OP_REG and operand(i, read, inputs) not in assigned:
                    raise ValueError('Read before definition ' + i.op_str)
            assigned.add(d); lines.append(f'        {d}={value}; //{i.address-BASE:X}')
        methods.append(f'    static float[][] {name}({parameters}) {{\n'
                       + f'        float[][] out=new float[{max(outputs.values())+1}][];\n'
                       + '\n'.join(f'        float[] {r};' for r in sorted(registers)) + '\n'
                       + '\n'.join(lines) + '\n        return out;\n    }\n')
        path = args.out / f'{start:08X}_{name}.asm'
        path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in instructions) + '\n')
        native.append(pin(path))
    helper_path = ROOT / 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarRouteMath.java'
    helper_source = helper_path.read_text(encoding='utf8')
    helpers = helper_source[helper_source.index('    private static float[] bits'):helper_source.rfind('}')]
    helpers += '    private static float[] minps(float[] a,float[] b) {float[] r=new float[4];for(int i=0;i<4;i++)r[i]=a[i]<b[i]?a[i]:b[i];return r;}\n'
    literals = '\n'.join('    private static final float[] C_%X=bits(%s);' %
                          (key, ','.join('0x%08X' % v for v in values)) for key, values in sorted(constants.items()))
    java = helper_path.with_name('NativeSolarWork39LifecycleMath.java')
    java.write_text('package com.atlanticpho.destiny2mod.client.render;\n\n'
                   '/** Original SIMD order, converted without executing it. */\n'
                   'final class NativeSolarWork39LifecycleMath {\n'
                   + literals + '\n' + ''.join(methods) + helpers + '}\n', encoding='utf8')
    result = dict(tool=pin(__file__), image=pin(n.path), native=native, java=pin(java),
                  helper_source=pin(helper_path), constants={f'{k:08X}':v for k,v in constants.items()},
                  initializers=proofs, source_only=True, formulas_evaluated=False, compiled=False,
                  VM_run=False, GL_run=False, MC_run=False, whole_skill_test_allowed=False, complete_skill=False)
    report = args.out / 'report.json'; report.write_text(json.dumps(result, indent=2) + '\n')
    print(dict(report=pin(report), methods=len(methods), source_only=True))


if __name__ == '__main__': main()
