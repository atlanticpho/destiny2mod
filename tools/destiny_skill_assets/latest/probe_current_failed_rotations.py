"""Bounded current-byte investigation of five old rotation-norm rejections.

This does not execute the old backend or relax any assertion. It reproduces
the documented old mathematical test locally, then calls original current
curve and normalization instructions on actual bounded source arrays. Neither
operation proves the complete decoder, runtime type bridge, rig or a skill.
"""
import argparse
import json
from pathlib import Path
import re
import sqlite3
import struct

import numpy as np

import probe_current_clip_codec as frozen
import current_codec_primitives as current


TOOL_SHA = '5def39fce96477cfbc0db0b60e5b7b2bd383977dd733aa986c58bf79d7502b8b'
MATH_SHA = '31a5185f8f79c715afee112b21318bec0edabbef1b60d3f62412f9f733966c96'
TAGS = ('80A8A137', '80A8A31F', '80A8A4F8', '80A8A7A8', '80A8B8AC')
LAYOUT = ((16, 2, 0x80800006), (32, 2, 0x80800006), (48, 1, 0x80800009),
          (64, 1, 0x80800009), (80, 4, 0x8080000F), (96, 4, 0x8080000F), (112, 2, 0x80800006))


def legacy_packed_formula(words):
    """Static reproduction of old formula; never imports/executes old kernel."""
    words = np.asarray(words, dtype=np.uint16)
    signed = words.view(np.int16).astype(float)
    w, y = signed[:, 0] / 32767., signed[:, 2] / 32767.
    x = (words[:, 1] & 65534).astype(np.uint16).view(np.int16).astype(float) / 32766.
    z = np.sqrt(np.maximum(0., 1. - w*w - x*x - y*y)) * np.where(words[:, 1] & 1, -1., 1.)
    return np.stack([x, y, z, w], axis=1)


def legacy_curve_formula(words, deltas, tangents, frames):
    endpoints = legacy_packed_formula(words)
    times = np.r_[0, np.cumsum(deltas.astype(np.int64))]
    result = np.empty((frames, 4))
    for j in range(len(deltas)):
        a, z = map(int, times[j:j + 2])
        u = np.arange(z - a + 1, dtype=float)[:, None] / (z - a)
        delta = endpoints[j + 1] - endpoints[j]
        v0, v1 = (tangents[j].astype(int) >> 4) - 7, (tangents[j].astype(int) & 15) - 7
        m0, m1 = delta + v0 * np.abs(v0) * (.3 / 49.), delta + v1 * np.abs(v1) * (.3 / 49.)
        result[a:z + 1] = ((2*u**3 - 3*u*u + 1)*endpoints[j] + (u**3 - 2*u*u + u)*m0
                          + (-2*u**3 + 3*u*u)*endpoints[j + 1] + (u**3 - u*u)*m1)
    return result


