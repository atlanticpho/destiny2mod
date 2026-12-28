"""Run current Wwise table setup and converter against raw owned RTPC points.

Only allocation/free and memcpy are host services. The unchanged current
table setup, coefficient builder, interval selection and scaling all execute.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import struct
import hashlib
from pathlib import Path
import numpy as np
import unicorn as uc
from unicorn import x86_const as x
from check_bow_current_object_vm import ObjectOracle
from divinity_current_native_index import CurrentNativeIndex, BASE
from audit_sequence_rtpc import inspect


def bits(v): return struct.unpack('<I', struct.pack('<f',v))[0]


def run(root, out):
    root=_project_path(Path(root)); out=_project_path(Path(out)); out.mkdir(parents=True,exist_ok=True)
    index=CurrentNativeIndex(); oracle=ObjectOracle(index); u=oracle.u
    table=oracle.heap; source=table+0x100; data=table+0x2000; cursor=table+0x5000; result=cursor+16
    stack=oracle.stack+0xf008
    def return_host(machine, value=None):
        if value is not None: machine.reg_write(x.UC_X86_REG_RAX,value)
        rsp=machine.reg_read(x.UC_X86_REG_RSP)
        machine.reg_write(x.UC_X86_REG_RIP,struct.unpack('<Q',machine.mem_read(rsp,8))[0])
        machine.reg_write(x.UC_X86_REG_RSP,rsp+8)
    def host(machine, address, size, ignored):
        if address==BASE+0x1d471c0:
            count=machine.reg_read(x.UC_X86_REG_RDX)
            if count>0x2000: raise ValueError('Unexpected current allocation size')
            machine.mem_write(data,bytes(count)); return_host(machine,data)
        elif address==BASE+0x1d47180: return_host(machine)
        elif address==BASE+0x1aafe3e:
            dst=machine.reg_read(x.UC_X86_REG_RCX); src=machine.reg_read(x.UC_X86_REG_RDX); size=machine.reg_read(x.UC_X86_REG_R8)
            machine.mem_write(dst,bytes(machine.mem_read(src,size))); return_host(machine,dst)
    u.hook_add(uc.UC_HOOK_CODE,host)
    def call(rva, regs):
        u.mem_write(stack,struct.pack('<Q',oracle.stop));u.reg_write(x.UC_X86_REG_RSP,stack)
        for reg,value in regs: u.reg_write(reg,value)
        u.emu_start(BASE+rva,oracle.stop,count=100000)
        if u.reg_read(x.UC_X86_REG_RIP)!=oracle.stop: raise ValueError('Current audio helper did not return')
    curves=[]; seen=set(); rng=np.random.default_rng(245048150)
    for node in inspect(root)['owned_nodes']:
        for curve in node['curves']:
            key=json.dumps(curve,sort_keys=True)
            if key in seen:continue
            seen.add(key); rows=curve['points']; u.mem_write(table,bytes(32))
            u.mem_write(source,b''.join(struct.pack('<ffI',p['x'],p['y'],p['interpolation']) for p in rows))
            call(0x1d5e8c0,[(x.UC_X86_REG_RCX,table),(x.UC_X86_REG_RDX,source),
                (x.UC_X86_REG_R8,len(rows)),(x.UC_X86_REG_R9,curve['scaling'])])
            if u.reg_read(x.UC_X86_REG_RAX)!=1:raise ValueError('Current source table rejected')
            count=struct.unpack('<I',u.mem_read(table+8,4))[0]
            coefficients=[list(struct.unpack('<ff',u.mem_read(data+count*12+i*8,8))) for i in range(1,len(rows))]
            values=list(np.linspace(rows[0]['x'],rows[-1]['x'],65,dtype='f4'))
            values+=list(rng.uniform(rows[0]['x']-1,rows[-1]['x']+1,32).astype('f4'))
            for p in rows:
                v=np.float32(p['x']); values += [np.nextafter(v,np.float32(-np.inf)),v,np.nextafter(v,np.float32(np.inf))]
            samples=[]
            for v in values:
                u.mem_write(cursor,struct.pack('<I',1)); u.mem_write(result,bytes(4))
                u.reg_write(x.UC_X86_REG_XMM1,int.from_bytes(struct.pack('<f',v)+bytes(12),'little'))
                call(0x1d54d10,[(x.UC_X86_REG_RCX,table),(x.UC_X86_REG_R8,cursor),(x.UC_X86_REG_R9,result)])
                native=struct.unpack('<f',u.mem_read(result,4))[0]
                if not np.isfinite(native):raise ValueError('Nonfinite original curve output')
                samples.append(dict(input=float(v), output=native, bits=bits(native)))
            curves.append(dict(**curve, coefficients=coefficients, samples=samples))
    for rva in [0x1d5e8c0,0x1d5e540,0x1d54d10]: index.dump(rva,out/f'current-{rva:08X}.asm')
    report=dict(image_sha256=index.sha256, curves=curves, samples=sum(len(c['samples']) for c in curves),
        source_bank_xml_sha256=hashlib.sha256((_project_path(root/'source/audio_sequences/runtime_banks.xml')).read_bytes()).hexdigest(),
        host_services=['allocation','free','memcpy'], original_game_producers_executed=False)
    (out/'fixtures.json').write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(dict(curves=len(curves),samples=report['samples'],interpolations=sorted({p['interpolation'] for c in curves for p in c['points']}))))


if __name__=='__main__':run('E:/A1/weapons/workbench/1345867570/runs/latest_20261007_1345867570',
    'build/business-native-audio-20261009/current-curves')
