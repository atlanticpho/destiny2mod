"""Archive frozen current-build investigations by their recorded input hashes.

Original build files remain in place. Explicit dependencies and artifacts are
collected recursively; installed game packages remain external references.
This preserves research, including its rejected hypotheses, not skill approval.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import deque
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import re
import shutil
import sys

from frozen_evidence import FrozenEvidence

PROJECT = _project_path(Path(__file__)).resolve().parents[2]
HEX64 = re.compile(r'^[0-9a-fA-F]{64}$')
SEEDS = (
    ('build/current_ability_bind_followup/selector_ability_closure_probe.json',
     'e37028e1d18d9f60db5b483ffc70866721753f648f3cb822a97c383b3d69aee9',
     'build/current_ability_bind_followup/probe_selector_ability_closure.py'),
    ('build/current_ability_bind_followup/ability_property_query_inspection.json',
     'f3fb76b03e313a2488d6e4ab22611d9c9027ff19ca919ecfad47cfe7dc8a4661',
     'build/current_ability_bind_followup/inspect_ability_property_query.py'),
    ('build/current_ability_bind_followup/main_ability_parameters_inspection.json',
     'd75e7eff7d1bfae70ebd951e19c512a5f5974e156958f2e9643ed04283545cc9',
     'build/current_ability_bind_followup/inspect_main_ability_parameters.py'),
    ('build/current-rig-query-initializer-followup-20261010/source_binding/getter_source_binding_probe.json',
     '2b8dee203eee0437594aeec686f5ae591646fd20030571a5e0b5c610aecdea5d',
     'build/current-rig-query-initializer-followup-20261010/probe_getter_source_binding.py'),
    ('build/current-rig-query-initializer-followup-20261010/caller_type/solver_caller_type_probe.json',
     '414212eca5d3fc368d91555c0b236f7a4e7a79bff3fa63a656e458e62d3fdb43',
     'build/current-rig-query-initializer-followup-20261010/probe_solver_caller_type.py'),
    ('build/current-rig-query-initializer-followup-20261010/accessor_postload_static/accessor_postload_static_probe.json',
     '65ac6d7483b3d454f53eba6ea43e79ee7940750dccfea3e54a937d5342865a2b',
     'build/current-rig-query-initializer-followup-20261010/probe_accessor_postload_static.py'),
    ('build/current-rig-codec-solver-combination-20261010/output/codec_solver_combination_probe.json',
     '4996f2451575bc8f221d29587fb354b2e0903691f517e72be078f788c13642c2',
     'build/current-rig-codec-solver-combination-20261010/probe_codec_solver.py'),
    ('build/current-rig-codec-solver-combination-20261010/parent_bind_branch/parent_bind_branch_probe.json',
     '0fcd2fd009d1fa20f39317dcd22d10931af6ccaa03a705bdab06a8172673cb6b',
     'build/current-rig-codec-solver-combination-20261010/probe_parent_bind_branch.py'),
    ('build/current-rig-codec-solver-combination-20261010/remaining_branches/remaining_branch_probe.json',
     '643be3b1a6cb0945b61bbe665a316105800e9f8a36897b37ca65f39dc0d3a511',
     'build/current-rig-codec-solver-combination-20261010/probe_remaining_branches.py'),
    ('build/current-rig-codec-solver-combination-20261010/default_direction_kind6/default_direction_kind6_probe.json',
     '3016f65c7fca090cb35704216cc66f2f24ad0ff7c1c7d6553322e7a49ddeeea6',
     'build/current-rig-codec-solver-combination-20261010/probe_default_direction_kind6.py'),
    ('build/current-rig-property-table-followup-20261010/output/rig_property_query_probe.json',
     '626752750fd2f1dc3cd21d352f2d698c1a011b0165183f27a6fc682de81461a0',
     'build/current-rig-property-table-followup-20261010/probe_rig_property_query.py'),
)


def sha(path):
    value = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b''):
            value.update(block)
    return value.hexdigest()


def read(path):
    return json.loads(_project_path(Path(path)).read_text('utf-8-sig'))


def references(value):
    if isinstance(value, list):
        for row in value:
            yield from references(row)
    elif isinstance(value, dict):
        if isinstance(value.get('path'), str) and HEX64.fullmatch(str(value.get('sha256', ''))):
            yield value['path'], value['sha256'].lower()
        for key, item in value.items():
            # Several frozen probes use {project_relative_path: sha256}.
            if isinstance(item, str) and HEX64.fullmatch(item) and ('/' in key or '\\' in key):
                yield key, item.lower()
            yield from references(item)


def resolve_reference(text, digest, owner, prior=None):
    path = _project_path(Path(text))
    if path.is_absolute():
        return str(path)
    candidates = [_project_path(PROJECT / path), owner.parent / path,
                  _project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010' / path)]
    # A few older reports store artifact paths relative to the research root.
    # Resolve only these explicit roots and the recorded SHA, never by a name scan.
    for candidate in candidates:
        if candidate.is_file() and sha(candidate) == digest:
            return str(candidate.resolve())
    if prior:
        for candidate in candidates:
            if prior.has(candidate, digest):
                return str(candidate.resolve())
    for candidate in candidates:
        if candidate.is_file():
            return str(candidate.resolve())
    return str(candidates[0].resolve())


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True, help='New immutable archive directory')
    parser.add_argument('--record-derived-index-drift', action='store_true',
        help='Keep each recorded package_index.sqlite3 version as an explicit unarchived derivative; never substitute current bytes for an older hash')
    parser.add_argument('--additional-seeds', type=Path,
        help='Explicit JSON array of frozen report/report_sha256/tool triples; added to the original eleven seeds')
    parser.add_argument('--prior-manifest', type=Path,
        help='Explicit older archive manifest, for exact historical path plus SHA resolution only')
    parser.add_argument('--prior-manifest-sha256',
        help='Required full SHA of --prior-manifest; archived code is never executed')
    args = parser.parse_args()
    if bool(args.prior_manifest) != bool(args.prior_manifest_sha256):
        raise ValueError('Prior manifest path and full SHA must be supplied together')
    prior = FrozenEvidence(args.prior_manifest, args.prior_manifest_sha256, PROJECT) if args.prior_manifest else None
    out = args.out.resolve()
    if out.exists() and any(out.iterdir()):
        raise ValueError('Archive directory must be fresh')
    out.mkdir(parents=True, exist_ok=True)
    objects = out / 'objects'
    objects.mkdir()
    pending = deque()
    seeds = []
    seed_rows = list(SEEDS)
    if args.additional_seeds:
        extra = read(args.additional_seeds)
        if not isinstance(extra, list) or not extra or len(extra) > 48:
            raise ValueError('Additional seeds must be a nonempty bounded list')
        for row in extra:
            if set(row) != {'report', 'report_sha256', 'tool'} or not HEX64.fullmatch(row['report_sha256']):
                raise ValueError('Additional frozen seed format differs')
            for name in ('report', 'tool'):
                target = (_project_path(PROJECT / row[name])).resolve()
                if not target.is_relative_to(_project_path(PROJECT / 'build')):
                    raise ValueError('Additional research seeds must remain inside project build')
            seed_rows.append((row['report'], row['report_sha256'], row['tool']))
        pending.append((str(args.additional_seeds.resolve()), sha(args.additional_seeds)))
    for report, digest, tool in seed_rows:
        path, tool_path = _project_path(PROJECT / report), _project_path(PROJECT / tool)
        if sha(path) != digest:
            raise ValueError('Frozen seed report changed: ' + report)
        data = read(path)
        tool_digest = data['analysis_tool_sha256']
        if sha(tool_path) != tool_digest:
            raise ValueError('Frozen seed tool changed: ' + tool)
        seeds.append(dict(report=report, report_sha256=digest, tool=tool, tool_sha256=tool_digest))
        pending.extend(((report, digest), (tool, tool_digest)))
    image = 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'
    pending.append((image, '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031'))
    provenance = _project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/bootstrap')
    for name in ('checkpoint.json', 'probe.json'):
        path = provenance / name
        pending.append((str(path), sha(path)))
    pending.append((str(_project_path(Path(__file__)).resolve()), sha(_project_path(Path(__file__)))))
    utility = _project_path(Path(__file__)).with_name('frozen_evidence.py')
    pending.append((str(utility.resolve()), sha(utility)))
    archived, externals, unavailable, seen = [], [], [], set()
    derivative_versions = set()
    derivative_current = None
    total_bytes = 0
    while pending:
        source, digest = pending.popleft()
        path = _project_path(Path(source))
        if not path.is_absolute():
            path = _project_path(PROJECT / path)
        path = path.resolve()
        key = (str(path).casefold(), digest)
        if args.record_derived_index_drift and path == (
                _project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010/package_index.sqlite3')):
            if digest in derivative_versions:
                continue
            derivative_versions.add(digest)
            if derivative_current is None:
                derivative_current = sha(path)
            unavailable.append(dict(path=str(path), recorded_sha256=digest, current_sha256=derivative_current,
                current_matches_recorded=derivative_current == digest,
                bytes=path.stat().st_size, original_recorded_bytes_archived=False,
                changed_bytes_accepted_as_original=False,
                reason='Regenerable derivative index explicitly unarchived; distinct report versions retained without substituting current bytes'))
            continue
        if key in seen:
            continue
        seen.add(key)
        if len(seen) > 4096:
            raise ValueError('Explicit dependency closure exceeded bounded archive scope')
        if not path.is_relative_to(PROJECT):
            externals.append(dict(path=str(path), expected_sha256=digest,
                current_bytes_rechecked=False, reason='Installed game or external tool; use original version evidence'))
            continue
        actual_digest = sha(path) if path.is_file() else None
        content_path = path
        if actual_digest != digest:
            if not prior:
                raise ValueError('Recorded input/artifact changed: ' + str(path))
            content_path = prior.resolve(path, digest)
        relative = path.relative_to(PROJECT).as_posix()
        destination = objects / digest
        if not destination.exists():
            total_bytes += content_path.stat().st_size
            if total_bytes > 2 * 1024**3:
                raise ValueError('Bounded research archive exceeded 2 GiB')
            shutil.copyfile(content_path, destination)
            if sha(destination) != digest:
                raise ValueError('Archived object hash mismatch')
        archived.append(dict(repo_relative=relative, original_path=str(path), sha256=digest,
            bytes=content_path.stat().st_size, object='objects/' + digest,
            restored_from_prior_archive=False,
            source_is_verified_prior_content=content_path != path,
            current_original_sha256=actual_digest,
            restore_when_missing=relative.startswith('build/') and content_path == path))
        if path.suffix.lower() == '.json':
            pending.extend((resolve_reference(text, expected, path, prior), expected)
                           for text, expected in references(read(content_path)))
    # Multiple historical versions stay separate evidence objects. None may be
    # chosen implicitly as a restoration target, even if one matches today.
    versions = {}
    for row in archived:
        versions.setdefault(row['original_path'].casefold(), set()).add(row['sha256'])
    for row in archived:
        if len(versions[row['original_path'].casefold()]) > 1:
            row['restore_when_missing'] = False
    manifest = dict(schema=1, project=str(PROJECT), archived_utc=datetime.now(timezone.utc).isoformat(),
        archive_tool_sha256=sha(_project_path(Path(__file__))), seeds=seeds, files=sorted(archived, key=lambda x: x['repo_relative']),
        external_references=externals, unavailable_recorded_inputs=unavailable,
        all_project_recorded_inputs_archived=not unavailable, unique_content_bytes=total_bytes,
        prior_archive_resolution=prior.receipt() if prior else None,
        multiple_versions_are_evidence_only=True,
        native_image_is_original_partial_offline_checkpoint=True, runtime_cache_constructed=False,
        original_files_modified=False, skill_binding_verified=False, full_native_pose_solve_verified=False,
        fp_tp_conversion_verified=False, native_skill_sample_verified=False,
        scope='Hash-preserved research and explicit dependencies; archive success is not skill acceptance')
    (out / 'manifest.json').write_text(json.dumps(manifest, indent=2) + '\n', 'utf-8')
    print(json.dumps(dict(seeds=len(seeds), archived_files=len(archived), external_references=len(externals),
        unavailable_recorded_inputs=len(unavailable), all_project_recorded_inputs_archived=not unavailable,
        unique_content_bytes=total_bytes, manifest_sha256=sha(out / 'manifest.json'), native_skill_sample_verified=False)))


if __name__ == '__main__':
    main()
