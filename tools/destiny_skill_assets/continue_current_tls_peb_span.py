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
import os
import hashlib
import json
from pathlib import Path
import struct
import time
from datetime import datetime, timezone

_REPOSITORY = _project_path(Path(__file__)).resolve().parents[2]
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


def capture_audit_peb_span(offset=0xbc, count=4):
    """Copy exactly one observed 4-byte span from this Python process, never game memory."""
    if sys.platform != 'win32' or ctypes.sizeof(ctypes.c_void_p) != 8:
        raise ValueError('Audit span requires the current Windows x64 process')
    class BasicInformation(ctypes.Structure):
        _fields_=[('ExitStatus',ctypes.c_long),('PebBaseAddress',ctypes.c_void_p),
            ('AffinityMask',ctypes.c_size_t),('BasePriority',ctypes.c_long),
            ('UniqueProcessId',ctypes.c_size_t),('InheritedFromUniqueProcessId',ctypes.c_size_t)]
    if ctypes.sizeof(BasicInformation)!=48 or BasicInformation.PebBaseAddress.offset!=8:
        raise ValueError('Documented PROCESS_BASIC_INFORMATION x64 ABI mismatch')
    kernel=ctypes.WinDLL('kernel32',use_last_error=True)
    ntdll=ctypes.WinDLL('ntdll')
    kernel.GetCurrentProcess.restype=ctypes.c_void_p
    query=ntdll.NtQueryInformationProcess
    query.argtypes=[ctypes.c_void_p,ctypes.c_ulong,ctypes.c_void_p,ctypes.c_ulong,ctypes.POINTER(ctypes.c_ulong)]
    query.restype=ctypes.c_long
    read=kernel.ReadProcessMemory
    read.argtypes=[ctypes.c_void_p,ctypes.c_void_p,ctypes.c_void_p,ctypes.c_size_t,ctypes.POINTER(ctypes.c_size_t)]
    read.restype=ctypes.c_int
    handle=kernel.GetCurrentProcess();info=BasicInformation();returned=ctypes.c_ulong()
    status=query(handle,0,ctypes.byref(info),ctypes.sizeof(info),ctypes.byref(returned))
    if status!=0 or returned.value!=48 or info.UniqueProcessId!=os.getpid() or not info.PebBaseAddress:
        raise ValueError('NtQueryInformationProcess did not verify current audit Python PEB')
    if (offset,count) not in ((0xbc,4),(2,1)):raise ValueError('Only exact already-observed spans admitted')
    captured_before=datetime.now(timezone.utc).isoformat()
    data=ctypes.create_string_buffer(count);done=ctypes.c_size_t()
    address=info.PebBaseAddress+offset
    if not read(handle,address,data,count,ctypes.byref(done)) or done.value!=count:
        raise ctypes.WinError(ctypes.get_last_error())
    raw=data.raw
    metadata={'source':'exact read-only PEB span of the current audit Python process',
        'process_id':os.getpid(),'python_executable':str(_project_path(Path(sys.executable)).resolve()),
        'python_executable_sha256':hashlib.sha256(_project_path(Path(sys.executable)).read_bytes()).hexdigest(),
        'pointer_bits':64,'windows_version':str(sys.getwindowsversion()),
        'ntquery_status':status,'basic_information_return_bytes':returned.value,
        'host_peb_address':hex(info.PebBaseAddress),'host_span_address':hex(address),
        'offset':hex(offset),'bytes':count,'raw_hex_le':raw.hex(),'sha256':hashlib.sha256(raw).hexdigest(),
        'capture_started_utc':captured_before,'capture_completed_utc':datetime.now(timezone.utc).isoformat(),
        'original_game_snapshot':False,'whole_peb_copied':False,'internal_pointer_fields_copied':False,
        'field_semantics_verified':False,'host_peb_writes':False,
        'synthetic_span_writes':'only original emulated writes within exactly the copied 4-byte span',
        'documentation':[
          'https://learn.microsoft.com/en-us/windows/win32/api/winternl/nf-winternl-ntqueryinformationprocess',
          'https://learn.microsoft.com/en-us/windows/win32/api/processthreadsapi/nf-processthreadsapi-getcurrentprocess',
          'https://learn.microsoft.com/en-us/windows/win32/api/memoryapi/nf-memoryapi-readprocessmemory',
          'https://learn.microsoft.com/en-us/windows/win32/api/winternl/ns-winternl-peb']}
    return raw,metadata


