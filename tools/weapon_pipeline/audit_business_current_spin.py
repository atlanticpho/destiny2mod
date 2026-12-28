"""Current 245048 barrel spin getter, owned coefficients and arithmetic oracle.

Runs the unchanged current getter, full scalar VM and bounded update/rate
instruction windows. Firing phase and protected rate properties are explicit
fixtures; this is not a claim that the original full gameplay scheduler ran.
"""
import argparse
import struct
from pathlib import Path
import numpy as np
import unicorn as uc
from unicorn import x86_const as x
from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
from check_bow_current_object_vm import ObjectOracle
from source_spin_inputs import native_profile
from source_motion import write,sha
from hud_graphics import f32,vector_evaluate


def bits(value):return struct.unpack('<I',struct.pack('<f',value))[0]
def xmm(u,register,value):u.reg_write(register,int.from_bytes(struct.pack('<4f',*([value]*4)),'little'))
def scalar(u,register):return struct.unpack('<f',u.reg_read(register).to_bytes(16,'little')[:4])[0]


def run(root,out):
    root=Path(root);out=Path(out);out.mkdir(parents=True,exist_ok=True)
    profile=native_profile(root);index=CurrentNativeIndex()
    identity=index.type_identity(0x80802a9b)
    if len(identity)!=1:raise ValueError('Current barrel identity is ambiguous')
    registration=next(r for r in registrations(index,0x93f78c,0x9414d3) if r['descriptor']==identity[0]['descriptor'])
    getter=registration['methods'][12]
    if (int(getter['callback'],16)-BASE,getter['signature'])!=(0x6edca0,'6D775512'):
        raise ValueError('Current BF74 getter registry changed')
    checks=[]
    def require(rva,mnemonic,operands):
        ins=next(index.md.disasm(index.image[rva:rva+15],BASE+rva))
        if (ins.mnemonic,ins.op_str)!=(mnemonic,operands):raise ValueError((hex(rva),ins.mnemonic,ins.op_str))
        checks.append(dict(rva=f'{rva:08X}',instruction=mnemonic+' '+operands,bytes=index.image[rva:rva+ins.size].hex()))
    for r in [
        (0x6edca0,'movss','xmm0, dword ptr [rcx + 0x1318]'),
        (0x6edcac,'movups','xmmword ptr [rdx], xmm0'),
        (0x6ee333,'test','byte ptr [rbx + rbp + 0xc79], 1'),
        (0x6ee342,'cmp','byte ptr [rax + 0x50], r15b'),
        (0x6ee356,'cmp','byte ptr [rsi + 0x1a29], 1'),
        (0x6ee3ba,'movss','xmm0, dword ptr [rbx + rbp + 0xd50]'),
        (0x6ee3ce,'divss','xmm1, xmm0'),(0x6ee3ed,'movss','dword ptr [rsi + 0x1318], xmm1'),
        (0x6ee459,'lea','rcx, [rbp + 0xd98]'),(0x6ee466,'call','0x140442bc0'),
        (0x6ee479,'divss','xmm1, xmm0'),(0x6ee488,'divss','xmm0, xmm1'),
        (0x6ee4b0,'movss','dword ptr [rsi + 0x1318], xmm1'),
        (0x6e7b62,'mov','qword ptr [rdi + 0x1308], r12'),
        (0x6e7b69,'mov','ebp, r12d'),(0x6e7b6c,'mov','r15, r12'),
        (0x6e7bc2,'test','r9, r9'),(0x6e7c17,'lea','rcx, [r14 + 0x10]'),
        (0x6e7c1b,'call','0x141847ba0'),(0x6e7c27,'call','0x1402e68d0'),
        (0x6e7c2e,'add','rsi, 0x38'),(0x6e7c32,'add','r15, 0x20'),
        (0x6f0199,'mov','ecx, 0xe0'),(0x6f01a4,'call','0x140845f10'),
        (0x6f01b1,'mov','ecx, 0x118'),(0x6f01c0,'call','0x140845f10'),
        (0x6f01c5,'movss','xmm1, dword ptr [rdi + 0x1318]'),
        (0x6f01cd,'lea','rcx, [rbx + 0xd60]'),(0x6f01d7,'call','0x140442bc0'),
        (0x6f01f2,'movss','xmm0, dword ptr [rbx + 0xd54]'),
        (0x6f020a,'subss','xmm7, xmm10'),(0x6f021a,'mulss','xmm7, xmm6'),
        (0x6f0223,'addss','xmm7, xmm10'),(0x6f022e,'mulss','xmm7, xmm8'),
        (0x6eb302,'mov','byte ptr [rbx + 0x1a29], 1'),
        (0x6e5ca0,'mov','byte ptr [rbx + 0x1a29], sil'),
        (0x6f9ecb,'mov','dword ptr [rbx + 0x1318], r9d'),
    ]:require(*r)
    oracle=ObjectOracle(index);u=oracle.u
    raw_path=root/'source/raw'/(profile['source_component']+'.bin');raw=raw_path.read_bytes()
    source=0x40000000;u.mem_map(source,0x10000);u.mem_write(source,raw)
    source_base=source+profile['owner']['offset'];runtime=oracle.heap+0x6000;dt_context=oracle.heap+0x9000
    output=oracle.heap+0x8500;stack=oracle.stack+0xf008
    getters=[]
    for fraction in [-.1,0,np.nextafter(np.float32(0),np.float32(1)),.25,.5,.999999,1,1.1]:
        fraction=f32(fraction);u.mem_write(runtime+0x1318,struct.pack('<f',fraction));u.mem_write(output,bytes(16))
        u.mem_write(stack,struct.pack('<Q',oracle.stop))
        for reg,value in [(x.UC_X86_REG_RSP,stack),(x.UC_X86_REG_RCX,runtime),(x.UC_X86_REG_RDX,output)]:u.reg_write(reg,value)
        u.emu_start(BASE+0x6edca0,oracle.stop,count=100)
        native=list(struct.unpack('<4f',u.mem_read(output,16)));valid=u.reg_read(x.UC_X86_REG_RAX)&255
        assert [bits(v) for v in native]==[bits(fraction)]*4 and valid==int(0<fraction<1)
        getters.append(dict(fraction=fraction,bits=bits(fraction),valid=bool(valid)))
    phase_cases=[]
    # This real source entry is reached after the outer scheduler assembled
    # its eligibility context. Supply that context explicitly, not raw mouse
    # input, and leave absent optional owner handles at their native sentinel.
    for trigger,forced_stop in [(False,False),(True,False),(False,True),(True,True)]:
        u.mem_write(runtime,bytes(0x1b00));u.mem_write(runtime+0x1a88,struct.pack('<i',-1))
        u.mem_write(runtime+0x1228,bytes([2 if trigger else 0]));u.mem_write(runtime+0x122a,bytes([2 if forced_stop else 0]))
        u.mem_write(dt_context,bytes(32));u.mem_write(output,bytes(16));u.mem_write(stack,struct.pack('<Q',oracle.stop))
        for reg,value in [(x.UC_X86_REG_RSP,stack),(x.UC_X86_REG_RCX,runtime),(x.UC_X86_REG_RDX,dt_context),(x.UC_X86_REG_R8,output)]:u.reg_write(reg,value)
        u.emu_start(BASE+0x6eb200,oracle.stop,count=1000)
        phase=u.mem_read(runtime+0x1a29,1)[0];wanted=5 if forced_stop else 1 if trigger else 0
        assert phase==wanted,(trigger,forced_stop,phase,wanted)
        phase_cases.append(dict(trigger_latch=trigger,forced_stop=forced_stop,result_phase=phase))
    phase_decisions=[]
    def stop_at_phase_branch(machine,address,size,data):
        if address in (BASE+0x6ee370,BASE+0x6ee42d):machine.emu_stop()
    branch_hook=u.hook_add(uc.UC_HOOK_CODE,stop_at_phase_branch)
    for phase in range(6):
        u.mem_write(runtime+0x1a29,bytes([phase]));u.mem_write(runtime+0x1318,struct.pack('<f',.5));u.reg_write(x.UC_X86_REG_RSI,runtime)
        u.emu_start(BASE+0x6ee356,BASE+0x6ee4f0,count=100)
        target=u.reg_read(x.UC_X86_REG_RIP)-BASE
        assert target==(0x6ee370 if phase==1 else 0x6ee42d)
        phase_decisions.append(dict(phase=phase,spin_up=phase==1,branch_rva=f'{target:08X}'))
    u.hook_del(branch_hook)
    vm_cases=[]
    for name,curve in [('rpm',profile['source_rpm_curve']),('fall',profile['source_fall_curve'])]:
        for fraction in np.linspace(0,1,257,dtype='f4'):
            native=oracle.program(bytes(curve['bytecode']),curve['constants'],[[float(fraction)]*4])
            expected=vector_evaluate(curve['expression'],{'spin_fraction':float(fraction)})
            assert native.view('u4').tolist()==[bits(v) for v in expected]
            vm_cases.append(dict(curve=name,fraction=float(fraction),value=float(native[0]),bits=int(native.view('u4')[0])))
    def update(fraction,dt,active):
        fraction,dt=map(f32,(fraction,dt));u.mem_write(runtime+0x1318,struct.pack('<f',fraction))
        u.mem_write(dt_context+8,struct.pack('<f',dt));u.reg_write(x.UC_X86_REG_RSI,runtime)
        u.reg_write(x.UC_X86_REG_RBX,source_base);u.reg_write(x.UC_X86_REG_RBP,0);u.reg_write(x.UC_X86_REG_R14,dt_context)
        xmm(u,x.UC_X86_REG_XMM6,0);xmm(u,x.UC_X86_REG_XMM7,1)
        if active:start,end=0x6ee3ba,0x6ee3f5
        else:
            xmm(u,x.UC_X86_REG_XMM0,profile['fall_scale']);start,end=0x6ee46b,0x6ee4b8
        u.emu_start(BASE+start,BASE+end,count=100)
        native=struct.unpack('<f',u.mem_read(runtime+0x1318,4))[0]
        if active:expected=min(1.,max(0.,f32(fraction+f32(dt/profile['rise_seconds']))))
        else:expected=min(1.,max(0.,f32(fraction-f32(dt/f32(profile['rise_seconds']/profile['fall_scale'])))))
        assert bits(native)==bits(expected),(fraction,dt,active,native,expected)
        return native
    clocks=[]
    for active in [False,True]:
        for fraction in [0,.001,.2,.5,.999,1]:
            for dt in [0,1/240,1/120,1/60,1/30,.05,.2,1,2]:
                result=update(fraction,dt,active);clocks.append(dict(initial=fraction,dt=dt,active=active,result=result,bits=bits(result)))
    cycles=[]
    for fps in [30,60,120,240]:
        fraction=0.;samples=[]
        for active,frames in [(True,2*fps),(False,fps),(True,fps),(False,2*fps)]:
            for frame in range(frames):fraction=update(fraction,1/fps,active);samples.append(fraction)
        cycles.append(dict(fps=fps,frames=len(samples),samples=samples))
    rates=[]
    # Runtime rate properties are protected storage. This bounded window starts
    # after their original reads, with explicit fixtures; curve VM remains real.
    for base,maximum in [(6,6),(6,15),(4,11)]:
        for fraction in np.linspace(0,1,257,dtype='f4'):
            fraction=float(fraction);u.mem_write(runtime+0x1318,struct.pack('<f',fraction))
            for reg,value in [(x.UC_X86_REG_RSP,stack),(x.UC_X86_REG_RBX,source_base),(x.UC_X86_REG_RDI,runtime)]:u.reg_write(reg,value)
            for reg,value in [(x.UC_X86_REG_XMM0,maximum),(x.UC_X86_REG_XMM6,1),(x.UC_X86_REG_XMM7,maximum),(x.UC_X86_REG_XMM8,1),(x.UC_X86_REG_XMM9,1),(x.UC_X86_REG_XMM10,base)]:xmm(u,reg,value)
            u.emu_start(BASE+0x6f01c5,BASE+0x6f023c,count=10000)
            native=scalar(u,x.UC_X86_REG_XMM0)
            blend=vector_evaluate(profile['source_rpm_curve']['expression'],{'spin_fraction':fraction})[0]
            blend=min(max(blend,0),1);blend=0 if blend<profile['rate_threshold'] else blend
            expected=f32(f32(f32(maximum-base)*blend)+base)
            assert bits(native)==bits(expected),(base,maximum,fraction,native,expected)
            rates.append(dict(base=base,maximum=maximum,fraction=fraction,expected=native,bits=bits(native)))
    parts={}
    for rva in [0x6ee150,0x6eff30,0x6e7920,0x6eb200,0x6e5990,0x6f9d90]:
        rows=index.dump(rva,out/f'current-{rva:08X}.asm');parts[f'{rva:08X}']=[dict(start=f'{a:08X}',end=f'{b:08X}',sha256=sha(index.image[a:b])) for a,b,_ in rows]
    report=dict(status='passed',schema=1,current_image_sha256=index.sha256,profile=profile,identity=identity[0],registration=registration,
        verified_instructions=checks,getter_cases=len(getters),scalar_vm_cases=len(vm_cases),clock_cases=len(clocks),continuous_cycle_frames=sum(r['frames']for r in cycles),rate_cases=len(rates),
        native_phase_entry_cases=len(phase_cases),native_phase_decision_cases=len(phase_decisions),
        all_f32_results_bit_exact=True,native_instructions_unmodified=True,
        full_native_engine_executed=False,stubs=['1AAE150 security cookie only'],
        controlled_inputs=['Native phase1 versus other phase','Rate properties0/1 after protected reads','Original external multiplicative modifiers=1'],
        original_rate_properties=dict(initialization='006E7B70..006E7C39 maps serialized+10+i*20 to runtime+E0+i*38',
            selected_translator_base=profile['base_rate_per_second'],selected_translator_maximum=profile['original_unmodified_max_rate_per_second'],
            maximum_perk_modifier_recovered=False,maximum_supplement_kept_separate=True),
        getters=getters,phase_entries=phase_cases,phase_decisions=phase_decisions,scalar_vm=vm_cases,clocks=clocks,cycles=cycles,rates=rates,native_function_parts=parts)
    write(out/'report.json',report);write(out/'production-fixtures.json',dict(schema=1,profile=profile,clock_cases=clocks,rate_cases=rates))
    print('BUSINESS_CURRENT_SPIN passed',len(getters),'getter',len(vm_cases),'VM',len(clocks),'clock',len(rates),'rate',sum(r['frames']for r in cycles),'cycle frames')
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('--out',type=Path,required=True);a=p.parse_args();run(a.root,a.out)
