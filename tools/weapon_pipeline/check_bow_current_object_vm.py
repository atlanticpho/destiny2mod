"""Current 245048 object VM/0x47 arithmetic oracle; no old image or handlers.

Executes the unmodified current VM and its shared chain helper in Unicorn.
Only the current security-cookie helper is skipped. Inputs are controlled
float4 fixtures, not proof that their original gameplay producer is recovered.
"""
import argparse
import struct
from pathlib import Path
import numpy as np
import unicorn as uc
from unicorn import x86_const as x
from divinity_current_native_index import CurrentNativeIndex,BASE
from source_object_channels import load,decode
from source_motion import write,sha
from check_bow_arrow_lifecycle_gpu import f32

VM=0x443750;TABLE=0x446690;CHAIN=0xc2ebb0


class ObjectOracle:
    def __init__(self,index):
        self.index=index;self.u=uc.Uc(uc.UC_ARCH_X86,uc.UC_MODE_64)
        self.u.mem_map(BASE,(len(index.image)+4095)&~4095);self.u.mem_write(BASE,index.image)
        self.heap=0x10000000;self.stack=0x20000000;self.stop=0x30000000
        for p in [self.heap,self.stack,self.stop]:self.u.mem_map(p,0x10000)
        def hook(u,address,size,data):
            if address==BASE+0x1aae150:
                rsp=u.reg_read(x.UC_X86_REG_RSP);target=struct.unpack('<Q',u.mem_read(rsp,8))[0]
                u.reg_write(x.UC_X86_REG_RSP,rsp+8);u.reg_write(x.UC_X86_REG_RIP,target)
        self.u.hook_add(uc.UC_HOOK_CODE,hook)
    def program(self,code,constants,inputs):
        h=self.heap;c=h+0x1000;k=h+0x2000;inp=h+0x4000;out=h+0x5000
        header=bytearray(0x40);struct.pack_into('<I',header,0,len(code));struct.pack_into('<q',header,8,c-16-h-8)
        struct.pack_into('<q',header,0x18,k-16-h-0x18)
        self.u.mem_write(h,bytes(header));self.u.mem_write(c,code);self.u.mem_write(k,np.asarray(constants,'<f4').tobytes())
        self.u.mem_write(inp,np.asarray(inputs,'<f4').tobytes());self.u.mem_write(out,bytes(16))
        rsp=self.stack+0xf008;self.u.mem_write(rsp,struct.pack('<Q',self.stop))
        for reg,value in [(x.UC_X86_REG_RSP,rsp),(x.UC_X86_REG_RCX,h),(x.UC_X86_REG_RDX,inp),(x.UC_X86_REG_R8,inp),(x.UC_X86_REG_R9,out)]:self.u.reg_write(reg,value)
        self.u.emu_start(BASE+VM,self.stop,count=30000)
        if self.u.reg_read(x.UC_X86_REG_RIP)!=self.stop:raise ValueError('Current object VM did not return')
        return np.frombuffer(self.u.mem_read(out,16),'<f4').copy()


def walk(node):
    yield node
    if 'arg'in node:yield from walk(node['arg'])
    for n in node.get('args',[]):yield from walk(n)


