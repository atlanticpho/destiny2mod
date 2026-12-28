"""Bounded offline bootstrap of the exact locally installed current PE.

No game process is launched and no native game/DLL code runs on the host.
Only PE instructions execute in Unicorn. Unknown imports/memory/syscalls stop.
OS memory APIs describe this synthetic image only; they are never passthrough.
No old executable function addresses or old particle/type ABI are used.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import deque
import ctypes
import hashlib
import json
from pathlib import Path
import struct
import time

import capstone
from unicorn import Uc, UcError, UC_ARCH_X86, UC_MODE_64, UC_HOOK_BLOCK, UC_HOOK_CODE, UC_HOOK_MEM_INVALID, UC_HOOK_MEM_WRITE, UC_HOOK_INSN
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
    ap.add_argument('--no-block-trace',action='store_true',help='Keep API/memory/syscall guards; omit Python trace per basic block')
    ap.add_argument('--verified-sha512',action='store_true',help='Only the independently verified current bootstrap helper')
    args=ap.parse_args()
    if not 1<=args.seconds<=40 or not 1<=args.limit<=100_000_000:
        raise ValueError('Probe must be bounded')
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
        supported_api=[],api_calls=[],executed_blocks=0,instruction_limit=args.limit,seconds_limit=args.seconds)
    if args.memory_api:report['supported_api']+=['VirtualQuery (synthetic PE sections)','VirtualProtect (virtual CPU only)']
    if args.system_info:report['supported_api']+=['GetSystemInfo (read-only actual host facts)']
    if args.resume:
        from unicorn.unicorn_py3.unicorn import UcContext
        checkpoint=json.loads((args.output/'checkpoint.json').read_text())
        image=(args.output/'synthetic-image.bin').read_bytes();saved_stack=(args.output/'synthetic-stack.bin').read_bytes()
        if checkpoint['executable_sha256']!=digest or checkpoint['supported_api']!=report['supported_api']:
            raise ValueError('Checkpoint identity/model differs')
        if hashlib.sha256(image).hexdigest()!=checkpoint['image_sha256'] or hashlib.sha256(saved_stack).hexdigest()!=checkpoint['stack_sha256']:
            raise ValueError('Checkpoint SHA differs')
        context=UcContext.__new__(UcContext)
        context.__setstate__((bytes.fromhex(checkpoint['context_hex']),checkpoint['context_size'],checkpoint['context_arch'],checkpoint['context_mode']))
        u.mem_write(base,image);u.mem_write(stack,saved_stack);u.context_restore(context);start=u.reg_read(xr.UC_X86_REG_RIP)
        protections={int(k):tuple(v) for k,v in checkpoint['protections'].items()}
        report['resumed_image_sha256']=checkpoint['image_sha256']
    report['start_va']=hex(start);recent=deque(maxlen=32);writes={}
    def block(machine,address,length,_):
        report['executed_blocks']+=1
        recent.append((address,bytes(machine.mem_read(address,min(length,128)))))
    def api(machine,address,length,_):
        name=imports[address];values=[machine.reg_read(r) for r in (xr.UC_X86_REG_RCX,xr.UC_X86_REG_RDX,xr.UC_X86_REG_R8,xr.UC_X86_REG_R9)]
        report['api_calls'].append(dict(name=name,args=[hex(v) for v in values]));label=name.split('!')[-1]
        if args.system_info and label=='GetSystemInfo':
            info=ctypes.create_string_buffer(48);ctypes.windll.kernel32.GetSystemInfo(ctypes.byref(info));machine.mem_write(values[0],info.raw)
            report['system_info_hex']=info.raw.hex()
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
    report.setdefault('stop','returned_to_sentinel' if u.reg_read(xr.UC_X86_REG_RIP)==sentinel else 'instruction_or_time_limit')
    report['elapsed_seconds']=round(time.monotonic()-begin,3);report['final_rip']=hex(u.reg_read(xr.UC_X86_REG_RIP))
    report['image_write_pages']={hex(p-base):n for p,n in sorted(writes.items())}
    image=bytes(u.mem_read(base,size));saved_stack=bytes(u.mem_read(stack,0x200000))
    image_path=args.output/'synthetic-image.bin';image_path.write_bytes(image);(args.output/'synthetic-stack.bin').write_bytes(saved_stack)
    context=u.context_save();checkpoint=dict(executable_sha256=digest,image_sha256=hashlib.sha256(image).hexdigest(),
        stack_sha256=hashlib.sha256(saved_stack).hexdigest(),context_hex=bytes(context).hex(),context_size=context.size,
        context_arch=context.arch,context_mode=context.mode,protections={str(k):list(v) for k,v in protections.items()},supported_api=report['supported_api'])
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
