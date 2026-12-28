"""Pin original particle quaternion arithmetic and its immutable angle writer.

This only disassembles source bytes and freezes unregistered Java source text.
It never runs an expression, native callback, emulator, compiler or device.
"""
import argparse
import struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from trace_solar_grenade_geometry_upload import CurrentNativeIndex, IMAGE, IMAGE_SHA, BASE

FULL = base.EV/'solar_grenade_full_source_closure_run1'


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError('Fresh particle transform source receipt required')
    args.out.mkdir(parents=True)
    native = CurrentNativeIndex(IMAGE, IMAGE_SHA)
    regions = {
        'angle_initializer': (0x398D0, 0x398DF),
        'negative_one_initializer': (0x397E0, 0x397EF),
        'divide_threshold_initializer': (0x398B0, 0x398BF),
        'guarded_divide': (0xC2B240, 0xC2B2C8),
        'vector_axis_angle': (0xC2C5D2, 0xC2C77D),
        'transform_about_reference': (0xC2DAB1, 0xC2DF41),
        'transform_reference_axes': (0xC2E68A, 0xC2E8BB),
        'axis_angle_helper': (0x163C4A0, 0x163C59A),
        'source_reciprocal': (0xA94430, 0xA9444C),
        'spawn_composition': (0x142E925, 0x142E9D6),
    }
    evidence = {}
    for name, (start, end) in regions.items():
        instructions = list(native.md.disasm(native.image[start:end], BASE+start))
        path = args.out/(name+'.asm')
        path.write_text('\n'.join(f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}'
            for i in instructions)+'\n', encoding='utf8')
        raw = args.out/(name+'.bin')
        raw.write_bytes(native.image[start:end])
        evidence[name] = dict(start_rva=f'{start:08X}', end_exclusive_rva=f'{end:08X}',
            disassembly=base.ref(path), original_bytes=base.ref(raw))
    writer = list(native.md.disasm(native.image[0x398D0:0x398DF], BASE+0x398D0))
    source = writer[0].address+writer[0].size+writer[0].operands[1].mem.disp-BASE
    destination = writer[1].address+writer[1].size+writer[1].operands[0].mem.disp-BASE
    if len(writer)!=3 or writer[-1].mnemonic!='ret' or source!=0x21DE3F0 or destination!=0x302FA10:
        raise ValueError('Original constant-copy leaf source changed')
    literal = native.image[source:source+16]
    if struct.unpack('<4I',literal)!=(0x40C90FDB,)*4:
        raise ValueError('Immutable original angle literal changed')
    classes = base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
    constant_roles={}
    for instruction,operand,role in [(0xC2B247,1,'divide_threshold_global'),
            (0xC2B284,1,'divide_negative_one_global'),(0xC2B2A1,1,'divide_infinity_literal')]:
        decoded=next(native.md.disasm(native.image[instruction:instruction+15],BASE+instruction))
        actual=decoded.address+decoded.size+decoded.operands[operand].mem.disp-BASE
        constant_roles[role]=dict(instruction_rva=f'{instruction:08X}',actual_target_rva=f'{actual:08X}',
            mapped_bytes_are_not_initial_defaults=not role.endswith('literal'),
            mapped16=native.image[actual:actual+16].hex())
    snapshots={}
    for name in ['NativeSolarParticleCpu.java','NativeSolarSpawnTransform.java']:
        snapshot=args.out/name;snapshot.write_bytes(base.raw(classes/name))
        snapshots[name]=dict(current_source=base.ref(classes/name),frozen_source=base.ref(snapshot))
    base.save(args.out/'report.json', dict(item=2216698406, tool=base.ref(__file__),
        source_image=base.ref(IMAGE), source_regions=evidence,
        immutable_angle_scale=dict(initializer='000398D0', copy='000398D7', return_rva='000398DE',
            source_rva=f'{source:08X}', destination_rva=f'{destination:08X}', original16=literal.hex(),
            lane_bits=['40C90FDB']*4, snapshot_zero_not_used=True),
        actual_source_order=dict(
            angle='turns * source2Pi, then * source0.5, then original sine; axis refinement; original cosine',
            quaternion='shuffle(local,3F)*shuffle(frame,24), XOR W sign; add frame.wwww*local; add shuffle(local,52)*shuffle(frame,49) XOR W sign; subtract shuffle(local,89)*shuffle(frame,92)',
            inverse_reference='source subps from positive zero changes W only, no sign-bit shortcut',
            inverse_translation='reciprocal=1/reference.position.w; negative=0-reciprocal; negative*rotate(inverseQuaternion,reference.position); add rotate(inverseQuaternion,frame.position)',
            normalization='original rsqrtps estimate provider; one original refinement; original ordered-NaN mask; positive-infinity zero-axis mask',
            final_quaternion='three literal compositions; no added normalization'),
        source_classes={name:base.ref(classes/name)for name in [
            'NativeSolarParticleCpu.java', 'NativeSolarSpawnTransform.java']},
        frozen_source_snapshots=snapshots,
        guarded_divide_constant_roles=constant_roles,
        historical_constant_label_correction='Historical assemblyrun1 text incorrectly called302F980 Inf. CRT397E0 copies21DE1D0=-1 into302F980; C2B284 selects that negative sign. ActualInfinity is the immutable RIP literal at C2B2A1. Java selected values were already-1 and+Inf and remain unchanged.',
        supersedes_generic_Hamilton_expansion=True,
        preserved_historical_receipt=base.ref(FULL/'particle_runtime_assembly_source_run1/report.json'),
        remaining=[
            'Original per-record CPU attributes, bank initialization and stream allocator assembly',
            'Actual frame/actor transform providers and explicit scene/host/named snapshots',
            'Exceptional NaN payload and floating-point environment equivalence remains unadmitted',
            'Whole owned GPU/light/MRT/screen renderer scheduling and scene bridge'],
        source_only=True, expressions_evaluated=False, native_code_executed=False, VM_run=False,
        Java_compiled=False, shader_compiled=False, GL_run=False, MC_run=False,
        runtime_admitted=False, whole_skill_test_allowed=False, complete_skill=False))
    print(dict(angle_scale_literal='40C90FDB', source_regions=len(regions), source_only=True))


if __name__=='__main__':
    main()
