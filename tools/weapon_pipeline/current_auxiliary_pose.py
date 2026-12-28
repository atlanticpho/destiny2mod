"""Current raw30 source rows and raw38/40 weights/raw48 SRT, without selection.

1751000 obtains these four resources through D79980/D79870/D79960/D798B0.
Its runtime collection and A61760 active mask are deliberately not constructed.
This module exhaustively samples serialized source ordinals, then compares the
admitted scalar/SRT consumers and final quaternion normalization with current
instructions. It does not combine the rows with primary controls or MC bones.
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
sys.path[:0]=[str(_project_path(PROJECT/'build/weapon-tools/python')),str(_project_path(PROJECT/'tools/destiny_skill_assets/latest'))]
import numpy as np
import unicorn
from unicorn import x86_const as ux
from capstone import x86 as cx
import current_control_codec as codec
import current_codec_primitives as primitives
from current_auxiliary_channels import CurrentNamedChannelsVM,need,IMAGE,IMAGE_SHA
from divinity_current_native_index import BASE
from trace_player import resource
from trace_action_graph import typed

F=np.float32
GETTERS=((0xD79980,0x30),(0xD79870,0x38),(0xD79960,0x40),(0xD798B0,0x48))
CONSUMERS=(0x60E5E0,0x60DC60,0x60EA90,0x16C36E0)
NORMALIZE=(0x1751455,0x17514C1)

def capability():
    return dict(source_row_weights=True,source_row_srt=True,source_frame_time=True,
        active_mask_selected=False,runtime_collection_built=False,primary_control_combination=False,
        physical_owner_bound=False,bone_assignment=False,whole_clip_decoded=False,
        type1_native_comparison='current immutable serialized starts; runtime starts initialization not asserted')

def source_array(data,p,offset,stride,cls,fmt):
    values,record=codec.array(data,p+offset,stride,cls,fmt)
    if len(values):need(record['data_offset']+len(values)*stride<=len(data),'Auxiliary array exceeds raw source')
    return values,record

def exact_ownership(values,spans,purpose):
    need(sorted(i for start,end in spans for i in range(start,end))==list(range(len(values))),
         purpose+' source ownership is not exact and unique')

def parse_curves(data,p,frames,components,scalar):
    specs=[(16,2,0x80800006,'h'),(32,2,0x80800006,'h'),(48,1,0x80800009,'B'),(64,1,0x80800009,'B')]
    specs+=([(80,2,0x80800006,'h')] if scalar else
            [(80,4,0x8080000F,'f'),(96,4,0x8080000F,'f'),(112,2,0x80800006,'h')])
    pairs=[source_array(data,p,*spec) for spec in specs]
    arrays={spec[0]:pair[0] for spec,pair in zip(specs,pairs)}
    starts=arrays[80 if scalar else 112];count=sum(c[1] for c in components)
    need(len(starts)==count+1,'Auxiliary starts/count mismatch')
    if not scalar:
        parameters=sum(count for component,count,width,tangent_width in components if component!='rotation')
        need(len(arrays[80])==len(arrays[96])==parameters,'Auxiliary quantization parameter extent differs')
        need(np.isfinite(arrays[80]).all() and np.isfinite(arrays[96]).all(),'Nonfinite auxiliary quantization')
    used={16:[],32:[],64:[]};tracks=[];selector=parameter=0
    for component,count,width,tangent_width in components:
        for ordinal in range(count):
            start=int(starts[selector]);selector+=1
            need(start!=0,'Zero auxiliary selector is unsupported')
            track=dict(version=1,component=component,source_ordinal=ordinal,kind='dense' if start<0 else 'curve')
            if component!='rotation':
                track.update(range=F(1.) if scalar else F(arrays[80][parameter]),
                             offset=F(0.) if scalar else F(arrays[96][parameter]));parameter+=1
            base=abs(start)-1
            if start<0:
                size=frames*width;track['words']=codec.slice_checked(arrays[16],base,size,'Auxiliary dense samples').astype('<i2').reshape(frames,width)
                used[16].append((base,base+size))
            else:
                ti,tangent,segments=map(int,codec.slice_checked(arrays[32],base,3,'Auxiliary curve header'))
                need(0<segments<=4096 and ti>=0 and tangent>=0,'Auxiliary curve header outside finite bounds')
                size=(segments+1)*width
                track['words']=codec.slice_checked(arrays[32],base+3,size,'Auxiliary curve words').astype('<i2').reshape(segments+1,width)
                track['times']=codec.slice_checked(arrays[48],ti,segments,'Auxiliary curve times').astype('u1')
                track['tangents']=codec.slice_checked(arrays[64],tangent,segments*tangent_width,'Auxiliary curve tangents').astype('u1').reshape(segments,tangent_width)
                need((track['times']>0).all() and int(track['times'].astype('i8').sum())==frames-1,'Auxiliary curve time coverage differs')
                used[32].append((base,base+3+size));used[64].append((tangent,tangent+segments*tangent_width))
            tracks.append(track)
    for offset,spans in used.items():exact_ownership(arrays[offset],spans,'Auxiliary curve')
    return tracks,[record for values,record in pairs]

def parse_scalar(data,pointer,frames,count):
    cls,p=resource(data,pointer);version,actual=struct.unpack_from('<HH',data,p)
    need(actual==count,'Auxiliary scalar/source row count mismatch')
    if version==1:
        need(cls==0x80808B4E,'Wrong auxiliary type1 scalar schema')
        tracks,records=parse_curves(data,p,frames,[('scale',count,1,1)],True)
    else:
        need(version==2 and cls==0x80808B4C and struct.unpack_from('<I',data,p+12)[0]==frames,'Unsupported auxiliary scalar type/frame')
        specs=((16,2,0x80808B52,'H'),(32,2,0x8080000A,'H'),(48,4,0x8080000F,'f'),(64,4,0x8080000F,'f'))
        pairs=[source_array(data,p,*spec) for spec in specs];selectors,words,ranges,offsets=[v for v,r in pairs]
        need(len(selectors)==len(ranges)==len(offsets)==count,'Auxiliary scalar parameter count differs')
        need(np.isfinite(ranges).all() and np.isfinite(offsets).all(),'Nonfinite auxiliary scalar quantization')
        tracks=[];used=[]
        for ordinal,selector in enumerate(selectors):
            mode,index=int(selector)>>14,int(selector)&0x3fff
            need(mode in (1,2),'Unsupported auxiliary scalar selector')
            track=dict(version=2,component='scale',source_ordinal=ordinal,mode=mode,range=F(ranges[ordinal]),offset=F(offsets[ordinal]))
            if mode==1:
                start=index*frames;track['words']=codec.slice_checked(words,start,frames,'Auxiliary scalar words').astype('<u2')
                used.append((start,start+frames))
            tracks.append(track)
        exact_ownership(words,used,'Auxiliary scalar');records=[r for v,r in pairs]
    return dict(pointer=pointer,payload=p,version=version,codec_class=f'{cls:08X}',tracks=tracks,arrays=records)

def parse_srt(data,frames,count):
    cls,p=resource(data,0x48);version,ns,nr,nt=struct.unpack_from('<4H',data,p)
    need((ns,nr,nt)==(count,count,count),'Auxiliary SRT does not fully supply each source row')
    if version==1:
        need(cls==0x80808B43,'Wrong auxiliary type1 SRT schema')
        tracks,records=parse_curves(data,p,frames,[('scale',ns,1,1),('rotation',nr,3,4),('translation',nt,3,3)],False)
    else:
        need(version==2 and cls==0x80808B42 and struct.unpack_from('<I',data,p+16)[0]==frames,'Unsupported auxiliary SRT type/frame')
        specs=((24,2,0x8080000A,'H'),(40,4,0x8080000F,'f'),(56,4,0x8080000F,'f'))
        pairs=[source_array(data,p,*spec) for spec in specs];words,ranges,offsets=[v for v,r in pairs]
        parameters=ns+4*nr+3*nt
        need(len(words)==frames*parameters and len(ranges)==len(offsets)==parameters,'Auxiliary SRT array extents differ')
        need(np.isfinite(ranges).all() and np.isfinite(offsets).all(),'Nonfinite auxiliary SRT quantization')
        tracks=[];parameter=0
        for component,width in (('scale',1),('rotation',4),('translation',3)):
            for ordinal in range(count):
                start=parameter*frames
                tracks.append(dict(version=2,component=component,kind='uniform',source_ordinal=ordinal,
                    words=words[start:start+frames*width].astype('<u2').reshape(frames,width),
                    range=ranges[parameter:parameter+width].astype('<f4'),offset=offsets[parameter:parameter+width].astype('<f4')))
                parameter+=width
        records=[r for v,r in pairs]
    return dict(pointer=0x48,payload=p,version=version,codec_class=f'{cls:08X}',tracks=tracks,arrays=records)

def parse_source_rows(data):
    need(len(data)>=0x148 and struct.unpack_from('<Q',data)[0]==len(data),'Invalid auxiliary source length')
    frames=struct.unpack_from('<H',data,0x140)[0];need(2<=frames<=10000,'Auxiliary frame extent unsupported')
    target=resource(data,0x30);need(target is not None and target[0]==0x80808B2A,'Auxiliary typed row collection missing')
    rows=typed(data,target[1],64,0x80808B2D);count=len(rows)
    need(1<=count<=16,'Auxiliary source row count outside bounded request capacity')
    masks=np.array([struct.unpack_from('<h',data,p+2)[0] for p in rows],dtype='<i2')
    need((masks>=0).all() and (masks<1024).all(),'Auxiliary mask bit outside original 128-byte typed mask')
    for pointer in (0x38,0x40,0x48):need(resource(data,pointer) is not None,'Required auxiliary source stream absent')
    return dict(frames=frames,count=count,row_collection=target[1],rows=rows,mask_bits=masks,
        row_bytes=np.array([list(data[p:p+64]) for p in rows],dtype='u1'),
        weights=[parse_scalar(data,ptr,frames,count) for ptr in (0x38,0x40)],srt=parse_srt(data,frames,count))

def evaluate_rows(parsed,time):
    need(np.isfinite(time) and 0<=time<=parsed['frames']-1,'Auxiliary time outside finite source-frame range')
    context=primitives.frame_context(float(time),parsed['frames']);weights=np.full((parsed['count'],2),np.nan,dtype='<f4')
    for column,stream in enumerate(parsed['weights']):
        for track in stream['tracks']:
            if track['version']==1:value=codec.evaluate(track,float(time),parsed['frames'])[0]
            elif track['mode']==2:value=track['offset']
            else:
                endpoints=[F(F(F(track['words'][index])*track['range'])/F(65535.))+track['offset'] for index in (context['first'],context['second'])]
                value=F(F(endpoints[1]*context['second_weight'])+F(endpoints[0]*context['first_weight']))
            weights[track['source_ordinal'],column]=value
    poses=np.full((parsed['count'],8),np.nan,dtype='<f4')
    for track in parsed['srt']['tracks']:
        columns={'rotation':slice(0,4),'translation':slice(4,7),'scale':slice(7,8)}[track['component']]
        poses[track['source_ordinal'],columns]=codec.evaluate(track,float(time),parsed['frames'])
    for pose in poses:pose[:4]=primitives.normalize_quaternion(pose[:4])
    need(np.isfinite(weights).all() and np.isfinite(poses).all(),'Auxiliary reference left missing/nonfinite source output')
    return weights,poses

class CurrentAuxiliaryPoseVM(CurrentNamedChannelsVM):
    def __init__(self,native):
        super().__init__(native)
        blocks=[(fn,fn+21) for fn,ptr in GETTERS]+[NORMALIZE]
        for fn in CONSUMERS:blocks.extend((a,b) for a,b,_ in native.groups[fn])
        pages=set();mapped=[(a,b+1) for a,b,_ in self.vm.mem_regions()];self.auxiliary_parts=[]
        for a,b in blocks:
            code=list(native.md.disasm(native.image[a:b],BASE+a))
            need(code and code[-1].address+code[-1].size==BASE+b,'Incomplete current auxiliary instruction range')
            self.code_ranges.append((BASE+a,BASE+b));self.auxiliary_parts.append(dict(start_rva=f'{a:08X}',end_rva=f'{b:08X}',sha256=hashlib.sha256(native.image[a:b]).hexdigest()))
            for ins in code:
                self.instructions[ins.address]=ins;pages.update(range(ins.address&~4095,(ins.address+ins.size+4095)&~4095,4096))
                for op in ins.operands:
                    if op.type==cx.X86_OP_MEM and op.mem.base==cx.X86_REG_RIP:
                        z=ins.address+ins.size+op.mem.disp;self.constants.append((z,z+op.size));pages.update(range(z&~4095,(z+op.size+4095)&~4095,4096))
        for page in pages:
            if not any(a<=page<b for a,b in mapped):self.vm.mem_map(page,4096);self.vm.mem_write(page,native.image[page-BASE:page-BASE+4096])
            self.vm.mem_protect(page,4096,unicorn.UC_PROT_READ|(unicorn.UC_PROT_EXEC if any(a<page+4096 and page<b for a,b in self.code_ranges) else 0))
    def bind_rows(self,data,parsed):
        self.load_source(data,parsed['count'])
        for fn,pointer in GETTERS:
            self.execute(fn,dict(RCX=self.SOURCE+0x10))
            need(self.vm.reg_read(ux.UC_X86_REG_RAX)==self.SOURCE+resource(data,pointer)[1],'Original auxiliary getter differs')
    def invoke_srt(self,stream,request):
        self.vm.mem_write(self.BUFFER+0x80,request)
        for name in ('RAX','RBX','RCX','RDX','RSI','RDI','RBP',*('R'+str(i) for i in range(8,16))):self.vm.reg_write(getattr(ux,'UC_X86_REG_'+name),0)
        for n in range(16):self.vm.reg_write(getattr(ux,'UC_X86_REG_XMM'+str(n)),0)
        sp=self.STACK+0x10008;self.vm.mem_write(sp-0x2000,bytes(0x2200));self.vm.mem_write(sp,struct.pack('<Q',self.STOP));self.vm.reg_write(ux.UC_X86_REG_RSP,sp)
        for name,value in (('RCX',self.SOURCE+stream['payload']),('RDX',self.BUFFER),('R8',self.BUFFER+0x80),('R9',self.BUFFER+0x80)):
            self.vm.reg_write(getattr(ux,'UC_X86_REG_'+name),value)
        self.vm.mem_write(sp+0x28,struct.pack('<QQ',self.BUFFER+0x80,self.OUTPUT))
        fn={1:0x60DC60,2:0x60EA90}[stream['version']];self.vm.emu_start(BASE+fn,self.STOP,count=2000000)
        need(self.vm.reg_read(ux.UC_X86_REG_RIP)==self.STOP,'Original auxiliary SRT consumer did not return')
    def sample_rows(self,parsed,time,poison,padding):
        count=parsed['count'];request=struct.pack('<H',count)+b''.join(struct.pack('<BBH',i,padding,i) for i in range(count))
        self.execute(0x51A560,dict(RCX=self.BUFFER,R8=parsed['frames']),{'XMM1':[float(time),0.,0.,0.]})
        weights=[]
        for stream in parsed['weights']:
            self.vm.mem_write(self.OUTPUT,struct.pack('<I',poison)*(self.output_size//4));self.output_writes=set();self.capture=True
            self.vm.mem_write(self.BUFFER+0x80,request)
            try:self.execute({1:0x60E5E0,2:0x60F270}[stream['version']],dict(RCX=self.SOURCE+stream['payload'],RDX=self.BUFFER,R8=self.BUFFER+0x80,R9=self.OUTPUT))
            finally:self.capture=False
            need(self.output_writes==set(range(count*16)),'Auxiliary scalar output not exactly and fully written')
            value=np.frombuffer(self.vm.mem_read(self.OUTPUT,count*16),'<f4').reshape(count,4).copy()
            need(np.all(value==value[:,:1]),'Original auxiliary scalar did not replicate four lanes');weights.append(value[:,0])
        self.vm.mem_write(self.OUTPUT,struct.pack('<I',poison)*(self.output_size//4));self.output_writes=set();self.capture=True
        try:self.invoke_srt(parsed['srt'],request)
        finally:self.capture=False
        need(self.output_writes==set(range(count*32)),'Auxiliary SRT output not exactly and fully written')
        # Execute the actual 1751000 post-consumer quaternion normalization only;
        # no collection handle, runtime weight or active-mask cache is supplied.
        for ordinal in range(count):
            self.vm.reg_write(ux.UC_X86_REG_RBX,self.OUTPUT+ordinal*32)
            self.vm.emu_start(BASE+NORMALIZE[0],BASE+NORMALIZE[1],count=100)
            need(self.vm.reg_read(ux.UC_X86_REG_RIP)==BASE+NORMALIZE[1],'Original auxiliary quaternion normalization did not finish')
        weights=np.stack(weights,axis=-1);poses=np.frombuffer(self.vm.mem_read(self.OUTPUT,count*32),'<f4').reshape(count,8).copy()
        need(np.isfinite(weights).all() and np.isfinite(poses).all(),'Original auxiliary output still contains poison/nonfinite values')
        return weights,poses

def sample_source_rows(data,source_frame_times,native):
    parsed=parse_source_rows(data);times=np.asarray(source_frame_times,dtype='<f8')
    need(times.ndim==1 and len(times)>0 and np.isfinite(times).all() and (times>=0).all() and (times<=parsed['frames']-1).all(),'Invalid auxiliary source times')
    vm=CurrentAuxiliaryPoseVM(native);vm.bind_rows(data,parsed);weights=[];poses=[];maximum=0.
    for time in times:
        reference=evaluate_rows(parsed,float(time));a=vm.sample_rows(parsed,float(time),0x7fc0a5a5,0xa5);b=vm.sample_rows(parsed,float(time),0xffc05a5a,0x5a)
        need(all(x.tobytes()==y.tobytes() for x,y in zip(a,b)),'Auxiliary output depends on output/request padding poison')
        error=max(float(np.max(np.abs(x-y))) for x,y in zip(a,reference));need(error<=4e-6,f'Current auxiliary native/reference error {error}')
        maximum=max(maximum,error);weights.append(a[0]);poses.append(a[1])
    arrays=dict(auxiliary_source_frame_times=times,auxiliary_source_row_bytes=parsed['row_bytes'],
        auxiliary_source_mask_bits=parsed['mask_bits'],auxiliary_source_weights_raw38_raw40=np.stack(weights),
        auxiliary_source_poses_xyzw_xyzs=np.stack(poses))
    report=dict(schema='current_auxiliary_source_rows_v1',source_sha256=hashlib.sha256(data).hexdigest(),current_image_sha256=native.sha256,
        frames=parsed['frames'],rows=parsed['count'],samples=len(times),mask_bits=parsed['mask_bits'].tolist(),
        source_ordinal_namespace='raw30 80808B2D row ordinal; not a primary-control or bone index',
        request_contract='count16 then (output ordinal8, unused padding8, source ordinal16); exhaustive source ordinals only',
        original_getters_executed=True,every_sample_two_poison_exact=True,original_quaternion_normalization_executed=True,
        raw_scalar_clamp_and_runtime_weight_multiplication_applied=False,max_absolute_native_reference_error=maximum,
        original_instructions=vm.instruction_count,original_source_consumers_executed=sorted(set('0060E5E0' if s['version']==1 else '0060F270' for s in parsed['weights'])|{'0060DC60' if parsed['srt']['version']==1 else '0060EA90'}),
        function_parts=vm.auxiliary_parts,current_type1_snapshot_reads=dict(vm.snapshot_reads),
        source_arrays=[{k:s[k] for k in ('pointer','payload','version','codec_class','arrays')} for s in [*parsed['weights'],parsed['srt']]],
        capability=capability())
    return arrays,report
