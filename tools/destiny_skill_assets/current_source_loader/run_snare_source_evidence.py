"""Replay source decoding, conditional key reading and original marker queries.

This bundles research evidence, not a playable skill or a pose decoder. Each
child retains its explicit offline models, refusals and untouched input pins.
No full-skill acceptance counter is incremented by this command.
"""
import argparse
import hashlib
import json
from pathlib import Path
import subprocess
import sys
import time

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[3]
DIRECTORY = Path(__file__).resolve().parent
STEPS = (
    ('typed_source', 'run_current_skill_source_loader.py',
     'd2f5d01ca14a47e82fafd7ca23adbd1f9b31f4af1e125ebb9f248bf7df515dde',
     'current_skill_source_loader_receipt.json'),
    ('conditional_getter', 'execute_snare_accessor_key_getter.py',
     'ad1fa3ac3c0da3d4419eb5745db733de37d5fc9837c79a4a4b3d71f9f1292ebc',
     'snare_accessor_key_getter_execution.json'),
    ('conditional_references', 'probe_snare_animation_references.py',
     '7375c21b46a85449984d9307f00265b354677dca85f86d97ed213faf824a4c65',
     'snare_animation_references_contract.json'),
    ('original_markers', 'probe_snare_kind28_events.py',
     '6241b19bc9496219e87eee90da4cc4fd3af4e1ae5f863d8e2a7c332b8f200789',
     'snare_kind28_event_contract.json'),
)


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def need(value, message):
    if not value:
        raise ValueError(message)


def pin(path):
    return dict(path=str(path), bytes=path.stat().st_size, sha256=sha(path))


def write_json(path, data):
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf8')


