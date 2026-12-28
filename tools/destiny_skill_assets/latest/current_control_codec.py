"""Independent build-245048 serialized control evaluator.

This does not import the old shared codec or produce bone poses. Source array
classes, maps and extents are checked before evaluation. The companion probe
checks complete type2/3 wrappers and bounded type1 paths against current bytes;
runtime starts-type initialization, rig solving and skill identity stay separate.
"""
import struct

import numpy as np

import current_codec_primitives as rotation
from trace_action_graph import typed
from trace_player import resource

F = np.float32
CODEC_CLASSES = {1: 0x80808B43, 2: 0x80808B42, 3: 0x80808B40}


def array(data, head, stride, cls, fmt):
    offsets = typed(data, head, stride, cls)
    value = np.array([struct.unpack_from('<' + fmt, data, p)[0] for p in offsets])
    return value, dict(header_offset=head, stride=stride, element_class=f'{cls:08X}',
                      count=len(offsets), data_offset=offsets[0] if offsets else None,
                      raw_header_hex=data[head:head + 16].hex())


def slice_checked(value, start, size, purpose):
    if not 0 <= start <= start + size <= len(value):
        raise ValueError(f'{purpose} outside its declared source array')
    return value[start:start + size]


def linear_endpoints(words, value_range, value_offset):
    return np.asarray(np.asarray(words, dtype=np.int16).astype(np.float32) * rotation.PACKED_SCALE *
                      F(value_range) + F(value_offset), dtype=np.float32)


def curved_linear(track, time, frames):
    context = rotation.frame_context(time, frames)
    cumulative = 0
    for index, delta in enumerate(track['times']):
        if cumulative + int(delta) >= context['second']:
            break
        cumulative += int(delta)
    else:
        raise ValueError('Current curve does not cover requested frame')
    u = F(F(context['time'] - F(cumulative)) / F(delta))
    endpoints = linear_endpoints(track['words'][index:index + 2], track['range'], track['offset'])
    first, second = endpoints
    packed = track['tangents'][index].astype(np.uint8)
    slopes = []
    for nibble in ((packed >> 4).astype(np.int16) - 7, (packed & 15).astype(np.int16) - 7):
        value = np.asarray(nibble.astype(np.float32) / F(7.), dtype=np.float32)
        slopes.append(np.asarray(second - first + np.abs(value) * np.asarray(value * F(.3), dtype=np.float32), dtype=np.float32))
    u2, u3 = F(u * u), F(F(u * u) * u)
    h00 = F(F(F(F(2.) * u3) - F(F(3.) * u2)) + F(1.))
    h10, h01, h11 = F(F(u3 - F(F(2.) * u2)) + u), F(F(F(3.) * u2) - F(F(2.) * u3)), F(u3 - u2)
    return np.asarray(first * h00 + slopes[0] * h10 + second * h01 + slopes[1] * h11, dtype=np.float32)


def evaluate(track, time, frames):
    context = rotation.frame_context(time, frames)
    v, kind = track['version'], track['component']
    if v == 1:
        if kind == 'rotation':
            if track['kind'] == 'dense':
                return rotation.dense_packed_rotation(track['words'].astype(np.uint16), time, frames)
            return rotation.normalize_quaternion(rotation.curved_rotation_raw(track['words'].astype(np.uint16),
                track['times'], track['tangents'], time, frames))
        if track['kind'] == 'curve':
            return curved_linear(track, time, frames)
        first, second = linear_endpoints(track['words'][[context['first'], context['second']]], track['range'], track['offset'])
    elif kind == 'rotation':
        if v == 2:
            return rotation.uniform_rotation(track['words'], track['range'], track['offset'], time, frames)
        return rotation.fixed_range_rotation(track['words'], time, frames)
    else:
        words = track['words'][[context['first'], context['second']]].astype(np.float32)
        if kind == 'scale':
            # Current 60EEE0 / 21155C0 multiply before dividing by 65535.
            endpoints = np.asarray(np.asarray(words * track['range'], dtype=np.float32) / F(65535.) + track['offset'], dtype=np.float32)
        else:
            factor = np.asarray(track['range'] * F(1. / 65535.), dtype=np.float32)
            endpoints = np.asarray(words * factor + track['offset'], dtype=np.float32)
        first, second = endpoints
    if kind == 'scale':
        return np.asarray(first * context['first_weight'] + second * context['second_weight'], dtype=np.float32)
    return np.asarray(first + (second - first) * context['fraction'], dtype=np.float32)


