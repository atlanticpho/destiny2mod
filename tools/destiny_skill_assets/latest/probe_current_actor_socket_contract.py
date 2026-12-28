"""Record the current actor socket type/getter contract; no camera/skill execution.

This deliberately stops before attributing a socket query to first-person
gameplay. It does not import the weapon exporter's old D5D4F6 convention.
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

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT / 'build/weapon-tools/python')),
               str(_project_path(ROOT / 'tools/weapon_pipeline'))]
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from source_named_fields import decode_interface_accessor
from trace_player import array, resource


PINS = {
    '80C304B0': '0e024b9be3a40209f4842f550ac419f4b6b246b8d1794e38f7cbcd3ec63b20e1',
    '80C3ACBF': 'a99e9cdd5e9009e3b27440bb16006117a9dc2ed63a0ee7f1342317650dc6e0a9',
    '80C3A7E9': '52826ab80b9a32d02259a861caa3fa95af3edf3294f57857d943bc31c895104e',
    '80C3A7EA': '6932ee494be46f0fc4ca2395f51358174b92675b636dcb49d5a173d87ade9104',
    '80C3A7EB': '66748ec2ca9c1f41519ffa267949d725c549db1e857e92e1e312c430dab1acbc',
    '80C3ABDE': '42d7fb1cccf93d1141fb5ecbd1e64bb4320656d25a1b280d9824cff8373a8afc',
}


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    a = p.parse_args()
    if a.out.exists():
        raise ValueError('Use a fresh output directory; existing evidence is preserved')
    raw = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010/raw')
    data = {}
    for tag, expected in PINS.items():
        b = (raw / (tag + '.bin')).read_bytes()
        if hashlib.sha256(b).hexdigest() != expected:
            raise ValueError('Current source SHA mismatch: ' + tag)
        data[tag] = b
    n = CurrentNativeIndex()
    registry = registrations(n, 0xEB9A8C, 0xEBAC66)
    component = next(r for r in registry if int(r['descriptor'], 16) == 0x1432D40F0)
    embedded = next(r for r in registry if int(r['descriptor'], 16) == 0x1432D3A50)
    if int(component['methods'][0]['callback'], 16) != BASE + 0xCE9560:
        raise ValueError('Current component getter changed')
    if n.image[0xCE9560:0xCE9565] != bytes.fromhex('488d4130c3'):
        raise ValueError('Current getter is not lea rax,[rcx+30]; ret')
    for ordinal, fn in {1: 0xB9DC90, 4: 0xB9D6F0, 5: 0xB9DD60}.items():
        if int(embedded['methods'][ordinal]['callback'], 16) != BASE + fn:
            raise ValueError('Current embedded socket method changed')
    actor = data['80C304B0']
    owned = {struct.unpack_from('<I', actor, at)[0] for at in array(actor, 8, 12)}
    if not {0x80C3ACBF, 0x80C3ABDE} <= owned:
        raise ValueError('Actor does not own both components')
    properties = array(actor, 0x50, 40)
    selected = []
    for ordinal, at in enumerate(properties):
        values = struct.unpack_from('<10I', actor, at)
        if values[4] != 0x80C3ACBF:
            continue
        tag = f'{values[8]:08X}'
        selected.append(dict(ordinal=ordinal, offset=at, raw_u32=list(values),
                             accessor=tag, decoded=decode_interface_accessor(data[tag])))
    if [(r['ordinal'], r['accessor']) for r in selected] != [
            (85, '80C3A7EB'), (333, '80C3A7EA'), (385, '80C3A7E9')]:
        raise ValueError('Actor socket accessors changed')
    socket = data['80C3ACBF']
    instance, definition = resource(socket, 16), resource(socket, 24)
    if instance != (0x8080819C, 192) or definition != (0x8080819D, 424):
        raise ValueError('Current socket type pair changed')
    rows = array(socket, definition[1] + 0xB8, 48)
    named = [at for at in rows if struct.unpack_from('<I', socket, at + 40)[0] == 0x973771A3]
    if named != [2176] or len(rows) != 43:
        raise ValueError('Named socket source changed')
    values = struct.unpack_from('<8f4I', socket, named[0])
    skeleton = data['80C3ABDE']
    bones = array(skeleton, resource(skeleton, 24)[1] + 0x90, 16)
    parent = struct.unpack_from('<Iiii', skeleton, bones[values[9]])
    a.out.mkdir(parents=True)
    asm = a.out / 'asm'
    asm.mkdir()
    functions = (0xB9DC90, 0xB9D910, 0xB9D6F0, 0xB9DD60,
                 0xB9DF90, 0xB9C510, 0xB9CD60, 0x1646680)
    for fn in functions:
        n.dump(fn, asm / f'{fn:08X}.asm')
    (asm / '00CE9560.asm').write_text(
        '140CE9560: lea rax, [rcx + 0x30]\n140CE9564: ret\n', encoding='utf8')
    report = dict(
        scope='Current actor-owned socket ABI and source fields only; no original camera execution',
        current_image=dict(path=str(n.path), sha256=n.sha256),
        tool_sha256=hashlib.sha256(_project_path(Path(__file__)).read_bytes()).hexdigest(),
        source_sha256=PINS, actor='80C304B0', component='80C3ACBF', skeleton='80C3ABDE',
        property_table=dict(head=properties[0] - 16, count=len(properties), rows=selected),
        component_instance=dict(schema='8080819C', offset=instance[1], registry=component),
        embedded_socket=dict(schema='80808202', getter='CE9560 returns this+30', registry=embedded),
        named_row=dict(offset=named[0], rotation_xyzw=list(values[:4]),
                       translation_xyz=list(values[4:7]), scale=values[7],
                       raw_field20=values[8], parent_index_field24=values[9],
                       parent_hash=f'{parent[0]:08X}', name_hash=f'{values[10]:08X}',
                       exact_fnv_preimage='fp_camera', source_literal_string_verified=False),
        current_query_contract=dict(
            initializer='B9DC90 resolves source record into instance+80/+88; it is not the camera reader',
            registered_methods='8202 ordinals 4/5 -> B9D6F0/B9DD60; pass query option 0/1',
            chain='B9DF90 -> B9C510 -> B9CD60 -> 1646680',
            result='B9CD60 result+20 stores selected row pointer; result+0/+10 receive composed transform',
            parent_read='1646680 reads selected row+24, dispatches to 6D1F40 or F427A0 using option bit 0x10',
            composition='1646680 composes selected row rotation and translation/scale with helper result',
            option_semantics='0/1 and bit0x10 are preserved as raw source flags; FP/TP/world meaning unverified'),
        confirmed=dict(actor_component_and_skeleton_ownership=True,
                       current_component_to_embedded_socket_getter=True,
                       current_generic_socket_query_static_dataflow=True),
        unresolved=dict(actual_fp_camera_consumer_verified=False,
                        selected_row_local_vs_computed_result_for_game_camera_verified=False,
                        runtime_bone_provider_and_flags_verified=False,
                        skill_camera_binding_verified=False, fp_retarget_verified=False,
                        tp_retarget_verified=False, mod_integrated=False, in_game_verified=False),
        boundary='Current owned socket source and generic query do not validate old D5D4F6 camera convention',
    )
    path = a.out / 'current_actor_socket_contract.json'
    path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf8')
    print(json.dumps(dict(path=str(path), sha256=hashlib.sha256(path.read_bytes()).hexdigest(),
                          current_generic_socket_bridge=True, skill_camera_binding_verified=False)))


if __name__ == '__main__':
    main()
