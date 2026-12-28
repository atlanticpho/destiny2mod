"""Execute the native dispatcher/all seven interpolation kernels against Python.

Only CRT expf/cosf/sinf/sqrtf are supplied by host math. Original static SIMD
initializers, branching, integration, velocity writes and completion execute.
The latest 16-byte descriptor extension is removed explicitly; this is old-code
compatibility evidence, not a claim of latest-executable or scheduler execution.
"""
import argparse
import math
import struct
from pathlib import Path
from check_hud_graphics_native import NativeVm,IMAGE_SHA
from source_animation_parameters import decode
from source_parameter_interpolation import decode_interpolator,step_state,f32
from source_motion import read,write


class NativeInterpolation:
    def __init__(self,image):
        import capstone
        from unicorn import UC_HOOK_CODE
        self.vm=vm=NativeVm(image);u=vm.uc;r=vm.reg
        md=capstone.Cs(capstone.CS_ARCH_X86,capstone.CS_MODE_64);md.detail=True
        self.initializers=[]
        for rva in range(0x61150,0x613C0,0x10):
            instructions=list(md.disasm(bytes(u.mem_read(vm.base+rva,17)),vm.base+rva))[:3]
            if len(instructions)!=3 or instructions[2].mnemonic!='ret':continue
            if not all(i.mnemonic in ('movaps','movdqa') for i in instructions[:2]):continue
            src,dst=instructions[0].operands[1],instructions[1].operands[0]
            if src.mem.base!=capstone.x86.X86_REG_RIP or dst.mem.base!=capstone.x86.X86_REG_RIP:
                raise ValueError('Changed SIMD initializer addressing')
            source=instructions[0].address+instructions[0].size+src.mem.disp-vm.base
            target=instructions[1].address+instructions[1].size+dst.mem.disp-vm.base
            if not(0x1B91000<=source<0x1F11000 and 0x267ABB0<=target<0x267ADA0):
                raise ValueError('Changed SIMD initializer bounds')
            self._call(rva)
            self.initializers.append(dict(function=f'{rva:08X}',source=f'{source:08X}',destination=f'{target:08X}'))
        self.crt_calls={};self.hooks=[]
        for index,(thunk,name,function) in enumerate([(0x187e95e,'expf',math.exp),
                    (0x187e958,'cosf',math.cos),(0x187e964,'sinf',math.sin),(0x187e96a,'sqrtf',math.sqrt)]):
            code=bytes(u.mem_read(vm.base+thunk,6))
            if code[:2]!=b'\xff\x25':raise ValueError('CRT import thunk changed')
            iat=vm.base+thunk+6+struct.unpack_from('<i',code,2)[0]
            stub=vm.heap+0xff00+index*16;u.mem_write(stub,b'\xc3');u.mem_write(iat,struct.pack('<Q',stub))
            def hook(uc,address,size,user,fn=function,n=name):
                value=struct.unpack('<f',(uc.reg_read(r.UC_X86_REG_XMM0)&0xffffffff).to_bytes(4,'little'))[0]
                result=f32(fn(value));self.crt_calls[n]=self.crt_calls.get(n,0)+1
                uc.reg_write(r.UC_X86_REG_XMM0,int.from_bytes(struct.pack('<f',result),'little'))
            self.hooks.append(u.hook_add(UC_HOOK_CODE,hook,begin=stub,end=stub))

    def _call(self,rva):
        vm=self.vm;u=vm.uc;r=vm.reg;rsp=vm.stack+0xf0008
        u.mem_write(rsp,struct.pack('<Q',vm.stop));u.reg_write(r.UC_X86_REG_RSP,rsp)
        u.emu_start(vm.base+rva,vm.stop,count=100000)
        if u.reg_read(r.UC_X86_REG_RIP)!=vm.stop:raise ValueError('Native interpolation did not return')

    def run(self,spec,before,target,dt,velocity=None):
        vm=self.vm;u=vm.uc;r=vm.reg
        serialized=bytes.fromhex(spec['bytes_hex']);descriptor=serialized[:8]+serialized[24:]
        b=bytearray(0x4000);b[0x100:0x100+len(descriptor)]=descriptor
        for off,value in ((0x200,before),(0x300,target),(0x400,[dt]*4),(0x600,velocity or [0.]*4)):
            struct.pack_into('<4f',b,off,*value)
        u.mem_write(vm.heap,bytes(b));rsp=vm.stack+0xf0008
        u.mem_write(rsp+0x28,struct.pack('<QQQ',vm.heap+0x300,vm.heap+0x600,vm.heap+0x700))
        for reg,arg in ((r.UC_X86_REG_RCX,vm.heap+0x500),(r.UC_X86_REG_RDX,vm.heap+0x100),
                        (r.UC_X86_REG_R8,vm.heap+0x400),(r.UC_X86_REG_R9,vm.heap+0x200)):
            u.reg_write(reg,arg)
        self._call(0x599020)
        return dict(value=list(struct.unpack('<4f',u.mem_read(vm.heap+0x500,16))),
                    velocity=list(struct.unpack('<4f',u.mem_read(vm.heap+0x600,16))),
                    active=bool(u.mem_read(vm.heap+0x700,1)[0]))


