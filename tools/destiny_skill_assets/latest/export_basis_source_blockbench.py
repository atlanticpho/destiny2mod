"""Editable conditional source skeleton in an explicit orthogonal editor basis.

This is an authoring/inspection export, not Minecraft retargeting. It preserves
the provided object-space poses at sampled keys. It does not supply missing
auxiliary streams, gameplay events, view identity, or runtime rig selection.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import sys
import uuid
import warnings

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(PROJECT / 'build/weapon-tools/python')), str(_project_path(Path(__file__)).parent)]
import numpy as np
from scipy.spatial.transform import Rotation
from export_skeleton import matrix

SOURCE = _project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010')


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def uid(name):
    return str(uuid.uuid5(uuid.NAMESPACE_URL, 'destiny2/245048/primary-source/' + name))


def decompose(matrices):
    scale = np.linalg.norm(matrices[..., :3, :3], axis=-2)
    if not np.isfinite(matrices).all() or np.min(scale) <= 0:
        raise ValueError('Nonfinite or singular source transform')
    if np.max(np.abs(scale - scale[..., :1])) > 2e-5:
        raise ValueError('Nonuniform local scale cannot be exported by this tool')
    rotation = matrices[..., :3, :3] / scale[..., None, :]
    eye = np.eye(3)
    if np.max(np.abs(np.swapaxes(rotation, -1, -2) @ rotation - eye)) > 2e-5:
        raise ValueError('Source local matrices contain shear')
    if np.min(np.linalg.det(rotation)) < .99998:
        raise ValueError('Unexpected reflected source local transform')
    return rotation, matrices[..., :3, 3], scale


def eulers(rotations):
    # THREE Euler('ZYX') = Rz(z) Ry(y) Rx(x), the same as scipy's
    # extrinsic lowercase xyz. No source-axis/handedness reflection is applied.
    with warnings.catch_warnings(record=True) as caught:
        warnings.simplefilter('always')
        angles = Rotation.from_matrix(rotations.reshape(-1, 3, 3)).as_euler('xyz').reshape(rotations.shape[:-2] + (3,))
    if angles.ndim == 3:
        angles = np.unwrap(angles, axis=0)
    rebuilt = Rotation.from_euler('xyz', angles.reshape(-1, 3)).as_matrix().reshape(rotations.shape)
    error = float(np.max(np.abs(rebuilt - rotations)))
    if error > 2e-5:
        raise ValueError('Euler representation lost a source rotation')
    return np.rad2deg(angles), error, len(caught)


def local_matrices(world, parents):
    result = np.empty_like(world)
    for i, parent in enumerate(parents):
        result[..., i, :, :] = world[..., i, :, :] if parent < 0 else np.linalg.inv(world[..., parent, :, :]) @ world[..., i, :, :]
    return result


def write_json(path, value):
    if path.exists():
        raise FileExistsError('Preserving existing authoring output: ' + str(path))
    path.write_text(json.dumps(value, separators=(',', ':'), allow_nan=False) + '\n', encoding='utf-8')


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--poses', type=Path, nargs='+', required=True)
    p.add_argument('--out', type=Path, required=True)
    p.add_argument('--source-frame-key', default='times_source_frames')
    p.add_argument('--pose-key', default='object_poses')
    p.add_argument('--basis-config', type=Path, required=True)
    args = p.parse_args()
    basis_config = json.loads(args.basis_config.read_text(encoding='utf-8'))
    basis = np.asarray(basis_config['basis'], dtype=np.float64)
    if basis.shape != (3,3) or not np.isfinite(basis).all() or np.max(np.abs(basis.T@basis-np.eye(3)))>1e-12 or abs(np.linalg.det(basis)-1)>1e-12:
        raise ValueError('Require an explicit proper orthogonal basis; reflections need separate handedness/mirror treatment')
    editor_units = float(basis_config['editor_units_per_source_unit'])
    if not np.isfinite(editor_units) or editor_units<=0:
        raise ValueError('Require finite positive explicit editor units')
    basis4=np.eye(4);basis4[:3,:3]=basis*editor_units
    basis_inverse=np.linalg.inv(basis4)
    reconstruction_errors=[]
    def to_editor(world):
        mapped=basis4@world@basis_inverse
        reconstruction_errors.append(float(np.max(np.abs(basis_inverse@mapped@basis4-world))))
        return mapped
    structure_path = SOURCE / 'player_structure.json'
    structure = json.loads(structure_path.read_bytes())
    skeleton, = structure['skeletons']
    raw_path = SOURCE / 'raw/80C3ABDE.bin'
    if skeleton['component'] != '80C3ABDE' or skeleton['source_sha256'] != sha(raw_path):
        raise ValueError('Source skeleton provenance changed')
    bones = skeleton['bones']
    if len(bones) != 72 or [b['index'] for b in bones] != list(range(72)):
        raise ValueError('Unexpected source skeleton index domain')
    parents = np.array([b['parent'] for b in bones])
    for i in range(72):
        seen = set()
        j = i
        while j != -1:
            if j in seen or not 0 <= j < 72:
                raise ValueError('Invalid source hierarchy')
            seen.add(j)
            j = int(parents[j])
    bind_world = np.array([matrix(b['object_rotation_xyzw'], b['object_translation_scale']) for b in bones])
    bind_world = to_editor(bind_world)
    bind_local = local_matrices(bind_world, parents)
    bind_rotation, bind_position, bind_scale = decompose(bind_local)
    if np.max(np.abs(bind_scale - 1)) > 2e-5:
        raise ValueError('Static group bind scale needs a separate authoring representation')
    bind_euler, bind_euler_error, bind_warnings = eulers(bind_rotation)
    # Blockbench group origin is an absolute authoring pivot; its actual local
    # mesh position is origin - parent.origin. Accumulate LOCAL translations,
    # without prematurely rotating them into object space a second time.
    origins = {}
    def origin(i):
        if i not in origins:
            parent = int(parents[i])
            origins[i] = bind_position[i] + (0 if parent == -1 else origin(parent))
        return origins[i]
    names = ['bone_' + b['name_hash'] for b in bones]
    groups, elements, roots = [], [], []
    for i in range(72):
        pivot = origin(i)
        element_id = uid('joint/' + str(i))
        groups.append(dict(name=names[i], uuid=uid('bone/' + str(i)), origin=pivot.tolist(), rotation=bind_euler[i].tolist(),
                           export=True, visibility=True, isOpen=False, color=i % 8, children=[element_id]))
        elements.append(dict(name=names[i] + '_inspection_joint', uuid=element_id, type='cube', origin=pivot.tolist(),
                             rotation=[0, 0, 0], **{'from': (pivot - .008).tolist(), 'to': (pivot + .008).tolist()},
                             color=i % 8, visibility=True, export=False, box_uv=False,
                             faces={f: dict(uv=[0, 0, 1, 1], texture=False) for f in ('north', 'east', 'south', 'west', 'up', 'down')}))
    for i, parent in enumerate(parents):
        (roots if parent == -1 else groups[int(parent)]['children']).append(groups[i])
    # Thin bind-length links make the inspection joints readable. These are
    # generated guides in the parent coordinate frame, never extracted mesh.
    # Animated local translation changes can move a joint away from its guide.
    for i, parent in enumerate(parents):
        if parent < 0:
            continue
        vector = bind_position[i]
        length = float(np.linalg.norm(vector))
        if length < .015:
            continue
        direction = vector / length
        orientation, _ = Rotation.align_vectors(direction[None], np.array([[0., 1, 0]]))
        with warnings.catch_warnings():
            warnings.simplefilter('ignore')
            angles = orientation.as_euler('xyz', degrees=True)
        center = origin(int(parent)) + vector * .5
        half = np.array([.003, length * .5, .003])
        key = uid('bind-guide/' + str(i))
        groups[int(parent)]['children'].append(key)
        elements.append(dict(name=names[i] + '_inspection_bind_length_guide', uuid=key, type='cube',
                             origin=center.tolist(), rotation=angles.tolist(),
                             **{'from': (center - half).tolist(), 'to': (center + half).tolist()},
                             color=i % 8, visibility=True, export=False, box_uv=False,
                             faces={f: dict(uv=[0, 0, 1, 1], texture=False) for f in ('north', 'east', 'south', 'west', 'up', 'down')}))
    animations, expected, clip_rows = [], {}, []
    for pose_path in args.poses:
        tag = pose_path.name.split('.')[0].upper()
        if len(tag) != 8 or any(c not in '0123456789ABCDEF' for c in tag):
            raise ValueError('Expected a source hash named pose artifact')
        z = np.load(pose_path, allow_pickle=False)
        frames, poses = z[args.source_frame_key], z[args.pose_key]
        if poses.shape != (len(frames), 72, 8) or frames[0] != 0 or np.any(np.diff(frames) <= 0):
            raise ValueError('Unexpected source pose/time shape')
        # The original D78E20 duration leaf uses this precise float32 reciprocal.
        # Editor seconds are an explicit authoring time mapping, not an asserted
        # wall-clock rate or release/reload timing from a running game.
        reciprocal = np.frombuffer(bytes.fromhex('8988083d'), '<f4')[0]
        times = (frames.astype(np.float32) * reciprocal).astype(np.float64)
        world = np.array([[matrix(v[:4], v[4:]) for v in pose] for pose in poses])
        world = to_editor(world)
        local = local_matrices(world, parents)
        rotation, position, scale = decompose(local)
        angles, angle_error, angle_warnings = eulers(rotation)
        animators = {}
        for i in range(72):
            keys = []
            for channel, values in (('position', position[:, i] - bind_position[i]),
                                    ('rotation', angles[:, i] - bind_euler[i]), ('scale', scale[:, i])):
                # A mathematically constant sampled track needs one editable key.
                indices = [0] if np.max(np.abs(values - values[0])) < 1e-12 else range(len(times))
                for f in indices:
                    keys.append(dict(channel=channel, time=float(times[f]), interpolation='linear',
                                     data_points=[dict(zip('xyz', [format(float(v), '.12g') for v in values[f]]))]))
            animators[groups[i]['uuid']] = dict(name=names[i], type='bone', keyframes=keys)
        name = 'primary_source.' + tag.lower()
        animations.append(dict(name=name, uuid=uid(name), length=float(times[-1]), loop='once', override=True,
                               snapping=60, animators=animators))
        expected[name] = dict(times=times.tolist(), bone_uuids=[g['uuid'] for g in groups],
                              positions=world[..., :3, 3].tolist(), rotation_matrices=(world[..., :3, :3] / np.linalg.norm(world[..., :3, :3], axis=-2)[..., None, :]).tolist())
        clip_rows.append(dict(source_hash=tag, source_pose_artifact=str(pose_path.resolve()), source_pose_sha256=sha(pose_path),
                              samples=len(times), editor_length=float(times[-1]), euler_matrix_max_error=angle_error,
                              gimbal_lock_warnings=angle_warnings, complete_clip_decoded=False))
    config = dict(source_version='245048.26.10.05.2202.v500_live.main', source_skeleton='80C3ABDE',
                  scope='Conditional primary stream on configured source skeleton; editable inspection joints, no source character geometry.',
                  basis=basis.tolist(), editor_units_per_source_unit=editor_units, axis_policy=basis_config['axis_policy'], basis_config_sha256=sha(args.basis_config), full_matrix_basis_conversion='H @ object_matrix @ inverse(H), applied to actual bind and animated poses before parent-local decomposition; no root display rotation', inverse_basis_reconstruction_max_error=max(reconstruction_errors),
                  physical_units_verified=False, euler_order='ZYX', rotation_conversion='Full object-to-local matrices then extrinsic xyz Euler; no angle sign shortcut.',
                  editor_time_policy='float32(source_frame * original float32 reciprocal 0x3D088889)', actual_engine_wall_clock_rate_verified=False,
                  interpolation='Baked half-source-frame keys with editor linear Euler interpolation; original between-key curve equivalence not asserted.',
                  views='Unresolved; no FP or TP labels assigned.', auxiliary_streams_included=False, actual_runtime_rig_selection_verified=False,
                  actual_root_branch_selection_verified=False, root_motion_to_server_displacement_verified=False,
                  fp_retarget_verified=False, tp_retarget_verified=False, mod_integrated=False, in_game_verified=False,
                  source_profile_conditions=basis_config.get('source_profile_conditions',{}), actual_skill_view_or_rig_binding=False, authoring_geometry='Generated joint cubes and static bind-length guides are inspection aids, not extracted Destiny character geometry. Guides do not track animated local translation changes.')
    args.out.mkdir(parents=True, exist_ok=True)
    model_path = args.out / 'conditional_source_editor_basis.bbmodel'
    model = dict(meta=dict(format_version='5.0', model_format='free', box_uv=False), name='245048 conditional source in explicit editor basis',
                 model_identifier='conditional_source_editor_basis', resolution=dict(width=16, height=16),
                 elements=elements, outliner=roots, animations=animations, textures=[], destiny_research=config)
    write_json(model_path, model)
    write_json(model_path.with_name(model_path.stem + '_expected_poses.json'), expected)
    write_json(args.out / 'conversion_config.json', config)
    report = dict(tool_sha256=sha(_project_path(Path(__file__))), source_structure_sha256=sha(structure_path), skeleton_sha256=sha(raw_path),
                  bones=72, animations=len(animations), sampled_poses=sum(r['samples'] for r in clip_rows),
                  bind_euler_matrix_max_error=bind_euler_error, bind_gimbal_lock_warnings=bind_warnings, clips=clip_rows,
                  model=dict(path=str(model_path.resolve()), sha256=sha(model_path)),
                  blockbench_loader_verified=False, converted_fp_tp_skills=0, integrated_native_skills=0, in_game_verified_skills=0,
                  complete_sample_verified=False, boundaries=config)
    write_json(args.out / 'source_blockbench_export.json', report)
    print(json.dumps({k: report[k] for k in ('bones', 'animations', 'sampled_poses', 'model', 'complete_sample_verified')}))


if __name__ == '__main__':
    main()
