"""Select input catalogs for MOD asset publishers from production resource pins."""
from functools import lru_cache
from pathlib import Path
import re


_CATALOG = re.compile(r'(?:"destiny2mod:|"destiny2mod"\s*,\s*")native_skills/([^"\n]+/catalog\.json)"')


@lru_cache(maxsize=None)
def _current(root):
    # src/main/resources/assets/destiny2mod/native_skills has a sibling Java tree.
    java = root.parents[3] / 'java'
    pins = set()
    for source in java.rglob('*.java'):
        pins.update(_CATALOG.findall(source.read_text(encoding='utf-8')))

    if not pins:
        raise ValueError(f'No production native skill catalog references found in {java}')
    return tuple(root / relative for relative in sorted(pins))


def production_skill_catalogs(root: Path, *preferred: Path):
    """Earlier source_run payloads remain usable through links in a selected catalog."""
    current = _current(root.resolve())
    preferred = tuple(path.resolve() for path in preferred)
    return tuple(dict.fromkeys([*(path for path in preferred if path in current), *current]))