def run(out):
    need(not out.exists(), 'Choose a fresh output directory; prior evidence is never replaced')
    for _, script, expected, _ in STEPS:
        need(sha(DIRECTORY / script) == expected, 'Frozen child tool changed: ' + script)
    out.mkdir(parents=True)
    executed, receipts = [], {}
    for name, script, expected, receipt_name in STEPS:
        command = [sys.executable, '-B', str(DIRECTORY / script), '--out', str(out / name)]
        started = time.monotonic()
        result = subprocess.run(command, cwd=ROOT, stdout=subprocess.PIPE,
                                stderr=subprocess.PIPE, check=False)
        stdout, stderr = out / (name + '.stdout.log'), out / (name + '.stderr.log')
        stdout.write_bytes(result.stdout)
        stderr.write_bytes(result.stderr)
        exit_file = out / (name + '.exitcode.txt')
        exit_file.write_text(str(result.returncode) + '\n', encoding='ascii')
        row = dict(name=name, command=command, cwd=str(ROOT), exit_code=result.returncode,
                   elapsed_seconds=round(time.monotonic()-started, 3),
                   tool=pin(DIRECTORY/script), stdout=pin(stdout), stderr=pin(stderr),
                   exit_record=pin(exit_file))
        executed.append(row)
        path = out / name / receipt_name
        if result.returncode or not path.is_file():
            write_json(out / 'source_evidence_failure.json', dict(
                status='FAILED_research_replay', completed_and_failed_steps=executed,
                failed_step=name, playable_skill_verified=False))
            raise RuntimeError('Research step failed; preserved logs: ' + str(stdout))
        row['receipt'] = pin(path)
        receipts[name] = json.loads(path.read_text('utf8'))

    source, getter, references, markers = (receipts[x] for x in
        ('typed_source', 'conditional_getter', 'conditional_references', 'original_markers'))
    version = source['current_version']
    need(version == references['source_version'] == '245048.26.10.05.2202.v500_live.main',
         'Cross-version evidence is not accepted')
    need(source['process_exit'] == 0 and source['capabilities']['current_source_typed_pointer_decode'],
         'Source loader did not actually decode')
    need(getter['postload_model']['current_owner_interface_signature_parity_verified'],
         'Interface/source signatures were not checked')
    keys = [row['returned_key'] for row in getter['runs']]
    need(keys == ['811C9DC5', 'FC3FDB00'], 'Conditional original getter results changed')
    need(not getter['boundaries']['actual_selected_clip'] and
         not getter['boundaries']['original_generic_resolver_bodies_executed'],
         'Review model and acceptance boundary before changing this bundle')
    query_map = {row['hash']: row for row in markers['original_marker_queries']}
    entries = []
    for row in references['conditional_source_lookup_links']:
        need(row['clip_hash'] in query_map, 'Clip reference lacks original marker query')
        query = query_map[row['clip_hash']]
        marker1 = [q for q in query['queries'] if q['marker'] == 1]
        need(len(marker1) == 1 and marker1[0]['original_return_frame'] >= 0,
             'Source marker query is missing or ambiguous')
        entries.append(dict(
            guardian_class='hunter', element='void', skill='Snare Bomb',
            source_version=version, inventory_hash=1139822081,
            native_item='80DE108E', wrapper='80C30FA1', component='80C33B64',
            view=None, phase=None, variant_condition=dict(
                action_key=row['source_key'],
                key_read_by_original_getter_in_this_run=row['source_key'] in keys,
                original_modifier_admission_or_game_selection_verified=False),
            source_hash=row['clip_hash'], source_hash64=row['hash64'],
            source_package_record=row['hash64_physical_record'],
            clip_header=row['source_clip_header'],
            raw_clip_sha256=query['sha256'], source_events=row['events'],
            original_marker_queries=query['queries'], marker1_frame=marker1[0]['original_return_frame'],
            marker1_semantics='pending-dispatch connection; projectile/damage/release meaning unresolved',
            duration_seconds=None, timing_units_verified=False, skeleton=None,
            skeleton_binding_status='unresolved; raw model-node count is not a skeleton binding',
            extraction_status='existing current raw reused and fingerprint checked',
            conversion_status='not converted by this command',
            MOD_integration_status='not integrated', live_validation_status='not validated',
            reference_status='conditional source reference',
            evidence_steps=['conditional_getter','conditional_references','original_markers']))
    need(len(entries) == 2, 'Unexpected source candidate count; review before broadening')
    ledger = out / 'conditional_clip_index.json'
    write_json(ledger, entries)
    report = dict(status='PASS_research_source_evidence_only',
        tool=pin(Path(__file__).resolve()), source_version=version, steps=executed,
        conditional_clip_index=pin(ledger),
        original_getter_keys=keys, original_marker_query_instruction_count=markers['original_marker_instructions'],
        source_to_pending_dispatch_static_chain=markers['conditional_chain'],
        explicit_models=dict(callback_postload_and_interface_view=True,
                             generic_resolvers_adapted=True, actual_live_cache=False),
        acceptance=dict(complete_native_skill_binding=False, FP_TP_binding=False,
                        bone_pose_decoding=False, Blockbench_conversion=False,
                        MOD_integration=False, gameplay_release_verified=False,
                        self_first_person=False, self_third_person=False,
                        remote_player_sync=False, full_four_element_system=False),
        missing=['actual modifier admission/selection and request context',
                 'source receiver/actor and live type materialization',
                 'actual source timing units and release/hit semantics',
                 'FP/TP routes, skeleton and original pose decode',
                 'conversion, runtime integration and live multiplayer validation'],
        formal_raw_inventory_increment=0, complete_skill_acceptance_increment=0,
        MOD_and_user_assets_modified=False)
    receipt = out / 'snare_source_evidence.json'
    write_json(receipt, report)
    print(json.dumps(dict(receipt=str(receipt),sha256=sha(receipt),
        candidates=len(entries), original_getter_keys=keys,
        research_only=True, complete_skill_acceptance_increment=0)))


if __name__ == '__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    run(parser.parse_args().out.resolve())
