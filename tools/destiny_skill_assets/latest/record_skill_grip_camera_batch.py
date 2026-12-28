"""Freeze the bounded grip batch, including its rejected FP camera trial.

This is an evidence index, never a full-skill acceptance test.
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

ROOT = _project_path(Path(__file__)).resolve().parents[3]
BASE = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010')
BATCH = _project_path(BASE / 'held_grip_camera_20261012')
ASSETS = _project_path(ROOT / 'src/main/resources/assets/destiny2mod')


def ref(path):
    return dict(path=str(path.resolve()), bytes=path.stat().st_size,
                sha256=hashlib.sha256(path.read_bytes()).hexdigest())


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=False)
    snapshot = args.out / 'source_snapshot'
    files = [ASSETS / n for n in ('guardian_skill_grip_adapters.json', 'guardian_skill_shield_mounts.json',
                                  'guardian_fp_camera.json', 'guardian_skill_meshes.json', 'guardian_fp_profiles.json')]
    package = _project_path(ROOT / 'src/main/java/com/atlanticpho/destiny2mod/client')
    files += [package / n for n in ('render/NativeSkillGripAdapters.java', 'render/NativeSkillMeshAssets.java',
                                    'render/NativeSkillMeshRenderer.java', 'render/NativeFirstPersonFrame.java',
                                    'render/armor/NativeGuardianFirstPersonRenderer.java',
                                    'animation/NativeGuardianFPAssets.java')]
    sources = []
    for path in files:
        dest = _project_path(snapshot / path.relative_to(ROOT))
        dest.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(path, dest)
        sources.append(dict(source=ref(path), snapshot=ref(dest)))
    receipt_path = BATCH / 'client_batch_run1/receipt.json'
    receipt = json.loads(receipt_path.read_bytes())
    checker_path = BATCH / 'client_review_run1/receipt_check.json'
    report = dict(schema=1, source_version='245048.26.10.05.2202.v500_live.main',
        status='held_grip_integrated_FP_camera_trial_rejected_incomplete', index_is_acceptance=False,
        source_snapshot=sources, tool=ref(_project_path(Path(__file__))),
        held_bindings=dict(registry=31, third_person=27, independent_first_person=4,
                           palm_handle_adapters=27, shield_forearm_adapters=4, sustained_staff_adapter=1),
        held_geometry_scope='Same original mesh handle or original disk geometry, actual MC palm/forearm; explicit MC adaptation, not native wrist/finger/IK recovery.',
        compilation=ref(BATCH / 'compile_after_camera_rollback.log'),
        actual_client=dict(receipt=ref(receipt_path), checker=ref(checker_path),
            preview_cases=receipt['case_count'], captures=len(receipt['captures']), rendered_source_bindings=30,
            runtime_camera_trial_depth_blocks=.9, trial_visual_acceptance=False,
            hand_FOV_degrees=70, world_FOV_options=[50, 70, 90],
            screenshots=[ref(p) for p in sorted((BATCH / 'client_batch_run1').glob('*.png'))],
            gaps=receipt['gaps'],
            scope='Real integrated-server catalogue previews and rendered matrices. No new multiplayer/gameplay acceptance. Camera trial rejected; not evidence for the rolled-back source placement.'),
        current_camera=dict(active_extra_depth_blocks=0, previous_extra_depth_blocks=.9,
            action='Rejected .90 rigid shift and withdrew unverified shoulder-spread proposal; no active extra eye translation.',
            reason='All48 actual sampled shoulder centers entered viewport; hands converged. Removing near cuts did not yield correct FP framing.',
            native_dynamic_camera_verified=False, first_person_pose_corrected=False,
            shoulder_anchor_evidence=ref(BATCH / 'client_review_run1/actual_anchor_audit/FINDINGS.md')),
        current_gaps=[
            'Independent FP live camera/primary composition and target two-bone mapping remain unresolved; do not re-enable .90 by treating near-plane success as camera acceptance.',
            'FP knife blade is largely occluded by current coarse gauntlets/own forearm; moving within the same handle or shifting arms apart did not solve own-arm occlusion.',
            'TP knife blade extends outside palm but this front view is heavily foreshortened; additional angle is still needed for visual acceptance.',
            'Sentinel source variant3f66d6ad/a94f produced no rendered phase in this batch; other3 shield bindings rendered. Its mount is integrated, not in-game verified.',
            'Original finger closure, wrist articulation, native material/visibility dispatch are incomplete.',
            'No production package/install; existing four-element gameplay/source gaps are unchanged.'
        ],
        source_curves_or_original_mesh_or_artist_BB_modified=False,
        prior_gameplay_LAN_evidence_retained=True, full_skill_acceptance=False, four_element_system_complete=False)
    dest = args.out / 'integration_record.json'
    dest.write_text(json.dumps(report, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
    print(json.dumps(ref(dest)))


if __name__ == '__main__':
    main()
