"""Compare full SK2999 transition/opacity functions with the portable evaluator.

The resource-manager fixture resolves a local synthetic curve resource. These
are algorithm tests, not a claim to have extracted a weapon's camera resource.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import random
import struct
from pathlib import Path
from check_hud_graphics_native import NativeVm,IMAGE_SHA
from hud_transition import decode_scalar_curve,advance_sk2999,opacity_pair_sk2999,sample_sk2999
from source_motion import write


def curve_resource(codes,constants):
    data=bytearray(0x1000)
    for n,(code,values) in enumerate(zip(codes,constants)):
        header=(0x158,0x190)[n];start=0x400+n*0x400;cons=start+0x100
        struct.pack_into('<Qq',data,header,len(code),start-header-24)
        struct.pack_into('<I',data,start-16,len(code));struct.pack_into('<I',data,start-8,0x80800009)
        data[start:start+len(code)]=bytes(code)
        struct.pack_into('<Qq',data,header+16,len(values),cons-(header+16)-24)
        struct.pack_into('<I',data,cons-16,len(values));struct.pack_into('<I',data,cons-8,0x80800090)
        for j,value in enumerate(values):struct.pack_into('<4f',data,cons+16*j,*value)
    return data


class NativeTransition(NativeVm):
    def call(self,entry):
        rsp=self.stack+0xf0008
        self.uc.mem_write(rsp,struct.pack('<Q',self.stop));self.uc.reg_write(self.reg.UC_X86_REG_RSP,rsp)
        self.uc.reg_write(self.reg.UC_X86_REG_RCX,self.heap)
        self.uc.emu_start(self.base+entry,self.stop,count=100000)
        if self.uc.reg_read(self.reg.UC_X86_REG_RIP)!=self.stop:raise ValueError('Native transition did not return')

    def advance(self,phase,delta,duration,target):
        self.uc.mem_write(self.heap,bytes(0x100))
        self.uc.mem_write(self.heap+0x50,struct.pack('<B3xff',bool(target),duration,phase))
        self.uc.reg_write(self.reg.UC_X86_REG_XMM1,int.from_bytes(struct.pack('<f',delta),'little'))
        self.call(0xdecd90)
        return dict(phase=struct.unpack('<f',self.uc.mem_read(self.heap+0x58,4))[0],
                    active=bool(self.uc.reg_read(self.reg.UC_X86_REG_RAX)&255))

    def opacity(self,phase,resource):
        data=bytearray(0x8000)
        struct.pack_into('<I',data,0,0)
        struct.pack_into('<q',data,8,-0x4000)
        struct.pack_into('<f',data,0x58,phase)
        if resource is None:struct.pack_into('<I',data,0,0xffffffff)
        else:data[0x2000:0x2000+len(resource)]=resource
        struct.pack_into('<Q',data,0x5000,self.heap+0x5100)
        struct.pack_into('<Q',data,0x5108,self.heap+0x6000)
        struct.pack_into('<I',data,0x5130,0x40)
        self.uc.mem_write(self.heap,bytes(data))
        self.uc.mem_write(self.base+0x2439c70,struct.pack('<Q',self.heap+0x5000))
        result=[]
        for entry in (0xde4d10,0xde52d0):
            self.call(entry)
            result.append(struct.unpack('<f',(self.uc.reg_read(self.reg.UC_X86_REG_XMM0)&0xffffffff).to_bytes(4,'little'))[0])
        return tuple(result)

    def display(self,weights):
        self.uc.mem_write(self.heap,bytes(0x10000))
        self.uc.reg_write(self.reg.UC_X86_REG_RBX,self.heap)
        self.uc.reg_write(self.reg.UC_X86_REG_RDI,self.heap+0x8000)
        for register,value in zip((self.reg.UC_X86_REG_XMM7,self.reg.UC_X86_REG_XMM6),weights):
            self.uc.reg_write(register,int.from_bytes(struct.pack('<f',value),'little'))
        # Stop before callbacks when the selected program changes; callbacks
        # rebuild external state and are outside this numerical comparison.
        for first,last in ((0xd9b5d5,0xd9b63a),(0xd9b657,0xd9b66f)):
            self.uc.emu_start(self.base+first,self.base+last,count=1000)
            if self.uc.reg_read(self.reg.UC_X86_REG_RIP)!=self.base+last:raise ValueError('Native visibility block did not finish')
        display=self.uc.mem_read(self.heap+0x6cd0,1)[0]
        return dict(weights=list(weights),slot=self.uc.mem_read(self.heap+0x85f4,1)[0],
                    display_slot=None if display==255 else display,
                    opacity=struct.unpack('<f',self.uc.mem_read(self.heap+0x674,4))[0])


def check(image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    native=NativeTransition(image);rng=random.Random(20261001);failures=[];phase_cases=0;opacity_cases=0;display_cases=0
    for phase in (0,0.1,0.5,0.999,1):
        for duration in (-1,0,0.1,1):
            for target in (False,True):
                for delta in (0,1/60,0.25):
                    expected=native.advance(phase,delta,duration,target)
                    actual=advance_sk2999(phase,delta,duration,target);phase_cases+=1
                    if actual!=expected:failures.append(dict(kind='phase',inputs=[phase,delta,duration,target],actual=actual,expected=expected))
    # Both scalar curve layouts and endpoint overrides are exercised, including
    # curves that intentionally do not form a complementary linear fade.
    cases=[None,
           curve_resource([[0x34,0,0x3c,0,2,0x3e,0],[0x3c,0,0x3e,0]],[[[1]*4],[]]),
           curve_resource([[0x34,0,0x3e,0],[0x34,0,0x3e,0]],[[[-2]*4],[[3]*4]]),
           curve_resource([[0x3c,0,0x3c,0,3,0x3e,0],[0x34,0,0x3c,0,2,0x3e,0]],[[],[[0.75]*4]]),
           curve_resource([[0x34,0,0x34,1,4,0x3e,0],[0x3c,0,0x3e,0]],[[[1]*4,[0,1,1,1]],[]])]
    for data in cases:
        curves=None if data is None else [decode_scalar_curve(data,p,'sk2999') for p in (0x158,0x190)]
        for phase in [0,0.00001,0.25,0.5,0.75,0.99999,1]+[rng.random() for _ in range(20)]:
            expected=native.opacity(phase,data);actual=opacity_pair_sk2999(phase,curves);opacity_cases+=1
            if actual!=expected:failures.append(dict(kind='opacity',phase=phase,actual=actual,expected=expected))
            expected_display=native.display(expected);actual_display=sample_sk2999(phase,curves);display_cases+=1
            if actual_display!=expected_display:failures.append(dict(kind='display',phase=phase,actual=actual_display,expected=expected_display))
    return dict(native_build='SK2999',native_image_sha256=IMAGE_SHA,phase_entry='00DECD90',
                opacity_entries=['00DE4D10','00DE52D0'],scalar_entry='003B9FE0',
                phase_cases=phase_cases,opacity_cases=opacity_cases,display_cases=display_cases,failures=failures,
                fixture='synthetic source curves; resource-manager record injected; native functions execute in full',
                weapon_resource_ownership_verified=False,gameplay_state_binding_verified=False,latest_native_execution_verified=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--image',type=Path,required=True)
    p.add_argument('--output',type=Path,required=True);a=p.parse_args()
    report=check(a.image);write(a.output,report)
    print({key:report[key] for key in ('phase_cases','opacity_cases','display_cases','failures')})
    if report['failures']:raise SystemExit(1)
