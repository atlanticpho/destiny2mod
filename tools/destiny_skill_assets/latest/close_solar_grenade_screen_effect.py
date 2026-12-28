"""Decode and preserve the original Solar work23 screen-effect source chain.

Static resource/AST/shader translation only. No original expression or shader
is evaluated, compiled, displayed, or registered with a client.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import struct
from pathlib import Path

from close_solar_grenade_work_clocks import CurrentNativeIndex, BASE, pin, ROOT
from stage_solar_grenade_light_compute import source_tfx
from export_solar_batch_materials import translate, make_stage, save, text, copy, read
from stage_solar_grenade_full_raster import state_selection
from solar_raster_dxbc_source import lower as lower_dxbc,source_canvas_wrapper
from dxbc_assembly import disassemble

EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
SOURCE = _project_path(Path('E:/A2/solar_grenade_screen_materials_20261013_run2'))
GLOBALS = _project_path(Path('E:/A2/solar_grenade_render_globals_20261013_run1'))
DEFINITION = _project_path(Path('E:/A2/solar_grenade_nonparticle_20261013_run1/raw/80C36B12.bin'))
PARAMETERS = _project_path(Path('E:/A2/solar_grenade_nonparticle_dependencies_20261013_run1/raw'))


def decode_parameters(tag):
    path = PARAMETERS/(tag+'.bin')
    data = path.read_bytes()
    arrays = {}
    for name, at, stride in (('bytecode', 0x30, 1), ('constants', 0x40, 16), ('defaults', 0x60, 16)):
        count, relative = struct.unpack_from('<Qq', data, at)
        start = at+0x18+relative
        if start < 0 or start+count*stride > len(data):
            raise ValueError('Original parameter array exceeds its resource')
        values = list(data[start:start+count]) if stride == 1 else [
            list(struct.unpack_from('<4f', data, start+i*16)) for i in range(count)]
        arrays[name] = dict(count=count, field_offset=at, relative=relative,
                            data_offset=start, stride=stride, values=values)
    ast = source_tfx(dict(bytecode=arrays['bytecode']['values'],
                          tfx_constants=arrays['constants']['values']))
    return dict(source=pin(path), arrays=arrays, AST=ast,
                values_evaluated=False, defaults_are_original_resource_bytes=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', required=True, type=Path)
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError('Fresh source evidence required')
    args.out.mkdir(parents=True)
    native = CurrentNativeIndex()
    snapshots = []
    for rva in (0x769C50, 0x76D550, 0x76DD80, 0x76D920, 0x76E860,
                0x76C6C0, 0xB1DF80, 0x96E3A0, 0x76A430, 0x18F74F0,
                0x775F20, 0x7796D0, 0x77B1D0, 0x7792F0, 0x7BD930,
                0x7BC670, 0x7BC040, 0x7C26D0, 0x18E8380,
                0x7BB160, 0x7BDB10, 0x7C2F90, 0x7BF2D0, 0x7D18E0,
                0x527990, 0x524B50,0x18F3F90,0xF6BE30,0x9715D0,0x97EBB0):
        path = args.out/'native'/f'{rva:08X}.asm'
        native.dump(rva, path)
        snapshots.append(pin(path))
    leaf = list(native.md.disasm(native.image[0x978510:0x97853F], BASE+0x978510))
    assert leaf[-1].mnemonic == 'ret' and leaf[-1].address+leaf[-1].size == BASE+0x97853F
    path = args.out/'native/00978510_bounded_leaf.asm'
    text(path, '\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in leaf)+'\n')
    snapshots.append(pin(path))
    stencil_leaf=list(native.md.disasm(native.image[0xF6BFF0:0xF6BFFB],BASE+0xF6BFF0))
    assert stencil_leaf[-1].mnemonic=='jmp' and stencil_leaf[-1].op_str=='0x1407d3860'
    path=args.out/'native/00F6BFF0_bounded_tail_leaf.asm'
    text(path,'\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in stencil_leaf)+'\n');snapshots.append(pin(path))
    instructions = []
    for rva, expected in {
        0x77B228: 'movss xmm0, dword ptr [r8 + r10 + 0x390]',
        0x77B26B: 'ja 0x14077b27d',
        0x77B2A0: 'mov eax, dword ptr [rcx + 0x2c]',
        0x77B2A6: 'mov eax, dword ptr [rcx + 0x30]',
        0x779348: 'movss xmm0, dword ptr [r8 + r10 + 0x398]',
        0x77938B: 'ja 0x1407793a9',
        0x7793BE: 'mulss xmm0, dword ptr [r8 + r10 + 0x350]',
        0x7793C8: 'movss dword ptr [rsi + 0x20], xmm0',
        0x7BC0F8: 'lea r8d, [r15 + 3]',
        0x7BC120: 'lea r8d, [r15 + 0x39]',
        0x7BC161: 'call 0x1407d11f0',
        0x7BC1BE: 'call 0x1407d11f0',
        0x7BC47D: 'mov ebx, 0x165',
        0x7BC486: 'mov eax, 0x167',
        0x7BC4AC: 'movups xmmword ptr [r15 + 0x90], xmm3',
        0x7BC4C5: 'call 0x140d75ef0',
        0x7BC4E5: 'call 0x1407c26d0',
        0x7C273D: 'mov r8d, 0x26',
        0x7C2749: 'call 0x140527990',
        0x7C27C2: 'movups xmmword ptr [rsi + 0x50], xmm4',
        0x7C27F3: 'call 0x1418d3b00',
    }.items():
        ins = next(native.md.disasm(native.image[rva:rva+16], BASE+rva))
        actual = ins.mnemonic+' '+ins.op_str
        if actual != expected:
            raise ValueError(f'Source instruction changed {rva:08X}: {actual}')
        instructions.append(dict(rva=f'{rva:08X}', instruction=actual, bytes=ins.bytes.hex()))
    opcode_handlers={15:0x524EBE,19:0x525111,21:0x525174,42:0x52591B,
                     52:0x5260B9,53:0x526229,67:0x526B2D,68:0x526B5C}
    for opcode, handler in opcode_handlers.items():
        assert struct.unpack_from('<I', native.image, 0x5277DC+opcode*4)[0] == handler
    parameters = {tag:decode_parameters(tag) for tag in ('80C3A5C4', '80C3A5DC')}
    assert set(parameters['80C3A5C4']['AST']['outputs']) == {'0'}
    assert set(parameters['80C3A5DC']['AST']['outputs']) == {'12'}
    assert parameters['80C3A5DC']['arrays']['defaults']['count'] == 13
    defraw = DEFINITION.read_bytes()
    assert len(defraw) == 80
    assert struct.unpack_from('<4I', defraw, 0x2C) == (0x80C3A779, 0x80C3A779, 0xFFFFFFFF, 0xFFFFFFFF)
    assert struct.unpack_from('<2I', defraw, 0x40) == (0x80C3A5C4, 0x80C3A5DC)
    globals_source = read(GLOBALS/'render_globals.json')
    assert read(SOURCE/'source_freeze_materials.json')['before_after_frozen']
    assert read(GLOBALS/'source_freeze_render_globals.json')['before_after_frozen']
    pipelines = {str(i):globals_source['pipelines'][i] for i in
                 (0x165,0x167,0x158,0x159,0x15A,0x15B,0x1D0,0x1D1,0x1D2,0x1D3)}
    assert [pipelines[str(i)]['material'] for i in (0x165, 0x167)] == ['80C0D497', '80C0D49D']
    for start in (0x158,0x1D0):
        assert [pipelines[str(i)]['material'] for i in range(start,start+4)] == [
            '80C0D470','80C0D473','80C0D476','80C0D479']
    scopes = {}
    for scope in globals_source['scopes']:
        if scope['name'] in ('postprocess', 'view'):
            scopes[scope['name']] = dict(source=scope, AST={
                stage:source_tfx(value) for stage, value in scope['stages'].items()})
    asset = args.out/'source_port'
    material_records = []
    for material in read(SOURCE/'materials/materials.json'):
        stages = {}
        for name, stage in material['stages'].items():
            source = SOURCE/'materials'/f'{material["material"]}_{name}'
            shader_text = source.with_suffix('.hlsl').read_text()
            assembly=disassemble(source.with_suffix('.bin').read_bytes())
            body, abi = lower_dxbc(assembly,name,shader_text)
            ast = source_tfx(stage)
            body_path = asset/'shaders'/f'{material["material"]}_{name}_body.glsl'
            wrapper_path = asset/'shaders'/f'{material["material"]}_{name}_unadmitted.glsl'
            text(body_path, body)
            text(wrapper_path, source_canvas_wrapper(body, abi, name))
            originals = {}
            asm_path=asset/'original'/source.with_suffix('.asm').name
            text(asm_path,assembly);originals['.asm']=pin(asm_path)
            for ext in ('.bin', '.hlsl'):
                target = asset/'original'/source.with_suffix(ext).name
                copy(source.with_suffix(ext), target)
                originals[ext] = pin(target)
            assert not stage['textures'], 'Unexpected owned texture needs complete original mip export'
            stages[name] = dict(original=originals, shader=stage['shader'],
                source_constants=stage['cbuffer'], source_samplers=stage['samplers'],
                parameter_AST=ast, ABI=abi, translated_body=pin(body_path),
                unadmitted_wrapper=pin(wrapper_path), all_original_branches_retained=True,
                all_scene_texture_samples_retained=True, compiled=False, executed=False)
        material_records.append(dict(material=material['material'], stages=stages,
            render_states=material['render_states'], state_selection=state_selection(material['render_states']['raw'])))
    report = dict(schema=1, inventory_hash=2216698406, source_version='245048.26.10.05.2202.v500_live.main',
        source_image_sha256=native.sha256, tool=pin(__file__), native_functions=snapshots,
        exact_instructions=instructions, source_definition=pin(DEFINITION), parameters=parameters,
        source_materials=pin(SOURCE/'materials/materials.json'),
        source_freeze=pin(SOURCE/'source_freeze_materials.json'),
        rendering_globals=pin(GLOBALS/'render_globals.json'), pipelines=pipelines, shared_scopes=scopes,
        original_render_states=pin(EV/'solar_render_states_closure_run1/report.json'),
        source_TFX=dict(opcode_handlers={str(k):f'{v:08X}' for k,v in opcode_handlers.items()},
            cubic_order='(c0*x+c1)*(x*x)+(c2*x+c3)',
            opcode19='source stack base,target,fraction -> base+(target-base)*fraction',
            immediate67_68='constant[index]+(constant[index+1]-constant[index])*fraction',
            saturate='SSE max(source,0), then min(result,1); equal or NaN chooses second operand',
            AST_decoder=pin(_project_path(ROOT/'tools/destiny_skill_assets/latest/stage_solar_grenade_light_compute.py')),
            unregistered_Java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSourceTfx.java'))),
        full_shader_ports=material_records,
        source_DXBC_lowering=dict(tool=pin(_project_path(ROOT/'tools/destiny_skill_assets/latest/solar_raster_dxbc_source.py')),
            HLSL_arithmetic_not_used=True,original_uint_texture_and_register_bits_retained=True,
            canvas='offscreen source row0 equals GL texture row0; wrapper flips original clip Y and remaps clip Z from D3D to GL',
            MC_final_compositor_and_culling_bridge_still_required=True),
        prepass_stencil=dict(scope='55 texture1',source_chain='18F3F90 +30 ->ctx2B8 ->7BD930 ctx84 ->7BB160 scope55+8',
            original_getter='F6BFF0: global2972668 ->7D3860',
            original_registration='F6BE30 ->981920(4) ->7D1C70 aliases depth_stencil_read',
            source_resource_DXGI=19,source_SRV_DXGI=22,shader_resource_type='Texture2D<uint4>',
            used_component='y',required_GL_view='integer stencil view, stencil value mapped to green, missing channels from original DXGI view',
            mip_count=1,out_of_bounds_stencil=0),
        prepass_distortion=dict(scope='55 texture0',original_name='distortion',name_rva='02279C38',
            registration='9715D0 ->7D18E0 ->global2976968; sizeSelector3,internalFormat5,RTV/SRV28',
            source_chain='96D320 creates target,97EBB0 renders pass8,96E3A0 r15 ->7BD930 ctx8C ->7BB160 scope55+0',
            scope55_vector2='when source target present: (0.1328125, float(fullWidth)*0.1328125/float(fullHeight),0,0); absent original ID0 writes zero vector and null SRV',
            presence_is_original_branch_not_an_invented_missing_resource_default=True),
        lifecycle=dict(start='769C50 ->76DD80 pool297C2B0, with source work duration and attachment selector',
            end='76E860 removes instance and decrements source sequence384',
            update='76D920 source age1C and expiry08, both original pools',
            frame_export='B1DF80 ->76C6C0 records96B at scene3EBF0, count403F0',
            view_aggregate='96E3A0 ->76A430 ->18F74F0; full original work weights and view gates retained',
            record_sort='7796D0, prior to first positive radial record selection'),
        extern77=dict(allocation_bytes=28,
            field0='distance falloff: clamp((length(viewD0-worldPosition)-definition10)/definition14), with original inside-radius and reject branches',
            field4='normalized viewC0 dot delta, remapped by0.5; native degenerate branch1',
            field8='clamp(source age/selected duration), or original zero branch for duration<=0',
            field12='source age', field16='actor scalar', field20='original cylinder gate', field24='source work weight'),
        screen_effect=dict(original_parameter_row12='(0,1,4*saturate(cubic(saturate(extern77:2),source constants2)),6)',
            colour_texture_branch=dict(consumer='77B1D0', guard='row12.x>0', original_row12_x=0,
                selected_by_this_original_program=False, resource='80C3A779',
                texture_source=pin(_project_path(Path('E:/A2/solar_grenade_lut_20261013_run2/receipt.json')))),
            radial_branch=dict(consumer='7792F0', guard='row12.z>0', strength='row12.z*original aggregate weight',
                radial_parameter='row12.w=6', projection='77940F..7794D7 original view matrix/projection guards',
                dispatch='7BD930 ->7BC670 ->7BC040 ->D75EF0 pipeline165/167 ->7C26D0',
                scope57_vec9='original projected XY, parameter6, original strength',
                original_matrix_opcode52='For each right row: (w*left3+z*left2)+(y*left1+x*left0)',
                postprocess38=dict(texture0='7BC161 SRV of ctxA4 post_level2_motion_blur produced by7BB160->7BDB10',
                    texture1='7BC1BE sceneSRV for fifth argument',
                    texture2='7BC463 sceneSRV ctx9C only when original feature enabled',
                    vec5='7C27C2 target dimensions and reciprocals',
                    vec6='7BC255 secondary source dimensions and reciprocals',
                    vec12='7BC223 original identity tint constant',
                    vec19='7BC43D..7BC45B callerCC/D0/D4 values')),
            prepass=dict(dispatch='7BB160 ->7BDB10 ->7C2F90',
                source_colour='7BB191/7BB1C1 reads first render ID at ctx90; r9 to7BDB10',
                downsampled_target='ctx9C from7BB2CB, global2976048 initialized7BF861..7BF880',
                motion_blur_target='ctxA4 from7BB310, global2976050 initialized7BF892..7BF8B1',
                resource_names=['post_level2_downsampled','post_level2_motion_blur'],
                pipeline_select='motion active: no rescale158/1D0; rescale selects159/1D1,15A/1D2,15B/1D3 by original source/target width and height thresholds3',
                all_four_original_materials_included=True,
                original_depth_of_field_branches='7BB8C0 and7BB540 remain explicit source dependencies when ctxA9 enabled')),
        remaining=['Original scene resource IDs/encodings and optional depth-of-field prepass branches',
            'Original projection global initializer and source runtime camera transforms',
            'Actual Minecraft scene equivalents and complete whole-skill resource/phase integration'],
        source_only=True, complete_skill_source_closed=False, whole_skill_test_allowed=False,
        values_evaluated=False, shader_compiled=False, VM_run=False, GL_run=False, MC_run=False,
        production_modified=False, runtime_admitted=False)
    save(args.out/'report.json', report)
    print(json.dumps(dict(report=pin(args.out/'report.json'), materials=len(material_records),
        complete_skill_source_closed=False, whole_skill_test_allowed=False)))


if __name__ == '__main__':
    main()
