"""Execute current 245048 mode-2 interpolation directly; no legacy oracle.

The unmodified native scheduler passes its typed descriptor to D5290. This
fixture exercises that dispatcher and its actual 22B030 SIMD kernel with the
current original 808095B9 bytes. Live actor handles and scheduling are not run.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,random,struct
from pathlib import Path
from divinity_current_native_index import CurrentNativeIndex,BASE
from current_native_schema_index import CurrentSchemaIndex
from unicorn import Uc,UC_ARCH_X86,UC_MODE_64,UC_HOOK_CODE,UC_HOOK_MEM_WRITE
from unicorn.x86_const import *

IMAGE=_project_path(Path('build/weapon-repair-20261011/divinity-preparation/bootstrap/synthetic-image.bin'))
SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
ENTRY=0xD5290

def f32(x):return struct.unpack('<f',struct.pack('<f',x))[0]

def run(out):
    out=_project_path(Path(out));out.mkdir(parents=True,exist_ok=True)
    n=CurrentNativeIndex(IMAGE,SHA);schema=CurrentSchemaIndex(n).schema('808095B9')
    if schema['declared_value_size']!=32:raise AssertionError('Original mode-2 schema changed')
    root=_project_path(Path('E:/A1/weapons/workbench/4103414242/runs/latest_20261007_4103414242/source/raw/80CEC379.bin'))
    raw=root.read_bytes();offset=41912;descriptor=raw[offset:offset+32]
    if struct.unpack_from('<I',raw,offset-4)[0]!=0x808095B9 or struct.unpack_from('<I',descriptor)[0]!=2 or any(descriptor[8:24]) or struct.unpack_from('<2f',descriptor,24)!=(8.,2.5):raise AssertionError('Current original descriptor changed')
    if struct.unpack_from('<I',n.image,0xD58A4)[0]!=0xD543C:raise AssertionError('Current mode-2 dispatch branch changed')
    checks={0xE39FE:('call','0x1400d5290'),0xD5448:('movss','xmm1, dword ptr [rdi + 0x18]'),0xD546B:('movss','xmm0, dword ptr [rdi + 0x1c]'),0xD5488:('call','0x14022b030')}
    for at,expected in checks.items():
        ins=next(n.md.disasm(n.image[at:at+16],BASE+at))
        if (ins.mnemonic,ins.op_str)!=expected:raise AssertionError(f'Changed original contract {at:X}')
    kernel=[]
    for ins in n.md.disasm(n.image[0x22B030:0x22B130],BASE+0x22B030):
        kernel.append(f'{ins.address:X}: {ins.mnemonic} {ins.op_str}')
        if ins.mnemonic=='ret':break
    if not kernel[-1].endswith('ret '):raise AssertionError('Original leaf kernel did not terminate')
    (out/'current-linear-kernel.asm').write_text('\n'.join(kernel)+'\n')
    n.dump(ENTRY,out/'current-interpolation.asm');n.dump(0xE3560,out/'current-object-scheduler.asm')
    m=Uc(UC_ARCH_X86,UC_MODE_64);m.mem_map(BASE,(len(n.image)+4095)&~4095);m.mem_write(BASE,n.image)
    mem=0x60000000;stack=0x70000000;stop=0x71000000
    m.mem_map(mem,0x10000);m.mem_map(stack,0x20000);m.mem_map(stop,0x1000)
    sp=stack+0x10000-8;output=mem;desc=mem+0x100;dtp=mem+0x200;prev=mem+0x300;goal=mem+0x400;velocity=mem+0x500;active=mem+0x600
    m.mem_write(desc,descriptor)
    seen=set();writes=[]
    frozen_epsilon=struct.unpack_from('<4f',n.image,0x302F920)
    def code(uc,at,size,_):
        if at==stop:uc.emu_stop();return
        if not (BASE+0xD5290<=at<BASE+0xD589D or BASE+0x22B030<=at<BASE+0x22B130 or BASE+0x1AAE150<=at<BASE+0x1AAE200):raise AssertionError(f'Unknown native consumer {at:X}')
        seen.add(at-BASE)
    def write(uc,access,at,size,value,_):
        if not (mem<=at and at+size<=mem+0x10000 or stack<=at and at+size<=stack+0x20000):raise AssertionError('Unmodeled write')
    m.hook_add(UC_HOOK_CODE,code);m.hook_add(UC_HOOK_MEM_WRITE,write)
    random.seed(4103414242);cases=[]
    for before,target,dt in [([0]*4,[1]*4,1/60),([1]*4,[0]*4,1/60),([0,.4,1,-.5],[1,.2,0,.2],1/60),([.1]*4,[.10005]*4,0),([1]*4,[0]*4,0)]+[([random.uniform(-3,3)for _ in range(4)],[random.uniform(-3,3)for _ in range(4)],random.choice([0,1/120,1/60,.01,.1,1]))for _ in range(120)]:
        before=list(map(f32,before));target=list(map(f32,target));dt=f32(dt)
        m.mem_write(prev,struct.pack('<4f',*before));m.mem_write(goal,struct.pack('<4f',*target));m.mem_write(dtp,struct.pack('<4f',*([dt]*4)));m.mem_write(velocity,bytes(16));m.mem_write(active,b'\0')
        m.mem_write(sp,struct.pack('<Q',stop));m.mem_write(sp+0x28,struct.pack('<QQQ',goal,velocity,active))
        for reg,value in [(UC_X86_REG_RSP,sp),(UC_X86_REG_RCX,output),(UC_X86_REG_RDX,desc),(UC_X86_REG_R8,dtp),(UC_X86_REG_R9,prev)]:m.reg_write(reg,value)
        m.emu_start(BASE+ENTRY,stop,count=10000)
        if m.reg_read(UC_X86_REG_RIP)!=stop:raise AssertionError('Native call did not return')
        actual=list(struct.unpack('<4f',m.mem_read(output,16)));expected=[]
        for b,t in zip(before,target):
            limit=f32((8 if t>b else 2.5)*dt);expected.append(f32(b+max(-limit,min(limit,f32(t-b)))))
        is_active=any(abs(f32(t-v))>epsilon for v,t,epsilon in zip(expected,target,frozen_epsilon))
        if not is_active:expected=target
        error=max(abs(a-b)for a,b in zip(actual,expected))
        if error>2e-6 or bool(m.mem_read(active,1)[0])!=is_active:raise AssertionError((before,target,dt,actual,expected,error))
        cases.append(dict(previous=before,target=target,dt=dt,actual=actual,expected=expected,error=error,active=is_active))
    receipt=dict(status='passed_current_arithmetic_with_frozen_global_boundary',cases=len(cases),maximum_error=max(c['error']for c in cases),case_results=cases,
        current_image=dict(path=str(IMAGE.resolve()),sha256=n.sha256),schema=schema,
        raw_descriptor=dict(path=str(root),sha256=hashlib.sha256(raw).hexdigest(),offset=offset,bytes_hex=descriptor.hex()),
        original_scheduler_call='E3560:E39FE -> D5290',mode2_jump='D58A4 -> D543C',kernel='22B030',
        native_instruction_addresses=len(seen),unknown_callee_stubs=[],image_bytes_modified=False,legacy_code_or_cache_used=False,
        live_actor_or_native_scheduler_executed=False,client_visual_verified=False,
        completion_epsilon=dict(rva='0302F920',frozen_value=list(frozen_epsilon),live_initialization_recovered=False,production_epsilon_changed=False),
        boundary='Original current mode-2 rate selection and clamped SIMD arithmetic executed unchanged. Completion flag only reflects the supplied partial snapshot; its global initialization is not claimed recovered. Existing MC threshold is not used as a native oracle.')
    (out/'current-mode2-receipt.json').write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf8')
    print(json.dumps({k:receipt[k]for k in ['status','cases','maximum_error','native_instruction_addresses','legacy_code_or_cache_used']}));return receipt

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args();run(a.out)
