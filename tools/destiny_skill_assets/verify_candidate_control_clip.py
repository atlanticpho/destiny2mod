"""Read-only verification of the SHA-frozen 80A8AD97 control experiment.

No Unicorn/native VM, game, DLL, exporter or old decoder is imported/executed.
All positive samples are recomputed with the frozen pure current evaluator.
The original no-initializer negative trial is checked as frozen evidence only:
its raw output was not saved in the candidate NPZ and is not recreated here.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter
from datetime import datetime, timezone
import hashlib
import importlib
import json
from pathlib import Path
import re
import struct
import sys

sys.dont_write_bytecode = True
import numpy as np

PROJECT = _project_path(Path(__file__)).resolve().parents[2]
REPORT_SHA = '107ed0230661401ce735aa00a877ef21c4b021ad63928f7bd4657c62ec225836'
SOURCE_SHA = '13fdfe9039a4c0c8b80ebb3b00acecd4da7c37ec3514b1167d404722605b7a5c'
DECODER_SHA = 'e919b5808a7b6e2f083e082e27160004bf658c2bb677eab3de2fe914991ddd43'
DEFAULT_REPORT = _project_path(PROJECT / 'build/current-candidate-control-80A8AD97-20261010-run1/candidate_control_probe.json')
DEFAULT_OUT = _project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010/candidate_control_80A8AD97_validation.json')
HASH_PATTERN = re.compile(r'[0-9a-f]{64}')


def sha(data):
    return hashlib.sha256(data).hexdigest()


def digest_file(path):
    before = path.stat()
    digest = hashlib.sha256()
    with path.open('rb') as stream:
        while block := stream.read(4 * 1024 * 1024):
            digest.update(block)
    after = path.stat()
    if (before.st_size, before.st_mtime_ns) != (after.st_size, after.st_mtime_ns):
        raise ValueError(f'Input changed during streaming SHA: {path}')
    return dict(path=str(path), bytes=after.st_size, sha256=digest.hexdigest(),
                full_file_sha256=True, mtime_ns=after.st_mtime_ns)


class Verification:
    def __init__(self):
        self.checks = []
        self.dependencies = {}
        self.samples = []

    def check(self, condition, name, details=None):
        self.checks.append(dict(name=name, passed=bool(condition), details=details))
        return bool(condition)

    def require(self, condition, name, details=None):
        if not self.check(condition, name, details):
            raise ValueError(name)

    def collect(self, value, location='$'):
        if isinstance(value, dict):
            if isinstance(value.get('path'), str) and isinstance(value.get('sha256'), str):
                path = _project_path(Path(value['path']))
                path = path.resolve() if path.is_absolute() else (_project_path(PROJECT / path)).resolve()
                row = self.dependencies.setdefault(str(path), dict(path=path, expectations=[]))
                row['expectations'].append(dict(location=location, sha256=value['sha256'], bytes=value.get('bytes')))
            for key, child in value.items():
                # Also admit explicit path-key -> SHA maps, if a frozen nested
                # evidence document uses that compact representation.
                if isinstance(child, str) and HASH_PATTERN.fullmatch(child) and ('/' in key or '\\' in key):
                    path = _project_path(Path(key))
                    path = path.resolve() if path.is_absolute() else (_project_path(PROJECT / path)).resolve()
                    row = self.dependencies.setdefault(str(path), dict(path=path, expectations=[]))
                    row['expectations'].append(dict(location=location + '.' + key, sha256=child, bytes=None))
                self.collect(child, location + '.' + key)
        elif isinstance(value, list):
            for index, child in enumerate(value):
                self.collect(child, f'{location}[{index}]')

    def verify_dependencies(self):
        records = []
        for row in self.dependencies.values():
            expected = row['expectations']
            self.require(all(HASH_PATTERN.fullmatch(e['sha256']) for e in expected),
                         'Dependency has a valid SHA-256', str(row['path']))
            self.require(len({e['sha256'] for e in expected}) == 1,
                         'Repeated dependency expectations agree', str(row['path']))
            actual = digest_file(row['path'])  # exactly one streaming pass per unique path
            self.require(all(actual['sha256'] == e['sha256'] and
                             (e['bytes'] is None or actual['bytes'] == e['bytes']) for e in expected),
                         'Current full-file dependency matches frozen SHA/size', actual)
            records.append(dict(**actual, expectation_locations=[e['location'] for e in expected]))
        return records


def verify_functions(v, report, image):
    ranges = []
    records = []
    for function in report['functions']:
        for part in function['parts']:
            start, end = int(part['start_rva'], 16), int(part['end_rva'], 16)
            v.require(0 <= start < end <= len(image), 'Original function part is inside current image', part)
            actual = sha(image[start:end])
            v.require(actual == part['sha256'], 'Original function part matches actual current bytes',
                      dict(function_rva=function['rva'], start_rva=part['start_rva'], end_rva=part['end_rva'], sha256=actual))
            ranges.append([part['start_rva'], part['end_rva']])
            records.append(dict(function_rva=function['rva'], **part))
    v.require(ranges == report['emulation']['logical_bounds']['instruction_fetch_ranges'],
              'Recorded VM fetch ranges equal the fingerprinted original function parts')
    executed = report['emulation']['executed_instruction_counts']
    numeric_ranges = [(int(a, 16), int(b, 16)) for a, b in ranges]
    v.require(all(count > 0 and any(a <= int(rva, 16) < b for a, b in numeric_ranges)
                  for rva, count in executed.items()), 'Every recorded executed instruction is inside an admitted part')
    v.require(sum(executed.values()) == report['emulation']['instruction_count'] == 3312536,
              'Recorded instruction total is consistent with the frozen successful run')
    return records


def verify_initializers_and_descriptor(v, report, image):
    originals = {
        '000396E0': (0x396E0, 0x396F1, 0x21DE490, 0x302F8B0,
                     '660f6f05a84d1a02660f7f05c061ff02c3'),
        '00039740': (0x39740, 0x39751, 0x21DE2C0, 0x302F8F0,
                     '660f6f05784b1a02660f7f05a061ff02c3'),
    }
    records = report['emulation']['original_current_mask_initializer_execution']
    v.require(len(records) == 2 and {r['function_rva'] for r in records} == set(originals),
              'Only the two exact original constant-copy mask leaves were recorded')
    for record in records:
        start, end, source, destination, raw = originals[record['function_rva']]
        current_function, constant = image[start:end], image[source:source + 16]
        v.require(record['raw_hex'] == current_function.hex() == raw and
                  record['original_function_sha256'] == sha(current_function) and
                  int(record['end_rva'], 16) == end,
                  'Mask initializer raw bytes/boundary/SHA match current image', record['function_rva'])
        v.require(int(record['source_rva'], 16) == source and int(record['destination_rva'], 16) == destination and
                  record['original_source_raw_hex'] == constant.hex() == record['destination_after_original_function_hex'] and
                  record['destination_snapshot_before_hex'] == image[destination:destination + 16].hex() == '00' * 16 and
                  record['exact_copy_verified'] is True and record['manually_filled'] is False,
                  'Recorded original mask copy matches original immutable source and zero destination', record['function_rva'])
        # Independently read the two RIP-relative movdqa displacements from the
        # fixed original 17-byte leaf; no disassembler/native execution needed.
        read_target = start + 8 + struct.unpack_from('<i', current_function, 4)[0]
        write_target = start + 16 + struct.unpack_from('<i', current_function, 12)[0]
        v.require(read_target == source and write_target == destination,
                  'Original initializer RIP targets independently resolve to recorded source/destination', record['function_rva'])
        for callback in record['immutable_callback_pointer_matches']:
            at = int(callback['rva'], 16)
            v.require(image[at:at + 8].hex() == callback['raw_hex'] and
                      struct.unpack_from('<Q', image, at)[0] == 0x140000000 + start,
                      'Original initializer callback pointer matches current bytes', callback)
    descriptor = report['emulation']['descriptor_snapshot_read']
    v.require(descriptor['pointer_rva'] == '02A37868' and descriptor['target_rva'] == '03E41C10' and
              descriptor['pointer_raw_hex'] == image[0x2A37868:0x2A37870].hex() and
              struct.unpack_from('<Q', image, 0x2A37868)[0] == 0x140000000 + 0x3E41C10 and
              descriptor['original_target_raw_hex'] == image[0x3E41C10:0x3E41C14].hex() == '00000000',
              'Starts descriptor pointer and original zero target are verified from current image')
    v.require(descriptor['reads'] == {'03E41C10+4': 5056} and
              not descriptor['initialized_in_game_type_identity_verified'] and not descriptor['modified_or_fabricated'],
              'Descriptor recorded 5056 original four-byte reads without type/initialization promotion')
    return dict(original_initializer_records=records, descriptor=descriptor,
                initializer_or_vm_reexecuted_by_this_verifier=False)


def verify_samples(v, report, decoder, data):
    clip = decoder.parse_clip(data)
    v.require((clip['frames'], clip['model_nodes'], clip['channel_span'], clip['mode_raw']) == (40, 72, 72, 1),
              'Pure parser confirms exact candidate dimensions and uninterpreted mode')
    v.require([(c['pointer_offset'], c['codec_class'], c['version'], c['counts']) for c in clip['codecs']] ==
              [(16, '80808B40', 3, [72, 21, 59]), (24, '80808B43', 1, [0, 51, 13])],
              'Pure parser confirms constant/dynamic codec classes and channel counts')
    track_counts = Counter(f"type{c['version']}_{t['component']}_{t['kind']}" for c in clip['codecs'] for t in c['tracks'])
    v.require(dict(track_counts) == report['summary']['track_counts'], 'Reparsed track kind counts match the frozen report')
    for actual_codec, frozen_codec in zip(clip['codecs'], report['clip']['codecs']):
        v.require([m.tolist() for m in actual_codec['maps']] == frozen_codec['maps'],
                  'Reparsed source component maps match frozen maps', actual_codec['pointer_offset'])
        for track in frozen_codec['tracks']:
            offset, size = track['word_offset'], int(np.prod(track['sample_words_shape'])) * 2
            v.require(0 <= offset <= offset + size <= len(data) and
                      sha(data[offset:offset + size]) == track['sample_words_sha256'],
                      'Original quantized track byte range matches frozen SHA',
                      dict(codec=actual_codec['pointer_offset'], component=track['component'], channel=track['channel'], offset=offset, bytes=size))
    with np.load(report['export']['path'], allow_pickle=False) as archive:
        arrays = {key: archive[key] for key in archive.files}
    shapes = dict(time_in_frames=(79,), integer_frame_indices=(40,),
        control_rotation_xyzw=(79, 72, 4), control_translation_xyz=(79, 72, 3), control_scale=(79, 72, 1),
        original_current_wrapper_controls=(79, 72, 8), scale_present=(72,), rotation_present=(72,), translation_present=(72,))
    v.require(set(arrays) == set(shapes), 'NPZ contains exactly the admitted research arrays')
    for key, shape in shapes.items():
        dtype = np.dtype('bool') if key.endswith('_present') else np.dtype('int32') if key == 'integer_frame_indices' else np.dtype('float32')
        v.require(arrays[key].shape == shape and arrays[key].dtype == dtype and np.isfinite(arrays[key]).all(),
                  'NPZ array shape/dtype/finite values are valid', dict(array=key, shape=list(arrays[key].shape), dtype=str(arrays[key].dtype)))
    times = np.arange(79, dtype=np.float32) * np.float32(.5)
    v.require(np.array_equal(arrays['time_in_frames'], times) and report['export']['sample_frames'] == times.tolist() and
              np.array_equal(arrays['integer_frame_indices'], np.arange(0, 79, 2, dtype=np.int32)),
              'NPZ explicitly covers all 40 integer and 39 half frames from 0 through 39')
    v.require(len(report['comparisons']) == len(times), 'Frozen report has one independent native comparison for each sample')
    native = arrays['original_current_wrapper_controls']
    stored_math = np.concatenate([arrays['control_rotation_xyzw'], arrays['control_translation_xyz'], arrays['control_scale']], axis=-1)
    max_errors = dict(rotation=0., translation=0., scale=0.)
    descriptor_reads = Counter()
    first_expected = None
    for index, (time, frozen_sample) in enumerate(zip(times, report['comparisons'])):
        expected, presence = decoder.evaluate_clip(clip, float(time))
        actual = native[index]
        difference = np.abs(actual - expected)
        errors = dict(rotation=float(difference[:, :4].max()), translation=float(difference[:, 4:7].max()),
                      scale=float(difference[:, 7].max()))
        tolerance = np.maximum(np.float32(1e-5), np.abs(actual) * np.float32(1e-6))
        v.require(np.array_equal(stored_math[index], expected) and
                  sha(expected.tobytes()) == frozen_sample['independent_math_output_sha256'],
                  'Pure evaluator exactly reproduces stored reference values and per-sample SHA', float(time))
        v.require(sha(actual.tobytes()) == frozen_sample['original_current_output_sha256'] and
                  np.isfinite(actual).all() and np.all(difference <= tolerance) and errors == frozen_sample['max_absolute_error'],
                  'Stored original native sample SHA/error/tolerance independently rechecked', float(time))
        v.require(float(time) == frozen_sample['time_in_frames'] and
                  frozen_sample['integer_frame'] == float(time).is_integer() and frozen_sample['compared_float_count'] == 576 and
                  frozen_sample['type1_parity_conditional_on_partial_snapshot'] is True and
                  frozen_sample['actual_original_descriptor_reads'] == {'03E41C10+4': 64},
                  'Per-sample identity and conditional original descriptor read record are consistent', float(time))
        v.require(np.array_equal(presence[0], arrays['scale_present']) and
                  np.array_equal(presence[1], arrays['rotation_present']) and
                  np.array_equal(presence[2], arrays['translation_present']),
                  'All sample component-presence masks match pure parsed source ownership', float(time))
        descriptor_reads.update(frozen_sample['actual_original_descriptor_reads'])
        for key, value in errors.items():
            max_errors[key] = max(max_errors[key], value)
        if first_expected is None:
            first_expected = expected
        v.samples.append(dict(time_in_frames=float(time), native_output_sha256=sha(actual.tobytes()),
            recomputed_math_output_sha256=sha(expected.tobytes()), max_absolute_error=errors, compared_float_count=576))
    expected_summary = dict(integer_samples=40, half_frame_samples=39, total_samples=79, compared_float_count=int(native.size),
        track_counts=dict(track_counts), max_absolute_error=max_errors,
        component_present_counts=dict(scale=int(arrays['scale_present'].sum()), rotation=int(arrays['rotation_present'].sum()),
                                      translation=int(arrays['translation_present'].sum())))
    v.require(expected_summary == report['summary'], 'Independent aggregate counts, presence and maximum errors match frozen summary')
    v.require(dict(descriptor_reads) == report['emulation']['descriptor_snapshot_read']['reads'] == {'03E41C10+4': 5056},
              'Per-sample descriptor reads sum to exactly the recorded original 5056 reads')
    baseline = report['original_zero_mask_baseline']
    v.require(baseline['time_in_frames'] == 0. and baseline['original_initializers_executed'] is False and
              baseline['actual_partial_snapshot_scale_mask_hex'] == '00' * 16 and
              baseline['actual_partial_snapshot_translation_mask_hex'] == '00' * 16 and
              baseline['independent_math_output_sha256'] == sha(first_expected.tobytes()) and
              baseline['original_byte_output_sha256'] == '33ef12f6a9f363dff98032a3ad844f02d7ab07ca8b1c8e75726cb82abad94299' and
              baseline['max_absolute_error'] == 0.47776177525520325 and baseline['values_outside_tolerance'] == 56 and
              baseline['rejected_as_initialized_codec_equivalence'] is True,
              'Frozen no-initializer negative evidence retains 56 rejected values and the correct independent reference SHA')
    v.require(baseline['emulation']['original_current_mask_initializer_execution'] == [] and
              baseline['emulation']['descriptor_snapshot_read']['reads'] == {'03E41C10+4': 64},
              'Frozen negative VM record used no mask initializer and retains original zero-descriptor reads')
    return dict(**expected_summary, negative_baseline_frozen_record_verified=True,
                negative_baseline_native_output_available=False, negative_baseline_recomputed_or_reexecuted=False,
                native_positive_samples_reexecuted=False, pure_math_samples_recomputed=True)


def verify_boundaries(v, report):
    required_false = ('type1_runtime_starts_type_identity_verified', 'complete_current_game_decoder_equivalence_verified',
        'active_actor_clip_selection_verified', 'current_control_to_rig_bridge_verified', 'bone_pose_solver_verified',
        'skill_binding_verified', 'first_person_verified', 'third_person_verified', 'multiplayer_verified',
        'original_skill_event_timing_verified', 'ready_to_port')
    v.require(all(report['confirmed'][key] is False for key in required_false),
              'Candidate retains every skill/rig/pose/view/event/game-equivalence rejection boundary')
    v.require(all(report[key] is None for key in ('fps', 'duration_seconds', 'character_class', 'element', 'skill',
                                                  'view', 'phase', 'variant', 'skeleton', 'event_times')),
              'No FPS, seconds, class, element, skill, view, phase, variant, skeleton or event times are assigned')
    v.require(report['clip']['mode_raw'] == 1 and report['clip']['mode_semantics_verified'] is False and
              report['clip']['base_or_additive_combination_verified'] is False,
              'Raw mode1 has no invented additive/base meaning')
    v.require(report['export']['runtime_asset'] is False and report['export']['blockbench_project'] is False and
              report['export']['quaternion_renormalization_applied'] is False,
              'NPZ remains unmodified serialized research controls, not runtime or Blockbench output')
    chain = report['conditional_reference_chain']
    v.require(chain['reference_chain_conditional'] is True and chain['original_pool_getter_returned_handle'] == 'FFFFFFFF' and
              all(chain[key] is False for key in ('actual_source_key_published_to_live_lookup_input_verified',
                  'actual_live_clip_selected_verified', 'actor_or_resource_cache_constructed', 'skill_binding_verified', 'rig_binding_verified')),
              'Conditional source lookup is not promoted to an active actor or accepted skill sample')
    events = report['existing_raw_event_evidence']
    v.require(events['source_sha256'] == SOURCE_SHA and len(events['marker_rows']) == 6 and
              all(events[key] is False for key in ('marker1_present', 'event_semantics_verified', 'event_release_time_verified', 'fps_verified')),
              'Six raw marker integers retain absent marker1 and unknown timing/semantics')
    for key in ('host_dll_executed', 'game_started', 'old_backend_executed',
                'enclosing_runtime_clip_dispatcher_executed', 'fabricated_runtime_cache'):
        v.require(report['emulation'][key] is False, 'Frozen experiment preserves no unsupported execution: ' + key)
    unchanged = report['source_and_formal_outputs_unchanged']
    v.require(unchanged['verified'] is True and unchanged['before'] == unchanged['after'],
              'Frozen run retained identical protected original tool/source/formal-output fingerprints')
    v.require(not any(name.startswith(('unicorn', 'probe_current_control_codec', 'probe_current_clip_codec', 'native_codec'))
                      for name in sys.modules), 'Independent verifier did not import a native VM harness or old decoder')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--report', type=Path, default=DEFAULT_REPORT)
    parser.add_argument('--report-sha256',
        help='Explicit full SHA for a separately frozen new report; the historical default remains fixed')
    parser.add_argument('--out', type=Path, default=DEFAULT_OUT, help='New standalone validation JSON; existing paths are refused')
    args = parser.parse_args()
    report_path, out = args.report.resolve(), args.out.resolve()
    if report_path != DEFAULT_REPORT.resolve() and args.report_sha256 is None:
        raise ValueError('A new report requires its explicitly reviewed full --report-sha256')
    expected_report_sha = args.report_sha256 or REPORT_SHA
    if not HASH_PATTERN.fullmatch(expected_report_sha):
        raise ValueError('Report SHA must be an explicit lowercase full SHA-256')
    if out.exists():
        raise FileExistsError(f'Refusing to overwrite validation evidence: {out}')
    v = Verification()
    result = dict(schema_version=1, generated_utc=datetime.now(timezone.utc).isoformat(),
        native_accepted_sample=False, native_accepted_sample_count=0,
        native_vm_executed=False, original_game_executed=False, old_decoder_executed=False,
        runtime_assets_modified=False, original_candidate_report_modified=False,
        skill_binding_verified=False, bone_pose_solver_verified=False, first_person_verified=False,
        third_person_verified=False, fps_verified=False, ready_to_port=False)
    try:
        raw_report = report_path.read_bytes()
        v.require(sha(raw_report) == expected_report_sha, 'Candidate report matches its explicitly frozen full SHA-256')
        report = json.loads(raw_report)
        v.require(report['source_hash'] == '80A8AD97' and report['source']['sha256'] == SOURCE_SHA,
                  'Validation is associated with the exact admitted candidate')
        v.collect(report)
        result['dependencies'] = v.verify_dependencies()
        source = _project_path(Path(report['source']['path'])).read_bytes()
        image = _project_path(Path(report['current_image']['path'])).read_bytes()
        v.require(sha(source) == SOURCE_SHA and sha(image) == report['current_image']['sha256'],
                  'Parsed source and image buffers retain their already verified full-file hashes')
        pure_path = _project_path(PROJECT / 'tools/destiny_skill_assets/latest/current_control_codec.py')
        v.require(sha(pure_path.read_bytes()) == DECODER_SHA, 'Pure evaluator is exactly the frozen current implementation')
        sys.path.insert(0, str(pure_path.parent))
        decoder = importlib.import_module('current_control_codec')
        v.require(_project_path(Path(decoder.__file__)).resolve() == pure_path.resolve(), 'Pure evaluator import resolves to the verified file')
        result['original_function_parts'] = verify_functions(v, report, image)
        result['initializer_and_descriptor'] = verify_initializers_and_descriptor(v, report, image)
        result['summary'] = verify_samples(v, report, decoder, source)
        verify_boundaries(v, report)
        result['candidate_report'] = dict(path=str(report_path), sha256=expected_report_sha,
            historical_default=report_path == DEFAULT_REPORT.resolve() and expected_report_sha == REPORT_SHA)
        result['raw_source'] = dict(path=report['source']['path'], sha256=SOURCE_SHA)
        result['candidate_npz'] = report['export']
    except Exception as error:
        v.check(False, 'Independent verifier completed without structural/input exceptions',
                type(error).__name__ + ': ' + str(error))
        result['exception'] = type(error).__name__ + ': ' + str(error)
    result['verifier'] = digest_file(_project_path(Path(__file__)).resolve())
    result['checks'] = v.checks
    result['samples'] = v.samples
    result['check_count'] = len(v.checks)
    result['passed_check_count'] = sum(row['passed'] for row in v.checks)
    result['passed'] = bool(v.checks) and all(row['passed'] for row in v.checks)
    result['status'] = 'candidate_control_evidence_verified_conditionally' if result['passed'] else 'candidate_control_evidence_rejected'
    result['boundary'] = ('Read-only evidence/NPZ verification plus pure mathematical recomputation. No native VM was re-executed. '
        'Type1 remains conditional on the partial snapshot zero descriptor and original mask-initializer evidence. '
        'The negative output was not stored and its 56-value rejection is checked only as SHA-frozen evidence. '
        'This is not an accepted native skill sample, bone-pose solve, FP/TP conversion, FPS or event-time proof.')
    out.parent.mkdir(parents=True, exist_ok=True)
    with out.open('x', encoding='utf-8', newline='\n') as stream:
        json.dump(result, stream, indent=2, allow_nan=False)
        stream.write('\n')
    print(json.dumps(dict(passed=result['passed'], checks=result['check_count'], passed_checks=result['passed_check_count'],
                          unique_streamed_dependencies=len(result.get('dependencies', [])), samples=len(v.samples),
                          output=str(out), sha256=sha(out.read_bytes()), exception=result.get('exception')), indent=2), flush=True)
    if not result['passed']:
        raise SystemExit(1)


if __name__ == '__main__':
    main()
