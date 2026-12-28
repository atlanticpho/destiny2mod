"""Decode current A6AD raw+48 type1 tracks by component/source ordinal only.

This standalone unmapped parser reuses frozen current evaluation mathematics.
It does not import primary channel maps, invent auxiliary maps, execute native
code, solve bones, or assign camera/skill/release/FPS semantics.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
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
from trace_player import resource

TAG = '80A8A6AD'
RAW_SHA = '054400444cffb4e41f772b881b05c2fbef71a5e140378abcc5c412819e78e0bb'
TOOLS = {
    'tools/destiny_skill_assets/latest/current_control_codec.py': 'e919b5808a7b6e2f083e082e27160004bf658c2bb677eab3de2fe914991ddd43',
    'tools/destiny_skill_assets/latest/current_codec_primitives.py': '31a5185f8f79c715afee112b21318bec0edabbef1b60d3f62412f9f733966c96',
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


def arr_record(value):
    a = np.ascontiguousarray(value)
    return dict(shape=list(a.shape), dtype=a.dtype.str, bytes=a.nbytes,
                sha256=hashlib.sha256(a.tobytes()).hexdigest())


def parse_unmapped_type1(data, pointer_offset, frames):
    """Parse encoded tracks without consulting any channel-map field.

    ``track`` is only the ordinal within its own component. The result is
    accepted by current_control_codec.evaluate, which does not require a map.
    No ``channel`` member is created. Full original array ownership is required.
    """
    target = resource(data, pointer_offset)
    need(target is not None and target[0] == 0x80808B43, 'Expected an actual current type1 codec target')
    payload = target[1]
    version, ns, nr, nt = struct.unpack_from('<4H', data, payload)
    need(version == 1 and max(ns, nr, nt) <= 512 and 1 <= frames <= 10000,
         'Unmapped type1 dimensions outside admitted bounds')
    arrays, records = {}, []
    for relative, stride, cls, fmt, dtype, label in (
        (16, 2, 0x80800006, 'h', '<i2', 'dense_i16'),
        (32, 2, 0x80800006, 'h', '<i2', 'curve_i16'),
        (48, 1, 0x80800009, 'B', 'u1', 'time_u8'),
        (64, 1, 0x80800009, 'B', 'u1', 'tangent_u8'),
        (80, 4, 0x8080000F, 'f', '<f4', 'range_f32'),
        (96, 4, 0x8080000F, 'f', '<f4', 'offset_f32'),
        (112, 2, 0x80800006, 'h', '<i2', 'selectors_i16'),
    ):
        value, record = decoder.array(data, payload + relative, stride, cls, fmt)
        arrays[relative] = value.astype(dtype)
        start = record['data_offset']
        need(start is not None and data[start:start + arrays[relative].nbytes] == arrays[relative].tobytes(),
             'Original encoded array bytes differ from typed values')
        records.append(dict(relative_offset=relative, label=label, **record,
                            **arr_record(arrays[relative])))
    need(len(arrays[112]) == ns + nr + nt + 1, 'Unmapped selector count differs')
    need(len(arrays[80]) == len(arrays[96]) == ns + nt, 'Unmapped parameter count differs')
    consumed = {16: [], 32: [], 48: [], 64: []}
    tracks, selector = [], 0
    record_by_relative = {r['relative_offset']: r for r in records}
    for component, count, width, tangent_width in zip(
        ('scale', 'rotation', 'translation'), (ns, nr, nt), (1, 3, 3), (1, 4, 3)):
        for ordinal in range(count):
            start = int(arrays[112][selector])
            selector += 1
            need(start != 0, 'Zero source selector has no verified unmapped layout')
            t = dict(version=1, component=component, track=ordinal, source_track_ordinal=ordinal,
                     selector_raw=start, selector_offset=record_by_relative[112]['data_offset'] + 2 * (selector - 1),
                     kind='dense' if start < 0 else 'curve')
            if component != 'rotation':
                parameter = ordinal if component == 'scale' else ns + ordinal
                t.update(range=np.float32(arrays[80][parameter]), offset=np.float32(arrays[96][parameter]),
                         parameter_ordinal=parameter)
            base = abs(start) - 1
            if start < 0:
                size = frames * width
                t['words'] = decoder.slice_checked(arrays[16], base, size, 'Unmapped dense samples').reshape(frames, width)
                t['word_offset'] = record_by_relative[16]['data_offset'] + base * 2
                consumed[16].append((base, base + size))
            else:
                ti, tangent, segments = map(int, decoder.slice_checked(arrays[32], base, 3, 'Unmapped curve header'))
                need(0 < segments <= 4096 and ti >= 0 and tangent >= 0, 'Unmapped curve header bounds differ')
                size = (segments + 1) * width
                t['words'] = decoder.slice_checked(arrays[32], base + 3, size, 'Unmapped curve endpoints').reshape(segments + 1, width)
                t['times'] = decoder.slice_checked(arrays[48], ti, segments, 'Unmapped curve time deltas')
                t['tangents'] = decoder.slice_checked(arrays[64], tangent, segments * tangent_width,
                                                    'Unmapped curve tangents').reshape(segments, tangent_width)
                need(np.all(t['times'] != 0) and int(t['times'].astype(np.int64).sum()) == frames - 1,
                     'Actual auxiliary curve time coverage does not match the source frame extent')
                t.update(word_offset=record_by_relative[32]['data_offset'] + (base + 3) * 2,
                         time_offset=record_by_relative[48]['data_offset'] + ti,
                         tangent_offset=record_by_relative[64]['data_offset'] + tangent,
                         curve_header_offset=record_by_relative[32]['data_offset'] + base * 2,
                         curve_header_raw=[ti, tangent, segments], segment_count=segments)
                consumed[32].append((base, base + 3 + size))
                consumed[48].append((ti, ti + segments))
                consumed[64].append((tangent, tangent + segments * tangent_width))
            need('channel' not in t, 'Source ordinal must not be assigned to a primary control')
            tracks.append(t)
    ownership = []
    for relative, ranges in consumed.items():
        indices = sorted(i for start, end in ranges for i in range(start, end))
        need(indices == list(range(len(arrays[relative]))),
             f'Unmapped tracks do not exactly and uniquely cover original array +{relative:X}')
        ownership.append(dict(relative_offset=relative, element_count=len(arrays[relative]),
                              track_ranges=[list(r) for r in ranges], exact_unique_coverage=True))
    return dict(pointer_offset=pointer_offset, payload_offset=payload, codec_class='80808B43',
                version=1, frames=frames, counts=[ns, nr, nt], arrays=arrays,
                array_records=records, tracks=tracks, ownership=ownership,
                final_selector_raw=int(arrays[112][-1]), final_selector_semantics_verified=False,
                channel_maps_read=False, channel_indices_assigned=False)


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--source', type=Path, default=_project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010'))
    p.add_argument('--out', type=Path, required=True)
    a = p.parse_args()
    need(not a.out.exists(), 'Use a new independent output directory')
    a.out.mkdir(parents=True)
    out = a.out / 'candidate_auxiliary_tracks_report.json'
    report = dict(status='started', tool=ref(__file__), hash=TAG,
                  native_vm_executed=False, old_decoder_executed=False, rejected=[])
    try:
        helpers = []
        for relative, expected in TOOLS.items():
            path = _project_path(PROJECT / relative)
            need(digest(path) == expected, 'Frozen current helper differs: ' + relative)
            helpers.append(ref(path))
        source = a.source / 'raw' / (TAG + '.bin')
        raw = source.read_bytes()
        need(len(raw) == 7472 and hashlib.sha256(raw).hexdigest() == RAW_SHA, 'Actual current A6AD source differs')
        database = a.source / 'package_index.sqlite3'
        with sqlite3.connect(database.resolve().as_uri() + '?mode=ro', uri=True) as db:
            rows = db.execute('SELECT class,type,subtype,size,package,entry_index,package_id,patch FROM entries WHERE hash=?', (int(TAG, 16),)).fetchall()
        need(len(rows) == 1 and rows[0][:4] == (0x80808BE0, 8, 0, 7472), 'Candidate current source metadata differs/ambiguous')
        primary_report = _project_path(PROJECT / 'build/current-pulse-candidate-controls-20261010/run2/candidate_primary_controls_report.json')
        need(digest(primary_report) == '8711523c13ff37c0ecc2fc174cd96e812c5d1e563096fc2324879cb08715d8b6', 'Frozen primary wrapper evidence differs')
        prior = json.loads(primary_report.read_text('utf-8'))
        member = next(r for r in prior['wrapper_members'] if r['raw_pointer_offset'] == 0x48)
        need((member['target_type'], member['target_value_offset'], member['component_counts']) == ('80808B43', 5936, [2, 2, 2]), 'Prior actual auxiliary pointer differs')
        frames = struct.unpack_from('<H', raw, 0x140)[0]
        need(frames == 30, 'Actual source frame extent changed')
        clip = parse_unmapped_type1(raw, 0x48, frames)
        need((clip['payload_offset'], clip['counts']) == (5936, [2, 2, 2]), 'Actual auxiliary dimensions changed')
        times = np.arange(2 * frames - 1, dtype=np.float32) * np.float32(0.5)
        arrays = dict(times=times)
        components, track_reports = {}, []
        for component, width in (('scale', 1), ('rotation', 4), ('translation', 3)):
            tracks = [t for t in clip['tracks'] if t['component'] == component]
            values = np.empty((len(times), len(tracks), width), dtype=np.float32)
            for sample, time in enumerate(times):
                for ordinal, track in enumerate(tracks):
                    value = decoder.evaluate(track, float(time), frames)
                    need(value.shape == (width,) and np.isfinite(value).all(), 'Unmapped evaluated value is invalid')
                    values[sample, ordinal] = value
            arrays[component + '_values'] = values
            arrays[component + '_track_ordinals'] = np.arange(len(tracks), dtype=np.uint16)
            components[component] = dict(track_count=len(tracks), sample_values=arr_record(values),
                                          track_index_meaning='source ordinal within this component only')
        for record in clip['array_records']:
            arrays['raw_' + record['label']] = clip['arrays'][record['relative_offset']]
        for track in clip['tracks']:
            label = track['component'] + '_' + str(track['source_track_ordinal'])
            r = {k: v for k, v in track.items() if k not in ('words', 'times', 'tangents', 'range', 'offset')}
            for parameter in ('range', 'offset'):
                if parameter in track:
                    r[parameter] = float(track[parameter])
            for name, offset_name in (('words', 'word_offset'), ('times', 'time_offset'), ('tangents', 'tangent_offset')):
                if name not in track:
                    continue
                value = np.ascontiguousarray(track[name])
                start = track[offset_name]
                need(raw[start:start + value.nbytes] == value.tobytes(), 'Unmapped track original byte extent differs')
                arrays[label + '_' + name] = value
                r[name] = dict(offset=start, **arr_record(value))
            r.update(primary_control_index=None, bone_index=None, consumer_role=None)
            track_reports.append(r)
        npz_path = a.out / (TAG + '.auxiliary_unmapped_tracks.npz')
        with npz_path.open('xb') as f:
            np.savez_compressed(f, **arrays)
        with np.load(npz_path, allow_pickle=False) as z:
            need(set(z.files) == set(arrays) and all(np.array_equal(z[k], v) for k, v in arrays.items()), 'Saved unmapped NPZ differs')
        need(not any(name.startswith(('unicorn', 'probe_candidate_control_clip', 'probe_current_control_codec', 'native_codec')) for name in sys.modules), 'Unexpected native/old harness import')
        report.update(status='auxiliary_unmapped_tracks_decoded', source=ref(source),
            current_package_index=ref(database), unique_source_index_row=rows[0],
            frozen_wrapper_evidence=ref(primary_report), current_helpers=helpers,
            actual_pointer=dict(raw_offset=0x48, raw_pointer_hex=raw[0x48:0x50].hex(),
                                target_class='80808B43', target_value_offset=5936),
            frame_extent=frames, sample_count=len(times), sample_time_unit='source frame parameter only; FPS/seconds unknown',
            codec={k: v for k, v in clip.items() if k not in ('arrays', 'tracks')},
            tracks=track_reports, components=components, output=ref(npz_path),
            output_arrays={k: arr_record(v) for k, v in arrays.items()},
            sample_hashes=[dict(time=float(t), values={component: hashlib.sha256(arrays[component + '_values'][i].tobytes()).hexdigest()
                                                      for component in components}) for i, t in enumerate(times)],
            interpretation=dict(source_track_ordinals_are_primary_control_indices=False,
                                source_track_ordinals_are_bone_indices=False,
                                primary_A8_to_F8_maps_read=False, identity_remapping_used=False,
                                shared_buffer_combination_verified=False, consumer_verified=False,
                                camera_semantics_verified=False, release_semantics_verified=False,
                                skill_binding_verified=False, phase_binding_verified=False,
                                first_person_identity_verified=False, third_person_identity_verified=False,
                                fps_verified=False, native_per_clip_numeric_parity_verified=False,
                                native_accepted_skill_sample=False, runtime_assets_written=False,
                                blockbench_exported=False))
    except Exception as exc:
        report['status'] = 'refused'
        report['rejected'].append(type(exc).__name__ + ': ' + str(exc))
        raise
    finally:
        out.write_text(json.dumps(report, ensure_ascii=False, allow_nan=False, indent=2) + '\n', 'utf-8')
        print(json.dumps(dict(report=str(out.resolve()), status=report['status'], sha256=digest(out),
                              sample_count=report.get('sample_count'), rejected=report['rejected']), ensure_ascii=False))


if __name__ == '__main__':
    main()
