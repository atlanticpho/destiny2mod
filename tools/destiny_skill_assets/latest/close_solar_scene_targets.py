"""Preserve original Solar scene-target formats, dimensions and MRT binding.

Static source decoding only; no texture, device, expression or effect is run.
"""
import argparse,json,struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex,BASE,pin,ROOT


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out',type=Path,required=True)
    args=ap.parse_args()
    if args.out.exists():raise FileExistsError('Fresh source evidence required')
    args.out.mkdir(parents=True)
    n=CurrentNativeIndex();functions=[]
    for rva in (0x7D18E0,0x7D3860,0x7D3920,0x7D3FC0,0x7D20D0,0x7D23B0,
                0x499B40,0x497270,0x7D2EC0,0x7C2F90,0x7BDB10,
                0x7BF2D0,0x7CF060,0x7D1A10,0x9715D0,0xF6BE30):
        p=args.out/f'{rva:08X}.asm';n.dump(rva,p);functions.append(pin(p))
    exact=[]
    for rva,expected in {
        0x7D2186:'mov r10d, dword ptr [r13 + r10*4 + 0x297be50]',
        0x7D21B5:'mov dword ptr [rbp - 0x59], r10d',
        0x7D221A:'call 0x140499b40',
        0x499BAB:'call qword ptr [rax + 0x28]',
        0x7D22D3:'call 0x140497270',
        0x4972DD:'call qword ptr [rax + 0x30]',
        0x7D245C:'mov eax, dword ptr [rdx]',
        0x7D24AB:'call qword ptr [r10 + 0x48]',
        0x7D24EB:'mov eax, dword ptr [rsi]',
        0x7D2533:'call qword ptr [r10 + 0x38]',
        0x7D2597:'call qword ptr [r10 + 0x40]',
        0x7BF305:'mov qword ptr [rbp + 0x1b4], 0xe',
        0x7BF4B6:'mov qword ptr [rbp + 0x94], 0xe',
        0x7CF073:'mov qword ptr [rcx + 0x1b478], rdx',
        0x7CF261:'cmp ebx, 2',
        0x7CF284:'cvttss2si edx, xmm1',
        0x7CF2A7:'mov qword ptr [rdi + 0x1b4b8], rax',
        0x7D2F2B:'mov qword ptr [rsp + 0x48], rax',
        0x7D2F5A:'mov qword ptr [rsp + 0x50], rax',
        0x7D30F4:'call 0x1418d4b20',
    }.items():
        i=next(n.md.disasm(n.image[rva:rva+16],BASE+rva))
        actual=i.mnemonic+' '+i.op_str
        if actual!=expected:raise ValueError(f'Original instruction changed {rva:X}: {actual}')
        exact.append(dict(rva=f'{rva:08X}',instruction=actual,bytes=i.bytes.hex()))
    table=n.image[0x297BE50:0x297BE50+17*4]
    p=args.out/'original_internal_format_map.bin';p.write_bytes(table)
    formats=list(struct.unpack('<17I',table))
    assert formats[12:15]==[39,19,9]
    bit_sizes=list(struct.unpack_from('<17I',n.image,0x227DD60))
    assert struct.unpack_from('<f',n.image,0x227A65C)[0]==360.0
    depths={}
    for index in (0,4):
        rva=struct.unpack_from('<Q',n.image,0x2977210+index*8)[0]-BASE
        raw=n.image[rva:rva+48];p=args.out/f'depth_descriptor_{index}.bin';p.write_bytes(raw)
        depths[str(index)]=dict(source=pin(p),rva=f'{rva:08X}',u32=list(struct.unpack('<12I',raw)))
    assert depths['0']['u32'][0:3]==[2,13,0]
    assert depths['0']['u32'][10:12]==[20,21]
    assert depths['4']['u32'][10:12]==[20,22]
    report=dict(schema=1,tool=pin(__file__),source_image_sha256=n.sha256,functions=functions,
        exact_instructions=exact,
        internal_format_map=dict(rva='0297BE50',source=pin(args.out/'original_internal_format_map.bin'),
            DXGI_enums=formats,original_bits_per_pixel=bit_sizes,
            provenance='Hash-frozen current decoded initialized data; not raw encrypted EXE and not an invented zero/default'),
        external_ABI_references=[
            'https://learn.microsoft.com/en-us/windows/win32/api/dxgiformat/ne-dxgiformat-dxgi_format',
            'https://learn.microsoft.com/en-us/windows/win32/api/d3d11/ns-d3d11-d3d11_texture2d_desc'],
        source_descriptor=dict(size_selector_offset=0,internal_format_offset=4,flags_offset=8,
            size_literal_offset=12,size_callback_offset=24,size_callback_argument_offset=32,
            RTV_or_DSV_DXGI_offset=40,SRV_DXGI_offset=44,
            dimensions='selector0 literal4xu16,1 callback(arg32),other original dimensionTable[selector]'),
        original_creation='7D3860 ->7D3920 ->7D3FC0 ->7D20D0 ->499B40 or497270 ->original D3D11 device',
        screen_targets=dict(names=['post_level2_downsampled','post_level2_motion_blur'],
            size_selector=10,internal_format=14,flags=0,resource_DXGI=9,RTV_DXGI=10,SRV_DXGI=10,
            format='R16G16B16A16_FLOAT views over R16G16B16A16_TYPELESS storage',
            size_source='7CF060 writes dimensionTable[10] at owner1B4B8',
            width='max(1,u16(trunc_f32((float(u16(viewWidth))/float(u16(viewHeight)))*360.0)))',
            height='source mode==2 ?266:360',depth=1,mip_count=1,
            width_is_not_recomputed_from_height=True,
            prepass='7BDB10 ->7C2F90 ->7D2EC0: RT0 downsampled,RT1 motion blur,depth0',
            radial_input='7BC040 texture0 reads only motion blur target; weighted branch also reads downsampled target'),
        depth_source=dict(descriptors=depths,internal_format=13,resource_DXGI=19,
            DSV_DXGI=20,depth_SRV_DXGI=21,stencil_SRV_DXGI=22),
        light_source=dict(registration='9715D0 loop971CFB ->7D18E0; three slots at3A792E0',
            size_selector=1,size_callback='002D4C30',size_callback_argument=3,
            internal_format=12,resource_DXGI=39,flags='00004020',RTV_DXGI=42,SRV_DXGI=42,UAV_DXGI=42,
            format='R32_UINT views over R32_TYPELESS storage',
            original_three_dimensional_shape_provider_still_to_bind=True),
        MRT_binding=dict(source='7D2EC0',resource_pointer='owner+28+renderID*24',
            colour_view='resource+48',shader_view='resource+50',
            arguments='r8=RT0,r9=RT1,arg5=RT2,arg6=RT3,edx=depth,arg7=setViewport',
            ordered_views='stack48,50,58,60 ->18D4B20',
            prior_shader_read_unbound_before_render_target=True),
        source_only=True,whole_skill_test_allowed=False,complete_skill_source_closed=False,
        device_created=False,shader_compiled=False,VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False)
    p=args.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=pin(p),whole_skill_test_allowed=False)))


if __name__=='__main__':main()