def check(root,image):
    root=Path(root);report=read(root/'converted/source_animation_parameters.json')
    raw=(root/'source/player_layers/raw'/(report['tag']+'.bin')).read_bytes()
    program=decode(raw,report['tag'],report['owner']);native=NativeInterpolation(image);cases=[]
    def compare(key,spec,before,target,dt,velocity):
        actual=native.run(spec,before,target,dt,velocity);expected=step_state(spec,before,target,dt,velocity)
        error=max(abs(a-b) for group in ('value','velocity') for a,b in zip(actual[group],expected[group]))
        scale=max(1.,*(abs(v) for group in ('value','velocity') for v in actual[group]))
        if error>3e-6*scale or actual['active']!=expected['active']:
            raise AssertionError((key,spec['mode'],dt,before,target,velocity,actual,expected,error))
        cases.append(dict(parameter=key,mode=spec['mode'],delta_time=dt,maximum_error=error,active=actual['active']))
        return expected
    modes=set();parameter_count=0
    for key,row in program['parameters'].items():
        info=row.get('interpolation')
        if not info:continue
        spec=decode_interpolator(raw,info['offset'],info['schema'])
        if not spec:continue
        parameter_count+=1;modes.add(spec['mode'])
        before=[0.,1.,-.5,.75];target=[1.,0.,.75,-.25]
        for velocity in ([0.]*4,[1.,-2.,-.25,.5]):
            for dt in (0.,1e-5,1/144,1/60,1/30,.25):compare(key,spec,before,target,dt,velocity)
        state=dict(value=before,velocity=[0.]*4)
        for frame in range(120):
            target=[1.,0.,.75,-.25] if frame<60 else [-.25,.75,0.,1.]
            state=compare(key,spec,state['value'],target,1/60,state['velocity'])
        compare(key,spec,[.99995]*4,[1.]*4,1/60,[0.]*4)
    source_cases=len(cases)
    # Native branch fixtures cover legal descriptors absent from this weapon:
    # velocity reset, zero acceleration, critical/over damping and zero frequency.
    # These are test inputs, never exported as weapon settings.
    fixtures=[(3,[1,44.44444]),(3,[0,0.]),(4,[1,3.,12.]),(4,[0,0.,0.]),
              (4,[0,0.,12.]),(5,[0.,1.]),(5,[1.,2.]),(5,[1.4,2.]),
              (5,[1.,0.]),(5,[.5,0.]),(5,[2.,0.]),(5,[.9999,2.]),(5,[1.0001,2.])]
    for index,(mode,values) in enumerate(fixtures):
        blob=bytearray(24+len(values)*4);struct.pack_into('<I',blob,0,mode)
        for n,value in enumerate(values):
            struct.pack_into('<I' if mode in (3,4) and n==0 else '<f',blob,24+n*4,value)
        spec=decode_interpolator(blob,0,f'{0x808095BB-mode:08X}')
        for velocity in ([0.]*4,[.2,-.3,-2.,1.]):
            state=dict(value=[0.,1.,-.5,.75],velocity=velocity)
            for frame in range(120):
                target=[1.,0.,.75,-.25] if frame<60 else [-.25,.75,0.,1.]
                state=compare(f'branch_fixture:{index}',spec,state['value'],target,1/60,state['velocity'])
    return dict(source_program_sha256=program['sha256'],image_sha256=IMAGE_SHA,
                native_functions=['00599020','00591B80','00591890','00591A80','00591700','00591C30','00591D00','00591960'],
                static_initializers=native.initializers,interpolated_parameters=parameter_count,modes=sorted(modes),cases=cases,
                source_case_count=source_cases,branch_fixture_count=len(fixtures),branch_case_count=len(cases)-source_cases,
                crt_host_calls=native.crt_calls,native_interpolation_executed=True,
                explicit_compatibility_adapter=True,full_scheduler_executed=False,
                latest_executable_parity_verified=False,runtime_installed=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--image',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();result=check(a.root,a.image);write(a.output,result)
    print('PASS',len(result['cases']),'source interpolation cases; modes',result['modes'])
