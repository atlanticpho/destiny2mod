"""Solve AB1D primary controls under AC72/direct-source-order/default-root conditions.

Absent codec lanes retain the serialized AC72 C8 input, never skeleton bind or
identity filler. Original DC9D80 and audited caller/root blocks execute in the
existing bounded harness. No resource cache, active selection, full51AD70 blend,
skill phase, view, physical units or target retargeting is supplied or claimed.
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
import traceback

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[2]
sys.path[:0] = [str(_project_path(PROJECT / p)) for p in (
    'build/weapon-tools/python', 'tools/weapon_pipeline', 'tools/destiny_skill_assets/latest')]
import capstone
import numpy as np
import unicorn
from current_control_codec import parse_clip, evaluate_clip
from divinity_current_native_index import BASE, CurrentNativeIndex
from solve_current_primary_controls import (
    PrimarySolver, CONTROL, ROOT_START, ROOT_END, ROOT_BYTES, POISON_A, POISON_B,
    MASK_EXPECTED, source_solver)
from trace_action_graph import typed
from trace_player import resource

ROOT = 'art/abilities/d2_skills_245048_20261010'
IMAGE = 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
STAGE2 = 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'
BUFFER = 'build/current-rig-solver-followup-20261010/native_buffer_chain_probe.json'
GETTER = 'build/current-rig-getter-rebase-20261010/getter_rebase/getter_rebase_contract_probe.json'
HAMMER = 'build/current-throwing-hammer-source-20261011/run1/throwing_hammer_source_contract.json'
OLD_CONTROLS = 'build/current-throwing-hammer-source-20261011/run1/80A8AB1D.primary_controls.npz'
PINS = {
    IMAGE: '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
    STAGE2: '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031',
    BUFFER: 'a6e12d9effba48b7d82f4426539c6bcdf874285489700f659e3f1f9517cd36d8',
    GETTER: 'e88ba1e0fcc94047195a47151785167192bee25b2f0860c4bd8c00d5f409b7ed',
    HAMMER: 'ac61ecbfcd29b97524ac2b52b5b85a31135aa35b74ab5f9f76796634f9d354a5',
    OLD_CONTROLS: 'ffef4eaaeae66cad36d5d83c7817a282e016cb53650f3419713b808d96787be8',
    ROOT + '/raw/80A8AB1D.bin': '207205e18ad82143fdfa386888d0514229d64d267705ea2966f130c3e5948036',
    ROOT + '/raw/80C3AC72.bin': '16bd0c418d04074380d6dfe59e6f1bfcabe6a60067eea5cbe7683e5666721048',
    ROOT + '/raw/80C3ABDE.bin': '42d7fb1cccf93d1141fb5ecbd1e64bb4320656d25a1b280d9824cff8373a8afc',
    ROOT + '/source_lock_extended.json': 'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
    'tools/destiny_skill_assets/latest/solve_current_primary_controls.py': 'ccfbc8ed28b93e3b63b9133faa17e5cd74ee749e074df2356f0258428e52f394',
    'tools/destiny_skill_assets/latest/probe_current_default_solver.py': '471b1c58e13a961f6e2f7bb10f7eec2335d1508217d4d71e0602ebcccb96e389',
    'tools/weapon_pipeline/divinity_current_native_index.py': '5d2eec9b08621d2d901f8be2f2a47bd93dbe89ea114fff61e969837d5f9b6b87',
    'tools/destiny_skill_assets/latest/trace_action_graph.py': 'a33cbc1b33aa2c4bd1edf493e71398630b20b3c38c8629e22c056b0c04e34974',
    'tools/destiny_skill_assets/latest/trace_player.py': '3da2a6b8dc52f301f50feddc052fd945e52c8a92eeb1c25cd7e673e513455e96',
    'tools/destiny_skill_assets/latest/current_control_codec.py': 'e919b5808a7b6e2f083e082e27160004bf658c2bb677eab3de2fe914991ddd43',
    'tools/destiny_skill_assets/latest/current_codec_primitives.py': '31a5185f8f79c715afee112b21318bec0edabbef1b60d3f62412f9f733966c96',
}
MISSING = [0, 1, 2, 3, 4, 5, 6, 58, 59, 64, 65]


def sha(data):
    return hashlib.sha256(data).hexdigest()


def file_sha(path):
    digest = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as stream:
        for block in iter(lambda: stream.read(8 * 1024 * 1024), b''):
            digest.update(block)
    return digest.hexdigest()


def array_info(value):
    return dict(shape=list(value.shape), dtype=value.dtype.str,
                sha256=sha(np.ascontiguousarray(value).tobytes()))


def save_npz(path, arrays):
    with path.open('xb') as stream:
        np.savez_compressed(stream, **arrays)
    with np.load(path, allow_pickle=False) as saved:
        if set(saved.files) != set(arrays):
            raise ValueError('NPZ keys differ after serialization')
        for key, expected in arrays.items():
            got = saved[key]
            if (got.dtype != expected.dtype or got.shape != expected.shape or
                    got.tobytes() != expected.tobytes()):
                raise ValueError('NPZ roundtrip differs: ' + key)
    return dict(path=str(path.resolve()), sha256=file_sha(path),
                arrays={key: array_info(v) for key, v in arrays.items()})


def pin_inputs():
    result = {}
    for relative, expected in PINS.items():
        path = _project_path(PROJECT / relative)
        actual = file_sha(path)
        if actual != expected:
            raise ValueError('Frozen source/tool changed: ' + relative)
        result[str(path.resolve())] = actual
    return result


def solve(out, report):
    report['evidence_inputs'] = pin_inputs()
    native = CurrentNativeIndex(_project_path(PROJECT / IMAGE), PINS[IMAGE])
    stage2 = (_project_path(PROJECT / STAGE2)).read_bytes()
    report['current_image'] = dict(path=str(native.path.resolve()), sha256=native.sha256,
                                   bytes=len(native.image))
    hammer = json.loads((_project_path(PROJECT / HAMMER)).read_text('utf8'))
    exe = _project_path(Path(hammer['current_exe']['path']))
    if file_sha(exe) != hammer['current_exe']['sha256']:
        raise ValueError('Current EXE differs from Hammer source receipt')
    report['current_exe'] = hammer['current_exe']
    clip_raw, rig, skel = ((_project_path(PROJECT / ROOT / 'raw' / (tag + '.bin'))).read_bytes()
                           for tag in ('80A8AB1D', '80C3AC72', '80C3ABDE'))
    rp, sp = resource(rig, 24)[1], resource(skel, 24)[1]
    desc = typed(rig, rp + 0xB8, 52, 0x80808C56)
    defaults = typed(rig, rp + 0xC8, 32, 0x80809F4F)
    nodes = typed(skel, sp + 0x90, 16, 0x80808642)
    binds = typed(skel, sp + 0xA0, 32, 0x80809F4F)
    inverses = typed(skel, sp + 0xB0, 32, 0x80809F4F)
    if {len(a) for a in (desc, defaults, nodes, binds, inverses)} != {72}:
        raise ValueError('Actual typed rig/skeleton counts differ')
    if resource(rig, 24)[0] != 0x80808B5F or resource(skel, 24)[0] != 0x808081DE:
        raise ValueError('Actual source payload classes differ')
    clip_groups = typed(clip_raw, 0x170, 8, 0x80808C5F)
    rig_groups = typed(rig, rp + 0xA8, 8, 0x80808C5F)
    cg = [clip_raw[o:o + 8] for o in clip_groups]
    rg = [rig[o:o + 8] for o in rig_groups]
    if len(cg) != 4 or cg != rg:
        raise ValueError('Full ordered source groups do not match AC72')
    report['ordered_source_groups'] = [dict(clip_offset=a, rig_offset=b, raw8_hex=v.hex())
                                       for a, b, v in zip(clip_groups, rig_groups, cg)]
    # Recheck the precise upstream copy/getter instructions against this image.
    instruction_receipts = []
    for source, prefixes in ((BUFFER, ('00D81', '0051', '00DC9', '00DCA')),
                             (GETTER, None)):
        evidence = json.loads((_project_path(PROJECT / source)).read_text('utf8'))
        for row in evidence['asserted_instructions']:
            if prefixes is not None and not row['rva'].startswith(prefixes):
                continue
            rva, raw = int(row['rva'], 16), bytes.fromhex(row['raw_hex'])
            if native.image[rva:rva + len(raw)] != raw:
                raise ValueError('Frozen source instruction changed: ' + row['rva'])
            instruction_receipts.append(dict(evidence=source, **row))
    report['upstream_asserted_instructions'] = instruction_receipts
    report['functions'] = []
    for func in (*source_solver.FUNCTIONS, 0xD80F70, 0x51D730, 0x51AD70):
        parts = []
        for start, end, unwind in native.groups[func]:
            raw = native.image[start:end]
            if raw != stage2[start:end]:
                raise ValueError(f'Audited stage2 owned function differs in stage3: {func:X}')
            parts.append(dict(start=f'{start:08X}', end=f'{end:08X}',
                              unwind=f'{unwind:08X}', sha256=sha(raw)))
        report['functions'].append(dict(rva=f'{func:08X}', parts=parts))
    mask_instructions = {}
    for rva, expected in MASK_EXPECTED.items():
        ins = next(native.md.disasm(native.image[rva:rva + 15], BASE + rva))
        if ins.mnemonic + ' ' + ins.op_str != expected:
            raise ValueError('Audited dead masked read instruction differs')
        mask_instructions[f'{rva:08X}'] = dict(raw_hex=ins.bytes.hex(), instruction=expected)
    flow = list(native.md.disasm(native.image[0xDC9F83:0xDCA003], BASE + 0xDC9F83))
    if (not flow or flow[-1].address + flow[-1].size != BASE + 0xDCA003 or
            any(i.mnemonic.startswith('j') or i.mnemonic in ('call', 'ret') for i in flow)):
        raise ValueError('Dead old-W overwrite flow is not the audited straight-line block')
    c8_raw = b''.join(rig[o:o + 32] for o in defaults)
    c8 = np.frombuffer(c8_raw, '<f4').reshape(72, 8).copy()
    if not np.isfinite(c8).all():
        raise ValueError('Serialized C8 is not finite')
    c8_path = out / '80C3AC72.C8_source_defaults.bin'
    with c8_path.open('xb') as stream:
        stream.write(c8_raw)
    report['source_c8'] = dict(path=str(c8_path.resolve()), sha256=file_sha(c8_path),
                              source_hash='80C3AC72', definition_offset=rp,
                              header_offset=rp + 0xC8, source_record_offsets=defaults,
                              bytes=2304, count=72, stride=32,
                              missing_clip_lanes_remain_source_absent=True,
                              skeleton_bind_prefill_used=False)
    clip = parse_clip(clip_raw)
    if (clip['frames'], clip['model_nodes'], clip['channel_span']) != (28, 72, 72):
        raise ValueError('Actual clip frame/channel extent differs')
    report['source_clip'] = dict(hash='80A8AB1D', sha256=sha(clip_raw),
                                frames=28, model_nodes=72, span=72,
                                mode_raw=clip['mode_raw'], source_byte181=clip_raw[181],
                                source_byte182=clip_raw[182], mode_semantics_verified=False)
    vm = PrimarySolver(native, rig, skel, desc, defaults, nodes, binds, inverses)
    context_root = vm.initialize_root_pair()
    vm.initialize_masks()
    for offset, expected in ((0x302F8F0, (0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0)),
                             (0x302F8B0, (0, 0, 0, 0xFFFFFFFF))):
        if bytes(vm.u.mem_read(BASE + offset, 16)) != struct.pack('<4I', *expected):
            raise ValueError('Original initializer masks differ')
    report['root_and_mask_initialization'] = dict(
        context_root_pair_raw_hex=context_root.hex(), original_initializers=vm.initializer_records,
        caller_root_start=f'{ROOT_START:08X}', caller_root_end=f'{ROOT_END:08X}',
        caller_root_block_sha256=sha(native.image[ROOT_START:ROOT_END]),
        caller_root_raw32_hex=ROOT_BYTES.hex(), mask_instructions=mask_instructions,
        nonroot_poison_u32=[f'{POISON_A:08X}', f'{POISON_B:08X}'],
        discarded_old_W_read_in_audited_straight_line_block=True)
    with np.load(_project_path(PROJECT / OLD_CONTROLS), allow_pickle=False) as old:
        prior = {float(t): (x.copy(), p.copy()) for t, x, p in zip(
            old['source_frame_times'], old['primary_controls_xyzw_xyzs'],
            old['primary_presence_scale_rotation_translation'])}

    def point(time):
        raw, presence = evaluate_clip(clip, float(time))
        raw = np.asarray(raw, dtype='<f4')
        presence = np.asarray(presence, dtype=np.bool_)
        missing = [np.flatnonzero(~lane).tolist() for lane in presence]
        if raw.shape != (72, 8) or presence.shape != (3, 72) or missing != [MISSING] * 3:
            raise ValueError('Per-point primary extents/presence differ')
        if time in prior and (raw.tobytes() != prior[time][0].tobytes() or
                              presence.tobytes() != prior[time][1].tobytes()):
            raise ValueError('Frozen Hammer three-point controls/presence differ')
        controls = c8.copy()
        controls[presence[0], 7] = raw[presence[0], 7]
        controls[presence[1], :4] = raw[presence[1], :4]
        controls[presence[2], 4:7] = raw[presence[2], 4:7]
        if controls[MISSING].tobytes() != c8[MISSING].tobytes():
            raise ValueError('Absent lanes no longer equal raw source C8 bytes')
        if not np.isfinite(controls).all():
            raise ValueError('Conditional solver input is not finite')
        first, audit = vm.solve_primary(controls.tobytes(), POISON_A)
        second, second_audit = vm.solve_primary(controls.tobytes(), POISON_B)
        if first != second:
            raise ValueError('Detection poison changes the final source pose')
        row = dict(source_frame_time=float(time), raw_controls_sha256=sha(raw.tobytes()),
                   presence_sha256=sha(presence.tobytes()), counts_SRT=[61, 61, 61],
                   missing_indices_SRT=missing, c8_prefilled_controls_sha256=sha(controls.tobytes()),
                   missing_C8_bytes_exact=True, output_sha256=sha(first),
                   two_poison_exact_equal=True, first_audit=audit, second_audit=second_audit)
        return raw, presence, controls, np.frombuffer(first, '<f4').reshape(72, 8).copy(), row

    pilot = [point(t) for t in (0., .5, 27.)]
    report['three_point_gate'] = dict(passed=True, points=[v[4] for v in pilot])
    print(json.dumps(dict(stage='three_point_gate', passed=True, points=3,
                          two_poison_comparisons=3, missing11_C8_exact=True)), flush=True)
    times = np.arange(55, dtype='<f4') * np.float32(.5)
    cache = {v[4]['source_frame_time']: v for v in pilot}
    points = []
    for t in times:
        key = float(t)
        result = cache[key] if key in cache else point(key)
        points.append(result)
        if len(points) % 10 == 0:
            print(json.dumps(dict(stage='full_sequence', complete_points=len(points), total=55)), flush=True)
    arrays = dict(
        source_frame_times=times,
        raw_primary_controls_xyzw_xyzs=np.stack([v[0] for v in points]),
        primary_presence_scale_rotation_translation=np.stack([v[1] for v in points]),
        conditional_C8_prefilled_controls_xyzw_xyzs=np.stack([v[2] for v in points]),
        conditional_source_order_object_poses_xyzw_xyzs=np.stack([v[3] for v in points]),
        source_C8_default_controls_xyzw_xyzs=c8,
        source_C8_record_offsets_i32=np.array(defaults, dtype='<i4'),
        source_hierarchy_records_u8=np.stack([np.frombuffer(skel[o:o + 16], np.uint8) for o in nodes]),
        source_parent_indices_i32=np.array([struct.unpack_from('<i', skel, o + 4)[0] for o in nodes], dtype='<i4'),
        source_name_hashes_u32=np.array([struct.unpack_from('<I', skel, o)[0] for o in nodes], dtype='<u4'),
        source_object_bind_xyzw_xyzs=np.stack([np.frombuffer(skel[o:o + 32], '<f4') for o in binds]),
        descriptor_output_targets_i16=np.array([struct.unpack_from('<h', rig, o + 0x2C)[0] for o in desc], dtype='<i2'),
        caller_output_root_xyzw_xyzs=np.frombuffer(ROOT_BYTES, '<f4').copy(),
        original_default_context_root_pair=np.frombuffer(context_root, '<f4').copy())
    poses = arrays['conditional_source_order_object_poses_xyzw_xyzs']
    report['output'] = save_npz(out / '80A8AB1D.AC72_C8_conditional_source_poses.npz', arrays)
    report['sequence'] = dict(points=55, bones_per_point=72,
        source_frame_start=0., source_frame_end=27., source_frame_step=.5,
        counts_SRT=[61, 61, 61], missing_indices_SRT=[MISSING] * 3,
        all_points_two_poison_equal=True, all_points_finite_fully_written=True,
        distinct_output_hashes=len({v[4]['output_sha256'] for v in points}),
        max_abs_component_delta_from_first=float(np.max(np.abs(poses - poses[0]))),
        live_nonroot_read_before_write=0, point_records=[v[4] for v in points])
    report['executed_original_instructions'] = vm.count
    report['executed_original_call_counts'] = dict(vm.calls)
    report['solver_vm_rejection'] = vm.reject
    report['status'] = 'conditional_primary_source_skeleton_sequence_saved'
    report['confirmed']['conditional_primary_source_poses_saved'] = True
    print(json.dumps(dict(stage='full_sequence_saved', points=55,
                          npz=report['output']['path'], sha256=report['output']['sha256'])), flush=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True, help='New independent output directory; must not exist')
    args = parser.parse_args()
    out = args.out.resolve()
    out.mkdir(parents=True, exist_ok=False)
    report = dict(schema_version=1, status='rejected',
        analysis_tool=dict(path=str(_project_path(Path(__file__)).resolve()), sha256=file_sha(__file__)),
        versions=dict(numpy=np.__version__, unicorn=unicorn.__version__, capstone=capstone.__version__),
        conditions=dict(configured_source_rig='80C3AC72', source_skeleton='80C3ABDE',
            primary_route='direct full ordered source groups', default_context_root=True,
            caller_output_root_original_block=True, input_prefill='actual AC72 B5F C8 source72x32B',
            overlay='only codec-present S7/quat0:4/T4:7; absent lanes remain C8 and absent',
            ABI=dict(entry='00DC9D80', RDX=0, R8=71, R9='03FE',
                     control_input_address=f'{CONTROL:X}')),
        confirmed=dict(conditional_primary_source_poses_saved=False,
            source_codec_primary_values_permanent_decoder=True,
            per_clip_original_codec_parity_verified=False,
            actual_runtime_rig_selected=False, actual_source_getter_materialized=False,
            whole_51AD70_mixing_verified=False, independent_auxiliary_streams_included=False,
            active_skill_choice_verified=False, original_skill_phase_or_release_verified=False,
            fp_verified=False, tp_verified=False, fps_verified=False,
            blockbench_or_mod_exported=False, native_accepted_sample=False),
        boundaries=[
            'Explicit AC72/direct source-order/default-root conditional original solver math only.',
            'Source codec absence is preserved; evaluator placeholder values never fill absent solver inputs.',
            'ABDE supplies actual skeleton hierarchy/bind/inverse arrays consumed by original solver; it never prefills controls or nonroot output.',
            'Upstream runtime getter/cache/active rig and source root-branch selection are not executed.',
            'Raw mode and bytes181/182 are preserved, not renamed; full51AD70 blend and independent streams are not combined.',
            'No coordinate/unit/FPS conversion, view identity, release mapping, target skeleton, BB or MOD export.'])
    failed = False
    try:
        solve(out, report)
    except Exception as error:
        failed = True
        report['rejection'] = dict(type=type(error).__name__, message=str(error))
        traceback.print_exc()
    report_path = out / 'hammer_conditional_primary_sequence_report.json'
    with report_path.open('x', encoding='utf8') as stream:
        json.dump(report, stream, ensure_ascii=False, indent=2, allow_nan=False)
        stream.write('\n')
    print(json.dumps(dict(report=str(report_path), sha256=file_sha(report_path),
                          status=report['status'])), flush=True)
    if failed:
        raise SystemExit(1)


if __name__ == '__main__':
    main()
