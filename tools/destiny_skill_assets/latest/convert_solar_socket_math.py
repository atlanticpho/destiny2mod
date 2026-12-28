"""Translate1646680 pose composition without evaluating any effect formula."""
import argparse,json,struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex,ROOT,BASE,pin
from capstone import x86 as cx


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    a=p.parse_args();a.out.mkdir(parents=True,exist_ok=False);n=CurrentNativeIndex()
    initializers={}
    for start in range(0x39600,0x399F0,0x10):
        ins=list(n.md.disasm(n.image[start:start+32],BASE+start))
        if len(ins)<3:continue
        x,y,z=ins[:3]
        if x.mnemonic not in ('movaps','movdqa') or y.mnemonic!=x.mnemonic or z.mnemonic!='ret':continue
        if (x.operands[1].type!=cx.X86_OP_MEM or y.operands[0].type!=cx.X86_OP_MEM
            or x.operands[1].mem.base!=cx.X86_REG_RIP or y.operands[0].mem.base!=cx.X86_REG_RIP):continue
        source=x.address+x.size+x.operands[1].mem.disp-BASE
        dest=y.address+y.size+y.operands[0].mem.disp-BASE
        initializers[dest]=(source,start,z.address+z.size-BASE)
    constants={};proof=[];inputs={}
    def operand(i,op):
        if op.type==cx.X86_OP_REG:return i.reg_name(op.reg)
        if op.type!=cx.X86_OP_MEM:raise ValueError('Unexpected source operand')
        if op.mem.base==cx.X86_REG_RIP:
            target=i.address+i.size+op.mem.disp-BASE;source=target
            if target>=0x276A000:
                source,start,end=initializers[target]
                proof.append(dict(global_rva=f'{target:08X}',literal=f'{source:08X}',initializer=f'{start:08X}',end=f'{end:08X}'))
            constants[target]=list(struct.unpack_from('<4I',n.image,source));return f'C_{target:X}'
        return inputs[(i.reg_name(op.mem.base),op.mem.disp)]
    methods=[];native=[]
    for name,start,end,output,parameters,inputs,restored in [
        ('compose',0x16466D1,0x16467CB,'rdi',['parent','local'],
            {('rsp',32):'parentRotation',('rsp',48):'parentPosition',('rbx',0):'localRotation',('rbx',16):'localPosition'},set()),
        ('correctedSelected',0x88250,0x88551,'rbp',['base','external','selected'],
            {('rsp',80):'baseRotation',('rsp',96):'basePosition',('rsp',112):'externalRotation',('rsp',128):'externalPosition',
             ('rbp',0):'selectedRotation',('rbp',16):'selectedPosition'},
            {0x8846A,0x88477,0x8847F,0x884B3,0x884CD,0x884FE,0x88534})]:
        ins=list(n.md.disasm(n.image[start:end],BASE+start));lines=[];registers=set();assigned=set()
        if ins[-1].address+ins[-1].size!=BASE+end:raise ValueError('Source composition bounds changed')
        for i in ins:
            if i.address-BASE in restored:continue
            op=i.operands
            if op[0].type==cx.X86_OP_MEM:
                if i.reg_name(op[0].mem.base)!=output:raise ValueError('Unexpected output')
                index={0:0,16:1}[op[0].mem.disp]
                lines.append(f'        out[{index}]={operand(i,op[1])}.clone(); //{i.address-BASE:X}');continue
            d=operand(i,op[0]);registers.add(d)
            reads=[]
            if i.mnemonic in ('movaps','movups','movdqa'):
                value=operand(i,op[1])+'.clone()';reads=[op[1]]
            elif i.mnemonic=='xorps' and op[0].type==op[1].type==cx.X86_OP_REG and op[0].reg==op[1].reg:
                value='new float[4]'
            elif i.mnemonic=='shufps':
                value=f'shuffle({d},{operand(i,op[1])},{op[2].imm})';reads=op[:2]
            elif i.mnemonic in ('psrld','pslld'):
                value=f'{i.mnemonic}({d},{op[1].imm})';reads=op[:1]
            elif i.mnemonic in ('mulps','addps','subps','divps','andps','andnps','orps','xorps'):
                value=f'{i.mnemonic}({d},{operand(i,op[1])})';reads=op[:2]
            else:raise ValueError('Untranslated composition instruction'+i.mnemonic)
            for o in reads:
                if o.type==cx.X86_OP_REG and operand(i,o) not in assigned:raise ValueError('Source read before assignment: '+i.op_str)
            assigned.add(d);lines.append(f'        {d}={value}; //{i.address-BASE:X}')
        method='    static NativeSolarWork33.Pose '+name+'('+','.join('NativeSolarWork33.Pose '+p for p in parameters)+') {\n'
        method+='\n'.join(f'        float[] {p}Rotation={p}.rotation(),{p}Position={p}.positionScale();'for p in parameters)+'\n        float[][] out=new float[2][];\n'
        method+='\n'.join('        float[] '+r+';'for r in sorted(registers))+'\n'+'\n'.join(lines)+'\n        return new NativeSolarWork33.Pose(out[0],out[1]);\n    }\n'
        methods.append(method);asm=a.out/f'{start:08X}_{name}.asm'
        asm.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');native.append(pin(asm))
    target=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSocketMath.java'
    text='package com.atlanticpho.destiny2mod.client.render;\n\n/** Original1646680; unnormalized quaternion and rotate-before-scale position. Source-only. */\nfinal class NativeSolarSocketMath {\n    private NativeSolarSocketMath() {}\n'
    text+='\n'.join('    private static final float[] C_%X=bits(%s);'%(k,','.join('0x%08X'%x for x in v))for k,v in sorted(constants.items()))+'\n'
    text+=''.join(methods)
    text+='    private static float[] bits(int... a) {float[] r=new float[4];for(int i=0;i<4;i++)r[i]=Float.intBitsToFloat(a[i]);return r;}\n    private static int raw(float a) {return Float.floatToRawIntBits(a);}\n    private static float[] shuffle(float[] a,float[] b,int s) {return new float[]{a[s&3],a[(s>>>2)&3],b[(s>>>4)&3],b[(s>>>6)&3]};}\n'
    text+='    private static float[] psrld(float[] a,int n) {return bits(raw(a[0])>>>n,raw(a[1])>>>n,raw(a[2])>>>n,raw(a[3])>>>n);}\n    private static float[] pslld(float[] a,int n) {return bits(raw(a[0])<<n,raw(a[1])<<n,raw(a[2])<<n,raw(a[3])<<n);}\n'
    for method,expr in {'addps':'a[i]+b[i]','subps':'a[i]-b[i]','mulps':'a[i]*b[i]','divps':'a[i]/b[i]',
        'andps':'Float.intBitsToFloat(raw(a[i])&raw(b[i]))','andnps':'Float.intBitsToFloat(~raw(a[i])&raw(b[i]))',
        'orps':'Float.intBitsToFloat(raw(a[i])|raw(b[i]))','xorps':'Float.intBitsToFloat(raw(a[i])^raw(b[i]))'}.items():
        text+=f'    private static float[] {method}(float[] a,float[] b) {{float[] r=new float[4];for(int i=0;i<4;i++)r[i]={expr};return r;}}\n'
    target.write_text(text+'}\n',encoding='utf8')
    result=dict(tool=pin(__file__),source_image=pin(n.path),native=native,java=pin(target),constants=constants,initializers=proof,
        source_only=True,formulas_evaluated=False,compiled=False,VM_run=False,GL_run=False,MC_run=False,whole_skill_test_allowed=False,complete_skill=False)
    (a.out/'report.json').write_text(json.dumps(result,indent=2)+'\n');print(dict(methods=len(methods),constant_vectors=len(constants),source_only=True))


if __name__=='__main__':main()
