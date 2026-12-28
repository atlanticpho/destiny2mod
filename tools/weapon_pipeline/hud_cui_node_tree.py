"""Read the explicit latest CUI node tree, distinct from layout imports.

80803DB2's 80803A38 rows are (parent, child) uint16 pairs. Row ordinal is
not a node ID. This exposes ancestry; it does not evaluate inherited runtime
visibility or guess a gameplay state from a name hash.
"""
import struct

from hud_graphics import typed
from source_motion import sha


def decode_node_tree(data):
    if len(data) < 48 or struct.unpack_from('<Q', data)[0] != len(data):
        raise ValueError('Invalid CUI tree resource size')
    rows = typed(data, 8, 4, 0x80803a38)
    if len(rows) != struct.unpack_from('<H', data, 24)[0]:
        raise ValueError('CUI tree node count mismatch')
    edges = [dict(offset=at, parent=struct.unpack_from('<H', data, at)[0],
                  node=struct.unpack_from('<H', data, at+2)[0]) for at in rows]
    parents = {edge['node']: edge['parent'] for edge in edges}
    if len(parents) != len(edges):
        raise ValueError('Duplicate CUI tree node')
    if [edge['node'] for edge in edges if edge['parent'] == 0x7fff] != [0]:
        raise ValueError('Unexpected CUI tree root')
    for node in parents:
        ancestry(parents, node)
    return dict(source_sha256=sha(data),
                layout=f'{struct.unpack_from("<I", data, 28)[0]:08X}',
                edges=edges, runtime_visibility_verified=False)


def ancestry(parents, node):
    chain = []
    seen = set()
    while node != 0x7fff:
        if node in seen:
            raise ValueError('Cyclic CUI node tree')
        if node not in parents:
            raise ValueError('Missing CUI parent node')
        chain.append(node)
        seen.add(node)
        node = parents[node]
    return chain
