"""Translate the two owned routing math blocks to Java, without executing them."""
import argparse
import json
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex,ROOT,BASE,pin
from capstone import x86 as cx


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    a=p.parse_args();a.out.mkdir(parents=True,exist_ok=False);n=CurrentNativeIndex()
    # Only explicit load/store/ret CRT leaves supply initialized data. Never use
    # the partial-bootstrap zero value of these mutable globals.
    initializers={}
    for start in range(0x39600,0x399F0,0x10):
        ins=list(n.md.disasm(n.image[start:start+32],BASE+start))
        if len(ins)<3:continue
        x,y,z=ins[:3]
        if x.mnemonic not in ('movaps','movdqa') or y.mnemonic!=x.mnemonic or z.mnemonic!='ret':continue
        if (x.operands[0].type!=cx.X86_OP_REG or x.operands[1].type!=cx.X86_OP_MEM or
            y.operands[0].type!=cx.X86_OP_MEM or y.operands[1].type!=cx.X86_OP_REG or
            x.operands[1].mem.base!=cx.X86_REG_RIP or y.operands[0].mem.base!=cx.X86_REG_RIP or
            x.operands[0].reg!=y.operands[1].reg):continue
        source=x.address+x.size+x.operands[1].mem.disp-BASE
        dest=y.address+y.size+y.operands[0].mem.disp-BASE
        initializers[dest]=(source,start,z.address+z.size-BASE)
    constants={};proof=[];stack_inputs={}
    def operand(i,op):
        if op.type==cx.X86_OP_REG:return i.reg_name(op.reg)
        if op.type!=cx.X86_OP_MEM:raise ValueError('Unexpected source operand')
        if op.mem.base==cx.X86_REG_RIP:
            target=i.address+i.size+op.mem.disp-BASE;source=target
            if target>=0x276A000:
                if target not in initializers:raise ValueError(f'Unproven global{target:X}')
                source,leaf,end=initializers[target]
                proof.append(dict(target=f'{target:08X}',literal=f'{source:08X}',initializer=f'{leaf:08X}',end=f'{end:08X}'))
            constants[target]=list(struct.unpack_from('<4I',n.image,source))
            return f'C_{target:X}'
        if i.reg_name(op.mem.base) in ('rdx','r8') and op.mem.disp==0:return 'q'
        key=f'{i.reg_name(op.mem.base)}:{op.mem.disp}'
        if key in stack_inputs:return stack_inputs[key]
        raise ValueError(f'Unexpected input memory: {i.mnemonic} {i.op_str}')
    methods=[];native=[]
    for name,start,end,outputs,stack_inputs in [
        ('axes',0x10D33E7,0x10D365D,{'rcx:0':0,'rcx:16':1,'rcx:32':2},{}),
        ('uprightAxes',0xE269E5,0xE26C13,{'rbp:-80':0,'rbp:-128':1},{}),
        ('kind11Axes',0xE26649,0xE26702,{'rbp:-128':0,'rbp:-80':1},{'rsp:64':'first','rsp:80':'second'}),
        ('kind12Axes',0xE26789,0xE26853,{'rbp:-128':0,'rbp:-80':1},{'rsp:64':'first','rsp:80':'second'})]:
        instructions=list(n.md.disasm(n.image[start:end],BASE+start));lines=[];used=set()
        for i in instructions:
            if not i.mnemonic.startswith(('movap','movup','movdq','xorps','shufps','mulps','addps','subps','andps','andnps','orps','psrld','pslld','cmpltps','cmpleps','divps','maxps')):continue
            ops=i.operands
            if ops[0].type==cx.X86_OP_MEM:
                key=f'{i.reg_name(ops[0].mem.base)}:{ops[0].mem.disp}'
                if key in outputs:lines.append(f'        out[{outputs[key]}] = {operand(i,ops[1])}.clone(); //{i.address-BASE:X}')
                continue
            if len(ops)>1 and ops[1].type==cx.X86_OP_MEM and i.reg_name(ops[1].mem.base) in ('rsp','r11'):
                if f'{i.reg_name(ops[1].mem.base)}:{ops[1].mem.disp}' not in stack_inputs:continue
            d=operand(i,ops[0]);used.add(d)
            if i.mnemonic in ('movaps','movups','movdqa'):expr=operand(i,ops[1])+'.clone()'
            elif i.mnemonic=='shufps':expr=f'shuffle({d},{operand(i,ops[1])},{ops[2].imm})'
            elif i.mnemonic in ('psrld','pslld'):expr=f'{i.mnemonic}({d},{ops[1].imm})'
            else:expr=f'{i.mnemonic}({d},{operand(i,ops[1])})'
            lines.append(f'        {d} = {expr}; //{i.address-BASE:X}')
        declarations='\n'.join(f'        float[] {reg};'for reg in sorted(used,key=lambda x:int(x[3:])))
        parameters='float[] first,float[] second'if stack_inputs else 'float[] q'
        methods.append(f'    static float[][] {name}({parameters}) {{\n        float[][] out = new float[{len(outputs)}][];\n'+declarations+'\n'+'\n'.join(lines)+'\n        return out;\n    }\n')
        path=a.out/f'{start:08X}_{name}.asm';path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in instructions)+'\n');native.append(pin(path))
    literal='\n'.join('    private static final float[] C_%X = bits(%s);'%(k,','.join('0x%08X'%x for x in v))for k,v in sorted(constants.items()))
    helpers='''
    private static float[] bits(int... a) { float[] r=new float[4];for(int i=0;i<4;i++)r[i]=Float.intBitsToFloat(a[i]);return r; }
    private static int raw(float a) { return Float.floatToRawIntBits(a); }
    // Each destination register owns a private copy. Read all shuffle lanes
    // before writing because both source operands can be the same register.
    private static float[] shuffle(float[] a,float[] b,int s) {
        float x=a[s&3], y=a[(s>>>2)&3], z=b[(s>>>4)&3], w=b[(s>>>6)&3];
        a[0]=x; a[1]=y; a[2]=z; a[3]=w;
        return a;
    }
    private static float[] psrld(float[] a,int n) { for(int i=0;i<4;i++)a[i]=Float.intBitsToFloat(raw(a[i])>>>n);return a; }
    private static float[] pslld(float[] a,int n) { for(int i=0;i<4;i++)a[i]=Float.intBitsToFloat(raw(a[i])<<n);return a; }
'''
    for method,expr in {'addps':'a[i]+b[i]','subps':'a[i]-b[i]','mulps':'a[i]*b[i]','divps':'a[i]/b[i]',
                        'maxps':'a[i]>b[i]?a[i]:b[i]','cmpltps':'Float.intBitsToFloat(a[i]<b[i]?-1:0)',
                        'cmpleps':'Float.intBitsToFloat(a[i]<=b[i]?-1:0)',
                        'andps':'Float.intBitsToFloat(raw(a[i])&raw(b[i]))',
                        'andnps':'Float.intBitsToFloat(~raw(a[i])&raw(b[i]))',
                        'orps':'Float.intBitsToFloat(raw(a[i])|raw(b[i]))',
                        'xorps':'Float.intBitsToFloat(raw(a[i])^raw(b[i]))'}.items():
        helpers+=f'    private static float[] {method}(float[] a,float[] b) {{ for(int i=0;i<4;i++)a[i]={expr};return a; }}\n'
    # XOR a register with itself creates zero without reading its previous value.
    for index,method in enumerate(methods):
        import re
        methods[index]=re.sub(r'xorps\((xmm\d+),\1\)', 'new float[4]',method)
    path=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarRouteMath.java'
    path.write_text('package com.atlanticpho.destiny2mod.client.render;\n\n/** Source instruction translation; never executed by the converter. */\n'
        'final class NativeSolarRouteMath {\n    private NativeSolarRouteMath() {}\n'+literal+'\n'+''.join(methods)+helpers+'}\n',encoding='utf8')
    result=dict(tool=pin(__file__),native=native,constants={f'{k:08X}':v for k,v in constants.items()},
        initializer_proof=proof,java=pin(path),source_only=True,formulas_evaluated=False,compiled=False,
        VM_run=False,GL_run=False,MC_run=False,whole_skill_test_allowed=False,complete_skill=False)
    (a.out/'report.json').write_text(json.dumps(result,indent=2)+'\n');print(dict(converted_methods=len(methods),constant_vectors=len(constants),source_only=True))


if __name__=='__main__':main()
