"""Bound the current sword request receiver and its real recovery consumer.

Source ownership, the original getter writer and the dispatch wrapper are
verified separately.  No live actor, animation return status or cancel deadline
is fabricated.  The bounded native cases stop before unknown consumers.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import struct

from unicorn import UC_HOOK_CODE
import unicorn.x86_const as xr

from audit_current_interface_postload_writer import WriterFixture
from audit_sword_next_attack_current import endpoint, native_pair
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from inspect_clips import array
from source_motion import component_body
from source_named_fields import decode_interface_accessor

ROOT = _project_path(Path('build/sword-acceptance-20261008/request-current'))
OUT = _project_path(ROOT / 'receiver-audit')
REGISTRIES = [(0xFA4421, 0xFA6168), (0xCE9641, 0xCEAD70)]


def sha(data):
    return hashlib.sha256(data).hexdigest()


def original(folder, tag, metadata=False):
    path = folder / 'raw' / (tag + '.bin')
    data = path.read_bytes()
    assert struct.unpack_from('<Q', data)[0] == len(data), path
    if metadata:
        meta = json.loads(path.with_suffix('.json').read_text(encoding='utf-8-sig'))
        assert meta['sha256'].lower() == sha(data)
    return data, dict(path=str(path), sha256=sha(data), bytes=len(data))


def source_bindings():
    first = _project_path(ROOT / 'actor-type-source')
    second = _project_path(ROOT / 'receiver-binding-source')
    providers = _project_path(ROOT / 'receiver-provider-source')
    manifests = [json.loads((folder / 'reference_search.json').read_text(encoding='utf-8-sig'))
                 for folder in (first, second)]
    owners = {}
    for match in manifests[0]['matches']:
        if match['reference'] != '80809B06':
            continue
        tag = match['hash']
        data, record = original(first, tag)
        body, schema = component_body(data)
        if schema != 0x80802C28:
            continue
        runtime = struct.unpack_from('<Q', data, body + 8)[0]
        assert native_pair(data, tag, body, 0x80802C28, 0x80802E74) == runtime
        slot = body + 0x3E0
        assert struct.unpack_from('<IIQ', data, slot) == (int(tag, 16), 0x80809A9E, runtime + 0x620)
        assert struct.unpack_from('<IIQ', data, runtime + 0x620) == (int(tag, 16), 0x80809A9F, slot)
        assert struct.unpack_from('<QII', data, slot + 0x10) == (1, 0x80806492, 0)
        owners[tag] = dict(**record, tag=tag, definition='80802C28', instance='80802E74',
            definition_body=body, runtime_body=runtime, definition_slot=slot,
            runtime_slot=runtime + 0x620, optional_unbound_provider_flag=1,
            requested_interface='80806492')
    assert len(owners) == 65
    bindings = []
    concrete = {}
    patterns = []
    for match in manifests[1]['matches']:
        if match['reference'] != '80809AD8':
            continue
        data, record = original(second, match['hash'])
        members = [struct.unpack_from('<I', data, at)[0] for at in array(data, 8, 12)]
        selected = []
        for at in array(data, 24, 56):
            # Only decode the target endpoint after selecting the exact owned
            # slot. Other unrelated endpoint modes have different semantics.
            resource, schema, target = struct.unpack_from('<IIQ', data, at)
            tag = f'{resource:08X}'
            if tag not in owners or schema != 0x80809A9F or target != owners[tag]['definition_slot']:
                continue
            first_ep = endpoint(data, at, members)
            second_ep = endpoint(data, at + 24, members)
            row = dict(pattern=match['hash'], pattern_sha256=record['sha256'],
                       offset=at, first=first_ep, second=second_ep)
            if not second_ep.get('unbound'):
                assert second_ep['schema'] == '80806493'
                provider_tag = second_ep['resource']
                raw, evidence = original(providers, provider_tag, metadata=True)
                body, definition = component_body(raw)
                runtime = struct.unpack_from('<Q', raw, body + 8)[0]
                assert definition == 0x8080646E
                assert native_pair(raw, provider_tag, body, 0x8080646E, 0x8080653A) == runtime
                target = second_ep['target']
                assert target == body + 0xC8
                assert target + struct.unpack_from('<q', raw, target)[0] == body
                getter = f'{struct.unpack_from("<I", raw, target + 8)[0]:08X}'
                assert getter in ('80A6D92E', '80C3A2DB')
                row['provider'] = dict(tag=provider_tag, **evidence,
                    definition='8080646E', instance='8080653A', definition_body=body,
                    runtime_body=runtime, interface_offset=target,
                    interface_relative=0xC8, original_getter=getter)
                concrete[provider_tag] = row['provider']
            selected.append(row)
        assert len(selected) == 1, (match['hash'], len(selected))
        bindings.extend(selected)
        patterns.append(dict(tag=match['hash'], **record))
    assert len(bindings) == 174
    assert sum('provider' in b for b in bindings) == 117
    assert len(concrete) == 11
    return dict(searches=[dict(path=str(folder / 'reference_search.json'),
            sha256=sha((folder / 'reference_search.json').read_bytes()),
            checked=manifest['checked'], exact_reference_matches=len(manifest['matches']))
            for folder, manifest in zip((first, second), manifests)],
        owners=list(owners.values()), patterns=patterns, bindings=bindings,
        unique_concrete_providers=list(concrete.values()))


def registry(native, schemas, groups, value):
    identity = schemas.schema(value)
    joined = [g for g in groups if any(g['descriptor'] == i['descriptor'] for i in identity['native_identities'])]
    assert len(joined) == 1, (hex(value), joined)
    return identity, joined[0]


def getters(native, schemas, groups):
    interface_identity, interface = registry(native, schemas, groups, 0x80806492)
    owner_identity, owner = registry(native, schemas, groups, 0x8080653A)
    assert len(interface['methods']) == 5 and len(owner['methods']) == 20
    items = []
    for tag in ('80A6D92E', '80C3A2DB'):
        data, evidence = original(_project_path(ROOT / 'receiver-binding-source'), tag)
        decoded = decode_interface_accessor(data)
        assert decoded['definition_interface'] == '80806493'
        assert decoded['instance_interface'] == '80806492'
        rows = []
        for ordinal, row in enumerate(decoded['entries']):
            assert row['owner_schema'] == '8080653A' and row['selector'] == ordinal + 7
            method, declaration = owner['methods'][row['selector']], interface['methods'][ordinal]
            assert method['signature'] == declaration['signature']
            assert int(method['callback'], 16)
            rows.append(dict(row=ordinal, offset=row['offset'], owner=row['owner_schema'],
                selector=row['selector'], callback=method['callback'], signature=method['signature'],
                method_entry_rva=method['entry_rva'], interface_signature=declaration['signature']))
        assert len(rows) == 5 and rows[0]['callback'] == hex(BASE + 0xBA81B0)
        assert rows[0]['signature'] == '2EACF798'
        items.append(dict(tag=tag, **evidence, data=data, rows=rows))
    return items, {'8080653A': owner}, dict(interface=interface_identity, concrete=owner_identity,
        interface_registry=interface, concrete_registry=owner)


def wrapper_dispatch(fixture, item):
    """Run the real wrapper through its tail jump; stop at the real receiver."""
    fixture.u.mem_write(fixture.raw, item['data'])
    allowed = [(fixture.raw + r['offset'] + 8, fixture.raw + r['offset'] + 24) for r in item['rows']]
    fixture.run(0x160D2C0, fixture.status, 4, fixture.source_handle,
                allowed + [(fixture.status, fixture.status + 8)])
    pair = fixture.alloc(0x30)
    controller = fixture.alloc(0x300)
    request = fixture.alloc(0x120)
    fixture.pack(pair, '<QQ', fixture.raw, controller)
    cases = []
    for kind in (0x60, 0x63):
        fixture.pack(request, '<H', kind)
        fixture.u.reg_write(xr.UC_X86_REG_RCX, pair)
        fixture.u.reg_write(xr.UC_X86_REG_RDX, request)
        fixture.u.reg_write(xr.UC_X86_REG_R8, 0x12345678)
        def check(machine, address, size, ignored):
            if address == BASE + 0xBA81B0:
                machine.emu_stop()
            elif not BASE + 0xC3C220 <= address < BASE + 0xC3C23A:
                raise ValueError(f'Unknown request wrapper instruction: {address:#x}')
        hook = fixture.u.hook_add(UC_HOOK_CODE, check)
        try:
            fixture.u.emu_start(BASE + 0xC3C220, BASE + 0xBA81B1, count=100)
        finally:
            fixture.u.hook_del(hook)
        assert fixture.u.reg_read(xr.UC_X86_REG_RIP) == BASE + 0xBA81B0
        assert fixture.u.reg_read(xr.UC_X86_REG_RCX) == controller
        assert fixture.u.reg_read(xr.UC_X86_REG_RDX) == request
        assert fixture.u.reg_read(xr.UC_X86_REG_R8) == 0x12345678
        cases.append(dict(kind=kind, receiver_rva='0xba81b0', exact_receiver_arguments=True,
            original_wrapper_executed=True, receiver_or_activity_executed=False))
    return cases


def bounded_handler_cases(fixture, native):
    output = fixture.alloc(16)
    incoming = fixture.alloc(0x120)
    active = fixture.alloc(0x120)
    fixture.allowed.append((BASE + 0xF40190, BASE + 0xF401AB))
    leaf_cases = []
    for kind in (0, 0x5F, 0x60, 0x61, 0x62, 0x63, 0xFFFF):
        fixture.pack(incoming, '<H', kind)
        fixture.pack(output, '<I', 0xFFFFFFFF)
        fixture.u.reg_write(xr.UC_X86_REG_R9, active)
        executed = fixture.run(0xF40190, 0, output, incoming, [(output, output + 4)])
        flags = struct.unpack('<I', fixture.u.mem_read(output, 4))[0]
        assert flags == int(kind == 0x60)
        leaf_cases.append(dict(incoming_kind=kind, flags=flags, **executed))
    actor = fixture.alloc(0x1000)
    phase_cases = []
    for phase in (7, 8):
        fixture.u.mem_write(actor, bytes(0x1000))
        fixture.pack(actor + 0x6DD, '<B', phase)
        fixture.u.reg_write(xr.UC_X86_REG_RCX, actor)
        fixture.u.reg_write(xr.UC_X86_REG_RSP, fixture.STACK + 0x1F008)
        # Original guard then xor al,al and original jump to cleanup. Stop
        # before cookie cleanup: no world/cache helper or result is stubbed.
        allowed = [(BASE + 0xB31AD0, BASE + 0xB31B1A),
                   (BASE + 0xB32042, BASE + 0xB32046)]
        def check(machine, address, size, ignored):
            if address == BASE + 0xB32021:
                machine.emu_stop()
            elif not any(a <= address < b for a, b in allowed):
                raise ValueError(f'Unexpected original begin helper: {address:#x}')
        hook = fixture.u.hook_add(UC_HOOK_CODE, check)
        try:
            fixture.u.emu_start(BASE + 0xB31AD0, BASE + 0xB32022, count=100)
        finally:
            fixture.u.hook_del(hook)
        assert fixture.u.reg_read(xr.UC_X86_REG_RIP) == BASE + 0xB32021
        assert fixture.u.reg_read(xr.UC_X86_REG_RAX) & 0xFF == 0
        assert bytes(fixture.u.mem_read(actor + 0x680, 8)) == bytes(8)
        phase_cases.append(dict(phase=phase, begin_rejected=True,
            stopped_before_original_cookie_cleanup=True, no_cache_or_animation_helper_executed=True))
    return dict(duplicate_flag_leaf=leaf_cases, begin_existing_phase_guard=phase_cases)


def audit():
    OUT.mkdir(parents=True, exist_ok=True)
    native = CurrentNativeIndex()
    schemas = CurrentSchemaIndex(native)
    groups = [g for start, end in REGISTRIES for g in registrations(native, start, end)]
    source = source_bindings()
    items, owners, identities = getters(native, schemas, groups)
    fixture = WriterFixture(native, owners)
    for item in items:
        item['original_getter_postload'] = fixture.controls(item)
        item['original_dispatch_wrapper'] = wrapper_dispatch(fixture, item)
        del item['data']
    cases = bounded_handler_cases(fixture, native)
    checks = []
    def require(rva, mnemonic, operands):
        ins = next(native.md.disasm(native.image[rva:rva + 15], BASE + rva))
        assert (ins.mnemonic, ins.op_str) == (mnemonic, operands), (hex(rva), ins.mnemonic, ins.op_str)
        checks.append(dict(rva=hex(rva), instruction=mnemonic + ' ' + operands,
            bytes=native.image[rva:rva + ins.size].hex()))
    for row in ((0xC58F1, 'call', '0x140c3c220'),
                (0xC3C237, 'jmp', 'qword ptr [rax]'),
                (0xBA9504, 'call', 'qword ptr [rax + 0x38]'),
                (0xBA9509, 'jne', '0x140ba9574'),
                (0xBA9558, 'call', 'qword ptr [rax + 0x20]'),
                (0xBA9561, 'call', '0x140bb9570'),
                (0xBA956F, 'call', '0x140a267e0'),
                (0xBA9633, 'call', '0x140ba8230'),
                (0xBA9651, 'call', '0x140ba7e90'),
                (0xBA8368, 'call', 'qword ptr [r10 + 0x68]'),
                (0xBA83FE, 'call', 'qword ptr [rax + 0x28]'),
                (0xF40437, 'call', '0x140b337d0'),
                (0xF40634, 'cmp', 'esi, 1'),
                (0xF40637, 'setne', 'al'),
                (0x17C9946, 'call', '0x140b31ad0'),
                (0xB31C63, 'mov', 'qword ptr [rsi + 0x680], r13'),
                (0xB30CAA, 'addss', 'xmm0, dword ptr [rbx + 0x680]'),
                (0xB30CB2, 'movss', 'dword ptr [rbx + 0x680], xmm0'),
                (0xB31D5C, 'mov', 'dword ptr [rsi + 0x6cc], 0x3f800000'),
                (0xB34779, 'call', '0x140b31870'),
                (0xB34782, 'mov', 'eax, 1'),
                (0xB347B9, 'comiss', 'xmm8, dword ptr [r14 + 0x6cc]'),
                (0xB347E9, 'movss', 'dword ptr [r14 + 0x6cc], xmm0'),
                (0xB31894, 'cmp', 'byte ptr [rcx + 0x6dd], 7'),
                (0xB318C7, 'mov', 'edx, 0x2f'),
                (0xB318D3, 'call', '0x1400b3540'),
                (0xB318EE, 'mov', 'edx, 0x2f'),
                (0xB318FA, 'call', '0x140ccaa80'),
                (0xB31962, 'call', '0x1400c7880')):
        require(*row)
    assert struct.unpack_from('<f', native.image, 0x219FC5C)[0] == struct.unpack('<f', struct.pack('<f', 0.2))[0]
    require(0xB347CF, 'divss', 'xmm7, dword ptr [rip + 0x166b485]')
    recovery_query = schemas.schema(0x808037D2)
    assert recovery_query['name_hash'] == 'ED86B889'
    assert any(i['descriptor'] == '0x143ebafb0' for i in recovery_query['native_identities'])
    handler_object = struct.unpack_from('<Q', native.image, 0x2891160 + 0x60 * 8)[0]
    assert handler_object == struct.unpack_from('<Q', native.image, 0x2891160 + 0x63 * 8)[0] == BASE + 0x28920E0
    vtable = struct.unpack_from('<Q', native.image, handler_object - BASE)[0]
    assert vtable == BASE + 0x223F718
    slots = {hex(off): hex(struct.unpack_from('<Q', native.image, vtable - BASE + off)[0] - BASE)
             for off in (0, 0x10, 0x20, 0x28, 0x30, 0x38, 0x68)}
    assert slots == {'0x0': '0xf407e0', '0x10': '0x17c9420', '0x20': '0xf3ffc0',
        '0x28': '0xf40660', '0x30': '0xf40210', '0x38': '0xf40320', '0x68': '0xf40190'}
    functions = {}
    for rva in (0xC5810, 0xBA81B0, 0x17AEDB0, 0xBA93F0, 0xBA8230, 0xBA7E90,
                0xA26440, 0x1747AC0, 0xF407E0, 0x17C9420, 0xF40320,
                0xB337D0, 0xB31AD0, 0xB30C60, 0xB31870, 0xB37800):
        parts = native.dump(rva, OUT / f'{rva:08X}.asm')
        functions[hex(rva)] = [dict(start=hex(a), end=hex(b), sha256=sha(native.image[a:b]))
                               for a, b, _ in parts]
    binder = _project_path(ROOT / 'binder-mode-review/receipt.json')
    binder_receipt = json.loads(binder.read_text())
    assert binder_receipt['status'] == 'PASS' and binder_receipt['image_sha256'] == native.sha256
    receipt = dict(status='PASS', scope='Current source request binding and bounded original dispatch; no cancel restoration',
        image=dict(path=str(native.path), sha256=native.sha256, base=hex(BASE),
            initialized_live_actor=False),
        totals=dict(exact_actor_components=65, exact_pattern_slots=174,
            bound_pattern_slots=117, explicitly_unbound_optional_slots=57,
            unique_concrete_provider_components=11, original_getter_rows=10,
            original_postload_writes=10, original_single_row_copies=10,
            original_wrapper_to_receiver_cases=4, original_duplicate_flag_cases=7,
            original_begin_phase_guard_cases=2),
        source=source, identities=identities, getter_postload_and_dispatch=items,
        binder_review=dict(path=str(binder), sha256=sha(binder.read_bytes()),
            optional_flag_is_not_mode=True, runtime_plus650_is_not_a_callback_pointer=True),
        current_request_handler=dict(lookup_rva='0xa25290', table_rva='0x2891160',
            source_published_kinds=[0x60, 0x63], actual_object_rva='0x28920e0',
            actual_vtable_rva='0x223f718', slots=slots,
            same_kind_duplicate_semantics='BA8230 requires active kind == incoming kind; F40190 returns bit0 only for60, removes temporary incoming pending, retains active;63 returns0',
            active_recovery_semantics='BA93F0 retains active if F40320 returns true; F40320 returns B337D0 status!=1; status1 invokes end+20 and removes active/timer',
            begin_semantics='17C9420 queries original37D2 actor property, calls B319B0 then B31AD0; B31AD0 rejects existing phase7/8; begin resets680/684; B30C60 advances680 with its update float and conditional animation rate',
            actual_begin_target_query=recovery_query,
            recovery_tail=dict(begin_plus6cc=1.0, decrement_divisor_f32=struct.unpack_from('<f', native.image, 0x219FC5C)[0],
                decrement='max(plus6cc - update_float / original0.2f, 0); this math alone does not identify a cancel deadline',
                alternate_exit='B31870: phase7 with628>0 returnsfalse; otherwise queries flag2F from360 or430 and compares0C7880 vector from338 against originalepsilon',
                source_event_code47_mapping_verified=False,
                vector_producer_or_MC_mapping_verified=False),
            not_a_source_cancel_seconds='F40190 has no timing; B337D0 has real animation/float/state gates not yet reproduced from each owned sword clip'),
        bounded_original_cases=cases, verified_instructions=checks, native_functions=functions,
        remaining=dict(original_cancel_window_restored=False, production_contract_enabled=False,
            per_sword_action_acceptance_boundaries_verified=False,
            current_live_actor_pattern_selected=False,
            activity_recovery='Original37D2 query must resolve the actual target component consumed by B31AD0/B337D0; its selected action data5C0/5C8 and phase7/8 transitions, clip liveness6DB020/6DD550/CCAAE0, flag2F and338->0C7880 vector input are not bound to each owned sword action. Source+680 and6CC math alone are not a deadline',
            ca_child='Actor property4 parent, selector2 child viaFA4080, own scalar+3A8 via232F50: concrete child callback, writer and units remain unbound'),
        boundaries=['174 patterns are exact generic actor-slot bindings, not174 players or proof that every pattern is used by these three swords',
            'Original getter postload and wrapper run with explicit scratch cache/pair adapters, not a constructed game actor',
            'No unknown activity/candidate result or time provider is stubbed',
            'No Java, production resources, Gradle, Minecraft or installed JAR changed or executed'])
    path = OUT / 'receipt.json'
    path.write_text(json.dumps(receipt, indent=2, ensure_ascii=False) + '\n', encoding='utf8')
    print(json.dumps(dict(status='PASS', receipt=str(path), sha256=sha(path.read_bytes()),
                         totals=receipt['totals'], original_cancel_window_restored=False)))
    return receipt


if __name__ == '__main__':
    audit()
