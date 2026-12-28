"""Audit only the existing 80CEEBD3 -> 80CEFC6B target-effect entry.

Current native suffixes expose a handle/context contract. Protected entries
and Judgment selection are not recovered by this static audit.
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
from source_damage_labels import typed_rows
from source_motion import component_body


ROOT = _project_path(Path('build/divinity-world-cage-20261008'))
OUT = _project_path(ROOT / 'current-effect-consumer/target-projectile')


def original(path, digest):
    data = path.read_bytes()
    sidecar = json.loads(path.with_suffix('.json').read_text(encoding='utf-8-sig'))
    assert hashlib.sha256(data).hexdigest() == digest == sidecar['sha256'].lower()
    return data, dict(path=str(path), sha256=digest, bytes=len(data))


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    native = CurrentNativeIndex()
    schemas = CurrentSchemaIndex(native)
    data, source = original(_project_path(ROOT / 'target-owner-references/raw/80CEEBD3.bin'),
        '1fbc1f4d3e111c22dd20fbb2907069f71d85d45f171bb3e6c9c8b0cd25b0918b')
    owner, owner_source = original(_project_path(ROOT / 'target-followup/raw/80CEFC6B.bin'),
        '67fcffbd9b30a45be698282c940a7f49d1cc0430b1abae14e09ab6c4b4218e81')
    assert component_body(data) == (0x9A0, 0x80802AA1)
    # The exact original pair names DCC. The adjacent 2AA0 is an interface.
    assert struct.unpack_from('<IIQ', data, 0x9A0) == (0x80CEEBD3, 0x80802DCC, 0x170)
    assert struct.unpack_from('<IIQ', data, 0x170) == (0x80CEEBD3, 0x80802AA1, 0x9A0)
    assert struct.unpack_from('<Q', data, 0xBE8)[0] == 0x003D7D5F3C0B0000
    assert data[0xBE0:0xBE8] == bytes.fromhex('ffffffff00000000')
    reverse = json.loads((_project_path(ROOT / 'target-owner-references/reference_search.json')).read_text())
    edge = next(r for r in reverse['matches'] if r['hash'] == '80CEEBD3')
    assert edge['links'] == [dict(width=8, offset=0xBE8, target='80CEFC6B')]
    components = [f'{struct.unpack_from("<I",owner,at)[0]:08X}'
                  for at in typed_rows(owner, 8, 12, 0x80809ACD)]
    assert '80CEE25E' in components
    definition = schemas.schema(0x80802AA1)
    instance = schemas.schema(0x80802DCC)
    excluded_adjacent = schemas.schema(0x80802AA0)
    assert instance['name_hash'] == '7AF12263'
    assert instance['native_identities'][0]['descriptor'] == '0x143ed09d0'
    assert definition['native_identities'][0]['descriptor'] == '0x143eda0b0'
    registry = next(r for r in registrations(native, 0xFA4421, 0xFA6168)
                    if r['descriptor'] == '0x143ed09d0')
    assert len(registry['methods']) == 64
    assert registry['methods'][54]['callback'] == '0x140be6690'
    assert registry['methods'][54]['signature'] == '3088896A'
    assert struct.unpack_from('<Q', native.image, 0x2A90230)[0] == BASE + 0x3ED09D0
    checks = []
    exact = [
        (0xBE6690, 'jmp', '0x148f08478'),
        (0xBE6700, 'mov', 'eax, dword ptr [rbx + 0x240]'),
        (0xBE6706, 'mov', 'rdx, qword ptr [rbx + 0x248]'),
        (0xBE671F, 'mov', 'qword ptr [rsp + 0x38], rdx'),
        (0xBE675B, 'lea', 'r9, [rsp + 0x30]'),
        (0xBE676E, 'call', '0x140bda0e0'),
        (0xBEDC30, 'jmp', '0x148cf50dc'),
        (0xBEDCAA, 'mov', 'edx, dword ptr [r9 + 0x3c]'),
        (0xBEDCF3, 'sub', 'rbx, rax'),
        (0xBEDCF6, 'mov', 'r8d, dword ptr [rbx]'),
        (0xBEDCFC, 'mov', 'rdi, qword ptr [rbx + 8]'),
        (0xBEDD34, 'sub', 'rax, rcx'),
        (0xBEDD37, 'add', 'rdi, rax'),
        (0xBEDD53, 'mov', 'eax, dword ptr [rdi + 0x240]'),
        (0xBEDD59, 'mov', 'rdx, qword ptr [rdi + 0x248]'),
        (0xBEDD72, 'mov', 'qword ptr [rsp + 0x38], rdx'),
        (0xBEDDA7, 'lea', 'r9, [rsp + 0x30]'),
        (0xBEDDBA, 'call', '0x140bda0e0'),
        (0xBDA108, 'mov', 'r14, r9'),
        (0xBDA1C9, 'mov', 'eax, dword ptr [r14]'),
        (0xBDA209, 'mov', 'rax, qword ptr [r14 + 8]'),
        (0xBDA20D, 'mov', 'qword ptr [rsp + 0x88], rax'),
        (0xBDA215, 'call', '0x140be4500'),
        (0xBE4500, 'jmp', '0x145a487e2'),
        (0xBE457D, 'mov', 'rax, qword ptr [rsi + 8]'),
        (0xBE4581, 'mov', 'qword ptr [rsp + 0x40], rax'),
        (0xBE45FA, 'call', '0x14160e8e0'),
        (0xBE460B, 'call', '0x140cd2dc0'),
        (0xBE464D, 'call', '0x140ccfb00'),
        (0xBE4655, 'mov', 'r12, rax'),
        (0xBE4668, 'movups', 'xmm2, xmmword ptr [r14 + 0x210]'),
        (0xBE4670, 'movups', 'xmm8, xmmword ptr [r14 + 0x220]'),
        (0xBE4BE7, 'lea', 'rdx, [rbp - 0x30]'),
        (0xBE4BEB, 'mov', 'rcx, r12'),
        (0xBE4BEE, 'call', '0x140cd2640'),
        (0xCD2640, 'movaps', 'xmm0, xmmword ptr [rdx]'),
        (0xCD2643, 'movups', 'xmmword ptr [rcx], xmm0'),
        (0xCD2646, 'movaps', 'xmm1, xmmword ptr [rdx + 0x10]'),
        (0xCD264A, 'movups', 'xmmword ptr [rcx + 0x10], xmm1'),
        (0xCD2DD3, 'mov', 'eax, dword ptr [rdx]'),
        (0xCD2DF3, 'je', '0x140cd2f2d'),
        (0xBE4E98, 'mov', 'r12, qword ptr [rsp + 0x9a8]'),
        (0xBE4EC3, 'call', '0x14079bd20'),
        (0xBE4EDA, 'call', '0x140797750'),
    ]
    for at, mnemonic, operands in exact:
        i = next(native.md.disasm(native.image[at:at + 15], BASE + at, count=1))
        assert (i.mnemonic, i.op_str) == (mnemonic, operands), (hex(at), i.mnemonic, i.op_str)
        checks.append(dict(rva=hex(at), instruction=mnemonic + ' ' + operands))
    artifacts = []
    for rva in (0xBE6690, 0xBEDC30, 0xBDA0E0, 0xBE4500, 0xCD2DC0):
        path = OUT / f'verified-{rva:08x}.asm'
        native.dump(rva, path)
        artifacts.append(dict(path=str(path), sha256=hashlib.sha256(path.read_bytes()).hexdigest()))
    result = dict(status='PASS_bounded_current_handle_context_contract_Judgment_selection_unbound',
        frozen_image=dict(path=str(native.path), sha256=native.sha256,
                          partial_offline_snapshot_not_running_game=True),
        source=source, original_definition=dict(schema='80802AA1', body='0x9a0'),
        original_instance=dict(schema='80802DCC', body='0x170'),
        original_effect_edge=dict(handle='0xbe0', hash64_offset='0xbe8', hash64='003D7D5F3C0B0000',
            target='80CEFC6B', target_source=owner_source, target_components=components),
        current_definition=definition, current_instance=instance, registration=registry,
        excluded_adjacent_schema=dict(identity=excluded_adjacent,
            reason='80802AA0 is not the instance named by the actual source pair; do not infer adjacent IDs.'),
        handle_contract=dict(component_callback='80802DCC ordinal54 -> BE6690',
            callback_suffix='BE6700..BE676E copies RBX+240..250 -> BDA0E0',
            alternate_suffix='BEDCAA..BEDD37 resolves runtime handle from input+3C, then '
                             'its definition handle/offset; BEDD53..BEDDBA copies definition+240..250',
            downstream='BDA0E0@BDA215 -> BE4500@BE460B -> CD2DC0 context construction',
            two_vector_copy='BE4BEE -> CD2640 copies 32 bytes into context payload',
            vectors_taken_from_state=['+0x210', '+0x220'],
            activation_calls_present=['BE4EC3 -> 79BD20', 'BE4EDA -> 797750'],
            semantic_names_of_vectors_verified=False, source_target_attachment_verified=False),
        protected_entry_boundaries=[dict(rva='BE6690', jump_rva='8F08478'),
                                    dict(rva='BEDC30', jump_rva='8CF50DC'),
                                    dict(rva='BE4500', jump_rva='5A487E2')],
        instruction_checks=len(checks), checked_instructions=checks, artifacts=artifacts,
        original_native_callbacks_executed=0, original_functions_stubbed=0,
        boundary=dict(source_effect_handle_resolved_to_current_runtime_cache=False,
            callback_protected_prologue_definition_base_verified=False,
            raw_serialized_hash_handle_is_not_an_initialized_runtime_handle=True,
            CD2DC0_source_raw_FFFFFFFF_would_skip_resolution=True,
            Judgment_activates_80CEEBD3_verified=False,
            Judgment_selects_this_effect_handle_verified=False,
            current_critical_volume_producer_verified=False,
            original_sphere_layer_installable=False,
            renderer_or_production_resources_changed=False, java_or_gradle_or_MC=False))
    path = OUT / 'target-effect-consumer-receipt.json'
    path.write_text(json.dumps(result, indent=2) + '\n', encoding='utf8')
    print(json.dumps(dict(status=result['status'], instruction_checks=len(checks), receipt=str(path),
                          sha256=hashlib.sha256(path.read_bytes()).hexdigest())))


if __name__ == '__main__':
    main()
