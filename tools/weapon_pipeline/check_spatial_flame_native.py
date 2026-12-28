"""Execute original mode-5 point expansion, capturing each stage-5 input.

The hook records and returns from the curve VM; it does not invent geometry.
Curve arithmetic is checked separately by check_particle_curves_native.py.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib,json,struct,sys
from pathlib import Path
import numpy as np
from inspect_clips import array

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/mobility-python')))
from unicorn import Uc,UC_ARCH_X86,UC_MODE_64,UC_HOOK_CODE
from unicorn.x86_const import *


def check():
    uc=Uc(UC_ARCH_X86,UC_MODE_64);sources=[]
    for name,address in [('text-1000.bin',0x1000),('rdata.bin',0x1b91000),('data.bin',0x1f11000)]:
        data=(_project_path(ROOT/'build/native-d2-probe'/name)).read_bytes()
        uc.mem_map(address,(len(data)+4095)//4096*4096);uc.mem_write(address,data)
        sources.append(dict(file=name,sha256=hashlib.sha256(data).hexdigest()))
    old=(_project_path(ROOT/'build/sunshot-spatial-flame/raw/80BBC039.bin')).read_bytes()
    base=0x10000000;uc.mem_map(base,0x80000)
    raw=base;ctx=base+0x1000;constants=base+0x2000;particles=base+0x4000;temp=base+0x14000
    origin=base+0x3000;direction=origin+16;out1=origin+32;out2=origin+40
    stack=base+0x6fff8;stop=base+0x70000
    uc.mem_write(raw,old);uc.mem_write(ctx,struct.pack('<Q',raw+0x80))
    defaults=b''.join(old[p:p+16] for p in array(old,8,16));uc.mem_write(constants,defaults)
    uc.mem_write(ctx+8+6*8,struct.pack('<Q',constants))
    captured=[]
    def visit(uc,address,size,user):
        if address==0x187e85c: # Imported memcpy; original geometry is unchanged.
            dest=uc.reg_read(UC_X86_REG_RCX)
            uc.mem_write(dest,bytes(uc.mem_read(uc.reg_read(UC_X86_REG_RDX),uc.reg_read(UC_X86_REG_R8))))
            uc.reg_write(UC_X86_REG_RAX,dest)
        else:
            assert uc.reg_read(UC_X86_REG_EDX)==5
            ptr=struct.unpack('<Q',uc.mem_read(ctx+0x50,8))[0]
            values=np.frombuffer(uc.mem_read(ptr,64),dtype='<f4').reshape(4,4)
            captured.append(dict(fraction=float(values[1,3]),position=values[2,:3].tolist()))
        rsp=uc.reg_read(UC_X86_REG_RSP);ret=struct.unpack('<Q',uc.mem_read(rsp,8))[0]
        uc.reg_write(UC_X86_REG_RSP,rsp+8);uc.reg_write(UC_X86_REG_RIP,ret)
    uc.hook_add(UC_HOOK_CODE,visit,begin=0x12710d0,end=0x12710d0)
    uc.hook_add(UC_HOOK_CODE,visit,begin=0x187e85c,end=0x187e85c)
    checks=[];rng=np.random.default_rng(92304)
    for count in (1,2,4,9,32,96):
        for case in range(4):
            captured.clear();p=rng.uniform(-2,2,3).astype(np.float32);d=rng.normal(size=3).astype(np.float32)
            span=np.float32(.25 if case==0 else rng.uniform(.02,2))
            uc.mem_write(constants+11*4,struct.pack('<f',span))
            uc.mem_write(particles,bytes(0x10000));uc.mem_write(temp,bytes(0x10000))
            uc.mem_write(particles+32,struct.pack('<4f',*p,0))
            uc.mem_write(origin,struct.pack('<4f',*p,0));uc.mem_write(direction,struct.pack('<4f',*d,0))
            uc.mem_write(ctx+8+1*8,struct.pack('<Q',particles));uc.mem_write(ctx+0x48+1*8,struct.pack('<Q',particles))
            uc.mem_write(ctx+8+2*8,struct.pack('<Q',temp));uc.mem_write(ctx+0x48+2*8,struct.pack('<Q',temp))
            uc.mem_write(stack,struct.pack('<Q',stop))
            for offset,value in [(0x28,direction),(0x30,0),(0x38,0),(0x40,ctx),(0x48,base+0x3100),(0x50,particles),(0x58,temp),(0x60,out1),(0x68,out2)]:
                uc.mem_write(stack+offset,struct.pack('<Q',value))
            for reg,value in [(UC_X86_REG_RCX,raw),(UC_X86_REG_RDX,0),(UC_X86_REG_R8,count),(UC_X86_REG_R9,origin),(UC_X86_REG_RSP,stack)]:uc.reg_write(reg,value)
            try:uc.emu_start(0x11f08b0,stop,count=200000)
            except Exception as e:raise RuntimeError(f'Native expansion RIP={uc.reg_read(UC_X86_REG_RIP):x}') from e
            assert uc.reg_read(UC_X86_REG_RIP)==stop
            fractions=np.linspace(0,1,count) if count>1 else np.array([0.])
            assert len(captured)==count,(count,len(captured))
            np.testing.assert_allclose([r['fraction'] for r in captured],fractions,atol=2e-7)
            expected=p+fractions[:,None]*span*(d/np.linalg.norm(d))
            np.testing.assert_allclose([r['position'] for r in captured],expected,atol=1e-6)
            checks.append(dict(points=count,span=float(span),max_error=float(np.max(np.abs(np.array([r['position'] for r in captured])-expected)))))
    result=dict(source_build=86657,sources=sources,old_program='80BBC039',cases=len(checks),
        total_points=sum(r['points'] for r in checks),max_error=max(r['max_error'] for r in checks),
        scope='Original mode-5 geometry and stage-5 fraction input; curve VM hook only records inputs; not latest dispatch/emission timing',checks=checks)
    (_project_path(ROOT/'build/sunshot-spatial-flame/native-geometry.json')).write_text(json.dumps(result,indent=2)+'\n')
    print(json.dumps({k:v for k,v in result.items() if k not in ('sources','checks')}))


if __name__=='__main__':check()
