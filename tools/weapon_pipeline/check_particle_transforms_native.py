"""Check transform arithmetic against the unmodified 86657 VM in Unicorn.

Latest dispatch is inferred from homologous resource stages, not executed here.
No game process is started. All mutable inputs are independent scratch memory.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import os
import struct
import sys
from pathlib import Path
import numpy as np
from inspect_clips import array
from particle_curves import decode, Machine

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/mobility-python')))
from unicorn import Uc,UC_ARCH_X86,UC_MODE_64
from unicorn.x86_const import UC_X86_REG_RCX,UC_X86_REG_RDX,UC_X86_REG_R8,UC_X86_REG_R9,UC_X86_REG_RSP,UC_X86_REG_RIP


def check():
    old=(_project_path(ROOT/'build/sunshot-program-bridge/raw/80BBC02B.bin')).read_bytes()
    latest=(_project_path(Path(os.environ['D2_EFFECT_SOURCE_ROOT']))/'source/fire_effects/raw/80CFB31B.bin').read_bytes()
    old_code=bytes(old[p] for p in array(old,0x50,1))
    old_lengths=struct.unpack_from('<8H',old,0x70)
    new_code=bytes(latest[p] for p in array(latest,0x58,1))
    new_lengths=struct.unpack_from('<8H',latest,0x78)
    assert old_lengths[1:]==new_lengths[1:]
    assert old[0x40:0x44]==latest[0x40:0x44]
    source_stage=old_code[old_lengths[0]:sum(old_lengths[:2])]
    latest_stage=new_code[new_lengths[0]:sum(new_lengths[:2])]
    assert source_stage==bytes.fromhex('34 32 49 34 33 4d 40 01')
    assert latest_stage==bytes.fromhex('42 32 5e 42 33 58 4e 01')
    coefficients=array(old,0x60,16);new_coefficients=array(latest,0x68,16)
    for i in (50,51):assert old[coefficients[i]:coefficients[i]+16]==latest[new_coefficients[i]:new_coefficients[i]+16]
    program=decode(latest)
    uc=Uc(UC_ARCH_X86,UC_MODE_64);sources=[]
    for name,address in [('text-1000.bin',0x1000),('rdata.bin',0x1b91000),('data.bin',0x1f11000)]:
        data=(_project_path(ROOT/'build/native-d2-probe'/name)).read_bytes()
        uc.mem_map(address,(len(data)+4095)//4096*4096);uc.mem_write(address,data)
        sources.append(dict(file=name,sha256=hashlib.sha256(data).hexdigest()))
    base=0x10000000;uc.mem_map(base,0x80000)
    env=base;view=base+0x100;mapping=base+0x200;frames=base+0x400
    raw=base+0x1000;code=base+0x3000;stack=base+0x6fff8;stop=base+0x70000
    uc.mem_write(env+0x48,struct.pack('<Q',view))
    uc.mem_write(view,struct.pack('<QQ',frames,mapping))
    # Non-identity mapping proves slots are indirections, not array indices.
    uc.mem_write(mapping+2,struct.pack('<h',2));uc.mem_write(mapping+18,struct.pack('<h',3))
    uc.mem_write(raw,old);uc.mem_write(code,source_stage)
    rng=np.random.default_rng(280314);max_error=0
    for case in range(128):
        q=rng.normal(size=4).astype(np.float32);q/=np.linalg.norm(q)
        if case%4==1:q*=np.float32(1.6) # Source handler does not normalize.
        p=rng.uniform(-20,20,4).astype(np.float32)
        offset=rng.uniform(-2,2,4).astype(np.float32)
        if case==0:q=np.array([0,0,0,1],np.float32);p=np.zeros(4,np.float32);offset=np.array([-.3,0,0,0],np.float32)
        uc.mem_write(frames+64,q.tobytes()+p.tobytes())
        uc.mem_write(raw+coefficients[51],offset.tobytes())
        uc.mem_write(stack,struct.pack('<Q',stop))
        for at in (0x28,0x30,0x38):uc.mem_write(stack+at,struct.pack('<Q',base+0x4000))
        for reg,value in [(UC_X86_REG_RCX,env),(UC_X86_REG_RDX,code),(UC_X86_REG_R8,len(source_stage)),(UC_X86_REG_R9,raw+0x60),(UC_X86_REG_RSP,stack)]:uc.reg_write(reg,value)
        try:uc.emu_start(0x1271140,stop,count=50000)
        except Exception as exc:raise RuntimeError(f'Native VM at {uc.reg_read(UC_X86_REG_RIP):x}') from exc
        assert uc.reg_read(UC_X86_REG_RIP)==stop,'Native VM did not return'
        native=np.frombuffer(uc.mem_read(frames+96,32),dtype='<f4').reshape(2,4)[::-1]
        machine=Machine(program,{},123,transforms={0:np.stack([p,q])})
        expression=program['stages'][1][0]['expression']
        expression['args'][1]['value']=offset.tolist()
        machine.stage(1);actual=machine.transforms[1]
        np.testing.assert_allclose(actual,native,rtol=2e-6,atol=3e-6)
        max_error=max(max_error,float(np.max(np.abs(actual-native))))
    result=dict(source_build=86657,sources=sources,old_program='80BBC02B',latest_program='80CFB31B',
        old_program_sha256=hashlib.sha256(old).hexdigest(),latest_program_sha256=hashlib.sha256(latest).hexdigest(),
        old_stage=source_stage.hex(),latest_stage=latest_stage.hex(),cases=128,max_abs_error=max_error,
        scope='Full original VM transform stage arithmetic and slot indirection; latest opcode pairing from homologous resources; not emitter binding or visual acceptance')
    (_project_path(ROOT/'build/sunshot-program-bridge/native-check.json')).write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(result))


if __name__=='__main__':check()
