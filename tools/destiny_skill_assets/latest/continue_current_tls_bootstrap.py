"""Bounded offline bootstrap of the exact locally installed current PE.

No game process is launched and no native game/DLL code runs on the host.
Only PE instructions execute in Unicorn. Unknown imports/memory/syscalls stop.
The optional debugger BOOL is an explicit documented offline-context fixture.
This derived probe preserves old checkpoint files and refuses fresh overwrites.
OS memory APIs describe this synthetic image only; they are never passthrough.
No old executable function addresses or old particle/type ABI are used.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import sys
sys.dont_write_bytecode = True
from collections import deque
import ctypes
import hashlib
import json
from pathlib import Path
import struct
import time
from datetime import datetime, timezone

_REPOSITORY = _project_path(Path(__file__)).resolve().parents[3]
sys.path.insert(0, str(_project_path(_REPOSITORY / 'build/weapon-tools/python')))

import capstone
from unicorn import Uc, UcError, UC_ARCH_X86, UC_MODE_64, UC_HOOK_BLOCK, UC_HOOK_CODE, UC_HOOK_MEM_INVALID, UC_HOOK_MEM_READ, UC_HOOK_MEM_WRITE, UC_HOOK_INSN, UC_PROT_READ
import unicorn.x86_const as xr


class PE:
    def __init__(self, raw):
        self.raw=raw
        pe=self.u32(0x3c)
        if raw[:2]!=b'MZ' or raw[pe:pe+4]!=b'PE\0\0':
            raise ValueError('Not a PE')
        self.optional=pe+24
        if self.u16(self.optional)!=0x20b or self.u16(pe+4)!=0x8664:
            raise ValueError('Only PE32+ x64 accepted')
        self.base=self.u64(self.optional+24)
        self.size=(self.u32(self.optional+56)+4095)&~4095
        self.entry=self.u32(self.optional+16)
        self.sections=[]
        at=self.optional+self.u16(pe+20)
        for i in range(self.u16(pe+6)):
            h=at+i*40
            virtual_size,rva,size,offset=struct.unpack_from('<4I',raw,h+8)
            self.sections.append(dict(name=raw[h:h+8].rstrip(b'\0').decode(),
                rva=rva,virtual_size=virtual_size,size=size,offset=offset,flags=self.u32(h+36)))
        self.image=bytearray(self.size)
        headers=self.u32(self.optional+60)
        self.image[:headers]=raw[:headers]
        for s in self.sections:
            self.image[s['rva']:s['rva']+s['size']]=raw[s['offset']:s['offset']+s['size']]

    def u16(self,at):return struct.unpack_from('<H',self.raw,at)[0]
    def u32(self,at):return struct.unpack_from('<I',self.raw,at)[0]
    def u64(self,at):return struct.unpack_from('<Q',self.raw,at)[0]
    def directory(self,index):return struct.unpack_from('<II',self.raw,self.optional+112+index*8)
    def mapped(self,fmt,at):return struct.unpack_from('<'+fmt,self.image,at)
    def string(self,at):return bytes(self.image[at:self.image.index(0,at)]).decode('ascii')

    def imports(self):
        rva,size=self.directory(1)
        result=[]
        if not rva:return result
        for at in range(rva,rva+size,20):
            original,stamp,forwarder,name,first=self.mapped('5I',at)
            if not any((original,stamp,forwarder,name,first)):break
            dll=self.string(name)
            for index in range(65536):
                value=self.mapped('Q',(original or first)+index*8)[0]
                if not value:break
                label=str(value&0xffff) if value>>63 else self.string(value+2)
                result.append((self.base+first+index*8,dll+'!'+label))
            else:raise ValueError('Unterminated import table')
        return result

    def tls(self):
        rva,size=self.directory(9)
        if not rva or size<40:return []
        pointer=self.mapped('Q',rva+24)[0]-self.base
        result=[]
        for index in range(128):
            value=self.mapped('Q',pointer+index*8)[0]
            if not value:return result
            result.append(value)
        raise ValueError('Unterminated TLS callback table')


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--exe',type=Path,default=_project_path(Path('E:/SteamLibrary/steamapps/common/Destiny 2/destiny2.exe')))
    ap.add_argument('--output',type=Path,default=_project_path(Path('build/divinity-world-cage-20261008/current-native-review/bootstrap')))
    ap.add_argument('--entry',choices=['tls','main'],default='tls')
    ap.add_argument('--limit',type=int,default=2_000_000)
    ap.add_argument('--seconds',type=int,default=20)
    ap.add_argument('--memory-api',action='store_true')
    ap.add_argument('--system-info',action='store_true')
    ap.add_argument('--resume',action='store_true')
    ap.add_argument('--seed-checkpoint',type=Path,help='Read an existing frozen checkpoint without modifying it; writes a fresh output directory')
    ap.add_argument('--next-tls-callback',action='store_true',help='After a verified callback return, call the next actual TLS array entry in a fresh ABI stack')
    ap.add_argument('--system-time-snapshot',action='store_true',help='Model only the 12-byte KUSER_SHARED_DATA.SystemTime from a frozen read-only host snapshot')
    ap.add_argument('--teb-minimal',action='store_true',help='Model TEB self/PEB pointers only; every other TEB/PEB field stops')
    ap.add_argument('--single-thread-srw',action='store_true',help='Abstract uncontended exclusive SRW ownership; direct opaque-state access stops')
    ap.add_argument('--debugger-state',choices=['absent','present'],help='Explicit offline process-context fixture for documented IsDebuggerPresent; not observed game state')
    ap.add_argument('--no-block-trace',action='store_true',help='Keep API/memory/syscall guards; omit Python trace per basic block')
    ap.add_argument('--verified-sha512',action='store_true',help='Only the independently verified current bootstrap helper')
    ap.add_argument('--sha512-evidence',type=Path,help='Verified helper receipt in the active managed research directory')
    args=ap.parse_args()
    if not 1<=args.seconds<=40 or not 1<=args.limit<=100_000_000:
        raise ValueError('Probe must be bounded')
    if args.seed_checkpoint and args.resume:raise ValueError('Choose seed or resume')
    if args.seed_checkpoint and args.entry!='tls':raise ValueError('Seed checkpoint is a TLS continuation')
    if args.next_tls_callback and (not args.seed_checkpoint or args.entry!='tls'):raise ValueError('Next callback needs a frozen returned TLS seed')
    if not args.resume and args.output.exists():raise ValueError('Refuse existing output; use --resume only for this model')
    raw=args.exe.read_bytes();digest=hashlib.sha256(raw).hexdigest()
    if digest!='cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3':
        raise ValueError('Current executable identity differs; re-audit the version first')
    pe=PE(raw);base,size=pe.base,pe.size
    args.output.mkdir(parents=True,exist_ok=True)
    u=Uc(UC_ARCH_X86,UC_MODE_64);u.mem_map(base,size);u.mem_write(base,bytes(pe.image))
    stack=0x70000000;u.mem_map(stack,0x200000);rsp=stack+0x100000-8
    sentinel=0x7ff00000;u.mem_map(sentinel,4096);u.mem_write(rsp,struct.pack('<Q',sentinel))
    thunk_base=0x7fe00000;u.mem_map(thunk_base,0x10000);imports={}
    for i,(address,name) in enumerate(pe.imports()):
        thunk=thunk_base+i*16
        if thunk>=thunk_base+0x10000:raise ValueError('Import thunk extent')
        imports[thunk]=name;u.mem_write(address,struct.pack('<Q',thunk));u.mem_write(thunk,b'\xc3')
    callbacks=pe.tls()
    if args.entry=='tls' and not callbacks:raise ValueError('Current PE has no TLS callback')
    start=callbacks[0] if args.entry=='tls' else base+pe.entry
    for reg,value in [(xr.UC_X86_REG_RSP,rsp),(xr.UC_X86_REG_RCX,base),(xr.UC_X86_REG_RDX,1),(xr.UC_X86_REG_R8,0)]:
        u.reg_write(reg,value)
    protections={base:(base+4096,2)}
    for s in pe.sections:
        flags=s['flags'];prot=((0x40 if flags&0x80000000 else 0x20) if flags&0x20000000 else (4 if flags&0x80000000 else 2))
        lo=base+s['rva'];protections[lo]=(lo+((max(s['virtual_size'],s['size'])+4095)&~4095),prot)
    report=dict(executable=str(args.exe),executable_sha256=digest,mode=args.entry,tls_callbacks=[hex(a) for a in callbacks],
        host_game_execution=False,host_dll_loading=False,network_access=False,old_native_abi_used=False,
        supported_api=[],api_calls=[],executed_blocks=0,instruction_limit=args.limit,seconds_limit=args.seconds,tls_callback_index=0 if args.entry=='tls' else None)
    if args.memory_api:report['supported_api']+=['VirtualQuery (synthetic PE sections)','VirtualProtect (virtual CPU only)']
    if args.system_info:report['supported_api']+=['GetSystemInfo (read-only actual host facts)']
    if args.debugger_state:
        report['supported_api']+=['IsDebuggerPresent (explicit offline debugger-state fixture)']
        report['synthetic_environment_inputs']={'debugger_state':args.debugger_state,'observed_game_state':False,'documentation':'https://learn.microsoft.com/en-us/windows/win32/api/debugapi/nf-debugapi-isdebuggerpresent'}
    if args.system_time_snapshot:
        report['supported_api']+=['KUSER_SHARED_DATA.SystemTime (frozen read-only actual host snapshot)']
    if args.teb_minimal:
        report['supported_api']+=['TEB self and PEB pointers (explicit synthetic loader context only)']
    if args.single_thread_srw:
        report['supported_api']+=['Exclusive SRW ownership (single offline thread; opaque bytes not emulated)']
    (args.output/'probe-source.py').write_bytes(_project_path(Path(__file__)).read_bytes())
    report['probe_tool_sha256']=hashlib.sha256(_project_path(Path(__file__)).read_bytes()).hexdigest()
    report['derived_probe_sha256']='355cf416fb9e3c5233f3ef65956857619f6c695eadf2aea4a9e1c63502e45307'
    if args.resume or args.seed_checkpoint:
        from unicorn.unicorn_py3.unicorn import UcContext
        seed=args.seed_checkpoint if args.seed_checkpoint else args.output
        cp_path=seed/'checkpoint.json';checkpoint=json.loads(cp_path.read_text())
        image_path=seed/'synthetic-image.bin';stack_path=seed/'synthetic-stack.bin'
        image=image_path.read_bytes();saved_stack=stack_path.read_bytes()
        report['input_checkpoint']={'path':str(cp_path.resolve()),'sha256':hashlib.sha256(cp_path.read_bytes()).hexdigest(),'supported_api':checkpoint['supported_api'],'image_path':str(image_path.resolve()),'stack_path':str(stack_path.resolve())}
        if checkpoint['executable_sha256']!=digest:raise ValueError('Checkpoint executable identity differs')
        if args.resume and (checkpoint['supported_api']!=report['supported_api'] or checkpoint.get('debugger_state')!=args.debugger_state):raise ValueError('Resume model differs')
        if args.seed_checkpoint:
            optional=('IsDebuggerPresent','KUSER_SHARED_DATA.SystemTime','TEB self and PEB pointers','Exclusive SRW ownership')
            allowed_old=[x for x in report['supported_api'] if not x.startswith(optional)]
            if any(x not in report['supported_api'] for x in checkpoint['supported_api']) or any(x not in checkpoint['supported_api'] for x in allowed_old):raise ValueError('Seed has a different OS model')
            if checkpoint.get('debugger_state') not in (None,args.debugger_state):raise ValueError('Seed debugger context differs; use the original pre-query seed for branches')
            report['explicit_model_extension_from_seed']=checkpoint['supported_api']!=report['supported_api']
        if hashlib.sha256(image).hexdigest()!=checkpoint['image_sha256'] or hashlib.sha256(saved_stack).hexdigest()!=checkpoint['stack_sha256']:
            raise ValueError('Checkpoint SHA differs')
        context=UcContext.__new__(UcContext)
        context.__setstate__((bytes.fromhex(checkpoint['context_hex']),checkpoint['context_size'],checkpoint['context_arch'],checkpoint['context_mode']))
        u.mem_write(base,image);u.mem_write(stack,saved_stack);u.context_restore(context);start=u.reg_read(xr.UC_X86_REG_RIP)
        protections={int(k):tuple(v) for k,v in checkpoint['protections'].items()}
        report['resumed_image_sha256']=checkpoint['image_sha256']
        report['tls_callback_index']=checkpoint.get('tls_callback_index',0)
        if args.next_tls_callback:
            seed_report_path=seed/'probe.json'
            seed_report=json.loads(seed_report_path.read_text())
            if (seed_report.get('mode')!='tls' or seed_report.get('stop')!='returned_to_sentinel' or
                seed_report.get('final_rip')!=hex(sentinel) or start!=sentinel or
                seed_report.get('synthetic_image_sha256')!=checkpoint['image_sha256']):
                raise ValueError('Previous callback did not verifiably return')
            tls_rva,tls_size=pe.directory(9)
            table=struct.unpack_from('<Q',image,tls_rva+24)[0]
            current_callbacks=[]
            for index in range(128):
                at=table-base+index*8
                if not 0<=at<=len(image)-8:raise ValueError('Current TLS table outside image')
                callback=struct.unpack_from('<Q',image,at)[0]
                if not callback:break
                if not base<=callback<base+size:raise ValueError('Current TLS callback outside image')
                current_callbacks.append(callback)
            else:raise ValueError('Current TLS callback table unterminated')
            index=report['tls_callback_index']+1
            if index>=len(current_callbacks):raise ValueError('No next TLS callback')
            start=current_callbacks[index]
            u.mem_write(stack,bytes(0x200000));u.mem_write(rsp,struct.pack('<Q',sentinel))
            for reg,value in [(xr.UC_X86_REG_RSP,rsp),(xr.UC_X86_REG_RCX,base),(xr.UC_X86_REG_RDX,1),(xr.UC_X86_REG_R8,0),(xr.UC_X86_REG_RIP,start)]:
                u.reg_write(reg,value)
            report['tls_callback_index']=index
            report['tls_callbacks']=[hex(a) for a in current_callbacks]
            report['next_callback_input']={'previous_probe_path':str(seed_report_path.resolve()),
                'previous_probe_sha256':hashlib.sha256(seed_report_path.read_bytes()).hexdigest(),
                'previous_callback_index':index-1,'reason':1,'reserved':0,
                'stack':'fresh synthetic ABI stack; other saved context retained',
                'documentation':'https://learn.microsoft.com/en-us/windows/win32/debug/pe-format#tls-callback-functions'}
    system_time_input=None
    if args.system_time_snapshot:
        if (args.resume or args.seed_checkpoint) and checkpoint.get('system_time_input'):
            system_time_input=checkpoint['system_time_input']
            time_raw=(seed/'system-time.bin').read_bytes()
            if hashlib.sha256(time_raw).hexdigest()!=system_time_input['sha256']:raise ValueError('OS time input SHA differs')
        else:
            captured_before=datetime.now(timezone.utc).isoformat()
            for attempt in range(128):
                time_raw=ctypes.string_at(0x7ffe0014,12)
                low,high1,high2=struct.unpack('<III',time_raw)
                if high1==high2:break
            else:raise ValueError('No coherent host SystemTime read')
            system_time_input={'address':'0x7ffe0014','bytes':12,'sha256':hashlib.sha256(time_raw).hexdigest(),
                'capture_started_utc':captured_before,'capture_completed_utc':datetime.now(timezone.utc).isoformat(),
                'source':'read-only current audit Python process Windows shared SystemTime; frozen input',
                'original_game_snapshot':False,'high_words_agree':True,'live_counter_model':False,
                'documentation':'https://learn.microsoft.com/en-us/windows-hardware/drivers/ddi/ntddk/ns-ntddk-kuser_shared_data'}
        if len(time_raw)!=12:raise ValueError('OS SystemTime input size')
        u.mem_map(0x7ffe0000,4096);u.mem_write(0x7ffe0014,time_raw);u.mem_protect(0x7ffe0000,4096,UC_PROT_READ)
        (args.output/'system-time.bin').write_bytes(time_raw)
        report['system_time_input']=system_time_input
        report['system_time_reads']=[]
        def os_read(machine,access,address,length,value,_):
            if not 0x7ffe0014<=address or address+length>0x7ffe0020:
                report['stop']='unsupported KUSER_SHARED_DATA field';machine.emu_stop();return
            if len(report['system_time_reads'])<128:
                report['system_time_reads'].append({'address':hex(address),'bytes':length,'instruction':hex(machine.reg_read(xr.UC_X86_REG_RIP))})
        u.hook_add(UC_HOOK_MEM_READ,os_read,begin=0x7ffe0000,end=0x7ffe0fff)
    if args.teb_minimal:
        teb,peb=0x7fd00000,0x7fc00000
        u.mem_map(teb,4096);u.mem_map(peb,4096)
        u.mem_write(teb+0x30,struct.pack('<Q',teb));u.mem_write(teb+0x60,struct.pack('<Q',peb))
        u.mem_protect(teb,4096,UC_PROT_READ);u.mem_protect(peb,4096,UC_PROT_READ)
        u.reg_write(xr.UC_X86_REG_GS_BASE,teb)
        report['teb_input']={'self':hex(teb),'peb':hex(peb),'observed_game_state':False,
            'known_fields':['TEB+30 NT_TIB.Self','TEB+60 ProcessEnvironmentBlock'],
            'unknown_fields':'stop before consumption, including every PEB field',
            'documentation':'https://learn.microsoft.com/en-us/windows/win32/api/winternl/ns-winternl-teb'}
        report['teb_reads']=[]
        def teb_read(machine,access,address,length,value,_):
            if not any(a<=address and address+length<=b for a,b in ((teb+0x30,teb+0x38),(teb+0x60,teb+0x68))):
                report['stop']='unsupported synthetic TEB/PEB field'
                report['unknown_teb_peb_access']={'address':hex(address),'bytes':length,'instruction':hex(machine.reg_read(xr.UC_X86_REG_RIP))}
                machine.emu_stop();return
            if len(report['teb_reads'])<128:
                report['teb_reads'].append({'address':hex(address),'bytes':length,'instruction':hex(machine.reg_read(xr.UC_X86_REG_RIP))})
        u.hook_add(UC_HOOK_MEM_READ,teb_read,begin=peb,end=peb+4095)
        u.hook_add(UC_HOOK_MEM_READ,teb_read,begin=teb,end=teb+4095)
    report['start_va']=hex(start);recent=deque(maxlen=32);writes={}
    srw_states=checkpoint.get('srw_states',{}) if args.resume or args.seed_checkpoint else {}
    srw_hooks=set()
    def srw_direct(machine,access,address,length,value,_):
        report['stop']='unsupported direct access to opaque SRW representation';machine.emu_stop()
    def watch_srw(address):
        if address not in srw_hooks:
            u.hook_add(UC_HOOK_MEM_READ,srw_direct,begin=address,end=address+7)
            u.hook_add(UC_HOOK_MEM_WRITE,srw_direct,begin=address,end=address+7)
            srw_hooks.add(address)
    if args.single_thread_srw:
        report['srw_model']={'threads':1,'recursive_or_unbalanced_use':'stop','opaque_lock_bytes':'not emulated; direct accesses stop',
            'documentation':'https://learn.microsoft.com/en-us/windows/win32/sync/slim-reader-writer--srw--locks'}
        for key in srw_states:watch_srw(int(key))
    def block(machine,address,length,_):
        report['executed_blocks']+=1
        recent.append((address,bytes(machine.mem_read(address,min(length,128)))))
    def api(machine,address,length,_):
        name=imports[address];values=[machine.reg_read(r) for r in (xr.UC_X86_REG_RCX,xr.UC_X86_REG_RDX,xr.UC_X86_REG_R8,xr.UC_X86_REG_R9)]
        report['api_calls'].append(dict(name=name,args=[hex(v) for v in values]));label=name.split('!')[-1]
        if args.system_info and label=='GetSystemInfo':
            info=ctypes.create_string_buffer(48);ctypes.windll.kernel32.GetSystemInfo(ctypes.byref(info));machine.mem_write(values[0],info.raw)
            report['system_info_hex']=info.raw.hex()
        elif args.debugger_state and label=='IsDebuggerPresent':
            # Documented BOOL result, solely for the declared offline context.
            value=1 if args.debugger_state=='present' else 0
            machine.reg_write(xr.UC_X86_REG_RAX,value)
            report['api_calls'][-1]['returned_bool']=value
            report['api_calls'][-1]['result_source']='explicit offline process-context fixture; no game state inference'
        elif args.single_thread_srw and label in ('AcquireSRWLockExclusive','ReleaseSRWLockExclusive'):
            address=values[0];key=str(address)
            if not base<=address<=base+size-8 or address%8:
                report['stop']='SRW outside known aligned image object';machine.emu_stop();return
            if key not in srw_states:
                if bytes(machine.mem_read(address,8))!=bytes(8):
                    report['stop']='SRW initial opaque state not zero initializer';machine.emu_stop();return
                srw_states[key]='unowned';watch_srw(address)
            expected='unowned' if label.startswith('Acquire') else 'exclusive'
            if srw_states[key]!=expected:
                report['stop']='SRW recursive or unbalanced operation';machine.emu_stop();return
            srw_states[key]='exclusive' if expected=='unowned' else 'unowned'
            report['api_calls'][-1]['abstract_ownership_after']=srw_states[key]
            report['api_calls'][-1]['return_type']='void; no return value fabricated'
        elif args.memory_api and label in ('VirtualQuery','VirtualProtect'):
            address=values[0];region=next(((lo,hi,p) for lo,(hi,p) in protections.items() if lo<=address<hi),None)
            if region is None:
                report['stop']='memory API outside known synthetic sections';machine.emu_stop();return
            lo,hi,prot=region
            if label=='VirtualQuery':
                if values[2]<48:report['stop']='small VirtualQuery buffer';machine.emu_stop();return
                machine.mem_write(values[1],struct.pack('<QQIIQIIII',lo,base,0x80,0,hi-lo,0x1000,prot,0x1000000,0));machine.reg_write(xr.UC_X86_REG_RAX,48)
            else:
                length,new_prot,old=values[1:]
                if address+length>base+size:report['stop']='VirtualProtect outside synthetic image';machine.emu_stop();return
                machine.mem_write(old,struct.pack('<I',prot));begin,end=address&~4095,(address+length+4095)&~4095
                for rlo,(rhi,rprot) in list(protections.items()):
                    if rhi<=begin or rlo>=end:continue
                    del protections[rlo]
                    if rlo<begin:protections[rlo]=(begin,rprot)
                    if rhi>end:protections[end]=(rhi,rprot)
                protections[begin]=(end,new_prot);machine.reg_write(xr.UC_X86_REG_RAX,1)
        else:
            report['stop']='unsupported_import: '+name;machine.emu_stop()
    def invalid(machine,access,address,length,value,_):
        report['invalid_access']=dict(access=access,address=hex(address),size=length,instruction=hex(machine.reg_read(xr.UC_X86_REG_RIP)));return False
    def write(machine,access,address,length,value,_):
        page=address&~4095;writes[page]=writes.get(page,0)+1
    def syscall(machine,_):report['stop']='system_instruction';machine.emu_stop()
    if not args.no_block_trace:u.hook_add(UC_HOOK_BLOCK,block)
    else:report['executed_blocks']=None
    u.hook_add(UC_HOOK_CODE,api,begin=thunk_base,end=thunk_base+0xffff)
    u.hook_add(UC_HOOK_MEM_INVALID,invalid);u.hook_add(UC_HOOK_MEM_WRITE,write,begin=base,end=base+size-1)
    u.hook_add(UC_HOOK_INSN,syscall,None,1,0,xr.UC_X86_INS_SYSCALL);u.hook_add(UC_HOOK_INSN,syscall,None,1,0,xr.UC_X86_INS_SYSENTER)
    if args.verified_sha512:
        sys.path.insert(0,str(_project_path(Path(__file__)).resolve().parents[2]/'weapon_pipeline'))
        from verify_divinity_current_bootstrap_sha512 import Compression,ENTRY
        evidence=args.sha512_evidence or _project_path(Path('build/divinity-world-cage-20261008/current-native-review/current-bootstrap-sha512-equivalence.json'))
        proof=json.loads(evidence.read_text())
        if (proof['executable_sha256']!=digest or proof['vector_count']<32 or
            not proof['all_context_bytes_match'] or not proof['no_writes_outside_context_and_synthetic_stack'] or
            proof['current_helper_rva']!=hex(ENTRY) or
            proof['helper_prefix_sha256']!=hashlib.sha256(bytes(pe.image[ENTRY:ENTRY+0x60])).hexdigest()):
            raise ValueError('Current bootstrap helper equivalence is not verified')
        compress=Compression();report['sha512_accelerated_blocks']=0
        report['sha512_current_helper_rva']=hex(ENTRY);report['sha512_equivalence_receipt_sha256']=hashlib.sha256(evidence.read_bytes()).hexdigest()
        def compression(machine,address,length,_):
            context=machine.reg_read(xr.UC_X86_REG_RCX);block_at=machine.reg_read(xr.UC_X86_REG_RDX)
            state=bytes(machine.mem_read(context+8,64));data=bytes(machine.mem_read(block_at,128))
            machine.mem_write(context+8,compress(state,data));machine.reg_write(xr.UC_X86_REG_RAX,0)
            sp=machine.reg_read(xr.UC_X86_REG_RSP);ret=struct.unpack('<Q',machine.mem_read(sp,8))[0]
            machine.reg_write(xr.UC_X86_REG_RSP,sp+8);machine.reg_write(xr.UC_X86_REG_RIP,ret)
            report['sha512_accelerated_blocks']+=1
        u.hook_add(UC_HOOK_CODE,compression,begin=base+ENTRY,end=base+ENTRY)
    begin=time.monotonic()
    try:u.emu_start(start,sentinel,count=args.limit,timeout=args.seconds*1_000_000)
    except UcError as error:report['stop']=str(error)
    report.setdefault('stop','returned_to_sentinel' if u.reg_read(xr.UC_X86_REG_RIP)==sentinel else 'instruction_or_time_limit')
    report['elapsed_seconds']=round(time.monotonic()-begin,3);report['final_rip']=hex(u.reg_read(xr.UC_X86_REG_RIP))
    report['image_write_pages']={hex(p-base):n for p,n in sorted(writes.items())}
    image=bytes(u.mem_read(base,size));saved_stack=bytes(u.mem_read(stack,0x200000))
    image_path=args.output/'synthetic-image.bin';image_path.write_bytes(image);(args.output/'synthetic-stack.bin').write_bytes(saved_stack)
    context=u.context_save();checkpoint=dict(executable_sha256=digest,image_sha256=hashlib.sha256(image).hexdigest(),
        stack_sha256=hashlib.sha256(saved_stack).hexdigest(),context_hex=bytes(context).hex(),context_size=context.size,
        context_arch=context.arch,context_mode=context.mode,protections={str(k):list(v) for k,v in protections.items()},supported_api=report['supported_api'],debugger_state=args.debugger_state,tls_callback_index=report['tls_callback_index'],system_time_input=system_time_input,srw_states=srw_states)
    (args.output/'checkpoint.json').write_text(json.dumps(checkpoint),encoding='utf8')
    report['synthetic_image_sha256']=checkpoint['image_sha256'];report['synthetic_image_is_not_a_native_executable']=True
    md=capstone.Cs(capstone.CS_ARCH_X86,capstone.CS_MODE_64)
    report['recent_blocks']=[dict(va=hex(a),bytes=b.hex(),assembly='; '.join(m+' '+op for _,_,m,op in md.disasm_lite(b,a))) for a,b in recent]
    (args.output/'probe.json').write_text(json.dumps(report,indent=2),encoding='utf8')
    with (args.output/'slice-history.jsonl').open('a',encoding='utf8') as journal:
        journal.write(json.dumps({k:report[k] for k in ('start_va','final_rip','stop','elapsed_seconds',
            'synthetic_image_sha256','resumed_image_sha256','sha512_accelerated_blocks') if k in report})+'\n')
    print(json.dumps({k:v for k,v in report.items() if k not in ('image_write_pages','recent_blocks')},indent=2))
    print('write_pages',len(writes),'write_operations',sum(writes.values()))


if __name__=='__main__':main()
