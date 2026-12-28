"""Execute pinned SK2999 HUD settings merge and transition slot selection.

Only the security cookie epilogue is skipped for the merge. The transition
test executes the weight-comparison block; it does not supply gameplay state.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import random
import struct
from pathlib import Path
from check_hud_graphics_native import NativeVm, IMAGE_SHA
from hud_settings import decode_wrapper, merge_sk2999, transition_slot_sk2999,select_content_wrapper_sk2999
from hud_program_links import checked_raw
from source_motion import read,write,sha


class NativeSettings(NativeVm):
    def content_slot(self,defaults,row,slot):
        data=bytearray(0x6000)
        tag=lambda value:0xffffffff if value is None else int(value,16)
        struct.pack_into('<I',data,0x1d0,tag(defaults[0]))
        struct.pack_into('<I',data,0x1e0,tag(defaults[1]))
        struct.pack_into('<I',data,0x240,0 if row is None else 1)
        struct.pack_into('<Q',data,0x248,0x300)
        if row is not None:
            for offset,value in zip((0x6a8,0x6b8),row):struct.pack_into('<I',data,offset,tag(value))
        self.uc.mem_write(self.heap,bytes(data))
        rsp=self.stack+0xf0008;self.uc.mem_write(rsp,struct.pack('<Q',self.stop))
        for reg,value in [(self.reg.UC_X86_REG_RSP,rsp),(self.reg.UC_X86_REG_RAX,0),(self.reg.UC_X86_REG_RDX,self.heap),
                          (self.reg.UC_X86_REG_R11,self.heap+0x4000),(self.reg.UC_X86_REG_R8,self.heap+0x5000),
                          (self.reg.UC_X86_REG_RBX,slot)]:self.uc.reg_write(reg,value)
        self.uc.emu_start(self.base+0xc9e378,self.stop,count=1000)
        if self.uc.reg_read(self.reg.UC_X86_REG_RIP)!=self.stop:raise ValueError('Native content selector did not return')
        value=struct.unpack('<I',self.uc.mem_read(self.heap+0x5000,4))[0]
        return None if value==0xffffffff else f'{value:08X}'

    def merge(self,current,incoming):
        data=bytearray(0x4000)
        struct.pack_into('<Qq',data,8,len(incoming['properties']),0x20)
        struct.pack_into('<Ii',data,24,int(incoming['program'],16) if incoming['program'] else 0xffffffff,incoming['program_guard'])
        for n,pair in enumerate(incoming['properties']):struct.pack_into('<HH',data,0x40+4*n,*pair)
        struct.pack_into('<I',data,0x2000,len(current['properties']))
        for n,pair in enumerate(current['properties']):struct.pack_into('<HH',data,0x2004+4*n,*pair)
        struct.pack_into('<Ii',data,0x2404,int(current['program'],16) if current['program'] else 0xffffffff,current['program_guard'])
        self.uc.mem_write(self.heap,bytes(data))
        self.uc.reg_write(self.reg.UC_X86_REG_RSP,self.stack+0xf0008)
        self.uc.reg_write(self.reg.UC_X86_REG_RCX,self.heap)
        self.uc.reg_write(self.reg.UC_X86_REG_RDX,self.heap+0x2000)
        self.uc.emu_start(self.base+0xde7d30,self.base+0xde7f29,count=100000)
        if self.uc.reg_read(self.reg.UC_X86_REG_RIP)!=self.base+0xde7f29:raise ValueError('Native settings merge did not finish')
        result=self.uc.mem_read(self.heap+0x2000,0x40c)
        count=struct.unpack_from('<I',result)[0]
        tag,guard=struct.unpack_from('<Ii',result,0x404)
        return dict(properties=[struct.unpack_from('<HH',result,4+4*n) for n in range(count)],
                    program=None if tag==0xffffffff else f'{tag:08X}',program_guard=guard)

    def transition(self,first,second):
        self.uc.mem_write(self.heap,bytes(0x10000))
        self.uc.reg_write(self.reg.UC_X86_REG_RBX,self.heap)
        self.uc.reg_write(self.reg.UC_X86_REG_RDI,self.heap+0x8000)
        for reg,value in [(self.reg.UC_X86_REG_XMM7,first),(self.reg.UC_X86_REG_XMM6,second)]:
            self.uc.reg_write(reg,int.from_bytes(struct.pack('<f',value),'little'))
        self.uc.emu_start(self.base+0xd9b5d5,self.base+0xd9b63a,count=1000)
        if self.uc.reg_read(self.reg.UC_X86_REG_RIP)!=self.base+0xd9b63a:raise ValueError('Native slot selection did not finish')
        display=self.uc.mem_read(self.heap+0x6cd0,1)[0]
        return dict(slot=self.uc.mem_read(self.heap+0x85f4,1)[0],
                    display_slot=None if display==255 else display,
                    opacity=struct.unpack('<f',self.uc.mem_read(self.heap+0x674,4))[0])


def check(source,image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    oracle=NativeSettings(image);rng=random.Random(20261001);failures=[];cases=0;sources={}
    empty=dict(properties=[],program=None,program_guard=-1)
    incoming=[]
    report=read(source/'hud_program_links.json')
    tags=sorted({r['target'] for item in report['items'] for r in item['program_overrides'] if r['status']=='wrapper_decoded'})
    for tag in tags:
        data=checked_raw(source,tag,0x8080325a);sources[tag]=sha(data);incoming.append(decode_wrapper(data))
    fixtures=[dict(properties=[],program=None,program_guard=0),
              dict(properties=[(key,1) for key in range(256)],program='80A00001',program_guard=2),
              dict(properties=[(key,0) for key in range(128,384)],program='80A00002',program_guard=3)]
    fixtures+=incoming
    current=empty
    for wrapper in fixtures:
        for guard in (-1,0,2,3):
            for program in (None,'80A00009'):
                seed=dict(current,program=program,program_guard=guard)
                actual=merge_sk2999(seed,wrapper);native=oracle.merge(seed,wrapper);cases+=1
                if actual!=native:failures.append(dict(case=cases,actual=actual,native=native))
        current=merge_sk2999(current,wrapper)
    for n in range(120):
        a=dict(properties=[(k,rng.randrange(65536)) for k in sorted(rng.sample(range(700),rng.randrange(257)))],program='80A00001',program_guard=rng.randrange(-2,4))
        b=dict(properties=[(k,rng.randrange(65536)) for k in sorted(rng.sample(range(700),rng.randrange(257)))],program='80A00002' if n%3 else None,program_guard=rng.randrange(-2,4))
        actual=merge_sk2999(a,b);native=oracle.merge(a,b);cases+=1
        if actual!=native:failures.append(dict(case=cases,actual=actual,native=native))
    weight_cases=[(0,0),(1,0),(0,1),(0.5,0.5),(0.51,0.49),(-0.0,0.0)]
    weight_cases += [(rng.random(),rng.random()) for _ in range(100)]
    for first,second in weight_cases:
        actual=transition_slot_sk2999(first,second);native=oracle.transition(first,second)
        if actual!=native:failures.append(dict(weights=[first,second],actual=actual,native=native))
    content_cases=0
    for defaults in ([None,None],['80A00001','80A00002']):
        for row in (None,[None,None],[None,'80A00004'],['80A00003','80A00004']):
            for slot in (0,1):
                actual=select_content_wrapper_sk2999(defaults,row,slot);native=oracle.content_slot(defaults,row,slot)
                content_cases+=1
                if actual!=native:failures.append(dict(defaults=defaults,row=row,slot=slot,actual=actual,native=native))
    return dict(native_build='SK2999',native_image_sha256=IMAGE_SHA,merge_rva='00DE7D30',
                transition_block=['00D9B5D5','00D9B63A'],source_wrappers=sources,
                merge_cases=cases,transition_cases=len(weight_cases),content_cases=content_cases,failures=failures,
                latest_native_execution_verified=False,gameplay_state_names_verified=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('source',type=Path)
    p.add_argument('--image',type=Path,required=True);p.add_argument('--output',type=Path,required=True);a=p.parse_args()
    result=check(a.source,a.image);write(a.output,result)
    print({k:result[k] for k in ('merge_cases','transition_cases','content_cases','failures')})
    if result['failures']:raise SystemExit(1)
