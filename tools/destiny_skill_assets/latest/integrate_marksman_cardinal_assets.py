"""Inspect source bind anatomy and stage already-decoded Marksman cardinal assets.

Reads frozen source poses/independent motion only. No native code, Blockbench,
Minecraft or animation validation is executed. Existing projects stay untouched.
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
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path.insert(0, str(_project_path(ROOT / 'build/weapon-tools/python')))
import numpy as np

ART = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010')
VARIANTS = [('80A8A9F9', 'forward', 47, [1, 0, 0]),
            ('80A8AD90', 'back', 52, [-1, 0, 0]),
            ('80A8AD92', 'left', 53, [0, 1, 0]),
            ('80A8ADC6', 'right', 54, [0, -1, 0])]


def ref(path):
    path = _project_path(Path(path))
    raw = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(raw), sha256=hashlib.sha256(raw).hexdigest())


def save(path, value):
    with path.open('x', encoding='utf-8') as stream:
        json.dump(value, stream, ensure_ascii=False, allow_nan=False, indent=2)
        stream.write('\n')


def fnv(name):
    value = 2166136261
    for byte in name.encode():
        value = ((value * 16777619) & 0xffffffff) ^ byte
    return value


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
    (out / 'runtime').mkdir()
    (out / 'motion').mkdir()
    original = _project_path(ROOT / 'src/main/resources/data/destiny2mod/abilities/native_245048_marksman_a9f9_motion.json')
    original_data = json.loads(original.read_text(encoding='utf-8-sig'))
    scale = original_data['scale_policy']['blocks_per_source_unit']
    pose_path = ART / 'current_primary_solver_followup/80A8A9F9.conditional_primary_source_poses.npz'
    with np.load(pose_path, allow_pickle=False) as data:
        bind = data['source_object_bind_xyzw_xyzs'].copy()
        parents = data['source_parent_indices_i32'].copy()
        hashes = data['source_name_hashes_u32'].copy()
    ids = {}
    for name in ('b_head', 'b_pelvis', 'b_l_eye', 'b_r_eye', 'b_l_foot', 'b_r_foot',
                 'b_l_toe', 'b_r_toe', 'b_l_upperarm', 'b_r_upperarm'):
        matches = np.flatnonzero(hashes == fnv(name))
        if len(matches) != 1:
            raise ValueError('Anatomical hash is not unique: ' + name)
        ids[name] = int(matches[0])
    pos = lambda name: bind[ids[name], 4:7].astype(float)
    eye_delta = (pos('b_l_eye') + pos('b_r_eye')) / 2 - pos('b_head')
    toe_delta = (pos('b_l_toe') + pos('b_r_toe') - pos('b_l_foot') - pos('b_r_foot')) / 2
    left_delta = pos('b_l_upperarm') - pos('b_r_upperarm')
    up_delta = pos('b_head') - pos('b_pelvis')
    # Independent front landmarks, bilateral anatomy and vertical ordering.
    if not (eye_delta[0] > 0 and toe_delta[0] > 0 and left_delta[1] > 0 and up_delta[2] > 0):
        raise ValueError('Frozen bind anatomy does not support this cardinal basis')
    if max(abs(eye_delta[1]), abs(toe_delta[1])) > 1e-5:
        raise ValueError('Averaged front landmarks depart from the sagittal plane')
    report = dict(status='source_anatomical_cardinals_and_independent_curves_staged', tool=ref(__file__),
        source_version=original_data['source_version'], inputs=[ref(pose_path), ref(original)],
        source_anatomical_basis=dict(forward=[1, 0, 0], left=[0, 1, 0], up=[0, 0, 1],
            eye_midpoint_minus_head=eye_delta.tolist(), toe_midpoint_minus_ankle_midpoint=toe_delta.tolist(),
            left_upperarm_minus_right_upperarm=left_delta.tolist(), head_minus_pelvis=up_delta.tolist(),
            landmarks=[dict(name=name, source_hash=f'{fnv(name):08X}', source_index=i,
                            parent=int(parents[i]), bind_xyz=pos(name).tolist()) for name, i in ids.items()],
            scope='Direction relative to original bind anatomy, not original world/actor dispatch or camera identity'),
        variants=[], Blockbench_executed=False, Minecraft_executed=False,
        original_source_world_dispatch_verified=False, full_original_motion_composition_verified=False)
    for tag, direction, action, axis in VARIANTS:
        source_runtime = ART / f'marksman_tp_candidate/run4/runtime/native_{tag.lower()}_conditional_tp_primary.json'
        aux_path = ART / f'current_auxiliary_motion_followup/{tag}.independent_type2_tracks.npz'
        runtime = json.loads(source_runtime.read_text(encoding='utf-8-sig'))
        with np.load(aux_path, allow_pickle=False) as data:
            frames = data['source_frame_times'].copy()
            xyz = data['translation_xyz'][:, 0].astype(float)
        times = np.array(next(iter(runtime['tracks'].values())), dtype=float)[:, 0]
        delta = xyz - xyz[0]
        scalar = delta @ np.array(axis, dtype=float)
        residual = delta - scalar[:, None] * np.array(axis)
        if len(frames) != len(times) or np.max(abs(residual)) > 1e-6 or scalar[-1] <= 0:
            raise ValueError('Source curve does not match its anatomical direction: ' + tag)
        runtime_name = 'native_245048_marksman_' + tag[-4:].lower()
        runtime_out = out / 'runtime' / (runtime_name + '.json')
        shutil.copyfile(source_runtime, runtime_out)
        row = dict(source_clip=tag, anatomical_direction=direction, action=action,
            source_axis=axis, source_displacement_start=xyz[0].tolist(), source_displacement_end=xyz[-1].tolist(),
            source_samples=len(frames), source_runtime=ref(source_runtime), source_auxiliary=ref(aux_path),
            runtime=ref(runtime_out), source_view=None, source_phase=None, target_view='tp')
        if action == 47:
            row['motion'] = ref(original)
            row['approved_A9F9_motion_preserved'] = True
        else:
            motion = dict(schema='current_marksman_anatomical_cardinal_mc_motion_adaptation_v1',
                source_version=original_data['source_version'], clip=tag, inventory=426473316,
                anatomical_direction=direction, source_axis=axis,
                source_units='unknown; source numbers preserved',
                time_policy=dict(mc_length_ticks=20, mc_tick_mapping='Exact already-converted run4 runtime key times',
                                 tail='Hold final sample; never extrapolate'),
                scale_policy=dict(blocks_per_source_unit=scale, meaning='Existing MC proportion adapter; original physical units unconfirmed'),
                application=dict(mode='server_cardinal_motion',
                    require='Grounded MC cardinal input only; server chooses fixed world direction at accepted start',
                    update='Use this clip own signed-axis projection, scaled for MC; do not reuse A9F9 curve',
                    expected_endpoint_blocks=float(scalar[-1] * scale)),
                source_bind_anatomical_direction_confirmed=True,
                source_to_actual_world_mapping_verified=False, source_FP_TP_verified=False,
                source_auxiliary=ref(aux_path), source_primary_runtime=ref(source_runtime),
                samples=[dict(mc_tick=float(t), source_frame=float(f), raw_translation_xyz=v.tolist(),
                              displacement_blocks=float(s * scale)) for t, f, v, s in zip(times, frames, xyz, scalar)])
            motion_out = out / 'motion' / (runtime_name + '_motion.json')
            save(motion_out, motion)
            row['motion'] = ref(motion_out)
        report['variants'].append(row)
    # A direct source-space illustration; no MC basis or model is used to find front.
    import matplotlib
    matplotlib.use('Agg')
    import matplotlib.pyplot as plt
    plt.rcParams.update({'font.size': 10, 'figure.facecolor': '#f6f8fb'})
    fig, axes = plt.subplots(1, 2, figsize=(12, 6), gridspec_kw={'width_ratios': [1, 1.35]})
    ax = axes[0]
    for i, parent in enumerate(parents):
        if parent >= 0 and i != 2:
            ax.plot(bind[[parent, i], 4], bind[[parent, i], 6], color='#a9b5c7', lw=1)
    for start, end, label, color in [
        (pos('b_head'), (pos('b_l_eye') + pos('b_r_eye')) / 2, 'head to eyes', '#cf7416'),
        ((pos('b_l_foot') + pos('b_r_foot')) / 2, (pos('b_l_toe') + pos('b_r_toe')) / 2, 'ankles to toes', '#108c70')]:
        ax.scatter([start[0], end[0]], [start[2], end[2]], color=color, zorder=5)
        ax.annotate('', xy=end[[0, 2]], xytext=start[[0, 2]], arrowprops=dict(arrowstyle='->', color=color, lw=2))
        ax.annotate(label, xy=end[[0, 2]], xytext=(12, 6), textcoords='offset points', color=color)
    ax.annotate('+X = front', xy=(.42, .8), xytext=(.02, .8), arrowprops=dict(arrowstyle='->', lw=2, color='#234dab'), color='#234dab')
    ax.set(xlabel='Original source X', ylabel='Original source Z (up)', title='Original bind anatomy — side view', xlim=(-.2, .8))
    ax.set_aspect('equal'); ax.grid(alpha=.2)
    ax = axes[1]
    colors = ['#234dab', '#cf7416', '#108c70', '#954daf']
    for row, color in zip(report['variants'], colors):
        v = np.array(row['source_displacement_end'])
        ax.annotate('', xy=v[:2], xytext=(0, 0), arrowprops=dict(arrowstyle='->', color=color, lw=3))
        label = row['source_clip'][-4:] + '\n' + row['anatomical_direction'] + '\n' + str(np.round(v, 4).tolist())
        point = v[:2] * 1.13
        ax.text(*point, label, ha='center', va='center', color=color)
    ax.scatter(0, 0, color='#182d4b', s=35)
    ax.set(xlabel='Original source X: +forward / -back', ylabel='Original source Y: +left / -right',
           title='Four independent decoded displacement curves — top view', xlim=(-10, 10), ylim=(-10, 10))
    ax.set_aspect('equal'); ax.grid(alpha=.2)
    fig.suptitle('Marksman direction follows source anatomy; no runtime interface is needed for this local classification', fontsize=12)
    fig.tight_layout()
    fig.savefig(out / 'source_anatomical_directions.png', dpi=170)
    plt.close(fig)
    report['illustration'] = ref(out / 'source_anatomical_directions.png')
    if args.install:
        for row in report['variants']:
            if row['action'] == 47:
                continue  # Preserve approved A9F9 bytes.
            source = _project_path(Path(row['runtime']['path']))
            row['installed_runtime'] = install(source, _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations' / source.name))
            source = _project_path(Path(row['motion']['path']))
            row['installed_motion'] = install(source, _project_path(ROOT / 'src/main/resources/data/destiny2mod/abilities' / source.name))
    report['installed'] = args.install
    save(out / 'anatomical_direction_record.json', report)
    print(json.dumps(dict(record=str(out / 'anatomical_direction_record.json'), illustration=report['illustration']['path'], installed=args.install)))


if __name__ == '__main__':
    main()
