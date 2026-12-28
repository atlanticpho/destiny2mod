"""Run an explicitly current source schema overlay through installed Tiger.

No game executable code, old pose backend, host native DLL, materialized game
object or invented runtime handle is used. This tests source decoding only.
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
import subprocess
import sys

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[3]
HERE = _project_path(Path(__file__)).resolve().parent
for folder in ('build/weapon-tools/python', 'tools/weapon_pipeline',
               'tools/destiny_skill_assets/latest'):
    sys.path.insert(0, str(_project_path(PROJECT / folder)))
from divinity_current_native_index import CurrentNativeIndex
from current_native_schema_index import CurrentSchemaIndex, ROOT, ROOT_SIZE
from probe_current_native_schemas import declared_fields

IMAGE_SHA = '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
PINS = {
    'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin': IMAGE_SHA,
    'build/current-snare-bomb-source-20261011/run1/snare_bomb_source_contract.json': '7b7830af3b467fa942e16888057206c255a26f7aaae6e39d75cbe433e2c3c46e',
    'build/current-snare-bomb-source-20261011/raw/80C30F9F.bin': 'df87882c3727b1186b1d019ba29eaca0e0b2a76c644b51512fe68b075725389f',
    'art/abilities/d2_skills_245048_20261010/source_lock_extended.json': 'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
}
DECLARATIONS = {
    '80803685': (64, '8080368A', {56:'80803686'}),
    '80803686': (8, '80800012', {}),
    '80803653': (176, '80803690', {48:'80809B9A', 56:'80809B9A', 72:'80809080', 120:'80809080'}),
    '80809080': (48, 'FFFFFFFF', {0:'808095CB'}),
    '808095CB': (48, '80806E18', {}),
    '80806E18': (32, 'FFFFFFFF', {0:'80809F1F', 16:'80809F04'}),
    '80809F1F': (16, 'FFFFFFFF', {}),
    '80809F04': (16, 'FFFFFFFF', {}),
    '80809B9A': (8, 'FFFFFFFF', {0:'80809B9B'}),
    '80809B9B': (8, '80800012', {}),
}


def sha(path):
    return hashlib.file_digest(_project_path(Path(path)).open('rb'), 'sha256').hexdigest()


def read(path):
    return json.loads(_project_path(Path(path)).read_text('utf-8-sig'))


def need(condition, message):
    if not condition:
        raise ValueError(message)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', required=True, type=Path)
    args = parser.parse_args()
    out = args.out.resolve()
    need(not out.exists(), 'Refusing an existing output directory')
    for path, expected in PINS.items():
        need(sha(_project_path(PROJECT/path)) == expected, 'Frozen input differs: '+path)
    source_contract = read(_project_path(PROJECT/'build/current-snare-bomb-source-20261011/run1/snare_bomb_source_contract.json'))
    lock = read(_project_path(PROJECT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json'))
    need(lock['exe_version'] == '245048.26.10.05.2202.v500_live.main', 'Actual current version differs')
    need(sha(_project_path(Path(lock['game_path']))/'destiny2.exe') == lock['exe_sha256'], 'Installed executable differs')
    native = CurrentNativeIndex(_project_path(PROJECT/'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'), expected_sha=IMAGE_SHA)
    index = CurrentSchemaIndex(native)
    schemas = {}
    for tag, (size, base, fields) in DECLARATIONS.items():
        row = index.schema(tag)
        decl = declared_fields(index, row)
        need(row['declared_value_size'] == size and row['header_type'] == base, 'Current schema/base differs: '+tag)
        need({f['byte_offset']:f['type_handle'] for f in decl['fields']} == fields, 'Current declared fields differ: '+tag)
        at = int(row['metadata_rva'],16)
        raw = native.image[at:at+row['metadata_size']]
        rel = struct.unpack_from('<q', native.image, at+0x38)[0]
        storage = at+0x38+rel
        count = struct.unpack_from('<Q',native.image,storage)[0] if rel else 0
        need(not rel or ROOT <= storage < storage+8+count*8 <= ROOT+ROOT_SIZE, 'Storage metadata bounds differ')
        schemas[tag] = dict(row, declaration=decl, metadata_raw_hex=raw.hex(),
            storage_rva=hex(storage) if rel else None,
            storage_raw_hex=native.image[storage:storage+8+count*8].hex() if rel else None)
        if tag in source_contract['native_schemas']:
            need(row['metadata_sha256'] == source_contract['native_schemas'][tag]['metadata_sha256'], 'Current declaration drift from original source receipt')
    need(schemas['80803686']['storage_raw_hex'] == '01000000000000000000000003000000', '3686 relative pointer storage differs')
    need(schemas['80809080']['storage_raw_hex'] == '020000000000000008000000030000001800000003000000', 'Expression relative pointer storage differs')
    data = (_project_path(PROJECT/'build/current-snare-bomb-source-20261011/raw/80C30F9F.bin')).read_bytes()
    preflight = []
    for source in source_contract['direct_typed3685_configurations']:
        modifier = source['source_offset']
        behavior = source['behavior_offset']
        need(data[modifier:modifier+64].hex() == source['raw64_hex'], 'Typed modifier source differs')
        need(modifier+0x38+struct.unpack_from('<q',data,modifier+0x38)[0] == behavior, 'Typed behavior relative pointer differs')
        need(struct.unpack_from('<I',data,behavior-4)[0] == 0x80803653, 'Actual behavior class prefix differs')
        for expression in source['expressions']:
            e = behavior+expression['field_offset']
            for name, field, elem, width in (('bytecode',0,0x80800009,1),('constants',16,0x80800090,16)):
                count, reserved, rel = struct.unpack_from('<IIq',data,e+field)
                array_header = e+field+8+rel
                start = array_header+16
                need(reserved == 0 and 0 < count <= 4096 and start+count*width <= len(data), 'Actual source array bounds invalid')
                need(struct.unpack_from('<I',data,array_header-4)[0] == 0x80809FB8, 'Actual array container class differs')
                need(struct.unpack_from('<QII',data,array_header) == (count,elem,0), 'Actual array count/element type differs')
                preflight.append(dict(modifier_offset=modifier, expression_offset=e,
                    array=name, source_field_offset=e+field, array_header_offset=array_header,
                    element_type=f'{elem:08X}', count=count, stride=width,
                    data_offset=start, header_raw20_hex=data[array_header-4:start].hex(),
                    data_sha256=hashlib.sha256(data[start:start+count*width]).hexdigest()))
    tools = [_project_path(Path(__file__)), HERE/'CurrentSkillStructures.cs', HERE/'test_current_skill_deserializer.ps1']
    dependencies = [_project_path(PROJECT/p) for p in ('tools/weapon_pipeline/divinity_current_native_index.py',
        'tools/weapon_pipeline/current_native_schema_index.py', 'tools/destiny_skill_assets/latest/probe_current_native_schemas.py')]
    toolpins = {str(p):sha(p) for p in tools+dependencies}
    pwsh = _project_path(Path('C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/native/powershell/pwsh.exe'))
    command = [str(pwsh), '-NoProfile', '-File', str(HERE/'test_current_skill_deserializer.ps1'), '-OutDir', str(out)]
    run = subprocess.run(command, cwd=HERE, capture_output=True, text=True, encoding='utf-8', errors='replace')
    if not out.exists():
        out.mkdir(parents=True)
    (out/'execution.log').write_text(run.stdout+run.stderr,encoding='utf-8')
    (out/'exit_code.txt').write_text(str(run.returncode)+'\n',encoding='utf-8')
    need(run.returncode == 0, 'Actual managed decoder execution rejected; see execution.log')
    decoded_path = out/'tiger_current_skill_decoded.json'
    decoded = read(decoded_path)
    need(len(decoded['records']) == 2, 'Actual result count differs')
    comparisons = []
    for actual, expected in zip(decoded['records'], source_contract['direct_typed3685_configurations'],strict=True):
        need(actual['modifier_offset'] == expected['source_offset'] and actual['behavior_offset'] == expected['behavior_offset'], 'Resolved source pointer differs')
        need(actual['behavior_class'] == expected['behavior_type'], 'Managed dynamic type differs')
        need(actual['field30_is_null'] and actual['field38_is_null'], 'Original null fields differ')
        for got, want in zip(actual['expressions'],expected['expressions'],strict=True):
            need(got['bytecode_hex'] == want['bytecode_raw_hex'], 'Actual managed bytecode differs from current raw')
            need(got['constants_raw16_hex'] == want['constants_raw16_hex'], 'Actual managed float32 bits differ from current raw')
            need(got['bytecode_data_offset'] == want['bytecode_offsets'][0], 'Managed bytecode address differs')
            need(got['constants_data_offset'] == want['constant_offsets'][0], 'Managed constant address differs')
            need(got['bytecode_count'] == len(want['bytecode_offsets']) and got['constants_count'] == len(want['constant_offsets']), 'Managed array count differs')
            comparisons.append(dict(modifier_offset=actual['modifier_offset'], field=got['field'],
                bytecode_bytes=got['bytecode_count'], constant_vectors=got['constants_count'],
                current_raw_bit_exact=True))
    need(all(sha(p)==v for p,v in toolpins.items()), 'Tool/dependency changed during execution')
    # Research repositories are preserved in the original audit receipt, but
    # source decoding does not depend on clones or a Rust toolchain.
    repos=[]
    report=dict(status='PASS_actual_current_skill_source_managed_decode',
        analysis_tool_sha256=sha(_project_path(Path(__file__))), evidence_inputs=PINS, tools_and_dependencies=toolpins,
        current_version=lock['exe_version'], current_image_sha256=native.sha256,
        current_compiler_schemas=schemas, actual_source_array_preflight=preflight,
        executed_command=command, process_exit=run.returncode, decoded_output_sha256=sha(decoded_path),
        source_comparisons=comparisons, actual_execution=dict(backend=decoded['backend'],
            runtime=decoded['runtime'], method_il_pins=decoded['method_il_pins'],
            loaded_backend_assemblies=decoded['loaded_backend_assemblies']),
        original_backend_type_baseline=decoded['original_backend_type_baseline'],
        additional_primary_source_backends=repos,
        promoted_from=dict(path='build/current-alternative-backends-20261011/run_current_skill_source_loader.py',
            sha256='d587be8d80e6445a0d2e8b9ab95e3ef79ee23d269b52e3f5d005216d8ed5fbd0',
            change='Permanent tool path; decoding no longer requires research Git clones'),
        capabilities=dict(current_source_typed_pointer_decode=True,current_source_arrays_decode=True,
            current_source_loader_overlay_developed=True,expression_vm_evaluation=False,
            skill_release_event_semantics=False,current_animation_graph_evaluation=False,
            animation_control_decode_executed=False,bone_pose_solve_executed=False,
            skill_animation_binding_verified=False,fp_view_verified=False,tp_view_verified=False),
        boundaries=dict(original_game_code_executed=False,old_SK2999_backend_executed=False,
            game_runtime_handles_invented=False,game_cache_or_TLS_filled=False,
            managed_schema_discovery_refreshed=True,source_bytes_changed=False,
            native_DLL_functions_executed=False,MOD_changed=False,user_models_changed=False),
        notes=['This is a new explicitly current source overlay using an existing public generic decoder, not a preexisting complete245048 animation backend.',
            'The ordinary managed Tiger schema dictionary is populated from current annotated C# structs; it is not the Destiny runtime type/resource cache.',
            'The four expressions are retained as exact bytecode and vec4 constants. Their opcode semantics, required dynamic input interface and output units remain unverified.',
            '6E18 declared fields0/10 are decoded in derived95CB. Its final16 bytes and other undeclared inherited fields are not assigned semantics.',
            'The new loader removes lack of an existing current typed source parser as a reason to require a user-supplied tool; it does not close live selection or skill timing.'])
    target=out/'current_skill_source_loader_receipt.json'
    target.write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(status=report['status'],report=str(target),sha256=sha(target),
        source_records=2,expressions=4,bytecode_bytes=sum(x['bytecode_bytes'] for x in comparisons),
        constant_vectors=sum(x['constant_vectors'] for x in comparisons)),indent=2))


if __name__=='__main__':
    main()
