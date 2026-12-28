"""Compare CB4F00 impulse execution with the port using actual owned curves.

Versioned curve addresses/opcodes are adapted explicitly. Native scalar limits,
translation getters and the three caller arguments are fixture inputs, not
claims of complete script dispatch or latest runtime input binding.
"""
import argparse
import hashlib
import math
import random
import struct
from pathlib import Path
from unicorn import UC_HOOK_CODE
from check_hud_graphics_native import NativeVm,ADAPTER,IMAGE_SHA
from hud_graphics import vector_evaluate,f32
from source_recoil_math import spring_impulse
from source_motion import read,write


def scalar(curve,value):
    values=vector_evaluate(curve['expression'],{curve['input_name']:value})
    return values[0] if all(math.isfinite(v) for v in values) else 0.


def audit(rows,image):
    vm=NativeVm(image);u=vm.uc;r=vm.reg;base=vm.base
    blob=Path(image).read_bytes()
    # Verify the CRT thunk identities, including atan2 argument ordering.
    pe=struct.unpack_from('<I',blob,0x3c)[0]
    directory,size=struct.unpack_from('<II',blob,pe+24+112+8);imports={}
    for at in range(directory,directory+size,20):
        original,_,_,name,first=struct.unpack_from('<5I',blob,at)
        if not any((original,name,first)):break
        if not original:continue
        i=0
        while (p:=struct.unpack_from('<Q',blob,original+8*i)[0]):
            if not p&(1<<63):imports[first+8*i]=blob[p+2:blob.index(b'\0',p+2)].decode('ascii')
            i+=1
    crt={0x187e958:('cosf',math.cos),0x187e964:('sinf',math.sin),
         0x187e98e:('atan2f',math.atan2),0x187e994:('ceilf',math.ceil),0x187e97c:('floorf',math.floor)}
    for address,(name,_) in crt.items():
        if blob[address:address+2]!=b'\xff\x25':raise ValueError('Unexpected CRT thunk')
        slot=address+6+struct.unpack_from('<i',blob,address+2)[0]
        if imports.get(slot)!=name:raise ValueError('CRT identity mismatch')
    source,fixture=0x1a0000000,0x1b0000000
    u.mem_map(source,0x100000);u.mem_map(fixture,0x20000)
    u.mem_write(base+0x2439c70,struct.pack('<Q',fixture))
    u.mem_write(fixture,struct.pack('<Q',fixture+0x100))
    u.mem_write(fixture+0x108,struct.pack('<Q',source))
    state=fixture+0x2000;source_view=0x80000
    parameters={};curves={};addresses={};called=[];phase_inputs=[]
    def get(reg):return struct.unpack('<f',struct.pack('<I',u.reg_read(reg)&0xffffffff))[0]
    def put(reg,value):u.reg_write(reg,int.from_bytes(struct.pack('<f',value),'little'))
    def return_now():
        rsp=u.reg_read(r.UC_X86_REG_RSP)
        dest=struct.unpack('<Q',u.mem_read(rsp,8))[0]
        u.reg_write(r.UC_X86_REG_RSP,rsp+8);u.reg_write(r.UC_X86_REG_RIP,dest)
    def hook(uc,address,size,unused):
        offset=address-base
        if offset in crt:
            name,fn=crt[offset];args=[get(r.UC_X86_REG_XMM0)]
            if name=='atan2f':args.append(get(r.UC_X86_REG_XMM1))
            put(r.UC_X86_REG_XMM0,fn(*args));return_now()
        elif offset==0xb8b7f0:
            relative=u.reg_read(r.UC_X86_REG_RCX)-state
            put(r.UC_X86_REG_XMM0,parameters[{0xdd0:'recovery',0xe00:'planar_scale',0xe30:'roll_scale'}[relative]])
            return_now()
        elif offset==0x3b9fe0:
            pointer=u.reg_read(r.UC_X86_REG_RCX)
            name=addresses[pointer];called.append(name)
            if name=='phase':phase_inputs.append(get(r.UC_X86_REG_XMM1))
            u.reg_write(r.UC_X86_REG_RCX,source+curves[name]['offset'])
        elif offset in (0xcd0fd0,0x5906a0):return_now()
        elif offset==0xda9df0:
            u.reg_write(r.UC_X86_REG_RAX,1);return_now()
    handle=u.hook_add(UC_HOOK_CODE,hook)
    seen=set();cases=0;failures=[];excluded=[];max_error=0.;rng=random.Random(20261005)
    defaults_seen=set();default_cases=0
    for row in rows:
        if row['status']!='decoded' or row['source_sha256'] in defaults_seen:continue
        defaults_seen.add(row['source_sha256']);raw=Path(row['source_path']).read_bytes()
        if hashlib.sha256(raw).hexdigest()!=row['source_sha256']:raise ValueError('Source digest changed')
        if len(raw)>=source_view:raise ValueError('Source fixture overlap')
        u.mem_write(source,raw)
        for value in row['property_defaults']:
            rsp=vm.stack+0xf0008;u.mem_write(rsp,struct.pack('<Q',vm.stop))
            u.reg_write(r.UC_X86_REG_RSP,rsp);u.reg_write(r.UC_X86_REG_RCX,source+value['offset'])
            u.emu_start(base+0xf3f8f0,vm.stop,count=10000)
            if u.reg_read(r.UC_X86_REG_RIP)!=vm.stop:raise ValueError('Property reader did not return')
            native=get(r.UC_X86_REG_XMM0);default_cases+=1
            if native!=f32(value['value']):failures.append(dict(kind='property_default',component=row['component'],index=value['index'],actual=native,expected=value['value']))
    for row in rows:
        if row['status']!='decoded':continue
        curves=row['spring']['impulse_curves']
        if any(not c['old_scalar_consumer_compatible'] for c in curves.values()):
            excluded.append(dict(weapon=row['weapon'],reason='Latest expression requires additional input; old scalar wrapper cannot supply it'));continue
        if row['source_sha256'] in seen:continue
        seen.add(row['source_sha256']);raw=Path(row['source_path']).read_bytes()
        if hashlib.sha256(raw).hexdigest()!=row['source_sha256']:raise ValueError('Source digest changed')
        if len(raw)>=source_view:raise ValueError('Source fixture overlap')
        adapted=bytearray(raw)
        for curve in curves.values():
            at=curve['offset'];code_at=at+8+struct.unpack_from('<q',raw,at+8)[0]+16
            for ins in curve['instructions']:adapted[code_at+ins['offset']]=ADAPTER.get(ins['opcode'],ins['opcode'])
        u.mem_write(source,bytes(adapted))
        addresses={source+source_view+c['old_barrel_offset']:name for name,c in curves.items()}
        for case in range(32):
            position=[0.,0.,0.] if case%4==0 else [rng.uniform(-.3,.3) for _ in range(3)]
            velocity=[rng.uniform(-2,2) for _ in range(3)]
            parameters=dict(input_angle=rng.uniform(-12,12),input_magnitude=rng.uniform(0,2),
                phase_delta=[0,.03,.2,1][case%4],phase=rng.uniform(0,1.2),
                recovery=[0,.00001,.08,1][case%4],planar_scale=rng.uniform(.1,2),roll_scale=rng.uniform(.1,2),
                phase_bounds=[row['spring']['phase_bounds']['lower'],row['spring']['phase_bounds']['upper']],
                timer_bounds=[row['spring']['timer_bounds']['lower'],row['spring']['timer_bounds']['upper']],
                timer_value=row['spring']['timer_value'],
                reset_phase_at_one=bool(case%2))
            expected=spring_impulse(position,velocity,curve=lambda name,x:scalar(curves[name],x),**parameters)
            u.mem_write(state,bytes(0x2000));u.mem_write(state,struct.pack('<IIQ',1,0,source_view))
            u.mem_write(state+0x1610,struct.pack('<6f',*velocity,*position))
            for relative,definition,initial,bounds in ((0x1630,0x81000,parameters['phase'],parameters['phase_bounds']),
                                                      (0x1660,0x81100,0.,parameters['timer_bounds'])):
                u.mem_write(state+relative,struct.pack('<IIQ',1,0,definition))
                u.mem_write(state+relative+0x20,struct.pack('<fB',initial,1))
                u.mem_write(source+definition+0x10,struct.pack('<4f',*bounds,*bounds))
            u.mem_write(source+source_view+0x18ec,struct.pack('<fB',parameters['timer_value'],parameters['reset_phase_at_one']))
            rsp=vm.stack+0xf0008;u.mem_write(rsp,struct.pack('<Q',vm.stop))
            u.reg_write(r.UC_X86_REG_RCX,state);u.reg_write(r.UC_X86_REG_RSP,rsp)
            for reg,name in ((r.UC_X86_REG_XMM1,'input_angle'),(r.UC_X86_REG_XMM2,'input_magnitude'),(r.UC_X86_REG_XMM3,'phase_delta')):put(reg,parameters[name])
            called.clear();phase_inputs.clear();u.emu_start(base+0xcb4f00,vm.stop,count=100000)
            if u.reg_read(r.UC_X86_REG_RIP)!=vm.stop:raise ValueError('Spring impulse did not return')
            actual=list(struct.unpack('<3f',u.mem_read(state+0x1610,12)))
            actual += [struct.unpack('<f',u.mem_read(state+0x1650,4))[0],phase_inputs[0],struct.unpack('<f',u.mem_read(state+0x1680,4))[0]]
            wanted=expected['velocity']+[expected['phase'],expected['evaluated_phase'],expected['timer']]
            error=max(abs(a-b) for a,b in zip(actual,wanted));max_error=max(max_error,error);cases+=1
            if any(not math.isfinite(a) or abs(a-b)>3e-5*max(1,abs(b)) for a,b in zip(actual,wanted)):
                failures.append(dict(component=row['component'],case=case,actual=actual,expected=wanted,inputs=parameters,position=position,velocity=velocity))
    u.hook_del(handle)
    slots=[];ads=False
    def select_hook(uc,address,size,unused):
        if address==base+0xcc3550:
            u.reg_write(r.UC_X86_REG_RAX,int(ads));return_now()
        elif address==base+0xcaf481:uc.emu_stop()
    handle=u.hook_add(UC_HOOK_CODE,select_hook)
    from source_recoil_parameters import STATE_PARAMETERS
    for ads in (False,True):
        for secondary in (False,True):
            rsp=vm.stack+0xf0008;u.reg_write(r.UC_X86_REG_RSP,rsp)
            u.reg_write(r.UC_X86_REG_RBX,state);u.reg_write(r.UC_X86_REG_RDI,int(secondary))
            u.emu_start(base+0xcaf438,base+0xcaf481,count=1000)
            slot=u.reg_read(r.UC_X86_REG_RDI);offset=u.reg_read(r.UC_X86_REG_RCX)-state
            expected=STATE_PARAMETERS[f'fraction_growth_{slot}'][1]
            slots.append(dict(ads=ads,secondary_predicate=secondary,provider_slot=slot,state_offset=offset))
            if offset!=expected:failures.append(dict(kind='slot_order',actual=offset,expected=expected))
    u.hook_del(handle)
    return dict(image_sha256=IMAGE_SHA,consumer='00CB4F00',components=len(seen),cases=cases,
        max_absolute_error=max_error,failures=failures,excluded=excluded,property_default_cases=default_cases,slot_cases=slots,
        fixture_inputs=['caller arguments','translation properties 69/70/71','reset flag'],
        phase_timer_bounds_from_source=True,
        real_curve_arithmetic_executed=True,script_dispatch_bound=False,latest_native_execution_verified=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('report',type=Path)
    p.add_argument('--image',type=Path,required=True);p.add_argument('--output',type=Path,required=True);a=p.parse_args()
    result=audit(read(a.report),a.image);write(a.output,result)
    print({k:result[k] for k in ('components','cases','max_absolute_error')},'failures',len(result['failures']),'excluded',len(result['excluded']))
    if result['failures']:raise SystemExit(1)
