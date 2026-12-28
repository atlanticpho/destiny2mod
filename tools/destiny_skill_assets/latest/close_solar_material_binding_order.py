"""Freeze the current material CB/TFX/static-SRV binding source order.

Only reads original instructions and writes source evidence. No original
function, expression, shader, Java, GL or game is compiled or executed.
"""
import argparse
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from trace_solar_grenade_geometry_upload import CurrentNativeIndex, IMAGE, IMAGE_SHA, BASE


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out',type=Path,required=True)
    a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh native binding evidence required')
    a.out.mkdir(parents=True)
    n=CurrentNativeIndex(IMAGE,IMAGE_SHA)
    stages=[('Vertex',2,0xD76790,0xD767BB,0xD767E4,0xB0,0xD76875,0x18D4640),
            ('Pixel',1,0xD76BE0,0xD76C0B,0xD76C34,0x38,0xD76CC2,0x18D50D0),
            ('Compute',5,0xD770A0,0xD770F7,0xD77120,0x238,0xD771B1,0x18D41D0)]
    functions={}
    for r in [0xD76590,0x524B50,0x527B90]+[x[2]for x in stages]+[x[-1]for x in stages]:
        path=a.out/'functions'/f'{r:08X}.asm';n.dump(r,path);functions[f'{r:08X}']=base.ref(path)
    rows=[]
    for stage,encoded,entry,tfx_call,cb_call,device_cb_offset,texture_call,texture_fn in stages:
        tfx=next(n.md.disasm(n.image[tfx_call:tfx_call+5],BASE+tfx_call))
        texture=next(n.md.disasm(n.image[texture_call:texture_call+5],BASE+texture_call))
        if tfx.mnemonic!='call' or tfx.op_str!=hex(BASE+0xD76590):raise ValueError('Current TFX call differs')
        if texture.mnemonic!='call' or texture.op_str!=hex(BASE+texture_fn):raise ValueError('Current static SRV call differs')
        rows.append(dict(stage=stage,encoded_stage=encoded,source_entry=f'{entry:08X}',
            TFX_call=f'{tfx_call:08X}',TFX_interpreter='00524B50',TFX_wrapper='00D76590',
            material_CB_device_call=f'{cb_call:08X}',material_CB_device_vtable_offset=device_cb_offset,
            static_texture_call=f'{texture_call:08X}',static_texture_function=f'{texture_fn:08X}',
            binding_order=['source_CBuffer_defaults_copy','original_TFX_instructions_in_source_order',
                'original_material_constant_buffer_bind','static_texture_rows_in_source_order'],
            static_texture_row_stride=24,static_texture_slot_offset=0,static_texture_handle_offset=8,
            static_texture_overrides_earlier_TFX_same_stage_SRV_slot=True,
            native_invalid_texture_handle_binds_null=True,
            source_TFX_mapping_failure_does_not_skip_later_CB_or_static_texture_binding=True,
            actual_static_texture_views_require_original_payload_and_sRGB_record=True))
    source=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarOwnedMaterialBindings.java'
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source_image=base.ref(IMAGE),
        functions=functions,stages=rows,unregistered_binding_source=base.ref(source),
        source_TFX_default_copy=dict(function='00D76590',count_field='+30',relative_pointer_field='+38',
            copy_address='00D7661B..00D76644 / 00D766D4..00D7670F',
            interpreter_call='00D76670',native_device_map_failure='00D765F8..00D765FA ->00D76714',
            default_uint_bits_retained_in_original_material_bits_run2=True),
        native_device_and_sampler_state_registration_not_executed=True,
        static_null_native_branch_retained_in_source_evidence_not_used_as_missing_resource_substitute=True,
        source_only=True,compiled=False,formulas_evaluated=False,native_code_executed=False,
        VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False,complete_skill=False,whole_skill_test_allowed=False))
    print(dict(stage_binding_orders=len(rows),source_only=True))


if __name__=='__main__':main()
