"""Record the authenticated CUI bloom/FOV producer without executing native code."""
import argparse
import struct
from pathlib import Path

from divinity_current_native_index import CurrentNativeIndex, BASE
from source_motion import read, sha, write


def inspect(image, image_sha, cui):
    native = CurrentNativeIndex(image, image_sha)
    layout = read(cui)
    wires = []
    for name, target, source in [('C29096C3', 0x407, 645), ('4EC47F43', 0x40b, 646)]:
        names = [row for row in layout['assignments'] if row['node'] == 111
                 and row['port'] == target-1 and row['value'].get('hash') == name]
        links = [row for row in layout['connections'] if row['target']['node'] == 111
                 and row['target']['port'] == target]
        if len(names) != 1 or len(links) != 1 or links[0]['source'] != dict(
                node=110, raw_node=110, path=[0x805], port=source):
            raise ValueError('Changed original CUI input wire '+name)
        wires.append(dict(name_hash=name, declaration=names[0], connection=links[0],
                          native_property_index=source-512))
    exact = []
    for rva, expected in {
        0x7e57eb: 'movss xmm6, dword ptr [rax + 0xd4]',
        0x7e580b: 'call 0x140233230',
        0x7e582f: 'divss xmm0, xmm7',
        0x7e584d: 'movss dword ptr [rsi + 0xaf0], xmm6',
        0x7e5855: 'movss dword ptr [rsi + 0xae8], xmm0',
        0xe07986: 'mov r8d, 0xbc30',
        0xe0798c: 'lea rcx, [r14 + 0xd0]',
        0xe07993: 'mov rdx, rsi',
    }.items():
        ins = next(native.md.disasm(native.image[rva:rva+16], BASE+rva))
        actual = ins.mnemonic+' '+ins.op_str
        if actual != expected:
            raise ValueError(f'Changed original producer {rva:X}: {actual}')
        exact.append(dict(rva=f'{rva:08X}', bytes=ins.bytes.hex(), instruction=actual))
    # The CUI property bridge has 64-byte rows, after its inherited 512 ports.
    for index, getter in [(133, 0xe12940), (134, 0xe18900)]:
        actual = struct.unpack_from('<Q', native.image, 0x29ce450+index*64+40)[0]
        if actual != BASE+getter:
            raise ValueError('Changed original thud property getter')
    calls = []
    for rva in [0x7e57fe, 0x7e5810]:
        ins = next(native.md.disasm(native.image[rva:rva+16], BASE+rva))
        if ins.mnemonic != 'call' or ins.operands[0].imm != BASE+0x1aaff34:
            raise ValueError('Changed original projection tangent call')
        calls.append(dict(rva=f'{rva:08X}', bytes=ins.bytes.hex()))
    jump = next(native.md.disasm(native.image[0x1aaff34:0x1aaff44], BASE+0x1aaff34))
    target = jump.address+jump.size+jump.operands[0].mem.disp-BASE
    pe = struct.unpack_from('<I', native.image, 0x3c)[0]
    at, size = struct.unpack_from('<II', native.image, pe+24+112+8)
    imports = []
    for descriptor in range(at, at+size, 20):
        ilt, stamp, chain, name, iat = struct.unpack_from('<5I', native.image, descriptor)
        if not any((ilt, stamp, chain, name, iat)):
            break
        if target < iat or (target-iat) % 8 or target >= iat+8000:
            continue
        for ordinal in range((target-iat)//8+1):
            pointer = struct.unpack_from('<Q', native.image, ilt+ordinal*8)[0]
            if not pointer:
                break
            if ordinal != (target-iat)//8:
                continue
            if pointer >> 63:
                raise ValueError('Unexpected ordinal-only tangent import')
            imports.append(dict(dll=native.image[name:name+150].split(b'\0')[0].decode(),
                name=native.image[pointer+2:pointer+80].split(b'\0')[0].decode(),
                iat=f'{target:08X}'))
    if len(imports) != 1 or imports[0]['name'] != 'tanf':
        raise ValueError('Native projection import was not tanf')
    constants = {}
    for rva in [0x7e57f6, 0x7e5822, 0x7e5835, 0x7e583d]:
        ins = next(native.md.disasm(native.image[rva:rva+16], BASE+rva))
        address = ins.address+ins.size+ins.operands[-1].mem.disp-BASE
        constants[f'{rva:08X}'] = dict(address=f'{address:08X}',
            bits=f'{struct.unpack_from("<I", native.image, address)[0]:08X}',
            float32=struct.unpack_from('<f', native.image, address)[0])
    return dict(source_image_sha256=native.sha256, cui_sha256=sha(Path(cui).read_bytes()),
        source_layout_sha256=layout['source_sha256'], wires=wires,
        exact_instructions=exact, tangent_calls=calls, original_import=imports[0],
        constants=constants,
        bindings=dict(reticle_bloom=dict(hash='C29096C3', hud_state_offset='0xAE8',
            thud_component_offset='0xBB8', property_index=133, getter='00E12940',
            formula='float32(0.5 * (abs(tanf(camera_fov_radians*0.5))>=0.0001 ? tanf(projectile_error_angle_radians)/tanf(camera_fov_radians*0.5) : 1))'),
            reticle_fov=dict(hash='4EC47F43', hud_state_offset='0xAF0',
            thud_component_offset='0xBC0', property_index=134, getter='00E18900',
            unit='current rendered world camera FOV in radians, not configured FOV ratio')),
        accuracy_accumulator_live_conditions_still_unbound=True,
        source_only=True, runtime_installed=False, game_started=False,
        native_execution_performed=False)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--image', type=Path, required=True)
    parser.add_argument('--image-sha256', required=True)
    parser.add_argument('--cui', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    write(args.output, inspect(args.image, args.image_sha256, args.cui))
    print('Original HUD projection input provenance recorded; runtime installed False')
