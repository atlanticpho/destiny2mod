"""Verify current native magazine full/insert/ready clocks and owned row bytes."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import json
import struct
import hashlib
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64
from unicorn.x86_const import (UC_X86_REG_RBX, UC_X86_REG_RSP, UC_X86_REG_RAX,
    UC_X86_REG_RDI, UC_X86_REG_RCX, UC_X86_REG_RDX, UC_X86_REG_R9, UC_X86_REG_R10)
from divinity_current_native_index import BASE, CurrentNativeIndex
from source_motion import read, write, component_body, array, u32
from source_reload_completion import compile_completion


def original_gate(native, feed, ready, previous, now):
    """Run the actual post-time-reader native predicate, without host hooks."""
    uc=Uc(UC_ARCH_X86,UC_MODE_64)
    uc.mem_map(BASE+0x70b000,0x1000)
    uc.mem_write(BASE+0x70b000,native.image[0x70b000:0x70c000])
    obj,stack,stop=0x100000,0x200000,0x300000
    for at in (obj,stack,stop):uc.mem_map(at,0x1000)
    for offset,value in ((0x198,feed),(0x1a8,ready),(0x1b0,previous)):
        uc.mem_write(obj+offset,struct.pack('<q',value))
    sp=stack+0x800
    uc.mem_write(sp+0x28,struct.pack('<Q',stop))
    uc.mem_write(sp+0x30,struct.pack('<q',now))
    uc.reg_write(UC_X86_REG_RBX,obj);uc.reg_write(UC_X86_REG_RSP,sp)
    uc.emu_start(BASE+0x70b4f3,stop,count=60)
    blocked=bool(uc.reg_read(UC_X86_REG_RAX)&0xff)
    expected=any(v>=0 and (now<0 or now<v) for v in (feed,ready,previous))
    assert blocked==expected
    return dict(feed=feed,ready=ready,previous=previous,now=now,blocked=blocked)


def original_content_selection(native,root,contract):
    """Execute the original search and getter with relocated resource pointers.

    Handle-pool lookup is a port; no search, index, fallback or row arithmetic
    instruction is replaced. Unrelated cache invalidation calls are excluded.
    """
    raw=(_project_path(root/'source/raw'/f"{contract['component']}.bin")).read_bytes()
    body,schema=component_body(raw);assert schema==0x80802cf4
    offsets=array(raw,body+0x318,0x2a8)
    groups=[int(contract['content_group'],16),u32(raw,offsets[0]+0x10)]
    results=[]
    for group in groups:
        uc=Uc(UC_ARCH_X86,UC_MODE_64);uc.mem_map(BASE+0x950000,0x2000)
        uc.mem_write(BASE+0x950000,native.image[0x950000:0x952000])
        obj,param,stack,data,stop=0x100000,0x200000,0x300000,0x400000,0x500000
        for at in (obj,param,stack,stop):uc.mem_map(at,0x1000)
        uc.mem_map(data,(len(raw)+0xfff)&~0xfff);uc.mem_write(data,raw)
        uc.mem_write(obj+0xac,struct.pack('<i',-2));uc.mem_write(param,struct.pack('<I',group))
        uc.reg_write(UC_X86_REG_RSP,stack+0x800);uc.reg_write(UC_X86_REG_RBX,obj)
        uc.emu_start(BASE+0x950963,BASE+0x950968,count=1) # original index=-1
        uc.reg_write(UC_X86_REG_RCX,0);uc.reg_write(UC_X86_REG_RDX,param);uc.reg_write(UC_X86_REG_R10,data+body)
        uc.emu_start(BASE+0x9509af,BASE+0x950a01,count=400)
        index=uc.reg_read(UC_X86_REG_RDI)&0xffffffff
        index=index if index<0x80000000 else index-0x100000000
        expected=next((i for i,off in enumerate(offsets) if u32(raw,off+0x10)==group),-1)
        assert index==expected
        uc.emu_start(BASE+0x950a0c,BASE+0x950a12,count=1) # original cached-index write
        uc.reg_write(UC_X86_REG_R9,obj);uc.reg_write(UC_X86_REG_RDX,data+body)
        uc.mem_write(stack+0x800,struct.pack('<Q',stop))
        uc.emu_start(BASE+0x95116e,stop,count=40)
        selected=uc.reg_read(UC_X86_REG_RAX)-data
        assert selected==(body+0x70 if index<0 else offsets[index])
        results.append(dict(component=contract['component'],group=f'{group:08X}',index=index,selected_row=selected,
            selection='native_embedded_default' if index<0 else 'matching_content_group_row'))
    return results


def audit(repo=_project_path(Path('.')),out=_project_path(Path('build/reload-feed-next-20261009'))):
    native=CurrentNativeIndex();checks=[]
    for at,mnemonic,operands in (
        (0x17cdfc1,'call','0x1406d2bf0'),(0x17cdfc8,'je','0x1417ce08f'),
        (0x17ce11b,'call','0x1417d1f60'),
        (0x17d219a,'call','0x1402340f0'),(0x17d21e2,'call','0x1400b37a0'),
        (0x70b30f,'mov','edx, 2'),(0x70b314,'call','0x14070cb50'),
        (0x70ce6b,'lea','rcx, [rsi + 0x150]'),(0x70ce76,'lea','rcx, [rsi + 0x118]'),
        (0x70ce7d,'call','0x140845f10'),(0x70cea6,'call','0x14094f740'),
        (0x70cf0a,'call','0x14094ea10'),
        (0x94ea23,'movss','xmm6, dword ptr [rax + 0x1c0]'),
        (0x70cf80,'mulss','xmm11, xmm8'),(0x70cfc6,'mov','qword ptr [rsi + 0x198], rax'),
        (0x70cf85,'mov','qword ptr [rsi + 0x1a0], rax'),
        (0x70d17a,'mov','qword ptr [rsi + 0x1a8], rax'),
        (0x70b4f3,'mov','rcx, qword ptr [rbx + 0x1b0]'),
        (0x70b510,'mov','rcx, qword ptr [rbx + 0x1a8]'),
        (0x70b528,'mov','rcx, qword ptr [rbx + 0x198]'),
        (0x70be6a,'mov','rcx, qword ptr [rsi + 0x1a8]'),
        (0x70be71,'mov','rax, qword ptr [rsi + 0x1b0]'),
        (0x70bea1,'cmp','rcx, rax'),(0x70bea4,'cmova','rax, rcx'),
        (0x70bea8,'mov','qword ptr [rsi + 0x1b0], rax'),
        (0xb37a8,'divss','xmm2, xmm1'),(0xb37b0,'movss','dword ptr [rcx + 0x1c], xmm2'),
        (0x950963,'mov','edi, 0xffffffff'),(0x9509e6,'cmp','dword ptr [rdx], eax'),
        (0x950a0c,'mov','dword ptr [rbx + 0xac], edi'),
        (0x95116e,'movsxd','rax, dword ptr [r9 + 0xac]'),(0x951177,'js','0x1409511a5'),
        (0x9511a5,'lea','rax, [rdx + 0x70]'),
    ):
        i=next(native.md.disasm(native.image[at:at+15],BASE+at))
        assert (i.mnemonic,i.op_str)==(mnemonic,operands),(hex(at),i.mnemonic,i.op_str)
        checks.append(dict(rva=f'{at:08X}',instruction=mnemonic+' '+operands,bytes=native.image[at:at+i.size].hex()))
    # Assert the readiness getter reads the independently owned field.
    parts=native.dump(0x94f740,out/'0094F740.asm')
    ins=[i for a,b,_ in parts for i in native.md.disasm(native.image[a:b],BASE+a)]
    assert any(i.mnemonic=='movss' and i.op_str=='xmm6, dword ptr [rax + 0x1c8]' for i in ins)
    for at in (0x17d1f60,0x17cdd50,0x70cb50,0x70b4e0,0x17f1310):
        native.dump(at,out/f'{at:08X}-native-verified.asm')
    cases=[original_gate(native,24,43,p,t) for p in (-1,30,50) for t in (0,23,24,42,43,49,50,68)]
    installed=read(out/'installation.json');owned=[];selection_cases=[]
    for row in installed['weapons']:
        if not row['installed']:continue
        root=_project_path(Path(row['source_root']));item=read(_project_path(root/'api_inventory.json'))
        decoded=compile_completion(root,item)
        assert decoded==row['completion']
        if decoded['selection']=='native_embedded_default':
            selection_cases.extend(original_content_selection(native,root,decoded))
        path=_project_path(repo/'src/main/resources/data/destiny2_gunpack/data/guns'/f"{row['gun']}.json")
        data=read(path);assert data['source_reload_timing']['completion']==decoded
        assert read(_project_path(repo/'src/main/resources/assets/destiny2_gunpack/data/guns'/path.name))['source_reload_timing']==data['source_reload_timing']
        full=round(data['reload']['feed']['empty']*20)
        import math
        feed=math.ceil(full*decoded['feed_fraction']-1e-8)
        ready=math.ceil(full*max(decoded['feed_fraction'],decoded['ready_fraction'])-1e-8)
        assert 0<feed<=ready<=full
        owned.append(dict(gun=row['gun'],inventory_hash=item['hash'],component=decoded['component'],
                          sha256=decoded['sha256'],row_offset=decoded['row_offset'],
                          full_ticks=full,feed_ticks=feed,ready_ticks=ready))
    assert len(owned)==45 and any(x['index']==-1 for x in selection_cases)
    result=dict(status='PASS',schema=1,image=dict(path=str(native.path),sha256=native.sha256),
        native_instruction_checks=checks,original_gate_execution=cases,original_content_selection=selection_cases,weapons=owned,
        boundary='Actual current mode2, field getters, deadlines and gate bytes. MC uses this native blocking predicate as its fire-readiness adapter; no full game/AI emulation.',
        correction='Old tests treated full D as feed and D/raw-clip as playback rate; neither proved native insertion/readiness.')
    write(out/'native-completion-proof.json',result)
    print(json.dumps(dict(status=result['status'],instructions=len(checks),native_gate_cases=len(cases),weapons=len(owned))))
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--repo',type=Path,default=_project_path(Path('.')));p.add_argument('--output',type=Path,default=_project_path(Path('build/reload-feed-next-20261009')))
    a=p.parse_args();audit(a.repo,a.output)
