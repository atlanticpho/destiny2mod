"""Retain original particle birth shapes, descriptor literals and prefix stages.

No original program, expression, RNG, callback, shader or device is executed.
"""
import argparse,struct
from collections import Counter
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from trace_solar_grenade_geometry_upload import CurrentNativeIndex,IMAGE,IMAGE_SHA,BASE
from capstone.x86 import X86_OP_MEM,X86_REG_RIP

FULL=base.EV/'solar_grenade_full_source_closure_run1'


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh source-only birth receipt required')
    a.out.mkdir(parents=True);n=CurrentNativeIndex(IMAGE,IMAGE_SHA);functions={};literals={}
    ranges=[(0x777640,0x7777B0),(0x777830,0x777C42),(0x778330,0x7786F6)]
    for entry in [0x3906D0,0x776880,0x778720,0x776F70]:
        dest=a.out/'functions'/f'{entry:08X}.asm';n.dump(entry,dest);functions[f'{entry:08X}']=base.ref(dest)
    for start,end in ranges:
        dest=a.out/'functions'/f'{start:08X}.asm';instructions=list(n.md.disasm(n.image[start:end],BASE+start))
        if instructions[-1].address+instructions[-1].size!=BASE+end or instructions[-1].mnemonic!='ret':raise ValueError('Source branch body bound differs')
        dest.write_text('; All source code before following inline jump-table data\n'+'\n'.join(f'{ins.address-BASE:08X}: {ins.mnemonic} {ins.op_str}'for ins in instructions)+'\n',encoding='utf8')
        functions[f'{start:08X}']=base.ref(dest)
        for ins in instructions:
            for operand in ins.operands:
                if operand.type==X86_OP_MEM and operand.mem.base==X86_REG_RIP:
                    target=ins.address+ins.size+operand.mem.disp-BASE
                    if 0x215C000<=target<0x23D8000:
                        raw=n.image[target:target+operand.size];literals[f'{target:08X}']=dict(raw=raw.hex(),u32=list(struct.unpack('<'+'I'*(len(raw)//4),raw)))
    program_source=FULL/'recursive_particle_CPU_decode_run9/report.json';programs=base.read(program_source)['programs'];rows=[];modes=Counter()
    for tag,row in programs.items():
        data=base.raw(row['source']['path']);decoded=base.read(row['decoded_program']['path']);pairs=decoded['descriptors']
        descriptor_bytes=bytes(v for pair in pairs for v in pair)
        if data[0x88:0x88+len(descriptor_bytes)]!=descriptor_bytes:raise ValueError('Actual native descriptor table is not literal source+88')
        mode=(data[0x11D],data[0x11E]);modes[mode]+=1
        if max(mode)>3:raise ValueError('Owned birth shape requires a new original branch')
        loads=[]
        for index,width in [(2,1),(11,3),(12,1),(13,1),(14,1),(15,1)]:
            bank,scalar=pairs[index]
            if bank!=255:continue
            offset=scalar*4;raw=descriptor_bytes[offset:offset+width*4]
            if len(raw)!=width*4:raise ValueError('Unchecked native descriptor points beyond preserved literal table')
            loads.append(dict(index=index,scalar=scalar,components=width,actual_literals=raw.hex(),
                actual_u32=list(struct.unpack('<'+'I'*width,raw)),runtime_values_evaluated=False))
        if any(pairs[index][0]==255 for index in (8,9,42,43)):raise ValueError('Owned mandatory birth output needs its negative-bank output allocation')
        rows.append(dict(CPU=tag,source=row['source'],decoded=row['decoded_program'],position11D=mode[0],velocity11E=mode[1],
            native_descriptors_source_offset=0x88,native_descriptors=descriptor_bytes.hex(),unchecked_FF_literals=loads))
    java=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render';sources={}
    for name in ['NativeSolarParticleBirthShapes.java','NativeSolarParticleCpu.java']:
        dest=a.out/name;dest.write_bytes(base.raw(java/name));sources[name]=dict(current=base.ref(java/name),frozen=base.ref(dest))
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source_image=base.ref(IMAGE),
        CPU_inventory=base.ref(program_source),programs=rows,program_count=len(rows),owned_mode_counts={f'{x}/{y}':count for(x,y),count in modes.items()},
        native_functions=functions,immutable_literals=literals,
        original_jump_tables=[dict(source_rva=f'{rva:08X}',targets=[f'{x:08X}'for x in struct.unpack_from('<7I',n.image,rva)])for rva in (0x777C44,0x7786F8)],
        source_classes=sources,
        prefix_order=['descriptor42 rawzero','descriptor38=descriptor2 via75B300 actualFF no-write gate',
            'descriptor43=float(uint32(retiredCount21C)); increment21C withuint32wrap','originalCPUstage6','originalCPUstage2',
            'actual778330 shape branch using original shared LCG/CRT math','actual777830 shape branch using the same advanced LCG',
            'descriptor8/9 partial XYZ stores preserve fourth lanes','originalCPUstage3'],
        descriptor_FF_rule='For original unchecked reads only: signed-bank-1 returns the native descriptor-table pointer. Scalar lanes are decoded from original source+88 bytes. Explicit75B300/otherFF gates retain their own no-write branch.',
        implemented_position=['0 immutable point','1 source YZ circle','2 source random cube normalized with RSQRTPS refinement and radius minimum','3 centered source Z interval'],
        implemented_velocity=['0 original two-angle cone and preserved trig/RNG order','1 source YZ radial cone','2 normalized source random cube','3 source position XYZ normalization'],
        remaining=['776F70 original interpolated birth frame and reference-transform SIMD assembly',
            '778720 complete attributes after transformed position/velocity, including orientation descriptor37',
            'actual output bank allocation/stride/shared scratch lifetime and source record retirement',
            'source floating environment/FTZ/DAZ and exceptional NaN payload equivalence must be admitted explicitly',
            'full Work4 creation and CPU/per-record/upload/GPU/raster collection'],
        source_only=True,formulas_evaluated=False,RNG_advanced=False,clocks_executed=False,native_executed=False,
        Java_compiled=False,shader_compiled=False,VM_run=False,GL_run=False,MC_run=False,registered=False,
        runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(programs=len(rows),owned_shape_pairs=len(modes),source_only=True))


if __name__=='__main__':main()
