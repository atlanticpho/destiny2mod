"""Extract frozen Solar target lifecycle evidence; no target/effect/native execution."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, struct, sys
from pathlib import Path
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT / 'build/weapon-tools/python')), str(_project_path(ROOT / 'tools/weapon_pipeline'))]
from divinity_current_native_index import CurrentNativeIndex, BASE

def pin(path):
    path = _project_path(Path(path)); data = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())

def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    a = ap.parse_args(); out = a.out.resolve()
    if out.exists():
        raise FileExistsError('Fresh source evidence directory required')
    out.mkdir(parents=True)
    n = CurrentNativeIndex()
    asm = []
    for rva in (0xBDFF90, 0xBE0F80, 0xBDBAA0, 0xBDB320, 0xBD6290, 0xBE7060, 0xBE76B0, 0x1815710):
        p = out / 'asm' / f'{rva:08x}.asm'; n.dump(rva, p); asm.append(pin(p))
    checks = []
    expected = {
        0xBE1001: 'jge 0x140be100b',
        0xBE1021: 'movss dword ptr [rdx + 0x100], xmm0',
        0xBE1035: 'movss dword ptr [rdx + 0x104], xmm3',
        0xBE12A8: 'mov word ptr [rsi + 0xc0], 0x101',
        0xBE12DA: 'mov edx, dword ptr [rdi + rbp + 0x74]',
        0xBE12E5: 'movsx eax, byte ptr [rsi + 0x116]',
        0xBE12FB: 'comiss xmm0, dword ptr [rsi + 0x110]',
        0xBE134E: 'je 0x140be1375',
        0xBE1354: 'mov word ptr [rsi + 0xc0], 0x102',
        0xBE1394: 'call 0x140be76b0',
        0xBE139B: 'je 0x140be13be',
        0xBE13A0: 'mov word ptr [rsi + 0xc0], 0',
        0xBE7291: 'call 0x140bd5c90',
        0xBE7312: 'or dword ptr [rdi + 0x160], 0x80000',
        0x181580C: 'call 0x140be7060',
        0xBDA9C5: 'jle 0x140bda9cb',
        0xBDA9DE: 'jle 0x140bda9e4',
        0xBDAA05: 'comiss xmm0, dword ptr [rdx + 0x10c]',
        0xBDAA0C: 'jae 0x140bdaa0f',
        0xBDAA0F: 'mov al, 1',
        0xBDB35F: 'test cl, 0xfb',
        0xBDB367: 'jne 0x140bdb540',
        0xBDB375: 'comiss xmm0, dword ptr [rdx + 0x100]',
        0xBDB37C: 'jbe 0x140bdb540',
        0xBDB382: 'test dword ptr [rdx + 0x160], 0x206',
        0xBD693A: 'shr al, 7',
        0xBD6947: 'je 0x140bd695c',
        0xBD694B: 'je 0x140bd695c',
        0xBD694D: 'call 0x141742d10',
        0xBD6954: 'je 0x140bd695c',
    }
    for rva, text in expected.items():
        ins = next(n.md.disasm(n.image[rva:rva+15], BASE+rva, count=1))
        actual = ins.mnemonic + ' ' + ins.op_str
        if actual != text:
            raise ValueError(f'Frozen instruction mismatch at {rva:X}: {actual}')
        checks.append(dict(rva=hex(rva), bytes=ins.bytes.hex(), instruction=actual))
    gate = out / 'asm' / '00bda9a0.asm'
    gate.parent.mkdir(exist_ok=True)
    gate.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'
        for i in n.md.disasm(n.image[0xBDA9A0:0xBDAA12], BASE+0xBDA9A0))+'\n', encoding='utf8')
    asm.append(pin(gate))
    source = _project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80A5A754.bin'))
    b = source.read_bytes(); definition = 3312
    scalars = []
    for offset, fmt in ((0x48,'I'),(0x4C,'f'),(0x64,'f'),(0x68,'f'),(0x6C,'f'),(0x70,'f'),(0x74,'i'),(0x78,'b'),(0x80,'b'),(0x81,'b')):
        at = definition + offset
        scalars.append(dict(relative_offset=hex(offset), raw=b[at:at+struct.calcsize(fmt)].hex(), value=struct.unpack_from('<'+fmt,b,at)[0]))
    java = _project_path(ROOT / 'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarTargetClock.java')
    references = [str(p.relative_to(ROOT)) for p in (_project_path(ROOT/'src')).rglob('*.java')
        if 'NativeSolarTargetClock' in p.read_text(encoding='utf8')]
    if references != [str(java.relative_to(ROOT))]:
        raise ValueError('Source helper unexpectedly registered or referenced: '+repr(references))
    report = dict(schema=1, tool=pin(__file__), image=pin(n.path), source=pin(source), definition_offset=definition,
        original_scalars=scalars, implementation=pin(java), implementation_references=references,
        exact_instruction_checks=checks, artifacts=asm,
        scope='Unregistered scalar branches only. No actor creation, contact query, event dispatch or effect fallback.',
        original_action_kind4='BDE515 target358 bit2 gate; actual29F9 payload byte0=1 arms pending word0301 in BDBAA0',
        original_terminal_mode0='BE0F80 preserves pendingC0==1; only signed pendingC0<2 otherwise writes0102',
        original_gate='BDA9A0 is true for bits11/15, strict owner cap overflow, or age100>=10C; Solar10C=0',
        source_field_boundaries=['2AA1+70 float10 initializes target110, with conditional authority modifier',
            '3FFC+208 float10 is projectile damage multiplier, a distinct field',
            'A7BD Work duration is a distinct source sequence parameter'],
        contact_action_source=pin('E:/A2/solar_contact_action_predicate_20261013_run2/collision_source_consumers.json'),
        contact_action_masks='Actual action29CF word28=0,128,0. Mask128 requires6F2BB0 result!=-1,A3E590 result and1742D10 result; no category label assigned.',
        open_source_boundaries=['BE76B0 protected prologue: mutable global comparisons remain unresolved; both graph edges retained',
            'BE6690 protected trigger prologue remains unresolved',
            'Original collision record producer and contact-to-action source conditions',
            'Actor parent/peer link between secondary372C1 and primaryA77F'],
        source_only=True, native_code_executed=False, instruction_emulator_used=False, VM_run=False,
        individual_effect_test_run=False, GPU_run=False, MC_run=False, compiled=False, packaged=False)
    p = out/'target_lifecycle_contract.json'
    p.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=pin(p), implementation=pin(java))))

if __name__ == '__main__':
    main()
