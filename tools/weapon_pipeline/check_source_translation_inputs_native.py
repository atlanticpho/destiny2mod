"""Execute all original F29780 switch cases against the recovered source map."""
import argparse
import hashlib
import json
from pathlib import Path
import struct
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64
from unicorn.x86_const import UC_X86_REG_RCX, UC_X86_REG_RDX, UC_X86_REG_R8, UC_X86_REG_RSP, UC_X86_REG_RIP
from audit_native_recoil_math import BASE, SHA
from source_translation_inputs import _registry


def check(image):
    blob=Path(image).read_bytes()
    if hashlib.sha256(blob).hexdigest()!=SHA:raise ValueError('Unsupported original executable')
    registry=_registry();proof=registry['native_factory']
    raw=(Path(__file__).parent/'evidence/native_translation_inputs/80DFC1A0.bin').read_bytes()
    table=raw[proof['global_table']['table_offset']:][:32]
    u=Uc(UC_ARCH_X86,UC_MODE_64);u.mem_map(BASE,(len(blob)+4095)&~4095);u.mem_write(BASE,blob)
    mem,stack,stop=0x50000000,0x51000000,0x52000000
    for p in (mem,stack,stop):u.mem_map(p,0x10000)
    u.mem_write(mem+0x100,table);rows=[]
    for index,offset in enumerate(proof['input_relative_offsets']):
        sp=stack+0xff08;u.mem_write(sp,struct.pack('<Q',stop));u.mem_write(mem,b'\xff')
        for reg,value in ((UC_X86_REG_RCX,mem),(UC_X86_REG_RDX,index),(UC_X86_REG_R8,mem+0x100),(UC_X86_REG_RSP,sp)):
            u.reg_write(reg,value)
        u.emu_start(BASE+0xF29780,stop,count=100)
        actual=u.mem_read(mem,1)[0]
        if u.reg_read(UC_X86_REG_RIP)!=stop or actual!=table[offset]:raise AssertionError((index,actual,table[offset]))
        rows.append(dict(input=index,relative_offset=offset,investment_index=actual))
    return dict(source_image_sha256=SHA,factory='00F29780',latest_raw_table=proof['global_table'],cases=rows)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--image',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();result=check(a.image);Path(a.output).write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print('PASS all 20 original translation input switch cases')
