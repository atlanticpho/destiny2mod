"""Pin actual CPU/GPU assembly code and native source paths without running it."""
import argparse,struct
from collections import Counter
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from trace_solar_grenade_geometry_upload import CurrentNativeIndex, IMAGE, IMAGE_SHA, BASE

FULL=base.EV/'solar_grenade_full_source_closure_run1'


def walk(value):
    if isinstance(value,dict):
        yield value
        for item in value.values():yield from walk(item)
    elif isinstance(value,list):
        for item in value:yield from walk(item)


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh static assembly evidence required')
    a.out.mkdir(parents=True);n=CurrentNativeIndex(IMAGE,IMAGE_SHA);functions={}
    for r in [0xC2B494,0x7742E0,0x775E10,0x770E80,0x7714A0,0x3867B0,0x3870C0,0x18D5740,0x18D5290]:
        path=a.out/'native'/f'{r:08X}.asm';n.dump(r,path);functions[f'{r:08X}']=base.ref(path)
    for r,end in [(0x1911CE0,0x1911DF1),(0x18CA720,0x18CA72E),(0xC2F120,0xC2F16D)]:
        path=a.out/'native'/f'{r:08X}.asm';lines=list(n.md.disasm(n.image[r:end],BASE+r))
        if lines[-1].address+lines[-1].size!=BASE+end:raise ValueError('Bounded original leaf end differs')
        path.write_text('; Complete bounded leaf / tail thunk\n'+'\n'.join(f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}'for i in lines)+'\n')
        functions[f'{r:08X}']=base.ref(path)
    read=list(struct.unpack_from('<8I',n.image,0x22ABEC8));write=list(struct.unpack_from('<8I',n.image,0x22ABEE8))
    if read!=[0x1b,0x1a,0x11,0xbb,0,0x55,0xaa,0xff]or write!=[0x1b,0x1b,0x1b,0x11,0x1b,0,0,0]:
        raise ValueError('Current immutable particle lane shuffle changed')
    cpu=base.read(FULL/'recursive_particle_CPU_decode_run9/report.json');ops=Counter()
    for row in cpu['programs'].values():
        for node in walk(base.read(row['decoded_program']['path'])['stages']):
            if 'op'in node:ops[node['op']]+=1
    declarations=base.read(FULL/'recursive_dependency_queue_run18/report.json')['particles']
    auxiliary={f'{base.u32(base.raw(row["source"]["path"]),4):08X}'for row in declarations}
    classes={name:base.ref(base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'/name)for name in [
        'NativeSolarParticleCpu.java','NativeSolarOwnedParticleRuntime.java','NativeSolarParticleGpuOrder.java',
        'NativeSolarOwnedMaterialBindings.java','NativeSolarGrenadeSourceGeometry.java']}
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source_image=base.ref(IMAGE),functions=functions,
        CPU=dict(inventory=base.ref(FULL/'recursive_particle_CPU_decode_run9/report.json'),programs=len(cpu['programs']),
            actual_AST_operation_counts=dict(ops),fresh_source_text=base.ref(FULL/'recursive_CPU_source_run4/report.json'),
            native_namespace='C2EA0C',CPU_stage_count=8,stage_selection_not_inferred_from_MC=True,
            immutable_read_shuffle=dict(RVA='022ABEC8',values=read,semantics=['xyzw','xyzz','xyxy','zwzw','xxxx','yyyy','zzzz','wwww']),
            immutable_write_shuffle=dict(RVA='022ABEE8',values=write),
            original_mask_initializer='00C2E960..00C2EA05',
            corrections_to_historical_source_text=dict(cubic='C2B494: (c0*x+c1)*(x*x)+(c2*x+c3)',
                lerp='C2B6F4: args0 base + (args1 target-args0 base)*args2 weight',
                divide='C2B240: actual302F910 threshold/302F980Inf guarded divide, not plain GLSL divide',
                lane_read='C2D5C4->C2F120 repeats selected lanes; partial read does not insert zeros',
                fraction='C2B9B0 retains input beyond magnitude2^23 before subtraction'),
            historical_source_runs_preserved=['recursive_CPU_source_run2','recursive_CPU_source_run3'],
            explicit_original_math_backend='NativeSolarFloatMath; no Java sqrt/atan or nearest-even default',
            exact_quaternion_SIMD_reassociation_and_exceptional_domains_further_review_required=True),
        GPU=dict(material_binding=base.ref(FULL/'material_binding_order_closure_run1/report.json'),
            record_stride=0xB0,actual_append_prefix=0xA4,append='1911CE0',
            producers=[dict(entry='3867B0',source_definition='ctx+10',record_base='RBP+50',
                auxiliary4_to_record68='386898..38689B',birth8_to_record6C='3868A1..3868A4',updateC_to_record70='3868AA..3868B2',native_kind_A0=1),
                dict(entry='3870C0',source_definition='ctx+10',record_base='RBP-50',
                auxiliary4_to_record68='387152..387155',birth8_to_record6C='387158..38715B',updateC_to_record70='38715E..387161',native_kind_A0=0)],
            owned_auxiliary4_values=sorted(auxiliary),owned_declarations=len(declarations),
            actual_scope80_producer='7714A0',scope80_size=0xB0,
            source_scope80_vec4_5=dict(lanes=['caller775E10_arg12>>4','caller_arg11','caller_arg16>>4','caller_arg15'],
                caller_capacity_arg17_not_consumed_by_7714A0=True),
            actual_shader_selection=dict(mode0='record6C/source6920+8 birth',mode1='record70/source6920+C update',mode2='record70/source6920+C update with alternate stream inputs'),
            phase_order='7742E0: aux98;immediate0;immediate1;kind1 mode2;deferred0;deferred1; original18D5740 view unbinds between groups',
            original_dispatch='775E10->18CA720 tail thunk->18D5290',groupsX='(uint32 count>>6)+1',groupsY=1,groupsZ=1,native_arg5=True,
            original_view_transition='18D5740 clears matching native UAV/SRV; not an explicit original fence',
            original_draw_side_prepare='212A80->76ED90 source-material producer still being traced; not replaced by mode2'),
        unregistered_source_classes=classes,
        remaining=[
            'exact original CPU quaternion SIMD operation grouping and exceptional math domain review',
            '3867B0/3870C0 full source per-record allocation/header/stream generation port',
            'source6920+14 prepare material -> draw-side212A80/76ED90 field binding',
            'actual frame CB9 transforms, typed buffer SRV/UAV views and source resource hazards to MC GL',
            'all129 raster materials/63 CS texture upload, four MRT attachments and resolve device bridge'],
        source_only=True,compiled=False,formulas_evaluated=False,native_code_executed=False,VM_run=False,GL_run=False,MC_run=False,
        runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(CPU_programs=len(cpu['programs']),CPU_operations=len(ops),GPU_owned_auxiliary4_values=sorted(auxiliary),source_only=True))


if __name__=='__main__':main()
