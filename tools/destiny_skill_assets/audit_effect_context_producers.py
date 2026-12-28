"""Build-86657 source-only effect-selection context producer audit.

Writes analysis/context_producers only. No game process, MOD change or export.
Aligned direct calls are checked against the original executable's .pdata.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import struct
import sys
from bisect import bisect_right
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(ROOT / 'build/mobility-python')))
import capstone
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE
from unicorn.x86_const import *

DEST = _project_path(ROOT / 'art/abilities/d2_pulse_86657/analysis/context_producers')
SNAPSHOT = _project_path(ROOT / 'build/native-d2-probe')
EXE = _project_path(Path('E:/OLDD2/111/destiny2.exe'))


def sha(data): return hashlib.sha256(data).hexdigest()
def u32(data, off): return struct.unpack_from('<I', data, off)[0]
def save(name, value): (DEST/name).write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')


class Source:
    def __init__(self):
        self.exe=EXE.read_bytes()
        self.sections={name:(rva,(SNAPSHOT/name).read_bytes()) for name,rva in [
            ('text-1000.bin',0x1000),('rdata.bin',0x1B91000),('data.bin',0x1F11000)]}
        self.code=self.sections['text-1000.bin'][1]
        self.cs=capstone.Cs(capstone.CS_ARCH_X86,capstone.CS_MODE_64);self.cs.detail=True
        pe=u32(self.exe,0x3C); optional=pe+24
        section_base=optional+struct.unpack_from('<H',self.exe,pe+20)[0]
        mappings=[]
        for i in range(struct.unpack_from('<H',self.exe,pe+6)[0]):
            row=section_base+i*40
            virtual_size,rva,size,offset=struct.unpack_from('<4I',self.exe,row+8)
            mappings.append((rva,max(virtual_size,size),offset))
        pdata_rva,pdata_size=struct.unpack_from('<II',self.exe,optional+112+8*3)
        pdata_offset=next(offset+pdata_rva-rva for rva,size,offset in mappings if rva<=pdata_rva<rva+size)
        self.pdata=[]
        for off in range(0,pdata_size-11,12):
            raw=self.exe[pdata_offset+off:pdata_offset+off+12]
            begin,end,unwind=struct.unpack('<III',raw)
            if 0x1000<=begin<end<0x1B91000:
                self.pdata.append(dict(begin=begin,end=end,unwind=unwind,
                    record_rva=pdata_rva+off,record_hex=raw.hex()))
        self.pdata.sort(key=lambda x:x['begin']);self.starts=[x['begin'] for x in self.pdata]
        self.functions={};self.fragments=[];self.unwind_cache={}

    def owner(self,address):
        pos=bisect_right(self.starts,address)-1
        if pos<0:return None
        result=self.pdata[pos]
        return result if result['begin']<=address<result['end'] else None

    def function(self,address):
        owner=self.owner(address)
        if owner is None:return None
        chain=self.unwind_chain(owner)
        start=chain[-1]['range_begin'];end=owner['end']
        pos=bisect_right(self.starts,start)-1
        extent=[]
        for entry in self.pdata[pos:pos+256]:
            following=self.unwind_chain(entry)
            if following[-1]['range_begin']!=start:break
            if extent and entry['begin']!=extent[-1]['end']:break
            extent.append(entry);end=max(end,entry['end'])
        if start not in self.functions:
            raw=self.code[start-0x1000:end-0x1000];ins=list(self.cs.disasm(raw,start))
            assert sum(i.size for i in ins)==len(raw),(hex(start),hex(end))
            self.functions[start]=dict(owner=dict(begin=start,end=end),raw=raw,instructions=ins,
                pdata_ranges=[p for p in self.pdata if start<=p['begin']<end],primary_unwind_chain=chain,
                extent_kind='aligned envelope from primary unwind entry through requested range and adjacent linked ranges; may include other pdata ranges; not a claim of one complete logical function or all distant/cold code')
        return self.functions[start]

    def read_rva(self,rva,count):
        base,raw=next((base,raw) for base,raw in self.sections.values() if base<=rva and rva+count<=base+len(raw))
        return raw[rva-base:rva-base+count]

    def unwind_chain(self,entry):
        key=(entry['begin'],entry['end'],entry['unwind'])
        if key in self.unwind_cache:return self.unwind_cache[key]
        result=[];seen=set()
        while True:
            signature=(entry['begin'],entry['end'],entry['unwind'])
            assert signature not in seen,signature;seen.add(signature)
            header=self.read_rva(entry['unwind'],4)
            version,flags=header[0]&7,header[0]>>3
            assert version in (1,2),(hex(entry['unwind']),header.hex())
            codes=header[2];aligned_end=4+2*((codes+1)//2*2)
            raw=self.read_rva(entry['unwind'],aligned_end+(12 if flags&4 else 0))
            result.append(dict(range_begin=entry['begin'],range_end=entry['end'],unwind_rva=entry['unwind'],
                version=version,flags=flags,count_unwind_codes=codes,source='captured rdata snapshot',raw_hex=raw.hex(),sha256=sha(raw)))
            if not flags&4:break
            begin,end,unwind=struct.unpack_from('<III',raw,aligned_end)
            entry=dict(begin=begin,end=end,unwind=unwind)
        self.unwind_cache[key]=result
        return result

    def capture(self,address,name=None):
        fun=self.function(address); assert fun is not None,hex(address)
        owner=fun['owner'];name=name or f"function_{owner['begin']:08X}"
        (DEST/(name+'.bin')).write_bytes(fun['raw'])
        (DEST/(name+'.asm')).write_text(''.join(f'{i.address:08X} {i.bytes.hex():24} {i.mnemonic} {i.op_str}\n' for i in fun['instructions']),encoding='ascii')
        record=dict(name=name,rva=f"{owner['begin']:08X}",end_exclusive=f"{owner['end']:08X}",
            bytes=len(fun['raw']),sha256=sha(fun['raw']),
            pdata_ranges=fun['pdata_ranges'],primary_unwind_chain=fun['primary_unwind_chain'],
            extent_kind=fun['extent_kind'],instruction_aligned=True)
        if record not in self.fragments:self.fragments.append(record)
        return fun

    def capture_leaf(self,start,end):
        raw=self.read_rva(start,end-start);ins=list(self.cs.disasm(raw,start))
        assert sum(i.size for i in ins)==len(raw) and ins[-1].mnemonic=='ret'
        assert self.owner(start) is None
        name=f'leaf_{start:08X}'
        (DEST/(name+'.bin')).write_bytes(raw)
        (DEST/(name+'.asm')).write_text(''.join(f'{i.address:08X} {i.bytes.hex():24} {i.mnemonic} {i.op_str}\n' for i in ins),encoding='ascii')
        self.fragments.append(dict(name=name,rva=f'{start:08X}',end_exclusive=f'{end:08X}',bytes=len(raw),sha256=sha(raw),
            extent_kind='leaf entry is an aligned direct-call target; no pdata entry; bounded through explicit ret',instruction_aligned=True))

    def callers(self,target):
        candidates=[];offset=0
        while True:
            offset=self.code.find(b'\xE8',offset)
            if offset<0 or offset+5>len(self.code):break
            address=offset+0x1000
            if address+5+struct.unpack_from('<i',self.code,offset+1)[0]==target:
                fun=self.function(address)
                decoded=next((i for i in fun['instructions'] if i.address==address),None) if fun else None
                aligned=decoded is not None and decoded.mnemonic=='call' and decoded.op_str==hex(target)
                row=dict(call_rva=f'{address:08X}',target_rva=f'{target:08X}',
                    pdata_range_begin=None if fun is None else f"{self.owner(address)['begin']:08X}",
                    primary_unwind_begin=None if fun is None else f"{fun['owner']['begin']:08X}",aligned_call_verified=aligned)
                if aligned:
                    self.capture(address)
                    index=fun['instructions'].index(decoded)
                    row['instruction_context']=[dict(rva=f'{i.address:08X}',instruction=f'{i.mnemonic} {i.op_str}') for i in fun['instructions'][max(0,index-20):index+4]]
                candidates.append(row)
            offset+=1
        return candidates


def component_binding(source):
    path=_project_path(ROOT/'art/guardian_animations/d2_original_20260921/raw/80BC3146.bin')
    blob=path.read_bytes()
    assert u32(blob,0x134)==0x8080388F and struct.unpack_from('<Q',blob,0x138)[0]==0xA90
    assert u32(blob,0xA94)==0x80803B73 and struct.unpack_from('<Q',blob,0xA98)[0]==0x130
    assert u32(blob,0xC3C)==0x80809BD8 and struct.unpack_from('<Q',blob,0xC40)[0]==0x1B0
    assert u32(blob,0x1B4)==0x80809BD9 and struct.unpack_from('<Q',blob,0x1B8)[0]==0xC38
    assert u32(blob,0xA90+0x1E0)==u32(blob,0xC38+0x38)==0x80BFB0ED
    registry=source.read_rva(0x328E968,24)
    cls,va,count=struct.unpack('<QQQ',registry)
    assert cls==0x80803B73 and va-0x7FF651B20000==0x1D09A90 and count==62
    raw=source.read_rva(0x1D09A90,count*16)
    (DEST/'class_80803B73_callback_table.bin').write_bytes(raw)
    rows=[dict(index=i,callback_rva=f'{p-0x7FF651B20000:08X}',signature_hash=f'{s:08X}',flags=f'{f:08X}')
        for i,(p,s,f) in enumerate(struct.iter_unpack('<QII',raw))]
    method=rows[27]
    assert method==dict(index=27,callback_rva='00CF3E00',signature_hash='74F78CCD',flags='00000002')
    selected={i.address:(i.mnemonic,i.op_str) for addr in (0xCF3E00,0xCE7170) for i in source.function(addr)['instructions']}
    expected={0xCF3E3E:('mov','r12, rcx'),0xCF4369:('mov','rcx, r12'),0xCF436C:('call','0xce7170'),
        0xCE71B2:('mov','rbx, qword ptr [r15 + 8]'),0xCE71EF:('mov','edi, dword ptr [rbx + 0x1e0]'),
        0xCE746B:('mov','edx, 1'),0xCE749D:('call','0x43e130'),
        0xCE75A6:('mov','dword ptr [rsp + 0x74], eax'),0xCE7768:('call','0x4e1e50')}
    for address,value in expected.items():assert selected[address]==value,(hex(address),selected.get(address))
    cf_instructions=source.function(0xCF3E00)['instructions']
    r12_writes=[i.address for i in cf_instructions if 0xCF3E3E<=i.address<0xCF436C and
        any(r in i.regs_access()[1] for r in (capstone.x86.X86_REG_R12,capstone.x86.X86_REG_R12D,capstone.x86.X86_REG_R12W,capstone.x86.X86_REG_R12B))]
    assert r12_writes==[0xCF3E3E],r12_writes
    ce_instructions=source.function(0xCE7170)['instructions']
    edi_writes=[i.address for i in ce_instructions if 0xCE71EF<=i.address<0xCE7768 and
        any(r in i.regs_access()[1] for r in (capstone.x86.X86_REG_RDI,capstone.x86.X86_REG_EDI,capstone.x86.X86_REG_DI,capstone.x86.X86_REG_DIL))]
    assert edi_writes==[0xCE71EF],edi_writes
    record=dict(source_tag='80BC3146',source=str(path.relative_to(ROOT)),sha256=sha(blob),bytes=len(blob),
        instance_prefix=dict(offset=0x130,stored_class='8080388F',encoded_definition_offset=0xA90),
        definition_prefix=dict(offset=0xA90,stored_class='80803B73',encoded_instance_offset=0x130),
        embedded_definition_prefix=dict(offset=0xC38,stored_class='80809BD8',encoded_instance_offset=0x1B0),
        embedded_instance_prefix=dict(offset=0x1B0,stored_class='80809BD9',encoded_definition_offset=0xC38),
        table_field=dict(absolute_offset=0xC70,root_definition_delta=0x1E0,embedded_definition_delta=0x38,tag='80BFB0ED'),
        definition_float15C=struct.unpack_from('<f',blob,0xA90+0x15C)[0],
        registry=dict(rva='0328E968',raw_hex=registry.hex(),callback_table_rva='01D09A90',count=62,sha256=sha(raw),entries=rows),
        selected_method=method,aligned_instruction_assertions=len(expected),
        original_callback_instance_preserved_in_r12=True,selected_table_preserved_in_edi=True,
        category_literal=1,category_name_verified=False,live_callback_invocation_verified=False)
    save('component_binding.json',record)
    return record,blob


class Fixture:
    """Original control-flow with explicit environment and final-consumer hooks."""
    def __init__(self,source):
        self.uc=Uc(UC_ARCH_X86,UC_MODE_64)
        for rva,data in source.sections.values():
            self.uc.mem_map(rva,(len(data)+4095)//4096*4096);self.uc.mem_write(rva,data)
        self.base=0x10000000;self.uc.mem_map(self.base,0x800000)
        self.manager=self.base+0x1000;self.pool=self.base+0x2000;self.objects=self.base+0x100000;self.stride=0x10000
        self.queue_pool=self.base+0x400000;self.queue=self.base+0x410000
        self.context=self.base+0x500000;self.update=self.base+0x510000;self.output=self.base+0x520000
        self.instance=self.base+0x530000;self.input_data=self.base+0x540000
        self.stack=self.base+0x7EFFF8;self.stop=self.base+0x7F0000
        self.q(0x2439C70,self.manager);self.q(self.manager,self.pool)
        self.q(self.pool+8,self.objects);self.i(self.pool+0x30,self.stride);self.i(self.pool+0x34,0)
        self.q(0x1F91E78,self.queue_pool);self.i(0x1F91E80,0x300);self.i(0x1F91E60,1)
        self.q(0x26B3D60,0x10E8030);self.q(0x26B3D68,0x3D2780);self.q(0x26B3D70,0x3D2780)
        self.selection_calls=[];self.callbacks=[];self.cleanup_calls=[];self.source_enqueues=[];self.frees=[]
        self.uc.hook_add(UC_HOOK_CODE,self.hook)

    def object(self,handle):return self.objects+handle*self.stride
    def q(self,a,v):self.uc.mem_write(a,struct.pack('<Q',v&0xffffffffffffffff))
    def i(self,a,v):self.uc.mem_write(a,struct.pack('<I',v&0xffffffff))
    def rq(self,a):return struct.unpack('<Q',self.uc.mem_read(a,8))[0]
    def ri(self,a):return struct.unpack('<I',self.uc.mem_read(a,4))[0]
    def rb(self,a):return self.uc.mem_read(a,1)[0]
    def context_fields(self,p):return dict(pointer=f'{p:08X}',category=self.rb(p+0x10),material_handle=f'{self.ri(p+0x14):08X}')
    def ret(self,value=0):
        sp=self.uc.reg_read(UC_X86_REG_RSP);self.uc.reg_write(UC_X86_REG_RAX,value)
        self.uc.reg_write(UC_X86_REG_RSP,sp+8);self.uc.reg_write(UC_X86_REG_RIP,self.rq(sp))
    def hook(self,uc,address,size,user):
        if address==0x187C480:self.ret()
        elif address==0x4E0310:self.ret(self.queue)
        elif address==0x34B490:
            out=uc.reg_read(UC_X86_REG_RDX);self.i(out,7);self.ret(out)
        elif address==0x34F790:
            self.frees.append(f'{uc.reg_read(UC_X86_REG_EDX):08X}');self.ret()
        elif address==0x43D4A0:self.ret(2)
        elif address==0x3CE230:
            context=uc.reg_read(UC_X86_REG_RDX);out=uc.reg_read(UC_X86_REG_RCX);operation=uc.reg_read(UC_X86_REG_R9D)
            self.selection_calls.append(dict(**self.context_fields(context),table_input=f'{uc.reg_read(UC_X86_REG_R8D):08X}',operation=operation))
            self.i(out,9 if operation==1 else 0xffffffff);self.ret(out)
        elif address in (0x10E8030,0x3D2780):
            out=uc.reg_read(UC_X86_REG_RCX)
            self.callbacks.append(dict(callback_rva=f'{address:08X}',operation=uc.reg_read(UC_X86_REG_EDX),
                tag=f'{uc.reg_read(UC_X86_REG_R9D):08X}',**self.context_fields(uc.reg_read(UC_X86_REG_R8))))
            self.q(out,0x1234567890);self.ret(out)
        elif address==0x3D3100:
            self.cleanup_calls.append(dict(old_link=f'{uc.reg_read(UC_X86_REG_EDX):08X}',**self.context_fields(uc.reg_read(UC_X86_REG_RCX))))
            self.ret()
        elif address==0x4E1E50:
            self.source_enqueues.append(dict(**self.context_fields(uc.reg_read(UC_X86_REG_RCX)),table_input=f'{uc.reg_read(UC_X86_REG_EDX):08X}'))
            self.ret()
    def prepare(self,*args):
        self.q(self.stack,self.stop);self.uc.reg_write(UC_X86_REG_RSP,self.stack)
        for reg in (UC_X86_REG_RBX,UC_X86_REG_RBP,UC_X86_REG_RSI,UC_X86_REG_RDI,UC_X86_REG_R12,UC_X86_REG_R13,UC_X86_REG_R14,UC_X86_REG_R15):self.uc.reg_write(reg,0)
        for reg,arg in zip((UC_X86_REG_RCX,UC_X86_REG_RDX,UC_X86_REG_R8,UC_X86_REG_R9),args):self.uc.reg_write(reg,arg)
    def run(self,start,end=None):
        end=self.stop if end is None else end
        try:self.uc.emu_start(start,end,count=500000)
        except Exception as exc:raise RuntimeError(f'Context fixture failed at {self.uc.reg_read(UC_X86_REG_RIP):08X}') from exc
        assert self.uc.reg_read(UC_X86_REG_RIP)==end


def controlled_checks(source,blob):
    queue_cases=[]
    for category,material in [(1,2),(1,3),(0,0xffffffff),(27,2)]:
        f=Fixture(source)
        f.prepare(f.context+0x10,category);f.run(0x43E130)
        assert f.rb(f.context+0x10)==category and f.ri(f.context+0x14)==0xffffffff
        f.i(f.context+0x14,material)
        original=bytes(f.uc.mem_read(f.context,0x240))
        f.prepare(0,0x80BFB0ED,f.context);f.run(0x4E1D10)
        queued=f.queue_pool+7*0x300
        assert f.ri(queued+4)==0x80BFB0ED and bytes(f.uc.mem_read(queued+0x10,0x240))==original
        assert f.ri(f.queue)==1 and f.ri(f.queue+4)==7
        f.prepare();f.run(0x4E1BF0)
        assert f.ri(f.queue)==0 and f.frees==['00000007']
        assert len(f.selection_calls)==1 and f.selection_calls[0]['category']==category
        assert f.selection_calls[0]['material_handle']==f'{material:08X}' and f.selection_calls[0]['operation']==0
        queue_cases.append(dict(category=category,material_handle=f'{material:08X}',copied_context_bytes=0x240,
            selector=f.selection_calls[0],queue_consumed_and_freed=True))
    persistent_cases=[]
    f=Fixture(source);f.prepare(f.context+0x10,1);f.run(0x43E130);f.i(f.context+0x14,2)
    f.prepare(f.output,f.context,0x80BFB0ED);f.run(0x3D2140)
    assert f.ri(f.output)==7 and f.ri(f.object(7)+0x240)==0x80BFB0ED and f.ri(f.object(7)+0x244)==9
    assert f.selection_calls[0]['category']==1 and f.selection_calls[0]['material_handle']=='00000002'
    persistent_cases.append(dict(name='create',selector=f.selection_calls[0],stored_table_input='80BFB0ED',stored_selector_link='00000009'))
    for name,category,material,change_other in [('same_fields',1,2,False),('same_fields_other_data_changed',1,2,True),('category_changed',2,2,False),('material_changed',1,3,False)]:
        f=Fixture(source);state=f.object(7);node=f.object(8)
        f.uc.mem_write(state+0x10,b'\x01');f.i(state+0x14,2);f.i(state+0x240,0x80BFB0ED);f.i(state+0x244,8)
        f.uc.mem_write(f.update,bytes([category]));f.i(f.update+4,material)
        if change_other:f.i(f.update+0x10,0xAABBCCDD)
        f.uc.mem_write(node,b'\x01');f.i(node+4,0x80BFB150);f.q(node+8,0x1234);f.i(node+0x10,0xffffffff)
        f.prepare(7,f.update);f.run(0x3D2320)
        changed=category!=1 or material!=2
        assert bool(f.selection_calls)==changed and bool(f.cleanup_calls)==changed
        if changed:assert f.selection_calls[0]['operation']==1 and f.selection_calls[0]['category']==category and f.selection_calls[0]['material_handle']==f'{material:08X}'
        else:assert len(f.callbacks)==1 and f.callbacks[0]['operation']==2 and not f.selection_calls
        persistent_cases.append(dict(name=name,incoming_category=category,incoming_material_handle=f'{material:08X}',
            changed_other_payload=change_other,selection_calls=f.selection_calls,existing_callbacks=f.callbacks,cleanup_calls=f.cleanup_calls,
            stored_fields=f.context_fields(state)))
    component_cases=[]
    material_path=_project_path(ROOT/'art/abilities/d2_pulse_86657/analysis/native_selection/raw/80C70C91.bin')
    material_blob=material_path.read_bytes()
    for remap in (False,True):
        f=Fixture(source);f.uc.mem_write(f.object(1),blob);f.uc.mem_write(f.instance,blob[0x130:0x1B0]);f.i(f.instance,1)
        f.uc.mem_write(f.object(2),material_blob);f.i(f.input_data+0x170,2)
        f.prepare(f.instance,f.input_data);f.run(0xCE7170,0xCE7215)
        assert f.uc.reg_read(UC_X86_REG_EDI)==0x80BFB0ED
        f.run(0xCE725B,0xCE7409)
        sp=f.uc.reg_read(UC_X86_REG_RSP);assert f.ri(sp+0x24)==2
        f.run(0xCE7456,0xCE74A2)
        assert f.rb(sp+0x70)==1
        f.run(0xCE759B,0xCE75AA)
        assert f.ri(sp+0x74)==2
        if remap:f.run(0xCE7746,0xCE775A)
        expected=u32(material_blob,0x10) if remap else 2
        assert f.ri(sp+0x74)==expected
        f.run(0xCE775A,0xCE776D)
        assert f.source_enqueues==[dict(pointer=f'{sp+0x60:08X}',category=1,material_handle=f'{expected:08X}',table_input='80BFB0ED')]
        component_cases.append(dict(name='valid_input_material_with_optional_remap' if remap else 'valid_input_material',
            source_instance_offset=0x130,source_definition_offset=0xA90,supplied_runtime_resource_handle=1,
            input_material_handle=2,original_material_tag='80C70C91',source_material_sha256=sha(material_blob),
            optional_remap_fragment_executed=remap,observed_material_field10=f'{u32(material_blob,0x10):08X}',
            enqueue_boundary=f.source_enqueues[0]))
    return dict(passed=True,queue_cases=queue_cases,persistent_cases=persistent_cases,component_fragment_cases=component_cases,
        total_cases=len(queue_cases)+len(persistent_cases)+len(component_cases),
        entry_to_return_functions_executed=['0043E130','004E1D10','004E1BF0','003D2060','003D2140','003CDFC0','003D2320','003D1D50'],
        component_fragments_executed=['00CE7170..00CE7215','00CE725B..00CE7409','00CE7456..00CE74A2',
            '00CE759B..00CE75AA','00CE7746..00CE775A (optional remap branch body only)','00CE775A..00CE776D'],
        hooks=['187C480 security cookie','4E0310 returns synthetic queue list','34B490 allocation returns synthetic handle7',
            '34F790 captures free; no real allocation','43D4A0 accepts supplied material with classification2',
            '3CE230 records selector arguments and returns synthetic link; selector internals not executed in this audit',
            '10E8030/3D2780 record callback arguments; no audio/entity creation','3D3100 cleanup boundary records only',
            '4E1E50 records source-producer arguments in component fragment cases only'],
        supplied_inputs=['Scratch resource pool and queue','Raw 80BC3146 instance prefix130 copied; first raw resource tag replaced with scratch handle1; encoded definition offset A90 retained',
            'Raw 80BC3146 definition bytes, including C70 tag80BFB0ED, retained in scratch copy',
            'CE7170 second-argument material+170 is supplied and classification acceptance is a stub',
            'Only valid-material route executed; query path and decision to enter optional remap branch not executed',
            'Synthetic state/update payloads and allocation success; no original caller event or thread scheduler'],
        original_text_modified=False,live_skill_event_verified=False,actual_entity_creation_executed=False)


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    source=Source()
    direct={f'{target:08X}':source.callers(target) for target in [0x3CE230,0x3D2060,0x3D2140,0x3D2320,0x4E1D10,0x4E1E50,0xCE7170]}
    for addr in (0xCE83E0,0x445D00,0xCB9170,0x4E1ED0,0xCF3E00):source.capture(addr)
    for start,end in ((0x43E130,0x43E1DC),(0x3CDFC0,0x3CE0C9),(0x3D1D50,0x3D1DAB),(0x3D1C00,0x3D1C62)):
        source.capture_leaf(start,end)
    binding,blob=component_binding(source)
    controlled=controlled_checks(source,blob)
    save('callers.json',dict(direct_call_sites=direct,
        scope='E8 candidate scan, then original PE pdata ownership, captured-rdata unwind chains and aligned decode; indirect calls are not exhausted'))
    save('source_manifest.json',dict(build='86657.20.08.23.1800.d2_rc',
        executable=dict(path=str(EXE),bytes=len(source.exe),sha256=sha(source.exe)),
        sections=[dict(file=n,rva=f'{r:08X}',bytes=len(d),sha256=sha(d)) for n,(r,d) in source.sections.items()],
        fragments=source.fragments,tool_sha256=sha(_project_path(Path(__file__)).read_bytes())))
    save('controlled_checks.json',controlled)
    save('summary.json',dict(build='86657.20.08.23.1800.d2_rc',
        aligned_direct_calls={k:len([r for r in v if r['aligned_call_verified']]) for k,v in direct.items()},
        source_tag='80BC3146',source_definition_offset=0xA90,source_instance_offset=0x130,
        source_instance_stored_class='8080388F',source_definition_class='80803B73',
        source_table_field_absolute_offset=0xC70,root_definition_field_delta=0x1E0,embedded_definition_field_delta=0x38,
        selected_table_tag='80BFB0ED',registered_callback_rva='00CF3E00',context_producer_rva='00CE7170',
        category_literal=1,material_input_source='CE7170 second argument+170 when non-invalid and classification returns2; fallback query route also exists',
        conditional_material_remap='If caller scalar branch takes CE7746, original 3D1D50 replaces material with material object+10',
        queue_producer_rva='004E1D10',queue_consumer_rva='004E1BF0',queued_context_bytes=0x240,
        same_category_and_material_reuse_existing_callbacks=True,changed_category_or_material_reselects=True,
        controlled_cases=controlled['total_cases'],native_controlled_checks_passed=controlled['passed'],
        registered_component_to_context_source_path_verified=True,original_skill_event_verified=False,
        category1_name_verified=False,live_material_value_verified=False,ready_to_port=False,
        remaining=['Actual invocation/timing of signature74F78CCD callback for this skill',
            'Live CE7170 second-argument+170 and query fallback results',
            'Producer of the scalar controlling optional material+10 remap',
            'Queue admission/environment conditions in actual gameplay and final entity/effect execution']))
    print(json.dumps(dict(aligned_direct_calls={k:len([r for r in v if r['aligned_call_verified']]) for k,v in direct.items()},
        controlled_cases=controlled['total_cases'],registered_component_to_context_source_path_verified=True,ready_to_port=False)))


if __name__=='__main__':main()
