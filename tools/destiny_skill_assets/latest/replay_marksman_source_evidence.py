"""Verify or replay the retained source contracts for the single approved A9F9 sample.

Restoring missing small inputs is opt-in. Existing differing files are never replaced.
This runs static source probes only; it does not launch either game or edit the MOD.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path, WORKSPACE_ROOT as _WORKSPACE_ROOT
import argparse
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import shutil
import subprocess
import sys


ROOT = _project_path(Path(__file__)).resolve().parents[3]
DEFAULT_RECORD = _project_path(ROOT / ('art/abilities/d2_skills_245048_20261010/'
                         'marksman_single_sample_20261011/activation_followup_20261011/'
                         'source_followup_record.json'))


def digest(path):
    hasher = hashlib.sha256()
    with path.open('rb') as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b''):
            hasher.update(block)
    return hasher.hexdigest()


def check(item):
    path = _project_path(Path(item['path'])).resolve()
    if path.stat().st_size != item['bytes'] or digest(path) != item['sha256']:
        raise ValueError('Changed frozen input: ' + str(path))


def check_report_pins(value):
    if isinstance(value, dict):
        if isinstance(value.get('path'), str) and isinstance(value.get('sha256'), str):
            size = value.get('bytes', value.get('size'))
            if isinstance(size, int):
                check(dict(path=value['path'], bytes=size, sha256=value['sha256']))
            elif digest(_project_path(Path(value['path']))) != value['sha256']:
                raise ValueError('Changed report dependency: ' + value['path'])
        for child in value.values():
            check_report_pins(child)
    elif isinstance(value, list):
        for child in value:
            check_report_pins(child)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--record', type=Path, default=DEFAULT_RECORD)
    parser.add_argument('--restore-missing', action='store_true')
    parser.add_argument('--run-probes', action='store_true')
    parser.add_argument('--out', type=Path)
    args = parser.parse_args()
    record_path = args.record.resolve()
    source = json.loads(record_path.read_text(encoding='utf-8-sig'))
    if source['facts']['source_clip'] != '80A8A9F9' or source['complete_sample'] is not False:
        raise ValueError('Not the retained incomplete single-sample source record')
    if _project_path(Path(source['tool']['path'])).resolve().parents[2] != ROOT:
        raise ValueError('This record requires its original workspace root')

    restored = []
    for item in source['retained_files']:
        archived, original = item['retained_copy'], item['original']
        check(archived)
        target = _project_path(Path(original['path'])).resolve()
        if not target.is_relative_to(ROOT):
            raise ValueError('Retained small input is outside this workspace: ' + str(target))
        if not target.exists():
            if not args.restore_missing:
                raise FileNotFoundError('Use --restore-missing to recover: ' + str(target))
            target.parent.mkdir(parents=True, exist_ok=True)
            # Exclusive creation also preserves a file created concurrently.
            with target.open('xb') as output, _project_path(Path(archived['path'])).open('rb') as incoming:
                shutil.copyfileobj(incoming, output)
            restored.append(str(target))
        check(original)
    for item in source['required_large_or_external_inputs_not_duplicated']:
        check(item)

    results = []
    if args.run_probes:
        stamp = datetime.now(timezone.utc).strftime('%Y%m%dT%H%M%S%f')
        out = (args.out or _project_path(ROOT / 'build' / ('marksman-source-batch-replay-' + stamp))).resolve()
        if not out.is_relative_to(_WORKSPACE_ROOT / 'research/runs') or out.exists():
            raise ValueError('Replay output must be a new directory inside this workspace build/')
        out.mkdir(parents=True)
        for index, item in enumerate(source['frozen_probe_replays']):
            script = _project_path(Path(item['tool']['path'])).resolve()
            original = _project_path(Path(item['original']['path'])).resolve()
            check(item['tool'])
            check(item['original'])
            destination = out / f'{index + 1:02d}-{script.stem}'
            command = [sys.executable, '-X', 'utf8', '-B', str(script), '--out', str(destination)]
            if script.name == 'probe_parameter_notification_cross.py':
                lookup = _project_path(ROOT / ('build/current-marksman-modifier-parameter-index-20261011/'
                                 'run1/primary_parameter_index_source_contract.json'))
                command.extend(['--lookup-contract', str(lookup), '--lookup-sha',
                                'f81bf21d92c9db09c70b9c3229f93aa12ffd22b111413030101fc3b923727489'])
            completed = subprocess.run(command, cwd=ROOT, capture_output=True, text=True,
                                       encoding='utf-8', errors='strict')
            log = out / f'{index + 1:02d}-{script.stem}.log'
            log.write_text(completed.stdout + completed.stderr, encoding='utf-8')
            if completed.returncode:
                raise RuntimeError(f'Probe failed ({completed.returncode}); see {log}')
            actual = destination / original.name
            normalized = actual.read_text(encoding='utf-8-sig').replace(
                str(destination).replace('\\', '\\\\'),
                str(original.parent).replace('\\', '\\\\'))
            if json.loads(normalized) != json.loads(original.read_text(encoding='utf-8-sig')):
                raise ValueError('Replay differs beyond its output path: ' + str(actual))
            check_report_pins(json.loads(actual.read_text(encoding='utf-8-sig')))
            results.append(dict(tool=str(script), report=str(actual), sha256=digest(actual),
                                exit_code=0, structural_match_except_output_directory=True))
        receipt = out / 'batch_replay_receipt.json'
        receipt.write_text(json.dumps(dict(source_record=str(record_path),
                                          source_record_sha256=digest(record_path),
                                          static_probes=results, restored=restored,
                                          game_executed=False, complete_sample=False),
                                      ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
        print(json.dumps(dict(receipt=str(receipt), source_probes=len(results),
                              complete_sample=False), ensure_ascii=False))
    else:
        print(json.dumps(dict(status='all_frozen_inputs_match', restored=restored,
                              static_probes_executed=False, game_executed=False,
                              complete_sample=False), ensure_ascii=False))


if __name__ == '__main__':
    main()
