"""Typed player subrecord constructor and actual selector7 modifier consumers.

Independent static source evidence. No bootstrap, callbacks or game are executed.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
sys.dont_write_bytecode=True
PROJECT=_project_path(Path(__file__)).resolve().parents[3]
for part in ('build/weapon-tools/python','tools/weapon_pipeline','tools/destiny_skill_assets/latest'):
    sys.path.insert(0,str(_project_path(PROJECT/part)))
from capstone import x86 as cx
from divinity_current_native_index import CurrentNativeIndex,BASE
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from probe_current_ability_bind_followup import EXE_SHA,IMAGE_SHA,CURRENT,IMAGE,file_sha,read

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,required=True)
    args=parser.parse_args();evidence=args.out.resolve();out=evidence/'current_ability_typed_record';out.mkdir(parents=True,exist_ok=True)
    lock_path=evidence/'source_lock_extended.json';prior_path=evidence/'current_ability_bind_followup/current_ability_provider_probe.json';checkpoint_path=CURRENT/'bootstrap/checkpoint.json'
    lock=read(lock_path);checkpoint=read(checkpoint_path);exe=_project_path(Path(lock['game_path']))/'destiny2.exe'
    if lock['exe_sha256']!=EXE_SHA or file_sha(exe)!=EXE_SHA or file_sha(IMAGE)!=IMAGE_SHA:raise ValueError('Current EXE/image fingerprints changed')
    if checkpoint['executable_sha256']!=EXE_SHA or checkpoint['image_sha256']!=IMAGE_SHA:raise ValueError('Current recovery checkpoint association changed')
    if file_sha(prior_path)!='4fabea71d6a986bcfc39191bdae3f5ced5e86e1e8751a82e3c097474dbaa0ccb':raise ValueError('Frozen provider evidence changed')
    n=CurrentNativeIndex(IMAGE);s=CurrentSchemaIndex(n);b=n.image;assertions=[]
    if n.sha256!=IMAGE_SHA or struct.unpack_from('<Q',b,0x3019600)[0]:raise ValueError('Partial image/cache boundary changed')
    def ins(rva,text):
        i=next(n.md.disasm(b[rva:rva+15],BASE+rva));actual=i.mnemonic+' '+i.op_str
        if actual!=text:raise ValueError(f'Instruction changed{rva:X}:{actual}')
        assertions.append(dict(rva=hex(rva),instruction=actual,raw_hex=bytes(i.bytes).hex()))
        return i
    for at,text in (
        (0x192BCE7,'call 0x140a3c270'),(0x192BCEE,'mov r13, rax'),
        (0x192D1D5,'lea rcx, [r13 + 0x2750]'),(0x192D203,'call 0x1402e1660'),
        (0x2E1671,'mov r8d, 0x20c8'),(0x2E1677,'mov rdi, rcx'),
        (0x2E167F,'mov rax, qword ptr [rip + 0x279c3e2]'),
        (0x2E1686,'mov rsi, qword ptr [rax + 8]'),
        (0x2E16EE,'mov rdx, rdi'),(0x2E16F1,'mov rcx, rsi'),(0x2E16F4,'call 0x14140bfc0'),
        (0x5733D1,'mov rbx, rdx'),(0x5733D7,'call 0x140a3c270'),(0x5733DC,'mov rcx, rbx'),
        (0x5733E2,'call 0x1402e1660'),(0x5734DF,'mov qword ptr [rsp + 0x30], 0xc'),
        (0x573522,'lea rax, [rbx + 0x1470]'),(0x573529,'mov qword ptr [rsp + 0x38], rax'),
        (0x573539,'call 0x140b3cd20'),
        (0xB3CD36,'mov rsi, r8'),(0xB3CD49,'call 0x14082db70'),
        (0xB3CD55,'mov edi, 4'),(0xB3CDDD,'mov r8, rsi'),(0xB3CDE7,'call 0x14082db70'),
        (0x82DB89,'mov rbx, r8'),(0x82DC57,'mov rax, qword ptr [rbx + 8]'),
        (0x82DC93,'mov edx, 7'),(0x82DC98,'call 0x140833c10'),
        (0x833D59,'lea r13, [rip + 0x2b29270]'),(0x833DF3,'movsx rax, byte ptr [rbx]'),
        (0x833DF7,'cmp al, r11b'),(0x833DFC,'lea r10, [rax + rax*2]'),
        (0x833E03,'add r10, r10'),(0x833E0C,'call qword ptr [r13 + r10*8 + 8]'),
        (0x823120,'lea rcx, [rip + 0x2b39ff9]'),(0x823127,'call 0x141892350'),
        (0x189235A,'lea rax, [rip - 0x9e1]'),(0x1892361,'mov qword ptr [rcx + 8], rax'),
        (0x189199C,'mov r14, r9'),(0x1891A1B,'movsx rax, byte ptr [rbp + 2]'),
        (0x1891A22,'imul rsi, rax, 0x98'),(0x1891A29,'mov rax, qword ptr [r14 + 8]'),
        (0x1891A40,'add rsi, qword ptr [rax + 8]'),(0x1891A49,'mov eax, dword ptr [rsi]'),
        (0x1891A4F,'call 0x141883b50'),(0x1891A5E,'cmp byte ptr [rbp + 8], 0'),
        (0x1891A62,'mov ecx, dword ptr [rbp + 4]'),(0x1891A76,'call 0x1402c7210'),
        (0x1891A99,'call 0x1402c7280'),
        (0x1883B9A,'mov rcx, qword ptr [rip + 0xfe1b67]'),
        (0x1883C2A,'mov rax, qword ptr [rip + 0x11fa997]'),
        (0x1883C37,'call 0x1414183b0'),(0x1883CA3,'mov rcx, qword ptr [rax + 0x18]'),
        (0x2C72A3,'mov ebx, dword ptr [rcx + 0xa8]'),(0x2C72B0,'mov r11, qword ptr [rcx + 0xb0]'),
        (0x2C72C6,'imul rcx, rax, 0x38'),(0x2C72D5,'cmp dword ptr [r9 + 0x10], r10d'),
        (0x2C7314,'cmp r8d, 0x10'),(0x2C731A,'movzx ecx, byte ptr [r9 + 0x20]'),
        (0x2C7328,'mov dword ptr [rsi + 0x14], eax'),(0x2C732D,'mov dword ptr [rsi + r8*8 + 0x18], r10d'),
        (0x2C7332,'mov byte ptr [rsi + r8*8 + 0x1c], 1'),(0x2C7338,'mov byte ptr [rsi + r8*8 + 0x1d], cl'),
        (0x2C7344,'inc byte ptr [rcx + 0x1c]'),(0x2C7270,'dec dword ptr [r8 + 0x14]'),
    ):ins(at,text)
    # Windows x64 nonvolatile r13 retains the exact A3C270 result, without any
    # intervening original register write in this complete unwind function.
    writes=[]
    for i in n.md.disasm(b[0x192BCF1:0x192D203],BASE+0x192BCF1):
        _,written=i.regs_access()
        if any(i.reg_name(reg) in ('r13','r13d','r13w','r13b') for reg in written):writes.append(hex(i.address-BASE))
    if writes:raise ValueError('Original recordbase overwritten:'+str(writes))
    schema_records=[]
    for tag in ('80803905','80803833','80803835','80809AD8'):
        row=s.schema(tag);at=int(row['metadata_rva'],16)
        schema_records.append(dict(**row,raw_metadata_hex=b[at:at+row['metadata_size']].hex(),declarations=declared_fields(s,row)))
    joins=[]
    for rva,tag,expected in ((0x2E167F,'80803905',0x143EB1C10),(0x1883B9A,'80809AD8',0x1432BB4B0),(0x1883C2A,'80803833',0x143EB5010)):
        i=next(n.md.disasm(b[rva:rva+15],BASE+rva));op=i.operands[1]
        if op.type!=cx.X86_OP_MEM or op.mem.base!=cx.X86_REG_RIP:raise ValueError('Typed descriptor operand changed')
        glob=i.address+i.size+op.mem.disp-BASE;actual=struct.unpack_from('<Q',b,glob)[0];row=next(x for x in schema_records if x['schema']==tag)
        if actual!=expected or not any(int(x['descriptor'],16)==actual for x in row['native_identities']):raise ValueError('Type descriptor immutableidentity join changed')
        joins.append(dict(consumer_rva=hex(rva),global_rva=hex(glob),global_original_hex=b[glob:glob+8].hex(),descriptor=hex(actual),schema=tag,identity_rows=row['native_identities']))
    artifacts=[]
    for target in (0x192BCB0,0x2E1660,0x5733B0,0xB3CD20,0x82DB70,0x833C10,0x822BB0,0x1891980,0x1883B50):
        path=out/f'typed_chain_{target:08X}.asm';parts=n.dump(target,path)
        artifacts.append(dict(rva=hex(target),unwind_parts=parts,path=str(path),sha256=hashlib.sha256(path.read_bytes()).hexdigest()))
    for a,z in ((0x1892350,0x189237C),(0x2C7210,0x2C7275),(0x2C7280,0x2C735E)):
        path=out/f'typed_chain_leaf_{a:08X}.asm';rows=list(n.md.disasm(b[a:z],BASE+a))
        if rows[-1].mnemonic!='ret' or rows[-1].address+rows[-1].size!=BASE+z:raise ValueError('Explicit leaf extent changed')
        path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in rows)+'\n',encoding='utf8')
        artifacts.append(dict(start_rva=hex(a),end_rva=hex(z),explicit_original_extent=True,raw_hex=b[a:z].hex(),path=str(path),sha256=hashlib.sha256(path.read_bytes()).hexdigest()))
    result=dict(analysis_tool_sha256=hashlib.sha256(_project_path(Path(__file__)).read_bytes()).hexdigest(),current_image_sha256=n.sha256,
        current_image=dict(path=str(IMAGE),sha256=n.sha256,bytes=len(b),partial_offline_bootstrap=True,installed_exe_path=str(exe),installed_exe_sha256=EXE_SHA),
        evidence_inputs=[dict(path=str(p),sha256=file_sha(p))for p in (lock_path,prior_path,checkpoint_path)],
        dependencies=[dict(path=str(p),sha256=file_sha(p))for p in (_project_path(Path(__file__)),_project_path(PROJECT/'tools/weapon_pipeline/divinity_current_native_index.py'),_project_path(PROJECT/'tools/weapon_pipeline/current_native_schema_index.py'),_project_path(PROJECT/'tools/destiny_skill_assets/latest/probe_current_native_schemas.py'),_project_path(PROJECT/'tools/destiny_skill_assets/latest/probe_current_ability_bind_followup.py'))],
        asserted_instructions=assertions,original_type_joins=joins,schemas=schema_records,asm_artifacts=artifacts,
        original_record_join=dict(provider='A3C270',original_result_save_rva='0x192bcee',nonvolatile_base='r13',intervening_r13_writes=writes,
            typed_constructor_call_rva='0x192d203',constructor_argument='A3C270(player_index)+0x2750',input_schema='80803905',declared_size=8392,
            default_interpreter_call='0x140BFC0',interpreter_executed=False),
        modifier_dispatch=dict(original_writer_path=['5733B0','B3CD20','82DB70','833C10'],selector=7,
            output_array_count=12,output_array_start='constructed80803905+0x1470',output_record_stride=152,
            table_base_rva='0x335cfd0',table_row_rva='0x335d120',callback_pointer_rva='0x335d128',
            checkpoint_original_row_hex=b[0x335D120:0x335D150].hex(),checkpoint_row_uninitialized=True,
            original_registration_call='0x823127->0x1892350',registration_output='table row7+8=0x1401891980',
            callback_source_definition_slot_byte=2,callback_source_modifier_key_u32_offset=4,callback_source_remove_flag_byte=8,
            accepted_slot_reference_type='80809AD8',queried_component_type='80803833',component_definition_array_offset=168,
            definition_row_stride=56,definition_modifier_key_offset=16,definition_byte_copied_to_output_offset=32,
            slot_modifier_count_offset=20,slot_modifier_start=24,slot_modifier_stride=8,slot_modifier_capacity=16,
            slot_modifier_fields=dict(key_offset=0,reference_count_byte_offset=4,definition_byte_offset=5),
            append_consumer='0x2C7280',remove_consumer='0x2C7210',actual_source_modifier_row_selected=False),
        confirmed=dict(player_native_subrecord_type_verified=True,conditional_modifier_slot_writer_verified=True,
            static_selector7_callback_provider_verified=True,slot_reference_resource_type_and_component_consumer_verified=True,
            live_selected_wrapper_interface_verified=False,authored109_configuration_to_slots_verified=False,
            actual_skill_binding_verified=False,skill_bindings_confirmed=0,animation_binding_verified=False,
            original_release_events_verified=False,runtime_cache_populated=False,vm_executed=False,game_executed=False),
        refused=['The typed80803905 constructor join does not admit field names or preset8080601C equivalence.',
            'The recovered table is uninitialized; its original initializer operands prove a static callbackprovider but were not executed.',
            'Slot+2 is read as signedbyte, but range and authoringvalue ownership require a real source definition.',
            'No concrete80803833 source payload or109-rowconfiguration-to-slot writer has yet been selected.',
            'Genericwrapper845AE0 still does not prove current chosen manager accessor.'])
    (out/'current_typed_player_record_probe.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf8')
    print('TYPED_PLAYER_RECORD_OK',len(assertions),'instructions',len(artifacts),'ASM; typed80803905+selector7 modifier writer; skill0')

if __name__=='__main__':main()
