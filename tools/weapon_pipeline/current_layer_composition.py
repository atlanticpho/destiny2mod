"""Current 51AD70 layer composition with explicit offline MC action inputs.

Unmodified current codecs and composition math run in Unicorn. The resource
page and single-action layer are harness inputs, not recovered gameplay state.
Auxiliary pose/IK is a separate downstream step; this module never authorizes
whole-weapon export by itself.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from collections import Counter
import hashlib
import struct
import sys
from pathlib import Path

PROJECT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(PROJECT/'build/weapon-tools/python')),str(_project_path(PROJECT/'tools/destiny_skill_assets/latest'))]
import numpy as np
import unicorn as uc
from unicorn import x86_const as x
from current_pose_selection import IMAGE,IMAGE_SHA,BASE,CurrentNativeIndex,groups
from trace_player import resource
from trace_action_graph import typed
from probe_current_default_solver import INITIALIZERS


class CurrentLayerVM:
    ARENA,STACK,PAGES,SOURCE,STOP=0x50000000,0x60000000,0x70000000,0x80000000,0x90000000
    SOURCE_STRIDE,SOURCE_SLOTS=0x200000,8
    GROUPS,LAYERS,RESOURCES,WEIGHTS,DEFAULT,OUTPUT=(0x50001000,0x50002000,0x50003000,0x50004000,0x50005000,0x50006000)
    def __init__(self,native=None):
        self.n=native or CurrentNativeIndex(IMAGE,expected_sha=IMAGE_SHA)
        if self.n.sha256!=IMAGE_SHA:raise ValueError('Current composition image mismatch')
        self.u=uc.Uc(uc.UC_ARCH_X86,uc.UC_MODE_64)
        size=(len(self.n.image)+4095)&~4095
        self.u.mem_map(BASE,size);self.u.mem_write(BASE,self.n.image)
        self.u.mem_protect(BASE,size,uc.UC_PROT_READ|uc.UC_PROT_EXEC)
        self.regions=[(self.ARENA,0x10000),(self.STACK,0x200000),(self.PAGES,0x10000),
                      (self.SOURCE,self.SOURCE_STRIDE*self.SOURCE_SLOTS),(self.STOP,4096)]
        for a,s in self.regions:self.u.mem_map(a,s)
        # One current handle page: 0x2000 -> the unchanged source clip bytes.
        self.u.mem_write(self.PAGES,struct.pack('<Q',self.PAGES+0x1000))
        self.u.mem_write(self.PAGES+0x1048,struct.pack('<Q',self.SOURCE))
        self.u.mem_write(self.PAGES+0x1070,struct.pack('<Ii',0x200000,0))
        self.u.mem_write(BASE+0x3019600,struct.pack('<Q',self.PAGES))
        self.u.mem_write(self.ARENA+0x10,struct.pack('<Q',self.STACK))
        self.u.reg_write(x.UC_X86_REG_GS_BASE,self.ARENA)
        pe=struct.unpack_from('<I',self.n.image,0x3C)[0]
        count=struct.unpack_from('<H',self.n.image,pe+6)[0]
        start=pe+24+struct.unpack_from('<H',self.n.image,pe+20)[0]
        self.mutable=[]
        for i in range(count):
            p=start+40*i;s,a=struct.unpack_from('<II',self.n.image,p+8)
            flags=struct.unpack_from('<I',self.n.image,p+36)[0]
            if flags&0x80000000:self.mutable.append((BASE+a,BASE+a+s))
        self.globals=[(BASE+0x3019600,BASE+0x3019608),
                      (BASE+0x2AB0CA8,BASE+0x2AB0CB0), # security cookie
                      (BASE+0x33406A0,BASE+0x33406D0)] # static frame-zero context
        self.instructions=Counter();self.functions=Counter();self.read_globals=Counter();self.decoded={}
        self.u.hook_add(uc.UC_HOOK_CODE,self.code)
        self.u.hook_add(uc.UC_HOOK_MEM_READ|uc.UC_HOOK_MEM_WRITE,self.memory)
        self.u.hook_add(uc.UC_HOOK_MEM_INVALID,self.invalid)
        self.output_writes=set();self.capture=False
        self.initializing=False;self.initializer_target=None
        for fn,(end,source,target,raw) in INITIALIZERS.items():
            if self.n.image[fn:end].hex()!=raw:raise ValueError('Current SRT constant initializer changed')
            self.globals.append((BASE+target,BASE+target+16))
            self.initializer_target=(BASE+target,BASE+target+16)
            self.u.mem_protect((BASE+target)&~4095,4096,uc.UC_PROT_READ|uc.UC_PROT_WRITE)
            self.initializing=True
            try:self.call(fn,{})
            finally:
                self.initializing=False
                self.u.mem_protect((BASE+target)&~4095,4096,uc.UC_PROT_READ)
        # Current static initializer 41D20 supplies the constant-stream frame
        # context's interpolation weights. Integer frame indices are C++ zero
        # initialization, verified against this current pre-init image.
        if any(self.n.image[0x33406A0:0x33406D0]):raise ValueError('Static frame context changed')
        self.initializing=True
        self.initializer_target=(BASE+0x33406B0,BASE+0x33406D0)
        self.u.mem_protect((BASE+0x33406A0)&~4095,4096,uc.UC_PROT_READ|uc.UC_PROT_WRITE)
        try:self.call(0x41D20,{})
        finally:
            self.initializing=False
            self.u.mem_protect((BASE+0x33406A0)&~4095,4096,uc.UC_PROT_READ)
        # Current activity startup's bounded identity-index loop. Execute only
        # this independent loop, before the following host registrations.
        start,end,target=0x3E6050,0x3E6060,0x32E38D0
        if self.n.image[start:end].hex()!='668901488d4902ffc03dfe0300007cf0':
            raise ValueError('Current identity-index initializer changed')
        self.globals.append((BASE+target,BASE+target+0x3FE*2))
        self.initializing=True;self.initializer_target=(BASE+target,BASE+target+0x3FE*2)
        page=(BASE+target)&~4095
        self.u.mem_protect(page,8192,uc.UC_PROT_READ|uc.UC_PROT_WRITE)
        self.u.reg_write(x.UC_X86_REG_RAX,0);self.u.reg_write(x.UC_X86_REG_RCX,BASE+target)
        try:self.u.emu_start(BASE+start,BASE+end,count=10000)
        finally:
            self.initializing=False;self.u.mem_protect(page,8192,uc.UC_PROT_READ)
        if bytes(self.u.mem_read(BASE+target,0x3FE*2))!=struct.pack('<1022H',*range(1022)):
            raise ValueError('Current identity-index initialization failed')

    def invalid(self,u,access,address,size,value,_):
        raise ValueError(f'Unmapped composition memory {address:X}+{size} at {u.reg_read(x.UC_X86_REG_RIP)-BASE:X}')

    def memory(self,u,access,address,size,value,_):
        write=access==uc.UC_MEM_WRITE
        if self.capture and write and self.OUTPUT<=address<address+size<=self.OUTPUT+4096:
            self.output_writes.update(range(address-self.OUTPUT,address-self.OUTPUT+size))
        if BASE<=address<BASE+len(self.n.image):
            if write and self.initializing and self.initializer_target[0]<=address<address+size<=self.initializer_target[1]:return
            if write:raise ValueError(f'Composition writes current image {address-BASE:X}')
            if any(a<=address<b for a,b in self.mutable):
                self.read_globals[f'{address-BASE:X}+{size}']+=1
                if not any(a<=address<address+size<=b for a,b in self.globals):
                    raise ValueError(f'Unbound mutable global {address-BASE:X}+{size} at {u.reg_read(x.UC_X86_REG_RIP)-BASE:X}')
            return
        if any(a<=address<address+size<=a+s for a,s in self.regions):
            if write and (self.SOURCE<=address<self.SOURCE+self.SOURCE_STRIDE*self.SOURCE_SLOTS or self.PAGES<=address<self.PAGES+0x10000):
                raise ValueError('Composition modified source/resource page')
            return
        raise ValueError(f'Composition memory outside declared extents {address:X}')

    def returning(self):
        sp=self.u.reg_read(x.UC_X86_REG_RSP);target=struct.unpack('<Q',self.u.mem_read(sp,8))[0]
        self.u.reg_write(x.UC_X86_REG_RSP,sp+8);self.u.reg_write(x.UC_X86_REG_RIP,target)

    def code(self,u,address,size,_):
        if address==self.STOP:u.emu_stop();return
        if not BASE+0x1000<=address<BASE+0x215C000:
            raise ValueError(f'Composition escaped current code: {address:X}')
        rva=address-BASE;self.instructions[rva]+=1
        if rva==0x1AAFE5C: # verified VCRUNTIME140.dll!memset import
            dest,value,count=[u.reg_read(reg) for reg in (x.UC_X86_REG_RCX,x.UC_X86_REG_RDX,x.UC_X86_REG_R8)]
            if count>0x10000:raise ValueError('Composition memset exceeds bounded scratch extent')
            self.memory(u,uc.UC_MEM_WRITE,dest,count,0,None)
            u.mem_write(dest,bytes([value&255])*count);u.reg_write(x.UC_X86_REG_RAX,dest);self.returning();return
        if rva==0x1AAFE3E: # current memcpy import thunk; no animation math
            dest,source,count=[u.reg_read(reg) for reg in (x.UC_X86_REG_RCX,x.UC_X86_REG_RDX,x.UC_X86_REG_R8)]
            if count>0x10000:raise ValueError('Composition memcpy exceeds pose extent')
            self.memory(u,uc.UC_MEM_READ,source,count,0,None);self.memory(u,uc.UC_MEM_WRITE,dest,count,0,None)
            u.mem_write(dest,bytes(u.mem_read(source,count)));u.reg_write(x.UC_X86_REG_RAX,dest);self.returning();return
        if rva not in self.decoded:
            ins=next(self.n.md.disasm(self.n.image[rva:rva+size],address))
            self.decoded[rva]=(ins.mnemonic,ins.op_str)
        mnemonic,operand=self.decoded[rva]
        if mnemonic in ('syscall','sysenter','int','rdtsc','rdrand','rdseed'):
            raise ValueError('Composition requested a host service or nondeterministic instruction')
        if mnemonic=='call':self.functions[operand]+=1

    def call(self,entry,regs,stack_args=b''):
        for name in ('RAX','RBX','RCX','RDX','RSI','RDI','RBP',*('R'+str(i) for i in range(8,16))):
            self.u.reg_write(getattr(x,'UC_X86_REG_'+name),0)
        for i in range(16):self.u.reg_write(getattr(x,'UC_X86_REG_XMM'+str(i)),0)
        sp=self.STACK+0x1F0008
        self.u.mem_write(sp,struct.pack('<Q',self.STOP));self.u.mem_write(sp+0x28,stack_args)
        self.u.reg_write(x.UC_X86_REG_RSP,sp)
        for name,value in regs.items():self.u.reg_write(getattr(x,'UC_X86_REG_'+name),value)
        self.u.emu_start(BASE+entry,self.STOP,count=2000000)
        if self.u.reg_read(x.UC_X86_REG_RIP)!=self.STOP:raise ValueError('Composition instruction limit')

    def sample(self,clip,rig,time,weight=1.,initial=None,poison=0xA5):
        return self.sample_weighted(clip,rig,[dict(frame=time,weight=1.)],
                                    weight=weight,initial=initial,poison=poison)

    def stage_source_stack(self,layers):
        """Marshal sorted original layers for the controls/auxiliary consumers.

        Sources are unchanged clips in eight existing handle-page slots. The
        original source index/count bytes and separate source weights are kept;
        this does not create host-authored animation or an activity selector.
        """
        if not 1<=len(layers)<=64:raise ValueError('Source layer stack extent')
        clips=[];records=[];weights=[];headers=[]
        ordered=sorted(layers,key=lambda row:row['layer_id'])
        for layer in ordered:
            outer=layer['weight'];sources=layer['sources']
            if not np.isfinite(outer) or not 0<=outer<=1:raise ValueError('Source layer outer weight')
            if not 1<=len(sources)<=3:raise ValueError('Source layer sample extent')
            if (any(not np.isfinite(s['weight']) or s['weight']<0 for s in sources)
                    or abs(sum(s['weight'] for s in sources)-1)>1e-5):raise ValueError('Source layer sample weights')
            first=len(records)
            if first+len(sources)>255:raise ValueError('Source sample index extent')
            headers.append(struct.pack('<fHBBI',outer,0,len(sources),first,0))
            for source in sources:
                raw=source['clip'];frame=source['frame']
                if not 0x182<=len(raw)<=self.SOURCE_STRIDE:raise ValueError('Source clip extent')
                if not np.isfinite(frame) or not 0<=frame<=struct.unpack_from('<H',raw,0x140)[0]-1:raise ValueError('Source stack time')
                if raw not in clips:
                    if len(clips)>=self.SOURCE_SLOTS:raise ValueError('Source clip handle-page capacity')
                    clips.append(raw);self.u.mem_write(self.SOURCE+(len(clips)-1)*self.SOURCE_STRIDE,raw)
                handle=0x2000+clips.index(raw)
                records.append(struct.pack('<IfiIQ',handle,float(frame),-1,0,0))
                weights.append(struct.pack('<f',source['weight']))
        self.u.mem_write(self.LAYERS,b''.join(headers))
        self.u.mem_write(self.RESOURCES,b''.join(records))
        self.u.mem_write(self.WEIGHTS,b''.join(weights))
        return ordered

    def sample_stack(self,rig,layers,initial=None,poison=0xA5):
        """Consume the whole ordered stack in one original 51AD70 call."""
        target=resource(rig,24);offsets=typed(rig,target[1]+0xC8,32,0x80809F4F)
        defaults=np.frombuffer(b''.join(rig[o:o+32] for o in offsets),'<f4').reshape(-1,8)
        count=len(defaults)
        if not 1<=count<=128:raise ValueError('Composition rig extent')
        base=defaults if initial is None else np.asarray(initial,dtype='<f4')
        if base.shape!=defaults.shape or not np.isfinite(base).all():raise ValueError('Composition base controls')
        ordered=self.stage_source_stack(layers)
        if ordered[0]['sources'][0]['clip'][0x181]!=0 and initial is None:
            raise ValueError('Additive source stack requires explicit base controls')
        self.u.mem_write(self.STACK,bytes([poison])*0x200000)
        gs=groups(rig,rig=True)
        self.u.mem_write(self.GROUPS,struct.pack('<QQ',len(gs),self.GROUPS+0x100))
        self.u.mem_write(self.GROUPS+0x100,b''.join(struct.pack('<IHH',*g) for g in gs))
        self.u.mem_write(self.DEFAULT,defaults.tobytes());self.u.mem_write(self.OUTPUT,base.tobytes())
        self.output_writes=set();self.capture=True
        try:self.call(0x51AD70,dict(RCX=0,RDX=count-1,R8=count,R9=self.DEFAULT),
            struct.pack('<7Q',count,self.GROUPS,self.LAYERS,len(ordered),self.RESOURCES,self.WEIGHTS,self.OUTPUT))
        finally:self.capture=False
        result=np.frombuffer(self.u.mem_read(self.OUTPUT,count*32),'<f4').reshape(-1,8).copy()
        if not np.isfinite(result).all():raise ValueError('Nonfinite current source-stack output')
        return result,dict(current_image_sha256=self.n.sha256,entry='0051AD70',
            rig_sha256=hashlib.sha256(rig).hexdigest(),source_layer_count=len(ordered),
            layers=[dict(layer_id=row['layer_id'],weight=row['weight'],sources=[
                dict(source_sha256=hashlib.sha256(s['clip']).hexdigest(),frame=float(s['frame']),weight=float(s['weight']))
                for s in row['sources']]) for row in ordered],
            default_tail='owned current rig defaults',whole_clip_decoded=False,
            code_instructions=sum(self.instructions.values()),functions=dict(self.functions),
            mutable_globals=dict(self.read_globals),output_written_bytes=len(self.output_writes))

    def sample_weighted(self,clip,rig,samples,weight=1.,initial=None,poison=0xA5):
        """One original layer with up to three samples of the same source clip.

        51AD70 reads the source count at layer+6 and first source at layer+7;
        each 24-byte source record retains its own frame and float weight.
        Pose-space triangle samples must be combined inside this layer, never
        by successively applying three weighted additive layers.
        """
        target=resource(rig,24);offsets=typed(rig,target[1]+0xC8,32,0x80809F4F)
        defaults=np.frombuffer(b''.join(rig[o:o+32] for o in offsets),'<f4').reshape(-1,8)
        count=len(defaults)
        if not 1<=count<=128 or len(clip)>0x200000:raise ValueError('Composition extent')
        if not 1<=len(samples)<=3:raise ValueError('Composition source sample count')
        end=struct.unpack_from('<H',clip,0x140)[0]-1
        if any(not np.isfinite(s['frame']) or not 0<=s['frame']<=end for s in samples):raise ValueError('Composition source time')
        if (any(not np.isfinite(s['weight']) or s['weight']<0 for s in samples)
                or abs(sum(s['weight'] for s in samples)-1)>1e-5):raise ValueError('Composition source weights')
        if not 0<=weight<=1 or not np.isfinite(weight):raise ValueError('Composition weight')
        if clip[0x181]!=0 and initial is None:raise ValueError('Additive composition requires explicit base controls')
        base=defaults if initial is None else np.asarray(initial,dtype='<f4')
        if base.shape!=defaults.shape or not np.isfinite(base).all():raise ValueError('Composition base controls')
        self.u.mem_write(self.STACK,bytes([poison])*0x200000)
        self.u.mem_write(self.SOURCE,clip)
        gs=groups(rig,rig=True)
        self.u.mem_write(self.GROUPS,struct.pack('<QQ',len(gs),self.GROUPS+0x100))
        self.u.mem_write(self.GROUPS+0x100,b''.join(struct.pack('<IHH',*g) for g in gs))
        self.u.mem_write(self.LAYERS,struct.pack('<fHBBI',weight,0,len(samples),0,0))
        self.u.mem_write(self.RESOURCES,b''.join(struct.pack('<IfiIQ',0x2000,float(s['frame']),-1,0,0) for s in samples))
        self.u.mem_write(self.WEIGHTS,b''.join(struct.pack('<f',s['weight']) for s in samples))
        self.u.mem_write(self.DEFAULT,defaults.tobytes());self.u.mem_write(self.OUTPUT,base.tobytes())
        self.output_writes=set();self.capture=True
        try:self.call(0x51AD70,dict(RCX=0,RDX=count-1,R8=count,R9=self.DEFAULT),
            struct.pack('<7Q',count,self.GROUPS,self.LAYERS,1,self.RESOURCES,self.WEIGHTS,self.OUTPUT))
        finally:self.capture=False
        result=np.frombuffer(self.u.mem_read(self.OUTPUT,count*32),'<f4').reshape(-1,8).copy()
        if not np.isfinite(result).all():raise ValueError('Nonfinite current composition output')
        proof=dict(current_image_sha256=self.n.sha256,entry='0051AD70',
            source_sha256=hashlib.sha256(clip).hexdigest(),rig_sha256=hashlib.sha256(rig).hexdigest(),
            source_frame_time=float(samples[0]['frame']),weight=weight,composition_mode=clip[0x181],
            default_tail='owned current rig defaults',whole_clip_decoded=False,
            code_instructions=sum(self.instructions.values()),functions=dict(self.functions),
            mutable_globals=dict(self.read_globals),output_written_bytes=len(self.output_writes))
        if len(samples)>1:proof['source_samples']=[dict(frame=float(s['frame']),weight=float(s['weight'])) for s in samples]
        return result,proof


if __name__=='__main__':
    import argparse,json
    p=argparse.ArgumentParser();p.add_argument('clip',type=Path);p.add_argument('rig',type=Path);p.add_argument('--frame',type=float,default=0.)
    a=p.parse_args();vm=CurrentLayerVM()
    value,report=vm.sample(a.clip.read_bytes(),a.rig.read_bytes(),a.frame)
    print(json.dumps(report,indent=2));print(value[-8:].tolist())
