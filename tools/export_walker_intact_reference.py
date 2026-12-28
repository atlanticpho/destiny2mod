"""Export the author's intact BB branch as a separate, unmodified mesh reference.

This is a reference filter, not a mesh-to-cube converter. It deliberately removes
other states from the copy rather than depending on an importer's visibility flags.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
import copy
import hashlib
import json
from collections import Counter
from pathlib import Path


def descendants(node):
    groups, elements = {node['uuid']}, set()
    for child in node.get('children', []):
        if isinstance(child, dict):
            child_groups, child_elements = descendants(child)
            groups.update(child_groups)
            elements.update(child_elements)
        else:
            elements.add(child)
    return groups, elements


def export(source: Path, destination: Path):
    raw = source.read_bytes()
    source_hash = hashlib.sha256(raw).hexdigest()
    original = json.loads(raw.decode('utf-8-sig'))
    group_by_id = {g['uuid']: g for g in original['groups']}
    roots = [n for n in original['outliner'] if isinstance(n, dict)
             and group_by_id[n['uuid']]['name'] == 'normal']
    if len(roots) != 1:
        raise ValueError('Expected exactly one author-defined normal root')
    root = roots[0]
    group_ids, element_ids = descendants(root)
    output = copy.deepcopy(original)
    output['name'] = 'fallen_walker_intact_REFERENCE_mesh'
    output['elements'] = [e for e in output['elements'] if e['uuid'] in element_ids]
    output['groups'] = [g for g in output['groups'] if g['uuid'] in group_ids]
    output['outliner'] = [copy.deepcopy(root)]
    if any(not e.get('visibility', True) for e in output['elements']):
        raise ValueError('Normal branch contains individually hidden parts; review required')
    if any(not g.get('visibility', True) for g in output['groups']):
        raise ValueError('Normal branch contains hidden groups; review required')
    # Preserve the authored geometry, UVs, textures, pivots and transforms exactly.
    expected = [e for e in original['elements'] if e['uuid'] in element_ids]
    assert output['elements'] == expected
    assert output['textures'] == original['textures']
    assert len(element_ids) == len(output['elements'])
    removed = []
    for node in original['outliner']:
        if isinstance(node, dict) and node['uuid'] != root['uuid']:
            _, ids = descendants(node)
            assert ids.isdisjoint(element_ids)
            removed.append({'group': group_by_id[node['uuid']]['name'],
                            'element_count': len(ids), 'element_ids': sorted(ids)})
    destination.mkdir(parents=True, exist_ok=True)
    target = destination / 'fallen_walker_intact_reference.bbmodel'
    encoded = json.dumps(output, ensure_ascii=False, separators=(',', ':')).encode('utf-8')
    if target.exists() and target.read_bytes() != encoded:
        raise FileExistsError(f'Refusing to overwrite a changed reference: {target}')
    target.write_bytes(encoded)
    reread = json.loads(target.read_text(encoding='utf-8'))
    assert reread['elements'] == expected
    assert set(descendants(reread['outliner'][0])[1]) == element_ids
    assert hashlib.sha256(source.read_bytes()).hexdigest() == source_hash
    manifest = {
        'purpose': 'Intact SOURCE mesh reference; not the rebuilt cube model',
        'source': str(source.resolve()), 'source_sha256': source_hash,
        'reference': target.name, 'reference_sha256': hashlib.sha256(encoded).hexdigest(),
        'included_root': 'normal',
        'included_groups': [g['name'] for g in output['groups']],
        'element_count': len(output['elements']),
        'element_types': dict(Counter(e['type'] for e in output['elements'])),
        'removed_roots': removed,
        'checks': {'source_unchanged': True, 'geometry_uv_transforms_unchanged': True,
                   'embedded_textures_unchanged': True, 'no_excluded_element_ids': True},
    }
    (destination / 'reference_state.json').write_text(
        json.dumps(manifest, ensure_ascii=False, indent=2), encoding='utf-8')
    print(json.dumps({k: v for k, v in manifest.items() if k != 'removed_roots'},
                     ensure_ascii=False, indent=2))
    print('Excluded:', ', '.join(f"{r['group']} ({r['element_count']})" for r in removed))


if __name__ == '__main__':
    repo = _project_path(Path(__file__)).resolve().parents[1]
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=Path, default=_project_path(repo / 'art/enemies/fallen_walker/fallen_walker_obj.bbmodel'))
    parser.add_argument('--output', type=Path, default=_project_path(repo / 'art/enemies/fallen_walker/intact_reference_20260915'))
    args = parser.parse_args()
    export(args.source, args.output)
