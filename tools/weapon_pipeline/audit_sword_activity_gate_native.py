"""Replay the bounded old activity phase/vector gate, without enabling it in MC.

The unchanged latest sword clips supply event samples. Original instructions
perform the code-4 lookup/division and the later phase/vector comparison. The
activity state and actor vector are explicit fixtures: this does NOT establish
their live producers, the activity's sword identity or next-attack acceptance.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys


def audit(player, oracle_folder, source_audit, output):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    sys.path.insert(0, str(Path(oracle_folder)))
    from native_original_oracle import OriginalOracle, BASE, IMAGE_SHA256
    from unicorn import UC_HOOK_CODE
    from unicorn.x86_const import (UC_X86_REG_RAX, UC_X86_REG_RBX,
        UC_X86_REG_RDI, UC_X86_REG_RBP, UC_X86_REG_R14)

    oracle = OriginalOracle()
    u = oracle.uc
    image = Path(oracle_folder).parent / 'research/old_executable_synthetic_image.bin'
    raw_image = image.read_bytes()
    assert hashlib.sha256(raw_image).hexdigest() == IMAGE_SHA256
    # Original graph-node handler lookup, then immutable object/vtable pointers.
    handler = oracle._call(0xF47780, 0x58, 0, 0, 0)
    assert handler == BASE + 0x1FD0120
    vtable = struct.unpack('<Q', u.mem_read(handler, 8))[0]
    update = struct.unpack('<Q', u.mem_read(vtable + 0x38, 8))[0]
    assert (vtable, update) == (BASE + 0x1C3F998, BASE + 0x10A61A0)
    # These are the actual scalar operands of DIVSS and COMISS, not estimates.
    divisor_rva = 0xF4B5B6 + 0xC88416
    threshold_rva = 0xF4C948 + 0xC59B9C
    divisor = struct.unpack_from('<f', raw_image, divisor_rva)[0]
    threshold = struct.unpack_from('<f', raw_image, threshold_rva)[0]
    assert divisor == 30.0 and 0.00009999 < threshold < 0.00010001

    state, actor, scratch = 0x60E00000, 0x60E01000, 0x60E03000
    rows = []
    # Stop at the first instruction beyond each explicitly selected block.
    def block(start, end):
        stop = BASE + end
        hook = u.hook_add(UC_HOOK_CODE, lambda uc, a, size, data: uc.emu_stop(),
                          begin=stop, end=stop)
        try:
            oracle._call(start, 0, 0, 0, 0, until=stop)
        finally:
            u.hook_del(hook)

    source = json.loads(Path(source_audit).read_text(encoding='utf-8-sig'))
    for sword in source['swords']:
        for action in sword['actions']:
            path = Path(player) / 'raw' / (action['clip'] + '.bin')
            raw = path.read_bytes()
            assert hashlib.sha256(raw).hexdigest() == action['sha256']
            oracle._load_source(raw)
            # Start after F51DA0's unresolved live activity->clip provider.
            # RAX is an explicit unchanged source clip pointer supplied here.
            u.mem_write(state, bytes(0x200))
            u.reg_write(UC_X86_REG_RAX, oracle.SOURCE)
            u.reg_write(UC_X86_REG_RBX, state)
            u.reg_write(UC_X86_REG_RDI, 1)
            block(0xF4B589, 0xF4B5C2)
            gate = struct.unpack('<f', u.mem_read(state + 0x140, 4))[0]
            sample = struct.unpack('<q', u.mem_read(oracle.STACK + 0x30, 8))[0]
            assert sample >= 0 and gate == struct.unpack('<f', struct.pack('<f', sample / 30))[0]
            cases = []
            for phase_name, phase in [('before', gate - 0.00001), ('at', gate),
                                       ('after', gate + 0.00001)]:
                for vector_name, vector in [('zero', (0, 0, 0, 0)),
                        ('below_threshold', (0.005, 0, 0, 0)),
                        ('above_x', (0.02, 0, 0, 0)),
                        ('above_y', (0, -0.02, 0, 0)),
                        ('above_z', (0, 0, 0.02, 0)),
                        ('w_only', (0, 0, 0, 100))]:
                    u.mem_write(state + 0x44, struct.pack('<f', phase))
                    u.mem_write(actor + 0xB60, struct.pack('<4f', *vector))
                    u.reg_write(UC_X86_REG_RDI, state)
                    u.reg_write(UC_X86_REG_RBX, actor)
                    u.reg_write(UC_X86_REG_RBP, scratch + 0x30)
                    u.reg_write(UC_X86_REG_R14, 1)
                    # Preceding valid-clip/advance/direction gates are excluded.
                    block(0xF4C905, 0xF4D0B0)
                    active = bool(u.reg_read(UC_X86_REG_R14) & 255)
                    expected = phase_name == 'before' or vector_name not in (
                        'above_x', 'above_y', 'above_z')
                    assert active == expected, (action['clip'], phase_name, vector_name)
                    cases.append(dict(phase=phase_name, vector_fixture=vector_name,
                        vector=list(vector), original_activity_continues=active))
            rows.append(dict(inventory_hash=sword['inventory_hash'], action=action['action'],
                clip=action['clip'], source_sha256=action['sha256'], sample_index=sample,
                original_gate_seconds=gate, cases=cases))
    result = dict(status='passed_bounded_original_blocks', original_image_sha256=IMAGE_SHA256,
        original_handler_lookup_rva='00F47780', graph_subtype=0x58,
        handler_object_rva='01FD0120', vtable_rva='01C3F998', update_rva='010A61A0',
        writer_block=['00F4B589', '00F4B5C2'], reader_block=['00F4C905', '00F4D0B0'],
        vector_getters=['00BC35B0', '0036B070'], actor_vector_offset='0xB60',
        original_divisor=divisor, original_squared_threshold=threshold,
        actions=len(rows), native_gate_cases=sum(len(r['cases']) for r in rows), rows=rows,
        supplied_fixtures=['selected clip pointer after unresolved F51DA0 provider',
            'already-active phase-2 activity after preceding liveness gates',
            'activity phase and actor vector; no live producer is emulated'],
        latest_sword_activity_binding_verified=False, live_vector_producer_verified=False,
        original_next_attack_acceptance_verified=False, production_window_enabled=False,
        missing=['Latest three sword dispatch -> original graph subtype 0x58 instance binding',
            'F44F80 native component descriptors 2F42B49F / 669AB4AC -> owned source identities',
            'F51DA0 live activity -> selected clip provider for those sword instances',
            'Original actor+0xB60 owner and write producer -> reproducible MC input contract',
            'Activity liveness result -> actual next sword attack acceptance consumer'],
        conclusion='Code 4 is a conditional phase gate in this old activity branch. Reaching it with a zero vector keeps the activity alive. The verified local gate is not evidence for a portable sword combo/cancel deadline.')
    output = Path(output)
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps({k: result[k] for k in ['status', 'actions', 'native_gate_cases',
        'latest_sword_activity_binding_verified', 'production_window_enabled']}))
    return result


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    for key in ['player', 'oracle', 'source-audit', 'output']:
        p.add_argument('--' + key, required=True)
    a = p.parse_args()
    audit(a.player, a.oracle, a.source_audit, a.output)
