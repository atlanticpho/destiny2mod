"""Publish an explicit MC event map with original CPU, material and mip assets.

An item-owned candidate is never automatically assigned to every skill.
Default staging is outside runtime; --install preserves existing target bytes.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT / "art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012")
VERSION = "245048.26.10.05.2202.v500_live.main"


def native(path):
    value = str(_project_path(Path(path)).resolve())
    return "\\\\?\\" + value if os.name == "nt" and not value.startswith("\\\\?\\") else value


def read(path):
    return json.loads(_project_path(Path(native(path))).read_text(encoding="utf-8-sig"))


def sha(path):
    return hashlib.sha256(_project_path(Path(native(path))).read_bytes()).hexdigest()


def copy_exact(source, target):
    """Preserve bytes and metadata even when evidence output exceeds MAX_PATH."""
    shutil.copy2(native(source), native(target))


def checked(reference):
    path = _project_path(Path(reference["path"]))
    if sha(path) != reference["sha256"]:
        raise ValueError("Source reference changed: " + str(path))
    return path


def save(path, value):
    path = _project_path(Path(native(path)))
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + "\n", encoding="utf-8")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--bindings", type=Path, required=True)
    parser.add_argument("--scene-adapters", type=Path, default=EV / "solar_mc_scene_adapters_run4")
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--install", action="store_true")
    parser.add_argument("--merge-existing", type=Path,
                        help="Append this checked batch to a current source profile; preserve other admitted source output domains")
    args = parser.parse_args()
    out = args.out.resolve()
    if _project_path(Path(native(out))).exists():
        raise SystemExit("Choose a fresh publication directory")
    event_map = read(args.bindings)
    if event_map["schema"] != 1 or event_map["source_version"] != VERSION or event_map["element"] != "solar":
        raise ValueError("Wrong MC event-map version")
    stage = out / "resources"
    _project_path(Path(native(stage))).mkdir(parents=True)
    bundle = dict(schema=1, source_version=VERSION, element="solar", materials=[], programs=[], bindings=event_map["bindings"],
                  mc_adaptations=event_map["MC_adaptations"], native_dispatch_verified=False, full_native_element=False)
    material_map = {}
    program_map = {}
    for tag in sorted({row["material"] for row in event_map["bindings"]}):
        scene_path = args.scene_adapters / "materials" / tag / "scene_adapter_profile.json"
        scene = read(scene_path)
        adapter = read(checked(scene["source_adapter"]))
        publication = read(checked(scene["source_publication_profile"]))
        if scene["output_domain"] != "native RGB with zero alpha; ONE/INV_SRC_ALPHA produces source additive RGB":
            raise ValueError("Output requires a separate admitted compositor")
        state = scene["native_render_states"]["blend"]["BlendDesc"][0]
        if [state[k] for k in ("SourceBlend", "DestinationBlend", "BlendOperation", "SourceAlphaBlend", "DestinationAlphaBlend", "AlphaBlendOperation")] != [2, 6, 1, 2, 6, 1]:
            raise ValueError("Unsupported original source blend")
        prefix = "assets/destiny2mod/shaders/core/" + scene["shader"].split(":", 1)[1]
        for key, suffix in (("Vertex", ".vsh"), ("Pixel", ".fsh")):
            source = checked(scene["files"][key]); destination = stage / (prefix + suffix)
            _project_path(Path(native(destination.parent))).mkdir(parents=True, exist_ok=True);copy_exact(source, destination)
        shader_json = read(scene_path.parent / (scene["shader"].split(":", 1)[1] + ".json"))
        # MC 1.21.1 ShaderInstance ignores blend JSON. The production renderer
        # supplies the checked original ONE/INV_SRC_ALPHA state explicitly.
        save(stage / (prefix + ".json"), shader_json)
        textures = []
        for pair in scene["native_source_texture_pairs"]:
            texture = pair["texture"];sampler = pair["native_sampler"]
            if pair["dimension"] != "Texture2D" or sampler["filter"] not in (20, 21, 85) or sampler["address_u"] not in (1, 3) or sampler["address_v"] not in (1, 3):
                raise ValueError("Unsupported source texture/sampler, no replacement generated")
            mips = []
            for mip in texture["mips"]:
                source = checked(mip["source"])
                name = "native_skills/vfx/solar_cpu/" + texture["tag"].lower() + "_" + texture["native_full_byte_sha256"][:12] + "_m" + str(mip["mip"])
                target = stage / ("assets/destiny2mod/textures/" + name + ".png")
                _project_path(Path(native(target.parent))).mkdir(parents=True, exist_ok=True);copy_exact(source, target)
                mips.append(dict(texture="destiny2mod:" + name, width=mip["width"], height=mip["height"], source_png_sha256=mip["sha256"]))
            textures.append(dict(uniform=pair["uniform"],filter=sampler["filter"],anisotropy=max(1,int(sampler["max_anisotropy"])), source=dict(texture=mips[0]["texture"],mips=mips,srgb=texture["srgb"],
                wrap=[sampler["address_u"]==1,sampler["address_v"]==1],
                lod=[sampler["mip_bias"],sampler["min_lod"],min(sampler["max_lod"],len(mips)-1),sampler["max_anisotropy"]])))
        material = dict(tag=tag, shader=scene["shader"], output="source_color_additive", register_arrays=scene["registerArrays"],
            adapter_profile=adapter, textures=textures,
            requires_scene_depth=scene["MC_adapters"]["t10_depth"] is not None,
            sampler_count=len(shader_json["samplers"]),
            # A raw VS read may only feed a varying that its original PS never
            # consumes. Keep that proof in the publication, but require valid
            # CPU values only for the actually live cross-stage GPU lanes.
            bank1_read_lanes={str(row["register"]):row.get("GPU_consumed_lanes",row["source_read_lanes"])
                             for row in publication["bank1_interface"]["slots"]
                             if row.get("GPU_consumed_lanes",row["source_read_lanes"])},
            scene_adapter_evidence=dict(path=str(scene_path.resolve()),sha256=sha(scene_path)))
        bundle["materials"].append(material);material_map[tag]=scene
    for binding in event_map["bindings"]:
        scene = material_map[binding["material"]]
        candidates = [row for row in scene["closed_cpu_programs"] if row["program"]==binding["program"] and binding["particle"] in row["particles"]]
        owners = [row for row in scene["source_owners"] if row["inventory_hash"]==binding["inventory_hash"] and binding["particle"] in row.get("particle_reference_paths",{})]
        if not candidates or not owners:
            raise ValueError("Unowned MC binding: " + str(binding))
        if binding["event"] not in ("impact", "field_start", "super_start") or binding["mc_birth_count"] != 1:
            raise ValueError("Unimplemented event/birth adapter")
        if binding["program"] not in program_map:
            source = checked(candidates[0]["stream"]);relative="native_skills/vfx/solar_cpu/"+binding["program"].lower()+"_stream.json"
            target=stage/("assets/destiny2mod/"+relative);_project_path(Path(native(target.parent))).mkdir(parents=True,exist_ok=True);copy_exact(source,target)
            program=dict(tag=binding["program"],resource="destiny2mod:"+relative,sha256=sha(source))
            bundle["programs"].append(program);program_map[binding["program"]]=program
    merged_from=None;merge_guard_sha=None
    if args.merge_existing:
        previous=read(args.merge_existing)
        merged_from=dict(path=str(args.merge_existing.resolve()),sha256=sha(args.merge_existing))
        merge_guard_sha=merged_from["sha256"]
        if previous.get("schema")!=1 or previous.get("source_version")!=VERSION or previous.get("element")!="solar" \
                or previous.get("native_dispatch_verified") is not False or previous.get("full_native_element") is not False:
            raise ValueError("Existing source profile has a different version or acceptance boundary")
        for key in ("materials","programs"):
            known={row["tag"]:row for row in previous[key]}
            for row in bundle[key]:
                if row["tag"] in known:
                    if known[row["tag"]]!=row:raise ValueError("Conflicting source object "+row["tag"])
                else:previous[key].append(row);known[row["tag"]]=row
        def identity(row):
            return tuple(row[k] for k in ("inventory_hash","event","particle","program","material"))
        known_bindings={identity(row) for row in previous["bindings"]}
        for row in bundle["bindings"]:
            if identity(row) in known_bindings:raise ValueError("Refusing to duplicate an existing event binding")
            previous["bindings"].append(row);known_bindings.add(identity(row))
        previous["mc_adaptations"].setdefault("additional_MC_batches",[]).append(dict(
            bindings_file=dict(path=str(args.bindings.resolve()),sha256=sha(args.bindings)),
            adaptations=bundle["mc_adaptations"],native_phase_verified=False))
        bundle=previous
    save(stage / "assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json",bundle)
    rows = []
    native_stage=_project_path(Path(native(stage)))
    for path in sorted(native_stage.rglob("*")):
        if not path.is_file():continue
        relative=path.relative_to(native_stage)
        row=dict(path=relative.as_posix(),bytes=path.stat().st_size,sha256=sha(path))
        if args.install:
            if merged_from and sha(args.merge_existing)!=merge_guard_sha:
                raise ValueError("Existing source profile changed during publication")
            target=_project_path(ROOT/"src/main/resources"/relative)
            target.resolve().relative_to((_project_path(ROOT/"src/main/resources")).resolve())
            if _project_path(Path(native(target))).exists():
                backup=out/"before"/relative;_project_path(Path(native(backup.parent))).mkdir(parents=True,exist_ok=True);copy_exact(target,backup);row["previous_sha256"]=sha(target)
            _project_path(Path(native(target.parent))).mkdir(parents=True,exist_ok=True);copy_exact(path,target)
            if sha(target)!=row["sha256"]:raise ValueError("Installed byte mismatch")
            # If the merge source is the installed profile, its own replacement
            # is expected. No following resource may silently use a newer base.
            if merged_from and target.resolve()==args.merge_existing.resolve():
                merged_from["installed_sha256"]=row["sha256"]
                merge_guard_sha=row["sha256"]
        rows.append(row)
    save(out/"receipt.json",dict(schema=1,source_version=VERSION,bindings_file=dict(path=str(args.bindings.resolve()),sha256=sha(args.bindings)),
        materials=len(material_map),programs=len(program_map),bindings=len(event_map["bindings"]),installed=args.install,resources=rows,
        merged_from=merged_from,combined_materials=len(bundle["materials"]),combined_programs=len(bundle["programs"]),combined_bindings=len(bundle["bindings"]),
        original_textures_recoloured=False,generated_particle_textures=0,MC_run=False,full_native_element=False))
    print(json.dumps(dict(resources=len(rows),materials=len(material_map),bindings=len(event_map["bindings"]),installed=args.install)))


if __name__=="__main__":main()
