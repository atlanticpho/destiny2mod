"""Close actual Work1D registration and declared child dispatch without running.

Class comparisons use frozen current compiler identities and native type
pointer slots. Source nested arrays, conditions and original actor admission
are retained; resource ownership does not assert a successful live dispatch.
"""
import argparse,sqlite3,struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
import trace_solar_grenade_geometry_upload as trace
from capstone import x86 as x
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh Work29 actual-source evidence required')
    a.out.mkdir(parents=True);n=trace.CurrentNativeIndex(trace.IMAGE,trace.IMAGE_SHA);schemas=CurrentSchemaIndex(n)
    checked=[]
    checks={0x10F66E:'mov ecx, 0x1d',0x10F6B8:'call 0x1410f0340',
        0x172A256:'call 0x141726180',0x172A37F:'call 0x141729f90',0x172A042:'call 0x141726180',
        0x1729247:'cmp dword ptr [rsi + 0x160], ebp',0x1729290:'mov rcx, qword ptr [rsi + 0x168]',
        0x17292A3:'shl rax, 5',0x172936A:'cmp qword ptr [rcx], 0',0x17293E2:'call 0x1417296b0',
        0x17299B0:'cmp dword ptr [rbx + 0x30], r12d',0x1729A01:'mov rdx, qword ptr [rbx + 0x38]',
        0x1729A72:'cmp qword ptr [rsi], r12',0x1729AE3:'call 0x1417296b0',
        0x1729B66:'mov r8d, dword ptr [rax + 8]',0x1729B6E:'mov rdx, qword ptr [rax + 0x10]',
        0x1729BD1:'call 0x14172c0c0',0x172C218:'call 0x140cd2dc0',0x172C229:'call 0x140ccfb00',
        0x1729C23:'mov esi, dword ptr [rbx + 8]',0x1729CFC:'call 0x14172c6b0',0x172C8C8:'call 0x140edae80'}
    for at,wanted in checks.items():
        i=next(n.md.disasm(n.image[at:at+16],trace.BASE+at));actual=i.mnemonic+' '+i.op_str;assert actual==wanted,(hex(at),actual)
        checked.append(dict(rva=f'{at:08X}',instruction=actual,raw_bytes=i.bytes.hex()))
    callbacks=[]
    for at,slot in [(0x10F677,8),(0x10F68A,0x30),(0x10F699,0x10)]:
        i=next(n.md.disasm(n.image[at:at+16],trace.BASE+at));target=i.address+i.size+i.operands[1].mem.disp-trace.BASE
        callbacks.append(dict(slot=slot,source=f'{at:08X}',target=f'{target:08X}'))
    identities=[]
    for tag,at in [('80803F34',0x1729796),('80803F32',0x17297DD),('80803F31',0x17297E4),('8080211B',0x1729956)]:
        row=schemas.schema(tag);row['declarations']=declared_fields(schemas,row)
        i=next(n.md.disasm(n.image[at:at+16],trace.BASE+at));op=next(o for o in i.operands if o.type==x.X86_OP_MEM and o.mem.base==x.X86_REG_RIP)
        slot=i.address+i.size+op.mem.disp-trace.BASE;pointer=struct.unpack_from('<Q',n.image,slot)[0]
        assert hex(pointer)in{v['descriptor']for v in row['native_identities']}
        identities.append(dict(schema=row,reader=f'{at:08X}',frozen_type_pointer_slot=f'{slot:08X}',descriptor=hex(pointer),pointer_initializer_not_claimed=True))
    functions=[]
    for at in [0x10F5C0,0x172A1D0,0x172A2F0,0x172A070,0x1726180,0x1729F90,0x17291B0,0x17296B0,0x172C0C0,0x172C6B0]:
        path=a.out/'native'/f'{at:08X}.asm';n.dump(at,path);functions.append(base.ref(path))
    for start,end,label in [(0x10F1130,0x10F1159,'both_returns'),(0x10F0340,0x10F038E,'complete_callback_copy')]:
        instructions=list(n.md.disasm(n.image[start:end],trace.BASE+start))
        assert instructions[-1].mnemonic=='ret'and instructions[-1].address+instructions[-1].size==trace.BASE+end
        path=a.out/'native'/f'{start:08X}_{label}.asm';path.parent.mkdir(exist_ok=True)
        path.write_text('; Explicit full leaf; all original branch returns included\n'+'\n'.join(f'{i.address-trace.BASE:08X}: {i.mnemonic} {i.op_str}'for i in instructions)+'\n')
        functions.append(base.ref(path))
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source_image=base.ref(trace.IMAGE),
        native_kind=29,registration='10F5C0 ->10F0340',callbacks=callbacks,checked_instructions=checked,
        actual_child_schema_comparisons=identities,native_functions=functions,
        actual_dispatch=dict(start='172A1D0 ->1726180',tick='172A2F0 ->1729F90 ->1726180',
            children='1726180 ->17291B0 source+160 count/source+168 rel array,96byte rows,child+58 pointer',
            nested_211B='17296B0 @1729956 ->source+30/+38 nested96byte rows ->recursive17296B0',
            actor_3F31='17296B0 @1729B15 reads+8 direct/+10 hash64 ->172C0C0 ->CD2DC0 ->CCFB00',
            actor_3F32='17296B0 @17297DD type comparison ->1729B15 shared reference read; 3F31-only selector gate @1729B1B skips for3F32 ->1729B55 ->172C0C0 ->CD2DC0 ->CCFB00',
            component_3F34='17296B0 @1729BDB reads+8 direct resource ->172C6B0 ->EDAE80'),
        actual_collision_target_admission_conditions_retained=True,source_arrays_executed=False,
        Work_duration_source_or_MC_target_results_not_evaluated=True,original_native_child_dispatch_static_closed=True,
        source_only=True,VM_run=False,GL_run=False,MC_run=False,compiled=False,runtime_admitted=False,complete_skill=False,whole_skill_test_allowed=False))
    print(dict(actual_native_kind=29,source_callback_consumers_closed=True,checked_instructions=len(checked),VM_run=False,GL_run=False,MC_run=False))

if __name__=='__main__':main()
