"""Execute the SK2999 ordered translation operators and conditional gate.

Literal operands execute E83C40; arithmetic, zero handling, multi-output writes
and the E85B50 gate are native. Only property-address and player lookup services
are fixture callbacks. This does not identify the gameplay meaning of flag 38C.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import hashlib
import json
import struct
from pathlib import Path
from unicorn import Uc,UC_ARCH_X86,UC_MODE_64,UC_HOOK_CODE
from unicorn.x86_const import *
from audit_native_recoil_math import BASE,SHA
from source_recoil_math import f32
from source_translation_expressions import evaluate


def audit(image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    blob=Path(image).read_bytes()
    if hashlib.sha256(blob).hexdigest()!=SHA:raise ValueError('Unsupported native image')
    u=Uc(UC_ARCH_X86,UC_MODE_64)
    u.mem_map(BASE,(len(blob)+4095)&~4095);u.mem_write(BASE,blob)
    mem,stack,stop=0x50000000,0x51000000,0x52000000
    for address in (mem,stack,stop):u.mem_map(address,0x10000)
    record=mem;outputs=mem+0x2000;callback=mem+0xf000
    registry,slots,entity,player=mem+0x3000,mem+0x3100,mem+0x4000,mem+0x8000
    u.mem_write(BASE+0x2439c70,struct.pack('<Q',registry))
    u.mem_write(registry,struct.pack('<Q',slots))
    u.mem_write(slots+8,struct.pack('<Q',entity))
    u.mem_write(player+0x3198,struct.pack('<i',1))
    # Zero stride in the registry fixture makes the valid handle 1 resolve to
    # entity. Native handle decoding and the byte +38C branch still execute.
    writes=[]
    boundary=[None]
    def hook(uc,address,size,user):
        if address==boundary[0]:u.emu_stop();return
        if address==callback:
            index=struct.unpack('<i',u.mem_read(u.reg_read(UC_X86_REG_RDX)+4,4))[0]
            if index not in (0,1,2,3):raise ValueError('Unexpected target property')
            writes.append(index);u.reg_write(UC_X86_REG_RAX,outputs+4*index)
        elif address==BASE+0x12c3a70:u.reg_write(UC_X86_REG_RAX,0)
        elif address==BASE+0xb715e0:u.reg_write(UC_X86_REG_RAX,player)
        elif address==BASE+0x13128d0:u.reg_write(UC_X86_REG_RAX,mem+0xe000)
        else:return
        sp=u.reg_read(UC_X86_REG_RSP);ret=struct.unpack('<Q',u.mem_read(sp,8))[0]
        u.reg_write(UC_X86_REG_RSP,sp+8);u.reg_write(UC_X86_REG_RIP,ret)
    u.hook_add(UC_HOOK_CODE,hook)
    def invoke(kind,operation,args,flag=False,owner=-1,count=4):
        u.mem_write(record,bytes(0x1000));u.mem_write(outputs,struct.pack('<4f',99,99,99,99))
        u.mem_write(entity+0x38c,bytes([int(flag)]));writes.clear()
        sp=stack+0xff08;u.mem_write(sp,bytes(0x60));u.mem_write(sp,struct.pack('<Q',stop))
        for reg in (UC_X86_REG_RCX,UC_X86_REG_RDX,UC_X86_REG_R8):u.reg_write(reg,0)
        u.reg_write(UC_X86_REG_RSP,sp);u.reg_write(UC_X86_REG_R9,record)
        if kind=='scalar':
            struct.pack_into('<I',buf:=bytearray(0x50),0xc,operation)
            for i,value in enumerate(args):struct.pack_into('<f',buf,0x20+20*i,value)
            u.mem_write(record,bytes(buf))
            u.mem_write(sp+0x28,struct.pack('<i',owner))
            u.mem_write(sp+0x30,struct.pack('<QQ',callback,0))
            rva=0xe86390
        else:
            # Two native arrays: destinations (12-byte identifiers) and inputs
            # (20-byte operands). Their latest widths differ and are not copied.
            u.mem_write(record,struct.pack('<QQQQII',count,0x100-0x18,len(args),0x200-0x28,operation,0))
            for i in range(count):u.mem_write(record+0x100+12*i,struct.pack('<iii',2,i,-1))
            for i,value in enumerate(args):u.mem_write(record+0x210+20*i,struct.pack('<f',value))
            u.mem_write(sp+0x28,struct.pack('<QQ',callback,0));rva=0xe867e0
        u.emu_start(BASE+rva,stop,count=20000)
        if u.reg_read(UC_X86_REG_RIP)!=stop:raise ValueError('Translation did not return')
        return list(struct.unpack('<4f',u.mem_read(outputs,16))),list(writes)
    cases=[]
    # E82DE9 (multi operation 1) loads these exact native constants. Keep
    # their bits as evidence, rather than inferring an inverse from the slot.
    complement_constants={rva:struct.unpack_from('<f',blob,rva)[0]
                          for rva in (0x1ba2b80,0x1ba2548,0x1bffb94)}
    if list(complement_constants.values())!=[f32(1.),f32(.05),f32(.95)]:
        raise AssertionError(complement_constants)
    for a in (-2.,0.,.04,.05,.1,.5,.9,.95,1.,2.):
      for count in (0,1,4):
        actual,writes=invoke('multi',1,[a],count=count)
        expected=min(f32(.95),max(f32(.05),f32(1.-f32(a))))
        target=[expected]*count+[99.]*(4-count)
        if actual!=target or writes!=list(range(count)):raise AssertionError((a,actual,target,writes))
        lowered=evaluate(dict(op='bounded_complement',args=[dict(op='constant',value=a)]))
        if lowered!=expected:raise AssertionError((lowered,expected))
        cases.append(dict(kind='multi',operation=1,args=[a],count=count,outputs=actual))
    # Run the native input-kind selector and the actual +12C producer.
    # Mode 1 is mapped to kind 8 by B38130. Other modes use a device provider;
    # the fixture supplies only that provider's kind, without naming devices.
    input_cases=[]
    for mode in (0,1):
      for kind in (0,2,8):
        u.mem_write(BASE+0x2f32740,struct.pack('<I',mode))
        u.mem_write(mem+0xe018,bytes([kind]))
        u.mem_write(player+0x828,struct.pack('<I',0))
        u.mem_write(record+0x12c,b'\x63')
        u.reg_write(UC_X86_REG_RSI,player);u.reg_write(UC_X86_REG_RBP,record)
        u.reg_write(UC_X86_REG_RSP,stack+0xfe00)
        boundary[0]=BASE+0xb799b8
        u.emu_start(BASE+0xb7999c,stop,count=20000)
        if u.reg_read(UC_X86_REG_RIP)!=boundary[0]:raise ValueError('Input kind producer did not return')
        flag=bool(u.mem_read(record+0x12c,1)[0]);expected=mode==1 or kind==8
        if flag!=expected:raise AssertionError((mode,kind,flag))
        boundary[0]=None
        input_cases.append(dict(mode=mode,provider_kind=kind,flag=flag))
    for a,b,c in ((15,5,3),(15,5,1),(0,5,3),(-2,5,3),(15,0,3),(15,-2,3),(.7,.8,2),(15,5,0)):
        for count in (0,1,4):
            actual,writes=invoke('multi',0,[a,b,c],count=count)
            a,b,c=map(f32,(a,b,c))
            expected=f32(1/b) if b else 0.
            if b and c>1 and a>0:expected=f32(expected-f32(f32(1/a)*c))
            target=[expected]*count+[99.]*(4-count)
            if actual!=target or writes!=list(range(count)):raise AssertionError((actual,target,writes))
            lowered=evaluate(dict(op='burst_interval',args=[dict(op='constant',value=v) for v in (a,b,c)]))
            if abs(lowered-expected)>max(1e-6,abs(expected)*2e-6):raise AssertionError((lowered,expected))
            cases.append(dict(kind='multi',operation=0,args=[a,b,c],count=count,outputs=actual))
    for a,b in ((1,2),(.7,.8),(-3,2),(4,-2),(1,0),(0,0)):
        for count in (0,1,4):
            actual,writes=invoke('multi',8,[a,b],count=count)
            expected=f32(f32(a)/f32(b)) if b else 0.
            target=[expected]*count+[99.]*(4-count)
            if actual!=target or writes!=list(range(count)):raise AssertionError((actual,target,writes))
            cases.append(dict(kind='multi',operation=8,args=[a,b],count=count,outputs=actual))
    for operation in (2,4,258):
      for owner,flag in ((-1,False),(0,False),(0,True)):
       for a,b in ((.7,.8),(4,0),(-3,2)):
        actual,writes=invoke('scalar',operation,[a,b,0],flag,owner)
        active=operation!=258 or (owner!=-1 and flag)
        expected=f32(a) if operation==4 else f32(f32(a)*f32(b))
        if actual[0]!=(expected if active else 99.) or writes!=([0] if active else []):
            raise AssertionError((operation,owner,flag,actual,expected,writes))
        cases.append(dict(kind='scalar',operation=operation,owner=owner,flag=flag,active=active,args=[a,b],outputs=actual))
    return dict(image_sha256=SHA,cases=cases,input_kind_cases=input_cases,
        original_functions=['00E86390','00E867E0','00E82CC0','00E83C40','00E85B50'],
        conclusions=dict(multi_8='a / b; exact zero denominator returns zero; same result to every destination',
            multi_0='b == 0 ? 0 : 1/b - (c > 1 and a > 0 ? (1/a)*c : 0)',
            multi_1='float32 clamp(1 - a, 0.05f, 0.95f); E82DE9 original instruction path',
            condition_producer='B7999C sets input +12C when B38130 input kind == 8; B71C84 passes that byte to B72980 entity +38C',
            scalar_258='multiply gated by native owner lookup and resolved entity byte +38C; skipped write preserves previous value'),
        supplied_services=['property address callback','owner-to-player lookup','device provider for non-mode-1 input'],
        native_condition_gameplay_name_verified=False,latest_binary_execution_verified=False,runtime_installed=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('image',type=Path);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();result=audit(a.image);a.output.parent.mkdir(parents=True,exist_ok=True)
    a.output.write_text(json.dumps(result,indent=2)+'\n');print(dict(passed=len(result['cases']),input_kind_passed=len(result['input_kind_cases'])))
