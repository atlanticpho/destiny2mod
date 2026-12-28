"""Run SK2999 recursive layout loading; capture group application order.

Raw import tag IDs are explicitly remapped to fixture resource handles.
UI construction, property writes, connection setup and load bookkeeping are
hooks. Recursion, import-range predicates and group lookup execute natively.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import struct
from pathlib import Path
from check_hud_graphics_native import NativeVm, IMAGE_SHA
from hud_cui_links import decode_layout
from hud_cui_composition import from_index
from hud_cui_hierarchy import load_plan
from hud_cui_groups import DEFAULT_KEYS
from source_motion import write,sha


class NativeHierarchy(NativeVm):
    def __init__(self,image,source,root,profile):
        super().__init__(image)
        from unicorn import UC_HOOK_CODE
        self.source=Path(source);self.root=root;self.profile=profile;self.layouts={};self.raw={}
        def collect(tag):
            if tag in self.layouts:return
            data=(self.source/'raw'/f'{tag}.bin').read_bytes()
            self.raw[tag]=data;self.layouts[tag]=decode_layout(data,profile)
            for child in self.layouts[tag]['imports']:collect(child['layout'])
        collect(root)
        self.tags=sorted(self.layouts);self.handles={tag:i for i,tag in enumerate(self.tags)}
        self.storage=0x1a0000000;self.stride=0x20000;self.arena=0x1b0000000
        self.uc.mem_map(self.storage,len(self.tags)*self.stride)
        self.uc.mem_map(self.arena,0x70000)
        for tag,data in self.raw.items():
            if len(data)>self.stride:raise ValueError('Layout too large for native hierarchy fixture')
            data=bytearray(data)
            for child in self.layouts[tag]['imports']:
                struct.pack_into('<I',data,child['offset'],self.handles[child['layout']])
            self.uc.mem_write(self.storage+self.handles[tag]*self.stride,bytes(data))
        self.uc.mem_write(self.base+0x2439c70,struct.pack('<Q',self.heap+0x100))
        self.uc.mem_write(self.heap+0x100,struct.pack('<Q',self.heap+0x200))
        self.uc.mem_write(self.heap+0x208,struct.pack('<Q',self.storage))
        self.uc.mem_write(self.heap+0x230,struct.pack('<II',self.stride,0))
        self.hooks=[0x13b2f10,0x14546b0,0x13b5720,0x13b5670,0x13b5cb0,0x13b5540]
        for rva in self.hooks:
            self.uc.hook_add(UC_HOOK_CODE,self.skip,begin=self.base+rva,end=self.base+rva)
        self.uc.hook_add(UC_HOOK_CODE,self.enter_groups,begin=self.base+0x13b4bc0,end=self.base+0x13b4bc0)
        self.current=None;self.applied=[];self.visited=[]

    def enter_groups(self,uc,address,size,user):
        handle=uc.reg_read(self.reg.UC_X86_REG_RCX)&0xffffffff
        rsp=uc.reg_read(self.reg.UC_X86_REG_RSP)
        pair=struct.unpack('<Q',uc.mem_read(rsp+0x28,8))[0]
        base,count=struct.unpack('<2h',uc.mem_read(pair,4))
        self.current=dict(layout=self.tags[handle],node_base=base,node_count=count)
        self.visited.append(self.current.copy())

    def skip(self,uc,address,size,user):
        if address==self.base+0x13b5540:
            pointer=uc.reg_read(self.reg.UC_X86_REG_RDX)
            self.applied.append(dict(self.current,group_offset=(pointer-self.storage)%self.stride))
        rsp=uc.reg_read(self.reg.UC_X86_REG_RSP)
        uc.reg_write(self.reg.UC_X86_REG_RIP,struct.unpack('<Q',uc.mem_read(rsp,8))[0])
        uc.reg_write(self.reg.UC_X86_REG_RSP,rsp+8)

    def run(self,context,node_range,root_count):
        self.applied=[];self.visited=[]
        data=bytearray(0x80);struct.pack_into('<4Q',data,0,*context,0)
        struct.pack_into('<2h',data,0x38,*node_range)
        self.uc.mem_write(self.heap+0x2000,bytes(data))
        self.uc.mem_write(self.heap+0x2100,struct.pack('<2h',0,root_count))
        self.uc.mem_write(self.arena+0x61800,bytes(8))
        rsp=self.stack+0xf0008
        frame=bytearray(0x60);struct.pack_into('<Q',frame,0,self.stop)
        struct.pack_into('<QQ',frame,0x28,self.heap+0x5000,self.arena)
        self.uc.mem_write(rsp,bytes(frame))
        for reg,value in [('RSP',rsp),('RCX',self.handles[self.root]),('RDX',1),('R8',self.heap+0x2000),('R9',self.heap+0x2100)]:
            self.uc.reg_write(getattr(self.reg,'UC_X86_REG_'+reg),value)
        self.uc.emu_start(self.base+0x13c1540,self.stop,count=5000000)
        if self.uc.reg_read(self.reg.UC_X86_REG_RIP)!=self.stop:raise ValueError('Native hierarchy did not return')
        return dict(visited=self.visited[:],applied=self.applied[:])


def check(source,root,profile,image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    graph=from_index(source,root,profile);oracle=NativeHierarchy(image,source,root,profile)
    count=max(n['node'] for n in graph['nodes']);ranges={(0,count+1),(0,0)}
    for instance in graph['instances']:
        if instance['import_range'] is None:continue
        for boundary in instance['import_range']:
            for value in (max(0,boundary-1),boundary,boundary+1):
                if value+1<=32767:ranges.add((value,value+1))
    failures=[];cases=0
    for node_range in sorted(ranges):
        actual=load_plan(graph,DEFAULT_KEYS,node_range)
        expected=oracle.run(DEFAULT_KEYS,node_range,count);cases+=1
        visited=[dict(layout=r['source_layout'],node_base=r['node_base'],node_count=r['node_count']) for r in actual['visited']]
        applied=[{k:r[k] for k in ('layout','node_base','node_count','group_offset')} for r in actual['applied']]
        if visited!=expected['visited'] or applied!=expected['applied']:
            failures.append(dict(node_range=node_range,actual=dict(visited=visited,applied=applied),expected=expected))
    return dict(profile=profile,cases=cases,failures=failures,source_sha256={k:sha(v) for k,v in oracle.raw.items()},
                native_image_sha256=IMAGE_SHA,native_entry='013C1540',resource_handles_remapped=True,
                hooks=[f'{r:08X}' for r in oracle.hooks],
                verification_scope='recursive order, import-range filtering and group lookup; no UI writes or connection setup',
                latest_native_scheduler_verified=False,gameplay_input_semantics_verified=False)


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('source',type=Path);p.add_argument('root')
    p.add_argument('--profile',choices=['latest','sk2999'],default='latest')
    p.add_argument('--image',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();report=check(a.source,a.root,a.profile,a.image);write(a.output,report)
    print(dict(cases=report['cases'],failures=len(report['failures'])))
    if report['failures']:raise SystemExit(1)
