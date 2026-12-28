"""Bounded source-only Heritage loop/property/feed read-time audit.

Reuses the frozen identity/translation proof without rerunning postload or the
translation program. Executes only two call-free original ammo-minimum slices
with explicit, already-read scalar inputs. Does not execute protected entries,
named perk producers, a world, Java, or install resources.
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

from capstone import x86 as cx
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64
from unicorn.x86_const import (
    UC_X86_REG_RBX, UC_X86_REG_RDI, UC_X86_REG_RSI, UC_X86_REG_XMM0,
)

from divinity_current_native_index import BASE, CurrentNativeIndex


SCRATCH = _project_path(Path('build/heritage-segmented-20261008/current-loop-semantics'))


def sha(data):
    return hashlib.sha256(data).hexdigest()


def original_minimum(native, old_ammo, reserve, desired, capacity):
    """Original 700EC8..ED8 and 700EDF..EEE, after the real property read.

    The real capacity/reserve/property calls are independently byte-verified.
    These inputs deliberately stand in for their return values, not game state.
    No calls, patched bytes, hooks, or replacement functions are executed.
    """
    uc = Uc(UC_ARCH_X86, UC_MODE_64)
    start = 0x700000
    uc.mem_map(BASE+start, 0x1000)
    uc.mem_write(BASE+start, native.image[start:start+0x1000])
    uc.reg_write(UC_X86_REG_RSI, reserve)
    uc.reg_write(UC_X86_REG_RDI, old_ammo)
    uc.reg_write(UC_X86_REG_RBX, capacity)
    uc.reg_write(UC_X86_REG_XMM0, struct.unpack('<I', struct.pack('<f', desired))[0])
    uc.emu_start(BASE+0x700ec8, BASE+0x700ed8, count=10)
    limited = uc.reg_read(UC_X86_REG_RSI)
    uc.emu_start(BASE+0x700edf, BASE+0x700eee, count=10)
    result = uc.reg_read(UC_X86_REG_RBX) & 0xffff
    assert limited == min(reserve, int(desired))
    assert result == min(capacity, old_ammo+limited)
    return dict(old_ammo=old_ammo, available_reserve=reserve,
                current_rounds_property=desired, capacity=capacity,
                reserve_limited_amount=limited, new_ammo=result,
                execution='Two original call-free instruction slices; explicit post-getter scalar inputs')


def audit(scratch=SCRATCH):
    native = CurrentNativeIndex()
    scratch.mkdir(parents=True, exist_ok=True)
    proof_path = _project_path(Path('docs/evidence/heritage-current-native-reload-translation-20261008.json'))
    proof_bytes = proof_path.read_bytes()
    proof = json.loads(proof_bytes)
    assert proof['current_image']['sha256'] == native.sha256
    assert proof['callback_publication']['fully_joined']
    files = {}
    for tag in ('80CEB645', '80CEB688'):
        source = proof['source_files'][tag]
        data = _project_path(Path(source['path'])).read_bytes()
        assert sha(data) == source['sha256']
        files[tag] = dict(path=source['path'], size=len(data), sha256=sha(data))
    weapon = _project_path(Path(files['80CEB645']['path'])).read_bytes()
    intro = struct.unpack_from('<f', weapon, 0x6d78)[0]
    assert intro == .5333333611488342
    assert proof['original_outputs']['empty']['base_seconds'] == .7214999794960022

    checks = []
    def require(rva, mnemonic, operands):
        ins = next(native.md.disasm(native.image[rva:rva+15], BASE+rva))
        assert (ins.mnemonic, ins.op_str) == (mnemonic, operands), (hex(rva), ins.mnemonic, ins.op_str)
        checks.append(dict(rva=f'{rva:08X}', instruction=mnemonic+' '+operands,
                           bytes=native.image[rva:rva+ins.size].hex()))

    for row in (
        # Entry reads one current loop duration, then publishes deadlines/rate.
        (0x17d1d0c, 'xorps', 'xmm2, xmm2'),
        (0x17d1d85, 'xor', 'r9d, r9d'),
        (0x17d1db5, 'call', '0x1402340f0'),
        (0x70ce66, 'call', '0x1406feb20'),
        (0x70ce6b, 'lea', 'rcx, [rsi + 0x150]'),
        (0x70ce72, 'test', 'eax, eax'),
        (0x70ce74, 'je', '0x14070ce7d'),
        (0x70ce76, 'lea', 'rcx, [rsi + 0x118]'),
        (0x70ce7d, 'call', '0x140845f10'),
        (0x70ce82, 'movaps', 'xmm8, xmm0'),
        (0x70ce97, 'call', '0x140181b60'),
        (0x70cf0a, 'call', '0x14094ea10'),
        (0x70cf39, 'mulss', 'xmm10, xmm8'),
        (0x70cf85, 'mov', 'qword ptr [rsi + 0x1a0], rax'),
        (0x70cf80, 'mulss', 'xmm11, xmm8'),
        (0x70cfc6, 'mov', 'qword ptr [rsi + 0x198], rax'),
        (0x17d1dda, 'call', '0x1400b37a0'),
        (0x17d1e10, 'call', '0x1417d16f0'),
        (0x17d1e25, 'mov', 'qword ptr [rdi + 0x40], rcx'),
        # Getter consumes derived cache, not aggregate producers.
        (0x845f14, 'movss', 'xmm0, dword ptr [rcx + 4]'),
        (0x2e60e8, 'movss', 'dword ptr [rsi + 4], xmm0'),
        # Same numerical offset, different objects: this is reloader mode state.
        (0x70cbd8, 'mov', 'eax, dword ptr [rcx + 0x188]'),
        (0x70cc11, 'mov', 'dword ptr [rsi + 0x188], ebx'),
        # Intro directly reads its independent nonzero definition constant.
        (0x70d1cc, 'movss', 'xmm7, dword ptr [rdi + r14 + 0x140]'),
        (0x70d1d6, 'ucomiss', 'xmm7, xmm6'),
        (0x70d1db, 'jne', '0x14070d1e1'),
        (0x70d1dd, 'movaps', 'xmm7, xmm9'),
        # Feed compares cached timestamp, resets it, then dispatches ammo.
        (0x70b9b0, 'call', '0x140181b60'),
        (0x70b9b5, 'mov', 'rcx, qword ptr [rsi + 0x198]'),
        (0x70b9c5, 'cmp', 'rcx, -1'),
        (0x70b9c9, 'je', '0x14070b9df'),
        (0x70b9cb, 'cmp', 'rdx, rcx'),
        (0x70b9ce, 'jae', '0x14070b9df'),
        (0x70bb5f, 'call', '0x1410d1d20'),
        (0x70bb67, 'mov', 'qword ptr [rsi + 0x198], rcx'),
        (0x10d1d20, 'mov', 'qword ptr [rcx], 0xffffffffffffffff'),
        (0x10d1d27, 'mov', 'rax, rcx'),
        (0x10d1d2a, 'ret', ''),
        (0x70bbe0, 'test', 'r14b, r14b'),
        (0x70bbe3, 'jne', '0x14070bce4'),
        (0x70bc3b, 'call', '0x140700c50'),
        # Capacity and rounds are read in actual ammo feed, including creative.
        (0x700e72, 'lea', 'rcx, [r14 + 0xe0]'),
        (0x700e79, 'call', '0x140845f10'),
        (0x700e7e, 'cvttss2si', 'ebx, xmm0'),
        (0x700e82, 'test', 'sil, sil'),
        (0x700e85, 'je', '0x140700eb0'),
        (0x700e87, 'lea', 'rcx, [r14 + 0x188]'),
        (0x700e8e, 'call', '0x140845f10'),
        (0x700eb5, 'call', '0x140a3fd70'),
        (0x700eba, 'lea', 'rcx, [r14 + 0x188]'),
        (0x700ec3, 'call', '0x140845f10'),
        (0x700ecf, 'comiss', 'xmm0, xmm1'),
        (0x700ed2, 'ja', '0x140700ed8'),
        (0x700ed4, 'cvttss2si', 'esi, xmm0'),
        (0x700edf, 'lea', 'ecx, [rsi + rdi]'),
        (0x700ee5, 'cmp', 'eax, ebx'),
        (0x700eea, 'cmovle', 'bx, cx'),
        (0x700f58, 'sub', 'edx, edi'),
        (0x700f5a, 'call', '0x140a3a5c0'),
        (0x700f68, 'call', '0x140a39ba0'),
        # Activity countdown is retained through feed; next iteration re-enters.
        (0x17d120b, 'mov', 'rax, qword ptr [rsi + 0x40]'),
        (0x17d121a, 'sub', 'rax, rbx'),
        (0x17d121d, 'mov', 'qword ptr [rsi + 0x40], rax'),
        (0x17d125b, 'cmp', 'qword ptr [rsi + 0x40], rcx'),
        (0x17d125f, 'je', '0x1417d1319'),
        (0x17d130c, 'call', '0x140233530'),
        (0x17d1313, 'je', '0x1417d14aa'),
        (0x29bc50, 'xor', 'al, al'),
        (0x29bc52, 'ret', ''),
        (0x17d14a5, 'call', '0x1417d1c90'),
    ):
        require(*row)

    functions = {}
    for rva in (0x17d1c90, 0x17d11e0, 0x70cb50, 0x70b980, 0x700c50, 0x845f10):
        parts = native.dump(rva, scratch/(f'{rva:08X}-verified.asm'))
        functions[f'{rva:08X}'] = [dict(start=f'{a:08X}', end=f'{b:08X}',
                                       sha256=sha(native.image[a:b])) for a,b,_ in parts]

    # Byte-bounded function checks; never interpreted as a whole-game absence.
    def direct_calls(rva):
        result = []
        for part in functions[f'{rva:08X}']:
            a, b = int(part['start'], 16), int(part['end'], 16)
            for ins in native.md.disasm(native.image[a:b], BASE+a):
                if ins.mnemonic == 'call' and ins.operands[0].type == cx.X86_OP_IMM:
                    result.append(dict(rva=f'{ins.address-BASE:08X}', target=f'{ins.operands[0].imm-BASE:08X}'))
        return result
    feed_calls = direct_calls(0x70b980)
    assert not any(c['target'] == '00845F10' for c in feed_calls)
    getter_calls = direct_calls(0x845f10)
    assert not any(c['target'] in ('002E5EB0', '002E6220') for c in getter_calls)
    tick_calls = direct_calls(0x17d11e0)
    assert sum(c['target'] == '017D1C90' for c in tick_calls) == 1
    assert not any(c['target'] in ('00845F10', '002340F0') for c in tick_calls)

    examples = [original_minimum(native, *values) for values in (
        (0,10,1.,6), (0,10,2.,6), (0,1,2.,6),
        (5,10,2.,6), (2,10,1.,6), (0,10,1.75,6),
    )]
    return dict(schema=1, status='PASS', inventory_hash=4248569242,
        scope='Source-only read timing; no production or resource changes',
        current_image=dict(path=str(native.path), sha256=native.sha256,
            caveat='Partial offline metadata snapshot; protected entries are not executed'),
        prior_proof=dict(path=str(proof_path), sha256=sha(proof_bytes),
            role='Frozen original identity, bindings and translation provenance; not rerun'),
        source_files=files, verified_instructions=checks, native_function_parts=functions,
        loop_duration=dict(read='17D1C90 ->2340F0 ->70CB50:70CE7D ->845F10(property+4)',
            property_offsets=dict(empty=0x150, nonempty=0x118),
            evaluation='Read already-derived property once at loop activation, selected by current ammo',
            current_loop='Captured duration supplies feed/full deadlines and actor countdown/clip rate',
            later_change='A later property update is consumed at the next loop activation; ordinary current countdown is retained',
            caveat='No universal claim about external interruption or special-flag activation paths'),
        dynamic_property=dict(getter_cache_offset=4, aggregation_writer='2E5EB0:2E60E8',
            distinction='Per-loop getter does not itself run the modifier producer or aggregator',
            producer_update_order_recovered=False),
        rounds_per_feed=dict(read='70B980:70BC3B ->700C50:700EC3 ->845F10(weapon property+188)',
            current_feed='Uses current derived rounds property at actual feed, not loop entry',
            before_feed_change='If producer has updated the derived property, current pending feed uses the new amount',
            after_feed_change='Read affects the next actual feed invocation; outer native once-feed guard is not recovered here',
            timestamp_reset='After feed +198 becomes -1; 70B980 itself treats -1 as eligible, so this reset alone does not prove once-only dispatch',
            ordinary_minimum='newAmmo=min(currentCapacity,oldAmmo+min(currentReserve,trunc(currentRoundsProperty)))',
            infinite_reserve_branch='700E87..700E8E also reads current rounds property; capacity clamp remains',
            offset_caveat='reloader+188 in70CB50 is mode state; weapon+188 in700C50 is a distinct object/property'),
        intro=dict(seconds=intro, raw_offset=0x6d78,
            consumer='70D1CC definition+140, no loop property/modifier read on the nonzero intro path'),
        ordinary_tail=dict(feed_fraction=.4000000059604645,
            early_finish_callback='29BC50 constant false, already bound by frozen prior proof',
            rule='Feed at fraction*capturedD; start next loop only at complete capturedD when continuation remains allowed'),
        bounded_absence_checks=dict(feed_direct_calls=feed_calls, getter_direct_calls=getter_calls,
            activity_tick_direct_calls=tick_calls,
            caveat='Only the enumerated current function bodies; protected code and other external writers not globally excluded'),
        original_ammo_minimum_slice_execution=examples,
        recommended_regression_boundaries=[
            'Buff changed during intro: intro duration/rate remains fixed; first loop consumes updated loop property.',
            'Duration buff changed before and after loop entry: current loop feed/full/rate retained; next loop consumes new duration.',
            'Rounds modifier changed before pending feed: that feed consumes new amount with reserve/capacity caps.',
            'MC adapter must retain its once-feed guard: rounds changed after feed cannot duplicate the transfer; next actual feed consumes the new amount.',
            'Ammo-dependent duration reads ammo after previous feed; it must not shorten the already-active loop tail.',
            'One reserve or one empty slot remains: rounds=2 still transfers only one; last feed retains full loop tail.',
            'Server packet, local animation and remote audio agree on per-loop captured duration; intro rate remains independent.',
        ],
        remaining_unknowns=[
            'Concrete named perk producer values and same-tick producer/consumer update ordering.',
            'Outer native feed invocation/once-feed guard; the visible -1 timestamp reset alone does not prove it.',
            'All special flags and interruption paths are outside this ordinary-loop audit.',
            'Protected entry/final ammo field store at700FA0 remains unexecuted; deadline and actual setter call chain are verified.',
        ],
        audit_tool=dict(path=str(_project_path(Path(__file__))), sha256=sha(_project_path(Path(__file__)).read_bytes())))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--scratch', type=Path, default=SCRATCH)
    parser.add_argument('--output', type=Path,
        default=_project_path(Path('docs/evidence/heritage-current-native-loop-semantics-20261008.json')))
    args = parser.parse_args()
    result = audit(args.scratch)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(result, ensure_ascii=False, indent=2, allow_nan=False)+'\n', encoding='utf8')
    print(json.dumps(dict(status=result['status'], instructions=len(result['verified_instructions']),
        native_minimum_cases=len(result['original_ammo_minimum_slice_execution']),
        output=str(args.output), sha256=sha(args.output.read_bytes()))))