def capture_audit_shared_byte(offset=0x2d4,count=1):
    """The original current instruction names this exact byte; no field-name inference."""
    kernel=ctypes.WinDLL('kernel32',use_last_error=True)
    kernel.GetCurrentProcess.restype=ctypes.c_void_p
    read=kernel.ReadProcessMemory
    read.argtypes=[ctypes.c_void_p,ctypes.c_void_p,ctypes.c_void_p,ctypes.c_size_t,ctypes.POINTER(ctypes.c_size_t)]
    read.restype=ctypes.c_int
    if (offset,count) not in ((0x2d4,1),(8,12)):raise ValueError('Only observed current shared spans admitted')
    data=ctypes.create_string_buffer(count);done=ctypes.c_size_t()
    if not read(kernel.GetCurrentProcess(),0x7ffe0000+offset,data,count,ctypes.byref(done)) or done.value!=count:
        raise ctypes.WinError(ctypes.get_last_error())
    raw=data.raw
    return raw,{'source':'exact read-only shared-page byte from current audit Python process',
        'process_id':os.getpid(),'python_executable':str(_project_path(Path(sys.executable)).resolve()),
        'address':hex(0x7ffe0000+offset),'bytes':count,'raw_hex':raw.hex(),'sha256':hashlib.sha256(raw).hexdigest(),
        'original_game_snapshot':False,'field_semantics_verified':False,'whole_page_copied':False,
        'capture_completed_utc':datetime.now(timezone.utc).isoformat(),
        'access_source':'current original observed shared page address and documented field span',
        'documentation':['https://learn.microsoft.com/en-us/windows/win32/api/memoryapi/nf-memoryapi-readprocessmemory',
          'https://learn.microsoft.com/en-us/windows-hardware/drivers/ddi/ntddk/ns-ntddk-kuser_shared_data']}


def capture_audit_ntdll(module_name="ntdll.dll", synthetic_handle=0x4fe000000):
    kernel=ctypes.WinDLL('kernel32',use_last_error=True)
    kernel.GetModuleHandleW.argtypes=[ctypes.c_wchar_p];kernel.GetModuleHandleW.restype=ctypes.c_void_p
    module=kernel.GetModuleHandleW(module_name)
    if not module:raise ctypes.WinError(ctypes.get_last_error())
    kernel.GetModuleFileNameW.argtypes=[ctypes.c_void_p,ctypes.c_wchar_p,ctypes.c_ulong];kernel.GetModuleFileNameW.restype=ctypes.c_ulong
    name=ctypes.create_unicode_buffer(32768)
    count=kernel.GetModuleFileNameW(module,name,len(name))
    if not 0<count<len(name):raise ValueError('Audit ntdll module path unavailable')
    path=_project_path(Path(name.value))
    if path.name.lower()!=module_name.lower():raise ValueError('Audit OS module identity differs')
    return {'source':'read-only module presence in current audit Python; no game modules loaded',
        'process_id':os.getpid(),'path':str(path),'sha256':hashlib.sha256(path.read_bytes()).hexdigest(),
        'capture_completed_utc':datetime.now(timezone.utc).isoformat(),
        'synthetic_handle':hex(synthetic_handle),'module_name':module_name,'host_module_address_not_transplanted':True,'original_game_snapshot':False,
        'documentation':['https://learn.microsoft.com/en-us/windows/win32/api/libloaderapi/nf-libloaderapi-getmodulehandlea',
          'https://learn.microsoft.com/en-us/windows/win32/api/libloaderapi/nf-libloaderapi-getmodulefilenamew',
          'https://learn.microsoft.com/en-us/windows/win32/api/libloaderapi/nf-libloaderapi-getprocaddress']}


