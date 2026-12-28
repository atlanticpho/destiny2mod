"""Strict current-source Snare 9080 expressions and current original VM.

Only the eight opcodes actually present in these four source expressions are
accepted. Real source bytes are mapped unchanged, including relative arrays.
Caller input0 is mandatory; fixtures are arithmetic evidence, not game state.
No game handles, old native image, host DLL, TLS or resource cache is used.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
import sys
from pathlib import Path

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(PROJECT/'build/weapon-tools/python')), str(_project_path(PROJECT/'tools/weapon_pipeline'))]
import numpy as np
import unicorn as uc
from unicorn import x86_const as x
import capstone
from divinity_current_native_index import CurrentNativeIndex, BASE

PINS = {
    'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin': '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
    'build/current-snare-bomb-source-20261011/raw/80C30F9F.bin': 'df87882c3727b1186b1d019ba29eaca0e0b2a76c644b51512fe68b075725389f',
    'build/current-snare-bomb-source-20261011/run1/snare_bomb_source_contract.json': '7b7830af3b467fa942e16888057206c255a26f7aaae6e39d75cbe433e2c3c46e',
    'build/current-alternative-backends-20261011/run3/current_skill_source_loader_receipt.json': '4ee8fdd56f9a0a9d6f74ec3aae4c7d7b8d135f49d74979a7eb2564cd2201766f',
    'build/current-alternative-backends-20261011/run3/tiger_current_skill_decoded.json': 'f4570005815c7aa0c553ecf72a76900e2d19cf508cd7ce41a7eeab0c9ac948f5',
    'tools/weapon_pipeline/divinity_current_native_index.py': '5d2eec9b08621d2d901f8be2f2a47bd93dbe89ea114fff61e969837d5f9b6b87',
    'art/abilities/d2_skills_245048_20261010/source_lock_extended.json': 'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
}
VM, TABLE, COOKIE = 0x443750, 0x446690, 0x1AAE150
HANDLERS = {3: 0x443A16, 0x15: 0x4441B1, 0x29: 0x4449D1, 0x2A: 0x444A45,
            0x42: 0x446097, 0x45: 0x44616D, 0x4A: 0x4464FF, 0x4C: 0x446560}


def sha(data):
    return hashlib.sha256(data).hexdigest()


def write(path, value):
    path.write_text(json.dumps(value, indent=2, allow_nan=False)+'\n', encoding='utf8')


def compile_program(code, constants):
    """Reject absent operands, unknown opcodes, stack/input/output overruns."""
    stack, instructions, required = [], [], set()
    at = 0
    def pop():
        if not stack:
            raise ValueError('Expression stack underflow')
        return stack.pop()
    while at < len(code):
        start, op = at, code[at]
        at += 1
        if op not in HANDLERS:
            raise ValueError(f'Unknown current expression opcode {op:02X}')
        operand = None
        if op in (0x29, 0x42, 0x45, 0x4A, 0x4C):
            if at == len(code):
                raise ValueError('Truncated operand')
            operand = code[at]
            at += 1
        if op == 0x42:
            if operand >= len(constants):
                raise ValueError('Constant overrun')
            stack.append(dict(op='constant', index=operand))
        elif op == 0x4A:
            required.add(operand)
            stack.append(dict(op='caller_vec4', index=operand))
        elif op == 0x29:
            stack.append(dict(op='swizzle', components=[(operand >> s)&3 for s in (6, 4, 2, 0)], arg=pop()))
        elif op == 0x2A:
            stack.append(dict(op='saturate', arg=pop()))
        elif op == 0x45:
            if operand+5 > len(constants):
                raise ValueError('Spline4 constant overrun')
            stack.append(dict(op='spline4', start=operand, arg=pop()))
        elif op == 3:
            b, a = pop(), pop()
            stack.append(dict(op='multiply', args=[a, b]))
        elif op == 0x15:
            c, b, a = pop(), pop(), pop()
            stack.append(dict(op='multiply_add_nonfused', args=[a, b, c]))
        elif op == 0x4C:
            ast = pop()
            if operand != 0 or stack or at != len(code):
                raise ValueError('Only sole terminal output ordinal0 supported')
            instructions.append(dict(offset=start, opcode=f'{op:02X}', operand=operand, stack_depth=0))
            return dict(ast=ast, required_inputs=sorted(required), instructions=instructions)
        instructions.append(dict(offset=start, opcode=f'{op:02X}', operand=operand, stack_depth=len(stack)))
    raise ValueError('Missing terminal output')


def evaluate(program, constants, inputs):
    missing = set(program['required_inputs'])-inputs.keys()
    if missing:
        raise ValueError('Unknown caller input ordinals '+str(sorted(missing)))
    def visit(node):
        op = node['op']
        if op == 'constant':
            return constants[node['index']].copy()
        if op == 'caller_vec4':
            value = np.asarray(inputs[node['index']], dtype='<f4')
            if value.shape != (4,) or not np.isfinite(value).all():
                raise ValueError('Input must be explicit finite vec4')
            return value
        if op == 'swizzle':
            return visit(node['arg'])[node['components']]
        if op == 'saturate':
            return np.minimum(np.maximum(visit(node['arg']), np.float32(0)), np.float32(1))
        if op == 'multiply':
            a, b = map(visit, node['args'])
            return np.multiply(a, b, dtype=np.float32)
        if op == 'multiply_add_nonfused':
            a, b, c = map(visit, node['args'])
            return np.add(np.multiply(a, b, dtype=np.float32), c, dtype=np.float32)
        if op == 'spline4':
            a = visit(node['arg'])
            c3, c2, c1, c0, knots = constants[node['start']:node['start']+5]
            mask = a >= knots
            active = np.r_[np.logical_xor(mask[:-1], mask[1:]), mask[-1]]
            # 446171..4461DF: explicit mulps/addps; no FMA or reassociation.
            polynomial = np.add(np.multiply(np.add(np.multiply(c3, a), c2), np.multiply(a, a)),
                                np.add(np.multiply(c1, a), c0))
            selected = np.bitwise_and(polynomial.view('<u4'), np.where(active, np.uint32(0xFFFFFFFF), np.uint32(0)))
            result = np.bitwise_xor.reduce(selected).view('<f4')
            return np.full(4, result, dtype='<f4')
        raise ValueError('Unknown evaluator node')
    return visit(program['ast'])


class CurrentSourceOracle:
    """Maps original source blob; no reconstructed expression header or stubs."""
    def __init__(self, index, source):
        self.index, self.source = index, source
        self.u = uc.Uc(uc.UC_ARCH_X86, uc.UC_MODE_64)
        self.u.mem_map(BASE, (len(index.image)+4095)&~4095)
        self.u.mem_write(BASE, index.image)
        self.raw, self.inputs, self.out, self.stack, self.stop = 0x10000000, 0x11000000, 0x12000000, 0x20000000, 0x30000000
        for address in (self.raw, self.inputs, self.out, self.stack, self.stop):
            self.u.mem_map(address, 0x10000)
        self.u.mem_write(self.raw, source)
        owner = index.owners[index.entry(VM)[0]]
        self.allowed_code = [(BASE+a, BASE+b) for a, b, _ in index.groups[owner]]+[(BASE+COOKIE, BASE+COOKIE+0x18)]
        self.allowed_image_reads = [(BASE+TABLE+op*4, BASE+TABLE+op*4+4) for op in HANDLERS]
        self.allowed_image_reads += [(BASE+0x218E6D0, BASE+0x218E6E0), (BASE+0x2AB0CA8, BASE+0x2AB0CB0)]
        self.image_reads, self.executed = set(), set()
        self.u.hook_add(uc.UC_HOOK_CODE, self.code_hook)
        self.u.hook_add(uc.UC_HOOK_MEM_READ, self.read_hook)
        self.u.hook_add(uc.UC_HOOK_MEM_WRITE, self.write_hook)

    def code_hook(self, u, address, size, _):
        if not any(a <= address and address+size <= b for a, b in self.allowed_code):
            raise ValueError(f'Unknown original function/instruction {address-BASE:X}')
        self.executed.add((address-BASE, bytes(u.mem_read(address, size)).hex()))

    def read_hook(self, u, access, address, size, value, _):
        if BASE <= address and address+size <= BASE+len(self.index.image):
            if not any(a <= address and address+size <= b for a, b in self.allowed_image_reads):
                raise ValueError(f'Unknown image input/global read {address-BASE:X}+{size}')
            self.image_reads.add((address-BASE, size))
            return
        if any(a <= address and address+size <= b for a, b in
               [(self.raw, self.raw+len(self.source)), (self.inputs, self.inputs+16),
                (self.stack, self.stack+0x10000), (self.out, self.out+16)]):
            return
        raise ValueError(f'Unknown current VM read 0x{address:X}+{size}')

    def write_hook(self, u, access, address, size, value, _):
        if self.stack <= address and address+size <= self.stack+0x10000:
            return
        if self.out <= address and address+size <= self.out+16:
            self.output_writes.update(range(address-self.out, address-self.out+size))
            return
        raise ValueError(f'Unexpected current VM write 0x{address:X}+{size}')

    def run(self, offset, input0, poison=0xA5):
        if input0 is None:
            raise ValueError('Unknown input0: original caller producer not bound')
        value = np.asarray(input0, '<f4')
        if value.shape != (4,) or not np.isfinite(value).all():
            raise ValueError('Input must be explicit finite vec4')
        self.u.mem_write(self.inputs, value.tobytes())
        self.u.mem_write(self.out, bytes([poison])*16)
        self.u.mem_write(self.stack, bytes([poison])*0x10000)
        rsp = self.stack+0xF008
        self.u.mem_write(rsp, struct.pack('<Q', self.stop))
        for reg, val in [(x.UC_X86_REG_RSP, rsp), (x.UC_X86_REG_RCX, self.raw+offset),
                         (x.UC_X86_REG_RDX, self.inputs), (x.UC_X86_REG_R8, 0), (x.UC_X86_REG_R9, self.out)]:
            self.u.reg_write(reg, val)
        self.output_writes = set()
        self.u.emu_start(BASE+VM, self.stop, count=30000)
        if self.u.reg_read(x.UC_X86_REG_RIP) != self.stop or self.output_writes != set(range(16)):
            raise ValueError('Current VM failed bounded return or full output write')
        return np.frombuffer(self.u.mem_read(self.out, 16), '<f4').copy()


def main(out):
    if out.exists():
        raise ValueError('Refuse to overwrite output directory')
    for path, expected in PINS.items():
        if sha((_project_path(PROJECT/path)).read_bytes()) != expected:
            raise ValueError('Input SHA changed: '+path)
    native = CurrentNativeIndex(_project_path(PROJECT/next(iter(PINS))), expected_sha=next(iter(PINS.values())))
    data = (_project_path(PROJECT/'build/current-snare-bomb-source-20261011/raw/80C30F9F.bin')).read_bytes()
    decoded = json.loads((_project_path(PROJECT/'build/current-alternative-backends-20261011/run3/tiger_current_skill_decoded.json')).read_text())
    for op, handler in HANDLERS.items():
        if struct.unpack_from('<I', native.image, TABLE+op*4)[0] != handler:
            raise ValueError('Current opcode dispatch changed')
    out.mkdir(parents=True)
    parts = native.dump(VM, out/'current_00443750.asm')
    cookie_parts = native.dump(COOKIE, out/'current_01AAE150.asm')
    oracle = CurrentSourceOracle(native, data)
    results, rejected = [], []
    values = [-2., -1., 0., .0001, .17, .25, .4167, .5, .6, .744444, .75, 1., 1.5, 2., 60., 120.]
    for record in decoded['records']:
        for expression in record['expressions']:
            offset = record['behavior_offset']+(0x48 if expression['field']=='Field1AA3E601' else 0x78)
            code = bytes.fromhex(expression['bytecode_hex'])
            cstart, ccount = expression['constants_data_offset'], expression['constants_count']
            constants = np.frombuffer(data, '<f4', count=ccount*4, offset=cstart).reshape(-1, 4).copy()
            if data[expression['bytecode_data_offset']:expression['bytecode_data_offset']+len(code)] != code:
                raise ValueError('Source bytecode differs')
            if [r.tobytes().hex() for r in constants] != expression['constants_raw16_hex']:
                raise ValueError('Source constants differ')
            if struct.unpack_from('<I', data, offset+0x2C)[0] != 0:
                raise ValueError('Unexpected source fast-path function index')
            if offset+8+struct.unpack_from('<q', data, offset+8)[0]+16 != expression['bytecode_data_offset']:
                raise ValueError('Source code relative address mismatch')
            if offset+0x18+struct.unpack_from('<q', data, offset+0x18)[0]+16 != cstart:
                raise ValueError('Source constants relative address mismatch')
            program = compile_program(code, constants)
            if program['required_inputs'] != [0]:
                raise ValueError('Unexpected input ordinals')
            for evaluator in (lambda: evaluate(program, constants, {}), lambda: oracle.run(offset, None)):
                try:
                    evaluator()
                except ValueError as error:
                    rejected.append(dict(expression_offset=offset, reason=str(error)))
                else:
                    raise ValueError('Unknown input accepted')
            samples = []
            for v in values:
                inp = np.array([v, -42.25, 91.5, 13.], '<f4')
                actual = evaluate(program, constants, {0: inp})
                original = oracle.run(offset, inp)
                if not np.array_equal(actual.view('<u4'), original.view('<u4')):
                    raise ValueError(f'Current original VM mismatch at {offset}/{v}: {actual} vs {original}')
                samples.append(dict(input0_raw16_hex=inp.tobytes().hex(), original_output_raw16_hex=original.tobytes().hex(), output=original.tolist()))
            a, b = oracle.run(offset, [0.25, 99, -7, 12], 0xA5), oracle.run(offset, [0.25, 0, 0, 0], 0x5A)
            if not np.array_equal(a.view('<u4'), b.view('<u4')):
                raise ValueError('Stack poison or ignored source input lanes affect result')
            results.append(dict(modifier_offset=record['modifier_offset'], behavior_offset=record['behavior_offset'], field=expression['field'],
                                source_expression_offset=offset, source_header48_raw_hex=data[offset:offset+48].hex(),
                                bytecode_data_offset=expression['bytecode_data_offset'], bytecode_hex=code.hex(),
                                constants_data_offset=cstart, constants_raw16_hex=expression['constants_raw16_hex'],
                                compiled=program, samples=samples, all_outputs_bit_exact=True,
                                output16_fully_written=True, two_stack_poison_and_unused_lane_check=True))
    executed = sorted(oracle.executed)
    write(out/'executed_current_instructions.json', [dict(rva=f'{r:08X}', raw_hex=b) for r, b in executed])
    image_reads = [dict(rva=f'{r:08X}', size=s, raw_hex=native.image[r:r+s].hex()) for r, s in sorted(oracle.image_reads)]
    asm = {p.name: sha(p.read_bytes()) for p in out.glob('*.asm')}
    functions = [dict(entry=f'{VM:08X}', parts=[dict(start=f'{a:08X}', end=f'{b:08X}', unwind=f'{u:08X}', sha256=sha(native.image[a:b])) for a, b, u in parts]),
                 dict(entry=f'{COOKIE:08X}', parts=[dict(start=f'{a:08X}', end=f'{b:08X}', unwind=f'{u:08X}', sha256=sha(native.image[a:b])) for a, b, u in cookie_parts])]
    report = dict(status='PASS_current_original_vm_explicit_input_arithmetic_only', analysis_tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),
                  current_version='245048.26.10.05.2202.v500_live.main', evidence_inputs=PINS,
                  versions=dict(python=sys.version, numpy=np.__version__, unicorn=uc.__version__, capstone=capstone.__version__),
                  original_vm_rva=f'{VM:08X}', dispatch_table_rva=f'{TABLE:08X}', functions=functions, asm_artifacts=asm,
                  handlers={f'{op:02X}':f'{r:08X}' for op, r in HANDLERS.items()}, native_code_unmodified=True,
                  native_stubs=[], source_blob_mapped_unchanged=True, source_relative_arrays_preserved=True,
                  strict_native_read_allowlist=['source original blob', 'explicit input0 16B', 'output0 16B', 'isolated stack',
                                               'eight actual opcode dispatch table entries', '218E6D0 all-ones saturate constant16B',
                                               '2AB0CA8 original image security-cookie8B; original checker executes'],
                  typed_source_chain=dict(inventory_item=1139822081, item_tag='80DE108E', wrapper='80C30FA1',
                                          component='80C30F9F', definition_type='808034BA',
                                          modifier_rows=[24, 25], modifier_type='80803685', behavior_type='80803653',
                                          expression_types=['80809080', '808095CB'], provenance='pinned original source contract and actual Tiger decode receipt'),
                  explicit_interface=dict(RCX='synthetic mapping base + real source expression offset; original full blob',
                                          RDX='explicit input vec4 array; ordinal0 mandatory', R8='0; current used opcode4A reads originalRDX, not R8',
                                          R9='16B output ordinal0', input0_gameplay_producer='unknown', input0_units='unknown',
                                          source_fastpath_index_plus2C=0),
                  expressions=results, expression_count=len(results), original_fixture_comparisons=sum(len(r['samples']) for r in results),
                  rejection_tests=rejected, image_read_dependencies=image_reads,
                  executed_instructions_sha256=sha((out/'executed_current_instructions.json').read_bytes()),
                  verified=dict(current_original_vm_arithmetic_for_explicit_inputs=True, current_source_struct_decode=True,
                                current_vm_source_header_layout_compatible=True,
                                actual_snare_consumer_vm_entry_bound=False, original_input0_producer_bound=False,
                                original_live_gameplay_evaluation=False, release_or_hit_event=False,
                                animation_selection=False, skill_phase_semantics=False, fp_tp_view=False,
                                full_animation_backend=False),
                  boundary='Four actual named Snare source expressions, two distinct programs. No timing/event/geometry semantics assigned. Missing gameplay input stops; fixtures are synthetic arithmetic inputs, not runtime snapshots. This VM dispatch context differs from shader TFX opcode names.')
    write(out/'snare_expression_contract.json', report)
    print('PASS 4 actual source expressions; 64 explicit-input current original VM comparisons; 8 missing-input rejections; no stubs')


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    main(args.out)
