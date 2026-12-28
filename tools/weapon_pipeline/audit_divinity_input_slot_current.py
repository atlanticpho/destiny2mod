"""Exact Divinity input-slot extent and original unbound binding guard.

The native guard branch executes without hooks. Resource-cache allocation is
an explicit fixture. This does not construct actor properties or recover FX.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import struct

from unicorn import Uc,UC_ARCH_X86,UC_MODE_64
import unicorn.x86_const as xr
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE,CurrentNativeIndex
from inspect_clips import array

OUT=_project_path(Path('build/divinity-world-cage-20261008/current-effect-consumer/receiver-source'))
RAW=_project_path(Path('build/divinity-world-cage-20261008/components/raw'))


def sha(data):return hashlib.sha256(data).hexdigest()


def execute_unbound_guard(native,component,flag):
    u=Uc(UC_ARCH_X86,UC_MODE_64)
    pages=set()
    def page(rva):
        at=rva&~0xfff
        if at not in pages:
            u.mem_map(BASE+at,0x1000);u.mem_write(BASE+at,native.image[at:at+0x1000]);pages.add(at)
    for rva in (0x1646831,0x1646ace,0x3019600):page(rva)
    heap,stack=0x70000000,0x71000000
    u.mem_map(heap,0x10000);u.mem_map(stack,0x10000)
    cache,tables,source,first,second,bindings=[heap+x for x in (0,0x100,0x1000,0x3000,0x3100,0x3200)]
    source_bytes=bytearray(component)
    source_bytes[0x498+0x10]=flag
    u.mem_write(source,bytes(source_bytes))
    # One decoded resource-cache element. No actor/type/callback stub.
    u.mem_write(BASE+0x3019600,struct.pack('<Q',cache))
    u.mem_write(cache,struct.pack('<Q',tables))
    u.mem_write(tables+8,struct.pack('<Q',source))
    u.mem_write(tables+0x30,struct.pack('<II',len(component),0))
    # Native decoded endpoints retain original target offset/name/ordinal;
    # only the source resource handle is a scratch cache allocation.
    u.mem_write(first,struct.pack('<IIQII',0,0x80809a9f,0x498,0x811c9dc5,2))
    u.mem_write(second,struct.pack('<IIQII',0xffffffff,0xffffffff,0,0x811c9dc5,0xffff))
    u.mem_write(bindings,struct.pack('<QQQQQ',first,0,second,0xffffffffffffffff,0))
    for register,value in ((xr.UC_X86_REG_R12,bindings),(xr.UC_X86_REG_RBP,0),
        (xr.UC_X86_REG_R13,0),(xr.UC_X86_REG_RSI,1),(xr.UC_X86_REG_RSP,stack+0x8000)):
        u.reg_write(register,value)
    # Stop at the next-row boundary, before security-cookie epilogue. This is
    # actual code of the formal guard, not a replacement implementation.
    u.emu_start(BASE+0x1646831,BASE+0x1646b28,count=300)
    return bool(u.reg_read(xr.UC_X86_REG_RSI)&0xff)


def audit():
    native=CurrentNativeIndex();schemas=CurrentSchemaIndex(native)
    component_path=RAW/'80CF2D35.bin';pattern_path=RAW/'80CED382.bin'
    component=component_path.read_bytes();pattern=pattern_path.read_bytes()
    assert sha(component)==json.loads(component_path.with_suffix('.json').read_text(encoding='utf-8-sig'))['sha256'].lower()
    assert sha(pattern)==json.loads(pattern_path.with_suffix('.json').read_text(encoding='utf-8-sig'))['sha256'].lower()
    owner=schemas.schema(0x80808646);slot=schemas.schema(0x80809a9f)
    metadata=int(owner['metadata_rva'],16)
    assert struct.unpack_from('<IQ',native.image,metadata+0x74)==(0x8080012f,11)
    # The base-type descriptor precedes the 11 actual 12-byte members.
    assert struct.unpack_from('<IIII',native.image,metadata+0x80)==(0x811c9dc5,0x80809af4,0,0)
    assert 0x90+11*12==owner['metadata_size']
    fields=[struct.unpack_from('<III',native.image,metadata+0x90+i*12)for i in range(11)]
    input_fields=[dict(name_hash=f'{name:08X}',schema=f'{schema:08X}',offset=offset)
        for name,schema,offset in fields if schema==0x80809a9f]
    assert [r['offset']for r in input_fields]==[0x48,0x68,0x88,0xa8]
    assert slot['declared_value_size']==32
    body=0x410;start=body+input_fields[2]['offset']
    assert start==0x498 and start+slot['declared_value_size']==0x4b8
    assert struct.unpack_from('<I',component,start+0x18)[0]==0x80808607
    assert struct.unpack_from('<IIQ',component,start)==(0x80cf2d35,0x80809a9e,0x1d0)
    assert struct.unpack_from('<IIQ',component,0x1d0)==(0x80cf2d35,0x80809a9f,start)
    assert component[start+0x10]==1
    assert struct.unpack_from('<I',component,0x4b8+0x18)[0]==0x808085ea
    rows=array(pattern,24,56)
    found=[p for p in rows if struct.unpack_from('<IIQ',pattern,p)==(0x80cf2d35,0x80809a9f,start)]
    assert found==[0x298]
    assert struct.unpack_from('<IIQII',pattern,0x298+24)==(0xffffffff,0xffffffff,0,0x811c9dc5,0xffff)
    checks=[]
    def require(rva,mnemonic,operands):
        ins=next(native.md.disasm(native.image[rva:rva+15],BASE+rva))
        assert (ins.mnemonic,ins.op_str)==(mnemonic,operands),(hex(rva),ins.mnemonic,ins.op_str)
        checks.append(dict(rva=f'{rva:08X}',instruction=mnemonic+' '+operands,bytes=native.image[rva:rva+ins.size].hex()))
    for row in ((0xb9f01d,'mov','r13d, dword ptr [rax + 0x18]'),
        (0xb9f090,'mov','rax, qword ptr [rsi + 0x20]'),
        (0xb9f0f1,'call','0x140b9cee0'),(0xb9f108,'lea','rdx, [r14 + 0x18]'),
        (0xb9f13e,'call','0x140b9cee0'),(0xb9f147,'add','r15, 0x38'),
        (0xb9f14f,'add','r12, 0x28'),(0xb9f181,'call','0x1416467f0'),
        (0x1646889,'je','0x141646ace'),(0x1646b1f,'cmp','byte ptr [r8 + rcx + 0x10], r13b'),
        (0x1646b24,'cmove','esi, r13d'),
        (0x1646abc,'lea','rdx, [rdi + 0x10]'),(0x1646ac3,'lea','r8, [rax + 0x20]'),
        (0x1646ac7,'call','0x1416461e0'),
        (0x164633b,'mov','r8d, dword ptr [rdx + 8]'),
        (0x1646386,'call','0x1400df650'),(0xdf667,'movups','xmmword ptr [r8], xmm0'),
        (0xdf739,'mov','qword ptr [rdi + 8], rcx')):require(*row)
    guard=execute_unbound_guard(native,component,1)
    negative=execute_unbound_guard(native,component,0)
    assert guard is True and negative is False
    functions={}
    for rva in (0xb9efe0,0xb9cee0,0x16467f0,0x16461e0,0xdf650):
        parts=native.dump(rva,OUT/(f'{rva:08X}-slot-verified.asm'))
        functions[f'{rva:08X}']=[dict(start=f'{a:08X}',end=f'{b:08X}',sha256=sha(native.image[a:b]))for a,b,_ in parts]
    result=dict(status='PASS',source_files={str(p):sha(p.read_bytes())for p in (component_path,pattern_path)},
        image_sha256=native.sha256,current_owner_metadata=owner,current_slot_metadata=slot,
        declared_input_fields=input_fields,selected=dict(raw_field_offset=start,field_relative_offset=0x88,
            field_name_hash=input_fields[2]['name_hash'],size=32,type_field_relative_offset=0x18,
            queried_type='80808607',literal_offset=0x4b0,reciprocal_slot_offset=0x1d0,
            pattern_row_offset=0x298,provider_unbound=True,unbound_guard_flag=1),
        adjacent_field=dict(raw_field_offset=0x4b8,type_at_field_plus18='808085EA',queried_8607_belongs_here=False),
        binding_direction='First pattern endpoint consumes second provider; original 16461E0 receives second and writes its decoded pair into first binding cache',
        original_unbound_guard=dict(actual_source_flag1_success=guard,negative_flag0_success=negative,
            execution='Original 1646831..1646B28, no hooks; only resource-cache allocation and decoded handle are fixtures',
            scope='Unbound second endpoint does not reject this field when its original +10 flag is1'),
        verified_instructions=checks,native_function_parts=functions,
        boundaries=['Actual 9A9F+18 type conversion/use is not established by the unbound guard',
            'An unbound component input does not prove absence of global actor 80808607 properties',
            'No actor property construction, dynamic receiver row, runtime or visual FX claim'])
    path=OUT/'input-slot-direction-receipt.json';path.write_text(json.dumps(result,indent=2)+'\n',encoding='utf8')
    print(dict(passed=True,instructions=len(checks),original_guard_cases=2,receipt=str(path),sha256=sha(path.read_bytes())))
    return result


if __name__=='__main__':audit()
