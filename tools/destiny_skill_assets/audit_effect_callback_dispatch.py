"""Source-only build-86657 audit of signature 74F78CCD callback dispatch.

Writes analysis/callback_dispatch only. No game process or MOD changes.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import gzip
from collections import Counter
import json
import struct
import sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(Path(__file__)).resolve().parent))
import audit_effect_context_producers as upstream

DEST=_project_path(ROOT/'art/abilities/d2_pulse_86657/analysis/callback_dispatch')
BASE=0x7FF651B20000
SIGNATURE=0x74F78CCD

def sha(raw):return hashlib.sha256(raw).hexdigest()
def save(name,value):(DEST/name).write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def hits(raw,needle):
    result=[];off=0
    while True:
        off=raw.find(needle,off)
        if off<0:return result
        result.append(off);off+=1

def registry_matches(s):
    lo,blob=s.sections['data.bin'];rlo,rblob=s.sections['rdata.bin']
    rows=[]
    for off in range(0,len(blob)-23,8):
        cls,ptr,count=struct.unpack_from('<QQQ',blob,off)
        table=ptr-BASE
        if not (0x80800000<=cls<=0x8080FFFF and 0<count<1024 and rlo<=table and table+count*16<=rlo+len(rblob)):continue
        raw=rblob[table-rlo:table-rlo+count*16]
        selected=[]
        for index,(callback,signature,flags) in enumerate(struct.iter_unpack('<QII',raw)):
            if signature==SIGNATURE:
                address=callback-BASE if callback else None;owner=s.owner(address) if address is not None else None
                selected.append(dict(index=index,callback_absolute_va=f'{callback:016X}',callback_rva=None if address is None else f'{address:08X}',signature_hash=f'{signature:08X}',flags=f'{flags:08X}',
                    callback_in_captured_text=address is not None and 0x1000<=address<0x1B91000,pdata_begin=None if owner is None else f"{owner['begin']:08X}"))
        if selected:
            rows.append(dict(registry_rva=f'{lo+off:08X}',class_hash=f'{cls:08X}',table_rva=f'{table:08X}',count=count,
                registry_raw_hex=blob[off:off+24].hex(),table_sha256=sha(raw),signature_entries=selected))
    return rows

def registered_groups(s,registries):
    count=struct.unpack('<I',s.read_rva(0x26C4870,4))[0]
    assert 0<count<256
    pointers=struct.unpack('<'+'Q'*count,s.read_rva(0x26C4878,count*8))
    groups=[]
    for index,va in enumerate(pointers):
        address=va-BASE;raw=s.read_rva(address,16);records,n=struct.unpack('<QQ',raw);records-=BASE
        assert 0<n<4096
        table=s.read_rva(records,n*24)
        selected=[r for r in registries if records<=int(r['registry_rva'],16)<records+n*24 and (int(r['registry_rva'],16)-records)%24==0]
        for r in selected:r['registered_group_index']=index
        groups.append(dict(index=index,descriptor_rva=f'{address:08X}',descriptor_raw_hex=raw.hex(),
            registry_records_rva=f'{records:08X}',registry_record_count=n,registry_record_stride=24,sha256=sha(table),
            matching_class_hashes=[r['class_hash'] for r in selected]))
    assert all('registered_group_index' in r for r in registries)
    expected={int(r['table_rva'],16)+entry['index']*16+8 for r in registries for entry in r['signature_entries']}
    rva,raw=s.sections['rdata.bin'];actual={rva+o for o in hits(raw,struct.pack('<I',SIGNATURE))}
    assert expected==actual
    return dict(count=count,global_count_rva='026C4870',global_group_pointers_rva='026C4878',groups=groups,
        all_signature_words_accounted_for=True,all_matching_records_in_captured_registered_groups=True)

def direct_tail_branches(s,target):
    rows=[]
    for off in hits(s.code,b'\xE9'):
        if off+5>len(s.code) or off+0x1005+struct.unpack_from('<i',s.code,off+1)[0]!=target:continue
        address=off+0x1000;owner=s.owner(address);row=dict(candidate_rva=f'{address:08X}',aligned=False)
        if owner:
            try:
                fun=s.function(address);i=next((i for i in fun['instructions'] if i.address==address),None)
                row['aligned']=i is not None and i.mnemonic=='jmp' and i.op_str==hex(target)
                row['primary_unwind_chain']=s.unwind_chain(owner)
                if row['aligned']:s.capture(address)
            except (AssertionError,StopIteration) as exc:row['decode_failure']=str(exc)
        rows.append(row)
    return rows

def rip_references(s,targets):
    import numpy as np
    code=s.code;results={f'{target:08X}':[] for target in targets}
    for alignment in range(4):
        view=np.frombuffer(code,dtype='<i4',offset=alignment,count=(len(code)-alignment)//4)
        addresses=np.arange(len(view),dtype=np.int64)*4+alignment+0x1000
        computed=addresses+4+view
        for target in targets:
            for idx in np.flatnonzero(computed==target):
                word=int(addresses[idx]);owner=s.owner(word)
                row=dict(displacement_word_rva=f'{word:08X}',instruction_aligned=False)
                if owner:
                    try:
                        fun=s.function(word)
                        for ins in fun['instructions']:
                            if not ins.address<=word<ins.address+ins.size:continue
                            aligned=any(o.type==upstream.capstone.x86.X86_OP_MEM and o.mem.base==upstream.capstone.x86.X86_REG_RIP and ins.address+ins.size+o.mem.disp==target for o in ins.operands)
                            row.update(instruction_rva=f'{ins.address:08X}',instruction=f'{ins.mnemonic} {ins.op_str}',instruction_aligned=aligned,
                                pdata_range=owner,primary_unwind_chain=s.unwind_chain(owner))
                            if aligned:s.capture(word)
                    except (AssertionError,StopIteration) as exc:row['decode_failure']=str(exc)
                results[f'{target:08X}'].append(row)
    return results

def capture_bounded_leaf(s,address,limit=4096):
    owner=s.owner(address)
    if owner:return s.capture(address)
    ins=[]
    for i in s.cs.disasm(s.read_rva(address,limit),address):
        ins.append(i)
        if i.mnemonic=='ret':break
    assert ins and ins[-1].mnemonic=='ret',(hex(address),'no bounded ret')
    end=ins[-1].address+ins[-1].size;raw=s.read_rva(address,end-address)
    name=f'bounded_leaf_{address:08X}'
    (DEST/(name+'.bin')).write_bytes(raw)
    (DEST/(name+'.asm')).write_text(''.join(f'{i.address:08X} {i.bytes.hex():24} {i.mnemonic} {i.op_str}\n' for i in ins),encoding='ascii')
    s.fragments.append(dict(name=name,rva=f'{address:08X}',end_exclusive=f'{end:08X}',sha256=sha(raw),
        extent_kind='Aligned branch target, no pdata; bounded linear decode through first explicit ret, not complete branch coverage'))
    return dict(instructions=ins)

def word_field_readers(s,field):
    rows=[]
    for off in hits(s.code,b'\x0f\xb7'):
        start=off-1 if off and 0x40<=s.code[off-1]<=0x4F else off
        preview=next(s.cs.disasm(s.code[start:start+16],start+0x1000),None)
        if preview is None or not any(o.type==upstream.capstone.x86.X86_OP_MEM and o.mem.disp==field and o.size==2 for o in preview.operands):continue
        owner=s.owner(preview.address)
        if not owner:continue
        try:fun=s.function(preview.address)
        except (AssertionError,StopIteration):continue
        ins=next((i for i in fun['instructions'] if i.address==preview.address and i.mnemonic=='movzx'),None)
        if ins is None:continue
        idx=fun['instructions'].index(ins)
        s.capture(ins.address)
        rows.append(dict(instruction_rva=f'{ins.address:08X}',primary_begin=f"{fun['owner']['begin']:08X}",
            instruction=f'{ins.mnemonic} {ins.op_str}',
            following=[dict(rva=f'{i.address:08X}',instruction=f'{i.mnemonic} {i.op_str}') for i in fun['instructions'][max(0,idx-4):idx+35]]))
    return rows

def dictionary_hint():
    path=_project_path(Path('D:/download/Charm_Latest/wordlist.txt.gz'))
    result=dict(path=str(path),available=path.exists(),matches=[],names_are_not_runtime_events=True)
    if not path.exists():return result
    result['sha256']=sha(path.read_bytes());count=0
    with gzip.open(path,'rt',encoding='utf-8') as words:
        for line in words:
            word=line.rstrip('\r\n');value=0x811C9DC5
            for byte in word.encode('utf-8'):value=((value*0x1000193)&0xFFFFFFFF)^byte
            count+=1
            if value==SIGNATURE:result['matches'].append(word)
    result['words_checked']=count
    return result

class CallbackFixture(upstream.Fixture):
    def __init__(self,source):
        self.boundaries=[];super().__init__(source)
        self.source_instance=self.base+0x560000
    def hook(self,uc,address,size,user):
        if address==0x4A6340:
            self.boundaries.append(dict(rva=f'{address:08X}',kind='source instance resolution substitute'))
            self.ret(self.source_instance)
        elif address in (0xCE33E0,0xD07300,0x5906A0,0x559A00,0x3FEB10,0x5596E0,0x5951D0,0xCFF700,
                         0xCE6B60,0xCE7D80,0xCE7790,0xCE7170):
            self.boundaries.append(dict(rva=f'{address:08X}',kind='side-effect boundary substitute',
                rcx=f'{uc.reg_read(upstream.UC_X86_REG_RCX):08X}',rdx=f'{uc.reg_read(upstream.UC_X86_REG_RDX):08X}',
                r9d=f'{uc.reg_read(upstream.UC_X86_REG_R9D):08X}'))
            self.ret()
        else:super().hook(uc,address,size,user)

def callback_checks(s):
    path=_project_path(ROOT/'art/guardian_animations/d2_original_20260921/raw/80BC3146.bin');raw=path.read_bytes()
    cases=[]
    for name,old,new,float_override in [('zero_to_zero',0,0,None),('bit8_rising',0,0x100,None),
            ('bit8_already_set',0x100,0x100,None),('bit8_falling',0x100,0,None),
            ('bit8_and_bit13_rising',0,0x2100,None),('bit8_rising_zero_scalar',0,0x100,0.0)]:
        f=CallbackFixture(s);f.uc.mem_write(f.object(1),raw)
        if float_override is not None:f.uc.mem_write(f.object(1)+0xA90+0x15C,struct.pack('<f',float_override))
        for instance in (f.instance,f.source_instance):f.i(instance,1);f.q(instance+8,0xA90);f.q(instance+0x1B0,0)
        f.i(f.instance+0x1C0+0x150,old);f.i(f.source_instance+0x1C0+0x150,new)
        class_address=f.input_data+0x1000;f.q(0x2091338,class_address);f.i(class_address,0x80803B73)
        f.i(f.input_data,1);f.q(f.input_data+8,0x130)
        f.prepare(f.instance,f.input_data);f.run(0xCF3E00)
        reached=[b['rva'] for b in f.boundaries if b['rva'] in ('00CE6B60','00CE7D80','00CE7790','00CE7170')]
        expected=[]
        if not old&0x100 and new&0x100:
            expected=['00CE6B60']+(['00CE7D80'] if new&0x2000 else [])+['00CE7790']+([] if float_override==0 else ['00CE7170'])
        assert reached==expected,(name,reached,expected)
        assert f.ri(f.instance+0x1C0+0x150)==new
        cases.append(dict(name=name,target_state_flags_before=f'{old:08X}',supplied_source_state_flags=f'{new:08X}',
            source_state_field_offset='150',definition_scalar15C=0.5 if float_override is None else float_override,
            reached_effect_boundaries=reached,final_target_flags=f'{f.ri(f.instance+0x1C0+0x150):08X}',boundaries=f.boundaries))
    return dict(passed=True,cases=cases,entry_to_return_callback='00CF3E00',original_text_modified=False,
        actual_dispatcher_executed=False,live_event_verified=False,
        supplied_inputs=['Synthetic target/source instance blocks with relative state offset+1B0=0',
            'Raw 80BC3146 definition in scratch resource pool, resource ID replaced by handle1',
            '4A6340 substitutes source instance resolution; all called side-effect functions return without executing',
            'Final case changes only scratch definition+15C scalar to zero; all other cases retain raw definition'],
        interpretation='Original callback observes target/source state bit8 transition and copies state; no event or network semantics assigned')

def secondary_text_candidate(s):
    path=upstream.SNAPSHOT/'text.bin'
    if not path.exists():return dict(available=False,mapping_verified=False)
    raw=path.read_bytes();pe=struct.unpack_from('<I',s.exe,0x3C)[0];opt=pe+24
    start=opt+struct.unpack_from('<H',s.exe,pe+20)[0];sections=[]
    for idx in range(struct.unpack_from('<H',s.exe,pe+6)[0]):
        off=start+idx*40;name=s.exe[off:off+8].rstrip(b'\x00').decode('ascii',errors='replace')
        virtual_size,rva,size,file_offset=struct.unpack_from('<4I',s.exe,off+8)
        if name=='.text':sections.append(dict(index=idx,name=name,rva=f'{rva:08X}',virtual_size=virtual_size,raw_size=size,file_offset=file_offset))
    match=[sec for sec in sections if sec['rva']=='03CC9000'];assert len(match)==1
    sec=match[0];base=int(sec['rva'],16);disk=s.exe[sec['file_offset']:sec['file_offset']+sec['raw_size']]
    decoded=[]
    for target in (0x48E3B7B,0x785BAD3):
        off=target-base;snippet=raw[off:off+256];ins=list(s.cs.disasm(snippet,target))
        name=f'candidate_second_text_{target:08X}'
        (DEST/(name+'.bin')).write_bytes(snippet)
        (DEST/(name+'.asm')).write_text(''.join(f'{i.address:08X} {i.bytes.hex():24} {i.mnemonic} {i.op_str}\n' for i in ins),encoding='ascii')
        decoded.append(dict(assumed_target_rva=f'{target:08X}',file_offset=off,raw_hex=snippet.hex(),sha256=sha(snippet),
            linear_decoded_bytes=sum(i.size for i in ins),first_instructions=[f'{i.address:08X} {i.mnemonic} {i.op_str}' for i in ins[:24]],
            decode_is_not_mapping_or_execution_proof=True))
    coverage_path=_project_path(ROOT/'art/abilities/d2_pulse_86657/analysis/snapshot_coverage/audit.json')
    coverage_raw=coverage_path.read_bytes();coverage=json.loads(coverage_raw)
    witness=next(row for row in coverage['verified_captures'] if row['rva']=='03CC9000')
    assert coverage['second_text_mapping_verified'] and witness['sha256']==sha(raw) and coverage['process_metadata']['captured_image_base']==f'{BASE:016X}'
    second_calls=[]
    for off in hits(raw,b'\xE8'):
        if off+5<=len(raw) and base+off+5+struct.unpack_from('<i',raw,off+1)[0]==0xCF3E00:
            second_calls.append(dict(rva=f'{base+off:08X}',instruction_alignment_verified=False,kind='raw E8 rel32 candidate only'))
    return dict(available=True,path=str(path.relative_to(ROOT)),bytes=len(raw),sha256=sha(raw),pe_text_sections=sections,
        candidate_section=sec,exact_size_match=len(raw)==sec['virtual_size']==sec['raw_size'],
        differs_from_disk_raw=raw!=disk,targets=decoded,mapping_verified=True,
        mapping_evidence=str(coverage_path.relative_to(ROOT)),mapping_evidence_sha256=sha(coverage_raw),
        signature_words=[f'{base+off:08X}' for off in hits(raw,struct.pack('<I',SIGNATURE))],
        CF3E00_direct_E8_candidates=second_calls,
        status='Second .text mapping verified by preserved historical dump filename-overwrite witness and explicit first-text reread, PE and process metadata',
        used_for_separate_bounded_native_execution=True)

def secondary_path_check(s):
    """Independent fixture using the verified capture mapping; original VA bytes unmodified."""
    from unicorn import Uc,UC_ARCH_X86,UC_MODE_64,UC_HOOK_CODE,UC_HOOK_MEM_READ,UC_HOOK_MEM_INVALID
    from unicorn.x86_const import UC_X86_REG_RAX,UC_X86_REG_RCX,UC_X86_REG_RDX,UC_X86_REG_R8,UC_X86_REG_R9,UC_X86_REG_RIP,UC_X86_REG_RSP,UC_X86_REG_R14
    raw=(upstream.SNAPSHOT/'text.bin').read_bytes();cases=[]
    for supplied_r9 in (0xFFFFFFFF,0x80B80DE1):
        uc=Uc(UC_ARCH_X86,UC_MODE_64)
        for rva,data in list(s.sections.values())+[(0x3CC9000,raw)]:
            uc.mem_map(BASE+rva,(len(data)+4095)//4096*4096);uc.mem_write(BASE+rva,data)
        scratch=0x10000000;uc.mem_map(scratch,0x1000000)
        manager=scratch+0x1000;pool=scratch+0x2000;objects=scratch+0x100000
        instance=scratch+0x300000;state=scratch+0x310000;stack=scratch+0xFEFFF8;stop=scratch+0xFF0000
        def q(a,v):uc.mem_write(a,struct.pack('<Q',v&0xFFFFFFFFFFFFFFFF))
        def w(a,v):uc.mem_write(a,struct.pack('<I',v&0xFFFFFFFF))
        q(BASE+0x2439C70,manager);q(manager,pool);q(pool+8,objects);w(pool+0x30,0x10000);w(pool+0x34,0)
        original=(_project_path(ROOT/'art/guardian_animations/d2_original_20260921/raw/80BC3146.bin')).read_bytes()
        uc.mem_write(objects+0x10000,original);w(instance,1);q(instance+8,0xA90)
        q(stack,stop)
        for reg,v in [(UC_X86_REG_RCX,instance),(UC_X86_REG_RDX,state),(UC_X86_REG_R8,0xFFFFFFFF),(UC_X86_REG_R9,supplied_r9),(UC_X86_REG_RSP,stack)]:uc.reg_write(reg,v)
        row=dict(supplied_r9=f'{supplied_r9:08X}',first_core_return=None,reached_template_boundary=False,
            missing_memory=[],definition180_reads=[],substituted_calls=[],steps=0,trace=[])
        definition_field=objects+0x10000+0xA90+0x180
        def code_hook(u,address,size,user):
            row['steps']+=1;rva=address-BASE
            if row['steps']<=16 or 0xCE7795<=rva<0xCE788F:
                if len(row['trace'])<256:row['trace'].append(dict(va=f'{address:016X}',rva=f'{rva:08X}',r14=f'{u.reg_read(UC_X86_REG_R14):016X}'))
            if row['steps']>1 and 0xCE7795<=rva<0xCE7D80 and row['first_core_return'] is None:
                row['first_core_return']=dict(rva=f'{rva:08X}',r14=f'{u.reg_read(UC_X86_REG_R14):016X}')
            if rva==0xCE788E:
                row['reached_template_boundary']=True;row['template_rdx']=f'{u.reg_read(UC_X86_REG_RDX)&0xFFFFFFFF:08X}';u.emu_stop()
            elif rva in (0x3320D0,0xB8D050,0x3F39E0):
                row['substituted_calls'].append(f'{rva:08X}');sp=u.reg_read(UC_X86_REG_RSP)
                target=struct.unpack('<Q',u.mem_read(sp,8))[0]
                u.reg_write(UC_X86_REG_RAX,1);u.reg_write(UC_X86_REG_RSP,sp+8);u.reg_write(UC_X86_REG_RIP,target)
            elif address==stop:u.emu_stop()
        def read_hook(u,access,address,size,value,user):
            if address<=definition_field<address+size:
                row['definition180_reads'].append(dict(instruction_va=f'{u.reg_read(UC_X86_REG_RIP):016X}',
                    instruction_rva=f'{u.reg_read(UC_X86_REG_RIP)-BASE:08X}',address=f'{address:016X}',bytes=size,
                    field_value=f'{struct.unpack("<I",u.mem_read(definition_field,4))[0]:08X}'))
        def invalid_hook(u,access,address,size,value,user):
            row['missing_memory'].append(dict(access=access,address=f'{address:016X}',bytes=size,instruction_va=f'{u.reg_read(UC_X86_REG_RIP):016X}'));return False
        uc.hook_add(UC_HOOK_CODE,code_hook);uc.hook_add(UC_HOOK_MEM_READ,read_hook);uc.hook_add(UC_HOOK_MEM_INVALID,invalid_hook)
        try:uc.emu_start(BASE+0xCE7790,stop,count=200000,timeout=3000000)
        except Exception as exc:row['exception']=str(exc)
        row['final_instruction_va']=f'{uc.reg_read(UC_X86_REG_RIP):016X}'
        row['r14_final']=f'{uc.reg_read(UC_X86_REG_R14):016X}';cases.append(row)
    return dict(mapping_source='Verified snapshot_coverage/audit.json; text.bin at capturedBASE+03CC9000, independent fixture',
        original_text_modified=False,absolute_va_bytes_preserved=True,live_game_started=False,
        scratch_resource_pool=True,actual_entity_creation_executed=False,cases=cases)

def main():
    DEST.mkdir(parents=True,exist_ok=True)
    upstream.DEST=DEST
    s=upstream.Source()
    matches={}
    for name,(base,raw) in s.sections.items():
        matches[name]={
            'signature_words':[f'{base+o:08X}' for o in hits(raw,struct.pack('<I',SIGNATURE))],
            'callback_absolute_pointers':[f'{base+o:08X}' for o in hits(raw,struct.pack('<Q',BASE+0xCF3E00))],
            'registry_absolute_pointers':[f'{base+o:08X}' for o in hits(raw,struct.pack('<Q',BASE+0x328E968))],
            'method_table_absolute_pointers':[f'{base+o:08X}' for o in hits(raw,struct.pack('<Q',BASE+0x1D09A90))]}
    save('word_matches.json',matches)
    registries=registry_matches(s);groups=registered_groups(s,registries)
    save('signature_registrations.json',registries);save('registered_groups.json',groups)
    callers=s.callers(0xCF3E00);save('callback_direct_callers.json',callers)
    tails=direct_tail_branches(s,0xCF3E00);save('callback_direct_tail_branches.json',tails)
    s.capture(0xCF3E00)
    for address in (0xCF43B0,0xCF43F0,0xCF46D0,0x4D9D70,0xBA2E70,0x41DC20,0xA40D20,0xCE7790,0xCE6B60,0xCE7D80):
        try:capture_bounded_leaf(s,address)
        except AssertionError as exc:print('bounded capture failure',hex(address),str(exc))
    xrefs=rip_references(s,[0x328E968,0x328E970,0x1D09A90,0x1D09C40,0x1FB6FA8,0x1FB6FB0,0x1D0A870,0x26C4870,0x26C4878,0x1F965C0,0x1F96660]);save('metadata_rip_references.json',xrefs)
    save('group_descriptor.json',dict(rva='01D0A870',raw_hex=s.read_rva(0x1D0A870,16).hex(),
        captured_global_count=struct.unpack('<I',s.read_rva(0x26C4870,4))[0],global_raw_hex=s.read_rva(0x26C4870,256).hex()))
    readers=word_field_readers(s,0x1A);save('field1A_readers.json',readers)
    indirect=[]
    for entry in s.pdata:
        if not 0xA30000<=entry['begin']<0xA50000:continue
        try:fun=s.function(entry['begin'])
        except (AssertionError,StopIteration):continue
        for idx,i in enumerate(fun['instructions']):
            if i.mnemonic=='call' and i.operands[0].type!=upstream.capstone.x86.X86_OP_IMM:
                row=dict(call_rva=f'{i.address:08X}',primary_begin=f"{fun['owner']['begin']:08X}",instruction=f'{i.mnemonic} {i.op_str}',
                    context=[dict(rva=f'{j.address:08X}',instruction=f'{j.mnemonic} {j.op_str}') for j in fun['instructions'][max(0,idx-18):idx+4]])
                if row not in indirect:indirect.append(row);s.capture(i.address)
    save('generic_region_indirect_calls.json',indirect)
    table=s.read_rva(0x1D09A90,62*16);field180=[]
    for index,(va,signature,flags) in enumerate(struct.iter_unpack('<QII',table)):
        address=va-BASE
        if not 0x1000<=address<0x1B91000:continue
        try:fun=capture_bounded_leaf(s,address)
        except (AssertionError,StopIteration):continue
        for idx,i in enumerate(fun['instructions']):
            if any(o.type==upstream.capstone.x86.X86_OP_MEM and o.mem.disp==0x180 for o in i.operands):
                row=dict(method_index=index,signature_hash=f'{signature:08X}',callback_rva=f'{address:08X}',
                    field_instruction=f'{i.address:08X} {i.mnemonic} {i.op_str}',
                    context=[f'{j.address:08X} {j.mnemonic} {j.op_str}' for j in fun['instructions'][max(0,idx-10):idx+12]])
                if row not in field180:field180.append(row)
    save('component_method_field180_scan.json',field180)
    original_component=(_project_path(ROOT/'art/guardian_animations/d2_original_20260921/raw/80BC3146.bin')).read_bytes()
    field_tag=struct.unpack_from('<I',original_component,0xC10)[0];assert field_tag==0x80B80DE1
    save('field180_candidate_binding.json',dict(source_tag='80BC3146',absolute_field_offset='C10',root_definition_offset='A90',
        root_definition_delta='180',tag=f'{field_tag:08X}',source_sha256=sha(original_component),
        candidate_callback='00CE9350',candidate_signature='3088896A',candidate_read='00CE93CB mov r9d,[rsi+180]',
        candidate_forward_call='00CE93F1 call00CE8FE0',rsi_is_root_definition_verified=False,
        CF3E00_indirect_child='00CE7790',CE7790_entity_argument_register='R14D',
        CE7790_original_entry_argument_producer_reconstructed=False,resource_field_to_consumer_closed=False))
    hint=dictionary_hint();save('dictionary_name_hint.json',hint)
    checks=callback_checks(s);save('controlled_callback_checks.json',checks)
    secondary=secondary_text_candidate(s);save('secondary_text_candidate.json',secondary)
    secondary_check=secondary_path_check(s);save('secondary_path_controlled_check.json',secondary_check)
    callbacks={x['callback_rva'] for r in registries for x in r['signature_entries']}
    protected=[dict(entry_rva=f'{entry:08X}',first_instruction=f'{i.mnemonic} {i.op_str}',target_rva=f'{i.operands[0].imm:08X}',target_in_initial_three_sections=False,
                   secondary_text_candidate_available=secondary['available'],secondary_text_mapping_verified=secondary['mapping_verified'])
        for entry in (0xCE7790,0xCE9350) for i in [next(s.cs.disasm(s.read_rva(entry,16),entry))]]
    for row in protected:
        assert not any(rva<=int(row['target_rva'],16)<rva+len(raw) for rva,raw in s.sections.values())
    save('protected_entry_boundaries.json',protected)
    save('source_manifest.json',dict(build='86657.20.08.23.1800.d2_rc',capture_image_base=f'{BASE:016X}',
        analysis_script_sha256=sha(_project_path(Path(__file__)).read_bytes()),shared_source_reader_script=str(_project_path(Path(upstream.__file__)).relative_to(ROOT)),
        shared_source_reader_sha256=sha(_project_path(Path(upstream.__file__)).read_bytes()),exe_path=str(upstream.EXE),exe_sha256=sha(s.exe),
        sources=[dict(file=name,rva=f'{rva:08X}',bytes=len(raw),sha256=sha(raw)) for name,(rva,raw) in s.sections.items()],
        second_text_capture=dict(file=secondary['path'],rva='03CC9000',bytes=secondary['bytes'],sha256=secondary['sha256'],
            mapping_verified=secondary['mapping_verified'],mapping_evidence=secondary['mapping_evidence'],
            mapping_evidence_sha256=secondary['mapping_evidence_sha256']),
        original_resource=dict(path='art/guardian_animations/d2_original_20260921/raw/80BC3146.bin',
            sha256=sha((_project_path(ROOT/'art/guardian_animations/d2_original_20260921/raw/80BC3146.bin')).read_bytes())),
        fragments=s.fragments,live_process_started=False))
    summary=dict(build='86657.20.08.23.1800.d2_rc',signature_hash='74F78CCD',selected_callback_rva='00CF3E00',
        signature_matches_in_captured_text=0,matching_type_registries=len(registries),matching_classes=len({r['class_hash'] for r in registries}),
        distinct_nonnull_callbacks=len(callbacks-{None}),null_callback_entries=sum(x['callback_rva'] is None for r in registries for x in r['signature_entries']),
        flags_distribution=dict(Counter(x['flags'] for r in registries for x in r['signature_entries'])),
        all_signature_words_in_registered_tables=True,registered_groups=groups['count'],
        original_method_registration_path=['0186B8F0','0041DC20','00A3F510','00A40D20'],
        aligned_direct_callers=sum(r['aligned_call_verified'] for r in callers),aligned_direct_tail_branches=sum(r['aligned'] for r in tails),
        callback_function_pointer_matches=sum(len(v['callback_absolute_pointers']) for v in matches.values()),
        generic_region_audited=['00A30000','00A50000'],generic_region_indirect_calls_catalogued=len(indirect),
        controlled_callback_cases=len(checks['cases']),native_controlled_checks_passed=True,
        callback_bit8_transition_gate_verified_under_supplied_inputs=True,
        state_field_offset='150',effect_boundaries_when_bit8_rises=['00CE6B60','00CE7790','00CE7170'],
        optional_bit13_boundary='00CE7D80',definition_scalar15C_gates_CE7170=True,
        dictionary_matches=hint['matches'],signature_is_proven_skill_event_hash=False,
        secondary_text_candidate_available=secondary['available'],secondary_text_mapping_verified=secondary['mapping_verified'],
        secondary_text_sha256=secondary['sha256'],snapshot_coverage_path=secondary['mapping_evidence'],
        snapshot_coverage_sha256=secondary['mapping_evidence_sha256'],
        secondary_text_signature_words=len(secondary['signature_words']),secondary_text_CF3E00_E8_candidates=len(secondary['CF3E00_direct_E8_candidates']),
        secondary_path_cases=len(secondary_check['cases']),
        secondary_path_reached_template_boundary=[c['reached_template_boundary'] for c in secondary_check['cases']],
        actual_method_dispatcher_verified=False,actual_event_identity_verified=False,actual_event_timing_verified=False,
        live_input_values_verified=False,field_C10_root_definition_binding_verified=False,ready_to_port=False,
        remaining=['Actual indirect method dispatcher and method/signature lookup mechanism',
            'Caller producing the two callback inputs and live scheduling/semantic identity of signature74F78CCD',
            'Protected CE7790 entry producer for R14D and CE9350 entry producer for RSI; no verified C10 binding',
            'Original effect side effects, queue admission and visible entity/sequence execution'])
    save('summary.json',summary)
    print(json.dumps(summary))

if __name__=='__main__':main()
