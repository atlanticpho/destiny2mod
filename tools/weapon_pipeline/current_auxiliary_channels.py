"""Current raw20/raw28 named source channels, not bone or gameplay bindings.

The original 51CBA0 dispatcher uses the raw90 name table and raw118/raw11C
masks. 51A9D0 associates each set bit with a compact source ordinal; 60F270
evaluates type2 scalars and 60DD60/60F770 evaluate the admitted type1 vec4.
Only finite source-frame time is supplied. Runtime controller weights, the
physical named-channel owner, raw38/40/48 auxiliary pose combination and the
whole-clip dispatcher remain outside this contract.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib
import struct
import sys

PROJECT=_project_path(Path(__file__)).resolve().parents[2]
CURRENT=_project_path(PROJECT/'tools/destiny_skill_assets/latest')
sys.path[:0]=[str(_project_path(PROJECT/'build/weapon-tools/python')),str(CURRENT)]
import numpy as np
import unicorn
from unicorn import x86_const as ux
from capstone import x86 as cx
import current_control_codec as codec
import current_codec_primitives as primitives
from probe_current_control_codec import CurrentControlVM
from trace_player import resource
from trace_action_graph import typed
from divinity_current_native_index import BASE,CurrentNativeIndex

IMAGE=_project_path(PROJECT/'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin')
IMAGE_SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
LEAVES=((0xD790E0,0xD790F5),(0xD795A0,0xD795A8),(0xD795B0,0xD795C5),
        (0xD795D0,0xD795D8),(0xD798D0,0xD798D8),(0x16BF140,0x16BF15A))
FUNCTIONS=(0x60F270,0x60DD60,0x60F770,0x51A9D0)
F=np.float32

def need(value,message):
    if not value:raise ValueError(message)

def capability():
    return dict(named_source_scalars=True,named_source_vectors=True,native_request_binding=True,
        source_frame_time=True,physical_named_owner=False,bone_assignment=False,
        gameplay_semantics=False,auxiliary_pose_combination=False,whole_clip_decoded=False,
        type1_native_comparison='current immutable serialized starts; runtime starts initialization not asserted')

def _array(data,pointer,relative,stride,cls,fmt):
    a,r=codec.array(data,pointer+relative,stride,cls,fmt)
    need(not len(a) or r['data_offset']+len(a)*stride<=len(data),'Named array extent exceeds source')
    return a,r

def parse_named_channels(data):
    need(len(data)>=0x148 and struct.unpack_from('<Q',data)[0]==len(data),'Invalid current source length')
    frames=struct.unpack_from('<H',data,0x140)[0]
    need(1<=frames<=10000,'Named source frame count outside contract')
    names=np.array([struct.unpack_from('<I',data,p)[0] for p in typed(data,0x90,4,0x80800070)],dtype='<u4')
    need(1<=len(names)<=16 and len(set(names.tolist()))==len(names),'Named source table must contain 1..16 unique hashes')
    masks=struct.unpack_from('<II',data,0x118)
    need(all(m>>len(names)==0 for m in masks),'Named mask addresses undeclared source names')
    need(masks[0]&masks[1]==0 and masks[0]|masks[1]==(1<<len(names))-1,'Named masks must provide a disjoint complete source namespace')
    bindings=[[i for i in range(len(names)) if mask>>i&1] for mask in masks]
    streams=[]
    for pointer,cls,indices in ((0x20,0x80808B4C,bindings[0]),(0x28,0x80808B48,bindings[1])):
        target=resource(data,pointer)
        if not indices:
            need(target is None,'Unselected named stream is outside the admitted contract')
            streams.append(None);continue
        need(target is not None and target[0]==cls,'Named stream class differs')
        p=target[1];need(p+16<=len(data),'Named stream header outside source')
        version,count=struct.unpack_from('<HH',data,p)
        need(count==len(indices),'Named stream/mask compact ordinals disagree')
        if pointer==0x20:
            need(version==2 and struct.unpack_from('<I',data,p+12)[0]==frames,'Named scalar version/frame mismatch')
            specs=((16,2,0x80808B52,'H'),(32,2,0x8080000A,'H'),(48,4,0x8080000F,'f'),(64,4,0x8080000F,'f'))
            pairs=[_array(data,p,*spec) for spec in specs];selectors,words,ranges,offsets=[a for a,r in pairs]
            need(len(selectors)==len(ranges)==len(offsets)==count,'Named scalar parameter extents differ')
            need(np.isfinite(ranges).all() and np.isfinite(offsets).all(),'Nonfinite named scalar quantization')
            spans=[];tracks=[]
            for ordinal,selector in enumerate(selectors):
                mode,index=int(selector)>>14,int(selector)&0x3fff
                need(mode in (1,2),'Unsupported named scalar selector mode')
                sample=None
                if mode==1:
                    start=index*frames;need(start+frames<=len(words),'Named scalar samples exceed their array')
                    sample=words[start:start+frames].astype('<u2');spans.extend(range(start,start+frames))
                tracks.append(dict(mode=mode,source_ordinal=ordinal,name_index=indices[ordinal],selector=int(selector),
                    words=sample,range=F(ranges[ordinal]),offset=F(offsets[ordinal])))
            need(sorted(spans)==list(range(len(words))),'Named scalar sample ownership is not exact and unique')
            streams.append(dict(pointer=pointer,payload=p,codec_class=f'{cls:08X}',tracks=tracks,arrays=[r for a,r in pairs]))
        else:
            need(version==1 and count==1,'Only the current bounded single named vec4 curve is admitted')
            specs=((16,2,0x80800006,'h'),(32,2,0x80800006,'h'),(48,1,0x80800009,'B'),
                   (64,1,0x80800009,'B'),(80,4,0x8080000F,'f'),(96,4,0x8080000F,'f'),(112,2,0x80800006,'h'))
            pairs=[_array(data,p,*spec) for spec in specs];dense,words,times,tangents,ranges,offsets,selectors=[a for a,r in pairs]
            need([len(a) for a,r in pairs]==[0,11,1,4,1,1,2] and selectors.tolist()==[1,11],
                 'Named vector selector or exact encoded ownership differs')
            need(words[:3].tolist()==[0,0,1] and times.tolist()==[frames-1] and frames>=2,
                 'Named vector curve header/time extent differs')
            need(np.isfinite(ranges).all() and np.isfinite(offsets).all(),'Nonfinite named vector quantization')
            track=dict(version=1,component='unassigned_vec4',kind='curve',source_ordinal=0,name_index=indices[0],
                words=words[3:].astype('<i2').reshape(2,4),times=times.astype('u1'),
                tangents=tangents.astype('u1').reshape(1,4),range=F(ranges[0]),offset=F(offsets[0]))
            streams.append(dict(pointer=pointer,payload=p,codec_class=f'{cls:08X}',tracks=[track],arrays=[r for a,r in pairs]))
    return dict(frames=frames,names=names,masks=masks,bindings=bindings,streams=streams)

def evaluate_named_channels(parsed,time):
    need(np.isfinite(time) and 0<=time<=parsed['frames']-1,'Named time outside finite source-frame extent')
    context=primitives.frame_context(float(time),parsed['frames']);result=np.full((len(parsed['names']),4),np.nan,dtype='<f4')
    for stream in parsed['streams']:
        if stream is None:continue
        for track in stream['tracks']:
            if stream['pointer']==0x20:
                value=track['offset']
                if track['mode']==1:
                    endpoints=[]
                    for i in (context['first'],context['second']):
                        endpoints.append(F(F(F(track['words'][i])*track['range'])/F(65535.))+track['offset'])
                    value=F(F(endpoints[1]*context['second_weight'])+F(endpoints[0]*context['first_weight']))
                result[track['name_index']]=value
            else:result[track['name_index']]=codec.curved_linear(track,float(time),parsed['frames'])
    need(np.isfinite(result).all(),'Named output was not fully supplied by source')
    return result

class CurrentNamedChannelsVM(CurrentControlVM):
    def __init__(self,native):
        need(native.sha256==IMAGE_SHA,'Current named consumer image changed')
        self.capture=False;self.output_writes=set();super().__init__(native)
        blocks=list(LEAVES)
        for function in FUNCTIONS:blocks.extend((a,b) for a,b,_ in native.groups[function])
        self.parts=[];pages=set()
        for a,b in blocks:
            code=list(native.md.disasm(native.image[a:b],BASE+a))
            need(code and code[-1].address+code[-1].size==BASE+b,'Incomplete current named consumer instruction range')
            self.code_ranges.append((BASE+a,BASE+b));self.parts.append(dict(start_rva=f'{a:08X}',end_rva=f'{b:08X}',sha256=hashlib.sha256(native.image[a:b]).hexdigest()))
            for ins in code:
                self.instructions[ins.address]=ins;pages.update(range(ins.address&~4095,(ins.address+ins.size+4095)&~4095,4096))
                for op in ins.operands:
                    if op.type==cx.X86_OP_MEM and op.mem.base==cx.X86_REG_RIP:
                        z=ins.address+ins.size+op.mem.disp;self.constants.append((z,z+op.size));pages.update(range(z&~4095,(z+op.size+4095)&~4095,4096))
        mapped=[(a,b+1) for a,b,_ in self.vm.mem_regions()]
        for page in sorted(pages):
            if not any(a<=page<b for a,b in mapped):self.vm.mem_map(page,4096);self.vm.mem_write(page,native.image[page-BASE:page-BASE+4096])
            permissions=unicorn.UC_PROT_READ
            if any(a<page+4096 and page<b for a,b in self.code_ranges):permissions|=unicorn.UC_PROT_EXEC
            self.vm.mem_protect(page,4096,permissions)
    def on_memory(self,vm,access,address,size,value,extra):
        if self.capture and access==unicorn.UC_MEM_WRITE and self.OUTPUT<=address<address+size<=self.OUTPUT+self.output_size:
            self.output_writes.update(range(address-self.OUTPUT,address-self.OUTPUT+size))
        super().on_memory(vm,access,address,size,value,extra)
    def requests(self,mask_pointer,count,padding):
        # The original builder writes +0 and +2, but leaves each record's +1
        # padding untouched. Poison that padding instead of inventing zeroes.
        self.vm.mem_write(self.BUFFER+0x80,bytes([padding])*72)
        for name in ('RAX','RBX','RCX','RDX','RSI','RDI','RBP',*('R'+str(i) for i in range(8,16))):self.vm.reg_write(getattr(ux,'UC_X86_REG_'+name),0)
        sp=self.STACK+0x10008;self.vm.mem_write(sp-0x2000,bytes(0x2200));self.vm.mem_write(sp,struct.pack('<Q',self.STOP));self.vm.reg_write(ux.UC_X86_REG_RSP,sp)
        for name,value in (('RCX',0),('RDX',count-1),('R8',1),('R9',mask_pointer)):self.vm.reg_write(getattr(ux,'UC_X86_REG_'+name),value)
        self.vm.mem_write(sp+0x28,struct.pack('<Q',self.BUFFER+0x80));self.vm.emu_start(BASE+0x51A9D0,self.STOP,count=10000)
        need(self.vm.reg_read(ux.UC_X86_REG_RIP)==self.STOP,'Original named request builder did not return')
        size=struct.unpack('<H',self.vm.mem_read(self.BUFFER+0x80,2))[0];need(size<=count,'Original named request exceeds names')
        return bytes(self.vm.mem_read(self.BUFFER+0x80,2+size*4))
    def bind(self,data,parsed):
        self.load_source(data,len(parsed['names']))
        for function,expected in ((0xD798D0,0x90),(0xD795A0,0x118),(0xD795D0,0x11C),
                (0xD790E0,parsed['streams'][0]['payload'] if parsed['streams'][0] else None),
                (0xD795B0,parsed['streams'][1]['payload'] if parsed['streams'][1] else None)):
            self.execute(function,dict(RCX=self.SOURCE+0x10))
            need(self.vm.reg_read(ux.UC_X86_REG_RAX)==(self.SOURCE+expected if expected is not None else 0),'Original named source getter differs')
        self.request_rows=[];self.alternate_request_rows=[]
        for mask_pointer,indices in zip((0x118,0x11C),parsed['bindings']):
            for padding,destination in ((0xA5,self.request_rows),(0x5A,self.alternate_request_rows)):
                actual=self.requests(self.SOURCE+mask_pointer,len(parsed['names']),padding)
                expected=struct.pack('<H',len(indices))+b''.join(struct.pack('<BBH',name,padding,ordinal) for ordinal,name in enumerate(indices))
                need(actual==expected,'Original mask/name compact ordinal binding differs');destination.append(actual)
    def sample_named(self,parsed,time,poison,alternate_requests=False):
        size=len(parsed['names'])*16;self.vm.mem_write(self.OUTPUT,struct.pack('<I',poison)*(self.output_size//4));self.output_writes=set()
        self.execute(0x51A560,dict(RCX=self.BUFFER,R8=parsed['frames']),{'XMM1':[float(time),0.,0.,0.]})
        self.capture=True
        try:
            requests=self.alternate_request_rows if alternate_requests else self.request_rows
            for function,stream,request in zip((0x60F270,0x60DD60),parsed['streams'],requests):
                if stream is None:continue
                self.vm.mem_write(self.BUFFER+0x80,request)
                self.execute(function,dict(RCX=self.SOURCE+stream['payload'],RDX=self.BUFFER,R8=self.BUFFER+0x80,R9=self.OUTPUT))
        finally:self.capture=False
        need(self.output_writes==set(range(size)),'Original named output extent not fully and exactly written')
        result=np.frombuffer(self.vm.mem_read(self.OUTPUT,size),'<f4').reshape(-1,4).copy()
        need(np.isfinite(result).all(),'Original named output contains poison/nonfinite values')
        return result

def sample_named_channels(data,source_frame_times,native):
    parsed=parse_named_channels(data);times=np.asarray(source_frame_times,dtype='<f8')
    need(times.ndim==1 and len(times)>0 and np.isfinite(times).all() and (times>=0).all() and (times<=parsed['frames']-1).all(),
         'Named times outside finite source-frame extent')
    vm=CurrentNamedChannelsVM(native);vm.bind(data,parsed);values=[];maximum=0.
    for time in times:
        reference=evaluate_named_channels(parsed,float(time));a=vm.sample_named(parsed,float(time),0x7FC0A5A5);b=vm.sample_named(parsed,float(time),0xFFC05A5A,True)
        need(a.tobytes()==b.tobytes(),'Original named output depends on prior poison')
        error=float(np.max(np.abs(a-reference)));need(error<=2e-7,'Current named native/reference mismatch')
        maximum=max(maximum,error);values.append(a)
    arrays=dict(named_source_frame_times=times,named_source_hashes=parsed['names'],named_source_values_xyzw=np.stack(values),
                named_source_scalar_mask=np.array([parsed['masks'][0]],dtype='<u4'),named_source_vector_mask=np.array([parsed['masks'][1]],dtype='<u4'))
    report=dict(schema='current_named_source_channels_v1',source_sha256=hashlib.sha256(data).hexdigest(),
        current_image_sha256=native.sha256,frames=parsed['frames'],samples=len(times),
        named_hashes=[f'{v:08X}' for v in parsed['names']],scalar_name_indices=parsed['bindings'][0],vector_name_indices=parsed['bindings'][1],
        original_request_hex=[r.hex() for r in vm.request_rows],original_getters_executed=True,
        alternate_original_request_hex=[r.hex() for r in vm.alternate_request_rows],
        original_request_padding_poison_independent=True,
        original_source_consumers_executed=['0060F270','0060DD60','0060F770'],
        every_sample_two_poison_exact=True,original_output_bytes_per_sample=len(parsed['names'])*16,
        max_absolute_native_reference_error=maximum,original_instructions=vm.instruction_count,function_parts=vm.parts,
        source_array_records=[dict(pointer=s['pointer'],payload=s['payload'],codec_class=s['codec_class'],arrays=s['arrays']) for s in parsed['streams'] if s],
        current_type1_snapshot_reads=dict(vm.snapshot_reads),capability=capability())
    return arrays,report
