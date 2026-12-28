"""Static source closure of the owned 91D7 work; no native or effect execution."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, ROOT, BASE, pin
from current_native_schema_index import CurrentSchemaIndex
from solar_native_rip_candidates import candidates
from capstone import x86 as cx


FAMILIES = {part: wide for wide, low in (
    ('rax','eax'),('rbx','ebx'),('rcx','ecx'),('rdx','edx'),('rsi','esi'),('rdi','edi'),
    ('rbp','ebp'),('rsp','esp'),('r8','r8d'),('r9','r9d'),('r10','r10d'),('r11','r11d'),
    ('r12','r12d'),('r13','r13d'),('r14','r14d'),('r15','r15d')) for part in (wide,low)}
VOLATILE = {'rax','rcx','rdx','r8','r9','r10','r11'}


def original_constant(instructions, before, name, chain):
    family = FAMILIES[name]
    for index in range(before-1,-1,-1):
        ins = instructions[index]
        if ins.mnemonic == 'call' and family in VOLATILE:
            raise ValueError('No original constant after volatile register clobber')
        if family not in {FAMILIES.get(ins.reg_name(r)) for r in ins.regs_access()[1]}:
            continue
        chain.append(dict(rva=f'{ins.address-BASE:08X}', instruction=ins.mnemonic+' '+ins.op_str,
                          bytes=ins.bytes.hex()))
        operands = ins.operands
        if ins.mnemonic == 'xor' and operands[0].reg == operands[1].reg:
            return 0
        if ins.mnemonic == 'mov' and operands[1].type == cx.X86_OP_IMM:
            return operands[1].imm
        if ins.mnemonic == 'lea' and operands[1].type == cx.X86_OP_MEM:
            mem = operands[1].mem
            value = mem.disp
            if mem.base:
                value += original_constant(instructions,index,ins.reg_name(mem.base),chain)
            if mem.index:
                value += mem.scale*original_constant(instructions,index,ins.reg_name(mem.index),chain)
            return value
        raise ValueError(('Unresolved original constant',hex(ins.address),ins.mnemonic,ins.op_str))
    raise ValueError('Original constant assignment missing')


def registrations(n):
    target = 0x10f0340
    rows = []
    cache = {}
    for opcode in (0xe8,0xe9):
        at = 0x1000
        while True:
            at = n.image.find(bytes([opcode]),at,0x215c000)
            if at < 0: break
            site = at; at += 1
            if site+5+struct.unpack_from('<i',n.image,site+1)[0] != target: continue
            entry = n.entry(site)
            if entry is None: raise ValueError('Unbounded registration call candidate')
            if entry[0] not in cache:
                cache[entry[0]] = list(n.md.disasm(n.image[entry[0]:entry[1]],BASE+entry[0]))
            instructions = cache[entry[0]]
            hits = [(k,i) for k,i in enumerate(instructions) if i.address == BASE+site
                    and i.size == 5 and i.mnemonic in ('call','jmp')]
            if len(hits) != 1: raise ValueError('Unverified registration call candidate')
            index,ins = hits[0]
            chain = []
            kind = original_constant(instructions,index,'ecx',chain)
            if not 0 < kind < 256: raise ValueError('Unexpected original kind registration')
            rows.append(dict(site=f'{site:08X}',owner=f'{n.owners[entry[0]]:08X}',
                instruction=ins.mnemonic+' '+ins.op_str,kind=kind,argument_source=chain))
    rip = candidates(n,target)
    pointer = struct.pack('<Q',BASE+target)
    if rip or n.image.find(pointer) >= 0: raise ValueError('Additional indirect registry reference')
    if len(rows) != 80: raise ValueError('Original registry call inventory differs')
    return sorted(rows,key=lambda r:r['site'])


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--recursive-report',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    args = ap.parse_args(); args.out.mkdir(parents=True,exist_ok=False)
    n = CurrentNativeIndex(); schema = CurrentSchemaIndex(n).schema('808091D7')
    exe = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')
    lock = json.loads(exe.read_text(encoding='utf8'))
    executable = _project_path(Path(lock['game_path']))/'destiny2.exe'
    exe_pin = pin(executable)
    if exe_pin['sha256'] != lock['exe_sha256']: raise ValueError('Original executable changed')
    disk = executable.read_bytes(); pe = struct.unpack_from('<I',disk,0x3c)[0]
    count = struct.unpack_from('<H',disk,pe+6)[0]
    table = pe+24+struct.unpack_from('<H',disk,pe+20)[0]
    sections = []
    for index in range(count):
        at = table+index*40
        virtual_size,rva,raw_size,raw_offset = struct.unpack_from('<IIII',disk,at+8)
        if rva <= 0x32aa5a0 and 0x32aa608 <= rva+virtual_size:
            sections.append(dict(name=disk[at:at+8].rstrip(b'\0').decode('ascii'),
                rva=rva,virtual_size=virtual_size,raw_size=raw_size,raw_offset=raw_offset,
                table_rva=0x32aa5a0,table_bytes=104,
                entire_table_in_PE_zero_filled_tail=0x32aa5a0 >= rva+raw_size))
    if len(sections)!=1 or not sections[0]['entire_table_in_PE_zero_filled_tail']:
        raise ValueError('Kind 0 original PE zero initialization differs')
    bounded_leaves = []
    leaf_boundaries = set()
    leaf_ranges = ((0x10f0340,0x10f038e),(0x10f0a80,0x10f0ab2))
    for start,end in leaf_ranges:
        code = list(n.md.disasm(n.image[start:end],BASE+start))
        if code[-1].mnemonic!='ret' or code[-1].address+code[-1].size != BASE+end:
            raise ValueError('Original registry leaf differs')
        leaf_boundaries.update(i.address-BASE for i in code)
        path=args.out/f'{start:08X}.asm'
        path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in code)+'\n')
        bounded_leaves.append(pin(path))
    refs = candidates(n,0x32aa5a0,target_end=0x32aa608)
    rejected_midinstruction_candidates = []
    admitted = []
    for ref in refs:
        rva=int(ref['rva'],16)
        if not ref['instruction_boundary_verified'] and any(a<=rva<z for a,z in leaf_ranges):
            if rva not in leaf_boundaries:
                rejected_midinstruction_candidates.append(ref)
                continue
            ref['instruction_boundary_verified']=True
            ref['bounded_leaf']=True
        admitted.append(ref)
    refs=admitted
    if any(not r['instruction_boundary_verified'] or not r['instruction'].startswith('lea ') for r in refs):
        raise ValueError('Direct kind 0 table mutation requires review')
    calls = registrations(n)
    functions = []
    for rva in sorted({int(row['owner'],16) for row in calls}|{0x10f05e0,0x10f0b00}):
        path = args.out/f'{rva:08X}.asm'; n.dump(rva,path); functions.append(pin(path))
    functions.extend(bounded_leaves)
    graph=json.loads(args.recursive_report.read_text(encoding='utf8'));owned=[]
    for owner in graph['expanded']:
        for work in owner.get('works',[]):
            if work['kind']!=0: continue
            source=_project_path(Path(owner['source']['path'])); source_pin=pin(source)
            if source_pin['sha256']!=owner['source']['sha256']:raise ValueError('Original source changed')
            data=source.read_bytes();offset=work['offset']
            if struct.unpack_from('<I',data,offset-4)[0]!=0x808091d7:raise ValueError('Source work type differs')
            owned.append(dict(owner=owner['tag'],work=work,source=source_pin,
                source_record=data[offset:offset+schema['declared_value_size']].hex()))
    report=dict(schema=1,skill=2216698406,source_only=True,tool=pin(__file__),
        image=pin(n.path),executable=exe_pin,source_lock=pin(exe),PE_zero_initialization=sections[0],
        original_registry_calls=calls,copy_function_RIP_references=[],copy_function_absolute_VA_references=[],
        table_direct_references=refs,rejected_midinstruction_candidates=rejected_midinstruction_candidates,
        native=functions,work_schema=schema,owned_works=owned,
        recursive_source=pin(args.recursive_report),
        callback_row='Thirteen null pointers: PE zero-filled row; every original generic registration selects a nonzero kind; table direct references are address calculations only. The separate10F0A80 unregister leaf only clears rows to zero.',
        behavior='Original owner delay/duration/active list and parent completion remain active; there is no kind-specific start, end, stop, tick, duration override, seek or visibility callback.',
        Java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWork0.java')),
        formulas_executed=False,compiled=False,VM_run=False,GL_run=False,MC_run=False,
        registered=False,whole_skill_complete=False,whole_skill_test_allowed=False)
    path=args.out/'report.json';path.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(json.dumps(pin(path)))


if __name__=='__main__': main()
