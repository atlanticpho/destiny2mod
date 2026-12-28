"""Read-only, current-source Towering Barricade conditional wrapper audit.

This does not execute native code, select a live ability, decode animation,
or reinterpret modifier IDs as animation keys. Existing raw extraction is
verified, never repeated or written by this probe.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import sqlite3
import struct
import sys
from pathlib import Path

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[2]
for relative in ('build/weapon-tools/python', 'tools/weapon_pipeline',
                 'tools/destiny_skill_assets/latest'):
    sys.path.insert(0, str(_project_path(PROJECT / relative)))
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_player import resource, array
from trace_action_graph import typed
from source_named_fields import decode_interface_accessor
from audit_sword_next_attack_current import endpoint

EXE_SHA = 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
IMAGE_SHA = '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031'
WRAPPER = '80C36EDA'
MEMBERS = ['80C323F9', '80C32510', '80C32515', '80C32516', '80C36ED7',
           '80C3A79B', '80C3A8C9', '80C32517', '80C3251C']


def sha(path):
    h = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as f:
        while block := f.read(1 << 20):
            h.update(block)
    return h.hexdigest()


def require(condition, reason):
    if not condition:
        raise ValueError(reason)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=Path,
                        default=_project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010'))
    parser.add_argument('--extracted', type=Path,
                        default=_project_path(PROJECT / 'build/current-titan-barricade-source-20261011'))
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    src, extracted, out = args.source.resolve(), args.extracted.resolve(), args.out.resolve()
    require(not out.exists(), 'Output already exists; choose a new run directory')
    out.mkdir(parents=True)
    dependencies = {}

    def dep(path, expected=None):
        path = _project_path(Path(path)).resolve()
        actual = sha(path)
        require(expected is None or actual == expected, 'Changed evidence: ' + str(path))
        dependencies[str(path)] = dict(path=str(path), bytes=path.stat().st_size, sha256=actual)
        return path

    def read_json(path):
        return json.loads(dep(path).read_text('utf-8-sig'))

    lock = read_json(src / 'source_lock_extended.json')
    exe = dep(_project_path(Path(lock['game_path'])) / 'destiny2.exe', EXE_SHA)
    require(lock['exe_sha256'] == EXE_SHA, 'Current EXE lock differs')
    native = CurrentNativeIndex(_project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
    dep(native.path, IMAGE_SHA)
    schema_index = CurrentSchemaIndex(native)
    db_path = dep(src / 'package_index.sqlite3')
    db = sqlite3.connect(db_path.as_uri() + '?mode=ro', uri=True)
    db.row_factory = sqlite3.Row
    packages = set()
    sources = {}

    def raw(tag):
        if tag not in sources:
            path = extracted / 'raw' / (tag + '.bin')
            if not path.exists():
                path = src / 'raw' / (tag + '.bin')
            path = dep(path)
            data = path.read_bytes()
            rows = db.execute('SELECT * FROM entries WHERE hash=?', (int(tag, 16),)).fetchall()
            require(len(rows) == 1, 'Nonunique current entry: ' + tag)
            meta = dict(rows[0])
            require(len(data) == meta['size'] == struct.unpack_from('<Q', data)[0], 'Current raw size differs: ' + tag)
            packages.add(meta['package'])
            sources[tag] = dict(hash=tag, **dependencies[str(path)],
                                entry_metadata=meta, data=data)
        return sources[tag]['data']

    definitions = read_json(src / 'native_definitions.json')
    join_path = _project_path(PROJECT / 'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json')
    join = read_json(join_path)
    dep(_project_path(PROJECT / 'build/current_ability_bind_followup/probe_conditional_item_selector_join.py'), join['analysis_tool_sha256'])
    # Reuse the established item-property consumer; check every source byte
    # used by this bounded branch again rather than relying on labels.
    active = next(r for r in join['records'] if r['inventory_hash'] == 489583096)
    require(len(active['property_rows']) == 1, 'Towering property row scope differs')
    binding = next(r for r in definitions['records'] if r['inventory_hash'] == 489583096)
    data = raw(binding['native_definition_hash'])
    require(binding['native_definition_hash'] == '80DE122A' and sha(sources['80DE122A']['path']) == binding['sha256'], 'Towering native definition differs')
    mapping = raw(definitions['map_hash'])
    at = binding['map_record_offset']
    require(struct.unpack_from('<I', mapping, at)[0] == 489583096 and
            struct.unpack_from('<I', mapping, at + 16)[0] == 0x80DE122A and
            struct.unpack_from('<I', data, 0x88)[0] == 489583096, 'Actual inventory/native map differs')
    prop = active['property_rows'][0]
    require(data[prop['source_offset']:prop['source_offset'] + 40].hex() == prop['raw40_hex'] and
            (prop['source_selector_byte'], prop['local_parameter_key'], prop['conditional_wrapper']) ==
            (43, '6598083A', WRAPPER), 'Actual item parameter/selector differs')
    selector_path = dep(_project_path(PROJECT / 'build/current_ability_bind_followup/selector_table_raw/80AA2145.bin'))
    selector = selector_path.read_bytes()
    require(selector[prop['selector_source_row_offset']:prop['selector_source_row_offset'] + 28].hex() == prop['selector_source_raw28_hex'], 'Selector43 source bytes differ')
    lookup = raw(prop['lookup_source']['hash'])
    lp = prop['lookup_source']['offset']
    require(lookup[lp:lp + 24].hex() == prop['lookup_source']['raw24_hex'], 'Selector wrapper Hash64 lookup differs')
    hash64row = next(r for r in join['current_package_hash64_records'] if r['selector_index'] == 43)
    package_path = dep(hash64row['package'])
    packages.add(str(package_path))
    with package_path.open('rb') as f:
        f.seek(hash64row['record_offset'])
        hash64bytes = f.read(16)
    require(hash64bytes.hex() == hash64row['raw16_hex'] and hash64bytes ==
            struct.pack('<QII', int(prop['lookup_source']['hash64'], 16), 0x80C36EDA, 0x80809AD8), 'Actual package Hash64 row differs')

    wrapper = raw(WRAPPER)
    member_rows = typed(wrapper, 8, 12, 0x80809ACD)
    members = [struct.unpack_from('<I', wrapper, row)[0] for row in member_rows]
    require([f'{h:08X}' for h in members] == MEMBERS, 'Current wrapper component ownership differs')
    components = []
    for row, tag in zip(member_rows, MEMBERS):
        b = raw(tag)
        pointers = []
        for field in (8, 16, 24):
            target = resource(b, field)
            require(target is not None and 4 <= target[1] < len(b), 'Component typed pointer out of bounds')
            pointers.append(dict(field_offset=field, class_id=f'{target[0]:08X}', value_offset=target[1]))
        components.append(dict(wrapper_member_offset=row, hash=tag, typed_pointers=pointers))
    main_data, mod = raw('80C323F9'), raw('80C36ED7')
    require(resource(main_data, 16) == (0x8080360F, 192) and resource(main_data, 24) == (0x80803610, 4296), 'Actual main type origins differ')
    require(resource(mod, 16) == (0x80803832, 192) and resource(mod, 24) == (0x80803833, 3808), 'Actual modifier type origins differ')
    connections = []
    for row in typed(wrapper, 24, 56, 0x80809A8F):
        ends = [endpoint(wrapper, row + off, members) for off in (0, 24)]
        connections.append(dict(offset=row, raw56_hex=wrapper[row:row + 56].hex(), endpoints=ends))
    relevant = [r for r in connections if r['endpoints'][0]['resource'] == '80C323F9' and r['endpoints'][1]['resource'] == '80C36ED7']
    require(len(connections) == 75 and len(relevant) == 1 and relevant[0]['offset'] == 808, 'Actual main/modifier interface connection differs')
    require((relevant[0]['endpoints'][0]['target'], relevant[0]['endpoints'][1]['target']) == (5752, 3880), 'Actual interface endpoint differs')
    require(struct.unpack_from('<IIQ', main_data, 5752) == (0x80C323F9, 0x80809A9E, 2352) and
            struct.unpack_from('<IIQ', main_data, 2352) == (0x80C323F9, 0x80809A9F, 5752), 'Actual main input reciprocal pair differs')
    require(3880 + struct.unpack_from('<q', mod, 3880)[0] == 3808 and
            struct.unpack_from('<I', mod, 3888)[0] == 0x80C36A9F, 'Actual modifier export owner/accessor differs')
    accessor_path = dep(_project_path(PROJECT / 'build/current_ability_bind_followup/ability_accessor_raw/80C36A9F.bin'))
    accessor = decode_interface_accessor(accessor_path.read_bytes())
    require((accessor['definition_interface'], accessor['instance_interface']) == ('80803883', '80803882'), 'Actual accessor interface differs')

    schemas = {}
    for tag in ('8080360F', '80803610', '80802E05', '8080B635', '80803832', '80803833',
                '80803861', '80803860', '80803849', '80803848', '80803869', '80803870'):
        sc = schema_index.schema(tag)
        sc['declared_fields'] = declared_fields(schema_index, sc)
        schemas[tag] = sc
    regs = registrations(native, 0x6D30BC, 0x6D82B9)
    wanted = {i['descriptor'] for i in schemas['8080360F']['native_identities']}
    main_registry = [r for r in regs if r['descriptor'] in wanted]
    require(len(main_registry) == 1 and main_registry[0]['methods'][0]['callback'] == '0x1417f6de0', 'Original Towering wrapper main registry differs')
    modrows = []
    for ordinal, row in enumerate(typed(mod, 3808 + 0xA8, 56, 0x8080386B)):
        target = resource(mod, row + 0x30)
        require(target is not None and 16 <= target[1] < len(mod), 'Actual modifier typed target invalid')
        key = struct.unpack_from('<I', mod, row + 0x10)[0]
        pair = struct.unpack_from('<IIQ', mod, target[1])
        require(pair[0] == 0x80C36ED7 and pair[2] < len(mod) and
                struct.unpack_from('<IIQ', mod, pair[2]) == (0x80C36ED7, target[0], target[1]), 'Actual modifier reciprocal runtime ownership differs')
        size = schema_index.schema(target[0])['declared_value_size']
        modrows.append(dict(ordinal=ordinal, offset=row, key=f'{key:08X}', raw56_hex=mod[row:row + 56].hex(),
                            value_offset=target[1], value_class=f'{target[0]:08X}', runtime_offset=pair[2],
                            runtime_class=f'{pair[1]:08X}', source_value_hex=mod[target[1]:target[1] + size].hex()))
    selected = [r for r in modrows if r['key'] == '6598083A']
    require(len(modrows) == 22 and [(r['ordinal'], r['value_class'], r['value_offset']) for r in selected] ==
            [(0, '80803861', 5304), (1, '80803849', 5336)], 'Actual Towering parameter matches differ')
    modifier_value = struct.unpack_from('<I', mod, 5304 + 16)[0]
    require(modifier_value == 0x4F13F6EE, 'Actual3861 source scalar differs')

    # The typed guard, not proximity to the2E60 queried interface, identifies
    # the112-byte output record. The +40 value remains an unclassified u32.
    assertions = []
    for at, expected in ((0x2C61A9, 'mov rax, qword ptr [rip + 0x27b8200]'),
                         (0x2C61B2, 'cmp dword ptr [r14 + 4], ecx'),
                         (0x2C62BC, 'mov rdx, qword ptr [rip + 0x27b8165]'),
                         (0x2C62D7, 'mov edx, dword ptr [rax + 0x10]'),
                         (0x2C62DA, 'mov dword ptr [rcx + r14 + 0x40], edx'),
                         (0x17F6E3D, 'call 0x140afd4d0'),
                         (0x17F6EB3, 'movss xmm1, dword ptr [rdi + rbp + 0x648]'),
                         (0x17F6EE7, 'mov dl, 4'),
                         (0x17F6EEC, 'call 0x140afa710'),
                         (0xAFE11B, 'mov byte ptr [rdi + 0x6f0], 0')):
        ins = next(native.md.disasm(native.image[at:at + 15], BASE + at))
        actual = ins.mnemonic + ' ' + ins.op_str
        require(actual == expected, 'Actual consumer instruction differs: ' + hex(at))
        assertions.append(dict(rva=hex(at), instruction=actual, raw_hex=bytes(ins.bytes).hex()))
    require(struct.unpack_from('<Q', native.image, 0x2A7E3B0)[0] == int(schemas['80803870']['native_identities'][0]['descriptor'], 16) and
            struct.unpack_from('<Q', native.image, 0x2A7E428)[0] == int(schemas['80803861']['native_identities'][0]['descriptor'], 16), 'Actual immutable typed guard slots differ')
    functions = []
    for at in (0x17F6DE0, 0x2C60E0, 0xAFA710, 0xAFE0D0, 0xB05F40):
        path = out / 'asm' / f'{at:08X}.asm'
        parts = native.dump(at, path)
        functions.append(dict(rva=hex(at), asm=dict(path=str(path), sha256=sha(path)),
                              parts=[dict(start=hex(a), end=hex(z), unwind=hex(u), sha256=hashlib.sha256(native.image[a:z]).hexdigest()) for a, z, u in parts]))
    leaf = []
    for ins in native.md.disasm(native.image[0xAFD4D0:0xAFD4E0], BASE + 0xAFD4D0):
        leaf.append(dict(rva=hex(ins.address - BASE), instruction=ins.mnemonic + ' ' + ins.op_str, raw_hex=bytes(ins.bytes).hex()))
        if ins.mnemonic == 'ret':
            break
    require([r['instruction'] for r in leaf] == ['cmp byte ptr [rcx + 0x6f0], 1', 'sete al', 'ret '], 'Explicit predicate leaf differs')

    actor = raw('80C2FF9C')
    label_rows = typed(actor, 8, 8, 0x808025DB)
    label_matches = [dict(offset=row, key=f'{struct.unpack_from("<I", actor, row)[0]:08X}', definition_index=struct.unpack_from('<I', actor, row + 4)[0])
                     for row in label_rows if struct.unpack_from('<I', actor, row)[0] == modifier_value]
    require(len(label_rows) == 953 and not label_matches, 'Expected bounded actor label search differs')
    actor_bank = raw('80C2FF98')
    bank_probe = read_json(src / 'native_action_graph_structure.json')
    require(next(r for r in bank_probe['sources'] if r['hash'] == '80C2FF98')['sha256'] == hashlib.sha256(actor_bank).hexdigest(), 'Existing descriptor index source changed')
    bank_matches = [r for r in bank_probe['pool_descriptors'] if r['name_hash'] == f'{modifier_value:08X}']
    require(len(bank_probe['pool_descriptors']) == 2354 and not bank_matches, 'Expected bounded descriptor label search differs')

    receipts = []
    for path in sorted((extracted / 'raw').glob('extraction_*.json')):
        rows = read_json(path)
        for row in rows:
            require(row['status'] == 'extracted' and row['hash'] in sources and
                    row['sha256'] == sources[row['hash']]['sha256'], 'Actual supplemental extraction receipt changed')
        receipts.append(dict(**dependencies[str(path.resolve())], records=rows))
    for name in ('extract_wrapper.log', 'extract_components.log', 'plan_wrapper.txt', 'plan_components.txt'):
        dep(extracted / name)
    for relative in ('tools/weapon_pipeline/divinity_current_native_index.py',
                     'tools/weapon_pipeline/current_native_schema_index.py',
                     'tools/weapon_pipeline/source_named_fields.py',
                     'tools/weapon_pipeline/audit_sword_next_attack_current.py',
                     'tools/destiny_skill_assets/latest/probe_current_native_schemas.py',
                     'tools/destiny_skill_assets/latest/trace_player.py',
                     'tools/destiny_skill_assets/latest/trace_action_graph.py',
                     'tools/destiny_skill_assets/latest/read_tags.ps1'):
        dep(_project_path(PROJECT / relative))
    source_packages = [dict(path=str(_project_path(Path(p)).resolve()), bytes=_project_path(Path(p)).stat().st_size, sha256=sha(p)) for p in sorted(packages)]
    report = dict(status='current_towering_conditional_wrapper_main_modifier_source_verified_no_animation_or_deployment_binding',
        analysis_tool_sha256=sha(_project_path(Path(__file__))),
        current_exe=dict(path=str(exe), sha256=EXE_SHA, version=lock['exe_version']),
        current_image=dict(path=str(native.path.resolve()), sha256=IMAGE_SHA, partial_offline_bootstrap=True),
        catalog_manifest_version=definitions['manifest_version'],
        scope=dict(named_source='Arc Titan Towering Barricade', inventory_hash=489583096, supplemental_raw_count=8,
                   wrapper_component_count=9, wrapper_connection_count=75, modifier_rows=22),
        definition_binding=binding, inventory_map_raw32_hex=mapping[binding['map_record_offset']:binding['map_record_offset'] + 32].hex(),
        conditional_item_selector=active, selector_package_hash64_row=hash64row,
        components=components, wrapper_connections=connections, main_modifier_connection=relevant[0],
        main_input=dict(definition_offset=5752, instance_offset=2352,
                        definition_raw32_hex=main_data[5752:5784].hex(), instance_raw80_hex=main_data[2352:2432].hex()),
        modifier_export=dict(offset=3880, owner_offset=3808, raw32_hex=mod[3880:3912].hex(), accessor_source=str(accessor_path), accessor=accessor),
        modifier_rows=modrows, item_parameter_rows=selected, unclassified_modifier_u32=f'{modifier_value:08X}',
        modifier_consumer=dict(rva='0x2C60E0', output_type='80803870', output_size=112,
                              source_type='80803861', source_field=16, output_field=64,
                              conditional_guard_type_slot_rva='0x2A7E3B0', modifier_type_slot_rva='0x2A7E428',
                              actual_output_selected=False, field_semantics_verified=False),
        actor_label_search=dict(hash='80C2FF9C', rows=953, search_key=f'{modifier_value:08X}', exact_matches=label_matches),
        descriptor_label_search=dict(hash='80C2FF98', rows=2354, exact_matches=bank_matches),
        dedicated_main_callback=dict(registry=main_registry[0], predicate_leaf=leaf,
             definition_tail_offset=5904, source_float=struct.unpack_from('<f', main_data, 5904)[0],
             definition_tail_raw8_hex=main_data[5904:5912].hex(),
             conditional_exit_argument=4,
             AFE0D0_branch_when_dl_nonzero_writes_runtime_state_byte_6F0_zero=True,
             all_exit_branches_clear_state_verified=False,
             release_deployment_semantics_verified=False),
        native_schemas=list(schemas.values()), asserted_instructions=assertions, functions=functions,
        sources=[{k:v for k,v in r.items() if k != 'data'} for r in sources.values()],
        evidence_inputs=list(dependencies.values()), source_package_full_sha=source_packages, extraction_receipts=receipts,
        confirmed=dict(inventory_native_definition_verified=True, conditional_selector_wrapper_source_verified=True,
             main_modifier_owned_interface_source_verified=True, item_parameter_modifier_source_equalities_verified=True,
             current_original_typed_modifier_write_verified=True, runtime_actor_or_parameter_selected=False,
             action_key_semantics_verified=False, skill_clip_binding_verified=False, event_timing_verified=False,
             deployment_event_verified=False, view_verified=False, fps_verified=False,
             physical_payload_block_patch_resolution_verified=False, runtime_cache_populated=False,
             native_execution=False, game_execution=False, native_accepted_skill_samples=0),
        refusals=[
            'Item selector43/key6598083A conditionally references this wrapper; no live item/parameter selection is supplied.',
            '3861 field+10 is an unclassified u32 copied to typed3870 output+40;2E60 is the queried interface, not this output record.',
            'No equality in the checked953actor labels or2354descriptor labels is a bounded negative result, not a global animation absence claim.',
            'The dedicated360F callback follows state1 and cache-dependent predicates to exit argument4. AFE0D0 only proves a state0 write on its dl-nonzero branch; no all-branches state claim or release/deployment event is established.',
            'Common2E05 inherited runtime behavior, actual3870 consumers, actor lookup input and event scheduler remain unjoined. No more-closed chain than Pulse is established.',
            'Package metadata patch/fullSHA is recorded; physical payload block patch resolution was not reproved for these eight supplemental resources.',
            'No animation decode, rig mapping, FP/TP attribution, Blockbench export, MOD change, old backend, protected execution or game fixture was performed.'])
    path = out / 'titan_barricade_source_probe.json'
    path.write_text(json.dumps(report, indent=2, ensure_ascii=False) + '\n', encoding='utf-8')
    print(json.dumps(dict(status=report['status'], report=str(path), sha256=sha(path),
                          supplemental_raw=8, named_skill_clip_bindings=0)))


if __name__ == '__main__':
    main()
