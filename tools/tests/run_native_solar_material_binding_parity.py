"""Compare the real saved binder/TFX against prepared runtime classes.

Uses an existing compiled production classpath and source math DLL. Does not
build a mod, alter a JAR, touch R10, or create a second production implementation.
The two saved source files are compiled into an isolated test-only classpath.
"""
from __future__ import annotations
import argparse
import json
import os
from pathlib import Path
import subprocess


def run(command: list[str]) -> None:
    subprocess.run(command, check=True)


def main() -> None:
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--java", default="java")
    p.add_argument("--javac", default="javac")
    p.add_argument("--classpath", required=True, help="Existing compiled production classes and dependency classpath")
    p.add_argument("--assets", type=Path, default=Path("src/main/resources/assets"))
    p.add_argument("--math-dll", type=Path, required=True)
    p.add_argument("--before", type=Path, required=True, help="Exact source-before directory containing both original Java files")
    p.add_argument("--output", type=Path, required=True)
    args = p.parse_args()
    root = Path(__file__).resolve().parents[2]
    fixture = root / "tools/tests/NativeSolarMaterialBindingParityChecks.java"
    assets_source = root / "src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSourceAssets.java"
    output = args.output.resolve()
    current = output / "fixture-classes"
    reference = output / "reference-classes"
    current.mkdir(parents=True, exist_ok=True)
    reference.mkdir(parents=True, exist_ok=True)
    run([args.javac, "-encoding", "UTF-8", "-cp", args.classpath, "-d", str(current), str(fixture)])
    run([args.javac, "-encoding", "UTF-8", "-cp", args.classpath, "-d", str(reference),
         str(args.before.resolve() / "NativeSolarSourceTfx.java"),
         str(args.before.resolve() / "NativeSolarOwnedMaterialBindings.java")])
    cls = "com.atlanticpho.destiny2mod.client.render.NativeSolarMaterialBindingParityChecks"
    shared = [str(args.assets.resolve()), str(args.math_dll.resolve()), str(assets_source)]
    for mode, prefix in (("raw", [reference, current]), ("prepared", [current])):
        cp = os.pathsep.join([*(str(x) for x in prefix), args.classpath])
        run([args.java, "-cp", cp, cls, *shared, mode, str(output / (mode + ".json"))])
    raw = json.loads((output / "raw.json").read_text(encoding="utf-8"))
    prepared = json.loads((output / "prepared.json").read_text(encoding="utf-8"))
    a, b = raw["results"], prepared["results"]
    differences = [{"case": key, "before": a.get(key), "prepared": b.get(key)}
                   for key in sorted(a.keys() | b.keys()) if a.get(key) != b.get(key)]
    summary = {"complete": True, "passed": not differences,
               "stages": prepared["stages"], "samples": prepared["samples"],
               "bound": prepared["bound"], "unchanged_source_boundary": prepared["source_boundary"],
               "ownership_checks": prepared["ownership_checks"], "different_cases": len(differences),
               "first_differences": differences[:20]}
    (output / "summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(summary, ensure_ascii=False))
    if not summary["passed"]:
        raise SystemExit(1)


if __name__ == "__main__":
    main()
