"""Static producer contract for the owned D195 filter's actual depth input.

Reads the frozen image, material metadata and DXBC. Never executes native code,
TFX, particle programs, shaders or Minecraft. This does not admit a test.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import hashlib
import json
import struct
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT / 'build/weapon-tools/python')), str(_project_path(ROOT / 'tools/weapon_pipeline')),
               str(_project_path(ROOT / 'tools/destiny_skill_assets'))]
from divinity_current_native_index import CurrentNativeIndex, BASE
from dxbc_assembly import disassemble


def pin(path):
    path = _project_path(Path(path)).resolve()
    raw = path.read_bytes()
    return {'path': str(path), 'bytes': len(raw), 'sha256': hashlib.sha256(raw).hexdigest()}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    parser.add_argument('--extracted', type=Path, required=True)
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError('A fresh static evidence directory is required')
    args.out.mkdir(parents=True)
    image = CurrentNativeIndex(_project_path(ROOT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
    functions = []
    for rva in (0x96FC90, 0x97F350, 0x972D20, 0xF6B570, 0x18F3F90, 0x18E7510, 0x18E7E70):
        path = args.out / 'native' / f'{rva:08X}.asm'
        image.dump(rva, path)
        functions.append(pin(path))
    exact = []
    for rva, expected in {
        0x96FED0: 'mov r9d, dword ptr [rdi + 0x2a8]',
        0x96FF12: 'call 0x14097f350',
        0x97F3A8: 'mov dword ptr [rbp - 0x5c], r9d',
        0x972F5A: 'lea r9, [rdi + 0x288]',
        0x972F69: 'call 0x140f6b570',
        0x18F4022: 'lea edx, [rbx + 0x48]',
        0x18F4032: 'mov dword ptr [rdi + 0x20], eax',
        0xF6BCFB: 'mov eax, dword ptr [r15 + 0x20]',
        0xF6BD02: 'mov r9d, dword ptr [r15 + 0x1c]',
        0xF6BD11: 'call 0x1418e7510',
        0x18E7674: 'mov edx, 0xe9',
    }.items():
        ins = next(image.md.disasm(image.image[rva:rva + 16], BASE + rva))
        actual = ins.mnemonic + ' ' + ins.op_str
        if actual != expected:
            raise ValueError(f'Pinned producer instruction differs at {rva:X}: {actual}')
        exact.append({'rva': f'{rva:08X}', 'instruction': actual, 'bytes': ins.bytes.hex()})
    logical = []
    for slot in (72, 73):
        row = 0x297AF50 + slot * 32
        descriptor, name = struct.unpack_from('<QQ', image.image, row)
        words = struct.unpack_from('<12I', image.image, descriptor - BASE)
        if words[:3] != (6, 10, 0x1000) or words[-2:] != (34, 34):
            raise ValueError('Original eighth-resolution RG16F descriptor changed')
        logical.append({'slot': slot, 'name': image.image[name-BASE:name-BASE+100].split(b'\0')[0].decode(),
                        'descriptor_rva': f'{descriptor-BASE:08X}', 'words': words})
    scene = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/native_skills/solar_full/source_run6/scene')
    globals_path = scene / 'renderGlobals.json'
    globals_data = json.loads(globals_path.read_text())
    if globals_data['pipelines'][0xE9]['material'] != '80C0D333':
        raise ValueError('The producer pipeline no longer names the retained source material')
    originals = []
    for stage in ('Vertex', 'Pixel'):
        path = args.extracted / f'80C0D333_{stage}.bin'
        assembly = disassemble(path.read_bytes())
        destination = args.out / f'80C0D333_{stage}.asm'
        destination.write_text(assembly, encoding='utf8')
        originals.extend((pin(path), pin(destination)))
    consumer = _project_path(Path('E:/A2/solar_grenade_mrt_compositor_20261013_run1/materials/80C0D195_Pixel.bin'))
    consumer_asm = disassemble(consumer.read_bytes())
    consumer_path = args.out / '80C0D195_Pixel.asm'
    consumer_path.write_text(consumer_asm, encoding='utf8')
    report = {
        'schema': 1, 'item': 2216698406, 'source_image_sha256': image.sha256,
        'tool': pin(__file__), 'functions': functions, 'exact_instructions': exact,
        'source_render_globals': pin(globals_path), 'source_producer_shader': originals,
        'source_consumer_shader': [pin(consumer), pin(consumer_path)], 'logical_targets': logical,
        'producer_chain': 'ctx288+1C -> F6B570 ->18E7510 ->pipelineE9/D333 ->ctx288+20 ==ctx2A8',
        'consumer_chain': '96FC90 arg4=ctx2A8 ->97F350 ->18EC600 arg7 ->scope38:texture3 ->D195 t2',
        'actual_format': 'R16G16_FLOAT; selector6=max(1,u16(viewDimension)>>3)',
        'retained_lanes': {'x': 'maximum linear depth', 'y': 'minimum linear depth'},
        'discarded_producer_lanes': {'z': 'average linear depth', 'w': 'saturate((avg-min)/max(0.0001,max-min))'},
        'producer_filter': 'D333 takes four point/clamp samples of quarter-resolution D33F max/min/avg input',
        'consumer_register_explanation': 'D195 combines separate .xy texture samples into temporary r2.xy and r2.zw; this does not imply four source texture lanes',
        'different_from_radial_input': 'D497 scope38:texture1 is the independent half-resolution min/max source at ctx288+10',
        'host_adapter_required': 'Actual MC scene depth reduced to this RG max/min view; do not substitute hardware depth, the half-resolution radial view, or geometry coverage',
        'source_only': True, 'compiled': False, 'native_executed': False, 'VM_run': False,
        'GL_run': False, 'MC_run': False, 'whole_skill_test_allowed': False, 'runtime_admitted': False,
    }
    path = args.out / 'report.json'
    path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf8')
    print(json.dumps(pin(path)))


if __name__ == '__main__':
    main()
