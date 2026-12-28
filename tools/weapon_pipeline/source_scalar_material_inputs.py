"""Pattern-owned scalar initialization, separate from an unknown live writer.

The resource handle before a getter is a reference to the runtime row; it is
not the runtime row itself. Resolve both reciprocal offsets before reading the
80808769 authored default. Current 1649BD0 copies definition+40 to runtime+20.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import math
import struct
from pathlib import Path

from inspect_clips import array
from source_motion import read, sha, component_body
from source_named_fields import decode_interface_accessor


def discover(root, graphs):
    root = _project_path(Path(root)); raw = _project_path(root/'source/raw')
    catalog = read(_project_path(root/'source/catalog.json'))['items']
    if len(catalog) != 1:
        raise ValueError('Scalar inputs require one actual pattern owner')
    pattern = catalog[0]['pattern']; path = raw/(pattern+'.bin')
    data = path.read_bytes()
    if sha(data) != read(path.with_suffix('.json'))['sha256'].lower():
        raise ValueError('Scalar pattern SHA mismatch')
    members = [f'{struct.unpack_from("<I", data, at)[0]:08X}' for at in array(data, 8, 12)]
    by_graph = {g['component']: g for g in graphs}
    result = []
    for at in array(data, 24, 56):
        endpoints = [struct.unpack_from('<IIQII', data, at+offset) for offset in (0, 24)]
        tag, graph_schema, target, namespace, ordinal = endpoints[0]
        graph = by_graph.get(f'{tag:08X}')
        if graph is None or graph_schema != 0x808095B0:
            continue
        tag, interface_schema, interface, other_namespace, ordinal = endpoints[1]
        if interface_schema != 0x808098D2:
            continue
        if ordinal >= len(members) or members[ordinal] != f'{tag:08X}':
            raise ValueError('Scalar endpoint is outside actual pattern components')
        tag = f'{tag:08X}'; p = raw/(tag+'.bin')
        payload = p.read_bytes()
        if sha(payload) != read(p.with_suffix('.json'))['sha256'].lower():
            raise ValueError('Scalar owned component SHA mismatch')
        if component_body(payload)[1] != 0x80808766:
            continue
        relative, accessor, reserved = struct.unpack_from('<qII', payload, interface)
        handle = interface+relative
        owner, instance, runtime = struct.unpack_from('<IIQ', payload, handle)
        if owner != int(tag, 16) or instance != 0x80808768 or reserved:
            continue
        owner2, definition_schema, definition = struct.unpack_from('<IIQ', payload, runtime)
        if (owner2, definition_schema, definition) != (owner, 0x80808769, handle):
            raise ValueError('Scalar runtime/definition reciprocal reference mismatch')
        if definition+80 > len(payload) or runtime+48 > len(payload):
            raise ValueError('Scalar row outside resource')
        key, flags = struct.unpack_from('<II', payload, definition+0x30)
        key = f'{key:08X}'
        channel = graph['channels'].get(key)
        if channel is None or channel['status'] != 'engine_leaf':
            continue
        default = struct.unpack_from('<f', payload, definition+0x40)[0]
        if not math.isfinite(default):
            raise ValueError('Nonfinite authored scalar default')
        accessor = f'{accessor:08X}'
        candidates = [raw/(accessor+'.bin')]
        candidates += list(_project_path(Path('build/bow-native-inputs-20261009/sibling-accessors')).glob('*/raw/'+accessor+'.bin'))
        candidates = [p for p in candidates if p.exists()]
        if not candidates:
            continue
        blobs = {sha(p.read_bytes()): p.read_bytes() for p in candidates}
        if len(blobs) != 1:
            raise ValueError('Scalar accessor bytes are ambiguous')
        blob = next(iter(blobs.values())); descriptor = decode_interface_accessor(blob)
        if [(e['owner_schema'], e['selector']) for e in descriptor['entries']] != [('80808768', 1)]:
            continue
        result.append(dict(hash=key, component=tag, component_sha256=sha(payload),
            pattern=pattern, pattern_sha256=sha(data), pattern_binding_offset=at,
            graph=graph['component'], graph_sha256=graph['sha256'], graph_index=channel['index'],
            runtime_schema='80808768', definition_schema='80808769',
            runtime_offset=runtime, definition_offset=definition,
            authored_default_offset=definition+0x40, runtime_value_offset=runtime+0x20,
            initial_value=default, initial_bits=f'{struct.unpack_from("<I",payload,definition+0x40)[0]:08X}',
            accessor=accessor, accessor_sha256=sha(blob), selector=1, flags=flags,
            original_initialization_recovered=True, dynamic_writer_recovered=False))
    if not result:
        return None
    if len({r['hash'] for r in result}) != len(result):
        raise ValueError('Ambiguous owned scalar initializers')
    return dict(schema=1, initialization_rva='01649BD0', getter_rva='016CAD70',
        setter_rva='0008F090', minimum=-100.0, maximum=100.0, properties=result,
        dynamic_writer_recovered=False,
        boundary='Authored initialization only. Subsequent source setter/network/perk state is not decoded; no draw or ADS substitution.')
