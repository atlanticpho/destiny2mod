"""Compare group candidate iteration and source group lookup with SK2999 code.

The full 013B4BC0 lookup runs against source layout bytes. Hook 013B5540
records chosen groups without instantiating or mutating UI components.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
from pathlib import Path
import random
import struct
from check_hud_graphics_native import NativeVm,IMAGE_SHA
from hud_cui_groups import DEFAULT_KEYS,GROUP_DOMAIN,candidate_keys,decode_groups
from hud_cui_composition import from_index
from source_motion import write,sha


class NativeGroups(NativeVm):
    def __init__(self,image):
        super().__init__(image)
        from unicorn import UC_HOOK_CODE
        self.uc.mem_map(self.heap+0x10000,0x20000)
        self.uc.hook_add(UC_HOOK_CODE,self.record,begin=self.base+0x13b5540,end=self.base+0x13b5540)
        self.chosen=[]

    def record(self,uc,address,size,user):
        self.chosen.append(uc.reg_read(self.reg.UC_X86_REG_RDX)-self.heap)
        rsp=uc.reg_read(self.reg.UC_X86_REG_RSP)
        uc.reg_write(self.reg.UC_X86_REG_RIP,struct.unpack('<Q',uc.mem_read(rsp,8))[0])
        uc.reg_write(self.reg.UC_X86_REG_RSP,rsp+8)

    def call(self,rva,rcx,rdx,r8=0,r9=0):
        rsp=self.stack+0xf0008;self.uc.mem_write(rsp,struct.pack('<Q',self.stop)+bytes(0x50))
        for reg,value in [('RSP',rsp),('RCX',rcx),('RDX',rdx),('R8',r8),('R9',r9)]:
            self.uc.reg_write(getattr(self.reg,'UC_X86_REG_'+reg),value)
        self.uc.emu_start(self.base+rva,self.stop,count=200000)
        if self.uc.reg_read(self.reg.UC_X86_REG_RIP)!=self.stop:raise ValueError('Native group function did not return')
        return self.uc.reg_read(self.reg.UC_X86_REG_RAX)&255

    def candidates(self,context,reverse=False):
        self.uc.mem_write(self.heap,bytes(0x1000))
        self.uc.mem_write(self.heap+0x100,struct.pack('<4Q',*context,0))
        self.call(0x14ebdf0,self.heap,self.heap+0x100,7 if reverse else 0)
        rows=[]
        for _ in range(9):
            if not self.call(0x14ec470 if reverse else 0x14ec3d0,self.heap,self.heap+0x200):return rows
            rows.append([f'{v:016X}' for v in struct.unpack('<4Q',self.uc.mem_read(self.heap+0x200,32))])
        raise ValueError('Native group iterator exceeded eight candidates')

    def groups(self,data,context):
        if len(data)>0x2e000:raise ValueError('Layout exceeds native test fixture')
        self.uc.mem_write(self.heap,data)
        self.uc.mem_write(self.heap+0x2f000,struct.pack('<4Q',*context,GROUP_DOMAIN))
        self.chosen=[]
        self.call(0x13b4bc0,0,self.heap,1,self.heap+0x2f000)
        return self.chosen[:]


def check(source,root,profile,oracle):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    graph=from_index(source,root,profile);failures=[];iterator_cases=0;lookup_cases=0;sources={}
    rng=random.Random(20261001)
    contexts=[tuple(DEFAULT_KEYS[i] if mask&(1<<i) else i+1 for i in range(3)) for mask in range(8)]
    contexts += [tuple(rng.randrange(1<<64) for _ in range(3)) for _ in range(24)]
    for context in contexts:
        for reverse in (False,True):
            expected=oracle.candidates(context,reverse);actual=[r['keys'] for r in candidate_keys(context,reverse)]
            iterator_cases+=1
            if actual!=expected:failures.append(dict(kind='iterator',context=context,reverse=reverse,actual=actual,expected=expected))
    for tag in sorted({i['source_layout'] for i in graph['instances']}):
        data=(source/'raw'/f'{tag}.bin').read_bytes();sources[tag]=sha(data);groups=decode_groups(data,profile)
        indexed={tuple(g['keys']):g['offset'] for g in groups}
        queries={DEFAULT_KEYS}|{tuple(int(k,16) for k in g['keys'][:3]) for g in groups}
        for context in sorted(queries):
            expected=oracle.groups(data,context)
            actual=[indexed[tuple(r['keys'])] for r in candidate_keys(context) if tuple(r['keys']) in indexed]
            lookup_cases+=1
            if actual!=expected:failures.append(dict(kind='source_lookup',layout=tag,context=context,actual=actual,expected=expected))
    return dict(profile=profile,iterator_cases=iterator_cases,source_lookup_cases=lookup_cases,failures=failures,
                source_sha256=sources,native_image_sha256=IMAGE_SHA,
                native_entries=['014EBDF0','014EC3D0','014EC470','013B4BC0'],
                hooks=['013B5540 capture chosen group; no component writes'],
                latest_native_scheduler_verified=False,context_input_semantics_verified=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('source',type=Path);p.add_argument('root')
    p.add_argument('--profile',choices=['latest','sk2999'],default='latest')
    p.add_argument('--image',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();result=check(a.source,a.root,a.profile,NativeGroups(a.image));write(a.output,result)
    print({k:result[k] for k in ['iterator_cases','source_lookup_cases','failures']})
    if result['failures']:raise SystemExit(1)
