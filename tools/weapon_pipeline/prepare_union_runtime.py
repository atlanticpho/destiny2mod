"""Build the source-level registry synchronization fix for an existing client."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'tools'))
from artifact_store import ArtifactStore, atomic_json
import client_diagnostic as diagnostic


def sha(path):
    with Path(path).open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--client', type=Path, required=True)
    parser.add_argument('--java-home', type=Path, required=True)
    parser.add_argument('--annotations', type=Path, required=True)
    parser.add_argument('--receipt', type=Path, required=True)
    args = parser.parse_args()
    store = ArtifactStore()
    client = store.safe(args.client.resolve(), False)
    lock, active = diagnostic.scope_paths(store, client)
    with store.lock(lock):
        diagnostic.idle(client, active)
        launch = client / 'launch.args'
        seed = launch.read_text(encoding='utf-8')
        paths = diagnostic.runtime_classpath(seed)
        legacy_lines = [line.strip().strip('"') for line in seed.splitlines()
                        if line.strip().strip('"').startswith('-DlegacyClassPath.file=')]
        if len(legacy_lines) != 1:
            raise ValueError('Expected one bootstrap legacy classpath file')
        legacy_file = Path(legacy_lines[0].split('=', 1)[1].replace('\\\\', '\\'))
        legacy = legacy_file.read_text(encoding='utf-8')
        originals = list(dict.fromkeys(p for p in [*paths, *(Path(v) for v in legacy.splitlines())]
                                      if p.name == 'securejarhandler-3.0.8.jar'))
        previous = json.loads(args.receipt.read_text(encoding='utf-8')) if args.receipt.exists() else None
        if not originals and previous:
            originals = [Path(previous['original'])]
        if len(originals) != 1:
            raise ValueError('Expected the original 3.0.8 runtime dependency')
        original = originals[0]
        if sha(original) != '945c63d6deafc821616b0380c23867d9b8c2852438f8a6df72732ab933fc587d':
            raise ValueError('Original library differs from the audited binary')
        source = ROOT / 'tools/runtime_compat/securejarhandler/cpw/mods/niofs/union/UnionFileSystemProvider.java'
        output = ROOT / 'build/animation-system-checks/union-runtime'
        output.mkdir(parents=True, exist_ok=True)
        classpath = os.pathsep.join(map(str, [*paths, args.annotations]))
        compile_args = output / 'compile.args'
        compile_args.write_text('\n'.join(diagnostic.quoted(v) for v in
            ['--release', '21', '-proc:none', '-cp', classpath, '-d', str(output), str(source)]), encoding='utf-8')
        subprocess.run([str(args.java_home / 'bin/javac.exe'), '@' + str(compile_args)], check=True)
        package = 'cpw/mods/niofs/union/'
        replacements = {package + p.name: p.read_bytes() for p in (output / package).glob('UnionFileSystemProvider*.class')}
        if set(replacements) != {package + 'UnionFileSystemProvider.class', package + 'UnionFileSystemProvider$UnionBasicFileAttributeView.class'}:
            raise ValueError('Unexpected provider output')
        built = output / 'securejarhandler-3.0.8-registry.jar'
        with zipfile.ZipFile(original) as src, zipfile.ZipFile(built, 'w') as dst:
            for entry in src.infolist():
                dst.writestr(entry, replacements.get(entry.filename, src.read(entry)))
        with zipfile.ZipFile(original) as src, zipfile.ZipFile(built) as dst:
            changed = [n for n in src.namelist() if src.read(n) != dst.read(n)]
            if not changed or not set(changed) <= replacements.keys():
                raise ValueError('Unrelated dependency entry changed')
        target = client / 'libraries/securejarhandler-3.0.8-registry.jar'
        store.depend_on([client, args.receipt.parent])
        store.shared_copy(built, target)
        old = str(original).replace('\\', '\\\\')
        new = str(target).replace('\\', '\\\\')
        occurrences = seed.count(old)
        if occurrences != 2 and not (occurrences == 0 and seed.count(new) == 2):
            raise ValueError('Expected exactly module path and class path references')
        updated = seed.replace(old, new)
        legacy_updated = legacy.replace(str(original), str(target)).replace(original.as_posix(), target.as_posix())
        if legacy_updated.count(str(target)) + legacy_updated.count(target.as_posix()) != 1:
            raise ValueError('Expected one corrected bootstrap legacy dependency')
        receipt = dict(original=str(original), original_sha256=sha(original), source=str(source), source_sha256=sha(source),
            dependency=str(target), dependency_sha256=sha(target), replaced_entries=changed,
            args_before_sha256=sha(launch), args_before=seed, dependency_references=occurrences,
            legacy_classpath=str(legacy_file), legacy_before=legacy,
            production_jar_changed=False, upstream_cache_changed=False, early_window_disabled=False)
        if previous:
            receipt['args_before'] = previous['args_before']
            receipt['args_before_sha256'] = previous['args_before_sha256']
            receipt['legacy_before'] = previous.get('legacy_before', legacy)
        temp_legacy = legacy_file.with_suffix('.txt.registry-tmp')
        temp_legacy.write_text(legacy_updated, encoding='utf-8'); os.replace(temp_legacy, legacy_file)
        temp = launch.with_suffix('.args.registry-tmp')
        temp.write_text(updated, encoding='utf-8'); os.replace(temp, launch)
        receipt['args_after_sha256'] = sha(launch)
        receipt['legacy_after_sha256'] = sha(legacy_file)
        atomic_json(args.receipt, receipt)
        built.unlink()
        print(json.dumps({k: v for k, v in receipt.items() if k not in ('args_before', 'legacy_before')}))


if __name__ == '__main__':
    main()
