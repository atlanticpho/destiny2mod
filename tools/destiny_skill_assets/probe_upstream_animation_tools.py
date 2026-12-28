"""Freeze primary upstream source metadata; never install or execute fetched code.

The bounded filename/schema audit is not a claim of a compatible animation
decoder. Both upstream heads are recorded separately from the game's version.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import urllib.request

REPOS = ('MontagueM/Charm', 'DeltaDesigns/Charm')
FILES = ('README.md', 'Tiger/Schema/Entity/Entity.cs', 'Tiger/Schema/Entity/EntityResource.cs',
         'Tiger/Schema/Entity/EntityControlRig.cs', 'Tiger/Schema/Entity/EntitySkeleton.cs',
         'Tiger/Schema/Entity/EntityStructs.cs')
TERMS = ('80808BE0', 'E08B8080', '808081DE', 'DE818080', '80803833', '33388080',
         '80803905', '05398080', 'Animation', 'ControlRig', 'Skeleton')


def sha(data):
    return hashlib.sha256(data).hexdigest()


def fetch(url):
    request = urllib.request.Request(url, headers={'User-Agent': 'destiny-skill-source-audit'})
    with urllib.request.urlopen(request, timeout=30) as response:
        return response.read(), response.url


def inspect(repo, out):
    folder = _project_path(out / repo.replace('/', '-'))
    folder.mkdir(parents=True, exist_ok=True)
    requests, artifacts = [], []

    def save(url, path):
        raw, actual_url = fetch(url)
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(raw)
        row = dict(requested_url=url, final_url=actual_url, path=str(path.resolve()), bytes=len(raw), sha256=sha(raw))
        requests.append(row)
        return raw

    metadata = json.loads(save('https://api.github.com/repos/' + repo, folder / 'repository.json'))
    branch = metadata['default_branch']
    ref = json.loads(save(f'https://api.github.com/repos/{repo}/git/ref/heads/{branch}', folder / 'ref.json'))
    head = ref['object']['sha']
    tree = json.loads(save(f'https://api.github.com/repos/{repo}/git/trees/{head}?recursive=1', folder / 'tree.json'))
    if tree.get('truncated'):
        raise ValueError('Refuse a truncated upstream tree')
    paths = {r['path'] for r in tree['tree'] if r['type'] == 'blob'}
    named = sorted(p for p in paths if any(s in p.lower() for s in ('anim', 'skeleton', 'controlrig')))
    for source in FILES:
        if source not in paths:
            artifacts.append(dict(path=source, missing=True))
            continue
        url = f'https://raw.githubusercontent.com/{repo}/{head}/{source}'
        raw = save(url, folder / 'source' / source)
        lines = raw.decode('utf-8-sig').splitlines()
        occurrences = [dict(line=i + 1, text=line, terms=[t for t in TERMS if t in line])
                       for i, line in enumerate(lines) if any(t in line for t in TERMS)]
        artifacts.append(dict(source_path=source, primary_url=f'https://github.com/{repo}/blob/{head}/{source}',
                              sha256=sha(raw), occurrences=occurrences))
    return dict(requested_repository=repo, actual_repository=metadata['full_name'], branch=branch, head=head,
                repository_push_time=metadata.get('pushed_at'), tree_entries=len(tree['tree']), truncated=False,
                filename_candidates=named, requests=requests, bounded_sources=artifacts,
                compatible_current_game_decoder_verified=False, fetched_code_executed=False)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, default=_project_path(Path('build/current-upstream-animation-tools-20261010')))
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    results, failures = [], []
    with ThreadPoolExecutor(max_workers=2) as pool:
        jobs = [(repo, pool.submit(inspect, repo, args.out)) for repo in REPOS]
        for repo, job in jobs:
            try:
                results.append(job.result())
            except Exception as error:
                failures.append(dict(repository=repo, type=type(error).__name__, message=str(error)))
    report = dict(time_utc=datetime.now(timezone.utc).isoformat(), analysis_tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),
                  repositories=results, failures=failures, scope='Two upstream default heads, full filename trees and six selected source files each.',
                  compatible_current_game_decoder_verified=False, upstream_code_executed=False, tools_installed=False,
                  skill_binding_verified=False, source_exe_version_inferred_from_upstream=False,
                  refusal=['Filename or generic FBX SDK classes are not evidence of a Destiny animation decoder.',
                           'Public source schema annotations require current native/type/file validation before use.',
                           'This bounded scan does not establish absence of implementations under other names or repositories.'])
    (args.out / 'upstream_tool_probe.json').write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(dict(repositories=len(results), failures=failures,
                         heads={r['actual_repository']: r['head'] for r in results}, compatible_current_decoder=False)))
    if not results:
        raise SystemExit(1)


if __name__ == '__main__':
    main()
