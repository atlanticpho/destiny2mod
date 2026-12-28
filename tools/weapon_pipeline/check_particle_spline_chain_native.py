"""Check Spline8ConstChain against the preserved, unmodified original CPU VM.

Latest opcode 47 / old opcode 39 are named Spline8ConstChain by the current
Charm enums. Arithmetic oracle is build 86657's original helper 3B7750; this
does not execute a latest game binary, supply host inputs or establish dispatch.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
import sys
from pathlib import Path

import numpy as np
from particle_curves import Machine, decode

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/mobility-python')))
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64
from unicorn.x86_const import UC_X86_REG_RCX,UC_X86_REG_RDX,UC_X86_REG_R8,UC_X86_REG_R9,UC_X86_REG_RSP,UC_X86_REG_RBP,UC_X86_REG_RBX,UC_X86_REG_RDI,UC_X86_REG_RSI,UC_X86_REG_XMM12


def walk(node):
    yield node
    if 'arg' in node:yield from walk(node['arg'])
    for child in node.get('args',[]):yield from walk(child)


def check(evidence):
    evidence=_project_path(Path(evidence));evidence.mkdir(parents=True,exist_ok=True)
    uc=Uc(UC_ARCH_X86,UC_MODE_64);sources=[]
    for name,address in [('text-1000.bin',0x1000),('rdata.bin',0x1b91000),('data.bin',0x1f11000)]:
        data=(_project_path(ROOT/'build/native-d2-probe'/name)).read_bytes()
        uc.mem_map(address,(len(data)+4095)//4096*4096);uc.mem_write(address,data)
        sources.append(dict(file=name,sha256=hashlib.sha256(data).hexdigest()))
    # Original VM dispatch table and direct helper call establish two inputs.
    original=(_project_path(ROOT/'build/native-d2-probe/text-1000.bin')).read_bytes()
    assert struct.unpack_from('<I',original,0x1274590-0x1000+0x39*4)[0]==0x127332f
    call=original[0x127334b-0x1000:0x1273350-0x1000]
    assert call[0]==0xe8 and 0x1273350+struct.unpack_from('<i',call,1)[0]==0x3b7750
    scratch=0x10000000;uc.mem_map(scratch,0x40000)
    machine=Machine(dict(defaults=[],descriptors=[],stages=[]),{},123)
    rng=np.random.default_rng(470039);coefficient_sets=[];programs=[]
    audit=json.loads((_project_path(ROOT/'build/weapon-followup-20261007/ntte-owned-effects/owned-effect-audit.json')).read_text(encoding='utf-8'))
    for tag in ['80CF6CEC','812037B6','812037B9','812037BF','80CF2ECC']:
        path=next(p for p in [
            _project_path(ROOT/'build/weapon-followup-20261007/ntte-owned-effects/owned-programs/raw'/(tag+'.bin')),
            _project_path(Path(audit['source_root']))/'source/fire_effects/raw'/(tag+'.bin')] if p.exists())
        blob=path.read_bytes();program=decode(blob)
        curves=[(stage_index,row['offset'],n) for stage_index,stage in enumerate(program['stages'])
                for row in stage for n in walk(row['expression']) if n['op']=='spline8_chain']
        assert curves,'Expected original chain curve '+tag
        for stage,offset,n in curves:coefficient_sets.append((tag,np.asarray(n['constants'],np.float32)))
        programs.append(dict(program=tag,source_sha256=hashlib.sha256(blob).hexdigest(),
            chain_curves=[dict(stage=s,store_offset=o,expression=n) for s,o,n in curves],decoded=program))
    for i in range(100):
        c=rng.uniform(-2,2,(10,4)).astype(np.float32)
        c[8:]=np.sort(rng.uniform(0,1,8)).astype(np.float32).reshape(2,4)
        coefficient_sets.append((f'random-{i}',c))
    count=0;max_error=0.;fallback_checks=0;per_lane_checks=0;fixtures=[]
    def native_chain(c,x,fallback):
        out=scratch;prior=scratch+16;inp=scratch+32;coeff=scratch+48
        stack=scratch+0x2fff8;stop=scratch+0x30000
        uc.mem_write(prior,fallback.tobytes());uc.mem_write(inp,x.tobytes());uc.mem_write(coeff,c.tobytes())
        uc.mem_write(stack,struct.pack('<Q',stop));uc.mem_write(stack+0x28,struct.pack('<I',0))
        for reg,value in [(UC_X86_REG_RCX,out),(UC_X86_REG_RDX,prior),(UC_X86_REG_R8,inp),
                          (UC_X86_REG_R9,coeff),(UC_X86_REG_RSP,stack)]:uc.reg_write(reg,value)
        uc.emu_start(0x3b7750,stop,count=2000)
        return np.frombuffer(uc.mem_read(out,16),dtype='<f4').copy()
    def native_spline4(c,x):
        coeff=scratch+0x1000;code=scratch+0x1500;frame=scratch+0x2000;out=scratch+0x4000
        uc.mem_write(coeff,c.tobytes());uc.mem_write(code,bytes([0x37,0]))
        for reg,value in [(UC_X86_REG_RBX,coeff),(UC_X86_REG_RSI,code),(UC_X86_REG_RBP,frame),
                          (UC_X86_REG_RDI,out),(UC_X86_REG_XMM12,int.from_bytes(x.tobytes(),'little'))]:uc.reg_write(reg,value)
        uc.emu_start(0x1273256,0x12731c6,count=2000)
        return np.frombuffer(uc.mem_read(out,16),dtype='<f4').copy()
    for set_index,(label,c) in enumerate(coefficient_sets):
        knots=c[8:].reshape(-1)
        values=[np.full(4,x,np.float32) for x in [-.1,0,.25,.5,1,1.1]]
        for knot in knots:
            values.extend(np.full(4,x,np.float32) for x in [np.nextafter(knot,np.float32(-np.inf)),knot,np.nextafter(knot,np.float32(np.inf))])
        values.extend(rng.uniform(-.2,1.2,(20,4)).astype(np.float32))
        values.append(np.full(4,np.nan,np.float32))
        for x in values:
            fallback=rng.uniform(-100,100,4).astype(np.float32)
            native=native_chain(c,x,fallback)
            expression=dict(op='spline8_chain',constants=c.tolist(),args=[
                dict(op='constant',value=fallback.tolist()),dict(op='constant',value=x.tolist())])
            actual=machine.evaluate(expression)
            # Bit-exact comparisons also catch XOR selection, NaN comparisons,
            # the non-scalar fallback and accidental use of sum reduction.
            np.testing.assert_array_equal(actual.astype(np.float32).view(np.uint32),native.view(np.uint32),
                err_msg=f'{label}, x={x}, fallback={fallback}')
            finite=np.isfinite(native)&np.isfinite(actual)
            if finite.any():max_error=max(max_error,float(np.max(np.abs(actual[finite]-native[finite]))))
            count+=1
            if not x[0]>=c[8,0]:fallback_checks+=1
            if not np.all(x==x[0]):per_lane_checks+=1
            if np.all(np.isfinite(x)):
                fixtures.append(dict(coefficient_set=set_index,input=x.tolist(),fallback=fallback.tolist(),
                                     expected_bits=native.view(np.uint32).tolist()))
    # Validate the preceding original Spline4 too, including arbitrary lanes.
    spline4_cases=0;closed_cases=[]
    for p in programs:
        for row in p['chain_curves']:
            chain=row['expression']
            def close(n,age):
                n=dict(n)
                if n['op']=='read':
                    assert n['address']==[1,2,7]
                    return dict(op='constant',value=[float(age)]*4)
                if 'arg' in n:n['arg']=close(n['arg'],age)
                if 'args' in n:n['args']=[close(child,age) for child in n['args']]
                return n
            for age in np.linspace(-.1,1.1,97,dtype=np.float32):
                expression=close(chain,age)
                first=next(n for n in walk(expression['args'][0]) if n['op']=='spline4')
                x=machine.evaluate(first['arg']).astype(np.float32)
                fallback=native_spline4(np.asarray(first['constants'],np.float32),x)
                first_actual=machine.evaluate(first).astype(np.float32)
                np.testing.assert_array_equal(first_actual.view(np.uint32),fallback.view(np.uint32))
                expected=native_chain(np.asarray(chain['constants'],np.float32),x,fallback)
                actual=machine.evaluate(expression).astype(np.float32)
                np.testing.assert_array_equal(actual.view(np.uint32),expected.view(np.uint32))
                closed_cases.append(dict(program=p['program'],age=float(age),expression=expression,expected_bits=expected.view(np.uint32).tolist()))
                spline4_cases+=1
    for case in range(100):
        c=rng.uniform(-2,2,(5,4)).astype(np.float32);c[4]=np.sort(rng.uniform(0,1,4))
        for x in rng.uniform(-.2,1.2,(20,4)).astype(np.float32):
            native=native_spline4(c,x);actual=machine.evaluate(dict(op='spline4',constants=c.tolist(),arg=dict(op='constant',value=x.tolist()))).astype(np.float32)
            np.testing.assert_array_equal(actual.view(np.uint32),native.view(np.uint32));spline4_cases+=1
    result=dict(source_build=86657,source_snapshots=sources,old_opcode='39',latest_opcode='47',
        old_handler_rva='0x127332F',helper_rva='0x3B7750',operation='spline8_chain',
        interface=dict(constants='10 float4',args=['fallback float4','curve input float4'],
                       result='fallback before first knot, otherwise selected cubic scalar broadcast'),
        cases=count,coefficient_sets=len(coefficient_sets),fallback_cases=fallback_checks,
        per_lane_input_cases=per_lane_checks,max_abs_error=max_error,comparison='all four float32 bit patterns equal',
        spline4_original_handler_rva='0x1273256',spline4_cases=spline4_cases,source_composite_cases=len(closed_cases),
        scope='Original CPU arithmetic and old dispatch; latest mapping from named enums and source stack layout. No host input, emitter dispatch or visual acceptance.',
        programs=programs)
    (evidence/'spline8-chain-native-check.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    (evidence/'spline-chain-java-fixtures.json').write_text(json.dumps(dict(
        coefficient_sets=[dict(label=label,constants=c.tolist()) for label,c in coefficient_sets],
        cases=fixtures,source_composites=closed_cases),separators=(',',':'))+'\n',encoding='utf-8')
    print(json.dumps({k:v for k,v in result.items() if k not in ('programs','source_snapshots')}))


if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('--evidence',type=Path,default=_project_path(ROOT/'build/weapon-followup-20261007/ntte-repair'))
    check(parser.parse_args().evidence)
