"""Verify archived objects; optionally restore missing original build files.

Existing files with different contents cause refusal. Tools, art, runtime
assets, game files and user models outside build are never restored or edited.
No archived Python/native code is executed by this utility.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path, PurePosixPath
import shutil

PROJECT = _project_path(Path(__file__)).resolve().parents[2]


def sha(path):
    digest = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b''):
            digest.update(block)
    return digest.hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--bundle', type=Path, required=True)
    parser.add_argument('--apply', action='store_true', help='Copy only absent original build files after complete preflight')
    args = parser.parse_args()
    bundle = args.bundle.resolve()
    manifest = json.loads((bundle / 'manifest.json').read_text('utf-8'))
    if manifest['schema'] != 1 or manifest['native_skill_sample_verified'] or manifest['runtime_cache_constructed']:
        raise ValueError('Unsupported archive scope')
    plan, verified_objects, existing = [], set(), 0
    for row in manifest['files']:
        relative = PurePosixPath(row['repo_relative'])
        if relative.is_absolute() or '..' in relative.parts or not relative.parts:
            raise ValueError('Invalid archived project-relative path')
        object_path = (bundle / row['object']).resolve()
        if not object_path.is_relative_to(bundle / 'objects') or object_path.name != row['sha256']:
            raise ValueError('Invalid content-addressed object path')
        if object_path not in verified_objects:
            if sha(object_path) != row['sha256'] or object_path.stat().st_size != row['bytes']:
                raise ValueError('Archived object differs: ' + row['repo_relative'])
            verified_objects.add(object_path)
        if not row['restore_when_missing']:
            continue
        if relative.parts[0] != 'build':
            raise ValueError('Restoration is limited to original build dependencies')
        target = (_project_path(PROJECT / Path(*relative.parts))).resolve()
        if not target.is_relative_to(_project_path(PROJECT / 'build')):
            raise ValueError('Resolved restoration target leaves project build directory')
        if target.exists():
            if not target.is_file() or sha(target) != row['sha256']:
                raise ValueError('Refusing to overwrite an existing different file: ' + str(target))
            existing += 1
        else:
            plan.append((object_path, target, row['sha256']))
    # Finish preflight before any mutation. Recheck each target to avoid races.
    if args.apply:
        for source, target, digest in plan:
            target.parent.mkdir(parents=True, exist_ok=True)
            with target.open('xb') as output, source.open('rb') as input_stream:
                shutil.copyfileobj(input_stream, output)
            if sha(target) != digest:
                raise ValueError('Restored file hash mismatch: ' + str(target))
    receipt = dict(objects_verified=len(verified_objects), existing_build_files_unchanged=existing,
        missing_build_files=len(plan), applied=args.apply, restored_files=len(plan) if args.apply else 0,
        manifest_sha256=sha(bundle / 'manifest.json'), host_dll_or_game_executed=False,
        native_code_executed=False, runtime_assets_modified=False, skill_acceptance_verified=False)
    print(json.dumps(receipt))


if __name__ == '__main__':
    main()
