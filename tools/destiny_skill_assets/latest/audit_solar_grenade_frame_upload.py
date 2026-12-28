"""Static original Solar render-arena -> frame record -> ring SRV closure.

Only reads/disassembles the frozen current image and pins prior source evidence.
No native function, VM, shader, renderer, game or test is invoked.
"""
from __future__ import annotations
import argparse
import trace_solar_grenade_geometry_upload as native
from capstone.x86_const import X86_OP_MEM, X86_REG_RIP
import export_solar_grenade_full_geometry_sources as geometry


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=native.Path,required=True)
    args=parser.parse_args()
    if args.out.exists():raise FileExistsError('Fresh static source receipt required')
    args.out.mkdir(parents=True)
    n=native.CurrentNativeIndex(native.IMAGE,native.IMAGE_SHA)
    checked=[]
    def check(rva,expected,target=None):
        ins=next(n.md.disasm(n.image[rva:rva+16],native.BASE+rva))
        actual=ins.mnemonic+' '+ins.op_str
        if actual!=expected:raise ValueError(f'Original instruction differs {rva:X}: {actual}')
        row=dict(rva=f'{rva:08X}',instruction=actual,bytes=ins.bytes.hex())
        if target is not None:
            values=[ins.address+ins.size+op.mem.disp-native.BASE for op in ins.operands
                    if op.type==X86_OP_MEM and op.mem.base==X86_REG_RIP]
            assert values==[target],(rva,values,target)
            row['machine_decoded_RIP_target']=f'{target:08X}'
        checked.append(row)

    # Same original frame pointer is supplied to producer and uploader.
    check(0x7726A4,'mov qword ptr [rax + 0x40628], r14')
    check(0x2139C4,'mov rax, qword ptr [rbx + 0x40628]')
    check(0x2139CB,'mov qword ptr [rsp + 0x20], rax')
    check(0x2139D0,'call 0x140390e80')
    check(0x390F02,'mov r14, qword ptr [rsp + 0x160]')
    check(0x391281,'mov qword ptr [rip + 0x25ebba8], r14',0x297CE30)
    # Work handle registered to38D5D0, then its actual context copied intact.
    check(0x391EAA,'lea rdx, [rip - 0x48e1]',0x38D5D0)
    check(0x391EE3,'mov dword ptr [rip + 0x25eafbb], ecx',0x297CEA4)
    check(0x39188F,'mov edx, dword ptr [rip + 0x25eb60f]',0x297CEA4)
    check(0x391899,'lea rax, [rip + 0x25eb4e0]',0x297CD80)
    check(0x3918A0,'mov qword ptr [rbp + 0x10], rax')
    check(0x39186F,'lea r8, [rbp + 8]')
    check(0xE6F00B,'mov qword ptr [r10 + 0x68], rcx')
    check(0xE6F01D,'movups xmm0, xmmword ptr [r11]')
    check(0xE6F021,'movups xmmword ptr [r10 + 8], xmm0')
    check(0xE6F026,'movups xmm1, xmmword ptr [r11 + 0x10]')
    check(0xE6F02B,'movups xmmword ptr [r10 + 0x18], xmm1')
    check(0x5B8263,'call 0x140e6f360')
    check(0xE6F8C7,'movups xmm0, xmmword ptr [rsi + 8]')
    check(0xE6F8DF,'movaps xmmword ptr [rsp + 0x60], xmm0')
    check(0xE6FA41,'mov rax, qword ptr [rsi + 0x68]')
    check(0xE6FA49,'lea rcx, [rsp + 0x60]')
    check(0xE6FA4E,'call rax')
    check(0xE6FB26,'mov rax, qword ptr [rsi + 0x68]')
    check(0xE6FB2A,'lea rcx, [rsp + 0x60]')
    check(0xE6FB2F,'call rax')
    # Producer uses CURRENT index and CURRENT cursor, not previous/remaining.
    check(0x38D5DF,'mov rax, qword ptr [rcx + 8]')
    check(0x38D5FA,'mov rbx, qword ptr [rax + 0xb0]')
    check(0x38D60A,'lea rcx, [rip + 0x25f9f4f]',0x2987560)
    check(0x38D62F,'mov eax, dword ptr [rip + 0x25f9f8b]',0x29875C0)
    check(0x38D635,'mov dword ptr [rbx + 0x20], eax')
    check(0x38D638,'movsxd rax, dword ptr [rip + 0x25f9f81]',0x29875C0)
    check(0x38D652,'mov eax, dword ptr [rax + rcx]')
    check(0x38D655,'mov dword ptr [rbx + 0x24], eax')
    check(0xAF6312,'mov eax, dword ptr [rcx + r8 + 4]')
    check(0xAF6317,'sub eax, dword ptr [rcx + r8]')
    check(0xAF631B,'mov dword ptr [rip + 0x1e912a3], edx',0x29875C4)
    check(0xAF6326,'mov dword ptr [rip + 0x1e9129c], eax',0x29875C8)
    # Current render heap stored at original CPU consumer context+58.
    check(0x391019,'lea rdx, [rip + 0x25f6540]',0x2987560)
    check(0x391025,'movsxd rax, dword ptr [rip + 0x25f6594]',0x29875C0)
    check(0x391033,'mov qword ptr [rsp + 0x48], rax')
    check(0x3910EB,'movups xmmword ptr [rip + 0x3745eae], xmm0',0x3AD6FA0)
    check(0x391109,'mov qword ptr [rip + 0x3745e40], rbx',0x3AD6F50)
    # Original callback reads same record and copies exactly its used prefix.
    check(0x2139E6,'mov rax, qword ptr [rcx + 0x40628]')
    check(0x2139F8,'mov r8d, dword ptr [rax + 0x24]')
    check(0x2139FC,'mov edx, dword ptr [rax + 0x20]')
    check(0x2139FF,'call 0x140393690')
    check(0x393783,'mov edx, 3')
    check(0x39378B,'call 0x140344aa0')
    check(0x3937AA,'mov ecx, esi')
    check(0x3937AC,'call 0x140af6240')
    check(0x3937B1,'mov rdx, rax')
    check(0x3937B4,'mov r8, rbp')
    check(0x3937B7,'mov rcx, rdi')
    check(0x3937BA,'call 0x141aafe3e')
    check(0xAF6243,'lea rcx, [rip + 0x1e91326]',0x2987570)
    check(0x344B07,'cmp edi, 3')
    check(0x344B0C,'lea r9d, [rdi + 1]')
    check(0x344B23,'mov rdx, qword ptr [r14 + 0x18]')
    check(0x344B44,'call 0x1418d4040')
    check(0x393828,'call 0x1403449c0')

    functions={}
    for rva in (0x771800,0x213950,0x390E80,0x391CE0,0x3917D0,0x5B8080,
                0xE6F890,0x38D5D0,0xAF6280,0x2139E0,0x393690,0x344AA0,
                0x3449C0,0x18D4040,0x18D5BD0,0x76F220,0x38E8C0,0x38D920):
        path=args.out/'native'/f'{rva:08X}.asm'
        if n.entry(rva):n.dump(rva,path)
        else:
            path.parent.mkdir(parents=True,exist_ok=True)
            rows=[]
            for ins in n.md.disasm(n.image[rva:rva+4096],native.BASE+rva):
                rows.append(f'{ins.address:X}: {ins.mnemonic} {ins.op_str}')
                if ins.mnemonic=='ret':break
            path.write_text('; Bounded original leaf through first ret, no unwind boundary\n'+'\n'.join(rows)+'\n',encoding='utf8')
        functions[f'{rva:08X}']=native.base.ref(path)
    for start,end in ((0xE6EFC0,0xE6F031),(0xE6F360,0xE6F3A9),(0xAF6240,0xAF6253)):
        path=args.out/'native'/f'{start:08X}.asm';path.parent.mkdir(parents=True,exist_ok=True)
        path.write_text('; Bounded current original leaf instructions, no unwind boundary\n'+'\n'.join(
            f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in n.md.disasm(n.image[start:end],native.BASE+start))+'\n',encoding='utf8')
        functions[f'{start:08X}']=native.base.ref(path)

    native.base.save(args.out/'report.json',dict(schema=1,inventory_hash=2216698406,
        image=native.base.ref(native.IMAGE),tool=native.base.ref(__file__),instructions=checked,functions=functions,
        pointer_chain=dict(graphics_view_frame_record='view+40628',
            view_to_work_context='213950 arg5 ->390E80 r14 ->297CE30=297CD80+B0',
            work_context='3917D0 context+8=297CD80 and handle297CEA4 registered to38D5D0; E6EFC0/E6F360 preserve; E6F890 invokes38D5D0 with this context',
            native_frame_writer='38D5D0 workContext+8 then+B0 is same original view frame record',
            arena_index='record+20 <-29875C0 CURRENT render arena index',
            byte_count='record+24 <-2987560[index*32]+0 CURRENT cursor used byte count',
            render_heap='390E80 stores2987560[current*32] to3AD6F50+58, same76F220 render-bank arena',
            source_pointer='AF6240(index) ->[2987560+index*32+10]',
            upload='2139E0 same record+20/+24 ->393690 ->Map344AA0(mode3 ->D3D_MAP_WRITE_DISCARD4) ->memcpy(exact byteCount) ->Unmap3449C0',
            destination='original two-frame ring3AD6F10/3AD6F40, selected by signed source view counter remainder2',
            source_typed_view='format2 R32G32B32A32_FLOAT,16 bytes/element, original resource+28 ->Particle0 ->VS t2'),
        correction=dict(previous_29875C4='previous render arena index',
            previous_29875C8='previous capacity/end field4 minus cursor field0: remaining bytes, NOT upload used bytes',
            copy_from_C4_C8=False,manual_address_guesses_discarded=['2982D80','298CD80','2982E30','298CE30'],
            confirmed_addresses_only_from_machine_RIP_operands=True),
        prior_raster_binding_draw_proof=native.base.ref(geometry.FULL/'raster_t2_closed_binding_run2/report.json'),
        original_CPU_arena_to_t2_SRV_transport_static_closed=True,
        original_native_dispatch_and_pointer_transfer_static_closed=True,
        unresolved=['Whole-skill entity phase/attachment and render-stage/compositor ownership closure',
            'All source record inputs/host math and original flags must be supplied by their producers',
            'Actual engine frame synchronization and port scene/driver behavior remain unexecuted'],
        source_only=True,native_code_executed=False,VM_run=False,GL_run=False,MC_run=False,
        shader_compiled=False,complete_skill_source_closed=False,whole_skill_test_allowed=False,runtime_admitted=False))
    print(dict(out=str(args.out),original_CPU_arena_to_t2_SRV_transport_static_closed=True,
               whole_skill_test_allowed=False,VM_run=False,GL_run=False,MC_run=False))


if __name__=='__main__':main()
