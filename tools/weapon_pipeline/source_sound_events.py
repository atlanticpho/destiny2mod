"""Read event identities from a latest sound resource, not its whole bank.

80809738 stores the entry event at +8, a companion event at +12, and its
bank at +24. The companion's actual actions are preserved; it is not assumed
to be a simple Stop. Neither reference proves the enclosing sequence's gate.
"""
import hashlib
import struct

UNSET = (0, 0xffffffff, 0x811c9dc5)


def decode(data, metadata, nodes, bank):
    if metadata['metadata']['Reference']['Hash32'] != 0x80809738:
        raise ValueError('Unsupported sound event resource schema')
    digest = hashlib.sha256(data).hexdigest()
    if digest != metadata['sha256'].lower():
        raise ValueError('Sound event resource checksum mismatch')
    if len(data) < 32 or struct.unpack_from('<Q', data)[0] != len(data):
        raise ValueError('Invalid sound event resource envelope')
    entry, companion = struct.unpack_from('<II', data, 8)
    if f'{struct.unpack_from("<I", data, 24)[0]:08X}' != bank:
        raise ValueError('Sound event bank reference mismatch')
    if entry in UNSET:
        raise ValueError('Missing sound entry event')
    refs = []
    for role, at, ident in [('entry', 8, entry), ('companion', 12, companion)]:
        if ident in UNSET:
            continue
        if ident not in nodes or nodes[ident].get('name') != 'CAkEvent':
            raise ValueError(f'Sound {role} event absent from referenced bank: {ident:08X}')
        refs.append(dict(role=role, offset=at, event=f'{ident:08X}'))
    return dict(schema='80809738', source_sha256=digest, bank=bank,
                entry_event=f'{entry:08X}',
                companion_event=None if companion in UNSET else f'{companion:08X}',
                references=refs, event_selection_verified=True,
                sequence_dispatch_verified=False)


def selected_events(nodes, binding):
    """Keep each referenced event once, including a companion with tail Play."""
    wanted = dict.fromkeys(int(r['event'], 16) for r in binding['references'])
    for ident in wanted:
        event = nodes.get(ident)
        if event is None or event.get('name') != 'CAkEvent':
            raise ValueError('Selected sound event no longer exists in bank')
        yield ident, event
