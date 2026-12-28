"""Current active-vent arithmetic; phase entry/exit and perk gates stay separate.

BF4C80 state 2 obtains heat through 9415C0 and multiplies it by the
reload-duration property at +118. 707AA0 receives that duration and computes
max(heat-target,0)/duration. These bounded instruction windows are executed;
neither the enclosing state machine nor runtime eligibility is fabricated.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import math
from pathlib import Path
import struct
import sys

PROJECT=_project_path(Path(__file__)).resolve().parents[2]
RECEIPT=_project_path(Path(__file__)).parent/'evidence/native_heat/current_vent_245048.json'


def audit():
    sys.path[:0]=[str(_project_path(PROJECT/'build/weapon-tools/python'))]
    import unicorn as uc
    from unicorn import x86_const as x
    from current_pose_selection import IMAGE,IMAGE_SHA,CurrentNativeIndex,BASE
    native=CurrentNativeIndex(IMAGE,expected_sha=IMAGE_SHA)
    expected={0xBF4F18:'lea rcx, [rdi + 0x118]',0xBF4F1F:'call 0x140845f10',
        0xBF4FEA:'call 0x1409415c0',0xBF4FEF:'movaps xmm6, xmm0',
        0xBF4FF2:'mulss xmm6, xmm7',0xBF50BF:'movaps xmm1, xmm6',
        0xBF5161:'call 0x140941650',0x707AD0:'movaps xmm6, xmm1',
        0x707B94:'movss xmm0, dword ptr [rbx + 0x15c]',
        0x707B9C:'subss xmm0, dword ptr [rcx + rax + 0x158]',
        0x707BA9:'divss xmm0, xmm6',0x707BB4:'movss dword ptr [rbx + 0x174], xmm0'}
    for at,text in expected.items():
        ins=next(native.md.disasm(native.image[at:at+16],BASE+at))
        if ins.mnemonic+' '+ins.op_str!=text:raise ValueError('Current vent consumer changed')
    windows=((0xBF4FEF,0xBF4FF6),(0x707B8B,0x707BB2))
    vm=uc.Uc(uc.UC_ARCH_X86,uc.UC_MODE_64)
    vm.mem_map(BASE,(len(native.image)+4095)&~4095);vm.mem_write(BASE,native.image)
    vm.mem_protect(BASE,(len(native.image)+4095)&~4095,uc.UC_PROT_READ|uc.UC_PROT_EXEC)
    mem=0x50000000;vm.mem_map(mem,0x2000)
    admitted={i.address for a,b in windows for i in native.md.disasm(native.image[a:b],BASE+a)}
    def check(vm,address,size,_):
        if address not in admitted:raise ValueError('Vent arithmetic escaped admitted instructions')
    vm.hook_add(uc.UC_HOOK_CODE,check)
    f=lambda v:struct.unpack('<f',struct.pack('<f',v))[0]
    bits=lambda v:int.from_bytes(struct.pack('<f',v),'little')
    get=lambda reg:struct.unpack('<f',vm.reg_read(reg).to_bytes(16,'little')[:4])[0]
    cases=[]
    for heat in (0.,.01,.125,.5,1.):
        for seconds in (.05,1.,1.94399997,2.5799999237,30.):
            for target in (0.,.15,.6):
                outputs=[]
                for poison in (0xA5,0x5A):
                    for n in range(16):vm.reg_write(getattr(x,'UC_X86_REG_XMM'+str(n)),int.from_bytes(bytes([poison])*16,'little'))
                    vm.mem_write(mem,bytes([poison])*0x2000)
                    vm.reg_write(x.UC_X86_REG_XMM0,bits(heat));vm.reg_write(x.UC_X86_REG_XMM7,bits(seconds))
                    vm.emu_start(BASE+windows[0][0],BASE+windows[0][1],count=10)
                    duration=get(x.UC_X86_REG_XMM6)
                    if duration!=f(f(heat)*f(seconds)):raise ValueError('Native vent duration differs')
                    vm.mem_write(mem+8,struct.pack('<Q',0x1000))
                    vm.mem_write(mem+0x15C,struct.pack('<f',heat))
                    vm.mem_write(mem+0x1158,struct.pack('<f',target))
                    vm.reg_write(x.UC_X86_REG_RBX,mem);vm.reg_write(x.UC_X86_REG_RAX,mem)
                    vm.reg_write(x.UC_X86_REG_XMM0,bits(-1. if duration==0 else 1.))
                    vm.reg_write(x.UC_X86_REG_XMM1,0)
                    vm.emu_start(BASE+windows[1][0],BASE+windows[1][1],count=30)
                    rate=get(x.UC_X86_REG_XMM0)
                    reference=0. if duration==0 else f(max(0.,f(f(heat)-f(target)))/duration)
                    if rate!=reference:raise ValueError('Native vent rate differs')
                    outputs.append((duration,rate))
                if outputs[0]!=outputs[1]:raise ValueError('Vent arithmetic depends on poison')
                cases.append(dict(heat=heat,seconds=seconds,target=target,duration=outputs[0][0],rate=outputs[0][1]))
    proof=dict(schema=1,current_image_sha256=native.sha256,source_version='245048.26.10.05.2202.v500_live.main',
        full_state_machine_executed=False,phase='active_vent_only',two_poison_exact=True,
        formula='duration=heat*reload_seconds; rate=max(heat-target,0)/duration when duration is nonzero',
        zero_target_simplification='rate=1/reload_seconds for positive heat',
        windows=[dict(start=f'{a:08X}',end=f'{b:08X}',sha256=hashlib.sha256(native.image[a:b]).hexdigest()) for a,b in windows],
        consumer_instructions={f'{k:08X}':v for k,v in expected.items()},cases=cases,
        unresolved=['source phase entry and exit scheduling','reload eligibility and overrides','intrinsic vent modifiers'])
    RECEIPT.parent.mkdir(parents=True,exist_ok=True)
    RECEIPT.write_text(json.dumps(proof,indent=2)+'\n',encoding='utf8')
    return proof


def evidence():
    proof=json.loads(RECEIPT.read_text(encoding='utf8'))
    if proof.get('phase')!='active_vent_only' or not proof.get('two_poison_exact') or len(proof['cases'])!=75:
        raise ValueError('Native active vent evidence incomplete')
    return dict(receipt=str(RECEIPT),sha256=hashlib.sha256(RECEIPT.read_bytes()).hexdigest(),
        current_image_sha256=proof['current_image_sha256'],phase=proof['phase'],
        full_state_machine_executed=False)


if __name__=='__main__':
    p=audit();print('CURRENT_VENT_ARITHMETIC_PASS',len(p['cases']),'two-poison cases; full state machine remains pending')
