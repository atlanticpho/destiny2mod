"""Static RIP operand candidates, including leaves and trailing immediates.

Candidates without unwind boundaries are explicitly unverified instruction
boundaries. Callers must retain and inspect a bounded source leaf before using
one as semantic evidence. This module never executes native instructions.
"""
import numpy as np
from capstone import x86 as cx
from close_solar_grenade_work_clocks import BASE


def candidates(native, target, start=0x1000, end=0x215c000, target_end=None):
    target_end = target + 1 if target_end is None else target_end
    blob=native.image[start:end]
    points=set()
    for alignment in range(4):
        count=(len(blob)-alignment)//4
        values=np.frombuffer(blob,'<i4',count=count,offset=alignment).astype('i8')
        positions=np.arange(count,dtype='i8')*4+alignment+start
        for trailing in (0,1,2,4):
            destinations=values+positions+4+trailing
            matches=np.flatnonzero((destinations>=target)&(destinations<target_end))
            points.update(int(x) for x in positions[matches])
    result={};cache={}
    for displacement in sorted(points):
        entry=native.entry(displacement)
        if entry:
            if entry[0] not in cache:
                cache[entry[0]]=list(native.md.disasm(native.image[entry[0]:entry[1]],BASE+entry[0]))
            instructions=cache[entry[0]]
        else:
            instructions=[]
            for begin in range(max(start,displacement-11),displacement):
                instructions.extend(list(native.md.disasm(native.image[begin:begin+15],BASE+begin,count=1)))
        for ins in instructions:
            if not ins.address<=BASE+displacement<ins.address+ins.size:continue
            actual_targets=[ins.address+ins.size+o.mem.disp-BASE for o in ins.operands
                if o.type==cx.X86_OP_MEM and o.mem.base==cx.X86_REG_RIP
                and BASE+target<=ins.address+ins.size+o.mem.disp<BASE+target_end]
            if actual_targets:
                rva=ins.address-BASE
                result[rva]=dict(rva=f'{rva:08X}',target=f'{actual_targets[0]:08X}',
                    owner=f'{native.owners[entry[0]]:08X}' if entry else None,
                    instruction=ins.mnemonic+' '+ins.op_str,bytes=ins.bytes.hex(),
                    instruction_boundary_verified=entry is not None)
    return [result[k] for k in sorted(result)]
