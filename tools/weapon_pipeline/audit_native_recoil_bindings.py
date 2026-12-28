"""Verify reflection correspondence, source-owned limits and leaf accessors.

Leaves may legitimately have no Windows unwind entry. Accept only the pinned
image, exact registered pointers and decoded instructions, not arbitrary byte
matches. This audit does not invent the script caller of a registered method.
"""
import argparse
import hashlib
import struct
from pathlib import Path
from unicorn import UC_HOOK_CODE
from check_hud_graphics_native import NativeVm,IMAGE_SHA
from hud_graphics import f32
from source_motion import read,write


def audit(rows,image):
    vm=NativeVm(image);u=vm.uc;r=vm.reg;b=vm.base
    blob=Path(image).read_bytes()
    reflection=[]
    for name,instance_at,definition_at,identity,instance_type,definition_type,state_offset,definition_offset in (
        ('fraction',0x392ba74,0x392d3a8,0x42da9c98,0x80803c72,0x80803c73,0xef0,0xaf0),
        ('spring',0x392babc,0x392d57c,0x42a22912,0x80803872,0x80803873,0x1590,0x16f0),
        ('spring_planar_cap',0x3939068,0x39a96ac,0x70ac9cb7,0x808089f7,0x808089f8,0x20,0x20),
        ('spring_roll_cap',0x3939074,0x39a96c4,0x55f9e35a,0x808089f7,0x808089f8,0x50,0x78),
        ('spring_phase',0x3939080,0x39a9754,0xbef3282f,0x80803c72,0x80803c73,0xa0,0x208),
        ('spring_timer',0x393908c,0x39a9760,0x1ac05c2f,0x80803c72,0x80803c73,0xd0,0x248)):
        actual_instance=struct.unpack_from('<3I',blob,instance_at)
        actual_definition=struct.unpack_from('<3I',blob,definition_at)
        if actual_instance!=(identity,instance_type,state_offset) or actual_definition!=(identity,definition_type,definition_offset):
            raise ValueError('Native reflection correspondence changed: '+name)
        reflection.append(dict(name=name,field_id=f'{identity:08X}',instance_record_rva=f'{instance_at:08X}',
            definition_record_rva=f'{definition_at:08X}',old_state_offset=state_offset,old_definition_offset=definition_offset))
    for pointer,target,code in ((0x1d036a0,0x1869f70,'f30f1189d40f0000c3'),
                                (0x1d036b0,0x1869f80,'f30f1081d40f0000c3')):
        if struct.unpack_from('<Q',blob,pointer)[0]!=b+target or blob[target:target+9]!=bytes.fromhex(code):
            raise ValueError('Registered leaf accessor changed')
    if blob[0x4d5ff55:0x4d5ff5f]!=bytes.fromhex('c783d40f00000000803f'):
        raise ValueError('Multiplier initialization changed')
    source,fixture=0x1a0000000,0x1b0000000
    u.mem_map(source,0x100000);u.mem_map(fixture,0x10000)
    u.mem_write(b+0x2439c70,struct.pack('<Q',fixture))
    u.mem_write(fixture,struct.pack('<Q',fixture+0x100))
    u.mem_write(fixture+0x108,struct.pack('<Q',source))
    state=fixture+0x1000;notifications=[]
    def get(reg):return struct.unpack('<f',struct.pack('<I',u.reg_read(reg)&0xffffffff))[0]
    def put(reg,v):u.reg_write(reg,int.from_bytes(struct.pack('<f',v),'little'))
    def hook(uc,address,size,unused):
        if address!=b+0xda9df0:return
        notifications.append(get(r.UC_X86_REG_XMM1));u.reg_write(r.UC_X86_REG_RAX,1)
        rsp=u.reg_read(r.UC_X86_REG_RSP);ret=struct.unpack('<Q',u.mem_read(rsp,8))[0]
        u.reg_write(r.UC_X86_REG_RSP,rsp+8);u.reg_write(r.UC_X86_REG_RIP,ret)
    def run(entry):
        rsp=vm.stack+0xf0008;u.mem_write(rsp,struct.pack('<Q',vm.stop))
        u.reg_write(r.UC_X86_REG_RSP,rsp);u.reg_write(r.UC_X86_REG_RCX,state)
        u.emu_start(b+entry,vm.stop,count=10000)
        if u.reg_read(r.UC_X86_REG_RIP)!=vm.stop:raise ValueError('Native binding function did not return')
    handle=u.hook_add(UC_HOOK_CODE,hook);failures=[];seen=set();cases=0;sources=[]
    for row in rows:
        if row['status']!='decoded' or row['source_sha256'] in seen:continue
        seen.add(row['source_sha256']);raw=Path(row['source_path']).read_bytes()
        if hashlib.sha256(raw).hexdigest()!=row['source_sha256']:raise ValueError('Source changed')
        if len(raw)>0x100000:raise ValueError('Source exceeds fixture')
        u.mem_write(source,raw)
        for name,scalar in (('fraction',row['fraction_bounds']),('phase',row['spring']['phase_bounds']),('timer',row['spring']['timer_bounds'])):
            sources.append(dict(component=row['component'],sha256=row['source_sha256'],name=name,offset=scalar['owner']['offset'],lower=scalar['lower'],upper=scalar['upper']))
            for value in (-2,-.01,0,.25,.75,1,2,75,200):
                u.mem_write(state,bytes(0x30));u.mem_write(state,struct.pack('<IIQ',1,0,scalar['owner']['offset']))
                u.mem_write(state+0x20,struct.pack('<fB',.125,1));notifications.clear()
                put(r.UC_X86_REG_XMM1,value);run(0xdaaf20);cases+=1
                actual=struct.unpack('<f',u.mem_read(state+0x20,4))[0]
                expected=f32(min(max(f32(value),scalar['lower']),scalar['upper']))
                notice=f32(min(max(expected,scalar['notification_lower']),scalar['notification_upper']))
                if actual!=expected or notifications!=[notice]:
                    failures.append(dict(component=row['component'],name=name,input=value,actual=actual,expected=expected,notifications=notifications,expected_notification=notice))
    multiplier_cases=0
    u.reg_write(r.UC_X86_REG_RBX,state)
    u.emu_start(b+0x4d5ff55,b+0x4d5ff5f,count=1)
    run(0x1869f80)
    if get(r.UC_X86_REG_XMM0)!=1.:raise ValueError('Wrong native multiplier initialization')
    for value in (0.,.1,.5,1.,1.25,2.,-1.,100.):
        put(r.UC_X86_REG_XMM1,value);run(0x1869f70);run(0x1869f80);multiplier_cases+=1
        actual=get(r.UC_X86_REG_XMM0)
        if actual!=f32(value):failures.append(dict(kind='multiplier_accessor',actual=actual,expected=f32(value)))
    u.hook_del(handle)
    return dict(image_sha256=IMAGE_SHA,reflection=reflection,source_scalar_cases=cases,sources=sources,
        multiplier_initialization=1.,multiplier_accessor_cases=multiplier_cases,failures=failures,
        latest_native_execution_verified=False,script_writers_bound=False,runtime_installed=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('report',type=Path)
    p.add_argument('--image',type=Path,required=True);p.add_argument('--output',type=Path,required=True);a=p.parse_args()
    result=audit(read(a.report),a.image);write(a.output,result)
    print('scalar cases',result['source_scalar_cases'],'multiplier cases',result['multiplier_accessor_cases'],'failures',len(result['failures']))
    if result['failures']:raise SystemExit(1)
