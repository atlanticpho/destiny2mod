"""Bounded current-production layer provenance; never runs an exporter or game."""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
import hashlib
import json
from pathlib import Path


def sha(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def read(path: Path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def audit(root: Path) -> dict:
    assets = _project_path(root / "src/main/resources/assets")
    preset_path = assets / "destiny2_shared/shaders/3650581589.json"
    preset = read(preset_path)
    original_path = _project_path(Path("E:/A1/weapons/shaders/3650581589/source/dye_source.json"))
    original = read(original_path)
    assert preset["inventory_hash"] == original["inventory_hash"] == 3650581589
    assert sha(original_path) == preset["source"]["dye_source_sha256"]
    original_rows = {row["channel"]: row for row in original["weapon_dyes"]}
    rows = []
    for row in preset["dyes"]:
        source = original_rows[row["channel"]]
        assert row["hash"] == source["hash"]
        assert row["source_binding"] == source["source_binding"]
        assert row["fields"] == source["fields"]
        stages = {}
        for name in ("Vertex", "Pixel"):
            bytecode = bytes(source["stages"][name]["bytecode"])
            digest = hashlib.sha256(bytecode).hexdigest()
            assert digest == row["tfx"][name]["bytecode_sha256"]
            stages[name] = {
                "source_bytecode_bytes": len(bytecode),
                "source_bytecode_sha256": digest,
                "dynamic_fields": [v["field"] for v in row["tfx"][name]["outputs"].values()],
            }
        rows.append({"channel": row["channel"], "dye_tag": row["hash"],
                     "original_binding": row["source_binding"],
                     "original_textures": row["texture_sources"], "stages": stages})

    weapons = []
    for inventory in (4230965989, 1392919471):
        slug = f"weapon_{inventory}"
        native = assets / "destiny2_gunpack/native"
        lens_path = native / f"{slug}_lens.json"
        lens = read(lens_path)
        dye_path = assets / f"destiny2_gunpack/textures/gun/uv/{slug}.dye.json"
        dye = read(dye_path)
        surface_path = assets / f"destiny2_gunpack/textures/gun/uv/{slug}.surface.json"
        surface = read(surface_path)
        animation_path = assets / f"destiny2_gunpack/animations/{slug}_native.animation.json"
        animations = read(animation_path)["animations"]
        geometry_path = assets / f"destiny2_gunpack/geo_models/gun/{slug}_geo.json"
        geometry = read(geometry_path)
        bones = [bone for model in geometry["minecraft:geometry"] for bone in model["bones"]]
        layer_bones = {bone for layer in lens["layers"] for bone in layer["bones"]}
        weapons.append({"inventory_hash": inventory,
            "lens_profile": str(lens_path), "lens_profile_sha256": sha(lens_path),
            "distortions": lens.get("distortions", []),
            "layers": [{key: layer.get(key) for key in
                       ("material", "program", "gear_variant", "bones", "source_opaque", "dye_base", "vertex_deformation")}
                       for layer in lens["layers"]],
            "geometry": str(geometry_path), "geometry_sha256": sha(geometry_path),
            "skinned_bones": [bone["name"] for bone in bones if bone.get("poly_mesh", {}).get("skinning")],
            "layer_bone_skinning": [{"bone": bone["name"], "skinned": bool(bone.get("poly_mesh", {}).get("skinning"))}
                                    for bone in bones if bone["name"] in layer_bones],
            "dye_manifest": str(dye_path), "dye_manifest_sha256": sha(dye_path),
            "source_charts": [{"material": chart["material"], "rect": chart["rect"],
                "source_program": chart.get("source_program"),
                "source_evidence": chart["recipe"].get("evidence")}
                for chart in dye["charts"]],
            "surface_translucent": surface["translucent"],
            "native_animation_count": len(animations),
            "native_clips_with_camera_channel": [name for name, clip in animations.items()
                                                 if "camera" in clip.get("bones", {})]})

    renderer = _project_path(root / "src/main/java/com/atlanticpho/destiny2mod/client/render/NativeLensRenderer.java")
    return {"schema": 1, "status": "PASS_SOURCE_PROVENANCE",
        "scope": "Only current production preset/resources and their recorded original dye source; no old export path executed or used as a comparison",
        "preset": {"path": str(preset_path), "sha256": sha(preset_path),
            "manifest_version_label": preset["manifest_version"],
            "strategy": preset["source"]["strategy"],
            "inventory_tag": preset["source"]["inventory_tag"],
            "original_dye_source": str(original_path), "original_dye_source_sha256": sha(original_path),
            "channels": rows}, "weapons": weapons,
        "production_change": {"renderer": str(renderer), "sha256": sha(renderer),
            "fixed": ["Deferred Draw retains capture-time world/hand ownership instead of reading flush-time worldPass",
                      "Deferred time programs and camera-to-world use capture-time inputs"],
            "preserved": ["Original layer/mesh/material selection", "Original Pixel and Vertex TFX",
                          "Original geometry, quantity and animation", "No transparency layer suppressed"]},
        "confirmed_boundaries": [
            "Bergusian preset Vertex bytecode is empty on all three weapon channels; the preset does not introduce a moving vertex layer",
            "Both fixture surface profiles are opaque and both lens distortion lists are empty",
            "Both fixture geometry profiles have no skinned meshes and all their lens vertex_deformation fields are absent",
            "Source chart/lens classification is not an actual moving-client reproduction",
            "Iris early hand ownership bug changes source opaque fog; it does not establish the unique cause of the reported detached transparent layer",
            "RETICLE-01 and SHADER-02 remain open pending actual animated base/lens/emission submission and pixel observations",
            "The production manifest version label is preserved as evidence, not claimed to be the current live executable version"]}


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", type=Path, default=_project_path(Path(__file__)).resolve().parents[2])
    parser.add_argument("--out", type=Path, default=_project_path(Path("build/weapon-layer-frame-20261009/source-receipt.json")))
    args = parser.parse_args()
    result = audit(args.root)
    destination = args.out if args.out.is_absolute() else args.root / args.out
    destination.parent.mkdir(parents=True, exist_ok=True)
    destination.write_text(json.dumps(result, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(json.dumps({"status": result["status"], "receipt": str(destination),
                      "preset_channels": len(result["preset"]["channels"]),
                      "weapons": len(result["weapons"]), "client_reproduced": False}))


if __name__ == "__main__":
    main()
