"""Compare the bit codec with the original FA3340 for exact4B fixtures.

No manager object or live scalar is reconstructed. Only the allowed+2C0 four
bytes exist as a declared fixture; all other reads outside original image and
written stack stop. Original953D386 executes without return/API substitution.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
sys.dont_write_bytecode=True
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/p)) for p in ('build/weapon-tools/python','tools/weapon_pipeline')]
import unicorn as uc
from unicorn import x86_const as x
from divinity_current_native_index import CurrentNativeIndex,BASE
from ability_scalar_codec import decode_bits,encode_bits

IMAGE='build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
IMAGE_SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'


def ref(path):
    p=_project_path(Path(path)).resolve();b=p.read_bytes()
    return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())


def need(v,m):
    if not v:raise ValueError(m)


def run(out):
    need(not out.exists(),'Refuse existing output')
    n=CurrentNativeIndex(_project_path(ROOT/IMAGE),IMAGE_SHA)
    # These two exact executed instructions are the original key's only reads.
    checks={0x8D28743:'mov eax, dword ptr [rip - 0x2ca1a95]',
            0x5788B2E:'xor eax, dword ptr [rip + 0x2601771]'}
    key_inputs=[]
    for a,text in checks.items():
        i=next(n.md.disasm(n.image[a:a+15],BASE+a,count=1))
        need(i.mnemonic+' '+i.op_str==text,'Key source instruction changed')
        address=i.address+i.size+i.operands[1].mem.disp-BASE
        value=struct.unpack_from('<I',n.image,address)[0]
        key_inputs.append(dict(instruction_rva=f'{a:08X}',rva=f'{address:08X}',raw4_hex=n.image[address:address+4].hex(),value_u32=f'{value:08X}'))
    key=int(key_inputs[0]['value_u32'],16)^int(key_inputs[1]['value_u32'],16)
    out.mkdir(parents=True)
    u=uc.Uc(uc.UC_ARCH_X86,uc.UC_MODE_64)
    u.mem_map(BASE,(len(n.image)+4095)&~4095);u.mem_write(BASE,n.image)
    u.mem_protect(BASE,(len(n.image)+4095)&~4095,uc.UC_PROT_READ|uc.UC_PROT_EXEC)
    stack,stop,obj=0x200000000,0x300000000,0x400000000
    u.mem_map(stack,0x100000);u.mem_map(stop,4096);u.mem_map(obj,4096)
    names=('RAX','RBX','RCX','RDX','RSI','RDI','RBP','R8','R9','R10','R11','R12','R13','R14','R15')
    state={};results=[];first_trace=None;path_signature=None
    def code(v,a,size,_):
        if a==stop:state['returned']=True;v.emu_stop();return
        if not BASE<=a<a+size<=BASE+len(n.image):
            state['refused'].append(dict(kind='code',address=hex(a)));v.emu_stop();return
        b=bytes(v.mem_read(a,size));i=next(n.md.disasm(b,a),None)
        state['trace'].append(dict(rva=f'{a-BASE:08X}',raw_hex=b.hex(),instruction=i.mnemonic+' '+i.op_str))
        if i.mnemonic in ('rdtsc','rdtscp','rdrand','rdseed','cpuid','syscall','sysenter','int'):
            state['refused'].append(dict(kind='environment',instruction=i.mnemonic));v.emu_stop()
    def read(v,access,a,size,value,_):
        if BASE<=a<a+size<=BASE+len(n.image):
            if a-BASE>=0x215C000:state['image_reads'].append(dict(rva=f'{a-BASE:08X}',bytes=size))
            return
        if obj+0x2C0<=a<a+size<=obj+0x2C4:
            state['fixture_reads'].append(dict(offset=a-obj,bytes=size));return
        if stack<=a<a+size<=stack+0x100000 and all(p in state['written'] for p in range(a,a+size)):return
        state['refused'].append(dict(kind='read',address=hex(a),bytes=size));v.emu_stop()
    def write(v,access,a,size,value,_):
        if stack<=a<a+size<=stack+0x100000:state['written'].update(range(a,a+size));return
        state['refused'].append(dict(kind='write',address=hex(a),bytes=size));v.emu_stop()
    u.hook_add(uc.UC_HOOK_CODE,code);u.hook_add(uc.UC_HOOK_MEM_READ,read);u.hook_add(uc.UC_HOOK_MEM_WRITE,write)
    fixtures=sorted({0,0xFFFFFFFF,0x3F800000,0x7FC00001,0x80000000,*[1<<i for i in range(32)]})
    for poison in (0xA5,0x5A):
        for raw in fixtures:
            state.clear();state.update(trace=[],refused=[],written=set(),fixture_reads=[],image_reads=[],returned=False)
            u.mem_write(stack,bytes([poison])*0x100000);rsp=stack+0x80008
            u.mem_write(rsp,struct.pack('<Q',stop));state['written'].update(range(rsp,rsp+8))
            u.mem_write(obj,bytes([poison])*4096);u.mem_write(obj+0x2C0,struct.pack('<I',raw))
            for ordinal,name in enumerate(names):u.reg_write(getattr(x,'UC_X86_REG_'+name),obj if name=='RCX' else 0x500000000+ordinal*0x1000000)
            for i in range(16):u.reg_write(getattr(x,'UC_X86_REG_XMM'+str(i)),int.from_bytes(bytes([poison])*16,'little'))
            u.reg_write(x.UC_X86_REG_RSP,rsp);u.reg_write(x.UC_X86_REG_EFLAGS,0x202)
            u.emu_start(BASE+0xFA3340,stop,count=20000)
            # Unicorn's until address stops before invoking the code hook.
            state['returned']=u.reg_read(x.UC_X86_REG_RIP)==stop
            need(state['returned'] and not state['refused'],'Original scalar getter needed unprovided input')
            actual=u.reg_read(x.UC_X86_REG_XMM0)&0xFFFFFFFF
            need(actual==decode_bits(raw,key),'Native getter/formula mismatch')
            need(encode_bits(actual,key)==raw,'Codec is not an exact inverse')
            need(state['fixture_reads']==[dict(offset=0x2C0,bytes=4)],'Unexpected object reads')
            need({int(t['rva'],16) for t in state['image_reads']}=={int(t['rva'],16) for t in key_inputs},'Extra runtime-state input')
            signature=[(t['rva'],t['raw_hex']) for t in state['trace']]
            if first_trace is None:first_trace=list(state['trace']);path_signature=signature
            need(signature==path_signature,'Getter control path depends on fixture/poison')
            need(u.reg_read(x.UC_X86_REG_R8D)==0x91EE5D6E,'Changed caller-saved R8D result')
            results.append(dict(poison=f'{poison:02X}',stored_u32=f'{raw:08X}',decoded_u32=f'{actual:08X}',
                reencoded_u32=f'{encode_bits(actual,key):08X}',instructions=len(signature),R8D='91EE5D6E'))
    trace=out/'original_getter_trace.json';trace.write_text(json.dumps(first_trace,indent=2)+'\n',encoding='utf8')
    functions=[]
    for a in (0xFA3340,):
        p=out/f'{a:08X}.owned.asm';parts=n.dump(a,p)
        functions.append(dict(entry=f'{a:08X}',asm=ref(p),parts=[dict(start=f'{a:08X}',end_exclusive=f'{z:08X}',sha256=hashlib.sha256(n.image[a:z]).hexdigest()) for a,z,w in parts]))
    report=dict(status='PASS_original_scalar_getter_bit_codec',tool=ref(__file__),
        codec=ref(_project_path(Path(__file__)).with_name('ability_scalar_codec.py')),image=ref(_project_path(ROOT/IMAGE)),original_functions=functions,
        key_inputs=key_inputs,offline_bootstrap_key_u32=f'{key:08X}',original_trace=ref(trace),
        fixtures=results,unique_inputs=len(fixtures),native_runs=len(results),
        algebra=dict(input='V=stored XOR explicit_key; H=V>>16; L=V&FFFF',
            decoded='((H XOR D72D)<<16) | (H XOR L XOR4AC5)',
            encoded='(((decoded_high XOR D72D)<<16) | (decoded_low XOR decoded_high XOR9DE8)) XOR explicit_key',
            derivation='Fixed original instructions use movzx/xor/rol16/ror16; fixed state branch sequence is identical for every fixture and both poisons. Exact inverse holds algebraically for every32-bit payload.'),
        meaning='FA3340 decodes an encoded DWORD at component+2C0 into XMM0; raw2C0 is not direct float32. It clobbers caller-saved R8D to91EE5D6E. No live scalar or gameplay name is inferred.',
        boundaries=dict(fixture_only_four_component_bytes=True,full_manager_or_actor_model=False,
            original953D386_executed=True,no_API_or_callee_return_stub=True,no_image_write=True,
            bootstrap_key_is_live_game_key=False,actual_scalar_value=False,
            input_or_parameter47_publication=False,release_or_damage_event=False,MOD_changed=False))
    dest=out/'ability_scalar_codec_contract.json';dest.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=ref(dest),fixtures=len(results),unique_inputs=len(fixtures),key=f'{key:08X}',live_value=False)))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);run(p.parse_args().out.resolve())
