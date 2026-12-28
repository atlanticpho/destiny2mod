"""Read-only original-byte join for A6AD's auxiliary codec consumer.

No native code is executed. The static consumer is conditional on the current
runtime resolving the source wrapper and record inputs; those are not forged.
This does not assign auxiliary source ordinals to primary controls or bones.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[2]
sys.path[:0] = [str(_project_path(PROJECT / p)) for p in (
    'build/weapon-tools/python', 'tools/weapon_pipeline', 'tools/destiny_skill_assets/latest')]
from capstone.x86_const import X86_OP_IMM
from divinity_current_native_index import BASE, CurrentNativeIndex
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_player import resource
from trace_action_graph import typed

IMAGE = _project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin')
RAW = _project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010/raw/80A8A6AD.bin')
DEPENDENCIES = {
    'tools/weapon_pipeline/divinity_current_native_index.py': '5d2eec9b08621d2d901f8be2f2a47bd93dbe89ea114fff61e969837d5f9b6b87',
    'tools/weapon_pipeline/current_native_schema_index.py': '2a19f7459576c93f97a0978dd34cd6fb44673dac74a67d28fef3f116aa5840c3',
    'tools/destiny_skill_assets/latest/probe_current_native_schemas.py': 'b0a5a50e31c6c4e534b231e077c967c17d2b3bb7f4e375443fbc5700b6e585ec',
    'tools/destiny_skill_assets/latest/trace_player.py': '3da2a6b8dc52f301f50feddc052fd945e52c8a92eeb1c25cd7e673e513455e96',
    'tools/destiny_skill_assets/latest/trace_action_graph.py': 'a33cbc1b33aa2c4bd1edf493e71398630b20b3c38c8629e22c056b0c04e34974',
}
EVIDENCE = {
    'art/abilities/d2_skills_245048_20261010/source_lock_extended.json': 'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
    'build/current-pulse-candidate-auxiliary-20261011/run1/candidate_auxiliary_tracks_report.json': 'b60107017004356d1bb41ceac885243438988d3759cd08db085caa49ebb3a7d4',
    'build/current-rig-property-table-followup-20261010/producer_inputs/controller_producer_input_probe.json': 'de21e3915a8331625742bec23dcdea383fb2c42edb3c1162c8e7c37d7149cd1d',
}
GUARDS = {
    0x175109D: 'mov r8d, dword ptr [rsi + rdi + 0xd0]',
    0x17510F5: 'movsx eax, word ptr [r14 + 0x140]',
    0x1751119: 'call 0x140a61760',
    0x175111E: 'lea rcx, [r14 + 0x10]',
    0x1751122: 'call 0x140d79980',
    0x1751127: 'lea rcx, [r14 + 0x10]',
    0x1751130: 'call 0x140d798b0',
    0x1751139: 'mov r12, rax',
    0x1751165: 'movsxd r8, dword ptr [rsi + rdi + 0xb8]',
    0x1751175: 'lea rax, [r9 + 0x1a]',
    0x1751179: 'shl rcx, 6',
    0x175118A: 'movsx rdx, word ptr [rax]',
    0x175119E: 'bt eax, ecx',
    0x17511A1: 'jae 0x1417514c5',
    0x17511A7: 'movss xmm1, dword ptr [rsi + rdi + 0xd4]',
    0x175123E: 'mov word ptr [rbp + 0x10], ax',
    0x175124E: 'movzx eax, r8b',
    0x1751257: 'mov word ptr [rbp + 0x14], ax',
    0x175125F: 'mov byte ptr [rbp + 0x12], 0',
    0x1751396: 'lea rbx, [rdi + 0x70]',
    0x17513A0: 'movsx ecx, byte ptr [r12]',
    0x17513A5: 'add rbx, rsi',
    0x1751411: 'mov qword ptr [rsp + 0x28], rbx',
    0x1751416: 'lea r9, [rbp + 0x10]',
    0x175141A: 'mov qword ptr [rsp + 0x20], rax',
    0x175141F: 'lea r8, [rbp + 0x10]',
    0x1751423: 'mov rcx, r12',
    0x1751426: 'lea rdx, [rsp + 0x60]',
    0x175142B: 'call 0x14060dc60',
    0x1751455: 'movups xmm4, xmmword ptr [rbx]',
    0x1751467: 'mulps xmm0, xmm4',
    0x1751481: 'rsqrtps xmm3, xmm0',
    0x17514BE: 'movups xmmword ptr [rbx], xmm0',
    0x60DCA0: 'movzx r9d, byte ptr [rbx]',
    0x60DCA7: 'movzx edx, word ptr [rbx + 2]',
    0x60DCAE: 'shl r9, 5',
    0x60DCB5: 'call 0x14060e060',
    0x60DCF5: 'call 0x1416c3510',
    0x60DD35: 'call 0x14060e330',
    0x60E21E: 'movaps xmm0, xmmword ptr [rip + 0x2a2168b]',
    0x60E234: 'andnps xmm0, xmmword ptr [rsi + 0x10]',
    0x60E23B: 'movups xmmword ptr [rsi + 0x10], xmm1',
    0x16C35D6: 'movups xmmword ptr [rsi], xmm0',
    0x16C36D1: 'movups xmmword ptr [rsi], xmm0',
    0x60E597: 'movaps xmm0, xmmword ptr [rip + 0x2a21352]',
    0x60E5AA: 'andnps xmm0, xmmword ptr [rbp + 0x10]',
    0x60E5C3: 'movups xmmword ptr [rbp + 0x10], xmm5',
    0x16E2412: 'lea rbx, [r14 + 0x70]',
    0x16E285F: 'movss xmm0, dword ptr [r14 + 0x6c]',
    0x16E2865: 'comiss xmm0, dword ptr [rip + 0xaa9a74]',
    0x16E2894: 'jbe 0x1416e28d2',
    0x16E28C1: 'mov r8, rbx',
    0x16E28CD: 'call 0x141751000',
    0x16E08FC: 'mov rsi, rcx',
    0x16E0C8B: 'lea rdi, [rsi + 0x80]',
    0x16E0E4A: 'mov qword ptr [rbp + 0x78], rdi',
    0x16E0E6E: 'lea rcx, [rbp + 0x70]',
    0x16E0E8D: 'call 0x1416e36a0',
    0x16E3704: 'imul rcx, rax, 0xd0',
    0x16E3719: 'add rcx, qword ptr [rdx + 8]',
    0x16E3863: 'movups xmm5, xmmword ptr [rcx + 0x70]',
    0x16E38E1: 'movups xmm2, xmmword ptr [rcx + 0x60]',
    0x16E3940: 'movups xmmword ptr [rbx], xmm3',
    0x16E3943: 'movups xmmword ptr [rbx + 0x10], xmm4',
    0x3E9089: 'call 0x1416e22c0',
    0x3E9093: 'call 0x1416e0850',
}


def need(value, reason):
    if not value:
        raise ValueError(reason)


def digest(path):
    h = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as f:
        for block in iter(lambda: f.read(1024 * 1024), b''):
            h.update(block)
    return h.hexdigest()


def sha(data):
    return hashlib.sha256(data).hexdigest()


def ref(path):
    p = _project_path(Path(path)).resolve()
    return dict(path=str(p), sha256=digest(p), bytes=p.stat().st_size)


def call_sites(n, target):
    """Admit E8 rel32 hits only at current unwind-part instruction starts."""
    image = n.image
    at, end = 0x1000, 0x215C000
    found, rejected, cache = [], [], {}
    while True:
        at = image.find(b'\xe8', at, end)
        if at < 0 or at + 5 > end:
            break
        current = at
        at += 1
        if current + 5 + struct.unpack_from('<i', image, current + 1)[0] != target:
            continue
        e = n.entry(current)
        if e is None:
            rejected.append(dict(rva=f'{current:08X}', reason='no current unwind part'))
            continue
        if e[0] not in cache:
            cache[e[0]] = {i.address - BASE: i for i in n.md.disasm(image[e[0]:e[1]], BASE + e[0])}
        i = cache[e[0]].get(current)
        if i is None or i.mnemonic != 'call' or len(i.operands) != 1 or i.operands[0].type != X86_OP_IMM or i.operands[0].imm != BASE + target:
            rejected.append(dict(rva=f'{current:08X}', reason='not a validated direct-call instruction start'))
            continue
        found.append(dict(rva=f'{current:08X}', enclosing_owner=f'{n.owners[e[0]]:08X}', raw_hex=bytes(i.bytes).hex()))
    return dict(target_rva=f'{target:08X}', text_search_range=['00001000', '0215C000'], calls=found,
                rejected_rel32_candidates=rejected, indirect_calls_exhaustively_resolved=False)


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    a = p.parse_args()
    need(not a.out.exists(), 'Use a new independent output directory')
    a.out.mkdir(parents=True)
    out = a.out / 'auxiliary_codec_consumer_probe.json'
    report = dict(status='started', tool=ref(__file__), native_executed=False, rejected=[])
    try:
        for relative, expected in {**DEPENDENCIES, **EVIDENCE}.items():
            need(digest(_project_path(PROJECT / relative)) == expected, 'Frozen input differs: ' + relative)
        need(digest(RAW) == '054400444cffb4e41f772b881b05c2fbef71a5e140378abcc5c412819e78e0bb', 'Candidate raw differs')
        n = CurrentNativeIndex(IMAGE)
        s = CurrentSchemaIndex(n)
        b = RAW.read_bytes()
        schemas = {}
        for tag in ('80808BE0', '80808B1F', '80808B26', '80808B2A', '80808B2B', '80808B2D', '80808B43'):
            row = s.schema(tag)
            row['declared_fields'] = declared_fields(s, row)
            schemas[tag] = row
        field = [f for f in schemas['80808B1F']['declared_fields']['fields'] if f['byte_offset'] == 0x38]
        need(len(field) == 1 and field[0]['name_hash'] == 'D7BBC540' and field[0]['type_handle'] == '80808B26', 'Auxiliary source member declaration differs')
        need(any(f['byte_offset'] == 0x10 and f['type_handle'] == '80808B1F' for f in schemas['80808BE0']['declared_fields']['fields']), 'Wrapper inline layout differs')
        need(resource(b, 0x48) == (0x80808B43, 5936) and struct.unpack_from('<4H', b, 5936) == (1, 2, 2, 2), 'Actual auxiliary codec target/counts differ')
        need(resource(b, 0x30) == (0x80808B2A, 5256), 'Auxiliary selector table source differs')
        rows = typed(b, 5256, 64, 0x80808B2D)
        need(rows == [5296, 5360], 'Actual 64B table layout differs')
        table = [dict(source_track_ordinal=i, offset=at, raw64_hex=b[at:at + 64].hex(), mask_bit_source_i16=struct.unpack_from('<h', b, at + 2)[0]) for i, at in enumerate(rows)]
        need([r['mask_bit_source_i16'] for r in table] == [13, 14], 'Actual table mask bit indices differ')
        guards = []
        for at, expected in GUARDS.items():
            e = n.entry(at)
            need(e is not None, f'Guard lacks current unwind bounds: {at:X}')
            ins = {i.address - BASE: i for i in n.md.disasm(n.image[e[0]:e[1]], BASE + e[0])}
            i = ins.get(at)
            need(i is not None and i.mnemonic + ' ' + i.op_str == expected, f'Original instruction differs or not an admitted instruction start: {at:X}')
            guards.append(dict(rva=f'{at:08X}', raw_hex=bytes(i.bytes).hex(), instruction=expected))
        getter = n.image[0xD798B0:0xD798C5]
        need(getter.hex() == '488b5138488d41384803c233c94885d2480f44c1c3', 'Original auxiliary relative getter differs')
        getter_ins = list(n.md.disasm(getter, BASE + 0xD798B0))
        need(getter_ins[-1].mnemonic == 'ret' and getter_ins[-1].address + getter_ins[-1].size == BASE + 0xD798C5, 'Getter return bounds differ')
        sites = [call_sites(n, 0xD798B0), call_sites(n, 0x1751000)]
        need([r['rva'] for r in sites[0]['calls']] == ['01751130'] and [r['rva'] for r in sites[1]['calls']] == ['016E28CD'], 'Admitted direct caller set differs')
        initializers = []
        for start, end, source, destination, expected in (
            (0x396E0, 0x396F1, 0x21DE490, 0x302F8B0, '660f6f05a84d1a02660f7f05c061ff02c3'),
            (0x39740, 0x39751, 0x21DE2C0, 0x302F8F0, '660f6f05784b1a02660f7f05a061ff02c3')):
            need(n.image[start:end].hex() == expected, 'Original exact-copy mask initializer differs')
            initializers.append(dict(start_rva=f'{start:08X}', end_rva=f'{end:08X}', raw_hex=expected,
                sha256=sha(n.image[start:end]), source_rva=f'{source:08X}', source_raw16_hex=n.image[source:source + 16].hex(),
                source_lanes_u32=list(struct.unpack_from('<4I', n.image, source)), destination_rva=f'{destination:08X}',
                snapshot_destination_raw16_hex=n.image[destination:destination + 16].hex(), executed=False))
        functions, artifacts = [], []
        for owner in (0x1751000, 0x60DC60, 0x60E060, 0x16C3510, 0x60E330, 0x16E22C0, 0x16E0850, 0x16E36A0, 0x3E8C30):
            e = n.entry(owner)
            need(e is not None and e[0] == owner, 'Expected original function entry differs')
            parts = n.groups[n.owners[e[0]]]
            lines, records = [], []
            for start, end, unwind in parts:
                data = n.image[start:end]
                lines.append(f'; original unwind part {start:08X}..{end:08X}, SHA256 {sha(data)}; linear view, not complete CFG proof')
                ins = list(n.md.disasm(data, BASE + start))
                decoded_end = ins[-1].address + ins[-1].size - BASE if ins else start
                lines.extend(f'{i.address - BASE:08X}: {bytes(i.bytes).hex()} {i.mnemonic} {i.op_str}' for i in ins)
                records.append(dict(start_rva=f'{start:08X}', end_rva=f'{end:08X}', unwind_rva=f'{unwind:08X}', sha256=sha(data),
                    linear_decode_end=f'{decoded_end:08X}', uninterpreted_tail_raw_hex=n.image[decoded_end:end].hex()))
            path = a.out / f'{owner:08X}.asm'
            path.write_text('\n'.join(lines) + '\n', encoding='utf-8')
            artifacts.append(ref(path))
            functions.append(dict(entry_rva=f'{owner:08X}', original_parts=records))
        report.update(status='PASS_conditional_auxiliary_consumer_static_join', dependencies=[ref(_project_path(PROJECT / p)) for p in DEPENDENCIES],
            evidence_inputs=[ref(_project_path(PROJECT / p)) for p in EVIDENCE], current_image=ref(IMAGE), source=ref(RAW), schemas=schemas,
            source_member=dict(inline_wrapper_offset=16, inline_member_offset=56, wrapper_member_offset=72, declaration=field[0],
                resource_pointer_raw8_hex=b[0x48:0x50].hex(), target_class='80808B43', target_offset=5936, codec_type=1, component_track_counts=[2, 2, 2]),
            companion_table=dict(wrapper_pointer_offset=48, target_class='80808B2A', target_offset=5256,
                array_element_class='80808B2D', rows=table, primary_control_or_bone_semantics_verified=False),
            getter=dict(start_rva='00D798B0', end_rva='00D798C5', raw_hex=getter.hex(), sha256=sha(getter),
                member_offset=56, instructions=[dict(rva=f'{i.address - BASE:08X}', instruction=i.mnemonic + ' ' + i.op_str) for i in getter_ins],
                registry_semantic_name_verified=False), direct_call_search=sites, asserted_instructions=guards, mask_initializers=initializers,
            functions=functions, asm_artifacts=artifacts,
            conditional_contract=dict(
                wrapper='1751000 resolves row collection+index*D0+D0 toR14; passingR14+10 toD798B0 readsBE0+48 only if that resolved wrapper is this candidate.',
                requests='One request count1 atRBP+10; entry outputslot byte0 at+12; source ordinalu16 at+14 is low8 of collection+index*D0+B8. All scale/rotation/translation request pointers are this same list.',
                mask_gate='Companion8B2A+0 64B rows are addressed with the source ordinal; row+2 signedword is tested in A61760 output mask. Candidate rows have bit indices13/14, distinct from source ordinals0/1.',
                time='Record collection+index*D0+D4 is clamped to0..wrapperframecount-1 and converted to adjacent integer indices/fraction; no time-unit/FPS identity established.',
                output='Version1 dispatch60DC60 writes one32B slot at collection+index*D0+70. 16C3510 writes first16B; with original mask initializers60E060 writes secondvectorW(scale) and60E330 writes secondvectorXYZ(translation). 1751455..14BE normalizes first16B.',
                owning_collection='16E22C0 passes context+70 as collectionR8; records start context+80, strideD0. Aux output is therefore record+60/+70, not the primary72control array.',
                caller_gate='16E22C0 evaluatesaux only when context+6C>float32(0.001); otherwise it continues without1751000. Actual live gate/input/cache values are not known.',
                next_consumer='3E8C30 calls16E22C0 then16E0850 on samecontext. 16E0850 builds a view startingcontext+80 and calls16E36A0. That function readsrecord+60/+70 aux pair and otherrecord+80/+90 or indexedcallerpose, computes and writes a group32B output. Its later blend branches and solver semantics were not executed.',
                output_semantics='Independent secondary record transform dataflow is proven statically; camera/root/skill/release/bone identities and actual target mapping remain unverified.'),
            boundaries=dict(native_executed=False, resource_cache_constructed=False, mask_initializers_executed=False,
                current_source_actual_selected=False, current_record_inputs_available=False, source_track_ordinal_to_primary_index_verified=False,
                source_track_ordinal_to_bone_index_verified=False, full_auxiliary_pose_combination_math_verified=False,
                skill_binding_verified=False, fp_identity_verified=False, tp_identity_verified=False, fps_verified=False,
                camera_semantics_verified=False, root_motion_semantics_verified=False, release_event_semantics_verified=False,
                runtime_or_blockbench_exports=0, main_maps_read=False, frozen_outputs_modified=False),
            unresolved=['Actual runtime record+C0 resource reference, record+A8 source ordinal and record+C4 time publication are not established for A6AD.',
                'The source table supplies mask bits13/14 but that is not a bone assignment or permission to combine auxiliary and primary ordinal indices.',
                'The partial bootstrap image has zero mutable masks; only original exact-copy initializer source bytes justify the documented output lane layout. No initialized live game was observed.',
                'The bounded original caller/consumer proves numeric dataflow only. Typed owner, target interpretation and all actual runtime branch inputs remain unverified.'])
    except Exception as e:
        report['status'] = 'REJECTED'
        report['rejected'].append(dict(type=type(e).__name__, message=str(e)))
        out.write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
        raise
    out.write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(dict(status=report['status'], report=ref(out), native_executed=False,
                         main_maps_read=False, runtime_or_blockbench_exports=0), indent=2))


if __name__ == '__main__':
    main()
