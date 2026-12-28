"""Current native Solar t2 producer/TFX/D3D static evidence, never executed FX."""
from __future__ import annotations
import argparse
from pathlib import Path
import struct
import trace_solar_grenade_geometry_upload as native
import solar_tfx_bindings as tfx
import export_solar_grenade_full_geometry_sources as geometry


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,required=True)
    args=parser.parse_args()
    if args.out.exists():raise FileExistsError('Fresh original source evidence required')
    args.out.mkdir(parents=True)
    n=native.CurrentNativeIndex(native.IMAGE,native.IMAGE_SHA)
    functions={}
    for rva in (0x38E8C0,0x773A60,0x3867B0,0x527990,0x524B50,0x18D4E20,0x18D5140,
                0x493410,0x499C00,0x391CE0,0x38D920,0x390960,0x1912470,0x18D3B00):
        p=args.out/'native'/f'{rva:08X}.asm';n.dump(rva,p);functions[f'{rva:08X}']=native.base.ref(p)
    for start,end in ((0x38E890,0x38E8BA),(0x493240,0x4932CA)):
        p=args.out/'native'/f'{start:08X}.asm'
        p.write_text('; Exact bounded original leaf instruction window; no unwind function boundary\n'+'\n'.join(
            f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in n.md.disasm(n.image[start:end],native.BASE+start))+'\n',encoding='utf8')
        functions[f'{start:08X}']=native.base.ref(p)
    required={
        0x5279C3:'mov qword ptr [rcx + rsi*8 + 0x4008], rdx',
        0x526EFF:'movss xmm0, dword ptr [rax + rcx*4]',
        0x526FA6:'mov rcx, qword ptr [rax + rcx*8]',
        0x38EA7E:'movss dword ptr [r15 + 0x128], xmm0',
        0x38EEB8:'mov qword ptr [r15], rax',
        0x38EEDE:'movss dword ptr [r15 + 0x12c], xmm1',
        0x38EEE7:'movss dword ptr [r15 + 0x130], xmm0',
        0x5271A6:'and r8d, 0x1f',0x5271AA:'shr edx, 5',
        0x5271AD:'call 0x1418d4e20',0x18D517B:'call qword ptr [rax + 0xc8]',
        0x18D4E75:'call qword ptr [rax + 0x218]',
        0x773C38:'mov ebx, dword ptr [rcx + 0xa8]',
        0x773C3E:'mov r8d, dword ptr [rcx + 0xb8]',
        0x386CE4:'mov dword ptr [rdi + 0xb8], eax',
        0x499C4A:'mov r8d, dword ptr [rcx + rax*4 + 0x22772a0]',
        0x499CA7:'call qword ptr [rax + 0x38]',
        0x19125E7:'movzx r15d, byte ptr [rax + 0x150]',
        0x191262E:'movss dword ptr [r14 + 0x114], xmm0',
        0x1912637:'movss dword ptr [r14 + 0x118], xmm1',
        0x1912652:'lea r9d, [rsi*2 - 2]',
        0x493267:'lea r11d, [r9 + 2]',
        0x18D3B69:'call qword ptr [rax + 0x68]',
    }
    checked=[]
    for rva,expected in required.items():
        ins=next(n.md.disasm(n.image[rva:rva+16],native.BASE+rva))
        actual=ins.mnemonic+' '+ins.op_str
        if actual!=expected:raise ValueError(f'Current original instruction differs @{rva:X}: {actual}')
        checked.append(dict(rva=f'{rva:08X}',instruction=actual,bytes=ins.bytes.hex()))
    dispatch={f'{op:02X}':f'{struct.unpack_from("<I",n.image,0x5277DC+op*4)[0]:08X}'
              for op in (0x4A,0x4B,0x4D,0x4F,0x52,0x57,0x59)}
    assert dispatch=={'4A':'00526EE7','4B':'00526F17','4D':'00526F8E','4F':'00527010',
                      '52':'00527066','57':'0052718D','59':'00527329'}
    assert struct.unpack_from('<I',n.image,0x22772A0+2*4)[0]==2
    assert n.image[0x2276880+2]==128
    geometry_dispatch=[struct.unpack_from('<I',n.image,0x191270C+i*4)[0] for i in range(7)]
    assert geometry_dispatch[2]==0x191250E and geometry_dispatch[4]==0x191257A
    assert n.image[0x218C2E8:0x218C2EC]==bytes.fromhex('0000803f')
    assert struct.unpack_from('<I',n.image,0x2279380+5*4)[0]==5
    layers=[]
    for particle,contract in geometry.SEGMENTS.items():
        source=native.base.read(native.base.OUT/f"material_stage_run1/materials/{contract['material']}/material.json")
        original=source['stages']['Vertex']['original_material_stage']
        ast=tfx.decode(original)
        binding,=ast['bindings']
        assert binding==dict(kind='opaque_0x57',encoded_target=66,
            expression=dict(op='input',kind='texture',extern=27,name='Particle',index=0),purpose_confirmed=False)
        confirmed=dict(binding,kind='native_buffer_SRV',purpose_confirmed=True,
            native_opcode=0x57,source_shader_stage_id=2,source_shader_stage='Vertex',source_register=2,
            producer='38E8C0@38EEA6/38EEB8: resource+28 original SRV copied to Particle0',
            consumer='52718D ->18D4E20(stage2,slot2) ->18D5140 ->D3D context vtable+C8',
            original_resource_bytes_and_upload_executed=False)
        ast['bindings']=[confirmed]
        ast['opaque_binding_present']=False
        program=native.base.read(native.base.OUT/f"cpu/{contract['program']}/decoded.json")
        program_raw=native.base.raw(native.base.RAW/(contract['program']+'.bin'))
        layers.append(dict(particle=particle,material=contract['material'],source_geometry_mode=program['geometry_mode'],
            original_TFX=original,source_TFX_with_current_native_binding_proof=ast,
            Particle74=dict(byte_offset=0x128,writer='38EA7E',value='source count ECX to38E8C0; 773A60 per-emitter A8 or original stage record+8'),
            Particle75=dict(byte_offset=0x12C,writer='38EEDE',value='original draw descriptor +16 CPU stride or +17 explicit-resource stride, uint8 ->float'),
            Particle76=dict(byte_offset=0x130,writer='38EEE7',value='original chosen CPU or explicit-resource buffer byteOffset /16, signed truncation ->float'),
            source_stride_vec4=contract['rows'],draw_record_source_traced=True,
            original_draw=dict(geometry_mode=program['geometry_mode'],
                angular_slices=program_raw[0x150] if program['geometry_mode']==4 else None,
                mode2_does_not_read_angular_slice_count=program['geometry_mode']==2,
                Particle69='i*(1/source program+150)' if program['geometry_mode']==4 else 'no source write in mode2',
                Particle70='(i+1)*(1/source program+150)' if program['geometry_mode']==4 else 'no source write in mode2',
                primitive_count='2*N-2',actual_vertex_count='2*N',first_vertex=0,
                only_draw_if='N>1',native_primitive_mode=5,D3D_topology=5,
                primitive_helper='493240 mode5 adds2 before18D3B00',
                final_Draw='18D3B00 context vtable+68'),
            original_t2_bytes_captured=False,original_upload_and_entire_skill_dispatch_closed=False))
    report=dict(schema=1,source_version=native.base.cpu.SOURCE_VERSION,image=native.base.ref(native.IMAGE),
        tool=native.base.ref(__file__),functions=functions,exact_instructions=checked,
        current_TFX_dispatch_table=dict(rva='005277DC',rows=dispatch),
        current_scope_table='527990 writes context[scope*8+4008];524B50 op4A/4D consume the same pointer table',
        original_geometry_dispatch=dict(table='0191270C',rows=[f'{x:08X}' for x in geometry_dispatch],
            mode2='191250E ->38E890',mode4='191257A inline angular loop',
            angular_fraction_numerator=dict(rva='0218C2E8',bytes='0000803f',value=1.0)),
        source_SRV_format_table=dict(table='022772A0',index=2,value=2,bits_table='02276880',bits=128,
            native_creation='391CE0 ring source AC59C0→AC6D90→493410→499C00; original format2,128bits,16byte element',
            source_format_name='DXGI_FORMAT_R32G32B32A32_FLOAT',source_D3D_SRV_creation_vtable_offset='0x38'),
        layers=layers,binding_protocol_closed=True,source_Particle0_74_75_76_writers_closed=True,
        source_geometry2_and4_draw_ABI_closed=True,
        unknown=['CPU render heap ->ring buffer actual data upload lifetime/fence',
                 'Complete native per-emitter draw record construction and frame ordering',
                 'Full skill dispatch, external input and compositor closure',
                 'Original native math backend execution equivalence'],
        native_code_executed=False,VM_run=False,GL_run=False,MC_run=False,
        individual_effect_test_run=False,complete_skill=False,whole_skill_test_allowed=False,
        production_modified=False)
    native.base.save(args.out/'report.json',report)
    print(dict(current_TFX_VM='00524B50',binding_protocol_closed=True,Particle_0_74_75_76_writers=True,
               source_layers=len(layers),GL_run=False,MC_run=False,complete_skill=False))


if __name__=='__main__':main()
