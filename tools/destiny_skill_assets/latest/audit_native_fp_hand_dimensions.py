"""Measure source FP bind joint spans, never infer an unextracted mesh outline.

Reads cached independent FP NPZs only; no decoder, build, live asset edit or
camera search. Dimensions use the existing conversion: one source unit to one
MC block, 16 MC pixels per block.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
from pathlib import Path
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT / p)) for p in (
    "tools/destiny_skill_assets/latest", "tools/weapon_pipeline", "build/weapon-tools/python")]
import numpy as np
from audit_native_fp_retarget import bind_hand_basis
from check_skill_grip_camera_receipt import fingerprint
from decode_action_selectors import fnv
from retarget_native_melee_fp import E

BASE = _project_path(ROOT / "art/abilities/d2_skills_245048_20261010")


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out", type=Path, required=True)
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    indexes = [_project_path(BASE / "native_melee_fp_20261012/decoded_run2/output_index.json"),
               _project_path(BASE / "grenade_action_batch_20261012/independent_fp_run1/decoded_run1/output_index.json")]
    records = [clip for index in indexes for clip in read(index)["clips"]]
    source = _project_path(Path(records[0]["primary"]["path"]))
    with np.load(source) as data:
        bind = data["source_bind"].astype(float)
        names = data["name_hashes"]
        parents = data["parents"]
        targets = data["descriptor_output_targets"].astype(int)
    sources = []
    for record in records:
        path = _project_path(Path(record["primary"]["path"]))
        with np.load(path) as data:
            assert np.array_equal(names, data["name_hashes"])
            difference = float(np.max(np.abs(bind - data["source_bind"])))
        sources.append(dict(clip=record["tag"],input=fingerprint(path),bind_max_abs_difference=difference))
    arms = {}
    for side, short in (("left", "l"), ("right", "r")):
        labels = ["hand", "forearm"] + [f"{finger}_{joint}" for finger in (
            "thumb", "index", "middle", "ring", "pinky") for joint in (1, 2, 3)]
        nodes = {role: int(np.flatnonzero(names == int(fnv(f"b_{short}_{role}"), 16)).item())
                 for role in labels}
        wrist = nodes["hand"]
        basis, basis_evidence = bind_hand_basis(bind, names, side, wrist)
        points = {role: E @ (bind[node, 4:7] - bind[wrist, 4:7]) for role, node in nodes.items()}
        hand_local = {role: basis.T @ point for role, point in points.items()}
        node_evidence = {}
        for role, node in nodes.items():
            control = int(np.flatnonzero(targets == node).item())
            admitted = []
            for record in records:
                with np.load(_project_path(Path(record["primary"]["path"]))) as data:
                    admitted.append(bool(data["selected_primary_presence_scale_rotation_translation"][:, control].all()))
            node_evidence[role] = dict(label=f"b_{short}_{role}",hash=fnv(f"b_{short}_{role}"),node=node,
                parent=int(parents[node]),control=control,all_12_clips_all_srt_lanes_admitted=all(admitted),
                bind_position_source=bind[node,4:7].tolist(),from_wrist_hand_basis_pixels=(hand_local[role]*16).tolist())

        def span(a, b):
            delta = hand_local[b] - hand_local[a]
            return dict(from_role=a,to_role=b,joint_center_distance_source=float(np.linalg.norm(delta)),
                joint_center_distance_pixels=float(np.linalg.norm(delta)*16),
                projected_absolute_XYZ_pixels=(np.abs(delta)*16).tolist())

        pairs = [("pinky_1", "index_1"), ("pinky_1", "thumb_1"), ("hand", "middle_1"),
                 ("hand", "index_1"), ("hand", "thumb_1"), ("hand", "middle_3"),
                 ("hand", "index_3"), ("forearm", "hand")]
        spans = {f"{a}_to_{b}":span(a,b) for a,b in pairs}
        roots = np.array([hand_local[f"{finger}_1"] for finger in ("index", "middle", "ring", "pinky")])*16
        all_fingers = np.array([hand_local[f"{finger}_{joint}"] for finger in (
            "thumb", "index", "middle", "ring", "pinky") for joint in (1,2,3)])*16
        base_width = float(np.ptp(roots[:,0]))
        chain_lengths = {}
        for finger in ("thumb", "index", "middle", "ring", "pinky"):
            chain = ["hand"] + [f"{finger}_{joint}" for joint in (1,2,3)]
            chain_lengths[finger] = sum(float(np.linalg.norm(hand_local[b]-hand_local[a])*16)
                                       for a,b in zip(chain[:-1],chain[1:]))
        arms[side] = dict(nodes=node_evidence,spans=spans,
            hand_basis=basis_evidence,
            four_non_thumb_roots_joint_bounds_hand_basis_pixels=dict(min=roots.min(0).tolist(),max=roots.max(0).tolist(),span=np.ptp(roots,axis=0).tolist()),
            all_finger_joints_bounds_hand_basis_pixels=dict(min=all_fingers.min(0).tolist(),max=all_fingers.max(0).tolist(),span=np.ptp(all_fingers,axis=0).tolist()),
            wrist_to_last_named_joint_chain_path_pixels=chain_lengths,
            mc_width_to_four_knuckle_joint_X_span_ratio={str(width):float(width/base_width) for width in (4,3)},
            wrist_width_evidence="No pair of named wrist-surface or forearm cross-section vertices. One Hand center and one Forearm center define length/axis only; wrist mesh width and forearm mesh width are not derivable.")
    report = dict(schema=1,tool=fingerprint(_project_path(Path(__file__))),source_version=read(indexes[0])["source_version"],
        source_actor="80C34923",source_skeleton="80C3491B",source_units_to_mc_blocks=1,pixels_per_mc_block=16,
        units_policy="Existing retarget_native_melee_fp translation policy, not a newly measured native meter calibration.",
        source_inputs=sources,source_bind_all_12_identical=all(s["bind_max_abs_difference"]==0 for s in sources),
        arms=arms,mc_targets=dict(normal_hand_width_pixels=4,slim_hand_width_pixels=3,armor_forearm_width_pixels=4,
            split_hand_length_pixels=2,canonical_forearm_length_pixels=4),
        source_curves_changed=False,runtime_changed=False,visual_review_required=True,full_skill_acceptance=False,
        limitations=["Every reported source dimension is between joint centers or their projections. None is a native mesh outline or skin thickness.",
                     "Three named phalange nodes have no decoded fingertip surface; terminal-node distances are not visible fingertip measurements.",
                     "Ratios compare a target cuboid surface width to source joint-center spread, not like-for-like mesh widths; no automatic rescaling is authorized."])
    (args.out / "source_hand_joint_dimensions.json").write_text(json.dumps(report,indent=2),encoding="utf-8")
    for side,arm in arms.items():
        print(json.dumps(dict(side=side,
            root_width_x_px=arm["four_non_thumb_roots_joint_bounds_hand_basis_pixels"]["span"][0],
            index_pinky_distance_px=arm["spans"]["pinky_1_to_index_1"]["joint_center_distance_pixels"],
            wrist_middle1_px=arm["spans"]["hand_to_middle_1"]["joint_center_distance_pixels"],
            wrist_middle3_px=arm["spans"]["hand_to_middle_3"]["joint_center_distance_pixels"],
            widths_ratio=arm["mc_width_to_four_knuckle_joint_X_span_ratio"])))


if __name__ == "__main__":
    main()
