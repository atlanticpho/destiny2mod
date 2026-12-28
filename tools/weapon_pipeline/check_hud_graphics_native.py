"""Compare latest CUI expression arithmetic with the pinned SK2999 native VM.

This explicitly adapts opcodes; it is NOT execution of the latest executable
or verification of its gameplay-state selection. Requires Unicorn.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import hashlib
import math
from pathlib import Path
import random
import struct
from hud_graphics import expressions, vector_evaluate
from hud_program_links import checked_raw
from source_motion import read, write

IMAGE_SHA='05e1003488d03739f2e9dd7f563f751a8f77bcfe6deee77a8439530ef3b6e26c'
ADAPTER={0x42:0x34,0x4a:0x3c,0x4c:0x3e,0x15:0x12,0x16:0x13,0x20:0x1d,0x29:0x22,0x2a:0x23,0x43:0x35,0x45:0x37,0x46:0x38}
ADAPTER.update({0x1d:0x1a,0x28:0x21,0x2d:0x26,0x31:0x2a})


class NativeVm:
    def __init__(self,image):
        from unicorn import Uc, UC_ARCH_X86, UC_MODE_64
        from unicorn import x86_const
        self.reg=x86_const;self.uc=Uc(UC_ARCH_X86,UC_MODE_64)
        data=_project_path(Path(image)).read_bytes()
        if hashlib.sha256(data).hexdigest()!=IMAGE_SHA:raise ValueError('Unverified native VM image')
        self.base=0x140000000;self.stack=0x180000000;self.heap=0x190000000;self.stop=self.stack+0x1000
        self.uc.mem_map(self.base,(len(data)+4095)&~4095);self.uc.mem_write(self.base,data)
        self.uc.mem_map(self.stack,0x100000);self.uc.mem_map(self.heap,0x10000)

    def run(self,row,values):
        code=bytearray(row['bytecode'])
        for instruction in row['instructions']:
            op=instruction['opcode'];code[instruction['offset']]=ADAPTER.get(op,op)
        if len(code)>240 or len(row['constants'])>200 or len(row['inputs'])>128:
            raise ValueError('Native reference fixture exceeds scratch buffer')
        b=bytearray(0x4000)
        struct.pack_into('<QqQq',b,0,len(code),0xf8,len(row['constants']),0x200-24)
        b[0x110:0x110+len(code)]=code
        for i,value in enumerate(row['constants']):struct.pack_into('<4f',b,0x210+16*i,*value)
        for i,value in enumerate(row['inputs']):
            supplied=values[value['hash']]
            vector=list(supplied) if isinstance(supplied,(list,tuple)) else [supplied]*4
            if len(vector)!=4:raise ValueError('Native fixture requires float4 input')
            struct.pack_into('<4f',b,0x1000+16*i,*vector)
        self.uc.mem_write(self.heap,bytes(b));rsp=self.stack+0xf0008
        self.uc.mem_write(rsp,struct.pack('<Q',self.stop));self.uc.reg_write(self.reg.UC_X86_REG_RSP,rsp)
        for register,value in [(self.reg.UC_X86_REG_RCX,self.heap),(self.reg.UC_X86_REG_RDX,self.heap+0x1000),
                               (self.reg.UC_X86_REG_R8,0),(self.reg.UC_X86_REG_R9,self.heap+0x2000)]:
            self.uc.reg_write(register,value)
        self.uc.emu_start(self.base+0x3b7a80,self.stop,count=100000)
        if self.uc.reg_read(self.reg.UC_X86_REG_RIP)!=self.stop:raise ValueError('Native expression did not return')
        return struct.unpack('<4f',self.uc.mem_read(self.heap+0x2000,16))


def check(source,tags,image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    oracle=NativeVm(image);rng=random.Random(20261001);failures=[];count=0;expr_count=0;maximum=0;sources={}
    for tag in sorted(set(tags)):
        data=checked_raw(source,tag,0x80803bc8)
        if data is None:raise ValueError(f'Missing graphics program: {tag}')
        sources[tag]=hashlib.sha256(data).hexdigest()
        for row in expressions(data):
            if row['status']!='decoded':raise ValueError(row['reason'])
            expr_count+=1
            for case in range(10):
                values={x['hash']:([0,0.5,1,2][case] if case<4 else rng.uniform(0.01,90)) for x in row['inputs']}
                reference=oracle.run(row,values);actual=vector_evaluate(row['expression'],values);count+=1
                for a,b in zip(actual,reference):
                    if math.isfinite(a) and math.isfinite(b):
                        error=abs(a-b);maximum=max(maximum,error);ok=error<=1e-5*max(1,abs(b))
                    else:ok=(math.isnan(a) and math.isnan(b)) or a==b
                    if not ok:
                        failures.append(dict(program=tag,expression=row['index'],case=case,inputs=values,
                                             actual=[repr(v) for v in actual],reference=[repr(v) for v in reference]));break
    return dict(native_build='SK2999',native_image_sha256=IMAGE_SHA,native_entry_rva='003B7A80',
                latest_opcode_adapter={f'{k:02X}':f'{v:02X}' for k,v in ADAPTER.items()},
                source_programs=sources,expressions=expr_count,cases=count,max_absolute_error=maximum,
                failures=failures,latest_native_execution_verified=False,gameplay_state_binding_verified=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('source',type=Path)
    p.add_argument('--image',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    p.add_argument('--extra-program',action='append',default=[]);a=p.parse_args()
    report=read(a.source/'hud_program_links.json')
    tags={g['tag'] for item in report['items'] for g in item['graphics_programs']};tags.update(a.extra_program)
    result=check(a.source,tags,a.image);write(a.output,result)
    print({key:result[key] for key in ['expressions','cases','max_absolute_error','failures']})
    if result['failures']:raise SystemExit(1)
