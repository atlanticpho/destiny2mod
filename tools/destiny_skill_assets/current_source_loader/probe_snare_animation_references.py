"""Read the current named Snare source's conditional animation references.

This is source graph inspection only. It does not execute a resource cache,
native method, clip, game or legacy decoder, and does not assign a view or a
gameplay meaning to an event marker. Existing outputs are refused.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
import sys

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
for directory in ('build/weapon-tools/python', 'tools/weapon_pipeline',
                  'tools/destiny_skill_assets/latest'):
    sys.path.insert(0, str(_project_path(ROOT / directory)))
from divinity_current_native_index import CurrentNativeIndex, BASE
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_player import array, pointer, resource
from trace_action_graph import typed

EV = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010')
PINS = {
    'build/current-snare-bomb-source-20261011/run1/snare_bomb_source_contract.json':
        '7b7830af3b467fa942e16888057206c255a26f7aaae6e39d75cbe433e2c3c46e',
    'build/current-snare-source-initializer-20261011/run2/snare_source_initializer_probe.json':
        '3e0a0c1fc0abe17bc2c49e962f1df446dab98d53a3c0d325c9d7504352a6244f',
    'build/current-snare-bomb-source-20261011/raw/80C33B64.bin':
        '794ca27fb608b83df621c7983fa94a2dc6b94871203e418522cdcbcb2c090d4c',
    'build/current-snare-bomb-source-20261011/raw/80C30F9F.bin':
        'df87882c3727b1186b1d019ba29eaca0e0b2a76c644b51512fe68b075725389f',
    'art/abilities/d2_skills_245048_20261010/raw/80C2FF9C.bin':
        '671bddcea89011adbcf2052f14391bc371847f495ad867535a46f62d2e484651',
    'art/abilities/d2_skills_245048_20261010/raw/80C2FF98.bin':
        '4fc64c6bc3401d2f64e639010c2d2ca0d8b2e7835e41c5095cc325f02fe0ae45',
    'art/abilities/d2_skills_245048_20261010/raw/80A8A80A.bin':
        'ac03900fe302ecb6cdaf09374b08adf8cba466b7176cde1ebef3fb142481bcee',
    'art/abilities/d2_skills_245048_20261010/raw/80A8A8D8.bin':
        'd195b37f48cb8aece2b47b4794fc06d149161a864244dc9d46922ea43569a05a',
    'art/abilities/d2_skills_245048_20261010/source_lock_extended.json':
        'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
    'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin':
        '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
}


def sha(path):
    h = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b''):
            h.update(chunk)
    return h.hexdigest()


def need(condition, reason):
    if not condition:
        raise ValueError(reason)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    need(not args.out.exists(), 'Refuse existing output directory')
    inputs = {}

    def dep(path, expected=None):
        path = _project_path(Path(path)).resolve()
        digest = sha(path)
        need(expected is None or digest == expected, 'Input SHA differs: ' + str(path))
        inputs[str(path)] = dict(bytes=path.stat().st_size, sha256=digest)
        return path

    for rel, expected in PINS.items():
        dep(_project_path(ROOT / rel), expected)
    source = json.loads((_project_path(ROOT / next(iter(PINS)))).read_text('utf-8-sig'))
    lock = json.loads((EV / 'source_lock_extended.json').read_text('utf-8-sig'))
    need(lock['exe_version'] == '245048.26.10.05.2202.v500_live.main', 'Wrong version')
    dep(_project_path(Path(lock['game_path'])) / 'destiny2.exe', lock['exe_sha256'])
    main_raw = (_project_path(ROOT / 'build/current-snare-bomb-source-20261011/raw/80C33B64.bin')).read_bytes()
    modifier = (_project_path(ROOT / 'build/current-snare-bomb-source-20261011/raw/80C30F9F.bin')).read_bytes()
    native = CurrentNativeIndex(_project_path(ROOT / 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'),
                               expected_sha=PINS['build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'])
    index = CurrentSchemaIndex(native)
    schemas = {}
    for tag in ('80803653', '80809B9A', '80809B9B', '8080365C', '8080367D',
                '8080381D', '80803685', '80803686', '80808630', '8080862F'):
        row = index.schema(tag)
        schemas[tag] = dict(row, declaration=declared_fields(index, row))
    fields3653 = {x['byte_offset']: x['type_handle']
                  for x in schemas['80803653']['declaration']['fields']}
    need(fields3653 == {0x30: '80809B9A', 0x38: '80809B9A',
                       0x48: '80809080', 0x78: '80809080'}, '3653 declaration differs')
    null_refs = []
    for label, data, offset in (('modifier_row24', modifier, 10432),
                                ('modifier_row25', modifier, 11072),
                                ('main_default', main_raw, 21600)):
        need(struct.unpack_from('<I', data, offset-4)[0] == 0x80803653, '3653 actual prefix differs')
        values = [data[offset+d:offset+d+8].hex() for d in (0x30, 0x38)]
        need(values == ['0000000000000000'] * 2, '3653 wrapper field is not zero')
        null_refs.append(dict(source=label, value_offset=offset,
                              field_offsets=[0x30, 0x38], raw8_hex=values,
                              interpretation='zero serialized wrapper values; no reference target supplied'))
    need(resource(main_raw, 24) == (0x808034B2, 12528), 'Main definition changed')
    config = 12528 + 0x8F0
    need(config == 14816 and resource(main_raw, config+0x20) == (0x8080365C, 21344),
         '381D source365C pointer differs')
    need(resource(main_raw, config+0x28) == (0x80803653, 21600), '381D source3653 pointer differs')
    pair = struct.unpack_from('<II', main_raw, 21344+0x30)
    need(pair == (0xA561CF51, 0x811C9DC5), '365C default key pair differs')
    rows = typed(modifier, 6392+0xA8, 56, 0x8080386B)
    need(len(rows) == 47 and rows[22] == 7920, 'Modifier source table differs')
    row22 = rows[22]
    need(struct.unpack_from('<I', modifier, row22+16)[0] == 0xAF27EE11, 'Exact item key differs')
    need(resource(modifier, row22+48) == (0x8080367D, 10272), '367D source pointer differs')
    need(struct.unpack_from('<II', modifier, 10272+0x10) == (0xFC3FDB00,)*2, '367D key pair differs')

    # Static typed guards are matched through immutable identities, not by
    # writing compiler source IDs into cold runtime descriptor first words.
    requested = {
        0x180A4D5: 'mov rcx, qword ptr [rip + 0x1274c1c]',
        0x180A4DC: 'mov eax, dword ptr [rsp + rdx + 4]',
        0x180A4E0: 'cmp eax, dword ptr [rcx]',
        0x180A4E4: 'mov eax, dword ptr [rsp + rdx + 0x38]',
        0x180A4E8: 'mov dword ptr [r11], eax',
        0x180A4EB: 'mov eax, dword ptr [rsp + rdx + 0x3c]',
        0x180A4EF: 'mov dword ptr [r11 + 4], eax',
        0x180A4F3: 'mov eax, dword ptr [rsp + rdx + 0xa4]',
        0x180A52E: 'cmp dword ptr [r11 + 4], 0x811c9dc5',
        0x180A538: 'mov eax, dword ptr [r11]',
        0x180A53B: 'mov dword ptr [r11 + 4], eax',
        0x18837A9: 'mov rax, qword ptr [rip + 0x11fb808]',
        0x18837B0: 'cmp r8d, dword ptr [rax]',
        0x18837B5: 'mov eax, dword ptr [r11 + 0x10]',
        0x18837B9: 'mov dword ptr [rbx], eax',
        0x18837BB: 'mov eax, dword ptr [r11 + 0x14]',
        0x18837BF: 'mov dword ptr [rbx + 4], eax',
    }
    instructions = []
    for at, expected in requested.items():
        entry = native.entry(at)
        need(entry is not None, 'Instruction has no owned function')
        owner = native.owners[entry[0]]
        decoded = {i.address-BASE: i for a,z,_ in native.groups[owner]
                   for i in native.md.disasm(native.image[a:z], BASE+a)}
        ins = decoded[at]
        need(ins.mnemonic+' '+ins.op_str == expected, f'Original instruction differs {at:X}')
        instructions.append(dict(rva=f'{at:08X}', owner_rva=f'{owner:08X}',
                                 instruction=expected, raw_hex=ins.bytes.hex()))
    guards = []
    for g, tag in ((0x2A7F0F8, '8080365C'), (0x2A7EFB8, '8080367D')):
        descriptor = struct.unpack_from('<Q', native.image, g)[0]
        need(descriptor in {int(x['descriptor'], 16) for x in schemas[tag]['native_identities']},
             'Typed guard immutable descriptor differs')
        guards.append(dict(global_rva=f'{g:08X}', source_schema=tag,
                           descriptor_va=f'{descriptor:016X}',
                           cold_first_word_raw_hex=native.image[descriptor-BASE:descriptor-BASE+4].hex()))

    lookup = (EV / 'raw/80C2FF9C.bin').read_bytes()
    bank = (EV / 'raw/80C2FF98.bin').read_bytes()
    dbpath = dep(EV / 'package_index.sqlite3')
    db = sqlite3.connect(f'file:{dbpath.as_posix()}?mode=ro', uri=True)
    links = []
    for key, expected in ((0xA561CF51, (5016,88,9120,103112,103152,692,610,'80A8A80A')),
                           (0xFC3FDB00, (7552,126,9728,113616,113664,922,828,'80A8A8D8'))):
        names = [o for o in typed(lookup,8,8,0x808025DB) if struct.unpack_from('<I',lookup,o)[0] == key]
        need(len(names) == 1, 'Lookup name/index is not unique')
        label = names[0]
        di = struct.unpack_from('<I',lookup,label+4)[0]
        definition = typed(lookup,24,16,0x808025DC)[di]
        need(struct.unpack_from('<I',lookup,definition)[0] == 1, 'Lookup requires a conditional selector')
        payload = pointer(lookup,definition+8)
        need(struct.unpack_from('<I',lookup,payload-4)[0] == 0x808025E1, 'Lookup payload type differs')
        choices = typed(lookup,payload,8,0x808025E6)
        need(len(choices) == 1, 'Lookup is not an authored single choice')
        choice = choices[0]
        bi,weight = struct.unpack_from('<If',lookup,choice)
        bo = typed(bank,88,48,0x80808BDE)[bi]
        hi = struct.unpack_from('<I',bank,bo+40)[0]
        ho = typed(bank,8,16,0x80808BDF)[hi]
        need(bank[bo+24:bo+40] == bank[ho:ho+16], 'Descriptor/handle mismatch')
        h64 = struct.unpack_from('<Q',bank,bo+32)[0]
        targets = db.execute('select hash32,class,package,record_offset from hash64 where hash64=?',
                             (f'{h64:016X}',)).fetchall()
        need(len(targets) == 1 and targets[0][1] == 0x80808BE0, 'Hash64 clip target ambiguous')
        target,tag,pkg,record = targets[0]
        need((label,di,definition,payload,choice,bi,hi,f'{target:08X}') == expected, 'Lookup chain changed')
        package = _project_path(Path(pkg))
        package_lock = [x for x in lock['package_files'] if _project_path(Path(x['path'])) == package]
        need(len(package_lock) == 1 and package.stat().st_size == package_lock[0]['bytes'], 'Package lock differs')
        with package.open('rb') as f:
            header = f.read(0x130)
            need(hashlib.sha256(header).hexdigest() == package_lock[0]['header_sha256'], 'Package header differs')
            count,table = struct.unpack_from('<II',header,0xB8)
            f.seek(table); head = f.read(0x60)
            start = table+16+struct.unpack_from('<q',head,16)[0]+16
            need(start <= record and record+16 <= start+count*16 and (record-start)%16 == 0,
                 'Hash64 physical record outside table')
            f.seek(record); physical = f.read(16)
        need(struct.unpack('<QII',physical) == (h64,target,tag), 'Hash64 physical record differs')
        clip_path = dep(EV / f'raw/{target:08X}.bin', PINS[_project_path(f'art/abilities/d2_skills_245048_20261010/raw/{target:08X}.bin')])
        clip = clip_path.read_bytes()
        need(struct.unpack_from('<Q',clip)[0] == len(clip), 'Clip size prefix differs')
        frames,nodes,span,mode = struct.unpack_from('<4H',clip,0x140)
        events = []
        for ordinal, ptr in enumerate(typed(clip,0x160,8,0x80808C08)):
            value = pointer(clip,ptr)
            etype = struct.unpack_from('<I',clip,value-4)[0]
            size = {0x80808C13:56,0x80808C1A:6}.get(etype)
            need(size is not None and value+size <= len(clip), 'Unadmitted event type/extent')
            frame,category = struct.unpack_from('<hH',clip,value)
            event = dict(ordinal=ordinal,pointer_offset=ptr,value_offset=value,
                         source_type=f'{etype:08X}',raw_class_and_value_hex=clip[value-4:value+size].hex(),
                         source_frame_index_i16=frame,raw_category_u16=category)
            if etype == 0x80808C1A:
                event['raw_marker_u16'] = struct.unpack_from('<H',clip,value+4)[0]
            events.append(event)
        links.append(dict(source_key=f'{key:08X}',label_offset=label,definition_index=di,
                          definition_offset=definition,definition_raw16_hex=lookup[definition:definition+16].hex(),
                          kind_raw=1,payload_type='808025E1',payload_offset=payload,choice_offset=choice,
                          choice_raw8_hex=lookup[choice:choice+8].hex(),descriptor_index=bi,descriptor_offset=bo,
                          descriptor_raw48_hex=bank[bo:bo+48].hex(),handle_index=hi,handle_offset=ho,
                          handle_raw16_hex=bank[ho:ho+16].hex(),hash64=f'{h64:016X}',clip_hash=f'{target:08X}',
                          hash64_physical_record=dict(package=str(package),offset=record,raw16_hex=physical.hex(),
                              package_size=package.stat().st_size,header_sha256=hashlib.sha256(header).hexdigest(),
                              scope='index record verified; physical payload blocks not re-extracted by this tool'),
                          source_clip_header=dict(frames_raw=frames,model_nodes_raw=nodes,channel_span_raw=span,
                              mode_raw=mode,mode_semantics_verified=False),events=events))
    db.close()
    args.out.mkdir(parents=True)
    functions = []
    for at in (0x180A360,0x18836A0):
        asm = args.out / 'asm' / f'{at:08X}.asm'
        parts = native.dump(at,asm)
        functions.append(dict(entry_rva=f'{at:08X}',path=str(asm.resolve()),sha256=sha(asm),
                              original_parts=[dict(start_rva=f'{a:08X}',end_rva=f'{z:08X}',unwind_rva=f'{u:08X}',
                                   sha256=hashlib.sha256(native.image[a:z]).hexdigest()) for a,z,u in parts]))
    for module in ('divinity_current_native_index','current_native_schema_index',
                   'probe_current_native_schemas','trace_player','trace_action_graph'):
        dep(sys.modules[module].__file__)
    dep(__file__)
    report = dict(status='named_source_conditional_animation_and_raw_event_references_verified',
        evidence_inputs=inputs,source_version=lock['exe_version'],
        named_source_scope=dict(inventory_hash=1139822081,native_item='80DE108E',wrapper='80C30FA1',
            reused_source_contract=str(_project_path(ROOT/next(iter(PINS))))),native_schemas=schemas,
        remaining_3653_fields=null_refs,
        default_configuration=dict(main='80C33B64',definition_type='808034B2',definition_offset=12528,
            field381D_offset=config,pointer20_raw8_hex=main_raw[config+0x20:config+0x28].hex(),
            source365C_offset=21344,source365C_raw160_hex=main_raw[21344:21504].hex(),
            raw_key30='A561CF51',raw_key34='811C9DC5',raw_field9C_hex=main_raw[21500:21504].hex(),
            conditional_original_180A360_result_key_pair=['A561CF51','A561CF51'],
            typed_field38='declared inline80808630; actual embedded header+4=8080862F; no pointer parsing',
            unknown_field9C_semantics=True),
        exact_item_modifier=dict(resource='80C30F9F',ordinal=22,key='AF27EE11',row_offset=row22,
            row_raw56_hex=modifier[row22:row22+56].hex(),payload_type='8080367D',payload_offset=10272,
            payload_raw32_hex=modifier[10272:10304].hex(),key_pair=['FC3FDB00','FC3FDB00']),
        typed_guards=guards,original_instruction_windows=instructions,original_owned_functions=functions,
        conditional_source_lookup_links=links,
        boundaries=dict(native_execution=False,source_or_image_modified=False,source_classIDs_assigned=False,
            resource_cache_constructed=False,original_type_guard_success_executed=False,
            actual_modifier_application_verified=False,actual_lookup_publication_verified=False,
            actual_clip_selected_verified=False,skill_complete_static_action_binding_verified=False,
            first_person_or_third_person_verified=False,source_clock_units_verified=False,
            source_marker1_is_gameplay_release_verified=False,clip_decoded_or_retargeted=False,
            new_package_payload_extraction=False,MOD_modified=False),
        next_missing_edge='Actual main/default or exact item modifier action-key output publication into the actor lookup request remains unproved. Raw marker1 at source frame5/8 is not bound to projectile creation, release or a view.')
    path = args.out / 'snare_animation_references_contract.json'
    path.write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(status='PASS',report=str(path.resolve()),sha256=sha(path),
        conditional_key_clip_links=len(links),source_events=sum(len(x['events']) for x in links),
        native_execution=False,actual_skill_release_verified=False)))


if __name__ == '__main__':
    main()
