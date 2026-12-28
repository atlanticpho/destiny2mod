"""Read CUI line-art expressions; this is not the material TFX input ABI.

Latest CUI 42/4A/4C are constant/input/output with one-byte indices. The
Shadowkeep scalar VM uses 34/3C/3E. Do not send either stream to the material
interpreter: its extern and output operand layouts differ.
"""
import math
import struct
from inspect_clips import array

INPUT_NAMES = {
    'C29096C3': 'reticle_bloom', 'C4255DF6': 'reticle_autoaim',
    '4EC47F43': 'reticle_fov', '8BBB7064': 'weapon_charge',
    'A43A8C2E': 'perk_active',
}
# Names are matching FNV-1 preimages, not proof of the gameplay quantity's units.
# Current 443750 jump-table entry 6 also reaches addps (443963). Its numeric
# output is preserved: two true predicate inputs produce 2, not clamped 1.
OPS = {1: 'add', 2: 'subtract', 3: 'multiply', 4: 'divide', 5: 'multiply',
       6: 'add', 7: 'is_zero', 8: 'min', 9: 'max', 10: 'step', 0x0c: 'merge_y',
       0x0d: 'merge_z', 0x0e: 'merge_w', 0x0f: 'cubic',
       0x13: 'lerp', 0x15: 'multiply_add', 0x16: 'clamp', 0x19: 'sign', 0x20: 'negate'}


def typed(data, at, width, schema):
    rows = array(data, at, width)
    if rows and struct.unpack_from('<I', data, rows[0]-8)[0] != schema:
        raise ValueError(f'Unknown graphics array schema at {at:#x}')
    return rows


def decode(code, constants, inputs):
    stack = []; instructions = []; output = None; pos = 0
    def pop():
        if not stack: raise ValueError('CUI expression stack underflow')
        return stack.pop()
    while pos < len(code):
        at = pos; op = code[pos]; pos += 1
        instruction = dict(offset=at, opcode=op)
        if op in (0x42, 0x4a, 0x4c, 0x29, 0x43, 0x45, 0x46):
            if pos == len(code): raise ValueError('Truncated CUI expression operand')
            index = code[pos]; pos += 1; instruction['index'] = index
            if op == 0x42:
                if index >= len(constants): raise ValueError('CUI constant index outside table')
                stack.append(dict(op='constant', value=constants[index]))
            elif op == 0x4a:
                if index >= len(inputs): raise ValueError('CUI input index outside table')
                stack.append(dict(op='input', hash=inputs[index]))
            elif op==0x29:
                stack.append(dict(op='swizzle',components=[(index>>s)&3 for s in (6,4,2,0)],args=[pop()]))
            elif op==0x43:
                if index+2>len(constants):raise ValueError('CUI lerp constants outside table')
                stack.append(dict(op='lerp_const',constants=constants[index:index+2],args=[pop()]))
            elif op==0x45:
                if index+5>len(constants):raise ValueError('CUI spline constants outside table')
                stack.append(dict(op='spline4_const',constants=constants[index:index+5],args=[pop()]))
            elif op==0x46:
                if index+10>len(constants):raise ValueError('CUI spline8 constants outside table')
                stack.append(dict(op='spline8_const',constants=constants[index:index+10],args=[pop()]))
            else:
                if index != 0 or output is not None: raise ValueError('Unknown CUI output layout')
                output = pop()
                if stack or pos != len(code): raise ValueError('Unsupported CUI output stack convention')
        elif op in (0x1a,0x1d,0x28,0x2a,0x2d,0x31):
            stack.append(dict(op={0x1a:'floor',0x1d:'fraction',0x28:'splat_x',0x2a:'saturate',
                                  0x2d:'length',0x31:'indexed_random'}[op],args=[pop()]))
        elif op in OPS:
            count = 1 if op in (7, 0x19, 0x20) else 3 if op in (0x13, 0x15, 0x16) else 2
            args = [pop() for _ in range(count)][::-1]
            stack.append(dict(op=OPS[op], args=args))
        else: raise ValueError(f'Unsupported CUI expression opcode {op:#x} at {at:#x}')
        instructions.append(instruction)
    if output is None or stack: raise ValueError('Incomplete CUI expression')
    return dict(expression=output, instructions=instructions)


def expressions(data):
    result = []
    for index, at in enumerate(typed(data, 0x40, 72, 0x80803be5)):
        code = bytes(data[p] for p in typed(data, at, 1, 0x80800009))
        constants = [list(struct.unpack_from('<4f', data, p)) for p in typed(data, at+16, 16, 0x80800090)]
        if any(not math.isfinite(v) for row in constants for v in row): raise ValueError('Nonfinite source constant')
        inputs = [f'{struct.unpack_from("<I", data, p)[0]:08X}' for p in typed(data, at+48, 4, 0x80800070)]
        record = dict(index=index, offset=at, bytecode=list(code), constants=constants,
                      inputs=[dict(hash=h, name=INPUT_NAMES.get(h)) for h in inputs],
                      viewport_scaled=data[at+64] != 0,
                      native_fast_path=struct.unpack_from('<I', data, at+44)[0])
        try:
            if record['native_fast_path']: raise ValueError('Unknown native expression fast path')
            record.update(status='decoded', **decode(code, constants, inputs))
        except ValueError as error:
            record.update(status='unsupported', reason=str(error))
        result.append(record)
    return result


