"""Attach the confirmed original Arc Staff mesh to MC sustained-super wrists.

This is a static MC adapter derived only from the source object bind and the
source primary_weapon marker. It neither samples nor loops a cast animation.
Native sustained phases, grip IK, live locator selection and events stay open.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import json
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010')
BASE = EV / 'remaining_actions_mesh_20261012'
sys.dont_write_bytecode = True
sys.path.insert(0, str(_project_path(Path(__file__)).parent))
from collect_named_melee_actions import ref, save
import retarget_current_marksman_tp_candidate as body
import numpy as np
from scipy.spatial.transform import Rotation


def checked(receipt):
    p = _project_path(Path(receipt['path']))
    body.require(ref(p) == receipt, 'Source fingerprint changed: ' + str(p))
    return p


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    ap.add_argument('--install', action='store_true')
    a = ap.parse_args()
    out = a.out.resolve()
    out.mkdir(parents=True, exist_ok=False)
    source_path = EV / 'player_structure.json'
    structure = json.loads(source_path.read_bytes())
    rig, = structure['skeletons']
    rig_path = EV / 'raw/80C3ABDE.bin'
    body.require(rig['source_sha256'] == ref(rig_path)['sha256'] == body.SKELETON_SHA,
                 'Source bind rig fingerprint differs')
    bones = rig['bones']
    ids = {b['name_hash']: b['index'] for b in bones}
    forearm, wrist, contact = (ids[x] for x in ('CD1D78A3', 'EA6B9DDE', 'EF4BAB19'))
    body.require(bones[wrist]['parent'] == forearm and bones[contact]['parent'] == wrist,
                 'Source right wrist/contact hierarchy differs')
    bind = np.array([b['object_rotation_xyzw'] + b['object_translation_scale'] for b in bones])
    marker_path = _project_path(BASE / 'sockets/run1/locator_source_evidence.json')
    evidence = json.loads(marker_path.read_bytes())
    checked(evidence['actor']['resource']); checked(evidence['locator_component']['resource'])
    marker = evidence['markers']['primary_weapon']
    body.require(marker['parent_node'] == contact and marker['parent_hash'] == 'EF4BAB19',
                 'Source primary_weapon parent differs')
    local = np.array(marker['local_xyzw_xyz_scale'])
    body.require(abs(local[7] - 1) < 2e-5, 'Scaled source marker unsupported')
    # The existing body adapter uses +Y along the lower segment and a source
    # bind-relative identity twist reference. No current MOD hold pose is read.
    lower, _ = body.align(np.eye(3)[None], ((bind[wrist, 4:7] - bind[forearm, 4:7]) @ body.C.T)[None])
    lower = lower[0]
    source_r = Rotation.from_quat(bind[contact, :4]).as_matrix()
    source_p = bind[contact, 4:7] + source_r @ local[4:7]
    source_r = source_r @ Rotation.from_quat(local[:4]).as_matrix()
    relative_r = lower.T @ body.C @ source_r @ body.C.T
    relative_p = lower.T @ body.C @ (source_p - bind[wrist, 4:7])
    matrix_error = float(np.abs(lower @ relative_r - body.C @ source_r @ body.C.T).max())
    position_error = float(np.abs(lower @ relative_p - body.C @ (source_p-bind[wrist, 4:7])).max())
    body.require(max(matrix_error, position_error) < 1e-6, 'Static socket algebra differs')
    mesh_path = _project_path(BASE / 'mesh/converted_run1/arc_staff_source.json')
    mesh_evidence = json.loads(mesh_path.read_bytes())
    body.require(mesh_evidence['entity'] == '80C2EAD8' and mesh_evidence['source_mesh_grip_present']
                 and mesh_evidence['equipped_anchor']['locator'] == 'primary_weapon', 'Source Arc Staff identity differs')
    checked(mesh_evidence['grip']['component'])
    source_registry = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_skill_meshes.json')
    original, *rest = [r for r in json.loads(source_registry.read_bytes())['bindings']
                      if r['mesh'] == 'destiny2mod:skill_meshes/arc_staff.json']
    body.require(all(r['mesh_to_locator'] == original['mesh_to_locator'] for r in rest), 'Arc Staff grips differ')
    runtime_mesh = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/skill_meshes/arc_staff.json')
    texture = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/textures/skill_meshes/arc_staff.png')
    body.require(ref(runtime_mesh)['sha256'] == original['mesh_sha256']
                 and ref(texture)['sha256'] == original['texture_sha256'], 'Installed Arc Staff asset differs')
    # These are MC visual endpoints derived from original rigid surface extents,
    # not native event markers. PCA follows the rod even when root axes tilt.
    geom, = json.loads(runtime_mesh.read_bytes())['minecraft:geometry']
    parts = [b for b in geom['bones'] if 'poly_mesh' in b]
    body.require(all(not b.get('rotation') and not b.get('parent') for b in parts), 'Endpoint source frame has extra hierarchy')
    points = np.concatenate([np.array(b['poly_mesh']['positions']) for b in parts])
    points = points @ np.diag([1., -1., 1.]) / 16
    center = points.mean(axis=0)
    _, _, axes = np.linalg.svd(points-center, full_matrices=False)
    axis = axes[0]
    if np.dot(axis, [0, -1, 0]) < 0: axis *= -1
    distances = (points-center) @ axis
    endpoints = [center + axis*distances.max(), center + axis*distances.min()]
    socket = dict(schema=1, space='MC_wrist_relative_blocks_static', locator='primary_weapon', hand='right',
        source_version=evidence['source_version'], position=relative_p.tolist(),
        rotation_xyzw=Rotation.from_matrix(relative_r).as_quat().tolist(),
        basis_source_to_MC=body.C.tolist(), source_bind=ref(source_path), source_rig=ref(rig_path),
        locator_evidence=ref(marker_path), source_forearm_node=forearm, source_wrist_node=wrist,
        source_contact_node=contact, source_lower_segment_basis=lower.tolist(),
        native_sustained_phase_verified=False, native_locator_selection_verified=False,
        native_IK_recovered=False, source_animation_sampled=False, game_verified=False)
    socket_path = out / 'arc_staff_rig_rest_adapter.json'
    save(socket_path, socket)
    row = {k: copy.deepcopy(original[k]) for k in ('mesh', 'mesh_sha256', 'texture', 'texture_sha256',
        'mesh_to_locator', 'source_binding_confirmed', 'source_frame_kind', 'source_mesh_grip_present',
        'native_base_color_complete', 'native_material_complete')}
    row.update(view='tp', hand='right', locator='primary_weapon', super_selection=2,
        MC_actions=[0, 28, 29, 30, 44, 45, 46], hide_held=True,
        static_socket='destiny2mod:guardian_skill_sockets/arc_staff_rig_rest_adapter.json',
        socket_sha256=ref(socket_path)['sha256'],
        attachment_policy='MC_super_lifetime_using_source_rig_rest_and_original_mesh_grip',
        native_locator_selection_verified=False, native_sustained_phase_verified=False,
        source_animation_sampled=False, mesh_endpoints=[p.tolist() for p in endpoints],
        MC_assignment='Render the original Arc Staff geometry and inverse grip at the articulated MC right wrist. '
            'The fixed offset/orientation is derived from source rig object bind and primary_weapon marker, '
            'independently of cast curves and current MOD hold posture. Existing server-confirmed MC Arc Staff '
            'super state owns visibility across accepted legacy continuous phases and phase gaps; native body '
            'phases, wrist IK, guard spin and native live visibility remain unresolved.',
        source_evidence=dict(item_prop=original['source_evidence']['item_prop'], mesh=ref(mesh_path),
            rest_socket=ref(socket_path), source_version=evidence['source_version']))
    contract = dict(schema=1, policy='MC_super_lifetime_static_source_rig_socket', bindings=[row])
    contract_path = out / 'guardian_skill_mesh_adapters.json'
    save(contract_path, contract)
    installed = []
    if a.install:
        for src, dst in ((socket_path, _project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_skill_sockets'/socket_path.name)),
                         (contract_path, _project_path(ROOT/'src/main/resources/assets/destiny2mod'/contract_path.name))):
            body.require(not dst.exists() or dst.read_bytes() == src.read_bytes(), 'Refusing to replace different adapter asset')
            dst.parent.mkdir(parents=True, exist_ok=True); dst.write_bytes(src.read_bytes()); installed.append(ref(dst))
    save(out/'publication_index.json', dict(tool=ref(__file__), source_version=evidence['source_version'],
        source_registry=ref(source_registry), static_socket=ref(socket_path), contract=ref(contract_path),
        installed=installed, static_rig_only=True, source_animation_sampled=False,
        matrix_max_abs_error=matrix_error, position_max_abs_error=position_error,
        body_animations_changed=False, native_sustained_phase_verified=False, native_material_complete=False,
        built=False, game_verified=False, multiplayer_verified=False))
    print(json.dumps(dict(out=str(out), installed=len(installed), legacy_actions=row['MC_actions'])))


if __name__ == '__main__': main()
