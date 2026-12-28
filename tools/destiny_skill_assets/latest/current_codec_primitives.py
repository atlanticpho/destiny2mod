"""Current 245048 rotation primitives, kept separate from the old shared kernel.

The companion current-byte probe independently compares these operations with
bounded native leaf functions/blocks. These are mathematical primitives only:
they do not resolve resource caches, dispatch a complete clip, solve controls,
assign timing in seconds, or identify a skill. No old decoder is executed here.
"""
import math

import numpy as np


F = np.float32
PACKED_SCALE = F(3.0518509447574615e-05)  # Current RVA 0221CD20.
UNIFORM_SCALE = F(2. / 65535.)


def packed_quaternion(words):
    """RVA6100B0: all three signed components share the same float32 factor.

    Stored order is W, X-with-Z-sign, Y. The current native function clears X's
    low bit and multiplies X by the same 1/32767 constant as W/Y. Its output
    structure contains an unused leading float, followed by X,Y,Z,W.
    """
    raw = np.asarray(words, dtype=np.uint16)
    if raw.shape != (3,):
        raise ValueError('Packed quaternion requires exactly three uint16 words')
    signed = raw.view(np.int16)
    w = F(F(signed[0]) * PACKED_SCALE)
    x_word = np.array([int(raw[1]) & 0xFFFE], dtype=np.uint16).view(np.int16)[0]
    x = F(F(x_word) * PACKED_SCALE)
    y = F(F(signed[2]) * PACKED_SCALE)
    residual = F(F(F(F(1.) - F(w * w)) - F(x * x)) - F(y * y))
    z = F(np.sqrt(F(max(0., float(residual)))))
    z = F(z * F(1 - 2 * (int(raw[1]) & 1)))
    return np.array([x, y, z, w], dtype=np.float32)


def frame_context(time_in_frames, frame_count):
    """RVA51A560, finite bounded inputs only; no FPS is inferred."""
    if not math.isfinite(time_in_frames) or not 1 <= frame_count <= 10000:
        raise ValueError('Frame context input outside verified finite bounds')
    time = F(min(max(F(time_in_frames), F(0.)), F(frame_count - 1)))
    first = min(max(int(time), 0), frame_count - 1)
    second = min(first + 1, frame_count - 1)
    fraction = F(min(max(F(time - F(first)), F(0.)), F(1.)))
    return dict(time=time, first=first, second=second, fraction=fraction,
                first_weight=F(F(1.) - fraction), second_weight=fraction)


def normalize_quaternion(value):
    """Mathematical reference for current native normalization/nlerp blocks.

    Uses sqrt instead of the x86 rsqrt approximation plus correction. The
    companion probe records their actual numerical difference explicitly.
    """
    value = np.asarray(value, dtype=np.float32)
    norm = float(np.linalg.norm(value.astype(np.float64)))
    if value.shape != (4,) or not math.isfinite(norm) or norm <= 0.:
        raise ValueError('Invalid quaternion normalization input')
    return np.asarray(value / F(norm), dtype=np.float32)


def nlerp(first, second, fraction):
    first = np.asarray(first, dtype=np.float32)
    second = np.asarray(second, dtype=np.float32)
    if float(np.dot(first, second)) < 0.:
        second = -second
    return normalize_quaternion(first + (second - first) * F(fraction))


def rotation_tangents(first, second, packed_tangent_bytes):
    """RVA16C5030 after610470 separates the two signed nibbles.

    Header floats are not substitutes for these verified immutable constants:
    slope = (end-start) + abs(n/7) * ((n/7)*0.3).
    """
    first, second = np.asarray(first, dtype=np.float32), np.asarray(second, dtype=np.float32)
    packed = np.asarray(packed_tangent_bytes, dtype=np.uint8)
    if first.shape != (4,) or second.shape != (4,) or packed.shape != (4,):
        raise ValueError('Rotation tangent inputs require four components')
    delta = np.asarray(second - first, dtype=np.float32)
    result = []
    for nibble in ((packed >> 4).astype(np.int16) - 7, (packed & 15).astype(np.int16) - 7):
        value = np.asarray(nibble.astype(np.float32) / F(7.), dtype=np.float32)
        term = np.asarray(np.abs(value) * np.asarray(value * F(.3), dtype=np.float32), dtype=np.float32)
        result.append(np.asarray(delta + term, dtype=np.float32))
    return result


