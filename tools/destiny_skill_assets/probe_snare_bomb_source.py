"""Bounded read-only inspection of six current Snare Bomb source components.

Run read_tags.ps1 with source_tags.txt first.  No clip, FX, native VM, runtime
cache, gameplay process or MOD output is created by this inspection.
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
ROOT = _project_path(Path(__file__)).resolve().parents[2]
for folder in ('build/weapon-tools/python', 'tools/weapon_pipeline',
               'tools/destiny_skill_assets/latest'):
    sys.path.insert(0, str(_project_path(ROOT / folder)))
from divinity_current_native_index import CurrentNativeIndex
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_player import array, resource, u32
from trace_action_graph import typed

EXPECTED = {
    '80C33B64': '794ca27fb608b83df621c7983fa94a2dc6b94871203e418522cdcbcb2c090d4c',
    '80C33BCE': '60c9ed78a20d91f329e866fc07e10be4d31a1f4ca6367362bddb8b93c3d5b18f',
    '80C30F9F': 'df87882c3727b1186b1d019ba29eaca0e0b2a76c644b51512fe68b075725389f',
    '80C377DA': 'b6c5ed089ec07f970f7b2231728a8e615bc5148aa1ca24bf474d20a8bdbb653e',
    '80C31D68': 'b284f80c84255b3af952777273ecc31ca333f81cdce2baae9127680adb1e0bac',
    '80C3DF45': '0b25633962d10120370c9916bbe875502fff7822c3c758319f0ca8226b32fb17',
}
KEYS = {0xAF27EE11, 0x8457AEC4, 0x2748AA34}


def digest(path):
    value = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as source:
        while block := source.read(1024*1024):
            value.update(block)
    return value.hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', required=True, type=Path)
    parser.add_argument('--out', required=True, type=Path)
    args = parser.parse_args()
    source, out = args.source.resolve(), args.out.resolve()
    if out.exists():
        raise ValueError('Refuse an existing output directory')
    inputs = {}

    def dep(path, expected=None):
        path = _project_path(Path(path)).resolve()
        sha = digest(path)
        if expected is not None and sha != expected:
            raise ValueError('Input changed: ' + str(path))
        inputs[str(path)] = dict(bytes=path.stat().st_size, sha256=sha)
        return path

    plan_path = dep(source/'source_selection.json',
                    'e08056c87ae73d5a34dd1a913cb2c5e9f769b634767a3c93e89c52c182e36651')
    plan = json.loads(plan_path.read_text('utf-8'))
    assert plan['source_version'] == '245048.26.10.05.2202.v500_live.main'
    for value in plan['evidence_inputs'] + plan['reused_shared_components']:
        dep(value['path'], value['sha256'])
    dep(plan['wrapper']['path'], plan['wrapper']['sha256'])
    dep(source/'source_tags.txt')
    dep(source/'extraction.log')
    assert dep(source/'extraction_exit_code.txt').read_text('ascii').strip() == '0'
    logs = list((source/'raw').glob('extraction_*.json'))
    if len(logs) != 1:
        raise ValueError('Require exactly one actual extraction receipt')
    entries = json.loads(dep(logs[0]).read_text('utf-8-sig'))
    assert [e['hash'] for e in entries] == list(EXPECTED)
    data = {}
    for e in entries:
        assert e['status'] == 'extracted' and e['class'] == '80809B06'
        assert e['source_version'] == plan['source_version']
        p = dep(source/'raw'/(e['hash']+'.bin'), EXPECTED[e['hash']])
        assert p.stat().st_size == e['bytes'] and digest(p) == e['sha256']
        data[e['hash']] = p.read_bytes()
    packages = []
    for value in plan['source_package_locks']:
        p = _project_path(Path(value['path']))
        with p.open('rb') as stream:
            header = stream.read(0x130)
        assert p.stat().st_size == value['bytes']
        assert hashlib.sha256(header).hexdigest() == value['header_sha256']
        packages.append(dict(value, full_sha256=digest(p)))
    image = dep(_project_path(ROOT/'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'),
                '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064')
    native = CurrentNativeIndex(image, expected_sha=inputs[str(image)]['sha256'])
    ix = CurrentSchemaIndex(native)
    schemas = {}

    def schema(tag):
        tag = f'{tag:08X}' if isinstance(tag, int) else tag
        if tag not in schemas:
            row = ix.schema(tag)
            at = int(row['metadata_rva'], 16)
            schemas[tag] = dict(row, declaration=declared_fields(ix, row),
                metadata_raw_hex=native.image[at:at+row['metadata_size']].hex())
        return schemas[tag]

    components = []
    for tag, b in data.items():
        roots = []
        for pointer in (16, 24):
            typ, at = resource(b, pointer)
            declared = schema(typ)
            assert u32(b, at) == int(tag, 16)
            assert at+declared['declared_value_size'] <= len(b)
            roots.append(dict(pointer_offset=pointer, type=f'{typ:08X}', offset=at,
                declared_value_size=declared['declared_value_size'],
                header32_hex=b[at:at+32].hex()))
        components.append(dict(hash=tag, source_sha256=EXPECTED[tag],
            bytes=len(b), header32_hex=b[:32].hex(), roots=roots))
    b = data['80C30F9F']
    assert resource(b, 24) == (0x808034BA, 6392)
    for tag in ('808034D6', '80803833', '8080386B', '8080368A', '80803869'):
        schema(tag)
    rows = typed(b, 6392+0xA8, 56, 0x8080386B)
    assert len(rows) == 47 and rows[0] == 6688
    chosen = []
    event_sources = []
    action_keys = []
    for ordinal, at in enumerate(rows):
        key = u32(b, at+0x10)
        if key not in KEYS:
            continue
        typ, payload = resource(b, at+0x30)
        declared = schema(typ)
        size = declared['declared_value_size']
        chosen.append(dict(ordinal=ordinal, source_row_offset=at,
            parameter_key=f'{key:08X}', raw56_hex=b[at:at+56].hex(),
            target_type=f'{typ:08X}', target_offset=payload,
            declared_value_size=size, target_raw_hex=b[payload:payload+size].hex()))
        if typ == 0x8080367D:
            action_keys.append(dict(modifier_ordinal=ordinal, source_offset=payload,
                raw_key10=f'{u32(b, payload+0x10):08X}',
                raw_key14=f'{u32(b, payload+0x14):08X}',
                action_lookup_or_clip_selection_verified=False))
        if typ != 0x80803685:
            continue
        schema('80803686')
        behavior_type, behavior = resource(b, payload+0x38)
        assert behavior_type == 0x80803653
        behavior_schema = schema(behavior_type)
        fields = {f['byte_offset']: f['type_handle']
                  for f in behavior_schema['declaration']['fields']}
        expressions = []
        for offset in (0x48, 0x78):
            assert fields[offset] == '80809080'
            schema('80809080')
            code = typed(b, behavior+offset, 1, 0x80800009)
            constants = typed(b, behavior+offset+16, 16, 0x80800090)
            expressions.append(dict(field_offset=offset,
                bytecode_offsets=code, bytecode_raw_hex=bytes(b[x] for x in code).hex(),
                constant_offsets=constants,
                constants_raw16_hex=[b[x:x+16].hex() for x in constants],
                evaluated=False, input_output_semantics_verified=False))
        event_sources.append(dict(modifier_ordinal=ordinal, parameter_key=f'{key:08X}',
            source_type='80803685', source_offset=payload,
            raw64_hex=b[payload:payload+64].hex(),
            field10_raw4_hex=b[payload+0x10:payload+0x14].hex(),
            field10_float32_reinterpretation=struct.unpack_from('<f', b, payload+0x10)[0],
            field20_raw_u32=f'{u32(b, payload+0x20):08X}',
            field30_raw_u32=f'{u32(b, payload+0x30):08X}',
            behavior_pointer_field_offset=payload+0x38,
            behavior_type='80803653', behavior_offset=behavior,
            behavior_raw_hex=b[behavior:behavior+behavior_schema['declared_value_size']].hex(),
            expressions=expressions, field10_physical_units=None,
            release_hit_cancel_semantics_verified=False))
    assert [x['ordinal'] for x in chosen] == [0, 1, 2, 3, 7, 8, 9, 21, 22, 23, 24, 25, 27]
    assert [x['modifier_ordinal'] for x in event_sources] == [24, 25]
    old = dep(_project_path(ROOT/'build/current-throwing-hammer-source-20261011/event_contract_run1/hammer_event_source_contract.json'),
              'a084caab6a63ef6937692c5c014287590c6666bfb3c8ffefef8b1dd7e7a9f3c1')
    prior = json.loads(old.read_text('utf-8'))
    verified = []
    for ins in prior['checked_instructions']:
        if int(ins['rva'], 16) >= 0x1883998:
            continue
        at = int(ins['rva'], 16)
        raw = bytes.fromhex(ins['raw_hex'])
        assert native.image[at:at+len(raw)] == raw
        owned = native.entry(at)
        assert owned and native.owners[owned[0]] == int(ins['owner_rva'], 16)
        verified.append(ins)
    link = prior['typed_setter_links'][0]
    assert link['type'] == '80803685'
    assert struct.unpack_from('<Q', native.image, int(link['global_rva'], 16))[0] == int(link['descriptor'], 16)
    assert int(link['descriptor'], 16) in {int(x['descriptor'], 16) for x in schema('80803685')['native_identities']}
    report = dict(status='actual_named_source_extracted_and_typed_configuration_verified',
        analysis_tool_sha256=digest(__file__), evidence_inputs=inputs,
        source_selection=plan, extraction_receipt=str(logs[0]),
        source_packages=packages, components=components, native_schemas=schemas,
        keyed_modifier=dict(hash='80C30F9F', definition_type='808034BA',
            definition_origin=6392, array_header=6560, count=47,
            element_type='8080386B', stride=56, exact_item_key_rows=chosen),
        direct_typed3685_configurations=event_sources,
        direct_typed367D_key_configuration=action_keys,
        reused_original_consumer=dict(contract=str(old), typed_link=link,
            instructions_rechecked_against_current_image=verified,
            conditional_runtime_record_mapping=prior['source3685']['conditional_runtime_record_mapping'],
            runtime_table=dict(count_offset='0x48', base_offset='0x50', stride=32, capacity=8),
            original_comparison_window=prior['source3685']['scheduler_window'],
            caller_clock_units_verified=False,
            actual_Snare_modifier_applied_or_runtime_table_published=False,
            behavior_entry='00662F20', protected_entry_stopped=True),
        boundaries=dict(actual_activation_verified=False, source_phase_or_seconds_verified=False,
            release_hit_cancel_semantics_verified=False, projectile_behavior_verified=False,
            skill_clip_binding_verified=False, FP_TP_binding_verified=False,
            per_block_physical_patch_resolution_verified=False, whole_wrapper_mechanism_equivalence_verified=False,
            native_VM_bootstrap_cache_or_game_executed=False, MOD_changed=False,
            clips_extracted_or_converted=False, FX_ported=False, ready_to_port=False),
        stop='The two source3685 records have actual nested3653 bytecode inputs. Their original input semantics and protected behavior consumer remain unknown. No release, seconds, projectile or animation event is assigned.')
    out.mkdir(parents=True)
    target = out/'snare_bomb_source_contract.json'
    target.write_text(json.dumps(report, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
    print(json.dumps(dict(status='PASS', report=str(target), sha256=digest(target),
        extracted_components=len(data), exact_key_rows=len(chosen), typed3685=len(event_sources))))


if __name__ == '__main__':
    main()
