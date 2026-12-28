"""Static five-light backing clock and LightProbe96 producer closure.

Decode bytes/instructions only. No clock, expression VM, callback or effect is
executed. A native state pointer equality joins the original generic Work clock
to the original Work33 light callback; Minecraft age is never substituted.
"""
import argparse,struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
import trace_solar_grenade_geometry_upload as trace
from capstone import x86 as cx

FULL=base.EV/'solar_grenade_full_source_closure_run1'

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh light source-provider receipt required')
    a.out.mkdir(parents=True);n=trace.CurrentNativeIndex(trace.IMAGE,trace.IMAGE_SHA)
    functions=[]
    for at in (0x10E7D40,0x190F540,0x190FEF0,0x1910060,0x142FC10,0x2D02E0,0x2D4310,0x2D4B20):
        path=a.out/'native'/f'{at:08X}.asm';n.dump(at,path);functions.append(base.ref(path))
    for at,end in ((0x10F1370,0x10F139F),(0x18E36F0,0x18E36F9),(0x2D4390,0x2D439F)):
        instructions=list(n.md.disasm(n.image[at:end],trace.BASE+at))
        assert instructions[-1].address+instructions[-1].size==trace.BASE+end
        path=a.out/'native'/f'{at:08X}_bounded.asm'
        path.write_text('; Exact explicit leaf/thunk bounds; all branch returns included\n'+'\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in instructions)+'\n')
        functions.append(base.ref(path))
    wanted={0x10E7E11:'shl rax, 4',0x10E7E15:'lea rdx, [rbx + 0x108]',
        0x10E7E1C:'add rax, r8',0x10E7E1F:'add rdx, rax',0x10E7E29:'mov rax, qword ptr [rdx]',
        0x10E7E3B:'lea rsi, [rax + rdx]',0x10E7EB7:'movss dword ptr [rsi + 4], xmm0',
        0x10E7F07:'mov qword ptr [rsi + 8], rax',0x10E7F58:'call rax',
        0x10F1383:'lea rcx, [rax + rax*2]',0x10F1387:'shl rcx, 4',
        0x10F138B:'lea rax, [rdx + 0x108]',0x10F1392:'add rcx, r8',0x10F1395:'add rax, rcx',
        0x190FF07:'call 0x1410f1370',0x190FF11:'mov rdx, qword ptr [rax]',
        0x190FF17:'lea rbx, [rdx + rax]',0x190F550:'mov qword ptr [r11 - 0x78], rax',
        0x1910164:'call 0x14142fc10',0x191016E:'movss dword ptr [rbx + 0x60], xmm0',
        0x2D439A:'jmp 0x1402d02e0',0x2D433E:'movdqa xmmword ptr [rip + 0x37e061a], xmm0',
        0x2D435E:'mov dword ptr [rip + 0x37e0608], 4',
        0x2D4368:'mov dword ptr [rip + 0x37e061e], 1'}
    checks=[]
    for at,text in wanted.items():
        i=next(n.md.disasm(n.image[at:at+15],trace.BASE+at));actual=i.mnemonic+' '+i.op_str
        assert actual==text,(f'{at:08X}',actual)
        checks.append(dict(rva=f'{at:08X}',instruction=actual,raw_bytes=i.bytes.hex()))
    constants=[]
    for at,count in ((0x2D4337,4),(0x2D0399,1),(0x18E36F0,1)):
        i=next(n.md.disasm(n.image[at:at+15],trace.BASE+at))
        memory=next(x for x in i.operands if x.type==cx.X86_OP_MEM and x.mem.base==cx.X86_REG_RIP)
        target=i.address+i.size+memory.mem.disp-trace.BASE
        constants.append(dict(reader=f'{at:08X}',target_rva=f'{target:08X}',
            original_raw_u32=list(struct.unpack_from('<'+'I'*count,n.image,target)),
            literal_floats=list(struct.unpack_from('<'+'f'*count,n.image,target))))
    clocks=base.read(base.EV/'solar_grenade_work_clock_closure_run3/report.json')
    works=[dict(sequence=s['tag'],source=s['source'],node=x)for s in clocks['sequences']for x in s['nodes']if x.get('native_kind')==33]
    assert len(works)==5 and all(not r['node']['original_flags_18_indefinite']for r in works)
    report=dict(schema=1,item=2216698406,tool=base.ref(__file__),source_image=base.ref(trace.IMAGE),
        native_functions=functions,checked_instructions=checks,original_constants=constants,original_light_works=works,
        work_clock=dict(source=base.ref(base.EV/'solar_grenade_work_clock_closure_run3/report.json'),
            identical_state_pointer='record=owner+108+owner.D8+index*48; backingState=record+signedRel64(record[0])',
            generic_resolver='10E7E08..10E7E42',light_resolver='10F1370 then190FF0E..190FF1B',
            duration_writer='10E7EB7 backingState+4',clock_writer='10E7F07 backingState+8',
            source_duration='10E7C10 authored duration/RNG, kind33 slot0 null; source clock carry/expiry branches retained',
            source_duration_override_null_writer='190F54A xor eax,eax ->190F550 table struct+0',
            light_start_after_original_clock_write='10E7F58 calls kind33 start190FEF0',
            remaining_ratio='142FC10(duration,10D2220(sourceClockHandle)) ->state60 ->DeferredLight4scalar70',
            actual_backing_state_and_clock_initial_writers_closed=True,MC_duration_or_age_used=False),
        LightProbe96=dict(native_source_state='3AB4940',source_thunk='2D4390 ->2D02E0',
            original_initializer='2D4310',original_frame_update='2D4B20',
            source_dimensions_immutable_reader='2D4337 /2D4B60 ->2290B20 [32,32,16,0]',
            original_dimension_block_count=4,original_z_base=1,
            output_mapping={'00..1F':'source camera/grid origin rows00/10, actual2D4B20 producer',
                '20..2F':'original source20 dimension row',
                '30..3F':'copy source20, z=float(int32(source30))*source28+float(int32(source50))',
                '40..4F':'copy source40; w=original COMISS-ordered max(source40.x,y,z)',
                '50':'float(int32(source30))','54':'original raw3F800000','58':'original raw00000000',
                '5C':'((source20.x*immutable0.5)*source40.x)*source58',
                '60':'source5C*immutable0.9','64..6F':'not written by2D02E0; preserve incoming allocation lanes'},
            initial_dispatch='CVTTSS2SI(output20/24)>>3 and CVTTSS2SI(output38)',
            sourceCameraAndGridSizeMustBeBridged=True,alternate_bounds_dispatch110C290_closed=False),
        java_port=base.ref(base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarGrenadeSourceLighting.java'),
        source_only=True,whole_skill_test_allowed=False,complete_skill=False,runtime_admitted=False,
        shader_compiled=False,native_code_executed=False,VM_run=False,GL_run=False,MC_run=False)
    base.save(a.out/'report.json',report);print(dict(original_lights=5,clock_initial_writers_closed=True,source_constants=len(constants)))

if __name__=='__main__':main()
