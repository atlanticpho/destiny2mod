"""Install the four actual 2BCA requested clips without inventing input modes.

The request-list reader, selector and complete source animation conversion are
checked by the pinned authoring tools. Existing actions/bindings stay bytewise
in place. These entries are not new selectable supers or inferred hit markers.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import hashlib
import json
import subprocess
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
SOURCE = _project_path(Path('E:/A2/solar_burning_maul_20261018_run1/attack_entry'))
MANIFEST_SHA = 'ac735ca42ad7ff219f67a92e370db2f77b69a0942d77d4de9db79c3449a7f87a'
PRODUCERS = {
    'stage_requested_runtime_names.py': 'f2fec98283f98c71c01c8a9f2ff4da41ce29d141b011e7aa7fb77dbe27e165ca',
}
IDS = {'8EAC5CAB': 182, '7843564F': 183, 'D8D0835E': 184, '73AC484E': 185}
REGISTRY = _project_path(ROOT/'src/main/resources/data/destiny2mod/guardian_native_sequence_actions.json')


def digest(data):
    return hashlib.sha256(data).hexdigest()


def stage():
    for name, expected in PRODUCERS.items():
        path = SOURCE/name
        assert digest(path.read_bytes()) == expected, ('Changed source producer', path)
        subprocess.run([sys.executable, str(path), '--check'], cwd=ROOT, check=True)
    path = SOURCE/'requested_runtime_actions_manifest.json'
    raw = path.read_bytes()
    assert digest(raw) == MANIFEST_SHA
    source = json.loads(raw)
    assert {row['request'] for row in source['actions']} == set(IDS)
    assets, actions, bindings = {}, [], []
    for row in source['actions']:
        data = _project_path(Path(row['asset']['path'])).read_bytes()
        assert (len(data), digest(data)) == (row['asset']['bytes'], row['asset']['sha256'])
        target = _project_path(ROOT/'src/main/resources'/row['desired_resource_path'])
        assert target.parent == _project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations')
        clip = target.stem
        runtime = json.loads(data)
        assert runtime['length_ticks'] == row['duration_ticks'] and row['scope'] == 'body'
        assets[target] = data
        actions.append(dict(action=IDS[row['request']], clip=clip, duration_ticks=row['duration_ticks'],
            target_scope='body', source_clip=row['source_clip'], source_key=row['request'],
            source_runtime_sha256=row['asset']['sha256'], native_release_event_confirmed=False,
            original_2BCA_request_selection_recovered=True, source_event_semantics_recovered=False))
        bindings.append(dict(inventory_hash=2747500760, character_class='titan', element='solar',
            category='super', title='燃烧锻锤 / '+row['request'], action=IDS[row['request']],
            source_key=row['request'], MC_primary=False, native_release_event_confirmed=False))
    return assets, actions, bindings


def apply(install):
    assets, actions, bindings = stage()
    original = REGISTRY.read_bytes()
    text = original.decode('utf-8')
    newline = '\r\n' if '\r\n' in text else '\n'
    old = json.loads(text)
    have = {row['action'] for row in old['actions']}
    assert not (have & set(IDS.values())) or set(IDS.values()) <= have
    if not (have & set(IDS.values())):
        assert install, 'Actual requested Maul actions have not been installed'
        def rows(values):
            return (','+newline).join(newline.join('    '+line for line in
                json.dumps(row, indent=2, ensure_ascii=False).splitlines()) for row in values)
        marker = newline+'  ],'+newline+'  "bindings": ['
        assert text.count(marker) == 1
        text = text.replace(marker, ','+newline+rows(actions)+marker, 1)
        marker = newline+'  ],'+newline+'  "source_phase_assignment": '
        assert text.count(marker) == 1
        text = text.replace(marker, ','+newline+rows(bindings)+marker, 1)
        updated = json.loads(text)
        assert updated['actions'][:-4] == old['actions'] and updated['bindings'][:-4] == old['bindings']
        backup = _project_path(ROOT/'build/solar-maul-attacks-20261018/registry-before-requested-actions.json')
        backup.parent.mkdir(parents=True, exist_ok=True)
        if backup.exists():
            assert backup.read_bytes() == original, 'Different registry baseline already saved'
        else:
            backup.write_bytes(original)
        REGISTRY.write_bytes(text.encode('utf-8'))
    current = json.loads(REGISTRY.read_bytes())
    for row in actions:
        assert [r for r in current['actions'] if r['action'] == row['action']] == [row]
    for row in bindings:
        assert [r for r in current['bindings'] if r['action'] == row['action']] == [row]
    for target, data in assets.items():
        if target.exists():
            assert target.read_bytes() == data, ('Existing source asset changed', target)
        else:
            assert install, ('Requested original clip is not packaged', target)
            target.write_bytes(data)
    print(json.dumps(dict(development_asset_check=True, actions=IDS, source_clips=4,
        installed=True, control_modes_inferred=False, source_hit_markers_assigned=False,
        user_visual_acceptance=False), ensure_ascii=False))


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--install', action='store_true')
    args = parser.parse_args()
    apply(args.install)