def run(roots,out):
    out=Path(out);out.mkdir(parents=True,exist_ok=True);index=CurrentNativeIndex();oracle=ObjectOracle(index)
    expected={0x28:0x4449c7,0x45:0x44616d,0x46:0x44620d,0x47:0x446235,0x4a:0x4464ff,0x4c:0x446560}
    handlers={}
    for opcode,rva in expected.items():
        if struct.unpack_from('<I',index.image,TABLE+opcode*4)[0]!=rva:raise ValueError('Changed current object dispatch')
        handlers[f'{opcode:02X}']=dict(rva=f'{rva:08X}')
    call=index.image[0x446252:0x446257]
    if call[0]!=0xe8 or 0x446257+struct.unpack_from('<i',call,1)[0]!=CHAIN:raise ValueError('Changed current chain call')
    for address in [VM,CHAIN,0xc2efe0]:index.dump(address,out/f'current-{address:08X}.asm')
    rng=np.random.default_rng(24504847);sets=[];programs=[];cases=[];finite_fixtures=[]
    for root in roots:
        rows=[g['channels']['D9ED22AC'] for g in load(root) if 'D9ED22AC'in g['channels']]
        if len(rows)!=1:raise ValueError('Ambiguous owned D9ED22AC')
        row=rows[0];ast=decode(bytes.fromhex(row['bytecode']),row['constants'],row['inputs'])
        chain=[n for n in walk(ast) if n['op']=='spline8_chain']
        sets.extend((str(root),np.asarray(n['constants'],'f4')) for n in chain)
        programs.append(dict(root=str(root),channel=row['hash'],bytecode=row['bytecode'],constants=row['constants'],inputs=row['inputs'],expression=ast))
    for i in range(64):
        c=rng.uniform(-2,2,(10,4)).astype('f4');c[8:]=np.sort(rng.uniform(0,1,8)).astype('f4').reshape(2,4);sets.append((f'random-{i}',c))
    fallback_cases=0;vector_cases=0;ordinary_curve_cases=0
    for label,c in sets:
        values=[np.full(4,v,'f4') for v in [-.1,0,.25,.5,1,1.1,np.nan]]
        for knot in c[8:].reshape(-1):values.extend(np.full(4,v,'f4') for v in [np.nextafter(knot,np.float32(-np.inf)),knot,np.nextafter(knot,np.float32(np.inf))])
        values.extend(rng.uniform(-.2,1.2,(24,4)).astype('f4'))
        for v in values:
            fallback=rng.uniform(-20,20,4).astype('f4');constants=np.vstack((c,fallback,v))
            code=bytes([0x42,10,0x42,11,0x47,0,0x4c,0]);ast=decode(code,constants.tolist(),[])
            native=oracle.program(code,constants,[])
            with np.errstate(all='ignore'):actual=f32(ast,{})
            np.testing.assert_array_equal(actual.view('u4'),native.view('u4'),err_msg=f'{label}, x={v}, prior={fallback}')
            fallback_cases+=int(not v[0]>=c[8,0]);vector_cases+=int(not np.all(v==v[0]));cases.append(dict(label=label,input_bits=v.view('u4').tolist(),fallback_bits=fallback.view('u4').tolist(),expected_bits=native.view('u4').tolist()))
            if np.all(np.isfinite(v))and np.all(np.isfinite(native)):
                finite_fixtures.append(dict(expression=ast,inputs={},expected_bits=native.view('u4').tolist()))
            if np.all(np.isfinite(v)):
                for opcode,curve in [(0x45,np.vstack((c[:4],c[8]))),(0x46,c)]:
                    constants=np.vstack((curve,v));code=bytes([0x42,len(curve),opcode,0,0x4c,0])
                    ast=decode(code,constants.tolist(),[]);native=oracle.program(code,constants,[])
                    with np.errstate(all='ignore'):actual=f32(ast,{})
                    np.testing.assert_array_equal(actual.view('u4'),native.view('u4'),err_msg=f'Current ordinary curve {opcode:X}, {label}, {v}')
                    ordinary_curve_cases+=1
                    if np.all(np.isfinite(native)):finite_fixtures.append(dict(expression=ast,inputs={},expected_bits=native.view('u4').tolist()))
    composite_cases=0
    for program in programs:
        ast=program['expression'];code=bytes.fromhex(program['bytecode']);constants=program['constants']
        for fraction in np.linspace(0,1,129,dtype='f4'):
            for cancel in [0,1]:
                inputs={k:np.full(4,v,'f4') for k,v in zip(program['inputs'],[fraction,cancel])}
                native=oracle.program(code,constants,list(inputs.values()));actual=f32(ast,inputs)
                np.testing.assert_array_equal(actual.view('u4'),native.view('u4'),err_msg=f'Owned D9ED {program["root"]}, {fraction}, {cancel}')
                composite_cases+=1
                finite_fixtures.append(dict(expression=ast,inputs={k:v.tolist()for k,v in inputs.items()},expected_bits=native.view('u4').tolist()))
    splat_cases=0
    for v in rng.uniform(-10,10,(100,4)).astype('f4'):
        native=oracle.program(bytes([0x42,0,0x28,0x4c,0]),[v],[])
        np.testing.assert_array_equal(native.view('u4'),np.full(4,v[0],'f4').view('u4'));splat_cases+=1
    report=dict(status='passed',current_image_sha256=index.sha256,vm_rva=f'{VM:08X}',dispatch_table_rva=f'{TABLE:08X}',handlers=handlers,
        chain_helper_rva=f'{CHAIN:08X}',chain_helper_sha256=sha(index.image[CHAIN:0xc2ed0e]),chain_cases=len(cases),ordinary_curve_cases=ordinary_curve_cases,fallback_cases=fallback_cases,nonuniform_input_cases=vector_cases,
        owned_composite_cases=composite_cases,splat_x_cases=splat_cases,all_four_f32_bits_equal=True,
        native_instructions_unmodified=True,stubs=['1AAE150 security cookie only'],original_gameplay_producers_verified=False,programs=programs,cases=cases)
    write(out/'report.json',report);write(out/'production-fixtures.json',dict(cases=finite_fixtures))
    print('BOW_CURRENT_OBJECT_VM passed',len(cases),'chain,',composite_cases,'owned composites,',splat_cases,'splat_x');return report


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('roots',nargs='+');p.add_argument('--out',required=True);a=p.parse_args();run(a.roots,a.out)
