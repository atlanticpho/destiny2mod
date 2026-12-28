"""Read actual absent streams and execute the remaining named-vector codec.

This is the concrete80A8ABF6 source file, not an assertion about all Thunderclap
variants, other active clips, runtime blending or gameplay displacement.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import importlib.util
import json
from pathlib import Path
import struct
import sys

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
HELPER = 'build/current-snare-named-vector-stream-20261011/probe_named_vector_stream.py'
EV = 'art/abilities/d2_skills_245048_20261010/'
PINS = {
    HELPER: '5afe6bb2b5d2a2e25f22a49dc6fcb929cfb18af19b9007f0fb77981b8430dd8f',
    EV + 'raw/80A8ABF6.bin': '98d431e05eed51e194ee3ec36efdd84fac42aff0c825c49d19681f24c98441c0',
    'build/current-thunderclap-primary-source-20261011/run1/thunderclap_primary_source_contract.json':
        '3142a223ebe86ad7a4b0b713c125d524ca14a92a6e1bdbeca61392cc574dce2f',
    'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin':
        '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031',
    'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin':
        '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
}


def sha(b):
    return hashlib.sha256(b).hexdigest()


def rec(p):
    p = _project_path(Path(p)).resolve()
    b = p.read_bytes()
    return dict(path=str(p), bytes=len(b), sha256=sha(b))


def need(v, msg):
    if not v:
        raise ValueError(msg)


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    out = ap.parse_args().out.resolve()
    need(not out.exists(), 'Require fresh output directory')
    for rel, expected in PINS.items():
        need(sha((_project_path(ROOT / rel)).read_bytes()) == expected, 'Pinned input changed: ' + rel)
    spec = importlib.util.spec_from_file_location('frozen_named_vector_source', _project_path(ROOT / HELPER))
    m = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(m)
    # Pin actual imported dependencies, not unrelated Snare main() evidence.
    imported_inputs = {}
    for rel, expected in m.PINS.items():
        if rel.startswith('tools/'):
            need(sha((_project_path(ROOT / rel)).read_bytes()) == expected, 'Imported decoder changed: ' + rel)
            imported_inputs[rel] = expected
    out.mkdir(parents=True)
    report = dict(status='pending', tool=rec(__file__), inputs=PINS, imported_inputs=imported_inputs,
        skill=dict(class_name='Titan', element='Arc', name='Thunderclap', work=6,
            action_key='607690F8', source_clip='80A8ABF6', view=None, phase=None, variant=None),
        raw_absent_members=[], samples=[], functions=[],
        boundaries=dict(actual_skill_activation=False, actual_named_owner=False, named_bone_assignment=False,
            actual_view=False, actual_root_context=False, actual_active_weights=False,
            other_runtime_clips_or_procedural_movement_ruled_out=False,
            physical_time_or_gameplay_event_verified=False, MOD_integrated=False, in_game_verified=False))
    vm = None
    try:
        raw = (_project_path(ROOT / (EV + 'raw/80A8ABF6.bin'))).read_bytes()
        for offset in (0x20, 0x30, 0x38, 0x40, 0x48, 0x60):
            need(raw[offset:offset + 8] == bytes(8) and m.resource(raw, offset) is None,
                 'A previously absent serialized stream is present')
            report['raw_absent_members'].append(dict(pointer_offset=f'{offset:02X}', raw8_hex='00' * 8,
                interpretation='Absent in this concrete clip file; not a missing extraction and not proof about other active clips or procedural movement.'))
        frames = struct.unpack_from('<H', raw, 0x140)[0]
        need(frames == 24, 'Source frame count changed')
        payload, arrays, records, track = m.parse_vector(raw, 0x28, frames)
        need(payload == 5976, 'Source named vector moved')
        name_rows = m.typed(raw, 0x90, 4, 0x80800070)
        need(name_rows == [6336] and struct.unpack_from('<I', raw, name_rows[0])[0] == 0x2930A79C,
             'Actual named lookup changed')
        n = m.CurrentNativeIndex(m.IMAGE)
        stage3 = (_project_path(ROOT / 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin')).read_bytes()
        for f in (0x60DD60, 0x60F770, 0x51A9D0):
            need(sha(b''.join(n.image[a:b] for a, b, _ in n.groups[f])) == m.FUNCTION_SHA[f],
                 'Original named function changed')
        vm = m.NamedVectorVM(n)
        vm.load_source(raw, 1)
        for f, expected in ((0xD795B0, payload), (0xD795D0, 0x11C), (0xD795A0, 0x118), (0xD798D0, 0x90)):
            vm.execute(f, dict(RCX=vm.SOURCE + 0x10))
            need(vm.vm.reg_read(m.ux.UC_X86_REG_RAX) == vm.SOURCE + expected, 'Original source getter changed')
        scalar_request = vm.requests(vm.SOURCE + 0x118, 1)
        vector_request = vm.requests(vm.SOURCE + 0x11C, 1)
        need(scalar_request == bytes(2) and vector_request == bytes.fromhex('010000000000'), 'Actual source mask request changed')
        times = m.np.arange(47, dtype='<f4') * m.np.float32(.5)
        values = []
        for time in times:
            outputs = []
            for poison in (0x7FC0A5A5, 0xFFC05A5A):
                vm.execute(0x51A560, dict(RCX=vm.BUFFER, R8=frames), {'XMM1': [float(time), 0., 0., 0.]})
                vm.vm.mem_write(vm.BUFFER + 0x80, vector_request)
                vm.vm.mem_write(vm.OUTPUT, struct.pack('<I', poison) * 8)
                vm.output_writes = set()
                vm.capture = True
                try:
                    vm.execute(0x60DD60, dict(RCX=vm.SOURCE + payload, RDX=vm.BUFFER,
                                           R8=vm.BUFFER + 0x80, R9=vm.OUTPUT))
                finally:
                    vm.capture = False
                output = bytes(vm.vm.mem_read(vm.OUTPUT, 16))
                need(vm.output_writes == set(range(16)), 'Original output not fully written')
                outputs.append(output)
            need(outputs[0] == outputs[1], 'Prior output poison affects named vector')
            v = m.np.frombuffer(outputs[0], '<f4').copy()
            expected = m.codec.curved_linear(track, float(time), frames)
            error = float(m.np.max(m.np.abs(v - expected)))
            need(m.np.isfinite(v).all() and error <= 2e-7, 'Original named curve differs')
            values.append(v)
            report['samples'].append(dict(source_frame=float(time), output16_hex=outputs[0].hex(),
                pure_max_error=error, bytes_written=16, two_poison_exact_equal=True))
        values = m.np.asarray(values, dtype='<f4')[:, None, :]
        need(m.np.all(values == 0), 'Actual zero endpoint curve changed')
        output_path = out / '80A8ABF6.named_vector_source.npz'
        saved = dict(times_source_frames=times, named_vector_values=values,
            named_hashes=m.np.array([0x2930A79C], dtype='<u4'),
            source_scalar_request=m.np.frombuffer(scalar_request, 'u1').copy(),
            source_vector_request=m.np.frombuffer(vector_request, 'u1').copy())
        saved.update({f'raw_array_{r:02X}': a for r, a in arrays.items()})
        with output_path.open('xb') as f:
            m.np.savez_compressed(f, **saved)
        with m.np.load(output_path, allow_pickle=False) as z:
            need(set(z.files) == set(saved) and all(z[k].dtype == a.dtype and z[k].shape == a.shape and z[k].tobytes() == a.tobytes()
                                                  for k, a in saved.items()), 'NPZ round trip changed')
        for a, b in vm.code_ranges:
            a, b = a - m.BASE, b - m.BASE
            need(n.image[a:b] == stage3[a:b], 'Current original stages differ')
            report['functions'].append(dict(start=f'{a:08X}', end=f'{b:08X}', sha256=sha(n.image[a:b])))
        report.update(status='current_thunderclap_absent_auxiliary_and_original_named_vector_source_verified',
            output=rec(output_path), source=rec(_project_path(ROOT / (EV + 'raw/80A8ABF6.bin'))),
            named_vector=dict(payload_offset=5976, name_hash='2930A79C', name_row_offset=6336,
                semantic_name=None, samples=47, all_original_outputs_zero=True, zero_filled_by_harness=False,
                raw_arrays=records, endpoints=track['words'].tolist(), tangents=track['tangents'].tolist()),
            interpretation='This clip has no serialized raw30/38/40/48 auxiliary table/scalars/transforms or raw60 independent motion stream. Its remaining raw28 named vec4 is decoded from actual source. Other active clips, procedural motion and full runtime composition remain separate.',
            confirmed=dict(actual_absent_source_slots=True, current_original_named_codec_executed=True,
                all_primary_source_lanes_present_in_prior_receipt=True, complete_actual_runtime_pose_or_skill=False))
    except Exception as e:
        report.update(status='rejected', error=repr(e))
    finally:
        if vm is not None:
            report['execution'] = dict(instructions=vm.instruction_count, calls=dict(vm.calls),
                snapshot_reads=dict(vm.snapshot_reads), original_initializers=vm.initializer_records)
    dest = out / 'thunderclap_remaining_streams_contract.json'
    dest.write_text(json.dumps(report, indent=2, ensure_ascii=False, allow_nan=False) + '\n', 'utf-8')
    print(json.dumps(dict(report=rec(dest), status=report['status'])), flush=True)
    return 0 if report['status'] == 'current_thunderclap_absent_auxiliary_and_original_named_vector_source_verified' else 1


if __name__ == '__main__':
    sys.exit(main())