def capture_audit_slist_initializer():
    kernel=ctypes.WinDLL('kernel32')
    initialize=kernel.InitializeSListHead
    initialize.argtypes=[ctypes.c_void_p];initialize.restype=None
    outputs=[];addresses=[]
    for poison in (0x55,0xaa):
        buffer=ctypes.create_string_buffer(bytes([poison])*80)
        address=(ctypes.addressof(buffer)+31)&~15
        before=bytes(buffer.raw)
        initialize(address)
        after=bytes(buffer.raw)
        offset=address-ctypes.addressof(buffer)
        if before[:offset]!=after[:offset] or before[offset+16:]!=after[offset+16:]:
            raise ValueError('OS SLIST initializer wrote outside bounded 16B destination')
        outputs.append(after[offset:offset+16]);addresses.append(hex(address))
    if outputs[0]!=outputs[1]:raise ValueError('OS SLIST initializer output depends on poison/host buffer identity')
    return outputs[0],{'source':'documented Windows InitializeSListHead on two owned aligned audit buffers',
        'bytes':16,'alignment':16,'poisons':['55','AA'],'output_hex':outputs[0].hex(),
        'output_sha256':hashlib.sha256(outputs[0]).hexdigest(),'audit_buffer_addresses':addresses,
        'outside_destination_guards_unchanged':True,'two_outputs_match':True,
        'original_game_snapshot':False,'host_game_function_executed':False,'return_type':'void; no result fabricated',
        'capture_completed_utc':datetime.now(timezone.utc).isoformat(),
        'documentation':'https://learn.microsoft.com/en-us/windows/win32/api/interlockedapi/nf-interlockedapi-initializeslisthead'}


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
    ap.add_argument('--ldr-notification-registration',action='store_true',help='Documented original LdrRegister/UnregisterDllNotification registration only; no fabricated DLL events')
    ap.add_argument('--audit-os-export-images',action='store_true',help='Exact audit-loaded ntDLL/kernel32 headers+exports only; synthetic separated bases; all code/non-export reads stop')
    ap.add_argument('--audit-interrupt-time',action='store_true',help='Exact coherent audit shared InterruptTime12B snapshot; documented 100ns OS clock, not game phase clock')
    ap.add_argument('--audit-slist-head',action='store_true',help='Capture documented OS initializer on two guarded owned audit buffers; exact16B only, later direct opaque access stops')
    ap.add_argument('--single-thread-shared-srw',action='store_true',help='Extend single-thread SRW abstract ownership to shared acquisitions; no recursion or opaque access')
    ap.add_argument('--audit-ntdll-handle',action='store_true',help='Read-only audit process ntdll presence as opaque module identity; unmodeled export requests stop')
    ap.add_argument('--bounded-private-heap',action='store_true',help='Bounded documented private HeapCreate/Alloc/Free model; uninitialized byte reads stop')
    ap.add_argument('--heap-corruption-policy',action='store_true',help='Model only documented HeapSetInformation(NULL,1,NULL,0) enabling policy in offline context')
    ap.add_argument('--audit-shared-2d4',action='store_true',help='Read only audit Python shared page+2D4 1B; opaque exact input for observed instruction')
    ap.add_argument('--audit-peb-debug-byte',action='store_true',help='Read only audit Python documented PEB BeingDebugged byte; require consistency with explicit debugger context')
    ap.add_argument('--audit-peb-bc-span',action='store_true',help='Copy only audit Python PEB+BC 4B into an isolated mutable offline span; not a game snapshot')
    ap.add_argument('--single-thread-srw',action='store_true',help='Abstract uncontended exclusive SRW ownership; direct opaque-state access stops')
    ap.add_argument('--debugger-state',choices=['absent','present'],help='Explicit offline process-context fixture for documented IsDebuggerPresent; not observed game state')
    ap.add_argument('--no-block-trace',action='store_true',help='Keep API/memory/syscall guards; omit Python trace per basic block')
    ap.add_argument('--verified-sha512',action='store_true',help='Only the independently verified current bootstrap helper')
    args=ap.parse_args()
    if not 1<=args.seconds<=40 or not 1<=args.limit<=100_000_000:
        raise ValueError('Probe must be bounded')
    if args.ldr_notification_registration and not args.audit_os_export_images:raise ValueError('Original resolved export requires actual OS PE export snapshots')
    if args.audit_os_export_images and not args.audit_ntdll_handle:raise ValueError('OS export snapshots require audited module identity')
    if args.audit_interrupt_time and not args.system_time_snapshot:raise ValueError('Guarded shared page required')
    if args.audit_slist_head and not args.bounded_private_heap:raise ValueError('SLIST output requires tracked exact private allocation')
    if args.single_thread_shared_srw and not args.single_thread_srw:raise ValueError('Shared ownership extension requires original guarded SRW model')
    if args.audit_shared_2d4 and not args.system_time_snapshot:raise ValueError('Guarded shared page required')
    if args.audit_peb_debug_byte and (not args.teb_minimal or not args.debugger_state):raise ValueError('Audit debug byte requires guarded context and explicit debugger-state')
    if args.audit_peb_bc_span and not args.teb_minimal:raise ValueError('Audit PEB span needs guarded TEB/PEB context')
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
    if args.audit_peb_bc_span:report['supported_api']+=['PEB+BC exact 4B audit-process snapshot (isolated original RMW allowed)']
    if args.audit_peb_debug_byte:report['supported_api']+=['PEB+2 BeingDebugged exact audit-process snapshot (matches explicit debugger context)']
    if args.audit_shared_2d4:report['supported_api']+=['Shared page+2D4 exact 1B audit-process snapshot (opaque source span)']
    if args.heap_corruption_policy:report['supported_api']+=['HeapSetInformation (only NULL,1,NULL,0 offline corruption termination policy)']
    if args.bounded_private_heap:report['supported_api']+=['Private HeapCreate/HeapAlloc/HeapFree (bounded initialized-byte guarded offline model)']
    if args.audit_ntdll_handle:report['supported_api']+=['GetModuleHandleA ntdll (audit presence, opaque offline identity); GetProcAddress unknown export stops']
    if args.audit_ntdll_handle:report['supported_api']+=['GetModuleHandleA kernel32 (audit presence, opaque offline identity)']
    if args.single_thread_shared_srw:report['supported_api']+=['Shared SRW ownership (single offline thread; opaque bytes not emulated)']
    if args.audit_slist_head:report['supported_api']+=['InitializeSListHead (exact observed OS initializer output, opaque direct access guarded)']
    if args.audit_interrupt_time:report['supported_api']+=['InterruptTime (exact coherent12B frozen audit-process shared snapshot)']
    if args.audit_os_export_images:report['supported_api']+=['Audit OS PE headers and export directories (exact read-only snapshots; no OS code execution)']
    if args.ldr_notification_registration:report['supported_api']+=['Ldr DLL notification registration (documented offline registry; no generated DLL events)']
    report['host_os_api_library_loading']=True
    report['host_dll_loading_scope']='existing flag excludes game DLL loading; documented Windows OS API calls occur in audit Python'
    report['parent_probe_path']='tools/destiny_skill_assets/latest/continue_current_tls_bootstrap.py'
    report['parent_probe_sha256']='2320a7503a6370ed2b1a46acff7f4d76ac7dc85eb250f93ab1ce928b1230ee90'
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
            optional=('IsDebuggerPresent','KUSER_SHARED_DATA.SystemTime','TEB self and PEB pointers','Exclusive SRW ownership','PEB+BC exact 4B audit-process snapshot','PEB+2 BeingDebugged exact audit-process snapshot','Shared page+2D4 exact 1B audit-process snapshot','HeapSetInformation','Private HeapCreate/HeapAlloc/HeapFree','GetModuleHandleA ntdll','GetModuleHandleA kernel32','Shared SRW ownership','InitializeSListHead','InterruptTime','Audit OS PE headers and export directories','Ldr DLL notification registration')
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
    interrupt_time_input=None
    if args.audit_interrupt_time:
        if (args.resume or args.seed_checkpoint) and checkpoint.get('interrupt_time_input'):
            interrupt_time_input=checkpoint['interrupt_time_input'];interrupt_time_raw=(seed/'interrupt-time.bin').read_bytes()
            if hashlib.sha256(interrupt_time_raw).hexdigest()!=interrupt_time_input['sha256']:raise ValueError('InterruptTime snapshot SHA differs')
        else:
            for attempt in range(128):
                interrupt_time_raw,interrupt_time_input=capture_audit_shared_byte(8,12)
                low,high1,high2=struct.unpack('<III',interrupt_time_raw)
                if high1==high2:break
            else:raise ValueError('Coherent InterruptTime snapshot unavailable')
            interrupt_time_input.update(field='KUSER_SHARED_DATA.InterruptTime',field_semantics_verified=True,
                high_words_agree=True,units='100ns as documented for this OS clock only',
                game_phase_clock_relationship_verified=False,same_instant_as_earlier_SystemTime_capture=False)
        if len(interrupt_time_raw)!=12:raise ValueError('InterruptTime snapshot size differs')
        (args.output/'interrupt-time.bin').write_bytes(interrupt_time_raw)
        report['interrupt_time_input']=interrupt_time_input;report['interrupt_time_reads']=[]
    slist_input=None
    if args.audit_slist_head:
        slist_raw,slist_input=capture_audit_slist_initializer()
        (args.output/'slist-empty.bin').write_bytes(slist_raw)
        report['slist_initializer_input']=slist_input
    kernel32_input=None
    ntdll_input=None
    if args.audit_ntdll_handle:
        observed_ntdll=capture_audit_ntdll()
        if (args.resume or args.seed_checkpoint) and checkpoint.get('ntdll_input'):
            ntdll_input=checkpoint['ntdll_input']
            if observed_ntdll['sha256']!=ntdll_input['sha256']:raise ValueError('Audit ntdll OS library differs from seed')
        else:ntdll_input=observed_ntdll
        report['ntdll_input']=ntdll_input
        report['ntdll_rechecked_current_audit']=observed_ntdll
        observed_kernel32=capture_audit_ntdll('kernel32.dll',0x4fd000000)
        kernel32_input=checkpoint.get('kernel32_input') if args.resume or args.seed_checkpoint else None
        if kernel32_input and observed_kernel32['sha256']!=kernel32_input['sha256']:raise ValueError('Audit kernel32 differs from seed')
        kernel32_input=kernel32_input or observed_kernel32
        report['kernel32_input']=kernel32_input
        report['kernel32_rechecked_current_audit']=observed_kernel32
    shared_byte_input=None
    if args.audit_shared_2d4:
        if (args.resume or args.seed_checkpoint) and checkpoint.get('shared_byte_input'):
            shared_byte_input=checkpoint['shared_byte_input'];shared_byte_raw=(seed/'shared-2d4.bin').read_bytes()
            if hashlib.sha256(shared_byte_raw).hexdigest()!=shared_byte_input['sha256']:raise ValueError('Shared byte snapshot SHA differs')
        else:shared_byte_raw,shared_byte_input=capture_audit_shared_byte()
        if len(shared_byte_raw)!=1:raise ValueError('Shared byte snapshot size differs')
        (args.output/'shared-2d4.bin').write_bytes(shared_byte_raw)
        report['shared_byte_input']=shared_byte_input;report['shared_byte_reads']=[]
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
        u.mem_map(0x7ffe0000,4096);u.mem_write(0x7ffe0014,time_raw)
        if args.audit_shared_2d4:u.mem_write(0x7ffe02d4,shared_byte_raw)
        if args.audit_interrupt_time:u.mem_write(0x7ffe0008,interrupt_time_raw)
        u.mem_protect(0x7ffe0000,4096,UC_PROT_READ)
        (args.output/'system-time.bin').write_bytes(time_raw)
        report['system_time_input']=system_time_input
        report['system_time_reads']=[]
        def os_read(machine,access,address,length,value,_):
            if args.audit_interrupt_time and 0x7ffe0008<=address and address+length<=0x7ffe0014:
                if len(report['interrupt_time_reads'])<128:report['interrupt_time_reads'].append({'address':hex(address),'bytes':length,'instruction':hex(machine.reg_read(xr.UC_X86_REG_RIP))})
                return
            if args.audit_shared_2d4 and address==0x7ffe02d4 and length==1:
                if len(report['shared_byte_reads'])<128:report['shared_byte_reads'].append({'address':hex(address),'bytes':length,'instruction':hex(machine.reg_read(xr.UC_X86_REG_RIP))})
                return
            if not 0x7ffe0014<=address or address+length>0x7ffe0020:
                report['stop']='unsupported KUSER_SHARED_DATA field'
                report['unknown_shared_access']={'address':hex(address),'bytes':length,'instruction':hex(machine.reg_read(xr.UC_X86_REG_RIP))}
                machine.emu_stop();return
            if len(report['system_time_reads'])<128:
                report['system_time_reads'].append({'address':hex(address),'bytes':length,'instruction':hex(machine.reg_read(xr.UC_X86_REG_RIP))})
        u.hook_add(UC_HOOK_MEM_READ,os_read,begin=0x7ffe0000,end=0x7ffe0fff)
    peb_debug_input=None
    if args.audit_peb_debug_byte:
        if (args.resume or args.seed_checkpoint) and checkpoint.get('peb_debug_input'):
            peb_debug_input=checkpoint['peb_debug_input']
            peb_debug_raw=(seed/'peb-debug.bin').read_bytes()
            if hashlib.sha256(peb_debug_raw).hexdigest()!=peb_debug_input['sha256']:raise ValueError('PEB debug byte SHA differs')
        else:
            peb_debug_raw,peb_debug_input=capture_audit_peb_span(2,1)
            peb_debug_input['field_semantics_verified']=True
            peb_debug_input['field']='BeingDebugged; current Microsoft x64 public PEB layout byte2'
            peb_debug_input['synthetic_span_writes']='forbidden'
        if len(peb_debug_raw)!=1 or int.from_bytes(peb_debug_raw,'little')!=(1 if args.debugger_state=='present' else 0):
            raise ValueError('Actual audit BeingDebugged byte differs from declared offline debugger context')
        (args.output/'peb-debug.bin').write_bytes(peb_debug_raw)
        report['peb_debug_input']=peb_debug_input
    peb_span_input=None
    if args.audit_peb_bc_span:
        if (args.resume or args.seed_checkpoint) and checkpoint.get('peb_span_input'):
            peb_span_input=checkpoint['peb_span_input']
            peb_initial_raw=(seed/'peb-bc-initial.bin').read_bytes()
            peb_current_raw=(seed/'peb-bc-current.bin').read_bytes()
            if hashlib.sha256(peb_initial_raw).hexdigest()!=peb_span_input['sha256'] or hashlib.sha256(peb_current_raw).hexdigest()!=checkpoint['peb_span_current_sha256']:
                raise ValueError('PEB span checkpoint SHA differs')
        else:
            peb_initial_raw,peb_span_input=capture_audit_peb_span()
            peb_current_raw=peb_initial_raw
        if len(peb_initial_raw)!=4 or len(peb_current_raw)!=4:raise ValueError('PEB span size differs')
        (args.output/'peb-bc-initial.bin').write_bytes(peb_initial_raw)
        report['peb_span_input']=peb_span_input
        report['peb_span_reads']=[];report['peb_span_writes']=[]
    if args.teb_minimal:
        teb,peb=0x7fd00000,0x7fc00000
        u.mem_map(teb,4096);u.mem_map(peb,4096)
        u.mem_write(teb+0x30,struct.pack('<Q',teb));u.mem_write(teb+0x60,struct.pack('<Q',peb))
        u.mem_protect(teb,4096,UC_PROT_READ)
        if args.audit_peb_bc_span:u.mem_write(peb+0xbc,peb_current_raw)
        else:u.mem_protect(peb,4096,UC_PROT_READ)
        if args.audit_peb_debug_byte:u.mem_write(peb+2,peb_debug_raw)
        u.reg_write(xr.UC_X86_REG_GS_BASE,teb)
        report['teb_input']={'self':hex(teb),'peb':hex(peb),'observed_game_state':False,
            'known_fields':['TEB+30 NT_TIB.Self','TEB+60 ProcessEnvironmentBlock'],
            'unknown_fields':'stop before consumption, except explicitly captured PEB+BC and PEB+2 spans when enabled',
            'documentation':'https://learn.microsoft.com/en-us/windows/win32/api/winternl/ns-winternl-teb'}
        report['teb_reads']=[]
        def teb_read(machine,access,address,length,value,_):
            if not any(a<=address and address+length<=b for a,b in ((teb+0x30,teb+0x38),(teb+0x60,teb+0x68))+(((peb+0xbc,peb+0xc0),) if args.audit_peb_bc_span else ())+(((peb+2,peb+3),) if args.audit_peb_debug_byte else ())):
                report['stop']='unsupported synthetic TEB/PEB field'
                report['unknown_teb_peb_access']={'address':hex(address),'bytes':length,'instruction':hex(machine.reg_read(xr.UC_X86_REG_RIP))}
                machine.emu_stop();return
            if args.audit_peb_bc_span and peb+0xbc<=address and address+length<=peb+0xc0:
                if len(report['peb_span_reads'])<128:report['peb_span_reads'].append({'address':hex(address),'bytes':length,'instruction':hex(machine.reg_read(xr.UC_X86_REG_RIP))})
            if len(report['teb_reads'])<128:
                report['teb_reads'].append({'address':hex(address),'bytes':length,'instruction':hex(machine.reg_read(xr.UC_X86_REG_RIP))})
        def peb_write(machine,access,address,length,value,_):
            if not args.audit_peb_bc_span or not peb+0xbc<=address or address+length>peb+0xc0:
                report['stop']='unsupported synthetic PEB write'
                report['unknown_teb_peb_access']={'address':hex(address),'bytes':length,'instruction':hex(machine.reg_read(xr.UC_X86_REG_RIP)),'write':True}
                machine.emu_stop();return
            if len(report['peb_span_writes'])<128:report['peb_span_writes'].append({'address':hex(address),'bytes':length,'instruction':hex(machine.reg_read(xr.UC_X86_REG_RIP)),'value':hex(value)})
        u.hook_add(UC_HOOK_MEM_WRITE,peb_write,begin=peb,end=peb+4095)
        u.hook_add(UC_HOOK_MEM_READ,teb_read,begin=peb,end=peb+4095)
        u.hook_add(UC_HOOK_MEM_READ,teb_read,begin=teb,end=teb+4095)
    report['start_va']=hex(start);recent=deque(maxlen=32);writes={}
    srw_states=checkpoint.get('srw_states',{}) if args.resume or args.seed_checkpoint else {}
    heap_policy=checkpoint.get('heap_policy',False) if args.resume or args.seed_checkpoint else False
    report['heap_policy_model']={'corruption_termination_enabled_initial':heap_policy,'host_heap_api_called':False,'allocations_modeled':False,'documentation':'https://learn.microsoft.com/en-us/windows/win32/api/heapapi/nf-heapapi-heapsetinformation'}
    srw_hooks=set()
    def srw_direct(machine,access,address,length,value,_):
        report['stop']='unsupported direct access to opaque SRW representation';machine.emu_stop()
    def watch_srw(address):
        if address not in srw_hooks:
            u.hook_add(UC_HOOK_MEM_READ,srw_direct,begin=address,end=address+7)
            u.hook_add(UC_HOOK_MEM_WRITE,srw_direct,begin=address,end=address+7)
            srw_hooks.add(address)
    if args.single_thread_srw:
        report['srw_model']={'threads':1,'ownership_modes':['exclusive','shared'] if args.single_thread_shared_srw else ['exclusive'],'recursive_or_unbalanced_use':'stop','opaque_lock_bytes':'not emulated; direct accesses stop',
            'documentation':'https://learn.microsoft.com/en-us/windows/win32/sync/slim-reader-writer--srw--locks'}
        for key in srw_states:watch_srw(int(key))
    heap=None
    if args.bounded_private_heap:
        from current_tls_heap_model import BoundedHeap
        helper_path=_project_path(Path(__file__)).with_name('current_tls_heap_model.py')
        report['bounded_heap_helper_sha256']=hashlib.sha256(helper_path.read_bytes()).hexdigest()
        (args.output/'heap-model-source.py').write_bytes(helper_path.read_bytes())
        heap=BoundedHeap(u,report,seed if args.resume or args.seed_checkpoint else None,checkpoint if args.resume or args.seed_checkpoint else None)
    def block(machine,address,length,_):
        report['executed_blocks']+=1
        recent.append((address,bytes(machine.mem_read(address,min(length,128)))))
    os_exports=None
    if args.audit_os_export_images:
        from current_tls_os_exports import ReadOnlyOSExports
        helper_path=_project_path(Path(__file__)).with_name('current_tls_os_exports.py')
        report['os_exports_helper_sha256']=hashlib.sha256(helper_path.read_bytes()).hexdigest()
        (args.output/'os-exports-model-source.py').write_bytes(helper_path.read_bytes())
        os_exports=ReadOnlyOSExports(u,report,PE,[ntdll_input,kernel32_input],args.output)
    initialized_slists=checkpoint.get('initialized_slists',[]) if args.resume or args.seed_checkpoint else []
    slist_hooked=set()
    def opaque_slist(machine,access,address,length,value,_):
        report['stop']='unsupported direct access to opaque SLIST_HEADER'
        report['opaque_slist_access']={'address':hex(address),'bytes':length,'instruction':hex(machine.reg_read(xr.UC_X86_REG_RIP))}
        machine.emu_stop()
    def watch_slist(address):
        if address not in slist_hooked:
            u.hook_add(UC_HOOK_MEM_READ,opaque_slist,begin=address,end=address+15)
            u.hook_add(UC_HOOK_MEM_WRITE,opaque_slist,begin=address,end=address+15)
            slist_hooked.add(address)
    for slist_address in initialized_slists:watch_slist(slist_address)
    def bounded_cstr(address):
        data=bytearray()
        for offset in range(256):
            at=address+offset
            if not (base<=at<base+size or stack<=at<stack+0x200000):
                item=heap.containing(at,1) if heap is not None else None
                if item is None or not item['initialized'][at-item['address']]:
                    report['stop']='API string outside initialized admitted memory';u.emu_stop();return None
            value=u.mem_read(at,1)[0]
            if not value:return data.decode('ascii')
            data.append(value)
        report['stop']='API string exceeds bounded extent';u.emu_stop();return None
    def api(machine,address,length,_):
        nonlocal heap_policy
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
        elif args.audit_slist_head and label=='InitializeSListHead':
            address=values[0];item=heap.containing(address,16)
            if address%16 or item is None or address+16!=item['address']+item['size'] or address!=item['address']:
                report['stop']='SLIST destination not exact tracked aligned16B allocation';machine.emu_stop();return
            machine.mem_write(address,slist_raw)
            item['initialized'][:16]=b'\1'*16
            if address not in initialized_slists:initialized_slists.append(address)
            watch_slist(address)
            report['api_calls'][-1].update(result_source='documented audit OS initializer exact copied output',return_type='void; no return fabricated',output_bytes=16)
        elif args.audit_ntdll_handle and label=='GetModuleHandleA':
            requested=bounded_cstr(values[0]) if values[0] else None
            report['api_calls'][-1]['requested_module']=requested
            if requested is None or requested.lower() not in ('ntdll','ntdll.dll','kernel32','kernel32.dll'):
                report['stop']='unsupported module handle query';machine.emu_stop();return
            opaque=0x4fe000000 if requested.lower().startswith('ntdll') else 0x4fd000000
            machine.reg_write(xr.UC_X86_REG_RAX,opaque)
            report['api_calls'][-1].update(opaque_offline_handle=hex(opaque),host_module_pointer_transplanted=False)
        elif args.audit_ntdll_handle and label=='GetProcAddress':
            if values[0] not in (0x4fe000000,0x4fd000000) or values[1]<=0xffff:
                report['stop']='unsupported module or ordinal export query';machine.emu_stop();return
            requested=bounded_cstr(values[1])
            if requested is None:return
            kernel=ctypes.WinDLL('kernel32',use_last_error=True)
            kernel.GetModuleHandleW.argtypes=[ctypes.c_wchar_p];kernel.GetModuleHandleW.restype=ctypes.c_void_p
            kernel.GetProcAddress.argtypes=[ctypes.c_void_p,ctypes.c_char_p];kernel.GetProcAddress.restype=ctypes.c_void_p
            module_name='ntdll.dll' if values[0]==0x4fe000000 else 'kernel32.dll'
            exists=bool(kernel.GetProcAddress(kernel.GetModuleHandleW(module_name),requested.encode('ascii')))
            report['api_calls'][-1].update(requested_export=requested,requested_module=module_name,exists_in_audit_os_module=exists,
                host_function_executed=False,host_function_pointer_transplanted=False,
                original_caller_return_va=hex(struct.unpack('<Q',machine.mem_read(machine.reg_read(xr.UC_X86_REG_RSP),8))[0]))
            report['stop']='unmodeled OS export requested: '+module_name+'!'+requested;machine.emu_stop();return
        elif heap is not None and heap.api(label,values):
            report['api_calls'][-1]['result_source']='bounded documented offline private heap; no host heap API'
            report['api_calls'][-1]['result_rax']=hex(machine.reg_read(xr.UC_X86_REG_RAX))
        elif args.heap_corruption_policy and label=='HeapSetInformation':
            if values!=[0,1,0,0]:
                report['stop']='unsupported HeapSetInformation policy or parameters';machine.emu_stop();return
            heap_policy=True
            machine.reg_write(xr.UC_X86_REG_RAX,1)
            report['api_calls'][-1].update(returned_bool=1,result_source='documented successful offline policy transition; no host heap mutation',offline_corruption_termination_enabled=True)
        elif args.single_thread_srw and (label in ('AcquireSRWLockExclusive','ReleaseSRWLockExclusive') or args.single_thread_shared_srw and label in ('AcquireSRWLockShared','ReleaseSRWLockShared')):
            address=values[0];key=str(address)
            if not base<=address<=base+size-8 or address%8:
                report['stop']='SRW outside known aligned image object';machine.emu_stop();return
            if key not in srw_states:
                if bytes(machine.mem_read(address,8))!=bytes(8):
                    report['stop']='SRW initial opaque state not zero initializer';machine.emu_stop();return
                srw_states[key]='unowned';watch_srw(address)
            ownership='shared' if label.endswith('Shared') else 'exclusive'
            expected='unowned' if label.startswith('Acquire') else ownership
            if srw_states[key]!=expected:
                report['stop']='SRW recursive or unbalanced operation';machine.emu_stop();return
            srw_states[key]=ownership if expected=='unowned' else 'unowned'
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
    notification_records=checkpoint.get('notification_records',{}) if args.resume or args.seed_checkpoint else {}
    report['dll_notification_model']={'existing_registrations':dict(notification_records),'calls':[],
        'host_notification_api_called':False,'generated_DLL_load_events':[],
        'future_unmodeled_DLL_load':'stop at unknown import; no notifications silently fabricated',
        'documentation':['https://learn.microsoft.com/en-us/windows/win32/devnotes/ldrregisterdllnotification',
          'https://learn.microsoft.com/en-us/windows/win32/devnotes/ldrunregisterdllnotification']}
    def notification_api(name):
        values=[u.reg_read(r) for r in (xr.UC_X86_REG_RCX,xr.UC_X86_REG_RDX,xr.UC_X86_REG_R8,xr.UC_X86_REG_R9)]
        evidence={'name':name,'args':[hex(x) for x in values],
            'original_return_va':hex(struct.unpack('<Q',u.mem_read(u.reg_read(xr.UC_X86_REG_RSP),8))[0])}
        report['dll_notification_model']['calls'].append(evidence)
        if name=='LdrRegisterDllNotification':
            flags,callback,context,destination=values
            item=heap.containing(destination,8) if heap is not None else None
            if flags!=0 or not base<=callback<base+size or not (stack<=destination<=stack+0x200000-8 or item is not None) or len(notification_records)>=64:
                report['stop']='unsupported DLL notification registration input';u.emu_stop();return
            cookie=0x4fc000000+len(notification_records)*0x100
            if str(cookie) in notification_records:raise ValueError('Offline notification cookie collision')
            notification_records[str(cookie)]={'callback':hex(callback),'context':hex(context)}
            u.mem_write(destination,struct.pack('<Q',cookie))
            if item is not None:
                offset=destination-item['address'];item['initialized'][offset:offset+8]=b'\1'*8
            evidence.update(opaque_cookie=hex(cookie),callback_executed=False,returned_ntstatus='STATUS_SUCCESS (0)')
        else:
            cookie=values[0]
            if str(cookie) not in notification_records:
                report['stop']='unknown offline DLL notification cookie';u.emu_stop();return
            del notification_records[str(cookie)]
            evidence['returned_ntstatus']='STATUS_SUCCESS (0)'
        u.reg_write(xr.UC_X86_REG_RAX,0)
    if args.ldr_notification_registration:
        for name in ('LdrRegisterDllNotification','LdrUnregisterDllNotification'):
            os_exports.install_shim('ntdll.dll',name,notification_api)
    def invalid(machine,access,address,length,value,_):
        report['invalid_access']=dict(access=access,address=hex(address),size=length,instruction=hex(machine.reg_read(xr.UC_X86_REG_RIP)))
        if os_exports is not None:
            module_fault=os_exports.fault(address)
            if module_fault:report['invalid_access']['os_module']=module_fault
        return False
    def write(machine,access,address,length,value,_):
        page=address&~4095;writes[page]=writes.get(page,0)+1
    def syscall(machine,_):report['stop']='system_instruction';machine.emu_stop()
    if not args.no_block_trace:u.hook_add(UC_HOOK_BLOCK,block)
    else:report['executed_blocks']=None
    u.hook_add(UC_HOOK_CODE,api,begin=thunk_base,end=thunk_base+0xffff)
    u.hook_add(UC_HOOK_MEM_INVALID,invalid);u.hook_add(UC_HOOK_MEM_WRITE,write,begin=base,end=base+size-1)
    u.hook_add(UC_HOOK_INSN,syscall,None,1,0,xr.UC_X86_INS_SYSCALL);u.hook_add(UC_HOOK_INSN,syscall,None,1,0,xr.UC_X86_INS_SYSENTER)
    if args.verified_sha512:
        sys.path.insert(0,str(_REPOSITORY/'tools/weapon_pipeline'))
        from verify_divinity_current_bootstrap_sha512 import Compression,ENTRY
        evidence=_project_path(Path('build/divinity-world-cage-20261008/current-native-review/current-bootstrap-sha512-equivalence.json'))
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
    report['heap_policy_model']['corruption_termination_enabled_final']=heap_policy
    report.setdefault('stop','returned_to_sentinel' if u.reg_read(xr.UC_X86_REG_RIP)==sentinel else 'instruction_or_time_limit')
    report['elapsed_seconds']=round(time.monotonic()-begin,3);report['final_rip']=hex(u.reg_read(xr.UC_X86_REG_RIP))
    report['image_write_pages']={hex(p-base):n for p,n in sorted(writes.items())}
    image=bytes(u.mem_read(base,size));saved_stack=bytes(u.mem_read(stack,0x200000))
    image_path=args.output/'synthetic-image.bin';image_path.write_bytes(image);(args.output/'synthetic-stack.bin').write_bytes(saved_stack)
    if args.audit_peb_bc_span:
        peb_current_raw=bytes(u.mem_read(0x7fc000bc,4))
        (args.output/'peb-bc-current.bin').write_bytes(peb_current_raw)
        report['peb_span_current_hex_le']=peb_current_raw.hex()
        report['peb_span_current_sha256']=hashlib.sha256(peb_current_raw).hexdigest()
    bounded_heap_state=heap.save(args.output) if heap is not None else None
    context=u.context_save();checkpoint=dict(executable_sha256=digest,image_sha256=hashlib.sha256(image).hexdigest(),
        stack_sha256=hashlib.sha256(saved_stack).hexdigest(),context_hex=bytes(context).hex(),context_size=context.size,
        context_arch=context.arch,context_mode=context.mode,protections={str(k):list(v) for k,v in protections.items()},supported_api=report['supported_api'],debugger_state=args.debugger_state,tls_callback_index=report['tls_callback_index'],notification_records=notification_records,interrupt_time_input=interrupt_time_input,initialized_slists=initialized_slists,kernel32_input=kernel32_input,ntdll_input=ntdll_input,bounded_heap=bounded_heap_state,heap_policy=heap_policy,shared_byte_input=shared_byte_input,system_time_input=system_time_input,srw_states=srw_states,peb_debug_input=peb_debug_input,peb_span_input=peb_span_input,peb_span_current_sha256=hashlib.sha256(peb_current_raw).hexdigest() if args.audit_peb_bc_span else None)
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
