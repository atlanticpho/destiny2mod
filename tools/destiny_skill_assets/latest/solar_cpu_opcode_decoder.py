"""Private 245048 CPU particle decoder extension; no shared module mutation.

Only opcodes encountered in the locked Solar program batch are added.
AST decoding never supplies missing source banks, channels or transform slots.
Original handler arithmetic and its limits are archived by audit_solar_cpu_opcodes.
This module does not decode the particle GPU birth/update/prepare ABI.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import inspect
from pathlib import Path
import struct
import sys

import numpy as np

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path.insert(0, str(_project_path(ROOT / 'tools/weapon_pipeline')))
import particle_curves as _base

SOURCE_VERSION = '245048.26.10.05.2202.v500_live.main'
IMAGE_SHA256 = '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031'
DISPATCH_TABLE_RVA = 0xC2EA0C
HANDLERS = {0x0E: 0xC2B450, 0x1F: 0xC2BA93, 0x2D: 0xC2C090, 0x33: 0xC2C5D2,
            0x54: 0xC2D743,
            0x57: 0xC2D934, 0x5A: 0xC2DAB1, 0x5D: 0xC2E68A}
ADDITIONAL_OPERAND_BYTES = {op: 0 for op in HANDLERS}
ADDITIONAL_OPERAND_BYTES[0x54] = 1
FIELDS = _base.FIELDS


def _build_decoder():
    marker = "            elif op==0x5e:stack.append(dict(op='read_transform',arg=pop()))"
    extra = """            elif op==0x54:
                stack.append(dict(op='scene_vector',index=take(1)[0]))
            elif op in (0x57,0x5a,0x5d,0x33,0x0e,0x1f,0x2d):
                if op in (0x5a,0x5d):
                    angle=pop();axis=pop();reference=pop();frame=pop()
                    stack.append(dict(op={0x5a:'rotate_transform_about_reference',0x5d:'rotate_transform_in_reference_axes'}[op],args=[frame,reference,axis,angle]))
                elif op==0x57:
                    offset=pop();frame=pop()
                    stack.append(dict(op='world_offset_transform',args=[frame,offset]))
                elif op==0x33:
                    axis_angle=pop();vector=pop()
                    stack.append(dict(op='rotate_vector_axis_angle',args=[vector,axis_angle]))
                elif op==0x0e:
                    scalar=pop();vector=pop()
                    stack.append(dict(op='merge31',args=[vector,scalar]))
                else:stack.append(dict(op={0x1f:'normalize_xyz',0x2d:'length4'}[op],arg=pop()))
