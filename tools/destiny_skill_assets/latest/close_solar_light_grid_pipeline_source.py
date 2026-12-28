"""Freeze the minimal actual owned-light grid dispatch/resolve source chain.

No effect formula, Java, native callback, emulator, compiler or GL is run.
Unowned sky/cubemap preparation remains a real scene bridge boundary.
"""
import argparse
import struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from capstone.x86 import X86_OP_MEM,X86_REG_RIP
from trace_solar_grenade_geometry_upload import CurrentNativeIndex,IMAGE,IMAGE_SHA,BASE
from stage_solar_grenade_light_compute import source_tfx

FULL=base.EV/'solar_grenade_full_source_closure_run1'


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh owned-light downstream source receipt required')
    a.out.mkdir(parents=True);native=CurrentNativeIndex(IMAGE,IMAGE_SHA);functions={}
    dispatch=0x5277DC+0x2B*4
    handler=struct.unpack_from('<I',native.image,dispatch)[0]
    if handler!=0x525949:raise ValueError('Actual TFX opcode2B dispatch differs')
    exp_code=[];exp_constants={}
    for ins in native.md.disasm(native.image[handler:handler+256],BASE+handler):
        exp_code.append(f'{ins.address-BASE:08X}: {ins.mnemonic} {ins.op_str}')
        for operand in ins.operands:
            if operand.type==X86_OP_MEM and operand.mem.base==X86_REG_RIP:
                target=ins.address+ins.size+operand.mem.disp-BASE
                literal=native.image[target:target+operand.size]
                exp_constants[f'{target:08X}']=dict(raw=literal.hex(),u32=list(struct.unpack('<4I',literal)))
        if ins.mnemonic=='jmp':
            if ins.op_str!='0x1405276cc':raise ValueError('Unclosed opcode2B continuation')
            break
    else:raise ValueError('Unbounded opcode2B source')
    exp_path=a.out/'TFX_2B_00525949.asm';exp_path.write_text('\n'.join(exp_code)+'\n',encoding='utf8')
    exp_contract=dict(opcode=0x2B,dispatch_rva=f'{dispatch:08X}',handler_rva=f'{handler:08X}',
        original_instructions=base.ref(exp_path),immutable_constants=exp_constants,AST_name='exp2_native',
        integer='n=CVTPS2DQ(input); exponentBits=uint32(n+127)<<23',
        arithmetic='r=input-CVTDQ2PS(n); polynomial=(c1*r+c0)+(c2*(r*r)); output=polynomial*bitsToFloat(exponentBits)',
        original_rounding_provider_required=True,Math_exp_substitution_allowed=False,expressions_evaluated=False)
    bounded_leaves={0x2D4390:0x2D439F,0xD75E80:0xD75EE8}
    for address in [0x19000A0,0x110C290,0x190ADE0,0x96D6A0,0x9715D0,0x2D4390,0x2D02E0,0x52CBA0,0xD75E80,0xD770A0]:
        path=a.out/'native'/f'{address:08X}.asm'
        if address in bounded_leaves:
            path.parent.mkdir(parents=True,exist_ok=True)
            end=bounded_leaves[address]
            path.write_text('; Entire statically bounded leaf, all terminal paths retained\n'+'\n'.join(
                f'{ins.address-BASE:08X}: {ins.mnemonic} {ins.op_str}'for ins in native.md.disasm(native.image[address:end],BASE+address))+'\n',encoding='utf8')
        else:native.dump(address,path)
        functions[f'{address:08X}']=base.ref(path)
    literals=[]
    for entry,size in [(0x396E0,17),(0x397E0,15),(0x39820,15),(0x398C0,15)]:
        ins=list(native.md.disasm(native.image[entry:entry+size],BASE+entry))
        if len(ins)!=3 or ins[-1].mnemonic!='ret':raise ValueError('Actual CRT copy leaf changed')
        source=ins[0].address+ins[0].size+ins[0].operands[1].mem.disp-BASE
        target=ins[1].address+ins[1].size+ins[1].operands[0].mem.disp-BASE
        literals.append(dict(entry_rva=f'{entry:08X}',source_rva=f'{source:08X}',destination_rva=f'{target:08X}',
            original_code=native.image[entry:entry+size].hex(),original16=native.image[source:source+16].hex(),
            snapshot_zero_not_used=True))
    global_path=Path('E:/A2/solar_grenade_render_globals_20261013_run1/render_globals.json')
    globals=base.read(global_path);scope=globals['scopes'][0x26]
    if scope['tag']!='80C0D023' or scope['name']!='player_centered_cascaded_grid':raise ValueError('Actual global frame scope differs')
    if scope['stages']['Vertex']!=scope['stages']['Pixel']:raise ValueError('Source grid scope stages differ')
    grid_scope=dict(tag=scope['tag'],scope_index=0x26,name=scope['name'],original_default_rows=scope['stages']['Vertex']['cbuffer'],
        original_stage=scope['stages']['Vertex'],AST=source_tfx(scope['stages']['Vertex']),
        source_metadata=base.ref(global_path),source_only=True,expressions_evaluated=False)
    base.save(a.out/'frame_scope26.json',grid_scope)
    converted=base.read(FULL/'light_grid_resolve_DXBC_source_run2/report.json')
    if converted['converted']!=2 or converted['stages']!=2:raise ValueError('Both actual downstream CS must be preserved')
    source_dir=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render';snapshots={}
    for name in ['NativeSolarLightGridFrame.java','NativeSolarGrenadeSourceLighting.java',
                 'NativeSolarOwnedMaterialBindings.java','NativeSolarMaterialGl.java']:
        path=a.out/name;path.write_bytes(base.raw(source_dir/name))
        snapshots[name]=dict(current=base.ref(source_dir/name),frozen=base.ref(path))
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source_image=base.ref(IMAGE),
        native_functions=functions,immutable_initializers=literals,global_source=base.ref(global_path),
        source_grid_frame_scope=base.ref(a.out/'frame_scope26.json'),
        newly_required_TFX_operation=exp_contract,
        exact_owned_light_definitions=[r for r in base.read(FULL/'recursive_dependency_queue_run19/report.json')['definitions']if r['role']=='light_definition'],
        downstream_DXBC=base.ref(FULL/'light_grid_resolve_DXBC_source_run2/report.json'),
        source_classes=snapshots,
        actual_chain=dict(owned='96E027 ->977420 original render pass5 invokes19000A0/110C290 light Compute',
            shared_grid='scope67:25/26/27 uses ctx218/21C/220 original R32_UINT3D grids',
            blend='96E0AC pipeline8C ->80C0D1F5; cascade index descends trunc(scope96+50)-1..0; writes scope96+58 before scope26 update',
            blend_dispatch='((uint32(width)*6)>>3, uint32(height)>>3, cellsZ)',
            encode='96E173 pipeline8B ->80C0D1F1; first18D5360; scope38texture0/1/2 receives three uintSRVs; scope67uav25/26/27 receives float grids ctx20C/210/214',
            encode_dispatch='(uint32(width)>>3,uint32(height)>>3,uint32(cellsZ*cascades)+1)',
            actual_allow_gate='9815E0; an actual false result skips both downstream passes',
            frame_CB3='D75E80(26)->52CBA0: original80C0D023 TFX expands scope96 to16 rows, not a raw0x70 byte copy'),
        native_material_cbuffer_gate=dict(consumer='D770A0',flag='native6DC6+5C',actual_slot='+68',
            original_storage_branch='if flagtrue18D3F00; otherwise native r8=null. MaterialCB device bind only if actualrbx!=null',
            Tiger_GetCBuffer0_reflection_rows_are_not_native_storage_presence=True,
            actual_postload_flag_and_slot_writer_closed=False,explicit_input_required=True),
        lowerer_additions=['typed3D float UAV store with actual view format conversion',
            'typedR32 uint UAV load preserves resource swizzle, raw uintbits and actual format/OOB defaults',
            'typed3D uint SRV Load uses address.w mip and unsigned xyz extent checks',
            'out of bounds typed stores discard; absent input is never a generated zero image'],
        minimum_engine_boundary=dict(owned_shader_bodies_and_views_preserved=True,
            original_sky_and_cubemap_ambient_shaders_not_added_as_owned=True,
            actual_MC_scene_camera_and_ambient_baseline_required=True,
            original_grid_border297D834_is_explicit_not_mapped2_default=True),
        remaining=['actual6DC6 postload storage-present/slot producers for downstream2 materials',
            'actualLightProbe96 scene input snapshot and per-view CB12 producer/MC bridge',
            'all13 owned light transforms/parameter/raster contributions joining frame collection',
            'decoded RGB spherical-harmonic grids need the real source sampling/composite into the MC scene',
            'whole particle/model/MRT/screen scene assembly and final admission'],
        primary_instruction_references=[
            'https://learn.microsoft.com/en-us/windows/win32/direct3dhlsl/ld-uav-typed--sm5---asm-',
            'https://learn.microsoft.com/en-us/windows/win32/direct3dhlsl/ld--sm4---asm-',
            'https://learn.microsoft.com/en-us/windows/win32/direct3dhlsl/store-uav-typed--sm5---asm-',
            'https://registry.khronos.org/OpenGL/specs/gl/GLSLangSpec.4.60.html'],
        source_only=True,shader_compiled=False,Java_compiled=False,effect_formulas_evaluated=False,
        native_code_executed=False,VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False,
        whole_skill_test_allowed=False,complete_skill=False))
    print(dict(owned_lights=13,downstream_Compute=2,frame_scope_outputs=len(grid_scope['AST']['outputs']),source_only=True))


if __name__=='__main__':main()
