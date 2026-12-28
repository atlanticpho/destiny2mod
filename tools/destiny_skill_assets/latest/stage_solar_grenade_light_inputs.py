"""Preserve original five-light parameter ASTs and current dispatch ABI.

This is static translation only: source functions/bytecode/dispatch are never
executed, no shader is compiled, and no adapter is registered with Minecraft.
"""
from __future__ import annotations
import argparse
from pathlib import Path
import struct
import prepare_solar_grenade_field_owner as base
import trace_solar_grenade_geometry_upload as trace
from stage_solar_grenade_light_compute import source_tfx
from capstone import x86 as cx

DEFS=Path('E:/A2/solar_grenade_nonparticle_20261013_run1/raw')
PARAMS=Path('E:/A2/solar_grenade_nonparticle_dependencies_20261013_run1/raw')
LIGHTS=[('80C36AE2','80C36ADE','80C36ADF','80C36AE0','80C36AE1'),
        ('80C36B1E','80C36B1A','80C36B1B','80C36B1C','80C36B1D'),
        ('80A5A75A','80A5A756','80A5A757','80A5A758','80A5A759'),
        ('80C372A9','80C372A5','80C372A6','80C372A7','80C372A8'),
        ('80C372BC','80C372B8','80C372B9','80C372BA','80C372BB')]