"""
    original = inspect.getsource(_base.decode)
    if original.count(marker) != 1:
        raise ValueError('Shared decoder changed: private extension needs review')
    namespace = dict(vars(_base))
    exec(compile(original.replace(marker, extra + marker), __file__ + '::private_decode', 'exec'), namespace)
    return namespace['decode']


_decode = _build_decoder()


def decode(data):
    program = _decode(data)
    program['decoder_extension'] = {
        'source_version': SOURCE_VERSION,
        'current_image_sha256': IMAGE_SHA256,
        'dispatch_table_rva': f'{DISPATCH_TABLE_RVA:08X}',
        'opcode_handlers': {f'{op:02X}': f'{rva:08X}' for op, rva in HANDLERS.items()},
        'extra_operand_bytes': {f'{op:02X}': size for op,size in ADDITIONAL_OPERAND_BYTES.items()},
        'scene_vector_54': {
            'getter': '00979D30', 'context_field': '28',
            'scene_source': 'scene3D190 snapshot from3A79120/3A79128',
            'null_context': 'original C2D802 selects float4 zero',
            'valid_index': 'copy exact float4 at table.data+16*index',
            'out_of_range': 'getter leaves scratch unchanged; never replace it with zero',
            'port_input': 'explicit resolved lookup result; no missing result fallback',
            'provider_bound': False,
        },
        'external_inputs_supplied': False,
        'native_live_dispatch_verified': False,
        'particle_gpu_attribute_abi_bound': False,
    }
    return program


def normalize_xyz(value):
    """Original finite arithmetic semantics; SSE reciprocal approximation differs.

    Denominator uses only xyz, but *all four* output lanes are scaled. The
    original infinity reciprocal mask yields zero for the zero-length case.
    Exceptional NaN/overflow domains are outside the float-math correspondence.
    """
    v = np.asarray(value, dtype=np.float32)
    norm2 = np.float32(np.float32(v[0] * v[0] + v[1] * v[1]) + v[2] * v[2])
    if norm2 == 0:
        return np.zeros(4, np.float32)
    return (v / np.sqrt(norm2)).astype(np.float32)


def axis_angle_turns(axis, angle):
    a = normalize_xyz(axis)[:3]
    radians = np.float32(np.float32(np.asarray(angle)[0]) * np.float32(6.2831854820251465))
    half = np.float32(radians * np.float32(.5))
    return np.r_[a * np.float32(np.sin(half)), np.float32(np.cos(half))].astype(np.float32)


def length4(value):
    """Finite native semantics, with the exact pairwise sum order and zero mask.

    The original handler uses a Newton-refined rsqrt times sum-of-squares.
    sqrt is the finite mathematical correspondence, not bit-identical SSE.
    """
    v = np.asarray(value, dtype=np.float32)
    squares = v * v
    norm2 = np.float32(np.float32(squares[0] + squares[2]) + np.float32(squares[1] + squares[3]))
    return np.full(4, np.sqrt(norm2), dtype=np.float32)


def hamilton(a, b):
    a, b = np.asarray(a, np.float32), np.asarray(b, np.float32)
    return np.r_[a[3]*b[:3] + b[3]*a[:3] + np.cross(a[:3], b[:3]),
                 a[3]*b[3] - np.dot(a[:3], b[:3])].astype(np.float32)


def rotate_xyz(q, v):
    """Exact native unnormalized-quaternion formula, with xyz result."""
    q, v = np.asarray(q, np.float32), np.asarray(v, np.float32)[:3]
    dot = np.float32(np.float32(q[0]*v[0] + q[1]*v[1]) + q[2]*v[2])
    return (np.float32(2) * (dot*q[:3] + (q[3]*q[3]-np.float32(.5))*v
                              + q[3]*np.cross(q[:3], v))).astype(np.float32)


def transform_reference_rotation(frame, reference, delta, rotate_position=False):
    """Literal native transform arithmetic, *not* normalized rigid transforms.

    Transform AST/storage order is [position/scale vec4, quaternion xyzw].
    The reference inverse quaternion is NEGATIVE conjugate; keep output sign.
    5A also uses reference position.w's reciprocal and writes output .w=1.
    No identity fallback exists when a required transform is missing.
    """
    frame, reference = np.asarray(frame, np.float32), np.asarray(reference, np.float32)
    p1, q1 = frame
    p0, q0 = reference
    inverse_q0 = q0 * np.array([1, 1, 1, -1], np.float32)
    q = hamilton(q0, hamilton(delta, hamilton(inverse_q0, q1)))
    p = p1.copy()
    if rotate_position:
        # The original handler scales *only the inverse translation*. Do not
        # replace this literal expression with a conventional affine inverse.
        local = rotate_xyz(inverse_q0, p1) - rotate_xyz(inverse_q0, p0) / p0[3]
        p = np.r_[rotate_xyz(q0, rotate_xyz(delta, local)) + p0[:3], np.float32(1)].astype(np.float32)
    return np.stack([p, q])


class Machine(_base.Machine):
    """Reference evaluator; missing inputs continue to fail in the base Machine."""
    def __init__(self, *args, scene_vectors=None, **kwargs):
        super().__init__(*args, **kwargs)
        # These are actual resolved source lookups, not zero-initialized slots.
        self.scene_vectors = scene_vectors

    def evaluate(self, node):
        op = node['op']
        if op == 'scene_vector':
            index = node['index']
            if self.scene_vectors is None or index not in self.scene_vectors:
                raise ValueError('Missing resolved original scene vector '+str(index))
            value = np.asarray(self.scene_vectors[index], dtype=np.float32)
            if value.shape != (4,): raise ValueError('Original scene vector requires four lanes')
            return value.copy()
        if op == 'normalize_xyz':
            return normalize_xyz(self.evaluate(node['arg']))
        if op == 'length4':
            return length4(self.evaluate(node['arg']))
        if op in ('merge31', 'world_offset_transform', 'rotate_vector_axis_angle',
                  'rotate_transform_about_reference', 'rotate_transform_in_reference_axes'):
            args = [self.evaluate(x) for x in node['args']]
            if op == 'merge31':
                return np.r_[args[0][:3], args[1][0]].astype(np.float32)
            if op == 'world_offset_transform':
                out = np.array(args[0], np.float32, copy=True)
                out[0, :3] += args[1][:3]
                return out
            if op == 'rotate_vector_axis_angle':
                axis_angle = args[1]
                q = axis_angle_turns(axis_angle, [axis_angle[3]])
                return np.r_[rotate_xyz(q, args[0]), np.float32(0)].astype(np.float32)
            q = axis_angle_turns(args[2], args[3])
            return transform_reference_rotation(args[0], args[1], q,
                                                op == 'rotate_transform_about_reference')
        return super().evaluate(node)
