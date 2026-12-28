"""Current 245048 pose-space sampling on unchanged owned clip bytes.

The caller supplies the actual coordinate input and its provenance. This only
selects original frames and weights; it does not invent an engine parameter,
choose a layer, or apply a pose after the rig/auxiliary consumers.
"""
import hashlib
import math
import struct

from current_layer_composition import CurrentLayerVM
from current_pose_selection import IMAGE_SHA
from unicorn import x86_const as x


def authored_mode(clip: bytes):
    """D79890: an absent coordinate block disables the secondary consumer.

    The header byte alone is not a mode when body+40 is null. In particular,
    ordinary time clips can have a zero header byte and no pose-space data.
    174FB30 skips those clips before calling 3E0870.
    """
    if len(clip) < 0x148:
        raise ValueError('Missing original pose-space header')
    offset = struct.unpack_from('<q', clip, 0x50)[0]
    if offset == 0:
        return -1
    if not 0 <= 0x50 + offset <= len(clip) - 0x20:
        raise ValueError('Original coordinate block outside the clip')
    return struct.unpack_from('<b', clip, 0x147)[0]


def sample(vm: CurrentLayerVM, clip: bytes, coordinates):
    if vm.n.sha256 != IMAGE_SHA:
        raise ValueError('Current pose-space image differs')
    if len(coordinates) != 2 or not all(math.isfinite(v) for v in coordinates):
        raise ValueError('Pose-space input must be two finite coordinates')
    if not 0x182 <= len(clip) <= 0x200000:
        raise ValueError('Pose-space clip outside the existing source arena')
    frames = struct.unpack_from('<H', clip, 0x140)[0]
    mode = authored_mode(clip)
    if not frames or mode not in (0, 1, 2, 3):
        raise ValueError('Unsupported current authored pose-space mode')
    # Current 1756BAE/1756BBC passes the unchanged resource body (+16).
    # D79890 reads body+137, while D79060 follows body+40 coordinate data.
    # The old SK2999 clip header adaptation is deliberately absent here.
    vm.u.mem_write(vm.SOURCE, clip)
    weights = vm.ARENA + 0x9000
    indices = weights + 32
    previous = indices + 32
    vm.u.mem_write(weights, bytes([0xA5]) * 64)
    vm.u.mem_write(previous, struct.pack('<i', -1))
    fbits = lambda value: struct.unpack('<I', struct.pack('<f', value))[0]
    vm.call(0x3E0870, dict(R8=vm.SOURCE + 16, R9=3,
            XMM0=fbits(coordinates[0]), XMM1=fbits(coordinates[1])),
            struct.pack('<3Q', weights, indices, previous))
    if not (vm.u.reg_read(x.UC_X86_REG_RAX) & 255):
        raise ValueError('Original pose-space sampler rejected the input')
    ws = struct.unpack('<3f', vm.u.mem_read(weights, 12))
    ids = struct.unpack('<3i', vm.u.mem_read(indices, 12))
    samples = []
    for frame, weight in zip(ids, ws):
        if not math.isfinite(weight) or weight < 0:
            raise ValueError('Invalid original pose-space weight')
        if weight == 0:
            continue
        if not 0 <= frame < frames:
            raise ValueError('Original pose-space frame outside owned clip')
        samples.append(dict(frame=frame, weight=weight))
    if not samples or abs(sum(r['weight'] for r in samples) - 1) > 1e-5:
        raise ValueError('Original pose-space samples do not cover the input')
    return dict(samples=samples, coordinates=list(coordinates), source_mode=mode,
        source_sha256=hashlib.sha256(clip).hexdigest(), current_image_sha256=vm.n.sha256,
        sampler='003E0870', mode_reader='00D79890', coordinate_data_reader='00D79060',
        current_layer_consumer='0174F690 ->0174FB30 ->003E0870',
        current_consumer_call='0174FBFF', clip_header_adapted=False,
        input_producer_recovered=False)
