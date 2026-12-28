"""Verify only SK2999's unmatched line-art name lookup, without a HUD simulator."""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import struct
from pathlib import Path
from check_hud_graphics_native import NativeVm, IMAGE_SHA
from source_motion import write


def check(image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    vm=NativeVm(image)
    slots=['C29096C3','C4255DF6','4EC47F43']+['811C9DC5']*5
    missing=['1D2E49DD','6DE71557','4C177CFC','95F2CEB1','7B6291DE','82813C17','16089419','6F96642E','8BBB7064','A43A8C2E']
    rows=[]
    for key in missing:
        data=bytearray(0x1000)
        for i,name in enumerate(slots):struct.pack_into('<I',data,0x124+i*4,int(name,16))
        struct.pack_into('<I',data,0x800,int(key,16))
        vm.uc.mem_write(vm.heap,bytes(data));rsp=vm.stack+0xf0008
        vm.uc.mem_write(rsp,struct.pack('<Q',vm.stop))
        for register,value in [(vm.reg.UC_X86_REG_RSP,rsp),(vm.reg.UC_X86_REG_RCX,vm.heap),
                               (vm.reg.UC_X86_REG_RDX,vm.heap+0x800),(vm.reg.UC_X86_REG_XMM0,0x42f60000)]:
            vm.uc.reg_write(register,value)
        vm.uc.emu_start(vm.base+0x1655370,vm.stop,count=10000)
        if vm.uc.reg_read(vm.reg.UC_X86_REG_RIP)!=vm.stop:raise ValueError('Lookup did not return')
        value=struct.unpack('<f',struct.pack('<I',vm.uc.reg_read(vm.reg.UC_X86_REG_XMM0)&0xffffffff))[0]
        if value!=0:raise AssertionError((key,value))
        rows.append(dict(input=key,result=value))
    return dict(image_sha256=IMAGE_SHA,function_rva='01655370',slots=slots,cases=rows,
                original_lookup_executed=True,latest_native_execution_verified=False,
                scope='Missing names only. Does not prove gameplay values for names that are bound.')


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--image',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    args=p.parse_args();result=check(args.image);write(args.output,result);print('Original unmatched-name cases passed:',len(result['cases']))