def parse_codec(data, ptr, frames, span):
    value = resource(data, ptr)
    if value is None:
        return None
    cls, payload = value
    version, ns, nr, nt = struct.unpack_from('<4H', data, payload)
    if version == 0:
        raise ValueError('Current type0 80808B44 declaration/instructions traced, but no real corpus sample verified')
    if CODEC_CLASSES.get(version) != cls or max(ns, nr, nt) > span:
        raise ValueError('Current codec class/version/count mismatch')
    arrays, records, tracks, maps = {}, [], [], []
    counts = (ns, nr, nt)
    for offset, count in zip((0xA8, 0xB8, 0xC8) if ptr == 16 else (0xD8, 0xE8, 0xF8), counts):
        values, record = array(data, offset, 2, 0x8080000A, 'H')
        if len(values) != count or len(set(map(int, values))) != count or np.any(values >= span):
            raise ValueError('Control-map count/uniqueness/range differs')
        maps.append(values.astype(np.int64))
        records.append(dict(role='channel_map', **record))
    if version == 1:
        for relative, stride, array_cls, fmt in ((16, 2, 0x80800006, 'h'), (32, 2, 0x80800006, 'h'),
                (48, 1, 0x80800009, 'B'), (64, 1, 0x80800009, 'B'),
                (80, 4, 0x8080000F, 'f'), (96, 4, 0x8080000F, 'f'), (112, 2, 0x80800006, 'h')):
            arrays[relative], record = array(data, payload + relative, stride, array_cls, fmt)
            records.append(dict(role='codec_array', **record))
        if len(arrays[112]) != ns + nr + nt + 1 or len(arrays[80]) != ns + nt or len(arrays[96]) != ns + nt:
            raise ValueError('Current starts/range/offset array counts differ')
        consumed = {16: [], 32: [], 64: []}
        selector = 0
        for component, count, width, tangent_width, channels in zip(('scale', 'rotation', 'translation'), counts, (1, 3, 3), (1, 4, 3), maps):
            for index in range(count):
                start = int(arrays[112][selector]); selector += 1
                if start == 0:
                    raise ValueError('Zero selector not admitted by verified source layout')
                track = dict(version=version, component=component, track=index, channel=int(channels[index]),
                    selector_raw=start, selector_offset=records[-1]['data_offset'] + (selector - 1) * 2,
                    kind='dense' if start < 0 else 'curve')
                if component != 'rotation':
                    parameter = index if component == 'scale' else ns + index
                    track.update(range=F(arrays[80][parameter]), offset=F(arrays[96][parameter]))
                base = abs(start) - 1
                if start < 0:
                    size = frames * width
                    track['words'] = slice_checked(arrays[16], base, size, 'Dense samples').astype(np.int16).reshape(frames, width)
                    track['word_offset'] = payload + 16 + 8 + struct.unpack_from('<q', data, payload + 24)[0] + 16 + base * 2
                    consumed[16].append((base, base + size))
                else:
                    ti, tangent, count = map(int, slice_checked(arrays[32], base, 3, 'Curve header'))
                    if not 0 < count <= 4096 or ti < 0 or tangent < 0:
                        raise ValueError('Curve header outside verified signed bounds')
                    size = (count + 1) * width
                    track['words'] = slice_checked(arrays[32], base + 3, size, 'Curve endpoints').astype(np.int16).reshape(count + 1, width)
                    track['times'] = slice_checked(arrays[48], ti, count, 'Curve time deltas').astype(np.uint8)
                    track['tangents'] = slice_checked(arrays[64], tangent, count * tangent_width, 'Curve tangents').astype(np.uint8).reshape(count, tangent_width)
                    if np.any(track['times'] == 0) or int(track['times'].astype(np.int64).sum()) != frames - 1:
                        raise ValueError('Curve time coverage differs from finite frame extent')
                    for key, relative, source_index, stride in (('word_offset', 32, base + 3, 2), ('time_offset', 48, ti, 1), ('tangent_offset', 64, tangent, 1)):
                        track[key] = payload + relative + 8 + struct.unpack_from('<q', data, payload + relative + 8)[0] + 16 + source_index * stride
                    track['segment_count'] = count
                    consumed[32].append((base, base + 3 + size))
                    consumed[64].append((tangent, tangent + count * tangent_width))
                tracks.append(track)
        for relative, used in consumed.items():
            extent = sorted(i for a, b in used for i in range(a, b))
            if extent != list(range(len(arrays[relative]))):
                raise ValueError('Current track ownership does not cover source array exactly')
    else:
        if struct.unpack_from('<I', data, payload + 16)[0] != frames:
            raise ValueError('Current codec frame count differs')
        relative = 24 if version == 2 else 56
        raw, record = array(data, payload + relative, 2, 0x8080000A, 'H')
        records.append(dict(role='codec_samples', **record))
        parameters = ns + 4 * nr + 3 * nt
        if len(raw) != frames * parameters:
            raise ValueError('Current quantized sample count differs')
        if version == 2:
            ranges, record = array(data, payload + 40, 4, 0x8080000F, 'f'); records.append(record)
            offsets, record = array(data, payload + 56, 4, 0x8080000F, 'f'); records.append(record)
            if len(ranges) != parameters or len(offsets) != parameters:
                raise ValueError('Current quantization parameter count differs')
        else:
            header = np.array(struct.unpack_from('<8f', data, payload + 20), dtype=np.float32)
            ranges = np.r_[np.repeat(header[0], ns), np.repeat(F(2.), 4 * nr), np.tile(header[2:5], nt)]
            offsets = np.r_[np.repeat(header[1], ns), np.repeat(F(-1.), 4 * nr), np.tile(header[5:8], nt)]
        parameter = 0
        for component, count, width, channels in zip(('scale', 'rotation', 'translation'), counts, (1, 4, 3), maps):
            for index in range(count):
                start = parameter * frames
                words = raw[start:start + frames * width].astype(np.uint16).reshape(frames, width)
                tracks.append(dict(version=version, component=component, track=index, channel=int(channels[index]), kind='uniform',
                    words=words, range=ranges[parameter:parameter + width].astype(np.float32),
                    offset=offsets[parameter:parameter + width].astype(np.float32),
                    word_offset=records[3]['data_offset'] + start * 2))
                parameter += width
    return dict(pointer_offset=ptr, payload_offset=payload, codec_class=f'{cls:08X}', version=version,
        counts=[ns, nr, nt], frames=frames, tracks=tracks, maps=maps, array_records=records)


