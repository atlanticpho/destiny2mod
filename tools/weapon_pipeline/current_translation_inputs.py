"""Current 245048 investment-input factory, including Heat Generated/Cooling.

989380 is a leaf switch absent from the PE unwind table. 10C82E0 returns the
owned global resource plus eight; 189F414 supplies another 0x278. The factory
therefore reads a table at raw offset 0x280, not the historical table origin.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import struct

HERE=_project_path(Path(__file__)).parent
RECEIPT=HERE/'evidence/native_translation_inputs/current_245048.json'
FACTORY_START,FACTORY_END=0x989380,0x9894BB
JUMP_TABLE=0x9894BC


def verified_sources(proof):
    values=[]
    for name in ('global_table','stat_definitions'):
        row=proof[name]
        data=(RECEIPT.parent/(row['tag']+'.bin')).read_bytes()
        if hashlib.sha256(data).hexdigest()!=row['sha256']:
            raise ValueError('Current investment source SHA differs: '+name)
        values.append(data)
    return values


def bindings():
    proof=json.loads(RECEIPT.read_text(encoding='utf8'))
    global_data,stats=verified_sources(proof)
    if proof['factory_rva']!='00989380' or proof['table_raw_offset']!=0x280 or not proof['all_cases_two_poison_exact']:
        raise ValueError('Current translation input proof differs')
    stat=proof['stat_definitions']
    if struct.unpack_from('<Q',stats,8)[0]!=stat['count'] or stat['first_record']+stat['count']*stat['record_stride']!=len(stats):
        raise ValueError('Current investment stat array changed')
    result={}
    for row in proof['inputs']:
        index=global_data[proof['table_raw_offset']+row['relative_offset']]
        if index!=row['investment_index']:
            raise ValueError('Current investment factory source index differs')
        if index==255:continue
        value=struct.unpack_from('<I',stats,stat['first_record']+index*stat['record_stride'])[0]
        if value!=row['stat_hash']:raise ValueError('Current investment factory stat differs')
        result[row['input']]=dict(stat_hash=value,evidence=[],current_native_factory=dict(
            factory_rva=proof['factory_rva'],investment_index=index,
            source_version=proof['source_version'],current_image_sha256=proof['current_image_sha256'],
            evidence_sha256=hashlib.sha256(RECEIPT.read_bytes()).hexdigest()))
    return result


def audit():
    # Native execution is an explicit audit, not an import-time dependency.
    import sys
    project=HERE.parents[1]
    sys.path.insert(0,str(_project_path(project/'build/weapon-tools/python')))
    import unicorn as uc
    from unicorn import x86_const as x
    from current_pose_selection import IMAGE,IMAGE_SHA,CurrentNativeIndex,BASE
    native=CurrentNativeIndex(IMAGE,expected_sha=IMAGE_SHA)
    historical=json.loads((HERE/'native_translation_inputs.json').read_text(encoding='utf8'))['native_factory']
    proof=dict(schema=1,source_version='245048.26.10.05.2202.v500_live.main',
        current_image_sha256=native.sha256,factory_rva=f'{FACTORY_START:08X}',
        global_table=historical['global_table'],stat_definitions=historical['stat_definitions'],
        table_raw_offset=0x280,inputs=[],all_cases_two_poison_exact=True,
        external_helpers=[],whole_game_runtime_executed=False)
    data,stats=verified_sources(proof)
    # Admit actual caller/getter instructions as well as the complete leaf.
    expected={0x10C838C:'add rdi, 8',0x189F414:'lea r8, [r15 + 0x278]',
              0x189F422:'call 0x140989380',0x189F467:'cmp dil, 0x19'}
    for at,text in expected.items():
        ins=next(native.md.disasm(native.image[at:at+16],BASE+at))
        if ins.mnemonic+' '+ins.op_str!=text:raise ValueError('Current global table caller changed')
    ranges=[(FACTORY_START,FACTORY_END),(JUMP_TABLE,JUMP_TABLE+25*4),(0x189F410,0x189F46D),(0x10C82E0,0x10C8402)]
    proof['code_ranges']=[dict(start=f'{a:08X}',end=f'{b:08X}',sha256=hashlib.sha256(native.image[a:b]).hexdigest()) for a,b in ranges]
    vm=uc.Uc(uc.UC_ARCH_X86,uc.UC_MODE_64)
    vm.mem_map(BASE,(len(native.image)+4095)&~4095);vm.mem_write(BASE,native.image)
    vm.mem_protect(BASE,(len(native.image)+4095)&~4095,uc.UC_PROT_READ|uc.UC_PROT_EXEC)
    mem,stack,stop=0x50000000,0x51000000,0x52000000
    for p in (mem,stack,stop):vm.mem_map(p,0x1000)
    instructions={i.address for i in native.md.disasm(native.image[FACTORY_START:FACTORY_END],BASE+FACTORY_START)}
    def check_code(vm,address,size,_):
        if address not in instructions:raise ValueError('Factory escaped its admitted instructions')
    vm.hook_add(uc.UC_HOOK_CODE,check_code)
    def execute(index,table,poison):
        vm.mem_write(mem,bytes([poison])*16);vm.mem_write(mem+0x100,table)
        sp=stack+0xF08;vm.mem_write(sp,struct.pack('<Q',stop))
        for reg,value in ((x.UC_X86_REG_RCX,mem),(x.UC_X86_REG_RDX,index&0xFFFFFFFF),
                          (x.UC_X86_REG_R8,mem+0x100),(x.UC_X86_REG_RSP,sp)):
            vm.reg_write(reg,value)
        vm.emu_start(BASE+FACTORY_START,stop,count=100)
        if vm.reg_read(x.UC_X86_REG_RIP)!=stop or bytes(vm.mem_read(mem+1,15))!=bytes([poison])*15:
            raise ValueError('Factory return/output extent differs')
        return vm.mem_read(mem,1)[0]
    for index in range(25):
        offsets=[execute(index,bytes(range(256)),p) for p in (0xA5,0x5A)]
        if offsets[0]!=offsets[1]:raise ValueError('Factory output depends on poison')
        offset=offsets[0];source_index=data[0x280+offset]
        for poison in (0xA5,0x5A):
            if execute(index,data[0x280:0x380],poison)!=source_index:raise ValueError('Native table lookup differs')
        stat_hash=None if source_index==255 else struct.unpack_from('<I',stats,48+36*source_index)[0]
        proof['inputs'].append(dict(input=index,relative_offset=offset,investment_index=source_index,stat_hash=stat_hash))
    for invalid in (-1,25,255,0x7FFFFFFF):
        if execute(invalid,bytes(range(256)),0xA5)!=255:raise ValueError('Unknown input did not reject')
    RECEIPT.write_text(json.dumps(proof,indent=2)+'\n',encoding='utf8')
    return proof


if __name__=='__main__':
    result=audit()
    print(json.dumps(dict(cases=len(result['inputs']),heat=result['inputs'][23],cooling=result['inputs'][24])))
