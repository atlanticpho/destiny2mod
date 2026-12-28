"""Compact completed Captain validation runs, keeping registered evidence in place.

Dry run by default. Use --apply with exact run names only after reviewing the
output and any outstanding investigations. Never operates on other families.
"""
import argparse
from datetime import datetime, timezone
from pathlib import Path
import re
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from artifact_store import ArtifactStore, atomic_json, identity

FAMILY = 'captain-combat'
SUPERSEDED = 'captain-combat-20261222'
GENERATED = {'agent', 'checks', 'runchecks', 'entrychecks', 'resources', 'test-server', 'PackagePathsCaches'}
ENVIRONMENT = {'saves', 'config', 'defaultconfigs', 'logs', 'shaderpacks', 'resourcepacks',
               'mods', 'downloads', '.destiny2mod', 'screenshots', 'shaderpacks_disabled'}
TEMP_FILES = {'options.txt', 'usercache.json', 'usernamecache.json', 'captain-test-only',
              'frames.json', 'sent.json', 'releases.json', 'ticks.json'}


def disposable(rel, links):
    if rel.as_posix() in links or rel.suffix in ('.jfr', '.hprof') or rel.name in ('gc.log', 'regions.log'):
        return False
    head, *tail = rel.parts
    if head in GENERATED:
        return True
    if not tail:
        return rel.suffix == '.class' or rel.name in ('restore.log', 'compile.log')
    if not head.endswith(('-photon', '-vanilla')):
        return False
    if tail[0] in ENVIRONMENT:
        return True
    return len(tail) == 1 and (rel.name in TEMP_FILES or rel.suffix == '.png')


def plan(store, row, running):
    if len(row['paths']) != 1 or row['state'] != 'complete':
        raise ValueError('Expected one completed run')
    root = store.safe(row['paths'][0], False)
    if (root.parent != store.root/'validation/runs' or not root.name.startswith('captain-')
            or store.protected(root) or root.as_posix().lower() in running):
        raise ValueError(f'Protected, busy or out of scope: {root}')
    expected = {Path(x['path']): x['identity'] for x in row['files']}
    actual = {}
    for f in root.rglob('*'):
        store.safe(f, False)
        if f.is_file():
            actual[f] = identity(f)
    if any(expected.get(f) != meta for f, meta in actual.items()):
        raise ValueError(f'{root} has new or changed files')
    missing = set(expected) - set(actual)
    # Gradle may have cleared the previous task's compiled output itself.
    if any(f.suffix != '.class' or f.relative_to(root).parts[0] not in GENERATED for f in missing):
        raise ValueError(f'{root} missing registered evidence')
    links = set()
    for report in root.glob('*.html'):
        html = report.read_text(encoding='utf8')
        links.update(re.findall(r'''(?:src|href)=["']([^"'?#]+)''', html))
        links.update(re.findall(r'''[\w-]+-(?:photon|vanilla)/[\w.-]+\.png''', html))
    remove = [f for f in actual if root.name == SUPERSEDED or disposable(f.relative_to(root), links)]
    if not remove or (root.name != SUPERSEDED and len(remove) == len(actual)):
        raise ValueError(f'{root}: no known archive policy')
    return root, actual, remove


def compact(names, apply=False, store=None):
    store = store or ArtifactStore()
    with store.lock():
        rows = store.records()
        complete = sorted((r for r in rows if r['family'] == FAMILY and r['state'] == 'complete'),
                          key=lambda r: r['created'])
        keep = store.policy['validation_retention'][FAMILY]['full_runs']
        if keep < 2:
            raise ValueError('Keep the two latest completed runs')
        older = {Path(r['paths'][0]).name: r for r in complete[:-keep]}
        if not names or not set(names) <= older.keys() or len(names) != len(set(names)):
            raise ValueError('Select only distinct completed historical Captain runs')
        running = store.running_references()
        plans = [(older[name], *plan(store, older[name], running)) for name in names]
        for row, root, actual, remove in plans:
            total = sum(actual[f][2] for f in remove)
            print(root.name, 'remove', len(remove), 'bytes', total, 'retain', len(actual)-len(remove))
            if not apply:
                continue
            # No directory-wide removal. Recheck every exact registered leaf.
            for f in remove:
                if store.safe(f, False) != f or identity(f) != actual[f]:
                    raise RuntimeError(f'Changed during cleanup: {f}')
                f.unlink()
                del actual[f]
            for d in sorted((d for d in root.rglob('*') if d.is_dir()), key=lambda d: -len(d.parts)):
                if not any(d.iterdir()):
                    store.safe(d, False).rmdir()
            if not actual:
                root.rmdir()
            row.update(state='archived' if actual else 'retired', pinned=bool(actual), disposable=False,
                       compacted=datetime.now(timezone.utc).isoformat(), removed_bytes=total,
                       files=[dict(path=str(f), identity=meta) for f, meta in actual.items()])
            atomic_json(store.index, rows)


if __name__ == '__main__':
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument('names', nargs='+')
    cli.add_argument('--apply', action='store_true')
    args = cli.parse_args()
    compact(args.names, args.apply)
