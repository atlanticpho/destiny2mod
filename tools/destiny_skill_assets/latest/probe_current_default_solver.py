"""Bounded current-byte default-control math experiment, never a clip binding.

The raw B5F/C8 source defaults, descriptor array and source skeleton arrays are
placed into an explicit harness ABI derived from DCB110's writes. Neither its
resource getters nor an enclosing gameplay call is executed. Source/runtime
typed acceptance and actual clip-channel indexing remain unverified.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys
from collections import Counter

PROJECT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(PROJECT / p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline', 'tools/destiny_skill_assets/latest')]
import capstone
from capstone import x86 as cx
import numpy as np
import unicorn
from unicorn import x86_const as ux
from divinity_current_native_index import BASE, CurrentNativeIndex
from trace_player import array, resource
from trace_action_graph import typed
from export_skeleton import matrix

ROOT = _project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010')
FUNCTIONS = (0xDC9D80, 0x1753090, 0x1752960, 0x1753910, 0x22B7E0, 0x1AAE150)
TABLES = ((0x175306C, 28), (0x17538E8, 28), (0x1753E8C, 28))
INITIALIZERS = {0x396E0:(0x396F1,0x21DE490,0x302F8B0,'660f6f05a84d1a02660f7f05c061ff02c3'),
                0x39740:(0x39751,0x21DE2C0,0x302F8F0,'660f6f05784b1a02660f7f05a061ff02c3'),
                0x39670:(0x3967F,0x21A0550,0x302F920,'0f2805d96e16020f2905a262ff02c3'),
                0x397E0:(0x397EF,0x21DE1D0,0x302F980,'0f2805e9491a020f29059261ff02c3'),
                0x39820:(0x3982F,0x21D61F0,0x302F9C0,'0f2805c9c919020f29059261ff02c3')}
SOURCE, SKEL, CONTEXT, OUTPUT, STACK, STOP = (0x200000000, 0x210000000, 0x220000000, 0x230000000, 0x240000000, 0x250000000)


def sha(data):
    return hashlib.sha256(data).hexdigest()


class VM:
    def __init__(self, native, rig, skeleton, descriptors, defaults, nodes, object_binds, inverse_binds):
        self.n = native
        self.u = unicorn.Uc(unicorn.UC_ARCH_X86, unicorn.UC_MODE_64)
        self.ranges, self.ins, self.constants, self.calls, self.executed = [], {}, [], Counter(), Counter()
        self.count = 0
        self.reject = None
        self.initializer = None
        self.initializer_records = []
        self.data_ranges = [(SOURCE+descriptors[0],SOURCE+descriptors[-1]+52),
            (SOURCE+defaults[0],SOURCE+defaults[-1]+32),(SKEL+nodes[0],SKEL+nodes[-1]+16),
            (SKEL+object_binds[0],SKEL+object_binds[-1]+32),(SKEL+inverse_binds[0],SKEL+inverse_binds[-1]+32)]
        self.writable = [(CONTEXT, CONTEXT + 0x70), (OUTPUT, OUTPUT + len(nodes) * 32), (STACK, STACK + 0x10000)]
        pages = set()
        for f in FUNCTIONS:
            e = native.entry(f)
            if e is None or native.owners[e[0]] != f:
                raise ValueError(f'Unknown current function owner {f:X}')
            self.ranges.extend((BASE + a, BASE + b) for a, b, _ in native.groups[f])
        self.ranges.append((BASE + 0xDCB41A, BASE + 0xDCB468))
        for f,(end,source,target,raw) in INITIALIZERS.items():
            if native.image[f:end].hex()!=raw:
                raise ValueError('Previously independently verified current initializer changed')
            instructions=list(native.md.disasm(bytes.fromhex(raw),BASE+f))
            if len(instructions)!=3 or instructions[-1].mnemonic!='ret':
                raise ValueError('Current initializer is not a bounded copy leaf')
            for ins,ordinal,expected in ((instructions[0],1,source),(instructions[1],0,target)):
                op=ins.operands[ordinal]
                if op.type!=cx.X86_OP_MEM or op.mem.base!=cx.X86_REG_RIP or ins.address+ins.size+op.mem.disp!=BASE+expected:
                    raise ValueError('Current initializer source/destination dataflow differs')
            self.ranges.append((BASE+f,BASE+end))
        for a, b in self.ranges:
            pages.update(range(a & ~4095, (b + 4095) & ~4095, 4096))
            for i in native.md.disasm(native.image[a - BASE:b - BASE], a):
                self.ins[i.address] = i
                for op in i.operands:
                    if op.type == cx.X86_OP_MEM and op.mem.base == cx.X86_REG_RIP:
                        at = i.address + i.size + op.mem.disp
                        self.constants.append((at, at + op.size))
                        pages.update(range(at & ~4095, (at + op.size + 4095) & ~4095, 4096))
        for at, size in TABLES:
            self.constants.append((BASE + at, BASE + at + size))
            pages.update(range((BASE + at) & ~4095, (BASE + at + size + 4095) & ~4095, 4096))
        for page in sorted(pages):
            self.u.mem_map(page, 4096)
            self.u.mem_write(page, native.image[page - BASE:page - BASE + 4096])
            permissions = unicorn.UC_PROT_READ
            if any(a < page + 4096 and page < b for a, b in self.ranges):
                permissions |= unicorn.UC_PROT_EXEC
            self.u.mem_protect(page, 4096, permissions)
        for at, data in ((SOURCE, rig), (SKEL, skeleton)):
            self.u.mem_map(at, (len(data) + 4095) & ~4095)
            self.u.mem_write(at, data)
            self.u.mem_protect(at, (len(data) + 4095) & ~4095, unicorn.UC_PROT_READ)
        for at, size in ((CONTEXT, 4096), (OUTPUT, 4096), (STACK, 0x10000), (STOP, 4096)):
            self.u.mem_map(at, size)
        self.u.mem_protect(STOP, 4096, unicorn.UC_PROT_READ | unicorn.UC_PROT_EXEC)
        self.u.hook_add(unicorn.UC_HOOK_CODE, self.on_code)
        self.u.hook_add(unicorn.UC_HOOK_MEM_READ | unicorn.UC_HOOK_MEM_WRITE, self.on_memory)
        self.u.mem_write(CONTEXT, struct.pack('<'+'Q'*10, len(nodes), SKEL + nodes[0], len(descriptors), SOURCE + descriptors[0], len(defaults), SOURCE + defaults[0], len(nodes), SKEL + object_binds[0], len(nodes), SKEL + inverse_binds[0]))
        self.source_defaults = SOURCE + defaults[0]
        self.binds = b''.join(skeleton[o:o + 32] for o in object_binds)

    def on_code(self, vm, address, size, _):
        if address in (STOP, BASE + 0xDCB468):
            vm.emu_stop()
            return
        if address not in self.ins or not any(a <= address < address + size <= b for a, b in self.ranges):
            self.reject = f'Unknown current code {address - BASE:X}'
            raise ValueError(self.reject)
        self.count += 1
        self.executed[f'{address - BASE:08X}'] += 1
        ins = self.ins[address]
        if ins.mnemonic == 'call':
            self.calls[f'{address - BASE:08X} {ins.op_str}'] += 1

    def on_memory(self, vm, access, address, size, value, _):
        write = access == unicorn.UC_MEM_WRITE
        if write and self.initializer is not None:
            target=BASE+INITIALIZERS[self.initializer][2]
            store = list(self.n.md.disasm(bytes.fromhex(INITIALIZERS[self.initializer][3]), BASE+self.initializer))[1].address
            if target<=address<address+size<=target+16 and vm.reg_read(ux.UC_X86_REG_RIP)==store:
                return
        if any(a <= address < address + size <= b for a, b in self.writable):
            return
        if not write and any(a <= address < address + size <= b for a, b in self.data_ranges + self.constants):
            return
        self.reject = f'Unknown {"write" if write else "read"} {address:X}+{size} at {vm.reg_read(ux.UC_X86_REG_RIP) - BASE:X}'
        raise ValueError(self.reject)

    def registers(self):
        for name in ('RAX','RBX','RCX','RDX','RSI','RDI','RBP',*('R'+str(i) for i in range(8,16))):
            self.u.reg_write(getattr(ux, 'UC_X86_REG_' + name), 0)
        for i in range(16):
            self.u.reg_write(getattr(ux, 'UC_X86_REG_XMM' + str(i)), 0)
        rsp = STACK + 0xF008
        self.u.mem_write(STACK, bytes(0x10000))
        self.u.reg_write(ux.UC_X86_REG_RSP, rsp)
        self.u.mem_write(rsp, struct.pack('<Q', STOP))
        return rsp

    def initialize_root_pair(self):
        self.registers()
        self.u.reg_write(ux.UC_X86_REG_RSI, CONTEXT)
        self.u.emu_start(BASE + 0xDCB41A, BASE + 0xDCB468, count=100)
        if self.u.reg_read(ux.UC_X86_REG_RIP) != BASE + 0xDCB468:
            raise ValueError('Current DCB110 default-root block did not reach original boundary')
        return bytes(self.u.mem_read(CONTEXT + 0x50, 32))

    def initialize_masks(self):
        for f,(end,source,target,raw) in INITIALIZERS.items():
            before=bytes(self.u.mem_read(BASE+target,16))
            self.u.mem_protect((BASE+target)&~4095,4096,unicorn.UC_PROT_READ|unicorn.UC_PROT_WRITE)
            self.registers()
            self.initializer=f
            try:
                self.u.emu_start(BASE+f,STOP,count=100)
            finally:
                self.initializer=None
                self.u.mem_protect((BASE+target)&~4095,4096,unicorn.UC_PROT_READ)
            after=bytes(self.u.mem_read(BASE+target,16))
            if after!=self.n.image[source:source+16]:
                raise ValueError('Actual current constant copy differed')
            self.initializer_records.append(dict(rva=f'{f:08X}',end=f'{end:08X}',raw_hex=raw,sha256=sha(bytes.fromhex(raw)),
                source=f'{source:08X}',target=f'{target:08X}',before=before.hex(),after=after.hex(),manual_values_used=False,
                immutable_callback_rows=[f'{p:08X}' for p in range(0x2161D00,0x2162000,8)
                    if struct.unpack_from('<Q',self.n.image,p)[0]==BASE+f]))

    def solve(self, controls=None):
        # The only original-source control input here is the raw C8 defaults.
        rsp = self.registers()
        self.u.mem_write(OUTPUT, self.binds)
        self.u.reg_write(ux.UC_X86_REG_RCX, CONTEXT)
        self.u.reg_write(ux.UC_X86_REG_RDX, 0)
        self.u.reg_write(ux.UC_X86_REG_R8, len(self.binds)//32 - 1)
        self.u.reg_write(ux.UC_X86_REG_R9, 0x3FE)
        self.u.mem_write(rsp + 0x28, struct.pack('<QQQ', self.source_defaults, len(self.binds)//32, OUTPUT))
        self.u.emu_start(BASE + 0xDC9D80, STOP, count=3000000)
        if self.u.reg_read(ux.UC_X86_REG_RIP) != STOP:
            raise ValueError('Current solver did not return within instruction bound')
        return bytes(self.u.mem_read(OUTPUT, len(self.binds)))


def main():
    global ROOT
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True, help='Existing extracted current bundle root')
    args = parser.parse_args()
    ROOT = args.out.resolve()
    out = _project_path(ROOT / 'current_rig_solver_followup')
    out.mkdir(parents=True, exist_ok=True)
    n = CurrentNativeIndex(_project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
    rig_path, skeleton_path = (_project_path(ROOT / 'raw' / (tag + '.bin')) for tag in ('80C3AC72', '80C3ABDE'))
    rig, skeleton = rig_path.read_bytes(), skeleton_path.read_bytes()
    evidence={_project_path(ROOT/'source_lock_extended.json'):'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
        _project_path(ROOT/'current_control_rig_probe.json'):'e6f57f3c8febd144fadea612ea9a616e030819cccaf61e0376a340da745f6e17',
        _project_path(ROOT/'current_rig_getter_probe.json'):'efc60ff5ab3fe6a9a1a3e1d9860331c99302d7bb7d7482868af7b9e115587e4e',
        rig_path:'16bd0c418d04074380d6dfe59e6f1bfcabe6a60067eea5cbe7683e5666721048',
        skeleton_path:'42d7fb1cccf93d1141fb5ecbd1e64bb4320656d25a1b280d9824cff8373a8afc'}
    for path,digest in evidence.items():
        if sha(path.read_bytes())!=digest:raise ValueError('Frozen input differs '+str(path))
    r, s = resource(rig, 24), resource(skeleton, 24)
    if r[0] != 0x80808B5F or s[0] != 0x808081DE:
        raise ValueError('Unexpected source payload types')
    descriptors = typed(rig, r[1] + 0xB8, 52, 0x80808C56)
    defaults = typed(rig, r[1] + 0xC8, 32, 0x80809F4F)
    nodes, binds, inverses = (array(skeleton, s[1] + o, stride) for o,stride in ((0x90,16),(0xA0,32),(0xB0,32)))
    if not len(descriptors) == len(defaults) == len(nodes) == len(binds) == len(inverses) == 72:
        raise ValueError('Source structure differs')
    vm = VM(n, rig, skeleton, descriptors, defaults, nodes, binds, inverses)
    report = dict(analysis_tool_sha256=sha(_project_path(Path(__file__)).read_bytes()), current_image_sha256=n.sha256,
        current_image=dict(path=str(n.path.relative_to(PROJECT)),sha256=n.sha256),
        evidence_inputs={str(p.relative_to(PROJECT)):v for p,v in evidence.items()},
        dependencies={str((_project_path(PROJECT/p)).relative_to(PROJECT)):sha((_project_path(PROJECT/p)).read_bytes()) for p in (
            'tools/weapon_pipeline/divinity_current_native_index.py','tools/destiny_skill_assets/latest/trace_player.py',
            'tools/destiny_skill_assets/latest/trace_action_graph.py','tools/destiny_skill_assets/latest/export_skeleton.py')},
        source_inputs={str(p.relative_to(PROJECT)):sha(p.read_bytes()) for p in (rig_path,skeleton_path)},
        scope='Explicit source-array harness ABI; no resource cache, runtime type acceptance, or clip input is invented.',
        versions=dict(unicorn=unicorn.__version__,capstone=capstone.__version__),
        input_control_kind='Raw source B5F/C8 default array, never decoded clip channels',
        functions=[dict(rva=f'{f:08X}',parts=[dict(start=f'{a:08X}',end=f'{b:08X}',unwind=f'{u:08X}',sha256=sha(n.image[a:b])) for a,b,u in n.groups[f]]) for f in FUNCTIONS],
        original_root_block=dict(start='00DCB41A',end='00DCB468',raw_hex=n.image[0xDCB41A:0xDCB468].hex(),sha256=sha(n.image[0xDCB41A:0xDCB468])),
        confirmed=dict(original_current_solver_function_executed=False, source_to_runtime_typed_acceptance_verified=False,
            actual_clip_channel_to_descriptor_mapping_verified=False, original_game_decoder_equivalence_verified=False,
            control_pose_solver_verified=False, skill_animation_binding_verified=False, fp_retarget_verified=False,tp_retarget_verified=False))
    try:
        report['original_default_root_pair_raw_hex'] = vm.initialize_root_pair().hex()
        baseline=vm.solve()
        baseline_path=out/'rejected_uninitialized_masks_solver_output.bin'
        baseline_array=np.frombuffer(baseline,'<f4').reshape(72,8)
        source_bind_array=np.frombuffer(vm.binds,'<f4').reshape(72,8)
        baseline_matrix_errors=[]
        for a,e in zip(baseline_array,source_bind_array):
            try:
                baseline_matrix_errors.append(float(abs(matrix(a[:4],a[4:])-matrix(e[:4],e[4:])).max()))
            except ValueError:
                baseline_matrix_errors.append(None)
        report['uninitialized_mask_baseline']=dict(raw_output_sha256=sha(baseline),
            source_bind_scale_max_error=float(abs(np.frombuffer(baseline,'<f4').reshape(72,8)[:,7]-1.).max()),
            matched_source_bind_matrices_under_1e_minus5=sum(e is not None and e<1e-5 for e in baseline_matrix_errors),
            source_bind_matrix_errors=baseline_matrix_errors,
            output_artifact=dict(path=str(baseline_path.relative_to(PROJECT)),sha256=sha(baseline)),
            note='Rejected baseline using the uninitialized current snapshot SIMD masks; not a source layout rejection.')
        baseline_path.write_bytes(baseline)
        vm.initialize_masks()
        report['original_current_mask_initializers']=vm.initializer_records
        result = vm.solve()
        result_path = out / 'raw_default_current_solver_output.bin'
        result_path.write_bytes(result)
        actual = np.frombuffer(result, '<f4').reshape(72,8)
        expected = np.frombuffer(vm.binds, '<f4').reshape(72,8)
        rows=[]
        for i,(a,e) in enumerate(zip(actual,expected)):
            try:
                error=float(abs(matrix(a[:4],a[4:])-matrix(e[:4],e[4:])).max())
            except ValueError:
                error=None
            rows.append(dict(skeleton_index=i,matrix_max_error=error,raw_float_max_difference=float(abs(a-e).max()),output=a.tolist(),expected_object_bind=e.tolist()))
        report['comparison']=dict(bones=72, finite=bool(np.isfinite(actual).all()),rows=rows,
            matched_matrices_under_1e_minus5=sum(x['matrix_max_error'] is not None and x['matrix_max_error']<1e-5 for x in rows),
            max_matrix_error=max((x['matrix_max_error'] for x in rows if x['matrix_max_error'] is not None),default=None),
            output_artifact=dict(path=str(result_path.relative_to(PROJECT)),sha256=sha(result)))
        parents=[struct.unpack_from('<i',skeleton,o+4)[0] for o in nodes]
        edge_rows=[]
        for i,parent in enumerate(parents):
            if parent<0:continue
            before=float(np.linalg.norm(expected[i,4:7]-expected[parent,4:7]))
            after=float(np.linalg.norm(actual[i,4:7]-actual[parent,4:7]))
            edge_rows.append(dict(index=i,parent=parent,bind_length=before,output_length=after,error=abs(before-after)))
        report['output_sanity']=dict(quaternion_norm_min=float(np.linalg.norm(actual[:,:4],axis=1).min()),
            quaternion_norm_max=float(np.linalg.norm(actual[:,:4],axis=1).max()),scale_min=float(actual[:,7].min()),scale_max=float(actual[:,7].max()),
            parent_edges=len(edge_rows),lengths_matching_bind_under_1e_minus5=sum(x['error']<1e-5 for x in edge_rows),
            different_length_rows=[x for x in edge_rows if x['error']>=1e-5],source_bind_equality_not_required_by_native_function=True)
        fk_rows=[]
        for d,(desc,default) in enumerate(zip(descriptors,defaults)):
            if rig[desc+0x30]!=0 or rig[desc+8] not in (0,3):continue
            parent=struct.unpack_from('<h',rig,desc+4)[0]
            target=struct.unpack_from('<h',rig,desc+0x2C)[0]
            ctrl=struct.unpack_from('<8f',rig,default)
            C=matrix(ctrl[:4],ctrl[4:])
            P=np.eye(4) if parent==-1 else matrix(actual[parent,:4],actual[parent,4:])
            A=matrix(actual[target,:4],actual[target,4:])
            fk_rows.append(dict(descriptor_index=d,parent_from_relative_04=parent,target_from_relative_2C=target,
                source_default_offset=default,parent_times_C8_error=float(abs(P@C-A).max()),
                rejected_C8_times_parent_error=float(abs(C@P-A).max())))
        report['independent_direct_parent_branch_formula']=dict(rows=fk_rows,
            equation='M_output[target(+2C)] = M_output[parent(+04)] @ M_C8[descriptor_index]',
            admitted_native_branch='DC9D80 outer +30=0;1753090 reference kind +08=0/3;direct source output parent read',
            tested=len(fk_rows),matched_under_1e_minus6=sum(x['parent_times_C8_error']<1e-6 for x in fk_rows),
            maximum_error=max(x['parent_times_C8_error'] for x in fk_rows),source_clip_mapping_verified=False)
        if not np.isfinite(actual).all() or len(vm.initializer_records)!=5:
            raise ValueError('Bounded current solver produced nonfinite output or omitted an original initializer')
        if len(fk_rows)!=14 or not all(row['parent_times_C8_error']<1e-6 for row in fk_rows):
            raise ValueError('Current direct-parent branch reference comparison failed')
        report['confirmed']['original_current_solver_function_executed']=True
    except Exception as e:
        report['rejection']=dict(type=type(e).__name__,message=str(e),logical_boundary_rejection=vm.reject,
            last_rip=f'{vm.u.reg_read(ux.UC_X86_REG_RIP)-BASE:08X}')
    report['execution']=dict(instructions=vm.count,executed=vm.executed,calls=vm.calls)
    for f in FUNCTIONS:
        n.dump(f,out / 'asm' / f'{f:08X}.asm')
    for f,(end,source,target,raw) in INITIALIZERS.items():
        (out/'asm'/f'{f:08X}.asm').write_text('\n'.join(f'{i.address-BASE:08X}: {bytes(i.bytes).hex()} {i.mnemonic} {i.op_str}'
            for i in n.md.disasm(bytes.fromhex(raw),BASE+f))+'\n',encoding='utf-8')
    report['asm_artifacts']=[dict(path=str(path.relative_to(PROJECT)),sha256=sha(path.read_bytes())) for path in sorted((out/'asm').glob('*.asm'))]
    report['probe_checks_passed']='rejection' not in report and report['confirmed']['original_current_solver_function_executed']
    (out / 'default_solver_probe.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print(json.dumps({k:report.get(k) for k in ('rejection','confirmed')}))
    if 'comparison' in report:
        print('comparison',report['comparison']['matched_matrices_under_1e_minus5'],report['comparison']['max_matrix_error'])
    print('original instructions',vm.count)
    if not report['probe_checks_passed']:
        raise SystemExit(1)


if __name__ == '__main__':
    main()
