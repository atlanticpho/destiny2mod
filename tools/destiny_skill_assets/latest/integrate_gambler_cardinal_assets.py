"""Batch-decode four bound Gambler independent curves and install their MC adapters.

Reuses frozen primary exports. No native VM, animation replay, compile, package,
Blockbench or game run. Raw data, decoder inputs and each output are indexed.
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
ART = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010')
sys.path[:0] = [str(_project_path(ROOT / p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline',
                                      'tools/destiny_skill_assets/latest')]
import numpy as np
from current_control_codec import evaluate
from decode_current_auxiliary_motion import parse_independent_type2
from trace_player import resource

VARIANTS = [('80A8A8D5', 'forward', 48, [1, 0, 0]),
            ('80A8A8CA', 'back', 55, [-1, 0, 0]),
            ('80A8ADC4', 'left', 56, [0, 1, 0]),
            ('80A8ADC7', 'right', 57, [0, -1, 0])]


def ref(path):
    path = _project_path(Path(path))
    raw = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(raw), sha256=hashlib.sha256(raw).hexdigest())


def save(path, value):
    with path.open('x', encoding='utf-8') as stream:
        json.dump(value, stream, ensure_ascii=False, allow_nan=False, indent=2)
        stream.write('\n')


def install(source, target):
    if target.exists():
        if source.read_bytes() != target.read_bytes():
            raise FileExistsError('Preserve different existing asset: ' + str(target))
    else:
        shutil.copyfile(source, target)
    return ref(target)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    parser.add_argument('--install', action='store_true')
    args = parser.parse_args()
    out = args.out.resolve()
    out.mkdir(parents=True, exist_ok=False)
    for name in ('raw', 'decoded', 'runtime', 'motion'):
        (out / name).mkdir()
    contract_path = ART / 'batch_next/gambler/run2/gambler_source_contract.json'
    contract = json.loads(contract_path.read_text(encoding='utf-8-sig'))
    anatomy_path = ART / 'marksman_anatomical_directions/run1/anatomical_direction_record.json'
    anatomy = json.loads(anatomy_path.read_text(encoding='utf-8-sig'))
    original_path = _project_path(ROOT / 'src/main/resources/data/destiny2mod/abilities/native_245048_marksman_a9f9_motion.json')
    original = json.loads(original_path.read_text(encoding='utf-8-sig'))
    scale = original['scale_policy']['blocks_per_source_unit']
    bindings = {x['source_clip']: x for x in contract['action_fields']}
    if contract['inventory_hash'] != 426473317 or not contract['current_source_binding_confirmed']:
        raise ValueError('Expected the confirmed named Gambler source contract')
    with np.load(_project_path(Path(anatomy['inputs'][0]['path'])), allow_pickle=False) as source:
        anatomical_bind = source['source_object_bind_xyzw_xyzs'].copy()
        anatomical_names = source['source_name_hashes_u32'].copy()
        anatomical_parents = source['source_parent_indices_i32'].copy()
    report = dict(status='started', tool=ref(__file__), source_version=original['source_version'],
        inventory_hash=426473317, source_contract=ref(contract_path), anatomical_basis=ref(anatomy_path),
        MC_scale_adapter=ref(original_path), installed=args.install, clips=[],
        decoder_inputs=[ref(_project_path(ROOT / 'tools/destiny_skill_assets/latest' / name)) for name in (
            'current_control_codec.py', 'current_codec_primitives.py', 'decode_current_auxiliary_motion.py',
            'trace_player.py', 'trace_action_graph.py')],
        source_selector=contract['same_main_current_request_ABI'],
        input_policy='Ground/air reuse four source clips. Dominant axis selects the clip; full normalized diagonal input controls MC displacement, separately from actor facing. No authored fallback.',
        source_clock_verified=False, actual_source_world_dispatch_verified=False,
        native_refund_event_verified=False, complete_original_composition=False,
        animation_replay_executed=False, compile_executed=False, package_executed=False,
        Blockbench_executed=False, Minecraft_executed=False, multiplayer_verified=False)
    try:
        for tag, direction, action, axis in VARIANTS:
            binding = bindings[tag]
            source = _project_path(Path(binding['source_clip_receipt']['path']))
            if ref(source)['sha256'] != binding['source_clip_receipt']['sha256']:
                raise ValueError('Bound raw source changed: ' + tag)
            raw_path = out / 'raw' / source.name
            shutil.copyfile(source, raw_path)
            data = raw_path.read_bytes()
            frames = struct.unpack_from('<H', data, 0x140)[0]
            if frames != 31 or struct.unpack_from('<H', data, 0x146)[0] != 1:
                raise ValueError('Unexpected Gambler clip frame extent/mode')
            target = resource(data, 0x60)
            if target is None or target[0] != 0x80808B42:
                raise ValueError('Bound clip has no admitted independent type2 member')
            clip = parse_independent_type2(data, target[1], frames)
            times = np.arange(2 * frames - 1, dtype=np.float32) * np.float32(.5)
            rot = np.stack([evaluate(clip['tracks'][0], float(t), frames) for t in times])
            xyz = np.stack([evaluate(clip['tracks'][1], float(t), frames) for t in times])
            delta = xyz.astype(float) - xyz[0].astype(float)
            scalar = delta @ np.array(axis, dtype=float)
            residual = delta - scalar[:, None] * np.array(axis)
            if not np.isfinite(xyz).all() or np.max(abs(residual)) > 1e-6 or scalar[-1] <= 0:
                raise ValueError('Independent displacement differs from anatomical direction: ' + tag)
            pose_path = ART / 'batch_next/gambler/run2/primary' / (tag + '.conditional_primary_source_poses.npz')
            with np.load(pose_path, allow_pickle=False) as pose:
                if not (np.array_equal(pose['source_object_bind_xyzw_xyzs'], anatomical_bind)
                        and np.array_equal(pose['source_name_hashes_u32'], anatomical_names)
                        and np.array_equal(pose['source_parent_indices_i32'], anatomical_parents)):
                    raise ValueError('Primary skeleton differs from the retained anatomical basis')
                if not np.array_equal(pose['source_frame_times'], times):
                    raise ValueError('Independent and primary sample grids differ')
            decoded = out / 'decoded' / (tag + '.independent_type2_tracks.npz')
            np.savez_compressed(decoded, source_frame_times=times, rotation_xyzw=rot[:, None, :],
                translation_xyz=xyz[:, None, :], raw_samples_u16=clip['arrays']['samples_u16'],
                raw_ranges_f32=clip['arrays']['ranges_f32'], raw_offsets_f32=clip['arrays']['offsets_f32'])
            runtime_name = 'native_245048_gambler_' + tag[-4:].lower()
            runtime_source = ART / 'batch_next/gambler/run2/runtime' / (runtime_name + '.json')
            runtime = json.loads(runtime_source.read_text(encoding='utf-8-sig'))
            if runtime['source_clip'] != tag or runtime['length_ticks'] != 20:
                raise ValueError('Frozen body runtime differs')
            runtime_out = out / 'runtime' / runtime_source.name
            shutil.copyfile(runtime_source, runtime_out)
            runtime_ticks = np.array(next(iter(runtime['tracks'].values())), dtype=float)[:, 0]
            if len(runtime_ticks) != len(times) or runtime_ticks[0] != 0 or runtime_ticks[-1] != 20:
                raise ValueError('Frozen runtime sample grid differs')
            # Playback maps its 20-tick resource to the retained MC 24-tick action lifetime.
            ticks = runtime_ticks * 24 / 20
            motion = dict(schema='current_gambler_anatomical_cardinal_mc_motion_adaptation_v1',
                source_version=original['source_version'], clip=tag, inventory=426473317,
                anatomical_direction=direction, source_axis=axis,
                source_units='unknown; source values retained',
                time_policy=dict(mc_length_ticks=24, runtime_length_ticks=20,
                    mapping='runtime_key_tick * MC_action_duration / runtime_length; synchronized with GuardianActionPlayback.ONCE',
                    native_clock_verified=False),
                scale_policy=dict(blocks_per_source_unit=scale, meaning='Existing target/source proportion adapter, not original physical units'),
                source_bind_anatomical_direction_confirmed=True, actual_source_world_dispatch_verified=False,
                source_auxiliary=ref(decoded), source_primary=ref(pose_path), source_runtime=ref(runtime_source),
                samples=[dict(mc_tick=float(t), source_frame=float(f), raw_translation_xyz=v.tolist(),
                              displacement_blocks=float(s * scale)) for t, f, v, s in zip(ticks, times, xyz, scalar)])
            motion_path = out / 'motion' / (runtime_name + '_motion.json')
            save(motion_path, motion)
            row = dict(source_clip=tag, action=action, anatomical_direction=direction, source_axis=axis,
                source_action_key=binding['action_key'], state160=binding['state160'],
                raw=ref(raw_path), source_original=ref(source), primary=ref(pose_path), decoded=ref(decoded),
                independent_member=dict(pointer_offset=0x60, payload_offset=target[1], counts=clip['counts'], arrays=clip['array_records']),
                source_start_xyz=xyz[0].tolist(), source_end_xyz=xyz[-1].tolist(),
                source_samples=len(times), source_rotation_max_change=float(abs(rot-rot[0]).max()),
                endpoint_blocks=float(scalar[-1] * scale), runtime=ref(runtime_out), motion=ref(motion_path),
                source_view=None, phase=None, target_view='tp', in_game_verified=False)
            if args.install:
                row['installed_runtime'] = install(runtime_out, _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations' / runtime_out.name))
                row['installed_motion'] = install(motion_path, _project_path(ROOT / 'src/main/resources/data/destiny2mod/abilities' / motion_path.name))
            report['clips'].append(row)
        report['status'] = 'four_bound_cardinal_curves_decoded_and_staged'
        report['counts'] = dict(source_clips=4, independently_decoded_motion_curves=4,
                               existing_primary_runtime_clips=4, new_primary_conversion=0)
    except Exception as error:
        report.update(status='rejected', error=type(error).__name__ + ': ' + str(error))
        raise
    finally:
        save(out / 'output_index.json', report)
    print(json.dumps(dict(index=str(out / 'output_index.json'), installed=args.install, counts=report['counts'])))


if __name__ == '__main__':
    main()
