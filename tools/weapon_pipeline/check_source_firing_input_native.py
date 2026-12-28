"""Execute the pinned barrel firing getter and its update predicate.

The predicate window is entered with explicit scheduler fixture inputs. This
does not emulate the whole barrel scheduler or substitute MC cooldown time.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import itertools
import struct
from audit_native_recoil_dispatch import audit
from check_hud_graphics_native import NativeVm, IMAGE_SHA
from source_motion import write


def check(image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    registration=audit(image)
    method=registration['methods'][9]
    if method['callback_rva']!='00CBA5D0' or method['signature']!='6D775512':
        raise ValueError('Firing callback registration changed')
    vm=NativeVm(image);u=vm.uc;r=vm.reg;getter=[];predicate=[]
    for active,flags in itertools.product((0,1,2,255),(0,0x20,0x40,0x60,0xff)):
        state=bytearray(0x2000);state[0x1029]=active;state[0xf50]=flags
        u.mem_write(vm.heap,bytes(state));rsp=vm.stack+0xf0008
        u.mem_write(rsp,struct.pack('<Q',vm.stop));u.reg_write(r.UC_X86_REG_RSP,rsp)
        u.reg_write(r.UC_X86_REG_RCX,vm.heap);u.reg_write(r.UC_X86_REG_RDX,vm.heap+0x3000)
        u.emu_start(vm.base+0xcba5d0,vm.stop,count=10000)
        if u.reg_read(r.UC_X86_REG_RIP)!=vm.stop:raise ValueError('Getter did not return')
        value=list(struct.unpack('<4f',u.mem_read(vm.heap+0x3000,16)))
        changed=bool(u.reg_read(r.UC_X86_REG_RAX)&255)
        if value!=[float(active!=0)]*4 or changed!=bool(flags&0x40):
            raise AssertionError('Getter differs from recovered output/dirty flag')
        getter.append(dict(active_byte=active,flags=flags,value=value,dirty=changed))
    for events,phase,remaining,pending in itertools.product(range(4),range(5),(0.,.1),(0,1)):
        state=bytearray(0x2000);state[0x16f9]=phase
        struct.pack_into('<fI',state,0x16fc,remaining,0)
        struct.pack_into('<I',state,0x1710,pending)
        u.mem_write(vm.heap,bytes(state));u.reg_write(r.UC_X86_REG_RSI,vm.heap)
        u.reg_write(r.UC_X86_REG_RBX,events&1);u.reg_write(r.UC_X86_REG_R8,(events>>1)&1)
        u.reg_write(r.UC_X86_REG_XMM8,0)
        u.emu_start(vm.base+0xcbf328,vm.base+0xcbf359,count=100)
        if u.reg_read(r.UC_X86_REG_RIP)!=vm.base+0xcbf359:raise ValueError('Predicate window did not complete')
        value=bool(u.reg_read(r.UC_X86_REG_RAX)&255)
        expected=bool(events or (phase==1 and (remaining!=0 or pending!=0)))
        if value!=expected:raise AssertionError('Native firing predicate mismatch')
        predicate.append(dict(update_event_bits=events,phase=phase,remaining=remaining,pending=pending,value=value))
    return dict(image_sha256=IMAGE_SHA,profile='SK2999',selector=9,
        getter_rva='00CBA5D0',writer_rva='00CBF240',predicate_window=['00CBF328','00CBF359'],
        getter_cases=getter,predicate_cases=predicate,original_instructions_executed=True,
        original_full_scheduler_executed=False,latest_executable_parity_verified=False,
        mc_lifecycle_bound=False,runtime_installed=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--image',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();result=check(a.image);write(a.output,result)
    print('PASS',len(result['getter_cases']),'getter and',len(result['predicate_cases']),'native predicate cases')
