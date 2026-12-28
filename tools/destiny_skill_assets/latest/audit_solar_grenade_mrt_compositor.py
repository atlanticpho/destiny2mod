"""Static four-attachment Solar raster/compositor source contract.

All shaders/outputs are copied by full_raster_port_run5. This audit connects the
actual current graph bindings to the original filter/upres consumers. No shader,
VM, native callback, GL or Minecraft execution/compilation is performed.
"""
from __future__ import annotations
import argparse
from pathlib import Path
import struct
import prepare_solar_grenade_field_owner as base
import trace_solar_grenade_geometry_upload as trace
from capstone import x86 as cx

FULL=base.EV/'solar_grenade_full_source_closure_run1'
GLOBALS=Path('E:/A2/solar_grenade_render_globals_20261013_run1/render_globals.json')
MATERIALS=Path('E:/A2/solar_grenade_mrt_compositor_20261013_run1/materials/materials.json')
RESOLVES={0x75:'80C0D192',0x76:'80C0D195',0x77:'80C0D198',0x7A:'80C0D1A3',0x132:'80C0D3F8',0xF9:'80C0D365'}


def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--out',type=Path,required=True);a=parser.parse_args()
    if a.out.exists():raise FileExistsError('Fresh MRT source closure evidence required')
    a.out.mkdir(parents=True)
    n=trace.CurrentNativeIndex(trace.IMAGE,trace.IMAGE_SHA)
    functions=[]
    for rva in [0x97F350,0x980FB0,0x7D2EC0,0x7D1360,0x7D13E0,
                0x18EC600,0x18EDDD0,0x980DE0,0x18F3F90,0xF6BE30,0x972D20,
                0x7D1A10,0x7CFE30,0x7D05F0,0x7CF060]:
        path=a.out/'native'/f'{rva:08X}.asm';n.dump(rva,path);functions.append(base.ref(path))
    # This leaf has no unwind entry. Bound it through its actual final RET,
    # rather than treating absence of unwind metadata as missing source code.
    leaf_start,leaf_end=0x7D1490,0x7D1501
    instructions=list(n.md.disasm(n.image[leaf_start:leaf_end],trace.BASE+leaf_start))
    assert instructions[-1].address==trace.BASE+0x7D1500 and instructions[-1].mnemonic=='ret'
    leaf=a.out/'native'/'007D1490.asm'
    leaf.write_text('; Explicit source leaf boundary7D1490..7D1501; no native execution\n'+
        '\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in instructions)+'\n',encoding='utf8')
    functions.append(dict(**base.ref(leaf),source_start=f'{leaf_start:08X}',source_end_exclusive=f'{leaf_end:08X}',
        source_bytes_sha256=__import__('hashlib').sha256(n.image[leaf_start:leaf_end]).hexdigest()))
    checks={0x97F6CA:'call 0x1407d1360',0x97F6DB:'call 0x1407d1360',
        0x97F705:'call 0x1407d3860',0x97F717:'call 0x1407d3860',
        0x97F798:'mov dword ptr [rcx + 0x4738], 0x81828f82',
        0x97FBE0:'call 0x1407d2ec0',0x97FC75:'call 0x140977420',
        0x7D2F27:'mov rax, qword ptr [rdx + 0x48]',
        0x7D2F56:'mov rax, qword ptr [rdx + 0x48]',
        0x7D2F93:'mov rax, qword ptr [rdx + 0x48]',
        0x7D2FCA:'mov rax, qword ptr [rdx + 0x48]',
        0x7D30F4:'call 0x1418d4b20',
        0x980067:'mov edx, 0x77',0x9800E0:'call 0x1418ec600',
        0x9800FB:'mov edx, 0x76',0x980162:'call 0x1418ec600',
        0x980262:'mov edx, 0x7a',0x980273:'mov edx, 0x132',0x9802EA:'mov edx, 0xf9',
        0x980489:'call 0x1418eddd0',0x980572:'call 0x1418eddd0',
        0x97FDEF:'lea edx, [rdi + 0x75]',0x97FF63:'call 0x1418d3b00',
        0x7D1B01:'call 0x1407cfe30',0x7D005D:'call 0x1407d05f0',
        0x7D0625:'movups xmm0, xmmword ptr [r11]',
        0x7CF18F:'mov qword ptr [rdi + 0x1b498], rax',
        0x18ECCE3:'mov dword ptr [r14 + 0x473c], 0x81818181',
        0x18EE14B:'mov dword ptr [rsi + 0x473c], 0x81818181',
        0x18EE157:'mov byte ptr [rsi + 0x473c], 0x85'}
    checked=[]
    for rva,wanted in checks.items():
        i=next(n.md.disasm(n.image[rva:rva+15],trace.BASE+rva));actual=i.mnemonic+' '+i.op_str
        assert actual==wanted,(f'{rva:08X}',actual)
        checked.append(dict(rva=f'{rva:08X}',instruction=actual,raw_bytes=i.bytes.hex()))
    names={}
    for key,rva in [('RT2',0x9810EF),('RT3',0x981118)]:
        i=next(n.md.disasm(n.image[rva:rva+15],trace.BASE+rva));op=i.operands[1]
        assert op.type==cx.X86_OP_MEM and op.mem.base==cx.X86_REG_RIP
        at=i.address+i.size+op.mem.disp-trace.BASE
        value=n.image[at:at+80].split(b'\0')[0].decode('ascii')
        names[key]=dict(value=value,source_rva=f'{at:08X}',pointer_writer=f'{rva:08X}')
    assert names['RT2']['value']=='volumetrics_intensity0'and names['RT3']['value']=='volumetrics_intensity1'
    # Native logical records are globalContext+16820+slot*80. The initialization
    # calls7D1A10 ->7CFE30 ->7D05F0 through global3A8C4C0, which explains why
    # direct RIP references to3AA2CE0 do not show a separate writer.
    logical=[]
    for index in (64,65,68,69):
        row_at=0x297AF50+index*32;desc_ptr,name_ptr=struct.unpack_from('<QQ',n.image,row_at)
        desc_at,name_at=desc_ptr-trace.BASE,name_ptr-trace.BASE
        assert desc_at==0x297BD30
        descriptor=n.image[desc_at:desc_at+48]
        assert struct.unpack_from('<3I',descriptor)==(6,14,0x1000)
        assert struct.unpack_from('<2I',descriptor,40)==(10,10)
        name=n.image[name_at:name_at+80].split(b'\0')[0].decode('ascii')
        logical.append(dict(slot=index,name=name,row_rva=f'{row_at:08X}',raw_row=n.image[row_at:row_at+32].hex(),
            descriptor_rva=f'{desc_at:08X}',raw_descriptor=descriptor.hex(),
            decoded_current_data_source_not_claimed_immutable=True,
            size_selector=6,width='max(1,u16(viewWidth)>>3)',height='max(1,u16(viewHeight)>>3)',
            depth=1,mip_count=1,internal_format=14,resource_DXGI=9,RTV_DXGI=10,SRV_DXGI=10,
            native_format='R16G16B16A16_FLOAT views over R16G16B16A16_TYPELESS',source_flags=0x1000,
            flags_adjustment='7D05F0 setsbit0x40 when original bufferCount>1; otherwise clearsbit0x40'))
    global_source=base.read(GLOBALS);translated=base.read(FULL/'full_raster_port_run6/receipt.json')
    materials={x['material']:x for x in translated['materials']}
    pipelines=[]
    for index,tag in RESOLVES.items():
        row=global_source['pipelines'][index];assert row['material']==tag
        assert set(materials[tag]['stages'])=={'Vertex','Pixel'}
        assert not any(x['owned_textures']for x in materials[tag]['stages'].values())
        pipelines.append(dict(index=index,name=row['name'],material=tag,
            original_shader_sources={stage:value['source_dxbc']['original']for stage,value in materials[tag]['stages'].items()},
            full_port=materials[tag]))
    mrt_materials=[]
    for tag in ['80C3213D','80C32150','80C35747','80C0D192']:
        row=materials[tag]
        assert row['stages']['Pixel']['source_targets']==[0,1,2,3]
        mrt_materials.append(dict(material=tag,source_state=row['source_render_states'],
            original_selectors=row['original_state_selectors'],Pixel=row['stages']['Pixel']))
    report=dict(schema=1,item=2216698406,source_image=base.ref(trace.IMAGE),tool=base.ref(__file__),
        native_functions=functions,checked_instructions=checked,
        source_render_state_table=base.ref(base.EV/'solar_render_states_closure_run1/report.json'),
        source_scene_target_creation=base.ref(base.EV/'solar_scene_targets_closure_run1/report.json'),
        source_full_raster_port=base.ref(FULL/'full_raster_port_run6/receipt.json'),
        source_direct_DXBC_lowering=base.ref(FULL/'raster_DXBC_source_run4/report.json'),
        four_output_materials=mrt_materials,required_filter_and_resolve_pipelines=pipelines,
        native_four_attachment_binding=dict(function='7D2EC0@97FBE0',consumer='18D4B20',
            original_resource_record_stride=24,original_RTV_offset=0x48,
            RT0='7D1360(graph,0x40 + original scene3D1B8 signed remainder2)',
            RT1='7D1360(graph,0x44 + same source remainder)',
            RT2='7D3860(graph,global2976898)',RT3='7D3860(graph,global297689C)',
            RT2_RT3_names=names,depth_argument=0,source_rt_count=4,
            pass_default_state=0x81828F82,material_high_bit_overrides_retained=True,
            source_native_pass_or_category=19,source_draw_call='97FC75 ->977420',
            dynamic_RT0_RT1_definition_producer_closed=True,source_logical_definitions=logical,
            native_logical_cache_base='3A8C4C0+16820=3AA2CE0',
            original_creation_chain='7D1A10 global3A8C4C0 ->7CFE30 ->7D05F0 ->7D20D0/7D23B0'),
        filter_ABI=dict(function='18EC600',extern84='source matrices, history textures and scalar40',
            extern38_texture_args={'0':5,'1':6,'3':7},extern84_history_texture_args={'0':8,'1':9,'2':10},
            extern84_scalar40_bool_argument=11,
            outputs='original arg12/13/14/15 ->7D2EC0 RT0/1/2/3',
            original_entry_rsp_equals_rbp_plus=0x458,
            override_state=0x81818181,original_shader_output_count_retained=True,
            original_draw=dict(native_primitive_argument=5,first_vertex=0,vertex_count=4,consumer='18ECD19')),
        upres_ABI=dict(function='18EDDD0',extern38='native t0/t1/t2/t3 and vec4 5/6/8/12',
            extern38_texture_args={'0':5,'1':6,'3':7,'4':8},
            extern38_texture2_arg9_pointer_first_qword=True,tile_branch_arg10=True,blend_override_arg11=True,
            output_RT0_arg12=True,original_entry_rsp_equals_current_rsp_plus=0x528,
            extern3='actual depth provider retained',override_states=[0x81818181,0x81818185],
            original_draw_branches=[dict(native_primitive_argument=3,first_vertex=0,vertex_count=0x480),
                dict(native_primitive_argument=5,first_vertex=0,vertex_count=4)],
            shader_vertex_tile_lookup_retained=True,fullscreen_triangle_substitution=False),
        remaining=['complete per-call source texture-ID/history argument binding for18EC600 and18EDDD0',
            'scope84 matrix/history/scalar40 and scope38 geometry/tile producers',
            'original tile texture producer and bounds selectors; draw counts now explicit',
            'actual MC four attachments, depth/stencil and original filter/upres renderer bridge',
            'generic GLSL lowering typed textures, raw register bit casts and D3D Texture.Load OOB/mip semantics'],
        original_four_RTV_order_static_closed=True,original_all_shader_outputs_and_resolve_bodies_preserved=True,
        complete_skill_source_closed=False,whole_skill_test_allowed=False,runtime_admitted=False,
        source_only=True,production_modified=False,registered=False,shader_compiled=False,VM_run=False,GL_run=False,MC_run=False)
    base.save(a.out/'report.json',report)
    print(dict(out=str(a.out),MRT_materials=4,required_resolve_materials=6,translated_resolve_stages=12,
        original_RTV_order_closed=True,complete_skill=False))


if __name__=='__main__':main()