def parse_clip(data):
    if len(data) < 0x198 or struct.unpack_from('<Q', data)[0] != len(data):
        raise ValueError('Current clip size/header mismatch')
    frames, nodes, span, mode = struct.unpack_from('<4H', data, 0x140)
    if not 1 <= frames <= 10000 or not 1 <= nodes <= 512 or not 1 <= span <= 512:
        raise ValueError('Current source dimensions outside verified bounds')
    codecs = [parse_codec(data, ptr, 1 if ptr == 16 else frames, span) for ptr in (16, 24)]
    codecs = [c for c in codecs if c is not None]
    claimed = [set(), set(), set()]
    for c in codecs:
        for channels, prior in zip(c['maps'], claimed):
            if prior.intersection(map(int, channels)):
                raise ValueError('Constant/dynamic channel ownership overlaps')
            prior.update(map(int, channels))
    return dict(frames=frames, model_nodes=nodes, channel_span=span, mode_raw=mode, codecs=codecs)


def evaluate_clip(clip, time):
    span = clip['channel_span']
    result = np.zeros((span, 8), dtype=np.float32)
    result[:, 3] = result[:, 7] = F(1.)
    masks = np.zeros((3, span), dtype=bool)
    for codec in clip['codecs']:
        for track in codec['tracks']:
            value = evaluate(track, 0. if codec['pointer_offset'] == 16 else time, codec['frames'])
            component, channel = track['component'], track['channel']
            row, columns = {'scale': (0, slice(7, 8)), 'rotation': (1, slice(0, 4)), 'translation': (2, slice(4, 7))}[component]
            result[channel, columns] = value
            masks[row, channel] = True
    if not np.isfinite(result).all():
        raise ValueError('Current evaluated control output is not finite')
    return result, masks
