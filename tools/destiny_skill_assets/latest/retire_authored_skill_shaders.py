"""Archive and remove only the 21 reviewed, authored, skill-only shaders.

Seven explicit names times JSON/VSH/FSH; no wildcard deletion. Every source and
optional stale processed copy is archived and SHA-checked before any unlink.
Use a fresh --out directory for each run. Native resources and shared textures
are outside this exact allow-list.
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
import shutil


AUTHORED_SHADER_NAMES = (
    "d2_healing_rift_ground",
    "d2_healing_rift_vortex",
    "d2_healing_rift_screen",
    "d2_pulse_core",
    "d2_pulse_ground",
    "d2_pulse_bolt",
    "d2_pulse_screen",
)
EXTENSIONS = ("json", "vsh", "fsh")
RESOURCE_ROOT = _project_path(Path("assets/minecraft/shaders/core"))


def digest(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def inside(path: Path, root: Path) -> Path:
    resolved = path.resolve()
    resolved.relative_to(root.resolve())
    return resolved


def exact_file(path: Path, root: Path) -> Path:
    resolved = inside(path, root)
    if path.is_symlink() or resolved.parent != root.resolve() or resolved.name != path.name:
        raise SystemExit(f"Refusing redirected reviewed file: {path}")
    if not resolved.is_file():
        raise SystemExit(f"Missing reviewed file: {resolved}")
    return resolved


def write_receipt(out: Path, receipt: dict) -> None:
    temporary = out / "receipt.pending.json"
    with temporary.open("w", encoding="utf-8", newline="\n") as stream:
        json.dump(receipt, stream, ensure_ascii=False, indent=2)
        stream.write("\n")
    temporary.replace(out / "receipt.json")


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=_project_path(Path(__file__)).resolve().parents[3])
    parser.add_argument("--out", type=Path, required=True)
    args = parser.parse_args()
    repo = args.repo.resolve()
    if not (_project_path(repo / "build.gradle")).is_file() or not (_project_path(repo / "src/main/java")).is_dir():
        raise SystemExit("Expected the MOD repository containing build.gradle and src/main/java")
    out = inside(args.out, _project_path(repo / "art"))
    if out == (_project_path(repo / "art")).resolve() or out.exists():
        raise SystemExit("Choose a fresh archive directory below repo/art")
    runtime_root = inside(_project_path(repo / "src/main/resources" / RESOURCE_ROOT), repo)
    processed_root = inside(_project_path(repo / "build/resources/main" / RESOURCE_ROOT), repo)
    names = [f"{name}.{extension}" for name in AUTHORED_SHADER_NAMES for extension in EXTENSIONS]
    plan: list[tuple[Path, Path]] = []
    absent_processed = []
    for name in names:
        source = exact_file(runtime_root / name, runtime_root)
        plan.append((source, _project_path(Path("runtime")) / name))
        stale = processed_root / name
        if stale.exists() or stale.is_symlink():
            plan.append((exact_file(stale, processed_root), _project_path(Path("stale_processed")) / name))
        else:
            absent_processed.append(stale.relative_to(repo).as_posix())
    out.mkdir(parents=True, exist_ok=False)
    receipt = dict(
        schema=1,
        created_utc=datetime.now(timezone.utc).isoformat(),
        status="archiving",
        kind="authored_skill_shaders",
        shader_names=list(AUTHORED_SHADER_NAMES),
        extensions=list(EXTENSIONS),
        reviewed_runtime_count=len(names),
        source_evidence=[
            dict(path="src/main/java/com/atlanticpho/destiny2mod/client/render/RiftShaders.java",
                 classification="Healing Rift self-authored core shaders; class Javadoc"),
            dict(path="src/main/java/com/atlanticpho/destiny2mod/client/render/PulseShaders.java",
                 classification="Pulse Grenade self-authored core shaders; class Javadoc"),
        ],
        rows=[],
        absent_processed_copies=absent_processed,
        removed_source_copies=0,
        removed_processed_copies=0,
        native_assets_modified=False,
        textures_modified=False,
        models_modified=False,
        animations_modified=False,
        pulse_86657_research_modified=False,
        game_verified=False,
    )
    write_receipt(out, receipt)
    try:
        # Freeze all reviewed inputs before removing the first runtime file.
        for source, relative in plan:
            target = inside(out / relative, out)
            target.parent.mkdir(parents=True, exist_ok=True)
            before = digest(source)
            shutil.copy2(source, target)
            if digest(target) != before or digest(source) != before:
                raise RuntimeError(f"Source changed during archival: {source}")
            receipt["rows"].append(dict(
                runtime_path=source.relative_to(repo).as_posix(),
                archived_path=target.relative_to(repo).as_posix(),
                bytes=source.stat().st_size,
                sha256=before,
                archive_sha256_verified=True,
                removed=False,
            ))
        receipt["status"] = "archived"
        write_receipt(out, receipt)
        for row in receipt["rows"]:
            root = runtime_root if row["runtime_path"].startswith("src/main/resources/") else processed_root
            source = exact_file(_project_path(repo / row["runtime_path"]), root)
            archive = inside(_project_path(repo / row["archived_path"]), out)
            if digest(source) != row["sha256"] or digest(archive) != row["sha256"]:
                raise RuntimeError(f"Source or archive changed before removal: {source}")
        for row in receipt["rows"]:
            root = runtime_root if row["runtime_path"].startswith("src/main/resources/") else processed_root
            source = exact_file(_project_path(repo / row["runtime_path"]), root)
            if digest(source) != row["sha256"]:
                raise RuntimeError(f"Source changed before unlink: {source}")
            source.unlink()
            row["removed"] = not source.exists()
            counter = "removed_source_copies" if root == runtime_root else "removed_processed_copies"
            receipt[counter] += 1
            write_receipt(out, receipt)
        receipt["status"] = "complete"
        receipt["completed_utc"] = datetime.now(timezone.utc).isoformat()
        write_receipt(out, receipt)
    except BaseException as error:
        receipt["status"] = "failed"
        receipt["error"] = str(error)
        write_receipt(out, receipt)
        raise
    print(json.dumps({key: receipt[key] for key in (
        "status", "reviewed_runtime_count", "removed_source_copies", "removed_processed_copies")
    }))


if __name__ == "__main__":
    main()
