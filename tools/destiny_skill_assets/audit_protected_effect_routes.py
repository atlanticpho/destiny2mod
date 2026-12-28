"""Bounded native route tracing with separately captured current-OS input.

Only writes analysis/protected_routes. Does not start or read a game process.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import ctypes
import hashlib
import json
import platform
import struct
import sys
from collections import deque
from datetime import datetime, timezone
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(Path(__file__)).resolve().parent))
import audit_effect_context_producers as upstream
import unicorn
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE, UC_HOOK_MEM_READ, UC_HOOK_MEM_INVALID
from unicorn.x86_const import *

DEST = _project_path(ROOT / 'art/abilities/d2_pulse_86657/analysis/protected_routes')
BASE = 0x7FF651B20000
OS_PAGE = 0x7FFE0000


def sha(raw): return hashlib.sha256(raw).hexdigest()
def save(name, obj): (DEST/name).write_text(json.dumps(obj, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')


def os_input(refresh=False):
    path = DEST/'current_os_kuser_shared_data.bin'
    meta = DEST/'current_os_kuser_shared_data.json'
    if refresh or not path.exists():
        before = datetime.now(timezone.utc).isoformat()
        raw = ctypes.string_at(OS_PAGE, 0x1000)
        after = datetime.now(timezone.utc).isoformat()
        path.write_bytes(raw)
        save(meta.name, dict(path=path.name, address=f'{OS_PAGE:016X}', bytes=len(raw), sha256=sha(raw),
            capture_started_utc=before, capture_completed_utc=after, platform=platform.platform(),
            source='Read current audit Python process mapped Windows shared page using ctypes.string_at',
            current_os_environment_only=True, original_game_snapshot=False,
            page_read_is_not_atomic_live_counter_snapshot=True, game_process_started_or_read=False))
    raw=path.read_bytes(); info=json.loads(meta.read_bytes())
    assert sha(raw)==info['sha256'] and len(raw)==0x1000 and info['original_game_snapshot'] is False
    return raw, info


def run_case(s, second, os_page, entry, supplied_r9=0xFFFFFFFF, instance_count=1,
             definition_tag=None, source_state_tag=0x80B80DE1, instance_override=0xFFFFFFFF,
             stop_forward=False, class_index=0):
    uc=Uc(UC_ARCH_X86,UC_MODE_64)
    for rva,raw in list(s.sections.values())+[(0x3CC9000,second)]:
        uc.mem_map(BASE+rva,(len(raw)+0xFFF)//0x1000*0x1000);uc.mem_write(BASE+rva,raw)
    uc.mem_map(OS_PAGE,0x1000);uc.mem_write(OS_PAGE,os_page)
    scratch=0x10000000;uc.mem_map(scratch,0x1000000)
    manager=scratch+0x1000;pool=scratch+0x2000;objects=scratch+0x100000
    instance=scratch+0x300000;state=scratch+0x310000;stream=scratch+0x320000;source_instance=scratch+0x340000
    stack=scratch+0xFEFFF8;stop=scratch+0xFF0000
    def q(a,v):uc.mem_write(a,struct.pack('<Q',v&0xFFFFFFFFFFFFFFFF))
    def w(a,v):uc.mem_write(a,struct.pack('<I',v&0xFFFFFFFF))
    q(BASE+0x2439C70,manager);q(manager,pool);q(pool+8,objects);w(pool+0x30,0x10000);w(pool+0x34,0)
    original_path=_project_path(ROOT/'art/guardian_animations/d2_original_20260921/raw/80BC3146.bin')
    original=original_path.read_bytes();uc.mem_write(objects+0x10000,original)
    if definition_tag is not None:w(objects+0x10000+0xA90+0x180,definition_tag)
    w(instance,1);q(instance+8,0xA90);q(instance+0x1B0,0);w(instance+0x2C,class_index)
    uc.mem_write(instance+0x1C0,bytes([instance_count]))
    q(state,stream);q(stack,stop)
    if entry==0xCF3E00:
        w(source_instance,1);q(source_instance+8,0xA90);q(source_instance+0x1B0,0)
        w(source_instance+0x1C0+0x150,0x100);w(source_instance+0x1C0+0x174,source_state_tag);w(source_instance+0x1B8,instance_override)
        w(instance+0x1B8,0x11223344);w(state,1);q(state+8,0x130)
        q(BASE+0x2091338,stream);w(stream,0x80803B73)
    for reg,value in [(UC_X86_REG_RCX,instance),(UC_X86_REG_RDX,state),(UC_X86_REG_R8,0xFFFFFFFF),
                      (UC_X86_REG_R9,supplied_r9),(UC_X86_REG_RSP,stack)]:uc.reg_write(reg,value)
    field=objects+0x10000+0xA90+0x180;definition=field-0x180
    row=dict(entry_rva=f'{entry:08X}',supplied_r9=f'{supplied_r9:08X}',instance_count=instance_count,class_index=class_index,
        supplied_definition180_tag=None if definition_tag is None else f'{definition_tag:08X}',
        supplied_source_state174_tag=f'{source_state_tag:08X}',supplied_instance1B8_override=f'{instance_override:08X}',
        target_instance1B8_initial='11223344' if entry==0xCF3E00 else None,
        scratch_instance=f'{instance:016X}',scratch_definition=f'{definition:016X}',scratch_field180=f'{field:016X}',
        scratch_state=f'{state:016X}',steps=0,first_core_return=None,reached_template_boundary=False,
        reached_forward_boundary=False,definition180_reads=[],definition_pointer_reads=[],os_page_reads=[],
        substituted_calls=[],missing_memory=[],register_changes=[],trace=[],forward_boundaries=[],callback_CE7790_boundaries=[],wrapper_CE7790_boundaries=[],stop_reason=None)
    tail=deque(maxlen=32);last_regs=None;last_pc=None
    def decoded(address,size):
        raw=bytes(uc.mem_read(address,size));ins=next(s.cs.disasm(raw,address-BASE),None)
        return dict(va=f'{address:016X}',rva=f'{address-BASE:08X}',raw_hex=raw.hex(),
                    instruction=None if ins is None else f'{ins.mnemonic} {ins.op_str}')
    def code_hook(u,address,size,user):
        nonlocal last_regs,last_pc
        row['steps']+=1;rva=address-BASE
        regs=tuple(u.reg_read(reg) for reg in (UC_X86_REG_R14,UC_X86_REG_RSI,UC_X86_REG_RDI,UC_X86_REG_R12,UC_X86_REG_R13))
        if regs!=last_regs and len(row['register_changes'])<512:
            row['register_changes'].append(dict(observed_at=decoded(address,size),previous_instruction=last_pc,
                values={k:f'{v:016X}' for k,v in zip(('r14','rsi','rdi','r12','r13'),regs)}))
        last_regs=regs;current=decoded(address,size);last_pc=current;tail.append(current)
        if row['steps']<=16 or 0xCE7795<=rva<0xCE7D80 or 0xCE9355<=rva<0xCE9413 or 0x481E00<=rva<0x482000 or 0xCCB800<=rva<0xCCB940 or 0xCE8FE0<=rva<0xCE9350 or 0xCF42EC<=rva<0xCF4354:
            if len(row['trace'])<1500:row['trace'].append(current)
        if row['steps']>1 and ((entry==0xCE7790 and 0xCE7795<=rva<0xCE7D80) or (entry==0xCE9350 and 0xCE9355<=rva<0xCE9413)) and row['first_core_return'] is None:
            row['first_core_return']=dict(rva=f'{rva:08X}',r14=f'{regs[0]:016X}',rsi=f'{regs[1]:016X}')
        if rva==0xCE788E:
            row['reached_template_boundary']=True;row['template_rdx']=f'{u.reg_read(UC_X86_REG_RDX)&0xFFFFFFFF:08X}'
            row['stop_reason']='before original template resolver 004B25F0';u.emu_stop()
        elif rva==0xCE93F1:
            row['reached_forward_boundary']=True;row['forward_r9d']=f'{u.reg_read(UC_X86_REG_R9)&0xFFFFFFFF:08X}'
            row['forward_boundaries'].append(dict(call_rva=f'{rva:08X}',r9d=row['forward_r9d']))
            if stop_forward:row['stop_reason']='before original forwarding call 00CE8FE0';u.emu_stop()
        elif entry==0xCE9350 and rva==0xCE90D1:
            row['wrapper_CE7790_boundaries'].append(dict(rva=f'{rva:08X}',r9d=f'{u.reg_read(UC_X86_REG_R9)&0xFFFFFFFF:08X}'))
        elif entry==0xCE9350 and rva==0xCE90D6:
            row['stop_reason']='after original CE7790 returned; before remaining CE8FE0 effects';u.emu_stop()
        elif entry==0xCF3E00 and rva==0xCE7790:
            row['callback_CE7790_boundaries'].append(dict(r9d=f'{u.reg_read(UC_X86_REG_R9)&0xFFFFFFFF:08X}',
                source_state174=f'{struct.unpack("<I",u.mem_read(source_instance+0x1C0+0x174,4))[0]:08X}',
                target_state174=f'{struct.unpack("<I",u.mem_read(instance+0x1C0+0x174,4))[0]:08X}',
                instance1B8=f'{struct.unpack("<I",u.mem_read(instance+0x1B8,4))[0]:08X}',
                source_instance1B8=f'{struct.unpack("<I",u.mem_read(source_instance+0x1B8,4))[0]:08X}'))
        elif entry==0xCF3E00 and rva==0x4A6340:
            row['substituted_calls'].append(dict(rva=f'{rva:08X}',return_rax=f'{source_instance:016X}',meaning='Source instance resolution substitute'))
            sp=u.reg_read(UC_X86_REG_RSP);target=struct.unpack('<Q',u.mem_read(sp,8))[0]
            u.reg_write(UC_X86_REG_RAX,source_instance);u.reg_write(UC_X86_REG_RSP,sp+8);u.reg_write(UC_X86_REG_RIP,target)
        elif rva in (0xCE33E0,0xD07300,0x5906A0,0x559A00,0x3FEB10,0x5596E0,0x5951D0,0xCFF700,0xCE6B60,0xCE7D80,0xCE7170):
            row['substituted_calls'].append(dict(rva=f'{rva:08X}',return_rax=0,meaning='Effect side-effect substitute; CE7790 and CE8FE0 remain original'))
            sp=u.reg_read(UC_X86_REG_RSP);target=struct.unpack('<Q',u.mem_read(sp,8))[0]
            u.reg_write(UC_X86_REG_RAX,0);u.reg_write(UC_X86_REG_RSP,sp+8);u.reg_write(UC_X86_REG_RIP,target)
        elif rva in (0x3320D0,0xB8D050,0x3F39E0):
            row['substituted_calls'].append(dict(rva=f'{rva:08X}',return_rax=1,meaning='Explicit boundary substitute; original helper logic not executed'))
            sp=u.reg_read(UC_X86_REG_RSP);target=struct.unpack('<Q',u.mem_read(sp,8))[0]
            u.reg_write(UC_X86_REG_RAX,1);u.reg_write(UC_X86_REG_RSP,sp+8);u.reg_write(UC_X86_REG_RIP,target)
        elif address==stop:row['stop_reason']='returned to scratch sentinel';u.emu_stop()
    def read_hook(u,access,address,size,value,user):
        pc=u.reg_read(UC_X86_REG_RIP)
        if address<=field<address+size:
            row['definition180_reads'].append(dict(instruction_va=f'{pc:016X}',instruction_rva=f'{pc-BASE:08X}',
                address=f'{address:016X}',bytes=size,value=f'{struct.unpack("<I",u.mem_read(field,4))[0]:08X}'))
        if address<=instance+8<address+size:
            row['definition_pointer_reads'].append(dict(instruction_va=f'{pc:016X}',instruction_rva=f'{pc-BASE:08X}',address=f'{address:016X}',bytes=size))
        if OS_PAGE<=address<OS_PAGE+0x1000 and len(row['os_page_reads'])<64:
            row['os_page_reads'].append(dict(instruction_va=f'{pc:016X}',instruction_rva=f'{pc-BASE:08X}',address=f'{address:016X}',bytes=size,raw_hex=bytes(u.mem_read(address,size)).hex()))
    def invalid_hook(u,access,address,size,value,user):
        row['missing_memory'].append(dict(access=access,address=f'{address:016X}',bytes=size,instruction_va=f'{u.reg_read(UC_X86_REG_RIP):016X}'))
        row['stop_reason']='unprovided memory';return False
    uc.hook_add(UC_HOOK_CODE,code_hook);uc.hook_add(UC_HOOK_MEM_READ,read_hook);uc.hook_add(UC_HOOK_MEM_INVALID,invalid_hook)
    try:uc.emu_start(BASE+entry,stop,count=200000,timeout=5000000)
    except Exception as exc:row['exception']=str(exc)
    if row['stop_reason'] is None:row['stop_reason']='returned to scratch sentinel' if uc.reg_read(UC_X86_REG_RIP)==stop else 'instruction or wall time bound'
    row['final_instruction_va']=f'{uc.reg_read(UC_X86_REG_RIP):016X}'
    row['r14_final']=f'{uc.reg_read(UC_X86_REG_R14):016X}';row['rsi_final']=f'{uc.reg_read(UC_X86_REG_RSI):016X}'
    row['tail_instructions']=list(tail)
    return row


def main():
    parser=argparse.ArgumentParser();parser.add_argument('--refresh-os',action='store_true');args=parser.parse_args()
    DEST.mkdir(parents=True,exist_ok=True);upstream.DEST=DEST;s=upstream.Source()
    coverage_path=_project_path(ROOT/'art/abilities/d2_pulse_86657/analysis/snapshot_coverage/audit.json')
    coverage=json.loads(coverage_path.read_bytes());second=(upstream.SNAPSHOT/'text.bin').read_bytes()
    witness=next(x for x in coverage['verified_captures'] if x['rva']=='03CC9000')
    assert coverage['second_text_mapping_verified'] and witness['sha256']==sha(second)
    assert coverage['process_metadata']['captured_image_base']==f'{BASE:016X}'
    os_page,os_meta=os_input(args.refresh_os)
    capture_notes=[]
    for address in (0xCE7790,0xCE9350,0xCE8FE0,0xCF3E00,0xCCB8F7,0x481F4D):
        if s.owner(address) is not None:
            try:s.capture(address)
            except AssertionError as exc:capture_notes.append(dict(rva=f'{address:08X}',reason=str(exc),
                scope='Unwind envelope not fully linearly decodable; executed instruction trace remains separate evidence'))
    class_mask=s.read_rva(0x26BE0E0,0x400)
    first_set_class=next(i for i in range(8192) if class_mask[i//8]>>(i%8)&1)
    cases=[run_case(s,second,os_page,0xCE7790,0xFFFFFFFF),run_case(s,second,os_page,0xCE7790,0x80B80DE1),
        run_case(s,second,os_page,0xCE9350,stop_forward=True),run_case(s,second,os_page,0xCE9350),
        run_case(s,second,os_page,0xCE9350,class_index=first_set_class),
        run_case(s,second,os_page,0xCE9350,definition_tag=0x80BFB150,class_index=first_set_class),
        run_case(s,second,os_page,0xCE9350,definition_tag=0xFFFFFFFF,class_index=first_set_class),
        run_case(s,second,os_page,0xCE9350,instance_count=0,class_index=first_set_class),
        run_case(s,second,os_page,0xCF3E00),
        run_case(s,second,os_page,0xCF3E00,instance_override=0x80BFB150),
        run_case(s,second,os_page,0xCF3E00,source_state_tag=0xFFFFFFFF),
        run_case(s,second,os_page,0xCF3E00,definition_tag=0x80BFB150)]
    names=['ce7790_invalid_tag_returns','ce7790_original_tag_template_boundary',
        'ce9350_original_tag_forward_boundary','ce9350_class_gate_blocked',
        'ce9350_original_tag_to_template','ce9350_changed_definition_tag_to_template',
        'ce9350_invalid_definition_tag_no_template','ce9350_zero_slots_no_read',
        'cf3e00_state174_tag_to_template','cf3e00_instance_override_wins',
        'cf3e00_invalid_tag_returns','cf3e00_changed_definition_tag_no_effect']
    for name,case in zip(names,cases):case['name']=name
    assert all(not c['missing_memory'] and c['stop_reason']!='instruction or wall time bound' for c in cases)
    assert cases[0]['stop_reason']=='returned to scratch sentinel' and not cases[0]['reached_template_boundary']
    assert cases[1]['template_rdx']=='80B80DE1'
    assert any(r['previous_instruction'] and r['previous_instruction']['rva']=='00CCB8F7' and r['values']['r14']=='0000000080B80DE1' for r in cases[1]['register_changes'])
    assert cases[2]['forward_r9d']=='80B80DE1' and len(cases[2]['definition180_reads'])==1
    assert cases[2]['definition180_reads'][0]['instruction_rva']=='00CE93CB'
    assert any(r['previous_instruction'] and r['previous_instruction']['rva']=='00481F4D' and r['values']['rsi']==cases[2]['scratch_definition'] for r in cases[2]['register_changes'])
    assert not cases[3]['reached_template_boundary'] and not cases[3]['wrapper_CE7790_boundaries']
    assert class_mask[0]&1==0 and class_mask[first_set_class//8]>>(first_set_class%8)&1
    for index,value in ((4,'80B80DE1'),(5,'80BFB150')):
        assert cases[index]['template_rdx']==cases[index]['forward_r9d']==value
        assert cases[index]['wrapper_CE7790_boundaries']==[dict(rva='00CE90D1',r9d=value)]
    assert cases[6]['forward_r9d']=='FFFFFFFF' and cases[6]['stop_reason']=='after original CE7790 returned; before remaining CE8FE0 effects'
    assert not cases[6]['reached_template_boundary']
    assert not cases[7]['definition180_reads'] and not cases[7]['forward_boundaries']
    assert cases[7]['stop_reason']=='returned to scratch sentinel'
    for index,value in ((8,'80B80DE1'),(9,'80BFB150'),(10,'FFFFFFFF'),(11,'80B80DE1')):
        assert cases[index]['callback_CE7790_boundaries'][0]['r9d']==value and not cases[index]['definition180_reads']
        boundary=cases[index]['callback_CE7790_boundaries'][0]
        assert boundary['instance1B8']==boundary['source_instance1B8']==cases[index]['supplied_instance1B8_override']
        if index!=10:assert cases[index]['template_rdx']==value
    assert cases[10]['stop_reason']=='returned to scratch sentinel' and not cases[10]['reached_template_boundary']
    observed={int(i['rva'],16) for c in cases for i in c['trace']}
    windows=[]
    for name,start,end in [('r14_argument_copy',0xCCB8C5,0xCCB907),('rsi_definition_resolution',0x481EED,0x481F61),
            ('definition180_forward',0xCE93C0,0xCE93F6),('wrapper_argument_preservation',0xCE9004,0xCE90D6),
            ('callback_argument_choice',0xCF42F6,0xCF4354)]:
        raw=s.read_rva(start,end-start);instructions=list(s.cs.disasm(raw,start))
        assert sum(i.size for i in instructions)==len(raw) and all(i.address in observed for i in instructions)
        (DEST/(name+'.bin')).write_bytes(raw)
        (DEST/(name+'.asm')).write_text(''.join(f'{i.address:08X} {i.bytes.hex():24} {i.mnemonic} {i.op_str}\n' for i in instructions),encoding='ascii')
        windows.append(dict(name=name,rva=f'{start:08X}',end_exclusive=f'{end:08X}',bytes=len(raw),sha256=sha(raw),
            all_instruction_boundaries_observed_in_supplied_execution=True,complete_logical_function_claim=False))
    save('producer_windows.json',windows)
    component_path=_project_path(ROOT/'art/guardian_animations/d2_original_20260921/raw/80BC3146.bin');component=component_path.read_bytes()
    assert struct.unpack_from('<I',component,0x134)[0]==0x8080388F and struct.unpack_from('<Q',component,0x138)[0]==0xA90
    assert struct.unpack_from('<I',component,0xA94)[0]==0x80803B73 and struct.unpack_from('<I',component,0xC10)[0]==0x80B80DE1
    assert struct.unpack('<QQQ',s.read_rva(0x328E968,24))==(0x80803B73,BASE+0x1D09A90,62)
    method=struct.unpack('<QII',s.read_rva(0x1D09A90+53*16,16))
    assert method==(BASE+0xCE9350,0x3088896A,0)
    save('source_binding.json',dict(source_tag='80BC3146',file=str(component_path.relative_to(ROOT)),sha256=sha(component),
        instance_prefix='130',instance_header_type='8080388F',instance_definition_relative='A90',
        definition_prefix='A90',definition_header_type='80803B73',field_absolute='C10',field_definition_delta='180',field_tag='80B80DE1',
        registry_class='80803B73',method_index=53,method_table_rva='01D09A90',callback_rva='00CE9350',signature_hash='3088896A',flags='00000000',
        original_runtime_hash_to_pool_handle_not_executed=True,synthetic_handle=1))
    save('controlled_routes.json',dict(current_os_input=os_meta,original_game_OS_environment_verified=False,
        passed=True,
        original_text_modified=False,absolute_va_bytes_preserved=True,actual_entity_creation_executed=False,
        synthetic_instance_and_resource_pool=True,original_game_started=False,
        class_mask=dict(rva='026BE0E0',bytes=len(class_mask),sha256=sha(class_mask),first_set_bit=first_set_class,
            class_index_is_supplied_not_original_instance_identity=True,original_class_mask_modified=False),cases=cases))
    save('source_manifest.json',dict(script_sha256=sha(_project_path(Path(__file__)).read_bytes()),shared_reader_sha256=sha(_project_path(Path(upstream.__file__)).read_bytes()),
        snapshot_coverage_sha256=sha(coverage_path.read_bytes()),capture_image_base=f'{BASE:016X}',
        executable=dict(path=str(upstream.EXE),sha256=sha(s.exe)),
        original_resource=dict(path=str(component_path.relative_to(ROOT)),sha256=sha(component)),
        emulator=dict(unicorn_version=unicorn.__version__,architecture='x86_64',cpu_model='Unicorn default; no explicit CPU model override',python=sys.version),
        sections=[dict(file=name,rva=f'{rva:08X}',bytes=len(raw),sha256=sha(raw)) for name,(rva,raw) in s.sections.items()]+[dict(file='text.bin',rva='03CC9000',bytes=len(second),sha256=sha(second))],
        os_input=os_meta,fragments=s.fragments,producer_windows=windows,capture_notes=capture_notes))
    summary=dict(cases=len(cases),controlled_checks_passed=True,
        original_C10_field_consumer_under_supplied_instance_verified=True,CE9350_RSI_definition_binding_verified=True,
        CE7790_R14D_is_fourth_argument_copy_verified=True,CE9350_to_template_boundary_conditional_route_verified=True,
        CF3E00_state174_or_instance1B8_choice_verified=True,CF3E00_definition180_reads_in_supplied_cases=False,
        case_stops=[dict(name=c['name'],entry_rva=c['entry_rva'],steps=c['steps'],reason=c['stop_reason'],
        missing_memory=c['missing_memory'],field180_reads=len(c['definition180_reads']),template=c['reached_template_boundary'],forward=c['reached_forward_boundary']) for c in cases],
        actual_event_verified=False,live_original_input_values_verified=False,ready_to_port=False)
    save('summary.json',summary);print(json.dumps(summary))


if __name__=='__main__':main()