def parse_track(data, arrays, ns, track, frames):
    selector_offset = arrays[112][ns + track]
    start = struct.unpack_from('<h', data, selector_offset)[0]
    if start <= 0:
        if start == 0:
            raise ValueError('Zero selector is outside the verified path')
        first, last = -start - 1, -start - 1 + frames * 3
        if not 0 <= first < last <= len(arrays[16]):
            raise ValueError('Dense rotation extent outside declared array')
        words = np.array(struct.unpack_from('<' + str(frames * 3) + 'H', data, arrays[16][first])).reshape(frames, 3)
        raw = legacy_packed_formula(words)
        return dict(kind='dense', track=track, selector_raw=start, selector_offset=selector_offset,
                    legacy_min_raw_norm=float(np.linalg.norm(raw, axis=1).min())), None
    index = start - 1
    if not 0 <= index < len(arrays[32]) - 2:
        raise ValueError('Curve header outside declared array')
    offset = arrays[32][index]
    ti, tangent, count = struct.unpack_from('<3H', data, offset)
    if not 0 < count <= 4096 or index + 3 + (count + 1)*3 > len(arrays[32]):
        raise ValueError('Curve endpoints outside declared array')
    if ti + count > len(arrays[48]) or tangent + count*4 > len(arrays[64]):
        raise ValueError('Curve times/tangents outside declared arrays')
    words = np.array(struct.unpack_from('<' + str((count + 1)*3) + 'H', data, offset + 6), dtype=np.uint16).reshape(count + 1, 3)
    deltas = np.array([data[o] for o in arrays[48][ti:ti + count]], dtype=np.uint8)
    tangents = np.array([data[o] for o in arrays[64][tangent:tangent + count*4]], dtype=np.uint8).reshape(count, 4)
    if np.any(deltas == 0) or int(deltas.astype(np.int64).sum()) != frames - 1:
        raise ValueError('Curve time coverage does not match finite frame extent')
    legacy = legacy_curve_formula(words, deltas, tangents, frames)
    norms = np.linalg.norm(legacy, axis=1)
    low = np.flatnonzero(norms <= .8).tolist()
    meta = dict(kind='curved', track=track, selector_raw=start, selector_offset=selector_offset,
        curve_offset=offset, endpoint_offset=offset + 6, time_offset=arrays[48][ti],
        tangent_offset=arrays[64][tangent], segment_count=count, legacy_min_raw_norm=float(norms.min()),
        legacy_min_frame=int(norms.argmin()), legacy_frames_at_or_below_old_threshold=low)
    return meta, dict(words=words, deltas=deltas, tangents=tangents, legacy=legacy)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    out = args.out.resolve()
    if frozen.sha(Path(frozen.__file__).read_bytes()) != TOOL_SHA or frozen.sha(Path(current.__file__).read_bytes()) != MATH_SHA:
        raise ValueError('Frozen current primitive tool/math fingerprint differs')
    lock = frozen.read(out / 'source_lock_extended.json')
    primitive_report = frozen.read(out / 'current_clip_codec_probe.json')
    if lock['exe_sha256'] != frozen.EXE_SHA or primitive_report['analysis_tool_sha256'] != TOOL_SHA:
        raise ValueError('Current executable/report association differs')
    native = frozen.CurrentNativeIndex(frozen.IMAGE)
    if primitive_report['current_image']['sha256'] != native.sha256:
        raise ValueError('Current image differs from frozen primitive report')
    vm = frozen.BoundedVM(native)
    unresolved = {row['hash']: row['error'] for row in frozen.read(out / 'decoded_controls/unresolved.json')}
    database = sqlite3.connect((out / 'package_index.sqlite3').as_uri() + '?mode=ro', uri=True)
    files, rejected = [], []
    all_comparisons = []
    for tag in TAGS:
        record = dict(hash=tag, prior_decoder_error=unresolved.get(tag), status='rejected_before_native_sampling')
        try:
            data = (out / 'raw' / (tag + '.bin')).read_bytes()
            entry = database.execute('SELECT class,size,package,entry_index,package_id,patch FROM entries WHERE hash=?',
                (int(tag, 16),)).fetchall()
            if len(entry) != 1 or entry[0][0] != 0x80808BE0 or entry[0][1] != len(data):
                raise ValueError('Source package class/size is ambiguous or differs')
            if len(data) < 0x198 or struct.unpack_from('<Q', data)[0] != len(data):
                raise ValueError('Source size/header mismatch')
            frames, nodes, span, mode = struct.unpack_from('<4H', data, 0x140)
            if not 1 <= frames <= 10000 or not 1 <= nodes <= 512 or not 1 <= span <= 512:
                raise ValueError('Source dimensions outside verified bounds')
            cls, codec = frozen.resource(data, 24)
            version, ns, nr, nt = struct.unpack_from('<4H', data, codec)
            if cls != 0x80808B43 or version != 1:
                raise ValueError('Failed dynamic payload is outside current codec1 evidence')
            arrays, metadata = {}, []
            for relative, stride, array_class in LAYOUT:
                meta, offsets = frozen.array_record(data, codec + relative, stride, array_class)
                arrays[relative] = offsets
                metadata.append(meta)
            if len(arrays[112]) != ns + nr + nt + 1 or len(arrays[80]) != ns + nt or len(arrays[96]) != ns + nt:
                raise ValueError('Codec selector/range counts differ from header')
            rotation_map, map_offsets = frozen.array_record(data, 0xE8, 2, 0x8080000A)
            channels = [struct.unpack_from('<H', data, off)[0] for off in map_offsets]
            if len(channels) != nr or len(set(channels)) != nr or any(c >= span for c in channels):
                raise ValueError('Rotation map extent/range/uniqueness differs')
            match = re.search(r'\((\d+), (\d+), np\.float64\(([^)]+)\)', unresolved.get(tag, ''))
            if match is None or int(match[1]) != codec:
                raise ValueError('Recorded legacy failure payload cannot be reproduced')
            recorded_track, recorded_norm = int(match[2]), float(match[3])
            tracks, selected = [], []
            for track in range(nr):
                track_meta, source = parse_track(data, arrays, ns, track, frames)
                track_meta['channel_raw'] = channels[track]
                track_meta['old_global_one_based_track'] = ns + track + 1
                tracks.append(track_meta)
                if track_meta['legacy_min_raw_norm'] <= .8:
                    if source is None:
                        raise ValueError('A low-norm dense path is outside this curve investigation')
                    selected.append((track_meta, source))
            if not selected or selected[0][0]['old_global_one_based_track'] != recorded_track:
                raise ValueError('First rejected rotation track differs from recorded old assertion')
            legacy_error = abs(selected[0][0]['legacy_min_raw_norm'] - recorded_norm)
            if legacy_error > 1e-12:
                raise ValueError('Reproduced old assertion norm differs')
            record.update(source_sha256=frozen.sha(data), bytes=len(data), source_class='80808BE0',
                package=entry[0][2], entry_index=entry[0][3], package_id=entry[0][4], patch=entry[0][5],
                frames=frames, model_nodes=nodes, channel_span=span, mode_raw=mode,
                dynamic_payload_offset=codec, codec_class=f'{cls:08X}', codec_version_raw=version,
                counts=[ns, nr, nt], array_records=metadata, rotation_map=rotation_map,
                all_rotation_track_screening=tracks, legacy_recorded_min_norm=recorded_norm,
                legacy_failure_reproduction_error=legacy_error, legacy_failure_reproduced=True,
                selected_track_count=len(selected), selected_source_segments=[], comparisons=[])
            vm.load_source(data)
            vm.execute(0xD7A2E0, dict(RCX=vm.SOURCE + 16))
            if vm.vm.reg_read(frozen.ux.UC_X86_REG_RAX) != vm.SOURCE + codec:
                raise ValueError('Original current source getter differs from raw payload pointer')
            record['current_source_getter_sample_parity_verified'] = True
            for track_meta, source in selected:
                words, deltas, tangents = source['words'], source['deltas'], source['tangents']
                record['selected_source_segments'].append(dict(**track_meta, packed_endpoint_words=words.tolist(),
                    endpoint_raw_hex=data[track_meta['endpoint_offset']:track_meta['endpoint_offset'] + words.size*2].hex(),
                    time_deltas=deltas.tolist(), tangent_bytes=tangents.tolist()))
                for time in sorted(set([float(i) for i in range(frames)] + [.5, (frames - 1)/2. + .25])):
                    vm.context(time, frames)
                    vm.execute(0x610470, dict(RCX=vm.BUFFER, RDX=len(deltas),
                        R8=vm.SOURCE + track_meta['endpoint_offset'], R9=vm.SOURCE + track_meta['time_offset']),
                        stack_args=[vm.SOURCE + track_meta['tangent_offset'], vm.BUFFER + 0x100, 0, 0])
                    if vm.vm.reg_read(frozen.ux.UC_X86_REG_RAX) & 255 != 1:
                        raise ValueError('Original current curve function rejected bounded source')
                    raw = vm.output()
                    expected_raw = current.curved_rotation_raw(words, deltas, tangents, time, frames)
                    output = vm.normalized(raw)
                    expected_output = current.normalize_quaternion(expected_raw)
                    raw_error, normalized_error = float(np.max(np.abs(raw - expected_raw))), float(np.max(np.abs(output - expected_output)))
                    norm_error = abs(float(np.linalg.norm(output)) - 1.)
                    if not np.isfinite(raw).all() or not np.isfinite(output).all() or max(raw_error, normalized_error, norm_error) > 1e-5:
                        raise ValueError('Current byte/math finite rotation parity differs')
                    legacy = source['legacy'][int(time)] if time.is_integer() else None
                    comparison = dict(hash=tag, track=track_meta['track'], channel_raw=track_meta['channel_raw'],
                        time_in_frames=time, current_byte_raw_xyzw=raw.tolist(), current_math_raw_xyzw=expected_raw.tolist(),
                        current_byte_raw_norm=float(np.linalg.norm(raw)), current_raw_max_error=raw_error,
                        current_byte_normalized_xyzw=output.tolist(), current_math_normalized_xyzw=expected_output.tolist(),
                        current_normalized_max_error=normalized_error, current_normalized_norm_error=norm_error,
                        legacy_formula_raw_xyzw=legacy.tolist() if legacy is not None else None,
                        legacy_formula_raw_norm=float(np.linalg.norm(legacy)) if legacy is not None else None,
                        legacy_formula_to_current_raw_max_error=float(np.max(np.abs(raw - legacy))) if legacy is not None else None,
                        complete_decoder_equivalence_verified=False)
                    record['comparisons'].append(comparison)
                    all_comparisons.append(comparison)
            record['status'] = 'old_norm_rejection_reproduced_current_curve_and_normalization_sampled'
        except (ValueError, IndexError, struct.error, RuntimeError, frozen.unicorn.UcError) as error:
            record['rejection'] = type(error).__name__ + ': ' + str(error)
            rejected.append(dict(hash=tag, reason=record['rejection']))
        files.append(record)
    database.close()
    passed = [record for record in files if record['status'].startswith('old_norm_rejection')]
    low_samples = [row for row in all_comparisons if row['current_byte_raw_norm'] <= .8]
    report = dict(schema_version=1, status='bounded_current_curve_evidence_for_five_legacy_norm_rejections',
        analysis_tool_sha256=frozen.sha(Path(__file__).read_bytes()),
        evidence_inputs={str(path.relative_to(frozen.PROJECT)).replace('\\', '/'): frozen.sha(path.read_bytes()) for path in
            (Path(frozen.__file__), Path(current.__file__), frozen.PROJECT / 'tools/destiny_skill_assets/native_codec.py',
             out / 'source_lock_extended.json', out / 'decoded_controls/unresolved.json', out / 'current_clip_codec_probe.json')},
        current_image=primitive_report['current_image'], executable_sha256=frozen.EXE_SHA,
        executable_version=lock['exe_version'], files=files, rejections=rejected,
        statistics=dict(requested_files=len(TAGS), current_byte_sampled_files=len(passed), rejected_files=len(rejected),
            selected_rotation_tracks=sum(r.get('selected_track_count', 0) for r in passed), comparisons=len(all_comparisons),
            original_current_byte_raw_norm_at_or_below_old_threshold_samples=len(low_samples),
            minimum_current_byte_raw_norm=min((r['current_byte_raw_norm'] for r in all_comparisons), default=None),
            maximum_current_raw_math_error=max((r['current_raw_max_error'] for r in all_comparisons), default=None),
            maximum_current_normalized_math_error=max((r['current_normalized_max_error'] for r in all_comparisons), default=None),
            maximum_current_normalized_norm_error=max((r['current_normalized_norm_error'] for r in all_comparisons), default=None)),
        vm=dict(engine='Unicorn', version=frozen.unicorn.__version__, capstone_version=frozen.capstone.__version__,
            function_entry_counts=dict(vm.functions_seen), instruction_count=vm.instruction_count,
            observed_call_sites=dict(vm.calls), original_current_bytes_only=True,
            original_function_provenance=primitive_report['functions'], native_cookie_checker_executed_without_stub=True,
            normalization_block_rva_bounds=[f'{v:08X}' for v in frozen.NORMALIZE_BLOCK],
            source_memory_read_only=True, source_array_extent_checks=True, dynamic_cache_fabricated=False,
            reference_tolerance=1e-5, legacy_recorded_norm_tolerance=1e-12),
        interpretation=[
            'Each prior failure is reproduced by the exact locally copied old raw curve formula and its recorded first rejected track; the old module is not imported or executed.',
            'Low raw curve norm is present in actual current610470 output on bounded source inputs. Current16C3666..16C36D4 instructions normalize these sampled results to finite unit quaternions.',
            'This is evidence that the old raw-norm threshold rejects these source curves before its mathematical normalization; it does not establish complete source-to-runtime dispatch or complete clip correctness.',
            'The old global assertion, old decoder, NPZ files, guards and shared kernel remain unchanged. No skill animation, retarget or runtime export is produced.',
        ],
        rejected_or_unconfirmed=[
            'Whole51AD70 and whole16C3510 remain unexecuted because runtime cache/type initialization is unavailable; no fake initialization is supplied.',
            'Only low-norm curved rotation tracks are current-byte sampled here; other rotations, constant payloads, scale and translation paths are not validated by this report.',
            'Original game execution, complete codec equality, control/root solve, ability binding, FPS, event timing, view and multiplayer animation are unverified.',
        ],
        confirmed=dict(all_five_prior_failures_reproduced=len(passed) == 5,
            all_five_current_curve_and_normalization_sample_parity_verified=len(passed) == 5,
            current_raw_curve_norm_below_old_threshold_verified=bool(low_samples),
            native_primitive_vm_executed=bool(all_comparisons), native_full_decoder_executed=False,
            original_decoder_equivalence_verified=False, complete_codec1_decoder_equivalence_verified=False,
            current_runtime_input_type_bridge_verified=False, control_pose_solver_verified=False, pose_solver=False,
            skill_binding_verified=False, first_person_retarget_verified=False, third_person_retarget_verified=False,
            old_backend_executed=False, old_decoder_or_assertions_modified=False, old_npz_modified=False,
            host_game_execution=False, host_dll_loading=False, dynamic_cache_fabricated=False, raw_skill_animation_exports=0))
    (out / 'current_failed_rotation_probe.json').write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(report['statistics']), '; complete decoder false; solver false')


if __name__ == '__main__':
    main()
