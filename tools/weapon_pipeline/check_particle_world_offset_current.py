"""Check current particle opcode 0x57 against its original 245298 handler.
Only this leaf is exercised; no emitter scheduling or host transforms inferred.
"""
import argparse,hashlib,json,struct
from pathlib import Path
import numpy as np
import unicorn
from unicorn.x86_const import UC_X86_REG_RDI,UC_X86_REG_RBP,UC_X86_REG_XMM12
from particle_curves import Machine

def check(image):
    raw=Path(image).read_bytes()
    digest=hashlib.sha256(raw).hexdigest()
    assert digest=='d7619b9c4a6b417e9338d4f65749aca30549af49c5eb16ac9e2bc559706a9580'
    assert struct.unpack_from('<I',raw,0xD52D3C+4*0x57)[0]==0xD51C64
    assert raw[0xD51C64:0xD51C6B]==bytes.fromhex('0f280525424201')
    assert raw[0xD51C6B:0xD51C87]==bytes.fromhex(
        '4883ef10410f54c40f5847f00f1147f0440f1027440f29a520040000')
    assert struct.unpack_from('<4I',raw,0x2175E90)==(0xffffffff,0xffffffff,0xffffffff,0)
    vm=unicorn.Uc(unicorn.UC_ARCH_X86,unicorn.UC_MODE_64)
    vm.mem_map(0,(len(raw)+4095)//4096*4096);vm.mem_write(0,raw)
    scratch=0x40000000;vm.mem_map(scratch,0x10000)
    rng=np.random.default_rng(570298)
    machine=Machine(dict(defaults=[],descriptors=[],stages=[]),{},0)
    cases=0
    for i in range(256):
        pos=rng.uniform(-500,500,4).astype('<f4')
        quat=rng.uniform(-1,1,4).astype('<f4')
        offset=rng.uniform(-100,100,4).astype('<f4')
        if i<4:pos[3]=np.array([0.,-0.,1.,-1.],np.float32)[i]
        at=scratch+0x1000
        vm.mem_write(at-32,pos.tobytes()+quat.tobytes()+offset.tobytes())
        vm.reg_write(UC_X86_REG_RDI,at);vm.reg_write(UC_X86_REG_RBP,scratch+0x2000)
        vm.reg_write(UC_X86_REG_XMM12,int.from_bytes(offset.tobytes(),'little'))
        vm.emu_start(0xD51C64,0xD52BF7,count=30)
        native=np.frombuffer(vm.mem_read(at-32,32),'<f4').reshape(2,4)
        machine.transforms[0]=np.stack((pos,quat))
        node=dict(op='offset_world_transform',args=[
            dict(op='read_transform',arg=dict(op='constant',value=[0,0,0,0])),
            dict(op='constant',value=offset.tolist())])
        actual=machine.evaluate(node)
        np.testing.assert_array_equal(actual.view('u4'),native.view('u4'))
        cases+=1
    return dict(image_sha256=digest,opcode='57',dispatch='D52D3C',handler='D51C64',
        bit_exact_cases=cases,scope='current leaf; host transforms and scheduling unverified')

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--image',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();result=check(a.image)
    Path(a.output).write_text(json.dumps(result,indent=2)+'\n',encoding='utf8')
    print(json.dumps(result))

