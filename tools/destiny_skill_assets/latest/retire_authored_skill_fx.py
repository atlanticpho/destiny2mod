"""Archive and remove explicitly reviewed authored skill emitters or atlases.

Shared textures, native layers, models, animation projects and research stay put.
Every file is copied and SHA-checked before its runtime copy is removed.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import re
import shutil

AUTHORED_ATLASES = (
    "guardian_arc", "rift_field", "storm_bolt", "storm_burst",
    "light_core", "lift_wisp", "impact_sparks", "energy_ring",
)


def digest(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def inside(path: Path, root: Path) -> Path:
    resolved = path.resolve()
    resolved.relative_to(root.resolve())
    return resolved


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=_project_path(Path(__file__)).resolve().parents[3])
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--kind", choices=("emitters", "atlases"), default="emitters")
    args = parser.parse_args()
    repo = args.repo.resolve()
    out = inside(args.out, _project_path(repo / "art"))
    if out.exists():
        raise SystemExit("Choose a fresh archive directory")
    source = _project_path(repo / "src/main/java/com/atlanticpho/destiny2mod/client/effects/SnowstormEffects.java")
    block = re.search(r"AUTHORED_SKILL_EFFECTS=Set\.of\(([\s\S]*?)\);", source.read_text(encoding="utf-8-sig"))
    if block is None:
        raise SystemExit("Missing exact authored-skill deny list")
    denied = set(re.findall(r'"([^"\n]+)"', block.group(1)))
    relative_root = ("assets/destiny2mod/guardian_effects" if args.kind == "emitters"
                     else "assets/destiny2mod/textures/particle")
    runtime_root = inside(_project_path(repo / "src/main/resources" / relative_root), repo)
    paths = (sorted(runtime_root.glob("*.particle.json")) if args.kind == "emitters"
             else [runtime_root / (name + ".png") for name in AUTHORED_ATLASES])
    if not paths or any(not path.is_file() for path in paths):
        raise SystemExit("Missing reviewed runtime assets")
    if args.kind == "emitters" and any(path.name.removesuffix(".particle.json") not in denied for path in paths):
        raise SystemExit("Unreviewed emitter; refusing broad removal")
    provenance = []
    if args.kind == "atlases":
        for path in paths:
            art_source = inside(_project_path(repo / "art/effects/pixel_composer" / path.name), _project_path(repo / "art"))
            if not art_source.is_file() or digest(art_source) != digest(path):
                raise SystemExit(f"Authored atlas differs from its reviewed art export: {path.name}")
            provenance.append(dict(path=art_source.relative_to(repo).as_posix(), sha256=digest(art_source)))
        for relative in ("tools/build_snowstorm_effects.py", "tools/build_distinct_pxc.py"):
            provenance.append(dict(path=relative, sha256=digest(_project_path(repo / relative))))
    plan = []
    for path in paths:
        plan.append((inside(path, runtime_root), _project_path(Path("runtime")) / path.name))
        stale = _project_path(repo / "build/resources/main" / relative_root / path.name)
        if stale.is_file():
            plan.append((inside(stale, _project_path(repo / "build/resources/main")), _project_path(Path("stale_processed")) / path.name))
    out.mkdir(parents=True)
    rows = []
    # Freeze every reviewed input before the first unlink.
    for path, relative in plan:
        target = inside(out / relative, out)
        target.parent.mkdir(parents=True, exist_ok=True)
        before = digest(path)
        shutil.copy2(path, target)
        if digest(target) != before or digest(path) != before:
            raise SystemExit("Source changed during archival; runtime copies retained")
        rows.append(dict(runtime_path=path.relative_to(repo).as_posix(),
                         archived_path=target.relative_to(repo).as_posix(),
                         bytes=path.stat().st_size, sha256=before))
    for row in rows:
        path = inside(_project_path(repo / row["runtime_path"]), repo)
        if digest(path) != row["sha256"]:
            raise SystemExit("Source changed before removal")
        path.unlink()
    receipt = dict(schema=1, created_utc=datetime.now(timezone.utc).isoformat(),
                   authored_emitter_count=len(paths) if args.kind == "emitters" else 0,
                   authored_atlas_count=len(paths) if args.kind == "atlases" else 0,
                   removed_runtime_copies=len(rows), kind=args.kind, provenance=provenance,
                   source_deny_list_sha256=digest(source), rows=rows,
                   shared_textures_modified=False, native_assets_modified=False,
                   animations_modified=False, game_verified=False)
    with (out / "receipt.json").open("x", encoding="utf-8", newline="\n") as stream:
        json.dump(receipt, stream, ensure_ascii=False, indent=2)
        stream.write("\n")
    print(json.dumps({k: receipt[k] for k in ("authored_emitter_count", "authored_atlas_count", "removed_runtime_copies")}))


if __name__ == "__main__":
    main()