def curved_rotation_raw(endpoint_words, time_deltas, tangent_bytes, time_in_frames, frame_count):
    """RVA610470 rotation curve before the caller normalizes its result.

    Data are already extracted from independently bounds-checked source arrays.
    A complete codec wrapper with its runtime array metadata is not emulated.
    """
    context = frame_context(time_in_frames, frame_count)
    times = np.asarray(time_deltas, dtype=np.uint8)
    words = np.asarray(endpoint_words, dtype=np.uint16)
    tangent_bytes = np.asarray(tangent_bytes, dtype=np.uint8)
    if len(times) == 0 or np.any(times == 0) or words.shape != (len(times) + 1, 3) or tangent_bytes.shape != (len(times), 4):
        raise ValueError('Unsupported current curve extents or zero time delta')
    cumulative = 0
    for index, delta in enumerate(times):
        end = cumulative + int(delta)
        if end >= context['second']:
            break
        cumulative = end
    else:
        raise ValueError('Current curve does not cover the requested frame')
    fraction = F(F(context['time'] - F(cumulative)) / F(delta))
    first, second = packed_quaternion(words[index]), packed_quaternion(words[index + 1])
    m0, m1 = rotation_tangents(first, second, tangent_bytes[index])
    u2, u3 = F(fraction * fraction), F(F(fraction * fraction) * fraction)
    h00 = F(F(F(2.) * u3) - F(F(3.) * u2) + F(1.))
    h10 = F(F(u3 - F(F(2.) * u2)) + fraction)
    h01 = F(F(F(3.) * u2) - F(F(2.) * u3))
    h11 = F(u3 - u2)
    return np.asarray(first * h00 + m0 * h10 + second * h01 + m1 * h11, dtype=np.float32)


def dense_packed_rotation(words, time_in_frames, frame_count):
    context = frame_context(time_in_frames, frame_count)
    words = np.asarray(words, dtype=np.uint16)
    if words.shape != (frame_count, 3):
        raise ValueError('Dense packed rotation extent differs')
    return nlerp(packed_quaternion(words[context['first']]),
                 packed_quaternion(words[context['second']]), context['fraction'])


def uniform_rotation(words, ranges, offsets, time_in_frames, frame_count):
    """Current type2 rotation reference, excluding serialized array dispatch."""
    context = frame_context(time_in_frames, frame_count)
    words = np.asarray(words, dtype=np.uint16)
    ranges, offsets = np.asarray(ranges, dtype=np.float32), np.asarray(offsets, dtype=np.float32)
    if words.shape != (frame_count, 4) or ranges.shape != (4,) or offsets.shape != (4,):
        raise ValueError('Uniform rotation extents differ')
    factor = np.asarray(ranges * F(1. / 65535.), dtype=np.float32)
    first = np.asarray(words[context['first']].astype(np.float32) * factor + offsets, dtype=np.float32)
    second = np.asarray(words[context['second']].astype(np.float32) * factor + offsets, dtype=np.float32)
    return nlerp(first, second, context['fraction'])


def fixed_range_rotation(words, time_in_frames, frame_count):
    """Current type3 rotation reference: unsigned16 * (2/65535) - 1."""
    context = frame_context(time_in_frames, frame_count)
    words = np.asarray(words, dtype=np.uint16)
    if words.shape != (frame_count, 4):
        raise ValueError('Fixed-range rotation extent differs')
    first = np.asarray(words[context['first']].astype(np.float32) * UNIFORM_SCALE - F(1.), dtype=np.float32)
    second = np.asarray(words[context['second']].astype(np.float32) * UNIFORM_SCALE - F(1.), dtype=np.float32)
    return nlerp(first, second, context['fraction'])
