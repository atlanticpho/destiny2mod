"""Solve twelve current source primary-control sequences under an explicit ABI.

Original DC9D80/helpers and D80F70 output-root writes execute offline. Non-root
output starts as detection poison, never as ABDE bind poses. This is primary-only
conditional source-order bone math, not actual gameplay/rig/view/whole-clip parity.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import struct
import sys

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(PROJECT / p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline', 'tools/destiny_skill_assets/latest')]
import capstone
from capstone import x86 as cx
import numpy as np
import unicorn
from unicorn import x86_const as ux
from divinity_current_native_index import BASE, CurrentNativeIndex
import probe_current_default_solver as source_solver
from preserve_npz import save_or_verify
from trace_action_graph import typed
from trace_player import resource

CONTROL = 0x260000000
ROOT_START, ROOT_END = 0xD81333, 0xD8139A
INPUT_REPORT_SHA = '9be53a0c59e2fa0d2195e05425eaff0a01627685a35cc3b9f47731217b3aaf01'
ROOT_BYTES = struct.pack('<8f', 0, 0, 0, 1, 0, 0, 0, 1)
POISON_A, POISON_B = 0x7FC0A5A5, 0xFFC05A5A
PINS = {
    'tools/destiny_skill_assets/latest/probe_current_default_solver.py': '471b1c58e13a961f6e2f7bb10f7eec2335d1508217d4d71e0602ebcccb96e389',
    'tools/weapon_pipeline/divinity_current_native_index.py': '5d2eec9b08621d2d901f8be2f2a47bd93dbe89ea114fff61e969837d5f9b6b87',
    'tools/destiny_skill_assets/latest/trace_action_graph.py': 'a33cbc1b33aa2c4bd1edf493e71398630b20b3c38c8629e22c056b0c04e34974',
    'tools/destiny_skill_assets/latest/trace_player.py': '3da2a6b8dc52f301f50feddc052fd945e52c8a92eeb1c25cd7e673e513455e96',
    'tools/destiny_skill_assets/latest/preserve_npz.py': '4118f17222145e695b652cd204f03194d17a051242bb0a31b5cfbce9645e7a5d',
    'art/abilities/d2_skills_245048_20261010/source_lock_extended.json': 'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
    'art/abilities/d2_skills_245048_20261010/raw/80C3AC72.bin': '16bd0c418d04074380d6dfe59e6f1bfcabe6a60067eea5cbe7683e5666721048',
    'art/abilities/d2_skills_245048_20261010/raw/80C3ABDE.bin': '42d7fb1cccf93d1141fb5ecbd1e64bb4320656d25a1b280d9824cff8373a8afc',
}
MASK_EXPECTED = {
    0xDC9F83: 'movaps xmm0, xmmword ptr [rip + 0x2265966]',
    0xDC9F99: 'mulps xmm7, xmm6',
    0xDC9F9C: 'andnps xmm0, xmmword ptr [rbx + 0x10]',
    0xDC9FA0: 'orps xmm2, xmm0',
    0xDC9FA3: 'movups xmmword ptr [rbx + 0x10], xmm2',
    0xDC9FA7: 'movaps xmm2, xmmword ptr [rbp - 0x60]',
    0xDC9FAB: 'movaps xmm0, xmm2',
    0xDC9FEE: 'movaps xmm0, xmmword ptr [rip + 0x22658bb]',
    0xDC9FF5: 'andps xmm7, xmm0',
    0xDC9FF8: 'andnps xmm0, xmmword ptr [rbx + 0x10]',
    0xDC9FFC: 'orps xmm7, xmm0',
    0xDC9FFF: 'movups xmmword ptr [rbx + 0x10], xmm7',
    0xDCA003: 'jmp 0x140dca129',
}


def sha(b):
    return hashlib.sha256(b).hexdigest()


def arr(a):
    a = np.ascontiguousarray(a)
    return dict(shape=list(a.shape), dtype=a.dtype.str, sha256=sha(a.tobytes()))


class PrimarySolver(source_solver.VM):
    def __init__(self, *args):
        self.root_active = self.solve_active = False
        self.solver_written = set()
        self.available = set()
        self.masked_dead_reads = Counter()
        self.root_reads = self.poison_live_reads = 0
        super().__init__(*args)
        self.u.mem_map(CONTROL, 4096, unicorn.UC_PROT_READ)
        self.data_ranges.append((CONTROL, CONTROL + 2304))
        root_ins = list(self.n.md.disasm(self.n.image[ROOT_START:ROOT_END], BASE + ROOT_START))
        if not root_ins or root_ins[-1].address + root_ins[-1].size != BASE + ROOT_END:
            raise ValueError('Output root block boundary differs')
        self.ranges.append((BASE + ROOT_START, BASE + ROOT_END))
        pages = set()
        for i in root_ins:
            self.ins[i.address] = i
            pages.update(range(i.address & ~4095, (i.address + i.size + 4095) & ~4095, 4096))
            for op in i.operands:
                if op.type == cx.X86_OP_MEM and op.mem.base == cx.X86_REG_RIP:
                    target = i.address + i.size + op.mem.disp
                    self.constants.append((target, target + op.size))
                    pages.update(range(target & ~4095, (target + op.size + 4095) & ~4095, 4096))
        regions = [(a, b + 1) for a, b, _ in self.u.mem_regions()]
        for p in sorted(pages):
            if not any(a <= p < b for a, b in regions):
                self.u.mem_map(p, 4096)
                self.u.mem_write(p, self.n.image[p - BASE:p - BASE + 4096])
                permissions = unicorn.UC_PROT_READ
                if BASE + ROOT_START < p + 4096 and p < BASE + ROOT_END:
                    permissions |= unicorn.UC_PROT_EXEC
                self.u.mem_protect(p, 4096, permissions)
        self.root_instructions = root_ins

    def on_code(self, vm, address, size, extra):
        if self.root_active and address == BASE + ROOT_END:
            vm.emu_stop()
            return
        super().on_code(vm, address, size, extra)

    def on_memory(self, vm, access, address, size, value, extra):
        super().on_memory(vm, access, address, size, value, extra)
        if not self.solve_active or not source_solver.OUTPUT <= address < address + size <= source_solver.OUTPUT + 2304:
            return
        relative = address - source_solver.OUTPUT
        extent = set(range(relative, relative + size))
        if access == unicorn.UC_MEM_WRITE:
            self.solver_written.update(extent)
            self.available.update(extent)
            return
        missing = extent - self.available
        if relative < 32:
            self.root_reads += 1
        if not missing:
            return
        pc = vm.reg_read(ux.UC_X86_REG_RIP) - BASE
        if pc != 0xDC9F9C:
            self.poison_live_reads += 1
            raise ValueError(f'Unproved live non-root output read-before-write {pc:X} offset{relative}+{size}')
        # Original mask preserves old W only. That intermediate W is unconditionally
        # discarded by DC9FF8/9FFF before any intervening consumer can use it.
        if not 16 <= relative % 32 < relative % 32 + size <= 32:
            raise ValueError('Dead-read source extent is not the proven T/S vector')
        self.masked_dead_reads[(pc, relative // 32)] += 1

    def solve_primary(self, controls, poison=POISON_A):
        if len(controls) != 2304:
            raise ValueError('Exactly72 source32B controls are required')
        self.u.mem_protect(CONTROL,4096,unicorn.UC_PROT_READ|unicorn.UC_PROT_WRITE)
        self.u.mem_write(CONTROL,controls)
        self.u.mem_protect(CONTROL,4096,unicorn.UC_PROT_READ)
        self.u.mem_write(source_solver.OUTPUT,struct.pack('<I',poison)*576)
        # Execute the actual caller's output initialization, with known local ABI.
        self.registers()
        self.u.reg_write(ux.UC_X86_REG_RBP,source_solver.CONTEXT+0x20)
        self.u.reg_write(ux.UC_X86_REG_R12,source_solver.OUTPUT)
        self.u.reg_write(ux.UC_X86_REG_RAX,72)
        self.root_active=True
        try:
            self.u.emu_start(BASE+ROOT_START,BASE+ROOT_END,count=100)
        finally:
            self.root_active=False
        if self.u.reg_read(ux.UC_X86_REG_RIP)!=BASE+ROOT_END or bytes(self.u.mem_read(source_solver.OUTPUT,32))!=ROOT_BYTES:
            raise ValueError('Original D80F70 caller root output is not exact source identity32B')
        rsp=self.registers()
        for name,v in (('RCX',source_solver.CONTEXT),('RDX',0),('R8',71),('R9',0x3FE)):
            self.u.reg_write(getattr(ux,'UC_X86_REG_'+name),v)
        self.u.mem_write(rsp+0x28,struct.pack('<QQQ',CONTROL,72,source_solver.OUTPUT))
        self.solver_written=set()
        self.available=set(range(32))
        self.masked_dead_reads=Counter()
        self.root_reads=self.poison_live_reads=0
        self.solve_active=True
        before=self.count
        try:
            self.u.emu_start(BASE+0xDC9D80,source_solver.STOP,count=3000000)
        finally:
            self.solve_active=False
        if self.u.reg_read(ux.UC_X86_REG_RIP)!=source_solver.STOP:
            raise ValueError('Current solver failed explicit original instruction bound')
        output=bytes(self.u.mem_read(source_solver.OUTPUT,2304))
        if len(self.solver_written)!=2304 or not np.isfinite(np.frombuffer(output,'<f4')).all():
            raise ValueError('Solver did not fully overwrite poison with finite source poses')
        return output,dict(instructions=self.count-before,output_bytes_written=len(self.solver_written),
            live_nonroot_read_before_write=self.poison_live_reads,root_read_events=self.root_reads,
            dead_masked_read_events=sum(self.masked_dead_reads.values()),
            dead_masked_read_rows=sorted({row for _,row in self.masked_dead_reads}))


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--inputs',type=Path,default=_project_path(PROJECT/'build/current-marksman-pose-inputs-20261011/run1'))
    p.add_argument('--out',type=Path,default=_project_path(PROJECT/'art/abilities/d2_skills_245048_20261010/current_primary_solver_followup'))
    a=p.parse_args(); a.out.mkdir(parents=True,exist_ok=True)
    receipts={}
    for path,expected in PINS.items():
        actual=sha((_project_path(PROJECT/path)).read_bytes())
        if actual!=expected:raise ValueError('Frozen dependency differs: '+path)
        receipts[path]=actual
    input_path=a.inputs/'marksman_primary_pose_inputs_report.json'
    if sha(input_path.read_bytes())!=INPUT_REPORT_SHA:raise ValueError('Primary input receipt differs')
    receipts[str(input_path.resolve())]=INPUT_REPORT_SHA
    inputs=json.loads(input_path.read_text('utf8'))
    if inputs['counts']!={'source_clips':12,'parsed_and_saved':12,'full_ordered_rig_group_match':12,'fully_present_primary_lanes':36,'source_time_points':726,'rejected':0}:
        raise ValueError('Expected exact twelve fully present primary input sources')
    n=CurrentNativeIndex(_project_path(PROJECT/'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
    rig,skel=((_project_path(PROJECT/'art/abilities/d2_skills_245048_20261010/raw'/(tag+'.bin'))).read_bytes() for tag in ('80C3AC72','80C3ABDE'))
    rp,sp=resource(rig,24)[1],resource(skel,24)[1]
    desc=typed(rig,rp+0xB8,52,0x80808C56);defaults=typed(rig,rp+0xC8,32,0x80809F4F)
    nodes=typed(skel,sp+0x90,16,0x80808642);binds=typed(skel,sp+0xA0,32,0x80809F4F);inverses=typed(skel,sp+0xB0,32,0x80809F4F)
    if {len(v) for v in (desc,defaults,nodes,binds,inverses)}!={72}:raise ValueError('Typed source extents differ')
    admitted={i.address-BASE:i for aa,bb,_ in n.groups[0xDC9D80] for i in n.md.disasm(n.image[aa:bb],BASE+aa)}
    assertions={}
    for at,expected in MASK_EXPECTED.items():
        i=admitted[at]
        if i.mnemonic+' '+i.op_str!=expected:raise ValueError(f'Original mask flow instruction differs {at:X}')
        assertions[f'{at:08X}']=dict(raw_hex=i.bytes.hex(),instruction=expected)
    flow=[i for at,i in admitted.items() if 0xDC9F83<=at<0xDCA003]
    if any(i.mnemonic.startswith('j') or i.mnemonic in ('call','ret') for i in flow):
        raise ValueError('Original masked-old-W overwrite block contains intervening control flow')
    vm=PrimarySolver(n,rig,skel,desc,defaults,nodes,binds,inverses)
    context_root=vm.initialize_root_pair()
    vm.initialize_masks()
    if bytes(vm.u.mem_read(BASE+0x302F8F0,16))!=struct.pack('<4I',0xFFFFFFFF,0xFFFFFFFF,0xFFFFFFFF,0) or bytes(vm.u.mem_read(BASE+0x302F8B0,16))!=struct.pack('<4I',0,0,0,0xFFFFFFFF):
        raise ValueError('Actual original initializer masks differ from dependency proof')
    results=[]; poison_comparison=None; total=0
    hierarchy=np.stack([np.frombuffer(skel[o:o+16],np.uint8) for o in nodes])
    parents=np.array([struct.unpack_from('<i',skel,o+4)[0] for o in nodes],dtype='<i4')
    names=np.array([struct.unpack_from('<I',skel,o)[0] for o in nodes],dtype='<u4')
    object_bind=np.stack([np.frombuffer(skel[o:o+32],'<f4') for o in binds])
    targets=np.array([struct.unpack_from('<h',rig,o+0x2C)[0] for o in desc],dtype='<i2')
    for clip in inputs['clips']:
        tag=clip['hash']; path=a.inputs/(tag+'.primary_controls.npz')
        if sha(path.read_bytes())!=clip['output']['sha256']:raise ValueError('Primary NPZ differs: '+tag)
        receipts[str(path.resolve())]=clip['output']['sha256']
        with np.load(path,allow_pickle=False) as z:
            times=z['source_frame_times'].copy(); controls=z['primary_controls_xyzw_xyzs'].copy()
            presence=z['primary_presence_scale_rotation_translation'].copy()
        if not presence.all() or controls.shape!=(len(times),72,8):raise ValueError('Primary full-source shape/presence differs')
        poses=[]; points=[]
        for ti,time in enumerate(times):
            raw=controls[ti].astype('<f4',copy=False).tobytes()
            output,audit=vm.solve_primary(raw)
            if tag=='80A8AAE0' and ti==0:
                second,second_audit=vm.solve_primary(raw,POISON_B)
                poison_comparison=dict(hash=tag,source_time=float(time),poison_u32=[f'{POISON_A:08X}',f'{POISON_B:08X}'],
                    output_sha256=[sha(output),sha(second)],exact_equal=output==second,second_audit=second_audit,
                    scope='One finite two-poison comparison only; per-point logical dependency audit and complete finite writes apply to the whole batch.')
                if output!=second:raise ValueError('Non-root detection poison influences final output')
            poses.append(np.frombuffer(output,'<f4').reshape(72,8).copy())
            points.append(dict(source_time=float(time),output_sha256=sha(output),**audit))
        poses=np.stack(poses)
        arrays=dict(source_frame_times=times,primary_controls_xyzw_xyzs=controls,
            primary_presence_scale_rotation_translation=presence,
            conditional_source_order_object_poses_xyzw_xyzs=poses,
            source_hierarchy_records_u8=hierarchy,source_parent_indices_i32=parents,
            source_name_hashes_u32=names,source_object_bind_xyzw_xyzs=object_bind,
            descriptor_output_targets_i16=targets,caller_output_root_xyzw_xyzs=np.frombuffer(ROOT_BYTES,'<f4').copy(),
            original_default_context_root_pair=np.frombuffer(context_root,'<f4').copy())
        outpath=a.out/(tag+'.conditional_primary_source_poses.npz')
        save_or_verify(outpath,**arrays)
        with np.load(outpath,allow_pickle=False) as saved:
            if any(saved[k].dtype!=v.dtype or saved[k].shape!=v.shape or saved[k].tobytes()!=v.tobytes() for k,v in arrays.items()):raise ValueError('Saved NPZ roundtrip differs')
        norms=np.linalg.norm(poses[:,:,:4],axis=2)
        row=dict(hash=tag,source_sha256=clip['source_sha256'],source_primary_npz_sha256=clip['output']['sha256'],
            source_frames=clip['source_frames'],points=len(times),source_mode_u16_146=clip['source_mode_u16_146'],
            source_byte_181=clip['source_byte_181'],source_byte_182=clip['source_byte_182'],full_rig_group_match=True,
            output=dict(path=str(outpath.resolve()),sha256=sha(outpath.read_bytes()),arrays={k:arr(v) for k,v in arrays.items()}),
            distinct_pose_hashes=len({v['output_sha256'] for v in points}),
            max_abs_component_delta_from_first=float(np.abs(poses-poses[0]).max()),
            quaternion_norm_min=float(norms.min()),quaternion_norm_max=float(norms.max()),
            all_finite=True,all_native_output_bytes_written=True,live_nonroot_read_before_write=0,
            point_records=points,auxiliary_or_raw60_included=False,source_mode_mix_applied=False,
            actual_runtime_rig_selected=False,view=None,fps=None)
        results.append(row);total+=len(times)
        print(json.dumps(dict(hash=tag,points=len(times),distinct_pose_hashes=row['distinct_pose_hashes'],complete=True)),flush=True)
    if poison_comparison is None:raise ValueError('Required one-point two-poison comparison missing')
    report=dict(schema_version=1,status='current_primary_only_conditional_source_bone_sequences_saved',
        analysis_tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),evidence_inputs=receipts,
        current_image=dict(path=str(n.path.resolve()),sha256=n.sha256,bytes=len(n.image)),
        versions=dict(unicorn=unicorn.__version__,capstone=capstone.__version__,numpy=np.__version__),
        source_scope='The twelve statically associated source choices. This run consumes their permanent-decoder primary arrays; no new per-clip original codec parity is claimed.',
        counts=dict(clips=len(results),source_time_points=total,source_bones_per_point=72,
            finite_fully_written_points=total,live_nonroot_read_before_write=0),
        source_rig='80C3AC72',source_skeleton='80C3ABDE',
        functions=[dict(rva=f'{f:08X}',parts=[dict(start=f'{aa:08X}',end=f'{bb:08X}',unwind=f'{uu:08X}',sha256=sha(n.image[aa:bb])) for aa,bb,uu in n.groups[f]]) for f in source_solver.FUNCTIONS],
        source_coordinates=dict(rotation_order='unaltered source quaternion XYZW',translation='unaltered source XYZ',scale='unaltered source scalar',
            source_unit_scale_applied=1.,axes_or_handedness_changed=False,physical_unit_or_FPS_assigned=False),
        abi=dict(entry='00DC9D80',RCX=f'{source_solver.CONTEXT:X}',RDX=0,R8=71,R9=0x3FE,
            stack_args_28_30_38=[f'{CONTROL:X}',72,f'{source_solver.OUTPUT:X}'],
            actual_enclosing_D80F70_or_51AD70_executed=False),
        caller_root=dict(original_block_start=f'{ROOT_START:08X}',original_block_end=f'{ROOT_END:08X}',
            original_block_sha256=sha(n.image[ROOT_START:ROOT_END]),
            instructions=[dict(rva=f'{i.address-BASE:08X}',raw_hex=i.bytes.hex(),instruction=i.mnemonic+' '+i.op_str) for i in vm.root_instructions],
            executed_for_every_point=True,root32B_raw_hex=ROOT_BYTES.hex(),
            full_ABDE_output_prefill_used=False,nonroot_detection_poison_u32=f'{POISON_A:08X}',
            context_root_is_a_distinct_storage=True,original_default_context_root_pair_hex=context_root.hex()),
        masked_dead_read_proof=dict(asserted_instructions=assertions,
            translation_mask_u32=['FFFFFFFF','FFFFFFFF','FFFFFFFF','00000000'],
            scale_mask_u32=['00000000','00000000','00000000','FFFFFFFF'],
            explanation='DC9F9C discards old XYZ and temporarily preserves old W. DC9FA7/9FAB kill old-W register carriers; straight-line DC9FF8 discards that W and DC9FFF replaces it with separately computed scale. No intervening call/branch/output consumer exists.',
            original_initializers=vm.initializer_records),
        two_poison_one_point_comparison=poison_comparison,clips=results,
        preserved_negative_baseline=dict(raw_default_bind_matches=2,source_bones=72,source_defaults_not_repaired=True),
        remaining_conditions=['Actual runtime clip/rig/source binding and selected root branch remain unobserved.',
            'CONTEXT+50/+60 retains the original DCB110 default-root branch, distinct from caller OUTPUT root initialization.',
            'The full51AD70 mode/blend path is not applied; source mode1 and byte181=0 are not renamed as Pulse mode4.',
            'Independent raw+48/+60 and other wrapper members are not merged.',
            'Source codec arrays were decoded by the permanent current evaluator; initialized runtime starts and whole-codec equivalence remain separate.',
            'No physical units/FPS, Minecraft coordinates, FP/TP, Blockbench or MOD animation are assigned.'],
        confirmed=dict(conditional_current_original_solver_batch_executed=True,caller_output_root_original_bytes_executed=True,
            full_ABDE_output_seed_dependency_removed_for_this_batch=True,live_nonroot_poison_dependency_rejected=True,
            conditional_primary_source_bone_arrays_saved=True,source_group_match_verified=True,
            actual_runtime_binding_verified=False,actual_root_branch_selection_verified=False,
            whole_main_51AD70_verified=False,whole_clip_decoded=False,initialized_starts_verified=False,
            skill_release_animation_verified=False,fp_verified=False,tp_verified=False,in_game_verified=False,
            blockbench_or_mod_exported=False))
    out=a.out/'current_primary_solver_index.json'
    out.write_text(json.dumps(report,indent=2,ensure_ascii=False,allow_nan=False)+'\n',encoding='utf8')
    print(json.dumps(dict(index=str(out),sha256=sha(out.read_bytes()),tool_sha256=report['analysis_tool_sha256'],counts=report['counts'])),flush=True)


if __name__=='__main__':
    main()
