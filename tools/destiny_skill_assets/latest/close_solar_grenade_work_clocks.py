"""Decode all owned Solar Grenade work clocks against the current native writers.

Source-only: no native, VM, shader, effect, or Minecraft execution. This records
all nonparticle work too; particle counts do not stand for complete VFX coverage.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT/'build/weapon-tools/python')), str(_project_path(ROOT/'tools/weapon_pipeline'))]
from divinity_current_native_index import CurrentNativeIndex, BASE
from source_fire_effects import sequence_nodes

SOURCES = {
    '80C3474F': 'E:/A2/solar_element_owners_20261013_run1/raw/80C3474F.bin',
    '80C35721': 'E:/A2/solar_grenade_field_owner_20261013_run1/raw/80C35721.bin',
    '80C3576A': 'E:/A2/solar_grenade_a77f_direct_patterns_20261013_run1/raw/80C3576A.bin',
    '80C333C1': 'E:/A2/solar_grenade_full_entities_20261013_run1/raw/80C333C1.bin',
}


def pin(path):
    path = _project_path(Path(path)).resolve()
    data = path.read_bytes()
    return dict(path=str(path), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    args = ap.parse_args()
    if args.out.exists():
        raise FileExistsError('Fresh source evidence required')
    args.out.mkdir(parents=True)
    native = CurrentNativeIndex()
    functions = []
    for rva in (0x10E7C10, 0x10E7D40, 0x10F0E20, 0x10EE070, 0x10EEC40,
                0x10E8D50, 0x10EA430, 0x769950, 0x774200, 0x38C1F0, 0x18FC410, 0x77C5F0):
        p = args.out/f'{rva:08X}.asm'
        native.dump(rva, p)
        functions.append(pin(p))
    source_instructions = {}
    expected = {
        0x10E7C19: 'movss xmm6, dword ptr [rcx + 0x18]',
        0x10E7C23: 'movss xmm7, dword ptr [rcx + 0x14]',
        0x10E7C34: 'imul ecx, dword ptr [rax], 0x19660d',
        0x10E7C3A: 'add ecx, 0x3c6ef35f',
        0x10E7E80: 'test byte ptr [rcx + 8], 0x18',
        0x10E7EB7: 'movss dword ptr [rsi + 4], xmm0',
        0x10E7EEC: 'call 0x1410d22e0',
        0x10E7F07: 'mov qword ptr [rsi + 8], rax',
        0x10E7F20: 'mov byte ptr [rsi + 0x10], 1',
        0x10E7F24: 'mov rax, qword ptr [rdi + 8]',
        0x10E7F58: 'call rax',
        0x10E7EA9: 'call rax',
        0x10EE1A6: 'movss dword ptr [rbx], xmm0',
        0x10EE1E3: 'mov byte ptr [rbx + 0x10], 2',
        0x10EEDA0: 'movss xmm0, dword ptr [rcx + 0xc]',
        0x10EEDAB: 'test byte ptr [rcx + 8], 2',
        0x10EEDB1: 'movss xmm0, dword ptr [rcx + 0x10]',
        0x10EA5BC: 'call qword ptr [rdx + rbx + 0x30]',
        0x10EA5C0: 'mov rbx, qword ptr [rbp + 8]',
        0x10EA5E9: 'mov qword ptr [rbp + 8], rbx',
        0x10EA632: 'cmp byte ptr [rbp + 0x10], 2',
        0x10EA644: 'call 0x1410e7d40',
        0x10EA6CC: 'call r9',
        0x10EA6D5: 'call 0x1410e9a30',
        0x10EA6F8: 'inc byte ptr [rax + 0x19]',
        0x10F0F1E: 'mov qword ptr [rbx + 8], rcx',
        0x774267: 'cmp qword ptr [rbx + 8], -1',
        0x774272: 'call 0x1410d2220',
        0x774288: 'call 0x14038c1f0',
        0x38C477: 'movss dword ptr [rsp + 0x30], xmm7',
        0x38C4A3: 'call 0x1418fc410',
        0x18FCC45: 'movss xmm0, dword ptr [rbp + 0x700]',
        0x18FCCE3: 'movss dword ptr [rsp + 0x30], xmm0',
        0x18FCCF4: 'call 0x14077c5f0',
        0x77C616: 'movss xmm0, dword ptr [rsp + 0x70]',
        0x77C630: 'movss dword ptr [rcx + 0x88], xmm0',
    }
    for rva, wanted in expected.items():
        i = next(native.md.disasm(native.image[rva:rva+15], BASE+rva))
        actual = i.mnemonic+' '+i.op_str
        if actual != wanted:
            raise ValueError(f'Current source instruction changed at {rva:X}: {actual}')
        source_instructions[f'{rva:08X}'] = actual
    sequences = []
    for tag, file in SOURCES.items():
        data = _project_path(Path(file)).read_bytes()
        nodes = sequence_nodes(data)
        for node in nodes:
            at = node['offset']
            node['flags_u32'] = struct.unpack_from('<I', data, at+8)[0]
            node['delay_range'] = list(struct.unpack_from('<2f', data, at+12))
            node['duration_range'] = list(struct.unpack_from('<2f', data, at+20))
            node['native_kind'] = data[at+28]
            node['duration_native_producer'] = (
                '10E8D50 group clock' if node['group'] == 'group' else
                '10E7C10 ->10E7D40 kind duration override ->runtime+4/+8')
            if node['group'] != 'group' and node['native_kind'] == 4:
                node['particle_duration_consumer'] = '774200 ->effect+88; kind4 duration override is null'
            node['original_flags_18_indefinite'] = bool(node['flags_u32'] & 0x18)
            node['whole_skill_phase_selected'] = False
            if node['group'] == 'group':
                count = struct.unpack_from('<I', data, at+32)[0]
                relative = struct.unpack_from('<q', data, at+40)[0]
                pointer = at+56+relative if relative else None
                if count and (pointer is None or pointer < 0 or pointer+4*count > len(data)):
                    raise ValueError('Original group children leave source resource')
                children = []
                for index in range(count):
                    packed = struct.unpack_from('<I', data, pointer+4*index)[0]
                    children.append(dict(packed=f'{packed:08X}', kind_byte=packed&0xff,
                                         source_index=packed>>16,
                                         native_dispatch='10EEC40 low byte==0 group; otherwise work'))
                node['children'] = children
        sequences.append(dict(tag=tag, source=pin(file), nodes=nodes))
    report = dict(schema=1, source_version='245048.26.10.05.2202.v500_live.main',
                  tool=pin(__file__), native_image_sha256=native.sha256,
                  exact_native_instructions=source_instructions, native_snapshots=functions,
                  sequences=sequences,
                  work_clock_semantics={
                      'duration':'f32(f32(f32(float(seedNext>>16)*original_scale)*f32(max-min))+min), shared LCG advances even when min==max',
                      'random_scale':dict(immutable_rva='021DDF00',bits='37800080',value=struct.unpack_from('<f',native.image,0x21DDF00)[0]),
                      'remaining':'10E7D40 writes ticks(max(duration-alreadyElapsed,0)) or uint64(-1) for originalflags18',
                      'effect88':'774200 uses10D2220(workRuntime+8), original1 only if ticks==uint64(-1)',
                      'age':'38F0C0 increments normalizedAge by frameDelta/effect88, or1 when effect88<original0.0001, caps1 before stage1',
                      'pending_seek':'10F0E20 source start/duration inputs produce pending2, running1, ended0; retains originalflags8 branch',
                      'delay_gate':'10EEC40 calls10EE070 only if minimum>0 or (flags2 and maximum>0); otherwise no delay RNG draw',
                      'delay':'10EE070 stores sampled delay; delay>elapsed writes pending2 and ticks(delay-elapsed), else zero ticks and retained clock state',
                      'work_tick_order':'10EA430 running-state kind+30 callback first, then clock load; positive clock decrements without same-tick finish; already-zero pending starts with elapsed0, otherwise kind+10 end then remove then parent notification',
                  },
                  unregistered_work_clock=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWorkClock.java')),
                  remaining=['group predicates actual scope inputs and outer repeat/list ownership',
                             'all nonparticle work resource and runtime closure',
                             'whole-skill lifecycle and actual view/attachment providers'],
                  source_only=True, native_code_executed=False, VM_run=False, GL_run=False, MC_run=False,
                  complete_skill=False, full_skill_test_allowed=False)
    output = args.out/'report.json'
    output.write_text(json.dumps(report,indent=2,allow_nan=False)+'\n',encoding='utf8')
    print(json.dumps(dict(report=pin(output), sequences=len(sequences), complete_skill=False)))


if __name__ == '__main__':
    main()
