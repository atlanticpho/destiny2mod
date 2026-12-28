"""Resolve former project data paths without redirecting temporary test projects.

Production source/build paths stay in the MOD repository. Historical metadata
keeps its original paths; readers can pass those paths through this resolver.
"""
from functools import lru_cache
import json
import os
from pathlib import Path

PROJECT_ROOT = Path(__file__).resolve().parents[1]
WORKSPACE_ROOT = Path(os.environ.get('DESTINY2_WORKSPACE', str(PROJECT_ROOT.parent / 'destiny2mod-workspace')))
_CORE_BUILD = {'classes','resources','generated','libs','tmp','reports','test-results',
               'moddev','solar-native','catalog-compat','backpack-compat','jei-compat',
               'playeranimator-compat','animation-system-checks'}

@lru_cache(maxsize=1)
def _mapping():
    entries = json.loads(Path(__file__).with_name('workspace-path-map.json').read_text(encoding='utf-8'))
    return {key.casefold(): value for key, value in entries.items()}

def resolve_project_path(value):
    """Preserve the input type and remap only this actual project's data paths."""
    if not isinstance(value, (str, os.PathLike)):
        return value
    try:
        raw_path = os.fspath(value)
        extended = raw_path.startswith('\\\\?\\') and not raw_path.startswith('\\\\?\\UNC\\')
        path = Path(os.path.abspath(raw_path[4:] if extended else raw_path))
        try:
            relative = path.relative_to(PROJECT_ROOT).as_posix()
        except ValueError:
            relative = '@workspace/' + path.relative_to(WORKSPACE_ROOT).as_posix()
    except (ValueError, TypeError, OSError):
        return value
    key = relative
    mapping = _mapping()
    result = None
    while key:
        if key.casefold() in mapping:
            entry = mapping[key.casefold()]
            base = PROJECT_ROOT if entry['base'] == 'project' else WORKSPACE_ROOT
            result = base / (entry['path'] + relative[len(key):])
            break
        key = key.rpartition('/')[0]
    if result is None and relative.casefold().startswith('build/'):
        tail = relative[6:]
        name = tail.split('/')[0]
        if name.casefold() in _CORE_BUILD:
            return value
        if name == 'releases':
            result = WORKSPACE_ROOT / 'releases' / tail[len(name):].lstrip('/')
        elif name.startswith('renegades-frozen-') or name == 'mod-backups':
            result = WORKSPACE_ROOT / 'archive/builds' / tail
        elif any(s in name for s in ('client','gametest','smoke')) or name.endswith(('-host','-observer')):
            result = WORKSPACE_ROOT / 'validation/runs' / tail
        else:
            result = WORKSPACE_ROOT / 'research/runs' / tail
    if result is None:
        return value
    rendered = str(result)
    if extended or len(rendered) >= 248:
        rendered = '\\\\?\\' + rendered
    if isinstance(value, str):
        suffix = '/' if value.endswith(('/', '\\')) else ''
        return rendered + suffix
    return Path(rendered)

if __name__ == '__main__':
    import sys
    for argument in sys.argv[1:]:
        print(resolve_project_path(argument))
