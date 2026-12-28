"""Repeat the frozen 245048 event investigations, without publishing skill events.

This is a separate research recipe. It runs only the three named Python
probes: typed inventory, conditional duration/range operands, and original
first/next marker lookup. It never loads a game DLL or a weapon pose backend.
Each run needs a fresh output directory so previous evidence stays reviewable.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from datetime import datetime, timezone
import hashlib
from importlib import metadata
import json
import os
from pathlib import Path
import platform
import subprocess
import sys

PROJECT = _project_path(Path(__file__)).resolve().parents[2]
EXE_SHA = 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
IMAGE_SHA = '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031'
PROBES = (
    ('probe_current_clip_events.py', 'inventory', 'current_clip_event_structure_probe.json'),
    ('probe_current_event_range_consumer.py', 'range', 'event_range_consumer_probe.json'),
    ('probe_current_marker_lookup.py', 'lookup', 'marker_lookup_probe.json'),
)
DEPENDENCIES = (
    'tools/weapon_pipeline/current_native_schema_index.py',
    'tools/weapon_pipeline/divinity_current_native_index.py',
    'tools/destiny_skill_assets/latest/probe_current_native_schemas.py',
    'tools/destiny_skill_assets/latest/trace_player.py',
    'tools/weapon_pipeline/bind_mountaintop_audio.py',
)


def sha(path):
    digest = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b''):
            digest.update(block)
    return digest.hexdigest()


def record(path):
    path = _project_path(Path(path)).resolve()
    return dict(path=str(path), bytes=path.stat().st_size, sha256=sha(path))


def read(path):
    return json.loads(_project_path(Path(path)).read_text('utf-8-sig'))


def write(path, value):
    _project_path(Path(path)).write_text(json.dumps(value, indent=2) + '\n', 'utf-8')


def require(condition, message):
    if not condition:
        raise ValueError(message)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=Path, default=_project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010'))
    parser.add_argument('--out', type=Path, required=True, help='A new, empty research directory')
    args = parser.parse_args()
    source, out = args.source.resolve(), args.out.resolve()
    require(not out.exists() or not any(out.iterdir()), 'Use a fresh output directory; previous runs are retained')
    out.mkdir(parents=True, exist_ok=True)
    lock_path = source / 'source_lock_extended.json'
    lock = read(lock_path)
    require(lock['exe_version'] == '245048.26.10.05.2202.v500_live.main' and lock['exe_sha256'] == EXE_SHA,
            'Re-establish native schemas and operands for another game build')
    exe = _project_path(Path(lock['game_path'])) / 'destiny2.exe'
    image = _project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin')
    require(sha(exe) == EXE_SHA, 'Installed executable differs from this research version')
    require(sha(image) == IMAGE_SHA, 'Partial current image differs')
    source_index_path = source / 'current_codec_followup/serialized_source_index.json'
    source_index = read(source_index_path)
    require(len(source_index['entries']) == 6633, 'Current serialized source scope differs')
    raw_records = []
    for row in source_index['entries']:
        raw = source / 'raw' / (row['hash'] + '.bin')
        require(sha(raw) == row['source_sha256'], 'Source changed: ' + row['hash'])
        raw_records.append(dict(hash=row['hash'], **record(raw)))
    raw_index = out / 'raw_inputs.json'
    write(raw_index, raw_records)
    tools = [record(_project_path(Path(__file__)))]
    tools += [record(_project_path(PROJECT / 'tools/destiny_skill_assets' / name)) for name, _, _ in PROBES]
    tools += [record(_project_path(PROJECT / path)) for path in DEPENDENCIES]
    sys.path.insert(0, str(_project_path(PROJECT / 'build/weapon-tools/python')))
    versions = {}
    for name in ('capstone', 'unicorn', 'numpy'):
        versions[name] = metadata.version(name)
    recipe = dict(started_utc=datetime.now(timezone.utc).isoformat(), python=record(sys.executable),
        python_version=platform.python_version(), libraries=versions, working_directory=str(PROJECT),
        source_lock=record(lock_path), serialized_source_index=record(source_index_path),
        source_package_index=record(source / 'package_index.sqlite3'), raw_inputs=record(raw_index),
        installed_executable=record(exe), partial_image=record(image), tools=tools, stages=[],
        scope='serialized 245048 event records and explicit source-ABI helper execution; no live scheduler',
        native_skill_sample_verified=False)
    recipe_path = out / 'recipe.json'
    write(recipe_path, recipe)
    env = dict(os.environ, PYTHONIOENCODING='utf-8')
    events = out / 'inventory/current_clip_event_structure_probe.json'
    for name, folder, report in PROBES:
        destination = out / folder
        command = [sys.executable, str(_project_path(PROJECT / 'tools/destiny_skill_assets' / name)),
                   '--source', str(source), '--out', str(destination)]
        if folder != 'inventory':
            command += ['--events', str(events)]
        log = out / (folder + '.log')
        with log.open('w', encoding='utf-8') as output:
            child = subprocess.run(command, cwd=PROJECT, env=env, stdout=output, stderr=subprocess.STDOUT)
        stage = dict(command=command, exit_code=child.returncode, log=record(log))
        recipe['stages'].append(stage)
        write(recipe_path, recipe)
        require(child.returncode == 0, 'Stage failed; retained log: ' + str(log))
        stage['report'] = record(destination / report)
        write(recipe_path, recipe)
        print(folder + ': original research probe completed', flush=True)
    inventory = read(events)
    ranges = read(out / 'range/event_range_consumer_probe.json')
    lookup = read(out / 'lookup/marker_lookup_probe.json')
    require(inventory['summary']['parsed'] == 6633 and not inventory['refused']
            and inventory['summary']['event_objects'] == 11242, 'Typed event extent or source scope differs')
    require(ranges['summary']['original_duration_leaf_samples'] == 6633
            and ranges['summary']['original_duration_leaf_instructions'] == 39798, 'Duration helper execution differs')
    require(lookup['summary']['original_vm_queries'] == 9175 and lookup['summary']['mismatches'] == 0
            and lookup['summary']['original_instructions'] == 776484, 'Marker helper execution differs')
    for report in (ranges, lookup):
        require(report['current_image_sha256'] == IMAGE_SHA, 'Probe used a different native image')
        require(report['event_inventory']['sha256'] == sha(events), 'Probe used a different inventory')
    for key in ('original_skill_release_event_verified', 'original_event_scheduler_verified',
                'selected_skill_playback_rate_verified', 'skill_binding_verified', 'fp_tp_converted', 'live_game_verified'):
        require(ranges['confirmed'][key] is False, 'Conditional helper promoted to skill acceptance: ' + key)
    for key in ('full_live_event_scheduler_verified', 'gameplay_or_release_marker_meaning_verified',
                'runtime_selected_clip_verified', 'skill_binding_verified', 'fp_tp_pose_conversion_verified', 'game_acceptance_verified'):
        require(lookup['confirmed'][key] is False, 'Marker lookup promoted to skill acceptance: ' + key)
    for row in tools + raw_records:
        require(sha(row['path']) == row['sha256'], 'Input/tool changed during run: ' + row['path'])
    require(sha(image) == IMAGE_SHA and sha(exe) == EXE_SHA, 'Frozen game evidence changed during run')
    recipe['finished_utc'] = datetime.now(timezone.utc).isoformat()
    recipe['all_named_research_probes_completed'] = True
    write(recipe_path, recipe)
    receipt = dict(passed=True, recipe=record(recipe_path), reports=[s['report'] for s in recipe['stages']],
        source_version=lock['exe_version'], source_clips=6633, typed_event_objects=11242,
        conditional_duration_samples=6633, marker_queries=9175, marker_mismatches=0,
        original_release_meaning_verified=False, live_event_scheduler_verified=False,
        skill_binding_verified=False, native_skill_sample_verified=False, fp_tp_conversion_verified=False,
        game_verification=False, runtime_skill_assets_written=False,
        warning='Research recipe pass is not a completed skill, animation conversion or game acceptance')
    write(out / 'validation.json', receipt)
    print(json.dumps({k: v for k, v in receipt.items() if k not in ('recipe', 'reports')}), flush=True)


if __name__ == '__main__':
    main()
