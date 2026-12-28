"""Check original dependency append/evaluation against each source cap program.

Executes 5790A0 with the real adapted expression and explicit producer values.
The producer object is a fixture: this does not identify the gameplay writer
of parent.fp_iron_sight or install a Minecraft controller.
"""
import argparse
import hashlib
import math
import struct
from pathlib import Path
from unicorn import UC_HOOK_CODE
from check_hud_graphics_native import NativeVm,IMAGE_SHA,ADAPTER
from hud_graphics import vector_evaluate
from source_motion import read,write


def audit(rows,image):
    vm=NativeVm(image);u=vm.uc;r=vm.reg
    source,fixture=0x1a0000000,0x1b0000000
    u.mem_map(source,0x200000);u.mem_map(fixture,0x10000)
    u.mem_write(vm.base+0x2439c70,struct.pack('<Q',fixture))
    u.mem_write(fixture,struct.pack('<Q',fixture+0x100))
    u.mem_write(fixture+0x108,struct.pack('<Q',source))
    state,output,arguments=fixture+0x1000,fixture+0x2000,fixture+0x3000
    # The recovered image's CRT memcpy thunk targets an unmapped DLL. Model
    # only that standard byte copy, leaving all dependency and VM code native.
    def crt_copy(uc,address,size,unused):
        if address!=vm.base+0x187e85c:return
        dest=u.reg_read(r.UC_X86_REG_RCX);src=u.reg_read(r.UC_X86_REG_RDX);count=u.reg_read(r.UC_X86_REG_R8)
        if count>256:raise ValueError('Unexpected native argument copy size')
        u.mem_write(dest,bytes(u.mem_read(src,count)));u.reg_write(r.UC_X86_REG_RAX,dest)
        rsp=u.reg_read(r.UC_X86_REG_RSP);ret=struct.unpack('<Q',u.mem_read(rsp,8))[0]
        u.reg_write(r.UC_X86_REG_RSP,rsp+8);u.reg_write(r.UC_X86_REG_RIP,ret)
    handle=u.hook_add(UC_HOOK_CODE,crt_copy)
    seen=set();cases=0;failures=[];sources=[];maximum=0.
    for row in rows:
        if row['status']!='decoded' or row['source_sha256'] in seen:continue
        seen.add(row['source_sha256']);raw=Path(row['source_path']).read_bytes()
        if hashlib.sha256(raw).hexdigest()!=row['source_sha256']:raise ValueError('Source changed')
        if len(raw)>0x100000:raise ValueError('Resource exceeds mapped view')
        for name,curve in row['spring']['cap_expressions'].items():
            if len(curve['dependencies'])>8:raise ValueError('Too many dependencies for fixture')
            adapted=bytearray(raw);at=curve['offset']
            code_at=at+24+struct.unpack_from('<q',raw,at+8)[0]
            for instruction in curve['instructions']:
                op=instruction['opcode'];adapted[code_at+instruction['offset']]=ADAPTER.get(op,op)
            u.mem_write(source,bytes(adapted));sources.append(dict(component=row['component'],name=name,
                sha256=row['source_sha256'],offset=at,dependencies=curve['dependencies']))
            for clock in (0.,.125,17.):
                for dependency in (-.25,0.,.25,1.,1.25):
                    u.mem_write(state,bytes(0x800))
                    u.mem_write(state,struct.pack('<IIQ',1,0,curve['owner']['offset']))
                    u.mem_write(state+0x20,struct.pack('<Qq',len(curve['dependencies']),0x100))
                    values={'native_clock':clock}
                    for index,link in enumerate(curve['dependencies']):
                        producer=0x100000+index*0x100;binding=state+0x100+index*0x60
                        u.mem_write(binding+0x70,struct.pack('<IIQ',1,0,producer))
                        u.mem_write(binding+0x88,struct.pack('<I',0))
                        u.mem_write(source+producer+0x50,struct.pack('<Qq',1,0x18))
                        value=dependency+index*.01;values[link['input_name']]=value
                        u.mem_write(source+producer+0x80,struct.pack('<4f',*([value]*4)))
                    u.mem_write(arguments,struct.pack('<4f',*([clock]*4)))
                    rsp=vm.stack+0xf0008;u.mem_write(rsp,struct.pack('<Q',vm.stop))
                    for reg,value in ((r.UC_X86_REG_RSP,rsp),(r.UC_X86_REG_RCX,state),
                        (r.UC_X86_REG_RDX,output),(r.UC_X86_REG_R8,arguments),(r.UC_X86_REG_R9,1)):
                        u.reg_write(reg,value)
                    try:u.emu_start(vm.base+0x5790a0,vm.stop,count=100000)
                    except Exception as error:
                        raise RuntimeError(f"Native cap failed at {u.reg_read(r.UC_X86_REG_RIP):#x}: {row['component']}/{name}") from error
                    if u.reg_read(r.UC_X86_REG_RIP)!=vm.stop:raise ValueError('Native cap did not return')
                    native=struct.unpack('<4f',u.mem_read(output,16))
                    expected=vector_evaluate(curve['expression'],values);cases+=1
                    if not all(math.isfinite(v) for v in expected):expected=[0.]*4
                    error=max(abs(a-b) for a,b in zip(native,expected));maximum=max(error,maximum)
                    if not all(math.isfinite(a) and abs(a-b)<=1e-6*max(1,abs(b)) for a,b in zip(native,expected)):
                        failures.append(dict(component=row['component'],name=name,values=values,native=native,expected=expected))
    u.hook_del(handle)
    return dict(image_sha256=IMAGE_SHA,entry_rva='005790A0',cases=cases,sources=sources,
        max_absolute_error=maximum,failures=failures,
        fixture_inputs=['clock','dependency_producer_values'],modeled_external_calls=['CRT memcpy 0187E85C'],gameplay_dependency_writer_bound=False,
        latest_native_execution_verified=False,runtime_installed=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('report',type=Path)
    p.add_argument('--image',type=Path,required=True);p.add_argument('--output',type=Path,required=True);a=p.parse_args()
    result=audit(read(a.report),a.image);write(a.output,result)
    print('cap cases',result['cases'],'max error',result['max_absolute_error'],'failures',len(result['failures']))
    if result['failures']:raise SystemExit(1)
