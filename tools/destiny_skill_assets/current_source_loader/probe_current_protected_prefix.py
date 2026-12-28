"""Trace an original245048 protected entry until the first unavailable input.

No callee/API return stubs, source repair, actor objects or game execution.
Unmapped ABI sentinels deliberately stop reads requiring unavailable state.
The frozen Windows shared time snapshot is an environment input, not game time.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT / p)) for p in ('build/weapon-tools/python','tools/weapon_pipeline')]
import unicorn as uc
from unicorn import x86_const as x
from divinity_current_native_index import BASE, CurrentNativeIndex

IMAGE='build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
IMAGE_SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
PINS={
    'build/current-native-win32-model-20261011/tls1-srw/system-time.bin':'7e25af7402fef07075916b327f8ad8588774c1bfcbdb14f45b0ac9580c3eebdc',
    'build/current-native-win32-model-20261011/tls1-srw/probe.json':'a685fea94af0fb195accb955cb5cfb7f40bee76ec08d6b6ebf069413ab2d81b7',
    'tools/weapon_pipeline/divinity_current_native_index.py':'5d2eec9b08621d2d901f8be2f2a47bd93dbe89ea114fff61e969837d5f9b6b87',
}


def ref(path):
    path=_project_path(Path(path)).resolve();b=path.read_bytes()
    return dict(path=str(path),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())


def need(value, why):
    if not value: raise ValueError(why)


def run(entry,out):
    need(not out.exists(),'Choose a fresh output directory')
    for p,h in PINS.items():need(ref(_project_path(ROOT/p))['sha256']==h,'Changed input '+p)
    n=CurrentNativeIndex(_project_path(ROOT/IMAGE),IMAGE_SHA)
    # Protection helpers may live outside the primary native code section.
    pe=struct.unpack_from('<I',n.image,0x3c)[0]
    count=struct.unpack_from('<H',n.image,pe+6)[0]
    opt_size=struct.unpack_from('<H',n.image,pe+20)[0]
    sections=[]
    for ordinal in range(count):
        a=pe+24+opt_size+ordinal*40
        virtual_size,rva=struct.unpack_from('<II',n.image,a+8)
        flags=struct.unpack_from('<I',n.image,a+36)[0]
        if flags&0x20000000:sections.append((rva,rva+virtual_size))
    need(any(a<=entry<z for a,z in sections),'Entry outside current PE executable sections')
    out.mkdir(parents=True)
    runs=[]
    for poison in (0xA5,0x5A):
        u=uc.Uc(uc.UC_ARCH_X86,uc.UC_MODE_64)
        u.mem_map(BASE,(len(n.image)+4095)&~4095);u.mem_write(BASE,n.image)
        stack,stop=0x200000000,0x300000000
        u.mem_map(stack,0x100000);u.mem_write(stack,bytes([poison])*0x100000)
        u.mem_map(stop,4096);u.mem_protect(stop,4096,uc.UC_PROT_READ|uc.UC_PROT_EXEC)
        u.mem_map(0x7FFE0000,4096)
        time=(_project_path(ROOT/'build/current-native-win32-model-20261011/tls1-srw/system-time.bin')).read_bytes()
        u.mem_write(0x7FFE0014,time);u.mem_protect(0x7FFE0000,4096,uc.UC_PROT_READ)
        registers={}
        names=('RAX','RBX','RCX','RDX','RSI','RDI','RBP','R8','R9','R10','R11','R12','R13','R14','R15')
        for ordinal,name in enumerate(names):
            # Distinct unmapped sentinels identify an unavailable ABI argument.
            value=0x500000000+ordinal*0x1000000
            registers[name]=value;u.reg_write(getattr(x,'UC_X86_REG_'+name),value)
        for ordinal in range(16):u.reg_write(getattr(x,'UC_X86_REG_XMM'+str(ordinal)),int.from_bytes(bytes([poison])*16,'little'))
        rsp=stack+0x80008;u.reg_write(x.UC_X86_REG_RSP,rsp);u.reg_write(x.UC_X86_REG_EFLAGS,0x202)
        u.mem_write(rsp,struct.pack('<Q',stop))
        stack_written=set(range(rsp,rsp+8))
        trace=[];writes=[];unavailable=[];invalid=[];environment=[];image_reads=[];unwritten_stack=[]
        terminal=[]
        def at(v):return f'{v.reg_read(x.UC_X86_REG_RIP)-BASE:08X}'
        def code(v,a,size,_):
            if a==stop:
                terminal.append('returned_without_unavailable_read');v.emu_stop();return
            if not BASE<=a<a+size<=BASE+len(n.image):
                unavailable.append(dict(kind='code_target',address=hex(a)));v.emu_stop();return
            raw=bytes(v.mem_read(a,size));i=next(n.md.disasm(raw,a),None)
            row=dict(rva=f'{a-BASE:08X}',raw_hex=raw.hex(),instruction=i.mnemonic+' '+i.op_str if i else None)
            trace.append(row)
            if i and i.mnemonic in ('rdtsc','rdtscp','rdrand','rdseed','cpuid','syscall','sysenter','int'):
                unavailable.append(dict(kind='unmodeled_environment_instruction',**row));v.emu_stop()
        def read(v,access,a,size,value,_):
            if BASE<=a<a+size<=BASE+len(n.image):
                if a-BASE>=0x215C000:image_reads.append(dict(rva=f'{a-BASE:08X}',bytes=size,instruction_rva=at(v)))
                return
            if stack<=a<a+size<=stack+0x100000:
                if any(p not in stack_written for p in range(a,a+size)):
                    unwritten_stack.append(dict(address=hex(a),bytes=size,instruction_rva=at(v)))
                    unavailable.append(dict(kind='unwritten_stack_input',**unwritten_stack[-1]));v.emu_stop()
                return
            if 0x7FFE0014<=a<a+size<=0x7FFE0020:
                environment.append(dict(address=hex(a),bytes=size,instruction_rva=at(v)));return
            unavailable.append(dict(kind='memory_input',address=hex(a),bytes=size,instruction_rva=at(v)))
            v.emu_stop()
        def write(v,access,a,size,value,_):
            if stack<=a<a+size<=stack+0x100000:
                stack_written.update(range(a,a+size));return
            row=dict(address=hex(a),bytes=size,value=value,instruction_rva=at(v))
            if BASE<=a<a+size<=BASE+len(n.image):
                writes.append(dict(rva=f'{a-BASE:08X}',before=bytes(v.mem_read(a,size)).hex(),**row))
                if len(writes)>512:
                    unavailable.append(dict(kind='image_write_bound'));v.emu_stop()
            else:
                unavailable.append(dict(kind='unknown_write',**row));v.emu_stop()
        def bad(v,access,a,size,value,_):
            row=dict(access=access,address=hex(a),bytes=size,instruction_rva=at(v))
            invalid.append(row)
            if not unavailable:unavailable.append(dict(kind='unmapped_input_or_code',**row))
            return False
        u.hook_add(uc.UC_HOOK_CODE,code);u.hook_add(uc.UC_HOOK_MEM_READ,read)
        u.hook_add(uc.UC_HOOK_MEM_WRITE,write);u.hook_add(uc.UC_HOOK_MEM_INVALID,bad)
        error=None
        try:u.emu_start(BASE+entry,stop,count=20000)
        except uc.UcError as e:error=str(e)
        if u.reg_read(x.UC_X86_REG_RIP)==stop and not terminal:
            terminal.append('returned_without_unavailable_read')
        folder=out/f'poison_{poison:02X}';folder.mkdir()
        path=folder/'trace.json';path.write_text(json.dumps(trace,indent=2)+'\n',encoding='utf8')
        changed=[]
        for page in sorted({int(w['rva'],16)&~4095 for w in writes}):
            data=bytes(u.mem_read(BASE+page,4096));dest=folder/f'image_page_{page:08X}.bin';dest.write_bytes(data)
            changed.append(dict(rva=f'{page:08X}',result=ref(dest),original_sha256=hashlib.sha256(n.image[page:page+4096]).hexdigest()))
        # Save a diagnostic original-code window at the real stop, without assigning a function boundary.
        rip=u.reg_read(x.UC_X86_REG_RIP);window=None
        if BASE<=rip<BASE+len(n.image):
            raw=bytes(u.mem_read(rip,min(512,BASE+len(n.image)-rip)))
            dest=folder/'stop_window.bin';dest.write_bytes(raw)
            asm=folder/'stop_window.asm';asm.write_text('; Diagnostic bytes from original runtime trace stop. Not a full function.\n'+'\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in n.md.disasm(raw,rip))+'\n',encoding='utf8')
            window=dict(start_rva=f'{rip-BASE:08X}',raw=ref(dest),asm=ref(asm),whole_function=False)
        runs.append(dict(poison=f'{poison:02X}',instruction_count=len(trace),trace=ref(path),
            final_RIP=hex(rip),final_registers={k:hex(u.reg_read(getattr(x,'UC_X86_REG_'+k))) for k in names},
            unavailable=unavailable,invalid=invalid,error=error,terminal=terminal,
            protection_image_writes=writes,changed_pages=changed,stop_diagnostic=window,
            image_data_reads=image_reads,unwritten_stack_reads=unwritten_stack,shared_time_reads=environment))
    signatures=[]
    for run in runs:
        traces=json.loads(_project_path(Path(run['trace']['path'])).read_text('utf8'))
        signatures.append([(t['rva'],t['raw_hex']) for t in traces])
    snapshot=out/'probe_tool_snapshot.py';snapshot.write_bytes(_project_path(Path(__file__)).read_bytes())
    report=dict(status='original_entry_bounded_trace',tool=ref(__file__),frozen_generator=ref(snapshot),
        inputs=[ref(_project_path(ROOT/p)) for p in (IMAGE,*PINS)],entry_rva=f'{entry:08X}',
        entry_original_raw16_hex=n.image[entry:entry+16].hex(),ABI_unmapped_sentinels={k:hex(v) for k,v in registers.items()},
        runs=runs,stack_poison_control_paths_equal=signatures[0]==signatures[1],
        boundaries=dict(original_entry_executed_in_emulator=True,no_entry_jump_bypass=True,
            no_callee_or_API_return_stub=True,no_actor_manager_or_sourcecache_supplied=True,
            no_protection_patch_to_disk=True,host_game_or_DLL_execution=False,
            SystemTime_is_frozen_audit_host_environment_not_game_clock=True,
            gameplay_side_effect_or_release_semantics_verified=False,MOD_changed=False))
    dest=out/'protected_prefix_contract.json';dest.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    need(ref(_project_path(ROOT/IMAGE))['sha256']==IMAGE_SHA,'Image changed on disk')
    print(json.dumps(dict(report=ref(dest),entry=report['entry_rva'],equal=report['stack_poison_control_paths_equal'],
        runs=[dict(instructions=r['instruction_count'],stop=r['final_RIP'],missing=r['unavailable'],writes=len(r['protection_image_writes'])) for r in runs])))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--entry',type=lambda x:int(x,16),required=True)
    p.add_argument('--out',type=Path,required=True);args=p.parse_args();run(args.entry,args.out.resolve())
