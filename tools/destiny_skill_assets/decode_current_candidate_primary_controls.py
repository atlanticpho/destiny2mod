"""Decode only current 80A8A6AD primary serialized control lanes, without a VM.

This uses the frozen current pure evaluator, not the AD97 comparison harness.
Output is control data with explicit presence, never bone/skill/FP/TP poses.
Other present wrapper members are indexed and remain outside this decode scope.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
import sys

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[2]
sys.path[:0] = [str(_project_path(PROJECT / p)) for p in (
    'build/weapon-tools/python', 'tools/weapon_pipeline', 'tools/destiny_skill_assets/latest')]
import numpy as np
import current_control_codec as decoder
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import CurrentNativeIndex
from probe_current_native_schemas import declared_fields
from trace_player import resource

TAG = '80A8A6AD'
RAW_SHA = '054400444cffb4e41f772b881b05c2fbef71a5e140378abcc5c412819e78e0bb'
EXE_SHA = 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
TOOLS = {
    'tools/destiny_skill_assets/latest/current_control_codec.py': 'e919b5808a7b6e2f083e082e27160004bf658c2bb677eab3de2fe914991ddd43',
    'tools/destiny_skill_assets/latest/current_codec_primitives.py': '31a5185f8f79c715afee112b21318bec0edabbef1b60d3f62412f9f733966c96',
    'tools/weapon_pipeline/divinity_current_native_index.py': '5d2eec9b08621d2d901f8be2f2a47bd93dbe89ea114fff61e969837d5f9b6b87',
    'tools/weapon_pipeline/current_native_schema_index.py': '2a19f7459576c93f97a0978dd34cd6fb44673dac74a67d28fef3f116aa5840c3',
    'tools/destiny_skill_assets/latest/probe_current_native_schemas.py': 'b0a5a50e31c6c4e534b231e077c967c17d2b3bb7f4e375443fbc5700b6e585ec',
    'tools/destiny_skill_assets/latest/trace_action_graph.py': 'a33cbc1b33aa2c4bd1edf493e71398630b20b3c38c8629e22c056b0c04e34974',
    'tools/destiny_skill_assets/latest/trace_player.py': '3da2a6b8dc52f301f50feddc052fd945e52c8a92eeb1c25cd7e673e513455e96',
}


def need(value, reason):
    if not value:
        raise ValueError(reason)


def digest(path):
    h = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as f:
        for block in iter(lambda: f.read(1024 * 1024), b''):
            h.update(block)
    return h.hexdigest()


def ref(path):
    p = _project_path(Path(path)).resolve()
    return dict(path=str(p), sha256=digest(p), bytes=p.stat().st_size)


def array_record(a):
    a = np.ascontiguousarray(a)
    return dict(shape=list(a.shape), dtype=a.dtype.str,
                bytes=a.nbytes, sha256=hashlib.sha256(a.tobytes()).hexdigest())


def track_record(t, data):
    result = {k: v for k, v in t.items() if k not in ('words', 'times', 'tangents', 'range', 'offset')}
    for name in ('range', 'offset'):
        if name in t:
            result[name] = np.asarray(t[name]).tolist()
    for name, offset_name in (('words', 'word_offset'), ('times', 'time_offset'), ('tangents', 'tangent_offset')):
        if name not in t:
            continue
        a = np.ascontiguousarray(t[name])
        offset = t[offset_name]
        raw = data[offset:offset + a.nbytes]
        need(len(raw) == a.nbytes and raw == a.tobytes(), 'Track bytes differ from claimed original source extent')
        result[name] = dict(offset=offset, **array_record(a), raw_source_sha256=hashlib.sha256(raw).hexdigest())
    return result


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--source', type=Path, default=_project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010'))
    p.add_argument('--hash', default=TAG)
    p.add_argument('--out', type=Path, required=True)
    a = p.parse_args()
    need(a.hash.upper() == TAG, 'This task admits only the one SHA-pinned current candidate')
    need(not a.out.exists(), 'Use a new independent output directory')
    a.out.mkdir(parents=True)
    out = a.out / 'candidate_primary_controls_report.json'
    report = dict(status='started', tool=ref(__file__), hash=TAG, scope='primary_control_codecs_raw10_raw18_only',
                  native_vm_executed=False, old_decoder_executed=False, rejected=[])
    try:
        helpers = []
        for relative, expected in TOOLS.items():
            q = _project_path(PROJECT / relative)
            need(digest(q) == expected, 'Current helper differs: ' + relative)
            helpers.append(ref(q))
        prior_path = a.source / 'current_codec_followup/current_control_codec_probe.json'
        need(digest(prior_path) == '5c72540ab9225f3a54d9c7627f6302778e4b012c64c20b4384aa25285ad53a89', 'Prior current decoder evidence differs')
        prior = json.loads(prior_path.read_text('utf-8-sig'))
        need(prior['decoder_tool_sha256'] == TOOLS['tools/destiny_skill_assets/latest/current_control_codec.py'], 'Prior evidence decoder differs')
        need(TAG not in [r['hash'] for r in prior['files']], 'Prior evidence scope changed; review per-clip parity claim')
        lock_path = a.source / 'source_lock_extended.json'
        lock = json.loads(lock_path.read_text('utf-8-sig'))
        exe = _project_path(Path(lock['game_path'])) / 'destiny2.exe'
        need(lock['exe_sha256'] == EXE_SHA and digest(exe) == EXE_SHA, 'Current executable differs')
        raw_path = a.source / 'raw' / (TAG + '.bin')
        raw = raw_path.read_bytes()
        need(len(raw) == 7472 and hashlib.sha256(raw).hexdigest() == RAW_SHA, 'Current candidate raw differs')
        database = a.source / 'package_index.sqlite3'
        with sqlite3.connect(database.resolve().as_uri() + '?mode=ro', uri=True) as db:
            rows = db.execute('SELECT hash,class,type,subtype,size,package,entry_index,package_id,patch FROM entries WHERE hash=?', (int(TAG, 16),)).fetchall()
            h64 = db.execute('SELECT DISTINCT hash64,class FROM hash64 WHERE hash32=?', (int(TAG, 16),)).fetchall()
        need(len(rows) == 1 and rows[0][:5] == (int(TAG, 16), 0x80808BE0, 8, 0, 7472), 'Current candidate metadata is not unique/matching')
        need(h64 == [('565F9476F8DF0000', 0x80808BE0)], 'Current hash64 identity differs')
        n = CurrentNativeIndex(_project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
        need(prior['current_image']['sha256'] == n.sha256, 'Current image differs from prior decoder evidence')
        s = CurrentSchemaIndex(n)
        schemas = {}
        for h in ('80808BE0', '80808B1F', '80808B40', '80808B43', '80808B48', '80808B2A', '80808B4E'):
            row = s.schema(h)
            row['declared_fields'] = declared_fields(s, row)
            schemas[h] = row
        need(any(f['type_handle'] == '80808B1F' and f['byte_offset'] == 16 for f in schemas['80808BE0']['declared_fields']['fields']), 'Current embedded wrapper field differs')
        pointer_fields = [f for f in schemas['80808B1F']['declared_fields']['fields'] if f['byte_offset'] <= 0x50]
        members = []
        expected_members = {0x10: (0x80808B40, 408), 0x18: (0x80808B43, 1128),
                            0x20: None, 0x28: (0x80808B48, 4912), 0x30: (0x80808B2A, 5256),
                            0x38: (0x80808B4E, 5432), 0x40: (0x80808B4E, 5680),
                            0x48: (0x80808B43, 5936), 0x50: None, 0x58: None, 0x60: None}
        for f in pointer_fields:
            at = 16 + f['byte_offset']
            value = resource(raw, at)
            need(value == expected_members[at], 'Current wrapper member differs')
            member = dict(wrapper_field=f, raw_pointer_offset=at, raw_pointer_hex=raw[at:at + 8].hex(),
                          is_null=value is None, decoded_here=at in (0x10, 0x18))
            if value:
                member.update(target_type=f'{value[0]:08X}', target_value_offset=value[1])
                if at == 0x48:
                    member.update(codec_version=struct.unpack_from('<H', raw, value[1])[0],
                                  component_counts=list(struct.unpack_from('<3H', raw, value[1] + 2)),
                                  excluded_reason='Auxiliary lane maps/consumer contract not established by primary parse_clip; not remapped onto primary channels')
            members.append(member)

        clip = decoder.parse_clip(raw)
        need((clip['frames'], clip['model_nodes'], clip['channel_span'], clip['mode_raw']) == (30, 72, 72, 0), 'Current primary dimensions changed')
        need([(c['pointer_offset'], c['codec_class'], c['payload_offset'], c['version'], c['counts']) for c in clip['codecs']] ==
             [(16, '80808B40', 408, 3, [61, 17, 53]), (24, '80808B43', 1128, 1, [0, 44, 8])], 'Current primary codec structure differs')
        times = np.arange(2 * clip['frames'] - 1, dtype=np.float32) * np.float32(0.5)
        values, presence, samples = [], None, []
        for t in times:
            control, mask = decoder.evaluate_clip(clip, float(t))
            need(control.shape == (72, 8) and control.dtype == np.float32 and np.isfinite(control).all(), 'Primary control result is invalid')
            if presence is None:
                presence = mask
            need(np.array_equal(mask, presence), 'Presence changed across evaluations')
            values.append(control)
            samples.append(dict(time_source_frames=float(t), control=array_record(control)))
        controls = np.stack(values).astype(np.float32)
        absent = {name: np.flatnonzero(~presence[i]).astype(np.uint16) for i, name in enumerate(('scale', 'rotation', 'translation'))}
        need(all(v.tolist() == [0, 1, 2, 3, 4, 5, 6, 58, 59, 64, 65] for v in absent.values()), 'Current missing lane set differs')
        columns = {'scale': [7], 'rotation': [0, 1, 2, 3], 'translation': [4, 5, 6]}
        for i, component in enumerate(('scale', 'rotation', 'translation')):
            for channel in absent[component]:
                expected = np.array([1.] if component == 'scale' else ([0., 0., 0., 1.] if component == 'rotation' else [0., 0., 0.]), dtype=np.float32)
                need(np.all(controls[:, channel, columns[component]] == expected), 'Decoder missing-lane placeholder changed')
        counts = Counter(f"type{c['version']}_{t['component']}_{t['kind']}" for c in clip['codecs'] for t in c['tracks'])
        codecs = []
        for c in clip['codecs']:
            codecs.append({**{k: v for k, v in c.items() if k not in ('maps', 'tracks')},
                           'maps': [m.tolist() for m in c['maps']],
                           'tracks': [track_record(t, raw) for t in c['tracks']]})
        copied_raw = a.out / (TAG + '.source.bin')
        with copied_raw.open('xb') as f:
            f.write(raw)
        npz_path = a.out / (TAG + '.primary_controls.npz')
        arrays = dict(times=times, pure_controls=controls, presence=presence,
                      channel_indices=np.arange(72, dtype=np.uint16),
                      source_frame_count=np.array([30], dtype=np.uint16), mode_raw=np.array([0], dtype=np.uint16),
                      absent_scale_channels=absent['scale'], absent_rotation_channels=absent['rotation'],
                      absent_translation_channels=absent['translation'])
        with npz_path.open('xb') as f:
            np.savez_compressed(f, **arrays)
        with np.load(npz_path, allow_pickle=False) as reread:
            need(set(reread.files) == set(arrays) and all(np.array_equal(reread[k], v) for k, v in arrays.items()), 'NPZ readback differs')
        need(not any(name.startswith(('unicorn', 'probe_candidate_control_clip', 'probe_current_control_codec', 'native_codec')) for name in sys.modules), 'A native/old candidate harness was unexpectedly imported')
        report.update(status='primary_controls_decoded', source=ref(raw_path), copied_source=ref(copied_raw),
            current_exe=ref(exe), current_image=ref(n.path), source_lock=ref(lock_path),
            current_package_index=ref(database), package_index_row=dict(zip(
                ('hash', 'class', 'type', 'subtype', 'bytes', 'package', 'entry_index', 'package_id', 'metadata_patch'), rows[0])),
            hash64_raw=h64[0][0], physical_payload_block_patch_resolution_verified_here=False,
            helpers=helpers, prior_decoder_evidence=ref(prior_path),
            prior_evidence_is_generic_codec_coverage_not_this_clip_native_parity=True,
            source_schemas=schemas, wrapper_members=members,
            clip=dict(frames=30, model_nodes=72, channel_span=72, mode_raw=0, mode_semantics_verified=False,
                      base_or_additive_combination_verified=False, codecs=codecs),
            track_counts=dict(counts), output=ref(npz_path), arrays={k: array_record(v) for k, v in arrays.items()},
            samples=samples, sample_times_unit='serialized_source_frames; FPS/seconds not assigned',
            sample_count=len(times), component_presence_counts=presence.sum(axis=1).tolist(),
            presence_component_order=['scale', 'rotation', 'translation'],
            control_columns=['rotation_x', 'rotation_y', 'rotation_z', 'rotation_w', 'translation_x', 'translation_y', 'translation_z', 'scale'],
            absent_channel_indices={k: v.tolist() for k, v in absent.items()},
            missing_lane_values_are_decoder_placeholders_not_source_data=True,
            missing_lane_placeholder_values=dict(rotation=[0., 0., 0., 1.], translation=[0., 0., 0.], scale=[1.]),
            rig_input_contract='Read only lanes with presence=true. Supply absent lanes from separately proven native rig base buffer; channel index is not a bone index.',
            boundaries=dict(native_per_clip_numeric_parity_verified=False, auxiliary_members_decoded=False,
                            complete_clip_output_verified=False, shared_buffer_rig_base_verified=False,
                            controls_are_bone_poses=False, coordinate_axes_verified=False, units_verified=False,
                            fps_verified=False, skill_binding_verified=False, pulse_active_selection_verified=False,
                            phase_binding_verified=False, first_person_identity_verified=False,
                            third_person_identity_verified=False, native_accepted_skill_sample=False,
                            blockbench_exported=False, runtime_assets_written=False))
    except Exception as exc:
        report['status'] = 'refused'
        report['rejected'].append(type(exc).__name__ + ': ' + str(exc))
        raise
    finally:
        out.write_text(json.dumps(report, ensure_ascii=False, allow_nan=False, indent=2) + '\n', 'utf-8')
        print(json.dumps(dict(report=str(out.resolve()), status=report['status'], report_sha256=digest(out),
                              sample_count=report.get('sample_count'), rejected=report['rejected']), ensure_ascii=False))


if __name__ == '__main__':
    main()
