"""Decode only Eyes' newly resolved default target graph and interface ownership.

The original graph has a constant channel, not an admitted graphical renderer.
This audit deliberately preserves that boundary and does not install a HUD shape.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
import struct

from source_damage_labels import typed_rows
from source_motion import component_body, read, sha, write
from source_named_fields import decode_interface_accessor
from source_object_channels import component
from reticle_material import evaluate


def checked(folder, tag, schema):
    path = _project_path(Path(folder)) / f'{tag}.bin'
    blob = path.read_bytes()
    metadata = read(path.with_suffix('.json'))
    if sha(blob).lower() != metadata['sha256'].lower():
        raise ValueError(f'Current original source bytes changed: {tag}')
    if metadata['metadata']['Reference']['Hash32'] != schema:
        raise ValueError(f'Current original source schema changed: {tag}')
    if struct.unpack_from('<Q', blob)[0] != len(blob):
        raise ValueError(f'Current original source size changed: {tag}')
    return blob


def run(root, output):
    root = _project_path(Path(root))
    original = checked(_project_path(root / 'raw'), '80CEDCE6', 0x80809B06)
    body, definition = component_body(original)
    if (body, definition) != (0x788, 0x80809597):
        raise ValueError('Current target definition differs')
    if struct.unpack_from('<IIQ', original, body) != (0x80CEDCE6, 0x808095B1, 0x560):
        raise ValueError('Current target runtime backlink differs')
    graph = component(original, '80CEDCE6')
    if set(graph['channels']) != {'9051B4CA'}:
        raise ValueError('Current original target channel set differs')
    channel = graph['channels']['9051B4CA']
    if channel['inputs'] or channel['bytecode'] != '42004c00':
        raise ValueError('Current original target expression differs')
    if evaluate(channel['expression'], {}) != [1.0, 1.0, 1.0, 1.0]:
        raise ValueError('Current original target output differs')
    if not channel['forwarding']['property_range_empty']:
        raise ValueError('Current original target forwarding changed')
    if graph['namespace_tables'] != dict(local=[dict(offset=2624,
            namespace='811C9DC5', hash='9051B4CA', channel_index=0,
            target_hash='9051B4CA')], parent=[], external=[]):
        raise ValueError('Current original target namespace changed')
    namespace = checked(_project_path(root / 'graph/raw'), '80CEA088', 0x80809A81)
    properties = []
    for at in typed_rows(namespace, 0x20, 40, 0x80808453):
        key, reserved, ignored, schema, count = struct.unpack_from('<IIQII', namespace, at)
        if reserved or ignored:
            raise ValueError('Current namespace property reserved data differs')
        properties.append(dict(offset=at, hash=f'{key:08X}', schema=f'{schema:08X}',
            count=count, trailing_bytes=namespace[at+24:at+40].hex()))
    if len(properties) != 4:
        raise ValueError('Current original namespace property count differs')
    interfaces = []
    for tag in ('80CEA643', '80CEA644', '80CEA645', '80CEA646',
                '80CEA647', '80CEA648', '80CEA649'):
        blob = checked(_project_path(root / 'graph/raw'), tag, 0x80809B23)
        accessor = decode_interface_accessor(blob)
        if any(row['owner_schema'] != '808095B1' for row in accessor['entries']):
            raise ValueError('Default target interface is owned by another component')
        interfaces.append(dict(tag=tag, sha256=sha(blob), **accessor))
    searches = {}
    path = _project_path(root / 'channel-9051-hud/reference_search.json')
    if path.exists():
        search = read(path)
        searches['current_global_ui_exact_key'] = dict(checked=search['checked'],
            matches=search['matches'], source=str(path), sha256=sha(path.read_bytes()),
            negative_evidence_is_not_effect_absence=True)
    path = _project_path(root / 'graph/native-key-occurrences.json')
    if path.exists():
        searches['current_native_exact_key'] = read(path)
    report = dict(status='PASS_CURRENT_DEFAULT_GRAPH_DECODE_ONLY',
        source_component=dict(tag='80CEDCE6', sha256=sha(original),
            definition_schema='80809597', definition_body=body,
            runtime_schema='808095B1', runtime_body=0x560), graph=graph,
        source_namespace=dict(tag='80CEA088', sha256=sha(namespace), properties=properties),
        interfaces=interfaces, exact_key_searches=searches,
        graphical_renderer_recovered=False, original_hud_shape_recovered=False,
        installed=False, runtime_target_binding_verified=False, boundary=__doc__)
    write(output, report)
    print('CURRENT_EYES_DEFAULT_GRAPH: one original constant channel, 7 owned interfaces; graphical consumer remains open')
    return report


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--root', type=Path,
        default=_project_path(Path('build/ntte-current-20261010/eyes-default-target-fx')))
    parser.add_argument('--out', type=Path,
        default=_project_path(Path('build/ntte-current-20261010/eyes-default-target-fx/current-default-graph.json')))
    args = parser.parse_args()
    run(args.root, args.out)