def f32(value):
    try: return struct.unpack('<f', struct.pack('<f', value))[0]
    except OverflowError: return math.copysign(math.inf, value)


def vector_evaluate(node, inputs):
    op = node['op']
    if op == 'constant': return node['value']
    if op == 'input':
        value = inputs[node['hash']]  # Missing gameplay inputs must not become zero.
        values = list(value) if isinstance(value, (list, tuple)) else [value] * 4
        if len(values) != 4 or not all(math.isfinite(v) for v in values):
            raise ValueError('Nonfinite or invalid float4 CUI input')
        return [f32(v) for v in values]
    args = [vector_evaluate(x, inputs) for x in node['args']]
    if op=='swizzle':return [args[0][i] for i in node['components']]
    if op=='splat_x':return [args[0][0]]*4
    if op=='floor':return [f32(math.floor(x)) for x in args[0]]
    if op=='length':
        v=[f32(x*x) for x in args[0]]
        return [f32(math.sqrt(f32(f32(v[0]+v[2])+f32(v[1]+v[3]))))]*4
    if op=='indexed_random':
        x=f32(math.floor(args[0][0]))
        v=[f32(x*f32(1/c)) for c in (1.043501,.794471,.113777,.015101)]
        total=f32(f32(v[0]+v[2])+f32(v[1]+v[3]));fraction=f32(total-math.floor(total))
        value=f32(f32(fraction*fraction)*f32(251))
        return [f32(value-math.floor(value))]*4
    if op in ('merge_y','merge_z','merge_w'):
        width={'merge_y':1,'merge_z':2,'merge_w':3}[op]
        return args[0][:width]+args[1][:4-width]
    if op=='lerp_const':
        a,b=node['constants']
        return [f32(lo+f32(x*f32(hi-lo))) for x,lo,hi in zip(args[0],a,b)]
    if op=='cubic':
        x,c=args
        # SK2999 3B8205: coefficients are splatted from the second operand.
        return [f32(f32(f32(f32(v*c[0])+c[1])*f32(v*v))+f32(f32(v*c[2])+c[3])) for v in x]
    if op in ('spline4_const','spline8_const'):
        # SK2999 3B9A97: polynomial SIMD lanes selected by adjacent threshold
        # masks, then XOR-reduced as bits (not added as floating point).
        c=node['constants'];x=args[0]
        # 3B7880 selects the second four-segment bank using its first knot.
        # Coefficients are packed in rows 0..7; knot vectors are rows 8/9.
        bank=4 if op=='spline8_const' and c[9][0]<=x[0] else 0
        knots=c[9 if bank else 8] if op=='spline8_const' else c[4]
        passed=[threshold<=v for threshold,v in zip(knots,x)]+[False]
        bits=0
        for i,v in enumerate(x):
            if passed[i]!=passed[i+1]:
                square=f32(v*v)
                cubic=f32(f32(f32(v*c[bank][i])+c[bank+1][i])*square)
                linear=f32(f32(v*c[bank+2][i])+c[bank+3][i])
                bits^=struct.unpack('<I',struct.pack('<f',f32(cubic+linear)))[0]
        return [struct.unpack('<f',struct.pack('<I',bits))[0]]*4
    result = []
    for values in zip(*args):
        a = values[0]; b = values[1] if len(values)>1 else 0
        if op == 'add': value = a+b
        elif op == 'subtract': value = a-b
        elif op == 'multiply': value = a*b
        elif op == 'divide':
            if b: value = a/b
            elif not a: value = math.nan
            else: value = math.copysign(math.inf, a*math.copysign(1, b))
        elif op == 'is_zero': value = float(a == 0)
        elif op == 'negate': value = -a
        # Current 245048 CUI 443750 jump table: 13 -> 4440D4 (a+(b-a)*t),
        # 19 -> 4442E9 (ordered sign masks; NaN/zero retain the source lane).
        elif op == 'sign': value = -1.0 if a<0 else 1.0 if a>0 else a
        elif op == 'lerp': value = f32(a+f32(f32(b-a)*values[2]))
        elif op == 'fraction': value = a-math.floor(a)
        elif op == 'min': value = a if a < b else b
        elif op == 'max': value = a if a > b else b
        elif op == 'step': value = float(not (b < a))
        elif op == 'multiply_add': value = f32(a*b)+values[2]
        elif op == 'clamp': value = min(max(a,b), values[2])
        elif op == 'saturate': value = min(a if a>0 else 0.0,1.0)
        else: raise ValueError(f'Unknown CUI AST operation: {op}')
        result.append(f32(value))
    return result


def evaluate(record, inputs, *, reference_extent=720, viewport_extent=720):
    if record['status'] != 'decoded': raise ValueError('Unsupported CUI expression')
    if not math.isfinite(viewport_extent) or viewport_extent <= 0 or reference_extent <= 0:
        raise ValueError('Invalid CUI viewport extent')
    bound = dict(inputs)
    if record['viewport_scaled']:
        bound = {x['hash']: f32(inputs[x['hash']]*reference_extent) for x in record['inputs']}
    value = vector_evaluate(record['expression'], bound)
    # The line-art wrapper checks all lanes, then broadcasts X.
    scalar = value[0] if all(math.isfinite(v) for v in value) else 0.0
    return f32(scalar*f32(viewport_extent/reference_extent)) if record['viewport_scaled'] else scalar
