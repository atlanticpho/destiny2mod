"""CUI component expressions (12-byte RPN), separate from line-art float4 VM.

Arithmetic follows SK2999 014F5710: float32 inputs/output, double stack,
zero-safe division and eager ternary. Latest input indices moved by one byte.
Component assignments reference these records directly; see hud_cui_runtime.
"""
import math
import struct
from hud_graphics import typed

PROFILES = {
    'sk2999': (0x80804688, 0x8080490d, 0x8080490f, 2),
    'latest': (0x80803aaf, 0x80803d5b, 0x80803d5d, 3),
}
OPS = dict(enumerate(('add', 'subtract', 'multiply', 'divide', 'negate', 'not',
                      'less', 'less_equal', 'greater', 'greater_equal', 'equal',
                      'not_equal', 'and', 'or', 'fmod', 'select')))


def f32(value):
    try: return struct.unpack('<f', struct.pack('<f', value))[0]
    except OverflowError: return math.copysign(math.inf, value)


def decode(code, profile):
    if profile not in PROFILES: raise ValueError('Unknown CUI expression profile')
    if not code or len(code) % 12: raise ValueError('Incomplete CUI component expression')
    stack = []; instructions = []; inputs = set()
    for at in range(0, len(code), 12):
        kind = code[at]; row = dict(offset=at, kind=kind)
        if kind == 0:
            op = code[at + 1]
            if op not in OPS: raise ValueError(f'Unsupported CUI component operator {op}')
            count = 1 if op in (4, 5) else 3 if op == 15 else 2
            if len(stack) < count: raise ValueError('CUI component stack underflow')
            args = stack[-count:]; del stack[-count:]
            stack.append(dict(op=OPS[op], args=args)); row['operator'] = op
        elif kind == 1:
            index = code[at + PROFILES[profile][3]]
            if index >= 8: raise ValueError('CUI component input index outside verified range')
            inputs.add(index); row['index'] = index
            stack.append(dict(op='input', index=index))
        elif kind in (2, 3):
            if kind == 3 and profile == 'latest':
                raise ValueError('Unverified latest CUI kind-3 function encoding')
            value = struct.unpack_from('<f' if kind == 2 else '<I', code, at + (4 if kind == 2 else 8))[0]
            row['value'] = value; stack.append(dict(op='constant', value=value))
        else: raise ValueError(f'Unsupported CUI component instruction kind {kind}')
        if len(stack) > 32: raise ValueError('CUI component stack overflow')
        instructions.append(row)
    if len(stack) != 1: raise ValueError('CUI component expression must leave one result')
    return dict(expression=stack[0], instructions=instructions, inputs=sorted(inputs))


def evaluate(expression, inputs):
    def run(node):
        op = node['op']
        if op == 'constant': return float(node['value'])
        if op == 'input': return f32(inputs[node['index']])  # Missing inputs must not become zero.
        args = [run(arg) for arg in node['args']]
        a = args[0]; b = args[1] if len(args) > 1 else None
        if op == 'add': return a + b
        if op == 'subtract': return a - b
        if op == 'multiply': return a * b
        if op == 'divide': return a / b if b != 0 else 0.0
        if op == 'negate': return -a
        if op == 'not': return float(a == 0)
        if op == 'less': return float(a < b)
        if op == 'less_equal': return float(a <= b)
        if op == 'greater': return float(a > b)
        if op == 'greater_equal': return float(a >= b)
        if op == 'equal': return float(a == b)
        if op == 'not_equal': return float(a != b)
        if op == 'and': return float(a != 0 and b != 0)
        if op == 'or': return float(a != 0 or b != 0)
        if op == 'fmod':
            # Native import 0187E9D0 -> api-ms-win-crt-math-l1-1-0.dll!fmod.
            try: return math.fmod(a, b)
            except ValueError: return math.nan
        if op == 'select': return float(a == 0) * args[2] + float(a != 0) * b
        raise ValueError(f'Unsupported CUI component expression {op}')
    return f32(run(expression))


def inline_resources(data, profile):
    outer, payload_schema, code_schema, _ = PROFILES[profile]
    result = []
    for index, at in enumerate(typed(data, 0x148, 16, outer)):
        kind = struct.unpack_from('<I', data, at)[0]
        target = at + 8 + struct.unpack_from('<q', data, at + 8)[0]
        if target < 4 or target + 24 > len(data): raise ValueError('CUI inline resource outside layout')
        schema = struct.unpack_from('<I', data, target - 4)[0]
        row = dict(index=index, offset=at, kind=kind, payload_offset=target,
                   schema=f'{schema:08X}', status='unsupported_resource', component_binding_verified=False)
        if kind == 3:
            if schema != payload_schema: raise ValueError('Unknown CUI expression payload schema')
            offsets = typed(data, target + 8, 12, code_schema)
            code = b''.join(data[p:p + 12] for p in offsets)
            row.update(code_hex=code.hex(), profile=profile)
            try: row.update(decode(code, profile), status='decoded')
            except ValueError as error: row.update(status='unsupported_expression', reason=str(error))
        result.append(row)
    return result