def parameters(tag,source_folder=PARAMS):
    path=source_folder/(tag+'.bin');data=base.raw(path);arrays={}
    for label,offset,stride in [('bytecode',48,1),('constants',64,16),('defaults',96,16)]:
        rows=base.array(data,offset,stride)
        values=[data[at] for at in rows]if stride==1 else [list(struct.unpack_from('<4f',data,at))for at in rows]
        arrays[label]=dict(field_offset=offset,stride=stride,count=len(rows),offsets=rows,values=values,
            raw_bytes=[data[at:at+stride].hex()for at in rows])
    ast=source_tfx(dict(bytecode=arrays['bytecode']['values'],tfx_constants=arrays['constants']['values']))
    return dict(source=base.ref(path),arrays=arrays,AST=ast,values_evaluated=False)


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh light ABI evidence required')
    a.out.mkdir(parents=True)
    n=trace.CurrentNativeIndex(trace.IMAGE,trace.IMAGE_SHA)
    # This initializer is straight authored lea/mov writes. Decode operands;
    # do not read the still-zero callback table in the partial bootstrap image.
    values={};writes={};sites={}
    for i in n.md.disasm(n.image[0x4F764:0x4F97F],trace.BASE+0x4F764):
        ops=i.operands
        if i.mnemonic=='lea'and ops[0].type==cx.X86_OP_REG and ops[1].type==cx.X86_OP_MEM and ops[1].mem.base==cx.X86_REG_RIP:
            values[i.reg_name(ops[0].reg)]=i.address+i.size+ops[1].mem.disp-trace.BASE
        elif i.mnemonic=='mov'and ops[0].type==cx.X86_OP_MEM and ops[0].mem.base==cx.X86_REG_RIP and ops[1].type==cx.X86_OP_REG:
            target=i.address+i.size+ops[0].mem.disp-trace.BASE
            writes[target]=values[i.reg_name(ops[1].reg)];sites[target]=i.address-trace.BASE
        else:raise ValueError('Original light initializer instruction changed')
    callback_base=min(writes);assert callback_base==0x3A8B300
    callbacks={f'{at-callback_base:03X}':dict(target=f'{v:08X}',writer=f'{sites[at]:08X}')for at,v in sorted(writes.items())}
    assert callbacks['070']['target']=='0020EFB0'and callbacks['078']['target']=='0020D360'
    checks={0x4F97F:'mov dword ptr [rip + 0x3a3baa7], 0x11',0x4F989:'call 0x140f6dcd0',
        0xF6C432:'call qword ptr [r9 + 0x70]',0x20F0CE:'call 0x14020d460',
        0x18F0B90:'mov r8d, 4',0x18F0C01:'call 0x1401b0420',0x1B0420:'jmp 0x1419000a0',
        0x19005C7:'mov r8d, dword ptr [r13 + 0xe0]',
        0x19009C2:'mov rax, qword ptr [rdi + 0x4220]',0x19009C9:'movups xmmword ptr [rax + 0xe0], xmm0',
        0x19009FC:'call 0x1418d5290',0x1900AC3:'call 0x14110c290',
        0x96D85A:'mov r8d, 0x43',0x96D913:'mov qword ptr [r14 + 0xc8], rax',
        0x96D929:'mov qword ptr [r14 + 0xd0], rax',0x96D944:'mov qword ptr [r14 + 0xd8], rax',
        0x96D8BD:'mov qword ptr [r14 + 0xb0], rax',0x7D0DCC:'mov rax, qword ptr [rax + 0x58]',
        0x7D11FC:'mov rax, qword ptr [rax + 0x50]',0x20E5D1:'mov ecx, dword ptr [rax + 0xec]',
        0x20E5D7:'call 0x1401fefc0',0x1FF139:'call 0x140527ca0'}
    checks.update({0x1910164:'call 0x14142fc10',0x191016E:'movss dword ptr [rbx + 0x60], xmm0',
        0x190FFBB:'mov dword ptr [rbx + 0x60], ebp',0x190F8B6:'mov eax, dword ptr [r14 + 0x60]',
        0x190F8BA:'mov dword ptr [rdi], eax',0x1AFF9E:'lea rcx, [rbx + 0x24]',
        0x20E96E:'mov rax, qword ptr [rcx + 0x40]',0x20E972:'mov qword ptr [rdx + 0x38], rax',
        0x971CFB:'call 0x1407d18e0',0x971D02:'mov dword ptr [rdi], eax'})
    checked=[]
    for rva,wanted in checks.items():
        i=next(n.md.disasm(n.image[rva:rva+15],trace.BASE+rva));actual=i.mnemonic+' '+i.op_str
        if actual!=wanted:raise ValueError(f'Original source instruction {rva:X} changed: {actual}')
        checked.append(dict(rva=f'{rva:08X}',instruction=actual,bytes=i.bytes.hex()))
    functions=[]
    for rva in [0x4F740,0xF6C390,0x20EFB0,0x20D460,0x18F0AA0,0x19000A0,0x110C290,
                0x96D6A0,0x20E200,0x1FEFC0,0x0A4890,0x527CA0,0x1910060,0x190FEF0,
                0x190F7B0,0x190FAF0,0x20E900,0x1AFE40,0x142FC10,0x9715D0]:
        path=a.out/'native'/f'{rva:08X}.asm';n.dump(rva,path);functions.append(base.ref(path))
    for start,end,label in [(0xF6DCD0,0xF6DE63,'register_type17'),(0x1B0420,0x1B0425,'compute_bridge'),
                            (0x7D0DC0,0x7D0DD1,'graph_UAV'),(0x7D11F0,0x7D1201,'graph_SRV'),
                            (0x2D4C30,0x2D4C78,'complete_grid_dimensions_two_returns')]:
        ins=list(n.md.disasm(n.image[start:end],trace.BASE+start))
        assert ins[-1].address+ins[-1].size==trace.BASE+end
        path=a.out/'native'/f'{start:08X}_{label}.asm'
        path.write_text('; Exact bounded source bytes, no unwind function claim\n'+'\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n')
        functions.append(base.ref(path))
    asset=Path(base.wp(a.out/'assets/destiny2mod/native_skills/vfx/solar_grenade_full_light_inputs'));asset.mkdir(parents=True)
    rows=[]
    for light,raster,compute,shader_buffer,cull_buffer in LIGHTS:
        definition=DEFS/(light+'.bin');blob=base.raw(definition)
        assert [f'{base.u32(blob,at):08X}'for at in [208,224,232,236]]==[raster,compute,shader_buffer,cull_buffer]
        shader=parameters(shader_buffer);cull=parameters(cull_buffer)
        assert set(shader['AST']['outputs'])=={'5','7','2'}and set(cull['AST']['outputs'])=={'0'}
        copied=[]
        for source in [definition,PARAMS/(shader_buffer+'.bin'),PARAMS/(cull_buffer+'.bin')]:
            dest=asset/source.name;dest.write_bytes(base.raw(source));copied.append(dict(original=base.ref(source),staged=base.ref(dest)))
        rows.append(dict(light=light,raster=raster,compute=compute,definition=base.ref(definition),
            shader_parameter_buffer=shader,cull_buffer=cull,copied_originals=copied))
    contract=dict(schema=1,item=2216698406,source_image=base.ref(trace.IMAGE),rows=rows,
        render_type=17,work_kind=33,source_initializer='0004F740',callback_struct='03A8B300',callbacks=callbacks,
        checked_instructions=checked,native_functions=functions,
        dispatch_chain=['F6C390 callback+70','20EFB0','20D460 native pass/category5',
            '18F0AA0 allocates extern4 0x130 bytes','1B0420 -> 19000A0','source light+E0 -> Compute material',
            '527B90 bind original Compute','18D5290 original GPU dispatch'],
        input_ABI=dict(DeferredLight4=dict(bytes=0x130,source_fill='19000A0',
            scalar68='native instance fade/intensity at +110, actual source math retained',
            scalar70='1910060 tick ->142FC10 ->state+60 ->190F7B0 outarg5 ->1AFE40 instance+24 ->scope+118',
            mat4_index8='native transforms at scope+80..B0; no MC/identity substitution'),
            LightProbeLightInstance67=dict(bytes=0xF0,allocate='96D866',texture22='96D8BD <- 7D11F0 graph resource object+50',
                UAV25='96D913 <- 7D0DC0 graph resource object+58',UAV26='96D929 <- 7D0DC0',UAV27='96D944 <- 7D0DC0',
                vec4_14='19009C9 exact native initial zero; optional 110C290 writes original bounds/tile offset'),
            LightProbe96=dict(pointer='context+4308',grid_x='trunc(source+20)>>3',grid_y='trunc(source+24)>>3',
                grid_z='trunc(source+38); optional bounds dispatch uses110C290')),
        remaining=['native scope96 grid/resource-allocation dimensions and UAV format creation',
            'full scope4 transform and fade scalar math translation',
            'Work33 state+4/+8 original clock initialization, Frame0/7 time inputs and A77F two named channels',
            'original optional bounds dispatch110C290 translation',
            'actual MC scene light-buffer/three-UAV resolve bridge'],
        known_owned_light_resource_bytes_and_AST_preserved=True,
        original_light_Compute_dispatch_static_link_closed=True,all_light_inputs_runtime_closed=False,
        source_only=True,values_evaluated=False,VM_run=False,GL_run=False,MC_run=False,
        compiled=False,runtime_admitted=False,complete_skill=False)
    contract['original_UAV_resource_descriptor']=dict(source_initializer='9715D0@971CFB',
        source_array='03A792E0',source_name='light_grid_cube_basis',original_alias_flags=[3,4,5],
        size_selector=1,internal_format=12,flags=0x4020,dimensions_callback='002D4C30',
        dimensions_callback_argument=3,RTV_or_UAV_typed_format=42,SRV_typed_format=42,
        original_modes={'1_and_4':[32,32,65,1],'3':[192,32,65,1],'other':[32,32,64,1]},
        dimension_callback_side_effects='mode1/4 also write32 to original grid X/Y globals; other modes do not write',
        shared_creation_proof=base.ref(base.EV/'solar_scene_targets_closure_run1/report.json'),
        native_create_format=39,view_format=42,source_format_table_is_immutable=False)
    contract['unregistered_Java_source']=base.ref(base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarGrenadeSourceLighting.java')
    contract['remaining'][0]='scope96 complete producer and original dynamic definition allocation, format39/typed42 is now source-closed'
    base.save(asset/'source_contract.json',contract)
    base.save(a.out/'receipt.json',dict(tool=base.ref(__file__),contract=base.ref(asset/'source_contract.json'),
        lights=5,parameter_buffers=10,original_dispatch_link_static_closed=True,source_only=True,
        VM_run=False,GL_run=False,MC_run=False,compiled=False,runtime_admitted=False,complete_skill=False))
    print(dict(out=str(a.out),lights=5,parameter_buffers=10))


if __name__=='__main__':main()
