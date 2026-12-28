"""Extract named Golden Gun dependencies with a new immutable current scope lock.

The historical 245048 lock is an input receipt only. Each round verifies the
current executable, Tiger and all selected package patch headers before/after
reading; no package contents or whole-game index are scanned.
"""
import argparse
import datetime
import hashlib
import json
import os
from pathlib import Path
import re
import struct
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[2]
WORK = Path('E:/destiny2mod-workspace/research/runs/hunter-skills-20261022/golden-source')
BASE_LOCK = WORK.parent/'golden-source-245114/source_lock_245114.json'


def sha(path):
    with Path(path).open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def save(path, value):
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2)+'\n', encoding='utf8')


def package(path):
    with path.open('rb') as stream:
        header = stream.read(0x130)
    pid = struct.unpack_from('<H', header, 0x10)[0]
    patch = struct.unpack_from('<H', header, 0x30)[0]
    entries = struct.unpack_from('<I', header, 0x60)[0]
    offset = struct.unpack_from('<I', header, 0x44)[0]
    match = re.search(r'_([0-9a-f]{4})_(\d+)\.pkg$', path.name, re.I)
    if not match or (pid, patch) != (int(match[1], 16), int(match[2])):
        raise ValueError('Package filename/header identity differs')
    if not 0 < entries <= 8192 or not 0x100 <= offset or offset+16*entries > path.stat().st_size:
        raise ValueError('Invalid selected package bounds')
    return dict(path=str(path), package_id=pid, patch=patch, entries=entries,
                table_offset=offset, bytes=path.stat().st_size,
                header_sha256=hashlib.sha256(header).hexdigest())


def run(tags, round_name):
    if not re.fullmatch(r'[a-z0-9-]+', round_name):
        raise ValueError('Use a simple round name')
    if not tags or any(not re.fullmatch(r'[0-9A-F]{8}', tag) for tag in tags):
        raise ValueError('Only explicit eight-digit source tags are admitted')
    previous = json.loads(BASE_LOCK.read_text('utf8'))
    game = Path(previous['game_path'])
    exe = game/'destiny2.exe'
    tiger = Path(previous['tiger_path'])
    version = subprocess.check_output(['pwsh', '-NoProfile', '-Command',
        '(Get-Item -LiteralPath $env:HUNTER_GOLDEN_EXE).VersionInfo.FileVersion'],
        env=dict(os.environ, HUNTER_GOLDEN_EXE=str(exe)), text=True).strip()
    if version != previous['exe_version'] or sha(exe) != previous['exe_sha256'] or sha(tiger) != previous['tiger_sha256']:
        raise ValueError('Current source/tool changed since verified Charm restoration')
    packages = []
    for pid in sorted({(int(tag, 16)-0x80800000) >> 13 for tag in tags}):
        paths = sorted((game/'packages').glob(f'*_{pid:04x}_*.pkg'))
        if not paths or len({p.name.rsplit('_', 1)[0] for p in paths}) != 1:
            raise ValueError(f'Missing or ambiguous selected package namespace {pid:04X}')
        packages.extend(package(path) for path in paths)
    lock = dict(schema=1, created_utc=datetime.datetime.now(datetime.timezone.utc).isoformat(),
        scope='Named Golden Gun dependency follow-up; no whole-package content/index scan',
        tags=tags, game_path=str(game), exe_version=version,
        exe_sha256=sha(exe), tiger_path=str(tiger), tiger_sha256=sha(tiger),
        package_files=packages, package_fingerprint_kind='first_0x130_bytes_and_length_not_full_package_hash',
        previous_lock=dict(path=str(BASE_LOCK), sha256=sha(BASE_LOCK), modified=False))
    out = WORK/round_name
    out.mkdir(parents=True, exist_ok=False)
    sys.path.insert(0, str(ROOT/'tools'))
    from artifact_store import ArtifactStore
    ArtifactStore().depend_on([tiger.parent.parent, BASE_LOCK])
    lock_path = out/'source_lock_245114.json'
    save(lock_path, lock)
    request = out/'tags.txt'
    request.write_text('\n'.join(tags)+'\n', encoding='ascii')
    reader = ROOT/'tools/destiny_skill_assets/latest/read_tags.ps1'
    with (out/'extract.log').open('w', encoding='utf8') as stream:
        result = subprocess.run(['pwsh', '-NoProfile', '-File', str(reader),
            '-TagList', str(request), '-SourceLock', str(lock_path),
            '-OutDir', str(out/'raw'), '-CharmDir', str(tiger.parent)],
            stdout=stream, stderr=subprocess.STDOUT, text=True)
    unchanged = (sha(exe) == lock['exe_sha256'] and sha(tiger) == lock['tiger_sha256']
                 and sha(BASE_LOCK) == lock['previous_lock']['sha256']
                 and all(package(Path(row['path'])) == row for row in packages))
    save(out/'verification.json', dict(schema=1, source_version=version,
        reader_sha256=sha(reader), lock_sha256=sha(lock_path),
        extraction_returncode=result.returncode, before_after_source_unchanged=unchanged,
        records=[dict(tag=tag, bytes=(out/'raw'/(tag+'.bin')).stat().st_size,
                      sha256=sha(out/'raw'/(tag+'.bin'))) for tag in tags
                 if (out/'raw'/(tag+'.bin')).exists()]))
    print((out/'extract.log').read_text('utf8'))
    if result.returncode or not unchanged:
        raise RuntimeError('Golden source extraction or before/after verification failed')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--round', required=True)
    parser.add_argument('--tags', nargs='+', required=True)
    args = parser.parse_args()
    run([tag.upper() for tag in args.tags], args.round)
