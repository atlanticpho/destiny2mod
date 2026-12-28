"""Decode current FP skill tails only on their real matching source rig groups.

This research export never publishes a runtime attachment.  Exact group matching,
source actor component ownership, descriptor targets and skeleton names are saved;
the group is never rewritten to make a generic rig accept a skill tail.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import shutil
import struct
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT / p)) for p in (
    'tools/destiny_skill_assets/latest', 'tools/weapon_pipeline', 'build/weapon-tools/python')]
import numpy as np
from scipy.spatial.transform import Rotation
import current_control_codec as codec
from current_bounded_prefix import BoundedPrefixVM
from current_pose_decoder import CurrentPrimaryVM, dependencies
from divinity_current_native_index import CurrentNativeIndex
from trace_action_graph import typed
from trace_player import array, resource
from solve_current_primary_controls import POISON_B


def need(ok, why):
    if not ok:
        raise ValueError(why)


def ref(path):
    path = _project_path(Path(path)).resolve()
    data = path.read_bytes()
    return dict(path=str(path), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def groups(data, header):
    return [dict(offset=o, name_hash=f'{struct.unpack_from("<I", data, o)[0]:08X}',
                 count=struct.unpack_from('<h', data, o + 4)[0], raw8_hex=data[o:o+8].hex())
            for o in typed(data, header, 8, 0x80808C5F)]


def rotation_extent(q):
    r = Rotation.from_quat(np.asarray(q, dtype=np.float64))
    return dict(max_from_first_degrees=float(np.rad2deg((r[0].inv() * r).magnitude()).max()),
                max_between_samples_degrees=float(np.rad2deg((r[:-1].inv() * r[1:]).magnitude()).max()))


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--research', required=True, type=Path)
    p.add_argument('--out', required=True, type=Path)
    a = p.parse_args()
    base = a.research.resolve()
    out = a.out.resolve()
    out.mkdir(parents=True, exist_ok=False)
    shutil.copy2(__file__, out / 'decode_fp_skill_prop_groups.executed.py')
    inputs = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010/native_melee_fp_20261012')
    references = json.loads((inputs / 'reference_index.json').read_bytes())
    receipts = []
    extraction = {}
    for folder in ('matched_rigs_raw', 'owner_raw'):
        for receipt in (base / folder).glob('extraction_*.json'):
            receipts.append(ref(receipt))
            value = json.loads(receipt.read_text('utf-8-sig'))
            records = value if isinstance(value, list) else value['records']
            extraction.update({r['hash']: r for r in records if r['status'] == 'extracted'})
    def read_raw(tag, folder):
        data = (base / folder / (tag + '.bin')).read_bytes()
        need(hashlib.sha256(data).hexdigest() == extraction[tag]['sha256'], 'Source receipt differs: ' + tag)
        return data
    native = CurrentNativeIndex()
    need(native.sha256 == '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031', 'Wrong current executable image')
    report = dict(status='started', source_version=references['source_version'],
                  source_reference_index=ref(inputs / 'reference_index.json'),
                  tool=ref(__file__), source_extraction_receipts=receipts,
                  dependencies=dependencies(), native_image_sha256=native.sha256,
                  groups=[], failures=[], decoded=0, integrated=0, game_verified=0,
                  boundary='Real group/descriptor/skeleton decode only; skill live actor selection and native prop mesh-to-node attachment remain separate.')
    cases = [
        ('80C3C241', '80C3C239', '80C3C238', ['80A8A5B3', '80A8A5B6', '80A8A602']),
        ('80C3C250', '80C3C247', '80C3C246', ['80A8A5B8']),
    ]
    for actor_tag, rig_tag, skeleton_tag, clips in cases:
        actor = read_raw(actor_tag, 'owner_raw')
        rig = read_raw(rig_tag, 'matched_rigs_raw')
        skel = read_raw(skeleton_tag, 'matched_rigs_raw')
        owned = {struct.unpack_from('<I', actor, o)[0]: o for o in array(actor, 8, 12)}
        need(int(rig_tag, 16) in owned and int(skeleton_tag, 16) in owned, 'Actor must really own this rig and skeleton')
        rp, sp = resource(rig, 24)[1], resource(skel, 24)[1]
        need(resource(rig, 24)[0] == 0x80808B5F and resource(skel, 24)[0] == 0x808081DE, 'Wrong real resource payload types')
        desc = typed(rig, rp + 0xB8, 52, 0x80808C56)
        defaults = typed(rig, rp + 0xC8, 32, 0x80809F4F)
        g = typed(rig, rp + 0xA8, 8, 0x80808C5F)
        nodes = typed(skel, sp + 0x90, 16, 0x80808642)
        binds = typed(skel, sp + 0xA0, 32, 0x80809F4F)
        inverses = typed(skel, sp + 0xB0, 32, 0x80809F4F)
        count = len(nodes)
        need({len(desc), len(defaults), len(binds), len(inverses)} == {count}, 'Typed rig/skeleton extent mismatch')
        targets = np.array([struct.unpack_from('<h', rig, o + 0x2C)[0] for o in desc], dtype='<i2')
        need(sorted(targets.tolist()) == list(range(count)), 'Output targets must be a real permutation')
        parents = np.array([struct.unpack_from('<i', skel, o + 4)[0] for o in nodes], dtype='<i4')
        names = np.array([struct.unpack_from('<I', skel, o)[0] for o in nodes], dtype='<u4')
        bind = np.stack([np.frombuffer(skel[o:o + 32], '<f4') for o in binds])
        c8 = np.stack([np.frombuffer(rig[o:o + 32], '<f4') for o in defaults])
        tail = [dict(control=i, descriptor_offset=desc[i], descriptor_raw52_hex=rig[desc[i]:desc[i]+52].hex(),
                     descriptor_parent=struct.unpack_from('<h', rig, desc[i]+4)[0],
                     target=int(targets[i]), skeleton_node_offset=nodes[targets[i]],
                     skeleton_name_hash=f'{names[targets[i]]:08X}', parent=int(parents[targets[i]]),
                     bind_xyzw_xyz_scale=bind[targets[i]].tolist(), default_control_xyzw_xyz_scale=c8[i].tolist())
                for i in range(72, count)]
        vm = CurrentPrimaryVM(native, rig, skel, desc, defaults, nodes, binds, inverses)
        prefix = BoundedPrefixVM(native, rig, g, count)
        group = dict(actor=extraction[actor_tag], rig=extraction[rig_tag], skeleton=extraction[skeleton_tag],
                     actor_owned_rig_offset=owned[int(rig_tag,16)], actor_owned_skeleton_offset=owned[int(skeleton_tag,16)],
                     rig_groups=groups(rig, rp+0xA8), node_count=count, tail_mapping=tail, clips=[])
        report['groups'].append(group)
        for tag in clips:
            try:
                path = inputs / 'raw' / (tag + '.bin')
                raw = path.read_bytes()
                need(ref(path)['sha256'] == references['inputs'][tag]['sha256'], 'Current clip hash differs')
                parsed = codec.parse_clip(raw)
                need(parsed['channel_span'] == count, 'Source span does not match real rig count')
                need(raw[0x181:0x183] == b'\0\0', 'Only absolute primary composition is supported')
                source_groups = groups(raw, 0x170)
                need([x['raw8_hex'] for x in source_groups] == [x['raw8_hex'] for x in group['rig_groups']], 'No group substitution is permitted')
                prefix.load_source(raw, count)
                bounds = prefix.source_bounds_and_prefix()
                need(bounds['accepted_prefix_count'] == count, 'Original matcher did not accept the full real group')
                selection, _ = prefix.build_original_views(bounds, raw)
                selected = np.zeros((3, count), dtype=bool)
                for view in selection['views']:
                    for lane, record in zip(selected, view):
                        lane[record['selected_source_channels']] = True
                need(selected.all(), 'Original view omitted a primary channel')
                times = np.arange((parsed['frames']-1)*2+1, dtype='<f4') * .5
                all_controls, all_poses = [], []
                instructions = 0
                for ix, time in enumerate(times):
                    value, presence = codec.evaluate_clip(parsed, float(time))
                    need(presence.all(), 'Serialized primary has missing channel')
                    pose, audit = vm.solve(value)
                    if ix == 0:
                        other, _ = vm.solve(value, POISON_B)
                        need(other.tobytes() == pose.tobytes(), 'Original solver result depends on poison')
                    all_controls.append(value)
                    all_poses.append(pose)
                    instructions += audit.get('instructions', audit.get('instruction_count', 0))
                controls, poses = np.stack(all_controls), np.stack(all_poses)
                dest = out / (tag + '.matched_full_fp_primary.npz')
                np.savez_compressed(dest, times_source_frames=times, primary_controls=controls,
                    conditional_object_poses=poses, selected_primary_presence_scale_rotation_translation=selected,
                    unchanged_C8_source_controls=c8, parents=parents, name_hashes=names,
                    descriptor_output_targets=targets, source_bind=bind)
                extents = []
                for row in tail:
                    i, target = row['control'], row['target']
                    extents.append(dict(control=i, target=target, skeleton_name_hash=row['skeleton_name_hash'],
                        control_rotation=rotation_extent(controls[:,i,:4]),
                        object_rotation=rotation_extent(poses[:,target,:4]),
                        control_translation_bounds=[controls[:,i,4:7].min(axis=0).tolist(), controls[:,i,4:7].max(axis=0).tolist()],
                        object_translation_bounds=[poses[:,target,4:7].min(axis=0).tolist(), poses[:,target,4:7].max(axis=0).tolist()]))
                entry = dict(tag=tag, source=ref(path), source_groups=source_groups,
                             source_bounds=bounds, original_selection=selection,
                             sample_count=len(times), result=ref(dest), tail_motion=extents,
                             full_serialized_primary_decoded_on_matching_source_rig=True,
                             native_live_actor_selection_verified=False,
                             native_mesh_attachment_verified=False,
                             runtime_integrated=False, game_verified=False)
                group['clips'].append(entry)
                report['decoded'] += 1
                print(json.dumps(dict(tag=tag, accepted=count, samples=len(times), tail=[dict(node=r['skeleton_name_hash'], max_rotation=r['object_rotation']['max_from_first_degrees']) for r in extents])), flush=True)
            except Exception as ex:
                report['failures'].append(dict(tag=tag, error=str(ex)))
                print(json.dumps(dict(tag=tag, error=str(ex))), flush=True)
            (out / 'result.json').write_text(json.dumps(report, ensure_ascii=False, indent=2)+'\n', encoding='utf8')
    report['status'] = 'matched_source_group_decode_complete' if not report['failures'] else 'partial'
    (out / 'result.json').write_text(json.dumps(report, ensure_ascii=False, indent=2)+'\n', encoding='utf8')


if __name__ == '__main__':
    main()
