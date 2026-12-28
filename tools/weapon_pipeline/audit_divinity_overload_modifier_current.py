"""Bound the known overload label to its current scalar/condition consumer.

This audits original source bytes and current immutable metadata/instructions.
It does not execute native callbacks, initialize an actor, or select cage FX.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import struct

from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from inspect_clips import array


ROOT = _project_path(Path('build/divinity-world-cage-20261008'))
OUT = _project_path(ROOT / 'current-effect-consumer/perk-activation')
SOURCE_SHA = '4d6572404c9311437dd63a879f487fd85d75717100e6fefb829ce29cdf1f831f'


def fields(native, schema):
    """Only the exact inherited field-table form used by these four records."""
    metadata = int(schema['metadata_rva'], 16)
    at = metadata + 0x50 + struct.unpack_from('<q', native.image, metadata + 0x50)[0]
    assert struct.unpack_from('<I', native.image, at - 4)[0] == 0x8080012F
    count = struct.unpack_from('<Q', native.image, at)[0]
    assert struct.unpack_from('<I', native.image, at + 8)[0] == 0x811C9DC5
    assert at + 24 + count * 12 == metadata + schema['metadata_size']
    return [dict(name_hash=f'{name:08X}', schema=f'{kind:08X}', offset=hex(offset))
            for name, kind, offset in struct.iter_unpack(
                '<III', native.image[at + 24:at + 24 + count * 12])]


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    native = CurrentNativeIndex()
    schemas = CurrentSchemaIndex(native)
    source_path = _project_path(ROOT / 'entities/raw/80CF0810.bin')
    data = source_path.read_bytes()
    sidecar = json.loads(source_path.with_suffix('.json').read_text(encoding='utf-8-sig'))
    assert hashlib.sha256(data).hexdigest() == SOURCE_SHA == sidecar['sha256'].lower()
    assert data == (_project_path(ROOT / 'cage-dispatch/raw/80CF0810.bin')).read_bytes()
    assert len(data) == 2944
    assert struct.unpack_from('<IIQ', data, 0x318) == (0x80CF0810, 0x808032E4, 0xC0)
    assert struct.unpack_from('<IIQ', data, 0xC0) == (0x80CF0810, 0x808032E5, 0x318)

    identities = {f'{k:08X}': schemas.schema(k) for k in (
        0x808032E4, 0x808032E5, 0x808032E8, 0x808032E9, 0x808042CD, 0x80802DC4)}
    definitions = {k: fields(native, identities[k]) for k in ('808032E4', '808032E5', '808032E8', '808032E9')}
    assert definitions['808032E5'][1] == dict(name_hash='57F2EB65', schema='808032E6', offset='0x78')
    assert definitions['808032E9'][1:3] == [
        dict(name_hash='02E819E7', schema='808091B3', offset='0x30'),
        dict(name_hash='534B936E', schema='808091B3', offset='0x48')]
    assert identities['808032E9']['declared_value_size'] == 0xB8
    modifier_rows = array(data, 0x318 + 0x78, 0xB8)
    assert modifier_rows == [0x450, 0x508]
    assert struct.unpack_from('<I', data, modifier_rows[0] - 8)[0] == 0x808032E9
    row = modifier_rows[1]
    assert struct.unpack_from('<IIQ', data, row) == (0x80CF0810, 0x808032E8, 0x220)
    condition_list = row + 0x48
    # 91B3 is 24 bytes: flags/padding followed by the original 16-byte array.
    conditions = array(data, condition_list + 8, 16)
    assert conditions == [0x660, 0x670]
    condition = conditions[1]
    assert struct.unpack_from('<I', data, condition)[0] == 1
    payload = condition + 8 + struct.unpack_from('<q', data, condition + 8)[0]
    assert payload == 0x90C
    assert struct.unpack_from('<I', data, payload - 4)[0] == 0x808042CD
    assert struct.unpack_from('<II', data, payload) == (0x71801682, 0)
    fnv = 0x811C9DC5
    for char in b'siphon_gun_overload':
        fnv = ((fnv * 0x01000193) ^ char) & 0xFFFFFFFF
    assert fnv == 0x71801682
    assert data[0x450 + 0xB0] == data[row + 0xB0] == 1  # Native mode 1 multiplies.

    current_registry = registrations(native, 0x6D30BC, 0x6D82B9)
    modifier_type = next(r for r in current_registry if r['descriptor'] == '0x143ebfe70')
    assert [(m['callback'], m['signature']) for m in modifier_type['methods']] == [
        ('0x141844710', '3088896A'), ('0x1405071e0', '3088896A'),
        ('0x1405072e0', '6F009C93')]
    assert identities['808032E4']['name_hash'] == 'AB0D2613'
    assert identities['808032E4']['native_identities'][0]['descriptor'] == modifier_type['descriptor']
    assert struct.unpack_from('<Q', native.image, 0x2A80FB0)[0] == BASE + 0x3EBFE70

    checks = []
    def check(at, mnemonic, operands):
        instruction = next(native.md.disasm(native.image[at:at + 15], BASE + at, count=1))
        assert (instruction.mnemonic, instruction.op_str) == (mnemonic, operands), (
            hex(at), instruction.mnemonic, instruction.op_str)
        checks.append(dict(rva=hex(at), instruction=mnemonic + ' ' + operands))

    exact = [
        (0x6D6218, 'mov', 'rax, qword ptr [rip + 0x23aad91]'),
        (0x507212, 'call', '0x140643220'),
        (0x507272, 'mov', 'ebx, dword ptr [rcx + rax + 0x24]'),
        (0x5072AB, 'lea', 'rdx, [rdi + 0x30]'),
        (0x5072B6, 'call', '0x140ed27c0'),
        (0x1844725, 'call', '0x140294c60'),
        (0xED27F9, 'lea', 'r15, [rcx + 0x538]'),
        (0xED2833, 'cmp', 'edi, 0x10'),
        (0xED2847, 'mov', 'dword ptr [r15 + rcx*8 + 8], eax'),
        (0xED285A, 'movups', 'xmmword ptr [r15 + rcx*8 + 0x10], xmm0'),
        (0x507612, 'call', '0x140854930'),
        (0x507622, 'call', '0x140ed0660'),
        (0x50764B, 'lea', 'rcx, [rsi + 0x30]'),
        (0x507652, 'call', '0x140ba38e0'),
        (0x50766B, 'lea', 'rcx, [rsi + 0x48]'),
        (0x507671, 'call', '0x140ba38e0'),
        (0x50767A, 'movsx', 'ecx, byte ptr [rsi + 0xb0]'),
        (0x507685, 'cmp', 'ecx, 1'),
        (0x507693, 'mulss', 'xmm6, xmm0'),
        (0x5076A2, 'addss', 'xmm7, xmm0'),
        (0x5076C8, 'movss', 'dword ptr [r14 + 4], xmm6'),
        (0x5076D7, 'mov', 'byte ptr [r14], al'),
        (0x5076DA, 'movss', 'dword ptr [r14 + 8], xmm7'),
        (0x5076E9, 'mov', 'byte ptr [r14 + 1], al'),
        (0xEDA21A, 'call', '0x141a7f9d0'),
        (0xEDA52A, 'call', '0x141a7f9d0'),
        (0x1A7F9F7, 'call', '0x1405243a0'),
        (0x1A7FA50, 'call', 'qword ptr [rsp + 0x28]'),
        (0x84ED2D, 'call', '0x140eda110'),
        (0x84F79A, 'call', '0x140eda110'),
        (0x16ECBEF, 'call', '0x140eda450'),
        (0xBA3925, 'jmp', '0x140ba3930'),
        (0xBA3991, 'cmp', 'dword ptr [rdi + 8], ebx'),
        (0xBA39B9, 'call', '0x140ba1f90'),
        (0xBA23C2, 'lea', 'rdx, [rsi + 8]'),
        (0xBA23C6, 'add', 'rdx, r9'),
        (0xBA23D8, 'call', 'qword ptr [rax + 8]'),
        (0xBA23DB, 'cmp', 'byte ptr [rsi], 1'),
        (0xBA23E7, 'sete', 'al'),
        (0x17C88F8, 'lea', 'rax, [rip + 0xa76a41]'),
        (0x17C8907, 'mov', 'rax, qword ptr [rip + 0x12a572a]'),
        (0x17C890E, 'mov', 'edx, dword ptr [rax]'),
        (0x17C8910, 'call', '0x1414413d0'),
        (0xC517C0, 'mov', 'rcx, rdx'),
        (0xC517C3, 'mov', 'rdx, r8'),
        (0xC517C6, 'jmp', '0x140c50eb0'),
        (0xC50EE9, 'mov', 'rax, qword ptr [rip + 0x1e3f358]'),
        (0xC50EF4, 'mov', 'edx, dword ptr [rdi + 4]'),
        (0xC50F11, 'call', '0x1400dd3e0'),
        (0xC50F63, 'mov', 'eax, dword ptr [rsi]'),
        (0xC50F75, 'mov', 'dword ptr [rsp + 0x20], eax'),
        (0xC51011, 'call', '0x14029cb80'),
        (0x29CB90, 'add', 'r8, 0x48'),
        (0x29CBAD, 'mov', 'dword ptr [rsp + 0x30], eax'),
        (0x29CBB1, 'call', 'r8'),
    ]
    for instruction in exact:
        check(*instruction)

    # These are immutable type-identity joins; the live descriptors are still 0.
    assert struct.unpack_from('<Q', native.image, 0x2A6E038)[0] == BASE + 0x3E9E480
    assert identities['808042CD']['native_identities'][0]['descriptor'] == '0x143e9e480'
    assert struct.unpack_from('<Q', native.image, 0x223F340 + 8)[0] == BASE + 0xC517C0
    assert struct.unpack_from('<Q', native.image, 0x2A90248)[0] == BASE + 0x3ED0A30
    assert identities['80802DC4']['native_identities'][0]['descriptor'] == '0x143ed0a30'
    assert struct.unpack_from('<I', native.image, 0x3E9E480)[0] == 0
    assert struct.unpack_from('<Q', native.image, 0x322B0C8)[0] == 0
    assert struct.unpack_from('<f', native.image, 0x507332 + 0x1C84FB6)[0] == 1.0

    dumps = [0x5071E0, 0x1844710, 0x5072E0, 0xED27C0, 0xED7CC0,
             0xEDA110, 0xEDA450, 0x1A7F9D0, 0xBA3930, 0xBA1F90,
             0x17C87B0, 0x14413D0, 0xC50EB0, 0x29CB80]
    artifacts = []
    for rva in dumps:
        path = OUT / f'verified-{rva:08x}.asm'
        native.dump(rva, path)
        artifacts.append(dict(path=str(path), sha256=hashlib.sha256(path.read_bytes()).hexdigest()))
    receipt = dict(
        status='PASS_current_modifier_and_named_condition_bound_Judgment_FX_unbound',
        source=dict(tag='80CF0810', path=str(source_path), sha256=SOURCE_SHA,
                    bytes=len(data), definition_schema='808032E5', body='0x318',
                    instance_schema='808032E4', instance_body='0xc0'),
        frozen_image=dict(path=str(native.path), sha256=native.sha256,
                          base=hex(BASE), partial_offline_snapshot_not_running_game=True),
        metadata=identities, formal_fields=definitions,
        source_label=dict(text='siphon_gun_overload', fnv1='71801682',
            modifier_array='0x390', row='0x508', row_schema='808032E9',
            condition_list='0x550', condition_index=1, condition='0x670',
            condition_schema='808091B7', invert=True, variant_payload='0x90c',
            variant_schema='808042CD', serialized_effect_handle=False),
        current_modifier_registration=modifier_type,
        lifecycle=dict(register='5071E0 -> ED27C0', unregister='1844710 -> ED7CC0',
            receiver_count_offset='0x538', receiver_array_offset='0x540', stride=24, capacity=16),
        scalar_contract=dict(callback='5072E0', signature='6F009C93',
            output={'0x0':'category flag from definition+F3',
                    '0x1':'category flag from definition+F4',
                    '0x4':'float multiplier, initial 1.0', '0x8':'float addend, initial 0.0'},
            aggregates=['EDA110', 'EDA450'], dispatcher='1A7F9D0 -> 5243A0 -> actual row callback',
            aggregate_callers=['84EA40@84ED2D', '84EA40@84F79A', '16ECAD0@16ECBEF']),
        named_condition=dict(initializer='17C87B0@17C8907/17C8910', vtable='223F340',
            callback='C517C0 -> C50EB0', actor_property_query='C50F11 -> 0DD3E0',
            queried_interface='80802DC4', queried_descriptor='143ED0A30',
            wrapper='29CB80', relative_calltable_slot='0x48',
            argument='source 71801682, passed by reference', return_value='bool',
            inversion='BA1F90@BA23DB/BA23E7'),
        instruction_checks=len(checks), checked_instructions=checks, artifacts=artifacts,
        original_native_callbacks_executed=0, original_functions_stubbed=0,
        live_initialization=dict(condition_registry_pointer_rva='0x322b0c8',
                                 pointer_in_frozen_snapshot=0, descriptor_type_index=0),
        boundary=dict(Judgment_activation_verified=False, Judgment_world_FX_handle_verified=False,
            named_condition_concrete_provider_verified=False,
            current_native_live_type_indices_initialized=False,
            modifier_binding_inserted_into_real_actor=False,
            conclusion='This known label is a negated named-state condition in a scalar modifier. '
                       'The proven lifecycle registers/removes that modifier; it is not an identified '
                       'critical-volume/FX spawner. Other components/paths are not excluded.',
            renderer_changed=False, java_changed=False, gradle_or_MC_run=False))
    path = OUT / 'overload-modifier-receipt.json'
    path.write_text(json.dumps(receipt, indent=2) + '\n', encoding='utf8')
    print(json.dumps(dict(status=receipt['status'], instruction_checks=len(checks),
                          receipt=str(path), sha256=hashlib.sha256(path.read_bytes()).hexdigest())))


if __name__ == '__main__':
    main()
