"""Receipt for the current installed PE's bounded offline recovery and type join."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import struct

import numpy as np

from divinity_current_native_index import CurrentNativeIndex, registrations, BASE
from probe_divinity_current_native_image import PE


def sha(data):
    return hashlib.sha256(data).hexdigest()


def main():
    out = _project_path(Path('build/divinity-world-cage-20261008/current-native-review'))
    index = CurrentNativeIndex(); exe = _project_path(Path('E:/SteamLibrary/steamapps/common/Destiny 2/destiny2.exe'))
    disk = exe.read_bytes(); pe = PE(disk)
    if sha(disk) != 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3':
        raise ValueError('Current installed exe changed')
    sections = []
    for section in pe.sections:
        a = section['rva']; b = a+section['size']
        current = np.frombuffer(index.image[a:b], 'u1'); original = np.frombuffer(bytes(pe.image[a:b]), 'u1')
        sections.append(dict(section, bytes_different_from_disk=int(np.count_nonzero(current != original))))
    identity = index.type_identity(0x8080bdb5)
    if len(identity) != 1:
        raise ValueError('BDB5 current compiler identity is not unique')
    row = identity[0]; descriptor = int(row['descriptor'], 16)
    expected_slot = 0x2a90458
    if struct.unpack_from('<Q', index.image, expected_slot)[0] != descriptor:
        raise ValueError('Current descriptor pointer slot changed')
    refs = index.rip_references(expected_slot)
    if len(refs) != 1 or refs[0]['rva'] != '0xfa5152':
        raise ValueError('Current descriptor initializer join changed')
    registry = next(r for r in registrations(index, 0xfa4421, 0xfa6168) if int(r['descriptor'], 16) == descriptor)
    if [r['callback'] for r in registry['methods']] != ['0x140d7df30', '0x1417e7f60', '0x140d7e0c0']:
        raise ValueError('Current BDB5 callbacks differ')
    # Exact current method2 getter: last three admitted instructions read the
    # source definition's +0x90 field and return it. The separate unchanged
    # source/control tests establish its configured damage-resource identity.
    leaf = list(index.md.disasm(index.image[0xd7e0c0:0xd7e119], BASE+0xd7e0c0))
    if [(i.mnemonic, i.op_str) for i in leaf[-3:]] != [
        ('mov', 'edx, dword ptr [rcx + rax + 0x90]'), ('mov', 'dword ptr [r11], edx'), ('ret', '')]:
        raise ValueError('Current BDB5 accessor2 leaf differs')
    proof = json.loads((out/'current-bootstrap-sha512-equivalence.json').read_text())
    bootstrap = json.loads((out/'bootstrap/probe.json').read_text())
    result = dict(status='current_native_metadata_and_BDB5_methods_joined', installed_executable=str(exe),
        file_version='245048.26.10.05.2202.v500_live.main', executable_sha256=sha(disk),
        image_base=hex(BASE), frozen_image=str(index.path), frozen_image_sha256=index.sha256,
        frozen_image_bytes=len(index.image), sections=sections,
        actual_game_process_started=False, actual_game_dll_loaded=False, network_used=False,
        old_native_type_or_getter_abi_imported=False,
        bootstrap_model='Unicorn TLS callback; exact current instructions; synthetic PE VirtualQuery/VirtualProtect; read-only host GetSystemInfo; unknown API/memory/system instructions stop',
        sha512_equivalence_receipt_sha256=sha((out/'current-bootstrap-sha512-equivalence.json').read_bytes()),
        current_sha512_vectors=proof['vector_count'], current_sha512_helper_rva=proof['current_helper_rva'],
        checkpoint_stop=bootstrap['stop'], checkpoint_rip=bootstrap['final_rip'],
        checkpoint_image_sha256=bootstrap['synthetic_image_sha256'],
        complete_bootstrap_or_static_initialization_executed=False,
        remaining_bootstrap='Current protector second .text decryption; checkpoint is resumable, bounded runs paused after native body/type metadata became readable',
        BDB5=dict(identity=row, descriptor_pointer_slot=hex(expected_slot), references=refs, registry=registry,
            source_entity='80CF086E', source_component='80CF086C', source_instance_offset='0xC0',
            source_definition_offset='0x128', source_accessor='80CF0869', source_accessor_selector=2,
            actual_getter='Current method2 D7E0C0 resolves the source definition handle/offset tuple and reads definition+0x90 = raw80CF086C+0x1B8 = configured damage resource80CFD327; three original/control executions prove it is not live cage/state scalar',
            activation='Method0 D7DF30 resolves handles and routes through 29CD60 dynamic interface +0x78; method1 17E7F60 routes through 29CD00 +0x90',
            concrete_dynamic_receiver_or_FX_handle_verified=False,
            critical_volume_semantic_identity_verified=False),
        weapon_dynamic_inputs_bound=False, judgment_dispatch_verified=False,
        correct_original_cage_renderer_installed=False,
        supersedes='The prior disk-PE-only receipt remains historical; current native metadata is now actually readable and joined, but none of the four weapon getter inputs or Judgment FX selection is thereby restored')
    (out/'current-native-recovery-receipt.json').write_text(json.dumps(result, indent=2), encoding='utf8')
    print(result['status'], index.sha256, 'methods', len(registry['methods']))


if __name__ == '__main__':
    main()
