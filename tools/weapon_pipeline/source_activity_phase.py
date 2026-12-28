"""Current activity-local engine input kind 1 (hash 8678B610).

16DFBE0/3ED670 divide each active source time by its selected action duration;
1752520 stores the clamped fraction at +10 in that activity's 24-byte slot.
9E28D0 selects the slot and 16E69C0 returns its fraction as engine kind 1.
The caller must supply the actual selected action time, including its authored
duration scale. This is not player age, a layer's independent clock or a
fallback value for an unavailable activity.
"""
import math
import struct
from hud_graphics import f32

ENGINE_KIND = 1
PARAMETER_HASH = '8678B610'
CURRENT_IMAGE_SHA = '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'


def clip_duration(clip):
    """D78E20 on an original clip: signed frame count minus one, at 30 Hz."""
    if len(clip) < 0x142:
        raise ValueError('Missing original clip duration header')
    frames = struct.unpack_from('<h', clip, 0x140)[0]
    if frames <= 1:
        raise ValueError('Original clip has no positive action duration')
    return f32(f32(frames - 1) * f32(1 / 30))


def normalized_phase(elapsed_seconds, duration_seconds):
    if not math.isfinite(elapsed_seconds) or not math.isfinite(duration_seconds) or duration_seconds <= 0:
        raise ValueError('Actual selected action time and positive duration required')
    return f32(min(1., max(0., f32(f32(elapsed_seconds) / f32(duration_seconds)))))


def phase_at_source_frame(frame, clip, *, duration_scale=1.):
    """Conversion adapter for an explicitly sampled original action frame.

    A selected bank row scales both elapsed source time and source duration.
    Its ratio stays unchanged; retaining the scale here makes that provenance
    explicit and prevents confusing clip seconds with scaled action seconds.
    """
    if not math.isfinite(frame) or not math.isfinite(duration_scale) or duration_scale <= 0:
        raise ValueError('Actual source frame and positive authored duration scale required')
    duration = f32(clip_duration(clip) * f32(duration_scale))
    elapsed = f32(f32(f32(frame) * f32(1 / 30)) * f32(duration_scale))
    return normalized_phase(elapsed, duration)
