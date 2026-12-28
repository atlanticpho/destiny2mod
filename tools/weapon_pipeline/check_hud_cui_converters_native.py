"""Replay source edge converters against pinned SK2999 comparison routines.

Checks operation math, including float unordered comparisons. Native UI type
dispatch and property writes are separately traced, not emulated by this test.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import struct
from pathlib import Path
from check_hud_graphics_native import NativeVm, IMAGE_SHA
from hud_cui_composition import from_index
from hud_cui_converters import apply_converter
from source_motion import write


class NativeConverters(NativeVm):
    def run(self, row, value):
        kind=row['dispatch_type']
        if kind==0:
            # Exact boolean-negation block in the actual dispatch routine.
            self.uc.reg_write(self.reg.UC_X86_REG_RBP,self.heap)
            self.uc.reg_write(self.reg.UC_X86_REG_RSI,0)
            self.uc.reg_write(self.reg.UC_X86_REG_RSP,self.stack+0xf0008)
            self.uc.mem_write(self.heap+0x78,bytes([value]))
            self.uc.emu_start(self.base+0x1375ece,self.base+0x1375ed7,count=10)
            return bool(self.uc.mem_read(self.stack+0xf0039,1)[0])
        entry={1:0x1368080,2:0x1368100,3:0x136e640}[kind]
        rsp=self.stack+0xf0008
        self.uc.mem_write(rsp,struct.pack('<Q',self.stop))
        self.uc.reg_write(self.reg.UC_X86_REG_RSP,rsp)
        self.uc.reg_write(self.reg.UC_X86_REG_RCX,row['operator'])
        if kind==1:
            self.uc.reg_write(self.reg.UC_X86_REG_RDX,value&0xffffffff)
            self.uc.reg_write(self.reg.UC_X86_REG_R8,row['constant']&0xffffffff)
        elif kind==2:
            for name,number in [('XMM1',value),('XMM2',row['constant'])]:
                self.uc.reg_write(getattr(self.reg,'UC_X86_REG_'+name),int.from_bytes(struct.pack('<f',number),'little'))
        else:
            self.uc.mem_write(self.heap,struct.pack('<II',value,row['constant']))
            self.uc.reg_write(self.reg.UC_X86_REG_RDX,self.heap)
            self.uc.reg_write(self.reg.UC_X86_REG_R8,self.heap+4)
        self.uc.emu_start(self.base+entry,self.stop,count=1000)
        if self.uc.reg_read(self.reg.UC_X86_REG_RIP)!=self.stop:raise ValueError('Native converter did not return')
        return bool(self.uc.reg_read(self.reg.UC_X86_REG_RAX)&255)


def check(source, root, profile, image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    graph=from_index(source,root,profile);native=NativeConverters(image)
    converters={};occurrences=0;unsupported=[]
    for c in graph['connections']:
        row=c['converter']
        if row is None:continue
        occurrences+=1
        if row['status']!='decoded':unsupported.append(row);continue
        converters[(row['schema'],row['raw_hex'])]=row
    failures=[];cases=0
    for row in converters.values():
        kind=row['dispatch_type'];constant=row.get('constant')
        if kind==0:values=[False,True]
        elif kind==1:values=[-2147483648,-1,0,1,2147483647,constant]
        elif kind==3:values=[0,1,0x7fffffff,0x80000000,0xffffffff,constant]
        else:values=[float('nan'),float('inf'),-float('inf'),-1.0,0.0,1.0,constant]
        for value in values:
            actual=apply_converter(row,value);expected=native.run(row,value);cases+=1
            if actual!=expected:failures.append(dict(converter=row,input=repr(value),actual=actual,expected=expected))
    return dict(profile=profile,occurrences=occurrences,unique_converters=len(converters),cases=cases,
                failures=failures,unsupported=unsupported,native_image_sha256=IMAGE_SHA,
                native_entries=['01375ECE','01368080','01368100','0136E640'],
                source_sha256={r['source_layout']:r['source_sha256'] for r in graph['instances']},
                verification_scope='converter math; no UI type dispatch or setter invocation',
                latest_native_execution_verified=False)


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('source',type=Path);p.add_argument('root')
    p.add_argument('--profile',choices=['latest','sk2999'],default='latest')
    p.add_argument('--image',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();result=check(a.source,a.root,a.profile,a.image);write(a.output,result)
    print({k:result[k] for k in ['occurrences','unique_converters','cases','failures','unsupported']})
    if result['failures']:raise SystemExit(1)
