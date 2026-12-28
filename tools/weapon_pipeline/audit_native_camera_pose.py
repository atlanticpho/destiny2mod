"""Offline execution of the original camera pose/focus arithmetic, not providers.

The D5D579..D5D794 slice receives fixture provider outputs and a fixture blend
weight. 388D20 and 384ED0 run whole; only the stack cookie is stubbed.
"""
import argparse, hashlib, json, struct
from pathlib import Path
import numpy as np
import capstone
from scipy.spatial.transform import Rotation
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE
from unicorn.x86_const import *
from audit_native_camera_math import SHA, BASE


def audit(image):
    blob=Path(image).read_bytes()
    if hashlib.sha256(blob).hexdigest()!=SHA:raise ValueError('Wrong native image')
    u=Uc(UC_ARCH_X86,UC_MODE_64);u.mem_map(BASE,(len(blob)+4095)&~4095);u.mem_write(BASE,blob)
    stack,data,stop=0x50000000,0x51000000,0x52000000
    for p in (stack,data,stop):u.mem_map(p,0x10000)
    def hook(uc,addr,size,user):
        if addr!=BASE+0x187c480:return
        sp=u.reg_read(UC_X86_REG_RSP)
        u.reg_write(UC_X86_REG_RIP,struct.unpack('<Q',u.mem_read(sp,8))[0]);u.reg_write(UC_X86_REG_RSP,sp+8)
    u.hook_add(UC_HOOK_CODE,hook)
    def put(at,values):u.mem_write(at,struct.pack('<%df'%len(values),*values))
    def call(rva):
        u.reg_write(UC_X86_REG_RSP,stack+0xff08);u.mem_write(stack+0xff08,struct.pack('<Q',stop))
        u.emu_start(BASE+rva,stop,count=100000)
        assert u.reg_read(UC_X86_REG_RIP)==stop
    def mat(v):
        m=np.eye(4);m[:3,:3]=Rotation.from_quat(v[:4]).as_matrix()*v[7];m[:3,3]=v[4:7];return m
    md=capstone.Cs(capstone.CS_ARCH_X86,capstone.CS_MODE_64)
    for rva in range(0x61150,0x613c0,0x10):
        ins=list(md.disasm(blob[rva:rva+17],BASE+rva))[:3]
        if len(ins)==3 and ins[2].mnemonic=='ret' and all(i.mnemonic in ('movaps','movdqa') for i in ins[:2]):call(rva)
    rng=np.random.default_rng(2999);cases=[];compose_error=0.;forward_error=0.
    for i in range(24):
        a=np.r_[Rotation.random(random_state=rng).as_quat(),rng.uniform(-2,2,3),rng.uniform(.5,2)]
        b=np.r_[Rotation.random(random_state=rng).as_quat(),rng.uniform(-2,2,3),1.]
        put(data,a);put(data+0x40,b)
        u.reg_write(UC_X86_REG_RCX,data);u.reg_write(UC_X86_REG_RDX,data+0x40);u.reg_write(UC_X86_REG_R8,data+0x80)
        call(0x388d20);actual=mat(struct.unpack('<8f',u.mem_read(data+0x80,32)))
        compose_error=max(compose_error,float(abs(actual-mat(a)@mat(b)).max()))
        u.reg_write(UC_X86_REG_RCX,data);u.reg_write(UC_X86_REG_RDX,data+0xc0);call(0x384ed0)
        forward=np.array(struct.unpack('<3f',u.mem_read(data+0xc0,12)))
        forward_error=max(forward_error,float(abs(forward-Rotation.from_quat(a[:4]).as_matrix()[:,0]).max()))
        for weight in (0,.1,.25,.5,.75,.9,1):
            sp=stack+0x8000;bp=sp+0x100
            put(sp+0x60,a);put(bp-0x80,b)
            u.reg_write(UC_X86_REG_RSP,sp);u.reg_write(UC_X86_REG_RBP,bp);u.reg_write(UC_X86_REG_R14,data+0x100)
            u.reg_write(UC_X86_REG_XMM0,struct.unpack('<I',struct.pack('<f',weight))[0])
            u.reg_write(UC_X86_REG_XMM13,0);u.reg_write(UC_X86_REG_XMM14,0)
            u.emu_start(BASE+0xd5d579,BASE+0xd5d794,count=10000)
            result=list(struct.unpack('<8f',u.mem_read(data+0x100,32)))
            q=b[:4] if np.dot(a[:4],b[:4])>=0 else -b[:4]
            q=(1-weight)*a[:4]+weight*q;q/=np.linalg.norm(q)
            expected=np.linalg.inv(mat(np.r_[q,(1-weight)*a[4:]+weight*b[4:]]))
            error=float(abs(mat(result)-expected).max())
            assert error<4e-6,(i,weight,error)
            cases.append(dict(from_pose=a.tolist(),to_pose=b.tolist(),weight=weight,native_inverse=mat(result).tolist(),error=error))
    assert compose_error<4e-6,compose_error
    assert forward_error<1e-6,forward_error
    return dict(image_sha256=SHA,pose_cases=cases,compose_max_error=compose_error,forward_max_error=forward_error,
        pose_consumer='00D5D579-00D5D794',pose_curve_consumer='00DE4980',
        focus_consumer='0129341B-0129346F',forward_axis='+X',
        provider_execution_verified=False,latest_executable_verified=False)


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('image',type=Path);p.add_argument('--output',required=True,type=Path)
    a=p.parse_args();r=audit(a.image);a.output.write_text(json.dumps(r,indent=2))
    print(dict(cases=len(r['pose_cases']),max_pose_error=max(c['error'] for c in r['pose_cases']),
               composition_error=r['compose_max_error'],forward_error=r['forward_max_error']))
