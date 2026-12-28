"""Offline SK2999 reference for latest channel arithmetic/rate adaptation.

The latest 32-byte descriptor is explicitly adapted to the older 16-byte ABI.
This does not claim execution or validation of the latest game executable.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import json
import struct
from pathlib import Path
from check_hud_graphics_native import NativeVm
from source_object_channels import load


def check(root,image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    from unicorn import UC_HOOK_CODE
    vm=NativeVm(image);u=vm.uc;r=vm.reg;h=vm.heap
    def hook(uc,address,size,user):
        if address!=vm.base+0x187c480:return
        sp=uc.reg_read(r.UC_X86_REG_RSP);ret=struct.unpack('<Q',uc.mem_read(sp,8))[0]
        uc.reg_write(r.UC_X86_REG_RSP,sp+8);uc.reg_write(r.UC_X86_REG_RIP,ret)
    u.hook_add(UC_HOOK_CODE,hook)
    records=[]
    for rise,fall in [(200000.,2.),(200000.,.174999997),(10.,5.)]:
        for current,target in [(0.,1.),(.6,0.),(.4,.7),(.2,.2)]:
            for dt in [0.,1/120,1/60,.05,.2]:
                blob=bytearray(0x4000);struct.pack_into('<q',blob,0x58,0x1000-0x68)
                struct.pack_into('<4f',blob,0x1000,*([current]*4))
                struct.pack_into('<ii2f',blob,0x2000,2,-1,rise,fall)
                struct.pack_into('<4f',blob,0x3000,*([target]*4));u.mem_write(h,bytes(blob))
                sp=vm.stack+0xf0008;u.mem_write(sp,struct.pack('<Q',vm.stop));u.mem_write(sp+0x28,struct.pack('<Q',h+0x3000))
                for reg,val in [(r.UC_X86_REG_RSP,sp),(r.UC_X86_REG_RCX,h),(r.UC_X86_REG_RDX,0),(r.UC_X86_REG_R8,h+0x2000),(r.UC_X86_REG_XMM3,struct.unpack('<I',struct.pack('<f',dt))[0])]:u.reg_write(reg,val)
                u.emu_start(vm.base+0x599140,vm.stop,count=100000)
                if u.reg_read(r.UC_X86_REG_RIP)!=vm.stop:raise ValueError('Native interpolator did not return')
                actual=struct.unpack('<4f',u.mem_read(h+0x1000,16))[0]
                expected=current+max(-fall*dt,min(rise*dt,target-current))
                if abs(actual-expected)>1e-6:raise AssertionError((actual,expected))
                records.append(dict(rise=rise,fall=fall,current=current,target=target,dt=dt,actual=actual))
    graphs=load(Path(root));expressions=[]
    for g in graphs:
        for key in ['271D5FA3','C98F6AB2','A61C0C39']:
            if key not in g['channels']:continue
            channel=g['channels'][key];code=bytes.fromhex(channel['bytecode']);instructions=[];p=0
            while p<len(code):
                op=code[p];instructions.append(dict(offset=p,opcode=op));p+=2 if op in (0x42,0x4a,0x4c,0x29) else 1
            row=dict(bytecode=list(code),instructions=instructions,constants=channel['constants'],inputs=[dict(hash=k) for k in channel['inputs']])
            from reticle_material import evaluate
            for scalar in [0.,.1,.5,1.,4.,13.]:
                inputs={k:scalar for k in channel['inputs']};actual=vm.run(row,inputs)
                expected=evaluate(channel['expression'],{k:[v]*4 for k,v in inputs.items()})
                if max(abs(a-b) for a,b in zip(actual,expected))>1e-6:raise AssertionError((key,actual,expected))
                expressions.append(dict(channel=key,input=scalar,actual=actual))
    return dict(reference='SK2999 00599140 + 003B7A80',interpolation_cases=records,expression_cases=expressions,
                latest_native_execution_verified=False,descriptor_adapter='latest +24/+28 rates -> SK2999 +8/+12',
                update_order_evidence='SK2999 00585F90 traverses active channel indices in ascending order and commits each immediately')


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--root',required=True);p.add_argument('--image',required=True);p.add_argument('--out',required=True);a=p.parse_args()
    result=check(a.root,a.image);Path(a.out).write_text(json.dumps(result,indent=2),encoding='utf8')
    print('native interpolation',len(result['interpolation_cases']),'native expressions',len(result['expression_cases']))
