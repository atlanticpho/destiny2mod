"""Bounded 245048 seven-opcode evidence and locked Solar CPU decode audit.

Reads only the particle dispatch, seven handlers, their shared arithmetic tails,
three already-proven constant-copy leaves and direct arithmetic helpers.
Does not search native consumers, initialize/launch Destiny or run Minecraft.
All native emulation mutates scratch memory only. Fresh output is mandatory.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import struct
import sys

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT/'tools/destiny_skill_assets/latest')), str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(ROOT/'build/mobility-python'))]
import numpy as np
import unicorn as uc
from unicorn import x86_const as ux
from capstone import x86_const as cx
from divinity_current_native_index import CurrentNativeIndex, BASE
import solar_cpu_opcode_decoder as decoder
import particle_curves

EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
RANGES = {
    'opcode_0e': (0xC2B450, 0xC2B494), 'merge31_tail': (0xC2B3FE, 0xC2B41B),
    'opcode_1f': (0xC2BA93, 0xC2BAB5), 'normalize_tail': (0xC2BA31, 0xC2BA93),
    'opcode_2d': (0xC2C090, 0xC2C109),
    'opcode_33': (0xC2C5D2, 0xC2C77D), 'opcode_57': (0xC2D934, 0xC2D95C),
    'opcode_5a': (0xC2DAB1, 0xC2DF41), 'opcode_5d': (0xC2E68A, 0xC2E8BB),
    'axis_angle_helper': (0x163C4A0, 0x163C59A),
    'transform_scale_helper': (0xA86620, 0xA8662F),
    'reciprocal_helper': (0xA94430, 0xA9444C), 'one_helper': (0x458A70, 0x458A83),
}
WRITERS = ((0x396E0, 17, 0x21DE490, 0x302F8B0),
           (0x39820, 15, 0x21D61F0, 0x302F9C0),
           (0x398D0, 15, 0x21DE3F0, 0x302FA10))
AST = {
    '0E': dict(op='merge31', args=['vec4 a', 'vec4 b'], result='vec4(a.xyz,b.x)', slots_in=2, slots_out=1),
    '1F': dict(op='normalize_xyz', arg='vec4 v', result='v / sqrt((v.x*v.x+v.y*v.y)+v.z*v.z); all four lanes scaled; zero-length reciprocal-infinity mask returns zero', slots_in=1, slots_out=1),
    '2D': dict(op='length4', arg='vec4 v', result='vec4(sqrt((v.x*v.x+v.z*v.z)+(v.y*v.y+v.w*v.w))); native Newton-refined reciprocal sqrt times sum-of-squares; zero mask outputs zero', slots_in=1, slots_out=1),
    '33': dict(op='rotate_vector_axis_angle', args=['vec4 vector', 'vec4 axis_angle'], result='native quaternion vector rotation; normalized axis_angle.xyz and axis_angle.w turns; output.w=0', slots_in=2, slots_out=1),
    '57': dict(op='world_offset_transform', args=['transform frame', 'vec4 offset'], result='frame.position.xyz+=offset.xyz; quaternion and position.w preserved', slots_in=3, slots_out=2),
    '5A': dict(op='rotate_transform_about_reference', args=['transform frame', 'transform reference', 'vec4 axis', 'vec4 turns'], result='literal reference-inverse/delta/reference composition; reference.position.w reciprocal; output.position.w=1; no quaternion normalization', slots_in=6, slots_out=2),
    '5D': dict(op='rotate_transform_in_reference_axes', args=['transform frame', 'transform reference', 'vec4 axis', 'vec4 turns'], result='frame.position preserved bitwise; q0 * delta * (-conjugate(q0)) * q1; no quaternion normalization', slots_in=6, slots_out=2),
}


def sha(b): return hashlib.sha256(b).hexdigest()
def ref(p):
    p=_project_path(Path(p)).resolve(); b=p.read_bytes()
    return dict(path=str(p),bytes=len(b),sha256=sha(b))
def write(p,v): p.write_text(json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf8')
def need(v,msg):
    if not v: raise ValueError(msg)
def pack_xmm(vm,reg,v): vm.reg_write(reg,int.from_bytes(np.asarray(v,np.float32).tobytes(),'little'))
def rows(vm,at,n): return np.frombuffer(vm.mem_read(at,n*16),'<f4').reshape(n,4).copy()


def terms(v):
    if isinstance(v,dict):
        if 'op' in v: yield v
        for a in v.values():yield from terms(a)
    elif isinstance(v,list):
        for a in v:yield from terms(a)


def arithmetic(n,out,selected=('0E','1F','57','33','5A')):
    vm=uc.Uc(uc.UC_ARCH_X86,uc.UC_MODE_64)
    vm.mem_map(BASE,(len(n.image)+4095)&~4095);vm.mem_write(BASE,n.image)
    scratch=0x200000000;vm.mem_map(scratch,0x20000)
    sp=scratch+0x18008;rbp=scratch+0x10000;stack=scratch+0x8000;sentinel=scratch+0x1F000
    writers=[]
    for a,size,src,dst in (() if selected==('2D',) else WRITERS):
        ins=list(n.md.disasm(n.image[a:a+size],BASE+a))
        need(len(ins)==3 and ins[-1].mnemonic=='ret','Constant-copy leaf changed')
        need(ins[0].operands[1].mem.base==cx.X86_REG_RIP and ins[0].address+ins[0].size+ins[0].operands[1].mem.disp==BASE+src,'Constant source changed')
        need(ins[1].operands[0].mem.base==cx.X86_REG_RIP and ins[1].address+ins[1].size+ins[1].operands[0].mem.disp==BASE+dst,'Constant destination changed')
        vm.mem_write(sp,struct.pack('<Q',sentinel));vm.reg_write(ux.UC_X86_REG_RSP,sp)
        vm.emu_start(BASE+a,sentinel,count=4)
        need(bytes(vm.mem_read(BASE+dst,16))==n.image[src:src+16],'Original constant writer failed')
        writers.append(dict(entry_rva=f'{a:08X}',source_rva=f'{src:08X}',destination_rva=f'{dst:08X}',raw16=n.image[src:src+16].hex(),code_sha256=sha(n.image[a:a+size]),original_leaf_executed=True))
    rng=np.random.default_rng(0x24504806);checks=[];cases=[]
    for op in selected:
        error=0.;count=0
        for i in range(129):
            a=rng.uniform(-4,4,4).astype(np.float32);b=rng.uniform(-4,4,4).astype(np.float32)
            q1=rng.normal(size=4).astype(np.float32);q1/=np.linalg.norm(q1)
            q0=rng.normal(size=4).astype(np.float32);q0/=np.linalg.norm(q0)
            delta=rng.normal(size=4).astype(np.float32);delta/=np.linalg.norm(delta)
            p1=rng.uniform(-3,3,4).astype(np.float32);p0=rng.uniform(-3,3,4).astype(np.float32)
            p0[3]=rng.uniform(.25,3.5);p1[3]=rng.uniform(.25,3.5)
            if i>=65:q0*=np.float32(1.2);q1*=np.float32(.7);delta*=np.float32(.9)
            vm.reg_write(ux.UC_X86_REG_RSP,sp);vm.reg_write(ux.UC_X86_REG_RBP,rbp)
            if op=='0E':
                vm.mem_write(stack,np.stack([a,b]).tobytes());top=stack+16
                pack_xmm(vm,ux.UC_X86_REG_XMM12,b)
                start,stop=0xC2B450,0xC2E8C7;expected=np.r_[a[:3],b[0]].astype(np.float32);output=stack;num=1;last=stack
            elif op=='1F':
                if i==0:a[:3]=0;a[3]=2
                vm.mem_write(stack,a.tobytes());top=stack
                pack_xmm(vm,ux.UC_X86_REG_XMM12,a)
                start,stop=0xC2BA93,0xC2E8C7;expected=decoder.normalize_xyz(a);output=stack;num=1;last=stack
            elif op=='2D':
                if i==0:a[:]=0
                elif i==1:a[:]=[0,0,0,2] # w must participate in length.
                vm.mem_write(stack,a.tobytes());top=stack
                pack_xmm(vm,ux.UC_X86_REG_XMM12,a)
                start,stop=0xC2C090,0xC2E8C7;expected=decoder.length4(a);output=stack;num=1;last=stack
            elif op=='57':
                vm.mem_write(stack,np.stack([p1,q1,b]).tobytes());top=stack+32
                pack_xmm(vm,ux.UC_X86_REG_XMM12,b)
                start,stop=0xC2D934,0xC2E8C7;expected=np.stack([p1.copy(),q1]);expected[0,:3]+=b[:3];output=stack;num=2;last=stack+16
            elif op=='33':
                # Start after original normalize-axis and two external CRT calls.
                # This proves its unmodified quaternion/vector SSE tail only.
                axis=decoder.normalize_xyz(b)
                half=np.float32(np.float32(b[3]*np.float32(6.2831854820251465))*np.float32(.5))
                sine=np.float32(np.sin(half));cosine=np.float32(np.cos(half))
                vm.mem_write(stack,a.tobytes());top=stack
                pack_xmm(vm,ux.UC_X86_REG_XMM6,axis)
                pack_xmm(vm,ux.UC_X86_REG_XMM11,[sine,0,0,0])
                pack_xmm(vm,ux.UC_X86_REG_XMM0,[cosine,0,0,0])
                q=np.r_[axis[:3]*sine,cosine].astype(np.float32)
                start,stop=0xC2C66B,0xC2E8C0;expected=np.r_[decoder.rotate_xyz(q,a),np.float32(0)];output=stack;num=1;last=stack
            else:
                # Reuse proven 5D axis-angle interface. The supplied delta is a
                # fixture; no substitute sin/cos is inserted into native code.
                vm.mem_write(stack,np.stack([p1,q1,p0,q0,a,b]).tobytes());top=stack+80
                vm.mem_write(rbp+0x440,delta.tobytes())
                start,stop=0xC2DACD,0xC2E8BB
                expected=decoder.transform_reference_rotation(np.stack([p1,q1]),np.stack([p0,q0]),delta,True)
                output=stack;num=2;last=stack+16
            vm.reg_write(ux.UC_X86_REG_RDI,top)
            vm.emu_start(BASE+start,BASE+stop,count=1500)
            actual=rows(vm,output,num).reshape(expected.shape)
            diff=float(np.max(np.abs(actual-expected)));error=max(error,diff)
            need(np.allclose(actual,expected,rtol=4e-6,atol=4e-6),f'{op} native arithmetic case{i} mismatch {actual} versus {expected}, {diff}')
            need(vm.reg_read(ux.UC_X86_REG_RDI)==last,f'{op} native stack width mismatch')
            cases.append(dict(opcode=op,case=i,inputs=dict(a=a.tolist(),b=b.tolist(),p1=p1.tolist(),q1=q1.tolist(),p0=p0.tolist(),q0=q0.tolist(),delta=delta.tolist()),native=actual.tolist(),reference=expected.tolist(),max_abs_error=diff))
            count+=1
        checks.append(dict(opcode=op,cases=count,max_abs_error=error,scope='full arithmetic handler without dispatch' if op in ('0E','1F','2D','57') else 'original arithmetic tail with explicit already-normalized/trig or delta fixture; not CRT sin/cos execution'))
    write(out/'native_cases.json',cases)
    return dict(constant_writers=writers,checks=checks,external_trig_executed=False,full_vm_dispatch_executed=False,
                exceptional_nan_overflow_denormal_domain_verified=False,source_consumers_searched=False)


def run(out,prior,reuse_math=None):
    need(not out.exists(),'Fresh output required; previous evidence is immutable')
    frozen=ref(_project_path(ROOT/'tools/weapon_pipeline/particle_curves.py'))
    n=CurrentNativeIndex();need(n.sha256==decoder.IMAGE_SHA256,'Current image differs')
    tab=struct.unpack_from('<97I',n.image,decoder.DISPATCH_TABLE_RVA)
    for op,a in decoder.HANDLERS.items():need(tab[op]==a,f'Wrong current particle dispatch{op:02X}')
    out.mkdir(parents=True)
    artifacts=[];rip=[]
    for name,(a,z) in RANGES.items():
        raw=n.image[a:z];(out/(name+'.bin')).write_bytes(raw)
        ins=list(n.md.disasm(raw,BASE+a))
        (out/(name+'.asm')).write_text('\n'.join(f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}' for i in ins)+'\n',encoding='utf8')
        artifacts.append(dict(name=name,start_rva=f'{a:08X}',end_exclusive_rva=f'{z:08X}',sha256=sha(raw)))
        for i in ins:
            for operand in i.operands:
                if operand.type==cx.X86_OP_MEM and operand.mem.base==cx.X86_REG_RIP:
                    at=i.address+i.size+operand.mem.disp-BASE
                    rip.append(dict(instruction_rva=f'{i.address-BASE:08X}',target_rva=f'{at:08X}',raw16=n.image[at:at+16].hex()))
    math=arithmetic(n,out,('2D',) if reuse_math else ('0E','1F','2D','57','33','5A'))
    if reuse_math:
        earlier=json.loads(reuse_math.read_text(encoding='utf8'))
        need(earlier['image']['sha256']==n.sha256,'Prior arithmetic image differs')
        need({r['opcode'] for r in earlier['arithmetic']['checks']}=={'0E','1F','57','33','5A'},'Prior arithmetic scope differs')
        math['reused_six_opcode_evidence']=ref(reuse_math)
        math['prior_original_handlers_reexecuted']=False
    proof_path=EV/'shield_second_program_run1/native_5d_evidence/run3/opcode_5d_evidence.json'
    proof=json.loads(proof_path.read_text(encoding='utf8'))
    need(proof['status']=='PASS_current_original_5d_SSE_tail_only' and proof['input_image']['sha256']==n.sha256,'Existing5D proof differs')
    for c in proof['cases']:
        one=np.stack([c['slot1']['position'],c['slot1']['quaternion']]);zero=np.stack([c['slot0']['position'],c['slot0']['quaternion']])
        actual=decoder.transform_reference_rotation(one,zero,c['explicit_delta_quaternion'],False)
        need(np.allclose(actual[1],c['native_output_quaternion'],rtol=4e-6,atol=4e-6),'5D archived original-tail correspondence differs')
    math['opcode_5d_archived_proof']=ref(proof_path);math['opcode_5d_reused_native_cases']=len(proof['cases'])
    math['opcode_5d_reexecuted']=False
    previous=json.loads(prior.read_text(encoding='utf8'));programs=[];counts=Counter()
    for row in previous['programs']:
        p=_project_path(Path(row['source']['path']));raw=p.read_bytes();need(ref(p)==row['source'],'Frozen program source changed '+str(p))
        r=dict(tag=row['tag'],source=row['source'],previous_failure=row.get('failure'),production_admitted=False)
        try:
            decoded=decoder.decode(raw);output=out/'decoded';output.mkdir(exist_ok=True)
            dest=output/(row['tag']+'.json');write(dest,decoded)
            ops=Counter(t['op'] for t in terms(decoded));counts.update(ops)
            r.update(decoded=True,output=ref(dest),ast_operations=dict(ops),external_inputs_supplied=False)
        except Exception as exc:r.update(decoded=False,failure=str(exc))
        programs.append(r)
    need(frozen==ref(_project_path(ROOT/'tools/weapon_pipeline/particle_curves.py')),'Shared decoder changed during audit')
    report=dict(schema=1,source_version=decoder.SOURCE_VERSION,tool=ref(__file__),decoder=ref(decoder.__file__),
        image=ref(n.path),particle_dispatch_table_rva=f'{decoder.DISPATCH_TABLE_RVA:08X}',
        particle_dispatch_table_sha256=sha(n.image[decoder.DISPATCH_TABLE_RVA:decoder.DISPATCH_TABLE_RVA+388]),
        handlers={f'{op:02X}':dict(rva=f'{rva:08X}',operand_bytes=0,**AST[f'{op:02X}']) for op,rva in decoder.HANDLERS.items()},
        artifacts=artifacts,rip_references=rip,arithmetic=math,previous_batch=ref(prior),programs=programs,
        decoded=sum(p['decoded'] for p in programs),total=len(programs),ast_operation_totals=dict(counts),
        shared_decoder_unchanged=frozen,production_modified=False,game_run=False,gpu_compile_run=False,
        boundaries=['Configured particle ownership is retained from the existing locked inventory, not reattributed here.',
        'No host scalar/channel/bank/transform provider is supplied or inferred.',
        'CPU expression AST decode is not a GPU particle stream/emitter/phase/live binding or visual acceptance.',
        'Native original arithmetic checks are finite controlled fixtures; exceptional domains and external CRT trig remain unverified.'])
    write(out/'receipt.json',report)
    (out/'README.md').write_text('# Solar CPU opcode extension, 245048\n\n'
        +f"Decoded {report['decoded']}/{report['total']} original programs. Prior unsupported programs: {sum(bool(p['previous_failure']) for p in programs)}.\n\n"
        +'Seven exact particle-VM opcodes are supported; each has zero immediate bytes. Direct original handler bytes, arithmetic tails, RIP constants and controlled native-emulator receipts are retained. 5D reuses its archived proof rather than rerunning it. When --reuse-math is used, only newly encountered 2D is executed and the earlier six-opcode proof is linked unchanged.\n\n'
        +'2D length includes all four lanes with pairwise sum (x*x+z*z)+(y*y+w*w), broadcasting the result; this differs from 1F normalize-by-XYZ. Its finite zero-length native mask is retained.\n\n'
        +'33 uses axis.xyz and axis.w turns; 5A/5D use separate axis and turns.x. 5A position.w becomes 1 and reference position.w participates through its reciprocal. The original negative-conjugate quaternion sign and non-normalization are retained.\n\n'
        +'No transformation/host bank provider, GPU stream, native emission dispatch, gameplay phase or Minecraft renderer was bound. No production code, shared decoder, previous records, game or Gradle was changed or run.\n',encoding='utf8')
    print(json.dumps(dict(output=str(out),decoded=report['decoded'],total=report['total'],failures=[dict(tag=p['tag'],failure=p.get('failure')) for p in programs if not p['decoded']],native_checks=math['checks']),indent=2))


if __name__=='__main__':
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--previous-batch',type=Path,default=EV/'solar_element_cpu_programs_run2/batch_receipt.json')
    ap.add_argument('--reuse-math',type=Path,help='Prior six-opcode receipt: only execute newly encountered 2D and link prior math evidence')
    a=ap.parse_args();run(a.out.resolve(),a.previous_batch.resolve(),a.reuse_math.resolve() if a.reuse_math else None)
