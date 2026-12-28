"""Compare curve math with the extracted 86657 CPU functions in Unicorn.

This checks arithmetic only, not latest opcode dispatch, emitter inputs or any
runtime visual. No source executable is launched and no source code is patched.
Requires the existing read-only build/native-d2-probe snapshots and Unicorn.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import struct
import sys
from pathlib import Path

import numpy as np

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/mobility-python')))
from unicorn import Uc,UC_ARCH_X86,UC_MODE_64
from unicorn.x86_const import UC_X86_REG_RCX,UC_X86_REG_RDX,UC_X86_REG_R8,UC_X86_REG_R9,UC_X86_REG_RSP,UC_X86_REG_RBP,UC_X86_REG_RDI,UC_X86_REG_XMM12
from particle_curves import Machine


def check():
    uc=Uc(UC_ARCH_X86,UC_MODE_64)
    sources=[]
    for name,address in [('text-1000.bin',0x1000),('rdata.bin',0x1b91000),('data.bin',0x1f11000)]:
        path=_project_path(ROOT/'build/native-d2-probe'/name);data=path.read_bytes()
        uc.mem_map(address,(len(data)+4095)//4096*4096);uc.mem_write(address,data)
        sources.append(dict(file=name,sha256=hashlib.sha256(data).hexdigest()))
    scratch=0x10000000;uc.mem_map(scratch,0x40000)
    machine=Machine(dict(defaults=[],descriptors=[],stages=[]),{},123)
    rng=np.random.default_rng(72841);records=[]
    for op,address,rows in [('spline8',0x3b7880,10),('gradient4',0x3b6d20,6),('jitter',0x3b7360,1),('indexed_random',0x3b7400,1),('wander',0x3b7990,1)]:
        max_error=0.;count=0
        for case in range(100):
            constants=rng.uniform(-2,2,(rows,4)).astype(np.float32)
            if op=='spline8':
                thresholds=np.sort(rng.uniform(0,1,8)).astype(np.float32)
                constants[8:]=thresholds.reshape(2,4)
            elif op=='gradient4':constants[5]=np.sort(rng.uniform(0,1,4))
            if case%3==0:constants[-1]=[0,.5,1,1]
            if case%3==1 and op=='gradient4':constants[-1]=[0,.00005,.5,1]
            values=[np.full(4,x,dtype=np.float32) for x in [-.1,0,.25,.5,1,1.1]]
            # Per-lane inputs catch the spline XOR reduction vs sum distinction.
            values.append(rng.uniform(-.1,1.1,4).astype(np.float32))
            values.append(constants[-1].copy())
            if op in ('jitter','indexed_random'):values.extend([np.full(4,x,dtype=np.float32) for x in rng.uniform(-1000,1000,8)])
            for x in values:
                out=scratch;inp=scratch+16;coeff=scratch+32;stack=scratch+0x2fff8;stop=scratch+0x30000
                uc.mem_write(inp,x.tobytes());uc.mem_write(coeff,constants.tobytes())
                uc.mem_write(stack,struct.pack('<Q',stop))
                for reg,value in [(UC_X86_REG_RCX,out),(UC_X86_REG_RDX,inp),(UC_X86_REG_R8,coeff),(UC_X86_REG_R9,0),(UC_X86_REG_RSP,stack)]:uc.reg_write(reg,value)
                uc.emu_start(address,stop,count=2000)
                native=np.frombuffer(uc.mem_read(out,16),dtype='<f4')
                actual=machine.evaluate(dict(op=op,constants=constants.tolist(),arg=dict(op='constant',value=x.tolist())))
                np.testing.assert_allclose(actual,native,rtol=2e-6,atol=2e-6,err_msg=f'{op} case {case} input {x}')
                finite=np.isfinite(native)&np.isfinite(actual)
                if finite.any():max_error=max(max_error,float(np.max(np.abs(actual[finite]-native[finite]))))
                count+=1
        records.append(dict(operation=op,function_rva=hex(address),cases=count,max_abs_error=max_error))
    for op,address in [('cos_rotations',0x1271fae),('sincos_rotations',0x1272053)]:
        error=0.
        for x in rng.uniform(-100,100,(400,4)).astype(np.float32):
            uc.reg_write(UC_X86_REG_RBP,scratch+0x1000);uc.reg_write(UC_X86_REG_RDI,scratch+0x3000)
            uc.reg_write(UC_X86_REG_XMM12,int.from_bytes(x.tobytes(),'little'))
            uc.emu_start(address,0x12743ed,count=1000)
            native=np.frombuffer(uc.mem_read(scratch+0x3000,16),dtype='<f4')
            actual=machine.evaluate(dict(op=op,arg=dict(op='constant',value=x.tolist())))
            np.testing.assert_allclose(actual,native,rtol=2e-6,atol=2e-6)
            error=max(error,float(np.max(np.abs(actual-native))))
        records.append(dict(operation=op,handler_rva=hex(address),cases=400,max_abs_error=error))
    result=dict(source_build=86657,sources=sources,checks=records,
        scope='CPU curve arithmetic only; not latest dispatch, emission or visual acceptance')
    (_project_path(ROOT/'build/particle-curves-native-check.json')).write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(records))


if __name__=='__main__':check()
