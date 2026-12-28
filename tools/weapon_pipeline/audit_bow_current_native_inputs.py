"""Current 245048 bow type/selector join and unmodified native getter oracle.

Only protected bound-scalar reads and the security-cookie helper are stubs.
Scalar values and native state/timestamps are explicit controlled fixtures;
this does not claim the complete native input/state machine ran in Minecraft.
"""
import argparse
import struct
from pathlib import Path
import numpy as np
import unicorn as uc
from unicorn import x86_const as x
from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
from source_bow_native_inputs import discover
from source_motion import write,sha


class GetterOracle:
    def __init__(self,index):
        self.u=uc.Uc(uc.UC_ARCH_X86,uc.UC_MODE_64);self.index=index
        self.u.mem_map(BASE,(len(index.image)+4095)&~4095);self.u.mem_write(BASE,index.image)
        self.heap=0x10000000;self.stack=0x20000000;self.stop=0x30000000
        for at in [self.heap,self.stack,self.stop]:self.u.mem_map(at,0x10000)
        self.u.mem_write(self.stop,b'\xf4');self.scalar={}
        def hook(u,address,size,data):
            if address==BASE+0x845f10:
                pointer=u.reg_read(x.UC_X86_REG_RCX);value=self.scalar[pointer]
                u.reg_write(x.UC_X86_REG_XMM0,int.from_bytes(struct.pack('<f',value)+bytes(12),'little'));self.ret()
            elif address==BASE+0x1aae150:self.ret()
            elif address==BASE+0x340e10:
                pointer=u.reg_read(x.UC_X86_REG_RCX);u.mem_write(pointer,bytes(8));u.reg_write(x.UC_X86_REG_RAX,pointer);self.ret()
        self.u.hook_add(uc.UC_HOOK_CODE,hook)
    def ret(self):
        rsp=self.u.reg_read(x.UC_X86_REG_RSP);address=struct.unpack('<Q',self.u.mem_read(rsp,8))[0]
        self.u.reg_write(x.UC_X86_REG_RSP,rsp+8);self.u.reg_write(x.UC_X86_REG_RIP,address)
    def call(self,rva,state,elapsed,durations):
        self.u.mem_write(self.heap,bytes(0x1000));self.u.mem_write(self.heap+0x1f0,bytes([state]))
        ticks=int(elapsed*673200);retained=int(elapsed*.7*673200)
        self.u.mem_write(self.heap+0x200,struct.pack('<QQ',ticks,retained))
        self.scalar={self.heap+offset:duration for offset,duration in zip([0x20,0x58,0x90],durations)}
        rsp=self.stack+0xf008;self.u.mem_write(rsp,struct.pack('<Q',self.stop))
        self.u.reg_write(x.UC_X86_REG_RSP,rsp);self.u.reg_write(x.UC_X86_REG_RCX,self.heap);self.u.reg_write(x.UC_X86_REG_RDX,self.heap+0x1000)
        self.u.reg_write(x.UC_X86_REG_RAX,0);self.u.emu_start(BASE+rva,self.stop,count=10000)
        if self.u.reg_read(x.UC_X86_REG_RIP)!=self.stop:raise ValueError('Current getter failed to return')
        value=list(struct.unpack('<4f',self.u.mem_read(self.heap+0x1000,16)))
        return value,self.u.reg_read(x.UC_X86_REG_RAX)&0xff,ticks,retained


def run(roots,out):
    out=Path(out);out.mkdir(parents=True,exist_ok=True);index=CurrentNativeIndex()
    identity=index.type_identity(0x80802ce8)
    if len(identity)!=1:raise ValueError('Current native charge type identity is ambiguous')
    registration=next(r for r in registrations(index,0xfa4421,0xfa6168) if int(r['descriptor'],16)==int(identity[0]['descriptor'],16))
    expected={5:0xbd13c0,7:0xbd0df0,8:0xbd0290,9:0xbd0fb0}
    functions=[]
    for selector,rva in expected.items():
        method=registration['methods'][selector]
        if int(method['callback'],16)!=BASE+rva or method['signature']!='6D775512':raise ValueError('Changed current getter registry')
        parts=index.dump(rva,out/f'getter-{selector}.asm')
        functions.append(dict(selector=selector,rva=f'{rva:08X}',sha256=sha(b''.join(index.image[a:b] for a,b,c in parts))))
    for rva in [0xbd03b0,0xbd17c0,0xbd13f0,0xbd0ce0]:index.dump(rva,out/f'lifecycle-{rva:08X}.asm')
    epsilon=struct.unpack_from('<f',index.image,0x219fc04)[0]
    if struct.unpack_from('<I',index.image,0x219fc04)[0]!=0x38d1b717:raise ValueError('Changed current zero-duration threshold')
    if struct.unpack_from('<f',index.image,0x21ddf04)[0]!=673200:raise ValueError('Changed native time scale')
    oracle=GetterOracle(index);cases=[]
    def ratio(n,d):return 0. if abs(d)<epsilon else float(np.clip(np.float32(n)/np.float32(d),0,1))
    for durations in [(1,7,0),(.5,2,.25),(0,0,0),(1,.00001,.00001)]:
        for state in range(9):
            for elapsed in [0,.01,.25,.5,1,1.1,2,4.5,8,9]:
                for selector,rva in expected.items():
                    value,valid,ticks,retained=oracle.call(rva,state,elapsed,durations)
                    seconds=np.float32(ticks)/np.float32(673200);retained_seconds=np.float32(retained)/np.float32(673200)
                    d0,d1,d2=map(np.float32,durations)
                    wanted={5:ratio(retained_seconds if state in (0,7) else seconds,d0),
                        7:ratio(np.float32(seconds-d0),d1) if state==4 else 0,
                        8:1 if state==6 else ratio(np.float32(seconds-np.float32(d0+d1)),d2) if state==5 else 0,
                        9:1 if state==8 else 0}[selector]
                    wanted_valid={5:state not in (0,1,2,7),7:state==4,8:state==5,9:state==8}[selector]
                    if any(struct.pack('<f',v)!=struct.pack('<f',wanted) for v in value) or valid!=wanted_valid:
                        raise AssertionError((selector,state,elapsed,durations,value,valid,wanted,wanted_valid))
                    cases.append(dict(selector=selector,state=state,elapsed=elapsed,durations=durations,value=value,valid=bool(valid)))
    profiles=[dict(root=str(root),profile=discover(root)) for root in roots]
    report=dict(status='passed',current_image_sha256=index.sha256,type_identity=identity[0],registration=registration,functions=functions,
        controlled_native_getter_cases=len(cases),cases=cases,profiles=profiles,all_f32_results_bit_exact=True,
        stubs=['845F10 protected bound-scalar read returns explicit fixture; not an external stat producer proof','1AAE150 security cookie','340E10 initializes zero duration'],
        native_time_conversion_executed=True,full_native_lifecycle_executed=False,
        lifecycle_static_evidence=['BD03B0 cases3/4/5/6 and8','BD17C0 enters8, subtracts duration0*source+98','BD03B0 state8 subtracts duration0*source+A0*dt and waits source+A4 at zero','BD13F0 normal cancellation/retained elapsed differs from interrupt8'],
        adapter_boundary='MC explicit interrupt/cancel maps to state8; release/discharge maps to0. Original external callers choosing BD17C0 versus BD13F0 are not recovered.')
    write(out/'report.json',report);print('BOW_CURRENT_NATIVE_GETTERS passed',len(cases));return report


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('roots',nargs='+');p.add_argument('--out',required=True);a=p.parse_args();run(a.roots,a.out)
