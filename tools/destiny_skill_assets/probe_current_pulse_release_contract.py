"""Static current 245048 concrete ability owner, modifier and timed-record contract.

No game, native DLL, cache, actor, protected entry or VM is executed.  Serialized
configuration and conditional original control flow are kept separate from live
selection and projectile/skill semantics.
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
from capstone import x86 as cx
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_player import resource, array

EXE_SHA = 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
RAW = {
    '80C388E4': '3889e5a148f65ad8c1b41a11acdb50137a7e689535deb10b1d1fb113522ae41e',
    '80A5BD5A': '6a96113316b2a7c6f2755d5644a1aef658ff70fde9226c775a0a117231e90cad',
}
HELPERS = {
    'tools/weapon_pipeline/divinity_current_native_index.py': '5d2eec9b08621d2d901f8be2f2a47bd93dbe89ea114fff61e969837d5f9b6b87',
    'tools/weapon_pipeline/current_native_schema_index.py': '2a19f7459576c93f97a0978dd34cd6fb44673dac74a67d28fef3f116aa5840c3',
    'tools/destiny_skill_assets/latest/probe_current_native_schemas.py': 'b0a5a50e31c6c4e534b231e077c967c17d2b3bb7f4e375443fbc5700b6e585ec',
    'tools/destiny_skill_assets/latest/trace_player.py': '3da2a6b8dc52f301f50feddc052fd945e52c8a92eeb1c25cd7e673e513455e96',
}


def digest(path):
    h = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as f:
        for block in iter(lambda: f.read(1024 * 1024), b''):
            h.update(block)
    return h.hexdigest()


def ref(path):
    return dict(path=str(_project_path(Path(path)).resolve()), sha256=digest(path))


def need(condition, message):
    if not condition:
        raise ValueError(message)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=Path, default=_project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010'))
    parser.add_argument('--raw', type=Path, default=_project_path(PROJECT / 'build/current-pulse-action-chain-20261010/raw'))
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    need(not args.out.exists(), 'Use a new output directory; frozen evidence must not be overwritten')
    args.out.mkdir(parents=True)
    report = dict(status='started', tool=ref(__file__), execution='static_original_bytes_only',
                  native_execution=False, protected_entry_execution=False, refused=[])
    destination = args.out / 'pulse_release_contract_probe.json'
    try:
        helpers = []
        for path, expected in HELPERS.items():
            p = _project_path(PROJECT / path)
            need(digest(p) == expected, 'Frozen helper changed: ' + path)
            helpers.append(ref(p))
        n = CurrentNativeIndex(_project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
        s = CurrentSchemaIndex(n)
        image = n.image
        lock_path = args.source / 'source_lock_extended.json'
        lock = json.loads(lock_path.read_text('utf-8-sig'))
        exe = _project_path(Path(lock['game_path'])) / 'destiny2.exe'
        need(lock['exe_sha256'] == EXE_SHA and digest(exe) == EXE_SHA, 'Current executable differs')
        receipt_path = args.raw / 'extraction_20261010T150619332.json'
        extraction = json.loads(receipt_path.read_text('utf-8-sig'))
        raws = {}
        sources = []
        for h, expected in RAW.items():
            p = args.raw / (h + '.bin')
            b = p.read_bytes()
            rows = [row for row in extraction if row.get('hash') == h]
            need(len(rows) == 1 and rows[0]['status'] == 'extracted', 'Extraction receipt not unique: ' + h)
            row = rows[0]
            need(digest(p) == expected == row['sha256'] and len(b) == row['bytes'], 'Raw source differs: ' + h)
            need(row['source_version'] == '245048.26.10.05.2202.v500_live.main', 'Extraction version differs')
            raws[h] = b
            sources.append(dict(hash=h, raw=ref(p), extraction_metadata=row,
                                physical_block_patch_resolution_verified_here=False))
        report.update(current_image=ref(n.path), current_exe=ref(exe), source_lock=ref(lock_path),
                      helpers=helpers, source_receipt=ref(receipt_path), sources=sources)

        types = {}
        for h in ('80803648', '80803647', '8080364D', '8080381D', '8080368B',
                  '8080366D', '8080366E', '80803833', '8080386B', '8080386E',
                  '80803679', '8080367A', '80803657', '80803658', '80803685',
                  '80803686', '8080365C', '80803653'):
            row = s.schema(h)
            row['declared_fields'] = declared_fields(s, row)
            types[h] = row
        need(types['8080368B']['declared_value_size'] == 480, 'Aggregate type changed')
        need(types['80803685']['declared_value_size'] == 64, 'Timed modifier type changed')
        declared = types['80803648']['declared_fields']['fields']
        need(any(f['type_handle'] == '8080364D' and f['byte_offset'] == 0x9A0 for f in declared), 'Nested owner field changed')
        declared = types['80803647']['declared_fields']['fields']
        need(any(f['type_handle'] == '8080381D' and f['byte_offset'] == 0x650 for f in declared), 'Nested definition field changed')

        registrations_now = registrations(n, 0x6D30BC, 0x6D82B9)
        admitted_registries = {}
        for h in ('80803648', '8080364D', '8080366D'):
            identities = {r['descriptor'] for r in types[h]['native_identities']}
            found = [r for r in registrations_now if r['descriptor'] in identities]
            need(len(found) == 1, 'Current registry is not unique: ' + h)
            admitted_registries[h] = found[0]
        for h, ordinal, callback in (('80803648', 0, 0x668E60), ('80803648', 4, 0x668B70),
                                     ('8080364D', 4, 0x660C00), ('8080364D', 13, 0x660510),
                                     ('8080364D', 14, 0x662F20), ('8080366D', 1, 0x1881F70)):
            need(int(admitted_registries[h]['methods'][ordinal]['callback'], 16) == BASE + callback,
                 'Current typed callback changed')

        instructions = []
        def ins(at, text):
            i = next(n.md.disasm(image[at:at + 15], BASE + at))
            need(i.mnemonic + ' ' + i.op_str == text, f'Original instruction differs at {at:08X}')
            instructions.append(dict(rva=f'{at:08X}', instruction=text, raw_hex=bytes(i.bytes).hex()))
            return i

        for at, text in (
            # Concrete initialization publishes the aggregate under the same owner.
            (0x668E7F, 'lea rbx, [rdi + 0xd20]'), (0x668EC2, 'call 0x14180a360'),
            (0x668ED9, 'mov dword ptr [rbx + 0x48], eax'),
            (0x668F0E, 'mov ecx, dword ptr [rdi + 0x24]'),
            (0x668F5F, 'mov dword ptr [rdi + 0xb58], ecx'),
            (0x668F6B, 'mov dword ptr [rdi + 0xb5c], r8d'),
            (0x668F75, 'lea rax, [rdi + 0xd20]'), (0x668F7F, 'mov qword ptr [rdi + 0xb60], rax'),
            # Rebuild, default provider and keyed modifier dispatch.
            (0x668B9B, 'lea rbx, [rsi + 0xd20]'), (0x668BF4, 'call 0x14180a360'),
            (0x668C08, 'lea rcx, [rsi + 0x9a0]'), (0x668C15, 'mov dword ptr [rbx + 0x48], eax'),
            (0x668C4A, 'call 0x140660130'), (0x668C62, 'call 0x140b040c0'),
            (0x660135, 'mov rax, qword ptr [rcx + 0x200]'),
            (0x6601DC, 'mov dword ptr [r10 + 0x184], ebx'),
            (0x6601E3, 'mov dword ptr [r10 + 0x180], r11d'),
            (0x6601EA, 'mov qword ptr [r10 + 0x188], r9'),
            (0xB041DE, 'lea rbx, [rbx + 8]'), (0xB04239, 'call 0x1406d2f70'),
            (0x1881FEB, 'mov rax, qword ptr [rdx + 0x30]'),
            (0x1882038, 'call 0x1418836a0'),
            # Typed 367A provider override.
            (0x18837EE, 'mov rsi, qword ptr [r9 + 0x20]'),
            (0x1883842, 'mov dword ptr [rbx + 0x184], r9d'),
            (0x1883849, 'lea r9, [r14 + 0x20]'),
            (0x188384D, 'mov dword ptr [rbx + 0x180], ecx'),
            (0x1883869, 'mov qword ptr [rbx + 0x188], r9'),
            # Typed 3685 appends at most eight fixed 32-byte runtime records.
            (0x1883917, 'movsxd rcx, dword ptr [rbx + 0x48]'),
            (0x188391B, 'cmp ecx, 8'), (0x188392D, 'mov dword ptr [rbx + 0x48], eax'),
            (0x1883930, 'mov eax, dword ptr [r11 + 0x20]'), (0x1883934, 'shl rcx, 5'),
            (0x1883938, 'mov dword ptr [rcx + rbx + 0x50], eax'),
            (0x188393C, 'mov eax, dword ptr [r11 + 0x10]'),
            (0x1883940, 'mov dword ptr [rcx + rbx + 0x68], eax'),
            (0x1883944, 'mov eax, dword ptr [r11 + 0x30]'),
            (0x1883948, 'mov dword ptr [rcx + rbx + 0x6c], eax'),
            (0x188394C, 'mov rax, qword ptr [r11 + 0x38]'),
            (0x188396C, 'add rcx, 0x58'), (0x1883973, 'call 0x14096b850'),
            # Start and consumer use the same nested object and aggregate.
            (0x660535, 'mov dword ptr [rcx + 0x27c], esi'),
            (0x66053B, 'mov byte ptr [rcx + 0x260], 1'),
            (0x660C7B, 'lea rcx, [rbx + 0x1b8]'), (0x660C85, 'call 0x140664c20'),
            (0x660C8A, 'movss xmm7, dword ptr [rbx + 0x27c]'),
            (0x660C95, 'mov byte ptr [rbx + 0x260], 0'),
            (0x660CA9, 'addss xmm6, dword ptr [rbp + 8]'),
            (0x660C9F, 'mov rax, qword ptr [rsi + 0x28]'),
            (0x660CDD, 'cmp byte ptr [rdi + 0x40], bpl'),
            (0x660CE6, 'ucomiss xmm7, xmm0'), (0x660D49, 'call 0x140662f20'),
            (0x660D4E, 'mov eax, dword ptr [rdi + 0x48]'), (0x660D59, 'add rdi, 0x6c'),
            (0x660D60, 'movss xmm0, dword ptr [rdi - 4]'),
            (0x660D65, 'comiss xmm0, xmm7'), (0x660D68, 'jb 0x140660e20'),
            (0x660D6E, 'comiss xmm6, xmm0'), (0x660D71, 'jbe 0x140660e20'),
            (0x660D8F, 'cmp ecx, 0x811c9dc5'), (0x660D99, 'cmp eax, 0x811c9dc5'),
            (0x660DA0, 'cmp ecx, eax'), (0x660DA2, 'jne 0x140660e2c'),
            (0x660DA8, 'mov eax, dword ptr [rdi - 0x1c]'),
            (0x660DB0, 'mov eax, dword ptr [rbx + 0x264]'),
            (0x660DE7, 'lea r8, [rdi - 0x14]'), (0x660E19, 'call 0x140662f20'),
            (0x660E20, 'comiss xmm0, xmm6'), (0x660E25, 'mov byte ptr [rbx + 0x260], 1'),
            (0x660E2C, 'add rdi, 0x20'), (0x660EB9, 'movss dword ptr [rbx + 0x27c], xmm6'),
            # Separate request payload path: its output consumer is not identified.
            (0x668883, 'call 0x140661d20'),
            (0x661DA0, 'mov eax, 0x1c'), (0x661DBC, 'call 0x14065f030'),
            (0x65F2B1, 'movzx eax, word ptr [rbx + r14 + 0x10]'),
            (0x65F2BA, 'mov word ptr [r15], ax'), (0x65F654, 'call 0x140c3c220'),
        ):
            ins(at, text)

        # Recover descriptor identities without treating uninitialized descriptor
        # dwords (zero in this partial capture) as initialized runtime class IDs.
        def rip_target(at):
            i = next(n.md.disasm(image[at:at + 15], BASE + at))
            op = next(o for o in i.operands if o.type == cx.X86_OP_MEM and o.mem.base == cx.X86_REG_RIP)
            return i.address + i.size + op.mem.disp - BASE

        links = []
        for at, h in ((0x1881FCC, '8080368B'), (0x18837DE, '8080367A'), (0x188390B, '80803685'),
                      (0x668F13, '8080368B')):
            p = rip_target(at)
            descriptor = struct.unpack_from('<Q', image, p)[0]
            need(hex(descriptor) in {r['descriptor'] for r in types[h]['native_identities']}, 'Typed descriptor link differs')
            links.append(dict(instruction_rva=f'{at:08X}', pointer_rva=f'{p:08X}',
                              descriptor=hex(descriptor), schema=h,
                              descriptor_runtime_dword=struct.unpack_from('<I', image, descriptor - BASE)[0],
                              descriptor_initialized_in_capture=False))

        main = raws['80C388E4']
        need(resource(main, 16) == (0x80803648, 192) and resource(main, 24) == (0x80803647, 6432), 'Concrete roots differ')
        nested, definition, aggregate = 192 + 0x9A0, 6432 + 0x650, 192 + 0xD20
        need(struct.unpack_from('<IIQ', main, nested) == (0x80C388E4, 0x8080381D, definition), 'Nested reciprocal owner differs')
        need(struct.unpack_from('<IIQ', main, definition) == (0x80C388E4, 0x8080364D, nested), 'Definition reciprocal owner differs')
        need(resource(main, definition + 0x20) == (0x8080365C, 10800), 'Default base source differs')
        need(resource(main, definition + 0x28) == (0x80803653, 11056), 'Default dispatch input differs')
        need(main[nested + 0x1B8:nested + 0x1C8] == bytes.fromhex('ffffffffffffffff0000000000000000'), 'Serialized runtime reference differs')
        main_owner = dict(hash='80C388E4', instance=dict(type='80803648', offset=192),
                          definition=dict(type='80803647', offset=6432),
                          nested=dict(type='8080364D', offset=nested, parent_field_offset='0x9A0'),
                          nested_definition=dict(type='8080381D', offset=definition, parent_field_offset='0x650'),
                          aggregate=dict(type='8080368B', offset=aggregate, parent_field_offset='0xD20', bytes=480),
                          serialized_runtime_ref=dict(offset=nested + 0x1B8,
                              raw_hex=main[nested + 0x1B8:nested + 0x1C8].hex(),
                              is_source_resource_missing=False,
                              interpretation='serialized pre-initialization default; original ordinal0 publishes same-owner aggregate here'),
                          original_initializer=dict(rva='00668E60', owner_input='concrete this+0x24',
                              owner_destination='concrete this+0xB58 = nested this+0x1B8',
                              type_destination='concrete this+0xB5C = nested this+0x1BC',
                              payload_destination='concrete this+0xB60 = nested this+0x1C0',
                              payload='concrete this+0xD20 converted with same owner cache base',
                              live_owner_or_cache_observed=False),
                          default_base_source=dict(pointer_offset=definition + 0x20, type='8080365C', value_offset=10800),
                          default_dispatch_input=dict(pointer_offset=definition + 0x28, type='80803653', value_offset=11056),
                          definition_word_raw=struct.unpack_from('<H', main, definition + 0x10)[0])

        modifier = raws['80A5BD5A']
        need(resource(modifier, 16) == (0x8080366D, 192) and resource(modifier, 24) == (0x8080366E, 6040), 'Modifier roots differ')
        offsets = array(modifier, 6040 + 0xA8, 56)
        need(len(offsets) == 29 and offsets[0] == 6304, 'Modifier source table differs')
        rows, providers = [], []
        for index, o in enumerate(offsets):
            target = resource(modifier, o + 0x30)
            need(target is not None, 'Modifier typed target is null')
            t, at = target
            row = dict(index=index, offset=o, key_raw=f'{struct.unpack_from("<I", modifier, o + 0x10)[0]:08X}',
                       raw_hex=modifier[o:o + 56].hex(), target_pointer_offset=o + 0x30,
                       target_type=f'{t:08X}', target_value_offset=at,
                       runtime_backlink_at_plus8_not_resource=True)
            rows.append(row)
            if t == 0x8080367A:
                target_provider = resource(modifier, at + 0x10)
                need(target_provider and target_provider[0] == 0x80803658, 'Provider override type changed')
                provider = target_provider[1]
                source_instance = struct.unpack_from('<Q', modifier, at + 8)[0]
                provider_instance = struct.unpack_from('<Q', modifier, provider + 8)[0]
                need(struct.unpack_from('<IIQ', modifier, source_instance) == (0x80A5BD5A, t, at), 'Modifier reciprocal pair differs')
                need(struct.unpack_from('<IIQ', modifier, provider_instance) == (0x80A5BD5A, 0x80803658, provider), 'Provider reciprocal pair differs')
                need(resource(modifier, source_instance + 0x20) == (0x80803657, provider_instance), 'Runtime provider pointer differs')
                providers.append(dict(index=index, key_raw=row['key_raw'],
                    source_definition=dict(type='8080367A', offset=at),
                    source_instance=dict(type='80803679', offset=source_instance),
                    provider_pointer_offset=at + 0x10,
                    provider_definition=dict(type='80803658', offset=provider,
                                             raw_first_136_bytes=modifier[provider:provider + 0x88].hex()),
                    provider_instance=dict(type='80803657', offset=provider_instance),
                    runtime_provider_pointer=dict(offset=source_instance + 0x20, type='80803657', value_offset=provider_instance),
                    source_and_runtime_pair='367A+0x10 ->3658; reciprocal3679+0x20 ->3657; original setter uses latter runtime pointer',
                    original_setter_rva='018836A0', aggregate_destination_offsets=['0x180', '0x184', '0x188'],
                    actual_modifier_selected=False, timed_record_append=False))
        need([p['index'] for p in providers] == [11, 16, 26], 'Provider override row set changed')
        timed = [r for r in rows if r['target_type'] == '80803685']
        need(not timed, 'Current explicit modifier table unexpectedly contains a timed record source')

        functions = []
        for at in (0x668E60, 0x668B70, 0x180A360, 0x660130, 0xB040C0,
                   0x6D2F30, 0x6D2F70, 0x1881F70, 0x18836A0,
                   0x660510, 0x660C00, 0x668820, 0x661D20, 0x65F030):
            p = args.out / f'{at:08X}.asm'
            parts = n.dump(at, p)
            functions.append(dict(rva=f'{at:08X}', asm=ref(p), execution='static_only',
                unwind_parts=[dict(start_rva=f'{a:08X}', end_rva_exclusive=f'{z:08X}',
                                   raw_sha256=hashlib.sha256(image[a:z]).hexdigest()) for a, z, _ in parts]))
        p = args.out / '00664C20_exact.asm'
        code = list(n.md.disasm(image[0x664C20:0x664C7D], BASE + 0x664C20))
        need(sum(i.size for i in code) == 0x5D and code[-1].mnemonic == 'ret', 'Exact cache getter bounds differ')
        p.write_text('\n'.join(f'{i.address - BASE:08X}: {bytes(i.bytes).hex()} {i.mnemonic} {i.op_str}' for i in code) + '\n', 'utf-8')
        functions.append(dict(rva='00664C20', start_rva='00664C20', end_rva_exclusive='00664C7D',
                              raw_sha256=hashlib.sha256(image[0x664C20:0x664C7D]).hexdigest(),
                              asm=ref(p), execution='static_only_cache_not_executed'))
        entry = ins(0x662F20, 'jmp 0x14652f778')
        protected = dict(entry_rva='00662F20', entry_bytes=bytes(entry.bytes).hex(),
                         actual_first_transfer_target_rva='0652F778',
                         target_first64_raw_hex=image[0x652F778:0x652F778 + 64].hex(),
                         target_first64_sha256=hashlib.sha256(image[0x652F778:0x652F778 + 64]).hexdigest(),
                         target_has_exact_unwind_entry=bool(n.entry(0x652F778) and n.entry(0x652F778)[0] == 0x652F778),
                         linear_bytes_after_entry_jump_are_not_admitted_flow=True,
                         target_decoded=False, target_executed=False, behavior_semantics_verified=False)

        report.update(status='static_contract_verified', types=types, registries=admitted_registries,
            descriptor_links=links, main_owner=main_owner, modifier_rows=rows,
            provider_overrides=providers, original_instruction_guards=instructions, functions=functions,
            runtime_timed_records=dict(aggregate_type='8080368B', aggregate_count_offset='0x48',
                records_inline=True, serialized_array_head=False, capacity=8, stride=32,
                record_base_offset='0x50',
                record_fields=dict(integer_input='0x00', resource_reference='0x08', time_float='0x18', key_raw='0x1C'),
                source_modifier_type='80803685',
                source_to_record=dict(source_plus_0x20='record+0x00', source_plus_0x38='record+0x08',
                                      source_plus_0x10='record+0x18', source_plus_0x30='record+0x1C'),
                current_29_direct_source_row_count=len(timed), current_29_actual_time_key_records=[],
                current_live_event_table_observed=False,
                rebuild='668B70 clears count before B040C0 keyed modifier application',
                keyed_selection='B040C0 -> generic indirect 6D2F30/70; 366D ordinal1 1881F70 guards aggregate368B and invokes 18836A0',
                keyed_selection_actual_request_values_verified=False),
            scheduler=dict(original_rva='00660C00', original_start_rva='00660510',
                start_resets_clock_offset='nested+0x27C', active_flag='nested+0x260',
                old='nested+0x27C float32', delta='caller context+0x08 float32', new='float32(old+delta)',
                finite_window='old <= record.time < new', equality_at_new_is_pending=True,
                future_record_keeps_active=True, clock_written_back_after_iteration=True,
                caller_delta_unit_verified=False, seconds_verified=False, fps_verified=False,
                record_key_filter='dynamic context key+0x10 vs record key; either raw811C9DC5 bypasses equality',
                record_integer_minus1_uses_start_integer=True,
                default_dispatch='If aggregate byte+0x40==0 and old==0, call662F20 with definition381D+0x28 input. Null aggregate also calls fallback.',
                default_dispatch_is_release_verified=False, dispatch_entry=protected),
            separate_request_payload=dict(path=['668820 gated state/request bit path', '661D20', '65F030', 'C3C220'],
                temporary_initial_word_raw=28, final_word_from_nested_definition_plus_0x10=True,
                output_interface_and_consumer_verified=False, network_semantics_verified=False,
                projectile_generation_verified=False),
            boundaries=dict(
                actual_pulse_active_selection_verified=False, original_skill_dispatch_verified=False,
                marker_to_this_scheduler_bridge_verified=False, release_event_time_verified=False,
                event_key_semantics_verified=False, projectile_creation_verified=False,
                actor_cache_initialized_or_executed=False, native_accepted_skill_sample=False,
                first_person_identity_verified=False, third_person_identity_verified=False,
                pose_or_rig_binding_verified=False, ready_to_convert=False),
            next_evidence_required=[
                'Actual keyed modifier request values and exact live selected table, or a bound 3685 source',
                'Reachable decoded original 662F20 transfer target and its concrete behavior consumer',
                'Actual caller of nested660510/660C00 and physical meaning of caller context+8',
                'Independent bridge between clip event markers and this ability scheduler, if one exists'])
    except Exception as exc:
        report['status'] = 'refused'
        report['refused'].append(type(exc).__name__ + ': ' + str(exc))
        raise
    finally:
        destination.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', 'utf-8')
        print(json.dumps(dict(report=str(destination.resolve()), status=report['status'],
                              report_sha256=digest(destination), refused=report['refused']), ensure_ascii=False))


if __name__ == '__main__':
    main()
