"""Run the fixed and dynamic geometry, shared residency and shader checks without a game window.

Requires Java 21 and the current writeGuardianCheckClasspath output. The GPU
checks create hidden GLFW contexts. No desktop input or client startup.
"""
from pathlib import Path
import os
import re
import subprocess
import tempfile

from run_animation_system_checks import ROOT, current_classpath


def main():
    assets = ROOT / "src/main/resources/assets/destiny2mod"
    tests = ("FixedMeshChecks", "FixedVehicleChecks", "FixedMeshGpuChecks",
             "SourceMeshResidentGeometryChecks", "SourceResidentShaderInputsChecks",
             "WeaponMotionRestoreGlChecks", "DynamicMeshChecks", "DynamicMeshGpuChecks",
             "SourceMeshSkinningChecks", "SkinPaletteParityChecks", "EmoteSkinHingeChecks")
    sources = []
    for name in tests:
        source = ROOT / "tools/tests" / (name + ".java")
        if not source.is_file():
            source = ROOT / "tools/weapon_pipeline/checks" / source.name
        sources.append(source)
    cp = current_classpath()
    with tempfile.TemporaryDirectory(prefix="d2-fixed-mesh-") as out:
        subprocess.run(["javac", "-proc:none", "--release", "21", "-encoding", "UTF-8",
                        "-cp", cp, "-d", out, *sources], cwd=out, check=True)
        for src in sources:
            package = re.search(r"^package ([\w.]+);", src.read_text(encoding="utf-8-sig"), re.M)
            entry = (package[1] + "." if package else "") + src.stem
            print(entry, flush=True)
            args = [assets] if src.stem.startswith(("Fixed", "DynamicMesh")) else []
            if src.stem == "SourceMeshSkinningChecks":
                args = [assets.parent / "destiny2_gunpack/geo_models/gun/weapon_814876685_geo.json"]
            elif src.stem == "EmoteSkinHingeChecks":
                args = [assets / "guardian_animations"]
            subprocess.run(["java", "-Ddestiny2mod.sourceWeaponClientSmoke=true",
                            "-cp", out + os.pathsep + cp, entry, *args], cwd=out, check=True)


if __name__ == "__main__":
    main()
