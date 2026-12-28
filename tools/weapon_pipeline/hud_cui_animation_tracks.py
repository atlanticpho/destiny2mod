"""Read authored latest-CUI property tracks without assigning gameplay states.

These live in each property group's +30 array, separate from its assignments
and connections. Time words are preserved in source units; this is not a CUI
scheduler or an interpolation implementation.
"""
import struct

from hud_graphics import typed


def decode_animation_tracks(data, groups, values, profile='latest'):
    if profile != 'latest':
        return dict(status='unsupported_profile', groups=[], runtime_verified=False)
    result = []
    for context in groups:
        for at in typed(data, context['offset'] + 48, 24, 0x80803b2b):
            name, reserved = struct.unpack_from('<II', data, at)
            nodes = []
            for node_at in typed(data, at + 8, 32, 0x80803b2d):
                node, node_reserved = struct.unpack_from('<II', data, node_at)
                duration, tail = struct.unpack_from('<II', data, node_at + 24)
                tracks = []
                for track_at in typed(data, node_at + 8, 48, 0x80803b2f):
                    prefix, property_key, extra, flags, track_duration = struct.unpack_from('<QQQII', data, track_at)
                    keys = []
                    for key_at in typed(data, track_at + 32, 16, 0x80803b33):
                        relative, reference, time_word = struct.unpack_from('<qII', data, key_at)
                        target = key_at + relative
                        if not 0 <= target <= len(data) - 4:
                            raise ValueError('CUI animation value pointer outside resource')
                        value = values.get(target, dict(kind='uninterpreted', offset=target,
                                                       raw_hex=data[target:target+4].hex()))
                        keys.append(dict(offset=key_at, value=value,
                                         reference=f'{reference:08X}', time_word=time_word))
                    tracks.append(dict(offset=track_at, property_key=f'{property_key:016X}',
                                       prefix_raw=prefix, extra_raw=extra, flags_raw=flags,
                                       duration_word=track_duration, keys=keys))
                nodes.append(dict(offset=node_at, node=node, reserved=node_reserved,
                                  duration_word=duration, tail_raw=tail, tracks=tracks))
            result.append(dict(offset=at, context_group_offset=context['offset'],
                               name_hash=f'{name:08X}', reserved=reserved, nodes=nodes))
    return dict(status='decoded', groups=result, runtime_verified=False,
                time_unit_verified=False, interpolation_verified=False,
                note='Named property tracks only; activation, property inheritance and gameplay state meanings are not inferred.')
