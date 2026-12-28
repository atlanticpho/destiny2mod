"""Preserve all original shaders that produce the Solar radial depth input.

Source-only decoding and translation. No compiler, VM, native execution,
graphics context, game, or rendering harness is created by this tool.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex,BASE,ROOT,pin
from export_solar_batch_materials import translate,make_stage,copy,text,read
from stage_solar_grenade_light_compute import source_tfx
from solar_depth_compute_source import lower
from solar_raster_dxbc_source import lower as raster_lower,source_canvas_wrapper
from dxbc_assembly import disassemble

SOURCE=_project_path(Path('E:/A2/solar_grenade_depth_prepasses_20261013_run1'))
GLOBALS=_project_path(Path('E:/A2/solar_grenade_render_globals_20261013_run1'))
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
    args=ap.parse_args()
    if args.out.exists():raise FileExistsError('Fresh evidence directory required')
    args.out.mkdir(parents=True)
    native=CurrentNativeIndex();functions=[]
    for rva in (0x96D320,0x972D20,0x18F3F90,0xA2B7E0,0xF6B570,0x18E5910,
                0x18E7730,0x18E7980,0x18E7F90,0x18E8380,0x18E84A0,
                0x7D1360,0x7D18E0,0x7D3860):
        path=args.out/'native'/f'{rva:08X}.asm';native.dump(rva,path);functions.append(pin(path))
    for start,end in ((0x7D0DC0,0x7D0DD1),(0x7D11F0,0x7D1201)):
        instructions=list(native.md.disasm(native.image[start:end],BASE+start))
        assert instructions[-1].mnemonic=='ret' and instructions[-1].address+instructions[-1].size==BASE+end
        path=args.out/'native'/f'{start:08X}_bounded_leaf.asm'
        text(path,'\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in instructions)+'\n');functions.append(pin(path))
    exact=[]
    for rva,expected in {
        0xA2B810:'mov dword ptr [rbp - 9], 3',
        0xA2B82C:'mov dword ptr [rbp - 5], 0xa',
        0xA2B835:'mov dword ptr [rbp - 1], 0x60',
        0xA2B83C:'mov dword ptr [rbp + 0x1f], 0x22',
        0xA2B843:'mov dword ptr [rbp + 0x23], 0x22',
        0xA2B881:'call 0x1407d18e0',
        0xA2B888:'mov dword ptr [rdi], eax',
        0x18F4025:'mov dword ptr [rdi + 0x10], eax',
        0x18E78BF:'mov edx, 0xe7',
        0x18E783A:'call 0x1418e7f90',
        0x18E8321:'call 0x1418e8380',
        0x18E8334:'movups xmmword ptr [rbx + 0x90], xmm0',
        0x18E8361:'movups xmmword ptr [rbx + 0x80], xmm0',
    }.items():
        ins=next(native.md.disasm(native.image[rva:rva+16],BASE+rva));actual=ins.mnemonic+' '+ins.op_str
        if actual!=expected:raise ValueError(f'Original instruction {rva:X} changed: {actual}')
        exact.append(dict(rva=f'{rva:08X}',instruction=actual,bytes=ins.bytes.hex()))
    name=native.image[0x227DF98:0x227DF98+40].split(b'\0')[0].decode()
    assert name=='half_res_min_max_depth_%d'
    materials=[]
    for material in read(SOURCE/'compute_source/compute/materials.json'):
        tag=material['material'];source=SOURCE/'compute_source/compute'/f'{tag}_Compute'
        body,abi=lower(source.with_suffix('.asm').read_text())
        bodypath=args.out/'source_port'/f'{tag}_Compute_unadmitted.glsl';text(bodypath,body)
        originals={}
        for extension in ('.asm','.bin','.hlsl'):
            p=args.out/'original'/source.with_suffix(extension).name
            copy(source.with_suffix(extension),p);originals[extension]=pin(p)
        assert not material['textures']
        materials.append(dict(material=tag,stages={'Compute':dict(originals=originals,
            original_cbuffer=material['cbuffer'],parameter_AST=source_tfx(material),ABI=abi,
            source_port=pin(bodypath),compiled=False,executed=False)}))
    for material in read(SOURCE/'raster_source/materials/materials.json'):
        stages={}
        for stage,definition in material['stages'].items():
            source=SOURCE/'raster_source/materials'/f'{material["material"]}_{stage}'
            assembly=disassemble(source.with_suffix('.bin').read_bytes())
            body,abi=raster_lower(assembly,stage,source.with_suffix('.hlsl').read_text())
            if abi['loads']:
                assert stage=='Pixel' and abi['loads']=={'t0':'float'}
            bp=args.out/'source_port'/f'{source.stem}_body.glsl'
            wp=args.out/'source_port'/f'{source.stem}_unadmitted.glsl'
            text(bp,body);text(wp,source_canvas_wrapper(body,abi,stage));originals={}
            p=args.out/'original'/source.with_suffix('.asm').name;text(p,assembly);originals['.asm']=pin(p)
            for extension in ('.bin','.hlsl'):
                p=args.out/'original'/source.with_suffix(extension).name
                copy(source.with_suffix(extension),p);originals[extension]=pin(p)
            assert not definition['textures']
            stages[stage]=dict(originals=originals,original_cbuffer=definition['cbuffer'],
                parameter_AST=source_tfx(definition),ABI=abi,body=pin(bp),unadmitted=pin(wp),
                original_SV_Depth_retained=any(x['semantic']=='SV_Depth' for x in abi['signature']),
                original_single_level_depth_OOB_rules_retained=True,compiled=False,executed=False)
        materials.append(dict(material=material['material'],stages=stages,render_states=material['render_states']))
    globals_source=read(GLOBALS/'render_globals.json')
    expected={0x244:'80C0D72D',0x247:'80C0D733',0x24A:'80C0D739',0x24B:'80C0D73C',0xE7:'80C0D32D',0xED:'80C0D33F'}
    pipelines={str(i):globals_source['pipelines'][i] for i in expected}
    assert all(pipelines[str(i)]['material']==tag for i,tag in expected.items())
    shared_scopes={s['name']:dict(source=s,AST={stage:source_tfx(v) for stage,v in s['stages'].items()})
                   for s in globals_source['scopes'] if s['name'] in ('view','sdsm_bias_and_scale_textures')}
    report=dict(schema=1,tool=pin(__file__),lowering_tool=pin(_project_path(Path(__file__)).with_name('solar_depth_compute_source.py')),
        source_image_sha256=native.sha256,native_functions=functions,exact_instructions=exact,
        source_freeze=pin(SOURCE/'source_freeze_depth_prepasses.json'),
        source_compute_materials=pin(SOURCE/'compute_source/compute/materials.json'),
        source_raster_materials=pin(SOURCE/'raster_source/materials/materials.json'),
        source_render_globals=pin(GLOBALS/'render_globals.json'),pipelines=pipelines,shared_scopes=shared_scopes,
        full_original_materials=materials,
        scene_target_contract=pin(EV/'solar_scene_targets_closure_run1/report.json'),
        unregistered_scene_target_Java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSceneTargets.java')),
        unregistered_projection_Java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarDepthInputs.java')),
        raster_instruction_lowering=pin(_project_path(ROOT/'tools/destiny_skill_assets/latest/solar_raster_dxbc_source.py')),
        raw_depth_GL_load_binding=dict(source_DXGI_SRV=21,source_mip_count=1,original_out_of_bounds=[0,0,0,1]),
        half_resolution_min_max_depth=dict(original_name=name,name_rva='0227DF98',array_rva='0297BEA8',
            registration='A2B7E0: 2 entries, logical slots 45/46, sizeSelector3, internal format10, flags0x60, RTV/SRV34',
            format='R16G16_FLOAT views over R16G16_TYPELESS storage',resource_DXGI=33,view_DXGI=34,
            width='max(1, original view width >>1)',height='max(1, original view height >>1)',
            parity='original signed scene3D1B8 remainder2',
            publication='972D20 ->18F3F90 ->7D3860 ->ctx298',
            producer='972D20 ->F6B570 receives ctx288; output min/max renderID at +10',
            radial_consumer='96D320 ->96E3A0 ->7BD930 ->7BC040 ->Postprocess38 texture1'),
        branch_order=dict(selector='original scene49E82',raster='18E7730 pipelineE7, 18E7980 pipelineED',
            compute='F6B570 sets scope87; 18E5910 returns source SDSM branch; optional24A clear, 244/247 depth, optional24B final',
            dispatch='F6B95E..F6B96C: ceil(original full width/16),ceil(original full height/16),1',
            downstream_quarter_depth_not_omitted=True),
        source_inputs=dict(raster33='texture12 raw depth,vec7 output dimensions/reciprocals,vec8 input dimensions/reciprocals,vec9 projection',
            raster35='texture0 raw depth,vec1 output dimensions/reciprocals,vec2 input dimensions/reciprocals,vec3 projection',
            compute87='source owner F6B570 retains every UAV, original camera projection and SDSM branch parameter',
            dimensions_source='18E84A0 original input renderID ->7D0E70, or dimensionTable2 when ID=0',
            projection_source='18E8380 original view110,114,12C,663 and explicit render setting; no replacement linearization'),
        external_instruction_ABI=[
            'https://learn.microsoft.com/en-us/windows/win32/direct3dhlsl/ld--sm4---asm-',
            'https://learn.microsoft.com/en-us/windows/win32/direct3dhlsl/atomic-umin--sm5---asm-'],
        source_only=True,whole_skill_test_allowed=False,complete_skill_source_closed=False,
        missing_owner_providers=['MC camera to original view fields','SDSM owner resources and dynamic branch settings','render graph scheduling bridge'],
        graphics_context_created=False,shader_compiled=False,VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False)
    p=args.out/'report.json';text(p,json.dumps(report,indent=2)+'\n')
    print(json.dumps(dict(report=pin(p),materials=len(materials),whole_skill_test_allowed=False)))


if __name__=='__main__':main()
