"""Compare one source-backed Thunderclap clip against original current codecs.

The original group comparison and primary pose solver run with an explicit
configured rig and root ABI. This does not execute skill activation, the clip
cache, root-direction selection, auxiliary composition, gameplay or FP/TP.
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
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT / p)) for p in (
    'build/weapon-tools/python', 'tools/weapon_pipeline',
    'tools/destiny_skill_assets/latest')]
import capstone
from capstone import x86 as cx
import numpy as np
import unicorn
from unicorn import x86_const as ux
from divinity_current_native_index import CurrentNativeIndex, BASE
from trace_player import resource
from trace_action_graph import typed
import current_control_codec as decoder
import probe_current_control_codec as original_codec
import solve_current_primary_controls as primary

EV = 'art/abilities/d2_skills_245048_20261010/'
IMAGE = 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'
STAGE3 = 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
PINS = dict(primary.PINS)
PINS.update({
    IMAGE: '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031',
    STAGE3: '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
    EV + 'raw/80A8ABF6.bin': '98d431e05eed51e194ee3ec36efdd84fac42aff0c825c49d19681f24c98441c0',
    'tools/destiny_skill_assets/current_source_loader/probe_thunderclap_action_clip.py':
        '75cef04ac8ef4bc79364cc8d2dd7a6a77e5443c4f426055fd254ef667672fa49',
    'build/current-thunderclap-action-clip-20261011/root_replay/thunderclap_action_clip_contract.json':
        'd59d02ad7475f8a981fb4ba01d32c362e38d3a77d368609efabbf7b8fc0ecdb7',
    'tools/destiny_skill_assets/latest/solve_current_primary_controls.py':
        'ccfbc8ed28b93e3b63b9133faa17e5cd74ee749e074df2356f0258428e52f394',
    'tools/destiny_skill_assets/latest/current_control_codec.py':
        'e919b5808a7b6e2f083e082e27160004bf658c2bb677eab3de2fe914991ddd43',
    'tools/destiny_skill_assets/latest/probe_current_control_codec.py':
        'c86d13b2937d9c583930eabab0ed1dfde02c3e847c584d358f394de91ebf46f1',
    'tools/destiny_skill_assets/latest/probe_current_clip_codec.py':
        '5def39fce96477cfbc0db0b60e5b7b2bd383977dd733aa986c58bf79d7502b8b',
    'tools/destiny_skill_assets/latest/current_codec_primitives.py':
        '31a5185f8f79c715afee112b21318bec0edabbef1b60d3f62412f9f733966c96',
})
RIG = 0x310000000


def sha(b):
    return hashlib.sha256(b).hexdigest()


def record(p):
    p = _project_path(Path(p))
    b = p.read_bytes()
    return dict(path=str(p.resolve()), bytes=len(b), sha256=sha(b))


def need(v, message):
    if not v:
        raise ValueError(message)


class FullPrimaryVM(original_codec.CurrentControlVM):
    def __init__(self, n, rig, groups):
        self.output_active = False
        self.output_written = set()
        self.prior_output_reads = Counter()
        super().__init__(n)
        self.group_parts = n.groups[0x1414290]
        pages = set()
        for a, b, _ in self.group_parts:
            self.code_ranges.append((BASE + a, BASE + b))
            ins = list(n.md.disasm(n.image[a:b], BASE + a))
            need(ins and ins[-1].address + ins[-1].size == BASE + b,
                 'Original group comparator boundary differs')
            for i in ins:
                self.instructions[i.address] = i
                pages.update(range(i.address & ~4095,
                                   (i.address + i.size + 4095) & ~4095, 4096))
                need(not any(o.type == cx.X86_OP_MEM and o.mem.base == cx.X86_REG_RIP
                             for o in i.operands),
                     'Comparator gained an unadmitted image input')
        regions = [(a, b + 1) for a, b, _ in self.vm.mem_regions()]
        for page in sorted(pages):
            if not any(a <= page < b for a, b in regions):
                self.vm.mem_map(page, 4096)
                self.vm.mem_write(page, n.image[page - BASE:page - BASE + 4096])
            self.vm.mem_protect(page, 4096, unicorn.UC_PROT_READ | unicorn.UC_PROT_EXEC)
        self.rig_length = len(rig)
        self.vm.mem_map(RIG, (len(rig) + 4095) & ~4095)
        self.vm.mem_write(RIG, rig)
        self.vm.mem_protect(RIG, (len(rig) + 4095) & ~4095, unicorn.UC_PROT_READ)
        self.group_context = self.BUFFER + 0x200
        self.vm.mem_write(self.group_context, struct.pack('<QQ', len(groups), RIG + groups[0]))

    def on_memory(self, vm, access, address, size, value, extra):
        write = access == unicorn.UC_MEM_WRITE
        if self.output_active and self.OUTPUT <= address < address + size <= self.OUTPUT + self.output_size:
            rel = address - self.OUTPUT
            extent = set(range(rel, rel + size))
            if write:
                self.output_written.update(extent)
            elif extent - self.output_written:
                self.prior_output_reads[(vm.reg_read(ux.UC_X86_REG_RIP) - BASE, rel, size)] += 1
        if (not write and RIG <= address < address + size <= RIG + getattr(self, 'rig_length', 0)):
            return
        if (not write and getattr(self, 'group_context', -1) <= address < address + size <= getattr(self, 'group_context', -1) + 16):
            return
        super().on_memory(vm, access, address, size, value, extra)

    def compare_groups(self):
        self.execute(0x1414290, dict(R9=self.SOURCE, R8=self.group_context, RDX=71))
        return self.vm.reg_read(ux.UC_X86_REG_EAX)

    def sample_poison(self, clip, time, poison):
        self.vm.mem_write(self.OUTPUT, struct.pack('<I', poison) * (self.output_size // 4))
        self.output_written = set()
        self.prior_output_reads = Counter()
        before = self.instruction_count
        self.output_active = True
        try:
            for c in clip['codecs']:
                self.execute(0x51A560, dict(RCX=self.BUFFER, R8=c['frames']),
                             {'XMM1': [0. if c['pointer_offset'] == 16 else float(time), 0., 0., 0.]})
                view = bytearray(72)
                for off, count, row in zip((0, 24, 48), c['counts'], c['array_records'][:3]):
                    struct.pack_into('<iiQ', view, off, 0, count - 1, 0)
                    struct.pack_into('<Q', view, off + 16,
                                     self.SOURCE + row['data_offset'] if count else 0)
                self.vm.mem_write(self.BUFFER + 0x80, bytes(view))
                self.execute({1: 0x60E250, 2: 0x60EFE0, 3: 0x2115690}[c['version']],
                             dict(RCX=self.SOURCE + c['payload_offset'], RDX=self.BUFFER,
                                  R8=self.BUFFER + 0x80, R9=self.OUTPUT))
        finally:
            self.output_active = False
        output = bytes(self.vm.mem_read(self.OUTPUT, self.output_size))
        need(len(self.output_written) == self.output_size,
             'Original full primary codecs did not overwrite every output byte')
        need(np.isfinite(np.frombuffer(output, '<f4')).all(), 'Nonfinite codec output')
        return output, dict(instructions=self.instruction_count - before,
            bytes_written=len(self.output_written),
            reads_touching_unwritten_output=[dict(rva=f'{pc:08X}', offset=off, bytes=sz, occurrences=count)
                for (pc, off, sz), count in self.prior_output_reads.items()])


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', required=True, type=Path)
    ap.add_argument('--sample-grid', choices=('smoke', 'half-frames'), default='half-frames')
    args = ap.parse_args()
    out = args.out.resolve()
    need(not out.exists(), 'Refuse existing output directory')
    for rel, expected in PINS.items():
        need(sha((_project_path(ROOT / rel)).read_bytes()) == expected, 'Pinned input changed: ' + rel)
    out.mkdir(parents=True)
    report = dict(status='pending', tool=record(__file__), inputs=PINS,
        versions=dict(unicorn=unicorn.__version__, capstone=capstone.__version__, numpy=np.__version__),
        skill=dict(class_name='titan', element='arc', name='Thunderclap', item_hash=2708585279,
                   component='80C39361', work=6, action_key='607690F8', clip='80A8ABF6'),
        conditions=dict(rig='Explicit configured AC72/ABDE, not actual actor/view selection.',
            root='Original DCB110 default root context and D80F70 identity output-root block only.',
            primary='Full serialized primary S/R/T lanes; no absent fields filled.',
            time='Source-frame coordinates; physical clock and seconds not assigned.',
            starts='Serialized type1 starts only, using original unchanged cold descriptor path.',
            composition='No cache resolver, outer mode dispatch, active weights, auxiliary/named/correction composition.'),
        samples=[], original_functions=[], confirmed=dict(original_group_comparator=False,
            original_primary_codec_vs_python=False, conditional_original_primary_poses=False,
            actual_activation=False, complete_clip_composition=False, source_FP_TP=False,
            original_gameplay_event=False, converted_to_target=False, MOD_integrated=False, in_game_verified=False))
    cvm = None
    try:
        n = CurrentNativeIndex(_project_path(ROOT / IMAGE), PINS[IMAGE])
        stage3 = (_project_path(ROOT / STAGE3)).read_bytes()
        rig, skel = ((_project_path(ROOT / (EV + 'raw/' + tag + '.bin'))).read_bytes()
                     for tag in ('80C3AC72', '80C3ABDE'))
        raw = (_project_path(ROOT / (EV + 'raw/80A8ABF6.bin'))).read_bytes()
        clip = decoder.parse_clip(raw)
        need((clip['frames'], clip['model_nodes'], clip['channel_span'], clip['mode_raw']) == (24, 72, 72, 0),
             'Frozen clip dimensions changed')
        rp, sp = resource(rig, 24)[1], resource(skel, 24)[1]
        desc = typed(rig, rp + 0xB8, 52, 0x80808C56)
        defaults = typed(rig, rp + 0xC8, 32, 0x80809F4F)
        groups = typed(rig, rp + 0xA8, 8, 0x80808C5F)
        nodes = typed(skel, sp + 0x90, 16, 0x80808642)
        binds = typed(skel, sp + 0xA0, 32, 0x80809F4F)
        inverses = typed(skel, sp + 0xB0, 32, 0x80809F4F)
        need({len(a) for a in (desc, defaults, nodes, binds, inverses)} == {72}, 'Source pair counts differ')
        targets = np.array([struct.unpack_from('<h', rig, p + 0x2C)[0] for p in desc], dtype='<i2')
        need(sorted(targets.tolist()) == list(range(72)), 'Descriptor targets are not a source-node permutation')
        for p, target in zip(desc, targets):
            need(struct.unpack_from('<h', rig, p + 4)[0] == struct.unpack_from('<i', skel, nodes[target] + 4)[0],
                 'Descriptor parent differs from output source-node parent')
        cvm = FullPrimaryVM(n, rig, groups)
        cvm.load_source(raw, 72)
        need(cvm.compare_groups() == 72, 'Original ordered-group comparison is not full72')
        svm = primary.PrimarySolver(n, rig, skel, desc, defaults, nodes, binds, inverses)
        root_context = svm.initialize_root_pair()
        svm.initialize_masks()
        report['original_initializers'] = cvm.initializer_records
        report['original_group_prefix_count'] = 72
        report['confirmed']['original_group_comparator'] = True
        times = (np.arange(47, dtype='<f4') * np.float32(.5) if args.sample_grid == 'half-frames'
                 else np.array([0., .5, 23.], dtype='<f4'))
        controls, poses, presence = [], [], []
        for time in times:
            expected, masks = decoder.evaluate_clip(clip, float(time))
            need(masks.all(), 'Unproved absent source channels')
            output, audit = cvm.sample_poison(clip, float(time), primary.POISON_A)
            second, second_audit = cvm.sample_poison(clip, float(time), primary.POISON_B)
            need(output == second, 'Original codec final bytes depend on prior output poison')
            actual = np.frombuffer(output, '<f4').reshape(72, 8)
            error = float(np.max(np.abs(actual - expected)))
            need(error <= 3e-5, 'Python controls differ from current original instructions')
            pose, solver_audit = svm.solve_primary(output)
            pose_second, solver_second_audit = svm.solve_primary(output, primary.POISON_B)
            need(pose == pose_second, 'Original primary solver depends on prior output poison')
            controls.append(actual.copy())
            poses.append(np.frombuffer(pose, '<f4').reshape(72, 8).copy())
            presence.append(masks.copy())
            report['samples'].append(dict(source_frame=float(time), codec_sha256=sha(output),
                conditional_pose_sha256=sha(pose), pure_codec_max_component_error=error,
                codec=audit, codec_second=second_audit, codec_two_poison_byte_equal=True,
                solver=solver_audit, solver_second=solver_second_audit, solver_two_poison_byte_equal=True))
        artifact = out / '80A8ABF6.conditional_primary_source_poses.npz'
        arrays = dict(source_frame_times=times, primary_controls_xyzw_xyzs=np.stack(controls),
            primary_presence_scale_rotation_translation=np.stack(presence),
            conditional_source_order_object_poses_xyzw_xyzs=np.stack(poses),
            source_parent_indices_i32=np.array([struct.unpack_from('<i', skel, p + 4)[0] for p in nodes], dtype='<i4'),
            source_name_hashes_u32=np.array([struct.unpack_from('<I', skel, p)[0] for p in nodes], dtype='<u4'),
            source_object_bind_xyzw_xyzs=np.stack([np.frombuffer(skel[p:p + 32], '<f4') for p in binds]),
            descriptor_output_targets_i16=targets,
            original_default_context_root_pair=np.frombuffer(root_context, '<f4').copy())
        np.savez_compressed(artifact, **arrays)
        with np.load(artifact, allow_pickle=False) as z:
            need(set(z.files) == set(arrays) and all(z[k].dtype == a.dtype and z[k].shape == a.shape and z[k].tobytes() == a.tobytes()
                                                  for k, a in arrays.items()), 'NPZ round trip changed arrays')
        report['artifact'] = record(artifact)
        report['array_shapes'] = {k: list(a.shape) for k, a in arrays.items()}
        report['distinct_conditional_pose_hashes'] = len({a['conditional_pose_sha256'] for a in report['samples']})
        report['max_pose_delta_from_first_sample'] = float(np.abs(np.stack(poses) - poses[0]).max())
        for a, b in cvm.code_ranges + svm.ranges:
            a, b = a - BASE, b - BASE
            need(n.image[a:b] == stage3[a:b], 'Executed decoder/solver blocks differ between snapshots')
            report['original_functions'].append(dict(start=f'{a:08X}', end=f'{b:08X}', sha256=sha(n.image[a:b])))
        report['codec_calls'] = dict(cvm.calls)
        report['codec_snapshot_descriptor_reads'] = dict(cvm.snapshot_reads)
        report['source_raw_unchanged'] = bytes(cvm.vm.mem_read(cvm.SOURCE, len(raw))) == raw
        need(report['source_raw_unchanged'], 'Original source changed')
        report['confirmed'].update(original_primary_codec_vs_python=True, conditional_original_primary_poses=True)
        report['status'] = 'original_current_full_primary_controls_and_conditional_source_pose_math_verified'
        report['remaining'] = [
            'Full group equality and primary output do not prove actual Thunderclap actor/view/group activation.',
            'The outer mode0 dispatcher, actual root-direction context, auxiliary streams and corrections are not executed.',
            'Raw frame0 marker0D and8C12 are not bound to a gameplay release, damage or physical clock.',
            'No FP/TP retarget, Blockbench/MOD output, in-game or multiplayer acceptance is produced by this probe.']
    except Exception as e:
        report['status'] = 'rejected'
        report['error'] = repr(e)
        if cvm is not None:
            report['codec_stop_rva'] = f'{cvm.vm.reg_read(ux.UC_X86_REG_RIP) - BASE:08X}'
    destination = out / 'thunderclap_primary_source_contract.json'
    destination.write_text(json.dumps(report, indent=2, ensure_ascii=False, allow_nan=False) + '\n', encoding='utf-8')
    print(json.dumps(dict(report=record(destination), status=report['status'], samples=len(report['samples']))), flush=True)
    return 0 if report['confirmed']['conditional_original_primary_poses'] else 1


if __name__ == '__main__':
    sys.exit(main())
