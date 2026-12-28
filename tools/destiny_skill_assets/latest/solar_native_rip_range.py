"""Current source-only RIP references into an address interval, including leaves.

Leaf instruction boundaries remain candidates until an explicit source boundary
has been reviewed. No native instruction or VM is executed.
"""
import argparse
from pathlib import Path
import prepare_solar_grenade_field_owner as base
import trace_solar_grenade_geometry_upload as trace
import numpy as np
from capstone import x86 as cx

def candidates(native,low,high,start=0x1000,end=0x215c000):
    blob=native.image[start:end];points=set();result={};cache={}
    for alignment in range(4):
        count=(len(blob)-alignment)//4
        values=np.frombuffer(blob,'<i4',count=count,offset=alignment).astype('i8')
        positions=np.arange(count,dtype='i8')*4+alignment+start
        for trailing in (0,1,2,4):
            absolute=values+positions+4+trailing
            points.update(int(x)for x in positions[np.flatnonzero((absolute>=low)&(absolute<high))])
    for displacement in sorted(points):
        entry=native.entry(displacement)
        if entry:
            if entry[0]not in cache:cache[entry[0]]=list(native.md.disasm(native.image[entry[0]:entry[1]],trace.BASE+entry[0]))
            instructions=cache[entry[0]]
        else:
            instructions=[]
            for begin in range(max(start,displacement-11),displacement):
                instructions.extend(native.md.disasm(native.image[begin:begin+15],trace.BASE+begin,count=1))
        for ins in instructions:
            if not ins.address<=trace.BASE+displacement<ins.address+ins.size:continue
            for op in ins.operands:
                if op.type!=cx.X86_OP_MEM or op.mem.base!=cx.X86_REG_RIP:continue
                target=ins.address+ins.size+op.mem.disp-trace.BASE
                if low<=target<high:
                    rva=ins.address-trace.BASE
                    result[rva]=dict(rva=f'{rva:08X}',target=f'{target:08X}',offset=target-low,
                        owner=f'{native.owners[entry[0]]:08X}'if entry else None,
                        instruction=ins.mnemonic+' '+ins.op_str,raw_bytes=ins.bytes.hex(),
                        instruction_boundary_verified=entry is not None)
    return[result[k]for k in sorted(result)]

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--start',type=lambda v:int(v,16),required=True);p.add_argument('--end',type=lambda v:int(v,16),required=True)
    a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh source-only RIP evidence required')
    a.out.mkdir(parents=True);n=trace.CurrentNativeIndex(trace.IMAGE,trace.IMAGE_SHA)
    rows=candidates(n,a.start,a.end);functions=[]
    for owner in sorted({r['owner']for r in rows if r['owner']}):
        path=a.out/'functions'/(owner+'.asm');n.dump(int(owner,16),path);functions.append(base.ref(path))
    base.save(a.out/'report.json',dict(source_image=base.ref(trace.IMAGE),tool=base.ref(__file__),
        interval_start=f'{a.start:08X}',interval_end_exclusive=f'{a.end:08X}',references=rows,functions=functions,
        source_only=True,native_code_executed=False,VM_run=False,GL_run=False,MC_run=False))
    print(dict(out=str(a.out),references=len(rows),owners=len(functions)))
    for r in rows:print(r)

if __name__=='__main__':main()
