"""Read current Marksman condition data and one original token producer.

Static source/image inspection only. No selector VM, native callback, cache,
game, old decoder, animation export or runtime modification is invoked.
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
for folder in ('build/weapon-tools/python', 'tools/weapon_pipeline', 'tools/destiny_skill_assets/latest'):
    sys.path.insert(0, str(_project_path(PROJECT / folder)))
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from current_native_schema_index import CurrentSchemaIndex
from decode_action_selectors import decode_registry, fnv
from inspect_clips import array
from probe_current_native_schemas import declared_fields

IMAGE = _project_path(PROJECT / 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin')
IMAGE_SHA = '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
SOURCE = _project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010')
CONTRACT = _project_path(PROJECT / 'build/current-hunter-dodge-source-20261011/marksman_source_binding_contract.json')
TOKENS = ('FE13412D', '924E78C4', '4D46A6D5', '2099B90F')


def sha(blob):
    return hashlib.sha256(blob).hexdigest()


def evidence(path):
    path = _project_path(Path(path)).resolve()
    return dict(path=str(path), bytes=path.stat().st_size, sha256=sha(path.read_bytes()))


def require(test, reason):
    if not test:
        raise ValueError(reason)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    destination = args.out / 'marksman_condition_input_probe.json'
    require(not destination.exists(), 'Refusing to overwrite an existing condition receipt')
    contract = json.loads(CONTRACT.read_text(encoding='utf-8-sig'))
    native = CurrentNativeIndex(IMAGE, expected_sha=IMAGE_SHA)
    schemas = CurrentSchemaIndex(native)
    ff9c_path, ff98_path, ff9b_path = [SOURCE / 'raw' / (h + '.bin') for h in ('80C2FF9C', '80C2FF98', '80C2FF9B')]
    ff9c, ff98, ff9b = [p.read_bytes() for p in (ff9c_path, ff98_path, ff9b_path)]
    for path, blob in ((ff9c_path, ff9c), (ff98_path, ff98)):
        old = next(x for x in contract['evidence_inputs'] if _project_path(Path(x['path'])).name == path.name)
        require(sha(blob) == old['sha256'], 'Frozen binding source bytes changed')
    registry = decode_registry(ff9b, {})
    require(len(registry[3]) == 185, 'Current dimension3 registry count changed')
    actions = []
    for action in contract['action_fields']:
        definition = action['definition_offset']
        require(ff9c[definition:definition + 16].hex() == action['definition_raw16_hex'], 'Definition bytes differ')
        payload = definition + 8 + struct.unpack_from('<q', ff9c, definition + 8)[0]
        require(struct.unpack_from('<I', ff9c, payload - 4)[0] == 0x808025DF, 'Not current25DF')
        links = [dict(offset=o, dimension=struct.unpack_from('<h', ff9c, o)[0],
                      entry=struct.unpack_from('<h', ff9c, o + 2)[0], raw_hex=ff9c[o:o + 4].hex())
                 for o in array(ff9c, payload + 48, 4)]
        require(len(links) == 1 and (links[0]['dimension'], links[0]['entry']) == (3, 0), 'Not sole dimension3 link')
        nodes = []
        for o in array(ff9c, payload + 32, 36):
            fields = struct.unpack_from('<7I3hH', ff9c, o)
            nodes.append(dict(offset=o, raw_hex=ff9c[o:o + 36].hex(),
                packed_fields=list(fields[:6]), token=f'{fields[6]:08X}',
                greater=fields[7], less=fields[8], result=fields[9], flags=fields[10]))
        require(tuple(n['token'] for n in nodes) == TOKENS, 'Four condition tokens differ')
        require([n['result'] for n in nodes] == [-1, -2, -3, -4], 'Leaf/choice relation differs')
        choices = action['conditional_choices']
        require(len(choices) == 4 and len({c['hash32'] for c in choices}) == 3, 'Not4branches3clips')
        require(choices[1]['bank_row'] == choices[2]['bank_row'] and choices[1]['hash64'] == choices[2]['hash64'], 'Branches1/2 no longer share exact bank/clip')
        for choice in choices:
            o = choice['source_choice_offset']
            require(ff9c[o:o + 32].hex() == choice['source_choice_raw32_hex'], 'Choice bytes differ')
            o = choice['bank_offset']
            require(ff98[o:o + 48].hex() == choice['bank_raw48_hex'], 'Frozen bank row differs')
        actions.append(dict(action_key=action['action_key'], definition_index=action['definition_index'],
            definition_offset=definition, payload_offset=payload, links=links, conditions=nodes,
            choice_clips=[dict(branch=c['branch'], bank_row=c['bank_row'], hash64=c['hash64'],
                hash32=c['hash32']) for c in choices], unique_clips=3,
            actual_runtime_selection_observed=False))
    require(len(actions) == 4, 'Expected four source action fields')

    functions = []
    instructions = {}
    for rva in (0x3D9730, 0x3DA9C0, 0x3DABB0, 0x3DA3A0, 0x3DA1D0, 0x3DA4C0,
                0x6107E0, 0xC3D60, 0x6D2B50, 0x7ECCC0):
        path = args.out / 'asm' / f'{rva:08X}.asm'
        parts = native.dump(rva, path)
        records = []
        for start, end, unwind in parts:
            decoded = list(native.md.disasm(native.image[start:end], BASE + start))
            require(decoded and decoded[-1].address + decoded[-1].size == BASE + end, 'Incomplete bounded original part')
            instructions.update({i.address - BASE: i for i in decoded})
            records.append(dict(start_rva=f'{start:08X}', end_rva=f'{end:08X}',
                unwind_rva=f'{unwind:08X}', sha256=sha(native.image[start:end])))
        functions.append(dict(rva=f'{rva:08X}', parts=records, asm=evidence(path)))
    leaf_start, leaf_end = 0x7EE770, 0x7EE7FD
    leaf = list(native.md.disasm(native.image[leaf_start:leaf_end], BASE + leaf_start))
    require(leaf[-1].address + leaf[-1].size == BASE + leaf_end and
            [i.address - BASE for i in leaf if i.mnemonic == 'ret'] == [0x7EE7F1, 0x7EE7F4, 0x7EE7FC], 'Source row leaf extent/returns differ')
    instructions.update({i.address - BASE: i for i in leaf})
    path = args.out / 'asm/007EE770_leaf.asm'
    path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in leaf) + '\n', encoding='utf-8')
    functions.append(dict(rva=f'{leaf_start:08X}', explicit_leaf_end_rva=f'{leaf_end:08X}',
        all_three_returns_bounded=True, sha256=sha(native.image[leaf_start:leaf_end]), asm=evidence(path)))
    wanted_sites = {
        0x3DABC8: ('movsx', 'rax, byte ptr [rdx]'),
        0x3DABCF: ('imul', 'rdx, rax, 0x1c'),
        0x3DAC00: ('lea', 'r9, [r8 + 8]'),
        0x3DAC1A: ('call', '0x1403da9c0'),
        0x3DAA10: ('mov', 'eax, dword ptr [rsi + 0x18]'),
        0x3DAA13: ('cmp', 'dword ptr [rbx + 0x18], eax'),
        0x3DA3AB: ('mov', 'edx, 3'),
        0x3DA3C1: ('call', '0x1403da1d0'),
        0x3DA1EC: ('add', 'rcx, 0x38'),
        0x3DA1F7: ('call', '0x1403da4c0'),
        0x3DA4D3: ('imul', 'r9, r11, 0x1c'),
        0x3DA4E4: ('mov', 'dword ptr [r10 + 0x18], eax'),
        0x3DA545: ('call', '0x1406107e0'),
        0xC3DCA: ('call', '0x140643220'),
        0xC3E87: ('call', '0x1406d2b50'),
        0xC3EDF: ('call', '0x1403da3a0'),
        0x6D2B6B: ('add', 'rax, 0x1e0'),
        0x6D2B87: ('call', 'rax'),
        0x7ECD1F: ('call', '0x140644a00'),
        0x7ECDBD: ('call', '0x1407ee770'),
        0x7ECDCD: ('cmp', 'ecx, 0x811c9dc5'),
        0x7ECDD3: ('mov', 'eax, dword ptr [rax + 0x94]'),
        0x7ECDD9: ('cmovne', 'eax, ecx'),
        0x7ECDE3: ('call', '0x1403da3a0'),
        0x7EE7BE: ('movsxd', 'rax, dword ptr [r9 + 0x534]'),
        0x7EE7C9: ('cmp', 'eax, dword ptr [rdx + 0x680]'),
        0x7EE7DD: ('imul', 'rcx, rax, 0x128'),
        0x7EE7F5: ('lea', 'rax, [rdx + 0x558]'),
    }
    sites = []
    for rva, expected in wanted_sites.items():
        ins = instructions[rva]
        require((ins.mnemonic, ins.op_str) == expected, f'Current instruction differs at{rva:X}')
        sites.append(dict(rva=f'{rva:08X}', raw_hex=ins.bytes.hex(), instruction=ins.mnemonic + ' ' + ins.op_str))
    require(struct.unpack_from('<Q', native.image, 0x2A81958)[0] == 0x143EC2610 and
            struct.unpack_from('<Q', native.image, 0x2A99BD0)[0] == 0x143EE2780, 'Original typed query globals differ')
    fallback = struct.unpack_from('<I', native.image, 0x288278C)[0]
    require(fallback == 0x42F51AF9 and f'{fallback:08X}' in registry[3], 'Current fallback token differs')
    regs = registrations(native, 0x6D30BC, 0x6D82B9)
    interface = next(r for r in regs if r['descriptor'] == '0x143ec2610')
    producer = next(r for r in regs if r['descriptor'] == '0x143ec31f0')
    require(interface['methods'][30]['callback'] == '0x0' and
            producer['methods'][37]['callback'] == '0x1407eccc0', 'Actual producer/interface registry differs')
    schema_rows = []
    for tag in ('808037D9', '80803197', '8080356E', '8080319B', '80802614'):
        row = schemas.schema(tag)
        schema_rows.append(dict(**row, declarations=declared_fields(schemas, row)))
    fields = next(r for r in schema_rows if r['schema'] == '8080356E')['declarations']['fields']
    require(any(f['byte_offset'] == 0x558 and f['type_handle'] == '8080319B' for f in fields) and
            any(f['byte_offset'] == 0x680 and f['type_handle'] == '80803199' for f in fields), 'Source layout comparison differs')
    require(any(i['descriptor'] == '0x143ee2780' for r in schema_rows if r['schema'] == '80802614'
                for i in r['native_identities']), 'Actual target query interface type differs')
    candidates = dict(zip(TOKENS, ('rifle', 'sword', 'sword_lightweight', 'bow')))
    require(all(fnv(name) == token for token, name in candidates.items()), 'FNV localization candidate differs')
    report = dict(status='static_condition_input_contract_verified_view_unbound', analysis_tool=evidence(__file__),
        current_image=evidence(IMAGE), evidence_inputs=[evidence(p) for p in (CONTRACT, ff9c_path, ff98_path, ff9b_path)],
        executable_version_reference_from_binding_contract=contract['current_exe'],
        tool_dependencies=[evidence(_project_path(PROJECT / 'tools' / folder / name)) for folder, name in (
            ('weapon_pipeline', 'divinity_current_native_index.py'),
            ('weapon_pipeline', 'current_native_schema_index.py'),
            ('weapon_pipeline', 'decode_action_selectors.py'),
            ('weapon_pipeline', 'inspect_clips.py'),
            ('destiny_skill_assets/latest', 'probe_current_native_schemas.py'))],
        actions=actions, dimension3_tokens={h: registry[3][h] for h in (*TOKENS, '42F51AF9')},
        condition_runtime_layout=dict(pool_context_offset='0x38', record_stride='0x1C',
            context_records_offset='0x8', dimension=3, owner_record_offset='0x94', owner_token_offset='0xAC'),
        producer_contract=dict(callback='007ECCC0', owner_schema='80803197',
            owner_descriptor='143EC31F0', registry_record=producer['registry_record'],
            registry_type_write_instruction=producer['type_write_instruction'], method=producer['methods'][37],
            source_row_getter='007EE770', row_selection='runtime_index+0x534; valid index uses source+0x680/0x688 stride0x128; otherwise inline source+0x558',
            token_source='selected_row+0x94, overridden by runtime owner+0x544 when not811C9DC5',
            target_query_type='80802614', target_query_global_rva='02A99BD0',
            source_356e_layout_agreement=True, actual_3197_source_header_typed_356e_binding_verified=False,
            same_function_updates_second_runtime_link=True, linked_pool_write='3DA1D0 also writes valid owner+0x82C linked pool context',
            fallback_global_rva='0288278C', fallback_raw_hex=native.image[0x288278C:0x2882790].hex(), fallback_token='42F51AF9'),
        independent_interface_input=dict(caller='000C3D60', query_global_rva='02A81958', query_type='808037D9',
            query_descriptor='143EC2610', accessor='006D2B50', interface_dispatch_offset='0x1E0',
            interface_method_ordinal=30, interface_method=interface['methods'][30],
            concrete_implementation_resolved=False, signature_hash_is_not_unique_identity=True),
        schemas=schema_rows, original_functions=functions, selected_original_instructions=sites,
        dictionary_candidates=[dict(token=h, exact_fnv_candidate=name, source_literal_string_verified=False,
            semantic_assignment_verified=False) for h, name in candidates.items()],
        confirmed=[
            'All four current25DF definitions link solely to dimension3/rootnode0; this is not the previously unnamed dimension1/20.',
            'Each current tree has four leaf choices. Leaves1/2 reference identical bank rows and clip hashes, explaining four conditions but three clips.',
            'The original selector consumes record token+18 and six-word ancestry; source2099B90F is a child ofFE13412D, while924E78C4 and4D46A6D5 have separate branches under19EC2C8B.',
            'An actual registered3197 callback supplies dimension3 from a selected source row+94 or runtime+544 override. The fixed-dimension setter and context/linked-context writes are present in original bytes.',
        ],
        shortest_remaining_edges=[
            'Resolve actual3197 source-header typed binding and37D9 concrete method30 dispatch for the actual actor/equipment instance; schema layout agreement or a generic method signature alone is insufficient.',
            'Prove actual actor pool instantiation and the condition token when this Marksman request is admitted; no active selection was observed.',
            'Find an independent original camera/view consumer before assigning FP/TP or claiming Dodge forces third person. No separate view dimension occurs in these four trees; that does not prove absence of a shared FP/TP or procedural route.',
        ],
        rejected_inferences=[
            'Exact FNV matches are localization candidates, not source strings or confirmed weapon/view labels.',
            'The widespread74BC09D7 signature does not identify the concrete37D9 implementation. Exploratory signature matches are excluded from the admitted source chain.',
            'The3197 getter layout matches356E/319B but cannot alone establish the actual typed source binding.',
        ],
        actual_runtime_input_assignment_verified=False, actual_marksman_choice_observed=False,
        first_person_binding_verified=False, third_person_binding_verified=False,
        force_third_person_camera_verified=False, role_or_pose_labels_verified=False,
        host_game_execution=False, native_function_execution=False, old_backend_execution=False,
        native_accepted_skill_animation_samples=0)
    destination.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(dict(status=report['status'], report=evidence(destination), action_keys=4,
        condition_dimension=3, choices_per_key=4, unique_clips_per_key=3, native_accepted_samples=0)))


if __name__ == '__main__':
    main()
