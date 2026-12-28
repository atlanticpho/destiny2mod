"""Translate776880 reference/birth transform SIMD text, never run its formulas."""
import argparse,re,struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from trace_solar_grenade_geometry_upload import CurrentNativeIndex,IMAGE,IMAGE_SHA,BASE
from capstone import x86 as cx

JAVA=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh birth transform source conversion required')
    a.out.mkdir(parents=True);n=CurrentNativeIndex(IMAGE,IMAGE_SHA);initializers={}
    for start in range(0x39600,0x399F0,0x10):
        instructions=list(n.md.disasm(n.image[start:start+32],BASE+start))
        if len(instructions)<3:continue
        x,y,z=instructions[:3]
        if x.mnemonic not in ('movaps','movdqa')or y.mnemonic!=x.mnemonic or z.mnemonic!='ret':continue
        if x.operands[0].type!=cx.X86_OP_REG or x.operands[1].type!=cx.X86_OP_MEM or y.operands[0].type!=cx.X86_OP_MEM or y.operands[1].type!=cx.X86_OP_REG:continue
        if x.operands[1].mem.base!=cx.X86_REG_RIP or y.operands[0].mem.base!=cx.X86_REG_RIP or x.operands[0].reg!=y.operands[1].reg:continue
        source=x.address+x.size+x.operands[1].mem.disp-BASE;dest=y.address+y.size+y.operands[0].mem.disp-BASE
        initializers[dest]=(source,start,z.address+z.size-BASE)
    start,end=0x776A97,0x776EF0;instructions=list(n.md.disasm(n.image[start:end],BASE+start))
    constants={};proof={};stack={0xB0:'birthRotation',0xC0:'birthPosition'};used=set();lines=[];translations=[]
    operations={'addps','subps','mulps','divps','cmpeqps','andps','andnps','orps','xorps','shufps','unpcklps','movlhps','psrldq','psrld','pslld'}
    movements={'movaps','movups','movdqa','movdqu','movss','movsd','movd'}
    def reg(ins,operand):
        name=ins.reg_name(operand.reg)
        if not name.startswith('xmm'):raise ValueError('Nonvector source operand '+name)
        return name
    def memory(ins,operand):
        mem=operand.mem;name=ins.reg_name(mem.base);index=ins.reg_name(mem.index)if mem.index else None
        if mem.base==cx.X86_REG_RIP:
            target=ins.address+ins.size+mem.disp-BASE;source=target
            if target>=0x276A000:
                if target not in initializers:raise ValueError(f'Unproven mutable math constant {target:08X}')
                source,leaf,leaf_end=initializers[target]
                proof[target]=dict(target=f'{target:08X}',literal=f'{source:08X}',initializer=f'{leaf:08X}',original_code=n.image[leaf:leaf_end].hex())
            raw=n.image[source:source+operand.size]
            bits=list(struct.unpack('<'+'I'*(len(raw)//4),raw));bits+=([0]*(4-len(bits)))
            key=(target,operand.size);constants[key]=bits
            return f'C_{target:X}_{operand.size}'
        if name=='rsp'and index is None:
            if mem.disp not in stack:raise ValueError('Stack vector read before native source write '+str(mem.disp))
            return stack[mem.disp]
        if name=='rbx'and index is None and mem.disp in (0,16):return 'referenceRotation'if mem.disp==0 else'referencePosition'
        if name=='r13'and index is None and mem.disp==0:return 'providerMotion'
        if name in ('r8','r9')and index in ('r10','r11')and mem.scale==4:
            return ('position6'if name=='r8'else'velocity7')+'_'+str(mem.disp)
        if name=='rax'and index=='rcx'and mem.scale==4 and mem.disp==0:return 'inheritVelocity36'
        raise ValueError('Unclosed native vector memory '+ins.mnemonic+' '+ins.op_str)
    def source(ins,op):
        if op.type==cx.X86_OP_REG:return reg(ins,op)
        if op.type==cx.X86_OP_MEM:
            value=memory(ins,op)
            if re.fullmatch('(position6|velocity7)_\\d+',value):
                name,disp=value.split('_');component=int(disp)//4
                return 'load('+name+','+str(component)+','+str(op.size//4)+')'
            return value
        raise ValueError('Unexpected SIMD source operand')
    for ins in instructions:
        op=ins.mnemonic;operands=ins.operands
        if op not in operations|movements:continue
        # Integer MOVD transfer to descriptor+8 is a raw float lane store.
        if op=='movd'and operands[0].type!=cx.X86_OP_MEM:raise ValueError('Unexpected originalMOVD load')
        if operands[0].type==cx.X86_OP_MEM:
            m=operands[0].mem;name=ins.reg_name(m.base)
            if name=='rsp'and not m.index:
                if op not in ('movaps','movdqa'):raise ValueError('Unexpected stack vector store')
                name='stack'+format(m.disp,'X');stack[m.disp]=name
                statement='float[] '+name+' = '+source(ins,operands[1])+'.clone();'
                if any(t.get('stack_declaration')==name for t in translations):statement=name+' = '+source(ins,operands[1])+'.clone();'
                detail=dict(stack_declaration=name)
            elif name in ('r8','r9'):
                target='outPosition'if name=='r8'else'outVelocity';component=m.disp//4
                width=2 if op=='movsd'else 1 if op=='movd'else 4
                statement=f'store({target},{component},{source(ins,operands[1])},{width});';detail={}
            else:raise ValueError('Unclosed original vector store '+ins.op_str)
        else:
            dest=reg(ins,operands[0]);used.add(dest);detail={}
            if op in movements:
                expr=source(ins,operands[1])
                if op in ('movss','movsd'):
                    if operands[1].type!=cx.X86_OP_MEM:raise ValueError('New scalar register-preserve case')
                    expr='load('+expr+',0,'+('1'if op=='movss'else'2')+')'
                else:expr+='.clone()'
            elif op=='shufps':expr=f'shuffle({dest},{source(ins,operands[1])},{operands[2].imm})'
            elif op in ('psrldq','psrld','pslld'):expr=f'{op}({dest},{operands[1].imm})'
            else:
                src=source(ins,operands[1]);expr=f'{op}({dest},{src})'
                if op=='xorps'and dest==src:expr='new float[4]'
            statement=dest+' = '+expr+';'
        text='        '+statement+f' //{ins.address-BASE:08X}';lines.append(text)
        translations.append(dict(rva=f'{ins.address-BASE:08X}',instruction=op+' '+ins.op_str,Java=text.strip(),**detail))
    constant_text='\n'.join('    private static final float[] C_%X_%d=bits(%s);'%(key[0],key[1],','.join(f'0x{x:08X}'for x in value))for key,value in sorted(constants.items()))
    helpers='''
    private static int raw(float value) { return Float.floatToRawIntBits(value); }
    private static float[] bits(int... values) { float[] out=new float[4];for(int i=0;i<4;i++)out[i]=Float.intBitsToFloat(values[i]);return out; }
    private static float[] load(float[] source,int at,int count) { float[] out=new float[4];System.arraycopy(source,at,out,0,count);return out; }
    private static void store(float[] target,int at,float[] source,int count) { System.arraycopy(source,0,target,at,count); }
    private static float[] shuffle(float[] a,float[] b,int s) { return new float[]{a[s&3],a[(s>>>2)&3],b[(s>>>4)&3],b[(s>>>6)&3]}; }
    private static float[] unpcklps(float[] a,float[] b) { return new float[]{a[0],b[0],a[1],b[1]}; }
    private static float[] movlhps(float[] a,float[] b) { return new float[]{a[0],a[1],b[0],b[1]}; }
    private static float[] psrldq(float[] a,int count) { if(count%4!=0)throw new IllegalArgumentException("Unowned packed byte shift");float[] out=new float[4];int shift=count/4;for(int i=0;i+shift<4;i++)out[i]=a[i+shift];return out; }
    private static float[] psrld(float[] a,int n) { return bits(raw(a[0])>>>n,raw(a[1])>>>n,raw(a[2])>>>n,raw(a[3])>>>n); }
    private static float[] pslld(float[] a,int n) { return bits(raw(a[0])<<n,raw(a[1])<<n,raw(a[2])<<n,raw(a[3])<<n); }
'''
    for method,expression in dict(addps='a[i]+b[i]',subps='a[i]-b[i]',mulps='a[i]*b[i]',divps='a[i]/b[i]',
            cmpeqps='Float.intBitsToFloat(a[i]==b[i]?-1:0)',andps='Float.intBitsToFloat(raw(a[i])&raw(b[i]))',
            andnps='Float.intBitsToFloat(~raw(a[i])&raw(b[i]))',orps='Float.intBitsToFloat(raw(a[i])|raw(b[i]))',
            xorps='Float.intBitsToFloat(raw(a[i])^raw(b[i]))').items():
        helpers+=f'    private static float[] {method}(float[] a,float[] b) {{ float[] out=new float[4];for(int i=0;i<4;i++)out[i]={expression};return out; }}\n'
    code='''package com.atlanticpho.destiny2mod.client.render;

/** Source776880 SIMD translation, preserving original component stores and rounding order. Unregistered. */
final class NativeSolarParticleBirthTransformMath {
    private NativeSolarParticleBirthTransformMath() {}
'''+constant_text+'''
    static float[][] original(float[] referenceRotation,float[] referencePosition,
            float[] birthRotation,float[] birthPosition,float[] position6,float[] velocity7,
            float[] providerMotion,float sourceInheritVelocity36) {
        for(float[] value:new float[][]{referenceRotation,referencePosition,birthRotation,birthPosition,providerMotion})
            if(value==null||value.length!=4)throw new IllegalArgumentException("Complete original transform and vectors required");
        for(float[] value:new float[][]{position6,velocity7})
            if(value==null||(value.length!=3&&value.length!=4))throw new IllegalArgumentException("Original XYZ component vectors required");
        float[] inheritVelocity36=new float[]{sourceInheritVelocity36,0,0,0};
        float[] outPosition=position6.clone(),outVelocity=velocity7.clone();
'''+ '\n'.join('        float[] '+reg+';'for reg in sorted(used,key=lambda x:int(x[3:])))+'\n'+'\n'.join(lines)+'''
        return new float[][]{outPosition,outVelocity};
    }
'''+helpers+'}\n'
    path=JAVA/'NativeSolarParticleBirthTransformMath.java'
    if path.exists()and path.read_text()!=code:raise ValueError('Preserve differing birth transform source')
    path.write_text(code,encoding='utf8');snapshot=a.out/path.name;snapshot.write_bytes(base.raw(path))
    asm=a.out/f'{start:08X}_{end:08X}.asm';asm.write_text('\n'.join(f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}'for i in instructions)+'\n',encoding='utf8')
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source_image=base.ref(IMAGE),
        native_range=dict(start=f'{start:08X}',end=f'{end:08X}',source=base.ref(asm)),translated_instructions=translations,
        constants={f'{k[0]:08X}/{k[1]}':v for k,v in constants.items()},CRT_initializer_proof=list(proof.values()),
        source_class=base.ref(path),frozen=base.ref(snapshot),
        actual_inputs=['reference transform at776880 arg5','776F70 actual birth transform',
            'descriptor6/7 vectors after originalstage3','original provider-motion vector atarg2','actual descriptor36 inheritance scalar'],
        outputs=['descriptor6 XYZ transformed position, unchanged original fourth lane','descriptor7 XYZ transformed velocity, unchanged original fourth lane'],
        remaining=['776F70 history interpolation for owned CPU310D4/33EA4 when actual flags/history require it',
            '778720 full attribute writes and actual record allocator/frame collector',
            'source floating environment and exceptional raw NaN behavior require whole-skill admission'],
        source_only=True,formulas_evaluated=False,native_executed=False,Java_compiled=False,shader_compiled=False,
        VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(translated_SIMD_instructions=len(translations),CRT_constants=len(proof),source_only=True))


if __name__=='__main__':main()
